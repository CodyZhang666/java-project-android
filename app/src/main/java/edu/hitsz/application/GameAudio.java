package edu.hitsz.application;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Handler;
import android.os.SystemClock;
import edu.hitsz.aircraftwar.R;
import java.util.HashSet;
import java.util.Set;

final class GameAudio {
    private final MediaPlayer normal;
    private final MediaPlayer boss;
    private final SoundPool effects;
    private final Set<Integer> loaded = new HashSet<>();
    private final int hit;
    private final int supply;
    private final int bomb;
    private final int over;
    private boolean bossPresent;
    private boolean finished;
    private boolean active;
    private long lastHitAt = -100;

    GameAudio(Context context, Handler handler) {
        normal = MediaPlayer.create(context, R.raw.bgm);
        boss = MediaPlayer.create(context, R.raw.bgm_boss);
        if (normal != null) normal.setLooping(true);
        if (boss != null) boss.setLooping(true);
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
        effects = new SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attributes).build();
        effects.setOnLoadCompleteListener((pool, id, status) -> {
            if (status == 0) handler.post(() -> loaded.add(id));
        });
        hit = effects.load(context, R.raw.bullet_hit, 1);
        supply = effects.load(context, R.raw.get_supply, 1);
        bomb = effects.load(context, R.raw.bomb_explosion, 1);
        over = effects.load(context, R.raw.game_over, 1);
    }

    void setActive(boolean active) {
        this.active = active;
        if (active) effects.autoResume();
        else effects.autoPause();
        updateMusic();
    }

    void setBossPresent(boolean bossPresent) {
        this.bossPresent = bossPresent;
        updateMusic();
    }

    void playHit() {
        long now = SystemClock.uptimeMillis();
        if (now - lastHitAt >= 90) {
            lastHitAt = now;
            play(hit);
        }
    }

    void playSupply(boolean isBomb) { play(isBomb ? bomb : supply); }

    void finishGame() {
        if (finished) return;
        finished = true;
        updateMusic();
        play(over);
    }

    private void play(int id) {
        if (active && loaded.contains(id)) effects.play(id, 1, 1, 1, 0, 1);
    }

    private void updateMusic() {
        setPlaying(normal, active && !finished && !bossPresent);
        setPlaying(boss, active && !finished && bossPresent);
    }

    private static void setPlaying(MediaPlayer player, boolean playing) {
        if (player == null) return;
        if (playing && !player.isPlaying()) player.start();
        if (!playing && player.isPlaying()) player.pause();
    }

    void release() {
        if (normal != null) normal.release();
        if (boss != null) boss.release();
        effects.release();
    }
}
