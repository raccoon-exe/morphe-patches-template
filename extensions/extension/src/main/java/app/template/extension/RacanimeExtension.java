package app.template.extension;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("unused")
public class RacanimeExtension {
    private static final String PREFS_NAME = "fanui_prefs";
    private static final String KEY_FAN_UI = "fanui_enabled";

    private static volatile Context appContext;
    private static volatile boolean fanUiEnabled = false;
    private static volatile int toggleCounter = 0;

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
        java.util.Iterator<?> it = items.iterator();
        while (it.hasNext()) {
            Object item = it.next();
            if (item != null && "PointsGuide".equals(item.toString())) {
                it.remove();
            }
        }
    }

    public static void initFanUi(Context context) {
        if (context == null) {
            return;
        }
        appContext = context.getApplicationContext();
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        fanUiEnabled = prefs.getBoolean(KEY_FAN_UI, false);
    }

    public static boolean isFanUiEnabled() {
        return fanUiEnabled;
    }

    public static boolean toggleFanUi() {
        fanUiEnabled = !fanUiEnabled;
        toggleCounter++;
        Context ctx = appContext;
        if (ctx != null) {
            ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_FAN_UI, fanUiEnabled)
                .apply();
        }
        return fanUiEnabled;
    }

    public static String getFanUiTitle() {
        return "Netflix + Apple Glass UI";
    }

    public static String getFanUiStatusSubtitle() {
        return fanUiEnabled
            ? "ON \u2022 Netflix dark & Apple Glass translucent UI"
            : "OFF \u2022 Tap to enable Netflix + Apple Glass UI";
    }

    private static volatile Object firstSettingsIcon = null;

    public static boolean isPlaybackIcon(Object icon) {
        if (icon == null) {
            return false;
        }
        if (firstSettingsIcon == null) {
            firstSettingsIcon = icon;
        }
        return icon == firstSettingsIcon;
    }

    public static Object createClickHandler(String className) {
        try {
            Class<?> cls = Class.forName(className);
            return cls.getConstructor(Object.class, Object.class, int.class).newInstance(null, null, 5);
        } catch (Throwable t) {
            return null;
        }
    }

    public static void nudgeColorState(Object stateObj, boolean enabled) {
        if (stateObj == null) {
            return;
        }
        try {
            java.lang.reflect.Method getValue = stateObj.getClass().getMethod("getValue");
            java.lang.reflect.Method setValue = stateObj.getClass().getMethod("setValue", Object.class);
            Object currentBox = getValue.invoke(stateObj);
            if (currentBox != null) {
                long targetColor = enabled ? (0xFFE50914L << 32) : (4294710302L << 32);
                Object newBox = currentBox.getClass().getConstructor(long.class).newInstance(targetColor);
                setValue.invoke(stateObj, newBox);
            }
        } catch (Throwable ignored) {
        }
    }

    public static long getFanUiAccent() {
        // Netflix Red #FFE50914
        return 0xFFE50914L << 32;
    }

    public static long getFanUiBackground() {
        // Netflix Pure OLED Black #FF000000
        return 0xFF000000L << 32;
    }

    public static long getFanUiSurface() {
        // Apple Liquid Glass translucent surface #24FFFFFF
        return 0x24FFFFFFL << 32;
    }

    public static long getFanUiSurfaceElevated() {
        // Apple Liquid Glass elevated frosted surface #36FFFFFF
        return 0x36FFFFFFL << 32;
    }

    public static long getFanUiBorder() {
        // Apple Liquid Glass specular rim #66FFFFFF
        return 0x66FFFFFFL << 32;
    }

    public static long getFanUiDivider() {
        // Apple Liquid Glass subtle divider #33FFFFFF
        return 0x33FFFFFFL << 32;
    }

    public static long getFanUiTextPrimary() {
        return 0xFFFFFFFFL << 32;
    }

    public static long getFanUiTextSecondary() {
        return 0xFFD0D4E0L << 32;
    }

    public static long getFanUiTextMuted() {
        return 0xFF9AA0B0L << 32;
    }

    private static volatile Object cachedFanUiPalette = null;

    public static Object getFanUiPalette(Object originalPalette) {
        if (!fanUiEnabled || originalPalette == null) {
            return originalPalette;
        }
        if (cachedFanUiPalette != null) {
            return cachedFanUiPalette;
        }
        try {
            Class<?> cls = originalPalette.getClass();
            Object palette = cls.getConstructor(
                boolean.class,
                long.class, long.class, long.class, long.class, long.class,
                long.class, long.class, long.class, long.class, long.class, long.class
            ).newInstance(
                false,
                getFanUiBackground(),       // background: Netflix Pure OLED Black (#000000)
                0xFF07070AL << 32,          // MaterialTheme surface: Deep Cinema Black (#07070A)
                getFanUiSurfaceElevated(),  // surfaceVariant: Apple Liquid Glass (#36FFFFFF)
                getFanUiBorder(),           // border: Specular Glass Rim (#66FFFFFF)
                getFanUiSurfaceElevated(),  // elevated: Apple Liquid Glass (#36FFFFFF)
                getFanUiTextPrimary(),      // textPrimary: Crisp White
                getFanUiTextSecondary(),    // textSecondary: Silver
                getFanUiTextMuted(),        // textMuted: Muted Silver
                getFanUiDivider(),          // divider: Glass Divider
                getFanUiBackground(),       // dark/scrim: Black
                getFanUiAccent()            // accent: Netflix Red (#E50914)
            );
            cachedFanUiPalette = palette;
            return palette;
        } catch (Throwable t) {
            return originalPalette;
        }
    }
}
