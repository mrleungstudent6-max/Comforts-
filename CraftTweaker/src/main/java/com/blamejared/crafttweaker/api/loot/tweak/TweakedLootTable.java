package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.impl.actions.loot.ActionTweakLootTable;
import com.blamejared.crafttweaker.api.annotations.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.util.ResourceLocation;
import net.minecraft.loot.LootTable;
import org.openzen.zencode.java.ZenCodeType;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.Collections;

/**
 * A loot table that can be changed.
 *
 * @docParam this LootTweaker.getTable("minecraft:chests/simple_dungeon")
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootTable")
@Document("mods/loottweaker/LootTable")
public final class TweakedLootTable {
    
    private final ResourceLocation id;
    
    TweakedLootTable(final ResourceLocation id) {
        
        this.id = id;
    }
    
    /** The id of the table. */
    @ZenCodeType.Getter("id")
    public String getId() {
        
        return this.id.toString();
    }
    
    /** The names of the pools. Empty on clients. */
    @ZenCodeType.Getter("pools")
    public List<String> getPools() {
        
        return LootTableEditor.available() ? LootTableEditor.of(LootTableEditor.get(this.id)).poolNames() : Collections.emptyList();
    }
    
    /**
     * Gets a pool to change it. Pools without a name of their own are called {@code pool0}, {@code pool1}, and so on.
     *
     * @param name The name of the pool.
     *
     * @docParam name "pool0"
     */
    @ZenCodeType.Method
    public TweakedLootPool getPool(final String name) {
        
        return new TweakedLootPool(this, name);
    }
    
    /**
     * Adds a pool.
     *
     * @param name          The name of the pool.
     * @param minRolls      The least entries that are chosen.
     * @param maxRolls      The most entries that are chosen.
     * @param minBonusRolls The least entries that are chosen in addition for each point of luck.
     * @param maxBonusRolls The most entries that are chosen in addition for each point of luck.
     *
     * @return The new pool.
     *
     * @docParam name "extra"
     * @docParam minRolls 1
     * @docParam maxRolls 3
     */
    @ZenCodeType.Method
    public TweakedLootPool addPool(final String name, final int minRolls, final int maxRolls,
                                   @ZenCodeType.OptionalFloat final float minBonusRolls, @ZenCodeType.OptionalFloat final float maxBonusRolls) {
        
        this.change("Adding the pool '" + name + "' to", (editor, table) -> {
            final JsonObject pool = new JsonObject();
            pool.add("rolls", LootJson.range(minRolls, maxRolls));
            pool.add("bonus_rolls", LootJson.range(minBonusRolls, maxBonusRolls));
            pool.add("entries", new JsonArray());
            editor.addPool(table, name, pool);
        });
        return this.getPool(name);
    }
    
    /**
     * Removes a pool.
     *
     * @param name The name of the pool.
     *
     * @docParam name "pool1"
     */
    @ZenCodeType.Method
    public void removePool(final String name) {
        
        this.change("Removing the pool '" + name + "' from", (editor, table) -> editor.removePool(table, name));
    }
    
    /** Removes all pools. */
    @ZenCodeType.Method
    public void clear() {
        
        this.change("Removing all pools from", LootTableEditor::clear);
    }
    
    void change(final String description, final BiConsumer<LootTableEditor, LootTable> change) {
        
        CraftTweakerAPI.apply(new ActionTweakLootTable(description + " the loot table '" + this.id + "'", () -> {
            final LootTable table = LootTableEditor.get(this.id);
            change.accept(LootTableEditor.of(table), table);
        }));
    }
    
    List<String> entries(final String pool) {
        
        return LootTableEditor.available() ? LootTableEditor.of(LootTableEditor.get(this.id)).entryNames(pool) : Collections.emptyList();
    }
    
}
