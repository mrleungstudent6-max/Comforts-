package com.blamejared.crafttweaker.mixin.common.transform.server;

import com.blamejared.crafttweaker.impl.script.ScriptSynchronizer;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(PlayerList.class)
public abstract class MixinPlayerList {
    
    @Shadow
    @Final
    private List<ServerPlayer> players;
    
    @Inject(method = "placeNewPlayer", at = @At("TAIL"))
    private void crafttweaker$sendScripts(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
        
        ScriptSynchronizer.sendTo(player);
    }
    
    // This is after the tags were sent
    @Inject(method = "reloadResources", at = @At("TAIL"))
    private void crafttweaker$sendScriptsToAll(CallbackInfo ci) {
        
        this.players.forEach(ScriptSynchronizer::sendTo);
    }
    
}
