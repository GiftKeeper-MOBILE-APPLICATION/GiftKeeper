package com.giftkeeper.ui;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.giftkeeper.data.GiftDatabase.Contact;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.Event;
import com.giftkeeper.domain.DiscoveryCatalog;
import com.giftkeeper.domain.Zodiac;
import java.util.LinkedHashSet;
import java.util.Set;
import static com.giftkeeper.ui.Ui.*;

final class ContactProfile {
    private ContactProfile() {}

    static View card(Context context, ContactDetails details) {
        Contact contact = details.contact;
        LinearLayout card = column(context);
        surface(card, 16);
        add(card, text(context, "联系人画像", 19, true), 0);
        Cloud cloud = new Cloud(context);
        if (!contact.mbti.isEmpty()) cloud.tag(contact.mbti, ACCENT, 21);
        String zodiac = details.events.stream().filter(event -> event.type == Event.BIRTHDAY)
                .findFirst().map(event -> Zodiac.fromBirthday(event.dateValue)).orElse("");
        if (!zodiac.isEmpty()) cloud.tag(zodiac, YELLOW, 18);
        if (!contact.hometown.isEmpty()) cloud.tag(contact.hometown, LINEN, 16);
        Set<String> interests = new LinkedHashSet<>();
        for (String term : DiscoveryCatalog.keywords(contact.interests)) interests.add(term);
        for (String term : interests) {
            if (!term.isEmpty()) cloud.tag(term, BACKGROUND, 15);
        }
        if (cloud.getChildCount() == 0) {
            add(card, text(context, "填写画像资料后，标签会显示在这里。", 14, false), 8);
        } else {
            add(card, cloud, 10);
        }
        return card;
    }

    private static final class Cloud extends ViewGroup {
        private final int gap;

        Cloud(Context context) {
            super(context);
            gap = dp(context, 7);
        }

        void tag(String label, int color, int size) {
            TextView chip = text(getContext(), label, size, true);
            limit(chip, 1);
            chip.setBackground(round(getContext(), color, 32));
            chip.setPadding(dp(getContext(), 12), dp(getContext(), 6), dp(getContext(), 12), dp(getContext(), 6));
            addView(chip, new LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT));
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int height = arrange(width, false);
            setMeasuredDimension(width, resolveSize(height, heightSpec));
        }

        @Override protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            arrange(right - left, true);
        }

        private int arrange(int width, boolean layout) {
            int x = 0, y = 0, rowHeight = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View chip = getChildAt(i);
                if (!layout) chip.measure(MeasureSpec.makeMeasureSpec(width, MeasureSpec.AT_MOST),
                        MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
                int w = chip.getMeasuredWidth(), h = chip.getMeasuredHeight();
                if (x > 0 && x + w > width) {
                    x = 0;
                    y += rowHeight + gap;
                    rowHeight = 0;
                }
                if (layout) chip.layout(x, y, x + w, y + h);
                x += w + gap;
                rowHeight = Math.max(rowHeight, h);
            }
            return y + rowHeight;
        }
    }
}
