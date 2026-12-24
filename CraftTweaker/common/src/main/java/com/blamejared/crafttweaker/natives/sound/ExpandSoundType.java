package com.blamejared.crafttweaker.natives.sound;

import net.minecraft.core.Holder;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/sound/SoundType")
@NativeTypeRegistration(value = BlockSoundSet.class, zenCodeName = "crafttweaker.api.sound.SoundType")
public class ExpandSoundType {
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("volume")
    public static float getVolume(BlockSoundSet internal) {
        
        return internal.volume();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("pitch")
    public static float getPitch(BlockSoundSet internal) {
        
        return internal.pitch();
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    @ZenCodeType.Getter("breakSound")
    public static SoundEvent getBreakSound(BlockSoundSet internal) {
        
        return internal.breakSound().map(Holder::value).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    @ZenCodeType.Getter("stepSound")
    public static SoundEvent getStepSound(BlockSoundSet internal) {
        
        return internal.stepSound().map(Holder::value).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    @ZenCodeType.Getter("placeSound")
    public static SoundEvent getPlaceSound(BlockSoundSet internal) {
        
        return internal.placeSound().map(Holder::value).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    @ZenCodeType.Getter("hitSound")
    public static SoundEvent getHitSound(BlockSoundSet internal) {
        
        return internal.hitSound().map(Holder::value).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method
    @ZenCodeType.Getter("fallSound")
    public static SoundEvent getFallSound(BlockSoundSet internal) {
        
        return internal.fallSound().map(Holder::value).orElse(null);
    }
    
}
