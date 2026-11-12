package edu.hitsz.application;

import edu.hitsz.aircraft.*;

/**
 * 简单难度游戏
 * 敌机生成慢，无Boss，无难度递进
 */
public class EasyGame extends BaseGame {

    public EasyGame() {
        super("easy");
    }

    @Override
    protected void difficultyProgression() {
        // 简单难度：难度不随游戏时间变化，保持初始设定
        gameTime++;
    }

    @Override
    protected void createEnemy() {
        enemySpawnCounter++;
        if (enemySpawnCounter >= enemySpawnCycle) {
            enemySpawnCounter = 0;
            if (enemyAircrafts.size() < getEnemyMaxNumber()) {
                double random = Math.random();
                if (random < 0.7) {
                    enemyAircrafts.add(new MobEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 8, 20
                    ));
                } else {
                    enemyAircrafts.add(new EliteEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 6, 40
                    ));
                }
            }
        }
    }

    @Override
    protected void createBoss() {
        // 简单难度：无法生成Boss敌机
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 3; // 简单难度敌机数量少
    }

    @Override
    protected double getEnemySpawnCycle() {
        return 25; // 敌机生成周期长（慢）
    }

    @Override
    protected double getShootCycle() {
        return 25; // 射击周期长（慢）
    }

    @Override
    protected int getBossHp() {
        return 0; // 无Boss
    }

    @Override
    protected boolean canSpawnBoss() {
        return false; // 简单难度不生成Boss
    }

    @Override
    protected int getBossSpawnThreshold() {
        return Integer.MAX_VALUE; // 简单难度不生成Boss
    }
}
