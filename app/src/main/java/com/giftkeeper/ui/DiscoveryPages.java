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
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.giftkeeper.data.GiftDatabase.SavedPost;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.domain.DiscoveryCatalog;
import com.giftkeeper.domain.DiscoveryCatalog.Post;
import java.util.ArrayList;
import java.util.List;
import static com.giftkeeper.ui.Ui.*;

final class DiscoveryPages {
    private static final int[] COVER_HEIGHTS = {168, 124, 153, 150, 130, 178};
    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private int category;
    private String query = "";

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
        controls.requestFocus();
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
        TextView empty = text(context, "没有找到相关内容", 16, false);
        empty.setGravity(Gravity.CENTER);
        empty.setVisibility(View.GONE);
        parent.addView(empty, new LinearLayout.LayoutParams(-1, 0, 1));
        RecyclerView grid = new RecyclerView(context);
        grid.setLayoutManager(new StaggeredGridLayoutManager(2, RecyclerView.VERTICAL));
        grid.setPadding(dp(context, 13), dp(context, 8), dp(context, 13), dp(context, 15));
        grid.setClipToPadding(false);
        FeedAdapter adapter = new FeedAdapter();
        grid.setAdapter(adapter);
        parent.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        Runnable refresh = () -> {
            List<Post> visible = new ArrayList<>();
            String[] terms = DiscoveryCatalog.keywords(query);
            for (Post post : DiscoveryCatalog.POSTS) {
                if (category == 1 && post.tutorial || category == 2 && !post.tutorial) continue;
                if (post.matches(terms)) visible.add(post);
            }
            adapter.show(visible);
            empty.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
            grid.setVisibility(visible.isEmpty() ? View.GONE : View.VISIBLE);
        };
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
        refresh.run();
    }

    void post(LinearLayout content, Post post) {
        if (post == null) {
            add(content, text(context, "这条内容已下架", 16, true), 0);
            return;
        }
        content.addView(photoPlaceholder(254, 20));
        add(content, text(context, post.title, 27, true), 16);
        add(content, text(context, post.details, 17, false), 10);

        Button wish = button(context, "加入我的心愿单", true, () -> toggleWish(post));
        wish.setEnabled(false);
        add(content, wish, 20);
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
                .putExtra(Intent.EXTRA_TEXT, post.title + "\n\n" + post.details);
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

    private TextView photoPlaceholder(int height, int radius) {
        TextView photo = text(context, "实物照片", 16, true);
        photo.setGravity(Gravity.CENTER);
        photo.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(context, height)));
        photo.setBackground(round(context, LINEN, radius));
        return photo;
    }

    private final class FeedAdapter extends RecyclerView.Adapter<FeedHolder> {
        private List<Post> posts = new ArrayList<>();

        void show(List<Post> posts) {
            this.posts = posts;
            notifyDataSetChanged();
        }

        @NonNull @Override public FeedHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            return new FeedHolder();
        }

        @Override public void onBindViewHolder(@NonNull FeedHolder holder, int position) {
            Post post = posts.get(position);
            ViewGroup.LayoutParams params = holder.photo.getLayoutParams();
            params.height = dp(context, COVER_HEIGHTS[post.number - 1]);
            holder.photo.setLayoutParams(params);
            holder.title.setText(post.title);
            holder.caption.setText(post.details);
            holder.itemView.setOnClickListener(view -> page.host().post(post.id));
        }

        @Override public int getItemCount() { return posts.size(); }
    }

    private final class FeedHolder extends RecyclerView.ViewHolder {
        final TextView photo, title, caption;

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

            photo = photoPlaceholder(168, 0);
            tile.addView(photo);
            LinearLayout body = column(context);
            body.setPadding(dp(context, 12), dp(context, 5), dp(context, 12), dp(context, 10));
            tile.addView(body);
            title = text(context, "", 16, true);
            limit(title, 2);
            add(body, title, 2);
            caption = text(context, "", 12, false);
            limit(caption, 2);
            add(body, caption, 5);
        }
    }
}
