package com.giftkeeper.ui;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import java.security.GeneralSecurityException;
import org.json.JSONArray;
import com.giftkeeper.BuildConfig;
import com.giftkeeper.domain.GiftQuestions;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONException;
import org.json.JSONObject;

public final class GiftQuestionViewModel extends AndroidViewModel {
    private static final String DEEPSEEK_URL = "https://api.deepseek.com/chat/completions";
    private final DeepSeekKey key;

    public GiftQuestionViewModel(Application app) {
        super(app);
        key = new DeepSeekKey(app);
    }
    private static final int MAX_RESPONSE_BYTES = 24 * 1024;
    private final MutableLiveData<State> state = new MutableLiveData<>(new State(false, "", "", ""));
    private final ExecutorService requests = Executors.newSingleThreadExecutor();
    private String draft = "";

    LiveData<State> state() { return state; }

    String mode() {
        if (key.configured()) return "DeepSeek";
        return BuildConfig.GIFT_QUESTION_URL.isEmpty() ? "离线建议" : "联网回答";
    }

    String draft() { return draft; }

    void setDraft(String value) { draft = value; }

    void ask(String text) {
        String question = text.trim();
        State current = state.getValue();
        if (question.isEmpty() || question.length() > GiftQuestions.MAX_QUESTION_LENGTH
                || (current != null && current.loading)) return;
        boolean deepSeek = key.configured();
        if (!deepSeek && BuildConfig.GIFT_QUESTION_URL.isEmpty()) {
            state.setValue(offline(question, "离线建议"));
            return;
        }

        state.setValue(new State(true, "正在回答…", "", question));
        requests.execute(() -> {
            State answer;
            try {
                answer = new State(false, deepSeek ? "DeepSeek" : "大模型回答",
                        requestAnswer(question, deepSeek ? key.read() : null), question);
            } catch (GeneralSecurityException | java.security.ProviderException failure) {
                answer = offline(question, "请重新保存密钥 · 离线建议");
            } catch (IOException | JSONException | IllegalArgumentException failure) {
                answer = offline(question, failure instanceof ApiError ? failure.getMessage() + " · 离线建议" : "模型暂不可用 · 离线建议");
            }
            if (!Thread.currentThread().isInterrupted()) state.postValue(answer);
        });
    }

    private static State offline(String question, String label) {
        return new State(false, label, GiftQuestions.answer(question), question);
    }

    private static final class ApiError extends IOException {
        ApiError(int code) {
            super(switch (code) {
                case 401 -> "请在设置中检查 DeepSeek 密钥";
                case 402 -> "DeepSeek 账户余额不足";
                case 429 -> "请求频繁，请稍后再试";
                default -> "DeepSeek 暂不可用";
            });
        }
    }

    private static String requestAnswer(String question, String token) throws IOException, JSONException {
        URI endpoint = URI.create(token == null ? BuildConfig.GIFT_QUESTION_URL : DEEPSEEK_URL);
        String host = endpoint.getHost();
        boolean emulator = BuildConfig.DEBUG && "http".equalsIgnoreCase(endpoint.getScheme())
                && ("10.0.2.2".equals(host) || "localhost".equals(host) || "127.0.0.1".equals(host));
        if ((!emulator && !"https".equalsIgnoreCase(endpoint.getScheme()))
                || host == null || endpoint.getUserInfo() != null || endpoint.getFragment() != null) {
            throw new IOException("Unsupported assistant endpoint");
        }
        HttpURLConnection connection = (HttpURLConnection) endpoint.toURL().openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(4_000);
            connection.setReadTimeout(token == null ? 20_000 : 45_000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setRequestProperty("Accept", "application/json");
            JSONObject payload = new JSONObject();
            if (token == null) {
                payload.put("question", question);
            } else {
                connection.setRequestProperty("Authorization", "Bearer " + token);
                payload.put("model", "deepseek-flash")
                        .put("thinking", new JSONObject().put("type", "disabled"))
                        .put("max_tokens", 900)
                        .put("messages", new JSONArray()
                                .put(new JSONObject().put("role", "system").put("content",
                                        "你是送礼助手。用自然简洁的中文直接回答问题，结合预算、场合和收礼人的喜好，给出具体建议并说明理由。使用纯文本。"))
                                .put(new JSONObject().put("role", "user").put("content", question)));
            }
            byte[] body = payload.toString().getBytes(StandardCharsets.UTF_8);
            connection.setFixedLengthStreamingMode(body.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                if (token != null) throw new ApiError(connection.getResponseCode());
                throw new IOException("Assistant request failed");
            }
            try (InputStream input = connection.getInputStream();
                 ByteArrayOutputStream response = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[2048];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (response.size() + count > MAX_RESPONSE_BYTES) {
                        throw new IOException("Assistant response is too long");
                    }
                    response.write(buffer, 0, count);
                }
                JSONObject data = new JSONObject(response.toString("UTF-8"));
                Object value = token == null ? data.opt("answer")
                        : data.getJSONArray("choices").getJSONObject(0).getJSONObject("message").opt("content");
                if (!(value instanceof String)) throw new IOException("Assistant response is missing");
                String answer = ((String) value).trim();
                if (answer.isEmpty()) throw new IOException("Assistant response is empty");
                return answer;
            }
        } finally {
            connection.disconnect();
        }
    }

    @Override protected void onCleared() {
        requests.shutdownNow();
    }

    static final class State {
        final boolean loading;
        final String label;
        final String answer;
        final String question;

        State(boolean loading, String label, String answer, String question) {
            this.question = question;
            this.loading = loading;
            this.label = label;
            this.answer = answer;
        }
    }
}
