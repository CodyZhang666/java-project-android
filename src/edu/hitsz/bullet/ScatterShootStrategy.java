package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.LinkedList;
import java.util.List;

/**
 * 散射弹道策略
 * @author hitsz
 */
public class ScatterShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() - 20;
        int speedY = -5;
        // 散射3颗子弹
        for (int i = -1; i <= 1; i++) {
            BaseBullet bullet = new HeroBullet(x + i * 20, y, i * 2, speedY, 30);
            res.add(bullet);
        }
        return res;
    }
}
