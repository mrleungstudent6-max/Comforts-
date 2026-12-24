package com.blamejared.crafttweaker.natives.capability;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("neoforge/api/capability/ItemResource")
@NativeTypeRegistration(value = ItemResource.class, zenCodeName = "crafttweaker.neoforge.api.capability.ItemResource")
public class ExpandItemResource {
    
    @ZenCodeType.Getter("stack")
    public static IItemStack getStack(ItemResource internal) {
        
        return IItemStack.of(internal.toStack());
    }
    
}
