package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.ScatterShootStrategy;
import java.util.List;

public class AceEnemy extends AbstractAircraft {
    private int directionX = 1;


    public AceEnemy(int x, int y, int speedX, int speedY, int hp) {
        super(x, y, speedX, speedY, hp);
        setShootStrategy(new ScatterShootStrategy(false));
    }

    @Override
    public void forward() {
        int margin = getWidth() / 2;
        locationX = Math.max(margin, Math.min(GameField.WIDTH - margin, locationX + speedX * directionX));
        if (locationX == margin) directionX = 1;
        else if (locationX == GameField.WIDTH - margin) directionX = -1;
        locationY += speedY;
        if (locationY >= GameField.HEIGHT) vanish();
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 3, 15);
    }

    // 炸弹：扣30血，不直接坠毁
    @Override
    public void onBomb() {
        this.decreaseHp(30);
        if (this.getHp() <= 0) {
            this.vanish();
        }
    }

    // 冰冻：速度减半，5秒后恢复
    @Override
    public void onFreeze() {
        recoverFromFreeze();
        final int originalSpeedX = this.speedX;
        final int originalSpeedY = this.speedY;
        this.speedX /= 2;
        this.speedY /= 2;
        freezeAndRecover(5000, () -> {
            this.speedX = originalSpeedX;
            this.speedY = originalSpeedY;
        });
    }
}
