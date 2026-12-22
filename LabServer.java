import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import db.DBConnection;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.util.*;

public class LabServer {
    public static void main(String[] args) throws Exception {
        // Automatically create bmsce_oops_lab.db and all 13 tables
        DBConnection.initDatabase();

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Serve index.html
        server.createContext("/", exchange -> {
            byte[] html = Files.readAllBytes(Paths.get("index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
            exchange.sendResponseHeaders(200, html.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(html);
            }
        });

        // Health check for SQLite JDBC connection
        server.createContext("/api/health", exchange -> {
            try (Connection con = DBConnection.getConnection()) {
                String dbProduct = con.getMetaData().getDatabaseProductName();
                sendText(exchange, 200, "CONNECTED: " + dbProduct + " JDBC (bmsce_oops_lab.db)");
            } catch (Exception e) {
                sendText(exchange, 500, "JDBC ERROR: " + e.getMessage());
            }
        });

        // Unified Program Execution Endpoint (Programs 1 to 10, including 3a/3b and 10a/10b)
        server.createContext("/api/run", exchange -> {
            try {
                Map<String, String> params = parseFormBody(exchange.getRequestBody());
                String prog = params.getOrDefault("prog", "");
                String result;

                switch (prog) {
                    case "1":   result = LabPrograms.runProgram1(params); break;
                    case "2":   result = LabPrograms.runProgram2(params); break;
                    case "3a":  result = LabPrograms.runProgram3a(params); break;
                    case "3b":  result = LabPrograms.runProgram3b(params); break;
                    case "4":   result = LabPrograms.runProgram4(params); break;
                    case "5":   result = LabPrograms.runProgram5(params); break;
                    case "6":   result = LabPrograms.runProgram6(params); break;
                    case "7":   result = LabPrograms.runProgram7(params); break;
                    case "8":   result = LabPrograms.runProgram8(params); break;
                    case "9":   result = LabPrograms.runProgram9(params); break;
                    case "10a": result = LabPrograms.runProgram10a(params); break;
                    case "10b": result = LabPrograms.runProgram10b(params); break;
                    default:    result = "Unknown program ID: " + prog;
                }
                sendText(exchange, 200, result);
            } catch (Exception e) {
                sendText(exchange, 400, "ERROR: " + e.getClass().getSimpleName() + " - " + e.getMessage());
            }
        });

        server.setExecutor(null);
        server.start();
        System.out.println("=====================================================");
        System.out.println("BMSCE OOPS Lab Java + SQLite JDBC Server running!");
        System.out.println("Open in browser: http://localhost:" + port);
        System.out.println("=====================================================");
    }

    private static Map<String, String> parseFormBody(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);

        Map<String, String> map = new HashMap<>();
        String body = sb.toString();
        if (body.isEmpty()) return map;

        for (String pair : body.split("&")) {
            int idx = pair.indexOf('=');
            if (idx > 0) {
                String k = URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                String v = URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                map.put(k, v);
            }
        }
        return map;
    }

    private static void sendText(HttpExchange ex, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }
}
