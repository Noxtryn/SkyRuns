package dev.skyruns;

import dev.skyruns.config.GlassConfig;
import dev.skyruns.gui.Theme;
import dev.skyruns.run.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.scores.*;

public final class Skyruns implements ClientModInitializer {
    static final Runs runs = new Runs();
    public static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger("Skyruns");
    public static String version() { return FabricLoader.getInstance().getModContainer("skyruns").orElseThrow().getMetadata().getVersion().getFriendlyString(); }
    public static int starts(boolean dungeon) { return dungeon ? runs.dungeons : runs.kuudra; }
    public static int wins(boolean dungeon) { return dungeon ? runs.dungeonWins : runs.kuudraWins; }
    private static void onRunMessage(String message) {
        var c = GlassConfig.get();
        if (!c.tracking || runs.board.mode() == RunBoard.Mode.LOBBY) return;
        if (runs.board.mode() == RunBoard.Mode.DUNGEONS ? c.dungeons : c.kuudra)
            runs.message(message, System.currentTimeMillis());
    }
    public static RunBoard board() { return runs.board; }
    public static boolean skyglass, legacy;
    public static boolean ownsDungeon() { return !legacy && runs.board.mode() == RunBoard.Mode.DUNGEONS; }
    private int ticks;
    private boolean open;

    public void onInitializeClient() {
        GlassConfig.load();
        skyglass = FabricLoader.getInstance().isModLoaded("skyglass");
        legacy = FabricLoader.getInstance().getModContainer("skyglass").map(mod -> !mod.getMetadata().containsCustomValue("skyruns_split")).orElse(false);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> runs.reset());
        // Observe system messages before optional overlays replace or suppress them.
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay) onRunMessage(message.getString());
            return true;
        });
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
            var next = RunBoard.parse(lines.toString());
            var config = GlassConfig.get();
            if (next.mode()==RunBoard.Mode.KUUDRA && !config.kuudra ||
                next.mode()==RunBoard.Mode.DUNGEONS && !config.dungeons) runs.reset();
            else runs.update(next,System.currentTimeMillis());
        });
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("skyruns", "timer"), (g, delta) -> {
            var mc = Minecraft.getInstance();
            if (mc.gui.screen() != null) return;
            if (!skyglass && GlassConfig.get().fps && !com.odtheking.dungeonmod.features.impl.render.PerformanceHUD.INSTANCE.getEnabled()) g.text(mc.font, mc.getFps()+" FPS", 16, 20, 0xFF000000 | GlassConfig.get().accent, true);
            if (runs.board.mode()==RunBoard.Mode.LOBBY || !GlassConfig.get().hud || legacy) return;
            RunHud.draw(g,mc.font,runs.board,runs.timer(System.currentTimeMillis()), runs.finished());
        });
        System.out.println("[Skyruns] ready, SkyGlass=" + skyglass);
    }
}
