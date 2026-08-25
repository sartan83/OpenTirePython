package org.opentire.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import org.opentire.OpenTire;
import org.opentire.core.TireState;
import org.opentire.tiremodel.SolverMode;
import org.opentire.tiremodel.TireModelBase;

/**
 * Minimal dependency-free HTTP server exposing the PAC2002 model for interactive testing.
 *
 * <p>Serves a single page at {@code /} plus two JSON endpoints:
 * {@code /api/solve} for a single operating point and {@code /api/sweep} for a slip angle sweep.</p>
 */
public final class TireServer {

    private static final int DEFAULT_PORT = 8080;

    private TireServer() {}

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", TireServer::handlePage);
        server.createContext("/api/solve", TireServer::handleSolve);
        server.createContext("/api/sweep", TireServer::handleSweep);
        server.setExecutor(null);
        server.start();

        System.out.println("OpenTire test page: http://localhost:" + port);
    }

    private static void handlePage(HttpExchange exchange) throws IOException {
        if (!"/".equals(exchange.getRequestURI().getPath())) {
            respond(exchange, 404, "text/plain; charset=utf-8", "Not found");
            return;
        }

        try (InputStream page = TireServer.class.getResourceAsStream("/web/index.html")) {
            if (page == null) {
                respond(exchange, 500, "text/plain; charset=utf-8", "Page resource missing");
                return;
            }
            respond(exchange, 200, "text/html; charset=utf-8", new String(page.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    private static void handleSolve(HttpExchange exchange) throws IOException {
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());

        SolverMode mode = solverMode(query.getOrDefault("mode", "All"));
        TireModelBase model = model();
        TireState state = stateFrom(query);

        model.solve(state, mode);

        respond(exchange, 200, "application/json; charset=utf-8", toJson(state.asMap()));
    }

    private static void handleSweep(HttpExchange exchange) throws IOException {
        Map<String, String> query = parseQuery(exchange.getRequestURI().getRawQuery());

        double from = doubleValue(query, "from", -12.0);
        double to = doubleValue(query, "to", 12.0);
        double step = doubleValue(query, "step", 0.1);
        String channel = query.getOrDefault("channel", "FY");
        SolverMode mode = solverMode(query.getOrDefault("mode", "All"));

        if (step <= 0 || to <= from) {
            respond(exchange, 400, "application/json; charset=utf-8", "{\"error\":\"invalid sweep range\"}");
            return;
        }

        TireModelBase model = model();
        TireState state = stateFrom(query);

        StringBuilder points = new StringBuilder("[");
        int count = (int) Math.round((to - from) / step) + 1;
        for (int i = 0; i < count; i++) {
            double slipAngleDeg = from + i * step;
            state.set("SA", slipAngleDeg * 0.01);
            model.solve(state, mode);

            if (i > 0) {
                points.append(',');
            }
            points.append('[').append(number(slipAngleDeg * 0.01 * 180.0 / Math.PI)).append(',')
                    .append(number(state.get(channel))).append(']');
        }
        points.append(']');

        respond(exchange, 200, "application/json; charset=utf-8",
                "{\"channel\":\"" + channel + "\",\"points\":" + points + "}");
    }

    private static TireModelBase model() {
        TireModelBase model = new OpenTire().createModel("PAC2002");
        if (model == null) {
            throw new IllegalStateException("PAC2002 model could not be created");
        }
        return model;
    }

    private static TireState stateFrom(Map<String, String> query) {
        TireState state = new TireState();
        state.set("FZ", doubleValue(query, "FZ", 1500.0));
        state.set("IA", doubleValue(query, "IA", 0.0));
        state.set("SR", doubleValue(query, "SR", 0.0));
        state.set("SA", doubleValue(query, "SA", 0.0));
        state.set("FY", 0.0);
        state.set("V", doubleValue(query, "V", 10.0));
        state.set("P", doubleValue(query, "P", 260000.0));
        return state;
    }

    private static SolverMode solverMode(String name) {
        for (SolverMode mode : SolverMode.values()) {
            if (mode.name().equalsIgnoreCase(name)) {
                return mode;
            }
        }
        return SolverMode.All;
    }

    private static double doubleValue(Map<String, String> query, String key, double fallback) {
        String raw = query.get(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> query = new LinkedHashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return query;
        }

        for (String pair : rawQuery.split("&")) {
            int separator = pair.indexOf('=');
            if (separator < 0) {
                continue;
            }
            String key = URLDecoder.decode(pair.substring(0, separator), StandardCharsets.UTF_8);
            String value = URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8);
            query.put(key, value);
        }
        return query;
    }

    static String toJson(Map<String, Double> values) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Double> entry : values.entrySet()) {
            if (!first) {
                json.append(',');
            }
            first = false;
            json.append('"').append(entry.getKey()).append("\":").append(number(entry.getValue()));
        }
        return json.append('}').toString();
    }

    private static String number(double value) {
        if (Double.isNaN(value) || Double.isInfinite(value)) {
            return "null";
        }
        return Double.toString(value);
    }

    private static void respond(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
