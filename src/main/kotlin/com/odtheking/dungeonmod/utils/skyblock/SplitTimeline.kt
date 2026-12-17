package com.odtheking.dungeonmod.utils.skyblock

/** A segment needs both boundaries. Never extrapolate across a missing message. */
object SplitTimeline {
    fun record(splits: List<Split>, message: String, now: Long, tick: Long): Int {
        val index = splits.indexOfFirst { it.regex.matches(message) }
        if (index <= splits.indexOfLast { it.time != 0L }) return -1
        splits[index].time = now
        splits[index].ticks = tick
        return index
    }

    /** The first three dungeon segments are before boss entry. Only time observed phases. */
    fun bossCard(splits: List<Split>, floor: String, now: Long): Pair<String, String>? {
        val i = splits.indexOfLast { it.time != 0L }
        if (i < 3 || i == splits.lastIndex) return null
        val split = splits[i]
        val name = if (split.name.startsWith("§")) split.name.drop(2) else split.name
        val label = when {
            name != "Cleared" -> name
            floor == "M7" -> "Wither King"
            floor.endsWith("4") -> "Thorn"
            floor.endsWith("5") -> "Livid"
            floor.endsWith("6") -> "Sadan"
            else -> "Final phase"
        }
        val seconds = (now - split.time).coerceAtLeast(0) / 1000
        return "$floor · $label" to "%02d:%02d".format(seconds / 60, seconds % 60)
    }

    fun rows(splits: List<Split>, now: Long, tick: Long): List<SplitRow> {
        val latest = splits.indexOfLast { it.time != 0L }
        return splits.mapIndexed { i, split ->
            val total = i == splits.lastIndex
            val active = !total && i == latest
            val start = if (total) splits.first() else split
            val end = if (total) split else splits[i + 1]
            val running = active || (total && end.time == 0L)
            if (start.time == 0L || (!running && end.time == 0L)) {
                SplitRow(split.name, 0, 0, false)
            } else {
                val elapsed = (if (running) now else end.time) - start.time
                val ticks = (if (running) tick else end.ticks) - start.ticks
                SplitRow(split.name, elapsed.coerceAtLeast(0), ticks.coerceAtLeast(0), active)
            }
        }
    }
}
