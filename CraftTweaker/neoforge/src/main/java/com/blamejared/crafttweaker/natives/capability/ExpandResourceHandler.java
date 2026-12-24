package com.blamejared.crafttweaker.natives.capability;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import com.blamejared.crafttweaker.api.capability.IFluidHandler;
import com.blamejared.crafttweaker.api.capability.IItemHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.openzen.zencode.java.ZenCodeType;

/**
 * Stores resources, which are usually items or fluids.
 *
 * Changing the content is done through the item handler or the fluid handler view.
 */
@ZenRegister
@Document("neoforge/api/capability/ResourceHandler")
@NativeTypeRegistration(value = ResourceHandler.class, zenCodeName = "crafttweaker.neoforge.api.capability.ResourceHandler")
public class ExpandResourceHandler {
    
    @ZenCodeType.Getter("size")
    public static int size(ResourceHandler internal) {
        
        return internal.size();
    }
    
    @ZenCodeType.Method
    public static long getAmount(ResourceHandler internal, int index) {
        
        return internal.getAmountAsLong(index);
    }
    
    /**
     * Views this handler as an item handler. This only works if it stores items.
     */
    @ZenCodeType.Method
    public static IItemHandler asItemHandler(ResourceHandler internal) {
        
        return IItemHandler.of(GenericUtil.uncheck(internal));
    }
    
    /**
     * Views this handler as a fluid handler. This only works if it stores fluids.
     */
    @ZenCodeType.Method
    public static IFluidHandler asFluidHandler(ResourceHandler internal) {
        
        return IFluidHandler.of(GenericUtil.uncheck(internal));
    }
    
}
