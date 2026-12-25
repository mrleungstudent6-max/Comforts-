package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.mixin.common.access.loot.AccessLootDataManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.gson.Gson;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.Deserializers;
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
    
    static final Gson GSON = Deserializers.createLootTableSerializer().create();
    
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
        
        final AccessLootDataManager access = (AccessLootDataManager) manager();
        final Map<LootDataId<?>, Object> elements = new HashMap<>(access.crafttweaker$getElements());
        elements.put(new LootDataId<>(LootDataType.TABLE, id), table);
        access.crafttweaker$setElements(elements);
        final Multimap<LootDataType<?>, ResourceLocation> keys = HashMultimap.create(access.crafttweaker$getTypeKeys());
        keys.put(LootDataType.TABLE, id);
        access.crafttweaker$setTypeKeys(keys);
    }
    
    static Collection<String> problems(final LootPool pool, final LootTable table) {
        
        final ValidationContext context = new ValidationContext(table.getParamSet(), manager());
        pool.validate(context);
        return context.getProblems().entries().stream().map(it -> it.getKey() + ": " + it.getValue()).toList();
    }
    
}
