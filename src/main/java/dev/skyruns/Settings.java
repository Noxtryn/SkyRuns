package dev.skyruns;

import com.mojang.blaze3d.platform.InputConstants;
import dev.skyruns.config.GlassConfig;
import dev.skyruns.gui.Glass;
import dev.skyruns.ui.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;

/** Name and question sheets use the same controls as the settings window. */
public final class Settings extends Screen {
    private final Screen parent;
    private final boolean ai;
    private final Texts texts = new Texts();
    private final Hits hits = new Hits();
    private final Motion motion = new Motion();
    private String text;
    private com.odtheking.dungeonmod.clickgui.settings.impl.StringSetting field;

    public Settings(Screen parent, com.odtheking.dungeonmod.clickgui.settings.impl.StringSetting field) {
        super(Component.literal(field.getName()));
        this.parent=parent;
        this.field=field;
        this.ai=false;
        text=field.getValue();
    }

    public Settings(Screen parent, boolean ai) {
        super(Component.literal(ai ? "Skyruns AI" : "Display name"));
        this.parent = parent;
        this.ai = ai;
        text = ai ? "" : GlassConfig.get().name;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        motion.frame();
        hits.clear();
        int h = ai ? 174 : 104, x = (width-280)/2, y = (height-h)/2;
        Glass.begin();
        try {
            Glass.window(g,x,y,280,h);
            texts.add(Texts.fit(font,title.getString(),250),x+14,y+12,Ui.LABEL);
            texts.add(field!=null ? "Up to "+field.getLength()+" characters" : ai ? "Enter sends your question to the cloud." : "Up to 24 letters, numbers, - or _",x+14,y+28,Ui.SECONDARY);
            Controls.input(g,x+14,y+42,252,18,true,0,1);
            String shown = text;
            while (font.width(shown)>234) shown=shown.substring(shown.offsetByCodePoints(0,1));
            texts.add(shown+(System.currentTimeMillis()/530%2==0?"_":""),x+21,y+47,Ui.LABEL);
            for (int i=0;i<2;i++) {
                int bx=x+12+130*i, by=y+h-28;
                boolean hover=mx>=bx && mx<bx+126 && my>=by && my<by+18;
                Controls.button(g,font,texts,bx,by,126,18,i==0?"Cancel":ai?"Send":"Save",
                    i==0?Controls.Style.GRAY:Controls.Style.FILLED,motion.fade(i,hover,10f),1);
                hits.add(bx,by,126,18,i,0,null);
            }
        } finally { Glass.end(g); }
        texts.flush(g,font);
        if (ai) {
            int line=0;
            for (var part : font.split(Component.literal(Cloud.answer),250)) {
                if (line==7) break;
                g.text(font,part,x+14,y+67+line++*10,Ui.LABEL,false);
            }
        }
    }

    private void submit() {
        if (ai) {
            if (!text.isBlank()) Cloud.send(text,true);
            return;
        }
        if (field!=null) {
            field.setValue(text);
            dev.skyruns.settings.ModulePages.save();
            onClose();
            return;
        }
        GlassConfig.get().name=text;
        GlassConfig.save();
        Cloud.refresh();
        onClose();
    }

    @Override public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
        int i=hits.find(e.x(),e.y());
        if (i<0) return false;
        if (hits.kind(i)==0) onClose(); else submit();
        return true;
    }
    @Override public boolean charTyped(CharacterEvent e) {
        String s=e.codepointAsString();
        if (field!=null ? text.length()+s.length()<=field.getLength() : ai ? text.length()<240 : text.length()<24 && s.matches("[A-Za-z0-9_-]")) text+=s;
        return true;
    }
    @Override public boolean keyPressed(KeyEvent e) {
        if (e.key()==InputConstants.KEY_BACKSPACE && !text.isEmpty()) {
            text=e.hasControlDown()?"":text.substring(0,text.offsetByCodePoints(text.length(),-1));
            return true;
        }
        if (e.isConfirmation()) { submit(); return true; }
        return super.keyPressed(e);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }
}
