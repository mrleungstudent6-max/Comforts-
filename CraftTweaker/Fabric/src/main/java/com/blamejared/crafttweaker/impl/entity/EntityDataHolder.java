package com.blamejared.crafttweaker.impl.entity;

import net.minecraft.nbt.CompoundTag;

/**
 * Implemented by all entities, stores the custom data that scripts can attach to them.
 */
public interface EntityDataHolder {
    
    String PERSISTENT = "persistent";
    
    CompoundTag crafttweaker$customData();
    
    /**
     * Gets the part of the data that players keep when they die.
     */
    default CompoundTag crafttweaker$persistentData() {
        
        final CompoundTag data = this.crafttweaker$customData();
        if(!data.contains(PERSISTENT)) {
            data.put(PERSISTENT, new CompoundTag());
        }
        return data.getCompound(PERSISTENT);
    }
    
}
