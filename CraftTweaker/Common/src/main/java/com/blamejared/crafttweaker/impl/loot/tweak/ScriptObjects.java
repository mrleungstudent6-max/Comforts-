package com.blamejared.crafttweaker.impl.loot.tweak;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.storage.loot.Serializer;

import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.ToIntFunction;

/**
 * Gives parts of loot tables that come from scripts a number, since code cannot be written to a loot table.
 */
final class ScriptObjects<T> {
    
    private final Map<Integer, WeakReference<T>> objects = new ConcurrentHashMap<>();
    private final AtomicInteger nextId = new AtomicInteger();
    
    int nextId() {
        
        return this.nextId.incrementAndGet();
    }
    
    void add(final int id, final T object) {
        
        this.objects.values().removeIf(it -> it.get() == null);
        this.objects.put(id, new WeakReference<>(object));
    }
    
    Serializer<T> serializer(final ToIntFunction<T> id) {
        
        return new Serializer<>() {
            
            @Override
            public void serialize(final JsonObject json, final T object, final JsonSerializationContext context) {
                
                json.addProperty("id", id.applyAsInt(object));
            }
            
            @Override
            public T deserialize(final JsonObject json, final JsonDeserializationContext context) {
                
                final WeakReference<T> reference = ScriptObjects.this.objects.get(GsonHelper.getAsInt(json, "id"));
                final T object = reference == null ? null : reference.get();
                if(object == null) {
                    throw new JsonParseException("This part can only be created by a script");
                }
                return object;
            }
        };
    }
    
}
