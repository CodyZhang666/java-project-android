package edu.hitsz.dao;

import android.content.Context;

public final class ScoreStorage {
    private ScoreStorage() {}

    public static ScoreDao open(Context context) {
        return new SqliteScoreDao(context);
    }
}