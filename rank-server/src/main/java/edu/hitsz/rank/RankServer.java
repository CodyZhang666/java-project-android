package edu.hitsz.rank;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executors;

public final class RankServer {
    private static final String ROUTE = "/api/ranks";
    private static final Set<String> DIFFICULTIES = Set.of("EASY", "NORMAL", "HARD");
    private static final Gson JSON = new Gson();

    private final String database;

    private record Score(String id, String difficulty, String name, Integer score, Long time) {}

    private RankServer(String database) throws SQLException {
        this.database = "jdbc:sqlite:" + database;
        try (var connection = DriverManager.getConnection(this.database);
             var statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS ranks (
                        id TEXT PRIMARY KEY,
                        difficulty TEXT NOT NULL,
                        name TEXT NOT NULL,
                        score INTEGER NOT NULL,
                        time INTEGER NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE INDEX IF NOT EXISTS rank_order
                    ON ranks (difficulty, score DESC, time, id)
                    """);
        }
    }

    public static void main(String[] args) throws IOException, SQLException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        RankServer rank = new RankServer(args.length > 1 ? args[1] : "cloud-ranks.db");
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext(ROUTE, rank::handle);
        server.setExecutor(Executors.newFixedThreadPool(4));
        server.start();
        System.out.println("Cloud leaderboard listening on port " + server.getAddress().getPort());
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!ROUTE.equals(exchange.getRequestURI().getPath())) {
                reply(exchange, 404, Map.of("error", "Unknown route"));
                return;
            }
            try {
                switch (exchange.getRequestMethod()) {
                    case "GET" -> query(exchange);
                    case "POST" -> submit(exchange);
                    default -> {
                        exchange.getResponseHeaders().set("Allow", "GET, POST");
                        reply(exchange, 405, Map.of("error", "Unsupported method"));
                    }
                }
            } catch (JsonParseException | IllegalArgumentException e) {
                reply(exchange, 400, Map.of("error", "Invalid score or difficulty"));
            } catch (SQLException e) {
                System.err.println(e.getMessage());
                reply(exchange, 500, Map.of("error", "Score storage unavailable"));
            }
        }
    }

    private void query(HttpExchange exchange) throws SQLException, IOException {
        String query = exchange.getRequestURI().getRawQuery();
        String difficulty = query == null ? "EASY"
                : query.startsWith("difficulty=") ? query.substring("difficulty=".length()) : "";
        if (!DIFFICULTIES.contains(difficulty)) throw new IllegalArgumentException();
        var scores = new ArrayList<Score>();
        try (var connection = DriverManager.getConnection(database);
             var statement = connection.prepareStatement("""
                     SELECT id, difficulty, name, score, time FROM ranks
                     WHERE difficulty = ? ORDER BY score DESC, time ASC, id ASC LIMIT 20
                     """)) {
            statement.setString(1, difficulty);
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    scores.add(new Score(rows.getString("id"), rows.getString("difficulty"),
                            rows.getString("name"), rows.getInt("score"), rows.getLong("time")));
                }
            }
        }
        reply(exchange, 200, scores);
    }

    private void submit(HttpExchange exchange) throws SQLException, IOException {
        byte[] body = exchange.getRequestBody().readNBytes(4097);
        if (body.length > 4096) {
            reply(exchange, 413, Map.of("error", "Score payload too large"));
            return;
        }
        Score score = JSON.fromJson(new String(body, StandardCharsets.UTF_8), Score.class);
        if (score == null || score.id() == null || score.difficulty() == null
                || !DIFFICULTIES.contains(score.difficulty()) || score.name() == null
                || score.name().isBlank() || score.name().strip().length() > 24
                || score.score() == null || score.score() < 0 || score.time() == null
                || score.time() <= 0) {
            throw new IllegalArgumentException();
        }
        String id = UUID.fromString(score.id()).toString();
        if (!id.equals(score.id())) throw new IllegalArgumentException();
        int inserted;
        try (var connection = DriverManager.getConnection(database);
             var statement = connection.prepareStatement("""
                     INSERT INTO ranks (id, difficulty, name, score, time) VALUES (?, ?, ?, ?, ?)
                     ON CONFLICT(id) DO NOTHING
                     """)) {
            statement.setString(1, id);
            statement.setString(2, score.difficulty());
            statement.setString(3, score.name().strip());
            statement.setInt(4, score.score());
            statement.setLong(5, score.time());
            inserted = statement.executeUpdate();
        }
        reply(exchange, inserted == 1 ? 201 : 200, Map.of("id", id));
    }

    private static void reply(HttpExchange exchange, int status, Object body) throws IOException {
        byte[] bytes = JSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }
}
