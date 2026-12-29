package com.modpackresolve.workshop.gui;

import com.modpackresolve.workshop.Changes;
import com.modpackresolve.workshop.WorkCompat;
import com.modpackresolve.workshop.Workshop;
import com.tmcrashes.client.ReportScreen;
import java.util.function.Function;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.Options;
import net.minecraft.client.gui.screens.Screen;

/** The start of the workshop: one button for each of the five features. */
public final class HubScreen extends WorkScreen {

    public HubScreen(Screen parent) {
        super(parent, "changefix.hub");
    }

    @Override
    protected void build() {
        int w = Math.min(190, (width - 30) / 2);
        int left = width / 2 - w - 4, right = width / 2 + 4;
        int step = height < 250 ? 29 : 33;
        int y = 36;
        feature(left, y, w, "recipes", "minecraft:crafting_table", RecipesScreen::new);
        feature(right, y, w, "loot", "minecraft:chest", LootScreen::new);
        feature(left, y + step, w, "conflicts", "minecraft:spyglass", ConflictScreen::new);
        feature(right, y + step, w, "menu", "minecraft:painting", MenuEditScreen::new);
        feature(left, y + 2 * step, w, "old_worlds", "minecraft:mossy_cobblestone", OldWorldsScreen::new);
        feature(right, y + 2 * step, w, "tmcrashes", "minecraft:tnt", ReportScreen::new);
        button(left, y + 3 * step, w * 2 + 8, () -> t("changefix.changes") + " (" + Changes.all().size() + ")", "changefix.changes.tooltip", () -> Compat.setScreen(new ChangesScreen(this)))
                .icon("minecraft:writable_book", 26);
        int bottom = height - 50;
        button(left, bottom, w * 2 + 8, () -> Changes.unapplied() ? "\u00a7a" + t("changefix.apply") : t("changefix.apply_none"), "changefix.apply.tooltip",
                () -> Workshop.apply(() -> {})).enabled(() -> !Workshop.applying());
        int third = (w * 2 + 8 - 8) / 3;
        button(left, height - 26, third, "changefix.test", () -> Compat.setScreen(null)).enabled(() -> !Workshop.applying());
        button(left + third + 4, height - 26, third, () -> t("changefix.title_button") + ": " + t(Options.WORKSHOP_BUTTON.get() ? "options.on" : "options.off"), "changefix.title_button.tooltip", () -> {
            Options.WORKSHOP_BUTTON.toggle();
            Options.save();
        });
        button(left + 2 * (third + 4), height - 26, third, "changefix.exit", WorkCompat::leaveWorld).enabled(() -> !Workshop.applying());
    }

    private void feature(int x, int y, int w, String key, String icon, Function<Screen, Screen> screen) {
        button(x, y, w, "changefix." + key, () -> Compat.setScreen(screen.apply(this))).icon(icon, 26).enabled(() -> !Workshop.applying());
    }

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        gfx.centeredText(t("changefix.hub.hint"), width / 2, 21, GRAY, true);
        if (Workshop.status().isEmpty()) return;
        boolean bad = !Workshop.errors().isEmpty();
        gfx.centeredText(t(Workshop.status(), Workshop.errors().size()), width / 2, height - 62, Workshop.applying() ? WHITE : bad ? RED : GREEN, true);
    }

    @Override
    protected String drawTop(Gfx gfx, int mouseX, int mouseY) {
        if (Workshop.errors().isEmpty() || !inside(mouseX, mouseY, 0, height - 66, width, 14)) return null;
        return String.join("\n", Workshop.errors().subList(0, Math.min(5, Workshop.errors().size())));
    }
}
