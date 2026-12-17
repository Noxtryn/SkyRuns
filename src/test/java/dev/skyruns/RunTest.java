package dev.skyruns;

import dev.skyruns.run.RunBoard;
import static dev.skyruns.run.RunBoard.Mode.*;

public class RunTest {
    public static void main(String[] args) {
        checkWins();
        SplitTest.check();
        MapBossTest.check();
        checkWeirdos();
        checkChestPreview();
        Runs r = new Runs();
        r.update(RunBoard.parse("Dungeon Hub"),0);
        assert r.board.mode()==LOBBY;
        var f7=RunBoard.parse("§aThe Catacombs (F7)\nCleared: 82% (268)");
        assert f7.progress().equals("82%") && f7.score().equals("268");
        r.update(f7,500);
        r.update(RunBoard.EMPTY,1000);
        r.update(f7,1500);
        assert r.dungeons==1 && r.timer(61500).equals("01:01");
        r.update(RunBoard.parse("The Catacombs (M7)\nTeam Score: 301"),62000);
        assert r.dungeons==2 && r.board.score().equals("301");
        r.update(RunBoard.parse("Kuudra's Hollow (T5)\nWave: 2/4\nSubmerges In: 18s"),63000);
        assert r.kuudra==1 && r.board.mode()==KUUDRA && r.board.level().equals("T5");
        assert r.board.wave().equals("2/4") && r.board.submerge().equals("18s");
        assert r.board.score().isEmpty();
        for(int i=0;i<4;i++) r.update(RunBoard.EMPTY,64000);
        assert r.board.mode()==LOBBY;
        assert RunBoard.parse("Kuudra Teeth: 4").mode()==LOBBY;
    }

    private static void checkChestPreview() {
        var parser = com.odtheking.dungeonmod.features.impl.dungeon.ChestPreview.INSTANCE;
        var paid = parser.parse(java.util.List.of("Header", "", "§6Contents", "  Handle", "Shard", "", "Cost", "1,500 Coins"));
        assert paid.getItems().equals(java.util.List.of("Handle", "Shard"));
        assert parser.profit(paid.getCost(), java.util.List.of(1300.0, 100.0)) == -100.0;
        assert parser.profit(paid.getCost(), java.util.Arrays.asList(1300.0, null)) == null;
        assert parser.parse(java.util.List.of("Contents:", "Book", "Cost:", "FREE")).getCost() == 0.0;
        assert parser.parse(java.util.List.of("", "Contents", "Book")) == null;
        assert parser.parse(java.util.List.of("Contents", "Book", "", "Cost", "1,,0 Coins")).getCost() == null;
        assert parser.profit(null, java.util.List.of(100.0)) == null;
        var prices = java.util.Map.of("SHARD_LAVA_LEECH", 50.0);
        assert parser.shardPrice("Lava Leech Shard x3", prices) == 150.0;
        assert parser.shardPrice("Lava Leech Shard", prices) == 50.0;
        assert parser.shardPrice("Unknown Shard x3", prices) == null;
    }

    private static void checkWeirdos() {
        var parser = com.odtheking.dungeonmod.features.impl.dungeon.puzzlesolvers.WeirdosDialogue.INSTANCE;
        String clue = "[NPC] Ramona: The reward is not in my chest!";
        var match = parser.parse("  §e" + clue + "§r ");
        assert match.getReward() && match.getNpc().equals("Ramona");
        assert !parser.parse("[NPC] Alex: The reward is in my chest.").getReward();
        assert parser.parse("[NPC] Alex: At least one of them is lying, and the reward is not in Sam’s chest.").getReward();
        assert parser.parse("Party > Steve: " + clue) == null;
        assert parser.parse(clue + " extra") == null;
        assert parser.parse("[NPC] Alex: My chest has the rewardX") == null;
        assert parser.parse("[NPC] Alex: The reward is not in my chest. They are both lying.").getReward() == false;
    }

    private static void checkWins() {
        var runs = new Runs();
        var f7 = RunBoard.parse("The Catacombs (F7)");
        var t5 = RunBoard.parse("Kuudra's Hollow (T5)");
        String dungeon = "   §c☠ Defeated Necron in 07m 12s (NEW RECORD!)  ";
        String kuudra = "[NPC] Elle: Good job everyone. A hard fought battle come to an end. Let's get out of here before we run into any more trouble!";
        runs.message(dungeon, 0);
        runs.update(f7, 1000);
        runs.message("Party > Alex: " + dungeon, 2000);
        runs.message("Team Score: 301 (S+)", 2500);
        runs.message(kuudra, 3000);
        assert runs.dungeonWins == 0 && runs.kuudraWins == 0;
        runs.message(dungeon, 61000);
        runs.message(dungeon, 62000);
        assert runs.dungeonWins == 1 && runs.timer(75000).equals("01:00");
        runs.update(RunBoard.parse("Cleared: 100%\nTime Elapsed: 60s"), 76000);
        runs.update(f7, 77000);
        assert runs.dungeons == 1;
        runs.update(RunBoard.parse("The Catacombs (M7)"), 78000);
        assert runs.dungeons == 2 && runs.timer(79000).equals("00:01");
        runs.reset();
        runs.message(dungeon, 80000);
        assert runs.dungeonWins == 1;
        runs.update(t5, 81000);
        runs.message(dungeon, 82000);
        runs.message(kuudra, 95000);
        runs.update(RunBoard.EMPTY, 96000);
        runs.update(t5, 97000);
        runs.message(kuudra, 98000);
        assert runs.kuudraWins == 1 && runs.kuudra == 1;
        assert runs.timer(101000).equals("00:14");
        for (int i=0; i<4; i++) runs.update(RunBoard.EMPTY, 102000+i);
        runs.update(t5, 104000);
        runs.message(kuudra, 107000);
        assert runs.kuudraWins == 2 && runs.kuudra == 2;
    }
}
