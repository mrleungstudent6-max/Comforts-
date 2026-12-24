package com.blamejared.crafttweaker.api.action.villager;

import net.minecraft.core.Holder;
import net.minecraft.world.item.trading.VillagerTrade;

import java.util.List;
import java.util.function.Predicate;

public class ActionRemoveWanderingTrade extends ActionTradeBase {
    
    private final Predicate<VillagerTrade> remover;
    
    public ActionRemoveWanderingTrade(int rarity, Predicate<VillagerTrade> remover) {
        
        super(rarity);
        this.remover = remover;
    }
    
    @Override
    protected void apply(List<Holder<VillagerTrade>> trades) {
        
        trades.removeIf(trade -> remover.test(trade.value()));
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
