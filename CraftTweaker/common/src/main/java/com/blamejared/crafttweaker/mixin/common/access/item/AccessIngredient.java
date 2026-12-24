package com.blamejared.crafttweaker.mixin.common.access.item;

import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Ingredient.class)
public interface AccessIngredient {
    
    @Accessor("values")
    HolderSet<Item> crafttweaker$getValues();
    
}
