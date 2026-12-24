package com.blamejared.crafttweaker.mixin.common.access.registry;

import net.minecraft.core.HolderSet;
import net.minecraft.core.MappedRegistry;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MappedRegistry.class)
public interface AccessMappedRegistryTags<T> {
    
    @Invoker("getOrCreateTagForRegistration")
    HolderSet.Named<T> crafttweaker$getOrCreateTag(TagKey<T> tag);
    
}
