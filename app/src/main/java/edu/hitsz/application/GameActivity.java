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
import android.widget.Button;
import android.widget.ProgressBar;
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
    static final String BATTLE_MODE = "battleMode";
    static final String BATTLE_HOST = "battleHost";
    static final String BATTLE_PORT = "battlePort";
    private final Handler main = new Handler(Looper.getMainLooper());
    private BaseGame surface;
    private GameAudio audio;
    private Difficulty difficulty;
    private String roundId;
    private long finishedAt;
    private Integer finalScore;
    private MatchHistory.Result matchResult = MatchHistory.Result.SOLO;
    private int finalRivalScore;
    private boolean resumed;
    private AlertDialog pauseDialog;
    private boolean battleMode;
    private boolean battleStarted;
    private boolean localBattleDead;
    private boolean battleInterrupted;
    private int lastSentScore = Integer.MIN_VALUE;
    private BattleClient battleClient;
    private TextView rivalScoreValue;
    private TextView battleStatus;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        difficulty = Difficulty.from(getIntent().getStringExtra(DIFFICULTY));
        battleMode = getIntent().getBooleanExtra(BATTLE_MODE, false);
        battleStarted = !battleMode;
        roundId = state == null ? UUID.randomUUID().toString() : state.getString("roundId");
        if (state != null && state.containsKey("finalScore")) {
            finishedAt = state.getLong("finishedAt");
            matchResult = MatchHistory.Result.valueOf(state.getString("matchResult", "SOLO"));
            finalRivalScore = state.getInt("finalRivalScore");
            showResult(state.getInt("finalScore"), state.getString("playerName", ""));
            return;
        }
        if (battleMode) {
            startGame(null);
        } else {
            loadStartingSupply();
        }
    }

    private void loadStartingSupply() {
        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            SupplyShop.Item item = null;
            boolean loaded = true;
            try (MatchHistory history = new MatchHistory(context)) {
                item = new SupplyShop(history).takeForRound(roundId);
            } catch (android.database.SQLException e) {
                loaded = false;
                Log.e("GameActivity", "Cannot load starting supply", e);
            }
            SupplyShop.Item startingSupply = item;
            boolean supplyLoaded = loaded;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                if (!supplyLoaded) {
                    Toast.makeText(this, R.string.shop_load_supply_failed, Toast.LENGTH_SHORT).show();
                }
                startGame(startingSupply);
            });
        });
    }

    private void startGame(SupplyShop.Item startingSupply) {
        ImageManager.load(getResources());
        if (getIntent().getBooleanExtra(SOUND, true)) audio = new GameAudio(this, main);

        GameRules game = difficulty.createGame();
        if (startingSupply != null) {
            startingSupply.apply(game.heroAircraft);
            Toast.makeText(this, getString(R.string.shop_activated, getString(startingSupply.title)),
                    Toast.LENGTH_SHORT).show();
        }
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
        ProgressBar healthBar = findViewById(R.id.hud_health_bar);
        ProgressBar bossBar = findViewById(R.id.hud_boss_bar);
        TextView sector = findViewById(R.id.hud_sector);
        TextView weapon = findViewById(R.id.hud_weapon);
        TextView notice = findViewById(R.id.hud_notice);
        Button bomb = findViewById(R.id.use_bomb);
        sector.setText(getString(R.string.hud_sector_wave, difficulty.sector, 1));
        weapon.setText(game.heroAircraft.weaponLabel());
        healthBar.setMax(game.profile.health);
        healthBar.setProgress(game.profile.health);
        bossBar.setMax(game.profile.bossHealth);
        bomb.setEnabled(false);
        bomb.setText(getString(R.string.hud_bomb_count, 0));
        bomb.setOnClickListener(view -> {
            if (surface != null) surface.requestBomb();
        });
        rivalScoreValue = findViewById(R.id.hud_rival_score);
        battleStatus = findViewById(R.id.battle_status);
        if (battleMode) {
            findViewById(R.id.battle_rival_column).setVisibility(View.VISIBLE);
            battleStatus.setVisibility(View.VISIBLE);
            battleStatus.setText("正在连接服务器…");
        }
        scoreValue.setText(String.valueOf(game.score));
        healthValue.setText(String.valueOf(game.heroAircraft.getHp()));
        surface = new BaseGame(this, game, score -> main.post(() -> {
            if (battleMode) onLocalBattleDead(score);
            else showResult(score, "");
        }),
                hud -> main.post(() -> {
                    scoreValue.setText(String.valueOf(hud.score()));
                    healthValue.setText(String.valueOf(hud.health()));
                    healthBar.setProgress(hud.health());
                    sector.setText(getString(R.string.hud_sector_wave, difficulty.sector, hud.wave()));
                    weapon.setText(hud.weaponSeconds() == 0 ? hud.weapon()
                            : getString(R.string.hud_timed_weapon, hud.weapon(), hud.weaponSeconds()));
                    notice.setText(hud.bossWarning() ? getString(R.string.hud_boss_warning) : hud.notice());
                    notice.setVisibility(hud.bossWarning() || !hud.notice().isEmpty() ? View.VISIBLE : View.GONE);
                    bossBar.setVisibility(hud.bossHealth() > 0 ? View.VISIBLE : View.GONE);
                    bossBar.setProgress(hud.bossHealth());
                    bomb.setEnabled(hud.bombs() > 0 && hud.health() > 0);
                    bomb.setText(getString(R.string.hud_bomb_count, hud.bombs()));
                    if (battleMode && battleStarted && hud.score() != lastSentScore) {
                        lastSentScore = hud.score();
                        battleClient.sendScore(hud.score());
                    }
                }));
        FrameLayout gameContainer = findViewById(R.id.game_container);
        gameContainer.addView(surface, 0, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        findViewById(R.id.pause_game).setOnClickListener(view -> showPause());
        if (battleMode) connectBattle();
        updatePlayback();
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
        if (audio != null) audio.setActive(active && (!battleMode || battleStarted && !battleInterrupted));
        boolean battleCanPlay = !battleMode || (battleStarted && !localBattleDead && !battleInterrupted);
        if (surface != null) surface.setActive(active && finalScore == null && battleCanPlay);
    }

    private void showPause() {
        if (finalScore != null || pauseDialog != null || battleInterrupted || isFinishing()) return;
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
        if (battleClient != null) battleClient.close();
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
            state.putString("matchResult", matchResult.name());
            state.putInt("finalRivalScore", finalRivalScore);
            state.putString("playerName", nameInput.getText().toString());
        }
        super.onSaveInstanceState(state);
    }

    private EditText nameInput;

    private void connectBattle() {
        String host = getIntent().getStringExtra(BATTLE_HOST);
        int port = getIntent().getIntExtra(BATTLE_PORT, 8888);
        battleClient = new BattleClient(host, port, difficulty, new BattleClient.Listener() {
            @Override public void onConnected() {
                main.post(() -> battleStatus.setText("已连接，等待同难度玩家…"));
            }

            @Override public void onStart() {
                main.post(() -> {
                    if (isFinishing()) return;
                    battleStarted = true;
                    lastSentScore = 0;
                    rivalScoreValue.setText("0");
                    battleStatus.setText("对战开始：双方分数将实时同步");
                    battleClient.sendScore(0);
                    updatePlayback();
                });
            }

            @Override public void onRivalScore(int score) {
                main.post(() -> rivalScoreValue.setText(String.valueOf(score)));
            }

            @Override public void onRivalDead() {
                main.post(() -> battleStatus.setText("对手已结束，继续争取更高分！"));
            }

            @Override public void onResult(int myScore, int rivalScore, String outcome) {
                main.post(() -> showBattleResult(myScore, rivalScore, outcome));
            }

            @Override public void onError(String message) {
                main.post(() -> interruptBattle(message));
            }

            @Override public void onDisconnected() {
                main.post(() -> interruptBattle("服务器已断开"));
            }
        });
        battleClient.connect();
    }

    private void interruptBattle(String message) {
        if (isFinishing() || isDestroyed() || finalScore != null || battleInterrupted) return;
        battleInterrupted = true;
        if (pauseDialog != null) pauseDialog.dismiss();
        updatePlayback();
        if (audio != null) audio.setActive(false);
        battleStatus.setText(message);
        new AlertDialog.Builder(this).setTitle("对局中断").setMessage(message)
                .setPositiveButton(R.string.back_to_menu, (dialog, which) -> finish())
                .setOnCancelListener(dialog -> finish())
                .show();
    }

    private void onLocalBattleDead(int score) {
        if (localBattleDead) return;
        localBattleDead = true;
        View pauseButton = findViewById(R.id.pause_game);
        if (pauseButton != null) pauseButton.setVisibility(View.GONE);
        if (audio != null) audio.finishGame();
        battleStatus.setText("你已结束，等待对手结束后同步结算…");
        battleClient.sendDead(score);
        updatePlayback();
    }

    private void showBattleResult(int score, int rivalScore, String outcome) {
        if (isFinishing() || isDestroyed() || finalScore != null) return;
        matchResult = switch (outcome) {
            case "WIN" -> MatchHistory.Result.WIN;
            case "LOSE" -> MatchHistory.Result.LOSS;
            default -> MatchHistory.Result.DRAW;
        };
        finalRivalScore = rivalScore;
        battleStatus.setText("对局结束：" + battleResultLabel());
        showResult(score, "");
        if (battleClient != null) battleClient.close();
    }

    private String battleResultLabel() {
        return switch (matchResult) {
            case WIN -> "胜利";
            case LOSS -> "失败";
            default -> "平局";
        };
    }

    private void showResult(int score, String name) {
        if (isFinishing() || isDestroyed()) return;
        finalScore = score;
        if (finishedAt == 0) finishedAt = System.currentTimeMillis();
        MatchHistory.Entry entry = new MatchHistory.Entry(roundId, difficulty, matchResult, score, finishedAt);
        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            try (MatchHistory history = new MatchHistory(context)) {
                history.add(entry);
            } catch (android.database.SQLException e) {
                Log.e("GameActivity", "Cannot save match history", e);
                runOnUiThread(() -> Toast.makeText(context, R.string.history_save_failed, Toast.LENGTH_SHORT).show());
            }
        });
        if (pauseDialog != null) pauseDialog.dismiss();
        View pauseButton = findViewById(R.id.pause_game);
        if (pauseButton != null) pauseButton.setVisibility(View.GONE);
        if (audio != null) audio.finishGame();
        View resultForm = getLayoutInflater().inflate(R.layout.dialog_result_input, null);
        nameInput = resultForm.findViewById(R.id.player_name);
        nameInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(24)});
        nameInput.setText(name);
        boolean completedBattle = matchResult != MatchHistory.Result.SOLO;
        String title = completedBattle ? "联机对局结束：" + battleResultLabel() : "游戏结束";
        String message = completedBattle ? "我的得分 " + score + "  ·  对手得分 " + finalRivalScore
                : difficulty.label + "模式  ·  得分 " + score;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message + "\n" + getString(R.string.shop_round_coins, SupplyShop.reward(score)))
                .setView(resultForm)
                .setPositiveButton("保存并查看排行", null)
                .setNeutralButton("上传云榜", null)
                .setNegativeButton("返回主菜单", (window, which) -> finish())
                .setOnCancelListener(window -> finish())
                .create();
        dialog.setCanceledOnTouchOutside(false);
        dialog.show();
        View replay = resultForm.findViewById(R.id.replay_round);
        replay.setVisibility(completedBattle ? View.GONE : View.VISIBLE);
        replay.setOnClickListener(view -> {
            startActivity(new Intent(getIntent()));
            finish();
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(view -> uploadScore(dialog, score));
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> saveScore(dialog, score));
    }

    private PlayerScore scoreEntry(int score) {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) name = "玩家";
        return new PlayerScore(roundId, difficulty.name(), name, score, finishedAt);
    }

    private void uploadScore(AlertDialog dialog, int score) {
        var button = dialog.getButton(AlertDialog.BUTTON_NEUTRAL);
        String endpoint = CloudRankClient.endpoint(this);
        PlayerScore entry = scoreEntry(score);
        button.setEnabled(false);
        nameInput.setEnabled(false);
        button.setText("上传中…");
        CloudRankClient.execute(() -> {
            try {
                CloudRankClient.upload(endpoint, entry);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed() || !dialog.isShowing()) return;
                    button.setText("已上传");
                    Toast.makeText(this, "已上传至云排行榜", Toast.LENGTH_SHORT).show();
                });
            } catch (IOException e) {
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed() || !dialog.isShowing()) return;
                    button.setText("重试上传");
                    button.setEnabled(true);
                    nameInput.setEnabled(true);
                    Toast.makeText(this, "上传失败，请检查云排行榜的服务器地址", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void saveScore(AlertDialog dialog, int score) {
        Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        save.setEnabled(false);
        PlayerScore entry = scoreEntry(score);
        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            try (ScoreDao dao = ScoreStorage.open(context)) {
                dao.addScore(entry);
            } catch (IOException e) {
                Log.e("GameActivity", "Cannot save score", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed() && dialog.isShowing()) {
                        save.setEnabled(true);
                        Toast.makeText(this, "保存失败，请重试", Toast.LENGTH_SHORT).show();
                    }
                });
                return;
            }
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed() || !dialog.isShowing()) return;
                dialog.dismiss();
                startActivity(new Intent(this, RankActivity.class).putExtra(DIFFICULTY, difficulty.name()));
                finish();
            });
        });
    }
}
