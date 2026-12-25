package com.blamejared.crafttweaker.api.action.villager;

import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;

import java.util.List;

public class ActionAddTrade extends ActionTradeBase {
    
    private final VillagerTrades.ItemListing trade;
    
    public ActionAddTrade(VillagerProfession profession, int level, VillagerTrades.ItemListing trade) {
        
        super(profession, level);
        this.trade = trade;
    }
    
    @Override
    protected void apply(List<VillagerTrades.ItemListing> trades) {
        
        trades.add(trade);
    }
    
    @Override
    public String describe() {
        
        return "Adding " + target;
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing addition of " + target;
    }
    
}
