package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;

public class BombSupply extends BaseSupply {
    public BombSupply(int x, int y, int speedX, int speedY) {
        super(x, y, speedX, speedY);
    }

    @Override
    public void effect(HeroAircraft hero) {
        System.out.println("BombSupply active! (Clear non-boss enemies and bullets)");
    }
}
