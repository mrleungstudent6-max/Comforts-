package com.modpackresolve.workshop.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.gui.screens.Screen;

/** The pools and entries of one loot table. */
final class LootTableScreen extends WorkScreen {

    private final String table;
    private final Map<String, JsonObject> pools;
    private Rows list;

    LootTableScreen(Screen parent, String table) {
        super(parent, "changefix.loot");
        this.table = table;
        this.pools = WorkCompat.lootTable(table);
    }

    @Override
    protected void build() {
        int scroll = list == null ? 0 : list.scroll;
        list = new Rows(10, 36, width - 20, height - 66);
        list.scroll = scroll;
        list.empty = t("changefix.loot_empty");
        lists.add(list);
        fill();
        int w = Math.min(150, (width - 24) / 2);
        button(width / 2 - w - 2, height - 25, w, "changefix.loot_bonus", () -> Compat.setScreen(new LootEditScreen(this, table, "", null)));
        button(width / 2 + 2, height - 25, w, "gui.done", this::onClose);
    }

    @Override
    protected void drawTitle(Gfx gfx) {
        gfx.centeredText(LootScreen.name(table), width / 2, 9, GOLD, true);
        gfx.centeredText(fit(gfx, t("changefix.loot_hint"), width - 20), width / 2, 22, GRAY, true);
    }

    private void fill() {
        list.rows.clear();
        Set<String> shown = new HashSet<>();
        for (Map.Entry<String, JsonObject> pool : pools.entrySet()) {
            String name = pool.getKey();
            JsonObject bonus = Changes.named(name);
            if (bonus != null) {
                shown.add(Changes.string(bonus, "id"));
                added(bonus, 0);
                continue;
            }
            if (name.startsWith(Changes.PREFIX)) continue; // deleted, but not applied yet
            JsonObject json = pool.getValue();
            int[] rolls = range(json.get("rolls"));
            JsonObject changed = Changes.find(Changes.LOOT_ROLLS, "table", table, "pool", name);
            if (changed != null) rolls = new int[] {Changes.integer(changed, "min", 1), Changes.integer(changed, "max", 1)};
            Row row = new Row(t("changefix.group", list.rows.isEmpty() ? 1 : groups() + 1));
            row.color = GOLD;
            row.detail = rolls == null ? t("changefix.rolls_custom") : t("changefix.rolls", text(rolls));
            row.tooltip = t("changefix.rolls.tooltip");
            if (rolls != null) {
                int[] now = rolls;
                row.act("-", WHITE, () -> rolls(name, now, -1));
                row.act("+", WHITE, () -> rolls(name, now, 1));
            }
            row.act("changefix.add_item", GREEN, () -> Compat.setScreen(new LootEditScreen(this, table, name, null)));
            list.rows.add(row);
            JsonArray entries = json.has("entries") ? json.getAsJsonArray("entries") : new JsonArray();
            entries(name, entries, 10, total(name, entries), shown);
            for (JsonObject change : waiting(name, shown)) added(change, 10);
        }
        for (JsonObject change : waiting("", shown)) added(change, 0);
    }

    private int groups() {
        int count = 0;
        for (Row row : list.rows) if (row.color == GOLD) count++;
        return count;
    }

    /** Items that are added to the pool with the next "Apply". */
    private List<JsonObject> waiting(String pool, Set<String> shown) {
        List<JsonObject> found = new ArrayList<>();
        for (JsonObject change : Changes.all()) {
            if (Changes.string(change, "type").equals(Changes.LOOT_ADD) && Changes.string(change, "table").equals(table) && Changes.string(change, "pool").equals(pool)
                    && !shown.contains(Changes.string(change, "id"))) found.add(change);
        }
        return found;
    }

    private void added(JsonObject change, int indent) {
        String item = Changes.string(change, "item");
        int[] count = {Changes.integer(change, "min", 1), Changes.integer(change, "max", 1)};
        Row row = new Row(WorkCompat.name(item) + " x" + text(count));
        row.icon = item;
        row.indent = indent;
        row.color = Changes.enabled(change) ? GREEN : GRAY;
        String pool = Changes.string(change, "pool");
        row.detail = t("changefix.yours") + ", " + (pool.isEmpty() ? t("changefix.chance", percent(Changes.number(change, "chance", 100))) : t("changefix.weight", Changes.integer(change, "weight", 1)));
        row.act("changefix.edit", WHITE, () -> Compat.setScreen(new LootEditScreen(this, table, pool, change)));
        row.act("changefix.remove", RED, () -> {
            Changes.delete(change);
            fill();
        });
        list.rows.add(row);
    }

    private static int weight(JsonObject entry) {
        return entry.has("weight") && entry.get("weight").isJsonPrimitive() ? entry.get("weight").getAsInt() : 1;
    }

    private static String entryName(JsonObject entry) {
        return Changes.string(entry, "crafttweaker:name");
    }

    private int weight(String pool, JsonObject entry) {
        JsonObject own = Changes.named(entryName(entry));
        if (own != null) return Changes.integer(own, "weight", 1);
        if (removed(pool, entryName(entry)) != null || entryName(entry).startsWith(Changes.PREFIX)) return 0;
        JsonObject changed = Changes.find(Changes.LOOT_WEIGHT, "table", table, "pool", pool, "entry", entryName(entry));
        return changed == null ? weight(entry) : Changes.integer(changed, "weight", 1);
    }

    private int total(String pool, JsonArray entries) {
        int total = 0;
        Set<String> own = new HashSet<>();
        for (JsonElement element : entries) {
            total += weight(pool, element.getAsJsonObject());
            JsonObject change = Changes.named(entryName(element.getAsJsonObject()));
            if (change != null) own.add(Changes.string(change, "id"));
        }
        for (JsonObject change : waiting(pool, own)) total += Changes.integer(change, "weight", 1);
        return total;
    }

    private JsonObject removed(String pool, String entry) {
        return Changes.find(Changes.LOOT_REMOVE, "table", table, "pool", pool, "entry", entry);
    }

    private void entries(String pool, JsonArray entries, int indent, int total, Set<String> shown) {
        for (JsonElement element : entries) {
            JsonObject entry = element.getAsJsonObject();
            String name = entryName(entry);
            JsonObject own = Changes.named(name);
            if (own != null) {
                shown.add(Changes.string(own, "id"));
                added(own, indent);
                continue;
            }
            if (name.startsWith(Changes.PREFIX)) continue;
            String type = Changes.string(entry, "type").replace("minecraft:", "");
            boolean item = type.equals("item");
            String id = item ? entry.get("name").getAsString() : "";
            int[] count = item ? count(entry) : null;
            Row row = new Row(item ? WorkCompat.name(id) + (count == null ? "" : " x" + text(count)) : t("changefix.entry." + (type.equals("empty") || type.equals("loot_table") || type.equals("tag") ? type : "group"), name));
            row.icon = item ? id : type.equals("tag") && name.contains(":") ? (name.startsWith("#") ? name : "#" + name) : "";
            row.indent = indent;
            int weight = weight(pool, entry);
            row.detail = total > 0 ? t("changefix.weight", weight) + "  (" + percent(100.0 * weight / total) + ")" : "";
            JsonObject removal = removed(pool, name);
            if (removal != null) {
                row.color = RED;
                row.detail = t("changefix.will_remove");
                row.act("changefix.undo", GREEN, () -> {
                    Changes.delete(removal);
                    fill();
                });
            } else {
                if (total > 0) {
                    row.act("-", WHITE, () -> weight(pool, name, weight, -1));
                    row.act("+", WHITE, () -> weight(pool, name, weight, 1));
                }
                row.act("changefix.remove", RED, () -> {
                    JsonObject change = change(Changes.LOOT_REMOVE, pool);
                    change.addProperty("entry", name);
                    change.addProperty("item", id);
                    Changes.put(change);
                    fill();
                });
            }
            list.rows.add(row);
            if (entry.has("children")) entries(pool, entry.getAsJsonArray("children"), indent + 10, 0, shown);
        }
    }

    private JsonObject change(String type, String pool) {
        JsonObject change = Changes.create(type);
        change.addProperty("table", table);
        change.addProperty("pool", pool);
        return change;
    }

    private void weight(String pool, String entry, int now, int by) {
        JsonObject change = Changes.find(Changes.LOOT_WEIGHT, "table", table, "pool", pool, "entry", entry);
        if (change == null) {
            change = change(Changes.LOOT_WEIGHT, pool);
            change.addProperty("entry", entry);
        }
        change.addProperty("weight", Math.max(1, Math.min(100000, now + by * (Compat.isShiftDown() ? 10 : 1))));
        Changes.put(change);
        fill();
    }

    private void rolls(String pool, int[] now, int by) {
        JsonObject change = Changes.find(Changes.LOOT_ROLLS, "table", table, "pool", pool);
        if (change == null) change = change(Changes.LOOT_ROLLS, pool);
        // The smallest number first goes down with the largest
        int max = Math.max(0, Math.min(100, now[1] + by));
        int min = Math.max(0, Math.min(max, now[0] + (now[0] == now[1] ? by : 0)));
        change.addProperty("min", min);
        change.addProperty("max", max);
        Changes.put(change);
        fill();
    }

    static String percent(double value) {
        return (value >= 10 || value == Math.rint(value) ? String.valueOf(Math.round(value)) : String.format(java.util.Locale.ROOT, "%.1f", value)) + "%";
    }

    private static String text(int[] range) {
        return range[0] == range[1] ? String.valueOf(range[0]) : range[0] + "-" + range[1];
    }

    /** Smallest and largest number, or null when it is calculated in another way. */
    private static int[] range(JsonElement json) {
        if (json == null) return new int[] {1, 1};
        if (json.isJsonPrimitive()) return new int[] {(int) json.getAsDouble(), (int) json.getAsDouble()};
        if (!json.isJsonObject()) return null;
        JsonObject object = json.getAsJsonObject();
        if (object.has("value")) return range(object.get("value"));
        if (!object.has("min") || !object.has("max")) return null;
        int[] min = range(object.get("min")), max = range(object.get("max"));
        return min == null || max == null ? null : new int[] {min[0], max[1]};
    }

    private static int[] count(JsonObject entry) {
        for (String key : new String[] {"modifier", "modifiers", "functions"}) {
            if (!entry.has(key)) continue;
            JsonArray all = new JsonArray();
            if (entry.get(key).isJsonArray()) all = entry.getAsJsonArray(key);
            else all.add(entry.get(key));
            for (JsonElement element : all) {
                if (!element.isJsonObject()) continue;
                JsonObject function = element.getAsJsonObject();
                if ((Changes.string(function, "type") + Changes.string(function, "function")).equals("minecraft:set_count")) return range(function.get("count"));
            }
        }
        return null;
    }
}
