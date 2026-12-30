package com.modpackresolve.workshop;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/**
 * The changes made with the mouse. They are kept in config/change_and_fix/changes.json, and turned into normal scripts that the
 * rest of the mod runs. Scripts written by hand are never touched.
 */
public final class Changes {

    public static final String RECIPE = "recipe";
    public static final String RECIPE_REMOVE = "recipe_remove";
    public static final String LOOT_ADD = "loot_add";
    public static final String LOOT_REMOVE = "loot_remove";
    public static final String LOOT_WEIGHT = "loot_weight";
    public static final String LOOT_ROLLS = "loot_rolls";
    /** Start of the names of everything that is added. */
    public static final String PREFIX = "change_fix_";
    private static final String HEADER = "// Made by Change & Fix 5-in-1. Do not edit: the next change made in the game replaces this file.\n"
            // After the scripts of the player, to be able to remove their recipes as well
            + "#priority -100";

    private static List<JsonObject> list;
    private static int next = 1;

    private Changes() {}

    private static Path file() {
        return WorkCompat.configDir().resolve("change_and_fix").resolve("changes.json");
    }

    public static synchronized List<JsonObject> all() {
        if (list == null) load();
        return list;
    }

    private static void load() {
        list = new ArrayList<>();
        Path file = file();
        if (!Files.exists(file)) return;
        try {
            JsonObject json = new JsonParser().parse(new String(Files.readAllBytes(file), StandardCharsets.UTF_8)).getAsJsonObject();
            for (JsonElement element : json.getAsJsonArray("changes")) {
                JsonObject change = element.getAsJsonObject();
                list.add(change);
                next = Math.max(next, integer(change, "id", 0) + 1);
            }
        } catch (Exception e) {
            Workshop.LOG.error("Could not read {}", file, e);
            try { // Keep it, the next save would replace it
                Files.move(file, file.resolveSibling("changes-broken-" + System.currentTimeMillis() + ".json"));
            } catch (IOException e2) {
                Workshop.LOG.error("Could not keep the broken file", e2);
            }
        }
    }

    private static void save() {
        JsonArray array = new JsonArray();
        for (JsonObject change : all()) array.add(change);
        JsonObject json = new JsonObject();
        json.add("changes", array);
        write(file(), new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create().toJson(json));
    }

    private static void write(Path file, String text) {
        try {
            Files.createDirectories(file.getParent());
            Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temporary, text.getBytes(StandardCharsets.UTF_8));
            Files.move(temporary, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            Workshop.LOG.error("Could not save {}", file, e);
        }
    }

    public static JsonObject create(String type) {
        JsonObject change = new JsonObject();
        change.addProperty("type", type);
        change.addProperty("enabled", true);
        return change;
    }

    /** Adds a new change, or saves one that is already in the list. */
    public static synchronized void put(JsonObject change) {
        List<JsonObject> all = all();
        if (!change.has("id")) change.addProperty("id", next++);
        int id = integer(change, "id", 0);
        for (int i = 0; i < all.size(); i++) {
            if (integer(all.get(i), "id", -1) == id) {
                all.set(i, change);
                save();
                return;
            }
        }
        all.add(change);
        save();
    }

    public static synchronized void delete(JsonObject change) {
        int id = integer(change, "id", -1);
        all().removeIf(it -> integer(it, "id", -2) == id);
        save();
    }

    public static synchronized void toggle(JsonObject change) {
        change.addProperty("enabled", !enabled(change));
        save();
    }

    public static boolean enabled(JsonObject change) {
        return !change.has("enabled") || change.get("enabled").getAsBoolean();
    }

    public static String string(JsonObject json, String key) {
        return json.has(key) ? json.get(key).getAsString() : "";
    }

    public static int integer(JsonObject json, String key, int fallback) {
        return json.has(key) ? json.get(key).getAsInt() : fallback;
    }

    public static double number(JsonObject json, String key, double fallback) {
        return json.has(key) ? json.get(key).getAsDouble() : fallback;
    }

    /** The first change with these values, or null. The arguments are keys and values in turn. */
    public static synchronized JsonObject find(String type, String... values) {
        search:
        for (JsonObject change : all()) {
            if (!type.equals(string(change, "type"))) continue;
            for (int i = 0; i < values.length; i += 2) if (!string(change, values[i]).equals(values[i + 1])) continue search;
            return change;
        }
        return null;
    }

    /** The change that made something called change_fix_(number), or null. */
    public static synchronized JsonObject named(String name) {
        int start = name.indexOf(PREFIX);
        if (start < 0) return null;
        for (JsonObject change : all()) if (name.substring(start + PREFIX.length()).equals(string(change, "id"))) return change;
        return null;
    }

    // Scripts

    private static Path script(String name) {
        return WorkCompat.scriptsDir().resolve("change_and_fix").resolve(name);
    }

    /** True when the scripts are not up to date with the changes. */
    public static boolean unapplied() {
        return !read("recipes.zs").equals(recipes()) || !read("loot.zs").equals(loot());
    }

    private static String read(String name) {
        Path file = script(name);
        try {
            return Files.exists(file) ? new String(Files.readAllBytes(file), StandardCharsets.UTF_8) : "";
        } catch (IOException e) {
            return "";
        }
    }

    /** Does nothing without the file of the changes: a modpack may come with the scripts only. */
    public static void writeScripts() {
        if (!Files.exists(file())) return;
        for (String name : new String[] {"recipes.zs", "loot.zs"}) {
            String text = name.equals("loot.zs") ? loot() : recipes();
            String old = read(name);
            if (old.equals(text)) continue;
            if (!old.isEmpty() && !old.startsWith(HEADER)) write(script(name).resolveSibling(name + ".old"), old);
            if (text.isEmpty()) {
                try {
                    Files.deleteIfExists(script(name));
                } catch (IOException e) {
                    Workshop.LOG.error("Could not delete {}", script(name), e);
                }
            } else write(script(name), text);
        }
    }

    static synchronized String recipes() {
        StringBuilder removed = new StringBuilder(), added = new StringBuilder();
        for (JsonObject change : all()) {
            if (!enabled(change)) continue;
            String type = string(change, "type");
            if (type.equals(RECIPE_REMOVE)) guarded(removed, "recipes.removeByName(" + quote(string(change, "recipe")) + ");", string(change, "recipe"));
            if (!type.equals(RECIPE) || skipped(added, change)) continue;
            List<String> ids = new ArrayList<>();
            ids.add(string(change, "output"));
            for (JsonElement slot : change.getAsJsonArray("grid")) for (String id : slot.getAsString().split(",")) ids.add(id);
            String[] all = ids.toArray(new String[0]);
            String replaces = string(change, "replaces");
            // Together with the new one: when a mod is missing, the old recipe stays
            if (!replaces.isEmpty()) {
                List<String> more = new ArrayList<>(ids);
                more.add(replaces);
                guarded(removed, "recipes.removeByName(" + quote(replaces) + ");", more.toArray(new String[0]));
            }
            guarded(added, recipe(change), all);
        }
        return removed.length() + added.length() == 0 ? "" : HEADER + "\n" + removed + added;
    }

    private static String recipe(JsonObject change) {
        String kind = string(change, "kind");
        String name = quote(PREFIX + string(change, "id"));
        String output = "<item:" + string(change, "output") + ">" + (integer(change, "count", 1) > 1 ? " * " + integer(change, "count", 1) : "");
        String[] grid = new String[9];
        JsonArray slots = change.getAsJsonArray("grid");
        for (int i = 0; i < 9; i++) grid[i] = i < slots.size() ? slots.get(i).getAsString() : "";
        if (kind.equals("shaped")) {
            int top = 3, left = 3, bottom = -1, right = -1;
            for (int i = 0; i < 9; i++) {
                if (grid[i].isEmpty()) continue;
                top = Math.min(top, i / 3);
                bottom = Math.max(bottom, i / 3);
                left = Math.min(left, i % 3);
                right = Math.max(right, i % 3);
            }
            StringBuilder rows = new StringBuilder();
            for (int y = top; y <= bottom; y++) {
                rows.append(y == top ? "[" : ", [");
                for (int x = left; x <= right; x++) rows.append(x == left ? "" : ", ").append(ingredient(grid[y * 3 + x]));
                rows.append(']');
            }
            return "craftingTable.addShaped(" + name + ", " + output + ", [" + rows + "]);";
        }
        if (kind.equals("shapeless")) {
            StringBuilder all = new StringBuilder();
            for (String slot : grid) if (!slot.isEmpty()) all.append(all.length() == 0 ? "" : ", ").append(ingredient(slot));
            return "craftingTable.addShapeless(" + name + ", " + output + ", [" + all + "]);";
        }
        String input = ingredient(grid[4]);
        if (kind.equals("stoneCutter")) return "stoneCutter.addRecipe(" + name + ", " + output + ", " + input + ");";
        return kind + ".addRecipe(" + name + ", " + output + ", " + input + ", " + decimal(number(change, "xp", 0.1)) + ", " + integer(change, "time", 200) + ");";
    }

    static synchronized String loot() {
        StringBuilder text = new StringBuilder();
        for (JsonObject change : all()) {
            if (!enabled(change) || !string(change, "type").startsWith("loot_")) continue;
            String table = string(change, "table");
            String pool = ".getPool(" + quote(string(change, "pool")) + ")";
            String line;
            String[] ids = {table, string(change, "entry")};
            switch (string(change, "type")) {
                case LOOT_REMOVE:
                    line = pool + ".removeEntry(" + quote(string(change, "entry")) + ");";
                    break;
                case LOOT_WEIGHT:
                    // An entry that is also removed has no weight to set
                    JsonObject removal = find(LOOT_REMOVE, "table", table, "pool", string(change, "pool"), "entry", string(change, "entry"));
                    if (removal != null && enabled(removal)) continue;
                    line = pool + ".setEntryWeight(" + quote(string(change, "entry")) + ", " + integer(change, "weight", 1) + ");";
                    break;
                case LOOT_ROLLS:
                    line = pool + ".setRolls(" + integer(change, "min", 1) + ", " + integer(change, "max", 1) + ");";
                    break;
                case LOOT_ADD: {
                    String item = string(change, "item");
                    if (skipped(text, change)) continue;
                    ids = new String[] {table, item};
                    String name = quote(PREFIX + string(change, "id"));
                    String count = "[Functions.setCount(" + integer(change, "min", 1) + ", " + integer(change, "max", 1) + ")]";
                    boolean own = string(change, "pool").isEmpty();
                    line = (own ? ".addPool(" + name + ", 1, 1)" : pool) + ".addItemEntry(<item:" + item + ">, " + (own ? 1 : integer(change, "weight", 1)) + ", 0, " + count
                            + (own ? ", [Conditions.randomChance(" + decimal(number(change, "chance", 100) / 100) + ")]" : ", null, " + name) + ");";
                    break;
                }
                default:
                    continue;
            }
            // Players on a server run the script too, but have no loot tables
            guarded(text, "if(LootTweaker.hasTable(" + quote(table) + ")) { LootTweaker.getTable(" + quote(table) + ")" + line + " }", ids);
        }
        return text.length() == 0 ? "" : HEADER + "\nimport mods.loottweaker.LootTweaker;\nimport mods.loottweaker.Functions;\nimport mods.loottweaker.Conditions;\n" + text;
    }

    /** An item of the change that no longer exists although its mod is there, or null. One of them would stop all scripts. */
    public static synchronized String missing(JsonObject change) {
        List<String> ids = new ArrayList<>();
        if (change.has("grid")) {
            ids.add(string(change, "output"));
            for (JsonElement slot : change.getAsJsonArray("grid")) ids.addAll(java.util.Arrays.asList(slot.getAsString().split(",")));
        } else if (string(change, "type").equals(LOOT_ADD)) ids.add(string(change, "item"));
        for (String id : ids) {
            if (id.isEmpty() || id.startsWith("#") || WorkCompat.itemExists(id)) continue;
            String mod = id.contains(":") ? id.substring(0, id.indexOf(':')) : "minecraft";
            if (!known(mod) || WorkCompat.isModLoaded(mod)) return id;
        }
        return null;
    }

    private static boolean skipped(StringBuilder text, JsonObject change) {
        String missing = missing(change);
        if (missing != null) text.append("// Skipped, this item does not exist: ").append(missing).append('\n');
        return missing != null;
    }

    /** Skips the line while one of the mods is missing; otherwise a removed mod would stop all scripts. */
    private static void guarded(StringBuilder text, String line, String... ids) {
        Set<String> mods = new TreeSet<>();
        for (String id : ids) {
            int colon = id.indexOf(':');
            String mod = colon < 0 ? "" : id.substring(id.startsWith("#") ? 1 : 0, colon);
            if (!mod.isEmpty() && !mod.equals("minecraft") && (Changes.known(mod) || WorkCompat.isModLoaded(mod))) mods.add(mod);
        }
        if (mods.isEmpty()) text.append(line).append('\n');
        else {
            for (String mod : mods) {
                remember(mod);
                text.append("#snip modnotloaded ").append(mod).append('\n');
            }
            text.append(line).append('\n');
            for (String ignored : mods) text.append("#snip end\n");
        }
    }

    // Namespaces that were mods when a script was written, so the text stays the same after a mod was removed

    private static Set<String> mods;

    private static Set<String> mods() {
        if (mods == null) {
            mods = new TreeSet<>();
            for (String name : new String[] {"recipes.zs", "loot.zs"}) {
                for (String line : read(name).split("\n")) {
                    if (!line.startsWith("#snip modnotloaded ")) continue;
                    for (String mod : line.substring("#snip modnotloaded ".length()).trim().split(" ")) mods.add(mod);
                }
            }
        }
        return mods;
    }

    private static boolean known(String mod) {
        return mods().contains(mod);
    }

    private static void remember(String mod) {
        mods().add(mod);
    }

    private static String ingredient(String slot) {
        if (slot.isEmpty()) return "<item:minecraft:air>";
        StringBuilder text = new StringBuilder();
        String[] ids = slot.split(",");
        for (String id : ids) {
            if (text.length() > 0) text.append(" | ");
            if (id.startsWith("#")) text.append("<tag:items:").append(id.substring(1)).append(ids.length > 1 ? ">.asIIngredient()" : ">");
            else text.append("<item:").append(id).append('>');
        }
        return text.toString();
    }

    private static String quote(String text) {
        return '"' + text.replace("\\", "\\\\").replace("\"", "\\\"") + '"';
    }

    private static String decimal(double value) {
        return String.format(Locale.ROOT, "%.4f", value);
    }
}
