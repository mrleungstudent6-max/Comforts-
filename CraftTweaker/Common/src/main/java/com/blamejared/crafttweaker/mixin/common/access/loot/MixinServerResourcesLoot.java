package com.blamejared.crafttweaker.mixin.common.access.loot;

import com.blamejared.crafttweaker.impl.loot.tweak.LoadedLootTables;
import net.minecraft.commands.Commands;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ServerResources;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerResources.class)
public abstract class MixinServerResourcesLoot {
    
    @Inject(method = "<init>", at = @At("RETURN"))
    private void crafttweaker$rememberLootTables(final RegistryAccess registries, final Commands.CommandSelection selection, final int level, final CallbackInfo info) {
        
        LoadedLootTables.setResources((ServerResources) (Object) this);
    }
    
}
