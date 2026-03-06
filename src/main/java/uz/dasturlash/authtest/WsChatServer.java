package uz.dasturlash.authtest;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class WsChatServer extends WebSocketServer {
    private static final Pattern JSON_STRING_FIELD = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"");

    private final Map<String, WebSocket> phoneToSocket = new ConcurrentHashMap<>();
    private final Map<WebSocket, String> socketToPhone = new ConcurrentHashMap<>();

    public WsChatServer(int port) {
        super(new InetSocketAddress("0.0.0.0", port));
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        sendInfo(conn, "Ulandi. Avval auth yuboring.");
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        String phone = socketToPhone.remove(conn);
        if (phone != null) {
            phoneToSocket.remove(phone, conn);
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        String type = field(message, "type");
        if ("auth".equals(type)) {
            handleAuth(conn, message);
            return;
        }
        if ("message".equals(type)) {
            handleForward(conn, message);
            return;
        }
        sendInfo(conn, "Noma'lum type.");
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        if (conn != null) {
            sendInfo(conn, "Server xatolik: " + ex.getMessage());
        }
    }

    @Override
    public void onStart() {
        setConnectionLostTimeout(30);
    }

    private void handleAuth(WebSocket conn, String json) {
        String phone = field(json, "phone");
        if (phone.isBlank()) {
            sendInfo(conn, "auth.phone bo'sh.");
            return;
        }
        phoneToSocket.put(phone, conn);
        socketToPhone.put(conn, phone);
        sendInfo(conn, "Auth OK: " + phone);
    }

    private void handleForward(WebSocket conn, String json) {
        String from = field(json, "from");
        String to = field(json, "to");
        String text = field(json, "text");
        String time = field(json, "time");

        if (from.isBlank() || to.isBlank() || text.isBlank()) {
            sendInfo(conn, "message uchun from/to/text shart.");
            return;
        }

        WebSocket toConn = phoneToSocket.get(to);
        if (toConn == null || !toConn.isOpen()) {
            sendInfo(conn, "Qabul qiluvchi online emas: " + to);
            return;
        }

        String payload = jsonObject(
                "type", "message",
                "from", from,
                "to", to,
                "text", text,
                "time", time.isBlank() ? "" : time
        );
        toConn.send(payload);
    }

    private void sendInfo(WebSocket conn, String text) {
        conn.send(jsonObject("type", "info", "text", text));
    }

    private static String field(String json, String key) {
        Matcher matcher = JSON_STRING_FIELD.matcher(json);
        while (matcher.find()) {
            if (key.equals(matcher.group(1))) {
                return unescape(matcher.group(2));
            }
        }
        return "";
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

    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    private static String unescape(String value) {
        return value
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}
