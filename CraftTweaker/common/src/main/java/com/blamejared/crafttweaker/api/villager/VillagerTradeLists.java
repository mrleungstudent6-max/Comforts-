package com.blamejared.crafttweaker.api.villager;

import com.blamejared.crafttweaker.mixin.common.access.villager.AccessVillagerTrades;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import org.apache.commons.lang3.tuple.Pair;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Access to the lists of trades that villagers and wandering traders pick from.
 */
public final class VillagerTradeLists {
    
    /**
     * A list of trades. The profession is null for the wandering trader, the level is the rarity then.
     */
    public record Key(@Nullable ResourceKey<VillagerProfession> profession, int level) {}
    
    private record Change(VillagerTrades.ItemListing[] original, VillagerTrades.ItemListing[] modified) {}
    
    private static final Map<Key, Change> CHANGES = new HashMap<>();
    
    private VillagerTradeLists() {}
    
    public static Key villager(VillagerProfession profession, int level) {
        
        return new Key(BuiltInRegistries.VILLAGER_PROFESSION.getResourceKey(profession).orElseThrow(), level);
    }
    
    /**
     * @param rarity 1 for common items, 2 for special items and 3 for the items that the trader buys.
     */
    public static Key wandering(int rarity) {
        
        return new Key(null, rarity);
    }
    
    public static boolean exists(Key key) {
        
        if(key.profession() == null) {
            return wanderingIndex(key) >= 0;
        }
        return key.level() >= VillagerData.MIN_VILLAGER_LEVEL && key.level() <= VillagerData.MAX_VILLAGER_LEVEL;
    }
    
    public static VillagerTrades.ItemListing[] get(Key key) {
        
        if(key.profession() == null) {
            return exists(key) ? VillagerTrades.WANDERING_TRADER_TRADES.get(wanderingIndex(key)).getLeft() : new VillagerTrades.ItemListing[0];
        }
        final Int2ObjectMap<VillagerTrades.ItemListing[]> levels = VillagerTrades.TRADES.get(key.profession());
        final VillagerTrades.ItemListing[] trades = levels == null ? null : levels.get(key.level());
        return trades == null ? new VillagerTrades.ItemListing[0] : trades;
    }
    
    /**
     * Replaces a list, and remembers what it was before scripts changed it.
     */
    public static void modify(Key key, VillagerTrades.ItemListing[] trades) {
        
        final VillagerTrades.ItemListing[] current = get(key);
        CHANGES.compute(key, (k, change) -> new Change(change != null && change.modified() == current ? change.original() : current, trades));
        set(key, trades);
    }
    
    /**
     * Puts the original list back, unless something else has replaced the list in the meantime.
     */
    public static void restore(Key key) {
        
        final Change change = CHANGES.remove(key);
        if(change != null && change.modified() == get(key)) {
            set(key, change.original());
        }
    }
    
    private static void set(Key key, VillagerTrades.ItemListing[] trades) {
        
        if(key.profession() == null) {
            final List<Pair<VillagerTrades.ItemListing[], Integer>> pools = new ArrayList<>(VillagerTrades.WANDERING_TRADER_TRADES);
            pools.set(wanderingIndex(key), Pair.of(trades, pools.get(wanderingIndex(key)).getRight()));
            AccessVillagerTrades.crafttweaker$setWanderingTraderTrades(pools);
            return;
        }
        // The maps of the game can be immutable
        final Int2ObjectMap<VillagerTrades.ItemListing[]> levels = new Int2ObjectOpenHashMap<>();
        final Int2ObjectMap<VillagerTrades.ItemListing[]> current = VillagerTrades.TRADES.get(key.profession());
        if(current != null) {
            levels.putAll(current);
        }
        levels.put(key.level(), trades);
        VillagerTrades.TRADES.put(key.profession(), levels);
    }
    
    // The game starts with the items that are bought, then the special ones, then the common ones
    private static int wanderingIndex(Key key) {
        
        final int index = 3 - key.level();
        return index >= 0 && index < VillagerTrades.WANDERING_TRADER_TRADES.size() ? index : -1;
    }
    
}
