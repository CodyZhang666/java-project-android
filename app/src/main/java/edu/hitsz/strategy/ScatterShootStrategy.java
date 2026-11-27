package edu.hitsz.strategy;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.EnemyBullet;
import edu.hitsz.bullet.HeroBullet;
import java.util.LinkedList;
import java.util.List;

public class ScatterShootStrategy implements ShootStrategy {
    private boolean isHero;
    public ScatterShootStrategy(boolean isHero) { this.isHero = isHero; }
    @Override
    public List<BaseBullet> shoot(int x, int y, int speedY, int direction, int shootNum, int power) {
        List<BaseBullet> res = new LinkedList<>();
        int bulletY = y + direction * 2;
        int bulletSpeedY = speedY + direction * 5;
        int[] offsets = {0, -20, 20};
        int[] xSpeeds = {0, -3, 3};
        for (int i = 0; i < 3; i++) {
            if (isHero) {
                res.add(new HeroBullet(x + offsets[i], bulletY, xSpeeds[i], bulletSpeedY, power));
            } else {
                res.add(new EnemyBullet(x + offsets[i], bulletY, xSpeeds[i], bulletSpeedY, power));
            }
        }
        return res;
    }
}
