package com.blamejared.crafttweaker.api.action.villager;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.List;

public class ActionAddTrade extends ActionTradeBase {
    
    private final VillagerTrade trade;
    
    public ActionAddTrade(VillagerProfession profession, int level, VillagerTrade trade) {
        
        super(profession, level);
        this.trade = trade;
    }
    
    @Override
    protected void apply(List<Holder<VillagerTrade>> trades) {
        
        trades.add(Holder.direct(trade));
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
