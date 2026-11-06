package com.gathin.tvhome;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * إعدادات شريط المباريات: أي الدوريات تظهر، وأي الأندية داخل كل دوري،
 * وهل تظهر مباريات اليوم ونتائج الأمس.
 */
public final class SportsSettings {

    public static final String PREFS = "home_ui";

    public static final int[] COMPS = {649, 5502, 7, 572};
    public static final String[] COMP_NAMES = {
            "دوري روشن", "دوري الدرجة الأولى", "الدوري الإنجليزي", "دوري الأبطال"};
    /** أسماء مختصرة تناسب صفًا واحدًا. */
    public static final String[] COMP_SHORT = {"روشن", "الدرجة الأولى", "الإنجليزي", "الأبطال"};

    private SportsSettings() {
    }

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static boolean showToday(Context c) {
        return p(c).getBoolean("sports_today", true);
    }

    public static boolean showYesterday(Context c) {
        return p(c).getBoolean("sports_yesterday", true);
    }

    public static void setShowToday(Context c, boolean v) {
        p(c).edit().putBoolean("sports_today", v).apply();
    }

    public static void setShowYesterday(Context c, boolean v) {
        p(c).edit().putBoolean("sports_yesterday", v).apply();
    }

    /** الدوريات المفعّلة — الافتراضي كلها. */
    public static Set<Integer> enabledComps(Context c) {
        String raw = p(c).getString("sports_comps", null);
        Set<Integer> out = new LinkedHashSet<>();
        if (raw == null) {
            for (int id : COMPS) {
                out.add(id);
            }
            return out;
        }
        for (String part : raw.split(",")) {
            try {
                out.add(Integer.parseInt(part.trim()));
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    public static void setCompEnabled(Context c, int comp, boolean enabled) {
        Set<Integer> set = enabledComps(c);
        if (enabled) {
            set.add(comp);
        } else {
            set.remove(comp);
        }
        StringBuilder sb = new StringBuilder();
        for (int id : set) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(id);
        }
        p(c).edit().putString("sports_comps", sb.toString()).apply();
    }

    public static boolean isCompEnabled(Context c, int comp) {
        return enabledComps(c).contains(comp);
    }

    /** الأندية المختارة لدوري معيّن — قائمة فاضية = كل الأندية. */
    public static List<String> clubs(Context c, int comp) {
        String raw = p(c).getString("sports_clubs_" + comp, "");
        List<String> out = new ArrayList<>();
        if (raw == null || raw.trim().isEmpty()) {
            return out;
        }
        for (String part : raw.split("\\|")) {
            if (!part.trim().isEmpty()) {
                out.add(part.trim());
            }
        }
        return out;
    }

    public static void setClubs(Context c, int comp, List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (String n : names) {
            if (sb.length() > 0) {
                sb.append('|');
            }
            sb.append(n.replace("|", " ").trim());
        }
        p(c).edit().putString("sports_clubs_" + comp, sb.toString()).apply();
    }

    /** هل يُعرض هذا الدوري؟ */
    public static boolean compAllowed(Context c, int comp) {
        return isCompEnabled(c, comp);
    }

    /** هل يُعرض هذا الفريق ضمن الدوريات المختارة؟ */
    public static boolean teamAllowed(Context c, int comp, String home, String away) {
        List<String> chosen = clubs(c, comp);
        if (chosen.isEmpty()) {
            return true;
        }
        for (String name : chosen) {
            if (name.equalsIgnoreCase(home) || name.equalsIgnoreCase(away)) {
                return true;
            }
        }
        return false;
    }
}
