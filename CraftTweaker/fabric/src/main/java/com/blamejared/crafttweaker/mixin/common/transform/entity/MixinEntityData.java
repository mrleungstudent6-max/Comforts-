package com.blamejared.crafttweaker.mixin.common.transform.entity;

import com.blamejared.crafttweaker.impl.entity.EntityDataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class MixinEntityData implements EntityDataHolder {
    
    @Unique
    private static final String CRAFTTWEAKER$KEY = "crafttweaker:custom_data";
    
    @Unique
    private CompoundTag crafttweaker$data;
    
    @Override
    public CompoundTag crafttweaker$customData() {
        
        if(this.crafttweaker$data == null) {
            this.crafttweaker$data = new CompoundTag();
        }
        return this.crafttweaker$data;
    }
    
    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void crafttweaker$save(final CompoundTag tag, final CallbackInfoReturnable<CompoundTag> info) {
        
        if(this.crafttweaker$data != null && !this.crafttweaker$data.isEmpty()) {
            tag.put(CRAFTTWEAKER$KEY, this.crafttweaker$data.copy());
        }
    }
    
    @Inject(method = "load", at = @At("RETURN"))
    private void crafttweaker$load(final CompoundTag tag, final CallbackInfo info) {
        
        this.crafttweaker$data = tag.contains(CRAFTTWEAKER$KEY) ? tag.getCompound(CRAFTTWEAKER$KEY).copy() : null;
    }
    
}
