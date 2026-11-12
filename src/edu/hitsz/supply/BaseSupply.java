package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.basic.AbstractFlyingObject;

/**
 * 道具抽象类
 * @author hitsz
 */
public abstract class BaseSupply extends AbstractFlyingObject {

    public BaseSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    /**
     * 道具激活方法
     * @param heroAircraft 英雄机
     */
    public abstract void activate(HeroAircraft heroAircraft);

}
