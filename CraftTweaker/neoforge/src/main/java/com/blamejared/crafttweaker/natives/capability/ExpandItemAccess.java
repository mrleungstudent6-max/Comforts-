package com.blamejared.crafttweaker.natives.capability;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("neoforge/api/capability/ItemAccess")
@NativeTypeRegistration(value = ItemAccess.class, zenCodeName = "crafttweaker.neoforge.api.capability.ItemAccess")
public class ExpandItemAccess {
    
    /**
     * Gets access to a single stack, for use as the context of item capabilities.
     */
    @ZenCodeType.StaticExpansionMethod
    public static ItemAccess forStack(IItemStack stack) {
        
        return ItemAccess.forStack(stack.getInternal());
    }
    
    @ZenCodeType.Getter("stack")
    public static IItemStack getStack(ItemAccess internal) {
        
        return IItemStack.of(internal.getResource().toStack(internal.getAmount()));
    }
    
}
