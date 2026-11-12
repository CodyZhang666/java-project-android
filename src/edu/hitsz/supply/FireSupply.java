package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.bullet.ScatterShootStrategy;

/**
 * 火力道具
 * 生效时切换到散射弹道，持续5秒后自动恢复为直射
 * @author hitsz
 */
public class FireSupply extends BaseSupply {

    // 道具效果持续时间（毫秒）
    private static final int DURATION_MS = 5000;

    public FireSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
    }

    @Override
    public void activate(HeroAircraft heroAircraft) {
        System.out.println("FireSupply active! 散射弹道持续5秒");
        // 切换到散射弹道，5秒后自动恢复
        heroAircraft.setShootStrategy(new ScatterShootStrategy(), DURATION_MS);
    }

}
