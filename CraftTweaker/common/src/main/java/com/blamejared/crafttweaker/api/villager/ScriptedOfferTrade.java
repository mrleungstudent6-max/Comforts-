package com.blamejared.crafttweaker.api.villager;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

/**
 * Implemented by all villager trades, so a script can make the offer of a trade.
 */
public interface ScriptedOfferTrade {
    
    @Nullable
    BiFunction<Entity, RandomSource, MerchantOffer> crafttweaker$getOfferGenerator();
    
    void crafttweaker$setOfferGenerator(@Nullable BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator);
    
}
