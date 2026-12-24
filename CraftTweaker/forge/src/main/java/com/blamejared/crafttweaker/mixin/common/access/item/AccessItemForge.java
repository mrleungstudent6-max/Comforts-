package com.blamejared.crafttweaker.mixin.common.access.item;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Item.class)
public interface AccessItemForge {
    
    @Accessor(value = "builtComponents", remap = false)
    void crafttweaker$setBuiltComponents(DataComponentMap components);
    
}
