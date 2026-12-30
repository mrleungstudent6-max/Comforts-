package com.modpackresolve.workshop.gui;

import com.modpackresolve.oldids.OldIds;
import java.util.Map;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.gui.screens.Screen;

/** Shows which renamed blocks and items are kept; there is nothing to set. */
final class OldWorldsScreen extends WorkScreen {

    OldWorldsScreen(Screen parent) {
        super(parent, "changefix.old_worlds");
    }

    @Override
    protected void build() {
        Rows list = new Rows(10, 58, width - 20, height - 88);
        list.empty = t("changefix.old_worlds_none");
        for (Map.Entry<String, Integer> mod : OldIds.summary().entrySet()) {
            Row row = new Row(mod.getKey());
            row.color = GREEN;
            row.icon = "minecraft:grass_block";
            row.detail = t("changefix.old_worlds_count", mod.getValue());
            list.rows.add(row);
        }
        lists.add(list);
        button(width / 2 - 50, height - 25, 100, "gui.done", this::onClose);
    }

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        int y = 24;
        for (String line : wrap(gfx, t("changefix.old_worlds_hint"), width - 30)) {
            gfx.centeredText(line, width / 2, y, GRAY, true);
            y += 10;
        }
    }
}
