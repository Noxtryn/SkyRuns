package dev.skyruns;

import java.util.Locale;

final class Runs {
    enum Mode { LOBBY, DUNGEONS, KUUDRA }
    Mode mode = Mode.LOBBY;
    long start;
    int dungeons, kuudra;
    private int misses;

    void update(String sidebar, long now) {
        String s = sidebar.toLowerCase(Locale.ROOT);
        Mode next = s.contains("kuudra's hollow") || s.contains("kuudra’s hollow") || s.contains("kuudra (t") ? Mode.KUUDRA
            : s.contains("the catacombs (") || s.contains("dungeon cleared:") || s.contains("cleared:") && (s.contains("secrets found:") || s.contains("time elapsed:")) ? Mode.DUNGEONS
            : Mode.LOBBY;
        if (next == Mode.LOBBY && ++misses < 4) return;
        misses = 0;
        if (next == mode) return;
        mode = next;
        start = now;
        if (mode == Mode.DUNGEONS) dungeons++;
        if (mode == Mode.KUUDRA) kuudra++;
    }

    void reset() { mode = Mode.LOBBY; misses = 0; }
    String timer(long now) {
        long seconds = Math.max(0, now - start) / 1000;
        return "%02d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
