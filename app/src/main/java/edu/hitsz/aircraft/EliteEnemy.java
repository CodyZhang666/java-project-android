package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.StraightShootStrategy;
import java.util.List;

public class EliteEnemy extends AbstractAircraft {

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        setShootStrategy(new StraightShootStrategy(false));
    }

    @Override
    public void forward() {
        super.forward();
        if (locationY >= GameField.HEIGHT) vanish();
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 1, 10);
    }

    // 炸弹：坠毁
    @Override
    public void onBomb() {
        this.vanish();
    }

    // 冰冻：短暂冻结3秒后恢复
    @Override
    public void onFreeze() {
        recoverFromFreeze();
        final int originalSpeedY = this.speedY;
        this.speedY = 0;
        setShootStrategy(new StraightShootStrategy(false)); // 原本策略
        freezeAndRecover(3000, () -> {
            this.speedY = originalSpeedY;
        });
    }
}
