package com.blamejared.crafttweaker.impl.event;

import net.minecraftforge.common.MinecraftForge;
import net.minecraft.world.item.Item;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;


public class CTClientEventHandler {
    
    public static void init() {
        
        MinecraftForge.EVENT_BUS.addListener(CTClientEventHandler::handleTooltips);
    }
    
    public static void handleTooltips(ItemTooltipEvent e) {
        
        Services.CLIENT.applyTooltips(e.getItemStack(), Item.TooltipContext.of(e.getEntity() == null ? null : e.getEntity().level()), e.getFlags(), e.getToolTip());
    }
    
}
