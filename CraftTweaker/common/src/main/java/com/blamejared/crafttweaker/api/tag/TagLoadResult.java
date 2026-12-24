package com.blamejared.crafttweaker.api.tag;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The tags of a registry.
 *
 * @param key  The key of the registry.
 * @param tags The tags by ID. This map has to be mutable.
 */
public record TagLoadResult<T>(ResourceKey<? extends Registry<T>> key, Map<Identifier, Collection<Holder<T>>> tags) {
    
    /**
     * Collects the tags that are currently bound in the given registry.
     */
    public static <T> TagLoadResult<T> of(final Registry<T> registry) {
        
        final Map<Identifier, Collection<Holder<T>>> tags = new HashMap<>();
        registry.getTags().forEach(tag -> tags.put(tag.key().location(), tag.stream().toList()));
        return new TagLoadResult<>(registry.key(), tags);
    }
    
    public static <T> TagLoadResult<T> of(final ResourceKey<? extends Registry<T>> key, final TagLoader.LoadResult<T> result) {
        
        final Map<Identifier, Collection<Holder<T>>> tags = new HashMap<>();
        result.tags().forEach((tag, content) -> tags.put(tag.location(), content));
        return new TagLoadResult<>(key, tags);
    }
    
    /**
     * Copies the tags, so they can be compared after the scripts were run.
     */
    public Map<Identifier, List<Holder<T>>> snapshot() {
        
        final Map<Identifier, List<Holder<T>>> snapshot = new HashMap<>();
        this.tags().forEach((id, content) -> snapshot.put(id, List.copyOf(content)));
        return snapshot;
    }
    
    public TagLoader.LoadResult<T> toVanilla() {
        
        final Map<TagKey<T>, List<Holder<T>>> tags = new HashMap<>();
        this.tags().forEach((id, content) -> tags.put(TagKey.create(this.key(), id), List.copyOf(content)));
        return new TagLoader.LoadResult<>(this.key(), tags);
    }
    
}
