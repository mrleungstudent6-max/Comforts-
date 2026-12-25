package com.blamejared.crafttweaker.api.action.villager;

import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.villager.VillagerTradeLists;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Changes a list of trades.
 *
 * <p>The lists are kept when resources are reloaded, and some loaders create them again on every reload. The original
 * trades are therefore only put back when the list is still the one that was made by the scripts.</p>
 */
public abstract class ActionTradeBase extends CraftTweakerAction implements IUndoableAction {
    
    private final VillagerTradeLists.Key key;
    protected final String target;
    
    protected ActionTradeBase(VillagerProfession profession, int level) {
        
        this.key = VillagerTradeLists.villager(profession, level);
        this.target = "Villager trade for Profession: '%s' and Level: '%s'".formatted(profession.name().getString(), level);
    }
    
    protected ActionTradeBase(int rarity) {
        
        this.key = VillagerTradeLists.wandering(rarity);
        this.target = "Wandering Trader trade for Level: '%s'".formatted(rarity);
    }
    
    protected abstract void apply(List<VillagerTrades.ItemListing> trades);
    
    @Override
    public void apply() {
        
        final List<VillagerTrades.ItemListing> trades = new ArrayList<>(Arrays.asList(VillagerTradeLists.get(this.key)));
        this.apply(trades);
        VillagerTradeLists.modify(this.key, trades.toArray(VillagerTrades.ItemListing[]::new));
    }
    
    @Override
    public void undo() {
        
        // All the actions are undone together, so the first one restores everything
        VillagerTradeLists.restore(this.key);
    }
    
    @Override
    public boolean validate(Logger logger) {
        
        if(!VillagerTradeLists.exists(this.key)) {
            logger.error("There are no trades to change for {}", this.target);
            return false;
        }
        return true;
    }
    
}
