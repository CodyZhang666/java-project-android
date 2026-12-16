package edu.hitsz.application;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class MatchHistory extends SQLiteOpenHelper {
    static final ExecutorService IO = Executors.newSingleThreadExecutor();

    enum Result { SOLO, WIN, LOSS, DRAW }

    record Entry(String id, Difficulty difficulty, Result result, int score, long finishedAt) {}

    record Summary(Map<Difficulty, Integer> bestScores, Map<Result, Integer> results,
                   List<Entry> recent) {}

    MatchHistory(Context context) {
        super(context.getApplicationContext(), "match-history.db", null, 2);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("""
                CREATE TABLE matches (
                    id TEXT PRIMARY KEY NOT NULL,
                    difficulty TEXT NOT NULL,
                    result TEXT NOT NULL,
                    score INTEGER NOT NULL,
                    finished_at INTEGER NOT NULL
                )
                """);
        db.execSQL("CREATE INDEX matches_recent ON matches (finished_at DESC, id)");
        SupplyShop.createTables(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion == 1 && newVersion == 2) {
            SupplyShop.createTables(db);
            return;
        }
        throw new IllegalStateException("Missing match history migration");
    }

    void add(Entry entry) {
        ContentValues values = new ContentValues();
        values.put("id", entry.id());
        values.put("difficulty", entry.difficulty().name());
        values.put("result", entry.result().name());
        values.put("score", entry.score());
        values.put("finished_at", entry.finishedAt());
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            if (db.insertWithOnConflict("matches", null, values, SQLiteDatabase.CONFLICT_IGNORE) != -1) {
                SupplyShop.credit(db, entry.score());
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    Summary readSummary() {
        SQLiteDatabase db = getReadableDatabase();
        Map<Difficulty, Integer> best = new EnumMap<>(Difficulty.class);
        Map<Result, Integer> results = new EnumMap<>(Result.class);
        List<Entry> recent = new ArrayList<>();
        try (Cursor rows = db.rawQuery("SELECT difficulty, MAX(score) FROM matches GROUP BY difficulty", null)) {
            while (rows.moveToNext()) {
                best.put(Difficulty.from(rows.getString(0)), rows.getInt(1));
            }
        }
        try (Cursor rows = db.rawQuery("SELECT result, COUNT(*) FROM matches GROUP BY result", null)) {
            while (rows.moveToNext()) {
                results.put(Result.valueOf(rows.getString(0)), rows.getInt(1));
            }
        }
        try (Cursor rows = db.rawQuery("""
                SELECT id, difficulty, result, score, finished_at
                FROM matches ORDER BY finished_at DESC, id LIMIT 10
                """, null)) {
            while (rows.moveToNext()) {
                recent.add(new Entry(rows.getString(0), Difficulty.from(rows.getString(1)),
                        Result.valueOf(rows.getString(2)), rows.getInt(3), rows.getLong(4)));
            }
        }
        return new Summary(best, results, recent);
    }
}
