package com.giftkeeper.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.SavedPost;
import com.giftkeeper.data.GiftDatabase.Wish;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.domain.DiscoveryCatalog;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import static com.giftkeeper.ui.Ui.*;

final class ProfilePage {
    private static final int TITLE_SIZE = 32;
    private static final int SUBTITLE_SIZE = 24;
    private static final int TAB_TEXT_SIZE = 16;
    private static final int BODY_SIZE = 16;

    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private final Button[] tabs = new Button[2];
    private final ImageView[] markers = new ImageView[2];
    private final Rows rows = new Rows(true, SUBTITLE_SIZE, BODY_SIZE);
    private final TextView peopleValue;
    private final TextView wishesValue;
    private final TextView savedValue;
    private boolean showHistory;

    ProfilePage(Pages page, GiftRepository repository, String profileId, LinearLayout parent, Bundle state) {
        this.page = page;
        context = page.requireContext();
        this.repository = repository;
        showHistory = state != null && state.getBoolean("profileHistory");
        peopleValue = statisticValue();
        wishesValue = statisticValue();
        savedValue = statisticValue();
        parent.setBackgroundColor(SURFACE);
        parent.addView(header(profileId));
        parent.addView(tabs());
        View divider = new View(context);
        divider.setBackgroundColor(ACCENT);
        parent.addView(divider, new LinearLayout.LayoutParams(-1, dp(context, 2)));
        View shadow = new View(context);
        shadow.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x3098653A, 0x0098653A}));
        parent.addView(shadow, new LinearLayout.LayoutParams(-1, dp(context, 8)));
        parent.addView(list(context, rows), new LinearLayout.LayoutParams(-1, 0, 1));
        repository.savedPosts().observe(page.getViewLifecycleOwner(), saved -> renderRows());
        repository.contacts().observe(page.getViewLifecycleOwner(), contacts -> renderRows());
        selectTab(showHistory);
    }

    void save(Bundle state) {
        state.putBoolean("profileHistory", showHistory);
    }

    private View header(String profileId) {
        LinearLayout cover = column(context);
        cover.setBackgroundColor(ACCENT);
        cover.setPadding(dp(context, 18), dp(context, 10), dp(context, 18), dp(context, 18));

        FrameLayout top = new FrameLayout(context);
        LinearLayout profile = new LinearLayout(context);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        TextView avatar = text(context, "我", TITLE_SIZE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(context, SURFACE, 56));
        profile.addView(avatar, new LinearLayout.LayoutParams(dp(context, 112), dp(context, 112)));

        LinearLayout identity = column(context);
        add(identity, text(context, "本机用户", TITLE_SIZE, true), 0);
        add(identity, text(context, "档案编号 " + profileId, BODY_SIZE, false), 6);
        LinearLayout.LayoutParams identityParams = new LinearLayout.LayoutParams(0, -2, 1);
        identityParams.setMarginStart(dp(context, 16));
        profile.addView(identity, identityParams);
        FrameLayout.LayoutParams profileParams = new FrameLayout.LayoutParams(-1, -2);
        profileParams.topMargin = dp(context, 40);
        top.addView(profile, profileParams);

        ImageView settings = iconButton(context, R.drawable.ic_settings, "设置", SURFACE,
                () -> page.host().feature(Pages.SETTINGS, 0));
        top.addView(settings, new FrameLayout.LayoutParams(
                dp(context, 48), dp(context, 48), Gravity.TOP | Gravity.END));
        add(cover, top, 0);
        add(cover, statisticsCard(), 28);
        return cover;
    }

    private View statisticsCard() {
        LinearLayout card = new LinearLayout(context);
        card.setGravity(Gravity.CENTER_VERTICAL);
        surface(card, 16);
        addStatistic(card, peopleValue, "重要的人");
        addStatisticDivider(card);
        addStatistic(card, wishesValue, "进行中的心愿");
        addStatisticDivider(card);
        addStatistic(card, savedValue, "收藏的灵感");
        return card;
    }

    private void addStatistic(LinearLayout card, TextView value, String label) {
        LinearLayout block = column(context);
        TextView caption = text(context, label, BODY_SIZE, false);
        caption.setGravity(Gravity.CENTER);
        add(block, value, 0);
        add(block, caption, 3);
        card.addView(block, new LinearLayout.LayoutParams(0, -2, 1));
    }

    private void addStatisticDivider(LinearLayout card) {
        View divider = new View(context);
        divider.setBackgroundColor(YELLOW);
        card.addView(divider, new LinearLayout.LayoutParams(dp(context, 1), dp(context, 48)));
    }

    private TextView statisticValue() {
        TextView value = text(context, "0", SUBTITLE_SIZE, true);
        value.setGravity(Gravity.CENTER);
        value.setTextColor(INK_ORANGE);
        return value;
    }

    private View tabs() {
        LinearLayout bar = new LinearLayout(context);
        bar.setBackgroundColor(SURFACE);
        String[] titles = {"心愿与收藏", "往来历史"};
        for (int i = 0; i < titles.length; i++) {
            boolean history = i == 1;
            LinearLayout tab = column(context);
            tab.setGravity(Gravity.CENTER_HORIZONTAL);
            tabs[i] = button(context, titles[i], false, () -> selectTab(history));
            tabs[i].setTextSize(TAB_TEXT_SIZE);
            font(tabs[i], true);
            tabs[i].setBackground(ripple(context, Color.TRANSPARENT, 0));
            tab.addView(tabs[i], new LinearLayout.LayoutParams(-1, -2));
            markers[i] = new ImageView(context);
            markers[i].setImageResource(R.drawable.ic_profile_indicator);
            markers[i].setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            tab.addView(markers[i], new LinearLayout.LayoutParams(dp(context, 18), dp(context, 7)));
            bar.addView(tab, new LinearLayout.LayoutParams(0, -2, 1));
        }
        return bar;
    }

    private void selectTab(boolean history) {
        showHistory = history;
        for (int i = 0; i < tabs.length; i++) {
            boolean selected = i == (history ? 1 : 0);
            tabs[i].setSelected(selected);
            tabs[i].setTextColor(selected ? INK_ORANGE : TEXT);
            markers[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
        renderRows();
    }

    private void renderRows() {
        int wishCount = 0;
        int savedCount = 0;
        List<Row> items = new ArrayList<>();
        List<ContactDetails> contacts = repository.contacts().getValue();
        if (contacts != null) {
            for (ContactDetails entry : contacts) {
                for (Wish wish : entry.wishes) {
                    if (wish.status != Wish.OPEN) continue;
                    wishCount++;
                    items.add(new Row(wish.title, entry.contact.name + "的心愿",
                            () -> page.host().detail(entry.contact.contactId, true)));
                }
            }
        }
        List<SavedPost> saved = repository.savedPosts().getValue();
        if (saved != null) {
            for (SavedPost entry : saved) {
                if (entry.collection != SavedPost.WISH) continue;
                DiscoveryCatalog.Post post = DiscoveryCatalog.find(entry.postId);
                if (post == null) continue;
                savedCount++;
                items.add(new Row(post.title, post.details, () -> page.host().post(post.id)));
            }
        }

        peopleValue.setText(String.valueOf(contacts == null ? 0 : contacts.size()));
        wishesValue.setText(String.valueOf(wishCount));
        savedValue.setText(String.valueOf(savedCount));
        if (showHistory) {
            rows.submit(Collections.singletonList(new Row("", "暂无往来记录", null)));
        } else {
            if (items.isEmpty()) items.add(new Row("", "暂无心愿或收藏", null));
            rows.submit(items);
        }
    }
}
