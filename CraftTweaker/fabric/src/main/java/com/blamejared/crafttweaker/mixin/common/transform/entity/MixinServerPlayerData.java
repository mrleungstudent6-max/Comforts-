package com.blamejared.crafttweaker.mixin.common.transform.entity;

import com.blamejared.crafttweaker.impl.entity.EntityDataHolder;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class MixinServerPlayerData {
    
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void crafttweaker$keepData(final ServerPlayer old, final boolean keepEverything, final CallbackInfo info) {
        
        ((EntityDataHolder) this).crafttweaker$customData().put(EntityDataHolder.PERSISTENT, ((EntityDataHolder) old).crafttweaker$persistentData().copy());
    }
    
}
