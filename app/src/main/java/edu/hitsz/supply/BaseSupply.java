package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.GameField;
import edu.hitsz.basic.AbstractFlyingObject;

public abstract class BaseSupply extends AbstractFlyingObject {
    public BaseSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void forward() {
        locationY += speedY;
        if (locationY >= GameField.HEIGHT) {
            vanish();
        }
    }

    public abstract void effect(HeroAircraft hero);
}
