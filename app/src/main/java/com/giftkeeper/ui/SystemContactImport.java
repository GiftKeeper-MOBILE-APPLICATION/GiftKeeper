package com.giftkeeper.ui;

import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.os.Handler;
import android.os.Looper;
import android.provider.ContactsContract;
import android.provider.ContactsContract.CommonDataKinds;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleOwner;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.giftkeeper.R;
import com.giftkeeper.data.GiftDatabase.Contact;
import com.giftkeeper.data.GiftDatabase.ContactDetails;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.data.GiftRepository.SaveStatus;
import com.giftkeeper.domain.ContactImportParser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import static com.giftkeeper.ui.Ui.*;

/**
 * First-round Android contacts import. It imports only names and recurring
 * birthdays, keeps all data on-device, and reports duplicate contacts instead
 * of creating another copy.
 */
final class SystemContactImport {
    private static final ExecutorService READER = Executors.newSingleThreadExecutor();

    private final Pages page;
    private final Context context;
    private final Lifecycle lifecycle;
    private final GiftRepository repository;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Adapter adapter = new Adapter();
    private final List<ImportEntry> entries = new ArrayList<>();
    private AlertDialog dialog;
    private Button selectAll;
    private TextView status;
    private boolean importing;

    private SystemContactImport(Pages page, GiftRepository repository) {
        this.page = page;
        context = page.requireContext();
        lifecycle = page.getViewLifecycleOwner().getLifecycle();
        this.repository = repository;
    }

    static void open(Pages page, GiftRepository repository) {
        new SystemContactImport(page, repository).load();
    }

    private void load() {
        AlertDialog loading = new AlertDialog.Builder(context)
                .setTitle("导入系统联系人")
                .setMessage("正在读取系统通讯录…")
                .setCancelable(false)
                .create();
        showDialog(loading);

        Set<String> existingNames = new HashSet<>();
        List<ContactDetails> current = repository.contacts().getValue();
        if (current != null) {
            for (ContactDetails details : current) {
                existingNames.add(details.contact.name.toLowerCase(Locale.ROOT));
            }
        }

        READER.execute(() -> {
            LoadResult result;
            try {
                result = LoadResult.success(readContacts(context.getContentResolver(), existingNames));
            } catch (RuntimeException failure) {
                result = LoadResult.error();
            }
            LoadResult loaded = result;
            main.post(() -> {
                loading.dismiss();
                if (!hasView()) return;
                if (loaded.error) {
                    toast("读取通讯录失败，请稍后重试");
                } else if (loaded.entries.isEmpty()) {
                    showEmpty();
                } else {
                    entries.addAll(loaded.entries);
                    showPicker();
                }
            });
        });
    }

    private static List<ImportEntry> readContacts(ContentResolver resolver, Set<String> existingNames) {
        List<ImportEntry> result = new ArrayList<>();
        if (resolver == null) return result;

        java.util.Map<Long, String> birthdays = readBirthdays(resolver);
        String[] projection = {
                ContactsContract.Contacts._ID,
                ContactsContract.Contacts.DISPLAY_NAME
        };
        String selection = ContactsContract.Contacts.DISPLAY_NAME + " IS NOT NULL";
        String order = ContactsContract.Contacts.DISPLAY_NAME + " COLLATE LOCALIZED ASC";

        try (Cursor cursor = resolver.query(ContactsContract.Contacts.CONTENT_URI,
                projection, selection, null, order)) {
            if (cursor == null) return result;
            int idIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts._ID);
            int nameIndex = cursor.getColumnIndexOrThrow(ContactsContract.Contacts.DISPLAY_NAME);
            while (cursor.moveToNext()) {
                String name = cursor.getString(nameIndex);
                if (name == null || name.trim().isEmpty()) continue;
                name = name.trim();
                long id = cursor.getLong(idIndex);
                String birthday = birthdays.getOrDefault(id, "");
                boolean exists = existingNames.contains(name.toLowerCase(Locale.ROOT));
                result.add(new ImportEntry(name, birthday, exists));
            }
        }
        Collections.sort(result, (left, right) ->
                String.CASE_INSENSITIVE_ORDER.compare(left.name, right.name));
        return result;
    }

    private static java.util.Map<Long, String> readBirthdays(ContentResolver resolver) {
        java.util.Map<Long, String> birthdays = new java.util.HashMap<>();
        String[] projection = {
                CommonDataKinds.Event.CONTACT_ID,
                CommonDataKinds.Event.START_DATE
        };
        String selection = ContactsContract.Data.MIMETYPE + " = ? AND "
                + CommonDataKinds.Event.TYPE + " = ?";
        String[] selectionArgs = {
                CommonDataKinds.Event.CONTENT_ITEM_TYPE,
                String.valueOf(CommonDataKinds.Event.TYPE_BIRTHDAY)
        };
        try (Cursor cursor = resolver.query(ContactsContract.Data.CONTENT_URI,
                projection, selection, selectionArgs, null)) {
            if (cursor == null) return birthdays;
            int idIndex = cursor.getColumnIndexOrThrow(CommonDataKinds.Event.CONTACT_ID);
            int dateIndex = cursor.getColumnIndexOrThrow(CommonDataKinds.Event.START_DATE);
            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                String birthday = ContactImportParser.normalizeBirthday(cursor.getString(dateIndex));
                if (!birthday.isEmpty()) birthdays.put(id, birthday);
            }
        }
        return birthdays;
    }

    private void showEmpty() {
        showDialog(new AlertDialog.Builder(context)
                .setTitle("没有可导入的联系人")
                .setMessage("系统通讯录中没有带姓名的联系人。你仍可以手动创建联系人。")
                .setPositiveButton("知道了", null)
                .create());
    }

    private void showPicker() {
        LinearLayout content = column(context);
        content.setPadding(dp(context, 20), dp(context, 4), dp(context, 20), 0);

        TextView intro = text(context,
                "选择要保存到 GiftKeeper 的人。姓名和生日会写入本机，其他资料不会上传。", 14, false);
        add(content, intro, 0);

        status = text(context, "", 13, false);
        add(content, status, 10);

        RecyclerView list = new RecyclerView(context);
        list.setLayoutManager(new LinearLayoutManager(context));
        list.setAdapter(adapter);
        add(content, list, 8);
        LinearLayout.LayoutParams listParams = (LinearLayout.LayoutParams) list.getLayoutParams();
        listParams.height = dp(context, 330);
        list.setLayoutParams(listParams);

        selectAll = button(context, "全选可导入项", false, this::toggleAll);
        add(content, selectAll, 10);

        dialog = new AlertDialog.Builder(context)
                .setTitle("导入联系人")
                .setView(content)
                .setNegativeButton("取消", null)
                .setPositiveButton("导入选中项", null)
                .create();
        dialog.setOnShowListener(ignored -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> startImport());
            updateSelection();
        });
        showDialog(dialog);
    }

    private void toggleAll() {
        boolean allSelected = true;
        for (ImportEntry entry : entries) {
            if (entry.selectable() && !entry.selected) {
                allSelected = false;
                break;
            }
        }
        for (ImportEntry entry : entries) {
            if (entry.selectable()) entry.selected = !allSelected;
        }
        adapter.notifyItemRangeChanged(0, entries.size());
        updateSelection();
    }

    private void updateSelection() {
        int selected = 0;
        int selectable = 0;
        int existing = 0;
        boolean allSelected = true;
        for (ImportEntry entry : entries) {
            if (entry.alreadyExists) {
                existing++;
            } else {
                selectable++;
                if (entry.selected) selected++;
                else allSelected = false;
            }
        }
        status.setText(context.getString(R.string.contact_import_summary,
                entries.size(), selectable, existing));
        selectAll.setText(allSelected && selectable > 0 ? "取消全选" : "全选可导入项");
        selectAll.setEnabled(!importing && selectable > 0);
        if (dialog != null) {
            Button positive = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            positive.setEnabled(selected > 0 && !importing);
            positive.setText(selected == 0
                    ? "导入选中项"
                    : context.getString(R.string.contact_import_selected, selected));
        }
    }

    private void startImport() {
        if (importing) return;
        List<ImportEntry> queue = new ArrayList<>();
        for (ImportEntry entry : entries) {
            if (entry.selectable() && entry.selected) queue.add(entry);
        }
        if (queue.isEmpty()) return;

        importing = true;
        dialog.setCancelable(false);
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);
        selectAll.setEnabled(false);
        adapter.notifyItemRangeChanged(0, entries.size());
        updateSelection();
        importNext(queue, 0, 0, 0, 0);
    }

    private void importNext(List<ImportEntry> queue, int index, int saved, int skipped, int failed) {
        if (index >= queue.size()) {
            finishImport(saved, skipped, failed);
            return;
        }
        ImportEntry entry = queue.get(index);
        if (hasView()) {
            status.setText(context.getString(R.string.contact_import_progress,
                    index + 1, queue.size(), entry.name));
        }

        Contact contact = new Contact();
        contact.name = entry.name;
        contact.relationship = "";
        contact.note = "";
        repository.saveContact(contact, entry.birthday, false, outcome -> {
            int nextSaved = saved + (outcome == SaveStatus.SAVED ? 1 : 0);
            int nextSkipped = skipped + (outcome == SaveStatus.DUPLICATE ? 1 : 0);
            int nextFailed = failed + (outcome == SaveStatus.FAILED ? 1 : 0);
            importNext(queue, index + 1, nextSaved, nextSkipped, nextFailed);
        });
    }

    private void finishImport(int saved, int skipped, int failed) {
        importing = false;
        if (dialog != null && dialog.isShowing()) dialog.dismiss();
        if (!hasView()) return;

        String message = "成功导入 " + saved + " 位联系人。";
        if (skipped > 0) message += "\n跳过 " + skipped + " 位同名联系人，避免重复创建。";
        if (failed > 0) message += "\n" + failed + " 位保存失败，可稍后重试。";
        if (failed == 0 && skipped == 0) message += "\n生日已按系统通讯录自动带入。";

        showDialog(new AlertDialog.Builder(context)
                .setTitle(saved > 0 ? "导入完成" : "没有新增联系人")
                .setMessage(message)
                .setPositiveButton(saved > 0 ? "查看通讯录" : "返回",
                        (ignored, which) -> {
                            if (saved > 0) page.host().tab(Pages.CONTACTS);
                        })
                .create());
    }

    private boolean hasView() {
        return lifecycle.getCurrentState() != Lifecycle.State.DESTROYED;
    }

    private void showDialog(AlertDialog window) {
        DefaultLifecycleObserver observer = new DefaultLifecycleObserver() {
            @Override public void onDestroy(@NonNull LifecycleOwner owner) {
                window.dismiss();
            }
        };
        lifecycle.addObserver(observer);
        window.setOnDismissListener(ignored -> lifecycle.removeObserver(observer));
        window.show();
    }

    private void toast(String message) {
        page.toast(message);
    }

    private final class Adapter extends RecyclerView.Adapter<Holder> {
        @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new Holder(parent.getContext());
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            ImportEntry entry = entries.get(position);
            holder.check.setOnCheckedChangeListener(null);
            holder.check.setText(entry.name);
            holder.check.setChecked(entry.selected);
            holder.check.setEnabled(!importing && entry.selectable());
            holder.check.setOnCheckedChangeListener((button, checked) -> {
                entry.selected = checked;
                updateSelection();
            });

            String birthday = entry.birthday.isEmpty() ? "未设置生日" : "生日  " + entry.birthday;
            holder.detail.setText(entry.alreadyExists ? "已在 GiftKeeper 中，将跳过" : birthday);
            holder.detail.setTextColor(entry.alreadyExists ? INK_ORANGE : SECONDARY);
            holder.root.setAlpha(entry.selectable() ? 1f : 0.58f);
        }

        @Override public int getItemCount() {
            return entries.size();
        }
    }

    private static final class Holder extends RecyclerView.ViewHolder {
        final LinearLayout root;
        final CheckBox check;
        final TextView detail;

        Holder(Context context) {
            super(column(context));
            root = (LinearLayout) itemView;
            root.setPadding(dp(context, 6), dp(context, 4), dp(context, 6), dp(context, 6));
            root.setBackground(round(context, SURFACE, CARD_RADIUS));
            RecyclerView.LayoutParams params = new RecyclerView.LayoutParams(-1, -2);
            params.bottomMargin = dp(context, 8);
            root.setLayoutParams(params);
            check = new CheckBox(context);
            check.setTextSize(16);
            check.setTextColor(TEXT);
            check.setMinHeight(dp(context, 48));
            detail = text(context, "", 13, false);
            detail.setPadding(dp(context, 48), 0, dp(context, 8), dp(context, 9));
            add(root, check, 0);
            add(root, detail, 0);
        }
    }

    private static final class ImportEntry {
        final String name;
        final String birthday;
        final boolean alreadyExists;
        boolean selected;

        ImportEntry(String name, String birthday, boolean alreadyExists) {
            this.name = name;
            this.birthday = birthday;
            this.alreadyExists = alreadyExists;
        }

        boolean selectable() {
            return !alreadyExists;
        }
    }

    private static final class LoadResult {
        final List<ImportEntry> entries;
        final boolean error;

        private LoadResult(List<ImportEntry> entries, boolean error) {
            this.entries = entries;
            this.error = error;
        }

        static LoadResult success(List<ImportEntry> entries) {
            return new LoadResult(entries, false);
        }

        static LoadResult error() {
            return new LoadResult(Collections.emptyList(), true);
        }
    }
}
