package com.odtheking.dungeonmod.features.impl.dungeon

/** Parse only the Contents section. A missing cost must not turn a paid chest into a free one. */
object ChestPreview {
    data class Preview(val items: List<String>, val cost: Double?)
    private val coins = Regex("""([0-9]+|[0-9]{1,3}(?:,[0-9]{3})+) Coins?""")
    private val shard = Regex("""([A-Za-z' ]+) Shard(?: x([0-9]+))?""")
    private val formatting = Regex("§.")

    fun cost(line: String): Double? {
        val text = line.trim()
        if (text.equals("FREE", ignoreCase = true)) return 0.0
        return coins.matchEntire(text)?.groupValues?.get(1)?.replace(",", "")?.toLongOrNull()?.toDouble()
    }

    fun parse(lore: List<String>): Preview? {
        val lines = lore.map { it.replace(formatting, "").trim() }
        val header = lines.indexOfFirst { it == "Contents" || it == "Contents:" }
        if (header < 0) return null
        val body = lines.drop(header + 1).dropWhile { it.isBlank() }
        val end = body.indexOfFirst { it.isBlank() || it == "Cost" || it == "Cost:" || cost(it) != null }
        if (end <= 0) return null
        return Preview(body.take(end), body.drop(end).firstNotNullOfOrNull(::cost))
    }

    fun profit(cost: Double?, prices: List<Double?>): Double? {
        if (cost == null || prices.isEmpty()) return null
        var total = 0.0
        for (price in prices) {
            if (price == null || !price.isFinite() || price < 0) return null
            total += price
        }
        return total - cost
    }

    fun shardPrice(name: String, prices: Map<String, Double>): Double? {
        val match = shard.matchEntire(name) ?: return null
        val id = match.groupValues[1].uppercase().replace(" ", "_")
        val count = (match.groups[2]?.value ?: "1").toIntOrNull() ?: return null
        val price = prices["SHARD_$id"] ?: prices["SHARD_${id.removeSuffix("'S")}"] ?: return null
        return price * count
    }
}
