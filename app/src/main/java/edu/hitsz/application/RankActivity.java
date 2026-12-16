package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.EditText;
import android.text.InputType;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import edu.hitsz.aircraftwar.R;
import edu.hitsz.dao.PlayerScore;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreStorage;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class RankActivity extends Activity {
    static final String CLOUD = "cloudRanking";

    private boolean cloud;
    private int refreshVersion;
    private RankAdapter adapter;
    private TextView emptyView;
    private Difficulty selected;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_rank);
        cloud = getIntent().getBooleanExtra(CLOUD, false);
        selected = Difficulty.from(getIntent().getStringExtra(GameActivity.DIFFICULTY));
        adapter = new RankAdapter(cloud ? null : this::confirmDelete);
        if (cloud) {
            findViewById(R.id.cloud_actions).setVisibility(View.VISIBLE);
            findViewById(R.id.cloud_settings).setOnClickListener(view -> editServer());
            findViewById(R.id.cloud_refresh).setOnClickListener(view -> refresh());
        }
        ListView list = findViewById(R.id.rank_list);
        emptyView = findViewById(R.id.rank_empty);
        list.setEmptyView(emptyView);
        list.setAdapter(adapter);
        findViewById(R.id.rank_back).setOnClickListener(view -> finish());

        Spinner difficulty = findViewById(R.id.rank_difficulty);
        Difficulty[] choices = Difficulty.values();
        String[] labels = new String[choices.length];
        for (int i = 0; i < labels.length; i++) labels[i] = choices[i].label;
        ArrayAdapter<String> options = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        options.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficulty.setAdapter(options);
        difficulty.setSelection(selected.ordinal());
        difficulty.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selected = choices[position];
                refresh();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        refresh();
    }

    private void refresh() {
        TextView title = findViewById(R.id.rank_title);
        title.setText(cloud ? selected.label + "云排行榜" : getString(R.string.rank_title, selected.label));
        int version = ++refreshVersion;
        String endpoint = CloudRankClient.endpoint(this);
        String difficulty = selected.name();
        var context = getApplicationContext();
        emptyView.setText("正在读取排行榜…");
        adapter.replaceScores(Collections.emptyList());
        Runnable request = () -> {
            try {
                List<PlayerScore> scores;
                if (cloud) {
                    scores = CloudRankClient.query(endpoint, difficulty);
                } else {
                    try (ScoreDao dao = ScoreStorage.open(context)) {
                        scores = dao.getScores(difficulty);
                    }
                }
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing() || version != refreshVersion) return;
                    if (cloud) emptyView.setText("该难度暂无云端成绩");
                    else emptyView.setText(R.string.rank_empty);
                    adapter.replaceScores(scores);
                });
            } catch (IOException e) {
                Log.e("RankActivity", "Cannot read scores", e);
                runOnUiThread(() -> {
                    if (isDestroyed() || isFinishing() || version != refreshVersion) return;
                    emptyView.setText(cloud ? "读取云排行榜失败，请检查服务器地址后刷新" : "读取成绩失败");
                });
            }
        };
        if (cloud) CloudRankClient.execute(request);
        else MatchHistory.IO.execute(request);
    }

    private void editServer() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        input.setSingleLine(true);
        input.setText(CloudRankClient.endpoint(this));
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("云排行榜服务器")
                .setMessage("输入服务器地址，如 http://10.0.2.2:8080")
                .setView(input)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", null)
                .create();
        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
            try {
                CloudRankClient.saveEndpoint(this, input.getText().toString().trim());
                dialog.dismiss();
                refresh();
            } catch (IllegalArgumentException e) {
                input.setError("请输入有效的 HTTP 或 HTTPS 服务器地址");
            }
        });
    }

    private void confirmDelete(PlayerScore score) {
        new AlertDialog.Builder(this).setTitle("删除这条成绩？")
                .setMessage(score.name + "  ·  " + score.score + " 分")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> deleteScore(score))
                .show();
    }

    private void deleteScore(PlayerScore score) {
        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            try (ScoreDao dao = ScoreStorage.open(context)) {
                dao.deleteScore(score.id);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) refresh();
                });
            } catch (IOException e) {
                Log.e("RankActivity", "Cannot delete score", e);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "删除失败，请重试", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }
}
