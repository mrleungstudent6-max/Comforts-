package com.blamejared.crafttweaker.natives.block.entity;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.openzen.zencode.java.ZenCodeType;

/**
 * @docParam this <blockentitytype:minecraft:chest>
 */
@ZenRegister
@Document("vanilla/api/block/entity/BlockEntityType")
@NativeTypeRegistration(value = BlockEntityType.class, zenCodeName = "crafttweaker.api.block.entity.BlockEntityType")
public class ExpandBlockEntityType {
    
    /**
     * Checks if block entities of this type can exist at the given state.
     *
     * @docParam state <blockstate:minecraft:chest>
     */
    @ZenCodeType.Method
    public static boolean isValid(BlockEntityType<BlockEntity> internal, BlockState state) {
        
        return internal.isValid(state);
    }
    
    /**
     * Gets the registry name of this type.
     */
    @ZenCodeType.Getter("registryName")
    public static ResourceLocation getRegistryName(BlockEntityType<BlockEntity> internal) {
        
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(internal);
    }
    
    /**
     * Gets the bracket that returns this type.
     */
    @ZenCodeType.Getter("commandString")
    public static String getCommandString(BlockEntityType<BlockEntity> internal) {
        
        return rawGetCommandString(internal);
    }
    
    public static String rawGetCommandString(BlockEntityType<?> internal) {
        
        return "<blockentitytype:" + BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(internal) + ">";
    }
    
}
