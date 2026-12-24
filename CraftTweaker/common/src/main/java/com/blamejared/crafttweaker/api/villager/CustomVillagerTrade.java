package com.blamejared.crafttweaker.api.villager;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * A trade whose offers are created by a script.
 */
public final class CustomVillagerTrade extends VillagerTrade {
    
    private final BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator;
    
    public CustomVillagerTrade(BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator) {
        
        // The items are never used, since the offer is not built from them
        super(new TradeCost(Items.EMERALD, 1), new ItemStackTemplate(Items.EMERALD), 1, 0, 0, Optional.empty(), List.of());
        this.offerGenerator = offerGenerator;
    }
    
    @Nullable
    @Override
    public MerchantOffer getOffer(LootContext lootContext) {
        
        return this.offerGenerator.apply(lootContext.getOptionalParameter(LootContextParams.THIS_ENTITY), lootContext.getRandom());
    }
    
}
