package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.action.loot.ActionTweakLootTable;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import net.minecraft.resources.ResourceLocation;
import org.openzen.zencode.java.ZenCodeType;

/**
 * Changes the contents of loot tables.
 *
 * <p>Where loot modifiers change what was dropped, this changes the tables themselves: their pools, entries, weights, and
 * rolls. Use {@code /ct loot_table <id>} to see the names of the pools and entries of a table.</p>
 *
 * @docParam this LootTweaker
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootTweaker")
@Document("mods/loottweaker/LootTweaker")
public final class LootTweaker {
    
    private LootTweaker() {}
    
    /**
     * Gets a loot table to change it.
     *
     * @param id The id of the table.
     *
     * @return The table.
     *
     * @docParam id "minecraft:chests/simple_dungeon"
     */
    @ZenCodeType.Method
    public static TweakedLootTable getTable(final String id) {
        
        return new TweakedLootTable(ResourceLocation.parse(id));
    }
    
    /**
     * Checks if a loot table exists.
     *
     * @param id The id of the table.
     *
     * @docParam id "minecraft:chests/simple_dungeon"
     */
    @ZenCodeType.Method
    public static boolean hasTable(final String id) {
        
        return LootTableEditor.available() && LootTableEditor.find(ResourceLocation.parse(id)).isPresent();
    }
    
    /**
     * Creates a loot table without pools.
     *
     * @param id   The id of the table.
     * @param type What the table is for, such as {@code minecraft:chest}. Only matters for warnings.
     *
     * @return The table.
     *
     * @docParam id "mypack:reward"
     */
    @ZenCodeType.Method
    public static TweakedLootTable newTable(final String id, @ZenCodeType.OptionalString("minecraft:generic") final String type) {
        
        final ResourceLocation tableId = ResourceLocation.parse(id);
        CraftTweakerAPI.apply(new ActionTweakLootTable("Creating the loot table '" + tableId + "'", () -> LootTableEditor.create(tableId, ResourceLocation.parse(type))));
        return new TweakedLootTable(tableId);
    }
    
}
