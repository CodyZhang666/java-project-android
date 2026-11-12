package edu.hitsz.aircraft;

import edu.hitsz.application.Main;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.DoubleRowShootStrategy;
import edu.hitsz.bullet.ShootStrategy;

import java.util.List;

/**
 * 精英敌机
 * 仅向屏幕下方移动，发射子弹
 * @author hitsz
 */
public class EliteEnemy extends AbstractAircraft {

    private ShootStrategy shootStrategy;

    public EliteEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        // 使用双排子弹弹道策略
        this.shootStrategy = new DoubleRowShootStrategy();
    }

    @Override
    public void forward() {
        super.forward();
        // 判定 y 轴向下飞行出界
        if (locationY >= Main.WINDOW_HEIGHT ) {
            vanish();
        }
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

}
