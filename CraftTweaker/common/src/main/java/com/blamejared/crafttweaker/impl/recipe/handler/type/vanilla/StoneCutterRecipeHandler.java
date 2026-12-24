package com.blamejared.crafttweaker.impl.recipe.handler.type.vanilla;

import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.component.BuiltinRecipeComponents;
import com.blamejared.crafttweaker.api.recipe.component.IDecomposedRecipe;
import com.blamejared.crafttweaker.api.recipe.handler.IRecipeHandler;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.util.ItemStackUtil;
import com.blamejared.crafttweaker.api.util.StringUtil;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.StonecutterRecipe;

import java.util.Optional;

@IRecipeHandler.For(StonecutterRecipe.class)
public final class StoneCutterRecipeHandler implements IRecipeHandler<StonecutterRecipe> {
    
    @Override
    public String dumpToCommandString(final IRecipeManager<? super StonecutterRecipe> manager, final RegistryAccess registryAccess, final RecipeHolder<StonecutterRecipe> holder) {
        
        StonecutterRecipe recipe = holder.value();
        return String.format(
                "stoneCutter.addRecipe(%s, %s, %s);",
                StringUtil.quoteAndEscape(holder.id().identifier()),
                ItemStackUtil.getCommandString(RecipeUtil.getResultItem(recipe)),
                IIngredient.fromIngredient(recipe.input()).getCommandString()
        );
    }
    
    @Override
    public <U extends Recipe<?>> boolean doesConflict(final IRecipeManager<? super StonecutterRecipe> manager, final StonecutterRecipe firstRecipe, final U secondRecipe) {
        
        return false;
    }
    
    @Override
    public Optional<IDecomposedRecipe> decompose(final IRecipeManager<? super StonecutterRecipe> manager, final RegistryAccess registryAccess, final StonecutterRecipe recipe) {
        
        final IIngredient input = IIngredient.fromIngredient(recipe.input());
        final IDecomposedRecipe decomposedRecipe = IDecomposedRecipe.builder()
                .with(BuiltinRecipeComponents.Input.INGREDIENTS, input)
                .with(BuiltinRecipeComponents.Output.ITEMS, IItemStack.of(RecipeUtil.getResultItem(recipe)))
                .build();
        return Optional.of(decomposedRecipe);
    }
    
    @Override
    public Optional<StonecutterRecipe> recompose(final IRecipeManager<? super StonecutterRecipe> manager, final RegistryAccess registryAccess, final IDecomposedRecipe recipe) {
        
        final IIngredient input = recipe.getOrThrowSingle(BuiltinRecipeComponents.Input.INGREDIENTS);
        final IItemStack output = recipe.getOrThrowSingle(BuiltinRecipeComponents.Output.ITEMS);
        return Optional.of(new StonecutterRecipe(RecipeUtil.commonInfo(), input.asVanillaIngredient(), RecipeUtil.template(output)));
    }
    
}
