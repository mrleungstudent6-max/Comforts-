package com.blamejared.crafttweaker.natives.entity.type.player;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import org.openzen.zencode.java.ZenCodeType;

/**
 * An entity that looks like a player: a player or a mannequin.
 */
@ZenRegister
@Document("vanilla/api/entity/type/player/Avatar")
@NativeTypeRegistration(value = Avatar.class, zenCodeName = "crafttweaker.api.entity.type.player.Avatar")
public class ExpandAvatar {
    
    /**
     * Sets which arm is the main arm.
     *
     * @docParam arm <constant:minecraft:entity/humanoidarm:left>
     */
    @ZenCodeType.Method
    public static void setMainArm(Avatar internal, HumanoidArm arm) {
        
        internal.setMainArm(arm);
    }
    
}
