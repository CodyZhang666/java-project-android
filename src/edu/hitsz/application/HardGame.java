package edu.hitsz.application;

import edu.hitsz.aircraft.*;

/**
 * 困难难度游戏
 * 敌机生成快，Boss血量递增，难度随时间快速递增
 * 随游戏时间提升：敌机产生周期、敌机速度、敌机血量、英雄机射击周期、敌机射击周期
 */
public class HardGame extends BaseGame {

    // Boss初始血量
    private static final int BOSS_BASE_HP = 600;
    // Boss生成阈值
    private static final int BOSS_SPAWN_THRESHOLD = 800;
    // Boss血量递增次数
    private int bossSpawnCount = 0;

    public HardGame() {
        super("hard");
    }

    @Override
    protected void difficultyProgression() {
        gameTime++;
        // 困难难度：敌机产生周期、敌机速度、敌机血量、英雄机射击周期、敌机射击周期随时间提升
        if (gameTime % 500 == 0) {
            difficultyLevel++;
            // 敌机产生周期缩短
            enemySpawnCycle = Math.max(5, enemySpawnCycle - 3);
            // 英雄机射击周期缩短（难度增加）
            shootCycle = Math.max(8, shootCycle - 2);
            // 敌机速度增加
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemy.increaseSpeed(2);
            }
            // 敌机血量增加
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemy.increaseHp(20);
            }
            System.out.println("难度提升！当前等级: " + difficultyLevel);
            System.out.println("敌机生成周期: " + enemySpawnCycle);
            System.out.println("射击周期: " + shootCycle);
        }
    }

    @Override
    protected void createEnemy() {
        enemySpawnCounter++;
        if (enemySpawnCounter >= enemySpawnCycle) {
            enemySpawnCounter = 0;
            if (enemyAircrafts.size() < getEnemyMaxNumber()) {
                double random = Math.random();
                if (random < 0.2) {
                    enemyAircrafts.add(new MobEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 12, 40
                    ));
                } else if (random < 0.5) {
                    enemyAircrafts.add(new EliteEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 10, 80
                    ));
                } else if (random < 0.8) {
                    enemyAircrafts.add(new ElitePlusEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_PLUS_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            2, 8, 120
                    ));
                } else {
                    enemyAircrafts.add(new AceEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ACE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            3, 7, 150
                    ));
                }
            }
        }
    }

    @Override
    protected void createBoss() {
        // 困难难度：分数达到阈值时生成Boss，血量递增
        if (score >= getBossSpawnThreshold() && !hasBossSpawned) {
            hasBossSpawned = true;
            bossSpawnCount++;
            int bossHp = BOSS_BASE_HP + (bossSpawnCount - 1) * 200;
            enemyAircrafts.add(new BossEnemyFactory().createEnemy(
                    Main.WINDOW_WIDTH / 2, 50, 5, 0, bossHp
            ));
            audioManager.playBossBGM("bgm_boss");
            System.out.println("Boss出现！血量: " + bossHp + " (第" + bossSpawnCount + "次召唤)");
        }
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 7; // 困难难度敌机数量多
    }

    @Override
    protected double getEnemySpawnCycle() {
        return 15;
    }

    @Override
    protected double getShootCycle() {
        return 15;
    }

    @Override
    protected int getBossHp() {
        return BOSS_BASE_HP + (bossSpawnCount - 1) * 200;
    }

    @Override
    protected boolean canSpawnBoss() {
        return true;
    }

    @Override
    protected int getBossSpawnThreshold() {
        return BOSS_SPAWN_THRESHOLD;
    }
}
