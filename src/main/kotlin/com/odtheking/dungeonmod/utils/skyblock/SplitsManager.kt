package com.odtheking.dungeonmod.utils.skyblock

import com.odtheking.dungeonmod.events.LevelEvent
import com.odtheking.dungeonmod.events.MessageEvent
import com.odtheking.dungeonmod.events.core.on
import com.odtheking.dungeonmod.features.impl.skyblock.Splits
import com.odtheking.dungeonmod.features.impl.dungeon.map.DungeonMap
import com.odtheking.dungeonmod.utils.PersonalBest
import com.odtheking.dungeonmod.utils.formatTime
import com.odtheking.dungeonmod.utils.handlers.ServerTick
import com.odtheking.dungeonmod.utils.handlers.schedule
import com.odtheking.dungeonmod.utils.modMessage
import com.odtheking.dungeonmod.utils.skyblock.dungeon.DungeonListener
import com.odtheking.dungeonmod.utils.skyblock.dungeon.Floor

data class Split(val regex: Regex, val name: String, var time: Long = 0L, var ticks: Long = 0L)
data class SplitsGroup(val splits: List<Split>, val personalBest: PersonalBest?)
data class SplitRow(val name: String, val time: Long, val tickTime: Long, val isCurrent: Boolean)

object SplitsManager {

    private var currentSplits: SplitsGroup = SplitsGroup(emptyList(), null)

    init {
        on<MessageEvent.Chat> {
            if (message == "Starting in 1 second.") startRun() else onSplitMessage(message)
        }

        on<LevelEvent.Load> {
            currentSplits = SplitsGroup(emptyList(), null)
        }
    }

    private fun startRun() {
        currentSplits = when (LocationUtils.currentArea) {
            Island.Dungeon -> buildDungeonSplits() ?: SplitsGroup(emptyList(), null)
            Island.Kuudra -> buildKuudraSplits() ?: return
            else -> SplitsGroup(emptyList(), null)
        }
    }

    private fun buildDungeonSplits(): SplitsGroup? {
        val floor = DungeonListener.floor ?: return null

        return SplitsGroup(dungeonTimeline(floor.floorNumber, floor == Floor.M7), Splits.dungeonPBsList[floor.ordinal])
    }

    private fun buildKuudraSplits(): SplitsGroup? {
        return when (KuudraUtils.kuudraTier) {
            5 -> SplitsGroup(kuudraT5SplitsGroup.map { it.copy() }, Splits.kuudraT5PBs)
            4 -> SplitsGroup(kuudraSplitsGroup.map { it.copy() }, Splits.kuudraT4PBs)
            3 -> SplitsGroup(kuudraSplitsGroup.map { it.copy() }, Splits.kuudraT3PBs)
            2 -> SplitsGroup(kuudraSplitsGroup.map { it.copy() }, Splits.kuudraT2PBs)
            1 -> SplitsGroup(kuudraSplitsGroup.map { it.copy() }, Splits.kuudraT1PBs)
            else -> SplitsGroup(emptyList(), null)
        }
    }

    private fun onSplitMessage(message: String) {
        // The countdown may precede the sidebar or be missed on reconnect.
        if (currentSplits.splits.isEmpty() && (dungeonRun() || LocationUtils.currentArea == Island.Kuudra)) startRun()
        val splits = currentSplits.splits
        val index = SplitTimeline.record(splits, message, System.currentTimeMillis(), ServerTick.now)
        if (index <= 0 || !displayAllowed()) return
        val rows = currentRows()
        val previous = rows[index - 1]
        val pb = currentSplits.personalBest
        fun save(row: SplitRow) {
            if (row.time > 0) pb?.time(row.name, row.time / 1000f, "s§7!", "§6${row.name} §7took §6", Splits.enabled)
        }
        save(previous)
        if (index != splits.lastIndex) return
        save(rows.last())
        schedule(10) {
            if (Splits.enabled) rows.filter { it.time > 0 }.forEach { row ->
                modMessage("§6${row.name} §7took §6${formatTime(row.time)}§7.")
            }
        }
    }

    fun dungeonRun() = LocationUtils.currentArea == Island.Dungeon

    fun bossCard(): Pair<String, String>? {
        if (!dungeonRun() || (Splits.enabled && displayAllowed())) return null
        val floor = DungeonListener.floor ?: return null
        return SplitTimeline.bossCard(currentSplits.splits, floor.name, System.currentTimeMillis())
    }

    fun compactPhase(dungeon: Boolean): String {
        if (LocationUtils.currentArea != (if (dungeon) Island.Dungeon else Island.Kuudra)) return ""
        if (Splits.enabled && displayAllowed()) return ""
        val splits = currentSplits.splits
        if (splits.lastOrNull()?.time != 0L) return ""
        if (dungeon && DungeonMap.showingBossCard() && bossCard() != null) return ""
        val label = currentSplitName()?.replace(Regex("§."), "") ?: return ""
        return if (dungeon && DungeonListener.floor == Floor.M7 && label == "Cleared") "Wither King" else label
    }

    private fun displayAllowed(): Boolean = when (LocationUtils.currentArea) {
        Island.Dungeon -> Splits.splitLocation != Splits.SplitLocation.KUUDRA_ONLY
        Island.Kuudra -> Splits.splitLocation != Splits.SplitLocation.DUNGEONS_ONLY
        else -> true
    }

    fun currentSplitName(): String? {
        val splits = currentSplits.splits
        if (splits.lastOrNull()?.time != 0L) return null
        for (i in splits.size - 2 downTo 0) if (splits[i].time != 0L) return splits[i].name
        return null
    }

    fun currentRows(): List<SplitRow> {
        val splits = currentSplits.splits
        if (splits.isEmpty() || !displayAllowed()) return emptyList()
        return SplitTimeline.rows(splits, System.currentTimeMillis(), ServerTick.now)
    }
}

val kuudraT5SplitsGroup = mutableListOf(
    Split(Regex("^\\[NPC] Elle: Okay adventurers, I will go and fish up Kuudra!$"), "§2Supplies"),
    Split(Regex("^\\[NPC] Elle: OMG! Great work collecting my supplies!$"), "§bBuild"),
    Split(Regex("^\\[NPC] Elle: Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!$"), "§dEaten"),
    Split(Regex("^(?!Elle has been eaten by Kuudra!$)(.{1,16}) has been eaten by Kuudra!$"), "§cStun"),
    Split(Regex("^(.{1,16}) destroyed one of Kuudra's pods!$"), "§4DPS"),
    Split(Regex("^\\[NPC] Elle: POW! SURELY THAT'S IT! I don't think he has any more in him!$"), "§4Cleared"),
    Split(Regex("^\\[NPC] Elle: Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!$"), "Total"))

val kuudraSplitsGroup = mutableListOf(
    Split(Regex("^\\[NPC] Elle: Okay adventurers, I will go and fish up Kuudra!$"), "§2Supplies"),
    Split(Regex("^\\[NPC] Elle: OMG! Great work collecting my supplies!$"), "§bBuild"),
    Split(Regex("^\\[NPC] Elle: Phew! The Ballista is finally ready! It should be strong enough to tank Kuudra's blows now!$"), "§cStun"),
    Split(Regex("^\\[NPC] Elle: POW! SURELY THAT'S IT! I don't think he has any more in him!$"), "§4Cleared"),
    Split(Regex("^\\[NPC] Elle: Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!$"), "Total"))

private val entryRegexes = listOf(
    Regex("^\\[BOSS] Bonzo: Gratz for making it this far, but I'm basically unbeatable\\.$"),
    Regex("^\\[BOSS] Scarf: This is where the journey ends for you, Adventurers\\.$"),
    Regex("^\\[BOSS] The Professor: I was burdened with terrible news recently\\.\\.\\.$"),
    Regex("^\\[BOSS] Thorn: Welcome Adventurers! I am Thorn, the Spirit! And host of the Vegan Trials!$"),
    Regex("^\\[BOSS] Livid: Welcome, you've arrived right on time\\. I am Livid, the Master of Shadows\\.$"),
    Regex("^\\[BOSS] Sadan: So you made it all the way here\\.\\.\\. Now you wish to defy me\\? Sadan\\?!$"),
    Regex("^\\[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!$")
)

private val entranceSplitGroup = mutableListOf<Split>()

private val floor1SplitGroup = mutableListOf(
    Split(entryRegexes[0], "§cBonzo's Sike"),
    Split(Regex("\\[BOSS] Bonzo: Oh I'm dead!"), "§4Cleared"),
)

private val floor2SplitGroup = mutableListOf(
    Split(entryRegexes[1], "§cScarf's minions"),
    Split(Regex("^\\[BOSS] Scarf: Did you forget\\? I was taught by the best! Let's dance\\.$"), "§4Cleared"),
)

private val floor3SplitGroup = mutableListOf(
    Split(entryRegexes[2], "§cThe Guardians"),
    Split(Regex("^\\[BOSS] The Professor: Oh\\? You found my Guardians' one weakness\\?$"), "§aThe Professor"),
    Split(Regex("^\\[BOSS] The Professor: What\\?! My Guardian power is unbeatable!$"), "§4Cleared"),
)

private val floor4SplitGroup = mutableListOf(
    Split(entryRegexes[3], "§4Cleared"),
)

private val floor5SplitGroup = mutableListOf(
    Split(entryRegexes[4], "§4Cleared"),
)

private val floor6SplitGroup = mutableListOf(
    Split(entryRegexes[5], "§cTerracottas"),
    Split(Regex("^\\[BOSS] Sadan: ENOUGH!$"), "§aGiants"),
    Split(Regex("^\\[BOSS] Sadan: You did it\\. I understand now, you have earned my respect\\.$"), "§4Cleared"),
)

val floor7SplitGroup = mutableListOf(
    Split(entryRegexes[6], "§5Maxor"),
    Split(Regex("\\[BOSS] Storm: Pathetic Maxor, just like expected\\."), "§3Storm"),
    Split(Regex("\\[BOSS] Goldor: Who dares trespass into my domain\\?"), "§6Terminals"),
    Split(Regex("The Core entrance is opening!"), "§7Goldor"),
    Split(Regex("\\[BOSS] Necron: You went further than any human before, congratulations\\."), "§cNecron"),
    Split(Regex("^\\[BOSS] Wither King: You\\.\\.\\. again\\?$"), "§4Cleared"),
)

private val dungeonSplits = listOf(
    entranceSplitGroup,
    floor1SplitGroup,
    floor2SplitGroup,
    floor3SplitGroup,
    floor4SplitGroup,
    floor5SplitGroup,
    floor6SplitGroup,
    floor7SplitGroup,
)

private val PORTAL_ENTRY_REGEX = Regex("\\[BOSS] The Watcher: You have proven yourself\\. You may pass\\.")
private val DUNGEON_CLEARED_REGEX = Regex("^\\s*☠ Defeated (.+) in 0?([\\dhms ]+?)\\s*(\\(NEW RECORD!\\))?$")

// https://regex101.com/r/BXKhOI/1
private val BLOOD_OPEN_REGEX = Regex("^\\[BOSS] The Watcher: (Congratulations, you made it through the Entrance\\.|Ah, you've finally arrived\\.|Ah, we meet again\\.\\.\\.|So you made it this far\\.\\.\\. interesting\\.|You've managed to scratch and claw your way here, eh\\?|I'm starting to get tired of seeing you around here\\.\\.\\.|Oh\\.\\. hello\\?|Things feel a little more roomy now, eh\\?)$|^The BLOOD DOOR has been opened!$")
val MORT_REGEX = Regex("\\[NPC] Mort: Here, I found this map when I first entered the dungeon\\.|\\[NPC] Mort: Right-click the Orb for spells, and Left-click \\(or Drop\\) to use your Ultimate!")

/** A fresh list per run. Preserve the legacy Cleared key used by M7 waypoints. */
fun dungeonTimeline(floor: Int, master: Boolean): List<Split> = buildList {
    add(Split(MORT_REGEX, "§2Blood Open"))
    add(Split(BLOOD_OPEN_REGEX, "§bBlood Clear"))
    add(Split(PORTAL_ENTRY_REGEX, "§dPortal Entry"))
    val boss = dungeonSplits[floor]
    val phases = if (floor == 7 && !master) boss.dropLast(1) else boss
    phases.forEach { add(it.copy()) }
    add(Split(DUNGEON_CLEARED_REGEX, "§1Total"))
}
