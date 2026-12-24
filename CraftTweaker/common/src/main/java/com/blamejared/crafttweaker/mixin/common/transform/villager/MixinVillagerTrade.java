package com.blamejared.crafttweaker.mixin.common.transform.villager;

import com.blamejared.crafttweaker.api.villager.ScriptedOfferTrade;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.BiFunction;

@Mixin(VillagerTrade.class)
public abstract class MixinVillagerTrade implements ScriptedOfferTrade {
    
    @Unique
    @Nullable
    private BiFunction<Entity, RandomSource, MerchantOffer> crafttweaker$offerGenerator;
    
    @Nullable
    @Override
    public BiFunction<Entity, RandomSource, MerchantOffer> crafttweaker$getOfferGenerator() {
        
        return this.crafttweaker$offerGenerator;
    }
    
    @Override
    public void crafttweaker$setOfferGenerator(@Nullable final BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator) {
        
        this.crafttweaker$offerGenerator = offerGenerator;
    }
    
    @Inject(method = "getOffer", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$useOfferGenerator(final LootContext context, final CallbackInfoReturnable<MerchantOffer> callback) {
        
        if(this.crafttweaker$offerGenerator != null) {
            callback.setReturnValue(this.crafttweaker$offerGenerator.apply(context.getOptional(LootContextParams.THIS_ENTITY), context.getRandom()));
        }
    }
    
}
