package com.blamejared.crafttweaker.mixin.common.access.recipe;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RecipeManager.class)
public interface AccessRecipeManager {
    
    @Accessor("recipes")
    RecipeMap crafttweaker$getRecipes();
    
    @Mutable
    @Accessor("recipes")
    void crafttweaker$setRecipes(RecipeMap recipes);
    
}
