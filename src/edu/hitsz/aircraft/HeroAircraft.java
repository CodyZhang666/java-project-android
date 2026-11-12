package edu.hitsz.aircraft;

import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.bullet.ShootStrategy;
import edu.hitsz.bullet.StraightShootStrategy;
import edu.hitsz.bullet.ScatterShootStrategy;
import edu.hitsz.bullet.CircleShootStrategy;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * 英雄飞机，游戏玩家操控
 * 采用单例模式实现
 * @author hitsz
 */
public class HeroAircraft extends AbstractAircraft {

    // 单例实例
    private static HeroAircraft instance;

    // 弹道策略
    private ShootStrategy shootStrategy;

    // 道具效果定时器
    private Timer supplyTimer;

    // 私有构造函数
    private HeroAircraft(int locationX, int locationY, int speedX, int speedY, int hp) {
        super(locationX, locationY, speedX, speedY, hp);
        // 默认使用普通直射弹道
        this.shootStrategy = new StraightShootStrategy();
    }

    // 获取单例实例
    public static HeroAircraft getInstance() {
        if (instance == null) {
            synchronized (HeroAircraft.class) {
                if (instance == null) {
                    // 默认位置和属性
                    instance = new HeroAircraft(
                            200, // locationX
                            500, // locationY
                            0,   // speedX
                            0,   // speedY
                            1000 // hp
                    );
                }
            }
        }
        return instance;
    }

    @Override
    public void forward() {
        // 英雄机由鼠标控制，不通过forward函数移动
    }

    @Override
    /**
     * 通过射击产生子弹
     * @return 射击出的子弹List
     */
    public List<BaseBullet> shoot() {
        return shootStrategy.shoot(this);
    }

    // 设置弹道策略
    public void setShootStrategy(ShootStrategy shootStrategy) {
        this.shootStrategy = shootStrategy;
    }

    // 设置弹道策略并指定持续时间（毫秒），到期后自动恢复为直射
    public void setShootStrategy(ShootStrategy shootStrategy, int durationMs) {
        this.shootStrategy = shootStrategy;

        // 取消之前的定时器
        if (supplyTimer != null) {
            supplyTimer.cancel();
        }

        // 创建新定时器，到期后始终恢复为直射弹道
        supplyTimer = new Timer();
        supplyTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                HeroAircraft.this.shootStrategy = new StraightShootStrategy();
            }
        }, durationMs);
    }

    // 加血方法，用于道具效果
    public void increaseHp(int increase) {
        hp += increase;
        if (hp > maxHp) {
            hp = maxHp;
        }
    }

}
