package com.odtheking.dungeonmod.features.impl.dungeon.puzzlesolvers

import com.odtheking.dungeonmod.DungeonCore.mc
import com.odtheking.dungeonmod.events.RenderExtractEvent
import com.odtheking.dungeonmod.utils.Color
import com.odtheking.dungeonmod.utils.playSoundAtPlayer
import com.odtheking.dungeonmod.utils.render.BoxStyle
import com.odtheking.dungeonmod.utils.render.drawStyledBox
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonUtils
import net.minecraft.core.BlockPos
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.phys.AABB

object WeirdosSolver {

    private val wrongPositions = HashSet<AABB>()
    private var correctPos: AABB? = null

    fun onNPCMessage(line: String) {
        if (DungeonUtils.currentRoomName != "Three Weirdos") return
        val (npc, reward) = WeirdosDialogue.parse(line) ?: return
        val correctNPC = mc.level?.entitiesForRendering()?.find { it is ArmorStand && it.name.string == npc } ?: return
        val room = DungeonUtils.currentRoom ?: return
        val relativePos = room.getRelativeCoords(BlockPos(correctNPC.x.toInt() - 1, 69, correctNPC.z.toInt() - 1))
        val pos = room.getRealCoords(relativePos.offset(1, 0, 0))

        val box = AABB(pos)
        if (reward) {
            if (correctPos == box) return
            wrongPositions.remove(box)
            correctPos = box
            playSoundAtPlayer(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 2f, 1f)
        } else if (correctPos != box) wrongPositions.add(box)
    }

    fun onRenderWorld(event: RenderExtractEvent, weirdosColor: Color, weirdosWrongColor: Color, weirdosStyle: BoxStyle) {
        if (DungeonUtils.currentRoomName != "Three Weirdos") return
        correctPos?.let { event.drawStyledBox(it, weirdosColor, weirdosStyle) }
        wrongPositions.forEach {
            event.drawStyledBox(it, weirdosWrongColor, weirdosStyle)
        }
    }

    fun reset() {
        correctPos = null
        wrongPositions.clear()
    }
}
