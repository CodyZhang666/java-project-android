package edu.hitsz.basic;

import edu.hitsz.aircraft.AbstractAircraft;
import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.application.ImageManager;
import edu.hitsz.application.GameField;

import android.graphics.Bitmap;

/**
 * 可飞行对象的基类
 * @author hitsz
 */
public abstract class AbstractFlyingObject {

    //locationX,locationY为图片中心位置坐标
    protected int locationX;
    protected int locationY;

    // x,y轴移动速度
    protected int speedX;
    protected int speedY;

    //图片, null 表示未设置
    protected Bitmap image = null;

    //x 轴长度，根据图片尺寸获得, -1 表示未设置
    protected int width = -1;

    //y 轴长度，根据图片尺寸获得, -1 表示未设置
    protected int height = -1;

    //有效（生存）标记，标记为 false的对象会在下次刷新时清除
    protected boolean isValid = true;

    public AbstractFlyingObject() {
    }

    public AbstractFlyingObject(int locationX, int locationY, int speedX, int speedY) {
        this.locationX = locationX;
        this.locationY = locationY;
        this.speedX = speedX;
        this.speedY = speedY;
    }

    /**
     * 可飞行对象根据速度移动
     * 若飞行对象触碰到横向边界，横向速度反向
     */
    public void forward() {
        locationX += speedX;
        locationY += speedY;
        if (locationX <= 0 || locationX >= GameField.WIDTH) {
            // 横向超出边界后反向
            speedX = -speedX;
        }
    }

    public boolean crash(AbstractFlyingObject other) {
        return Math.abs(locationX - other.locationX) < hitHalfWidth() + other.hitHalfWidth()
                && Math.abs(locationY - other.locationY) < hitHalfHeight() + other.hitHalfHeight();
    }

    protected final boolean sweptCrash(AbstractFlyingObject other, int fromX, int fromY, int toX, int toY) {
        int samples = Math.max(1, (int) Math.ceil(Math.hypot(toX - fromX, toY - fromY) / 5));
        float halfWidth = hitHalfWidth() + other.hitHalfWidth();
        float halfHeight = hitHalfHeight() + other.hitHalfHeight();
        for (int i = 0; i <= samples; i++) {
            float part = (float) i / samples;
            if (Math.abs(fromX + (toX - fromX) * part - other.locationX) < halfWidth
                    && Math.abs(fromY + (toY - fromY) * part - other.locationY) < halfHeight) return true;
        }
        return false;
    }

    private float hitHalfWidth() {
        if (this instanceof HeroAircraft) return getWidth() * .20f;
        return getWidth() * (this instanceof AbstractAircraft ? .37f : .40f);
    }

    private float hitHalfHeight() {
        return getHeight() * (this instanceof AbstractAircraft ? .30f : .40f);
    }

    public int getLocationX() {
        return locationX;
    }

    public int getLocationY() {
        return locationY;
    }

    public void setLocation(double locationX, double locationY){
        this.locationX = (int) locationX;
        this.locationY = (int) locationY;
    }

    public int getSpeedY() {
        return speedY;
    }

    public Bitmap getImage() {
        if (image == null){
            image = ImageManager.get(this);
        }
        return image;
    }

    public int getWidth() {
        if (width == -1){
            // 若未设置，则查询图片宽度并设置
            width = ImageManager.get(this).getWidth();
        }
        return width;
    }

    public int getHeight() {
        if (height == -1){
            // 若未设置，则查询图片高度并设置
            height = ImageManager.get(this).getHeight();
        }
        return height;
    }


    /**
     * 标记消失
     * isValid = false.
     * notValid() => true.
     */
    public void vanish() {
        isValid = false;
    }

    public boolean notValid() {
        return !this.isValid;
    }

}
