package edu.hitsz.dao;

import java.io.IOException;
import java.util.List;

public interface ScoreDao extends AutoCloseable {
    void addScore(PlayerScore score) throws IOException;
    List<PlayerScore> getScores(String difficulty) throws IOException;
    void deleteScore(String id) throws IOException;

    @Override
    default void close() {}
}