package edu.hitsz.application;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import edu.hitsz.aircraftwar.R;
import java.util.HashMap;
import java.util.Map;

public final class ImageManager {
    private static final Map<String, Bitmap> SPRITES = new HashMap<>();
    private static final Map<Integer, Bitmap> BACKGROUNDS = new HashMap<>();

    private ImageManager() {}

    public static synchronized void load(Resources resources) {
        if (!SPRITES.isEmpty()) return;
        SPRITES.put("HeroAircraft", BitmapFactory.decodeResource(resources, R.drawable.hero));
        SPRITES.put("MobEnemy", BitmapFactory.decodeResource(resources, R.drawable.mob));
        SPRITES.put("EliteEnemy", BitmapFactory.decodeResource(resources, R.drawable.elite));
        SPRITES.put("ElitePlusEnemy", BitmapFactory.decodeResource(resources, R.drawable.elite_plus));
        SPRITES.put("AceEnemy", BitmapFactory.decodeResource(resources, R.drawable.elite_ace));
        SPRITES.put("BossEnemy", BitmapFactory.decodeResource(resources, R.drawable.boss));
        SPRITES.put("HeroBullet", BitmapFactory.decodeResource(resources, R.drawable.bullet_hero));
        SPRITES.put("EnemyBullet", BitmapFactory.decodeResource(resources, R.drawable.bullet_enemy));
        SPRITES.put("BloodSupply", BitmapFactory.decodeResource(resources, R.drawable.prop_blood));
        SPRITES.put("FireSupply", BitmapFactory.decodeResource(resources, R.drawable.prop_bullet));
        SPRITES.put("FirePlusSupply", BitmapFactory.decodeResource(resources, R.drawable.prop_bullet_plus));
        SPRITES.put("BombSupply", BitmapFactory.decodeResource(resources, R.drawable.prop_bomb));
        SPRITES.put("FreezeSupply", BitmapFactory.decodeResource(resources, R.drawable.prop_freeze));
    }

    public static Bitmap get(Object object) {
        return SPRITES.get(object.getClass().getSimpleName());
    }

    public static synchronized Bitmap background(Resources resources, int id) {
        return BACKGROUNDS.computeIfAbsent(id, key -> BitmapFactory.decodeResource(resources, key));
    }
}
