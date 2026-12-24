package com.blamejared.crafttweaker.api.action.item;

import java.util.Arrays;
import java.util.ArrayList;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import com.blamejared.crafttweaker.impl.fuel.FuelUtil;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.zencode.IScriptLoadSource;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.world.item.crafting.RecipeType;
import org.apache.logging.log4j.Logger;

import java.util.List;

public class ActionSetBurnTime extends CraftTweakerAction implements IUndoableAction {
    
    private final IIngredient ingredient;
    private final int newBurnTime;
    private final RecipeType<?> recipeType;
    private final List<ActionSetItemProperty<CookingFuel>> componentActions = new ArrayList<>();
    
    public ActionSetBurnTime(IIngredient ingredient, int newBurnTime) {
        
        this.ingredient = ingredient;
        this.newBurnTime = newBurnTime;
        this.recipeType = RecipeType.SMELTING;
    }
    
    public ActionSetBurnTime(IIngredient ingredient, int newBurnTime, RecipeType<?> type) {
        
        this.ingredient = ingredient;
        this.newBurnTime = newBurnTime;
        this.recipeType = type;
    }
    
    @Override
    public void apply() {
        
        Services.EVENT.setBurnTime(ingredient, newBurnTime, recipeType);
        Arrays.stream(ingredient.getItems()).map(it -> it.getInternal().getItem()).distinct().forEach(this::changeComponent);
    }
    
    /**
     * Only items with the component can be put in the fuel slot. Furnaces check the scripts for the burn time, so the value only matters to mods
     * that use the component.
     */
    private void changeComponent(final Item item) {
        
        final boolean fuel = item.components().has(DataComponents.COOKING_FUEL);
        final boolean always = recipeType == RecipeType.SMELTING && ingredient.matches(IItemStack.of(new ItemStack(item)));
        final CookingFuel value;
        if(always) {
            value = newBurnTime > 0 ? FuelUtil.create(newBurnTime) : null;
        } else if(!fuel && newBurnTime > 0) {
            value = FuelUtil.create(0);
        } else {
            return;
        }
        if(value == null && !fuel) {
            return;
        }
        final ActionSetItemProperty<CookingFuel> action = new ActionSetItemProperty<>(item, DataComponents.COOKING_FUEL, value);
        action.apply();
        componentActions.add(action);
    }
    
    @Override
    public String describe() {
        
        return String.format("Setting burn time of: %s to %s for type %s", ingredient.getCommandString(), newBurnTime, recipeType);
    }
    
    @Override
    public void undo() {
        
        Services.EVENT.getBurnTimes()
                .getOrDefault(recipeType, List.of())
                .removeIf(pair -> ingredient.contains(pair.getFirst()));
        componentActions.reversed().forEach(ActionSetItemProperty::undo);
        componentActions.clear();
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing setting of burn time of stack %s for type %s".formatted(ingredient.getCommandString(), recipeType);
    }
    
    @Override
    public boolean shouldApplyOn(final IScriptLoadSource source, final Logger logger) {
        
        return true;
    }
    
}
