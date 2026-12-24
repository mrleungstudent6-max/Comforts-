package com.blamejared.crafttweaker.mixin.common.access.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Mixin(HolderSet.Named.class)
public interface AccessHolderSetNamed {
    
    @Invoker("bind")
    void crafttweaker$bind(List<Holder<?>> contents);
    
}
