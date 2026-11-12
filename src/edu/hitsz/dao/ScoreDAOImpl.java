package edu.hitsz.dao;

import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * 分数数据访问对象实现类
 * 实现基于文件的持久化存储
 * 每个难度对应一个单独的存储文件
 */
public class ScoreDAOImpl implements ScoreDAO {

    private String filePath;

    /**
     * 构造函数，根据难度选择对应的存储文件
     * @param difficulty 难度级别：easy, medium, hard
     */
    public ScoreDAOImpl(String difficulty) {
        // 每个难度对应一个文件，确保数据分离
        this.filePath = "scores_" + difficulty + ".txt";
    }

    @Override
    public void addRecord(ScoreRecord record) {
        List<ScoreRecord> records = loadFromFile();
        records.add(record);
        // 按分数降序排序
        Collections.sort(records, new Comparator<ScoreRecord>() {
            @Override
            public int compare(ScoreRecord r1, ScoreRecord r2) {
                return r2.getScore() - r1.getScore();
            }
        });
        saveToFile(records);
    }

    @Override
    public List<ScoreRecord> getAllRecords() {
        return loadFromFile();
    }

    @Override
    public List<ScoreRecord> getTopRecords(int n) {
        List<ScoreRecord> records = loadFromFile();
        if (records.size() <= n) {
            return records;
        }
        return records.subList(0, n);
    }

    /**
     * 从文件加载所有记录
     */
    private List<ScoreRecord> loadFromFile() {
        List<ScoreRecord> records = new ArrayList<>();
        File file = new File(filePath);
        if (!file.exists()) {
            return records;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                ScoreRecord record = ScoreRecord.fromString(line);
                if (record != null) {
                    records.add(record);
                }
            }
        } catch (IOException e) {
            System.err.println("读取文件失败: " + e.getMessage());
        }
        return records;
    }

    /**
     * 保存所有记录到文件
     */
    private void saveToFile(List<ScoreRecord> records) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath))) {
            for (ScoreRecord record : records) {
                writer.write(record.toString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("写入文件失败: " + e.getMessage());
        }
    }

    @Override
    public void deleteRecord(int index) {
        List<ScoreRecord> records = loadFromFile();
        if (index >= 0 && index < records.size()) {
            records.remove(index);
            saveToFile(records);
        }
    }

    @Override
    public void saveRecords(List<ScoreRecord> records) {
        saveToFile(records);
    }
}
