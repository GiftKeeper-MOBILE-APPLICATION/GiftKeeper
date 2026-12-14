package com.giftkeeper.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.constraintlayout.helper.widget.Flow;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.os.BundleCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.Contact;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.SavedPost;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.domain.DiscoveryCatalog;
import com.giftkeeper.domain.DiscoveryCatalog.Post;
import com.giftkeeper.domain.DiscoveryCatalog.ProductCategory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import static com.giftkeeper.ui.Ui.*;

final class DiscoveryPages {
    private static final String[] CATEGORIES = {"全部", "礼物推荐", "手工教程"};
    private static final List<String> OCCASIONS = Arrays.asList("生日", "毕业", "入冬", "表白", "搬家");
    private static final List<String> PRODUCT_CATEGORIES = Arrays.stream(ProductCategory.values())
            .map(category -> category.label).collect(Collectors.toList());
    private static final int[] COVER_HEIGHTS = {
            158, 132, 168, 142, 163, 137, 175, 143, 137, 165,
            158, 138, 168, 145, 156, 138, 164, 144, 166, 149
    };

    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private final Set<String> selectedTags = new LinkedHashSet<>();
    private int category;
    private String query = "";
    private Parcelable position;
    private FeedAdapter adapter;
    private RecyclerView grid;
    private StaggeredGridLayoutManager layout;
    private TextView emptyView;
    private ImageButton filterButton;
    private AlertDialog filterDialog;

    DiscoveryPages(Pages page, GiftRepository repository, Bundle state) {
        this.page = page;
        this.context = page.requireContext();
        this.repository = repository;
        if (state != null) {
            query = state.getString("search", "");
            category = state.getInt("category");
            ArrayList<String> tags = state.getStringArrayList("discoveryTags");
            if (tags != null) {
                for (String tag : tags) {
                    if (OCCASIONS.contains(tag) || PRODUCT_CATEGORIES.contains(tag)) selectedTags.add(tag);
                }
            }
            position = BundleCompat.getParcelable(state, "discoveryPosition", Parcelable.class);
        }
    }

    void save(Bundle state) {
        state.putString("search", query);
        state.putInt("category", category);
        state.putStringArrayList("discoveryTags", new ArrayList<>(selectedTags));
        if (layout != null) {
            state.putParcelable("discoveryPosition", layout.onSaveInstanceState());
        }
    }

    void close() {
        if (filterDialog != null) filterDialog.dismiss();
    }

    void feed(LinearLayout parent, ImageButton filterButton) {
        this.filterButton = filterButton;

        LinearLayout controls = column(context);
        controls.setPadding(dp(context, 18), 0, dp(context, 18), dp(context, 8));
        parent.addView(controls);

        EditText search = new EditText(context);
        search.setSingleLine(true);
        search.setHint("搜索礼物或手工教程");
        search.setContentDescription("搜索礼物或手工教程");
        search.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        search.setTextSize(15);
        search.setText(query);
        search.setMinHeight(dp(context, 48));
        search.setBackground(round(context, SURFACE, 24));
        search.setPaddingRelative(dp(context, 16), 0, dp(context, 16), 0);
        search.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_search, 0, 0, 0);
        search.setCompoundDrawablePadding(dp(context, 8));
        font(search, false);
        add(controls, search, 0);

        emptyView = text(context, "没有找到相关内容", 16, false);
        emptyView.setGravity(Gravity.CENTER);
        emptyView.setVisibility(View.GONE);
        parent.addView(emptyView, new LinearLayout.LayoutParams(-1, 0, 1));

        grid = new RecyclerView(context);
        layout = new StaggeredGridLayoutManager(2, RecyclerView.VERTICAL);
        grid.setLayoutManager(layout);
        grid.setPadding(dp(context, 13), dp(context, 4), dp(context, 13), dp(context, 15));
        grid.setClipToPadding(false);
        grid.setItemAnimator(null);
        adapter = new FeedAdapter();
        grid.setAdapter(adapter);
        parent.addView(grid, new LinearLayout.LayoutParams(-1, 0, 1));

        search.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            context.getSystemService(InputMethodManager.class)
                    .hideSoftInputFromWindow(search.getWindowToken(), 0);
            search.clearFocus();
            return true;
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                query = text.toString();
                refresh(true);
            }
            @Override public void afterTextChanged(Editable text) {}
        });

        refresh(false);
        if (position != null) {
            layout.onRestoreInstanceState(position);
            position = null;
        }
    }

    void showFilters() {
        if (filterDialog != null) return;
        Set<String> pendingTags = new LinkedHashSet<>(selectedTags);
        Button[] categories = new Button[CATEGORIES.length];

        ScrollView scroll = new ScrollView(context);
        LinearLayout content = column(context);
        content.setPadding(dp(context, 22), dp(context, 8), dp(context, 22), dp(context, 12));
        scroll.addView(content);

        add(content, text(context, "内容类型", 15, true), 0);
        LinearLayout choices = new LinearLayout(context);
        for (int i = 0; i < CATEGORIES.length; i++) {
            int choice = i;
            categories[i] = button(context, CATEGORIES[i], i == category, () -> select(categories, choice));
            addChoice(choices, categories[i], i);
        }
        select(categories, category);
        add(content, choices, 8);

        add(content, text(context, "常用场合", 15, true), 16);
        addFilterTags(content, OCCASIONS, pendingTags);
        add(content, text(context, "商品标签", 15, true), 16);
        addFilterTags(content, PRODUCT_CATEGORIES, pendingTags);

        filterDialog = new AlertDialog.Builder(context)
                .setTitle("筛选")
                .setView(scroll)
                .setNeutralButton("重置", (dialog, which) -> applyFilters(0, Collections.emptySet()))
                .setNegativeButton("取消", null)
                .setPositiveButton("应用", (dialog, which) -> {
                    for (int i = 0; i < categories.length; i++) {
                        if (categories[i].isSelected()) {
                            applyFilters(i, pendingTags);
                            break;
                        }
                    }
                }).create();
        filterDialog.setOnDismissListener(dialog -> filterDialog = null);
        filterDialog.show();
        filterDialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(INK_ORANGE);
        filterDialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(SECONDARY);
        filterDialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(SECONDARY);
    }

    private void addFilterTags(LinearLayout content, Iterable<String> labels, Set<String> pendingTags) {
        LinearLayout row = null;
        int columnIndex = 0;
        for (String label : labels) {
            if (columnIndex == 0) {
                row = new LinearLayout(context);
                add(content, row, 7);
            }
            Button option = button(context, label, pendingTags.contains(label), null);
            option.setSelected(pendingTags.contains(label));
            option.setOnClickListener(view -> {
                boolean enabled = !option.isSelected();
                if (enabled) pendingTags.add(label);
                else pendingTags.remove(label);
                option.setSelected(enabled);
                tint(option, enabled);
                font(option, enabled);
            });
            addChoice(row, option, columnIndex);
            columnIndex = (columnIndex + 1) % 3;
        }
        if (columnIndex != 0) {
            for (int i = columnIndex; i < 3; i++) {
                row.addView(new View(context), new LinearLayout.LayoutParams(0, 1, 1));
            }
        }
    }

    private void applyFilters(int category, Set<String> tags) {
        this.category = category;
        selectedTags.clear();
        selectedTags.addAll(tags);
        refresh(true);
    }

    private void refresh(boolean scrollToTop) {
        List<Post> visible = new ArrayList<>();
        String[] terms = DiscoveryCatalog.keywords(query);
        for (Post post : DiscoveryCatalog.POSTS) {
            if ((category == 1 && post.tutorial) || (category == 2 && !post.tutorial)) continue;
            if (post.hasAnyTag(selectedTags) && post.matches(terms)) visible.add(post);
        }
        adapter.show(visible);
        if (scrollToTop && !visible.isEmpty()) {
            layout.invalidateSpanAssignments();
            layout.scrollToPositionWithOffset(0, 0);
        }
        emptyView.setVisibility(visible.isEmpty() ? View.VISIBLE : View.GONE);
        grid.setVisibility(visible.isEmpty() ? View.GONE : View.VISIBLE);

        boolean active = category != 0 || !selectedTags.isEmpty();
        filterButton.setSelected(active);
        filterButton.setBackground(ripple(context, active ? ACCENT : LINEN, 16));
        filterButton.setContentDescription(active ? context.getString(R.string.discovery_filter_active) : "筛选");
    }

    void post(LinearLayout content, Post post) {
        if (post == null) {
            add(content, text(context, "未找到这条推荐", 16, true), 0);
            return;
        }

        ImageView hero = productImage();
        hero.setScaleType(ImageView.ScaleType.FIT_CENTER);
        hero.setImageResource(photoFor(post.id));
        hero.setBackground(round(context, SURFACE, CARD_RADIUS));
        hero.setClipToOutline(true);
        content.addView(hero, new LinearLayout.LayoutParams(-1, dp(context, 270)));

        LinearLayout meta = new LinearLayout(context);
        meta.setGravity(Gravity.CENTER_VERTICAL);
        meta.addView(label(CATEGORIES[post.tutorial ? 2 : 1], YELLOW), new LinearLayout.LayoutParams(-2, -2));
        TextView price = text(context, context.getString(R.string.discovery_price_range,
                post.tutorial ? "参考材料费" : "参考价", post.minimumPrice, post.maximumPrice), 14, true);
        price.setTextColor(INK_ORANGE);
        LinearLayout.LayoutParams priceParams = new LinearLayout.LayoutParams(-2, -2);
        priceParams.setMarginStart(dp(context, 10));
        meta.addView(price, priceParams);
        add(content, meta, 14);
        add(content, text(context, post.title, 24, true), 8);
        add(content, text(context, context.getString(R.string.discovery_occasions, post.occasion), 14, false), 6);
        add(content, text(context, post.details, 16, false), 12);

        add(content, text(context, "商品标签", 16, true), 14);
        add(content, detailTagGroup(post.detailTags()), 8);

        LinearLayout matchCard = column(context);
        surface(matchCard, 16);
        add(content, matchCard, 12);
        repository.contacts().observe(page.getViewLifecycleOwner(), rows -> renderMatchCard(matchCard, post, rows));

        Button wish = button(context, "加入我的心愿单", true, () -> toggleWish(post));
        wish.setEnabled(false);
        add(content, wish, 16);
        LinearLayout actions = new LinearLayout(context);
        addChoice(actions, button(context, "选择收礼人", false, () -> page.host().chooseRecipient(post.id)), 0);
        addChoice(actions, button(context, "分享", false, () -> share(post)), 1);
        add(content, actions, 8);
        repository.savedPosts().observe(page.getViewLifecycleOwner(), rows -> {
            wish.setText(isWished(post, rows) ? "移出我的心愿单" : "加入我的心愿单");
            wish.setEnabled(true);
        });
    }

    private void renderMatchCard(LinearLayout matchCard, Post post, List<ContactDetails> rows) {
        matchCard.removeAllViews();
        List<String> names = new ArrayList<>();
        if (rows != null) {
            for (ContactDetails row : rows) {
                Contact contact = row.contact;
                String profile = String.join(" ", contact.relationship, contact.note, contact.interests,
                        contact.zodiac, contact.mbti, String.join(" ", DiscoveryCatalog.mbtiTraits(contact.mbti)))
                        .toLowerCase(Locale.ROOT);
                for (String keyword : post.audience) {
                    if (profile.contains(keyword.toLowerCase(Locale.ROOT))) {
                        names.add(contact.name);
                        break;
                    }
                }
            }
        }
        add(matchCard, text(context, "推荐收礼人", 16, true), 0);
        if (names.isEmpty()) {
            add(matchCard, text(context, "暂无匹配的联系人", 14, false), 6);
        } else {
            for (String name : names) add(matchCard, text(context, name, 15, false), 6);
        }
    }

    private void share(Post post) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, post.title)
                .putExtra(Intent.EXTRA_TEXT, post.title + "\n\n" + post.details
                        + "\n\n" + context.getString(R.string.discovery_share_tags, post.productCategory.label));
        page.startActivity(Intent.createChooser(send, "分享推荐"));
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
                    ? (add ? "已加入心愿单" : "已移出心愿单") : "心愿单更新失败");
        });
    }

    private void addChoice(LinearLayout row, Button button, int index) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        button.setPadding(dp(context, 6), button.getPaddingTop(), dp(context, 6), button.getPaddingBottom());
        if (index != 0) params.setMarginStart(dp(context, 7));
        row.addView(button, params);
    }

    private static void select(Button[] choices, int selected) {
        for (int i = 0; i < choices.length; i++) {
            choices[i].setSelected(i == selected);
            tint(choices[i], i == selected);
            font(choices[i], i == selected);
        }
    }

    private TextView label(String text, int fill) {
        TextView label = text(context, text, 12, false);
        label.setSingleLine(true);
        label.setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5));
        label.setTextColor(INK_ORANGE);
        label.setBackground(round(context, fill, 10));
        return label;
    }

    private TextView addProductTag(LinearLayout section, String tag, int marginTop) {
        TextView label = label(tag, LINEN);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.topMargin = dp(context, marginTop);
        section.addView(label, params);
        return label;
    }

    private View detailTagGroup(String[] tags) {
        ConstraintLayout group = new ConstraintLayout(context);
        int[] chipIds = new int[tags.length];
        for (int i = 0; i < tags.length; i++) {
            TextView chip = label(tags[i], LINEN);
            chipIds[i] = View.generateViewId();
            chip.setId(chipIds[i]);
            group.addView(chip, new ConstraintLayout.LayoutParams(-2, -2));
        }

        Flow flow = new Flow(context);
        flow.setId(View.generateViewId());
        flow.setReferencedIds(chipIds);
        flow.setWrapMode(Flow.WRAP_CHAIN);
        flow.setHorizontalStyle(Flow.CHAIN_PACKED);
        flow.setHorizontalBias(0f);
        flow.setHorizontalGap(dp(context, 6));
        flow.setVerticalGap(dp(context, 6));
        ConstraintLayout.LayoutParams flowParams = new ConstraintLayout.LayoutParams(0, -2);
        flowParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        flowParams.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        flowParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        group.addView(flow, flowParams);
        return group;
    }

    private ImageView productImage() {
        ImageView image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return image;
    }

    @DrawableRes private static int photoFor(String id) {
        return switch (id) {
            case "mug" -> R.drawable.discovery_mug;
            case "bookmark" -> R.drawable.discovery_bookmark;
            case "lamp" -> R.drawable.discovery_lamp;
            case "card" -> R.drawable.discovery_card;
            case "tea" -> R.drawable.discovery_tea;
            case "bracelet" -> R.drawable.discovery_bracelet;
            case "candle" -> R.drawable.discovery_candle;
            case "journal" -> R.drawable.discovery_journal;
            case "coaster" -> R.drawable.discovery_coaster;
            case "frame" -> R.drawable.discovery_frame;
            case "plant" -> R.drawable.discovery_plant;
            case "headphone" -> R.drawable.discovery_headphone;
            case "tote" -> R.drawable.discovery_tote;
            case "puzzle" -> R.drawable.discovery_puzzle;
            case "perfume" -> R.drawable.discovery_perfume;
            case "keychain" -> R.drawable.discovery_keychain;
            case "felt" -> R.drawable.discovery_felt;
            case "dipcandle" -> R.drawable.discovery_dipcandle;
            case "scarf" -> R.drawable.discovery_scarf;
            case "starlight" -> R.drawable.discovery_starlight;
            default -> 0;
        };
    }

    private final class FeedAdapter extends RecyclerView.Adapter<FeedHolder> {
        private List<Post> posts = Collections.emptyList();

        @android.annotation.SuppressLint("NotifyDataSetChanged")
        void show(List<Post> visible) {
            if (posts.equals(visible)) return;
            posts = visible;
            // Reset both spans together when the small static catalog is filtered.
            notifyDataSetChanged();
        }

        @NonNull @Override public FeedHolder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            return new FeedHolder();
        }

        @Override public void onBindViewHolder(@NonNull FeedHolder holder, int index) {
            Post post = posts.get(index);
            ViewGroup.LayoutParams photoLayout = holder.photo.getLayoutParams();
            photoLayout.height = dp(context, COVER_HEIGHTS[(post.number - 1) % COVER_HEIGHTS.length]);
            holder.photo.setLayoutParams(photoLayout);
            holder.photo.setImageResource(photoFor(post.id));
            holder.price.setText(context.getString(R.string.discovery_minimum_price, post.minimumPrice));
            holder.title.setText(post.title);
            holder.productTag.setText(post.productCategory.label);
            holder.itemView.setOnClickListener(view -> page.host().post(post.id));
        }

        @Override public int getItemCount() { return posts.size(); }
    }

    private final class FeedHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView price, title, productTag;

        FeedHolder() {
            super(column(context));
            LinearLayout tile = (LinearLayout) itemView;
            surface(tile, 0);
            tile.setClipToOutline(true);
            tile.setFocusable(true);
            tile.setForeground(ripple(context, Color.TRANSPARENT, CARD_RADIUS));
            StaggeredGridLayoutManager.LayoutParams params = new StaggeredGridLayoutManager.LayoutParams(-1, -2);
            params.setMargins(dp(context, 5), dp(context, 4), dp(context, 5), dp(context, 7));
            tile.setLayoutParams(params);

            FrameLayout cover = new FrameLayout(context);
            photo = productImage();
            cover.addView(photo, new FrameLayout.LayoutParams(-1, dp(context, 150)));
            price = text(context, "", 22, true);
            price.setTextColor(TEXT);
            price.setPadding(dp(context, 9), dp(context, 2), dp(context, 9), dp(context, 3));
            price.setBackground(round(context, ACCENT, 12));
            FrameLayout.LayoutParams badge = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.END);
            badge.setMarginEnd(dp(context, 9));
            badge.bottomMargin = dp(context, 9);
            cover.addView(price, badge);
            tile.addView(cover);

            LinearLayout body = column(context);
            body.setPadding(dp(context, 12), dp(context, 9), dp(context, 12), dp(context, 11));
            tile.addView(body);
            title = text(context, "", 16, true);
            limit(title, 2);
            add(body, title, 0);
            productTag = addProductTag(body, "", 6);
        }
    }
}
