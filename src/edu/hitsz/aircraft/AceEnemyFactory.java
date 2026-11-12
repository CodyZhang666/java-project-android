package edu.hitsz.aircraft;

/**
 * 王牌敌机工厂
 * @author hitsz
 */
public class AceEnemyFactory implements EnemyFactory {
    @Override
    public AbstractAircraft createEnemy(int locationX, int locationY, int speedX, int speedY, int hp) {
        return new AceEnemy(locationX, locationY, speedX, speedY, hp);
    }
}
