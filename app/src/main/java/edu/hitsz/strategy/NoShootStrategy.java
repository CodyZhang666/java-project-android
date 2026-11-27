package edu.hitsz.strategy;

import edu.hitsz.bullet.BaseBullet;
import java.util.Collections;
import java.util.List;

public class NoShootStrategy implements ShootStrategy {
    @Override
    public List<BaseBullet> shoot(int x, int y, int speedY, int direction, int shootNum, int power) {
        return Collections.emptyList();
    }
}
