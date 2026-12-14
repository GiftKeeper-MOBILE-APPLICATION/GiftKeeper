package com.giftkeeper.ui;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.view.View;
import android.widget.*;
import java.io.IOException;
import java.security.GeneralSecurityException;
import static com.giftkeeper.ui.Ui.*;

final class DeepSeekSettings {
    static void addTo(LinearLayout content) {
        Context context = content.getContext();
        DeepSeekKey key = new DeepSeekKey(context);
        LinearLayout card = column(context);
        surface(card, 16);
        add(content, card, 24);
        add(card, text(context, "DeepSeek API", 24, true), 0);
        TextView status = text(context, "", 16, true);
        add(card, status, 8);
        add(card, text(context, "保存后，送礼助手会将你提交的问题发送给 DeepSeek。密钥加密保存在本机，调用费用由你的 DeepSeek 账户支付。", 15, false), 8);
        EditText input = new EditText(context);
        input.setHint("输入 DeepSeek API 密钥");
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        input.setSaveEnabled(false);
        input.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        add(card, input, 12);
        Button save = button(context, "保存密钥", true, () -> {});
        Button remove = button(context, "删除密钥", false, () -> {});
        add(card, save, 8);
        add(card, remove, 8);
        Runnable refresh = () -> {
            boolean active = key.configured();
            status.setText(active ? "已保存密钥 · deepseek-flash" : "尚未配置");
            remove.setVisibility(active ? View.VISIBLE : View.GONE);
            save.setText(active ? "更换密钥" : "保存密钥");
            input.setText("");
            input.clearFocus();
        };
        save.setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (!value.matches("[!-~]{10,512}")) {
                input.setError("请输入完整的 API 密钥");
                return;
            }
            try {
                key.save(value);
                refresh.run();
                Toast.makeText(context, "已保存 DeepSeek 密钥", Toast.LENGTH_SHORT).show();
            } catch (GeneralSecurityException | IOException | java.security.ProviderException failure) {
                input.setError("密钥保存失败，请重试");
            }
        });
        remove.setOnClickListener(v -> new AlertDialog.Builder(context)
                .setTitle("删除本机保存的 DeepSeek 密钥？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    key.clear();
                    refresh.run();
                }).show());
        refresh.run();
    }
}
