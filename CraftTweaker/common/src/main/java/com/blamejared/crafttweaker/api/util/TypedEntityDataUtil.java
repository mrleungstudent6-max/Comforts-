package com.blamejared.crafttweaker.api.util;

import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Items keep the type of their entity or block entity in the {@code id} tag of the data.
 */
public final class TypedEntityDataUtil {
    
    public static CustomData entity(final EntityType<?> type, final CustomData data) {
        
        return withId(Services.REGISTRY.keyOrThrow(Registries.ENTITY_TYPE, type).toString(), data);
    }
    
    public static CustomData blockEntity(final BlockEntityType<?> type, final CustomData data) {
        
        return withId(Services.REGISTRY.keyOrThrow(Registries.BLOCK_ENTITY_TYPE, type).toString(), data);
    }
    
    private static CustomData withId(final String id, final CustomData data) {
        
        final CompoundTag tag = data.copyTag();
        tag.putString("id", id);
        return CustomData.of(tag);
    }
    
    private TypedEntityDataUtil() {}
    
}
