package com.giftkeeper.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.Event;
import com.giftkeeper.data.GiftDatabase.Wish;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.data.GiftRepository.SaveStatus;
import com.giftkeeper.domain.GiftAssistant;
import com.giftkeeper.domain.ReminderManager;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import static com.giftkeeper.ui.Ui.*;

final class GiftAssistantPage {
    private static final String BUDGET_STATE = "assistantBudget";
    private static final String[] BUDGET_LABELS = {"全部", "低预算", "中预算", "高预算"};
    private static final int OCCASION_WINDOW = 30;
    private static final int SUMMARY_WINDOW = 60;

    private final Pages page;
    private final Context context;
    private final GiftRepository repository;
    private final Button[] budgetButtons = new Button[BUDGET_LABELS.length];
    private final Set<String> savedWishes = new HashSet<>();
    private List<GiftAssistant.Match> matches = Collections.emptyList();
    private LinearLayout results;
    private int budget;

    GiftAssistantPage(Pages page, GiftRepository repository, Bundle state) {
        this.page = page;
        this.context = page.requireContext();
        this.repository = repository;
        budget = state == null ? GiftAssistant.BUDGET_ANY : state.getInt(BUDGET_STATE);
    }

    void save(Bundle state) {
        state.putInt(BUDGET_STATE, budget);
    }

    void showRecipients(LinearLayout parent) {
        LinearLayout intro = column(context);
        intro.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 8));
        add(intro, text(context, "选择收礼人，查看按关系、兴趣和近期场合推荐的礼物。", 16, false), 0);
        parent.addView(intro);

        Rows adapter = new Rows();
        parent.addView(list(context, adapter), new LinearLayout.LayoutParams(-1, 0, 1));
        repository.contacts().observe(page.getViewLifecycleOwner(), entries -> {
            List<Row> rows = new ArrayList<>();
            if (entries != null) {
                for (ContactDetails entry : entries) {
                    rows.add(new Row(entry.contact.name, entry.contact.relationship,
                            () -> page.host().feature(Pages.ASSISTANT, entry.contact.contactId)));
                }
            }
            if (rows.isEmpty()) {
                rows.add(new Row("暂无联系人", "前往通讯录", () -> page.host().tab(Pages.CONTACTS)));
            }
            adapter.submit(rows);
        });
    }

    void showRecommendations(LinearLayout parent, long contactId) {
        LinearLayout recipient = column(context);
        parent.addView(recipient);
        LinearLayout filter = budgetFilter(contactId);
        add(parent, filter, 14);
        results = column(context);
        add(parent, results, 8);

        repository.contacts().observe(page.getViewLifecycleOwner(), entries -> {
            recipient.removeAllViews();
            ContactDetails details = findRecipient(entries, contactId);
            if (details == null) {
                filter.setVisibility(View.GONE);
                results.removeAllViews();
                add(recipient, text(context, "未找到联系人", 16, false), 0);
                return;
            }

            add(recipient, text(context, "为" + details.contact.name + "推荐礼物", 21, true), 0);
            if (!details.contact.relationship.isEmpty()) {
                add(recipient, text(context, details.contact.relationship, 15, false), 4);
            }
            Set<String> occasions = new LinkedHashSet<>();
            List<String> dates = new ArrayList<>();
            LocalDate today = LocalDate.now();
            for (Event event : details.events) {
                LocalDate occurrence = ReminderManager.occurrence(
                        event.dateValue, event.recurrence == Event.ANNUAL, today);
                if (occurrence == null) continue;
                long days = ReminderManager.daysUntil(today, occurrence);
                if (days < 0 || days > SUMMARY_WINDOW) continue;
                dates.add(event.displayTitle() + " " + ReminderManager.label(days));
                if (days <= OCCASION_WINDOW) {
                    occasions.add(event.type == Event.BIRTHDAY ? "生日" : "纪念日");
                }
            }
            if (!dates.isEmpty()) add(recipient, text(context, String.join(" · ", dates), 15, false), 4);
            add(recipient, ContactProfile.card(context, details), 14);

            matches = GiftAssistant.recommend(details.contact.relationship, details.contact.interests, occasions);
            savedWishes.clear();
            for (Wish wish : details.wishes) {
                if (wish.status == Wish.OPEN) savedWishes.add(wish.title);
            }
            filter.setVisibility(View.VISIBLE);
            renderRecommendations(contactId);
        });

    }

    private LinearLayout budgetFilter(long contactId) {
        LinearLayout filter = column(context);
        add(filter, text(context, "预算", 16, true), 0);
        LinearLayout choices = new LinearLayout(context);
        for (int i = 0; i < BUDGET_LABELS.length; i++) {
            int selectedBudget = i;
            Button option = button(context, BUDGET_LABELS[i], false, () -> {
                budget = selectedBudget;
                updateBudgetButtons();
                renderRecommendations(contactId);
            });
            option.setTextSize(14);
            option.setPadding(dp(context, 4), option.getPaddingTop(), dp(context, 4), option.getPaddingBottom());
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
            if (i > 0) params.setMarginStart(dp(context, 6));
            choices.addView(option, params);
            budgetButtons[i] = option;
        }
        updateBudgetButtons();
        add(filter, choices, 6);
        filter.setVisibility(View.GONE);
        return filter;
    }

    private void updateBudgetButtons() {
        for (int i = 0; i < budgetButtons.length; i++) {
            Button option = budgetButtons[i];
            boolean selected = i == budget;
            option.setSelected(selected);
            tint(option, selected);
            font(option, selected);
        }
    }

    private void renderRecommendations(long contactId) {
        results.removeAllViews();
        for (GiftAssistant.Match match : matches) {
            if (budget != GiftAssistant.BUDGET_ANY && match.gift.budget != budget) continue;
            add(results, recommendationCard(contactId, match), 8);
        }
        if (results.getChildCount() == 0) {
            String message = budget == GiftAssistant.BUDGET_ANY ? "暂无匹配的礼物" : "此预算下暂无匹配的礼物";
            add(results, text(context, message, 15, false), 8);
        }
    }

    private View recommendationCard(long contactId, GiftAssistant.Match match) {
        GiftAssistant.Gift gift = match.gift;
        LinearLayout card = column(context);
        surface(card, 16);
        add(card, text(context, gift.title, 16, true), 0);
        add(card, text(context, gift.category + " · " + GiftAssistant.budgetLabel(gift.budget), 13, false), 4);
        add(card, text(context, gift.description, 14, false), 6);
        TextView reason = text(context, match.reason, 13, false);
        reason.setTextColor(INK_ORANGE);
        add(card, reason, 6);

        boolean saved = savedWishes.contains(gift.title);
        Button save = button(context, saved ? "已加入心愿单" : "加入心愿单", false, () -> {});
        save.setEnabled(!saved);
        save.setOnClickListener(view -> {
            save.setEnabled(false);
            repository.addGiftWish(contactId, gift.title, status -> {
                if (page.getView() == null) return;
                if (status == SaveStatus.SAVED) {
                    savedWishes.add(gift.title);
                    save.setText("已加入心愿单");
                    page.toast("已加入联系人的心愿单");
                } else {
                    save.setEnabled(true);
                    page.toast("心愿单更新失败");
                }
            });
        });
        add(card, save, 10);
        return card;
    }

    private static ContactDetails findRecipient(List<ContactDetails> entries, long contactId) {
        if (entries == null) return null;
        for (ContactDetails entry : entries) {
            if (entry.contact.contactId == contactId) return entry;
        }
        return null;
    }
}
