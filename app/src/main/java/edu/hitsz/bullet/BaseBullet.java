package edu.hitsz.bullet;

import edu.hitsz.application.GameField;
import edu.hitsz.basic.AbstractFlyingObject;

/**
 * 子弹基类
 * @author hitsz
 */
public abstract class BaseBullet extends AbstractFlyingObject {

    private int power;
    private int previousX;
    private int previousY;

    public BaseBullet(int locationX, int locationY, int speedX, int speedY, int power) {
        super(locationX, locationY, speedX, speedY);
        this.power = power;
        previousX = locationX;
        previousY = locationY;
    }

    @Override
    public void forward() {
        previousX = locationX;
        previousY = locationY;
        locationX += speedX;
        locationY += speedY;

        // 判定 x 轴出界
        if (locationX <= 0 || locationX >= GameField.WIDTH) {
            vanish();
        }

        // 判定 y 轴出界
        if (speedY > 0 && locationY >= GameField.HEIGHT ) {
            // 向下飞行出界
            vanish();
        }else if (locationY <= 0){
            // 向上飞行出界
            vanish();
        }
    }

    public void configureVelocity(int speed, int damage) {
        double length = Math.hypot(speedX, speedY);
        if (length > 0) {
            speedX = (int) Math.round(speed * speedX / length);
            speedY = (int) Math.round(speed * speedY / length);
        }
        power = damage;
    }

    public void driftToward(int x, int y) {
        double length = Math.hypot(x - locationX, y - locationY);
        if (length > 0) {
            speedX += (int) Math.round(3 * (x - locationX) / length);
            speedY += (int) Math.round(3 * (y - locationY) / length);
        }
    }

    @Override
    public boolean crash(AbstractFlyingObject target) {
        return sweptCrash(target, previousX, previousY, locationX, locationY);
    }

    public int getPower() {
        return power;
    }
}
