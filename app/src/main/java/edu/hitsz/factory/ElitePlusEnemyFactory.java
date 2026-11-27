package edu.hitsz.factory;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.ElitePlusEnemy;

public class ElitePlusEnemyFactory implements EnemyFactory {
    @Override
    public AbstractAircraft createEnemy(int x, int y) {
        // speedX=2 用于左右摆动，speedY=6 向下速度
        return new ElitePlusEnemy(x, y, 2, 3, 80);
    }
}
