package com.odtheking.dungeonmod.features.impl.skyblock

import com.odtheking.dungeonmod.clickgui.settings.impl.NumberSetting
import com.odtheking.dungeonmod.events.TickEvent
import com.odtheking.dungeonmod.events.core.on
import com.odtheking.dungeonmod.features.Module

object NoCursorReset : Module(
    name = "No Cursor Reset",
    description = "Prevents the cursor from being reset when opening a GUI."
) {
    private val unhookTimeout by NumberSetting("Unhook Timeout", 150, 0..1000, 10, "The amount of milliseconds after opening a GUI to prevent the cursor from being reset.", unit = "ms")

    private var clock = System.currentTimeMillis()
    private var wasNotNull = false

    init {
        on<TickEvent.End> {
            if (mc.gui.screen() != null) {
                wasNotNull = true
                clock = System.currentTimeMillis()
            } else if (wasNotNull && mc.gui.screen() == null) {
                wasNotNull = false
                clock = System.currentTimeMillis()
            }
        }
    }

    @JvmStatic
    fun shouldHookMouse(): Boolean =
        System.currentTimeMillis() - clock < unhookTimeout && enabled
}
