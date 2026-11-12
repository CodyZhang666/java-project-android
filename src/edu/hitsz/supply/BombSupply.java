package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.observer.Observer;
import edu.hitsz.observer.Subject;

import java.util.ArrayList;
import java.util.List;

/**
 * 炸弹道具
 * 使用观察者模式实现
 * @author hitsz
 */
public class BombSupply extends BaseSupply implements Subject {

    private List<Observer> observers;

    public BombSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
        this.observers = new ArrayList<>();
    }

    @Override
    public void activate(HeroAircraft heroAircraft) {
        System.out.println("BombSupply active! 炸弹清除所有敌机和子弹");
        // 通知所有观察者执行炸弹效果
        notifyObservers("bomb");
    }

    @Override
    public void attach(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String effect) {
        for (Observer observer : observers) {
            observer.update(effect);
        }
    }
}
