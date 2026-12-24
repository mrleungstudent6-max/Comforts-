package com.blamejared.crafttweaker.mixin.common.access.entity;

import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractArrow.class)
public interface AccessAbstractArrow {
    
    @Accessor("baseDamage")
    double crafttweaker$getBaseDamage();
    
}
