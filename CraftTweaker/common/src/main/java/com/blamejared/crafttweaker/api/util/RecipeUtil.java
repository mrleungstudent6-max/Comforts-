package com.blamejared.crafttweaker.api.util;

import net.minecraft.world.item.crafting.BrewingRecipe;
import com.blamejared.crafttweaker.api.item.IItemStack;
import java.util.Optional;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.context.ContextMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.type.IIngredientEmpty;
import com.google.common.collect.Sets;
import com.google.gson.JsonSyntaxException;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RecipeUtil {
    
    public static IIngredient[][] shrink(IIngredient[][] ingredients) {
        
        int top = ingredients.length;
        int left = Integer.MAX_VALUE;
        int right = 0;
        int bottom = 0;
        
        for(int rowI = 0; rowI < ingredients.length; rowI++) {
            IIngredient[] row = ingredients[rowI];
            for(int colI = 0; colI < row.length; colI++) {
                IIngredient ingredient = row[colI];
                if(ingredient != null && !ingredient.isEmpty()) {
                    top = Math.min(top, rowI);
                    bottom = Math.max(bottom, rowI);
                    left = Math.min(left, colI);
                    right = Math.max(right, colI);
                }
            }
        }
        if(left == Integer.MAX_VALUE) {
            return new IIngredient[0][0];
        }
        
        IIngredient[][] output = new IIngredient[bottom - top + 1][right - left + 1];
        
        for(int rowI = 0; rowI < output.length; rowI++) {
            IIngredient[] row = output[rowI];
            for(int colI = 0; colI < row.length; colI++) {
                if(ingredients[top + rowI].length <= left + colI) {
                    output[rowI][colI] = IIngredientEmpty.getInstance();
                } else {
                    output[rowI][colI] = ingredients[top + rowI][left + colI];
                }
            }
        }
        return output;
    }
    
    public static IIngredient[][] inflate(final List<IIngredient> flattened, final int width, final int height) {
        
        final IIngredient[][] inflated = new IIngredient[height][width];
        int ingredientIndex = 0;
        for(int row = 0; row < height; row++) {
            for(int col = 0; col < width; col++, ingredientIndex++) {
                inflated[row][col] = flattened.get(ingredientIndex);
            }
        }
        
        return inflated;
    }
    
    public static List<IIngredient> flatten(final IIngredient[][] ingredients, final int width, final int height) {
        
        final int size;
        final List<IIngredient> flattened = Arrays.asList(new IIngredient[size = width * height]);
        for(int i = 0; i < size; ++i) {
            flattened.set(i, ingredients[i / width][i % width]);
        }
        return flattened;
    }
    
    public static ShapedRecipePattern createPattern(IIngredient[][] ingredients) {
        
        int width = ArrayUtil.getMaxWidth(ingredients);
        int height = ingredients.length;
        
        return createPattern(ArrayUtil.flattenToNNL(width, height, ingredients, Optional::empty, it -> it == null ? Optional.empty() : it.asOptionalVanillaIngredient()), width, height);
    }
    
    public static ShapedRecipePattern createPattern(List<Optional<Ingredient>> flatIngredients, int width, int height) {
        
        char start = 'a';
        Map<Character, Ingredient> keys = new HashMap<>();
        List<String> pattern = new LinkedList<>();
        int ingredientIndex = 0;
        for(int row = 0; row < height; row++) {
            StringBuilder rowPattern = new StringBuilder();
            for(int col = 0; col < width; col++) {
                Optional<Ingredient> ingredient = flatIngredients.get(ingredientIndex++);
                if(ingredient.isEmpty()) {
                    rowPattern.append(" ");
                } else {
                    char key = start++;
                    keys.put(key, ingredient.get());
                    rowPattern.append(key);
                }
            }
            pattern.add(rowPattern.toString());
        }
        
        return ShapedRecipePattern.of(keys, pattern);
    }
    
    public static IIngredient[][] dissolvePattern(String[] pattern, Map<String, IIngredient> keys, int width, int height) {
        
        // " " is reserved for empty
        keys.put(" ", IIngredientEmpty.INSTANCE);
        IIngredient[][] ingredients = new IIngredient[height][width];
        Set<String> set = Sets.newHashSet(keys.keySet());
        set.remove(" ");
        
        
        for(int row = 0; row < pattern.length; ++row) {
            for(int col = 0; col < pattern[row].length(); ++col) {
                String s = pattern[row].substring(col, col + 1);
                IIngredient ingredient = keys.get(s);
                if(ingredient == null) {
                    throw new IllegalArgumentException("Pattern references symbol '" + s + "' but it is not defined in the key");
                }
                
                set.remove(s);
                ingredients[row][col] = ingredient;
            }
        }
        
        if(!set.isEmpty()) {
            throw new JsonSyntaxException("Key defines symbols that aren't used in pattern: " + set);
        } else {
            return ingredients;
        }
    }
    
    public static ResourceKey<Recipe<?>> key(final Identifier id) {
        
        return ResourceKey.create(Registries.RECIPE, id);
    }
    
    public static Identifier id(final ResourceKey<Recipe<?>> key) {
        
        return key.identifier();
    }
    
    /**
     * Gets the item that the recipe is displayed as producing.
     *
     * @return The displayed result, or an empty stack if the recipe has a dynamic result.
     */
    public static ItemStack getResultItem(final Recipe<?> recipe) {
        
        if(recipe instanceof BrewingRecipe brewing) {
            // These have no display
            return brewing.getOutput().create();
        }
        final List<RecipeDisplay> displays = recipe.display();
        if(displays.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final ContextMap context = ContextMap.builder()
                .set(SlotDisplayContext.REGISTRIES, CraftTweakerAPI.getAccessibleElementsProvider().registryAccess())
                .buildAndValidate(SlotDisplayContext.CONTEXT);
        return displays.getFirst().result().resolveForFirstStack(context);
    }
    
    /**
     * Gets the ingredients of a recipe, without empty slots.
     *
     * @return The ingredients, or an empty list if the recipe does not have static ingredients.
     */
    public static List<Ingredient> getIngredients(final Recipe<?> recipe) {
        
        if(recipe instanceof BrewingRecipe brewing) {
            return List.of(brewing.getInput().ingredient(), brewing.getReagent().ingredient());
        }
        return recipe.placementInfo().ingredients();
    }
    
    /**
     * Recipes store results as templates, which cannot be empty.
     */
    public static ItemStackTemplate template(final IItemStack stack) {
        
        if(stack.isEmpty()) {
            throw new IllegalArgumentException("The result of a recipe cannot be empty");
        }
        return ItemStackTemplate.fromNonEmptyStack(stack.getInternal());
    }
    
    public static Recipe.CommonInfo commonInfo() {
        
        return new Recipe.CommonInfo(true);
    }
    
    public static CraftingRecipe.CraftingBookInfo craftingInfo(final String group, final CraftingBookCategory category) {
        
        return new CraftingRecipe.CraftingBookInfo(category, group);
    }
    
}
