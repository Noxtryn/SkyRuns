package com.odtheking.dungeonmod.clickgui.ui.components

import androidx.compose.runtime.Composable
import com.odtheking.dungeonmod.clickgui.GuiTheme
import com.odtheking.dungeonmod.clickgui.hoverTint
import com.odtheking.dungeonmod.clickgui.ui.hoverable
import com.odtheking.dungeonmod.clickgui.ui.rememberHover
import com.odtheking.dungeonmod.clickgui.ui.shrinkOnHover
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.ui.compose.*

@Composable
fun Button(
    text: String,
    width: Int,
    height: Int,
    textColor: Int = Colors.WHITE.rgba,
    shrink: Boolean = true,
    fill: (hover: Float) -> Int = { GuiTheme.surface.hoverTint(it) },
    onClick: () -> Unit,
): UiNode {
    val hover = rememberHover()
    val node = Box().size(width, height)
        .hoverable(hover)
        .clickable(onClick = onClick)
    if (shrink) node.shrinkOnHover(hover)
    return node
        .outlined { fill(hover.value) }
        .drawBehind { graphics -> graphics.textCentered(text, x, y, right, bottom, textColor) }
}
