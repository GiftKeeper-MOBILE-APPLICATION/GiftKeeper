package com.giftkeeper.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.Collections;
import java.util.List;

final class Ui {
    static final int BACKGROUND = 0xFFF6E4C8;
    static final int SURFACE = 0xFFFFF8EE;
    static final int TEXT = 0xFF38291E;
    static final int SECONDARY = 0xFF685242;
    static final int LINEN = 0xFFF2DFC6;
    static final int ACCENT = 0xFFFF8A00;
    static final int INK_ORANGE = 0xFF9A420D;
    static final int YELLOW = 0xFFFFD6A4;
    static final int CARD_RADIUS = 12;
    static final int ICON_BUTTON_SIZE = 48;
    private static Typeface typeface;

    private Ui() {}

    static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    static TextView text(Context context, String value, int size, boolean bold) {
        TextView text = new TextView(context);
        text.setText(value);
        text.setTextColor(bold ? TEXT : SECONDARY);
        text.setTextSize(size);
        font(text, bold);
        return text;
    }

    static void font(TextView text, boolean bold) {
        if (typeface == null) {
            try {
                typeface = Typeface.createFromAsset(text.getContext().getAssets(), "fonts/dengxian.ttf");
            } catch (RuntimeException unavailable) {
                typeface = Typeface.create("sans-serif", Typeface.NORMAL);
            }
        }
        text.setTypeface(typeface, bold ? Typeface.BOLD : Typeface.NORMAL);
    }

    static void limit(TextView text, int lines) {
        text.setMaxLines(lines);
        text.setEllipsize(TextUtils.TruncateAt.END);
    }

    static Button button(Context context, String text, boolean primary, Runnable action) {
        Button button = new Button(context);
        prepareControl(button);
        button.setAllCaps(false);
        button.setText(text);
        button.setTextSize(15);
        button.setTextColor(new ColorStateList(
                new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{SECONDARY, TEXT}));
        font(button, primary);
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinimumHeight(dp(context, 48));
        button.setGravity(Gravity.CENTER);
        tint(button, primary);
        button.setPadding(dp(context, 10), dp(context, 10), dp(context, 10), dp(context, 10));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    static ImageButton iconButton(Context context, @DrawableRes int icon, String description,
                                  int background, Runnable action) {
        ImageButton button = new ImageButton(context);
        prepareControl(button);
        button.setBackground(ripple(context, background, 16));
        int size = dp(context, ICON_BUTTON_SIZE);
        button.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        button.setPadding(0, 0, 0, 0);
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setImageResource(icon);
        button.setContentDescription(description);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private static void prepareControl(View view) {
        view.setBackgroundTintList(null);
        view.setForeground(null);
        view.setStateListAnimator(null);
        view.setElevation(0);
        view.setTranslationZ(0);
    }

    static void tint(Button button, boolean primary) {
        Context context = button.getContext();
        GradientDrawable fill = round(context, primary ? ACCENT : LINEN, 16);
        fill.setColor(new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{LINEN, primary ? ACCENT : LINEN}));
        button.setBackground(ripple(context, fill, 16));
    }

    static RippleDrawable ripple(Context context, int color, int radius) {
        return ripple(context, color == Color.TRANSPARENT ? null : round(context, color, radius), radius);
    }

    static RippleDrawable ripple(Context context, Drawable fill, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(0x2638291E), fill, round(context, Color.WHITE, radius));
    }

    static GradientDrawable round(Context context, int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radius));
        return drawable;
    }

    static void surface(LinearLayout layout, int padding) {
        layout.setBackground(round(layout.getContext(), SURFACE, CARD_RADIUS));
        int space = dp(layout.getContext(), padding);
        layout.setPadding(space, space, space, space);
    }

    static void add(LinearLayout column, View view, int marginTop) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(column.getContext(), marginTop);
        column.addView(view, params);
    }

    static RecyclerView list(Context context, Rows rows) {
        RecyclerView list = new RecyclerView(context);
        list.setLayoutManager(new LinearLayoutManager(context));
        list.setAdapter(rows);
        if (rows.divided) {
            DividerItemDecoration lines = new DividerItemDecoration(context, RecyclerView.VERTICAL);
            GradientDrawable line = round(context, YELLOW, 0);
            line.setSize(1, dp(context, 1));
            lines.setDrawable(line);
            list.addItemDecoration(lines);
        } else {
            list.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), dp(context, 20));
        }
        return list;
    }

    static final class Row {
        final String title, body;
        final Runnable action;

        Row(String title, String body, Runnable action) {
            this.title = title;
            this.body = body;
            this.action = action;
        }
    }

    static final class Rows extends RecyclerView.Adapter<Rows.Holder> {
        private final boolean divided;
        private final int titleSize;
        private final int bodySize;
        private List<Row> items = Collections.emptyList();

        Rows() { this(false); }

        Rows(boolean divided) { this(divided, 18, 15); }

        Rows(boolean divided, int titleSize, int bodySize) {
            this.divided = divided;
            this.titleSize = titleSize;
            this.bodySize = bodySize;
        }

        void submit(List<Row> items) {
            this.items = items;
            notifyDataSetChanged();
        }

        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(parent.getContext(), divided, titleSize, bodySize);
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            Row row = items.get(position);
            holder.title.setText(row.title);
            holder.title.setVisibility(row.title.isEmpty() ? View.GONE : View.VISIBLE);
            holder.body.setText(row.body);
            holder.body.setVisibility(row.body.isEmpty() ? View.GONE : View.VISIBLE);
            holder.card.setOnClickListener(row.action == null ? null : view -> row.action.run());
            holder.card.setClickable(row.action != null);
            holder.card.setFocusable(row.action != null);
        }

        @Override public int getItemCount() { return items.size(); }

        static final class Holder extends RecyclerView.ViewHolder {
            final LinearLayout card;
            final TextView title, body;

            Holder(Context context, boolean divided, int titleSize, int bodySize) {
                super(column(context));
                card = (LinearLayout) itemView;
                int radius = divided ? 0 : CARD_RADIUS;
                card.setBackground(ripple(context, SURFACE, radius));
                RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(-1, -2);
                if (!divided) params.bottomMargin = dp(context, 10);
                card.setLayoutParams(params);
                int pad = dp(context, 16);
                card.setPadding(pad, pad, pad, pad);
                card.setMinimumHeight(dp(context, 48));
                title = text(context, "", titleSize, true);
                body = text(context, "", bodySize, false);
                limit(title, 2);
                limit(body, 3);
                add(card, title, 0);
                add(card, body, 4);
            }
        }
    }
}
