package com.modpackresolve.workshop.gui;

import com.modpackresolve.workshop.WorkCompat;
import java.util.List;
import lumien.custommainmenu.compat.Compat;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;

/** All loot tables of the world. */
final class LootScreen extends WorkScreen {

    private static final String[] KINDS = {"chests", "entities", "blocks", "other"};
    private final List<String> tables = WorkCompat.lootTables();
    private Rows list;
    private String search = "";
    private int kind;

    LootScreen(Screen parent) {
        super(parent, "changefix.loot");
    }

    @Override
    protected void build() {
        int w = (width - 20 - 12) / 4;
        for (int i = 0; i < KINDS.length; i++) {
            int index = i;
            button(10 + i * (w + 4), 23, w, "changefix.loot." + KINDS[i], () -> {
                kind = index;
                list.scroll = 0;
                fill();
            }).enabled(() -> kind != index);
        }
        TextFieldWidget box = WorkCompat.textBox(10, 47, width - 20, t("changefix.search_loot"), search, 60);
        box.setResponder(text -> {
            if (text.equals(search)) return;
            search = text;
            list.scroll = 0;
            fill();
        });
        addButton(box);
        int scroll = list == null ? 0 : list.scroll;
        list = new Rows(10, 69, width - 20, height - 99);
        list.scroll = scroll;
        list.empty = t("changefix.nothing_found");
        lists.add(list);
        fill();
        button(width / 2 - 50, height - 25, 100, "gui.done", this::onClose);
    }

    private void fill() {
        list.rows.clear();
        for (String table : tables) {
            String path = table.substring(table.indexOf(':') + 1);
            int group = path.startsWith("chests/") ? 0 : path.startsWith("entities/") ? 1 : path.startsWith("blocks/") ? 2 : 3;
            if (group != kind) continue;
            String name = name(table);
            if (!matches(search, table, name)) continue;
            Row row = new Row(name);
            row.detail = table;
            row.icon = icon(table);
            row.act("changefix.open", WHITE, () -> Compat.setScreen(new LootTableScreen(this, table)));
            list.rows.add(row);
        }
    }

    /** The translated name of the block or mob, or the readable path. */
    static String name(String table) {
        String namespace = table.substring(0, table.indexOf(':'));
        String path = table.substring(namespace.length() + 1);
        String last = path.substring(path.indexOf('/') + 1);
        String key = (path.startsWith("entities/") ? "entity." : path.startsWith("blocks/") ? "block." : "-") + namespace + "." + last.replace('/', '.');
        String translated = WorkCompat.translate(key);
        if (!translated.equals(key)) return translated;
        StringBuilder text = new StringBuilder();
        for (String word : last.replace('/', ' ').split("[_ ]+")) {
            if (word.isEmpty()) continue;
            text.append(text.length() == 0 ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return text.toString();
    }

    static String icon(String table) {
        String namespace = table.substring(0, table.indexOf(':') + 1);
        String path = table.substring(namespace.length());
        String last = path.substring(path.indexOf('/') + 1);
        String item = path.startsWith("entities/") ? namespace + last.split("/")[0] + "_spawn_egg" : path.startsWith("blocks/") ? namespace + last : "";
        if (!item.isEmpty() && !WorkCompat.stack(item).isEmpty()) return item;
        return path.startsWith("entities/") ? "minecraft:bone" : path.startsWith("blocks/") ? "minecraft:stone" : "minecraft:chest";
    }
}
