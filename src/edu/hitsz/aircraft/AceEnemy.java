package edu.hitsz.aircraft;

import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.FanShootStrategy;
import edu.hitsz.bullet.ShootStrategy;

import java.util.List;

/**
 * 王牌敌机
 * 向屏幕下方移动，且可左右移动，发射子弹
 * @author hitsz
 */
public class AceEnemy extends AbstractAircraft {

    private ShootStrategy shootStrategy;

    public AceEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        // 使用扇形散射弹道策略
        this.shootStrategy = new FanShootStrategy();
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Main.WINDOW_HEIGHT ) {
            vanish();
        }
        // 左右移动边界检查
        if (locationX <= 0 || locationX >= Main.WINDOW_WIDTH) {
            speedX = -speedX;
        }
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

}
