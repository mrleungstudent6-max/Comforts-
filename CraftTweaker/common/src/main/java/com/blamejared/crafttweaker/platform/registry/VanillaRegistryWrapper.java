package com.blamejared.crafttweaker.platform.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

public class VanillaRegistryWrapper<T> implements RegistryWrapper<T> {
    
    private final Registry<T> registry;
    
    public VanillaRegistryWrapper(Registry<T> registry) {
        
        this.registry = registry;
    }
    
    @Override
    public Optional<T> getOptional(Identifier location) {
        
        return registry.getOptional(location);
    }
    
    @Override
    public Identifier getKey(T object) {
        
        return registry.getKey(object);
    }
    
    @Override
    public T get(Identifier location) {
        
        return registry.getValue(location);
    }
    
    @Override
    public Stream<T> stream() {
        
        return registry.stream();
    }
    
    @Override
    public boolean containsKey(Identifier location) {
        
        return registry.containsKey(location);
    }
    
    @Override
    public Set<Identifier> keySet() {
        
        return registry.keySet();
    }
    
}
