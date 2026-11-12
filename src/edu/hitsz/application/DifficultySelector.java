package edu.hitsz.application;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * 难度选择界面
 * 提供简单、中等、困难三种难度选择
 */
public class DifficultySelector extends JPanel {

    private JFrame parentFrame;

    public DifficultySelector(JFrame frame) {
        this.parentFrame = frame;
        this.setLayout(null);
        this.setBackground(new Color(30, 30, 50));

        // 标题
        JLabel titleLabel = new JLabel("飞机大战");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 36));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBounds(150, 100, 200, 50);
        this.add(titleLabel);

        // 副标题
        JLabel subtitleLabel = new JLabel("选择难度");
        subtitleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 20));
        subtitleLabel.setForeground(new Color(180, 180, 200));
        subtitleLabel.setBounds(180, 160, 150, 30);
        this.add(subtitleLabel);

        // 简单难度按钮
        JButton easyButton = createDifficultyButton("简单", new Color(76, 175, 80), 156, 250);
        easyButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame("easy");
            }
        });

        // 中等难度按钮
        JButton mediumButton = createDifficultyButton("中等", new Color(255, 152, 0), 156, 330);
        mediumButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame("medium");
            }
        });

        // 困难难度按钮
        JButton hardButton = createDifficultyButton("困难", new Color(244, 67, 54), 156, 410);
        hardButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                startGame("hard");
            }
        });

        this.add(easyButton);
        this.add(mediumButton);
        this.add(hardButton);
    }

    /**
     * 创建难度选择按钮
     */
    private JButton createDifficultyButton(String text, Color color, int x, int y) {
        JButton button = new JButton(text);
        button.setBounds(x, y, 200, 50);
        button.setFont(new Font("微软雅黑", Font.BOLD, 18));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * 开始游戏，切换到对应难度的游戏界面
     */
    private void startGame(String difficulty) {
        // 移除当前面板
        parentFrame.getContentPane().removeAll();

        // 根据难度创建对应的游戏实例
        BaseGame game;
        switch (difficulty) {
            case "easy":
                game = new EasyGame();
                break;
            case "hard":
                game = new HardGame();
                break;
            case "medium":
            default:
                game = new NormalGame();
                break;
        }
        parentFrame.add(game);
        parentFrame.revalidate();
        parentFrame.repaint();

        // 启动游戏
        game.action();
    }
}
