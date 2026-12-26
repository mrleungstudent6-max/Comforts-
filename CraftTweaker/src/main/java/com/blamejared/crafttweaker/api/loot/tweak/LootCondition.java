package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotations.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonElement;
import org.openzen.zencode.java.ZenCodeType;

import java.util.function.Supplier;

/**
 * Decides whether a pool, an entry, or a function of a loot table is used, see {@link LootConditionFactory}.
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootCondition")
@Document("mods/loottweaker/LootCondition")
public final class LootCondition {
    
    private final Supplier<JsonElement> json;
    
    LootCondition(final Supplier<JsonElement> json) {
        
        this.json = json;
    }
    
    public JsonElement toJson() {
        
        return this.json.get();
    }
    
}
