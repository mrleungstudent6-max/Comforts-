package com.blamejared.crafttweaker.mixin.common.access.registry;

import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Collection;

@Mixin(Holder.Reference.class)
public interface AccessHolderReference<T> {
    
    @Invoker("bindTags")
    void crafttweaker$bindTags(Collection<TagKey<T>> tags);
    
}
