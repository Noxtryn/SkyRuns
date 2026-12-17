package dev.skyruns.run;

import dev.skyruns.config.GlassConfig;
import dev.skyruns.gui.Glass;
import dev.skyruns.gui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class RunHud {
    public static void draw(GuiGraphicsExtractor g, Font font, RunBoard b, String elapsed, boolean finished) {
        var c=GlassConfig.get();
        boolean dungeon=b.mode()==RunBoard.Mode.DUNGEONS;
        String label=dungeon?"Dungeons":"Kuudra";
        if ((dungeon?c.floor:c.tier) && !b.level().isEmpty()) label+="  "+b.level();
        if (c.showTime) label+="   "+elapsed;
        String detail="";
        if (dungeon) {
            if (c.cleared && !b.progress().isEmpty()) detail="Cleared "+b.progress();
            if (c.score && !b.score().isEmpty()) detail+="   Score "+b.score();
        } else {
            if (c.wave && !b.wave().isEmpty()) detail="Wave "+b.wave();
            if (c.submerge && !b.submerge().isEmpty()) detail+="   Dive "+b.submerge();
        }
        if (!finished && (dungeon ? c.dungeonPhase : c.kuudraPhase)) {
            String phase = com.odtheking.dungeonmod.utils.skyblock.SplitsManager.INSTANCE.compactPhase(dungeon);
            if (!phase.isBlank()) detail += "   " + phase;
        }
        detail=detail.strip();
        int w=Math.max(font.width(label),font.width(detail))+16, h=detail.isEmpty()?22:35;
        int x=c.right?g.guiWidth()-w-8:8, y=Math.min(g.guiHeight()-h-4,c.hudY);
        if (!Theme.classic()) {
            Glass.begin();
            try { Glass.panel(g,x,y,w,h,7); } finally { Glass.end(g); }
        }
        g.text(font,label,x+8,y+7,0xFF000000|c.accent,Theme.classic());
        if (!detail.isEmpty()) g.text(font,detail,x+8,y+19,0xFFE5E9F0,Theme.classic());
    }
}
