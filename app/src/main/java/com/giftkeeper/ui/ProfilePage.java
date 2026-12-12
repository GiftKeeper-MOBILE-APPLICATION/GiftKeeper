package com.giftkeeper.ui;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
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
    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private final Button[] tabs = new Button[2];
    private final ImageView[] markers = new ImageView[2];
    private final Rows rows = new Rows(true);
    private boolean showHistory;

    ProfilePage(Pages page, GiftRepository repository, String profileId, LinearLayout parent, Bundle state) {
        this.page = page;
        context = page.requireContext();
        this.repository = repository;
        showHistory = state != null && state.getBoolean("profileHistory");
        parent.setBackgroundColor(SURFACE);
        parent.addView(header(profileId));
        parent.addView(tabs());
        View divider = new View(context);
        divider.setBackgroundColor(ACCENT);
        parent.addView(divider, new LinearLayout.LayoutParams(-1, dp(context, 2)));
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
        cover.setPadding(dp(context, 8), 0, dp(context, 8), dp(context, 24));
        ImageView settings = iconButton(context, R.drawable.ic_settings, "设置", Color.TRANSPARENT,
                () -> page.host().feature(Pages.SETTINGS, 0));
        LinearLayout.LayoutParams settingsParams = (LinearLayout.LayoutParams) settings.getLayoutParams();
        settingsParams.gravity = Gravity.END;
        cover.addView(settings, settingsParams);

        LinearLayout profile = new LinearLayout(context);
        profile.setGravity(Gravity.CENTER_VERTICAL);
        profile.setPadding(dp(context, 16), 0, dp(context, 16), 0);
        TextView avatar = text(context, "我", 27, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(context, SURFACE, 46));
        profile.addView(avatar, new LinearLayout.LayoutParams(dp(context, 84), dp(context, 84)));

        LinearLayout identity = column(context);
        identity.setPadding(dp(context, 18), 0, 0, 0);
        add(identity, text(context, "本机用户", 25, true), 0);
        TextView uid = text(context, "UID  " + profileId, 14, false);
        uid.setTextColor(TEXT);
        add(identity, uid, 5);
        profile.addView(identity, new LinearLayout.LayoutParams(0, -2, 1));
        cover.addView(profile);
        return cover;
    }

    private View tabs() {
        LinearLayout bar = new LinearLayout(context);
        bar.setBackgroundColor(SURFACE);
        String[] titles = {"我的心愿单", "送礼记录"};
        for (int i = 0; i < titles.length; i++) {
            boolean history = i == 1;
            LinearLayout tab = column(context);
            tab.setGravity(Gravity.CENTER_HORIZONTAL);
            tabs[i] = button(context, titles[i], false, () -> selectTab(history));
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
            font(tabs[i], selected);
            markers[i].setVisibility(selected ? View.VISIBLE : View.INVISIBLE);
        }
        renderRows();
    }

    private void renderRows() {
        if (showHistory) {
            rows.submit(Collections.singletonList(new Row("暂无送礼记录", "", null)));
            return;
        }
        List<Row> items = new ArrayList<>();
        List<SavedPost> saved = repository.savedPosts().getValue();
        if (saved != null) {
            for (SavedPost entry : saved) {
                if (entry.collection != SavedPost.WISH) continue;
                DiscoveryCatalog.Post post = DiscoveryCatalog.find(entry.postId);
                if (post != null) items.add(new Row(post.title, post.details, () -> page.host().post(post.id)));
            }
        }
        List<ContactDetails> contacts = repository.contacts().getValue();
        if (contacts != null) {
            for (ContactDetails entry : contacts) {
                for (Wish wish : entry.wishes) {
                    if (wish.status == Wish.OPEN) items.add(new Row(wish.title, entry.contact.name,
                            () -> page.host().detail(entry.contact.contactId, true)));
                }
            }
        }
        if (items.isEmpty()) items.add(new Row("心愿单还是空的", "去发现看看", () -> page.host().tab(Pages.DISCOVER)));
        rows.submit(items);
    }
}
