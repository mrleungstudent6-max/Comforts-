package com.blamejared.crafttweaker.api.ingredient;

import net.minecraft.world.item.ItemStack;
import java.util.Optional;
import com.blamejared.crafttweaker.api.ingredient.type.IIngredientEmpty;
import com.blamejared.crafttweaker.api.ingredient.type.IIngredientList;
import com.blamejared.crafttweaker.api.ingredient.type.IngredientCraftTweakerBase;
import com.blamejared.crafttweaker.api.ingredient.type.TagIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.mixin.common.access.item.AccessIngredient;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Arrays;

public class IngredientConverter {
    
    public static IIngredient fromIngredient(Ingredient ingredient) {
        
        //noinspection ConstantConditions
        if(((Object) ingredient) instanceof IngredientCraftTweakerBase base) {
            return base.getCrTIngredient();
        }
        
        if(Services.PLATFORM.isCustomIngredient(ingredient)) {
            return new IIngredientList(Services.PLATFORM.getCustomIngredientItems(ingredient)
                    .map(IItemStack::of)
                    .toArray(IIngredient[]::new));
        }
        
        return ((AccessIngredient) (Object) ingredient).crafttweaker$getValues()
                .unwrap()
                .map(TagIngredient::new, holders -> mergeIngredients(holders.stream()
                        .map(ItemStack::new)
                        .map(IItemStack::of)
                        .toArray(IIngredient[]::new)));
    }
    
    public static IIngredient fromIngredient(Optional<Ingredient> ingredient) {
        
        return ingredient.map(IngredientConverter::fromIngredient).orElseGet(IngredientConverter::empty);
    }
    
    private static IIngredient empty() {
        
        return IIngredientEmpty.INSTANCE;
    }
    
    private static IIngredient mergeIngredients(IIngredient... ingredients) {
        
        if(ingredients.length == 0) {
            return empty();
        }
        
        if(ingredients.length == 1) {
            return ingredients[0];
        }
        return new IIngredientList(ingredients);
    }
    
}
