package com.blamejared.crafttweaker.api.action.villager;

import com.blamejared.crafttweaker.api.villager.ITradeRemover;
import net.minecraft.world.entity.npc.villager.VillagerTrades;

import java.util.List;

public class ActionRemoveWanderingTrade extends ActionTradeBase {
    
    private final ITradeRemover remover;
    
    public ActionRemoveWanderingTrade(int rarity, ITradeRemover remover) {
        
        super(rarity);
        this.remover = remover;
    }
    
    @Override
    protected void apply(List<VillagerTrades.ItemListing> trades) {
        
        trades.removeIf(remover::shouldRemove);
    }
    
    @Override
    public String describe() {
        
        return "Removing " + target;
    }
    
    @Override
    public String describeUndo() {
        
        return "Undoing removal of " + target;
    }
    
}
