package com.blamejared.crafttweaker.mixin.common.access.block;

import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

@Mixin(CauldronInteraction.Dispatcher.class)
public interface AccessCauldronInteractionDispatcher {
    
    @Accessor("items")
    Map<Item, CauldronInteraction> crafttweaker$getItems();
    
}
