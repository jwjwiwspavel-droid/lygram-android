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
    private static final String KEY_AVATAR_SHAPE = "avatar_shape";
    private static final String KEY_HIDDEN_TABS = "hidden_tabs";
    private static final String KEY_CORNER_STYLE = "corner_style";
    private static final String KEY_ACCENT_COLOR = "accent_color";
    private static final String KEY_ACCENT_ID_PREFIX = "accent_id_";

    /** Avatar shapes. The corner radius is a fraction of the avatar's smaller side. */
    public static final int SHAPE_CIRCLE = 0;
    public static final int SHAPE_SQUIRCLE = 1;
    public static final int SHAPE_ROUNDED_SQUARE = 2;
    public static final int SHAPE_SQUARE = 3;
    public static final int SHAPES_COUNT = 4;

    /** Corner styles for UI elements (message bubbles, cards, buttons). */
    public static final int CORNER_SHARP = 0;
    public static final int CORNER_MEDIUM = 1;
    public static final int CORNER_ROUND = 2;
    public static final int CORNERS_COUNT = 3;

    /**
     * Bottom tabs, by the order they are added to the bar:
     * 0 News, 1 Chats, 2 Contacts, 3 Settings, 4 Calls, 5 Profile.
     */
    public static final int TAB_NEWS = 0;
    public static final int TAB_CHATS = 1;
    public static final int TAB_CONTACTS = 2;
    public static final int TAB_SETTINGS = 3;
    public static final int TAB_CALLS = 4;
    public static final int TAB_PROFILE = 5;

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

    /** One of the SHAPE_* constants. */
    public int getAvatarShape() {
        final int value = prefs.getInt(KEY_AVATAR_SHAPE, SHAPE_CIRCLE);
        return value >= 0 && value < SHAPES_COUNT ? value : SHAPE_CIRCLE;
    }

    public void setAvatarShape(int shape) {
        prefs.edit().putInt(KEY_AVATAR_SHAPE, shape).apply();
    }

    /** The corner radius of an avatar as a fraction of its smaller side; 0.5 is a circle. */
    public float getAvatarCornerFraction() {
        switch (getAvatarShape()) {
            case SHAPE_SQUIRCLE:
                return 0.34f;
            case SHAPE_ROUNDED_SQUARE:
                return 0.18f;
            case SHAPE_SQUARE:
                return 0f;
            case SHAPE_CIRCLE:
            default:
                return 0.5f;
        }
    }

    /** One of the CORNER_* constants. */
    public int getCornerStyle() {
        final int value = prefs.getInt(KEY_CORNER_STYLE, CORNER_ROUND);
        return value >= 0 && value < CORNERS_COUNT ? value : CORNER_ROUND;
    }

    public void setCornerStyle(int style) {
        prefs.edit().putInt(KEY_CORNER_STYLE, style).apply();
    }

    /** Corner radius for UI elements in dp, according to the chosen corner style. */
    public int getCornerRadiusDp() {
        switch (getCornerStyle()) {
            case CORNER_SHARP:
                return 3;
            case CORNER_MEDIUM:
                return 10;
            case CORNER_ROUND:
            default:
                return 17;
        }
    }

    /** The accent color chosen in Lugram settings, or 0 when none was chosen. */
    public int getAccentColor() {
        return prefs.getInt(KEY_ACCENT_COLOR, 0);
    }

    public void setAccentColor(int color) {
        prefs.edit().putInt(KEY_ACCENT_COLOR, color).apply();
    }

    /** Id of the theme accent that Lugram created for the given theme, or 0. */
    public int getAccentId(String themeName) {
        return prefs.getInt(KEY_ACCENT_ID_PREFIX + themeName, 0);
    }

    public void setAccentId(String themeName, int id) {
        prefs.edit().putInt(KEY_ACCENT_ID_PREFIX + themeName, id).apply();
    }

    /** Only News, Contacts and Calls can be hidden: Chats, Settings and Profile always stay. */
    public static boolean canHideTab(int tab) {
        return tab == TAB_NEWS || tab == TAB_CONTACTS || tab == TAB_CALLS;
    }

    public boolean isTabHidden(int tab) {
        return canHideTab(tab) && (prefs.getInt(KEY_HIDDEN_TABS, 0) & (1 << tab)) != 0;
    }

    public void setTabHidden(int tab, boolean hidden) {
        if (!canHideTab(tab)) {
            return;
        }
        int mask = prefs.getInt(KEY_HIDDEN_TABS, 0);
        mask = hidden ? (mask | (1 << tab)) : (mask & ~(1 << tab));
        prefs.edit().putInt(KEY_HIDDEN_TABS, mask).apply();
    }
}
