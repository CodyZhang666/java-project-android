package edu.hitsz.aircraft;

/**
 * 敌机工厂接口，使用工厂方法模式
 * @author hitsz
 */
public interface EnemyFactory {
    AbstractAircraft createEnemy(int locationX, int locationY, int speedX, int speedY, int hp);
}
