package com.blamejared.crafttweaker.impl.recipe.handler.type.vanilla;

import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.api.util.ItemStackUtil;
import com.blamejared.crafttweaker.api.util.StringUtil;
import com.blamejared.crafttweaker.impl.helper.AccessibleElementsProvider;
import com.blamejared.crafttweaker.impl.recipe.handler.helper.SmithingRecipeConflictChecker;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;

import java.util.List;
import java.util.Optional;

@IRecipeHandler.For(SmithingTransformRecipe.class)
public final class SmithingTransformRecipeHandler implements IRecipeHandler<SmithingTransformRecipe> {
    
    @Override
    public String dumpToCommandString(final IRecipeManager<? super SmithingTransformRecipe> manager, final RegistryAccess registryAccess, final RecipeHolder<SmithingTransformRecipe> holder) {
        
        SmithingTransformRecipe recipe = holder.value();
        return String.format(
                "smithing.addTransformRecipe(%s, %s, %s, %s, %s);",
                StringUtil.quoteAndEscape(holder.id().identifier()),
                ItemStackUtil.getCommandString(RecipeUtil.getResultItem(recipe)),
                IIngredient.fromIngredient(recipe.templateIngredient())
                        .getCommandString(),
                IIngredient.fromIngredient(recipe.baseIngredient())
                        .getCommandString(),
                IIngredient.fromIngredient(recipe.additionIngredient())
                        .getCommandString()
        );
    }
    
    @Override
    public <U extends Recipe<?>> boolean doesConflict(final IRecipeManager<? super SmithingTransformRecipe> manager, final SmithingTransformRecipe firstRecipe, final U secondRecipe) {
        
        if(!(secondRecipe instanceof SmithingRecipe)) {
            return false;
        }
        return SmithingRecipeConflictChecker.doesConflict(manager, firstRecipe, GenericUtil.uncheck(secondRecipe));
    }
    
    @Override
    public Optional<IDecomposedRecipe> decompose(final IRecipeManager<? super SmithingTransformRecipe> manager, final RegistryAccess registryAccess, final SmithingTransformRecipe recipe) {
        
                final IIngredient template = IIngredient.fromIngredient(recipe.templateIngredient());
        final IIngredient base = IIngredient.fromIngredient(recipe.baseIngredient());
        final IIngredient addition = IIngredient.fromIngredient(recipe.additionIngredient());
        final IDecomposedRecipe decomposed = IDecomposedRecipe.builder()
                .with(BuiltinRecipeComponents.Input.INGREDIENTS, List.of(template, base, addition))
                .with(BuiltinRecipeComponents.Output.ITEMS, IItemStack.of(RecipeUtil.getResultItem(recipe)))
                .build();
        
        return Optional.of(decomposed);
    }
    
    @Override
    public Optional<SmithingTransformRecipe> recompose(final IRecipeManager<? super SmithingTransformRecipe> manager, final RegistryAccess registryAccess, final IDecomposedRecipe recipe) {
        
        final List<IIngredient> ingredients = recipe.getOrThrow(BuiltinRecipeComponents.Input.INGREDIENTS);
        final IItemStack output = recipe.getOrThrowSingle(BuiltinRecipeComponents.Output.ITEMS);
        
        if(ingredients.size() != 3) {
            throw new IllegalArgumentException("Invalid inputs: expected three ingredients for recipe, but got " + ingredients.size() + ": " + ingredients);
        }
        if(ingredients.get(1).isEmpty()) {
            throw new IllegalArgumentException("Invalid inputs: empty base ingredient");
        }
        if(output.isEmpty()) {
            throw new IllegalArgumentException("Invalid outputs: empty item");
        }
        final Optional<Ingredient> template = ingredients.get(0).asOptionalVanillaIngredient();
        final Ingredient base = ingredients.get(1).asVanillaIngredient();
        final Optional<Ingredient> addition = ingredients.get(2).asOptionalVanillaIngredient();
        return Optional.of(new SmithingTransformRecipe(RecipeUtil.commonInfo(), template, base, addition, RecipeUtil.template(output)));
    }
    
}
