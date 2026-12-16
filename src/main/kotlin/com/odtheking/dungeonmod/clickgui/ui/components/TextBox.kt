package com.odtheking.dungeonmod.clickgui.ui.components

import androidx.compose.runtime.*
import com.odtheking.dungeonmod.DungeonCore.mc
import com.odtheking.dungeonmod.clickgui.GuiTheme
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.ui.compose.FocusRequester
import com.odtheking.dungeonmod.utils.ui.compose.TextInput
import com.odtheking.dungeonmod.utils.ui.compose.UiNode
import com.odtheking.dungeonmod.utils.ui.compose.drawBehind

@Composable
fun TextBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    maxLength: Int = 32,
    centered: Boolean = false,
    radius: Float = GuiTheme.RADIUS,
    filter: (String) -> String = { it },
    focusRequester: FocusRequester? = null
): UiNode {
    var focused by remember { mutableStateOf(false) }
    return TextInput(
        value, onValueChange, maxLength, centered, filter, focusRequester,
        onFocusChanged = { focused = it },
    ).outlined(radius).drawBehind { graphics ->
        if (value.isNotEmpty() || focused || placeholder.isEmpty()) return@drawBehind
        val textX = if (centered) x + width / 2 - mc.font.width(placeholder) / 2 else x + 4
        graphics.textMiddle(placeholder, textX, y, bottom, Colors.MINECRAFT_GRAY.rgba)
    }
}
