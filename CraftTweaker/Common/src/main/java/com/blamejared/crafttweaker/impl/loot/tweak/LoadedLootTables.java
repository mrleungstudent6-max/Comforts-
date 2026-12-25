package com.blamejared.crafttweaker.impl.loot.tweak;

import net.minecraft.server.ServerResources;
import com.blamejared.crafttweaker.mixin.common.access.loot.AccessLootTables;
import com.google.gson.Gson;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Deserializers;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTables;
import net.minecraft.world.level.storage.loot.ValidationContext;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The loot tables of the server, the only part of the loot tweaks that knows how this Minecraft version stores them.
 */
public final class LoadedLootTables {
    
    static final Gson GSON = Deserializers.createLootTableSerializer().create();
    
    private static ServerResources resources;
    
    private LoadedLootTables() {}
    
    /**
     * Called when the server starts to read its data, also on a reload.
     */
    public static void setResources(final ServerResources loading) {
        
        resources = loading;
    }
    
    static boolean available() {
        
        return resources != null;
    }
    
    private static LootTables manager() {
        
        return resources.getLootTables();
    }
    
    private static Map<ResourceLocation, LootTable> tables() {
        
        return ((AccessLootTables) manager()).crafttweaker$getTables();
    }
    
    public static Collection<ResourceLocation> ids() {
        
        return manager().getIds();
    }
    
    static Optional<LootTable> find(final ResourceLocation id) {
        
        return Optional.ofNullable(tables().get(id));
    }
    
    static void add(final ResourceLocation id, final LootTable table) {
        
        final Map<ResourceLocation, LootTable> tables = new HashMap<>(tables());
        tables.put(id, table);
        ((AccessLootTables) manager()).crafttweaker$setTables(tables);
    }
    
    static Collection<String> problems(final LootPool pool, final LootTable table) {
        
        final ValidationContext context = new ValidationContext(table.getParamSet(), resources.getPredicateManager()::get, tables()::get);
        pool.validate(context);
        return context.getProblems().entries().stream().map(it -> it.getKey() + ": " + it.getValue()).toList();
    }
    
}
