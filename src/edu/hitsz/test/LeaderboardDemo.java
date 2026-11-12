package edu.hitsz.test;

import edu.hitsz.dao.ScoreDAO;
import edu.hitsz.dao.ScoreDAOImpl;
import edu.hitsz.dao.ScoreRecord;

import java.util.List;

/**
 * 排行榜展示演示类
 */
public class LeaderboardDemo {
    public static void main(String[] args) {
        // 创建DAO对象（中等难度）
        ScoreDAO scoreDAO = new ScoreDAOImpl("medium");
        
        System.out.println("\n*******************************");
        System.out.println("        得分排行榜");
        System.out.println("*******************************");
        
        List<ScoreRecord> records = scoreDAO.getTopRecords(20);
        if (records.isEmpty()) {
            System.out.println("暂无记录");
        } else {
            for (int i = 0; i < records.size(); i++) {
                ScoreRecord record = records.get(i);
                // 格式：第X名: 玩家名,分数,时间
                System.out.printf("第%d名: %s,%d,%s\n", 
                    i + 1, 
                    record.getPlayerName(), 
                    record.getScore(), 
                    record.getTime());
            }
        }
        System.out.println("*******************************\n");
    }
}
