package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.DoubleShootStrategy;
import java.util.List;

public class ElitePlusEnemy extends AbstractAircraft {
    private int directionX = 1;


    public ElitePlusEnemy(int x, int y, int speedX, int speedY, int hp) {
        super(x, y, speedX, speedY, hp);
        setShootStrategy(new DoubleShootStrategy());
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
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 2, 10);
    }

    @Override
    public void onBomb() {
        this.vanish();
    }

    @Override
    public void onFreeze() {
        recoverFromFreeze();
        final int originalSpeedY = this.speedY;
        this.speedY = 0;
        freezeAndRecover(3000, () -> {
            this.speedY = originalSpeedY;
        });
    }
}
