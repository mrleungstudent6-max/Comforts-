package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.mixin.common.access.loot.AccessLootDataManager;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.loot.ILootTableIdHolder;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.ValidationContext;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * The loot tables of the server, the only part of the loot tweaks that knows how this Minecraft version stores them.
 */
public final class LoadedLootTables {
    
    static <T> JsonElement write(final Codec<T> codec, final T object) {
        
        return orThrow(codec.encodeStart(JsonOps.INSTANCE, object));
    }
    
    static <T> T read(final Codec<T> codec, final JsonElement json) {
        
        return orThrow(codec.parse(JsonOps.INSTANCE, json));
    }
    
    private static <T> T orThrow(final DataResult<T> result) {
        
        result.error().ifPresent(it -> {
            throw new IllegalArgumentException(it.message());
        });
        return result.result().orElseThrow();
    }
    
    private LoadedLootTables() {}
    
    static boolean available() {
        
        return CraftTweakerAPI.getAccessibleElementsProvider().server().hasResources();
    }
    
    private static LootDataManager manager() {
        
        return CraftTweakerAPI.getAccessibleElementsProvider().server().resources().getLootData();
    }
    
    public static Collection<ResourceLocation> ids() {
        
        return manager().getKeys(LootDataType.TABLE);
    }
    
    static Optional<LootTable> find(final ResourceLocation id) {
        
        return Optional.ofNullable(manager().getElement(LootDataType.TABLE, id));
    }
    
    static void add(final ResourceLocation id, final LootTable table) {
        
        // Rolling a table without its ID fails, tables of data packs get theirs while they load
        GenericUtil.<ILootTableIdHolder.Mutable> uncheck(table).crafttweaker$tableId(id);
        final AccessLootDataManager access = (AccessLootDataManager) manager();
        final Map<LootDataId<?>, Object> elements = new HashMap<>(access.crafttweaker$getElements());
        elements.put(new LootDataId<>(LootDataType.TABLE, id), table);
        access.crafttweaker$setElements(elements);
        final Multimap<LootDataType<?>, ResourceLocation> keys = HashMultimap.create(access.crafttweaker$getTypeKeys());
        keys.put(LootDataType.TABLE, id);
        access.crafttweaker$setTypeKeys(keys);
    }
    
    static Collection<String> problems(final LootPool pool, final LootTable table) {
        
        final ProblemReporter.Collector problems = new ProblemReporter.Collector();
        pool.validate(new ValidationContext(problems, table.getParamSet(), manager()));
        return problems.get().entries().stream().map(it -> it.getKey() + ": " + it.getValue()).toList();
    }
    
}
