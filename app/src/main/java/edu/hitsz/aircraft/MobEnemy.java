package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.NoShootStrategy;
import java.util.List;

public class MobEnemy extends AbstractAircraft {

    public MobEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        setShootStrategy(new NoShootStrategy());
    }

    @Override
    public void forward() {
        super.forward();
        if (locationY >= GameField.HEIGHT) vanish();
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 0, 0);
    }

    // 炸弹：直接坠毁
    @Override
    public void onBomb() {
        this.vanish();
    }

    // 冰冻：永久冻结（速度归零，不射击）
    @Override
    public void onFreeze() {
        this.speedY = 0;
        setShootStrategy(new NoShootStrategy());
    }
}
