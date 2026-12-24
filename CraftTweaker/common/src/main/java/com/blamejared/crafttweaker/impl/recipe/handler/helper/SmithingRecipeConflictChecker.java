package com.blamejared.crafttweaker.impl.recipe.handler.helper;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SmithingRecipe;
import java.util.Optional;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.IngredientUtil;

public final class SmithingRecipeConflictChecker {
    
    
    public static boolean doesConflict(final IRecipeManager<?> manager, final SmithingRecipe first, final SmithingRecipe second) {
        
        return canConflict(first.templateIngredient(), second.templateIngredient())
                && IngredientUtil.canConflict(first.baseIngredient(), second.baseIngredient())
                && canConflict(first.additionIngredient(), second.additionIngredient());
    }
    
    private static boolean canConflict(final Optional<Ingredient> first, final Optional<Ingredient> second) {
        
        if(first.isEmpty() || second.isEmpty()) {
            return first.isEmpty() && second.isEmpty();
        }
        return IngredientUtil.canConflict(first.get(), second.get());
    }
    
}
