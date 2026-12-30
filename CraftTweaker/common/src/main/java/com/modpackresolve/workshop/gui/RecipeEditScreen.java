package com.modpackresolve.workshop.gui;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import java.util.Arrays;
import java.util.List;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** A crafting grid; items are clicked or dragged into it from the list of all items. */
final class RecipeEditScreen extends WorkScreen {

    private static final List<String> KINDS = Arrays.asList("shaped", "shapeless", "furnace", "blastFurnace", "smoker", "campfire", "stoneCutter");
    private static final String[] STATIONS = {"crafting_table", "crafting_table", "furnace", "blast_furnace", "smoker", "campfire", "stonecutter"};
    private static final double[] XP = {0, 0.1, 0.2, 0.35, 0.7, 1, 2};
    private static final int OUTPUT = 9;
    private static final int LEFT = 12;
    private static final int TOP = 50;

    private final JsonObject change;
    private final String[] slots = new String[10];
    private String kind = "shaped";
    private int count = 1;
    private double xp = 0.1;
    private int time = 200;
    private String held = "";
    private String pressedOn;
    private ItemPanel items;
    private String message = "";

    RecipeEditScreen(Screen parent, JsonObject change) {
        super(parent, change == null ? "changefix.new_recipe" : "changefix.edit_recipe");
        this.change = change == null ? Changes.create(Changes.RECIPE) : change;
        Arrays.fill(slots, "");
        if (change == null) return;
        kind = Changes.string(change, "kind");
        for (int i = 0; i < 9; i++) slots[i] = change.getAsJsonArray("grid").get(i).getAsString();
        slots[OUTPUT] = Changes.string(change, "output");
        count = Changes.integer(change, "count", 1);
        xp = Changes.number(change, "xp", 0.1);
        time = Changes.integer(change, "time", 200);
    }

    private boolean crafting() {
        return kind.equals("shaped") || kind.equals("shapeless");
    }

    private boolean cooking() {
        return !crafting() && !kind.equals("stoneCutter");
    }

    @Override
    protected void build() {
        button(LEFT, 24, 128, () -> t("changefix.kind." + kind), "changefix.kind.tooltip", () -> {
            kind = KINDS.get((KINDS.indexOf(kind) + 1) % KINDS.size());
            time = kind.equals("furnace") ? 200 : kind.equals("campfire") ? 600 : 100;
            rebuild();
        });
        int y = TOP + 62;
        button(LEFT, y, 20, () -> "-", "changefix.shift", () -> count = Math.max(1, count - (Compat.isShiftDown() ? 10 : 1)));
        button(LEFT + 108, y, 20, () -> "+", "changefix.shift", () -> count = Math.min(maxCount(), count + (Compat.isShiftDown() ? 10 : 1)));
        if (cooking()) {
            button(LEFT, y + 22, 20, () -> "-", "changefix.shift", () -> time = Math.max(20, time - (Compat.isShiftDown() ? 200 : 20)));
            button(LEFT + 108, y + 22, 20, () -> "+", "changefix.shift", () -> time = Math.min(72000, time + (Compat.isShiftDown() ? 200 : 20)));
            button(LEFT, y + 44, 128, () -> t("changefix.xp", xp), null, () -> {
                int i = 0;
                while (i < XP.length && XP[i] <= xp) i++;
                xp = XP[i % XP.length];
            });
        }
        int x = LEFT + 138;
        String search = items == null ? "" : items.search;
        boolean tags = items != null && items.tags;
        items = new ItemPanel(x, 46, width - x - 10, height - 78);
        items.tags = tags;
        items.find(search);
        EditBox box = WorkCompat.textBox(x, 25, width - x - 74, t("changefix.search_item"), search, 60);
        box.setResponder(text -> {
            if (!text.equals(items.search)) items.find(text);
        });
        addRenderableWidget(box);
        button(width - 70, 24, 60, () -> t(items.tags ? "changefix.tags" : "changefix.items"), "changefix.tags.tooltip", () -> {
            items.tags = !items.tags;
            items.find(items.search);
        });
        int third = Math.min(100, (width - 28) / 3);
        int left = width / 2 - third * 3 / 2 - 4;
        button(left, height - 26, third, "changefix.save", this::save);
        button(left + third + 4, height - 26, third, "changefix.clear", () -> {
            Arrays.fill(slots, "");
            held = "";
        });
        button(left + 2 * (third + 4), height - 26, third, "gui.cancel", this::onClose);
    }

    private int maxCount() {
        ItemStack stack = WorkCompat.stack(slots[OUTPUT]);
        return stack.isEmpty() ? 64 : stack.getMaxStackSize();
    }

    private void save() {
        boolean input = false;
        for (int i = 0; i < 9; i++) input |= !slots[i].isEmpty() && (crafting() || i == 4);
        if (!input || slots[OUTPUT].isEmpty()) {
            message = t(input ? "changefix.need_output" : "changefix.need_input");
            return;
        }
        JsonArray grid = new JsonArray();
        for (int i = 0; i < 9; i++) grid.add(crafting() || i == 4 ? slots[i] : "");
        change.addProperty("kind", kind);
        change.add("grid", grid);
        change.addProperty("output", slots[OUTPUT]);
        change.addProperty("count", Math.min(count, maxCount()));
        change.addProperty("xp", xp);
        change.addProperty("time", time);
        Changes.put(change);
        onClose();
    }

    private int slotX(int slot) {
        return slot == OUTPUT ? LEFT + 100 : LEFT + slot % 3 * 18;
    }

    private int slotY(int slot) {
        return slot == OUTPUT ? TOP + 18 : TOP + slot / 3 * 18;
    }

    private int slotAt(double x, double y) {
        for (int i = 0; i <= OUTPUT; i++) if (shown(i) && inside(x, y, slotX(i), slotY(i), 18, 18)) return i;
        return -1;
    }

    private boolean shown(int slot) {
        return crafting() || slot == 4 || slot == OUTPUT;
    }

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        int over = slotAt(mouseX, mouseY);
        panel(gfx, LEFT - 5, TOP - 5, 138, 64);
        for (int i = 0; i <= OUTPUT; i++) {
            if (!shown(i)) continue;
            slot(gfx, slotX(i), slotY(i), i == over);
            item(gfx, WorkCompat.icon(slots[i]), slotX(i) + 1, slotY(i) + 1);
        }
        item(gfx, WorkCompat.stack("minecraft:" + STATIONS[KINDS.indexOf(kind)]), LEFT + 70, TOP + 2);
        gfx.fill(LEFT + 62, TOP + 26, 24, 3, 0xFFAAAAAA);
        for (int i = 0; i < 6; i++) gfx.fill(LEFT + 86 + i, TOP + 22 + i, 1, 11 - 2 * i, 0xFFAAAAAA);
        int y = TOP + 68;
        count = Math.min(count, maxCount());
        gfx.centeredText(t("changefix.makes", count), LEFT + 64, y, WHITE, true);
        if (cooking()) gfx.centeredText(t("changefix.seconds", time / 20.0), LEFT + 64, y + 22, WHITE, true);
        items.draw(gfx, mouseX, mouseY);
        String hint = message.isEmpty() ? t(held.isEmpty() ? "changefix.pick_hint" : "changefix.place_hint") : message;
        int top = y + (cooking() ? 62 : 20);
        for (String line : wrap(gfx, hint, 130)) {
            if (top < height - 38) gfx.text(line, LEFT, top, message.isEmpty() ? GRAY : RED, true);
            top += 10;
        }
    }

    @Override
    protected String drawTop(Gfx gfx, int mouseX, int mouseY) {
        if (!held.isEmpty()) {
            item(gfx, WorkCompat.icon(held), mouseX - 8, mouseY - 8);
            return null;
        }
        int slot = slotAt(mouseX, mouseY);
        String id = slot >= 0 ? slots[slot] : items.at(mouseX, mouseY);
        return id == null || id.isEmpty() ? null : ItemPanel.describe(id);
    }

    private boolean put(int slot) {
        if (slot == OUTPUT && held.startsWith("#")) {
            message = t("changefix.no_tag_output");
            return false;
        }
        slots[slot] = held;
        message = "";
        return true;
    }

    @Override
    protected boolean pressed(double x, double y) {
        if (items.clickBar(x, y)) return true;
        String id = items.at(x, y);
        pressedOn = id;
        if (id != null) {
            held = id.equals(held) ? "" : id;
            message = "";
            return true;
        }
        int slot = slotAt(x, y);
        if (slot < 0) {
            held = "";
            return false;
        }
        if (held.isEmpty()) {
            // Take it out again, to move it
            held = slots[slot].contains(",") ? "" : slots[slot];
            slots[slot] = "";
            pressedOn = held;
        } else put(slot);
        return true;
    }

    @Override
    protected void released(double x, double y) {
        int slot = slotAt(x, y);
        // Dragged from the list or another slot; an item that was only clicked stays on the mouse for more slots
        if (pressedOn != null && !held.isEmpty() && slot >= 0 && slots[slot].isEmpty() && moved(x, y) && put(slot)) held = "";
        pressedOn = null;
    }

    private boolean moved(double x, double y) {
        return Math.abs(x - downX) + Math.abs(y - downY) > 6;
    }

    private double downX, downY;

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        downX = event.x();
        downY = event.y();
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected boolean rightPressed(double x, double y) {
        int slot = slotAt(x, y);
        if (slot >= 0) slots[slot] = "";
        else held = "";
        return true;
    }

    @Override
    protected boolean scrolled(double x, double y, int lines) {
        return items.scroll(x, y, lines);
    }
}
