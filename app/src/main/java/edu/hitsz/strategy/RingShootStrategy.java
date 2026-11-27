package edu.hitsz.strategy;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import java.util.LinkedList;
import java.util.List;

public class RingShootStrategy implements ShootStrategy {
    private boolean isHero;
    public RingShootStrategy(boolean isHero) { this.isHero = isHero; }
    @Override
    public List<BaseBullet> shoot(int x, int y, int speedY, int direction, int shootNum, int power) {
        List<BaseBullet> res = new LinkedList<>();
        int bulletY = y + direction * 2;
        int baseSpeedY = speedY + direction * 5;
        for (int i = 0; i < shootNum; i++) {
            double angle = 2 * Math.PI * i / shootNum;
            int speedX = (int) (5 * Math.cos(angle));
            int speedYOffset = (int) (5 * Math.sin(angle));
            if (isHero) {
                res.add(new HeroBullet(x, bulletY, speedX, baseSpeedY + speedYOffset, power));
            } else {
                res.add(new EnemyBullet(x, bulletY, speedX, baseSpeedY + speedYOffset, power));
            }
        }
        return res;
    }
}
