package com.blamejared.crafttweaker.api.villager;


import net.minecraft.world.item.trading.VillagerTrades;

public interface ITradeRemover {
    
    boolean shouldRemove(VillagerTrades.ItemListing trade);
    
}