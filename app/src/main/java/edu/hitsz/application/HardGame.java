package edu.hitsz.application;

import edu.hitsz.aircraftwar.R;

import edu.hitsz.aircraft.BossEnemy;

public class HardGame extends GameRules {
    private long lastDifficultyTime = elapsedMillis;

    public HardGame() {
        super(R.drawable.bg3);
        enemyMaxNumber = 8;
        enemySpawnCycle = 40;
        shootCycle = 10;
        bossScoreThreshold = 80;
        bossScoreInterval = 80;

    }

    @Override
    protected void increaseDifficulty() {
        long now = elapsedMillis;
        if (now - lastDifficultyTime > 20000) { // 每20秒
            lastDifficultyTime = now;
            enemySpawnCycle = Math.max(8, enemySpawnCycle - 1);
            shootCycle = Math.max(10, shootCycle - 1);

        }
    }

    @Override
    protected void onBossSpawn(BossEnemy boss) {
        boss.addHp(50);

    }

}
