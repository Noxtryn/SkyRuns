package com.odtheking.dungeonmod.features.impl.render

import com.google.gson.annotations.SerializedName
import com.mojang.blaze3d.platform.InputConstants
import com.odtheking.dungeonmod.DungeonCore
import com.odtheking.dungeonmod.clickgui.HudManager
import com.odtheking.dungeonmod.clickgui.settings.AlwaysActive
import com.odtheking.dungeonmod.clickgui.settings.impl.*
import com.odtheking.dungeonmod.events.*
import com.odtheking.dungeonmod.events.core.on
import com.odtheking.dungeonmod.features.Category
import com.odtheking.dungeonmod.features.Module
import com.odtheking.dungeonmod.features.impl.dungeon.map.DungeonMap
import com.odtheking.dungeonmod.utils.*
import com.odtheking.dungeonmod.utils.network.WebUtils.fetchJson
import com.odtheking.dungeonmod.utils.network.WebUtils.postData
import com.odtheking.dungeonmod.utils.skyblock.LocationUtils
import kotlinx.coroutines.launch
import net.minecraft.network.chat.ClickEvent
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import java.net.URI

@AlwaysActive
object ClickGUIModule : Module(
    name = "Click GUI",
    description = "Allows you to customize the UI.",
    key = InputConstants.KEY_RSHIFT
) {
    val clickGuiScale by NumberSetting("Click GUI Size", 2f, 1.0..4.0, 0.25, desc = "GUI scale the Click GUI is drawn at, whatever the video setting says.")
    val enableNotification by BooleanSetting("Chat notifications", true, desc = "Sends a message when you toggle a module with a keybind")
    var clickGUIColor by ColorSetting("Color", Color(210, 96, 255), desc = "The color of the Click GUI.")
    private val action by ActionSetting("Open HUD Editor", desc = "Opens the HUD editor when clicked.") { mc.setScreenAndShow(HudManager) }

    val hypixelApiUrl by StringSetting("API url", "https://hypixel.odtheking.com/", 128, "The Hypixel API server to connect to.", placeholder = "https://hypixel.odtheking.com/").hide()
    val webSocketUrl by StringSetting("Socket URL", "wss://ws.odtheking.com/", 128, "The Websocket server to connect to.", placeholder = "wss://ws.odtheking.com/").hide()

    val devMessage by BooleanSetting("Developer Message", false, desc = "Sends development related messages to the chat.")

    init {
        on<SecretsUpdateEvent> { DungeonMap.sendSync(room) }

        on<FloorEnterEvent> {
            LocationUtils.lobbyId?.let { DungeonMap.syncSocket.connect("${webSocketUrl}$it") } ?: devMessage("Failed to connect to dungeon websocket, lobbyId is null.")
        }

        on<RoomEnterEvent> {
            if (room == null) DungeonMap.syncSocket.shutdown()
            else DungeonMap.sendSync(room)
        }

        on<LevelEvent.Load> {
            DungeonMap.syncSocket.shutdown()
        }
    }

    val dungeonCoresLogging by BooleanSetting("Core loggings", false, desc = "")

    private var firstJoin by BooleanSetting("First join", true, "").hide()
    val favoriteColors by MapSetting("Favorite Colors", mutableMapOf<Int, Color>())

    override fun onKeybind() {
        mc.gui.setScreen(dev.skyruns.settings.SettingsScreen(null))
    }

    override fun onEnable() {
        mc.gui.setScreen(dev.skyruns.settings.SettingsScreen(null))
        super.onEnable()
        toggle()
    }

    val panelSetting by MapSetting("Panel Data", mutableMapOf<String, PanelData>())
    data class PanelData(var x: Int, var y: Int, var extended: Boolean = true)

    fun resetPositions() {
        Category.categories.forEach { (categoryName, category) ->
            panelSetting.getOrPut(categoryName) { PanelData(0, 0) }.apply {
                x = category.x
                y = category.y
                extended = true
            }
        }
        config?.save()
    }

    fun applyAccent(rgb: Int) { clickGUIColor = Color((rgb shr 16) and 255, (rgb shr 8) and 255, rgb and 255); config?.save() }
}
