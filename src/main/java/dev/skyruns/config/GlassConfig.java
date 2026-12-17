package dev.skyruns.config;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.*;
import java.io.IOException;

public final class GlassConfig {
    private static GlassConfig instance = new GlassConfig();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("skyruns/config.json");
    private static final com.google.gson.Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    public boolean fps, dungeonPhase, kuudraPhase;
    public volatile boolean moduleOnline;
    public boolean floor=true, tier=true, wave=true, submerge=true, score=true, cleared=true, showTime=true, right;
    public int hudY=38;
    public boolean terminalSolver, leapOverlay;
    public String theme = "glassy", name = "", endpoint = "";
    public boolean classicBox, visualDarkMode, visualDarkAnimation = true, hud = true, tracking = true, online;
    public int accent = 0x62C4FF, tint = 0x120C1C, effects = 1;
    public float glassOpacity = 0.25f;
    public String install = java.util.UUID.randomUUID().toString();
    public static GlassConfig get() { return instance; }
    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            var c = JSON.fromJson(Files.readString(FILE), GlassConfig.class);
            if (c == null || c.name == null || c.endpoint == null || c.install == null) throw new IOException("Invalid config");
            instance = c;
        } catch (Exception e) { System.err.println("[Skyruns] " + e); }
    }
    public boolean blur = true, kuudra = true, dungeons = true;
    public java.util.Map<String,Integer> keybinds = new java.util.HashMap<>();
    static Path dir() { return FILE.getParent(); }
    static com.google.gson.JsonObject toJson(GlassConfig c) { return JSON.toJsonTree(c).getAsJsonObject(); }
    static GlassConfig fromJson(com.google.gson.JsonObject obj) { return JSON.fromJson(obj, GlassConfig.class); }
    static void adopt(GlassConfig c) { instance = c; save(); }
    static com.google.gson.JsonObject startJson() { return toJson(new GlassConfig()); }
    static com.google.gson.JsonObject essentialsJson() {
        var c = new GlassConfig();
        c.effects = 0;
        c.blur = false;
        return toJson(c);
    }
    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Path tmp = FILE.resolveSibling("config.tmp");
            Files.writeString(tmp, JSON.toJson(instance));
            Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) { System.err.println("[Skyruns] " + e); }
    }
}
