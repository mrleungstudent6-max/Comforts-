package com.blamejared.crafttweaker.impl.loot;

import com.blamejared.crafttweaker.api.annotations.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LoadedLootTables;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.util.ResourceLocation;
import org.openzen.zencode.java.ZenCodeType;

import java.util.HashSet;
import java.util.Set;

/**
 * Manager for loot tables.
 *
 * Use <code>mods.loottweaker.LootTweaker</code> to change loot tables.
 *
 * @docParam this loot.tables
 */
@ZenRegister
@ZenCodeType.Name("crafttweaker.api.loot.table.LootTableManager")
@Document("vanilla/api/loot/table/LootTableManager")
public final class CTLootTableManager {
    
    static final CTLootTableManager LOOT_TABLE_MANAGER = new CTLootTableManager();
    
    private CTLootTableManager() {}
    
    /**
     * Gets the ids of all registered loot tables.
     *
     * @return The ids of all registered loot tables.
     */
    @ZenCodeType.Method
    @ZenCodeType.Getter("ids")
    public Set<ResourceLocation> getIds() {
        
        return new HashSet<>(LoadedLootTables.ids());
    }
    
}
