package com.modpackresolve.workshop.gui;

import com.modpackresolve.workshop.WorkCompat;
import java.util.ArrayList;
import java.util.List;
import lumien.custommainmenu.compat.Gfx;

/** All items or tags of the game, with a search. */
final class ItemPanel {

    private static List<String> items;
    final int x, y, width, height;
    private final int columns, rows;
    private List<String> found = new ArrayList<>();
    private int scroll;
    boolean tags;
    String search = "";

    ItemPanel(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        columns = Math.max(1, (width - 10) / 18);
        rows = Math.max(1, (height - 4) / 18);
    }

    void find(String text) {
        search = text;
        if (items == null) items = WorkCompat.itemIds();
        found = new ArrayList<>();
        for (String id : tags ? WorkCompat.tagIds() : items) {
            if (WorkScreen.matches(text, id, tags ? "" : WorkCompat.name(id))) found.add(id);
        }
        scroll = 0;
    }

    private int lines() {
        return (found.size() + columns - 1) / columns;
    }

    void draw(Gfx gfx, int mouseX, int mouseY) {
        WorkScreen.panel(gfx, x, y, width, height);
        String over = at(mouseX, mouseY);
        for (int i = 0; i < columns * rows && i + scroll * columns < found.size(); i++) {
            int left = x + 3 + i % columns * 18, top = y + 2 + i / columns * 18;
            String id = found.get(i + scroll * columns);
            if (id.equals(over)) gfx.fill(left, top, 18, 18, 0x60FFFFFF);
            WorkScreen.item(gfx, WorkCompat.icon(id), left + 1, top + 1);
        }
        if (found.isEmpty()) gfx.centeredText(WorkScreen.t("changefix.nothing_found"), x + width / 2, y + height / 2 - 4, WorkScreen.GRAY, true);
        if (lines() > rows) {
            int size = Math.max(10, (height - 4) * rows / lines());
            gfx.fill(x + width - 5, y + 2 + (height - 4 - size) * scroll / (lines() - rows), 4, size, 0xFF8892B0);
        }
    }

    /** The item or #tag under the mouse, or null. */
    String at(double mouseX, double mouseY) {
        if (!WorkScreen.inside(mouseX, mouseY, x + 3, y + 2, columns * 18, rows * 18)) return null;
        int index = (int) (mouseX - x - 3) / 18 + ((int) (mouseY - y - 2) / 18 + scroll) * columns;
        return index < found.size() ? found.get(index) : null;
    }

    boolean scroll(double mouseX, double mouseY, int by) {
        if (!WorkScreen.inside(mouseX, mouseY, x, y, width, height)) return false;
        scroll = Math.max(0, Math.min(scroll + by * 2, lines() - rows));
        return true;
    }

    boolean clickBar(double mouseX, double mouseY) {
        if (lines() <= rows || !WorkScreen.inside(mouseX, mouseY, x + width - 6, y, 6, height)) return false;
        scroll = (int) ((mouseY - y) / height * (lines() - rows + 1));
        return true;
    }

    static String describe(String id) {
        String name = WorkCompat.name(id);
        return name.equals(id) ? id : name + "\n" + id;
    }
}
