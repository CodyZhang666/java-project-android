package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

public class BloodSupply extends BaseSupply {
    private int healAmount = 30;

    public BloodSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void effect(HeroAircraft hero) {
        hero.addHp(healAmount);
    }
}
