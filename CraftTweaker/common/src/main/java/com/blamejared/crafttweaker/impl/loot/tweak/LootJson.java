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
        
        final JsonObject object = new JsonObject();
        object.addProperty("type", type);
        return object;
    }
    
    public static boolean isType(final JsonElement json, final String key, final String type) {
        
        final JsonElement found = json.getAsJsonObject().get(key);
        return found != null && found.isJsonPrimitive() && (found.getAsString().equals(type) || ("minecraft:" + found.getAsString()).equals(type));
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
     * Adds conditions to the single {@code condition} that pools, entries, and functions have.
     */
    public static void addConditions(final JsonObject owner, final List<JsonElement> conditions) {
        
        if(conditions.isEmpty()) {
            return;
        }
        final JsonArray terms = new JsonArray();
        final JsonElement existing = owner.get("condition");
        if(existing != null) {
            if(existing.isJsonObject() && existing.getAsJsonObject().get("type").getAsString().equals("minecraft:all_of")
                    && existing.getAsJsonObject().get("terms").isJsonArray()) {
                terms.addAll(existing.getAsJsonObject().getAsJsonArray("terms"));
            } else {
                terms.add(existing);
            }
        }
        conditions.forEach(terms::add);
        owner.add("condition", terms.size() == 1 ? terms.get(0) : with(typed("minecraft:all_of"), "terms", terms));
    }
    
    /**
     * Adds functions to the single {@code modifier} that pools and entries have.
     */
    public static void addFunctions(final JsonObject owner, final List<JsonElement> functions) {
        
        if(functions.isEmpty()) {
            return;
        }
        final JsonArray all = new JsonArray();
        final JsonElement existing = owner.get("modifier");
        if(existing != null) {
            if(existing.isJsonArray()) {
                all.addAll(existing.getAsJsonArray());
            } else {
                all.add(existing);
            }
        }
        functions.forEach(all::add);
        owner.add("modifier", all.size() == 1 ? all.get(0) : all);
    }
    
}
