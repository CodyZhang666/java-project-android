package edu.hitsz.test;

import edu.hitsz.aircraft.HeroAircraft;

/**
 * HeroAircraft单元测试类
 * 测试至少3个方法（含父类方法）
 */
public class HeroAircraftTest {

    public static void main(String[] args) {
        System.out.println("开始 HeroAircraft 单元测试...\n");

        testGetInstance();
        testDecreaseHp();
        testIncreaseHp();

        System.out.println("\n所有测试通过！");
    }

    /**
     * 测试1：单例模式 - getInstance方法
     * 验证多次获取的是同一个实例
     */
    public static void testGetInstance() {
        System.out.println("测试1: getInstance() - 单例模式测试");
        HeroAircraft instance1 = HeroAircraft.getInstance();
        HeroAircraft instance2 = HeroAircraft.getInstance();

        assert instance1 == instance2 : "单例模式测试失败：获取的不是同一个实例";
        System.out.println("  ✓ 两次获取的是同一个实例");

        assert instance1 != null : "单例模式测试失败：实例为null";
        System.out.println("  ✓ 实例不为null");
        System.out.println();
    }

    /**
     * 测试2：父类方法 - decreaseHp（扣血）
     * 验证扣血后生命值正确减少
     */
    public static void testDecreaseHp() {
        System.out.println("测试2: decreaseHp() - 扣血功能测试");
        HeroAircraft hero = HeroAircraft.getInstance();
        int initialHp = hero.getHp();
        System.out.println("  初始生命值: " + initialHp);

        // 扣血100
        hero.decreaseHp(100);
        int hpAfterDecrease = hero.getHp();
        System.out.println("  扣血100后生命值: " + hpAfterDecrease);

        assert hpAfterDecrease == initialHp - 100 : "扣血测试失败：生命值计算错误";
        System.out.println("  ✓ 扣血后生命值正确");

        // 测试扣血到0以下
        hero.decreaseHp(initialHp);
        int hpAfterZero = hero.getHp();
        System.out.println("  扣血到0后生命值: " + hpAfterZero);

        assert hpAfterZero <= 0 : "扣血测试失败：生命值应该小于等于0";
        System.out.println("  ✓ 扣血到0以下生命值正确");
        System.out.println();
    }

    /**
     * 测试3：increaseHp（加血）
     * 验证加血后生命值正确增加，且不超过最大值
     */
    public static void testIncreaseHp() {
        System.out.println("测试3: increaseHp() - 加血功能测试");
        HeroAircraft hero = HeroAircraft.getInstance();

        // 先扣血到较低水平
        hero.decreaseHp(500);
        int hpBeforeIncrease = hero.getHp();
        System.out.println("  当前生命值: " + hpBeforeIncrease);

        // 加血200
        hero.increaseHp(200);
        int hpAfterIncrease = hero.getHp();
        System.out.println("  加血200后生命值: " + hpAfterIncrease);

        assert hpAfterIncrease == hpBeforeIncrease + 200 : "加血测试失败：生命值计算错误";
        System.out.println("  ✓ 加血后生命值正确");

        // 测试加血不超过最大值
        hero.increaseHp(10000);
        int hpAfterMax = hero.getHp();
        System.out.println("  大量加血后生命值: " + hpAfterMax);

        // 这里假设最大生命值是1000（根据HeroAircraft的初始化）
        assert hpAfterMax <= 1000 : "加血测试失败：生命值不应超过最大值";
        System.out.println("  ✓ 加血不超过最大值");
        System.out.println();
    }
}
