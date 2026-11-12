package edu.hitsz.application;

import edu.hitsz.aircraft.*;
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
 * 游戏主面板，游戏启动
 * 实现Observer接口，响应炸弹和冰冻道具效果
 * @author hitsz
 */
public class Game extends JPanel implements Observer {

    private int backGroundTop = 0;

    //调度器, 用于定时任务调度
    private final Timer timer;
    //时间间隔(ms)，控制刷新频率
    private final int timeInterval = 40;

    private final HeroAircraft heroAircraft;
    private final List<AbstractAircraft> enemyAircrafts;
    private final List<BaseBullet> heroBullets;
    private final List<BaseBullet> enemyBullets;
    private final List<BaseSupply> supplies;

    //屏幕中出现的敌机最大数量
    private final int enemyMaxNumber = 5;

    //敌机生成周期
    protected double enemySpawnCycle  =  20;
    private int enemySpawnCounter = 0;

    //英雄机和敌机射击周期
    protected double shootCycle = 20;
    private int shootCounter = 0;

    //当前玩家分数
    private int score = 0;

    //游戏结束标志
    private boolean gameOverFlag = false;

    //Boss是否已生成
    private boolean hasBossSpawned = false;

    //DAO对象，用于排行榜数据持久化
    private ScoreDAO scoreDAO;

    //游戏难度
    private String difficulty = "medium";

    public Game(String difficulty) {
        this.difficulty = difficulty;
        heroAircraft = HeroAircraft.getInstance();

        enemyAircrafts = new LinkedList<>();
        heroBullets = new LinkedList<>();
        enemyBullets = new LinkedList<>();
        supplies = new LinkedList<>();

        //初始化DAO，每个难度对应单独的文件
        this.scoreDAO = new ScoreDAOImpl(difficulty);

        //启动英雄机鼠标监听
        new HeroController(this, heroAircraft);

        this.timer = new Timer("game-action-timer", true);

    }

    /**
     * 游戏启动入口，执行游戏逻辑
     */
    public void action() {

        // 定时任务：绘制、对象产生、碰撞判定、及结束判定
        TimerTask task = new TimerTask() {
            @Override
            public void run() {

                enemySpawnCounter++;
                if (enemySpawnCounter >=enemySpawnCycle) {
                    enemySpawnCounter = 0;
                    // 产生敌机：4种敌机（Boss除外）按周期随机出现
                    if (enemyAircrafts.size() < enemyMaxNumber) {
                        double random = Math.random();
                        if (random < 0.4) {
                            // 普通敌机
                            enemyAircrafts.add(new MobEnemy(
                                    (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.MOB_ENEMY_IMAGE.getWidth())),
                                    (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                                    0,
                                    10,
                                    30
                            ));
                        } else if (random < 0.7) {
                            // 精英敌机
                            enemyAircrafts.add(new EliteEnemy(
                                    (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_ENEMY_IMAGE.getWidth())),
                                    (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                                    0,
                                    8,
                                    60
                            ));
                        } else if (random < 0.9) {
                            // 精锐敌机
                            enemyAircrafts.add(new ElitePlusEnemy(
                                    (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ELITE_PLUS_ENEMY_IMAGE.getWidth())),
                                    (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                                    2,
                                    6,
                                    90
                            ));
                        } else {
                            // 王牌敌机
                            enemyAircrafts.add(new AceEnemy(
                                    (int) (Math.random() * (Main.WINDOW_WIDTH - ImageManager.ACE_ENEMY_IMAGE.getWidth())),
                                    (int) (Math.random() * Main.WINDOW_HEIGHT * 0.05),
                                    3,
                                    5,
                                    120
                            ));
                        }
                    }
                }
                
                // 当分数达到1000时，生成Boss敌机
                if (score >= 1000 && !hasBossSpawned) {
                    hasBossSpawned = true;
                    enemyAircrafts.add(new BossEnemy(
                            Main.WINDOW_WIDTH / 2,
                            50,
                            5,
                            0,
                            500
                    ));
                }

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
        // 以固定延迟时间进行执行：本次任务执行完成后，延迟 timeInterval 再执行下一次
        timer.schedule(task,0,timeInterval);

    }

    //***********************
    //      Action 各部分
    //***********************

    private void shootAction() {
        shootCounter++;
        if (shootCounter >= shootCycle) {
            shootCounter = 0;
            //英雄机射击
            heroBullets.addAll(heroAircraft.shoot());
            // 敌机射击
            for (AbstractAircraft enemy : enemyAircrafts) {
                enemyBullets.addAll(enemy.shoot());
            }
        }
    }

    private void bulletsMoveAction() {
        for (BaseBullet bullet : heroBullets) {
            bullet.forward();
        }
        for (BaseBullet bullet : enemyBullets) {
            bullet.forward();
        }
    }

    private void aircraftsMoveAction() {
        for (AbstractAircraft enemyAircraft : enemyAircrafts) {
            enemyAircraft.forward();
        }
        // 道具移动
        for (BaseSupply supply : supplies) {
            supply.forward();
        }
    }


    /**
     * 碰撞检测：
     * 1. 敌机攻击英雄
     * 2. 英雄攻击/撞击敌机
     * 3. 英雄获得补给
     */
    private void crashCheckAction() {
        // 敌机子弹攻击英雄机
        for (BaseBullet bullet : enemyBullets) {
            if (bullet.notValid()) {
                continue;
            }
            if (heroAircraft.crash(bullet)) {
                heroAircraft.decreaseHp(bullet.getPower());
                bullet.vanish();
            }
        }

        // 英雄子弹攻击敌机
        for (BaseBullet bullet : heroBullets) {
            if (bullet.notValid()) {
                continue;
            }
            for (AbstractAircraft enemyAircraft : enemyAircrafts) {
                if (enemyAircraft.notValid()) {
                    // 已被其他子弹击毁的敌机，不再检测
                    // 避免多个子弹重复击毁同一敌机的判定
                    continue;
                }
                if (enemyAircraft.crash(bullet)) {
                    // 敌机撞击到英雄机子弹
                    // 敌机损失一定生命值
                    enemyAircraft.decreaseHp(bullet.getPower());
                    bullet.vanish();
                    if (enemyAircraft.notValid()) {
                        // 获得分数，产生道具补给
                        score += 10;
                        // 精英敌机及以上有概率掉落道具
                        if (enemyAircraft instanceof EliteEnemy) {
                            // 精英敌机：50%概率掉落道具
                            if (Math.random() < 0.5) {
                                generateSupply(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "elite");
                            }
                        } else if (enemyAircraft instanceof ElitePlusEnemy) {
                            // 精锐敌机：60%概率掉落道具（不含冰冻）
                            if (Math.random() < 0.6) {
                                generateSupply(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "elitePlus");
                            }
                        } else if (enemyAircraft instanceof AceEnemy) {
                            // 王牌敌机：70%概率掉落道具（含所有类型）
                            if (Math.random() < 0.7) {
                                generateSupply(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "ace");
                            }
                        } else if (enemyAircraft instanceof BossEnemy) {
                            // Boss敌机：掉落3个道具
                            for (int i = 0; i < 3; i++) {
                                generateSupply(enemyAircraft.getLocationX(), enemyAircraft.getLocationY(), "boss");
                            }
                        }
                    }
                }
                // 英雄机 与 敌机 相撞，均损毁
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
                // 如果是炸弹或冰冻道具，注册观察者为所有敌机
                if (supply instanceof Subject) {
                    Subject subject = (Subject) supply;
                    for (AbstractAircraft enemy : enemyAircrafts) {
                        subject.attach(enemy);
                    }
                    subject.attach(this);
                }
                supply.activate(heroAircraft);
                supply.vanish();
            }
        }

    }

    /**
     * 生成道具
     */
    private void generateSupply(int x, int y, String enemyType) {
        double random = Math.random();
        BaseSupply supply;
        
        switch (enemyType) {
            case "elite":
                // 精英敌机：掉落加血、火力、超级火力、炸弹道具
                if (random < 0.25) {
                    supply = new BloodSupply(x, y, 0, 5);
                } else if (random < 0.5) {
                    supply = new FireSupply(x, y, 0, 5);
                } else if (random < 0.75) {
                    supply = new FirePlusSupply(x, y, 0, 5);
                } else {
                    supply = new BombSupply(x, y, 0, 5);
                }
                break;
            case "elitePlus":
                // 精锐敌机：掉落加血、火力、超级火力、炸弹道具（不含冰冻）
                if (random < 0.25) {
                    supply = new BloodSupply(x, y, 0, 5);
                } else if (random < 0.5) {
                    supply = new FireSupply(x, y, 0, 5);
                } else if (random < 0.75) {
                    supply = new FirePlusSupply(x, y, 0, 5);
                } else {
                    supply = new BombSupply(x, y, 0, 5);
                }
                break;
            case "ace":
                // 王牌敌机：掉落所有5种道具
                if (random < 0.2) {
                    supply = new BloodSupply(x, y, 0, 5);
                } else if (random < 0.4) {
                    supply = new FireSupply(x, y, 0, 5);
                } else if (random < 0.6) {
                    supply = new FirePlusSupply(x, y, 0, 5);
                } else if (random < 0.8) {
                    supply = new BombSupply(x, y, 0, 5);
                } else {
                    supply = new FreezeSupply(x, y, 0, 5);
                }
                break;
            case "boss":
                // Boss敌机：掉落所有5种道具
                if (random < 0.2) {
                    supply = new BloodSupply(x, y, 0, 5);
                } else if (random < 0.4) {
                    supply = new FireSupply(x, y, 0, 5);
                } else if (random < 0.6) {
                    supply = new FirePlusSupply(x, y, 0, 5);
                } else if (random < 0.8) {
                    supply = new BombSupply(x, y, 0, 5);
                } else {
                    supply = new FreezeSupply(x, y, 0, 5);
                }
                break;
            default:
                // 默认掉落加血、火力、超级火力道具
                if (random < 0.33) {
                    supply = new BloodSupply(x, y, 0, 5);
                } else if (random < 0.66) {
                    supply = new FireSupply(x, y, 0, 5);
                } else {
                    supply = new FirePlusSupply(x, y, 0, 5);
                }
                break;
        }
        supplies.add(supply);
    }

    /**
     * 后处理：
     * 1. 删除无效的子弹
     * 2. 删除无效的敌机
     * 3. 删除无效的道具
     */
    private void postProcessAction() {
        enemyBullets.removeIf(AbstractFlyingObject::notValid);
        heroBullets.removeIf(AbstractFlyingObject::notValid);
        enemyAircrafts.removeIf(AbstractFlyingObject::notValid);
        supplies.removeIf(AbstractFlyingObject::notValid);
    }

    /**
     * 响应道具效果（Observer接口实现）
     * @param effect 效果类型："bomb" 或 "freeze"
     */
    @Override
    public void update(String effect) {
        if ("bomb".equals(effect)) {
            // 炸弹效果：清除所有敌机子弹
            for (BaseBullet bullet : enemyBullets) {
                bullet.vanish();
            }
        } else if ("freeze".equals(effect)) {
            // 冰冻效果：Game层面可以添加一些视觉效果或音效
            System.out.println("Game: 冰冻效果已触发，所有敌机速度减半");
        }
    }

    /**
     * 检查游戏是否结束，若结束：记录分数并展示排行榜
     */
    private void checkResultAction(){
        // 游戏结束检查英雄机是否存活
        if (heroAircraft.getHp() <= 0) {
            timer.cancel(); // 取消定时器并终止所有调度任务
            gameOverFlag = true;
            System.out.println("Game Over!");
            
            // 弹出排行榜对话框
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    // 获取顶层窗口
                    Window window = SwingUtilities.getWindowAncestor(Game.this);
                    if (window instanceof JFrame) {
                        LeaderboardDialog dialog = new LeaderboardDialog((JFrame) window, difficulty, score);
                        dialog.setVisible(true);
                    }
                }
            });
        }
    };

    /**
     * 记录当前游戏分数到文件
     */
    private void recordScore() {
        String playerName = "Player"; // 使用默认玩家名
        String time = new SimpleDateFormat("MM-dd HH:mm").format(new Date());
        ScoreRecord record = new ScoreRecord(playerName, score, time);
        scoreDAO.addRecord(record);
        System.out.println("分数已记录: " + score);
    }

    /**
     * 在控制台展示排行榜
     */
    private void showLeaderboard() {
        System.out.println("\n*******************************");
        System.out.println("        得分排行榜");
        System.out.println("*******************************");
        
        List<ScoreRecord> records = scoreDAO.getTopRecords(20);
        if (records.isEmpty()) {
            System.out.println("暂无记录");
        } else {
            for (int i = 0; i < records.size(); i++) {
                ScoreRecord record = records.get(i);
                // 格式：第X名: 玩家名,分数,时间
                System.out.printf("第%d名: %s,%d,%s\n", 
                    i + 1, 
                    record.getPlayerName(), 
                    record.getScore(), 
                    record.getTime());
            }
        }
        System.out.println("*******************************\n");
    }

    //***********************
    //      Paint 各部分
    //***********************
    /**
     * 重写 paint方法
     * 通过重复调用paint方法，实现游戏动画
     */
    @Override
    public void paint(Graphics g) {
        super.paint(g);

        // 绘制背景,图片滚动
        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop - Main.WINDOW_HEIGHT, null);
        g.drawImage(ImageManager.BACKGROUND_IMAGE, 0, this.backGroundTop, null);
        this.backGroundTop += 1;
        if (this.backGroundTop == Main.WINDOW_HEIGHT) {
            this.backGroundTop = 0;
        }

        // 先绘制子弹，后绘制飞机
        // 这样子弹显示在飞机的下层
        paintImageWithPositionRevised(g, enemyBullets);
        paintImageWithPositionRevised(g, heroBullets);
        paintImageWithPositionRevised(g, enemyAircrafts);

        // 绘制道具
        paintImageWithPositionRevised(g, supplies);

        g.drawImage(ImageManager.HERO_IMAGE, heroAircraft.getLocationX() - ImageManager.HERO_IMAGE.getWidth() / 2,
                heroAircraft.getLocationY() - ImageManager.HERO_IMAGE.getHeight() / 2, null);

        //绘制得分和生命值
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
