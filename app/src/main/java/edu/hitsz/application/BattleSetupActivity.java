package edu.hitsz.application;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import edu.hitsz.aircraftwar.R;

/** Lets a player choose the TCP server and difficulty before entering a two-player game. */
public class BattleSetupActivity extends Activity {
    private EditText hostInput;
    private EditText portInput;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_battle_setup);
        hostInput = findViewById(R.id.battle_host);
        portInput = findViewById(R.id.battle_port);
        findViewById(R.id.battle_easy).setOnClickListener(v -> start(Difficulty.EASY));
        findViewById(R.id.battle_normal).setOnClickListener(v -> start(Difficulty.NORMAL));
        findViewById(R.id.battle_hard).setOnClickListener(v -> start(Difficulty.HARD));
    }

    private void start(Difficulty difficulty) {
        String host = hostInput.getText().toString().trim();
        if (host.isEmpty()) {
            hostInput.setError("请输入服务器地址");
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portInput.getText().toString().trim());
            if (port < 1 || port > 65535) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(this, "端口应为 1 到 65535", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, GameActivity.class);
        intent.putExtra(GameActivity.DIFFICULTY, difficulty.name());
        intent.putExtra(GameActivity.SOUND, getSharedPreferences("settings", MODE_PRIVATE)
                .getBoolean("sound", true));
        intent.putExtra(GameActivity.BATTLE_MODE, true);
        intent.putExtra(GameActivity.BATTLE_HOST, host);
        intent.putExtra(GameActivity.BATTLE_PORT, port);
        startActivity(intent);
    }
}
