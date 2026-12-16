package edu.hitsz.application;

import android.app.Activity;
import android.database.SQLException;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;

import edu.hitsz.aircraftwar.R;

public final class MatchHistoryActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_match_history);
        findViewById(R.id.history_back).setOnClickListener(view -> finish());

        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            try (MatchHistory history = new MatchHistory(context)) {
                MatchHistory.Summary summary = history.readSummary();
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) showSummary(summary);
                });
            } catch (SQLException e) {
                Log.e("MatchHistoryActivity", "Cannot read match history", e);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    TextView status = findViewById(R.id.history_status);
                    status.setText(R.string.history_read_failed);
                });
            }
        });
    }

    private void showSummary(MatchHistory.Summary summary) {
        int[] bestViews = {R.id.history_easy, R.id.history_normal, R.id.history_hard};
        Difficulty[] difficulties = Difficulty.values();
        for (int i = 0; i < difficulties.length; i++) {
            Difficulty difficulty = difficulties[i];
            Integer score = summary.bestScores().get(difficulty);
            TextView best = findViewById(bestViews[i]);
            best.setText(getString(R.string.history_best_score, difficulty.label,
                    score == null ? getString(R.string.history_unplayed) : getString(R.string.history_points, score)));
        }

        TextView results = findViewById(R.id.history_results);
        results.setText(getString(R.string.history_battle_record,
                summary.results().getOrDefault(MatchHistory.Result.WIN, 0),
                summary.results().getOrDefault(MatchHistory.Result.LOSS, 0),
                summary.results().getOrDefault(MatchHistory.Result.DRAW, 0)));

        TextView status = findViewById(R.id.history_status);
        if (summary.recent().isEmpty()) {
            status.setText(R.string.history_empty);
            return;
        }
        status.setVisibility(TextView.GONE);
        LinearLayout list = findViewById(R.id.history_list);
        LayoutInflater inflater = getLayoutInflater();
        for (MatchHistory.Entry entry : summary.recent()) {
            var row = inflater.inflate(R.layout.row_match_history, list, false);
            TextView score = row.findViewById(R.id.history_row_score);
            TextView time = row.findViewById(R.id.history_row_time);
            int mode = switch (entry.result()) {
                case SOLO -> R.string.history_single;
                case WIN -> R.string.history_win;
                case LOSS -> R.string.history_loss;
                case DRAW -> R.string.history_draw;
            };
            score.setText(getString(R.string.history_row, getString(mode), entry.difficulty().label, entry.score()));
            Date finished = new Date(entry.finishedAt());
            time.setText(DateFormat.getDateFormat(this).format(finished) + " "
                    + DateFormat.getTimeFormat(this).format(finished));
            list.addView(row);
        }
    }
}
