package com.blamejared.crafttweaker.impl.loot.tweak;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootSerializers;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.LootTableManager;
import net.minecraft.loot.ValidationTracker;
import net.minecraft.resources.DataPackRegistries;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.ForgeHooks;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The loot tables of the server, the only part of the loot tweaks that knows how this Minecraft version stores them.
 */
public final class LoadedLootTables {
    
    static final Gson GSON = LootSerializers.func_237388_c_().create();
    
    private static DataPackRegistries resources;
    
    private LoadedLootTables() {}
    
    /**
     * Called when the server starts to read its data, also on a reload.
     */
    public static void setResources(final DataPackRegistries loading) {
        
        resources = loading;
    }
    
    static boolean available() {
        
        return resources != null;
    }
    
    private static LootTableManager manager() {
        
        return resources.getLootTableManager();
    }
    
    public static Collection<ResourceLocation> ids() {
        
        return available() ? manager().getLootTableKeys() : Collections.emptySet();
    }
    
    static Optional<LootTable> find(final ResourceLocation id) {
        
        return Optional.ofNullable(manager().registeredLootTables.get(id));
    }
    
    static void add(final ResourceLocation id, final LootTable table) {
        
        final Map<ResourceLocation, LootTable> tables = new HashMap<>(manager().registeredLootTables);
        tables.put(id, table);
        manager().registeredLootTables = tables;
        if(table.getLootTableId() == null) {
            table.setLootTableId(id);
        }
    }
    
    static LootTable read(final ResourceLocation id, final JsonObject json) {
        
        // Forge only reads pools while it knows which table they belong to
        return ForgeHooks.loadLootTable(GSON, id, json, true, manager());
    }
    
    static List<LootPool> pools(final LootTable table) {
        
        return new ArrayList<>(table.pools);
    }
    
    static void setPools(final LootTable table, final List<LootPool> pools) {
        
        table.pools = new ArrayList<>(pools);
    }
    
    static Collection<String> problems(final LootPool pool, final LootTable table) {
        
        final ValidationTracker context = new ValidationTracker(table.getParameterSet(), resources.getLootPredicateManager()::func_227517_a_, manager()::getLootTableFromLocation);
        pool.func_227505_a_(context);
        return context.getProblems().entries().stream().map(it -> it.getKey() + ": " + it.getValue()).collect(Collectors.toList());
    }
    
}
