package edu.hitsz.observer;

/**
 * 被观察者接口（Subject）
 * 炸弹和冰冻道具实现此接口
 */
public interface Subject {

    /**
     * 添加观察者
     * @param observer 观察者对象
     */
    void attach(Observer observer);

    /**
     * 移除观察者
     * @param observer 观察者对象
     */
    void detach(Observer observer);

    /**
     * 通知所有观察者
     * @param effect 效果类型："bomb" 或 "freeze"
     */
    void notifyObservers(String effect);
}
