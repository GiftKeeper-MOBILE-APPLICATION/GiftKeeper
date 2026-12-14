package com.giftkeeper.ui;

import android.content.Context;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import com.giftkeeper.R;
import com.giftkeeper.domain.GiftQuestions;
import static com.giftkeeper.ui.Ui.*;

final class GiftQuestionPage {
    GiftQuestionPage(Pages page, LinearLayout parent, GiftQuestionViewModel model) {
        Context context = page.requireContext();
        parent.setFocusableInTouchMode(true);
        parent.requestFocus();
        LinearLayout body = column(context);
        int space = dp(context, 18);
        body.setPadding(space, 0, space, space);
        parent.addView(body, new LinearLayout.LayoutParams(-1, 0, 1));

        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        body.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        LinearLayout content = column(context);
        scroll.addView(content);
        LinearLayout welcome = column(context);
        welcome.setGravity(Gravity.CENTER);
        TextView mark = text(context, "?", 76, true);
        mark.setTextColor(ACCENT);
        mark.setGravity(Gravity.CENTER);
        mark.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        welcome.addView(mark);
        TextView greeting = text(context, "请问您需要什么帮助？", 22, true);
        greeting.setGravity(Gravity.CENTER);
        welcome.addView(greeting);
        content.addView(welcome, new LinearLayout.LayoutParams(-1, -2, 1));

        LinearLayout response = column(context);
        TextView prompt = text(context, "", 16, true);
        prompt.setBackground(round(context, YELLOW, CARD_RADIUS));
        int pad = dp(context, 14);
        prompt.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(-2, -2);
        right.gravity = Gravity.END;
        response.addView(prompt, right);
        LinearLayout card = column(context);
        surface(card, 16);
        TextView source = text(context, "", 14, true);
        source.setTextColor(INK_ORANGE);
        add(card, source, 0);
        TextView answer = text(context, "", 16, false);
        answer.setTextIsSelectable(true);
        answer.setLineSpacing(dp(context, 3), 1);
        answer.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(card, answer, 8);
        add(response, card, 12);
        add(content, response, 0);

        LinearLayout composer = column(context);
        surface(composer, 8);
        EditText question = new EditText(context);
        question.setHint("输入送礼问题…");
        question.setContentDescription("送礼问题");
        question.setTextSize(16);
        question.setTextColor(TEXT);
        question.setHintTextColor(SECONDARY);
        question.setMinLines(2);
        question.setMaxLines(4);
        question.setGravity(Gravity.TOP | Gravity.START);
        question.setBackground(null);
        question.setPadding(dp(context, 6), dp(context, 4), dp(context, 6), 0);
        question.setFilters(new InputFilter[]{new InputFilter.LengthFilter(GiftQuestions.MAX_QUESTION_LENGTH)});
        font(question, false);
        question.setText(model.draft());
        question.setSelection(question.length());
        add(composer, question, 0);
        LinearLayout examples = column(context);
        for (String example : new String[]{"朋友喜欢咖啡，送什么好？", "母亲节送妈妈什么礼物好？"}) {
            Button chip = button(context, example, false, () -> {
                question.setText(example);
                question.setSelection(question.length());
                question.requestFocus();
            });
            chip.setBackground(ripple(context, SURFACE, CARD_RADIUS));
            LinearLayout.LayoutParams wrap = new LinearLayout.LayoutParams(-2, -2);
            wrap.topMargin = dp(context, 8);
            examples.addView(chip, wrap);
        }
        add(content, examples, 0);
        LinearLayout actions = new LinearLayout(context);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        actions.addView(text(context, model.mode(), 13, false), new LinearLayout.LayoutParams(0, -2, 1));
        ImageButton submit = iconButton(context, R.drawable.ic_send, "发送", ACCENT, () -> {
            String value = question.getText().toString().trim();
            if (value.isEmpty()) {
                question.setError("请输入送礼问题");
                return;
            }
            context.getSystemService(InputMethodManager.class).hideSoftInputFromWindow(question.getWindowToken(), 0);
            question.clearFocus();
            model.ask(value);
            question.setText("");
        });
        submit.setBackground(ripple(context, ACCENT, 24));
        actions.addView(submit);
        add(composer, actions, 0);
        add(body, composer, 10);
        question.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                model.setDraft(text.toString());
            }
            @Override public void afterTextChanged(Editable text) {}
        });
        model.state().observe(page.getViewLifecycleOwner(), state -> {
            submit.setEnabled(!state.loading);
            submit.setAlpha(state.loading ? 0.45f : 1f);
            boolean empty = state.question.isEmpty();
            welcome.setVisibility(empty ? View.VISIBLE : View.GONE);
            examples.setVisibility(empty ? View.VISIBLE : View.GONE);
            response.setVisibility(empty ? View.GONE : View.VISIBLE);
            prompt.setText(state.question);
            source.setText(state.label);
            answer.setText(state.answer);
            answer.setVisibility(state.loading ? View.GONE : View.VISIBLE);
            scroll.scrollTo(0, 0);
        });
    }
}
