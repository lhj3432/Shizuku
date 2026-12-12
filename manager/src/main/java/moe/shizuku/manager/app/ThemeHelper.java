package moe.shizuku.manager.app;

import android.os.Build;

import moe.shizuku.manager.ShizukuSettings;

public class ThemeHelper {

    public static final String KEY_USE_SYSTEM_COLOR = "use_system_color";

    public static boolean isUsingSystemColor() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                && ShizukuSettings.getPreferences().getBoolean(KEY_USE_SYSTEM_COLOR, true);
    }
}
