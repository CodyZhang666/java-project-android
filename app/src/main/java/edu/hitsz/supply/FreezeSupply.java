package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

public class FreezeSupply extends BaseSupply {
    public FreezeSupply(int x, int y, int speedX, int speedY) {
        super(x, y, speedX, speedY);
    }

    @Override
    public void effect(HeroAircraft hero) {
        System.out.println("FreezeSupply active! (Freeze enemies temporarily)");
    }
}
