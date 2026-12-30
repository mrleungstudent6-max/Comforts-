package com.blamejared.crafttweaker.impl.loot.tweak;

import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.item.ItemStack;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.platform.Services;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Edits the pools of a loaded loot table.
 *
 * <p>A pool is only taken apart when it is edited: it is written to its data pack format, changed, and read again. An
 * edit that does not lead to a valid pool therefore leaves the pool as it was, and pools that are not edited keep the
 * exact objects that were loaded. Reloading loads new tables, so nothing has to be undone.</p>
 */
public final class LootTableEditor {
    
    /** Holds the name of an entry while it is edited; never seen by the game. */
    private static final String NAME = "crafttweaker:name";
    private static final ResourceLocation HOLDER = new ResourceLocation("crafttweaker", "edited_pool");
    private static final Map<LootTable, LootTableEditor> EDITORS = new WeakHashMap<>();
    
    private final List<Pool> pools;
    
    private LootTableEditor(final LootTable table) {
        
        this.pools = new ArrayList<>();
        int index = 0;
        for(final LootPool pool : pools(table)) {
            this.pools.add(new Pool("pool" + index++, pool));
        }
    }
    
    public static boolean available() {
        
        return LoadedLootTables.available();
    }
    
    public static Optional<LootTable> find(final ResourceLocation id) {
        
        return LoadedLootTables.find(id);
    }
    
    public static LootTable get(final ResourceLocation id) {
        
        return find(id).orElseThrow(() -> new IllegalArgumentException("There is no loot table '" + id + "'"));
    }
    
    public static synchronized LootTableEditor of(final LootTable table) {
        
        return EDITORS.computeIfAbsent(table, LootTableEditor::new);
    }
    
    /**
     * Adds an empty loot table to the loaded ones.
     */
    public static void create(final ResourceLocation id, final ResourceLocation type) {
        
        if(find(id).isPresent()) {
            throw new IllegalArgumentException("The loot table '" + id + "' already exists");
        }
        if(LootContextParamSets.get(type) == null) {
            throw new IllegalArgumentException("There is no loot table type '" + type + "'");
        }
        final JsonObject json = LootJson.with(new JsonObject(), "type", type.toString());
        json.add("pools", new JsonArray());
        final LootTable table = Services.PLATFORM.readLootTable(LoadedLootTables.GSON, id, json);
        LoadedLootTables.add(id, table);
        Services.PLATFORM.setLootTableId(table, id);
    }
    
    public static JsonElement toJson(final LootItemCondition condition) {
        
        return LoadedLootTables.GSON.toJsonTree(condition, LootItemCondition.class);
    }
    
    public static JsonElement toJson(final LootItemFunction function) {
        
        return LoadedLootTables.GSON.toJsonTree(function, LootItemFunction.class);
    }
    
    /**
     * A function that uses other functions when all the conditions are met.
     */
    public static LootItemFunction filtered(final JsonElement functions, final List<JsonElement> conditions) {
        
        final JsonArray all = functions.isJsonArray() ? functions.getAsJsonArray() : new JsonArray();
        if(!functions.isJsonArray()) {
            all.add(functions);
        }
        final List<LootItemFunction> parsed = new ArrayList<>();
        all.forEach(it -> parsed.add(LoadedLootTables.GSON.fromJson(it, LootItemFunction.class)));
        final List<LootItemCondition> checks = conditions.stream().map(it -> LoadedLootTables.GSON.fromJson(it, LootItemCondition.class)).toList();
        return new ScriptLootFunction((stack, context) -> {
            if(!checks.stream().allMatch(it -> it.test(context))) {
                return stack;
            }
            ItemStack result = stack.getInternal().copy();
            for(final LootItemFunction function : parsed) {
                result = function.apply(result, context);
            }
            return Services.PLATFORM.createMCItemStack(result);
        });
    }
    
    private static List<LootPool> pools(final LootTable table) {
        
        return Services.PLATFORM.getLootPools(table);
    }
    
    public List<String> poolNames() {
        
        return this.pools.stream().map(it -> it.name).toList();
    }
    
    public List<String> entryNames(final String pool) {
        
        final List<String> names = new ArrayList<>();
        visitEntries(this.pool(pool).model(), it -> {
            names.add(it.get(NAME).getAsString());
            return false;
        });
        return names;
    }
    
    /**
     * Describes the entries of a pool with their weights, indented when they are inside of another entry.
     */
    public List<String> describeEntries(final String pool) {
        
        final List<String> lines = new ArrayList<>();
        describe(this.pool(pool).model().getAsJsonArray("entries"), "", lines);
        return lines;
    }
    
    private static void describe(final JsonArray entries, final String indent, final List<String> lines) {
        
        for(final JsonElement element : entries) {
            final JsonObject entry = element.getAsJsonObject();
            final StringBuilder line = new StringBuilder(indent).append(entry.get(NAME).getAsString());
            if(entry.has("children")) {
                lines.add(line.toString());
                describe(entry.getAsJsonArray("children"), indent + "  ", lines);
                continue;
            }
            line.append(" (weight ").append(entry.has("weight") ? entry.get("weight").getAsString() : "1");
            if(entry.has("quality")) {
                line.append(", quality ").append(entry.get("quality").getAsString());
            }
            lines.add(line.append(')').toString());
        }
    }
    
    /**
     * The JSON of a pool, with the names of the entries as {@code crafttweaker:name}.
     */
    public JsonObject describe(final String pool) {
        
        return new com.google.gson.JsonParser().parse(this.pool(pool).model().toString()).getAsJsonObject();
    }
    
    public void addPool(final LootTable table, final String name, final JsonObject json) {
        
        if(this.pools.stream().anyMatch(it -> it.name.equals(name))) {
            throw new IllegalArgumentException("There already is a pool '" + name + "'");
        }
        final Pool pool = new Pool(name, null);
        this.pools.add(pool);
        try {
            pool.update(json, table);
        } catch(final RuntimeException e) {
            this.pools.remove(pool);
            throw e;
        }
        this.store(table);
    }
    
    public void removePool(final LootTable table, final String name) {
        
        this.pools.remove(this.pool(name));
        this.store(table);
    }
    
    public void clear(final LootTable table) {
        
        this.pools.clear();
        this.store(table);
    }
    
    public void editPool(final LootTable table, final String name, final Consumer<JsonObject> edit) {
        
        final Pool pool = this.pool(name);
        final JsonObject json = LootJson.copy(pool.model());
        edit.accept(json);
        pool.update(json, table);
        this.store(table);
    }
    
    public void editEntry(final LootTable table, final String pool, final String entry, final Consumer<JsonObject> edit) {
        
        this.editPool(table, pool, json -> {
            if(!visitEntries(json, it -> {
                if(!it.get(NAME).getAsString().equals(entry)) {
                    return false;
                }
                edit.accept(it);
                return true;
            })) {
                throw this.noEntry(pool, entry);
            }
        });
    }
    
    public void removeEntry(final LootTable table, final String pool, final String entry) {
        
        this.editPool(table, pool, json -> {
            if(!removeEntry(json.getAsJsonArray("entries"), entry)) {
                throw this.noEntry(pool, entry);
            }
        });
    }
    
    public void addEntry(final LootTable table, final String pool, final JsonObject entry, final String name) {
        
        this.editPool(table, pool, json -> {
            if(!name.isEmpty()) {
                if(this.entryNames(pool).contains(name)) {
                    throw new IllegalArgumentException("There already is an entry '" + name + "' in the pool '" + pool + "'");
                }
                entry.addProperty(NAME, name);
            }
            json.getAsJsonArray("entries").add(entry);
        });
    }
    
    private IllegalArgumentException noEntry(final String pool, final String entry) {
        
        return new IllegalArgumentException("There is no entry '" + entry + "' in the pool '" + pool + "', it has " + this.entryNames(pool));
    }
    
    private Pool pool(final String name) {
        
        return this.pools.stream()
                .filter(it -> it.name.equals(name))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("There is no pool '" + name + "', the table has " + this.poolNames()));
    }
    
    private void store(final LootTable table) {
        
        Services.PLATFORM.setLootPools(table, new ArrayList<>(this.pools.stream().map(it -> it.pool).toList()));
    }
    
    // Stops at the first entry that is accepted
    private static boolean visitEntries(final JsonObject owner, final Predicate<JsonObject> visitor) {
        
        for(final String key : List.of("entries", "children")) {
            if(owner.has(key)) {
                for(final JsonElement element : owner.getAsJsonArray(key)) {
                    final JsonObject entry = element.getAsJsonObject();
                    if(visitor.test(entry) || visitEntries(entry, visitor)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    
    private static boolean removeEntry(final JsonArray entries, final String name) {
        
        for(int i = 0; i < entries.size(); i++) {
            final JsonObject entry = entries.get(i).getAsJsonObject();
            if(entry.get(NAME).getAsString().equals(name)) {
                entries.remove(i);
                return true;
            }
            if(entry.has("children") && removeEntry(entry.getAsJsonArray("children"), name)) {
                if(entry.getAsJsonArray("children").size() == 0) {
                    entries.remove(i);
                }
                return true;
            }
        }
        return false;
    }
    
    private static String defaultName(final JsonObject entry) {
        
        final String type = entry.get("type").getAsString();
        return switch(type) {
            case "minecraft:item" -> entry.get("name").getAsString();
            case "minecraft:dynamic" -> type + ":" + entry.get("name").getAsString();
            case "minecraft:tag" -> "#" + entry.get("name").getAsString();
            case "minecraft:loot_table" -> plain(entry.get("name"), type);
            default -> type.startsWith("minecraft:") ? type.substring("minecraft:".length()) : type;
        };
    }
    
    private static String plain(final JsonElement value, final String fallback) {
        
        return value != null && value.isJsonPrimitive() ? value.getAsString() : fallback.substring("minecraft:".length());
    }
    
    private static void nameEntries(final JsonObject pool) {
        
        final Set<String> used = new HashSet<>();
        visitEntries(pool, it -> {
            if(it.has(NAME)) {
                used.add(it.get(NAME).getAsString());
            }
            return false;
        });
        visitEntries(pool, it -> {
            if(!it.has(NAME)) {
                final String base = defaultName(it);
                String name = base;
                for(int i = 2; !used.add(name); i++) {
                    name = base + "#" + i;
                }
                it.addProperty(NAME, name);
            }
            return false;
        });
    }
    
    private static final class Pool {
        
        private final String name;
        private LootPool pool;
        private JsonObject model;
        
        private Pool(final String name, final LootPool pool) {
            
            this.name = name;
            this.pool = pool;
        }
        
        private JsonObject model() {
            
            if(this.model == null) {
                final JsonObject json = LoadedLootTables.GSON.toJsonTree(this.pool, LootPool.class).getAsJsonObject();
                nameEntries(json);
                this.model = json;
            }
            return this.model;
        }
        
        private void update(final JsonObject json, final LootTable table) {
            
            // Only known by some mod loaders, and ignored by the others
            json.addProperty("name", this.name);
            final JsonObject clean = LootJson.copy(json);
            visitEntries(clean, it -> {
                it.remove(NAME);
                return false;
            });
            final JsonArray pools = new JsonArray();
            pools.add(clean);
            final LootPool decoded;
            try {
                final JsonObject holder = LootJson.with(new JsonObject(), "type", "minecraft:generic");
                holder.add("pools", pools);
                decoded = Services.PLATFORM.getLootPools(Services.PLATFORM.readLootTable(LoadedLootTables.GSON, HOLDER, holder)).get(0);
            } catch(final JsonParseException | IllegalStateException e) {
                throw new IllegalArgumentException(e.getMessage(), e);
            }
            nameEntries(json);
            
            LoadedLootTables.problems(decoded, table).forEach(it -> CraftTweakerAPI.LOGGER.warn("[LootTweaker] The pool '{}' may not work as intended: {}", this.name, it));
            this.pool = decoded;
            this.model = json;
        }
        
    }
    
}
