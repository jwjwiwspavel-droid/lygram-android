package org.telegram.ui;

import android.content.Context;
import android.os.Build;

import org.telegram.messenger.LugramConfig;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/**
 * Material 3 style customization for the Lugram client.
 *
 * The accent color is applied through Telegram's own theme accent system: Lugram keeps one
 * extra accent per theme and changes its color, so the standard accents stay untouched and
 * can be selected again in the usual appearance settings.
 */
public final class LugramTheme {

    /** Material 3 baseline accent colors offered in the settings. */
    public static final int[] PALETTE = {
            0xFF6750A4, // purple
            0xFF0B57D0, // blue
            0xFF00696C, // teal
            0xFF386A20, // green
            0xFF8B5000, // amber
            0xFFB3261E, // red
            0xFF984061  // rose
    };

    private LugramTheme() {
    }

    public static boolean isDynamicColorSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    /** The system (Material You) accent, or 0 when the device does not support it. */
    public static int getSystemAccent(Context context) {
        if (!isDynamicColorSupported()) {
            return 0;
        }
        final int res = Theme.isCurrentThemeDark()
                ? android.R.color.system_accent1_200
                : android.R.color.system_accent1_600;
        return context.getResources().getColor(res, null);
    }

    /** Applies the accent color to the current theme and rebuilds the visible screens. */
    public static void applyAccent(BaseFragment fragment, int color) {
        final Theme.ThemeInfo info = Theme.getActiveTheme();
        if (info == null || !info.hasAccentColors()) {
            return;
        }
        final LugramConfig config = LugramConfig.get();

        Theme.ThemeAccent accent = null;
        final int savedId = config.getAccentId(info.name);
        if (savedId != 0 && info.themeAccentsMap != null) {
            accent = info.themeAccentsMap.get(savedId);
        }
        if (accent == null) {
            accent = info.getAccent(true);
            if (accent == null) {
                return;
            }
            config.setAccentId(info.name, accent.id);
        } else if (info.currentAccentId != accent.id) {
            info.setCurrentAccentId(accent.id);
        }

        accent.accentColor = color;
        accent.accentColor2 = 0;
        // Let outgoing messages follow the accent too.
        accent.myMessagesAccentColor = 0;
        accent.myMessagesGradientAccentColor1 = 0;
        accent.myMessagesGradientAccentColor2 = 0;
        accent.myMessagesGradientAccentColor3 = 0;
        accent.myMessagesAnimated = false;

        config.setAccentColor(color);
        commit(fragment, info);
    }

    /** Goes back to the theme's default accent. */
    public static void resetAccent(BaseFragment fragment) {
        final Theme.ThemeInfo info = Theme.getActiveTheme();
        if (info == null || !info.hasAccentColors() || info.themeAccents == null) {
            return;
        }
        for (int i = 0; i < info.themeAccents.size(); i++) {
            final Theme.ThemeAccent accent = info.themeAccents.get(i);
            if (accent != null && accent.isDefault) {
                info.setCurrentAccentId(accent.id);
                break;
            }
        }
        LugramConfig.get().setAccentColor(0);
        commit(fragment, info);
    }

    /** Sets the corner radius of message bubbles according to the chosen corner style. */
    public static void applyCornerStyle(int style) {
        LugramConfig.get().setCornerStyle(style);
        final int radius = LugramConfig.get().getCornerRadiusDp();
        SharedConfig.bubbleRadius = radius;
        MessagesController.getGlobalMainSettings().edit().putInt("bubbleRadius", radius).apply();
    }

    private static void commit(BaseFragment fragment, Theme.ThemeInfo info) {
        Theme.saveThemeAccents(info, true, false, false, false);
        Theme.applyTheme(info, Theme.isCurrentThemeNight());
        if (fragment != null && fragment.getParentLayout() != null) {
            fragment.getParentLayout().rebuildAllFragmentViews(false, false);
        }
    }
}
