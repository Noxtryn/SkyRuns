"""Check the exact jar that will be distributed, using the Python standard library."""
import json
from pathlib import Path
import re
import struct
import sys
import zipfile


def check(mc):
    root = Path(__file__).resolve().parents[1]
    version = next(line.split("=", 1)[1] for line in (root / "gradle.properties").read_text().splitlines()
                   if line.startswith("mod_version="))
    jar = root / "build" / mc / "libs" / f"skyruns-{version}+mc{mc}.jar"
    with zipfile.ZipFile(jar) as package:
        mod = json.loads(package.read("fabric.mod.json"))
        assert mod["id"] == "skyruns"
        assert mod["version"] == f"{version}+mc{mc}"
        assert mod["depends"]["minecraft"] == f"~{mc}"
        assert "fabric-language-kotlin" in mod["depends"]
        for file in ("LICENSE", "LICENSE-DungeonMod.txt", "NOTICE-DungeonMod.txt",
                     "dev/skyruns/Skyruns.class", "com/odtheking/dungeonmod/DungeonCore.class",
                     "assets/dungeonmod/rooms.json", mod["accessWidener"], mod["icon"]):
            assert package.getinfo(file).file_size > 0, file
        catalog = (root / "docs/MODULES.md").read_text(encoding="utf-8")
        modules = re.findall(r"^- .*?\(\.\./src/main/kotlin/([^)]+)\.kt\)", catalog, re.M)
        assert len(set(modules)) == len(modules) >= 69, "Incomplete or duplicate module catalog"
        for module in modules:
            assert (root / "src/main/kotlin" / (module + ".kt")).is_file(), module
            assert package.getinfo(module + ".class").file_size > 0, module
        for nested in mod["jars"]:
            assert package.getinfo(nested["file"]).file_size > 0
        for conf in mod["mixins"]:
            mixins = json.loads(package.read(conf))
            for name in mixins.get("client", []) + mixins.get("mixins", []):
                package.getinfo(mixins["package"].replace(".", "/") + "/" + name + ".class")
        assert not any("YggdrasilSignatureIgnore" in name for name in package.namelist())
        for icon in ("kuudra", "dungeons"):
            data = package.read(f"assets/skyruns/textures/gui/{icon}.png")
            assert struct.unpack(">II", data[16:24]) == (1024, 1024)
        prefix = b"#moj_import " if mc == "26.2" else b"#include "
        for name in package.namelist():
            if name.startswith("assets/dungeonmod/shaders/core/"):
                if not name.endswith((".vsh", ".fsh")):
                    continue
                assert prefix in package.read(name), name
    print(f"OK {jar.name}")


if __name__ == "__main__":
    for target in sys.argv[1:] or ("26.2", "26.3"):
        check(target)
