package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.RingShootStrategy;
import java.util.List;

public class BossEnemy extends AbstractAircraft {
    private int directionX = 1;
    private int xBoundary = 100;

    public BossEnemy(int x, int y, int speedX, int speedY, int hp) {
        super(x, y, speedX, speedY, hp);
        setShootStrategy(new RingShootStrategy(false));
    }

    @Override
    public void forward() {
        locationX += speedX * directionX;
        if (locationX <= xBoundary || locationX >= GameField.WIDTH - xBoundary) {
            directionX = -directionX;
        }
        if (locationY >= GameField.HEIGHT) vanish();
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 20, 1);
    }

    @Override
    public void onBomb() {
        // 炸弹对Boss无效
    }

    @Override
    public void onFreeze() {
        // 冰冻对Boss无效
    }

    // 供困难难度增加血量使用
    public void addHp(int extra) {
        this.hp += extra;
        this.maxHp += extra;
        if (this.hp > this.maxHp) this.hp = this.maxHp;
    }
}
