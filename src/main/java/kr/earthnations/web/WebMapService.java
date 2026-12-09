package kr.earthnations.web;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import kr.earthnations.data.Nation;
import kr.earthnations.data.NationStore;
import kr.earthnations.data.TerritoryStore;
import kr.earthnations.data.Town;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class WebMapService {
    private static final Logger LOGGER = LoggerFactory.getLogger("EarthNations/WebMap");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static volatile ServerSocket socket;
    private static volatile MinecraftServer minecraftServer;
    private static volatile Thread worker;

    private WebMapService() { }

    public static synchronized void start(ServerStartedEvent event) {
        if (socket != null && !socket.isClosed()) return;
        try {
            String bind = System.getProperty("earthnations.map.bind", "127.0.0.1");
            int port = Integer.getInteger("earthnations.map.port", 8787);
            ServerSocket listener = new ServerSocket(port, 20, InetAddress.getByName(bind));
            minecraftServer = event.getServer();
            socket = listener;
            worker = new Thread(() -> acceptLoop(listener), "EarthNations-WebMap");
            worker.setDaemon(true);
            worker.start();
            LOGGER.info("Earth Nations live map listening at http://{}:{}/", bind, port);
        } catch (IOException exception) {
            LOGGER.error("Could not start Earth Nations web map. Set earthnations.map.port or earthnations.map.bind to change the address.", exception);
        }
    }

    public static synchronized void stop(ServerStoppingEvent event) {
        ServerSocket listener = socket;
        socket = null;
        minecraftServer = null;
        worker = null;
        if (listener != null) {
            try {
                listener.close();
            } catch (IOException exception) {
                LOGGER.warn("Error closing Earth Nations web map socket", exception);
            }
        }
    }

    private static void acceptLoop(ServerSocket listener) {
        while (!listener.isClosed()) {
            try (Socket connection = listener.accept()) {
                connection.setSoTimeout(4000);
                handle(connection);
            } catch (IOException exception) {
                if (!listener.isClosed()) LOGGER.debug("Web map request ended: {}", exception.getMessage());
            }
        }
    }

    private static void handle(Socket connection) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
        String requestLine = reader.readLine();
        if (requestLine == null || requestLine.isBlank()) return;
        String[] request = requestLine.split(" ");
        String method = request.length > 0 ? request[0] : "";
        String path = request.length > 1 ? request[1] : "/";
        String line;
        while ((line = reader.readLine()) != null && !line.isEmpty()) {
            // Consume request headers. This read-only endpoint does not use cookies or request bodies.
        }

        if (!"GET".equalsIgnoreCase(method)) {
            respond(connection.getOutputStream(), 405, "Method Not Allowed", "text/plain; charset=utf-8", "Only GET is supported.");
            return;
        }

        if (path.equals("/api/world")) {
            MinecraftServer active = minecraftServer;
            if (active == null) {
                respond(connection.getOutputStream(), 503, "Service Unavailable", "application/json; charset=utf-8", "{\"error\":\"server_not_ready\"}");
                return;
            }
            respond(connection.getOutputStream(), 200, "OK", "application/json; charset=utf-8", GSON.toJson(buildPayload(active)));
            return;
        }

        try (InputStream stream = WebMapService.class.getClassLoader().getResourceAsStream("web/index.html")) {
            if (stream == null) {
                respond(connection.getOutputStream(), 404, "Not Found", "text/plain; charset=utf-8", "Web map page is missing from the mod JAR.");
            } else {
                respond(connection.getOutputStream(), 200, "OK", "text/html; charset=utf-8", new String(stream.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
    }

    private static Map<String, Object> buildPayload(MinecraftServer server) {
        Map<String, Nation> nations = NationStore.load(server);
        Map<String, String> claims = TerritoryStore.load(server);
        List<Map<String, Object>> nationList = new ArrayList<>();
        for (Map.Entry<String, Nation> entry : nations.entrySet()) {
            Nation nation = entry.getValue();
            nation.normalizeAfterLoad();
            Map<String, Object> value = new LinkedHashMap<>();
            value.put("id", entry.getKey());
            value.put("name", nation.name);
            value.put("leader", nation.leader);
            value.put("president", nation.president);
            value.put("members", nation.members.size());
            value.put("treasury", nation.treasury);
            value.put("taxRate", nation.taxRate);
            value.put("towns", nation.towns.values().stream().map(town -> town.name).toList());
            value.put("allies", nation.allies);
            value.put("wars", nation.wars);
            value.put("color", colorFor(entry.getKey()));
            nationList.add(value);
        }

        List<Map<String, Object>> claimList = new ArrayList<>();
        for (Map.Entry<String, String> entry : claims.entrySet()) {
            String[] parts = entry.getKey().split("\\|", 3);
            if (parts.length != 3) continue;
            try {
                Map<String, Object> claim = new LinkedHashMap<>();
                claim.put("dimension", parts[0]);
                claim.put("chunkX", Integer.parseInt(parts[1]));
                claim.put("chunkZ", Integer.parseInt(parts[2]));
                claim.put("nationId", entry.getValue());
                Nation owner = nations.get(entry.getValue());
                claim.put("nation", owner == null ? entry.getValue() : owner.name);
                claim.put("color", colorFor(entry.getValue()));
                claimList.add(claim);
            } catch (NumberFormatException ignored) {
                // Ignore malformed entries instead of breaking the public map response.
            }
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("updatedAt", Instant.now().toString());
        payload.put("nationCount", nationList.size());
        payload.put("claimCount", claimList.size());
        payload.put("nations", nationList);
        payload.put("claims", claimList);
        return payload;
    }

    private static String colorFor(String key) {
        int hue = Math.floorMod(key.hashCode() * 137, 360);
        return String.format("#%02x%02x%02x", channel(hue), channel((hue + 105) % 360), channel((hue + 210) % 360));
    }

    private static int channel(int hue) {
        double radians = Math.toRadians(hue);
        return (int) (100 + 85 * (0.5 + 0.5 * Math.cos(radians)));
    }

    private static void respond(OutputStream output, int code, String reason, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        String headers = "HTTP/1.1 " + code + " " + reason + "\r\n"
                + "Content-Type: " + contentType + "\r\n"
                + "Content-Length: " + bytes.length + "\r\n"
                + "Cache-Control: no-store\r\n"
                + "X-Content-Type-Options: nosniff\r\n"
                + "Connection: close\r\n\r\n";
        output.write(headers.getBytes(StandardCharsets.US_ASCII));
        output.write(bytes);
        output.flush();
    }
}
