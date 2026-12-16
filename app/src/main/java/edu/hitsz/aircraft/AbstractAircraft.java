package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.observer.EnemyObserver;
import edu.hitsz.strategy.ShootStrategy;
import edu.hitsz.strategy.StraightShootStrategy;
import java.util.List;

public abstract class AbstractAircraft extends AbstractFlyingObject implements EnemyObserver {
    protected int maxHp;
    protected int hp;
    protected ShootStrategy shootStrategy;
    private int freezeTimeRemaining;
    private Runnable recoverAction;

    public AbstractAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY);
        this.hp = hp;
        this.maxHp = hp;
        this.shootStrategy = new StraightShootStrategy(false);
    }

    public void setShootStrategy(ShootStrategy strategy) {
        this.shootStrategy = strategy;
    }

    public void decreaseHp(int decrease) {
        hp -= decrease;
        if (hp <= 0) {
            hp = 0;
            vanish();
        }
    }

    public int getHp() { return hp; }

    public void configureFlight(int descent) {
        speedY = descent;
    }

    public abstract List<BaseBullet> shoot();

    // 观察者接口默认空实现，子类按需覆盖
    @Override
    public void onBomb() { }

    @Override
    public void onFreeze() { }

    protected void freezeAndRecover(int delayMillis, Runnable recovery) {
        freezeTimeRemaining = delayMillis;
        recoverAction = recovery;
    }

    protected void recoverFromFreeze() {
        if (recoverAction != null) {
            recoverAction.run();
            recoverAction = null;
        }
    }

    public void advanceFreeze(int elapsedMillis) {
        if (recoverAction == null) return;
        freezeTimeRemaining -= elapsedMillis;
        if (freezeTimeRemaining <= 0) recoverFromFreeze();
    }
}
