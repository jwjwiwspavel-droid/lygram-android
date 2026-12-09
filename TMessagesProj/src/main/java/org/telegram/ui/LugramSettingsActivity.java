package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import org.telegram.messenger.LugramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;

/**
 * Lugram client settings, shown in the main settings menu.
 * Values are stored in LugramConfig, separate from Telegram's own settings.
 */
public class LugramSettingsActivity extends BaseFragment {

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

    private final TextCheckCell[] shapeCells = new TextCheckCell[LugramConfig.SHAPES_COUNT];
    private final TextCheckCell[] cornerCells = new TextCheckCell[LugramConfig.CORNERS_COUNT];

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Луграм");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        FrameLayout frameLayout = new FrameLayout(context);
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

        // Avatar shape: a single choice among four, shown as radio-style rows.
        HeaderCell shapeHeader = new HeaderCell(context);
        shapeHeader.setText("Форма аватарок");
        column.addView(shapeHeader);

        final int currentShape = config.getAvatarShape();
        for (int i = 0; i < LugramConfig.SHAPES_COUNT; i++) {
            final int shape = i;
            TextCheckCell cell = new TextCheckCell(context);
            cell.setTextAndCheck(SHAPE_NAMES[i], shape == currentShape, i < LugramConfig.SHAPES_COUNT - 1);
            cell.setOnClickListener(v -> {
                config.setAvatarShape(shape);
                updateChoice(shapeCells, shape);
            });
            shapeCells[i] = cell;
            column.addView(cell);
        }

        // Corner style for UI elements: also a single choice.
        HeaderCell cornerHeader = new HeaderCell(context);
        cornerHeader.setText("Скругления элементов");
        column.addView(cornerHeader);

        final int currentCorner = config.getCornerStyle();
        for (int i = 0; i < LugramConfig.CORNERS_COUNT; i++) {
            final int corner = i;
            TextCheckCell cell = new TextCheckCell(context);
            cell.setTextAndCheck(CORNER_NAMES[i], corner == currentCorner, i < LugramConfig.CORNERS_COUNT - 1);
            cell.setOnClickListener(v -> {
                config.setCornerStyle(corner);
                updateChoice(cornerCells, corner);
            });
            cornerCells[i] = cell;
            column.addView(cell);
        }

        // Bottom bar: News, Contacts and Calls can be hidden; the rest always stay.
        HeaderCell tabsHeader = new HeaderCell(context);
        tabsHeader.setText("Нижняя панель");
        column.addView(tabsHeader);

        addTabToggle(context, column, config, LugramConfig.TAB_NEWS, "Показывать «Новости»", true);
        addTabToggle(context, column, config, LugramConfig.TAB_CONTACTS, "Показывать «Контакты»", true);
        addTabToggle(context, column, config, LugramConfig.TAB_CALLS, "Показывать «Звонки»", false);

        return fragmentView;
    }

    private static void updateChoice(TextCheckCell[] cells, int selected) {
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != null) {
                cells[i].setChecked(i == selected);
            }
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
}
