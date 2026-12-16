package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import edu.hitsz.basic.AbstractFlyingObject;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntConsumer;
import java.util.function.Consumer;
import android.view.SurfaceView;
import static edu.hitsz.application.GameField.HEIGHT;
import static edu.hitsz.application.GameField.WIDTH;

public final class BaseGame extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private final Bitmap background;
    private final GameRules game;
    private final IntConsumer onGameOver;
    private final Consumer<Hud> onHudChanged;
    private Hud lastHud;
    private final AtomicBoolean bombRequested = new AtomicBoolean();
    private int activePointer = -1;
    private float lastX;
    private float lastY;

    record Hud(int score, int health, int wave, int bombs, int weaponSeconds, String weapon,
               int bossHealth, boolean bossWarning, String notice) {}
    private boolean resultReported;
    private boolean active;
    private volatile TouchTarget touchTarget;
    private int backgroundOffset;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint effects = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF backdrop = new RectF();
    private final Rect backgroundRect = new Rect(0, 0, WIDTH, HEIGHT);
    private volatile Viewport viewport;
    private volatile boolean running;
    private Thread worker;

    public BaseGame(Context context, GameRules game, IntConsumer onGameOver,
                    Consumer<Hud> onHudChanged) {
        super(context);
        this.game = game;
        this.onGameOver = onGameOver;
        background = ImageManager.background(getResources(), game.profile.background);
        this.onHudChanged = onHudChanged;
        touchTarget = new TouchTarget(game.heroAircraft.getLocationX(), game.heroAircraft.getLocationY());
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
            if (!game.isOver()) game.moveHero(target.x, target.y);
            if (bombRequested.getAndSet(false)) game.useBomb();
            game.tick();
            Hud hud = new Hud(game.score, game.heroAircraft.getHp(), game.wave, game.bombs,
                    (game.heroAircraft.weaponTimeRemaining() + 999) / 1000, game.heroAircraft.weaponLabel(),
                    game.bossEnemy == null ? 0 : game.bossEnemy.getHp(), game.bossWarning > 0,
                    game.noticeRemaining == 0 ? "" : game.notice);
            if (!hud.equals(lastHud)) {
                lastHud = hud;
                onHudChanged.accept(hud);
            }
            if (!game.isOver()) backgroundOffset = (backgroundOffset + game.profile.scrollPerTick) % (2 * HEIGHT);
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
        if (frame == null) return;
        float cover = Math.max((float) canvas.getWidth() / background.getWidth(),
                (float) canvas.getHeight() / background.getHeight());
        float bgWidth = background.getWidth() * cover;
        float bgHeight = background.getHeight() * cover;
        float left = (canvas.getWidth() - bgWidth) / 2;
        float top = (canvas.getHeight() - bgHeight) / 2;
        backdrop.set(left, top, left + bgWidth, top + bgHeight);
        canvas.drawBitmap(background, null, backdrop, bitmapPaint);
        canvas.drawColor(0xA0081421);
        canvas.save();
        canvas.translate(frame.left, frame.top);
        canvas.scale(frame.scale, frame.scale);
        canvas.clipRect(0, 0, WIDTH, HEIGHT);
        int tileTop = backgroundOffset % HEIGHT - HEIGHT;
        boolean flipped = backgroundOffset < HEIGHT;
        drawBackgroundTile(canvas, tileTop, flipped);
        drawBackgroundTile(canvas, tileTop + HEIGHT, !flipped);
        canvas.drawColor(0x37051020);
        drawObjects(canvas, game.enemyBullets);
        drawObjects(canvas, game.heroBullets);
        drawObjects(canvas, game.enemyAircrafts);
        drawObjects(canvas, game.supplies);
        drawEffects(canvas);
        if (game.hitGrace == 0 || (game.hitGrace / 85) % 2 == 0) drawObject(canvas, game.heroAircraft);
        canvas.restore();
    }

    private void drawBackgroundTile(Canvas canvas, int top, boolean flipped) {
        backgroundRect.set(0, top, WIDTH, top + HEIGHT);
        if (flipped) {
            canvas.save();
            canvas.scale(1f, -1f, 0, top + HEIGHT / 2f);
        }
        canvas.drawBitmap(background, null, backgroundRect, bitmapPaint);
        if (flipped) canvas.restore();
    }

    private void drawEffects(Canvas canvas) {
        effects.setStyle(Paint.Style.FILL);
        for (GameRules.Impact impact : game.impacts) {
            float duration = impact.destruction() ? 280f : 160f;
            float life = Math.max(0f, Math.min(1f, (impact.expires() - game.elapsedMillis) / duration));
            effects.setColor(impact.destruction() ? 0xFFFFA341 : 0xFFD5FFFA);
            effects.setAlpha((int) (life * 205));
            effects.setStyle(Paint.Style.STROKE);
            effects.setStrokeWidth(impact.destruction() ? 4 : 2);
            canvas.drawCircle(impact.x(), impact.y(), (1f - life) * (impact.destruction() ? 36 : 16) + 4, effects);
        }
        effects.setStyle(Paint.Style.FILL);
        if (game.freezeRemaining > 0) canvas.drawColor(0x225AADFF);
    }

    void requestBomb() {
        bombRequested.set(true);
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
            case MotionEvent.ACTION_DOWN -> {
                activePointer = event.getPointerId(0);
                lastX = event.getX();
                lastY = event.getY();
            }
            case MotionEvent.ACTION_MOVE -> {
                int index = event.findPointerIndex(activePointer);
                if (index < 0) break;
                float x = event.getX(index);
                float y = event.getY(index);
                TouchTarget previous = touchTarget;
                touchTarget = new TouchTarget(
                        Math.max(50, Math.min(WIDTH - 50, previous.x + (x - lastX) / frame.scale)),
                        Math.max(72, Math.min(HEIGHT - 42, previous.y + (y - lastY) / frame.scale)));
                lastX = x;
                lastY = y;
            }
            case MotionEvent.ACTION_POINTER_UP -> {
                if (event.getPointerId(event.getActionIndex()) == activePointer) activePointer = -1;
            }
            case MotionEvent.ACTION_UP -> {
                activePointer = -1;
                performClick();
            }
            case MotionEvent.ACTION_CANCEL -> activePointer = -1;
            default -> { }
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
