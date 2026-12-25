package com.blamejared.crafttweaker.impl.entity;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/**
 * Stores the custom data that scripts can attach to entities.
 */
public final class FabricEntityData {
    
    private static final AttachmentType<CompoundTag> CUSTOM_DATA = AttachmentRegistry.<CompoundTag> builder()
            .initializer(CompoundTag::new)
            .persistent(CompoundTag.CODEC)
            .buildAndRegister(CraftTweakerConstants.rl("custom_data"));
    
    private static final AttachmentType<CompoundTag> PERSISTENT_DATA = AttachmentRegistry.<CompoundTag> builder()
            .initializer(CompoundTag::new)
            .persistent(CompoundTag.CODEC)
            .copyOnDeath()
            .buildAndRegister(CraftTweakerConstants.rl("persistent_data"));
    
    private FabricEntityData() {}
    
    /**
     * Registers the attachments, which has to happen before any entity is loaded.
     */
    public static void init() {}
    
    public static CompoundTag customData(final Entity entity) {
        
        return entity.getAttachedOrCreate(CUSTOM_DATA);
    }
    
    /**
     * Gets the data of a player that is kept when they die.
     */
    public static CompoundTag persistentData(final ServerPlayer player) {
        
        return player.getAttachedOrCreate(PERSISTENT_DATA);
    }
    
}
