package com.blamejared.crafttweaker.api.loot.tweak;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.impl.loot.tweak.LootJson;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Arrays;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Something that a loot table does with a stack before it is dropped, see {@link LootFunctions}.
 */
@ZenRegister
@ZenCodeType.Name("mods.loottweaker.LootFunction")
@Document("mods/loottweaker/LootFunction")
public final class LootFunction {
    
    private static final Set<String> UNCONDITIONAL = Set.of("sequence", "minecraft:sequence", "crafttweaker:script");
    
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
            JsonElement json = this.toJson();
            // These have no conditions of their own, so they are put into a filter that lets everything through
            if(!json.isJsonObject() || !json.getAsJsonObject().has("function") || UNCONDITIONAL.contains(json.getAsJsonObject().get("function").getAsString())) {
                json = LootJson.with(LootJson.with(LootJson.function("minecraft:filtered"), "item_filter", new JsonObject()), "modifier", json);
            }
            final JsonObject function = json.getAsJsonObject().deepCopy();
            LootJson.addConditions(function, Arrays.stream(conditions).map(LootCondition::toJson).toList());
            return function;
        });
    }
    
    public JsonElement toJson() {
        
        return this.json.get();
    }
    
}
