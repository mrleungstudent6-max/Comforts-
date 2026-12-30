package com.modpackresolve.workshop.gui;

import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lumien.custommainmenu.compat.Compat;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;

/** All recipes of the world, to change or remove. */
final class RecipesScreen extends WorkScreen {

    private final List<WorkCompat.RecipeInfo> recipes = WorkCompat.recipes();
    private Rows list;
    private String search = "";

    RecipesScreen(Screen parent) {
        super(parent, "changefix.recipes");
    }

    @Override
    protected void build() {
        TextFieldWidget box = WorkCompat.textBox(10, 24, width - 130, t("changefix.search_recipe"), search, 60);
        box.setResponder(text -> {
            if (text.equals(search)) return;
            search = text;
            list.scroll = 0;
            fill();
        });
        addButton(box);
        button(width - 114, 23, 104, "changefix.new_recipe", () -> Compat.setScreen(new RecipeEditScreen(this, null)));
        int scroll = list == null ? 0 : list.scroll;
        list = new Rows(10, 48, width - 20, height - 78);
        list.scroll = scroll;
        list.empty = t("changefix.nothing_found");
        lists.add(list);
        fill();
        button(width / 2 - 50, height - 25, 100, "gui.done", this::onClose);
    }

    private void fill() {
        list.rows.clear();
        Set<String> ids = new HashSet<>();
        for (WorkCompat.RecipeInfo recipe : recipes) ids.add(recipe.id);
        for (JsonObject change : Changes.all()) {
            String output = Changes.string(change, "output");
            String replaces = Changes.string(change, "replaces");
            if (!Changes.string(change, "type").equals(Changes.RECIPE) || ids.contains(replaces) || !matches(search, output, WorkCompat.name(output))) continue;
            int count = Changes.integer(change, "count", 1);
            Row row = new Row((count > 1 ? count + "x " : "") + WorkCompat.name(output));
            row.icon = output;
            row.color = Changes.enabled(change) ? GREEN : GRAY;
            row.detail = t(replaces.isEmpty() ? "changefix.yours" : "changefix.will_change") + "  (" + t("changefix.kind." + Changes.string(change, "kind")) + ")";
            row.act("changefix.edit", WHITE, () -> Compat.setScreen(new RecipeEditScreen(this, change)));
            row.act(replaces.isEmpty() ? "changefix.remove" : "changefix.undo", replaces.isEmpty() ? RED : GREEN, () -> {
                Changes.delete(change);
                fill();
            });
            list.rows.add(row);
        }
        for (WorkCompat.RecipeInfo recipe : recipes) {
            String name = recipe.output.isEmpty() ? recipe.id : WorkCompat.name(recipe.output);
            if (recipe.id.contains(Changes.PREFIX) || !matches(search, recipe.id, name)) continue;
            Row row = new Row((recipe.count > 1 ? recipe.count + "x " : "") + name);
            row.icon = recipe.output;
            row.detail = recipe.id + "  (" + recipe.type.replace("minecraft:", "") + ")";
            JsonObject removal = Changes.find(Changes.RECIPE_REMOVE, "recipe", recipe.id);
            JsonObject replacement = Changes.find(Changes.RECIPE, "replaces", recipe.id);
            if (removal != null || replacement != null) {
                row.color = removal != null ? RED : GREEN;
                row.detail = t(removal != null ? "changefix.will_remove" : "changefix.will_change");
                if (replacement != null && removal == null) { // what it makes after Apply
                    row.icon = Changes.string(replacement, "output");
                    int count = Changes.integer(replacement, "count", 1);
                    row.title = (count > 1 ? count + "x " : "") + WorkCompat.name(row.icon);
                }
                if (replacement != null) row.act("changefix.edit", WHITE, () -> Compat.setScreen(new RecipeEditScreen(this, replacement)));
                row.act("changefix.undo", GREEN, () -> {
                    if (removal != null) Changes.delete(removal);
                    if (replacement != null) Changes.delete(replacement);
                    fill();
                });
            } else {
                JsonObject copy = Changes.create(Changes.RECIPE);
                copy.addProperty("replaces", recipe.id);
                if (WorkCompat.copyRecipe(recipe, copy)) row.act("changefix.edit", WHITE, () -> Compat.setScreen(new RecipeEditScreen(this, copy)));
                row.act("changefix.remove", RED, () -> {
                    JsonObject change = Changes.create(Changes.RECIPE_REMOVE);
                    change.addProperty("recipe", recipe.id);
                    change.addProperty("item", recipe.output);
                    Changes.put(change);
                    fill();
                });
            }
            list.rows.add(row);
        }
    }
}
