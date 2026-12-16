package edu.hitsz.application;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.SQLException;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

import edu.hitsz.aircraftwar.R;

public final class SupplyShopActivity extends Activity {
    private record Product(TextView quantity, Button buy, Button equip) {}

    private final Map<SupplyShop.Item, Product> products = new EnumMap<>(SupplyShop.Item.class);
    private TextView balance;
    private SupplyShop.Stock stock;
    private boolean busy;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_supply_shop);
        balance = findViewById(R.id.shop_balance);
        findViewById(R.id.shop_back).setOnClickListener(view -> finish());
        LinearLayout list = findViewById(R.id.shop_products);
        for (SupplyShop.Item item : SupplyShop.Item.values()) {
            View row = getLayoutInflater().inflate(R.layout.row_supply_shop, list, false);
            TextView title = row.findViewById(R.id.shop_title);
            TextView description = row.findViewById(R.id.shop_description);
            ImageView icon = row.findViewById(R.id.shop_icon);
            Product product = new Product(row.findViewById(R.id.shop_quantity),
                    row.findViewById(R.id.shop_buy), row.findViewById(R.id.shop_equip));
            title.setText(item.title);
            description.setText(item.description);
            icon.setImageResource(item.icon);
            product.buy().setText(getString(R.string.shop_purchase, item.price));
            product.buy().setOnClickListener(view -> confirmPurchase(item));
            product.equip().setOnClickListener(view -> {
                SupplyShop.Item chosen = stock.equipped() == item ? null : item;
                refresh(shop -> {
                    shop.equip(chosen);
                    return null;
                });
            });
            products.put(item, product);
            list.addView(row);
        }
        refresh(shop -> null);
    }

    private void confirmPurchase(SupplyShop.Item item) {
        new AlertDialog.Builder(this)
                .setTitle(item.title)
                .setMessage(getString(R.string.shop_buy_confirm, item.price, getString(item.title)))
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.shop_confirm, (dialog, button) ->
                        refresh(shop -> shop.buy(item)
                                ? getString(R.string.shop_purchased, getString(item.title))
                                : getString(R.string.shop_insufficient)))
                .show();
    }

    private void refresh(Function<SupplyShop, String> action) {
        if (busy) return;
        busy = true;
        render();
        var context = getApplicationContext();
        MatchHistory.IO.execute(() -> {
            try (MatchHistory history = new MatchHistory(context)) {
                SupplyShop shop = new SupplyShop(history);
                String message = action.apply(shop);
                SupplyShop.Stock updated = shop.stock();
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    busy = false;
                    stock = updated;
                    render();
                    if (message != null) Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                });
            } catch (SQLException e) {
                Log.e("SupplyShopActivity", "Cannot access supply shop", e);
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) return;
                    busy = false;
                    render();
                    if (stock == null) balance.setText(R.string.shop_failed);
                    else Toast.makeText(this, R.string.shop_failed, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void render() {
        if (stock != null) balance.setText(getString(R.string.shop_coins, stock.coins()));
        for (var entry : products.entrySet()) {
            SupplyShop.Item item = entry.getKey();
            Product product = entry.getValue();
            int count = stock == null ? 0 : stock.quantities().getOrDefault(item, 0);
            boolean equipped = stock != null && stock.equipped() == item;
            product.quantity().setText(equipped
                    ? getString(R.string.shop_owned, count) + "  ·  " + getString(R.string.shop_equipped)
                    : getString(R.string.shop_owned, count));
            product.buy().setEnabled(!busy && stock != null && stock.coins() >= item.price);
            product.equip().setEnabled(!busy && count > 0);
            product.equip().setText(equipped ? R.string.shop_unequip : R.string.shop_equip);
        }
    }
}
