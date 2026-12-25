package com.blamejared.crafttweaker.mixin.common.access.level;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.ServerExplosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerExplosion.class)
public interface AccessServerExplosion {
    
    @Accessor("damageSource")
    DamageSource crafttweaker$getDamageSource();
    
}
