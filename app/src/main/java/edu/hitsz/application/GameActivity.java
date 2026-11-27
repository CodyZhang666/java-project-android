package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputFilter;
import android.util.Log;
import android.widget.EditText;
import android.widget.Toast;
import edu.hitsz.dao.PlayerScore;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreStorage;
import java.io.IOException;
import java.util.UUID;
import android.os.Handler;
import android.os.Looper;

public class GameActivity extends Activity {
    static final String DIFFICULTY = "difficulty";
    static final String SOUND = "sound";
    private final Handler main = new Handler(Looper.getMainLooper());
    private GameSurface surface;
    private GameAudio audio;
    private Difficulty difficulty;
    private String roundId;
    private long finishedAt;
    private Integer finalScore;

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
        surface = new GameSurface(this, game, score -> main.post(() -> showResult(score, "")));
        setContentView(surface);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (audio != null) audio.setActive(true);
        if (surface != null) surface.setActive(true);
    }

    @Override
    protected void onPause() {
        if (surface != null) surface.setActive(false);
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
        if (audio != null) audio.finishGame();
        nameInput = new EditText(this);
        nameInput.setSingleLine();
        nameInput.setHint("玩家姓名");
        nameInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        nameInput.setText(name);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("游戏结束")
                .setMessage(difficulty.label + "模式  ·  得分 " + score)
                .setView(nameInput)
                .setPositiveButton("保存并查看排行", null)
                .setNegativeButton("返回主菜单", (window, which) -> finish())
                .setOnCancelListener(window -> finish())
                .create();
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
