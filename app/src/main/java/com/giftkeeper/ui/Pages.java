package com.giftkeeper.ui;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.giftkeeper.GiftKeeperApp;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.*;
import com.giftkeeper.data.GiftRepository.SaveStatus;
import com.giftkeeper.domain.DiscoveryCatalog;
import com.giftkeeper.domain.ReminderManager;
import com.giftkeeper.scheduling.ReminderScheduler;
import java.time.LocalDate;
import java.util.*;
import static com.giftkeeper.ui.Ui.*;

public final class Pages extends Fragment {
    static final int HOME = 0, CONTACTS = 1, SETTINGS = 3, DETAIL = 4, EDIT = 5,
            DISCOVER = 9, CENTER = 10, POST = 11, CONTACT_ADD = 13, ASSISTANT = 14, RECIPIENTS = 15,
            HISTORY = 16, ASSISTANT_RECIPIENTS = 17;

    private int route;
    private long id;
    private boolean focusWishes;
    private boolean deleting;
    private LinearLayout page;
    private GiftViewModel model;
    private ContactEditor editor;
    private CalendarHome calendar;
    private DiscoveryPages discovery;
    private GiftAssistantPage assistant;
    private ImageButton discoveryFilter;
    private ProfilePage profile;
    private Bundle previousView;
    private Runnable updateStatus;
    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (updateStatus != null) updateStatus.run();
                if (model != null) model.app.reminders.requestRefresh();
            });
    private final ActivityResultLauncher<String> contactPermission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (getView() == null) return;
                if (granted) {
                    SystemContactImport.open(this, model.app.repository);
                } else {
                    toast("未授权读取通讯录，无法导入联系人");
                }
            });

    static Pages page(int route, long contactId, boolean showWishes) {
        Pages fragment = new Pages();
        Bundle args = new Bundle();
        args.putInt("route", route);
        args.putLong("id", contactId);
        args.putBoolean("wishes", showWishes);
        fragment.setArguments(args);
        return fragment;
    }

    static Pages forPost(int route, String id) {
        Pages result = page(route, 0, false);
        result.requireArguments().putString("post", id);
        return result;
    }

    @Override public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup parent, Bundle state) {
        route = requireArguments().getInt("route");
        id = requireArguments().getLong("id");
        focusWishes = state == null ? requireArguments().getBoolean("wishes") : state.getBoolean("focusWishes");
        Context context = requireContext();
        page = column(context);
        if (route == CENTER) return page;
        LinearLayout toolbar = new LinearLayout(context);
        toolbar.setPadding(dp(context, 20), dp(context, 7), dp(context, 20), dp(context, 12));
        toolbar.setGravity(Gravity.CENTER_VERTICAL);
        boolean nested = route != HOME && route != CONTACTS && route != DISCOVER;
        if (!nested) {
            toolbar.setMinimumHeight(toolbar.getPaddingTop() + dp(context, ICON_BUTTON_SIZE)
                    + toolbar.getPaddingBottom());
        }
        if (nested) {
            toolbar.addView(iconButton(context, R.drawable.ic_back, "返回", LINEN, () -> host().back()));
        }
        String title = pageTitle();
        if (!title.isEmpty()) {
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
            if (nested) titleParams.setMarginStart(dp(context, 12));
            toolbar.addView(text(context, title, 28, true), titleParams);
        }
        if (route == CONTACTS) {
            toolbar.addView(iconButton(context, R.drawable.ic_add, "新增联系人", ACCENT,
                    () -> host().feature(CONTACT_ADD, 0)));
        }
        if (route == DISCOVER) {
            discoveryFilter = iconButton(context, R.drawable.ic_filter, "筛选", LINEN,
                    () -> discovery.showFilters());
            toolbar.addView(discoveryFilter);
        }
        if (route == ASSISTANT && id == 0) {
            toolbar.addView(iconButton(context, R.drawable.ic_recipient, "按联系人推荐", LINEN,
                    () -> host().feature(ASSISTANT_RECIPIENTS, 0)));
        }
        add(page, toolbar, 4);
        return page;
    }

    private String pageTitle() {
        return switch (route) {
            case HOME -> "心愿日历";
            case CONTACTS -> "通讯录";
            case SETTINGS -> "设置";
            case DETAIL -> "联系人详情";
            case EDIT -> id == 0 ? "新增联系人" : "编辑联系人";
            case DISCOVER -> "发现";
            case POST -> "";
            case CONTACT_ADD -> "新增联系人";
            case ASSISTANT -> id == 0 ? "送礼助手" : "礼物智能推荐助手";
            case ASSISTANT_RECIPIENTS -> "选择收礼人";
            case RECIPIENTS -> "选择收礼人";
            case HISTORY -> "往来历史";
            default -> "页面已更新";
        };
    }

    @Override public void onViewCreated(@NonNull View view, Bundle state) {
        model = new ViewModelProvider(requireActivity()).get(GiftViewModel.class);
        Bundle uiState = state != null ? state : previousView;
        switch (route) {
            case HOME:
                calendar = new CalendarHome(this, scrollContent(), uiState);
                model.dashboard.observe(getViewLifecycleOwner(), data -> calendar.update(data));
                break;
            case CONTACTS:
                contacts();
                break;
            case CONTACT_ADD:
                addContact();
                break;
            case DETAIL:
                detail();
                break;
            case EDIT:
                editor = new ContactEditor(this, model.app.repository, id, uiState);
                page.addView(editor.view(), new LinearLayout.LayoutParams(-1, 0, 1));
                model.app.repository.contacts().observe(getViewLifecycleOwner(), rows -> {
                    if (id == 0) return;
                    ContactDetails contact = find(rows);
                    if (contact == null) host().tab(CONTACTS);
                    else editor.bind(contact);
                });
                break;
            case SETTINGS:
                settings();
                break;
            case DISCOVER:
                discovery = new DiscoveryPages(this, model.app.repository, uiState);
                discovery.feed(page, discoveryFilter);
                break;
            case CENTER:
                profile = new ProfilePage(this, model.app.repository,
                        model.app.settings.profileId(), page, uiState);
                break;
            case HISTORY:
                add(scrollContent(), text(requireContext(), "暂无往来记录", 16, false), 0);
                break;
            case POST:
                discovery = new DiscoveryPages(this, model.app.repository, uiState);
                discovery.post(scrollContent(), currentPost());
                break;
            case RECIPIENTS:
                recipients(currentPost());
                break;
            case ASSISTANT:
                if (id == 0) {
                    new GiftQuestionPage(this, page,
                            new ViewModelProvider(this).get(GiftQuestionViewModel.class));
                } else {
                    assistant = new GiftAssistantPage(this, model.app.repository, uiState);
                    assistant.showRecommendations(scrollContent(), id);
                }
                break;
            case ASSISTANT_RECIPIENTS:
                assistant = new GiftAssistantPage(this, model.app.repository, uiState);
                assistant.showRecipients(page);
                break;
            default:
                add(scrollContent(), text(requireContext(), "请返回后重新选择入口。", 16, false), 0);
        }
    }

    @Override public void onResume() {
        super.onResume();
        if (updateStatus != null) updateStatus.run();
    }

    @Override public void onSaveInstanceState(@NonNull Bundle state) {
        state.putBoolean("focusWishes", focusWishes);
        saveViewState(state);
        super.onSaveInstanceState(state);
    }

    @Override public void onDestroyView() {
        previousView = new Bundle();
        saveViewState(previousView);
        if (discovery != null) discovery.close();
        page = null;
        editor = null;
        calendar = null;
        discovery = null;
        assistant = null;
        discoveryFilter = null;
        profile = null;
        updateStatus = null;
        super.onDestroyView();
    }

    MainActivity host() { return (MainActivity) requireActivity(); }

    private void saveViewState(Bundle state) {
        if (editor != null) editor.saveState(state);
        if (calendar != null) calendar.save(state);
        if (discovery != null) discovery.save(state);
        if (assistant != null) assistant.save(state);
        if (profile != null) profile.save(state);
    }

    private void addContact() {
        Context context = requireContext();
        LinearLayout content = scrollContent();
        add(content, button(context, "创建联系人", true, () -> host().edit(0)), 0);
        add(content, button(context, "导入联系人", false, this::importContacts), 10);
    }

    private void importContacts() {
        if (requireContext().checkSelfPermission(Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            SystemContactImport.open(this, model.app.repository);
        } else {
            contactPermission.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private DiscoveryCatalog.Post currentPost() {
        return DiscoveryCatalog.find(requireArguments().getString("post"));
    }

    private void recipients(DiscoveryCatalog.Post post) {
        Context context = requireContext();
        if (post == null) {
            add(scrollContent(), text(context, "未找到这条推荐", 16, false), 0);
            return;
        }
        LinearLayout intro = column(context);
        int inset = dp(context, 20);
        intro.setPadding(inset, 0, inset, 0);
        add(intro, text(context, post.title, 20, true), 0);
        add(intro, text(context, "选择联系人，将这份礼物加入对方的心愿单。", 14, false), 4);
        page.addView(intro);
        Rows adapter = new Rows();
        page.addView(list(context, adapter), new LinearLayout.LayoutParams(-1, 0, 1));
        model.app.repository.contacts().observe(getViewLifecycleOwner(), entries -> {
            List<Row> rows = new ArrayList<>();
            for (ContactDetails entry : entries) {
                Contact contact = entry.contact;
                rows.add(new Row(contact.name, contact.relationship, () -> confirmRecipient(contact, post)));
            }
            if (rows.isEmpty()) rows.add(new Row("暂无联系人", "前往通讯录",
                    () -> host().tab(CONTACTS)));
            adapter.submit(rows);
        });
    }

    private void confirmRecipient(Contact contact, DiscoveryCatalog.Post post) {
        new AlertDialog.Builder(requireContext()).setTitle("加入 " + contact.name + " 的心愿单")
                .setMessage(post.title)
                .setNegativeButton("取消", null)
                .setPositiveButton("加入心愿单", (dialog, which) ->
                        model.app.repository.addGiftWish(contact.contactId, post.title, status -> {
                            if (!isAdded() || getView() == null) return;
                            if (status == SaveStatus.SAVED) {
                                toast("已加入联系人的心愿单");
                                host().detail(contact.contactId, true);
                            } else {
                                toast("心愿单更新失败");
                            }
                        })).show();
    }

    private void contacts() {
        Rows adapter = new Rows();
        page.addView(list(requireContext(), adapter), new LinearLayout.LayoutParams(-1, 0, 1));
        model.app.repository.contacts().observe(getViewLifecycleOwner(), entries -> {
            List<Row> rows = new ArrayList<>();
            for (ContactDetails data : entries) {
                Contact contact = data.contact;
                String subtitle = contact.relationship;
                if (!contact.note.isEmpty()) {
                    subtitle = subtitle.isEmpty() ? contact.note : subtitle + "\n" + contact.note;
                }
                rows.add(new Row(contact.name, subtitle, () -> host().detail(contact.contactId, false)));
            }
            if (rows.isEmpty()) rows.add(new Row("还没有联系人", "", null));
            adapter.submit(rows);
        });
    }

    private ContactDetails find(List<ContactDetails> rows) {
        for (ContactDetails row : rows) if (row.contact.contactId == id) return row;
        return null;
    }

    private void detail() {
        Context context = requireContext();
        LinearLayout content = scrollContent();
        LinearLayout footer = new LinearLayout(context);
        footer.setBackgroundColor(SURFACE);
        footer.setPadding(dp(context, 20), dp(context, 10), dp(context, 20), dp(context, 10));
        Button edit = button(context, "编辑联系人", true, () -> host().edit(id));
        Button delete = button(context, "删除联系人", false, this::deleteContact);
        delete.setTextColor(INK_ORANGE);
        edit.setEnabled(false);
        delete.setEnabled(false);
        footer.addView(edit, new LinearLayout.LayoutParams(0, -1, 1));
        LinearLayout.LayoutParams deleteParams = new LinearLayout.LayoutParams(0, -1, 1);
        deleteParams.setMarginStart(dp(context, 10));
        footer.addView(delete, deleteParams);
        page.addView(footer, new LinearLayout.LayoutParams(-1, -2));

        model.app.repository.contacts().observe(getViewLifecycleOwner(), entries -> {
            ContactDetails data = find(entries);
            edit.setEnabled(data != null);
            delete.setEnabled(data != null);
            if (data == null) {
                if (!deleting) host().tab(HOME);
                return;
            }
            content.removeAllViews();
            TextView name = text(context, data.contact.name, 23, true);
            limit(name, 2);
            add(content, name, 0);
            if (!data.contact.relationship.isEmpty()) add(content, text(context, data.contact.relationship, 15, false), 4);
            if (!data.contact.note.isEmpty()) add(content, text(context, data.contact.note, 16, false), 8);
            add(content, ContactProfile.card(context, data), 16);
            showDates(content, data.events);
            LinearLayout wishesTitle = sectionHeader("心愿单");
            addSectionAction(wishesTitle, R.drawable.ic_add, "添加心愿", ACCENT,
                    () -> ContactEditor.wish(this, model.app.repository, id, null));
            addSectionAction(wishesTitle, R.drawable.ic_help, "礼物智能推荐助手", LINEN,
                    () -> host().feature(ASSISTANT, id));
            add(content, wishesTitle, 20);
            showWishes(content, data.wishes);
            if (focusWishes) {
                focusWishes = false;
                wishesTitle.post(() -> {
                    if (content.getParent() instanceof ScrollView) {
                        ((ScrollView) content.getParent()).smoothScrollTo(0, wishesTitle.getTop());
                    }
                });
            }
        });
    }

    private void showDates(LinearLayout content, List<Event> events) {
        Context context = content.getContext();
        for (Event event : events) {
            if (event.type == Event.BIRTHDAY) {
                add(content, text(context, "生日  " + event.dateValue, 15, false), 18);
                break;
            }
        }
        LinearLayout heading = sectionHeader("纪念日");
        addSectionAction(heading, R.drawable.ic_add, "添加纪念日", ACCENT,
                () -> AnniversaryEditor.show(this, model.app.repository, id, null));
        add(content, heading, 16);
        List<Event> anniversaries = new ArrayList<>();
        for (Event event : events) if (event.type == Event.ANNIVERSARY) anniversaries.add(event);
        anniversaries.sort(Comparator.comparingLong(event -> event.eventId));
        for (Event event : anniversaries) add(content, anniversaryRow(event), 8);
        if (anniversaries.isEmpty()) add(content, text(context, "还没有添加纪念日", 15, false), 8);
    }

    private View anniversaryRow(Event event) {
        Context context = requireContext();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(round(context, SURFACE, CARD_RADIUS));
        row.setPadding(dp(context, 8), dp(context, 5), dp(context, 8), dp(context, 5));
        LinearLayout details = column(context);
        details.setPadding(dp(context, 7), dp(context, 7), dp(context, 7), dp(context, 7));
        details.setMinimumHeight(dp(context, 48));
        details.setBackground(ripple(context, Color.TRANSPARENT, 12));
        details.setFocusable(true);
        details.setOnClickListener(view -> AnniversaryEditor.show(this, model.app.repository, id, event));
        TextView title = text(context, event.displayTitle(), 16, true);
        limit(title, 2);
        add(details, title, 0);
        String frequency = event.recurrence == Event.ANNUAL ? "每年" : "仅一次";
        add(details, text(context, event.dateValue + "  ·  " + frequency, 14, false), 3);
        row.addView(details, new LinearLayout.LayoutParams(0, -2, 1));
        Button remove = button(context, "删除", false, () -> deleteAnniversary(event));
        remove.setContentDescription("删除" + event.displayTitle());
        remove.setTextColor(INK_ORANGE);
        row.addView(remove, new LinearLayout.LayoutParams(-2, -2));
        return row;
    }

    private LinearLayout sectionHeader(String title) {
        Context context = requireContext();
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.addView(text(context, title, 18, true), new LinearLayout.LayoutParams(0, -2, 1));
        return row;
    }

    private void addSectionAction(LinearLayout row, int icon, String description, int background, Runnable action) {
        Context context = row.getContext();
        ImageButton button = iconButton(context, icon, description, background, action);
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) button.getLayoutParams();
        params.setMarginStart(dp(context, 8));
        row.addView(button, params);
    }

    private void deleteAnniversary(Event event) {
        new AlertDialog.Builder(requireContext()).setTitle("删除纪念日？")
                .setMessage(event.displayTitle() + "  " + event.dateValue)
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) ->
                        model.app.repository.deleteAnniversary(id, event.eventId, status -> {
                            if (isAdded() && getView() != null) {
                                toast(status == SaveStatus.SAVED ? "已删除纪念日" : "删除失败，请重试");
                            }
                        })).show();
    }

    private void showWishes(LinearLayout content, List<Wish> entries) {
        Context context = requireContext();
        List<Wish> ordered = new ArrayList<>(entries);
        Comparator<ReminderManager.ListKey> order = ReminderManager.businessOrder(LocalDate.now());
        ordered.sort(Comparator.comparing(wish -> new ReminderManager.ListKey(
                wish.status == Wish.OPEN ? ReminderManager.ListStatus.OPEN : ReminderManager.ListStatus.ARCHIVED,
                wish.priority, null, wish.wishId), order));
        for (Wish wish : ordered) {
            String priority = new String[]{"", "低", "中", "高"}[Math.max(Wish.LOW, Math.min(Wish.HIGH, wish.priority))];
            Button item = button(context, wish.title + "  ·  " + priority
                    + (wish.status == Wish.ARCHIVED ? "  ·  已归档" : ""), false,
                    () -> ContactEditor.wish(this, model.app.repository, id, wish));
            limit(item, 2);
            add(content, item, 8);
        }
        if (ordered.isEmpty()) add(content, text(context, "还没有记录心愿", 15, false), 8);
    }

    private void deleteContact() {
        new AlertDialog.Builder(requireContext()).setTitle("删除联系人？")
                .setMessage("此联系人的日期和心愿也会删除。")
                .setNegativeButton("取消", null).setPositiveButton("删除", (dialog, which) -> {
                    if (deleting) return;
                    deleting = true;
                    model.app.repository.deleteContact(id, outcome -> {
                            deleting = false;
                            if (!isAdded() || getView() == null) return;
                            toast(outcome == SaveStatus.SAVED ? "已删除" : "删除失败，请重试");
                            if (outcome == SaveStatus.SAVED) host().tab(CONTACTS);
                    });
                }).show();
    }

    private void settings() {
        Context context = requireContext();
        GiftKeeperApp app = model.app;
        LinearLayout content = scrollContent();
        Switch enabled = new Switch(context);
        enabled.setText("本地通知");
        enabled.setTextColor(TEXT);
        enabled.setTextSize(16);
        enabled.setMinHeight(dp(context, 48));
        enabled.setChecked(app.settings.snapshot().notifications);
        add(content, enabled, 0);
        TextView status = text(context, "", 15, false);
        add(content, status, 4);
        Button system = button(context, "打开系统通知设置", false, () -> {
            boolean appSettings = !app.reminders.appNotificationsAllowed() || app.reminders.needsPermission();
            Intent intent = new Intent(appSettings ? Settings.ACTION_APP_NOTIFICATION_SETTINGS
                    : Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.getPackageName())
                    .putExtra(Settings.EXTRA_CHANNEL_ID, ReminderScheduler.CHANNEL);
            startActivity(intent);
        });
        add(content, system, 12);
        Button days = button(context, "", true, this::chooseDays);
        add(content, days, 24);
        DeepSeekSettings.addTo(content);
        updateStatus = () -> {
            boolean on = app.settings.snapshot().notifications;
            boolean blocked = app.reminders.needsPermission() || !app.reminders.appNotificationsAllowed();
            boolean channelOff = !app.reminders.channelAllowed();
            status.setText(!on ? "已关闭" : blocked ? "系统通知未授权" : channelOff ? "系统提醒渠道已关闭" : "已开启");
            system.setVisibility(on && (blocked || channelOff) ? View.VISIBLE : View.GONE);
            days.setText(getString(R.string.reminder_lead_days, app.settings.snapshot().leadDays));
        };
        enabled.setOnCheckedChangeListener((button, checked) -> {
            app.settings.setNotifications(checked);
            if (checked && app.reminders.needsPermission()) permission.launch(Manifest.permission.POST_NOTIFICATIONS);
        });
        app.settings.changes().observe(getViewLifecycleOwner(), ignored -> updateStatus.run());
        updateStatus.run();
    }

    private void chooseDays() {
        Context context = requireContext();
        NumberPicker picker = new NumberPicker(context);
        picker.setMinValue(0);
        picker.setMaxValue(30);
        picker.setWrapSelectorWheel(false);
        picker.setValue(model.app.settings.snapshot().leadDays);
        LinearLayout field = column(context);
        field.setPadding(dp(context, 18), 0, dp(context, 18), 0);
        field.addView(picker);
        new AlertDialog.Builder(context).setTitle("提前提醒天数")
                .setView(field).setNegativeButton("取消", null).setPositiveButton("保存", (dialog, which) -> {
                    picker.clearFocus();
                    model.app.settings.setLeadDays(picker.getValue());
                }).show();
    }

    private LinearLayout scrollContent() {
        Context context = requireContext();
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        LinearLayout content = column(context);
        content.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 24));
        scroll.addView(content);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return content;
    }

    void toast(String message) { Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show(); }
}
