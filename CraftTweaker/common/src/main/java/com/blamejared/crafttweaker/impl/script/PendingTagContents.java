package com.blamejared.crafttweaker.impl.script;

import net.minecraft.core.Registry;
import net.minecraft.tags.TagLoader;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Remembers which tags are in a {@link Registry.PendingTags}, because the game does not expose the new content of a tag
 * until it is applied.
 */
public final class PendingTagContents {
    
    private static final Map<Registry.PendingTags<?>, TagLoader.LoadResult<?>> CONTENTS = Collections.synchronizedMap(new WeakHashMap<>());
    
    private PendingTagContents() {}
    
    public static void store(final Registry.PendingTags<?> tags, final TagLoader.LoadResult<?> contents) {
        
        CONTENTS.put(tags, contents);
    }
    
    public static Optional<TagLoader.LoadResult<?>> get(final Registry.PendingTags<?> tags) {
        
        return Optional.ofNullable(CONTENTS.get(tags));
    }
    
}
