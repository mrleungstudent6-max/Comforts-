package com.blamejared.crafttweaker.mixin.common.transform.recipe;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collection;

@Mixin(RecipeManager.class)
public abstract class MixinRecipeManager {
    
    @Shadow
    @Final
    private RecipeMap recipes;
    
    // The game collects these before scripts run
    @ModifyReturnValue(method = "getLearnableRecipes", at = @At("RETURN"))
    private Collection<RecipeHolder<?>> crafttweaker$includeScripts(final Collection<RecipeHolder<?>> original) {
        
        return this.recipes.values().stream().filter(it -> !it.value().isSpecial()).toList();
    }
    
}
