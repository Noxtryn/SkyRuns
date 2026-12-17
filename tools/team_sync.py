"""Synchronize a clean SkyRuns main. Never push, switch branches or discard work."""
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]


def git(*args):
    return subprocess.run(["git", *args], cwd=ROOT, check=True, stdout=subprocess.PIPE,
                          text=True).stdout.strip()


def compare(ref):
    ahead, behind = map(int, git("rev-list", "--left-right", "--count", "HEAD..." + ref).split())
    print(f"{ref} | {ahead} lokale, {behind} entfernte zusätzliche Commits")
    return ahead, behind


def sync():
    if Path(git("rev-parse", "--show-toplevel")).resolve() != ROOT:
        raise SystemExit("Kein eigener SkyRuns-Klon.")
    allowed = {"https://github.com/noxtryn/skyruns", "git@github.com:noxtryn/skyruns",
               "ssh://git@github.com/noxtryn/skyruns"}
    for flags in [(), ("--push",)]:
        urls = git("remote", "get-url", *flags, "--all", "origin").splitlines()
        if len(urls) != 1 or urls[0].lower().rstrip("/").removesuffix(".git") not in allowed:
            raise SystemExit("origin prüfen. Erwartet wird Noxtryn/SkyRuns.")
    branch = git("branch", "--show-current")
    print(git("status", "-sb"))
    git("fetch", "origin", "--prune", "--tags")
    ahead, behind = compare("origin/main")
    upstream = git("for-each-ref", "--format=%(upstream:short)", "refs/heads/" + branch) if branch else ""
    if upstream and upstream != "origin/main":
        compare(upstream)
    if git("status", "--porcelain") or branch != "main" or ahead or upstream != "origin/main":
        print("Nur abgerufen. Lokale Arbeit, Branch und Upstream vor dem Zusammenführen prüfen.")
        return 2
    if behind:
        print(git("merge", "--ff-only", "origin/main"))
        print("Aktualisierte AGENTS.md und Projektdokumentation lesen.")
    print("Synchronisiert", git("rev-parse", "HEAD"))
    return 0


if __name__ == "__main__":
    try:
        sys.exit(sync())
    except subprocess.CalledProcessError as error:
        sys.exit(error.returncode)
