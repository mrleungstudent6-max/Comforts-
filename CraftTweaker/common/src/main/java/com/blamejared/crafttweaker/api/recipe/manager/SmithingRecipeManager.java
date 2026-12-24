package com.blamejared.crafttweaker.api.recipe.manager;

import java.util.Optional;
import java.util.Arrays;
import net.minecraft.world.item.crafting.SmithingTrimRecipe;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Registry;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.openzen.zencode.java.ZenCodeGlobals;
import org.openzen.zencode.java.ZenCodeType;

/**
 * @docParam this smithing
 */
@ZenRegister
@ZenCodeType.Name("crafttweaker.api.recipe.SmithingRecipeManager")
@Document("vanilla/api/recipe/manager/SmithingRecipeManager")
public class SmithingRecipeManager implements IRecipeManager<SmithingRecipe> {
    
    @ZenCodeGlobals.Global("smithing")
    public static final SmithingRecipeManager INSTANCE = new SmithingRecipeManager();
    
    private static final String TEMPLATE_SUFFIX = "_armor_trim_smithing_template";
    
    private SmithingRecipeManager() {}
    
    /**
     * Adds a new trim recipe to the smithing table.
     *
     * @param recipeName Name of the recipe.
     * @param template   The template to use.
     * @param base       The initial ingredient for the recipe.
     * @param addition   The item added to the base item.
     *
     * @docParam recipeName "recipe_name"
     * @docParam result <item:minecraft:golden_apple>
     * @docParam base <item:minecraft:apple>
     * @docParam addition <tag:item:forge:ingots/gold>
     */
    @ZenCodeType.Method
    public void addTrimRecipe(String recipeName, IIngredient template, IIngredient base, IIngredient addition) {
        
        addTrimRecipe(recipeName, template, base, addition, findPattern(template));
    }
    
    /**
     * Adds a trim recipe that applies the given pattern.
     *
     * @param recipeName The name of the recipe.
     * @param template   The template ingredient.
     * @param base       The base ingredient.
     * @param addition   The addition ingredient, which has to provide a trim material.
     * @param pattern    The pattern to apply.
     *
     * @docParam recipeName "sentry_from_diamond"
     * @docParam template <item:minecraft:diamond>
     * @docParam base <item:minecraft:iron_chestplate>
     * @docParam addition <item:minecraft:redstone>
     * @docParam pattern pattern
     */
    @ZenCodeType.Method
    public void addTrimRecipe(String recipeName, IIngredient template, IIngredient base, IIngredient addition, TrimPattern pattern) {
        
        final SmithingRecipe recipe = new SmithingTrimRecipe(RecipeUtil.commonInfo(), template.asVanillaIngredient(), base.asVanillaIngredient(), addition.asVanillaIngredient(), Services.REGISTRY.holderOrThrow(Registries.TRIM_PATTERN, pattern));
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, createHolder(fixRecipeId(recipeName), recipe), "trim"));
    }
    
    /**
     * Adds a new transform recipe to the smithing table.
     *
     * @param recipeName Name of the recipe.
     * @param result     The item created by the recipe.
     * @param template   The template to use.
     * @param base       The initial ingredient for the recipe.
     * @param addition   The item added to the base item.
     *
     * @docParam recipeName "recipe_name"
     * @docParam result <item:minecraft:golden_apple>
     * @docParam base <item:minecraft:apple>
     * @docParam addition <tag:item:forge:ingots/gold>
     */
    @ZenCodeType.Method
    public void addTransformRecipe(String recipeName, IItemStack result, IIngredient template, IIngredient base, IIngredient addition) {
        
        final SmithingRecipe recipe = new SmithingTransformRecipe(RecipeUtil.commonInfo(), template.asOptionalVanillaIngredient(), base.asVanillaIngredient(), addition.asOptionalVanillaIngredient(), RecipeUtil.template(result));
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, createHolder(fixRecipeId(recipeName), recipe), "transform"));
    }
    
    /**
     * Finds the pattern that belongs to a smithing template, which is named after the pattern that it applies.
     */
    public static TrimPattern findPattern(IIngredient template) {
        
        final Registry<TrimPattern> patterns = Services.REGISTRY.registryOrThrow(Registries.TRIM_PATTERN);
        return Arrays.stream(template.getItems())
                .map(it -> BuiltInRegistries.ITEM.getKey(it.getDefinition()))
                .filter(it -> it.getPath().endsWith(TEMPLATE_SUFFIX))
                .map(it -> it.withPath(path -> path.substring(0, path.length() - TEMPLATE_SUFFIX.length())))
                .map(patterns::getOptional)
                .flatMap(Optional::stream)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unable to find the trim pattern for the template " + template.getCommandString() + ", specify a pattern"));
    }
    
    @Override
    public RecipeType<SmithingRecipe> getRecipeType() {
        
        return RecipeType.SMITHING;
    }
    
}
