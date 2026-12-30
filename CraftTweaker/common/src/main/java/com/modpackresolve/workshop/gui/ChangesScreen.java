package com.modpackresolve.workshop.gui;

import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import java.nio.file.Files;
import java.util.List;
import lumien.custommainmenu.compat.Compat;
import net.minecraft.client.gui.screens.Screen;

/** Everything that was changed, to switch off or delete. */
final class ChangesScreen extends WorkScreen {

    private Rows list;

    ChangesScreen(Screen parent) {
        super(parent, "changefix.changes");
    }

    @Override
    protected void build() {
        int scroll = list == null ? 0 : list.scroll;
        list = new Rows(10, 24, width - 20, height - 54);
        list.scroll = scroll;
        list.empty = t("changefix.no_changes");
        lists.add(list);
        fill();
        button(width / 2 - 122, height - 25, 120, "changefix.scripts_folder", () -> {
            Changes.writeScripts();
            java.nio.file.Path folder = WorkCompat.scriptsDir().resolve("change_and_fix");
            Compat.openFolder((Files.isDirectory(folder) ? folder : WorkCompat.scriptsDir()).toFile());
        });
        button(width / 2 + 2, height - 25, 120, "gui.done", this::onClose);
    }

    private void fill() {
        list.rows.clear();
        List<JsonObject> all = Changes.all();
        for (int i = all.size() - 1; i >= 0; i--) {
            JsonObject change = all.get(i);
            Row row = describe(change);
            boolean on = Changes.enabled(change);
            String missing = Changes.missing(change);
            if (missing != null) {
                row.color = RED;
                row.detail = t("changefix.missing", missing);
            }
            if (!on) row.color = GRAY;
            if (Changes.string(change, "type").equals(Changes.RECIPE)) row.act("changefix.edit", WHITE, () -> Compat.setScreen(new RecipeEditScreen(this, change)));
            row.act(on ? "options.on" : "options.off", on ? GREEN : GRAY, () -> {
                Changes.toggle(change);
                fill();
            });
            row.act("changefix.delete", RED, () -> {
                Changes.delete(change);
                fill();
            });
            list.rows.add(row);
        }
    }

    private static Row describe(JsonObject change) {
        String type = Changes.string(change, "type");
        String table = type.startsWith("loot_") ? LootScreen.name(Changes.string(change, "table")) : "";
        String item = Changes.string(change, "item");
        Row row;
        switch (type) {
            case Changes.RECIPE: {
                item = Changes.string(change, "output");
                String replaces = Changes.string(change, "replaces");
                row = new Row(t(replaces.isEmpty() ? "changefix.did.recipe" : "changefix.did.recipe_change", WorkCompat.name(item)));
                row.detail = t("changefix.kind." + Changes.string(change, "kind")) + (replaces.isEmpty() ? "" : "  " + replaces);
                break;
            }
            case Changes.RECIPE_REMOVE:
                row = new Row(t("changefix.did.recipe_remove", item.isEmpty() ? Changes.string(change, "recipe") : WorkCompat.name(item)));
                row.detail = Changes.string(change, "recipe");
                break;
            case Changes.LOOT_ADD:
                row = new Row(t("changefix.did.loot_add", WorkCompat.name(item)));
                row.detail = table;
                break;
            case Changes.LOOT_REMOVE:
                row = new Row(t("changefix.did.loot_remove", item.isEmpty() ? Changes.string(change, "entry") : WorkCompat.name(item)));
                row.detail = table;
                break;
            case Changes.LOOT_WEIGHT:
                item = Changes.string(change, "entry");
                row = new Row(t("changefix.did.loot_weight", WorkCompat.name(item), Changes.integer(change, "weight", 1)));
                row.detail = table;
                break;
            default:
                row = new Row(t("changefix.did.loot_rolls", Changes.integer(change, "min", 1) + "-" + Changes.integer(change, "max", 1)));
                row.detail = table;
                item = "minecraft:chest";
        }
        row.icon = item.contains(":") ? item.split("#")[0] : "minecraft:chest";
        return row;
    }
}
