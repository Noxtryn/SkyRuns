package com.odtheking.dungeonmod.features.impl.dungeon

import com.odtheking.dungeonmod.clickgui.settings.impl.BooleanSetting
import com.odtheking.dungeonmod.events.EntityEvent
import com.odtheking.dungeonmod.events.MessageEvent
import com.odtheking.dungeonmod.events.core.on
import com.odtheking.dungeonmod.features.Module
import com.odtheking.dungeonmod.utils.Colors
import com.odtheking.dungeonmod.utils.sendCommand
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonListener
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonUtils
import net.minecraft.client.renderer.blockentity.state.ChestRenderState
import net.minecraft.world.entity.monster.zombie.Zombie

object Mimic : Module(
    name = "Mimic",
    description = "Detects and announces Mimic, Prince and Bat kills in dungeons."
) {
    private val mimicMessageToggle by BooleanSetting("Send Mimic Message", true, desc = "Toggles the mimic killed message.")
    private val princeMessageToggle by BooleanSetting("Send Prince Message", true, desc = "Toggles the prince killed message.")
    private val batMessageToggle by BooleanSetting("Send Bat Message", true, desc = "Toggles the bat killed message.")

    private val markTrappedChests by BooleanSetting("Mark Trapped Chests", true, desc = "Tints trapped chests red on floors 6 and 7 until the mimic is killed.")

    private val princeRegex = Regex("^A Prince falls\\. \\+1 Bonus Score$")
    private val batRegex = Regex("^A Bat has been slain\\. \\+1 Bonus Score$")

    @JvmStatic
    fun trappedChestTint(state: ChestRenderState, tint: Int): Int =
        if (enabled && markTrappedChests && state.material == ChestRenderState.ChestMaterialType.TRAPPED &&
            !DungeonUtils.mimicKilled && DungeonUtils.inClear && DungeonUtils.isFloor(6, 7)) Colors.MINECRAFT_RED.rgba
        else tint

    init {
        on<EntityEvent.Event> {
            if (DungeonUtils.mimicKilled || !DungeonUtils.isFloor(6, 7) || !DungeonUtils.inClear) return@on
            if (id == 3.toByte() && (entity as? Zombie)?.isBaby == true) {
                if (mimicMessageToggle) sendCommand("pc Mimic Killed!")
                DungeonListener.dungeonStats.mimicKilled = true
            }
        }

        on<MessageEvent.Chat> {
            if (DungeonUtils.inClear) when {
                !DungeonUtils.princeKilled && message.matches(princeRegex) -> {
                    if (princeMessageToggle) sendCommand("pc Prince Killed!")
                    DungeonListener.dungeonStats.princeKilled = true
                }

                message.matches(batRegex) -> {
                    if (batMessageToggle) sendCommand("pc Bat Killed!")
                    mc.player?.name?.string?.let { DungeonListener.dungeonStats.batKillers.add(it) }
                    DungeonListener.dungeonStats.batKilled = true
                    DungeonUtils.updateScore()
                }
            }
        }
    }
}
