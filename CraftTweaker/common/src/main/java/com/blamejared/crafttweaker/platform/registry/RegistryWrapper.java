package com.blamejared.crafttweaker.platform.registry;

import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public interface RegistryWrapper<T> {
    
    Optional<T> getOptional(Identifier location);
    
    Identifier getKey(T object);
    
    T get(Identifier location);
    
    Stream<T> stream();
    
    Set<Identifier> keySet();
    
    boolean containsKey(Identifier location);
    
    default Stream<Identifier> keyStream() {
        
        return keySet().stream();
    }
    
    default Stream<T> getForNamespace(String namespace) {
        
        return this.keyStream()
                .filter(resourceLocation -> resourceLocation.getNamespace().equals(namespace))
                .map(location -> getOptional(location).orElseThrow(() -> new IllegalArgumentException("Cannot get registry object from name: '" + location + "'! This should never happen!")));
    }
    
}
