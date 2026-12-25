package com.tmcrashes.mixin;

import com.tmcrashes.TmCrashes;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin {
   @Inject(method = "loadLevel", at = @At("TAIL"))
   private void tmcrashes$afterLoad(CallbackInfo ci) {
      TmCrashes.onServerLoaded((MinecraftServer)(Object)this);
   }
}
