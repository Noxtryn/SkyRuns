package dev.skyruns;

import com.odtheking.dungeonmod.features.impl.dungeon.map.MapGeometry;
import com.odtheking.dungeonmod.utils.skyblock.SplitTimeline;
import com.odtheking.dungeonmod.utils.skyblock.SplitsManagerKt;

final class MapBossTest {
    static void check() {
        var map = MapGeometry.INSTANCE;
        assert map.tileIndex(-201, -201) == 0;
        assert map.tileIndex(-169, -201) == 1;
        assert map.tileIndex(-10, -10) == 35;
        assert map.tileIndex(-9, -201) == -1;
        assert map.tileIndex(-202, -169) == -1;
        for (int missing = 0; missing < 4; missing++) {
            var rects = map.rectangles(15 ^ (1 << missing));
            int area = 0;
            for (var rect : rects) area += (rect.getRight()-rect.getX()) * (rect.getBottom()-rect.getY());
            assert area == 3*16*16 + 2*4*16;
            for (int tile = 0; tile < 4; tile++) {
                int x = tile%2*20+8, y = tile/2*20+8;
                assert rects.stream().anyMatch(r -> x >= r.getX() && x < r.getRight()
                    && y >= r.getY() && y < r.getBottom()) == (tile != missing);
            }
        }
        assert map.secrets(null, 5, true).equals("5/5");
        assert map.secrets(8, 5, false).equals("?/5");
        assert map.secrets(2, 5, false).equals("2/5");
        var clock = SplitTimeline.INSTANCE;
        for (boolean master : new boolean[]{false,true}) {
            var splits = SplitsManagerKt.dungeonTimeline(7, master);
            String floor = master ? "M7" : "F7";
            assert clock.bossCard(splits, floor, 500) == null;
            assert clock.record(splits, "[BOSS] Storm: Pathetic Maxor, just like expected.", 1000, 20) == 4;
            assert clock.bossCard(splits, floor, 63000).getSecond().equals("01:02");
            assert clock.record(splits, "[BOSS] Maxor: WELL! WELL! WELL! LOOK WHO'S HERE!", 64000, 1280) == -1;
            assert clock.record(splits, "The Core entrance is opening!", 65000, 1300) == 6;
            assert clock.bossCard(splits, floor, 65000).getFirst().contains("Goldor");
            assert clock.record(splits, "[BOSS] Necron: You went further than any human before, congratulations.", 66000, 1320) == 7;
            assert clock.record(splits, "[BOSS] Wither King: You... again?", 68000, 1360) == (master ? 8 : -1);
            assert clock.bossCard(splits, floor, 69000).getFirst().endsWith(master ? "Wither King" : "Necron");
            assert clock.record(splits, "☠ Defeated Necron in 01m 10s", 70000, 1400) == splits.size()-1;
            assert clock.bossCard(splits, floor, 71000) == null;
        }
    }
}
