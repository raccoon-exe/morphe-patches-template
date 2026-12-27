package app.template.extension;

import android.content.Context;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@SuppressWarnings("unused")
public class RacanimeExtension {
    private static volatile Context appContext;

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
