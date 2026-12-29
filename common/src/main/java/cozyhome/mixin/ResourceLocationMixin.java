/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package cozyhome.mixin;

import cozyhome.CozyIds;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Every id with a namespace goes through ResourceLocation(String, String). */
@Mixin(ResourceLocation.class)
public class ResourceLocationMixin {

    @Shadow
    private static String assertValidNamespace(String namespace, String path) {
        throw new AssertionError();
    }

    @Shadow
    private static String assertValidPath(String namespace, String path) {
        throw new AssertionError();
    }

    @Redirect(method = "<init>(Ljava/lang/String;Ljava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;assertValidNamespace(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private static String cozyhome$namespace(String namespace, String path) {
        return CozyIds.remap(namespace, path) == null ? assertValidNamespace(namespace, path) : CozyIds.NAMESPACE;
    }

    @Redirect(method = "<init>(Ljava/lang/String;Ljava/lang/String;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/ResourceLocation;assertValidPath(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"))
    private static String cozyhome$path(String namespace, String path) {
        String renamed = CozyIds.remap(namespace, path);
        return assertValidPath(namespace, renamed == null ? path : renamed);
    }
}
