package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.ShootStrategy;
import edu.hitsz.strategy.StraightShootStrategy;
import edu.hitsz.strategy.ScatterShootStrategy;
import edu.hitsz.strategy.RingShootStrategy;
import java.util.List;

public class HeroAircraft extends AbstractAircraft {
    private int shootNum = 1;
    private String weapon = "标准火力";
    private int power = 20;
    private int direction = -1;
    private int strategyTimeRemaining;

    public HeroAircraft(int x, int y, int speedX, int speedY, int hp) {
        super(x, y, speedX, speedY, hp);
        setShootStrategy(new StraightShootStrategy(true));
    }

    @Override
    public void forward() { }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), direction, shootNum, power);
    }

    public void addHp(int add) {
        hp += add;
        if (hp > maxHp) hp = maxHp;
    }

    public void setScatterStrategy() {
        setShootStrategy(new ScatterShootStrategy(true));
        weapon = "散射火力";
        shootNum = 3;
        scheduleReset();
    }

    public void setRingStrategy() {
        setShootStrategy(new RingShootStrategy(true));
        weapon = "环形火力";
        shootNum = 8;
        scheduleReset();
    }

    public void resetToStraight() {
        setShootStrategy(new StraightShootStrategy(true));
        weapon = "标准火力";
        shootNum = 1;
    }

    public int weaponTimeRemaining() { return strategyTimeRemaining; }

    public String weaponLabel() { return weapon; }

    private void scheduleReset() {
        strategyTimeRemaining = 10000;
    }

    public void advanceStrategy(int elapsedMillis) {
        if (strategyTimeRemaining == 0) return;
        strategyTimeRemaining = Math.max(0, strategyTimeRemaining - elapsedMillis);
        if (strategyTimeRemaining == 0) resetToStraight();
    }
}
