package com.giftkeeper.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputFilter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import com.giftkeeper.data.GiftDatabase.Event;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.data.GiftRepository.SaveStatus;
import com.giftkeeper.domain.ReminderManager;
import java.time.LocalDate;
import static com.giftkeeper.ui.Ui.*;

final class AnniversaryEditor {
    private static final String ANNUAL_HINT = "MM-DD，例如 12-31";
    private static final String ONCE_HINT = "YYYY-MM-DD，例如 2026-12-31";

    private AnniversaryEditor() {}

    static void show(Pages page, GiftRepository repository, long contactId, Event current) {
        Context context = page.requireContext();
        LinearLayout fields = column(context);
        int padding = dp(context, 20);
        fields.setPadding(padding, 0, padding, dp(context, 12));
        fields.setFocusableInTouchMode(true);
        EditText name = ContactEditor.field(fields, "名称（选填）", "例如 初次见面", false);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});

        Switch once = new Switch(context);
        once.setText("仅提醒一次");
        once.setMinHeight(dp(context, 48));
        once.setChecked(current != null && current.recurrence == Event.ONCE);
        add(fields, once, 8);

        EditText date = ContactEditor.field(fields, "日期", once.isChecked() ? ONCE_HINT : ANNUAL_HINT, false);
        date.setSelectAllOnFocus(true);
        if (current != null) {
            name.setText(current.title);
            date.setText(current.dateValue);
        }
        once.setOnCheckedChangeListener((button, single) -> {
            String value = date.getText().toString().trim();
            date.setError(null);
            date.setHint(single ? ONCE_HINT : ANNUAL_HINT);
            if (single) {
                LocalDate next = ReminderManager.occurrence(value, true, LocalDate.now());
                if (next != null) date.setText(next.toString());
            } else if (ReminderManager.isValid(value, false)) {
                date.setText(value.substring(5));
            }
        });

        ScrollView scroll = new ScrollView(context);
        scroll.addView(fields);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(current == null ? "添加纪念日" : "编辑纪念日")
                .setView(scroll)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", null)
                .show();
        fields.requestFocus();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(view -> {
            String value = date.getText().toString().trim();
            boolean annual = !once.isChecked();
            if (!ReminderManager.isValid(value, annual)) {
                date.requestFocus();
                date.setError(annual ? "请输入有效的 MM-DD 日期" : "请输入有效的 YYYY-MM-DD 日期");
                return;
            }
            save.setEnabled(false);
            repository.saveAnniversary(contactId, current == null ? 0 : current.eventId,
                    name.getText().toString(), value, annual ? Event.ANNUAL : Event.ONCE, status -> {
                        if (!page.isAdded() || page.getView() == null || !dialog.isShowing()) return;
                        if (status == SaveStatus.SAVED) {
                            dialog.dismiss();
                            page.toast("已保存纪念日");
                        } else {
                            save.setEnabled(true);
                            page.toast("保存失败，请重试");
                        }
                    });
        });
    }
}
