package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * 加血道具
 * @author hitsz
 */
public class BloodSupply extends BaseSupply {

    private int bloodValue = 200;

    public BloodSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft heroAircraft) {
        heroAircraft.increaseHp(bloodValue);
    }

}
