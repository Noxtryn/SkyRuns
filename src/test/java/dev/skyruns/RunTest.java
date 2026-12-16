package dev.skyruns;

public class RunTest {
    public static void main(String[] args) {
        Runs r = new Runs();
        r.update("Dungeon Hub", 0);
        assert r.mode == Runs.Mode.LOBBY;
        r.update("The Catacombs (F7)", 500);
        r.update("", 1000);
        r.update("The Catacombs (F7)", 1500);
        assert r.dungeons == 1 && r.timer(61500).equals("01:01");
        r.update("Kuudra's Hollow (T5)", 62000);
        assert r.kuudra == 1 && r.mode == Runs.Mode.KUUDRA;
        for (int i=0; i<4; i++) r.update("", 64000);
        assert r.mode == Runs.Mode.LOBBY;
    }
}
