package com.modpackresolve.workshop.gui;

import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import java.util.function.IntConsumer;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;

/** Chooses an item that is added to a loot table, how many, and how often. */
final class LootEditScreen extends WorkScreen {

    private static final int LEFT = 12;
    private final String table;
    private final String pool;
    private final JsonObject change;
    private String item = "";
    private int min = 1;
    private int max = 1;
    private int weight = 10;
    private int chance = 100;
    private ItemPanel items;
    private String message = "";

    LootEditScreen(Screen parent, String table, String pool, JsonObject change) {
        super(parent, pool.isEmpty() ? "changefix.loot_bonus" : "changefix.add_item");
        this.table = table;
        this.pool = pool;
        this.change = change == null ? Changes.create(Changes.LOOT_ADD) : change;
        if (change == null) return;
        item = Changes.string(change, "item");
        min = Changes.integer(change, "min", 1);
        max = Changes.integer(change, "max", 1);
        weight = Changes.integer(change, "weight", 10);
        chance = (int) Changes.number(change, "chance", 100);
    }

    @Override
    protected void build() {
        numbers(74, by -> {
            min = clamp(min + by, 1, 64);
            max = Math.max(min, max);
        });
        numbers(96, by -> {
            max = clamp(max + by, 1, 64);
            min = Math.min(min, max);
        });
        numbers(118, by -> {
            if (pool.isEmpty()) chance = clamp(chance + by, 1, 100);
            else weight = clamp(weight + by, 1, 100000);
        });
        int x = LEFT + 138;
        String search = items == null ? "" : items.search;
        items = new ItemPanel(x, 46, width - x - 10, height - 78);
        items.find(search);
        TextFieldWidget box = WorkCompat.textBox(x, 25, width - x - 10, t("changefix.search_item"), search, 60);
        box.setResponder(text -> {
            if (!text.equals(items.search)) items.find(text);
        });
        addButton(box);
        button(width / 2 - 102, height - 26, 100, "changefix.save", this::save);
        button(width / 2 + 2, height - 26, 100, "gui.cancel", this::onClose);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private void numbers(int y, IntConsumer change) {
        button(LEFT, y, 20, () -> "-", "changefix.shift", () -> change.accept(Compat.isShiftDown() ? -10 : -1));
        button(LEFT + 108, y, 20, () -> "+", "changefix.shift", () -> change.accept(Compat.isShiftDown() ? 10 : 1));
    }

    private void save() {
        if (item.isEmpty()) {
            message = t("changefix.need_item");
            return;
        }
        change.addProperty("table", table);
        change.addProperty("pool", pool);
        change.addProperty("item", item);
        change.addProperty("min", min);
        change.addProperty("max", max);
        if (pool.isEmpty()) change.addProperty("chance", chance);
        else change.addProperty("weight", weight);
        Changes.put(change);
        onClose();
    }

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        gfx.text(fit(gfx, LootScreen.name(table), 130), LEFT, 27, GRAY, true);
        slot(gfx, LEFT, 44, false);
        item(gfx, WorkCompat.stack(item), LEFT + 1, 45);
        gfx.text(fit(gfx, item.isEmpty() ? t("changefix.choose_item") : WorkCompat.name(item), 106), LEFT + 24, 49, WHITE, true);
        gfx.centeredText(t("changefix.at_least", min), LEFT + 64, 80, WHITE, true);
        gfx.centeredText(t("changefix.at_most", max), LEFT + 64, 102, WHITE, true);
        gfx.centeredText(pool.isEmpty() ? t("changefix.chance", chance + "%") : t("changefix.weight", weight), LEFT + 64, 124, WHITE, true);
        int y = 144;
        for (String line : wrap(gfx, message.isEmpty() ? t(pool.isEmpty() ? "changefix.chance_hint" : "changefix.weight_hint") : message, 130)) {
            if (y < height - 38) gfx.text(line, LEFT, y, message.isEmpty() ? GRAY : RED, true);
            y += 10;
        }
        items.draw(gfx, mouseX, mouseY);
    }

    @Override
    protected String drawTop(Gfx gfx, int mouseX, int mouseY) {
        String id = items.at(mouseX, mouseY);
        return id == null ? null : ItemPanel.describe(id);
    }

    @Override
    protected boolean pressed(double x, double y) {
        if (items.clickBar(x, y)) return true;
        String id = items.at(x, y);
        if (id == null) return false;
        item = id;
        message = "";
        return true;
    }

    @Override
    protected boolean scrolled(double x, double y, int lines) {
        return items.scroll(x, y, lines);
    }
}
