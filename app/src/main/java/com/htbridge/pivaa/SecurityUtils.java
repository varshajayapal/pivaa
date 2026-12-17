package com.htbridge.pivaa;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static boolean isDeveloperOptionsEnabled(Context context) {
        ContentResolver resolver = context.getContentResolver();
        int devMode = Settings.Global.getInt(resolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
        int adbMode = Settings.Global.getInt(resolver, Settings.Global.ADB_ENABLED, 0);
        return devMode == 1 || adbMode == 1;
    }

    public static boolean isAdbEnabled(Context context) {
        return Settings.Global.getInt(
                context.getContentResolver(),
                Settings.Global.ADB_ENABLED,
                0
        ) == 1;
    }
}
