package edu.hitsz.application;

import edu.hitsz.aircraft.*;
import edu.hitsz.audio.AudioManager;
import edu.hitsz.bullet.BaseBullet;
import edu.hitsz.basic.AbstractFlyingObject;
import edu.hitsz.supply.*;
import edu.hitsz.dao.*;
import edu.hitsz.observer.Observer;
import edu.hitsz.observer.Subject;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.concurrent.*;

/**
 * 游戏抽象基类（模板模式）
 * 定义游戏流程模板，子类实现具体差异
 */
public abstract class BaseGame extends JPanel implements Observer {

    protected int backGroundTop = 0;

    //调度器, 用于定时任务调度
    protected final Timer timer;
    //时间间隔(ms)，控制刷新频率
    protected final int timeInterval = 40;

    protected final HeroAircraft heroAircraft;
    protected final List<AbstractAircraft> enemyAircrafts;
    protected final List<BaseBullet> heroBullets;
    protected final List<BaseBullet> enemyBullets;
    protected final List<BaseSupply> supplies;

    //敌机生成周期
    protected double enemySpawnCycle = 20;
    protected int enemySpawnCounter = 0;

    //英雄机和敌机射击周期
    protected double shootCycle = 20;
    protected int shootCounter = 0;

    //当前玩家分数
    protected int score = 0;

    //游戏结束标志
    protected boolean gameOverFlag = false;

    //Boss是否已生成
    protected boolean hasBossSpawned = false;

    //DAO对象，用于排行榜数据持久化
    protected ScoreDAO scoreDAO;

    //游戏难度
    protected String difficulty;

    //难度递进相关
    protected int gameTime = 0; // 游戏时间（帧数）
    protected int difficultyLevel = 1; // 当前难度等级

    //音效管理器
    protected AudioManager audioManager;

    public BaseGame(String difficulty) {
        this.difficulty = difficulty;
        heroAircraft = HeroAircraft.getInstance();

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        supplies = new LinkedList<>();

        //初始化DAO，每个难度对应单独的文件
        this.scoreDAO = new ScoreDAOImpl(difficulty);

        //从子类获取初始参数，确保模板方法模式中不同难度的差异化参数生效
        this.enemySpawnCycle = getEnemySpawnCycle();
        this.shootCycle = getShootCycle();

        //启动英雄机鼠标监听
        new HeroController(this, heroAircraft);

        this.timer = new Timer("game-action-timer", true);

        //初始化音效管理器并加载音频文件
        audioManager = AudioManager.getInstance();
        audioManager.loadAudio("bgm", "/videos/bgm.wav");
        audioManager.loadAudio("bgm_boss", "/videos/bgm_boss.wav");
        audioManager.loadAudio("bomb_explosion", "/videos/bomb_explosion.wav");
        audioManager.loadAudio("bullet_hit", "/videos/bullet_hit.wav");
        audioManager.loadAudio("game_over", "/videos/game_over.wav");
        audioManager.loadAudio("get_supply", "/videos/get_supply.wav");
    }

    /**
     * 模板方法：定义游戏流程
     */
    public void action() {
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                // 难度递进
                difficultyProgression();

                // 生成敌机（由子类实现具体逻辑）
                createEnemy();

                // 生成Boss（由子类实现具体逻辑）
                createBoss();

                // 飞机发射子弹
                shootAction();
                // 子弹移动
                bulletsMoveAction();
                // 飞机移动
                aircraftsMoveAction();
                // 撞击检测
                crashCheckAction();
                // 后处理
                postProcessAction();
                // 重绘界面
                repaint();
                // 游戏结束检查
                checkResultAction();
            }
        };
        timer.schedule(task, 0, timeInterval);

        //播放背景音乐
        audioManager.playBGM("bgm");
    }

    /**
     * 难度递进（由子类实现）
     * 根据需求文档：
     * - 简单难度：难度不随游戏时间变化，保持初始设定
     * - 普通难度：敌机产生周期、敌机速度和敌机血量
     * - 困难难度：敌机产生周期、敌机速度、敌机血量、英雄机射击周期、敌机射击周期
     */
    protected abstract void difficultyProgression();

    /**
     * 生成敌机（由子类实现）
     */
    protected abstract void createEnemy();

    /**
     * 生成Boss（由子类实现）
     */
    protected abstract void createBoss();

    /**
     * 获取敌机最大数量（由子类实现）
     */
    protected abstract int getEnemyMaxNumber();

    /**
     * 获取敌机生成周期（由子类实现）
     */
    protected abstract double getEnemySpawnCycle();

    /**
     * 获取射击周期（由子类实现）
     */
    protected abstract double getShootCycle();

    /**
     * 获取Boss血量（由子类实现）
     */
    protected abstract int getBossHp();

    /**
     * 是否可以生成Boss（由子类实现）
     */
    protected abstract boolean canSpawnBoss();

    /**
     * 获取Boss生成阈值（由子类实现）
     */
    protected abstract int getBossSpawnThreshold();

    // 其他公共方法...
    protected void shootAction() {
        shootCounter++;
        if (shootCounter >= shootCycle) {
            shootCounter = 0;
            heroBullets.addAll(heroAircraft.shoot());
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemyBullets.addAll(enemy.shoot());
            }
        }
    }

    protected void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    protected void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
        for (BaseSupply supply : supplies) {
            supply.forward();
        }
    }

    protected void crashCheckAction() {
        // 敌机子弹攻击英雄机
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
                audioManager.playSound("bullet_hit");
            }
        }

        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemyAircraft.notValid()) {
                        score += 10;
                        generateSupply(enemyAircraft);
                    }
                }
                if (enemyAircraft.crash(heroAircraft) || heroAircraft.crash(enemyAircraft)) {
                    enemyAircraft.vanish();
                    heroAircraft.decreaseHp(Integer.MAX_VALUE);
                }
            }
        }

        // 我方获得道具，道具生效
        for (BaseSupply supply : supplies) {
            if (supply.notValid()) {
                continue;
            }
            if (heroAircraft.crash(supply)) {
                if (supply instanceof Subject) {
                    Subject subject = (Subject) supply;
                    for (AbstractAircraft enemy : enemyAircrafts) {
                        subject.attach(enemy);
                    }
                    subject.attach(this);
                }
                supply.activate(heroAircraft);
                supply.vanish();
                audioManager.playSound("get_supply");
            }
        }
    }

    protected void generateSupply(AbstractAircraft enemyAircraft) {
        // 根据敌机类型生成道具
        if (enemyAircraft instanceof EliteEnemy) {
            if (Math.random() < 0.5) {
                generateSupplyAt(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "elite");
            }
        } else if (enemyAircraft instanceof ElitePlusEnemy) {
            if (Math.random() < 0.6) {
                generateSupplyAt(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "elitePlus");
            }
        } else if (enemyAircraft instanceof AceEnemy) {
            if (Math.random() < 0.7) {
                generateSupplyAt(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "ace");
            }
        } else if (enemyAircraft instanceof BossEnemy) {
            for (int i = 0; i < 3; i++) {
                generateSupplyAt(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "boss");
            }
            audioManager.stopBossBGM();
            audioManager.playBGM("bgm");
        }
    }

    protected void generateSupplyAt(int x, int y, String enemyType) {
        double random = Math.random();
        String supplyType;

        switch (enemyType) {
            case "elite":
            case "elitePlus":
                if (random < 0.25) supplyType = "blood";
                else if (random < 0.5) supplyType = "fire";
                else if (random < 0.75) supplyType = "firePlus";
                else supplyType = "bomb";
                break;
            case "ace":
            case "boss":
                if (random < 0.2) supplyType = "blood";
                else if (random < 0.4) supplyType = "fire";
                else if (random < 0.6) supplyType = "firePlus";
                else if (random < 0.8) supplyType = "bomb";
                else supplyType = "freeze";
                break;
            default:
                if (random < 0.33) supplyType = "blood";
                else if (random < 0.66) supplyType = "fire";
                else supplyType = "firePlus";
                break;
        }
        BaseSupply supply = SupplyFactory.createSupply(supplyType, x, y);
        if (supply != null) {
            supplies.add(supply);
        }
    }

    protected void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        supplies.removeIf(AbstractFlyingObject::notValid);
    }

    @Override
    public void update(String effect) {
        if ("bomb".equals(effect)) {
            for (BaseBullet bullet : enemyBullets) {
                bullet.vanish();
            }
            audioManager.playSound("bomb_explosion");
        } else if ("freeze".equals(effect)) {
            System.out.println("Game: 冰冻效果已触发，所有敌机速度减半");
        }
    }

    protected void checkResultAction() {
        if (heroAircraft.getHp() <= 0) {
            timer.cancel();
            gameOverFlag = true;
            System.out.println("Game Over!");
            audioManager.stopAll();
            audioManager.playSound("game_over");
            
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    Window window = SwingUtilities.getWindowAncestor(BaseGame.this);
                    if (window instanceof JFrame) {
                        LeaderboardDialog dialog = new LeaderboardDialog((JFrame) window, difficulty, score);
                        dialog.setVisible(true);
                    }
                }
            });
        }
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);

        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop - Main.WINDOW_HEIGHT, null);
        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop, null);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        paintImageWithPositionRevised(g, enemyBullets);
        paintImageWithPositionRevised(g, heroBullets);
        paintImageWithPositionRevised(g, enemyAircrafts);
        paintImageWithPositionRevised(g, supplies);

        g.drawImage(ImageManager.HERO_IMAGE, heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2, null);

        paintScoreAndLife(g);
    }

    private void paintImageWithPositionRevised(Graphics g, List<? extends AbstractFlyingObject> objects) {
        if (objects.isEmpty()) {
            return;
        }

        for (AbstractFlyingObject object : objects) {
            BufferedImage image = object.getImage();
            assert image != null : objects.getClass().getName() + " has no image! ";
            g.drawImage(image, object.getLocationX() - image.getWidth() / 2,
                    object.getLocationY() - image.getHeight() / 2, null);
        }
    }

    private void paintScoreAndLife(Graphics g) {
        int x = 10;
        int y = 25;
        g.setColor(Color.RED);
        g.setFont(new Font("SansSerif", Font.BOLD, 22));
        g.drawString("SCORE: " + this.score, x, y);
        y = y + 20;
        g.drawString("LIFE: " + this.heroAircraft.getHp(), x, y);
    }
}
