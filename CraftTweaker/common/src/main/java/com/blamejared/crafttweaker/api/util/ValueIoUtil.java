package com.blamejared.crafttweaker.api.util;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.function.Consumer;

/**
 * Bridges the vanilla {@link ValueInput} and {@link ValueOutput} abstractions to plain {@link CompoundTag}s.
 */
public final class ValueIoUtil {
    
    private ValueIoUtil() {}
    
    public static CompoundTag save(final HolderLookup.Provider registries, final Consumer<ValueOutput> writer) {
        
        final TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
        writer.accept(output);
        return output.buildResult();
    }
    
    public static ValueInput input(final HolderLookup.Provider registries, final CompoundTag tag) {
        
        return TagValueInput.create(ProblemReporter.DISCARDING, registries, tag);
    }
    
}
