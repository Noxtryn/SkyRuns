package dev.skyruns.settings;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;

// The settings screen uses one non-nested scissor at a time.
public final class Clip {
    private static ScreenRectangle active;
    public static ScreenRectangle current() { return active; }
    static void begin(GuiGraphicsExtractor g, int x, int y, int right, int bottom) {
        g.enableScissor(x, y, right, bottom);
        active = new ScreenRectangle(x, y, right-x, bottom-y).transformAxisAligned(g.pose());
    }
    static void end(GuiGraphicsExtractor g) {
        active = null;
        g.disableScissor();
    }
}
