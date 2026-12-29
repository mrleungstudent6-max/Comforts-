/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package cozyhome.mixin;

import cozyhome.CozyIds;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** These three methods make every id with a namespace. */
@Mixin(ResourceLocation.class)
public class ResourceLocationMixin {

    @Inject(method = {"createUntrusted", "tryBySeparator", "tryBuild"}, at = @At("RETURN"), cancellable = true)
    private static void cozyhome$remap(CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation id = cir.getReturnValue();
        if (id == null) return;
        String path = CozyIds.remap(id.getNamespace(), id.getPath());
        if (path != null) cir.setReturnValue(ResourceLocation.fromNamespaceAndPath(CozyIds.NAMESPACE, path));
    }
}
