package com.blamejared.crafttweaker.impl.loot.tweak;

import com.blamejared.crafttweaker.api.data.IData;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.ByteNBT;
import net.minecraft.nbt.CollectionNBT;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NumberNBT;
import net.minecraft.nbt.INBT;

import java.util.List;
import java.util.stream.Stream;

/**
 * Small helpers to write the parts of loot tables in their data pack format.
 */
public final class LootJson {
    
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
    
    // The Gson of this Minecraft version has no public deepCopy
    public static JsonObject copy(final JsonObject json) {
        
        return new JsonParser().parse(json.toString()).getAsJsonObject();
    }
    
    public static JsonElement of(final IData data) {
        
        return of(data.getInternal());
    }
    
    // Maps of scripts are stored as NBT, which turns true into the number 1, so bytes with 0 and 1 become booleans again
    private static JsonElement of(final INBT tag) {
        
        if(tag instanceof CompoundNBT) {
            final CompoundNBT compound = (CompoundNBT) tag;
            final JsonObject object = new JsonObject();
            compound.keySet().forEach(key -> object.add(key, of(compound.get(key))));
            return object;
        }
        if(tag instanceof CollectionNBT) {
            final CollectionNBT<?> list = (CollectionNBT<?>) tag;
            return array(list.stream().map(LootJson::of));
        }
        if(tag instanceof ByteNBT && (((ByteNBT) tag).getByte() == 0 || ((ByteNBT) tag).getByte() == 1)) {
            return new JsonPrimitive(((ByteNBT) tag).getByte() == 1);
        }
        return tag instanceof NumberNBT ? new JsonPrimitive(((NumberNBT) tag).getAsNumber()) : new JsonPrimitive(tag.getString());
    }
    
    /**
     * Adds conditions to the {@code conditions} that pools, entries, and functions have.
     */
    public static void addConditions(final JsonObject owner, final List<JsonElement> conditions) {
        
        addTo(owner, "conditions", conditions);
    }
    
    /**
     * Adds functions to the {@code functions} that pools and entries have.
     */
    public static void addFunctions(final JsonObject owner, final List<JsonElement> functions) {
        
        addTo(owner, "functions", functions);
    }
    
    private static void addTo(final JsonObject owner, final String key, final List<JsonElement> added) {
        
        if(added.isEmpty()) {
            return;
        }
        final JsonArray all = new JsonArray();
        if(owner.has(key)) {
            all.addAll(owner.getAsJsonArray(key));
        }
        added.forEach(all::add);
        owner.add(key, all);
    }
    
}
