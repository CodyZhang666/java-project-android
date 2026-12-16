package edu.hitsz.aircraft;

import edu.hitsz.application.GameField;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.strategy.RingShootStrategy;
import java.util.List;

public class BossEnemy extends AbstractAircraft {
    private int directionX = 1;


    public BossEnemy(int x, int y, int speedX, int speedY, int hp) {
        super(x, y, speedX, speedY, hp);
        setShootStrategy(new RingShootStrategy(false));
    }

    @Override
    public void forward() {
        int margin = getWidth() / 2;
        locationX = Math.max(margin, Math.min(GameField.WIDTH - margin, locationX + speedX * directionX));
        if (locationX == margin) directionX = 1;
        else if (locationX == GameField.WIDTH - margin) directionX = -1;
        if (locationY < 135) locationY = Math.min(135, locationY + speedY);
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(getLocationX(), getLocationY(), getSpeedY(), 1, 12, 15);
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
