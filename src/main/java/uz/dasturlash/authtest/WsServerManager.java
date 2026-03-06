package uz.dasturlash.authtest;

import java.net.InetAddress;

public final class WsServerManager {
    private static volatile WsChatServer server;

    private WsServerManager() {
    }

    public static synchronized void startIfNeeded() {
        if (server != null) {
            return;
        }
        int port = wsPort();
        WsChatServer wsServer = new WsChatServer(port);
        try {
            wsServer.start();
            server = wsServer;
            System.out.println("WebSocket server ishga tushdi: ws://0.0.0.0:" + port + "/");
            System.out.println("LAN ulanish uchun: ws://" + localIp() + ":" + port + "/");
        } catch (Exception e) {
            System.err.println("WebSocket server ishga tushmadi: " + e.getMessage());
        }
    }

    private static int wsPort() {
        String prop = System.getProperty("ws.port");
        if (prop != null && !prop.isBlank()) {
            try {
                return Integer.parseInt(prop.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        String env = System.getenv("WS_PORT");
        if (env != null && !env.isBlank()) {
            try {
                return Integer.parseInt(env.trim());
            } catch (NumberFormatException ignored) {
            }
        }
        return 8080;
    }

    private static String localIp() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "YOUR_SERVER_IP";
        }
    }
}
