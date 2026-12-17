package com.odtheking.dungeonmod.features.impl.dungeon.map

/** Row-major 2x2 occupancy. Tiles are 16 px wide with a 4 px passage. */
object MapGeometry {
    data class Rect(val x: Int, val y: Int, val right: Int, val bottom: Int)

    private val shapes = (0..15).map { mask ->
        buildList {
            for (i in 0..3) {
                if (mask and (1 shl i) == 0) continue
                val x = i % 2 * 20
                val y = i / 2 * 20
                val right = x == 0 && mask and (2 shl i) != 0
                val below = y == 0 && mask and (4 shl i) != 0
                add(Rect(x, y, x + (if (right) 20 else 16), y + 16))
                if (below) add(Rect(x, y + 16, x + 16, y + 20))
            }
        }
    }

    fun tileIndex(blockX: Int, blockZ: Int): Int {
        val x = (blockX + 201) shr 5
        val z = (blockZ + 201) shr 5
        return if (x in 0..5 && z in 0..5) x + z * 6 else -1
    }

    fun rectangles(mask: Int) = shapes[mask]

    fun secrets(found: Int?, max: Int, complete: Boolean): String {
        if (max <= 0) return ""
        val count = if (complete) max else found?.takeIf { it in 0..max }
        return "${count ?: "?"}/$max"
    }
}
