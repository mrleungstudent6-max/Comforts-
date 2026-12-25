package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.op.IDataOps;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.function.UnaryOperator;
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
    
    public static JsonObject condition(final String type) {
        
        return with(new JsonObject(), "condition", type);
    }
    
    public static JsonObject function(final String type) {
        
        return with(new JsonObject(), "function", type);
    }
    
    public static boolean isFunction(final JsonObject function, final String type) {
        
        final JsonElement actual = function.get("function");
        return actual != null && actual.isJsonPrimitive() && ResourceLocation.parse(type).equals(ResourceLocation.tryParse(actual.getAsString()));
    }
    
    /**
     * Adds conditions to the {@code conditions} that pools, entries, and functions have.
     */
    public static void addConditions(final JsonObject owner, final List<JsonElement> conditions) {
        
        append(owner, "conditions", conditions);
    }
    
    /**
     * Adds functions to the {@code functions} that pools and entries have.
     */
    public static void addFunctions(final JsonObject owner, final List<JsonElement> functions) {
        
        append(owner, "functions", functions);
    }
    
    private static void append(final JsonObject owner, final String key, final List<JsonElement> added) {
        
        if(added.isEmpty()) {
            return;
        }
        final JsonArray all = new JsonArray();
        flat(owner.get(key)).forEach(all::add);
        added.stream().flatMap(LootJson::flat).forEach(all::add);
        owner.add(key, all);
    }
    
    private static Stream<JsonElement> flat(final JsonElement element) {
        
        if(element == null) {
            return Stream.empty();
        }
        return element.isJsonArray() ? element.getAsJsonArray().asList().stream() : Stream.of(element);
    }
    
    /**
     * Reads a condition of a script, which can also use the names of newer game versions.
     */
    public static JsonElement readCondition(final JsonElement data) {
        
        if(!data.isJsonObject()) {
            return data;
        }
        final JsonObject condition = data.getAsJsonObject().deepCopy();
        rename(condition, "type", "condition");
        replace(condition, "term", LootJson::readCondition);
        replaceAll(condition, "terms", LootJson::readCondition);
        return condition;
    }
    
    /**
     * Reads a function of a script, which can also use the names of newer game versions.
     */
    public static JsonElement readFunction(final JsonElement data) {
        
        if(data.isJsonArray()) {
            return array(flat(data).map(LootJson::readFunction));
        }
        if(!data.isJsonObject()) {
            return data;
        }
        final JsonObject function = data.getAsJsonObject().deepCopy();
        rename(function, "type", "function");
        replace(function, "modifier", LootJson::readFunction);
        replaceAll(function, "functions", LootJson::readFunction);
        readConditions(function);
        return function;
    }
    
    /**
     * Reads an entry of a script, which can also use the names of newer game versions.
     */
    public static JsonObject readEntry(final JsonObject data) {
        
        final JsonObject entry = data.deepCopy();
        replaceAll(entry, "functions", LootJson::readFunction);
        final JsonElement modifier = entry.remove("modifier");
        if(modifier != null) {
            addFunctions(entry, List.of(readFunction(modifier)));
        }
        readConditions(entry);
        replaceAll(entry, "children", it -> it.isJsonObject() ? readEntry(it.getAsJsonObject()) : it);
        final JsonElement items = entry.get("items");
        if(!entry.has("name") && items != null && items.isJsonPrimitive() && items.getAsString().startsWith("#")) {
            entry.remove("items");
            entry.addProperty("name", items.getAsString().substring(1));
        }
        return entry;
    }
    
    private static void readConditions(final JsonObject owner) {
        
        replaceAll(owner, "conditions", LootJson::readCondition);
        final JsonElement condition = owner.remove("condition");
        if(condition != null) {
            addConditions(owner, List.of(readCondition(condition)));
        }
    }
    
    private static void rename(final JsonObject object, final String from, final String to) {
        
        if(!object.has(to) && object.has(from)) {
            object.add(to, object.remove(from));
        }
    }
    
    private static void replace(final JsonObject object, final String key, final UnaryOperator<JsonElement> change) {
        
        if(object.has(key)) {
            object.add(key, change.apply(object.get(key)));
        }
    }
    
    private static void replaceAll(final JsonObject object, final String key, final UnaryOperator<JsonElement> change) {
        
        replace(object, key, it -> it.isJsonArray() ? array(flat(it).map(change)) : it);
    }
    
}
