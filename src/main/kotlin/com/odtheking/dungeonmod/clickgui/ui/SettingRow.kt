package com.odtheking.dungeonmod.clickgui.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.odtheking.dungeonmod.clickgui.GuiTheme
import com.odtheking.dungeonmod.clickgui.settings.RenderableSetting
import com.odtheking.dungeonmod.clickgui.ui.components.textMiddle
import com.odtheking.dungeonmod.clickgui.ui.components.tooltip
import com.odtheking.dungeonmod.utils.ui.compose.*

@Composable
fun RenderableSetting<*>.SettingRow(
    height: Int = GuiTheme.ROW_HEIGHT,
    trailing: @Composable (hovered: () -> Boolean) -> Unit = {},
): UiNode {
    val interaction = remember { InteractionSource() }
    return Box {
        val row = Row(GuiTheme.PADDING) { trailing { interaction.hovered } }
        row.offset({ GuiTheme.ROW_WIDTH - GuiTheme.PADDING - row.width }, { (height - row.height) / 2 })
    }
        .size(GuiTheme.ROW_WIDTH, height)
        .hoverable(interaction)
        .tooltip(description)
        .drawBehind { graphics -> graphics.textMiddle(name, x + GuiTheme.PADDING, y, bottom) }
}
