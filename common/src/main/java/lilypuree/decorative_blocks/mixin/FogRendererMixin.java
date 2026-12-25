package lilypuree.decorative_blocks.mixin;

import lilypuree.decorative_blocks.client.ThatchFog;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {

    @Inject(method = "computeFogColor", at = @At("RETURN"), cancellable = true)
    private static void thatchColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkness, CallbackInfoReturnable<Vector4f> cir) {
        cir.setReturnValue(ThatchFog.getColor(camera.getEntity(), cir.getReturnValue()));
    }

    @Inject(method = "setupFog", at = @At("RETURN"), cancellable = true)
    private static void thatchFog(Camera camera, FogRenderer.FogMode mode, Vector4f color, float renderDistance, boolean thick, float partialTick, CallbackInfoReturnable<FogParameters> cir) {
        cir.setReturnValue(ThatchFog.setupFog(camera.getEntity(), cir.getReturnValue(), renderDistance));
    }
}
