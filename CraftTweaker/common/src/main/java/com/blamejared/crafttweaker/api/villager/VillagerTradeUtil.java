package com.blamejared.crafttweaker.api.villager;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import java.util.function.BiFunction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.mixin.common.access.villager.AccessVillagerTrade;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class VillagerTradeUtil {
    
    private VillagerTradeUtil() {}
    
    public static VillagerTrade create(IItemStack price, IItemStack secondPrice, IItemStack forSale, int maxTrades, int xp, float priceMult) {
        
        final VillagerTrade.Builder builder = VillagerTrade.builder(cost(price.getInternal()), RecipeUtil.template(forSale), maxTrades, xp, priceMult);
        if(!secondPrice.isEmpty()) {
            builder.additionalWants(cost(secondPrice.getInternal()));
        }
        return builder.build();
    }
    
    public static VillagerTrade scripted(BiFunction<Entity, RandomSource, MerchantOffer> offerGenerator) {
        
        // The items are never used, since the offer is not built from them
        final VillagerTrade trade = VillagerTrade.builder(new TradeCost(Items.EMERALD, 1), new ItemStackTemplate(Items.EMERALD), 1, 0, 0).build();
        ((ScriptedOfferTrade) trade).crafttweaker$setOfferGenerator(offerGenerator);
        return trade;
    }
    
    /**
     * Gets a view of the items that are used in the trade, or null if they are only known when the offer is created.
     */
    @Nullable
    public static CTTradeObject describe(VillagerTrade trade) {
        
        if(((ScriptedOfferTrade) trade).crafttweaker$getOfferGenerator() != null) {
            return null;
        }
        final AccessVillagerTrade access = (AccessVillagerTrade) trade;
        return new CTTradeObject(
                stack(access.crafttweaker$getWants()),
                access.crafttweaker$getAdditionalWants().map(VillagerTradeUtil::stack).orElseGet(IItemStack::empty),
                IItemStack.of(access.crafttweaker$getGives().create())
        );
    }
    
    /**
     * Checks if the sold item is changed when the offer is created, such as by enchanting or dyeing it.
     */
    public static boolean isModified(VillagerTrade trade) {
        
        return ((AccessVillagerTrade) trade).crafttweaker$getGivenItemModifier().isPresent();
    }
    
    private static TradeCost cost(ItemStack stack) {
        
        if(stack.isEmpty()) {
            throw new IllegalArgumentException("The price of a trade can not be empty!");
        }
        final DataComponentMap.Builder changed = DataComponentMap.builder();
        stack.getComponentsPatch().split().added().forEach(it -> set(changed, it));
        return new TradeCost(stack.typeHolder(), ContextIntProviders.exactly(stack.getCount()), DataComponentExactPredicate.allOf(changed.build()));
    }
    
    private static <T> void set(DataComponentMap.Builder builder, TypedDataComponent<T> component) {
        
        builder.set(component.type(), component.value());
    }
    
    private static IItemStack stack(TradeCost cost) {
        
        // Only constant counts are known up front
        final int count = cost.count().value() instanceof ConstantValue constant ? Math.max(1, constant.value()) : 1;
        return IItemStack.of(new ItemStack(cost.item(), count, cost.components().asPatch()));
    }
    
}
