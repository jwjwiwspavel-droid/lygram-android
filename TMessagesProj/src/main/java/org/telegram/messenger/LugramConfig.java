package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Settings specific to the Lugram client.
 * Stored in their own SharedPreferences file, separate from Telegram's
 * own configuration, so the two never overwrite each other.
 */
public final class LugramConfig {

    private static final String PREFS_NAME = "lugram_config";

    private static final String KEY_HIDE_PROMO = "hide_promo";
    private static final String KEY_SHOW_BADGE = "show_badge";
    private static final String KEY_DARK_BY_DEFAULT = "dark_by_default";

    private static volatile LugramConfig instance;

    private final SharedPreferences prefs;

    private LugramConfig(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static LugramConfig get() {
        if (instance == null) {
            synchronized (LugramConfig.class) {
                if (instance == null) {
                    instance = new LugramConfig(ApplicationLoader.applicationContext);
                }
            }
        }
        return instance;
    }

    /** Hide Premium and sponsored promo banners. */
    public boolean isPromoHidden() {
        return prefs.getBoolean(KEY_HIDE_PROMO, false);
    }

    public void setPromoHidden(boolean value) {
        prefs.edit().putBoolean(KEY_HIDE_PROMO, value).apply();
    }

    /** Show the Lugram badge in the main header. */
    public boolean isBadgeShown() {
        return prefs.getBoolean(KEY_SHOW_BADGE, true);
    }

    public void setBadgeShown(boolean value) {
        prefs.edit().putBoolean(KEY_SHOW_BADGE, value).apply();
    }

    /** Use dark theme by default on first launch. */
    public boolean isDarkByDefault() {
        return prefs.getBoolean(KEY_DARK_BY_DEFAULT, false);
    }

    public void setDarkByDefault(boolean value) {
        prefs.edit().putBoolean(KEY_DARK_BY_DEFAULT, value).apply();
    }
}
