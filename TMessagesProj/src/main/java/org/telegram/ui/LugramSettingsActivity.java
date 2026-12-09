package org.telegram.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LugramConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Cells.TextCheckCell;

/**
 * Lugram client settings in a Material 3-inspired layout.
 *
 * Uses Telegram's existing theme colors and switch implementation so the
 * screen stays compatible with the app's theme system and minimum SDK.
 */
public class LugramSettingsActivity extends BaseFragment {

    private interface ToggleListener {
        void onChanged(boolean checked);
    }

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("Настройки Lugram");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        final int backgroundColor = Theme.getColor(Theme.key_windowBackgroundGray);
        final int surfaceColor = Theme.getColor(Theme.key_windowBackgroundWhite);
        final int primaryColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlueText);
        final int secondaryColor = Theme.getColor(Theme.key_windowBackgroundWhiteGrayText2);
        final int titleColor = Theme.getColor(Theme.key_windowBackgroundWhiteBlackText);
        final int dividerColor = ColorUtils.blendARGB(surfaceColor, secondaryColor, Theme.isCurrentThemeDark() ? 0.22f : 0.14f);
        final int heroColor = ColorUtils.blendARGB(surfaceColor, primaryColor, Theme.isCurrentThemeDark() ? 0.25f : 0.10f);

        FrameLayout root = new FrameLayout(context);
        root.setBackgroundColor(backgroundColor);
        fragmentView = root;

        ScrollView scrollView = new ScrollView(context);
        scrollView.setFillViewport(true);
        scrollView.setClipToPadding(false);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
        root.addView(scrollView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(AndroidUtilities.dp(20), AndroidUtilities.dp(18),
                AndroidUtilities.dp(20), AndroidUtilities.dp(28));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        // Intro card
        LinearLayout hero = new LinearLayout(context);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(AndroidUtilities.dp(22), AndroidUtilities.dp(22),
                AndroidUtilities.dp(22), AndroidUtilities.dp(22));
        hero.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(28), heroColor));
        hero.setClipToOutline(true);

        TextView eyebrow = createText(context, "LUGRAM  •  CLIENT", 12, primaryColor, true);
        eyebrow.setLetterSpacing(0.08f);
        hero.addView(eyebrow, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        TextView heroTitle = createText(context, "Настройки клиента", 23, titleColor, true);
        LinearLayout.LayoutParams heroTitleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        heroTitleParams.topMargin = AndroidUtilities.dp(9);
        hero.addView(heroTitle, heroTitleParams);

        TextView heroDescription = createText(
                context,
                "Настрой внешний вид и поведение Lugram под себя.",
                14,
                secondaryColor,
                false
        );
        heroDescription.setLineSpacing(AndroidUtilities.dp(2), 1f);
        LinearLayout.LayoutParams heroDescriptionParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        heroDescriptionParams.topMargin = AndroidUtilities.dp(6);
        hero.addView(heroDescription, heroDescriptionParams);

        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        heroParams.bottomMargin = AndroidUtilities.dp(8);
        content.addView(hero, heroParams);

        final LugramConfig config = LugramConfig.get();

        // Appearance section
        addSectionTitle(content, context, "Внешний вид", titleColor, 18);

        LinearLayout appearanceCard = createCard(context, surfaceColor);
        appearanceCard.addView(createToggle(
                context,
                "Значок Lugram",
                "Показывать фирменный значок Lugram в интерфейсе.",
                config.isBadgeShown(),
                checked -> config.setBadgeShown(checked)
        ));
        appearanceCard.addView(createDivider(context, dividerColor));
        appearanceCard.addView(createToggle(
                context,
                "Тёмная тема по умолчанию",
                "Использовать тёмное оформление как вариант по умолчанию.",
                config.isDarkByDefault(),
                checked -> config.setDarkByDefault(checked)
        ));
        content.addView(appearanceCard, matchWrap());

        // Comfort section
        addSectionTitle(content, context, "Комфорт", titleColor, 24);

        LinearLayout comfortCard = createCard(context, surfaceColor);
        comfortCard.addView(createToggle(
                context,
                "Скрывать рекламные баннеры",
                "Убирать рекламные и промо-баннеры из интерфейса Lugram.",
                config.isPromoHidden(),
                checked -> config.setPromoHidden(checked)
        ));
        content.addView(comfortCard, matchWrap());

        TextView footer = createText(
                context,
                "Настройки Lugram сохраняются отдельно от настроек Telegram.",
                12,
                secondaryColor,
                false
        );
        footer.setGravity(Gravity.CENTER);
        footer.setLineSpacing(AndroidUtilities.dp(2), 1f);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        footerParams.topMargin = AndroidUtilities.dp(22);
        footerParams.leftMargin = AndroidUtilities.dp(8);
        footerParams.rightMargin = AndroidUtilities.dp(8);
        content.addView(footer, footerParams);

        return fragmentView;
    }

    private TextView createText(Context context, String value, float size, int color, boolean medium) {
        TextView textView = new TextView(context);
        textView.setText(value);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size);
        textView.setTextColor(color);
        textView.setTypeface(Typeface.create(
                medium ? "sans-serif-medium" : "sans-serif",
                medium ? Typeface.NORMAL : Typeface.NORMAL
        ));
        textView.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        return textView;
    }

    private void addSectionTitle(LinearLayout parent, Context context, String value, int color, int topMargin) {
        TextView title = createText(context, value, 14, color, true);
        title.setPadding(AndroidUtilities.dp(4), 0, AndroidUtilities.dp(4), 0);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(32)
        );
        params.topMargin = AndroidUtilities.dp(topMargin);
        params.bottomMargin = AndroidUtilities.dp(7);
        parent.addView(title, params);
    }

    private LinearLayout createCard(Context context, int surfaceColor) {
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Theme.createRoundRectDrawable(AndroidUtilities.dp(24), surfaceColor));
        card.setClipToOutline(true);
        return card;
    }

    private TextCheckCell createToggle(
            Context context,
            String title,
            String description,
            boolean initialValue,
            ToggleListener listener
    ) {
        TextCheckCell cell = new TextCheckCell(context);
        cell.setTextAndValueAndCheck(title, description, initialValue, true, false);
        cell.getCheckBox().setColors(
                Theme.key_switchTrack,
                Theme.key_switchTrackChecked,
                Theme.key_windowBackgroundWhite,
                Theme.key_windowBackgroundWhite
        );
        cell.getCheckBox().setOnCheckedChangeListener((button, checked) -> listener.onChanged(checked));
        cell.setOnClickListener(v -> {
            boolean nextValue = !cell.getCheckBox().isChecked();
            cell.getCheckBox().setChecked(nextValue, true);
        });
        return cell;
    }

    private View createDivider(Context context, int color) {
        View divider = new View(context);
        divider.setBackgroundColor(color);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, AndroidUtilities.dp(1)
        );
        params.leftMargin = AndroidUtilities.dp(20);
        params.rightMargin = AndroidUtilities.dp(20);
        divider.setLayoutParams(params);
        return divider;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }
}
