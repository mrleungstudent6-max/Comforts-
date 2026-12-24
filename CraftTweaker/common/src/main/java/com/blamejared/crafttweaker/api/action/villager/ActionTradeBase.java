package com.blamejared.crafttweaker.api.action.villager;

import java.util.concurrent.ConcurrentHashMap;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.internal.CraftTweakerAction;
import com.blamejared.crafttweaker.api.action.base.IUndoableAction;
import com.blamejared.crafttweaker.mixin.common.access.villager.AccessTradeSet;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.TradeSets;
import net.minecraft.world.item.trading.VillagerTrade;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Changes the trades of a {@link TradeSet}.
 *
 * <p>Trade sets are part of the registries of the world, so they are kept when resources are reloaded. The original
 * trades are therefore put back when the action is undone.</p>
 */
public abstract class ActionTradeBase extends CraftTweakerAction implements IUndoableAction {
    
    // Trade sets are compared by their content, so they can not be a key
    private static final Map<ResourceKey<TradeSet>, OriginalTrades> ORIGINAL_TRADES = new ConcurrentHashMap<>();
    
    @Nullable
    private final ResourceKey<TradeSet> tradeSet;
    protected final String target;
    
    protected ActionTradeBase(VillagerProfession profession, int level) {
        
        this(profession.getTrades(level), "Villager trade for Profession: '%s' and Level: '%s'".formatted(profession.name().getString(), level));
    }
    
    protected ActionTradeBase(int rarity) {
        
        this(wanderingTradeSet(rarity), "Wandering Trader trade for Level: '%s'".formatted(rarity));
    }
    
    private ActionTradeBase(@Nullable ResourceKey<TradeSet> tradeSet, String target) {
        
        this.tradeSet = tradeSet;
        this.target = target;
    }
    
    /**
     * Gets the trades that belong to a wandering trader rarity, or null if there are none.
     */
    @Nullable
    public static ResourceKey<TradeSet> wanderingTradeSet(int rarity) {
        
        return switch(rarity) {
            case 1 -> TradeSets.WANDERING_TRADER_COMMON;
            case 2 -> TradeSets.WANDERING_TRADER_UNCOMMON;
            case 3 -> TradeSets.WANDERING_TRADER_BUYING;
            default -> null;
        };
    }
    
    protected abstract void apply(List<Holder<VillagerTrade>> trades);
    
    @Override
    public void apply() {
        
        this.findTradeSet().ifPresent(set -> {
            final HolderSet<VillagerTrade> current = set.trades();
            final List<Holder<VillagerTrade>> trades = new ArrayList<>(current.stream().toList());
            this.apply(trades);
            ORIGINAL_TRADES.compute(this.tradeSet, (key, original) -> original != null && original.set() == set ? original : new OriginalTrades(set, current));
            ((AccessTradeSet) (Object) set).crafttweaker$setTrades(HolderSet.direct(trades));
        });
    }
    
    @Override
    public void undo() {
        
        // All the actions are undone together, so the first one restores everything
        this.findTradeSet().ifPresent(set -> {
            final OriginalTrades original = ORIGINAL_TRADES.remove(this.tradeSet);
            if(original != null && original.set() == set) {
                ((AccessTradeSet) (Object) set).crafttweaker$setTrades(original.trades());
            }
        });
    }
    
    @Override
    public boolean validate(Logger logger) {
        
        if(this.findTradeSet().isEmpty()) {
            logger.error("There are no trades to change for {}", this.target);
            return false;
        }
        return true;
    }
    
    private Optional<TradeSet> findTradeSet() {
        
        return Optional.ofNullable(this.tradeSet)
                .flatMap(it -> CraftTweakerAPI.getAccessibleElementsProvider()
                        .server()
                        .registryAccess()
                        .lookupOrThrow(Registries.TRADE_SET)
                        .getOptional(it));
    }
    
    private record OriginalTrades(TradeSet set, HolderSet<VillagerTrade> trades) {}
    
}
