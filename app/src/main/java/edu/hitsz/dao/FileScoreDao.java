package edu.hitsz.dao;

import android.content.Context;
import android.util.AtomicFile;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class FileScoreDao implements ScoreDao {
    private static final Object LOCK = new Object();
    private final AtomicFile file;

    public FileScoreDao(Context context) {
        file = new AtomicFile(new File(context.getFilesDir(), "scores.json"));
    }

    @Override
    public void addScore(PlayerScore score) throws IOException {
        synchronized (LOCK) {
            List<PlayerScore> records = read();
            for (PlayerScore existing : records) {
                if (existing.id.equals(score.id)) return;
            }
            records.add(score);
            write(records);
        }
    }

    @Override
    public List<PlayerScore> getScores(String difficulty) throws IOException {
        synchronized (LOCK) {
            List<PlayerScore> records = read();
            records.removeIf(score -> !score.difficulty.equals(difficulty));
            records.sort(Comparator.comparingInt((PlayerScore score) -> score.score).reversed()
                    .thenComparingLong(score -> score.time).thenComparing(score -> score.id));
            return records;
        }
    }

    @Override
    public void deleteScore(String id) throws IOException {
        synchronized (LOCK) {
            List<PlayerScore> records = read();
            if (records.removeIf(score -> score.id.equals(id))) write(records);
        }
    }

    List<PlayerScore> readAll() throws IOException {
        synchronized (LOCK) {
            return read();
        }
    }

    private List<PlayerScore> read() throws IOException {
        List<PlayerScore> records = new ArrayList<>();
        try {
            JSONArray data = new JSONArray(new String(file.readFully(), StandardCharsets.UTF_8));
            for (int i = 0; i < data.length(); i++) {
                JSONObject row = data.getJSONObject(i);
                records.add(new PlayerScore(row.getString("id"), row.getString("difficulty"),
                        row.getString("name"), row.getInt("score"), row.getLong("time")));
            }
        } catch (FileNotFoundException e) {
            if (file.getBaseFile().exists()) throw e;
        } catch (JSONException e) {
            throw new IOException("成绩文件格式错误", e);
        }
        return records;
    }

    private void write(List<PlayerScore> records) throws IOException {
        JSONArray data = new JSONArray();
        try {
            for (PlayerScore entry : records) {
                data.put(new JSONObject().put("id", entry.id).put("difficulty", entry.difficulty)
                        .put("name", entry.name).put("score", entry.score).put("time", entry.time));
            }
        } catch (JSONException e) {
            throw new IOException("无法编码成绩", e);
        }
        FileOutputStream stream = file.startWrite();
        try {
            stream.write(data.toString().getBytes(StandardCharsets.UTF_8));
            file.finishWrite(stream);
        } catch (IOException e) {
            file.failWrite(stream);
            throw e;
        }
    }
}