package edu.hitsz.application;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import edu.hitsz.aircraftwar.R;
import static edu.hitsz.application.GameField.HEIGHT;
import static edu.hitsz.application.GameField.WIDTH;

public final class GameSurface extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private static final long TICK_MS = 40;
    private final Bitmap background;
    private final Bitmap hero;
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect backgroundRect = new Rect(0, 0, WIDTH, HEIGHT);
    private volatile Viewport viewport;
    private volatile boolean running;
    private Thread worker;

    public GameSurface(Context context, Bitmap background) {
        super(context);
        this.background = background;
        hero = android.graphics.BitmapFactory.decodeResource(getResources(), R.drawable.hero);
        getHolder().addCallback(this);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {}

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport = new Viewport(width, height);
        if (worker != null) return;
        running = true;
        worker = new Thread(this, "aircraft-render");
        worker.start();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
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
            Canvas canvas = getHolder().lockCanvas();
            if (canvas != null) {
                try {
                    drawFrame(canvas);
                } finally {
                    getHolder().unlockCanvasAndPost(canvas);
                }
            }
            try {
                Thread.sleep(Math.max(1, TICK_MS - (SystemClock.uptimeMillis() - start)));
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
        canvas.drawBitmap(background, null, backgroundRect, bitmapPaint);
        canvas.drawBitmap(hero, (WIDTH - hero.getWidth()) / 2f,
                HEIGHT - 1.5f * hero.getHeight(), bitmapPaint);
        canvas.restore();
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
