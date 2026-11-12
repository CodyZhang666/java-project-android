package edu.hitsz.dao;

import java.util.List;

/**
 * 分数数据访问对象接口
 * 定义排行榜数据的访问操作
 */
public interface ScoreDAO {

    /**
     * 添加一条分数记录
     * @param record 分数记录
     */
    void addRecord(ScoreRecord record);

    /**
     * 获取所有记录
     * @return 所有分数记录列表
     */
    List<ScoreRecord> getAllRecords();

    /**
     * 获取前N条记录（按分数降序）
     * @param n 记录数量
     * @return 前N条记录
     */
    List<ScoreRecord> getTopRecords(int n);

    /**
     * 删除指定索引的记录
     * @param index 记录索引
     */
    void deleteRecord(int index);

    /**
     * 保存记录列表到文件
     * @param records 记录列表
     */
    void saveRecords(List<ScoreRecord> records);
}
