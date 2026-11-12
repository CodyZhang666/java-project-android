package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.LinkedList;
import java.util.List;

/**
 * 环射弹道策略
 * @author hitsz
 */
public class CircleShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY();
        int bulletNum = 20; // 环射20颗子弹
        double angleStep = 2 * Math.PI / bulletNum;
        
        for (int i = 0; i < bulletNum; i++) {
            double angle = i * angleStep;
            int baseSpeed = 5;
            // 对于敌机，向下的子弹速度要比飞机快
            if (!(aircraft instanceof edu.hitsz.aircraft.HeroAircraft) && Math.sin(angle) > 0) {
                baseSpeed = Math.max(aircraft.getSpeedY() + 2, 8);
            }
            int speedX = (int) (baseSpeed * Math.cos(angle));
            int speedY = (int) (baseSpeed * Math.sin(angle));
            BaseBullet bullet;
            
            // 根据飞机类型创建不同的子弹
            if (aircraft instanceof edu.hitsz.aircraft.HeroAircraft) {
                bullet = new HeroBullet(x, y, speedX, speedY, 30);
            } else {
                bullet = new EnemyBullet(x, y, speedX, speedY, 20);
            }
            res.add(bullet);
        }
        return res;
    }
}
