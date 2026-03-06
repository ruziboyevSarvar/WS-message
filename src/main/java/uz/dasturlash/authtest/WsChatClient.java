package uz.dasturlash.authtest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WsChatClient implements WebSocket.Listener {
    private static final Pattern JSON_STRING_FIELD = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");

    private final String selfPhone;
    private final MessageListener listener;
    private final ConcurrentLinkedQueue<String> pendingMessages = new ConcurrentLinkedQueue<>();
    private volatile WebSocket webSocket;
    private volatile boolean connected;

    public WsChatClient(String selfPhone, MessageListener listener) {
        this.selfPhone = selfPhone;
        this.listener = listener;
    }

    public void connect() {
        String endpoint = wsEndpoint();
        HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .build()
                .newWebSocketBuilder()
                .buildAsync(URI.create(endpoint), this)
                .thenAccept(ws -> {
                    this.webSocket = ws;
                    sendAuth();
                    listener.onInfo("WebSocket ulandi: " + endpoint);
                })
                .exceptionally(error -> {
                    listener.onInfo("WebSocket ulanib bo'lmadi: " + error.getMessage());
                    return null;
                });
    }

    public void close() {
        WebSocket ws = this.webSocket;
        if (ws != null) {
            ws.sendClose(WebSocket.NORMAL_CLOSURE, "bye");
            this.webSocket = null;
        }
        this.connected = false;
    }

    public void sendMessage(String toPhone, String text, String timeText) {
        String payload = jsonObject(
                "type", "message",
                "from", selfPhone,
                "to", toPhone,
                "text", text,
                "time", timeText
        );

        WebSocket ws = this.webSocket;
        if (connected && ws != null) {
            ws.sendText(payload, true);
            return;
        }

        pendingMessages.offer(payload);
        listener.onInfo("WebSocket ulanmoqda, xabar navbatga qo'shildi.");
        if (ws == null) {
            connect();
        }
    }

    @Override
    public void onOpen(WebSocket webSocket) {
        connected = true;
        webSocket.request(1);
        flushPending();
    }

    @Override
    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
        connected = false;
        this.webSocket = null;
        listener.onInfo("WebSocket yopildi: " + reason);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
        if (!last) {
            webSocket.request(1);
            return CompletableFuture.completedFuture(null);
        }

        String message = data.toString();
        String type = field(message, "type");
        if ("message".equals(type)) {
            String from = field(message, "from");
            String to = field(message, "to");
            String text = field(message, "text");
            String time = field(message, "time");
            listener.onMessage(from, to, text, time);
        } else if ("info".equals(type)) {
            listener.onInfo(field(message, "text"));
        }

        webSocket.request(1);
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public void onError(WebSocket webSocket, Throwable error) {
        connected = false;
        this.webSocket = null;
        listener.onInfo("WebSocket xatolik: " + error.getMessage());
    }

    private void sendAuth() {
        WebSocket ws = this.webSocket;
        if (ws == null) {
            return;
        }
        ws.sendText(jsonObject("type", "auth", "phone", selfPhone), true);
    }

    private void flushPending() {
        WebSocket ws = this.webSocket;
        if (ws == null || !connected) {
            return;
        }
        while (!pendingMessages.isEmpty()) {
            String payload = pendingMessages.poll();
            if (payload != null) {
                ws.sendText(payload, true);
            }
        }
    }

    private static String wsEndpoint() {
        String prop = System.getProperty("ws.url");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv("WS_URL");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return "ws://127.0.0.1:8080/";
    }

    private static String jsonObject(String... keyValues) {
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(escape(keyValues[i])).append('"')
                    .append(':')
                    .append('"').append(escape(keyValues[i + 1])).append('"');
        }
        sb.append('}');
        return sb.toString();
    }

    private static String field(String json, String key) {
        Matcher matcher = JSON_STRING_FIELD.matcher(json);
        while (matcher.find()) {
            String foundKey = matcher.group(1);
            if (key.equals(foundKey)) {
                return unescape(matcher.group(2));
            }
        }
        return "";
    }

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
        return new String(escaped.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
    }

    private static String unescape(String value) {
        return value
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }

    public interface MessageListener {
        void onMessage(String from, String to, String text, String timeText);

        void onInfo(String infoText);
    }
}
