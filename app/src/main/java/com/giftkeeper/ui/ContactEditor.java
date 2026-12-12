package com.giftkeeper.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import com.giftkeeper.data.GiftDatabase.*;
import com.giftkeeper.data.GiftRepository;
import com.giftkeeper.data.GiftRepository.SaveStatus;
import com.giftkeeper.domain.ReminderManager;
import com.giftkeeper.domain.Zodiac;
import static com.giftkeeper.ui.Ui.*;

final class ContactEditor {
    private static final String[] RELATIONSHIPS = {"未设置", "家人", "恋人", "挚友", "同学", "同事", "其他"};
    private static final String[] MBTI = {"INTJ", "INTP", "ENTJ", "ENTP", "INFJ", "INFP", "ENFJ",
            "ENFP", "ISTJ", "ISFJ", "ESTJ", "ESFJ", "ISTP", "ISFP", "ESTP", "ESFP"};
    private final Pages page;
    private final GiftRepository repository;
    private final long id;
    private final ScrollView scroll;
    private final EditText name, note, birthday, hometown, interests;
    private final Spinner relationship;
    private final Button[] mbtiCells = new Button[MBTI.length];
    private String mbti = "";
    private final Button save;
    private boolean bound;

    ContactEditor(Pages page, GiftRepository repository, long id, Bundle state) {
        this.page = page;
        this.repository = repository;
        this.id = id;
        Context context = page.requireContext();
        scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        LinearLayout fields = column(context);
        fields.setFocusableInTouchMode(true);
        fields.setPadding(dp(context, 20), 0, dp(context, 20), dp(context, 26));
        scroll.addView(fields);
        name = field(fields, "姓名（必填）", "姓名", false);
        relationship = picker(fields, "关系", RELATIONSHIPS);
        birthday = field(fields, "生日（每年）", "MM-DD，例如 02-29", false);
        TextView sign = text(context, "星座将根据生日自动匹配", 14, false);
        add(fields, sign, 3);
        birthday.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                String zodiac = Zodiac.fromBirthday(value.toString().trim());
                sign.setText(zodiac.isEmpty() ? "星座将根据生日自动匹配" : "星座  " + zodiac);
                sign.setTextColor(zodiac.isEmpty() ? SECONDARY : INK_ORANGE);
            }
            @Override public void afterTextChanged(Editable value) {}
        });
        note = field(fields, "备注", "选填", true);
        add(fields, text(context, "联系人画像", 19, true), 22);
        addMbtiGrid(fields);
        hometown = field(fields, "家乡", "选填", false);
        interests = field(fields, "兴趣标签", "可用逗号分隔，例如 咖啡、阅读", false);
        hometown.setFilters(new InputFilter[]{new InputFilter.LengthFilter(40)});
        interests.setFilters(new InputFilter[]{new InputFilter.LengthFilter(160)});
        save = button(context, "保存", true, () -> submit(false));
        add(fields, save, 20);
        bound = id == 0 || state != null && state.getBoolean("editor");
        if (bound && state != null) {
            name.setText(state.getString("editName"));
            relationship.setSelection(state.getInt("editRelationship"));
            birthday.setText(state.getString("editBirthday"));
            note.setText(state.getString("editNote"));
            selectMbti(state.getString("editMbtiType", ""));
            hometown.setText(state.getString("editHometown"));
            interests.setText(state.getString("editInterests"));
        }
        fields.setVisibility(bound ? View.VISIBLE : View.INVISIBLE);
    }

    View view() { return scroll; }

    void bind(ContactDetails details) {
        if (bound) return;
        bound = true;
        name.setText(details.contact.name);
        note.setText(details.contact.note);
        selectMbti(details.contact.mbti);
        hometown.setText(details.contact.hometown);
        interests.setText(details.contact.interests);
        for (int i = 1; i < RELATIONSHIPS.length; i++) {
            if (RELATIONSHIPS[i].equals(details.contact.relationship)) relationship.setSelection(i);
        }
        for (Event event : details.events) {
            if (event.type == Event.BIRTHDAY) {
                birthday.setText(event.dateValue);
                break;
            }
        }
        ((View) name.getParent()).setVisibility(View.VISIBLE);
    }

    void saveState(Bundle state) {
        state.putBoolean("editor", bound);
        state.putString("editName", value(name));
        state.putInt("editRelationship", relationship.getSelectedItemPosition());
        state.putString("editBirthday", value(birthday));
        state.putString("editNote", value(note));
        state.putString("editMbtiType", mbti);
        state.putString("editHometown", value(hometown));
        state.putString("editInterests", value(interests));
    }

    private void submit(boolean confirm) {
        String person = value(name);
        String birthdayValue = value(birthday);
        if (person.isEmpty()) {
            error(name, "请填写姓名");
            return;
        }
        if (!birthdayValue.isEmpty() && !ReminderManager.isValid(birthdayValue, true)) {
            error(birthday, "请输入有效的 MM-DD 日期");
            return;
        }

        Contact contact = new Contact();
        contact.contactId = id;
        contact.name = person;
        contact.relationship = choice(relationship);
        contact.note = value(note);
        contact.mbti = mbti;
        contact.hometown = value(hometown);
        contact.interests = value(interests);
        save.setEnabled(false);
        repository.saveContact(contact, birthdayValue, confirm, status -> {
                    if (!page.isAdded() || !scroll.isAttachedToWindow()) return;
                    save.setEnabled(true);
                    if (status == SaveStatus.DUPLICATE) {
                        new AlertDialog.Builder(page.requireContext()).setTitle("已有同名联系人")
                                .setMessage("可以继续保存这份档案。")
                                .setNegativeButton("返回修改", null)
                                .setPositiveButton("仍然保存", (dialog, which) -> submit(true)).show();
                    } else if (status == SaveStatus.SAVED) {
                        page.toast("已保存");
                        if (id == 0) page.host().tab(Pages.CONTACTS);
                        else page.host().back();
                    } else {
                        page.toast("保存失败，请重试");
                    }
                });
    }

    static void wish(Pages page, GiftRepository repository, long contactId, Wish current) {
        Context context = page.requireContext();
        LinearLayout form = column(context);
        form.setPadding(dp(context, 20), 0, dp(context, 20), 0);
        EditText title = field(form, "心愿名称", "名称", false);
        Spinner priority = picker(form, "优先级", new String[]{"低", "中", "高"});
        CheckBox archive = new CheckBox(context);
        archive.setText("已归档");
        archive.setMinHeight(dp(context, 48));
        add(form, archive, 8);
        priority.setSelection(current == null ? 1 : Math.max(0, Math.min(2, current.priority - 1)));
        if (current != null) {
            title.setText(current.title);
            archive.setChecked(current.status == Wish.ARCHIVED);
        }
        ScrollView scroll = new ScrollView(context);
        scroll.addView(form);
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(current == null ? "添加心愿" : "编辑心愿").setView(scroll)
                .setNegativeButton("取消", null).setPositiveButton("保存", null);
        if (current != null) builder.setNeutralButton("删除", (dialog, which) ->
                new AlertDialog.Builder(context).setTitle("删除这条心愿？").setNegativeButton("取消", null)
                        .setPositiveButton("删除", (confirm, button) ->
                                repository.deleteWish(current, outcome -> {
                                    if (page.isAdded() && page.getView() != null)
                                        page.toast(outcome == SaveStatus.SAVED ? "已删除" : "删除失败，请重试");
                                })).show());
        AlertDialog dialog = builder.show();
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setOnClickListener(view -> {
            String value = value(title);
            if (value.isEmpty()) {
                error(title, "请填写心愿名称");
                return;
            }
            Wish wish = new Wish();
            if (current != null) wish.wishId = current.wishId;
            wish.contactId = contactId;
            wish.title = value;
            wish.priority = priority.getSelectedItemPosition() + 1;
            wish.status = archive.isChecked() ? Wish.ARCHIVED : Wish.OPEN;
            save.setEnabled(false);
            repository.saveWish(wish, outcome -> {
                if (!page.isAdded() || page.getView() == null || !dialog.isShowing()) return;
                save.setEnabled(true);
                if (outcome == SaveStatus.SAVED) dialog.dismiss();
                page.toast(outcome == SaveStatus.SAVED ? "已保存" : "保存失败，请重试");
            });
        });
    }

    private static String value(EditText field) { return field.getText().toString().trim(); }

    private static String choice(Spinner spinner) {
        return spinner.getSelectedItemPosition() <= 0 ? "" : (String) spinner.getSelectedItem();
    }

    private void addMbtiGrid(LinearLayout fields) {
        Context context = fields.getContext();
        label(fields, "MBTI（选填）");
        for (int row = 0; row < 4; row++) {
            LinearLayout line = new LinearLayout(context);
            for (int column = 0; column < 4; column++) {
                int i = row * 4 + column;
                String value = MBTI[i];
                Button cell = button(context, value, false, () -> selectMbti(value.equals(mbti) ? "" : value));
                cell.setTextSize(14);
                cell.setPadding(0, 0, 0, 0);
                cell.setSingleLine(true);
                LinearLayout.LayoutParams frame = new LinearLayout.LayoutParams(0, dp(context, 48), 1);
                if (column > 0) frame.setMarginStart(dp(context, 6));
                line.addView(cell, frame);
                mbtiCells[i] = cell;
            }
            add(fields, line, 6);
        }
    }

    private void selectMbti(String value) {
        mbti = value;
        for (int i = 0; i < MBTI.length; i++) {
            Button cell = mbtiCells[i];
            boolean selected = MBTI[i].equals(value);
            cell.setSelected(selected);
            font(cell, selected);
            tint(cell, selected);
        }
    }

    private static void error(EditText field, String message) {
        field.requestFocus();
        field.setError(message);
    }

    private static TextView label(LinearLayout fields, String title) {
        TextView label = text(fields.getContext(), title, 15, true);
        add(fields, label, 12);
        return label;
    }

    static EditText field(LinearLayout fields, String title, String hint, boolean multi) {
        TextView caption = label(fields, title);
        EditText result = input(fields, hint, multi);
        result.setId(View.generateViewId());
        caption.setLabelFor(result.getId());
        return result;
    }

    private static EditText input(LinearLayout fields, String hint, boolean multi) {
        Context context = fields.getContext();
        EditText input = new EditText(context);
        font(input, false);
        input.setTextSize(16);
        input.setMinHeight(dp(context, 48));
        input.setHint(hint);
        input.setInputType(InputType.TYPE_CLASS_TEXT | (multi ? InputType.TYPE_TEXT_FLAG_MULTI_LINE : 0));
        input.setSingleLine(!multi);
        add(fields, input, 0);
        return input;
    }

    private static Spinner picker(LinearLayout fields, String title, String[] choices) {
        Context context = fields.getContext();
        TextView caption = label(fields, title);
        Spinner picker = new Spinner(context);
        picker.setId(View.generateViewId());
        caption.setLabelFor(picker.getId());
        ArrayAdapter<String> options = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, choices);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        picker.setAdapter(options);
        picker.setMinimumHeight(dp(context, 48));
        add(fields, picker, 0);
        return picker;
    }
}
