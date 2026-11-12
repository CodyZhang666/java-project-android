package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.CircleShootStrategy;
import edu.hitsz.bullet.ShootStrategy;

import java.util.List;

/**
 * Boss敌机
 * 悬浮于界面上方，仅左右移动，发射子弹
 * @author hitsz
 */
public class BossEnemy extends AbstractAircraft {

    private ShootStrategy shootStrategy;

    public BossEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        // 使用环射弹道策略
        this.shootStrategy = new CircleShootStrategy();
    }

    @Override
    public void forward() {
        super.forward();
    }

    @Override
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

}
