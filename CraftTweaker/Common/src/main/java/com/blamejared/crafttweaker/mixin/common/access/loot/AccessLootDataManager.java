package com.blamejared.crafttweaker.mixin.common.access.loot;

import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootDataId;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(LootDataManager.class)
public interface AccessLootDataManager {
    
    @Accessor("elements")
    Map<LootDataId<?>, ?> crafttweaker$getElements();
    
    @Accessor("elements")
    void crafttweaker$setElements(Map<LootDataId<?>, ?> elements);
    
    @Accessor("typeKeys")
    Multimap<LootDataType<?>, ResourceLocation> crafttweaker$getTypeKeys();
    
    @Accessor("typeKeys")
    void crafttweaker$setTypeKeys(Multimap<LootDataType<?>, ResourceLocation> typeKeys);
    
}
