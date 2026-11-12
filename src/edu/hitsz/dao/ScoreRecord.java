package edu.hitsz.dao;

/**
 * 分数记录实体类
 * 封装一条排行榜数据记录
 */
public class ScoreRecord {
    private String playerName;
    private int score;
    private String time;

    public ScoreRecord(String playerName, int score, String time) {
        this.playerName = playerName;
        this.score = score;
        this.time = time;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getScore() {
        return score;
    }

    public String getTime() {
        return time;
    }

    @Override
    public String toString() {
        return playerName + "," + score + "," + time;
    }

    /**
     * 从字符串解析记录
     * @param line 格式：playerName,score,time
     * @return ScoreRecord对象
     */
    public static ScoreRecord fromString(String line) {
        String[] parts = line.split(",");
        if (parts.length == 3) {
            return new ScoreRecord(parts[0], Integer.parseInt(parts[1]), parts[2]);
        }
        return null;
    }
}
