package com.blamejared.crafttweaker.natives.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Shearable;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/entity/Shearable")
@NativeTypeRegistration(value = Shearable.class, zenCodeName = "crafttweaker.api.entity.Shearable")
public class ExpandShearable {
    
    /**
     * Shears the entity.
     *
     * @param source The source of the shear.
     */
    @ZenCodeType.Method
    public static void shear(Shearable internal, SoundSource source, @ZenCodeType.Optional("<item:minecraft:shears>") IItemStack tool) {
        
        if(internal instanceof Entity entity && entity.level() instanceof ServerLevel level) {
            internal.shear(level, source, tool.getInternal());
        }
    }
    
    /**
     * Checks if the entity is ready for shearing.
     *
     * @return True if the entity is ready for shearing.
     */
    @ZenCodeType.Getter("readyForShearing")
    public static boolean readyForShearing(Shearable internal) {
        
        return internal.readyForShearing();
    }
    
}
