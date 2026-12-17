package dev.skyruns.settings;

import com.odtheking.dungeonmod.DungeonCore;
import com.odtheking.dungeonmod.clickgui.HudManager;
import com.odtheking.dungeonmod.clickgui.settings.RenderableSetting;
import com.odtheking.dungeonmod.clickgui.settings.impl.*;
import com.odtheking.dungeonmod.features.Module;
import com.odtheking.dungeonmod.features.ModuleManager;
import com.odtheking.dungeonmod.utils.Color;
import dev.skyruns.Skyruns;
import dev.skyruns.ui.Symbols;
import dev.skyruns.ui.Ui;
import java.util.*;
import static dev.skyruns.settings.Catalog.*;

/** Uses the module's actual values so keybinds, saved settings and the native UI stay in sync. */
public final class ModulePages {
    private static final int[] COLORS={0x62C4FF,0x0A84FF,0xB48CFF,0xBF5AF2,0xFF7AB6,0xFF453A,0xFFB454,0xFFD60A,0x6BE88A,0xFFFFFF};
    private static final Set<String> GENERAL=Set.of("PerformanceHUD","AutoSprint","CommandKeybinds",
        "LoadoutKeybinds","PetKeybinds","WardrobeKeybinds","QuiverDisplay","PlayerDisplay","Waypoints");

    public static boolean delegated(String id) {
        return Skyruns.skyglass && GENERAL.contains(id) ||
            Skyruns.legacy && (id.equals("TerminalSolver") || id.equals("LeapMenu"));
    }

    static App.Section section() {
        var groups = new LinkedHashMap<String,List<Module>>();
        for (String name : List.of("Exploration","Bosses","Terminals","Kuudra tools","Rendering","Utilities"))
            groups.put(name,new ArrayList<>());
        for (Module m : ModuleManager.INSTANCE.getModules().values()) {
            String id=m.getClass().getSimpleName();
            if (m.isDevModule() || id.equals("ClickGUIModule")) continue;
            String group=switch(m.getCategory().getName()) {
                case "Dungeon" -> "Exploration";
                case "Boss" -> id.contains("Terminal") || id.equals("MelodyMessage") ? "Terminals":"Bosses";
                case "Nether" -> "Kuudra tools";
                case "Render" -> "Rendering";
                default -> "Utilities";
            };
            groups.get(group).add(m);
        }
        var apps=new ArrayList<App>();
        int[] icons={App.TRAVEL,App.COMBAT,App.EXTRA,App.CRIMSON,App.LOOK,App.GENERAL};
        int[] colors={Ui.BLUE,Ui.PURPLE,Ui.INDIGO,Ui.RED,Ui.TEAL,Ui.GRAY};
        int i=0;
        for(var entry:groups.entrySet()) {
            int color=colors[i],icon=icons[i++];
            var root=new Page(entry.getKey(),"Choose a module to configure its controls.",Symbols.GEAR,color);
            var links=new ArrayList<Opt>();
            for(Module m:entry.getValue()) {
                String id=m.getClass().getSimpleName();
                if (delegated(id)) {
                    links.add(info(m.getName(),()->"SkyGlass"));
                    continue;
                }
                var detail=new Page(m.getName(),m.getDescription(),Symbols.GEAR,color);
                boolean sim=id.equals("TerminalSimulator");
                Opt enable=sim?button("Start simulator",m::onKeybind):
                    feature("Enabled",c->m.getEnabled(),(c,v)->{ if (m.getEnabled()!=v) m.toggle(); });
                detail.group("Module",id.equals("ChatCommands")?"May send chat and party commands. Review each switch before enabling.":"",enable);
                if (id.equals("Croesus") || id.equals("Vesuvius")) {
                    detail.group("Market prices", "Enable Module network access in Community, then use Refresh Prices in Croesus.",
                        info("Price cache", () -> {
                            int count = com.odtheking.dungeonmod.features.impl.dungeon.Croesus.INSTANCE.getCachedPrices().size();
                            return count == 0 ? "No prices" : count + " prices";
                        }));
                }
                var rows=new ArrayList<Opt>();
                for(var setting:m.getSettings().values()) {
                    if (!(setting instanceof RenderableSetting<?> s) || s.getHidden()) continue;
                    Opt row=control(s);
                    if(row!=null) rows.add(row.when(c->s.isVisible()).keywords(m.getName()+" "+s.getDescription()));
                }
                if (!rows.isEmpty()) detail.group("Options","",rows.toArray(Opt[]::new));
                detail.group("Tools","Advanced opens the original module panels and custom editors.",
                    screen("Advanced",p->DungeonCore.INSTANCE.getClickGUI(),()->""),
                    screen("HUD editor",p->HudManager.INSTANCE,()->""));
                var link=new Opt(Opt.Kind.LINK,m.getName());
                link.page=detail;
                link.value=()->sim?"Practice":m.getEnabled()?"On":"Off";
                links.add(link.keywords(id+" "+m.getDescription()));
            }
            root.group("Modules","",links.toArray(Opt[]::new));
            apps.add(new App(root.title,icon,color,List.of(root)));
        }
        return new App.Section("Modules",apps);
    }

    public static void save() { ModuleManager.INSTANCE.getDungeonmodConfig().save(); }

    private static Opt control(RenderableSetting<?> s) {
        String name=s.getName();
        if(s instanceof KeybindSetting key) {
            var opt = new Opt(Opt.Kind.KEY,name);
            opt.moduleKey=key;
            return opt;
        }
        if(s instanceof StringSetting text) return screen(name,p->new dev.skyruns.Settings(p,text),text::getValue);
        if(s instanceof BooleanSetting b) return sw(name,c->b.getValue(),(c,v)->b.setValue(v));
        if(s instanceof DropdownSetting b) return sw(name,c->b.getValue(),(c,v)->b.setValue(v));
        if(s instanceof SelectorSetting<?> e) return choice(Opt.Kind.MENU,name,
            e.getOptions().stream().map(Object::toString).toArray(String[]::new),
            c->e.getOptions().indexOf(e.getValue()),(c,i)->e.choose(i));
        if(s instanceof NumberSetting<?> n) return slider(name,n.getMinimum(),n.getMaximum(),n.getStep(),
            c->n.getValue().doubleValue(),(c,v)->n.setNumeric(v),v->n.getDisplay());
        if(s instanceof ColorSetting col) return swatches(name,COLORS,c->col.getValue().rgba,
            (c,v)->col.setValue(new Color((col.getValue().rgba&0xff000000)|v)));
        if(s instanceof HUDSetting h) return sw(name,c->h.getHud().getEnabled(),(c,v)->h.getHud().setEnabled(v));
        if(s instanceof ActionSetting a) {
            var action=button(name,()->a.getAction().invoke());
            if (name.toLowerCase(Locale.ROOT).matches(".*(reset|delete|clear).*"))
                action.confirm(name+"?",s.getDescription(),name);
            return action;
        }
        return null;
    }
}
