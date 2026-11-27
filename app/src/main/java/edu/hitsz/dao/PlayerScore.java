package edu.hitsz.dao;

public final class PlayerScore {
    public final String id;
    public final String difficulty;
    public final String name;
    public final int score;
    public final long time;

    public PlayerScore(String id, String difficulty, String name, int score, long time) {
        this.id = id;
        this.difficulty = difficulty;
        this.name = name;
        this.score = score;
        this.time = time;
    }
}