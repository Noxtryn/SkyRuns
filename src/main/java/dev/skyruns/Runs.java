package dev.skyruns;

import dev.skyruns.run.RunBoard;
import dev.skyruns.run.RunBoard.Mode;

final class Runs {
    RunBoard board = RunBoard.EMPTY;
    long start;
    int dungeons, kuudra;
    private int misses;

    void update(RunBoard next, long now) {
        if (next.mode()==Mode.LOBBY && ++misses<4) return;
        misses=0;
        var previous=board;
        board=next;
        if (previous.mode()==next.mode() && (next.level().isEmpty() || previous.level().isEmpty()
                || previous.level().equals(next.level()))) return;
        start=now;
        if (next.mode()==Mode.DUNGEONS) dungeons++;
        if (next.mode()==Mode.KUUDRA) kuudra++;
    }
    void reset() { board=RunBoard.EMPTY; misses=0; }
    String timer(long now) {
        long seconds=Math.max(0,now-start)/1000;
        return "%02d:%02d".formatted(seconds/60,seconds%60);
    }
}
