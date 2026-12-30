package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.mixin.common.access.loot.AccessLootTablePools;
import com.blamejared.crafttweaker.mixin.common.access.registry.AccessHolderReference;
import com.blamejared.crafttweaker.mixin.common.access.registry.AccessMappedRegistry;
import com.blamejared.crafttweaker.platform.Services;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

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
        
        return CraftTweakerAPI.getAccessibleElementsProvider().server().hasRegistryAccess();
    }
    
    public static Optional<LootTable> find(final ResourceLocation id) {
        
        return registry().getOptional(ResourceKey.create(Registries.LOOT_TABLE, id));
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
        final LootTable table = LootTable.DIRECT_CODEC.parse(readOps(), LootJson.with(new JsonObject(), "type", type.toString())).getOrThrow(IllegalArgumentException::new);
        // The type is read leniently, so a wrong one has to be found by looking at the result
        final JsonElement read = LootTable.DIRECT_CODEC.encodeStart(ops(), table).getOrThrow(IllegalArgumentException::new).getAsJsonObject().get("type");
        final String readType = read == null ? "minecraft:generic" : read.getAsString();
        if(!readType.equals(type.toString())) {
            throw new IllegalArgumentException("There is no loot table type '" + type + "'");
        }
        if(!(registry() instanceof final MappedRegistry<LootTable> registry)) {
            throw new IllegalStateException("The loot tables of this game cannot be extended");
        }
        final AccessMappedRegistry access = (AccessMappedRegistry) registry;
        final boolean frozen = access.crafttweaker$isFrozen();
        access.crafttweaker$setFrozen(false);
        try {
            final Holder.Reference<LootTable> holder = registry.register(ResourceKey.create(Registries.LOOT_TABLE, id), table, RegistrationInfo.BUILT_IN);
            ((AccessHolderReference<LootTable>) holder).crafttweaker$bindTags(Set.of());
        } finally {
            access.crafttweaker$setFrozen(frozen);
        }
        Services.PLATFORM.setLootTableId(table, id);
    }
    
    private static Registry<LootTable> registry() {
        
        return registryAccess().registryOrThrow(Registries.LOOT_TABLE);
    }
    
    private static RegistryAccess registryAccess() {
        
        return CraftTweakerAPI.getAccessibleElementsProvider().server().registryAccess();
    }
    
    public static DynamicOps<JsonElement> ops() {
        
        return registryAccess().createSerializationContext(LootJson.OPS);
    }
    
    /**
     * Loot tables load before tags do, so tags are created on demand, just like the game does it for data packs.
     */
    private static DynamicOps<JsonElement> readOps() {
        
        final RegistryAccess access = registryAccess();
        return new HolderLookup.Provider() {
            
            @Override
            public Stream<ResourceKey<? extends Registry<?>>> listRegistries() {
                
                return access.listRegistries();
            }
            
            @Override
            public <T> Optional<HolderLookup.RegistryLookup<T>> lookup(final ResourceKey<? extends Registry<? extends T>> key) {
                
                return access.<T> registry(key).map(Registry::asTagAddingLookup);
            }
        }.createSerializationContext(LootJson.OPS);
    }
    
    private static List<LootPool> pools(final LootTable table) {
        
        return ((AccessLootTablePools) table).crafttweaker$getPools();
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
        
        return this.pool(pool).model().deepCopy();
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
        final JsonObject json = pool.model().deepCopy();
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
        
        ((AccessLootTablePools) table).crafttweaker$setPools(new ArrayList<>(this.pools.stream().map(it -> it.pool).toList()));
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
                if(entry.getAsJsonArray("children").isEmpty()) {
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
            case "minecraft:loot_table" -> plain(entry.get("value"), type);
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
                final JsonObject json = LootPool.CODEC.encodeStart(ops(), this.pool)
                        .getOrThrow(it -> new IllegalStateException("Unable to read the pool '" + this.name + "': " + it))
                        .getAsJsonObject();
                nameEntries(json);
                this.model = json;
            }
            return this.model;
        }
        
        private void update(final JsonObject json, final LootTable table) {
            
            // Only known by some mod loaders, and ignored by the others
            json.addProperty("name", this.name);
            final JsonObject clean = json.deepCopy();
            visitEntries(clean, it -> {
                it.remove(NAME);
                return false;
            });
            final LootPool decoded = LootPool.CODEC.parse(readOps(), clean).getOrThrow(IllegalArgumentException::new);
            nameEntries(json);
            
            final ProblemReporter.Collector problems = new ProblemReporter.Collector();
            decoded.validate(new ValidationContext(problems, table.getParamSet(), registryAccess().asGetterLookup()));
            if(!problems.get().isEmpty()) {
                CraftTweakerAPI.getLogger("LootTweaker").warn("The pool '{}' may not work as intended: {}", this.name, problems.get());
            }
            this.pool = decoded;
            this.model = json;
        }
        
    }
    
}
