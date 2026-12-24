package com.blamejared.crafttweaker.natives.recipe.type;

import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.IngredientConverter;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.impl.helper.AccessibleElementsProvider;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import com.google.common.collect.Lists;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import org.openzen.zencode.java.ZenCodeType;

import java.util.List;

@ZenRegister
@Document("vanilla/api/recipe/type/Recipe")
@NativeTypeRegistration(value = Recipe.class, zenCodeName = "crafttweaker.api.recipe.type.Recipe")
public class ExpandRecipe {
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("ingredients")
    public static List<IIngredient> getIngredients(Recipe<?> internal) {
        
        return Lists.transform(internal.placementInfo().ingredients(), IngredientConverter::fromIngredient);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("isSpecial")
    public static boolean isSpecial(Recipe<?> internal) {
        
        return internal.isSpecial();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("group")
    public static String getGroup(Recipe<?> internal) {
        
        return internal.group();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("isIncomplete")
    public static boolean isIncomplete(Recipe<?> internal) {
        
        return internal.placementInfo().isImpossibleToPlace();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("resultItem")
    public static IItemStack getResultItem(Recipe<?> internal) {
        
        return IItemStack.of(RecipeUtil.getResultItem(internal));
    }
    
}
