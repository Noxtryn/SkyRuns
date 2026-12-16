package dev.skyruns;

import dev.skyruns.run.RunBoard;
import static dev.skyruns.run.RunBoard.Mode.*;

public class RunTest {
    public static void main(String[] args) {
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
}
