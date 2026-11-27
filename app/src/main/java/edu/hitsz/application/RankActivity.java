package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import edu.hitsz.aircraftwar.R;
import edu.hitsz.dao.PlayerScore;
import edu.hitsz.dao.ScoreDao;
import edu.hitsz.dao.ScoreStorage;
import java.io.IOException;
import java.util.Collections;

public class RankActivity extends Activity {
    private ScoreDao dao;
    private RankAdapter adapter;
    private TextView emptyView;
    private Difficulty selected;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_rank);
        dao = ScoreStorage.open(this);
        selected = Difficulty.from(getIntent().getStringExtra(GameActivity.DIFFICULTY));
        adapter = new RankAdapter(this::confirmDelete);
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
        title.setText(getString(R.string.rank_title, selected.label));
        try {
            emptyView.setText(R.string.rank_empty);
            adapter.replaceScores(dao.getScores(selected.name()));
        } catch (IOException e) {
            Log.e("RankActivity", "Cannot read scores", e);
            emptyView.setText("读取成绩失败");
            adapter.replaceScores(Collections.emptyList());
        }
    }

    private void confirmDelete(PlayerScore score) {
        new AlertDialog.Builder(this).setTitle("删除这条成绩？")
                .setMessage(score.name + "  ·  " + score.score + " 分")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (dialog, which) -> {
                    try {
                        dao.deleteScore(score.id);
                        refresh();
                    } catch (IOException e) {
                        Log.e("RankActivity", "Cannot delete score", e);
                        Toast.makeText(this, "删除失败，请重试", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    @Override
    protected void onDestroy() {
        dao.close();
        super.onDestroy();
    }
}