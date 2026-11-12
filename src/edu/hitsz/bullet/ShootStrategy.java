package edu.hitsz.bullet;

import edu.hitsz.aircraft.AbstractAircraft;
import java.util.List;

/**
 * 弹道策略接口，使用策略模式实现不同的射击逻辑
 * @author hitsz
 */
public interface ShootStrategy {
    List<BaseBullet> shoot(AbstractAircraft aircraft);
}
