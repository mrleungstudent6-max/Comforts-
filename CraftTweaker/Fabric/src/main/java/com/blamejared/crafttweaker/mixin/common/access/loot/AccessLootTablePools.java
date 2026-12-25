package com.blamejared.crafttweaker.mixin.common.access.loot;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LootTable.class)
public interface AccessLootTablePools {
    
    @Accessor("pools")
    LootPool[] crafttweaker$getPools();
    
    @Final
    @Mutable
    @Accessor("pools")
    void crafttweaker$setPools(LootPool[] pools);
    
}
