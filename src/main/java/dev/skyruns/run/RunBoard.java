package dev.skyruns.run;

import java.util.regex.Pattern;

/** Only server-reported fields. Unknown values stay blank. */
public record RunBoard(Mode mode, String level, String progress, String score, String wave, String submerge) {
    public enum Mode { LOBBY, DUNGEONS, KUUDRA }
    public static final RunBoard EMPTY = new RunBoard(Mode.LOBBY,"","","","","");
    private static final Pattern FLOOR = field("catacombs *[(](E|[FM][1-7])[)]");
    private static final Pattern HOLLOW = field("kuudra(?:['’]s hollow| *[(]T[1-5][)])");
    private static final Pattern TIER = field("[(](T[1-5])[)]");
    private static final Pattern CLEAR = field("cleared: *([0-9]{1,3}%)");
    private static final Pattern POINTS = field("(?:team score: *|cleared: *[0-9]+% *[(])([0-9]{1,3})");
    private static final Pattern WAVE = field("wave: *([0-9]+(?:/[0-9]+)?)");
    private static final Pattern DIVE = field("submerges in: *([0-9]+(?::[0-9]+|s)?)");
    private static Pattern field(String regex) { return Pattern.compile(regex,Pattern.CASE_INSENSITIVE); }
    private static String value(Pattern pattern, String text) {
        var match=pattern.matcher(text);
        return match.find()?match.group(1):"";
    }
    public static RunBoard parse(String sidebar) {
        String s=sidebar.replaceAll("§.", "");
        if (HOLLOW.matcher(s).find())
            return new RunBoard(Mode.KUUDRA,value(TIER,s),"","",value(WAVE,s),value(DIVE,s));
        String floor=value(FLOOR,s);
        if (!floor.isEmpty() || CLEAR.matcher(s).find() && (s.contains("Time Elapsed:") || s.contains("Secrets Found:")))
            return new RunBoard(Mode.DUNGEONS,floor,value(CLEAR,s),value(POINTS,s),"","");
        return EMPTY;
    }
}
