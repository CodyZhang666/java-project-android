package edu.hitsz.application;

import edu.hitsz.aircraftwar.R;

public class EasyGame extends GameRules {
    public EasyGame() {
        super(R.drawable.bg2);
        enemyMaxNumber = 4;
        enemySpawnCycle = 60;
        shootCycle = 15;
        bossScoreThreshold = Integer.MAX_VALUE; // 永不生成Boss

    }

    @Override
    protected boolean shouldSpawnBoss() {
        return false;
    }

    @Override
    protected void increaseDifficulty() {
        // 简单难度无递进
    }
}
