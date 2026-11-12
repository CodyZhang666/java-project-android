package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.LinkedList;
import java.util.List;

/**
 * 扇形散射弹道策略，用于王牌敌机
 * @author hitsz
 */
public class FanShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + 20;
        // 子弹速度至少比飞机快2，确保子弹在飞机前面
        int speedY = Math.max(aircraft.getSpeedY() + 2, 8);
        
        // 扇形散射3颗子弹
        BaseBullet bullet1 = new EnemyBullet(x - 20, y, -2, speedY, 25);
        BaseBullet bullet2 = new EnemyBullet(x, y, 0, speedY, 25);
        BaseBullet bullet3 = new EnemyBullet(x + 20, y, 2, speedY, 25);
        res.add(bullet1);
        res.add(bullet2);
        res.add(bullet3);
        return res;
    }
}
