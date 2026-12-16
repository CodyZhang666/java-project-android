package edu.hitsz.application;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import edu.hitsz.dao.PlayerScore;

final class CloudRankClient {
    private static final ExecutorService NETWORK = Executors.newFixedThreadPool(2);
    private static final String DEFAULT_ENDPOINT = "http://10.0.2.2:8080";

    private CloudRankClient() {}

    static void execute(Runnable request) {
        NETWORK.execute(request);
    }

    static String endpoint(Context context) {
        return context.getSharedPreferences("settings", Context.MODE_PRIVATE)
                .getString("rank_endpoint", DEFAULT_ENDPOINT);
    }

    static void saveEndpoint(Context context, String value) {
        URI uri = URI.create(value);
        String scheme = uri.getScheme();
        if (!("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))
                || uri.getHost() == null || uri.getPort() == 0 || uri.getPort() > 65535
                || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null
                || !(uri.getPath().isEmpty() || "/".equals(uri.getPath()))) {
            throw new IllegalArgumentException("Invalid server address");
        }
        context.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
                .putString("rank_endpoint", uri.resolve("/").toString()).apply();
    }

    static List<PlayerScore> query(String endpoint, String difficulty) throws IOException {
        HttpURLConnection connection = open(endpoint, "?difficulty=" + difficulty);
        try {
            requireSuccess(connection);
            try (var input = connection.getInputStream()) {
                ByteArrayOutputStream body = new ByteArrayOutputStream();
                byte[] buffer = new byte[2048];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (body.size() + count > 32768) throw new IOException("Rank response is too large");
                    body.write(buffer, 0, count);
                }
                JSONArray rows = new JSONArray(new String(body.toByteArray(), StandardCharsets.UTF_8));
                List<PlayerScore> scores = new ArrayList<>();
                for (int i = 0; i < rows.length(); i++) {
                    JSONObject row = rows.getJSONObject(i);
                    scores.add(new PlayerScore(row.getString("id"), row.getString("difficulty"),
                            row.getString("name"), row.getInt("score"), row.getLong("time")));
                }
                return scores;
            }
        } catch (JSONException e) {
            throw new IOException("Malformed rank response", e);
        } finally {
            connection.disconnect();
        }
    }

    static void upload(String endpoint, PlayerScore score) throws IOException {
        HttpURLConnection connection = open(endpoint, "");
        try {
            byte[] body = new JSONObject().put("id", score.id).put("difficulty", score.difficulty)
                    .put("name", score.name).put("score", score.score).put("time", score.time)
                    .toString().getBytes(StandardCharsets.UTF_8);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            connection.setFixedLengthStreamingMode(body.length);
            try (var output = connection.getOutputStream()) {
                output.write(body);
            }
            requireSuccess(connection);
        } catch (JSONException e) {
            throw new IOException("Cannot encode score", e);
        } finally {
            connection.disconnect();
        }
    }

    private static HttpURLConnection open(String endpoint, String query) throws IOException {
        var url = URI.create(endpoint).resolve("/api/ranks" + query).toURL();
        var connection = (HttpURLConnection) url.openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        connection.setRequestProperty("Accept", "application/json");
        return connection;
    }

    private static void requireSuccess(HttpURLConnection connection) throws IOException {
        int status = connection.getResponseCode();
        if (status < 200 || status >= 300) throw new IOException("HTTP " + status);
    }
}
