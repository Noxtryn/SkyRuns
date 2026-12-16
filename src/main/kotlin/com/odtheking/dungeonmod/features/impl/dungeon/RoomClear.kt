package com.odtheking.dungeonmod.features.impl.dungeon

import com.odtheking.dungeonmod.clickgui.settings.impl.SelectorSetting
import com.odtheking.dungeonmod.events.CheckmarkUpdateEvent
import com.odtheking.dungeonmod.events.core.on
import com.odtheking.dungeonmod.features.Module
import com.odtheking.dungeonmod.features.impl.dungeon.map.tile.MapCheckmark
import com.odtheking.dungeonmod.features.impl.dungeon.map.tile.RoomType
import com.odtheking.dungeonmod.utils.alert
import com.odtheking.dungeonmod.utils.equalsOneOf
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonUtils

object RoomClear : Module(
    name = "Room Clear",
    description = "Notifies you when a room is cleared in dungeons."
) {
    private val mode by SelectorSetting("Mode", Mode.BOTH, desc = "Notification for when a room turns green or white.")
    enum class Mode { BOTH, GREEN, WHITE }

    init {
        on<CheckmarkUpdateEvent> {
            if (DungeonUtils.currentRoom != room || !checkmark.equalsOneOf(MapCheckmark.GREEN, MapCheckmark.WHITE)) return@on
            if (room.type == RoomType.FAIRY || room.type == RoomType.ENTRANCE) return@on

            if (mode == Mode.BOTH || (mode == Mode.GREEN && checkmark == MapCheckmark.GREEN) || (mode == Mode.WHITE && checkmark == MapCheckmark.WHITE))
                alert(if (checkmark == MapCheckmark.GREEN) "§aRoom Complete!" else "Room Cleared!")
        }
    }
}
