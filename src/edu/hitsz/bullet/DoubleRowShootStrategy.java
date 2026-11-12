package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.LinkedList;
import java.util.List;

/**
 * 双排子弹弹道策略，用于精英敌机
 * @author hitsz
 */
public class DoubleRowShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() + 20;
        // 子弹速度至少比飞机快2，确保子弹在飞机前面
        int speedY = Math.max(aircraft.getSpeedY() + 2, 8);
        
        // 双排子弹
        BaseBullet bullet1 = new EnemyBullet(x - 10, y, 0, speedY, 15);
        BaseBullet bullet2 = new EnemyBullet(x + 10, y, 0, speedY, 15);
        res.add(bullet1);
        res.add(bullet2);
        return res;
    }
}
