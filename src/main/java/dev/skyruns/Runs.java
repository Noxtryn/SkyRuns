package dev.skyruns;

import dev.skyruns.run.RunBoard;
import dev.skyruns.run.RunBoard.Mode;
import java.util.regex.Pattern;

final class Runs {
    private static final Pattern DUNGEON_WIN = Pattern.compile(
        "☠ Defeated .+ in (?:[0-9]+[hms] *)+(?:[(]NEW RECORD![)])?");
    private static final String KUUDRA_WIN = "[NPC] Elle: Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!";

    RunBoard board = RunBoard.EMPTY;
    private long start;
    private long finished = -1;
    private String level = "";
    int dungeons, kuudra, dungeonWins, kuudraWins;
    private int misses;

    void update(RunBoard next, long now) {
        if (next.mode() == Mode.LOBBY) {
            if (++misses >= 4) reset();
            return;
        }
        misses = 0;
        boolean newRun = board.mode() != next.mode()
            || (!level.isEmpty() && !next.level().isEmpty() && !level.equalsIgnoreCase(next.level()));
        board = next;
        if (newRun || !next.level().isEmpty()) level = next.level();
        if (!newRun) return;
        start = now;
        finished = -1;
        if (next.mode() == Mode.DUNGEONS) dungeons++;
        else kuudra++;
    }

    void message(String text, long now) {
        if (finished >= 0 || board.mode() == Mode.LOBBY) return;
        String line = text.replaceAll("§.", "").strip();
        if (board.mode() == Mode.DUNGEONS && DUNGEON_WIN.matcher(line).matches()) dungeonWins++;
        else if (board.mode() == Mode.KUUDRA && KUUDRA_WIN.equals(line)) kuudraWins++;
        else return;
        finished = now;
    }

    boolean finished() { return finished >= 0; }

    void reset() {
        board = RunBoard.EMPTY;
        level = "";
        misses = 0;
        finished = -1;
    }

    String timer(long now) {
        long seconds = Math.max(0, (finished >= 0 ? finished : now) - start) / 1000;
        return "%02d:%02d".formatted(seconds / 60, seconds % 60);
    }
}
