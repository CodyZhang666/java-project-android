package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.supply.*;
import edu.hitsz.factory.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public abstract class GameRules {
    protected final HeroAircraft heroAircraft;
    protected final List<AbstractAircraft> enemyAircrafts;
    protected final List<BaseBullet> heroBullets;
    protected final List<BaseBullet> enemyBullets;
    protected final List<BaseSupply> supplies;
    protected int enemyMaxNumber;
    protected double enemySpawnCycle;
    protected int enemySpawnCounter = 0;
    protected double shootCycle;
    protected int shootCounter = 0;
    protected int score = 0;
    protected final List<EnemyFactory> enemyFactories;
    protected final Random random = new Random();
    protected int bossScoreThreshold;          // 第一次召唤 Boss 所需分数
    protected AbstractAircraft bossEnemy = null;
    protected long elapsedMillis;
    final int backgroundResource;
    private boolean gameEnded;
    static final int TICK_MS = 40;
    Runnable onHit = () -> {};
    Consumer<Boolean> onSupply = isBomb -> {};
    Consumer<Boolean> onBossChanged = present -> {};

    protected int lastBossScore = 0;            // 上次召唤 Boss 时的分数
    protected int bossScoreInterval = 100;      // 每次召唤需要额外增加的分数（普通难度100，困难可覆盖为80）

    protected GameRules(int backgroundResource) {
        this.backgroundResource = backgroundResource;
        heroAircraft = new HeroAircraft(GameField.WIDTH / 2, GameField.HEIGHT, 0, 0, 200);
        heroAircraft.setLocation(GameField.WIDTH / 2, GameField.HEIGHT - heroAircraft.getHeight());
        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        supplies = new LinkedList<>();
        enemyFactories = Arrays.asList(
                new MobEnemyFactory(),
                new EliteEnemyFactory(),
                new ElitePlusEnemyFactory(),
                new AceEnemyFactory()
        );
    }

    final void tick() {
        if (gameEnded) return;
        elapsedMillis += TICK_MS;
        heroAircraft.advanceStrategy(TICK_MS);
        for (AbstractAircraft enemy : enemyAircrafts) enemy.advanceFreeze(TICK_MS);

        if (++enemySpawnCounter >= enemySpawnCycle) {
            enemySpawnCounter = 0;
            if (enemyAircrafts.size() < enemyMaxNumber && bossEnemy == null) spawnEnemy();
        }
        int threshold = lastBossScore == 0 ? bossScoreThreshold : lastBossScore + bossScoreInterval;
        if (shouldSpawnBoss() && bossEnemy == null && score >= threshold) spawnBoss();
        shootAction();
        bulletsMoveAction();
        aircraftsMoveAction();
        for (BaseSupply supply : supplies) supply.forward();
        crashCheckAction();
        postProcessAction();
        if (bossEnemy != null && bossEnemy.notValid()) {
            bossEnemy = null;
            onBossChanged.accept(false);
        }
        gameEnded = heroAircraft.getHp() <= 0;
        increaseDifficulty();
    }

    final boolean isOver() {
        return gameEnded;
    }

    final void moveHero(float x, float y) {
        int halfWidth = heroAircraft.getWidth() / 2;
        int halfHeight = heroAircraft.getHeight() / 2;
        heroAircraft.setLocation(
                Math.max(halfWidth, Math.min(GameField.WIDTH - halfWidth, x)),
                Math.max(halfHeight, Math.min(GameField.HEIGHT - halfHeight, y)));
    }

    protected void spawnEnemy() {
        int y = random.nextInt(GameField.HEIGHT / 20);
        EnemyFactory factory = enemyFactories.get(random.nextInt(enemyFactories.size()));
        AbstractAircraft enemy = factory.createEnemy(GameField.WIDTH / 2, y);
        int halfWidth = enemy.getWidth() / 2;
        enemy.setLocation(halfWidth + random.nextInt(GameField.WIDTH - 2 * halfWidth), y);
        enemyAircrafts.add(enemy);
    }

    protected boolean shouldSpawnBoss() { return true; }
    protected void increaseDifficulty() { }
    protected void onBossSpawn(BossEnemy boss) { }

    private void spawnBoss() {

        lastBossScore = score;   // 记录本次召唤时的分数
        int x = GameField.WIDTH / 2;
        int y = 100;
        BossEnemyFactory factory = new BossEnemyFactory();
        bossEnemy = factory.createEnemy(x, y);
        if (bossEnemy instanceof BossEnemy) {
            onBossSpawn((BossEnemy) bossEnemy);
        }
        enemyAircrafts.add(bossEnemy);
        onBossChanged.accept(true);



    }

    private void shootAction() {
        shootCounter++;
        if (shootCounter >= shootCycle) {
            shootCounter = 0;
            heroBullets.addAll(heroAircraft.shoot());
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemyBullets.addAll(enemy.shoot());
            }
        }
    }

    private void bulletsMoveAction() {
        for (BaseBullet b : heroBullets) b.forward();
        for (BaseBullet b : enemyBullets) b.forward();
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft e : enemyAircrafts) e.forward();
    }

    private void crashCheckAction() {

        // 1. 英雄子弹 vs 敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) continue;
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy.notValid()) continue;
                if (enemy.crash(bullet)) {
                    onHit.run();
                    enemy.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemy.notValid()) {
                        int addScore = (enemy instanceof BossEnemy) ? 100 : 10;
                        score += addScore;


                        if (enemy instanceof EliteEnemy) {
                            dropSupply(enemy, 0.3, new String[]{"Blood","Fire","FirePlus","Bomb"});
                        } else if (enemy instanceof ElitePlusEnemy) {
                            dropSupply(enemy, 0.35, new String[]{"Blood","Fire","FirePlus","Bomb"});
                        } else if (enemy instanceof AceEnemy) {
                            dropSupply(enemy, 0.4, new String[]{"Blood","Fire","FirePlus","Bomb","Freeze"});
                        } else if (enemy instanceof BossEnemy) {
                            for (int i = 0; i < 3; i++) {
                                dropSupply(enemy, 1.0, new String[]{"Blood","Fire","FirePlus","Bomb","Freeze"});
                            }



                        }
                    }
                }
                if (bullet.notValid()) break;
            }
        }

        for (AbstractAircraft enemy : enemyAircrafts) {
            if (!enemy.notValid() && enemy.crash(heroAircraft)) {
                enemy.vanish();
                heroAircraft.decreaseHp(heroAircraft.getHp());
                return;
            }
        }

        // 2. 敌机子弹攻击英雄机
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) continue;
            if (bullet.crash(heroAircraft)) {
                onHit.run();
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
                if (heroAircraft.getHp() <= 0) {
                    return;
                }
            }
        }

        // 3. 英雄机拾取道具
        Iterator<BaseSupply> it = supplies.iterator();
        while (it.hasNext()) {
            BaseSupply supply = it.next();
            if (!supply.notValid() && supply.crash(heroAircraft)) {
                onSupply.accept(supply instanceof BombSupply);
                if (supply instanceof FireSupply) {
                    heroAircraft.setScatterStrategy();

                } else if (supply instanceof FirePlusSupply) {
                    heroAircraft.setRingStrategy();

                } else if (supply instanceof BombSupply) {
                    applyBombToEnemies();
                } else if (supply instanceof FreezeSupply) {
                    applyFreezeToEnemies();
                } else {
                    supply.effect(heroAircraft);
                }
                supply.vanish();
                it.remove();
            }
        }
    }

    private void applyBombToEnemies() {
        int bombScore = 0;
        List<AbstractAircraft> toRemove = new ArrayList<>();
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (!(enemy instanceof BossEnemy)) {
                enemy.onBomb();
                if (enemy.notValid()) {
                    bombScore += 10;
                    toRemove.add(enemy);
                }
            } else {
                enemy.onBomb();
            }
        }
        enemyAircrafts.removeAll(toRemove);
        score += bombScore;
        enemyBullets.clear();

    }

    private void applyFreezeToEnemies() {
        for (AbstractAircraft enemy : enemyAircrafts) {
            enemy.onFreeze();
        }

    }

    private void dropSupply(AbstractAircraft enemy, double rate, String[] types) {
        if (random.nextDouble() < rate) {
            String type = types[random.nextInt(types.length)];
            BaseSupply supply = BaseSupplyFactory.createSupply(type,
                    enemy.getLocationX(), enemy.getLocationY(), 0, 5);
            supplies.add(supply);
        }
    }

    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        supplies.removeIf(AbstractFlyingObject::notValid);
    }
}
