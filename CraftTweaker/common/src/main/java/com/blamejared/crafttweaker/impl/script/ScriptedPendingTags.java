package com.blamejared.crafttweaker.impl.script;

import com.blamejared.crafttweaker.api.util.GenericUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Pending tags whose lookup also knows the tags that scripts add after the tags were applied. Commands keep using this lookup for as long as the
 * resources are loaded, so they would not know those tags otherwise.
 */
final class ScriptedPendingTags<T> implements Registry.PendingTags<T> {
    
    private final Registry<T> registry;
    private final Registry.PendingTags<T> delegate;
    private final HolderLookup.RegistryLookup<T> lookup;
    private volatile boolean applied;
    
    ScriptedPendingTags(final Registry<T> registry, final Registry.PendingTags<T> delegate) {
        
        this.registry = registry;
        this.delegate = delegate;
        this.lookup = new Lookup();
    }
    
    @Override
    public ResourceKey<? extends Registry<? extends T>> key() {
        
        return this.delegate.key();
    }
    
    @Override
    public HolderLookup.RegistryLookup<T> lookup() {
        
        return this.lookup;
    }
    
    @Override
    public void apply() {
        
        this.delegate.apply();
        this.applied = true;
    }
    
    @Override
    public int size() {
        
        return this.delegate.size();
    }
    
    /**
     * Gets the content of the tags. NeoForge adds this method to the interface.
     */
    @SuppressWarnings("unused")
    public Map<TagKey<T>, List<Holder<T>>> contents() {
        
        return PendingTagContents.get(this.delegate)
                .map(it -> GenericUtil.<TagLoader.LoadResult<T>> uncheck(it).tags())
                .orElseGet(Map::of);
    }
    
    /**
     * Gets the content of a tag. Forge adds this method to the interface.
     */
    @SuppressWarnings("unused")
    public List<Holder<T>> getPending(final TagKey<T> key) {
        
        return List.copyOf(this.contents().getOrDefault(key, List.of()));
    }
    
    /**
     * Fabric has a mixin for this class.
     */
    private final class Lookup implements HolderLookup.RegistryLookup.Delegate<T> {
        
        @Override
        public HolderLookup.RegistryLookup<T> parent() {
            
            return ScriptedPendingTags.this.delegate.lookup();
        }
        
        @Override
        public Optional<HolderSet.Named<T>> get(final TagKey<T> id) {
            
            return ScriptedPendingTags.this.applied ? ScriptedPendingTags.this.registry.get(id) : this.parent().get(id);
        }
        
        @Override
        public Stream<HolderSet.Named<T>> listTags() {
            
            return ScriptedPendingTags.this.applied ? ScriptedPendingTags.this.registry.listTags() : this.parent().listTags();
        }
        
    }
    
}
