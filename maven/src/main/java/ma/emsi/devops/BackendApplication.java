package ma.emsi.devops;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

public class BackendApplication {

    public static String buildHealthJson() {
        String version = System.getenv().getOrDefault("APP_VERSION", "1.0.0");
        String dbHost = System.getenv().getOrDefault("DB_HOST", "db");
        return String.format(
                "{\"status\":\"UP\",\"service\":\"backend\",\"version\":\"%s\",\"dbHost\":\"%s\",\"timestamp\":\"%s\"}",
                version, dbHost, Instant.now().toString()
        );
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/health", (HttpExchange exchange) -> {
            byte[] response = buildHealthJson().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
            exchange.sendResponseHeaders(200, response.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(response);
            }
        });
        server.setExecutor(null);
        System.out.println("Backend server started on port " + port);
        server.start();
    }
}
