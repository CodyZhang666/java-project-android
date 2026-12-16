package edu.hitsz.application;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.BossEnemy;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.factory.*;
import edu.hitsz.supply.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public abstract class GameRules {
    static final int TICK_MS = 20;
    private static final int WAVE_MS = 18000;
    private static final int HERO_VOLLEY_MS = 180;
    private static final int HIT_GRACE_MS = 850;
    private static final int FREEZE_MS = 3000;
    private static final int BOSS_WARNING_MS = 1800;
    private static final int MAX_BOMBS = 2;
    private static final List<EnemyFactory> ENEMIES = List.of(new MobEnemyFactory(),
            new EliteEnemyFactory(), new ElitePlusEnemyFactory(), new AceEnemyFactory());

    final FlightProfile profile;
    final HeroAircraft heroAircraft;
    final List<AbstractAircraft> enemyAircrafts = new ArrayList<>();
    final List<BaseBullet> heroBullets = new ArrayList<>();
    final List<BaseBullet> enemyBullets = new ArrayList<>();
    final List<BaseSupply> supplies = new ArrayList<>();
    final List<Impact> impacts = new ArrayList<>();
    final Random random = new Random();
    int score;
    int bombs;
    int hitGrace;
    int freezeRemaining;
    int bossWarning;
    int wave = 1;
    long elapsedMillis;
    String notice = "";
    int noticeRemaining;
    AbstractAircraft bossEnemy;
    private boolean gameEnded;
    private int nextBossScore;
    private int spawnRemaining = 500;
    private int heroVolley;
    private int enemyVolley;
    private int killsSinceSupply;

    Runnable onHit = () -> {};
    Consumer<Boolean> onSupply = isBomb -> {};
    Consumer<Boolean> onBossChanged = present -> {};

    record Impact(int x, int y, boolean destruction, long expires) {}

    protected GameRules(FlightProfile profile) {
        this.profile = profile;
        nextBossScore = profile.firstBoss;
        enemyVolley = profile.volleyMs;
        heroAircraft = new HeroAircraft(GameField.WIDTH / 2, GameField.HEIGHT - 70, 0, 0, profile.health);
    }

    final void tick() {
        if (gameEnded) return;
        elapsedMillis += TICK_MS;
        wave = 1 + (int) (elapsedMillis / WAVE_MS);
        hitGrace = Math.max(0, hitGrace - TICK_MS);
        freezeRemaining = Math.max(0, freezeRemaining - TICK_MS);
        noticeRemaining = Math.max(0, noticeRemaining - TICK_MS);
        heroAircraft.advanceStrategy(TICK_MS);
        impacts.removeIf(impact -> impact.expires <= elapsedMillis);

        updateSpawns();
        shoot();
        heroBullets.forEach(BaseBullet::forward);
        enemyBullets.forEach(BaseBullet::forward);
        if (freezeRemaining == 0) enemyAircrafts.forEach(AbstractAircraft::forward);
        supplies.forEach(BaseSupply::forward);
        handleCollisions();
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        supplies.removeIf(AbstractFlyingObject::notValid);
        if (bossEnemy != null && bossEnemy.notValid()) {
            bossEnemy = null;
            onBossChanged.accept(false);
        }
        gameEnded = heroAircraft.getHp() <= 0;
    }

    private void updateSpawns() {
        if (bossWarning > 0) {
            bossWarning -= TICK_MS;
            if (bossWarning <= 0) {
                BossEnemy boss = new BossEnemy(GameField.WIDTH / 2, -105, 3, 3, profile.bossHealth);
                bossEnemy = boss;
                enemyAircrafts.add(boss);
                enemyVolley = profile.volleyMs;
                onBossChanged.accept(true);
            }
            return;
        }
        if (bossEnemy != null) return;
        if (nextBossScore > 0 && score >= nextBossScore) {
            bossWarning = BOSS_WARNING_MS;
            nextBossScore = score + profile.nextBoss;
            enemyBullets.clear();
            return;
        }
        if ((spawnRemaining -= TICK_MS) > 0) return;
        spawnRemaining = Math.max(profile.spawnMs * 2 / 3, profile.spawnMs - (wave - 1) * 120);
        if (enemyAircrafts.size() >= profile.enemyLimit) return;
        spawnEnemy();
        if (profile == FlightProfile.HARD && wave >= 2 && enemyAircrafts.size() < profile.enemyLimit
                && random.nextInt(4) == 0) spawnEnemy();
    }

    private void spawnEnemy() {
        int type = profile.enemyType(random.nextInt(100), wave);
        AbstractAircraft enemy = ENEMIES.get(type).createEnemy(GameField.WIDTH / 2, -40);
        int margin = enemy.getWidth() / 2 + 16;
        enemy.setLocation(margin + random.nextInt(GameField.WIDTH - 2 * margin), -enemy.getHeight() / 2);
        enemy.configureFlight(profile == FlightProfile.EASY ? 2 : profile == FlightProfile.NORMAL ? 3 : 4);
        enemyAircrafts.add(enemy);
    }

    private void shoot() {
        if ((heroVolley -= TICK_MS) <= 0) {
            heroVolley = HERO_VOLLEY_MS;
            for (BaseBullet bullet : heroAircraft.shoot()) {
                bullet.configureVelocity(profile.heroShotSpeed, bullet.getPower());
                heroBullets.add(bullet);
            }
        }
        if (freezeRemaining > 0 || (enemyVolley -= TICK_MS) > 0) return;
        enemyVolley = Math.max(profile.volleyMs * 3 / 4, profile.volleyMs - (wave - 1) * 55);
        int targetX = heroAircraft.getLocationX();
        int targetY = heroAircraft.getLocationY();
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy.getLocationY() < enemy.getHeight() / 2 || enemy.getLocationY() + 45 >= targetY) continue;
            for (BaseBullet bullet : enemy.shoot()) {
                int damage = profile.bulletDamage + (enemy == bossEnemy ? 5 : 0);
                bullet.configureVelocity(profile.enemyShotSpeed, damage);
                if (enemy == bossEnemy && profile == FlightProfile.HARD) {
                    bullet.driftToward(targetX, targetY);
                }
                enemyBullets.add(bullet);
            }
        }
    }

    final boolean isOver() { return gameEnded; }

    final void moveHero(float x, float y) {
        int halfWidth = heroAircraft.getWidth() / 2;
        int halfHeight = heroAircraft.getHeight() / 2;
        heroAircraft.setLocation(Math.max(halfWidth, Math.min(GameField.WIDTH - halfWidth, x)),
                Math.max(72, Math.min(GameField.HEIGHT - halfHeight, y)));
    }

    private void handleCollisions() {
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) continue;
            for (AbstractAircraft enemy : enemyAircrafts) {
                if (enemy.notValid() || !bullet.crash(enemy)) continue;
                bullet.vanish();
                enemy.decreaseHp(bullet.getPower());
                onHit.run();
                if (enemy.notValid()) awardKill(enemy, true);
                else impact(bullet, false);
                break;
            }
        }

        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy.notValid() || !enemy.crash(heroAircraft)) continue;
            if (enemy != bossEnemy) {
                enemy.vanish();
                impact(enemy, true);
            }
            damageHero(profile.ramDamage + (enemy == bossEnemy ? 12 : 0));
        }

        for (BaseBullet bullet : enemyBullets) {
            if (!bullet.notValid() && bullet.crash(heroAircraft)) {
                bullet.vanish();
                damageHero(bullet.getPower());
            }
        }
        if (heroAircraft.getHp() == 0) return;

        for (BaseSupply supply : supplies) {
            if (supply.notValid() || !supply.crash(heroAircraft)) continue;
            supply.vanish();
            if (supply instanceof BombSupply) {
                bombs = Math.min(MAX_BOMBS, bombs + 1);
                announce("炸弹就绪");
            } else if (supply instanceof FreezeSupply) {
                freezeRemaining = FREEZE_MS;
                announce("冻结敌机");
            } else {
                int before = heroAircraft.getHp();
                supply.effect(heroAircraft);
                if (supply instanceof BloodSupply) {
                    announce(before == heroAircraft.getHp() ? "生命已满" : "生命 +" + (heroAircraft.getHp() - before));
                } else {
                    announce(heroAircraft.weaponLabel());
                }
            }
            onSupply.accept(false);
        }
    }

    final void useBomb() {
        if (bombs == 0 || gameEnded) return;
        bombs--;
        enemyBullets.clear();
        for (AbstractAircraft enemy : enemyAircrafts) {
            if (enemy.notValid()) continue;
            enemy.decreaseHp(enemy == bossEnemy ? 100 : enemy.getHp());
            if (enemy.notValid()) awardKill(enemy, false);
        }
        announce("炸弹已引爆");
        onSupply.accept(true);
    }

    private void damageHero(int amount) {
        if (hitGrace > 0 || heroAircraft.getHp() == 0) return;
        heroAircraft.decreaseHp(amount);
        hitGrace = HIT_GRACE_MS;
        impact(heroAircraft, false);
        onHit.run();
    }

    private void awardKill(AbstractAircraft enemy, boolean allowDrop) {
        boolean boss = enemy == bossEnemy;
        score += boss ? 120 : 10;
        impact(enemy, true);
        if (boss) {
            drop("Blood", enemy.getLocationX() - 54, enemy.getLocationY());
            if (allowDrop) drop("FirePlus", enemy.getLocationX() + 54, enemy.getLocationY());
        } else if (allowDrop && ++killsSinceSupply >= profile.guaranteedSupplyKills) {
            killsSinceSupply = 0;
            int roll = random.nextInt(100);
            String type;
            if (heroAircraft.getHp() * 2 < profile.health && roll < 55) type = "Blood";
            else if (bombs == MAX_BOMBS || roll < 36) type = roll < 18 ? "Blood" : "Fire";
            else if (roll < 58) type = "FirePlus";
            else if (roll < 80) type = "Bomb";
            else type = "Freeze";
            drop(type, enemy.getLocationX(), enemy.getLocationY());
        }
    }

    private void drop(String type, int x, int y) {
        supplies.add(BaseSupplyFactory.createSupply(type,
                Math.max(24, Math.min(GameField.WIDTH - 24, x)), Math.max(15, y), 0, 3));
    }

    private void announce(String message) {
        notice = message;
        noticeRemaining = 1300;
    }

    private void impact(AbstractFlyingObject object, boolean destruction) {
        impacts.add(new Impact(object.getLocationX(), object.getLocationY(), destruction,
                elapsedMillis + (destruction ? 280 : 160)));
    }
}
