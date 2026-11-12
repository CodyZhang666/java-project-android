package edu.hitsz.application;

import edu.hitsz.dao.ScoreDAO;
import edu.hitsz.dao.ScoreDAOImpl;
import edu.hitsz.dao.ScoreRecord;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * 排行榜界面
 * 游戏结束后弹出，支持输入玩家姓名、记录得分、删除历史记录
 */
public class LeaderboardDialog extends JDialog {

    private ScoreDAO scoreDAO;
    private int currentScore;
    private JTable scoreTable;
    private DefaultTableModel tableModel;
    private JTextField playerNameField;

    public LeaderboardDialog(JFrame parent, String difficulty, int score) {
        super(parent, "得分排行榜", true);
        this.scoreDAO = new ScoreDAOImpl(difficulty);
        this.currentScore = score;

        initUI();
        loadScores();
    }

    private void initUI() {
        setSize(500, 450);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));
        setResizable(false);

        // 顶部面板 - 输入玩家姓名和记录得分
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        topPanel.setBackground(new Color(30, 30, 50));

        JLabel nameLabel = new JLabel("玩家姓名:");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        playerNameField = new JTextField("Player", 15);
        playerNameField.setFont(new Font("微软雅黑", Font.PLAIN, 14));

        JButton recordButton = new JButton("记录得分");
        recordButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        recordButton.setBackground(new Color(76, 175, 80));
        recordButton.setForeground(Color.WHITE);
        recordButton.setFocusPainted(false);
        recordButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                recordScore();
            }
        });

        topPanel.add(nameLabel);
        topPanel.add(playerNameField);
        topPanel.add(recordButton);

        // 中间面板 - 排行榜表格
        String[] columns = {"名次", "玩家名", "得分", "时间"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        scoreTable = new JTable(tableModel);
        scoreTable.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        scoreTable.setRowHeight(25);
        scoreTable.getTableHeader().setFont(new Font("微软雅黑", Font.BOLD, 13));
        scoreTable.setSelectionBackground(new Color(100, 100, 150));

        JScrollPane scrollPane = new JScrollPane(scoreTable);
        scrollPane.setPreferredSize(new Dimension(480, 250));

        // 底部面板 - 删除按钮和关闭按钮
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(30, 30, 50));

        JButton deleteButton = new JButton("删除选中记录");
        deleteButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        deleteButton.setBackground(new Color(244, 67, 54));
        deleteButton.setForeground(Color.WHITE);
        deleteButton.setFocusPainted(false);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteSelectedRecord();
            }
        });

        JButton closeButton = new JButton("关闭");
        closeButton.setFont(new Font("微软雅黑", Font.BOLD, 14));
        closeButton.setBackground(new Color(100, 100, 120));
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        bottomPanel.add(deleteButton);
        bottomPanel.add(closeButton);

        // 组装界面
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 加载排行榜数据
     */
    private void loadScores() {
        tableModel.setRowCount(0);
        List<ScoreRecord> records = scoreDAO.getTopRecords(20);
        for (int i = 0; i < records.size(); i++) {
            ScoreRecord record = records.get(i);
            tableModel.addRow(new Object[]{
                i + 1,
                record.getPlayerName(),
                record.getScore(),
                record.getTime()
            });
        }
    }

    /**
     * 记录当前得分
     */
    private void recordScore() {
        String playerName = playerNameField.getText().trim();
        if (playerName.isEmpty()) {
            playerName = "Player";
        }

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MM-dd HH:mm");
        String time = sdf.format(new java.util.Date());

        ScoreRecord record = new ScoreRecord(playerName, currentScore, time);
        scoreDAO.addRecord(record);

        JOptionPane.showMessageDialog(this,
            "得分记录成功！\n玩家: " + playerName + "\n得分: " + currentScore,
            "记录成功",
            JOptionPane.INFORMATION_MESSAGE);

        loadScores();
    }

    /**
     * 删除选中的记录
     */
    private void deleteSelectedRecord() {
        int selectedRow = scoreTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "请先选择要删除的记录！",
                "提示",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "确定要删除这条记录吗？",
            "确认删除",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            scoreDAO.deleteRecord(selectedRow);
            loadScores();
        }
    }
}
