package edu.hitsz.application;

import edu.hitsz.aircraftwar.R;

public class NormalGame extends GameRules {
    private long lastDifficultyTime = elapsedMillis;

    public NormalGame() {
        super(R.drawable.bg);
        enemyMaxNumber = 6;
        enemySpawnCycle = 50;
        shootCycle = 15;
        bossScoreThreshold = 100;
        bossScoreInterval = 100;

    }

    @Override
    protected void increaseDifficulty() {
        long now = elapsedMillis;
        if (now - lastDifficultyTime > 30000) { // 每30秒
            lastDifficultyTime = now;
            enemySpawnCycle = Math.max(12, enemySpawnCycle - 2);

        }
    }
}
