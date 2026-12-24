package com.blamejared.crafttweaker.platform.event;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.platform.services.IEventHelper;
import net.minecraft.world.item.crafting.RecipeType;

public class FabricEventHelper implements IEventHelper {
    
    @Override
    public int getBurnTime(IItemStack stack) {
        
        return this.fuelValues().burnDuration(stack.getInternal());
    }
    
}
