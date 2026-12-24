package com.blamejared.crafttweaker.mixin.common.access.villager;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin(VillagerTrade.class)
public interface AccessVillagerTrade {
    
    @Accessor("wants")
    TradeCost crafttweaker$getWants();
    
    @Accessor("additionalWants")
    Optional<TradeCost> crafttweaker$getAdditionalWants();
    
    @Accessor("gives")
    ItemStackTemplate crafttweaker$getGives();
    
    @Accessor("givenItemModifier")
    Optional<Holder<LootItemFunction>> crafttweaker$getGivenItemModifier();
    
}
