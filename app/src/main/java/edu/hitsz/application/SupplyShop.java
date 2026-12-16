package edu.hitsz.application;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.EnumMap;
import java.util.Map;

import edu.hitsz.aircraft.HeroAircraft;
import edu.hitsz.aircraftwar.R;

final class SupplyShop {
    enum Item {
        SCATTER(30, R.string.shop_scatter, R.string.shop_scatter_info, R.drawable.prop_bullet),
        RING(45, R.string.shop_ring, R.string.shop_ring_info, R.drawable.prop_bullet_plus);

        final int price;
        final int title;
        final int description;
        final int icon;

        Item(int price, int title, int description, int icon) {
            this.price = price;
            this.title = title;
            this.description = description;
            this.icon = icon;
        }

        void apply(HeroAircraft hero) {
            switch (this) {
                case SCATTER -> hero.setScatterStrategy();
                case RING -> hero.setRingStrategy();
            }
        }
    }

    record Stock(long coins, Item equipped, Map<Item, Integer> quantities) {}

    private final MatchHistory history;

    SupplyShop(MatchHistory history) {
        this.history = history;
    }

    static void createTables(SQLiteDatabase db) {
        db.execSQL("""
                CREATE TABLE shop_wallet (
                    id INTEGER PRIMARY KEY CHECK (id = 1),
                    coins INTEGER NOT NULL CHECK (coins >= 0),
                    equipped TEXT
                )
                """);
        db.execSQL("INSERT INTO shop_wallet (id, coins) VALUES (1, 60)");
        db.execSQL("""
                CREATE TABLE shop_inventory (
                    item TEXT PRIMARY KEY NOT NULL,
                    quantity INTEGER NOT NULL CHECK (quantity >= 0)
                )
                """);
        db.execSQL("""
                CREATE TABLE shop_used (
                    round_id TEXT PRIMARY KEY NOT NULL,
                    item TEXT NOT NULL
                )
                """);
    }

    static int reward(int score) {
        return 20 + Math.max(0, score) / 10;
    }

    static void credit(SQLiteDatabase db, int score) {
        db.execSQL("UPDATE shop_wallet SET coins = coins + ? WHERE id = 1",
                new Object[]{reward(score)});
    }

    Stock stock() {
        SQLiteDatabase db = history.getReadableDatabase();
        Map<Item, Integer> quantities = new EnumMap<>(Item.class);
        try (Cursor rows = db.rawQuery("SELECT item, quantity FROM shop_inventory", null)) {
            while (rows.moveToNext()) {
                quantities.put(Item.valueOf(rows.getString(0)), rows.getInt(1));
            }
        }
        try (Cursor row = db.rawQuery("SELECT coins, equipped FROM shop_wallet WHERE id = 1", null)) {
            row.moveToFirst();
            return new Stock(row.getLong(0), row.isNull(1) ? null : Item.valueOf(row.getString(1)), quantities);
        }
    }

    boolean buy(Item item) {
        SQLiteDatabase db = history.getWritableDatabase();
        db.beginTransaction();
        try {
            try (var debit = db.compileStatement("""
                    UPDATE shop_wallet SET coins = coins - ? WHERE id = 1 AND coins >= ?
                    """)) {
                debit.bindLong(1, item.price);
                debit.bindLong(2, item.price);
                if (debit.executeUpdateDelete() == 0) return false;
            }
            ContentValues inventory = new ContentValues();
            inventory.put("item", item.name());
            inventory.put("quantity", 0);
            db.insertWithOnConflict("shop_inventory", null, inventory, SQLiteDatabase.CONFLICT_IGNORE);
            db.execSQL("UPDATE shop_inventory SET quantity = quantity + 1 WHERE item = ?",
                    new Object[]{item.name()});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    void equip(Item item) {
        ContentValues values = new ContentValues();
        if (item == null) {
            values.putNull("equipped");
            history.getWritableDatabase().update("shop_wallet", values, "id = 1", null);
            return;
        }
        values.put("equipped", item.name());
        history.getWritableDatabase().update("shop_wallet", values, """
                id = 1 AND EXISTS (SELECT 1 FROM shop_inventory WHERE item = ? AND quantity > 0)
                """, new String[]{item.name()});
    }

    Item takeForRound(String roundId) {
        SQLiteDatabase db = history.getWritableDatabase();
        db.beginTransaction();
        try {
            try (Cursor row = db.rawQuery("SELECT item FROM shop_used WHERE round_id = ?", new String[]{roundId})) {
                if (row.moveToFirst()) {
                    db.setTransactionSuccessful();
                    return Item.valueOf(row.getString(0));
                }
            }
            Item item;
            try (Cursor row = db.rawQuery("SELECT equipped FROM shop_wallet WHERE id = 1", null)) {
                row.moveToFirst();
                item = row.isNull(0) ? null : Item.valueOf(row.getString(0));
            }
            if (item != null) {
                db.execSQL("UPDATE shop_inventory SET quantity = quantity - 1 WHERE item = ? AND quantity > 0",
                        new Object[]{item.name()});
                ContentValues used = new ContentValues();
                used.put("round_id", roundId);
                used.put("item", item.name());
                db.insertOrThrow("shop_used", null, used);
                equip(null);
            }
            db.setTransactionSuccessful();
            return item;
        } finally {
            db.endTransaction();
        }
    }
}
