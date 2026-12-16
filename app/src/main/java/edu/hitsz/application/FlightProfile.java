package edu.hitsz.application;

import edu.hitsz.aircraftwar.R;

enum FlightProfile {
    EASY(R.drawable.bg2, 160, 4, 1600, 1200, 16, 9, 10, 25, 0, 0, 0, 3, 4),
    NORMAL(R.drawable.bg, 120, 6, 1150, 850, 20, 13, 17, 38, 180, 220, 300, 4, 3),
    HARD(R.drawable.bg3, 100, 8, 820, 570, 23, 17, 24, 48, 150, 200, 435, 6, 2);

    final int background;
    final int health;
    final int enemyLimit;
    final int spawnMs;
    final int volleyMs;
    final int heroShotSpeed;
    final int enemyShotSpeed;
    final int bulletDamage;
    final int ramDamage;
    final int firstBoss;
    final int nextBoss;
    final int bossHealth;
    final int scrollPerTick;
    final int guaranteedSupplyKills;

    FlightProfile(int background, int health, int enemyLimit, int spawnMs, int volleyMs,
                  int heroShotSpeed, int enemyShotSpeed, int bulletDamage, int ramDamage,
                  int firstBoss, int nextBoss, int bossHealth, int scrollPerTick, int guaranteedSupplyKills) {
        this.background = background;
        this.health = health;
        this.enemyLimit = enemyLimit;
        this.spawnMs = spawnMs;
        this.volleyMs = volleyMs;
        this.heroShotSpeed = heroShotSpeed;
        this.enemyShotSpeed = enemyShotSpeed;
        this.bulletDamage = bulletDamage;
        this.ramDamage = ramDamage;
        this.firstBoss = firstBoss;
        this.nextBoss = nextBoss;
        this.bossHealth = bossHealth;
        this.scrollPerTick = scrollPerTick;
        this.guaranteedSupplyKills = guaranteedSupplyKills;
    }

    int enemyType(int roll, int wave) {
        return switch (this) {
            case EASY -> roll < 78 ? 0 : 1;
            case NORMAL -> roll < (wave == 1 ? 66 : 52) ? 0 : roll < 83 ? 1 : 2;
            case HARD -> roll < 28 ? 0 : roll < 50 ? 1 : roll < 76 ? 2 : 3;
        };
    }
}
