package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotations.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker.impl.loot.tweak.LootTableEditor;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Something that a loot table does with a stack before it is dropped, see {@link LootFunctions}.
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootFunction")
@Document("mods/loottweaker/LootFunction")
public final class LootFunction {
    
    private final Supplier<JsonElement> json;
    
    // Written when it is used, since the registries may not be known when a script runs on a client
    LootFunction(final Supplier<JsonElement> json) {
        
        this.json = json;
    }
    
    /**
     * Creates the same function that is only used when all the conditions are met.
     *
     * @param conditions The conditions.
     *
     * @return A new function.
     */
    @ZenCodeType.Method
    public LootFunction when(final LootCondition... conditions) {
        
        return new LootFunction(() -> {
            final JsonElement json = this.toJson();
            final List<JsonElement> added = Arrays.stream(conditions).map(LootCondition::toJson).collect(Collectors.toList());
            if(takesConditions(json)) {
                final JsonObject function = LootJson.copy(json.getAsJsonObject());
                LootJson.addConditions(function, added);
                return function;
            }
            return LootTableEditor.toJson(LootTableEditor.filtered(json, added));
        });
    }
    
    // The others would ignore the conditions, so a script function checks them
    private static boolean takesConditions(final JsonElement json) {
        
        if(!json.isJsonObject() || !json.getAsJsonObject().has("function")) {
            return false;
        }
        final String type = json.getAsJsonObject().get("function").getAsString();
        return !type.equals("crafttweaker:script") && !type.equals("minecraft:sequence") && !type.equals("sequence");
    }
    
    public JsonElement toJson() {
        
        return this.json.get();
    }
    
}
