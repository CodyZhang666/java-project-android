package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import edu.hitsz.basic.AbstractFlyingObject;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;
import android.view.SurfaceView;
import static edu.hitsz.application.GameField.HEIGHT;
import static edu.hitsz.application.GameField.WIDTH;

public final class BaseGame extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private final Bitmap background;
    private final GameRules game;
    private final IntConsumer onGameOver;
    private final BiConsumer<Integer, Integer> onHudChanged;
    private int reportedScore;
    private int reportedHealth;
    private boolean resultReported;
    private boolean active;
    private volatile TouchTarget touchTarget;
    private int backgroundOffset;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect backgroundRect = new Rect(0, 0, WIDTH, HEIGHT);
    private volatile Viewport viewport;
    private volatile boolean running;
    private Thread worker;

    public BaseGame(Context context, GameRules game, IntConsumer onGameOver,
                    BiConsumer<Integer, Integer> onHudChanged) {
        super(context);
        this.game = game;
        this.onGameOver = onGameOver;
        background = ImageManager.background(getResources(), game.backgroundResource);
        this.onHudChanged = onHudChanged;
        reportedScore = game.score;
        reportedHealth = game.heroAircraft.getHp();
        getHolder().addCallback(this);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        Rect frame = holder.getSurfaceFrame();
        updateViewport(frame.width(), frame.height());
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        updateViewport(width, height);
    }

    private void updateViewport(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport = new Viewport(width, height);
        startIfReady();
    }

    void setActive(boolean active) {
        this.active = active;
        if (active) startIfReady();
        else stopWorker();
    }

    private void startIfReady() {
        if (!active || viewport == null || worker != null) return;
        running = true;
        worker = new Thread(this, "aircraft-render");
        worker.start();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        stopWorker();
        viewport = null;
    }

    private void stopWorker() {
        running = false;
        if (worker == null) return;
        worker.interrupt();
        boolean interrupted = false;
        while (worker.isAlive()) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                interrupted = true;
            }
        }
        worker = null;
        if (interrupted) Thread.currentThread().interrupt();
    }

    @Override
    public void run() {
        while (running) {
            long start = SystemClock.uptimeMillis();
            TouchTarget target = touchTarget;
            if (target != null && !game.isOver()) game.moveHero(target.x, target.y);
            game.tick();
            int health = game.heroAircraft.getHp();
            if (reportedScore != game.score || reportedHealth != health) {
                reportedScore = game.score;
                reportedHealth = health;
                onHudChanged.accept(reportedScore, reportedHealth);
            }
            if (!game.isOver()) backgroundOffset = (backgroundOffset + 1) % HEIGHT;
            Canvas canvas = getHolder().lockCanvas();
            if (canvas != null) {
                try {
                    drawFrame(canvas);
                } finally {
                    getHolder().unlockCanvasAndPost(canvas);
                }
            }
            if (game.isOver()) {
                if (!resultReported) {
                    resultReported = true;
                    onGameOver.accept(game.score);
                }
                return;
            }
            try {
                Thread.sleep(Math.max(1, GameRules.TICK_MS - (SystemClock.uptimeMillis() - start)));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void drawFrame(Canvas canvas) {
        Viewport frame = viewport;
        canvas.drawColor(Color.BLACK);
        canvas.save();
        canvas.translate(frame.left, frame.top);
        canvas.scale(frame.scale, frame.scale);
        canvas.clipRect(0, 0, WIDTH, HEIGHT);
        backgroundRect.set(0, backgroundOffset - HEIGHT, WIDTH, backgroundOffset);
        canvas.drawBitmap(background, null, backgroundRect, bitmapPaint);
        backgroundRect.offset(0, HEIGHT);
        canvas.drawBitmap(background, null, backgroundRect, bitmapPaint);
        drawObjects(canvas, game.enemyBullets);
        drawObjects(canvas, game.heroBullets);
        drawObjects(canvas, game.enemyAircrafts);
        drawObjects(canvas, game.supplies);
        drawObject(canvas, game.heroAircraft);
        canvas.restore();
    }

    private void drawObjects(Canvas canvas, List<? extends AbstractFlyingObject> objects) {
        for (AbstractFlyingObject object : objects) drawObject(canvas, object);
    }

    private void drawObject(Canvas canvas, AbstractFlyingObject object) {
        Bitmap bitmap = object.getImage();
        canvas.drawBitmap(bitmap, object.getLocationX() - bitmap.getWidth() / 2f,
                object.getLocationY() - bitmap.getHeight() / 2f, bitmapPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        Viewport frame = viewport;
        if (frame == null) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                touchTarget = new TouchTarget((event.getX() - frame.left) / frame.scale,
                        (event.getY() - frame.top) / frame.scale);
                break;
            case MotionEvent.ACTION_UP:
                performClick();
                break;
            default:
                break;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }

    private static final class TouchTarget {
        final float x;
        final float y;

        TouchTarget(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    private static final class Viewport {
        final float scale;
        final float left;
        final float top;

        Viewport(int width, int height) {
            scale = Math.min((float) width / WIDTH, (float) height / HEIGHT);
            left = (width - WIDTH * scale) / 2;
            top = (height - HEIGHT * scale) / 2;
        }
    }
}
