package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.LinkedList;
import java.util.List;

/**
 * 普通直射弹道策略
 * @author hitsz
 */
public class StraightShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(AbstractAircraft aircraft) {
        List<BaseBullet> res = new LinkedList<>();
        int x = aircraft.getLocationX();
        int y = aircraft.getLocationY() - 20;
        int speedY = -5;
        BaseBullet bullet = new HeroBullet(x, y, 0, speedY, 30);
        res.add(bullet);
        return res;
    }
}
