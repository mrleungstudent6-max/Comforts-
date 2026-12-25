package com.blamejared.crafttweaker.impl.loot.tweak;


import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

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
    
    Codec<T> codec(final ToIntFunction<T> id) {
        
        return Codec.INT.fieldOf("id").flatXmap(it -> {
            final WeakReference<T> reference = this.objects.get(it);
            final T object = reference == null ? null : reference.get();
            return object == null ? DataResult.error(() -> "This part can only be created by a script") : DataResult.success(object);
        }, it -> DataResult.success(id.applyAsInt(it))).codec(); // has to end with codec(), or the game looks for the id in a "value" field
    }
    
}
