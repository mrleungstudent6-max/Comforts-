package com.blamejared.crafttweaker.api.villager;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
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
     * @param rarity 1 for common items and 2 for special items.
     */
    public static Key wandering(int rarity) {
        
        return new Key(null, rarity);
    }
    
    public static boolean exists(Key key) {
        
        if(key.profession() == null) {
            return VillagerTrades.WANDERING_TRADER_TRADES.containsKey(key.level());
        }
        return key.level() >= VillagerData.MIN_VILLAGER_LEVEL && key.level() <= VillagerData.MAX_VILLAGER_LEVEL;
    }
    
    public static VillagerTrades.ItemListing[] get(Key key) {
        
        if(key.profession() == null) {
            return exists(key) ? VillagerTrades.WANDERING_TRADER_TRADES.get(key.level()) : new VillagerTrades.ItemListing[0];
        }
        final Int2ObjectMap<VillagerTrades.ItemListing[]> levels = VillagerTrades.TRADES.get(profession(key));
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
            VillagerTrades.WANDERING_TRADER_TRADES.put(key.level(), trades);
            return;
        }
        // The maps of the game can be immutable
        final Int2ObjectMap<VillagerTrades.ItemListing[]> levels = new Int2ObjectOpenHashMap<>();
        final Int2ObjectMap<VillagerTrades.ItemListing[]> current = VillagerTrades.TRADES.get(profession(key));
        if(current != null) {
            levels.putAll(current);
        }
        levels.put(key.level(), trades);
        VillagerTrades.TRADES.put(profession(key), levels);
    }
    
    private static VillagerProfession profession(Key key) {
        
        return BuiltInRegistries.VILLAGER_PROFESSION.getValueOrThrow(key.profession());
    }
    
}
