package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.op.IDataOps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

import java.util.List;
import java.util.stream.Stream;

/**
 * Small helpers to write the parts of loot tables in their data pack format.
 */
public final class LootJson {
    
    /**
     * Maps of scripts are stored as NBT, which turns {@code true} into the number 1, so 0 and 1 are read as booleans too.
     */
    public static final JsonOps OPS = new JsonOps(false) {
        
        @Override
        public DataResult<Boolean> getBooleanValue(final JsonElement input) {
            
            if(input instanceof final JsonPrimitive primitive && primitive.isNumber() && (primitive.getAsDouble() == 0 || primitive.getAsDouble() == 1)) {
                return DataResult.success(primitive.getAsDouble() == 1);
            }
            return super.getBooleanValue(input);
        }
    };
    
    private LootJson() {}
    
    public static JsonObject typed(final String type) {
        
        return with(new JsonObject(), "type", type);
    }
    
    public static JsonObject condition(final String type) {
        
        return with(new JsonObject(), "condition", type);
    }
    
    public static JsonObject function(final String type) {
        
        return with(new JsonObject(), "function", type);
    }
    
    /**
     * Reads a condition or function of a script, which can also name its type {@code type} like newer versions of the game do.
     */
    public static JsonElement of(final IData data, final String typeKey) {
        
        final JsonElement json = of(data);
        renameType(json, typeKey);
        return json;
    }
    
    private static void renameType(final JsonElement json, final String typeKey) {
        
        if(json.isJsonArray()) {
            json.getAsJsonArray().forEach(it -> renameType(it, typeKey));
        } else if(json.isJsonObject()) {
            final JsonObject object = json.getAsJsonObject();
            if(!object.has(typeKey) && object.has("type")) {
                object.add(typeKey, object.remove("type"));
            }
            // The conditions that are inside of any_of, all_of, and inverted
            for(final String key : List.of("terms", "term")) {
                if(object.has(key)) {
                    renameType(object.get(key), typeKey);
                }
            }
        }
    }
    
    public static JsonObject with(final JsonObject object, final String key, final JsonElement value) {
        
        object.add(key, value);
        return object;
    }
    
    public static JsonObject with(final JsonObject object, final String key, final Number value) {
        
        return with(object, key, new JsonPrimitive(value));
    }
    
    public static JsonObject with(final JsonObject object, final String key, final String value) {
        
        return with(object, key, new JsonPrimitive(value));
    }
    
    public static JsonObject with(final JsonObject object, final String key, final boolean value) {
        
        return with(object, key, new JsonPrimitive(value));
    }
    
    public static JsonElement range(final Number min, final Number max) {
        
        if(min.doubleValue() > max.doubleValue()) {
            throw new IllegalArgumentException("The minimum " + min + " is bigger than the maximum " + max);
        }
        if(min.equals(max)) {
            return new JsonPrimitive(min);
        }
        return with(with(typed("minecraft:uniform"), "min", min), "max", max);
    }
    
    public static JsonArray array(final Stream<? extends JsonElement> elements) {
        
        final JsonArray array = new JsonArray();
        elements.forEach(array::add);
        return array;
    }
    
    public static JsonElement of(final IData data) {
        
        return IDataOps.INSTANCE.convertTo(JsonOps.INSTANCE, data);
    }
    
    /**
     * Adds conditions to the {@code conditions} that pools, entries, and functions have.
     */
    public static void addConditions(final JsonObject owner, final List<JsonElement> conditions) {
        
        addAll(owner, "conditions", conditions);
    }
    
    /**
     * Adds functions to the {@code functions} that pools and entries have.
     */
    public static void addFunctions(final JsonObject owner, final List<JsonElement> functions) {
        
        addAll(owner, "functions", functions);
    }
    
    private static void addAll(final JsonObject owner, final String key, final List<JsonElement> added) {
        
        if(added.isEmpty()) {
            return;
        }
        final JsonArray all = new JsonArray();
        final JsonElement existing = owner.get(key);
        if(existing != null) {
            if(existing.isJsonArray()) {
                all.addAll(existing.getAsJsonArray());
            } else {
                all.add(existing);
            }
        }
        added.forEach(all::add);
        owner.add(key, all);
    }
    
}
