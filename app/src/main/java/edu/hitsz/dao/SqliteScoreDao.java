package edu.hitsz.dao;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class SqliteScoreDao extends SQLiteOpenHelper implements ScoreDao {
    private static final String TABLE = "rank";
    private static final String[] COLUMNS = {"_id", "difficulty", "name", "score", "time"};
    private final Context context;

    SqliteScoreDao(Context context) {
        super(context.getApplicationContext(), "rank.db", null, 1);
        this.context = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE rank (_id TEXT PRIMARY KEY NOT NULL, "
                + "difficulty TEXT NOT NULL, name TEXT NOT NULL, score INTEGER NOT NULL, "
                + "time INTEGER NOT NULL)");
        db.execSQL("CREATE INDEX rank_order ON rank (difficulty, score DESC, time, _id)");
        try {
            // SQLiteOpenHelper runs schema creation and this import in one transaction.
            for (PlayerScore entry : new FileScoreDao(context).readAll()) {
                db.insertOrThrow(TABLE, null, toValues(entry));
            }
        } catch (IOException e) {
            throw new IllegalStateException("无法导入已有成绩文件", e);
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("缺少排行榜数据库升级路径");
    }

    @Override
    public void addScore(PlayerScore entry) throws IOException {
        try {
            getWritableDatabase().insertWithOnConflict(TABLE, null, toValues(entry),
                    SQLiteDatabase.CONFLICT_IGNORE);
        } catch (SQLException | IllegalStateException e) {
            throw new IOException("无法写入排行榜", e);
        }
    }

    @Override
    public List<PlayerScore> getScores(String difficulty) throws IOException {
        List<PlayerScore> scores = new ArrayList<>();
        try (Cursor rows = getReadableDatabase().query(TABLE, COLUMNS, "difficulty = ?",
                new String[]{difficulty}, null, null, "score DESC, time ASC, _id ASC")) {
            while (rows.moveToNext()) {
                scores.add(new PlayerScore(rows.getString(0), rows.getString(1), rows.getString(2),
                        rows.getInt(3), rows.getLong(4)));
            }
        } catch (SQLException | IllegalStateException e) {
            throw new IOException("无法读取排行榜", e);
        }
        return scores;
    }

    @Override
    public void deleteScore(String id) throws IOException {
        try {
            getWritableDatabase().delete(TABLE, "_id = ?", new String[]{id});
        } catch (SQLException | IllegalStateException e) {
            throw new IOException("无法删除排行榜记录", e);
        }
    }

    private static ContentValues toValues(PlayerScore entry) {
        ContentValues values = new ContentValues();
        values.put("_id", entry.id);
        values.put("difficulty", entry.difficulty);
        values.put("name", entry.name);
        values.put("score", entry.score);
        values.put("time", entry.time);
        return values;
    }
}