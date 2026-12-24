package com.blamejared.crafttweaker.api.recipe;

import com.blamejared.crafttweaker.api.action.brewing.ActionAddBrewingRecipe;
import com.blamejared.crafttweaker.api.action.brewing.ActionRemoveBrewingRecipe;
import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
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
public final class CTBrewing {
    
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
        
        CraftTweakerAPI.apply(new ActionAddBrewingRecipe(new ScriptedBrewing.Addition(output.asImmutable(), reagent, input)));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe(ScriptedBrewing.Removal.ofPotions((inputStack, reagentStack, outputStack) -> is(outputStack, output)
                && is(inputStack, input)
                && reagent.matches(IItemStack.of(reagentStack))), "an input of: " + name(input) + ", output of: " + name(output) + " and a reagent of: " + reagent.getCommandString()));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe((inputStack, reagentStack, outputStack) -> output.matches(IItemStack.of(outputStack))
                && input.matches(IItemStack.of(inputStack))
                && reagent.matches(IItemStack.of(reagentStack)), "an input of: " + input.getCommandString() + ", output of: " + output.getCommandString() + " and a reagent of: " + reagent.getCommandString()));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe((inputStack, reagentStack, outputStack) -> reagent.matches(IItemStack.of(reagentStack)), "a reagent of: " + reagent.getCommandString()));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe((inputStack, reagentStack, outputStack) -> input.matches(IItemStack.of(inputStack)), "an input of: " + input.getCommandString()));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe(ScriptedBrewing.Removal.ofPotions((inputStack, reagentStack, outputStack) -> is(outputStack, output)), "an output of: " + name(output)));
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
        
        CraftTweakerAPI.apply(new ActionRemoveBrewingRecipe(ScriptedBrewing.Removal.ofPotions((inputStack, reagentStack, outputStack) -> is(inputStack, input)), "an input of: " + name(input)));
    }
    
    private static boolean is(ItemStack stack, Potion potion) {
        
        return ScriptedBrewing.potionOf(stack).filter(it -> it.value() == potion).isPresent();
    }
    
    private static String name(Potion potion) {
        
        return String.valueOf(BuiltInRegistries.POTION.getKey(potion));
    }
    
}
