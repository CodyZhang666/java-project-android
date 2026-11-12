package edu.hitsz.supply;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.observer.Observer;
import edu.hitsz.observer.Subject;

import java.util.ArrayList;
import java.util.List;

/**
 * 冰冻道具
 * 使用观察者模式实现
 * @author hitsz
 */
public class FreezeSupply extends BaseSupply implements Subject {

    private List<Observer> observers;

    public FreezeSupply(int locationX, int locationY, int speedX, int speedY) {
        super(locationX, locationY, speedX, speedY);
        this.observers = new ArrayList<>();
    }

    @Override
    public void activate(HeroAircraft heroAircraft) {
        System.out.println("FreezeSupply active! 冰冻效果减慢所有敌机速度");
        // 通知所有观察者执行冰冻效果
        notifyObservers("freeze");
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
