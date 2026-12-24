package com.blamejared.crafttweaker.api.capability;

import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("neoforge/api/capability/FluidHandlerCaps")
@ZenCodeType.Name("crafttweaker.api.capability.FluidHandlerCaps")
public class FluidHandlerCaps {
    
    @ZenCodeType.Field
    public static final BlockCapability<ResourceHandler<FluidResource>, @ZenCodeType.Nullable Direction> BLOCK = Capabilities.Fluid.BLOCK;
    @ZenCodeType.Field
    public static final EntityCapability<ResourceHandler<FluidResource>, @ZenCodeType.Nullable Direction> ENTITY = Capabilities.Fluid.ENTITY;
    @ZenCodeType.Field
    public static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM = Capabilities.Fluid.ITEM;
    
}
