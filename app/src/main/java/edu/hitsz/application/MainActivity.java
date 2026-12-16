package edu.hitsz.application;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Switch;
import android.view.View;
import edu.hitsz.aircraftwar.R;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        findViewById(R.id.flight_banner).setClipToOutline(true);
        for (int route : new int[]{R.id.easy, R.id.normal, R.id.hard}) {
            View card = (View) findViewById(route).getParent();
            card.setClipToOutline(true);
            float scale = getResources().getConfiguration().fontScale;
            if (scale > 1f) {
                var params = card.getLayoutParams();
                params.height = Math.round(params.height * scale);
                card.setLayoutParams(params);
            }
        }
        SharedPreferences settings = getSharedPreferences("settings", MODE_PRIVATE);
        Switch sound = findViewById(R.id.sound);
        sound.setChecked(settings.getBoolean("sound", true));
        sound.setOnCheckedChangeListener((button, enabled) ->
                settings.edit().putBoolean("sound", enabled).apply());
        findViewById(R.id.easy).setOnClickListener(v -> startGame(Difficulty.EASY, sound.isChecked()));
        findViewById(R.id.normal).setOnClickListener(v -> startGame(Difficulty.NORMAL, sound.isChecked()));
        findViewById(R.id.ranking).setOnClickListener(v ->
                startActivity(new Intent(this, RankActivity.class)));
        findViewById(R.id.cloud_ranking).setOnClickListener(v ->
                startActivity(new Intent(this, RankActivity.class).putExtra(RankActivity.CLOUD, true)));
        findViewById(R.id.match_history).setOnClickListener(v ->
                startActivity(new Intent(this, MatchHistoryActivity.class)));
        findViewById(R.id.supply_shop).setOnClickListener(v ->
                startActivity(new Intent(this, SupplyShopActivity.class)));
        findViewById(R.id.hard).setOnClickListener(v -> startGame(Difficulty.HARD, sound.isChecked()));
        findViewById(R.id.battle).setOnClickListener(v ->
                startActivity(new Intent(this, BattleSetupActivity.class)));
    }

    private void startGame(Difficulty difficulty, boolean sound) {
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.DIFFICULTY, difficulty.name());
        intent.putExtra(GameActivity.SOUND, sound);
        startActivity(intent);
    }
}
