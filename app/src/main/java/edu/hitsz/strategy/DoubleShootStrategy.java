package edu.hitsz.strategy;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import java.util.LinkedList;
import java.util.List;

public class DoubleShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(int x, int y, int speedY, int direction, int shootNum, int power) {
        List<BaseBullet> res = new LinkedList<>();
        int bulletY = y + direction * 2;
        int bulletSpeedY = speedY + direction * 5;
        res.add(new EnemyBullet(x - 15, bulletY, 0, bulletSpeedY, power));
        res.add(new EnemyBullet(x + 15, bulletY, 0, bulletSpeedY, power));
        return res;
    }
}
