package com.blamejared.crafttweaker.api.villager;

import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.mixin.common.access.villager.AccessVillagerTrade;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;

public final class VillagerTradeUtil {
    
    private VillagerTradeUtil() {}
    
    public static VillagerTrade create(IItemStack price, IItemStack secondPrice, IItemStack forSale, int maxTrades, int xp, float priceMult) {
        
        return new VillagerTrade(
                cost(price.getInternal()),
                secondPrice.isEmpty() ? Optional.empty() : Optional.of(cost(secondPrice.getInternal())),
                RecipeUtil.template(forSale),
                maxTrades,
                xp,
                priceMult,
                Optional.empty(),
                List.of()
        );
    }
    
    /**
     * Gets a view of the items that are used in the trade, or null if they are only known when the offer is created.
     */
    @Nullable
    public static CTTradeObject describe(VillagerTrade trade) {
        
        if(trade instanceof CustomVillagerTrade) {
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
        
        return !((AccessVillagerTrade) trade).crafttweaker$getGivenItemModifiers().isEmpty();
    }
    
    private static TradeCost cost(ItemStack stack) {
        
        if(stack.isEmpty()) {
            throw new IllegalArgumentException("The price of a trade can not be empty!");
        }
        final DataComponentMap.Builder changed = DataComponentMap.builder();
        stack.getComponentsPatch().split().added().forEach(it -> set(changed, it));
        return new TradeCost(stack.typeHolder(), ConstantValue.exactly(stack.getCount()), DataComponentExactPredicate.allOf(changed.build()));
    }
    
    private static <T> void set(DataComponentMap.Builder builder, TypedDataComponent<T> component) {
        
        builder.set(component.type(), component.value());
    }
    
    private static IItemStack stack(TradeCost cost) {
        
        // Only constant counts are known up front
        final int count = cost.count() instanceof ConstantValue constant ? Math.max(1, Math.round(constant.value())) : 1;
        return IItemStack.of(new ItemStack(cost.item(), count, cost.components().asPatch()));
    }
    
}
