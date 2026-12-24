package com.blamejared.crafttweaker.mixin.common.access.neoforge;

import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.BaseMappedRegistry;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(value = BaseMappedRegistry.class, remap = false)
public interface AccessBaseMappedRegistry<T> {
    
    @Accessor("dataMaps")
    Map<DataMapType<T, ?>, Map<ResourceKey<T>, ?>> crafttweaker$getDataMaps();
    
}
