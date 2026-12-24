package com.blamejared.crafttweaker.mixin.common.transform.server;

import com.blamejared.crafttweaker.impl.script.ScriptReloader;
import net.minecraft.core.LayeredRegistryAccess;
import net.minecraft.core.Registry;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(ReloadableServerResources.class)
public abstract class MixinReloadableServerResources {
    
    // Tag scripts have to run before anything else is loaded, so loot tables, recipes and so on see the changes
    @ModifyVariable(method = "loadResources", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static List<Registry.PendingTags<?>> crafttweaker$runTagScripts(List<Registry.PendingTags<?>> updatedContextTags, ResourceManager resourceManager, LayeredRegistryAccess<RegistryLayer> contextLayers) {
        
        return ScriptReloader.runTagScripts(updatedContextTags, contextLayers.compositeAccess());
    }
    
    // This is the first moment where both the tags and the default components of items can be used
    @Inject(method = "updateComponentsAndStaticRegistryTags", at = @At("TAIL"))
    private void crafttweaker$runScripts(CallbackInfo ci) {
        
        ScriptReloader.runScripts((ReloadableServerResources) (Object) this);
    }
    
}
