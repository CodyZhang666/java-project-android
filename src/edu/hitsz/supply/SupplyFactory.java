package edu.hitsz.supply;

/**
 * 道具工厂类，使用简单工厂模式创建不同类型的道具
 * @author hitsz
 */
public class SupplyFactory {

    public static BaseSupply createSupply(String type, int x, int y) {
        switch (type) {
            case "fire":
                return new FireSupply(x, y, 0, 5);
            case "firePlus":
                return new FirePlusSupply(x, y, 0, 5);
            case "bomb":
                return new BombSupply(x, y, 0, 5);
            case "blood":
                return new BloodSupply(x, y, 0, 5);
            case "freeze":
                return new FreezeSupply(x, y, 0, 5);
            default:
                return null;
        }
    }

}
