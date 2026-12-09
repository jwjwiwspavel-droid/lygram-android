package org.telegram.ui;

import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;

import org.telegram.messenger.LocaleController;
import org.telegram.messenger.LugramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.TextCheckCell;

/**
 * Lugram client settings, shown in the main settings menu.
 * Values are stored in LugramConfig, separate from Telegram's own settings.
 */
public class LugramSettingsActivity extends BaseFragment {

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

        return fragmentView;
    }
}
