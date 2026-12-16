package com.odtheking.dungeonmod.clickgui.settings.impl

import androidx.compose.runtime.Composable
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.odtheking.dungeonmod.clickgui.GuiTheme
import com.odtheking.dungeonmod.clickgui.settings.RenderableSetting
import com.odtheking.dungeonmod.clickgui.settings.Saving
import com.odtheking.dungeonmod.clickgui.ui.SettingRow
import com.odtheking.dungeonmod.clickgui.ui.components.TextBox
import com.odtheking.dungeonmod.utils.ui.compose.Column
import com.odtheking.dungeonmod.utils.ui.compose.offset
import com.odtheking.dungeonmod.utils.ui.compose.size
import com.odtheking.dungeonmod.utils.ui.compose.watch

class StringSetting(
    name: String,
    override val default: String = "",
    val length: Int = 32,
    desc: String,
    private val placeholder: String
) : RenderableSetting<String>(name, desc), Saving {

    private var text = default

    override var value: String
        get() = text
        set(value) {
            if (value.length <= length) text = value
        }

    @Composable
    override fun Content() {
        Column {
            SettingRow(height = LABEL_HEIGHT)
            TextBox(watch { value }, { value = it }, placeholder, length).size(GuiTheme.INNER_WIDTH, BOX_HEIGHT).offset({ GuiTheme.PADDING })
        }
    }

    override fun write(gson: Gson): JsonElement = JsonPrimitive(value)

    override fun read(element: JsonElement, gson: Gson) {
        element.asString?.let { value = it }
    }

    private companion object {
        const val LABEL_HEIGHT = 17
        const val BOX_HEIGHT = 20
    }
}
