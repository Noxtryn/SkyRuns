package dev.skyruns;

import com.odtheking.dungeonmod.utils.skyblock.Split;
import com.odtheking.dungeonmod.utils.skyblock.SplitTimeline;
import com.odtheking.dungeonmod.utils.skyblock.SplitsManagerKt;
import java.util.List;

final class SplitTest {
    static void check() {
        var clock = SplitTimeline.INSTANCE;
        List<Split> t5 = SplitsManagerKt.getKuudraT5SplitsGroup().stream()
            .map(s -> new Split(s.getRegex(), s.getName(), 0, 0)).toList();
        String start = "[NPC] Elle: Okay adventurers, I will go and fish up Kuudra!";
        String build = "[NPC] Elle: OMG! Great work collecting my supplies!";
        String end = "[NPC] Elle: Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!";
        assert clock.record(t5, "Party > Alex: " + start, 500, 10) == -1;
        assert clock.record(t5, start, 1000, 20) == 0;
        assert clock.record(t5, start, 1200, 24) == -1;
        assert clock.record(t5, build, 3000, 60) == 1;
        var rows = clock.rows(t5, 4000, 80);
        assert rows.getFirst().getTime() == 2000 && rows.getFirst().getTickTime() == 40;
        assert rows.get(1).isCurrent() && rows.get(1).getTime() == 1000;
        assert clock.record(t5, "Elle has been eaten by Kuudra!", 5000, 100) == -1;
        assert clock.record(t5, "Alex destroyed one of Kuudra's pods!", 6000, 120) == 4;
        assert clock.record(t5, "Alex has been eaten by Kuudra!", 6500, 130) == -1;
        rows = clock.rows(t5, 7000, 140);
        assert rows.get(1).getTime() == 0 && rows.get(3).getTime() == 0;
        assert rows.get(4).isCurrent() && rows.get(4).getTime() == 1000;
        assert clock.record(t5, end, 9000, 180) == 6;
        rows = clock.rows(t5, 20000, 400);
        assert rows.getLast().getTime() == 8000 && rows.stream().noneMatch(r -> r.isCurrent());

        var late = SplitsManagerKt.getKuudraSplitsGroup().stream()
            .map(s -> new Split(s.getRegex(), s.getName(), 0, 0)).toList();
        assert clock.record(late, build, 3000, 40) == 1;
        assert clock.rows(late, 4000, 60).getLast().getTime() == 0;
        assert clock.rows(late, 4000, 60).get(1).isCurrent();
    }
}
