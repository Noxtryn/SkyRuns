package dev.skyruns;

import dev.skyruns.config.GlassConfig;
import dev.skyruns.gui.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.*;

public final class Skyruns implements ClientModInitializer {
    static final Runs runs = new Runs();
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Skyruns");
    public static String version() { return FabricLoader.getInstance().getModContainer("skyruns").orElseThrow().getMetadata().getVersion().getFriendlyString(); }
    public static int starts(boolean dungeon) { return dungeon ? runs.dungeons : runs.kuudra; }
    public static boolean skyglass, legacy;
    public static boolean ownsDungeon() { return !legacy && runs.mode == Runs.Mode.DUNGEONS; }
    private int ticks;
    private boolean open;

    public void onInitializeClient() {
        GlassConfig.load();
        skyglass = FabricLoader.getInstance().isModLoaded("skyglass");
        legacy = FabricLoader.getInstance().getModContainer("skyglass").map(mod -> !mod.getMetadata().containsCustomValue("skyruns_split")).orElse(false);
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, ctx) ->
            dispatcher.register(ClientCommands.literal("skyruns").executes(c -> { open = true; return 1; })));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (open) { open = false; mc.gui.setScreen(new dev.skyruns.settings.SettingsScreen(null)); }
            if (++ticks % 10 != 0) return;
            Cloud.tick();
            if (mc.level == null || !GlassConfig.get().tracking) { runs.reset(); return; }
            var board = mc.level.getScoreboard();
            var obj = board.getDisplayObjective(DisplaySlot.SIDEBAR);
            var lines = new StringBuilder();
            if (obj != null && obj.getDisplayName().getString().contains("SKYBLOCK")) {
                for (var entry : board.listPlayerScores(obj)) {
                    if (!entry.isHidden()) lines.append(PlayerTeam.formatNameForTeam(
                        board.getPlayersTeam(entry.owner()), entry.ownerName()).getString()).append('\n');
                }
            }
            String raw = lines.toString().replaceAll("§.", "");
            var config = GlassConfig.get();
            if (raw.toLowerCase(java.util.Locale.ROOT).contains("kuudra") ? !config.kuudra : !config.dungeons) raw = "";
            runs.update(raw, System.currentTimeMillis());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("skyruns", "timer"), (g, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.gui.screen() != null) return;
            if (!skyglass && GlassConfig.get().fps) g.text(mc.font, mc.getFps()+" FPS", 16, 20, 0xFF000000 | GlassConfig.get().accent, true);
            if (runs.mode == Runs.Mode.LOBBY || !GlassConfig.get().hud || legacy) return;
            String value = runs.mode + "   " + runs.timer(System.currentTimeMillis());
            int w = mc.font.width(value) + 16;
            if (!Theme.classic()) {
                Glass.begin();
                try { Glass.panel(g, 8, 38, w, 22, 7); } finally { Glass.end(g); }
            }
            g.text(mc.font, value, 16, 45, 0xFF000000 | GlassConfig.get().accent, Theme.classic());
        });
        System.out.println("[Skyruns] ready, SkyGlass=" + skyglass);
    }
}
