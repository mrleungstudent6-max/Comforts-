package com.blamejared.crafttweaker.api.villager.trade.type;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;

import javax.annotation.Nullable;
import java.util.function.BiFunction;

public class CustomTradeListing implements VillagerTrades.ItemListing {
    
    private final BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator;
    
    public CustomTradeListing(BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator) {
        
        this.offerGenerator = offerGenerator;
    }
    
    @Nullable
    @Override
    public MerchantOffer getOffer(ServerLevel level, Entity entity, RandomSource random) {
        
        return offerGenerator.apply(entity, random);
    }
    
}
