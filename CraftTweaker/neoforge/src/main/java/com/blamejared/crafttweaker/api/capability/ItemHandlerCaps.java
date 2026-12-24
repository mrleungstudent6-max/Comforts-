package com.blamejared.crafttweaker.api.capability;

import net.neoforged.neoforge.transfer.item.ItemResource;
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
@Document("neoforge/api/capability/ItemHandlerCaps")
@ZenCodeType.Name("crafttweaker.api.capability.ItemHandlerCaps")
public class ItemHandlerCaps {
    
    @ZenCodeType.Field
    public static final BlockCapability<ResourceHandler<ItemResource>, @ZenCodeType.Nullable Direction> BLOCK = Capabilities.Item.BLOCK;
    @ZenCodeType.Field
    public static final EntityCapability<ResourceHandler<ItemResource>, Void> ENTITY = Capabilities.Item.ENTITY;
    @ZenCodeType.Field
    public static final EntityCapability<ResourceHandler<ItemResource>, @ZenCodeType.Nullable Direction> ENTITY_AUTOMATION = Capabilities.Item.ENTITY_AUTOMATION;
    @ZenCodeType.Field
    public static final ItemCapability<ResourceHandler<ItemResource>, ItemAccess> ITEM = Capabilities.Item.ITEM;
    
}
