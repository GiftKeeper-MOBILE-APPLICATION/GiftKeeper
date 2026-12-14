package com.giftkeeper.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftDatabase.Event;
import com.giftkeeper.domain.ReminderManager;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import static com.giftkeeper.ui.Ui.*;

final class CalendarHome {
    private final Pages page;
    private final Context context;
    private final LinearLayout content;
    private YearMonth month;
    private LocalDate selected;
    private boolean expanded;
    private GiftViewModel.Dashboard data;

    CalendarHome(Pages page, LinearLayout content, Bundle state) {
        this.page = page;
        this.context = page.requireContext();
        this.content = content;
        if (state != null) {
            String savedMonth = state.getString("calendarMonth");
            if (savedMonth != null) month = YearMonth.parse(savedMonth);
            String savedDate = state.getString("calendarDate");
            if (savedDate != null) selected = LocalDate.parse(savedDate);
            expanded = state.getBoolean("expiredExpanded");
        }
        if (month == null) month = YearMonth.now();
        render();
    }

    void save(Bundle state) {
        state.putString("calendarMonth", month.toString());
        if (selected != null) state.putString("calendarDate", selected.toString());
        state.putBoolean("expiredExpanded", expanded);
    }

    void update(GiftViewModel.Dashboard current) {
        if (data != null && selected == null && month.equals(YearMonth.from(data.today))) {
            month = YearMonth.from(current.today);
        }
        data = current;
        render();
    }

    private void render() {
        LocalDate today = data == null ? LocalDate.now() : data.today;
        Map<LocalDate, List<GiftViewModel.Reminder>> events = eventDays(today);
        content.removeAllViews();

        LinearLayout calendar = column(context);
        surface(calendar, 8);
        LinearLayout toolbar = new LinearLayout(context);
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(context, month.getYear() + " 年 " + month.getMonthValue() + " 月", 23, true);
        title.setPadding(dp(context, 8), 0, 0, 0);
        toolbar.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        toolbar.addView(iconButton(context, R.drawable.ic_back, "上个月", Color.TRANSPARENT, () -> moveMonth(-1)));
        toolbar.addView(iconButton(context, R.drawable.ic_next, "下个月", Color.TRANSPARENT, () -> moveMonth(1)));
        calendar.addView(toolbar);
        LinearLayout weekdays = new LinearLayout(context);
        for (String day : new String[]{"一", "二", "三", "四", "五", "六", "日"}) {
            TextView label = text(context, day, 13, false);
            label.setGravity(Gravity.CENTER);
            weekdays.addView(label, new LinearLayout.LayoutParams(0, dp(context, 30), 1));
        }
        add(calendar, weekdays, 3);

        int offset = month.atDay(1).getDayOfWeek().getValue() - 1;
        int weeks = (offset + month.lengthOfMonth() + 6) / 7;
        for (int week = 0; week < weeks; week++) {
            LinearLayout row = new LinearLayout(context);
            for (int weekday = 0; weekday < 7; weekday++) {
                int day = week * 7 + weekday - offset + 1;
                View cell = day < 1 || day > month.lengthOfMonth() ? new View(context)
                        : calendarDay(month.atDay(day), today, events);
                row.addView(cell, new LinearLayout.LayoutParams(0, dp(context, 48), 1));
            }
            calendar.addView(row);
        }
        LinearLayout footer = new LinearLayout(context);
        footer.setGravity(Gravity.CENTER_VERTICAL);
        TextView legend = text(context, "•  有重要日期", 12, true);
        legend.setTextColor(INK_ORANGE);
        legend.setPadding(dp(context, 8), 0, 0, 0);
        footer.addView(legend, new LinearLayout.LayoutParams(0, -2, 1));
        Button todayButton = button(context, "今天", false, () -> {
            month = YearMonth.from(today);
            selected = null;
            render();
        });
        todayButton.setTextColor(INK_ORANGE);
        todayButton.setContentDescription("回到今天");
        todayButton.setBackground(ripple(context, Color.TRANSPARENT, 16));
        footer.addView(todayButton, new LinearLayout.LayoutParams(-2, -2));
        add(calendar, footer, 2);
        add(content, calendar, 0);

        if (selected != null) {
            add(content, text(context, selected.getMonthValue() + " 月 " + selected.getDayOfMonth()
                    + " 日的纪念日", 20, true), 20);
            List<GiftViewModel.Reminder> entries = events.get(selected);
            if (entries == null) message("这天没有记录重要日期");
            else for (GiftViewModel.Reminder event : entries) reminder(event);
            return;
        }

        add(content, text(context, "临近的纪念日", 21, true), 21);
        if (data == null) return;
        if (data.upcoming.isEmpty()) {
            LinearLayout empty = column(context);
            surface(empty, 15);
            add(empty, text(context, "近期没有待提醒的日期", 16, true), 0);
            add(empty, button(context, "查看通讯录", false, () -> page.host().tab(Pages.CONTACTS)), 10);
            add(content, empty, 9);
        } else {
            for (GiftViewModel.Reminder event : data.upcoming) reminder(event);
        }
        if (!data.expired.isEmpty()) {
            add(content, button(context, (expanded ? "收起" : "展开") + "已过期（" + data.expired.size() + "）", false,
                    () -> { expanded = !expanded; render(); }), 9);
            if (expanded) for (GiftViewModel.Reminder event : data.expired) reminder(event);
        }
    }

    private View calendarDay(LocalDate day, LocalDate today, Map<LocalDate, List<GiftViewModel.Reminder>> events) {
        LinearLayout cell = column(context);
        cell.setGravity(Gravity.CENTER);
        boolean active = day.equals(selected) || (selected == null && day.equals(today));
        int count = events.containsKey(day) ? events.get(day).size() : 0;
        GradientDrawable background = round(context, active ? ACCENT : SURFACE, 13);
        if (!active && day.equals(today)) background.setStroke(dp(context, 1), INK_ORANGE);
        cell.setBackground(ripple(context, background, 13));
        cell.setSelected(active);
        cell.setFocusable(true);
        cell.setContentDescription(day.getMonthValue() + "月" + day.getDayOfMonth() + "日"
                + (day.equals(today) ? "，今天" : "") + (count > 0 ? "，" + count + "项重要日期" : ""));
        TextView number = text(context, Integer.toString(day.getDayOfMonth()), 17, active);
        number.setGravity(Gravity.CENTER);
        if (!active && day.getDayOfWeek().getValue() >= 6) number.setTextColor(INK_ORANGE);
        cell.addView(number, new LinearLayout.LayoutParams(-1, -2));
        View dot = new View(context);
        dot.setBackground(round(context, count > 0 ? INK_ORANGE : Color.TRANSPARENT, 5));
        cell.addView(dot, new LinearLayout.LayoutParams(dp(context, 5), dp(context, 5)));
        cell.setOnClickListener(view -> {
            selected = day.equals(selected) ? null : day;
            render();
        });
        return cell;
    }

    private void moveMonth(int step) {
        month = month.plusMonths(step);
        selected = null;
        render();
    }

    private Map<LocalDate, List<GiftViewModel.Reminder>> eventDays(LocalDate today) {
        Map<LocalDate, List<GiftViewModel.Reminder>> dates = new HashMap<>();
        if (data == null) return dates;
        LocalDate firstOfYear = LocalDate.of(month.getYear(), 1, 1);
        for (ContactDetails entry : data.contacts) {
            for (Event event : entry.events) {
                LocalDate day = GiftViewModel.date(event, firstOfYear);
                if (day == null || !YearMonth.from(day).equals(month)) continue;
                dates.computeIfAbsent(day, key -> new ArrayList<>()).add(new GiftViewModel.Reminder(entry.contact,
                        event, day, ReminderManager.daysUntil(today, day), ReminderManager.thisWeek(today, day),
                        GiftViewModel.topWish(entry)));
            }
        }
        return dates;
    }

    private void message(String message) {
        LinearLayout card = column(context);
        surface(card, 15);
        add(card, text(context, message, 15, false), 0);
        add(content, card, 8);
    }

    private void reminder(GiftViewModel.Reminder entry) {
        LinearLayout card = column(context);
        surface(card, 15);
        String timing = ReminderManager.label(entry.days) + (entry.thisWeek && entry.days > 1 ? " · 本周" : "");
        TextView label = text(context, timing, 13, true);
        label.setTextColor(INK_ORANGE);
        add(card, label, 0);
        TextView title = text(context, entry.contact.name + "的" + entry.event.displayTitle(), 18, true);
        limit(title, 2);
        add(card, title, 3);
        String note = entry.day.toString();
        if (entry.wish != null) note += "  ·  心愿 " + entry.wish.title;
        TextView detail = text(context, note, 14, false);
        limit(detail, 2);
        add(card, detail, 4);
        card.setForeground(ripple(context, Color.TRANSPARENT, CARD_RADIUS));
        card.setFocusable(true);
        card.setOnClickListener(view -> page.host().detail(entry.contact.contactId, entry.wish != null));
        add(content, card, 8);
    }
}
