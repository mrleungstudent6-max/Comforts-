package com.blamejared.crafttweaker.api.loot.table;


import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LoadedLootTables;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.resources.ResourceLocation;
import org.openzen.zencode.java.ZenCodeType;

import java.util.HashSet;
import java.util.Set;

/**
 * Manager for loot tables.
 *
 * <p>An instance of this manager can be obtained via the {@link com.blamejared.crafttweaker.api.loot.LootManager}.</p>
 *
 * <p>Use {@code mods.loottweaker.LootTweaker} to change loot tables.</p>
 *
 * @docParam this loot.tables
 */
@ZenRegister
@ZenCodeType.Name("crafttweaker.api.loot.table.LootTableManager")
@Document("vanilla/api/loot/table/LootTableManager")
public enum LootTableManager {
    INSTANCE;
    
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
