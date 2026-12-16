package com.odtheking.dungeonmod.clickgui.settings.impl

import androidx.compose.runtime.*
import com.google.gson.Gson
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.mojang.blaze3d.platform.InputConstants
import com.odtheking.dungeonmod.clickgui.settings.RenderableSetting
import com.odtheking.dungeonmod.clickgui.settings.Saving
import com.odtheking.dungeonmod.clickgui.ui.SettingRow
import com.odtheking.dungeonmod.clickgui.ui.components.Pill
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.ui.compose.onFocusChanged
import com.odtheking.dungeonmod.utils.ui.compose.onKey
import com.odtheking.dungeonmod.utils.ui.compose.pointerInput
import org.lwjgl.glfw.GLFW
import net.minecraft.client.Minecraft

class KeybindSetting(
    name: String,
    override val default: InputConstants.Key,
    desc: String
) : RenderableSetting<InputConstants.Key>(name, desc), Saving {

    constructor(name: String, defaultKeyCode: Int, desc: String = "") : this(name, InputConstants.Type.KEYSYM.getOrCreate(defaultKeyCode), desc)

    override var value: InputConstants.Key = default
    val boundKey: InputConstants.Key get() = value

    var onPress: (() -> Unit)? = null

    private var namedKey: InputConstants.Key? = null
    private var keyName = ""

    private val boundName: String
        get() {
            val key = value
            if (key !== namedKey) {
                namedKey = key
                keyName = key.displayName.string
            }
            return keyName
        }

    fun onPress(block: () -> Unit): KeybindSetting {
        onPress = block
        return this
    }

    @Composable
    override fun Content() {
        var listening by remember { mutableStateOf(false) }

        SettingRow {
            Pill(
                { boundName },
                color = { if (listening) Colors.MINECRAFT_YELLOW.rgba else Colors.WHITE.rgba },
            )
                .pointerInput { event ->
                    when {
                        listening -> {
                            value = InputConstants.Type.MOUSE.getOrCreate(event.button())
                            listening = false
                        }
                        event.button() == InputConstants.MOUSE_BUTTON_LEFT -> listening = true
                        else -> return@pointerInput event.button() == InputConstants.MOUSE_BUTTON_RIGHT
                    }
                    true
                }
                .onKey { event ->
                    if (!listening) return@onKey false
                    when (event.key) {
                        InputConstants.KEY_ESCAPE, InputConstants.KEY_BACKSPACE -> value = InputConstants.UNKNOWN
                        InputConstants.KEY_RETURN -> Unit
                        else -> value = InputConstants.getKey(event)
                    }
                    listening = false
                    true
                }
                .onFocusChanged { if (!it) listening = false }
        }
    }

    override fun write(gson: Gson): JsonElement = JsonPrimitive(value.name)

    override fun read(element: JsonElement, gson: Gson) {
        value = element.asString?.let(InputConstants::getKey) ?: return
    }

    companion object {
        fun InputConstants.Key.isDown(): Boolean =
            this != InputConstants.UNKNOWN && when (type) {
                InputConstants.Type.KEYSYM -> InputConstants.isKeyDown(Minecraft.getInstance().window, value)
                InputConstants.Type.MOUSE -> GLFW.glfwGetMouseButton(Minecraft.getInstance().window.handle(), value) == GLFW.GLFW_PRESS
                else -> false
            }
    }
}
