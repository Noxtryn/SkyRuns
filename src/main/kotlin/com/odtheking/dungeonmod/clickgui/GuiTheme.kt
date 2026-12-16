package com.odtheking.dungeonmod.clickgui

import com.odtheking.dungeonmod.features.impl.render.ClickGUIModule
import com.odtheking.dungeonmod.utils.Color
import com.odtheking.dungeonmod.utils.Color.Companion.brighter
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.render.Corners
import net.minecraft.util.ARGB

object GuiTheme {

    const val ROW_WIDTH = 160
    const val ROW_HEIGHT = 21
    const val RADIUS = 5f
    const val CAP = 5
    const val PADDING = 6
    const val INNER_WIDTH = ROW_WIDTH - PADDING * 2

    const val PANEL_BLUR = 12f

    val CORNERS = Corners(RADIUS)

    val background: Color get() = Color(dev.skyruns.gui.Theme.F_GROUND)
    val surface: Color get() = if (dev.skyruns.gui.Theme.classic()) Color(dev.skyruns.gui.Theme.F_CARD) else Color(blend(0xff08080a.toInt(), accent.rgba, 0.075f))
    val accent: Color get() = Color(dev.skyruns.config.GlassConfig.get().accent or 0xff000000.toInt())

    val shadow: Color = Color(0, 0, 0, 0.4f)
}

fun blend(from: Int, to: Int, progress: Float): Int = ARGB.srgbLerp(progress, from, to)
fun Color.hoverTint(hover: Float, factor: Float = 1.3f): Int =
    if (hover <= 0f) rgba else blend(rgba, brighter(factor).rgba, hover)
