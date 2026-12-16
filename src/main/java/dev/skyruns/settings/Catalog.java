package dev.skyruns.settings;

import dev.skyruns.*;
import dev.skyruns.config.GlassConfig;
import dev.skyruns.ui.Symbols;
import dev.skyruns.ui.Ui;
import java.util.*;
import java.util.function.*;
import net.minecraft.client.gui.screens.Screen;

final class Catalog {
    static boolean searching;
    private static List<App.Section> home;
    private static List<App> apps;
    private static List<Opt> all;
    static List<App.Section> home() { return home; }
    static List<App> apps() { return apps; }
    static List<Opt> all() { return all; }
    static boolean stale() { return home==null; }
    static App appOf(Page p) {
        for (App a : apps) if (a.holds(p)) return a;
        return null;
    }
    static String sectionOf(Page p) {
        for (var section : home) if (section.apps().contains(appOf(p))) return section.title();
        return "";
    }
    static Page page(String title) {
        for (App app : apps) for (Page p : app.pages) if (p.title.equals(title)) return p;
        for (Opt row : all) if (row.page != null && row.page.title.equals(title)) return row.page;
        return null;
    }
    private static App app(int icon, Page p) { return new App(p.title,icon,p.color,List.of(p)); }
    static void rebuild() {
        var general = new Page("General","Run detection and session totals.",Symbols.GEAR,0x8E8E93)
            .group("Session","Entries count when you enter an instance.",
                feature("Automatic tracking",c->c.tracking,(c,v)->c.tracking=v),
                info("Dungeon runs",()->""+Skyruns.starts(true)),info("Kuudra runs",()->""+Skyruns.starts(false)))
            .group("Integration","",info("SkyGlass",()->Skyruns.skyglass?"Connected":"Standalone"));
        var look = new Page("Appearance","Choose the look of Skyruns.",Symbols.STAR,Ui.INDIGO)
            .group("Theme","",seg("Theme",new String[]{"Glassy","Classic"},c->"classic".equals(c.theme)?1:0,(c,i)->c.theme=i==0?"glassy":"classic"),
                swatches("Accent",new int[]{0x62C4FF,0x0A84FF,0xB48CFF,0xBF5AF2,0xFF7AB6,0xFF453A,0xFFB454,0xFFD60A,0x6BE88A,0x8E8E93},c->c.accent,(c,v)->c.accent=v),
                sw("Background blur",c->c.blur,(c,v)->c.blur=v),
                slider("Glass density",.15,1,.05,c->c.glassOpacity,(c,v)->c.glassOpacity=(float)v,v->Math.round(v*100)+"%").when(c->!"classic".equals(c.theme)),
                seg("Effects",new String[]{"Off","On"},c->c.effects,(c,i)->c.effects=i))
            .group("Preview","",new Opt(Opt.Kind.PREVIEW,"Run timer"));
        var hud = new Page("HUD","What appears over the game.",Symbols.GEAR,Ui.PURPLE)
            .group("Overlays","",
                Skyruns.legacy?info("Run timer",()->"SkyGlass"):feature("Run HUD",c->c.hud,(c,v)->c.hud=v),
                Skyruns.skyglass?info("FPS",()->"SkyGlass"):feature("FPS",c->c.fps,(c,v)->c.fps=v));
        if (!Skyruns.legacy) hud.group("Run display","",
            sw("Elapsed time",c->c.showTime,(c,v)->c.showTime=v),
            seg("Anchor",new String[]{"Left","Right"},c->c.right?1:0,(c,i)->c.right=i==1),
            slider("Top offset",4,200,2,c->c.hudY,(c,v)->c.hudY=(int)v,v->(int)v+" px"));
        var account = new Page("Community","Your independent Skyruns profile.",Symbols.PERSON,Ui.PINK)
            .group("Profile","When enabled, the server receives your display name and installation ID.",
                screen("Display name",p->new Settings(p,false),()->GlassConfig.get().name),
                sw("Cloud",c->c.online,(c,v)->{ c.online=v; Cloud.refresh(); }),info("Skyruns users",()->Cloud.status));
        account.group("Module services","Optional third-party services for prices, player stats and room sync. May share player names, lobby IDs and room data.",
            sw("Module network access",c->c.moduleOnline,(c,v)->{
                c.moduleOnline=v;
                if(!v) {
                    com.odtheking.dungeonmod.features.impl.dungeon.map.DungeonMap.INSTANCE.getSyncSocket().shutdown();
                    com.odtheking.dungeonmod.features.impl.boss.MelodyMessage.INSTANCE.getMelodyWebSocket().shutdown();
                }
            }));
        var ai = new Page("AI","Ask the Skyruns assistant.",Symbols.STAR,Ui.PURPLE)
            .group("Assistant","Requires a configured AI service.",screen("Open assistant",p->new Settings(p,true),()->""));
        var about = new Page("About","Skyruns for Hypixel SkyBlock.",Symbols.INFO,Ui.GRAY)
            .group("Skyruns","",info("Version",Skyruns::version),info("Design",()->"SkyGlass · MIT"));
        home=List.of(new App.Section("Settings",List.of(app(App.GENERAL,general),app(App.LOOK,look),app(App.SCREEN,hud))),
            new App.Section("Activities",List.of(RunPages.dungeons(),RunPages.kuudra())),
            new App.Section("Skyruns",List.of(app(App.ROLES,account),app(App.AI,ai),new App("Profiles",App.PROFILES,Ui.INDIGO,List.of()),app(App.ABOUT,about))),ModulePages.section());
        apps=home.stream().flatMap(s->s.apps().stream()).toList();
        all=apps.stream().flatMap(a->a.pages.stream()).flatMap(p->p.groups.stream()).flatMap(g->g.opts().stream()).flatMap(row -> row.page==null ? java.util.stream.Stream.of(row) : java.util.stream.Stream.concat(java.util.stream.Stream.of(row),row.page.groups.stream().flatMap(g->g.opts().stream()))).toList();
    }
	static Opt sw(String title, Predicate<GlassConfig> get, BiConsumer<GlassConfig, Boolean> set) {
		Opt o = new Opt(Opt.Kind.SWITCH, title);
		o.isOn = get;
		o.setOn = set;
		return o;
	}

	/** A feature: whether something runs at all. Off in fresh settings unless marked {@code essential()}. */
	static Opt feature(String title, Predicate<GlassConfig> get, BiConsumer<GlassConfig, Boolean> set) {
		Opt o = sw(title, get, set);
		o.feature = true;
		return o;
	}

	/** A few short choices side by side. */
	static Opt seg(String title, String[] options, ToIntFunction<GlassConfig> get, ObjIntConsumer<GlassConfig> set) {
		return choice(Opt.Kind.SEGMENTED, title, options, get, set);
	}
	static Opt choice(Opt.Kind kind, String title, String[] options, ToIntFunction<GlassConfig> get, ObjIntConsumer<GlassConfig> set) {
		Opt o = new Opt(kind, title);
		o.options = options;
		o.index = get;
		o.setIndex = set;
		return o;
	}

	/** A value between two ends, moved with a slider (or the arrow keys). */
	static Opt slider(String title, double min, double max, double step, ToDoubleFunction<GlassConfig> get, ObjDoubleConsumer<GlassConfig> set, DoubleFunction<String> fmt) {
		return number(Opt.Kind.SLIDER, title, min, max, step, get, set, fmt);
	}

	/** A small count, changed with - and +. */
	static Opt stepper(String title, double min, double max, double step, ToDoubleFunction<GlassConfig> get, ObjDoubleConsumer<GlassConfig> set, DoubleFunction<String> fmt) {
		return number(Opt.Kind.STEPPER, title, min, max, step, get, set, fmt);
	}

	static Opt number(Opt.Kind kind, String title, double min, double max, double step, ToDoubleFunction<GlassConfig> get, ObjDoubleConsumer<GlassConfig> set, DoubleFunction<String> fmt) {
		Opt o = new Opt(kind, title);
		o.min = min;
		o.max = max;
		o.step = step;
		o.number = get;
		o.setNumber = set;
		o.format = fmt;
		return o;
	}

	static Opt swatches(String title, int[] colors, ToIntFunction<GlassConfig> get, ObjIntConsumer<GlassConfig> set) {
		Opt o = new Opt(Opt.Kind.SWATCHES, title);
		o.colors = colors;
		o.index = c -> {
			int cur = get.applyAsInt(c) & 0xFFFFFF;
			for (int i = 0; i < colors.length; i++) if (colors[i] == cur) return i;
			return -1;
		};
		o.setIndex = (c, i) -> set.accept(c, colors[i]);
		return o;
	}
	static Opt button(String title, Runnable action) {
		Opt o = new Opt(Opt.Kind.BUTTON, title);
		o.action = action;
		return o;
	}

	static Opt danger(String title, Runnable action) {
		Opt o = button(title, action);
		o.destructive = true;
		return o;
	}
	static Opt screen(String title, Function<Screen, Screen> open, Supplier<String> value) {
		Opt o = new Opt(Opt.Kind.SCREEN, title);
		o.screen = open;
		o.value = value;
		return o;
	}

	static Opt info(String title, Supplier<String> value) {
		Opt o = new Opt(Opt.Kind.INFO, title);
		o.value = value;
		return o;
	}
}
