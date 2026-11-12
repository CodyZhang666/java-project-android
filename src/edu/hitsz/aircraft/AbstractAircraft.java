package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.observer.Observer;
import java.util.List;

/**
 * 所有种类飞机的抽象父类
 * 实现Observer接口，响应炸弹和冰冻道具效果
 * @author hitsz
 */
public abstract class AbstractAircraft extends AbstractFlyingObject implements Observer {

    //最大生命值
    protected int maxHp;
    protected int hp;

    //原始速度，用于冰冻效果恢复
    protected int originalSpeedY;

    public AbstractAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY);
        this.hp = hp;
        this.maxHp = hp;
        this.originalSpeedY = speedY;
    }

    public void decreaseHp(int decrease){
        hp -= decrease;
        if(hp <= 0){
            hp=0;
            vanish();
        }
    }

    public int getHp() {
        return hp;
    }

    /**
     * 响应道具效果
     * @param effect 效果类型："bomb" 或 "freeze"
     */
    @Override
    public void update(String effect) {
        if ("bomb".equals(effect)) {
            // 炸弹效果：直接销毁敌机
            vanish();
        } else if ("freeze".equals(effect)) {
            // 冰冻效果：减慢速度
            speedY = speedY / 2;
            if (speedY < 1) speedY = 1;
        }
    }

    /**
     * 恢复原始速度（冰冻效果结束后调用）
     */
    public void restoreSpeed() {
        this.speedY = originalSpeedY;
    }

    /**
     * 增加敌机速度（用于难度递进）
     * @param increase 速度增加量
     */
    public void increaseSpeed(int increase) {
        this.speedY += increase;
    }

    /**
     * 增加敌机血量（用于难度递进）
     * @param increase 血量增加量
     */
    public void increaseHp(int increase) {
        this.hp += increase;
        this.maxHp += increase;
    }

    /**
     * 飞机射击方法
     * @return
     *  可射击对象需实现，返回子弹列表
     *  非可射击对象空实现，返回空列表
     */
    public abstract List<BaseBullet> shoot();

}


