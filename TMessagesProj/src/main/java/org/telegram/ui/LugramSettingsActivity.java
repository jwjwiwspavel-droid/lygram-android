package org.telegram.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LugramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextSettingsCell;

/**
 * Lugram client settings, shown in the main settings menu.
 * Values are stored in LugramConfig, separate from Telegram's own settings.
 *
 * Organised in sections, like other Telegram clients: the main page links to
 * Appearance, Bottom bar and General.
 */
public class LugramSettingsActivity extends BaseFragment {

    public static final int PAGE_MAIN = 0;
    public static final int PAGE_APPEARANCE = 1;
    public static final int PAGE_TABS = 2;
    public static final int PAGE_GENERAL = 3;

    private static final String[] SHAPE_NAMES = {
            "Круг",
            "Сквиркл",
            "Скруглённый квадрат",
            "Квадрат"
    };

    private static final String[] CORNER_NAMES = {
            "Острые углы",
            "Средние скругления",
            "Сильные скругления"
    };

    private interface IntCallback {
        void run(int value);
    }

    private final int page;

    public LugramSettingsActivity() {
        this(PAGE_MAIN);
    }

    public LugramSettingsActivity(int page) {
        this.page = page;
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle(getPageTitle());
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
        frameLayout.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
        fragmentView = frameLayout;

        ScrollView scrollView = new ScrollView(context);
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(column, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT));
        frameLayout.addView(scrollView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));

        final LugramConfig config = LugramConfig.get();
        switch (page) {
            case PAGE_APPEARANCE:
                buildAppearance(context, column, config);
                break;
            case PAGE_TABS:
                buildTabs(context, column, config);
                break;
            case PAGE_GENERAL:
                buildGeneral(context, column, config);
                break;
            case PAGE_MAIN:
            default:
                buildMain(context, column);
                break;
        }
        return fragmentView;
    }

    private String getPageTitle() {
        switch (page) {
            case PAGE_APPEARANCE:
                return "Внешний вид";
            case PAGE_TABS:
                return "Нижняя панель";
            case PAGE_GENERAL:
                return "Общие";
            case PAGE_MAIN:
            default:
                return "Луграм";
        }
    }

    // ---------------------------------------------------------------- pages

    private void buildMain(Context context, LinearLayout column) {
        addNav(context, column, "Внешний вид", "Цвет, аватарки, скругления", true,
                () -> presentFragment(new LugramSettingsActivity(PAGE_APPEARANCE)));
        addNav(context, column, "Нижняя панель", "Скрыть вкладки", true,
                () -> presentFragment(new LugramSettingsActivity(PAGE_TABS)));
        addNav(context, column, "Общие", "Баннеры, значок, тема", false,
                () -> presentFragment(new LugramSettingsActivity(PAGE_GENERAL)));
    }

    private void buildAppearance(Context context, LinearLayout column, LugramConfig config) {
        addHeader(context, column, "Акцентный цвет");
        column.addView(createColorRow(context, config));
        if (LugramTheme.isDynamicColorSupported()) {
            addNav(context, column, "Цвет из обоев (Material You)", null, true,
                    () -> LugramTheme.applyAccent(this, LugramTheme.getSystemAccent(context)));
        }
        addNav(context, column, "Сбросить цвет", null, false,
                () -> LugramTheme.resetAccent(this));

        addHeader(context, column, "Форма аватарок");
        addChoices(context, column, SHAPE_NAMES, config.getAvatarShape(), shape -> config.setAvatarShape(shape));

        addHeader(context, column, "Скругления пузырей сообщений");
        addChoices(context, column, CORNER_NAMES, config.getCornerStyle(), style -> LugramTheme.applyCornerStyle(style));
    }

    private void buildTabs(Context context, LinearLayout column, LugramConfig config) {
        addHeader(context, column, "Вкладки (изменения после перезапуска)");
        addTabToggle(context, column, config, LugramConfig.TAB_NEWS, "Показывать «Новости»", true);
        addTabToggle(context, column, config, LugramConfig.TAB_CONTACTS, "Показывать «Контакты»", true);
        addTabToggle(context, column, config, LugramConfig.TAB_CALLS, "Показывать «Звонки»", false);
    }

    private void buildGeneral(Context context, LinearLayout column, LugramConfig config) {
        addHeader(context, column, "Общие");

        final TextCheckCell hidePromo = new TextCheckCell(context);
        hidePromo.setTextAndCheck("Скрывать рекламу и баннеры Premium", config.isPromoHidden(), true);
        hidePromo.setOnClickListener(v -> {
            boolean value = !config.isPromoHidden();
            config.setPromoHidden(value);
            hidePromo.setChecked(value);
        });
        column.addView(hidePromo);

        final TextCheckCell showBadge = new TextCheckCell(context);
        showBadge.setTextAndCheck("Показывать значок «Луграм»", config.isBadgeShown(), true);
        showBadge.setOnClickListener(v -> {
            boolean value = !config.isBadgeShown();
            config.setBadgeShown(value);
            showBadge.setChecked(value);
        });
        column.addView(showBadge);

        final TextCheckCell darkDefault = new TextCheckCell(context);
        darkDefault.setTextAndCheck("Тёмная тема по умолчанию", config.isDarkByDefault(), false);
        darkDefault.setOnClickListener(v -> {
            boolean value = !config.isDarkByDefault();
            config.setDarkByDefault(value);
            darkDefault.setChecked(value);
        });
        column.addView(darkDefault);
    }

    // -------------------------------------------------------------- helpers

    private void addHeader(Context context, LinearLayout column, String text) {
        HeaderCell header = new HeaderCell(context);
        header.setText(text);
        column.addView(header);
    }

    private void addNav(Context context, LinearLayout column, String title, String value,
                        boolean divider, Runnable onClick) {
        TextSettingsCell cell = new TextSettingsCell(context);
        if (value == null) {
            cell.setText(title, divider);
        } else {
            cell.setTextAndValue(title, value, divider);
        }
        cell.setOnClickListener(v -> onClick.run());
        column.addView(cell);
    }

    /** A single choice among several, shown as radio-style rows. */
    private void addChoices(Context context, LinearLayout column, String[] names, int selected, IntCallback onChoose) {
        final TextCheckCell[] cells = new TextCheckCell[names.length];
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            TextCheckCell cell = new TextCheckCell(context);
            cell.setTextAndCheck(names[i], index == selected, i < names.length - 1);
            cell.setOnClickListener(v -> {
                onChoose.run(index);
                for (int j = 0; j < cells.length; j++) {
                    cells[j].setChecked(j == index);
                }
            });
            cells[i] = cell;
            column.addView(cell);
        }
    }

    private void addTabToggle(Context context, LinearLayout column, LugramConfig config,
                              int tab, String title, boolean divider) {
        final TextCheckCell cell = new TextCheckCell(context);
        cell.setTextAndCheck(title, !config.isTabHidden(tab), divider);
        cell.setOnClickListener(v -> {
            boolean wasHidden = config.isTabHidden(tab);
            config.setTabHidden(tab, !wasHidden);
            cell.setChecked(wasHidden);
        });
        column.addView(cell);
    }

    /** A row of round color swatches with Material 3 baseline accents. */
    private View createColorRow(Context context, LugramConfig config) {
        HorizontalScrollView scroll = new HorizontalScrollView(context);
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));

        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(AndroidUtilities.dp(12), AndroidUtilities.dp(8), AndroidUtilities.dp(12), AndroidUtilities.dp(12));
        scroll.addView(row, new HorizontalScrollView.LayoutParams(
                HorizontalScrollView.LayoutParams.WRAP_CONTENT,
                HorizontalScrollView.LayoutParams.WRAP_CONTENT));

        final int current = config.getAccentColor();
        for (int i = 0; i < LugramTheme.PALETTE.length; i++) {
            final int color = LugramTheme.PALETTE[i];
            View swatch = new View(context);
            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(color);
            if (color == current) {
                drawable.setStroke(AndroidUtilities.dp(3), Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            }
            swatch.setBackground(drawable);
            swatch.setOnClickListener(v -> LugramTheme.applyAccent(this, color));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    AndroidUtilities.dp(44), AndroidUtilities.dp(44));
            params.setMargins(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), 0);
            row.addView(swatch, params);
        }
        return scroll;
    }
}
