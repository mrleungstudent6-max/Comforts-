package com.blamejared.crafttweaker.mixin.common.access.recipe;

import com.google.common.collect.Multimap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.Map;

@Mixin(RecipeMap.class)
public interface AccessRecipeMap {
    
    @Invoker("<init>")
    static RecipeMap crafttweaker$create(Multimap<RecipeType<?>, RecipeHolder<?>> byType, Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> byKey) {
        
        throw new UnsupportedOperationException();
    }
    
    @Accessor("byType")
    Multimap<RecipeType<?>, RecipeHolder<?>> crafttweaker$getByType();
    
    @Accessor("byKey")
    Map<ResourceKey<Recipe<?>>, RecipeHolder<?>> crafttweaker$getByKey();
    
}
