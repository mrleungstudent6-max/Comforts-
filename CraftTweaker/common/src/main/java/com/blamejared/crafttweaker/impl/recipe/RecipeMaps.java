package com.blamejared.crafttweaker.impl.recipe;

import com.blamejared.crafttweaker.mixin.common.access.recipe.AccessRecipeManager;
import com.blamejared.crafttweaker.mixin.common.access.recipe.AccessRecipeMap;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Access to the raw content of a {@link RecipeManager}.
 */
public final class RecipeMaps {
    
    private RecipeMaps() {}
    
    public static Multimap<RecipeType<?>, RecipeHolder<?>> byType(final RecipeManager manager) {
        
        return access(manager).crafttweaker$getByType();
    }
    
    public static Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey(final RecipeManager manager) {
        
        return access(manager).crafttweaker$getByKey();
    }
    
    /**
     * Replaces the immutable maps of the manager with mutable ones that keep the order of the recipes.
     */
    public static void makeMutable(final RecipeManager manager) {
        
        ((AccessRecipeManager) manager).crafttweaker$setRecipes(AccessRecipeMap.crafttweaker$create(
                LinkedHashMultimap.create(byType(manager)),
                new LinkedHashMap<>(byKey(manager))
        ));
    }
    
    private static AccessRecipeMap access(final RecipeManager manager) {
        
        return (AccessRecipeMap) ((AccessRecipeManager) manager).crafttweaker$getRecipes();
    }
    
}
