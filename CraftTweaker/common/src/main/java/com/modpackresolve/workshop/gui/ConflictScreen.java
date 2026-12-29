package com.modpackresolve.workshop.gui;

import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import com.tmcrashes.TmCrashes;
import com.tmcrashes.client.ReportScreen;
import com.tmcrashes.core.Finding;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.MinecraftServer;

/** The recipe conflicts found by TmCrashes, with buttons to fix them. */
final class ConflictScreen extends WorkScreen {

    private final Map<String, WorkCompat.RecipeInfo> recipes = new HashMap<>();
    private Rows list;
    private boolean scanning = true;
    private int others;

    ConflictScreen(Screen parent) {
        super(parent, "changefix.conflicts");
        for (WorkCompat.RecipeInfo recipe : WorkCompat.recipes()) recipes.put(recipe.id, recipe);
        MinecraftServer server = WorkCompat.server();
        if (server == null) return;
        server.execute(() -> {
            try {
                TmCrashes.scan(server);
            } catch (Exception e) {
                TmCrashes.LOG.error("[TmCrashes] Scan failed", e);
            }
            scanning = false;
        });
    }

    @Override
    protected void build() {
        list = new Rows(10, 36, width - 20, height - 66);
        lists.add(list);
        shown = null;
        button(width / 2 - 122, height - 25, 120, "changefix.full_report", () -> Compat.setScreen(new ReportScreen(this)));
        button(width / 2 + 2, height - 25, 120, "gui.done", this::onClose);
    }

    private TmCrashes.Summary shown;

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        if (!scanning && shown != TmCrashes.last) {
            shown = TmCrashes.last;
            fill();
        }
        list.empty = t(scanning ? "changefix.scanning" : "changefix.no_conflicts");
        gfx.centeredText(fit(gfx, others > 0 ? t("changefix.other_conflicts", others) : t("changefix.conflicts_hint"), width - 20), width / 2, 22, others > 0 ? RED : GRAY, true);
    }

    private void fill() {
        list.rows.clear();
        others = 0;
        if (shown == null) return;
        for (Map.Entry<Finding.Severity, List<Finding>> group : shown.bySeverity().entrySet()) {
            for (Finding finding : group.getValue()) {
                if (group.getKey() == Finding.Severity.INFORMATION) continue; // these never block each other
                String[] pair = finding.subject().split("  <->  ");
                if (!finding.category().startsWith("Recipe") || pair.length != 2) {
                    if (group.getKey() == Finding.Severity.CONFIRMED || group.getKey() == Finding.Severity.HIGH_RISK) others++;
                    continue;
                }
                add(finding, pair[0], pair[1]);
            }
        }
    }

    private void add(Finding finding, String first, String second) {
        WorkCompat.RecipeInfo a = recipes.get(first), b = recipes.get(second);
        String nameA = a == null || a.output.isEmpty() ? first : WorkCompat.name(a.output);
        String nameB = b == null || b.output.isEmpty() ? second : WorkCompat.name(b.output);
        Row row = new Row(nameA + "  <->  " + nameB);
        row.icon = a == null ? "" : a.output;
        row.detail = first + "  <->  " + second;
        row.tooltip = finding.reason() + "\n" + first + "\n" + second;
        JsonObject removal = Changes.find(Changes.RECIPE_REMOVE, "recipe", first);
        if (removal == null) removal = Changes.find(Changes.RECIPE_REMOVE, "recipe", second);
        JsonObject replaced = Changes.find(Changes.RECIPE, "replaces", second);
        if (replaced == null) replaced = Changes.find(Changes.RECIPE, "replaces", first);
        for (String id : new String[] {first, second}) {
            if (own(id) == null || Changes.enabled(own(id))) continue;
            row.color = GREEN;
            row.detail = t("changefix.will_fix");
            row.act("changefix.undo", GREEN, () -> {
                Changes.toggle(own(id));
                fill();
            });
            list.rows.add(row);
            return;
        }
        JsonObject fix = removal != null ? removal : replaced;
        if (fix != null) {
            row.color = GREEN;
            row.detail = t("changefix.will_fix");
            row.act("changefix.undo", GREEN, () -> {
                Changes.delete(fix);
                fill();
            });
        } else {
            row.act("changefix.keep_first", WHITE, () -> remove(b, second));
            row.act("changefix.keep_second", WHITE, () -> remove(a, first));
            // Change the one that can be changed, best the second
            JsonObject own = own(second) != null ? own(second) : own(first);
            JsonObject copy = own != null ? own : copy(b);
            if (copy == null) copy = copy(a);
            JsonObject edited = copy;
            if (copy != null) row.act("changefix.edit", GOLD, () -> Compat.setScreen(new RecipeEditScreen(this, edited)));
        }
        list.rows.add(row);
    }

    /** The change that made this recipe, or null. */
    private static JsonObject own(String id) {
        return id.startsWith("crafttweaker:" + Changes.PREFIX) ? Changes.named(id) : null;
    }

    private static JsonObject copy(WorkCompat.RecipeInfo recipe) {
        if (recipe == null) return null;
        JsonObject copy = Changes.create(Changes.RECIPE);
        copy.addProperty("replaces", recipe.id);
        return WorkCompat.copyRecipe(recipe, copy) ? copy : null;
    }

    private void remove(WorkCompat.RecipeInfo recipe, String id) {
        if (own(id) != null) { // switched off instead of removed again
            Changes.toggle(own(id));
            fill();
            return;
        }
        JsonObject change = Changes.create(Changes.RECIPE_REMOVE);
        change.addProperty("recipe", id);
        change.addProperty("item", recipe == null ? "" : recipe.output);
        Changes.put(change);
        fill();
    }
}
