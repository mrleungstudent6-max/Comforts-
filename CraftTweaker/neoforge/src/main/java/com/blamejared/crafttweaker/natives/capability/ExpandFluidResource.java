package com.blamejared.crafttweaker.natives.capability;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.fluid.IFluidStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("neoforge/api/capability/FluidResource")
@NativeTypeRegistration(value = FluidResource.class, zenCodeName = "crafttweaker.neoforge.api.capability.FluidResource")
public class ExpandFluidResource {
    
    @ZenCodeType.Getter("stack")
    public static IFluidStack getStack(FluidResource internal) {
        
        return IFluidStack.of(internal.toStack(1));
    }
    
}
