package com.blamejared.crafttweaker.api.capability;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.ItemCapability;
import org.jetbrains.annotations.Nullable;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("neoforge/api/capability/EnergyStorageCaps")
@ZenCodeType.Name("crafttweaker.api.capability.EnergyStorageCaps")
public class EnergyStorageCaps {
    
    @ZenCodeType.Field
    public static final BlockCapability<EnergyHandler, @ZenCodeType.Nullable Direction> BLOCK = Capabilities.Energy.BLOCK;
    @ZenCodeType.Field
    public static final EntityCapability<EnergyHandler, @ZenCodeType.Nullable Direction> ENTITY = Capabilities.Energy.ENTITY;
    @ZenCodeType.Field
    public static final ItemCapability<EnergyHandler, ItemAccess> ITEM = Capabilities.Energy.ITEM;
    
}
