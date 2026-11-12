package edu.hitsz.test;

import edu.hitsz.dao.ScoreDAO;
import edu.hitsz.dao.ScoreDAOImpl;
import edu.hitsz.dao.ScoreRecord;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * 排行榜功能测试类
 * 模拟游戏结束时的排行榜记录
 */
public class LeaderboardTest {
    public static void main(String[] args) {
        System.out.println("开始测试排行榜功能...\n");
        
        // 创建DAO对象（中等难度）
        ScoreDAO scoreDAO = new ScoreDAOImpl("medium");
        
        // 模拟添加几条测试记录
        String time = new SimpleDateFormat("MM-dd HH:mm").format(new Date());
        scoreDAO.addRecord(new ScoreRecord("Player", 100, time));
        scoreDAO.addRecord(new ScoreRecord("Player", 250, time));
        scoreDAO.addRecord(new ScoreRecord("Player", 50, time));
        
        System.out.println("已添加测试记录，当前排行榜：");
        System.out.println("\n*******************************");
        System.out.println("        得分排行榜");
        System.out.println("*******************************");
        
        List<ScoreRecord> records = scoreDAO.getTopRecords(20);
        if (records.isEmpty()) {
            System.out.println("暂无记录");
        } else {
            for (int i = 0; i < records.size(); i++) {
                ScoreRecord record = records.get(i);
                System.out.printf("第%d名: %s,%d,%s\n", 
                    i + 1, 
                    record.getPlayerName(), 
                    record.getScore(), 
                    record.getTime());
            }
        }
        System.out.println("*******************************\n");
        
        System.out.println("排行榜功能测试完成！");
    }
}
