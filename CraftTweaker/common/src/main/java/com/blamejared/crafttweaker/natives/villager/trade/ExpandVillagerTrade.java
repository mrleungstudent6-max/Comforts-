package com.blamejared.crafttweaker.natives.villager.trade;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.villager.VillagerTradeUtil;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/villager/trade/VillagerTrade")
@NativeTypeRegistration(value = VillagerTrade.class, zenCodeName = "crafttweaker.api.villager.trade.VillagerTrade")
public class ExpandVillagerTrade {
    
    /**
     * Creates a new trade.
     *
     * @param price       The first item that the trader wants.
     * @param secondPrice The second item that the trader wants, which can be empty.
     * @param forSale     The item that the trader gives.
     * @param maxTrades   How many times the trade can be used before it has to be restocked.
     * @param xp          How much experience the trader gets.
     * @param priceMult   How much the reputation of the player changes the price.
     *
     * @return A new trade.
     */
    @ZenCodeType.StaticExpansionMethod
    public static VillagerTrade create(IItemStack price, IItemStack secondPrice, IItemStack forSale, int maxTrades, int xp, @ZenCodeType.OptionalFloat(1.0f) float priceMult) {
        
        return VillagerTradeUtil.create(price, secondPrice, forSale, maxTrades, xp, priceMult);
    }
    
    /**
     * Creates the offer that a trader would give in the context.
     *
     * @return The offer, or null if the trade is not available.
     */
    @ZenCodeType.Method
    @ZenCodeType.Nullable
    public static MerchantOffer getOffer(VillagerTrade internal, LootContext context) {
        
        return internal.getOffer(context);
    }
    
}
