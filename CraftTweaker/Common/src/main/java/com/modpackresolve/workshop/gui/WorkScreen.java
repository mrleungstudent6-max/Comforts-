package com.modpackresolve.workshop.gui;

import com.modpackresolve.workshop.WorkCompat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import lumien.custommainmenu.compat.BaseButton;
import lumien.custommainmenu.compat.BaseScreen;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

/** Base of all screens of the workshop: buttons with tooltips, lists, items, and the mouse. */
abstract class WorkScreen extends BaseScreen {

    static final int GOLD = 0xFFFFD666;
    static final int WHITE = 0xFFFFFFFF;
    static final int GRAY = 0xFFA0A6B8;
    static final int GREEN = 0xFF78E182;
    static final int RED = 0xFFFF7064;
    private static final int PANEL = 0xD0101828;

    protected final Screen parent;
    private final String titleKey;
    private final List<Btn> buttons = new ArrayList<>();
    protected final List<Rows> lists = new ArrayList<>();

    WorkScreen(Screen parent, String titleKey) {
        super(t(titleKey));
        this.parent = parent;
        this.titleKey = titleKey;
    }

    static String t(String key, Object... values) {
        String text = WorkCompat.translate(key);
        for (Object value : values) text = text.replaceFirst("%s", java.util.regex.Matcher.quoteReplacement(String.valueOf(value)));
        return text;
    }

    /** Creates the widgets; called again when the window changes. */
    protected abstract void build();

    @Override
    protected void init() {
        buttons.clear();
        lists.clear();
        build();
    }

    protected void rebuild() {
        clearWidgets();
        init();
    }

    @Override
    public void onClose() {
        Compat.setScreen(parent);
    }

    // Buttons

    protected Btn button(int x, int y, int width, String key, Runnable action) {
        return button(x, y, width, () -> t(key), key + ".tooltip", action);
    }

    protected Btn button(int x, int y, int width, Supplier<String> text, String tooltip, Runnable action) {
        Btn button = new Btn(x, y, width, text, tooltip, action);
        buttons.add(button);
        addButton(button);
        return button;
    }

    static final class Btn extends BaseButton {
        private final Supplier<String> text;
        private final String tooltip;
        private final Runnable action;
        private BooleanSupplier enabled = () -> true;
        private ItemStack icon = ItemStack.EMPTY;

        Btn(int x, int y, int width, Supplier<String> text, String tooltip, Runnable action) {
            super(x, y, width, 20, text.get());
            this.text = text;
            this.tooltip = tooltip;
            this.action = action;
        }

        Btn enabled(BooleanSupplier condition) {
            enabled = condition;
            active = condition.getAsBoolean();
            return this;
        }

        Btn icon(String item, int height) {
            icon = WorkCompat.stack(item);
            this.height = height;
            return this;
        }

        @Override
        protected void press() {
            action.run();
            setMessage(Compat.literal(text.get()));
        }

        @Override
        protected void draw(Gfx gfx, int x, int y, boolean hovered) {
            active = enabled.getAsBoolean();
            gfx.button(x, y, width, height, active, hovered && active);
            int left = x;
            if (!icon.isEmpty()) {
                item(gfx, icon, x + 6, y + (height - 16) / 2);
                left += 20;
            }
            String label = fit(gfx, text.get(), x + width - left - 6);
            gfx.centeredText(label, left + (x + width - left) / 2, y + (height - 8) / 2, !active ? 0xA0A0A0 : hovered ? 0xFFFFA0 : 0xFFFFFF, true);
        }
    }

    // Drawing

    static String fit(Gfx gfx, String text, int width) {
        if (gfx.textWidth(text) <= width) return text;
        int length = text.length();
        while (length > 0 && gfx.textWidth(text.substring(0, length) + "...") > width) length--;
        return text.substring(0, length) + "...";
    }

    static List<String> wrap(Gfx gfx, String text, int width) {
        List<String> lines = new ArrayList<>();
        for (String paragraph : text.split("\n")) {
            StringBuilder line = new StringBuilder();
            int space = -1;
            for (char c : paragraph.toCharArray()) {
                line.append(c);
                if (c == ' ') space = line.length();
                if (gfx.textWidth(line.toString()) <= width) continue;
                int end = space > 0 && space < line.length() ? space : line.length() - 1; // Chinese has no spaces
                if (end <= 0) continue;
                lines.add(line.substring(0, end).trim());
                line.delete(0, end);
                space = -1;
            }
            lines.add(line.toString());
        }
        return lines;
    }

    /** Whether every word that was typed is somewhere in the ID or the name. */
    static boolean matches(String search, String id, String name) {
        String all = (id + " " + name).toLowerCase(java.util.Locale.ROOT);
        for (String word : search.toLowerCase(java.util.Locale.ROOT).trim().split("\\s+")) if (!all.contains(word)) return false;
        return true;
    }

    static void item(Gfx gfx, ItemStack stack, int x, int y) {
        if (!stack.isEmpty()) Minecraft.getInstance().getItemRenderer().renderAndDecorateFakeItem(gfx.pose, stack, x, y);
    }

    static void panel(Gfx gfx, int x, int y, int width, int height) {
        gfx.fill(x, y, width, height, PANEL);
        frame(gfx, x, y, width, height, 0xFF3C4662);
    }

    static void frame(Gfx gfx, int x, int y, int width, int height, int color) {
        gfx.fill(x, y, width, 1, color);
        gfx.fill(x, y + height - 1, width, 1, color);
        gfx.fill(x, y + 1, 1, height - 2, color);
        gfx.fill(x + width - 1, y + 1, 1, height - 2, color);
    }

    static void slot(Gfx gfx, int x, int y, boolean hovered) {
        gfx.fill(x, y, 18, 18, 0xFF373737);
        gfx.fill(x + 1, y + 1, 17, 17, 0xFFFFFFFF);
        gfx.fill(x + 1, y + 1, 16, 16, hovered ? 0xFFC5C5C5 : 0xFF8B8B8B);
    }

    static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    protected void drawTitle(Gfx gfx) {
        gfx.centeredText(t(titleKey), width / 2, 9, GOLD, true);
    }

    /** Below the buttons and above the background. */
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {}

    /** Above everything; returns the tooltip, or null. */
    protected String drawTop(Gfx gfx, int mouseX, int mouseY) {
        return null;
    }

    protected void drawBackdrop(Gfx gfx) {
        drawVanillaBackground(gfx);
        gfx.fill(0, 0, width, height, 0x70080C18);
    }

    @Override
    protected void drawBehind(Gfx gfx, int mouseX, int mouseY) {
        drawBackdrop(gfx);
        drawTitle(gfx);
        drawContent(gfx, mouseX, mouseY);
        for (Rows list : lists) list.draw(gfx, mouseX, mouseY);
    }

    @Override
    protected void drawFront(Gfx gfx, int mouseX, int mouseY) {
        gfx.push();
        gfx.toFront();
        String tooltip = drawTop(gfx, mouseX, mouseY);
        for (Rows list : lists) if (tooltip == null) tooltip = list.tooltip;
        for (Btn button : buttons) {
            if (tooltip == null && button.hovered() && inside(mouseX, mouseY, button.getX(), button.getY(), button.getWidth(), button.getHeight()) && button.tooltip != null) {
                String text = t(button.tooltip);
                if (!text.equals(button.tooltip)) tooltip = text;
            }
        }
        if (tooltip != null && !tooltip.isEmpty()) tooltip(gfx, tooltip, mouseX, mouseY);
        gfx.pop();
    }

    private void tooltip(Gfx gfx, String text, int mouseX, int mouseY) {
        List<String> lines = wrap(gfx, text, Math.min(230, width - 30));
        int w = 0;
        for (String line : lines) w = Math.max(w, gfx.textWidth(line));
        int h = lines.size() * 10;
        int x = mouseX + 10 + w + 6 > width ? Math.max(4, mouseX - w - 12) : mouseX + 10;
        int y = Math.max(4, mouseY - 8 + h + 6 > height ? mouseY - h - 14 : mouseY - 8);
        gfx.push();
        gfx.toFront();
        gfx.fill(x - 4, y - 4, w + 8, h + 6, 0xF0100010);
        frame(gfx, x - 4, y - 4, w + 8, h + 6, 0xFF5028A0);
        for (int i = 0; i < lines.size(); i++) gfx.text(lines.get(i), x, y + i * 10, WHITE, true);
        gfx.pop();
    }

    // Mouse

    protected boolean pressed(double x, double y) {
        return false;
    }

    protected boolean rightPressed(double x, double y) {
        return false;
    }

    protected void released(double x, double y) {}

    protected boolean scrolled(double x, double y, int lines) {
        return false;
    }

    @Override
    protected final boolean clicked(double x, double y) {
        for (Rows list : lists) if (list.click(x, y)) return true;
        return pressed(x, y);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        return super.mouseClicked(x, y, button) || button != Compat.LEFT_BUTTON && rightPressed(x, y);
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        if (button == Compat.LEFT_BUTTON) released(x, y);
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double vertical) {
        int lines = vertical > 0 ? -1 : vertical < 0 ? 1 : 0;
        for (Rows list : lists) {
            if (inside(x, y, list.x, list.y, list.width, list.height)) {
                list.scroll += lines * 2;
                return true;
            }
        }
        return scrolled(x, y, lines) || super.mouseScrolled(x, y, vertical);
    }

    // Lists

    static final class Row {
        String icon = "";
        String title;
        String detail = "";
        String tooltip = "";
        int color = WHITE;
        int indent;
        final List<Act> acts = new ArrayList<>();

        Row(String title) {
            this.title = title;
        }

        Row act(String key, int color, Runnable action) {
            acts.add(new Act(t(key), color, action));
            return this;
        }
    }

    static final class Act {
        final String text;
        final int color;
        final Runnable action;

        Act(String text, int color, Runnable action) {
            this.text = text;
            this.color = color;
            this.action = action;
        }
    }

    /** A list that scrolls, with small buttons at the end of each row. */
    static final class Rows {
        private static final int ROW = 22;
        private static final int BAR = 5;
        final int x, y, width, height;
        List<Row> rows = new ArrayList<>();
        int scroll;
        String empty = "";
        private String tooltip;
        private Gfx last;

        Rows(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        private int visible() {
            return Math.max(1, (height - 4) / ROW);
        }

        void draw(Gfx gfx, int mouseX, int mouseY) {
            last = gfx;
            tooltip = null;
            panel(gfx, x, y, width, height);
            scroll = Math.max(0, Math.min(scroll, rows.size() - visible()));
            if (rows.isEmpty()) {
                List<String> lines = wrap(gfx, empty, width - 20);
                for (int i = 0; i < lines.size(); i++) gfx.centeredText(lines.get(i), x + width / 2, y + height / 2 - lines.size() * 5 + i * 10, GRAY, true);
                return;
            }
            for (int i = 0; i < visible() && i + scroll < rows.size(); i++) {
                Row row = rows.get(i + scroll);
                int top = y + 2 + i * ROW;
                boolean hovered = inside(mouseX, mouseY, x + 2, top, width - 4 - BAR, ROW);
                if (hovered) gfx.fill(x + 2, top, width - 4 - BAR, ROW - 1, 0x40FFFFFF);
                int left = x + 5 + row.indent;
                if (!row.icon.isEmpty()) {
                    item(gfx, WorkCompat.icon(row.icon), left, top + 2);
                    left += 20;
                }
                int right = x + width - 4 - BAR;
                for (int a = row.acts.size() - 1; a >= 0; a--) {
                    Act act = row.acts.get(a);
                    int w = gfx.textWidth(act.text) + 8;
                    right -= w + 2;
                    boolean over = inside(mouseX, mouseY, right, top + 2, w, 17);
                    gfx.fill(right, top + 2, w, 17, over ? 0xFF56648C : 0xFF333E5C);
                    frame(gfx, right, top + 2, w, 17, over ? WHITE : 0xFF56648C);
                    gfx.centeredText(act.text, right + w / 2, top + 7, act.color, true);
                }
                int space = right - left - 4;
                if (row.detail.isEmpty()) gfx.text(fit(gfx, row.title, space), left, top + 7, row.color, true);
                else {
                    gfx.text(fit(gfx, row.title, space), left, top + 2, row.color, true);
                    gfx.text(fit(gfx, row.detail, space), left, top + 12, GRAY, true);
                }
                if (hovered && mouseX < right) {
                    if (!row.tooltip.isEmpty()) tooltip = row.tooltip;
                    else if (gfx.textWidth(row.title) > space || gfx.textWidth(row.detail) > space) tooltip = row.title + "\n" + row.detail;
                }
            }
            if (rows.size() > visible()) {
                int track = height - 4;
                int size = Math.max(10, track * visible() / rows.size());
                gfx.fill(x + width - BAR - 1, y + 2 + (track - size) * scroll / (rows.size() - visible()), BAR - 1, size, 0xFF8892B0);
            }
        }

        boolean click(double mouseX, double mouseY) {
            if (last == null || !inside(mouseX, mouseY, x, y, width, height)) return false;
            if (mouseX >= x + width - BAR - 2 && rows.size() > visible()) {
                scroll = (int) ((mouseY - y) / height * (rows.size() - visible() + 1));
                return true;
            }
            int index = (int) (mouseY - y - 2) / ROW + scroll;
            if (mouseY < y + 2 || index >= rows.size() || index - scroll >= visible()) return true;
            Row row = rows.get(index);
            int right = x + width - 4 - BAR;
            for (int a = row.acts.size() - 1; a >= 0; a--) {
                int w = last.textWidth(row.acts.get(a).text) + 8;
                right -= w + 2;
                if (mouseX >= right && mouseX < right + w) {
                    Compat.playSound("minecraft:ui.button.click");
                    row.acts.get(a).action.run();
                    return true;
                }
            }
            // A row with a single button can be clicked anywhere
            if (row.acts.size() == 1 && mouseX < right) {
                Compat.playSound("minecraft:ui.button.click");
                row.acts.get(0).action.run();
            }
            return true;
        }
    }
}
