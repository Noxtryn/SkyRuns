package dev.skyruns.mixin;

import dev.skyruns.Skyruns;
import dev.skyruns.dungeon.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
abstract class SlotMixin {
    @Inject(method="extractSlot", at=@At("TAIL"))
    private void skyruns$over(GuiGraphicsExtractor g, Slot slot, int x, int y, CallbackInfo ci) {
        if (!Skyruns.ownsDungeon()) return;
        Screen screen = (Screen)(Object)this;
        Terminals.paint(g, screen, slot);
        LeapOverlay.paint(g, screen, slot);
    }
}
