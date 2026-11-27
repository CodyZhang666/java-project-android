package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

public class GameActivity extends Activity {
    static final String DIFFICULTY = "difficulty";
    static final String SOUND = "sound";
    private final Handler main = new Handler(Looper.getMainLooper());
    private GameSurface surface;
    private GameAudio audio;
    private Difficulty difficulty;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        difficulty = Difficulty.from(getIntent().getStringExtra(DIFFICULTY));
        ImageManager.load(getResources());
        if (getIntent().getBooleanExtra(SOUND, true)) audio = new GameAudio(this, main);

        BaseGame game = difficulty.createGame();
        game.onHit = () -> main.post(() -> {
            if (audio != null) audio.playHit();
        });
        game.onSupply = isBomb -> main.post(() -> {
            if (audio != null) audio.playSupply(isBomb);
        });
        game.onBossChanged = present -> main.post(() -> {
            if (audio != null) audio.setBossPresent(present);
        });
        surface = new GameSurface(this, game, score -> main.post(() -> showResult(score)));
        setContentView(surface);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (audio != null) audio.setActive(true);
        surface.setActive(true);
    }

    @Override
    protected void onPause() {
        surface.setActive(false);
        if (audio != null) audio.setActive(false);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        if (audio != null) {
            audio.release();
            audio = null;
        }
        super.onDestroy();
    }

    private void showResult(int score) {
        if (isFinishing() || isDestroyed()) return;
        if (audio != null) audio.finishGame();
        new AlertDialog.Builder(this)
                .setTitle("游戏结束")
                .setMessage(difficulty.label + "模式  ·  得分 " + score)
                .setPositiveButton("返回主菜单", (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish())
                .show();
    }
}
