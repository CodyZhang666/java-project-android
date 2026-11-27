package edu.hitsz.supply;

public class BaseSupplyFactory {
    public static BaseSupply createSupply(String type, int x, int y, int speedX, int speedY) {
        switch (type) {
            case "Blood":
                return new BloodSupply(x, y, speedX, speedY);
            case "Fire":
                return new FireSupply(x, y, speedX, speedY);
            case "FirePlus":
                return new FirePlusSupply(x, y, speedX, speedY);
            case "Bomb":
                return new BombSupply(x, y, speedX, speedY);
            case "Freeze":
                return new FreezeSupply(x, y, speedX, speedY);
            default:
                throw new IllegalArgumentException("Unknown supply type: " + type);
        }
    }
}
