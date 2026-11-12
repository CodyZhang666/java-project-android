package edu.hitsz.application;

import edu.hitsz.aircraft.*;

/**
 * 普通难度游戏
 * 敌机生成适中，Boss血量固定，难度随时间递增
 * 随游戏时间提升：敌机产生周期、敌机速度和敌机血量
 */
public class NormalGame extends BaseGame {

    // Boss血量固定
    private static final int BOSS_HP = 500;
    // Boss生成阈值
    private static final int BOSS_SPAWN_THRESHOLD = 1000;

    public NormalGame() {
        super("medium");
    }

    @Override
    protected void difficultyProgression() {
        gameTime++;
        // 普通难度：敌机产生周期、敌机速度和敌机血量随时间提升
        if (gameTime % 1000 == 0) {
            difficultyLevel++;
            // 敌机产生周期缩短
            enemySpawnCycle = Math.max(10, enemySpawnCycle - 2);
            // 敌机速度增加
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemy.increaseSpeed(1);
            }
            // 敌机血量增加
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemy.increaseHp(10);
            }
            System.out.println("难度提升！当前等级: " + difficultyLevel);
            System.out.println("敌机生成周期: " + enemySpawnCycle);
        }
    }

    @Override
    protected void createEnemy() {
        enemySpawnCounter++;
        if (enemySpawnCounter >= enemySpawnCycle) {
            enemySpawnCounter = 0;
            if (enemyAircrafts.size() < getEnemyMaxNumber()) {
                double random = Math.random();
                if (random < 0.4) {
                    enemyAircrafts.add(new MobEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 10, 30
                    ));
                } else if (random < 0.7) {
                    enemyAircrafts.add(new EliteEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            0, 8, 60
                    ));
                } else if (random < 0.9) {
                    enemyAircrafts.add(new ElitePlusEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_PLUS_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            2, 6, 90
                    ));
                } else {
                    enemyAircrafts.add(new AceEnemyFactory().createEnemy(
                            (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ACE_ENEMY_IMAGE.getWidth())),
                            (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                            3, 5, 120
                    ));
                }
            }
        }
    }

    @Override
    protected void createBoss() {
        // 普通难度：分数达到阈值时生成Boss，血量固定
        if (score >= getBossSpawnThreshold() && !hasBossSpawned) {
            hasBossSpawned = true;
            enemyAircrafts.add(new BossEnemyFactory().createEnemy(
                    Main.WINDOW_WIDTH / 2, 50, 5, 0, BOSS_HP
            ));
            audioManager.playBossBGM("bgm_boss");
            System.out.println("Boss出现！血量: " + BOSS_HP);
        }
    }

    @Override
    protected int getEnemyMaxNumber() {
        return 5; // 普通难度敌机数量适中
    }

    @Override
    protected double getEnemySpawnCycle() {
        return 20;
    }

    @Override
    protected double getShootCycle() {
        return 20;
    }

    @Override
    protected int getBossHp() {
        return BOSS_HP;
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
