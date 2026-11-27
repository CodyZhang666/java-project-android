package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.text.InputFilter;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;
import edu.hitsz.dao.PlayerScore;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreStorage;
import java.io.IOException;
import java.util.UUID;
import edu.hitsz.aircraftwar.R;

public class GameActivity extends Activity {
    static final String DIFFICULTY = "difficulty";
    static final String SOUND = "sound";
    private final Handler main = new Handler(Looper.getMainLooper());
    private BaseGame surface;
    private GameAudio audio;
    private Difficulty difficulty;
    private String roundId;
    private long finishedAt;
    private Integer finalScore;
    private boolean resumed;
    private AlertDialog pauseDialog;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        difficulty = Difficulty.from(getIntent().getStringExtra(DIFFICULTY));
        roundId = state == null ? UUID.randomUUID().toString() : state.getString("roundId");
        if (state != null && state.containsKey("finalScore")) {
            finishedAt = state.getLong("finishedAt");
            showResult(state.getInt("finalScore"), state.getString("playerName", ""));
            return;
        }
        ImageManager.load(getResources());
        if (getIntent().getBooleanExtra(SOUND, true)) audio = new GameAudio(this, main);

        GameRules game = difficulty.createGame();
        game.onHit = () -> main.post(() -> {
            if (audio != null) audio.playHit();
        });
        game.onSupply = isBomb -> main.post(() -> {
            if (audio != null) audio.playSupply(isBomb);
        });
        game.onBossChanged = present -> main.post(() -> {
            if (audio != null) audio.setBossPresent(present);
        });
        setContentView(R.layout.activity_game);
        TextView scoreValue = findViewById(R.id.hud_score);
        TextView healthValue = findViewById(R.id.hud_hp);
        scoreValue.setText(String.valueOf(game.score));
        healthValue.setText(String.valueOf(game.heroAircraft.getHp()));
        surface = new BaseGame(this, game, score -> main.post(() -> showResult(score, "")),
                (score, health) -> main.post(() -> {
                    scoreValue.setText(String.valueOf(score));
                    healthValue.setText(String.valueOf(health));
                }));
        FrameLayout gameContainer = findViewById(R.id.game_container);
        gameContainer.addView(surface, 0, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        findViewById(R.id.pause_game).setOnClickListener(view -> showPause());
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        updatePlayback();
    }

    @Override
    protected void onPause() {
        resumed = false;
        updatePlayback();
        super.onPause();
    }

    private void updatePlayback() {
        boolean active = resumed && pauseDialog == null && !isFinishing();
        if (audio != null) audio.setActive(active);
        if (surface != null) surface.setActive(active && finalScore == null);
    }

    private void showPause() {
        if (finalScore != null || pauseDialog != null || isFinishing()) return;
        pauseDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.game_paused)
                .setMessage(R.string.game_pause_message)
                .setPositiveButton(R.string.game_continue, null)
                .setNegativeButton(R.string.game_quit, (dialog, which) -> finish())
                .create();
        pauseDialog.setOnDismissListener(dialog -> {
            pauseDialog = null;
            updatePlayback();
        });
        updatePlayback();
        pauseDialog.show();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (surface != null && finalScore == null) showPause();
        else super.onBackPressed();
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

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString("roundId", roundId);
        if (finalScore != null) {
            state.putInt("finalScore", finalScore);
            state.putLong("finishedAt", finishedAt);
            state.putString("playerName", nameInput.getText().toString());
        }
        super.onSaveInstanceState(state);
    }

    private EditText nameInput;

    private void showResult(int score, String name) {
        if (isFinishing() || isDestroyed()) return;
        finalScore = score;
        if (finishedAt == 0) finishedAt = System.currentTimeMillis();
        if (pauseDialog != null) pauseDialog.dismiss();
        View pauseButton = findViewById(R.id.pause_game);
        if (pauseButton != null) pauseButton.setVisibility(View.GONE);
        if (audio != null) audio.finishGame();
        View resultForm = getLayoutInflater().inflate(R.layout.dialog_result_input, null);
        nameInput = resultForm.findViewById(R.id.player_name);
        nameInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        nameInput.setText(name);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("游戏结束")
                .setMessage(difficulty.label + "模式  ·  得分 " + score)
                .setView(resultForm)
                .setPositiveButton("保存并查看排行", null)
                .setNegativeButton("返回主菜单", (window, which) -> finish())
                .setOnCancelListener(window -> finish())
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            if (!saveScore(score)) return;
            dialog.dismiss();
            Intent intent = new Intent(this, RankActivity.class);
            intent.putExtra(DIFFICULTY, difficulty.name());
            startActivity(intent);
            finish();
        });
    }

    private boolean saveScore(int score) {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) name = "玩家";
        try (ScoreDao dao = ScoreStorage.open(this)) {
            dao.addScore(new PlayerScore(roundId, difficulty.name(), name, score, finishedAt));
            return true;
        } catch (IOException e) {
            Log.e("GameActivity", "Cannot save score", e);
            Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
            return false;
        }
    }
}
