package com.modpackresolve.workshop.gui;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.modpackresolve.workshop.WorkCompat;
import com.modpackresolve.workshop.Workshop;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lumien.custommainmenu.CustomMainMenu;
import lumien.custommainmenu.compat.Compat;
import lumien.custommainmenu.compat.Gfx;
import lumien.custommainmenu.config.MenuConfig;
import lumien.custommainmenu.config.MenuConfigs;
import lumien.custommainmenu.config.Options;
import lumien.custommainmenu.content.TextSource;
import lumien.custommainmenu.gui.MenuScreen;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;

/** The title screen of Custom Main Menu, with everything on it movable. */
public final class MenuEditScreen extends WorkScreen {

    private static final List<String> ACTIONS = Arrays.asList("singleplayer", "multiplayer", "options", "mods", "languages", "quit", "link", "server");
    private static final int PANEL_HEIGHT = 68;

    private JsonObject json;
    private final Deque<String> undo = new ArrayDeque<>();
    private MenuConfig config;
    private MenuScreen preview;
    /** Category and name of the selected element, or null. */
    private String category, name;
    private boolean dragging;
    private boolean moved;
    private double grabX, grabY;
    private int startX, startY;
    private boolean panelOnTop;
    private String message = "";
    private boolean unsaved;
    private boolean leaving;

    public MenuEditScreen(Screen parent) {
        super(parent, "changefix.menu");
        try {
            json = new JsonParser().parse(MenuConfigs.readMain()).getAsJsonObject();
        } catch (Exception e) {
            Workshop.LOG.error("Cannot edit the menu file", e);
            message = t("changefix.menu_broken");
            json = new JsonObject();
        }
    }

    @Override
    protected void build() {
        refresh();
        int y = panelOnTop ? 2 : height - PANEL_HEIGHT + 2;
        int w = (width - 8 - 5 * 2) / 6;
        String[] keys = {"add_button", "add_text", "add_picture", "background", "menu_undo", "menu_save"};
        Runnable[] actions = {this::addButtonElement, this::addText, this::addPicture, this::nextBackground, this::undo, this::save};
        for (int i = 0; i < 6; i++) button(4 + i * (w + 2), y, w, "changefix." + keys[i], actions[i]);
        int row = y + 22;
        if (selected() == null) button(width - 148, row + 22, 72, "changefix.move_bar", () -> {
            panelOnTop = !panelOnTop;
            rebuild();
        });
        JsonObject element = selected();
        if (element == null) {
            button(width - 74, row + 22, 70, "gui.done", this::onClose);
            return;
        }
        boolean picture = category.equals("images");
        if (!picture && !name.equals("fml")) {
            String text = element.has("text") && element.get("text").isJsonPrimitive() ? TextSource.of(element.get("text")).get() : "";
            if (!WorkCompat.translate(text).equals(text)) text = WorkCompat.translate(text);
            field(4, row, width / 2 - 6, "changefix.text", text, value -> element.addProperty("text", value));
        }
        if (category.equals("buttons")) {
            button(width / 2, row, 96, () -> t("changefix.action." + action(element)), "changefix.action.tooltip", () -> {
                remember();
                int now = ACTIONS.indexOf(action(element));
                element.add("action", action(ACTIONS.get((now + 1) % ACTIONS.size())));
                element.remove("wrappedButton");
                rebuild();
            });
            String action = action(element);
            if (action.equals("link") || action.equals("server")) {
                JsonObject target = element.getAsJsonObject("action");
                String key = action.equals("link") ? "link" : "ip";
                field(width / 2 + 98, row, width / 2 - 102, "changefix." + key, target.get(key).getAsString(), value -> target.addProperty(key, value));
            }
        }
        row += 22;
        if (picture || category.equals("buttons")) {
            size(4, row, element, "width");
            size(84, row, element, "height");
        } else button(4, row, 78, "changefix.color", () -> {
            remember();
            int[] colors = {-1, 0xFFFFD666, 0xFFFF5555, 0xFF55FF55, 0xFF55FFFF, 0xFFFF55FF, 0xFF000000};
            int now = element.has("color") ? element.get("color").getAsInt() : -1;
            int i = 0;
            while (i < colors.length && colors[i] != now) i++;
            element.addProperty("color", colors[(i + 1) % colors.length]);
            element.remove("hoverColor");
            refresh();
        });
        int third = Math.min(70, (width - 172) / 3);
        button(category.equals("labels") ? 84 : 164, row, third, "changefix.center", () -> {
            remember();
            int[] area = area(category, name, element);
            element.addProperty("posX", element.get("posX").getAsInt() + (width - area[2]) / 2 - area[0]);
            refresh();
        });
        button(width - 6 - 2 * third, row, third, () -> "\u00a7c" + t("changefix.delete"), null, () -> {
            remember();
            json.getAsJsonObject(category).remove(name);
            category = name = null;
            rebuild();
        });
        button(width - 4 - third, row, third, "gui.done", this::onClose);
    }

    private void field(int x, int y, int w, String hint, String value, java.util.function.Consumer<String> set) {
        EditBox box = WorkCompat.textBox(x, y + 1, w, t(hint), value, 200);
        boolean[] first = {true};
        box.setResponder(text -> {
            if (first[0]) remember();
            first[0] = false;
            set.accept(text);
            refresh();
        });
        addRenderableWidget(box);
    }

    private void size(int x, int y, JsonObject element, String key) {
        button(x, y, 16, () -> "-", "changefix.shift", () -> resize(element, key, -1));
        button(x + 62, y, 16, () -> "+", "changefix.shift", () -> resize(element, key, 1));
    }

    private void resize(JsonObject element, String key, int by) {
        remember();
        element.addProperty(key, Math.max(4, Math.min(2000, element.get(key).getAsInt() + by * (Compat.isShiftDown() ? 10 : 2))));
        refresh();
    }

    // The menu file

    private JsonObject selected() {
        return category == null || !json.has(category) || !json.getAsJsonObject(category).has(name) ? null : json.getAsJsonObject(category).getAsJsonObject(name);
    }

    private JsonObject section(String key) {
        if (!json.has(key)) json.add(key, new JsonObject());
        return json.getAsJsonObject(key);
    }

    private void remember() {
        undo.push(json.toString());
        if (undo.size() > 100) undo.removeLast();
        unsaved = true;
        leaving = false;
        message = "";
    }

    private void undo() {
        if (undo.isEmpty()) return;
        json = new JsonParser().parse(undo.pop()).getAsJsonObject();
        rebuild();
    }

    private void refresh() {
        try {
            MenuConfig next = new MenuConfig(json);
            MenuScreen screen = new MenuScreen(next);
            Compat.initScreen(screen, width, height);
            if (config != null) config.close();
            config = next;
            preview = screen;
        } catch (RuntimeException e) {
            Workshop.LOG.error("The menu cannot be shown", e);
            message = t("changefix.menu_broken");
        }
    }

    private void save() {
        try {
            Path file = MenuConfigs.folder().resolve(MenuConfigs.MAIN + ".json");
            Files.createDirectories(file.getParent());
            if (Files.exists(file) && !Files.exists(file.resolveSibling("mainmenu.json.backup"))) Files.copy(file, file.resolveSibling("mainmenu.json.backup"));
            Files.write(file, new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json).getBytes(StandardCharsets.UTF_8));
            if (!Options.ENABLED.get()) Options.ENABLED.toggle();
            Options.save();
            CustomMainMenu.reload();
            message = "\u00a7a" + t("changefix.menu_saved");
            unsaved = false;
        } catch (Exception e) {
            Workshop.LOG.error("Could not save the menu", e);
            message = "\u00a7c" + e.getMessage();
        }
    }

    @Override
    public void onClose() {
        if (unsaved && !leaving) {
            leaving = true;
            message = "\u00a7e" + t("changefix.menu_unsaved");
            return;
        }
        super.onClose();
    }

    @Override
    public void removed() {
        if (config != null) config.close();
        config = null;
        preview = null;
    }

    private String free(JsonObject section, String start) {
        int i = 1;
        while (section.has(start + i)) i++;
        return start + i;
    }

    private void add(String to, String start, JsonObject element) {
        name = free(section(to), start);
        category = to;
        section(to).add(name, element);
        rebuild();
    }

    private static JsonObject element(int x, int y) {
        JsonObject element = new JsonObject();
        element.addProperty("alignment", "center");
        element.addProperty("posX", x);
        element.addProperty("posY", y);
        return element;
    }

    private void addButtonElement() {
        remember();
        JsonObject element = element(-100, -10);
        element.addProperty("text", t("changefix.new_button"));
        element.addProperty("width", 200);
        element.addProperty("height", 20);
        element.add("action", action("link"));
        add("buttons", "button", element);
    }

    private void addText() {
        remember();
        JsonObject element = element(0, -40);
        element.addProperty("text", t("changefix.new_text"));
        element.addProperty("anchor", "middle");
        element.addProperty("fontSize", 2);
        element.addProperty("color", 0xFFFFD666);
        add("labels", "text", element);
    }

    /** Pictures in config/CustomMainMenu/pictures. */
    private static List<String> pictures() {
        Path folder = MenuConfigs.folder().resolve("pictures");
        try {
            Files.createDirectories(folder);
            try (Stream<Path> files = Files.list(folder)) {
                return files.map(it -> it.getFileName().toString()).filter(it -> it.toLowerCase(java.util.Locale.ROOT).matches(".*\\.(png|jpe?g)")).sorted().map(it -> "local:" + it).collect(Collectors.toList());
            }
        } catch (java.io.IOException e) {
            Workshop.LOG.error("Cannot read {}", folder, e);
            return Collections.emptyList();
        }
    }

    /** Width and height with the proportions of the picture, the longer side is as long as given. */
    private static int[] pictureSize(String picture, int longest) {
        try {
            java.awt.image.BufferedImage image = javax.imageio.ImageIO.read(MenuConfigs.folder().resolve("pictures").resolve(picture.substring(6)).toFile());
            int w = image.getWidth(), h = image.getHeight(), most = Math.max(w, h);
            return new int[] {Math.max(4, longest * w / most), Math.max(4, longest * h / most)};
        } catch (java.io.IOException | RuntimeException e) {
            Workshop.LOG.error("Cannot read the picture {}", picture, e);
            return new int[] {longest, longest};
        }
    }

    private void addPicture() {
        List<String> pictures = pictures();
        if (pictures.isEmpty()) {
            message = "\u00a7e" + t("changefix.no_pictures");
            Compat.openFolder(MenuConfigs.folder().resolve("pictures").toFile());
            return;
        }
        remember();
        JsonObject selected = "images".equals(category) ? selected() : null;
        int now = selected == null || !selected.has("image") || !selected.get("image").isJsonPrimitive() ? -1 : pictures.indexOf(selected.get("image").getAsString());
        if (now >= 0 && pictures.size() > 1) { // again: the next picture
            String next = pictures.get((now + 1) % pictures.size());
            int[] size = pictureSize(next, Math.max(selected.get("width").getAsInt(), selected.get("height").getAsInt()));
            selected.addProperty("image", next);
            selected.addProperty("width", size[0]);
            selected.addProperty("height", size[1]);
            refresh();
            return;
        }
        int[] size = pictureSize(pictures.get(0), 128);
        int w = size[0], h = size[1];
        JsonObject element = element(-w / 2, -h / 2);
        element.addProperty("image", pictures.get(0));
        element.addProperty("width", w);
        element.addProperty("height", h);
        add("images", "picture", element);
    }

    /** Panorama, the background of the options, and then every picture. */
    private void nextBackground() {
        remember();
        JsonObject other = section("other");
        List<String> all = new ArrayList<>(Arrays.asList("panorama", "options"));
        all.addAll(pictures());
        JsonElement background = other.get("background");
        String now = background == null ? "panorama" : background.isJsonPrimitive() ? "options" : background.getAsJsonObject().has("image") ? background.getAsJsonObject().get("image").getAsString() : "";
        String next = all.get((all.indexOf(now) + 1) % all.size());
        other.remove("background");
        if (next.equals("options")) other.add("background", new JsonPrimitive("options"));
        else if (!next.equals("panorama")) {
            JsonObject image = new JsonObject();
            image.addProperty("image", next);
            other.add("background", image);
        }
        message = t("changefix.background_now", next.startsWith("local:") ? next.substring(6) : t("changefix.background." + next)) + (all.size() == 2 ? "  " + t("changefix.no_pictures") : "");
        refresh();
    }

    private static JsonObject action(String kind) {
        JsonObject action = new JsonObject();
        switch (kind) {
            case "quit":
                action.addProperty("type", "quit");
                break;
            case "link":
                action.addProperty("type", "openLink");
                action.addProperty("link", "https://");
                break;
            case "server":
                action.addProperty("type", "connectToServer");
                action.addProperty("ip", "localhost");
                break;
            default:
                action.addProperty("type", "openGui");
                action.addProperty("gui", kind);
        }
        return action;
    }

    private static String action(JsonObject element) {
        if (!element.has("action") || !element.get("action").isJsonObject()) return "other";
        JsonObject action = element.getAsJsonObject("action");
        String type = action.has("type") ? action.get("type").getAsString().toLowerCase(java.util.Locale.ROOT) : "";
        switch (type) {
            case "quit": return "quit";
            case "openlink": return action.has("link") ? "link" : "other";
            case "connecttoserver": return action.has("ip") ? "server" : "other";
            case "opengui": {
                String gui = action.has("gui") ? action.get("gui").getAsString().toLowerCase(java.util.Locale.ROOT) : "";
                return ACTIONS.contains(gui) ? gui : "other";
            }
            default: return "other";
        }
    }

    // Where things are

    /** Left, top, width, and height of an element on the screen. */
    private int[] area(String category, String name, JsonObject element) {
        float[] factors = {0, 0};
        String alignment = element.has("alignment") ? element.get("alignment").getAsString() : category.equals("buttons") ? "button" : "top_left";
        if (json.has("alignments") && json.getAsJsonObject("alignments").has(alignment)) {
            JsonObject custom = json.getAsJsonObject("alignments").getAsJsonObject(alignment);
            factors = new float[] {custom.get("factorWidth").getAsFloat(), custom.get("factorHeight").getAsFloat()};
        } else if (alignment.equals("button")) factors = new float[] {0.5F, 0.25F};
        else {
            factors[0] = alignment.endsWith("right") || alignment.startsWith("right") ? 1 : alignment.equals("center") || alignment.equals("top_center") || alignment.equals("bottom_center") ? 0.5F : 0;
            factors[1] = alignment.startsWith("bottom") ? 1 : alignment.endsWith("center") && !alignment.startsWith("top") ? 0.5F : 0;
        }
        int x = (int) (element.get("posX").getAsInt() + width * factors[0]);
        int y = (int) (element.get("posY").getAsInt() + height * factors[1]);
        if (!category.equals("labels")) {
            int w = element.get("width").getAsInt(), h = element.get("height").getAsInt();
            // The Minecraft logo is a small part of a large picture
            if (name.equals("title") && w == 512 && h == 512) return new int[] {x, y, 274, 44};
            return new int[] {x, y, w, h};
        }
        String text = (name.equals("fml") ? TextSource.LOADER_INFO : element.has("text") ? TextSource.of(element.get("text")) : TextSource.EMPTY).display();
        float size = element.has("fontSize") ? element.get("fontSize").getAsFloat() : 1;
        String[] lines = text.split("\n");
        int w = 10;
        for (String line : lines) w = Math.max(w, (int) (font.width(line) * size));
        String anchor = element.has("anchor") ? element.get("anchor").getAsString().toLowerCase(java.util.Locale.ROOT) : "start";
        return new int[] {anchor.equals("end") ? x - w : anchor.equals("middle") ? x - w / 2 : x, y, w, (int) (lines.length * font.lineHeight * size)};
    }

    private boolean overPanel(double y) {
        return panelOnTop ? y < PANEL_HEIGHT : y >= height - PANEL_HEIGHT;
    }

    @Override
    protected void drawBackdrop(Gfx gfx) {}

    @Override
    protected void drawTitle(Gfx gfx) {}

    @Override
    protected void drawContent(Gfx gfx, int mouseX, int mouseY) {
        // Text is a little nearer than the rest here, so the preview goes back to stay below the bar
        gfx.push();
        gfx.graphics.pose().translate(0, 0, -50);
        if (preview != null) preview.drawPreview(gfx);
        else gfx.fill(0, 0, width, height, 0xFF000000);
        gfx.graphics.flush();
        gfx.pop();
        for (String section : new String[] {"images", "buttons", "labels"}) {
            if (!json.has(section)) continue;
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject(section).entrySet()) {
                int[] area = area(section, entry.getKey(), entry.getValue().getAsJsonObject());
                boolean chosen = section.equals(category) && entry.getKey().equals(name);
                boolean over = !dragging && !overPanel(mouseY) && inside(mouseX, mouseY, area[0], area[1], area[2], area[3]);
                frame(gfx, area[0] - 1, area[1] - 1, area[2] + 2, area[3] + 2, chosen ? GOLD : over ? WHITE : 0x50FFFFFF);
            }
        }
        int top = panelOnTop ? 0 : height - PANEL_HEIGHT;
        gfx.fill(0, top, width, PANEL_HEIGHT, 0xE0101828);
        JsonObject element = selected();
        if (element != null && !category.equals("labels")) {
            gfx.centeredText(t("changefix.width_short", element.get("width").getAsInt()), 43, top + 52, WHITE, true);
            gfx.centeredText(t("changefix.height_short", element.get("height").getAsInt()), 123, top + 52, WHITE, true);
        }
        if (element == null) gfx.text(fit(gfx, t("changefix.menu_hint"), width - 10), 6, top + 32, GRAY, true);
        if (!message.isEmpty()) {
            int y = panelOnTop ? PANEL_HEIGHT + 2 : height - PANEL_HEIGHT - 14;
            String text = fit(gfx, message, width - 12);
            int w = gfx.textWidth(text);
            gfx.fill(width / 2 - w / 2 - 4, y, w + 8, 12, 0xE0101828);
            gfx.centeredText(text, width / 2, y + 2, WHITE, true);
        }
    }

    @Override
    protected boolean pressed(double x, double y) {
        if (overPanel(y)) return false;
        String oldCategory = category, oldName = name;
        category = name = null;
        // What is drawn last is on top
        for (String section : new String[] {"images", "buttons", "labels"}) {
            if (!json.has(section)) continue;
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject(section).entrySet()) {
                int[] area = area(section, entry.getKey(), entry.getValue().getAsJsonObject());
                if (!inside(x, y, area[0], area[1], area[2], area[3])) continue;
                category = section;
                name = entry.getKey();
            }
        }
        JsonObject element = selected();
        if (element != null) {
            dragging = true;
            moved = false;
            grabX = x;
            grabY = y;
            startX = element.get("posX").getAsInt();
            startY = element.get("posY").getAsInt();
        }
        if (!java.util.Objects.equals(oldName, name) || !java.util.Objects.equals(oldCategory, category)) rebuild();
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        JsonObject element = selected();
        if (!dragging || element == null) return super.mouseDragged(mouseX, mouseY, button, dx, dy);
        int x = (int) (mouseX - grabX), y = (int) (mouseY - grabY);
        if (!moved && Math.abs(x) + Math.abs(y) < 3) return true;
        if (!moved) remember();
        moved = true;
        // Shift: only straight
        if (Compat.isShiftDown()) {
            if (Math.abs(x) > Math.abs(y)) y = 0;
            else x = 0;
        }
        element.addProperty("posX", startX + x);
        element.addProperty("posY", startY + y);
        return true;
    }

    @Override
    protected void released(double x, double y) {
        if (!dragging) return;
        dragging = false;
        JsonObject element = selected();
        if (element == null) return;
        // The buttons of the editor go out of the way
        int[] area = area(category, name, element);
        boolean top = area[1] + area[3] / 2 > height / 2;
        if (top != panelOnTop) {
            panelOnTop = top;
            rebuild();
        } else if (moved) refresh();
    }
}
