package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.CircleShootStrategy;

/**
 * 超级火力道具
 * 生效时切换到环射弹道，持续8秒后自动恢复为直射
 * @author hitsz
 */
public class FirePlusSupply extends BaseSupply {

    private static final int DURATION_MS = 8000;

    public FirePlusSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft heroAircraft) {
        System.out.println("FirePlusSupply active! 环射弹道持续8秒");
        heroAircraft.setShootStrategy(new CircleShootStrategy(), DURATION_MS);
    }

}
