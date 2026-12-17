package dev.skyruns.settings;

import dev.skyruns.Skyruns;
import dev.skyruns.ui.Symbols;
import java.util.List;
import static dev.skyruns.settings.Catalog.*;
import static dev.skyruns.run.RunBoard.Mode.*;

final class RunPages {
    private static final int VIOLET=0x9372FF, CORAL=0xFF695E;

    static App dungeons() {
        var overview=new Page("Runs","The Catacombs and Master Mode.",Symbols.SKULL,VIOLET)
            .group("Session","Requires automatic tracking.",
                feature("Track Catacombs",c->c.dungeons,(c,v)->c.dungeons=v),
                info("Runs started",()->String.valueOf(Skyruns.starts(true))),
                info("Confirmed wins",()->String.valueOf(Skyruns.wins(true))),
                info("Current floor",()->Skyruns.board().mode()==DUNGEONS?shown(Skyruns.board().level()):"—"));
        var display=new Page("Progress","Fields from the dungeon sidebar.",Symbols.STAR,VIOLET);
        var helpers=new Page("Helpers","Visual guides for dungeon menus.",Symbols.SKULL,VIOLET);
        if (Skyruns.legacy) {
            display.group("Integration","",info("Progress HUD",()->"SkyGlass"));
            helpers.group("Integration","",info("Dungeon overlays",()->"SkyGlass"));
        } else {
            display.group("Run HUD","Only values shown by the server appear.",
                sw("Current phase",c->c.dungeonPhase,(c,v)->c.dungeonPhase=v).keywords("splits stage boss").note("Full Splits display takes priority"),
                sw("Floor",c->c.floor,(c,v)->c.floor=v),
                sw("Cleared percentage",c->c.cleared,(c,v)->c.cleared=v),
                sw("Team score",c->c.score,(c,v)->c.score=v));
            helpers.group("Solvers","You click. Skyruns highlights the slots.",
                feature("Terminals (F7 / M7)",c->c.terminalSolver,(c,v)->c.terminalSolver=v)
                    .keywords("panes order letter colour goldor"))
                .group("Team","",feature("Spirit Leap classes",c->c.leapOverlay,(c,v)->c.leapOverlay=v));
        }
        return new App("Dungeons",App.DUNGEONS,VIOLET,List.of(overview,display,helpers));
    }

    static App kuudra() {
        var overview=new Page("Kuudra","Kuudra’s Hollow.",Symbols.STAR,CORAL)
            .group("Session","Requires automatic tracking.",
                feature("Track Kuudra",c->c.kuudra,(c,v)->c.kuudra=v),
                info("Runs started",()->String.valueOf(Skyruns.starts(false))),
                info("Confirmed wins",()->String.valueOf(Skyruns.wins(false))),
                info("Current tier",()->Skyruns.board().mode()==KUUDRA?shown(Skyruns.board().level()):"—"));
        var phases=new Page("Phases","Wave and submerge information.",Symbols.STAR,CORAL);
        if (Skyruns.legacy) phases.group("Integration","",info("Phase HUD",()->"SkyGlass"));
        else phases.group("Run HUD","Uses the server countdown when visible.",
            sw("Current phase",c->c.kuudraPhase,(c,v)->c.kuudraPhase=v).keywords("splits stage boss").note("Full Splits display takes priority"),
                sw("Tier",c->c.tier,(c,v)->c.tier=v),
            sw("Wave",c->c.wave,(c,v)->c.wave=v),
            sw("Submerge countdown",c->c.submerge,(c,v)->c.submerge=v));
        phases.group("Live","",info("Wave",()->shown(Skyruns.board().wave())),
            info("Submerges in",()->shown(Skyruns.board().submerge())));
        return new App("Kuudra",App.CRIMSON,CORAL,List.of(overview,phases));
    }

    private static String shown(String s) { return s.isBlank()?"—":s; }
}
