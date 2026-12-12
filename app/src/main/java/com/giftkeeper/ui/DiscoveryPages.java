package com.giftkeeper.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.giftkeeper.data.GiftDatabase.Contact;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.SavedPost;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.domain.DiscoveryCatalog;
import com.giftkeeper.domain.DiscoveryCatalog.Post;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.giftkeeper.ui.Ui.*;

final class DiscoveryPages {
    private static final int[] COVER_HEIGHTS = {168, 124, 153, 150, 130, 178, 140, 160, 128, 156};
    private static final int[] COVER_TINTS = {
            0xFFF2DFC6, 0xFFFFD6A4, 0xFFF6E3D0, 0xFFEFE0D8,
            0xFFF3E6C8, 0xFFEAD9C2, 0xFFF2DFC6, 0xFFFFD6A4, 0xFFF6E3D0, 0xFFEFE0D8};
    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private int category;
    private String query = "";
    private List<ContactDetails> contacts = new ArrayList<>();
    private FeedAdapter adapter;
    private TextView emptyView;

    DiscoveryPages(Pages page, GiftRepository repository, Bundle state) {
        this.page = page;
        this.context = page.requireContext();
        this.repository = repository;
        if (state != null) {
            query = state.getString("search", "");
            category = state.getInt("category");
        }
    }

    void save(Bundle state) {
        state.putString("search", query);
        state.putInt("category", category);
    }

    void feed(LinearLayout parent) {
        LinearLayout controls = column(context);
        int inset = dp(context, 18);
        controls.setPadding(inset, 0, inset, 0);
        parent.addView(controls);
        EditText search = new EditText(context);
        search.setSingleLine(true);
        search.setHint("搜索礼物或手作教程");
        search.setContentDescription("搜索礼物或手作教程");
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setTextSize(15);
        search.setText(query);
        search.setMinHeight(dp(context, 48));
        search.setBackground(round(context, SURFACE, 26));
        search.setPadding(dp(context, 17), 0, dp(context, 17), 0);
        font(search, false);
        add(controls, search, 0);
        controls.setFocusableInTouchMode(true);
        search.requestFocus();
        search.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            if (android.os.Build.VERSION.SDK_INT >= 30 && search.getWindowInsetsController() != null) {
                search.getWindowInsetsController().hide(WindowInsets.Type.ime());
            } else {
                context.getSystemService(android.view.inputmethod.InputMethodManager.class)
                        .hideSoftInputFromWindow(search.getWindowToken(), 0);
            }
            search.clearFocus();
            return true;
        });
        LinearLayout tabs = new LinearLayout(context);
        add(controls, tabs, 10);
        Button[] filters = new Button[3];
        emptyView = text(context, "没有找到相关内容，换个词试试", 16, false);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setVisibility(View.GONE);
        parent.addView(emptyView, new LinearLayout.LayoutParams(-1, 0, 1));
        RecyclerView grid = new RecyclerView(context);
        grid.setLayoutManager(new StaggeredGridLayoutManager(2, RecyclerView.VERTICAL));
        grid.setPadding(dp(context, 13), dp(context, 8), dp(context, 13), dp(context, 15));
        grid.setClipToPadding(false);
        adapter = new FeedAdapter();
        grid.setAdapter(adapter);
        parent.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        Runnable refresh = this::refresh;
        String[] labels = {"全部", "礼物推荐", "手作教程"};
        for (int i = 0; i < labels.length; i++) {
            int index = i;
            filters[i] = button(context, labels[i], category == i, () -> {
                category = index;
                select(filters, category);
                refresh.run();
            });
            addChoice(tabs, filters[i], i);
        }
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                query = text.toString();
                refresh.run();
            }
            @Override public void afterTextChanged(Editable text) {}
        });
        repository.contacts().observe(page.getViewLifecycleOwner(), rows -> {
            contacts = rows == null ? new ArrayList<>() : rows;
            refresh.run();
        });
        refresh.run();
    }

    private void refresh() {
        List<Post> visible = new ArrayList<>();
        String[] terms = DiscoveryCatalog.keywords(query);
        for (Post post : DiscoveryCatalog.POSTS) {
            if (category == 1 && post.tutorial || category == 2 && !post.tutorial) continue;
            if (post.matches(terms)) visible.add(post);
        }
        Map<String, List<String>> matches = new HashMap<>();
        for (Post post : visible) matches.put(post.id, matchNames(post, 2));
        adapter.show(visible, matches);
        emptyView.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private List<String> matchNames(Post post, int limit) {
        List<String> out = new ArrayList<>();
        for (ContactDetails row : contacts) {
            Contact c = row.contact;
            String hay = (c.relationship + " " + c.note + " " + c.interests + " "
                    + c.zodiac + " " + c.mbti).toLowerCase();
            for (String kw : post.audience) {
                if (hay.contains(kw.toLowerCase())) {
                    out.add(c.name);
                    break;
                }
            }
            if (out.size() >= limit) break;
        }
        return out;
    }

    void post(LinearLayout content, Post post) {
        if (post == null) {
            add(content, text(context, "这条内容已下架", 16, true), 0);
            return;
        }
        // 封面
        TextView hero = coverTile(post, 208, 24);
        add(content, hero, 0);
        // 类别 + 价格
        LinearLayout meta = new LinearLayout(context);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        TextView categoryPill = pill(post.tutorial ? "手作教程" : "礼物推荐", true);
        meta.addView(categoryPill, new LinearLayout.LayoutParams(-2, -2));
        TextView price = text(context, post.priceHint, 13, false);
        LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(-2, -2);
        priceParams.setMarginStart(dp(context, 10));
        meta.addView(price, priceParams);
        add(content, meta, 14);
        add(content, text(context, post.title, 24, true), 8);
        add(content, text(context, "适合：" + post.occasion, 14, false), 6);
        add(content, text(context, post.details, 16, false), 14);

        // 画像匹配
        List<String> liked = matchNames(post, 99);
        LinearLayout matchCard = column(context);
        surface(matchCard, 16);
        add(matchCard, text(context, "谁可能会喜欢", 16, true), 0);
        if (liked.isEmpty()) {
            add(matchCard, text(context, "通讯录里还没有和这件礼物对上的画像。去联系人页补一笔兴趣或备注，这里就会出现人选。", 14, false), 6);
        } else {
            for (String name : liked) {
                add(matchCard, text(context, "👤 " + name, 15, false), 6);
            }
        }
        add(content, matchCard, 18);

        // 标签
        add(content, text(context, "标签", 16, true), 16);
        HorizontalScrollView tagScroll = new HorizontalScrollView(context);
        tagScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout tags = wrapRow();
        for (String tag : post.tags) tags.addView(chip("#" + tag, false));
        tagScroll.addView(tags);
        add(content, tagScroll, 8);

        Button wish = button(context, "加入我的心愿单", true, () -> toggleWish(post));
        wish.setEnabled(false);
        add(content, wish, 22);
        LinearLayout actions = new LinearLayout(context);
        addChoice(actions, button(context, "送给……", false, () -> page.host().chooseRecipient(post.id)), 0);
        addChoice(actions, button(context, "分享……", false, () -> share(post)), 1);
        add(content, actions, 8);
        repository.savedPosts().observe(page.getViewLifecycleOwner(), rows -> {
            wish.setText(isWished(post, rows) ? "移出我的心愿单" : "加入我的心愿单");
            wish.setEnabled(true);
        });
    }

    private void share(Post post) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, post.title)
                .putExtra(Intent.EXTRA_TEXT, post.title + "\n\n" + post.details
                        + "\n\n标签：" + String.join(" / ", post.tags));
        page.startActivity(Intent.createChooser(send, "分享礼物"));
    }

    private boolean isWished(Post post, List<SavedPost> saved) {
        if (saved == null) return false;
        for (SavedPost item : saved) {
            if (item.collection == SavedPost.WISH && item.postId.equals(post.id)) return true;
        }
        return false;
    }

    private void toggleWish(Post post) {
        boolean add = !isWished(post, repository.savedPosts().getValue());
        repository.setPostSaved(post.id, SavedPost.WISH, add, status -> {
            if (!page.isAdded() || page.getView() == null) return;
            page.toast(status == GiftRepository.SaveStatus.SAVED
                    ? (add ? "已加入心愿单" : "已移出心愿单") : "保存失败，请重试");
        });
    }

    private void addChoice(LinearLayout row, Button button, int position) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        button.setPadding(dp(context, 6), button.getPaddingTop(), dp(context, 6), button.getPaddingBottom());
        if (position != 0) params.setMarginStart(dp(context, 7));
        row.addView(button, params);
    }

    private static void select(Button[] choices, int selected) {
        for (int i = 0; i < choices.length; i++) {
            choices[i].setSelected(i == selected);
            tint(choices[i], i == selected);
            font(choices[i], i == selected);
        }
    }

    private TextView coverTile(Post post, int height, int radius) {
        return plainTile(post.emoji, (post.number - 1) % COVER_TINTS.length, height, radius);
    }

    private TextView plainTile(String emoji, int tintIndex, int height, int radius) {
        TextView photo = text(context, emoji == null ? "🎁" : emoji, 40, true);
        photo.setGravity(Gravity.CENTER);
        photo.setBackground(round(context, COVER_TINTS[tintIndex % COVER_TINTS.length], radius));
        photo.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(context, height)));
        return photo;
    }

    private TextView pill(String label, boolean solid) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextSize(12);
        chip.setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4));
        chip.setTextColor(INK_ORANGE);
        chip.setBackground(round(context, solid ? YELLOW : LINEN, 10));
        return chip;
    }

    private TextView chip(String label, boolean solid) {
        TextView chip = new TextView(context);
        chip.setText(label);
        chip.setTextSize(12);
        chip.setPadding(dp(context, 10), dp(context, 5), dp(context, 10), dp(context, 5));
        chip.setTextColor(INK_ORANGE);
        chip.setBackground(round(context, solid ? YELLOW : LINEN, 10));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.setMarginEnd(dp(context, 8));
        p.bottomMargin = dp(context, 6);
        chip.setLayoutParams(p);
        return chip;
    }

    private LinearLayout wrapRow() {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        return row;
    }

    private final class FeedAdapter extends RecyclerView.Adapter<FeedHolder> {
        private List<Post> posts = new ArrayList<>();
        private Map<String, List<String>> matches = new HashMap<>();
        private RecyclerView recycler;

        void show(List<Post> posts, Map<String, List<String>> matches) {
            this.posts = posts;
            this.matches = matches;
            notifyDataSetChanged();
        }

        RecyclerView recycler() { return recycler; }

        @NonNull @Override public FeedHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            FeedHolder holder = new FeedHolder();
            recycler = (RecyclerView) parent;
            return holder;
        }

        @Override public void onBindViewHolder(@NonNull FeedHolder holder, int position) {
            Post post = posts.get(position);
            ViewGroup.LayoutParams params = holder.photo.getLayoutParams();
            params.height = dp(context, COVER_HEIGHTS[(post.number - 1) % COVER_HEIGHTS.length]);
            holder.photo.setLayoutParams(params);
            holder.photo.setText(post.emoji);
            holder.photo.setBackground(round(context,
                    COVER_TINTS[(post.number - 1) % COVER_TINTS.length], 18));
            holder.category.setText(post.tutorial ? "手作教程" : "礼物推荐");
            holder.title.setText(post.title);
            holder.caption.setText(post.details);
            List<String> liked = matches.get(post.id);
            if (liked != null && !liked.isEmpty()) {
                holder.match.setVisibility(View.VISIBLE);
                holder.match.setText("👤 " + String.join("、", liked) + " 可能会喜欢");
            } else {
                holder.match.setVisibility(View.GONE);
            }
            holder.tags.removeAllViews();
            int shown = 0;
            for (String tag : post.tags) {
                if (shown >= 2) break;
                holder.tags.addView(chip("#" + tag, false));
                shown++;
            }
            holder.itemView.setOnClickListener(view -> page.host().post(post.id));
        }

        @Override public int getItemCount() { return posts.size(); }
    }

    private final class FeedHolder extends RecyclerView.ViewHolder {
        final TextView photo, category, title, caption, match;
        final LinearLayout tags;

        FeedHolder() {
            super(column(context));
            LinearLayout tile = (LinearLayout) itemView;
            surface(tile, 0);
            tile.setClipToOutline(true);
            tile.setFocusable(true);
            tile.setForeground(ripple(context, Color.TRANSPARENT, 22));
            StaggeredGridLayoutManager.LayoutParams params = new StaggeredGridLayoutManager.LayoutParams(-1, -2);
            params.setMargins(dp(context, 5), dp(context, 4), dp(context, 5), dp(context, 7));
            tile.setLayoutParams(params);

            photo = plainTile("", 0, 168, 18);
            tile.addView(photo);
            LinearLayout body = column(context);
            body.setPadding(dp(context, 12), dp(context, 8), dp(context, 12), dp(context, 12));
            tile.addView(body);
            category = pill("", true);
            add(body, category, 0);
            title = text(context, "", 16, true);
            limit(title, 2);
            add(body, title, 4);
            caption = text(context, "", 12, false);
            limit(caption, 2);
            add(body, caption, 5);
            match = text(context, "", 12, false);
            add(body, match, 6);
            tags = wrapRow();
            add(body, tags, 6);
        }
    }
}
