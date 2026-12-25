package com.blamejared.crafttweaker.mixin.common.access.loot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootTables;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(LootTables.class)
public interface AccessLootTables {
    
    @Accessor("tables")
    Map<ResourceLocation, LootTable> crafttweaker$getTables();
    
    @Accessor("tables")
    void crafttweaker$setTables(Map<ResourceLocation, LootTable> tables);
    
}
