package com.blamejared.crafttweaker.api.recipe;

import java.util.function.Predicate;
import java.util.UUID;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.PotionIngredient;
import net.minecraft.world.item.crafting.BrewingRecipe;
import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker.api.action.recipe.ActionRemoveRecipe;
import com.blamejared.crafttweaker.api.action.recipe.ActionAddRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.world.item.alchemy.Potion;
import org.openzen.zencode.java.ZenCodeGlobals;
import org.openzen.zencode.java.ZenCodeType;

/**
 * @docParam this brewing
 */
@ZenRegister
@ZenCodeType.Name("crafttweaker.api.recipe.Brewing")
@Document("vanilla/api/recipe/brewing/Brewing")
public final class CTBrewing implements IRecipeManager<BrewingRecipe> {
    
    @ZenCodeGlobals.Global("brewing")
    public static final CTBrewing INSTANCE = new CTBrewing();
    
    private CTBrewing() {
        
    }
    
    /**
     * Adds a new brewing recipe to the Brewing Stand.
     *
     * @param output  The item that the recipe outputs.
     * @param reagent The reagent that is put in the top slot of the Brewing Stand.
     * @param input   The Ingredient that get brewed into the output. E.G. a Water bottle getting brewed into a Thick Potion.
     *
     * @docParam output <item:minecraft:dirt>
     * @docParam reagent <item:minecraft:apple>
     * @docParam input <item:minecraft:arrow>
     */
    @ZenCodeType.Method
    public void addRecipe(IItemStack output, IIngredient reagent, IIngredient input) {
        
        final String content = output.getCommandString() + "|" + reagent.getCommandString() + "|" + input.getCommandString();
        this.addRecipe("brewing/" + UUID.nameUUIDFromBytes(content.getBytes(StandardCharsets.UTF_8)), output, reagent, input);
    }
    
    /**
     * Adds a new brewing recipe with a name to the Brewing Stand.
     *
     * @param recipeName The name of the recipe.
     * @param output     The item that the recipe outputs.
     * @param reagent    The reagent that is put in the top slot of the Brewing Stand.
     * @param input      The Ingredient that get brewed into the output. E.G. a Water bottle getting brewed into a Thick Potion.
     *
     * @docParam recipeName "recipe_name"
     * @docParam output <item:minecraft:dirt>
     * @docParam reagent <item:minecraft:apple>
     * @docParam input <item:minecraft:arrow>
     */
    @ZenCodeType.Method
    public void addRecipe(String recipeName, IItemStack output, IIngredient reagent, IIngredient input) {
        
        final BrewingRecipe recipe = new BrewingRecipe(new PotionIngredient(input.asVanillaIngredient(), Optional.empty()), new PotionIngredient(reagent.asVanillaIngredient(), Optional.empty()), RecipeUtil.template(output));
        CraftTweakerAPI.apply(new ActionAddRecipe<>(this, createHolder(fixRecipeId(recipeName), recipe)));
    }
    
    /**
     * Removes a Potion to Potion recipe from the Brewing Stand. These are mainly the default vanilla recipes.
     *
     * @param output  The Potion that the recipe outputs.
     * @param reagent The reagent that is put in the top slot of the Brewing Stand.
     * @param input   The Potion ingredient that get brewed into the output. E.G. a Water bottle getting brewed into a Thick Potion.
     *
     * @docParam output <potion:minecraft:thick>
     * @docParam reagent <item:minecraft:glowstone_dust>
     * @docParam input <potion:minecraft:water>
     */
    @ZenCodeType.Method
    public void removeRecipe(Potion output, IItemStack reagent, Potion input) {
        
        this.removeMatching(recipe -> changesPotion(recipe) && outputs(recipe, output)
                && accepts(recipe, input)
                && recipe.getReagent().test(reagent.getInternal()), "an input of: " + name(input) + ", output of: " + name(output) + " and a reagent of: " + reagent.getCommandString());
    }
    
    /**
     * Removes an ItemStack to ItemStack recipe from the Brewing Stand. These are mainly potions added by mods.
     *
     * @param output  The ItemStack that the recipe outputs.
     * @param reagent The reagent that is put in the top slot of the Brewing Stand.
     * @param input   The Ingredient that get brewed into the output. E.G. a Water bottle getting brewed into a Thick Potion.
     *
     * @docParam output <item:minecraft:glass>
     * @docParam reagent <item:minecraft:diamond>
     * @docParam input <item:minecraft:stick>
     */
    @ZenCodeType.Method
    public void removeRecipe(IItemStack output, IItemStack reagent, IItemStack input) {
        
        this.removeMatching(recipe -> output.matches(IItemStack.of(recipe.getOutput().create()))
                && recipe.getInput().test(input.getInternal())
                && recipe.getReagent().test(reagent.getInternal()), "an input of: " + input.getCommandString() + ", output of: " + output.getCommandString() + " and a reagent of: " + reagent.getCommandString());
    }
    
    /**
     * Removes recipes from the Brewing Stand based on their Reagent (The item in the top slot).
     *
     * @param reagent The reagent of the recipes to remove.
     *
     * @docParam reagent <item:minecraft:golden_carrot>
     */
    @ZenCodeType.Method
    public void removeRecipeByReagent(IItemStack reagent) {
        
        this.removeMatching(recipe -> recipe.getReagent().test(reagent.getInternal()), "a reagent of: " + reagent.getCommandString());
    }
    
    /**
     * Removes recipes from the Brewing Stand based on their Input (The ItemStack that goes in the bottom 3 slots). E.G. A water bottle in Vanilla brewing recipes
     *
     * @param input The input of the recipes to remove.
     *
     * @docParam input <item:minecraft:glass>
     */
    @ZenCodeType.Method
    public void removeRecipeByInput(IItemStack input) {
        
        this.removeMatching(recipe -> recipe.getInput().test(input.getInternal()), "an input of: " + input.getCommandString());
    }
    
    /**
     * Removes recipes from the Brewing Stand based on their output Potion. These are mainly the default vanilla recipes.
     *
     * @param output The potion of the recipes to remove.
     *
     * @docParam output <potion:minecraft:swiftness>
     */
    @ZenCodeType.Method
    public void removeRecipeByOutputPotion(Potion output) {
        
        this.removeMatching(recipe -> changesPotion(recipe) && outputs(recipe, output), "an output of: " + name(output));
    }
    
    /**
     * Removes recipes from the Brewing Stand based on their input Potion. These are mainly the default vanilla recipes.
     * The input potion is the potion that is in the top slot of the Brewing Stand.
     *
     * @param input The input potion of the recipes to remove.
     *
     * @docParam output <potion:minecraft:awkward>
     */
    @ZenCodeType.Method
    public void removeRecipeByInputPotion(Potion input) {
        
        this.removeMatching(recipe -> changesPotion(recipe) && accepts(recipe, input), "an input of: " + name(input));
    }
    
    private void removeMatching(Predicate<BrewingRecipe> predicate, String description) {
        
        CraftTweakerAPI.apply(new ActionRemoveRecipe<>(this, holder -> predicate.test(holder.value()), action -> "Removing Brewing recipes that have " + description));
    }
    
    /**
     * Recipes like the ones for splash potions keep the potion and only change the item.
     */
    private static boolean changesPotion(BrewingRecipe recipe) {
        
        return potionOf(recipe).filter(it -> accepts(recipe, it)).isEmpty();
    }
    
    private static boolean outputs(BrewingRecipe recipe, Potion potion) {
        
        return potionOf(recipe).filter(it -> it == potion).isPresent();
    }
    
    private static boolean accepts(BrewingRecipe recipe, Potion potion) {
        
        return recipe.getInput()
                .potions()
                .flatMap(PotionsPredicate::potions)
                .filter(potions -> potions.stream().anyMatch(it -> it.value() == potion))
                .isPresent();
    }
    
    private static Optional<Potion> potionOf(BrewingRecipe recipe) {
        
        return recipe.getOutput().create().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).potion().map(Holder::value);
    }
    
    @Override
    public RecipeType<BrewingRecipe> getRecipeType() {
        
        return RecipeType.BREWING;
    }
    
    private static String name(Potion potion) {
        
        return String.valueOf(BuiltInRegistries.POTION.getKey(potion));
    }
    
}
