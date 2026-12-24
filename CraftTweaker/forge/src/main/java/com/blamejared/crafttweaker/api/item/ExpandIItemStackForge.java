package com.blamejared.crafttweaker.api.item;

import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.core.Direction;
import net.minecraftforge.common.capabilities.Capability;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.item.ActionSetBurnTime;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.recipe.manager.base.IRecipeManager;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraftforge.common.ToolAction;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@ZenCodeType.Expansion("crafttweaker.api.item.IItemStack")
@Document("forge/api/item/ForgeIItemStackExpansions")
public class ExpandIItemStackForge {
    
    /**
     * Sets the burn time of this ingredient, for use in the furnace and other machines
     *
     * @param time the new burn time
     *
     * @docParam time 500
     */
    @ZenCodeType.Method
    public static void setBurnTime(IItemStack internal, int time, IRecipeManager<?> manager) {
        
        CraftTweakerAPI.apply(new ActionSetBurnTime(internal, time, manager.getRecipeType()));
    }
    
    @ZenCodeType.Method
    public static int getBurnTime(IItemStack internal, IRecipeManager<?> manager) {
        
        return Services.EVENT.getBurnTime(internal, manager.getRecipeType());
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    public static <T> T getCapability(IItemStack internal, Class<T> tClass, Capability<T> cap, @ZenCodeType.Optional @ZenCodeType.Nullable Direction side) {
        
        return internal.getInternal().getCapability(cap, side).resolve().orElse(null);
    }
    
    /**
     * Checks if this item can perform the given {@link ToolAction}.
     *
     * @param action The action to perform.
     *
     * @return True if it can perform the action, false otherwise.
     */
    @ZenCodeType.Method
    public static boolean canPerformAction(IItemStack internal, ToolAction action) {
        
        return internal.getInternal().canPerformAction(action);
    }
    
}
