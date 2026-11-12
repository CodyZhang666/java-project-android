package edu.hitsz.observer;

/**
 * 观察者接口（Observer）
 * 敌机和游戏实现此接口，响应炸弹和冰冻道具效果
 */
public interface Observer {

    /**
     * 响应道具效果
     * @param effect 效果类型："bomb" 或 "freeze"
     */
    void update(String effect);
}
