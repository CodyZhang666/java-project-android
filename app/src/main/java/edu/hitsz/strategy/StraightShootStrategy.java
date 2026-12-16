package edu.hitsz.strategy;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import java.util.LinkedList;
import java.util.List;

public class StraightShootStrategy implements ShootStrategy {
    private boolean isHero;
    public StraightShootStrategy(boolean isHero) { this.isHero = isHero; }
    @Override
    public List<BaseBullet> shoot(int x, int y, int speedY, int direction, int shootNum, int power) {
        List<BaseBullet> res = new LinkedList<>();
        int bulletX = x;
        int bulletY = y + direction * 20;
        int bulletSpeedY = speedY + direction * 5;
        if (isHero) {
            res.add(new HeroBullet(bulletX, bulletY, 0, bulletSpeedY, power));
        } else {
            res.add(new EnemyBullet(bulletX, bulletY, 0, bulletSpeedY, power));
        }
        return res;
    }
}
