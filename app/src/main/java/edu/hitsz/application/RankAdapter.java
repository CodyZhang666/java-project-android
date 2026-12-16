package edu.hitsz.application;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import edu.hitsz.aircraftwar.R;
import edu.hitsz.dao.PlayerScore;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

final class RankAdapter extends BaseAdapter {
    private final Consumer<PlayerScore> delete;
    private List<PlayerScore> scores = Collections.emptyList();

    RankAdapter(Consumer<PlayerScore> delete) {
        this.delete = delete;
    }

    void replaceScores(List<PlayerScore> scores) {
        this.scores = scores;
        notifyDataSetChanged();
    }

    @Override public int getCount() { return scores.size(); }
    @Override public PlayerScore getItem(int position) { return scores.get(position); }
    @Override public long getItemId(int position) { return position; }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(parent.getContext()).inflate(R.layout.row_rank, parent, false);
            convertView.setTag(new ViewHolder(convertView));
        }
        ViewHolder row = (ViewHolder) convertView.getTag();
        PlayerScore score = getItem(position);
        row.position.setText(String.valueOf(position + 1));
        row.player.setText(score.name);
        row.score.setText(String.valueOf(score.score));
        row.delete.setVisibility(delete == null ? View.INVISIBLE : View.VISIBLE);
        row.delete.setContentDescription("删除第 " + (position + 1) + " 名 " + score.name + " 的成绩");
        row.delete.setOnClickListener(delete == null ? null : view -> delete.accept(score));
        boolean first = position == 0;
        convertView.setBackgroundColor(first ? parent.getContext().getColor(R.color.rank_first_background) : Color.TRANSPARENT);
        row.position.setTextColor(parent.getContext().getColor(first ? R.color.rank_first_text : R.color.text_primary));
        return convertView;
    }

    private static final class ViewHolder {
        final TextView position;
        final TextView player;
        final TextView score;
        final Button delete;

        ViewHolder(View view) {
            position = view.findViewById(R.id.position);
            player = view.findViewById(R.id.player);
            score = view.findViewById(R.id.score);
            delete = view.findViewById(R.id.delete);
        }
    }
}