package com.blamejared.crafttweaker.mixin.common.transform.registry;

import com.blamejared.crafttweaker.impl.script.PendingTagContents;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public abstract class MixinMappedRegistry<T> {
    
    @Inject(method = "prepareTagReload", at = @At("RETURN"))
    private void crafttweaker$storePendingTags(TagLoader.LoadResult<T> tags, CallbackInfoReturnable<Registry.PendingTags<T>> cir) {
        
        PendingTagContents.store(cir.getReturnValue(), tags);
    }
    
}
