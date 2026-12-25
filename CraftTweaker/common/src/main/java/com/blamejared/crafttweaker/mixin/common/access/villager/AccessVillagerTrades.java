package com.blamejared.crafttweaker.mixin.common.access.villager;

import net.minecraft.world.entity.npc.villager.VillagerTrades;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(VillagerTrades.class)
public interface AccessVillagerTrades {
    
    @Mutable
    @Accessor("WANDERING_TRADER_TRADES")
    static void crafttweaker$setWanderingTraderTrades(List<Pair<VillagerTrades.ItemListing[], Integer>> trades) {
        
        throw new AssertionError();
    }
    
}
