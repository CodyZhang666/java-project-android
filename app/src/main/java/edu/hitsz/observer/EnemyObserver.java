package edu.hitsz.observer;

public interface EnemyObserver {
    void onBomb();      // 炸弹道具触发时的反应
    void onFreeze();    // 冰冻道具触发时的反应
}
