package app.template.extension;

import android.content.Context;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public class RacanimeExtension {
    private static volatile Context appContext;
    private static volatile String currentTrack = "sub";
    private static volatile String formatMethodName = "a";
    private static volatile String formatLangField = "b";
    private static volatile String formatLabelField = "d";

    public static void setCurrentTrack(String track) {
        if (track != null && !track.isEmpty()) {
            currentTrack = track.toLowerCase(Locale.US);
        }
    }

    public static String getPreferredAudioLang(String original) {
        if ("dub".equals(currentTrack)) {
            return "en";
        }
        if ("sub".equals(currentTrack)) {
            return "ja";
        }
        return original;
    }

    public static String getPreferredSubLang(String original) {
        if ("dub".equals(currentTrack)) {
            return "off";
        }
        if ("sub".equals(currentTrack)) {
            return "en";
        }
        return original;
    }

    public static boolean shouldDisableSubtitlesInitially(boolean original) {
        return "dub".equals(currentTrack) || original;
    }

    public static void configureTrackFields(String fmtMethod, String langField, String labelField) {
        if (fmtMethod != null) formatMethodName = fmtMethod;
        if (langField != null) formatLangField = langField;
        if (labelField != null) formatLabelField = labelField;
    }

    public static Integer findPreferredTrackOrNull(ArrayList<?> trackPairs, String targetLang) {
        return matchFlexibleTrack(null, trackPairs, targetLang);
    }

    public static Integer matchFlexibleTrack(Integer originalResult, ArrayList<?> trackPairs, String targetLang) {
        if (originalResult != null || trackPairs == null || targetLang == null) {
            return originalResult;
        }
        boolean wantJa = "ja".equalsIgnoreCase(targetLang);
        boolean wantEn = "en".equalsIgnoreCase(targetLang);
        if (!wantJa && !wantEn) {
            return null;
        }
        try {
            for (int i = 0; i < trackPairs.size(); i++) {
                Object pair = trackPairs.get(i);
                if (pair == null) continue;
                Field[] pairFields = pair.getClass().getDeclaredFields();
                Object group = null;
                int trackIdx = 0;
                for (Field pf : pairFields) {
                    pf.setAccessible(true);
                    Object v = pf.get(pair);
                    if (v instanceof Integer && !(v.getClass().getName().contains("Track"))) {
                        trackIdx = ((Integer) v).intValue();
                    } else if (v != null && group == null) {
                        group = v;
                    }
                }
                if (group == null) continue;
                Method m = group.getClass().getMethod(formatMethodName, int.class);
                Object fmt = m.invoke(group, trackIdx);
                if (fmt == null) continue;

                String lang = getStringField(fmt, formatLangField);
                String label = getStringField(fmt, formatLabelField);
                String lLang = lang != null ? lang.toLowerCase(Locale.US) : "";
                String lLabel = label != null ? label.toLowerCase(Locale.US) : "";

                if (wantJa && (lLang.startsWith("ja") || lLang.startsWith("jp") || lLabel.contains("japan") || lLabel.contains("jpn") || lLabel.contains("orig"))) {
                    return Integer.valueOf(i);
                }
                if (wantEn && (lLang.startsWith("en") || lLabel.contains("english") || lLabel.contains("eng"))) {
                    return Integer.valueOf(i);
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static String getStringField(Object obj, String fieldName) {
        try {
            Field f = obj.getClass().getField(fieldName);
            Object v = f.get(obj);
            return v instanceof String ? (String) v : null;
        } catch (Throwable t) {
            return null;
        }
    }

    public static void init(Context context) {
        if (context != null) {
            appContext = context.getApplicationContext();
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static List<Object> filterCommunityTab(List<?> tabs) {
        ArrayList<Object> result = new ArrayList<>();
        if (tabs == null) {
            return result;
        }
        for (Object tab : tabs) {
            if (tab != null && !"Community".equals(tab.toString())) {
                result.add(tab);
            }
        }
        return result;
    }

    public static boolean isNotPointsGuide(Object item) {
        return item != null && !"PointsGuide".equals(item.toString());
    }

    public static void removePointsGuide(List<?> items) {
        if (items == null) {
            return;
        }
        Iterator<?> it = items.iterator();
        while (it.hasNext()) {
            Object item = it.next();
            if (item != null && "PointsGuide".equals(item.toString())) {
                it.remove();
            }
        }
    }
}
