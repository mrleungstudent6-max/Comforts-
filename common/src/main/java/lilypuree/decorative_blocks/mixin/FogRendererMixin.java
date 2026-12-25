package lilypuree.decorative_blocks.mixin;

import java.util.ArrayList;
import java.util.List;
import lilypuree.decorative_blocks.client.ThatchFogEnvironment;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Shadow
    @Final
    @Mutable
    private static List<FogEnvironment> FOG_ENVIRONMENTS;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void addThatchFog(CallbackInfo ci) {
        List<FogEnvironment> environments = new ArrayList<>(FOG_ENVIRONMENTS);
        environments.addFirst(new ThatchFogEnvironment());
        FOG_ENVIRONMENTS = environments;
    }
}
