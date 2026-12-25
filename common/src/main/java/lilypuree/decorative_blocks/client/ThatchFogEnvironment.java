package lilypuree.decorative_blocks.client;

import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

/**
 * The view from inside of thatch.
 */
public class ThatchFogEnvironment extends FogEnvironment {

    @Override
    public void setupFog(FogData fog, Camera camera, ClientLevel level, float renderDistance, DeltaTracker deltaTracker) {
        if (camera.entity().isSpectator()) {
            fog.environmentalStart = -8.0F;
            fog.environmentalEnd = renderDistance * 0.5F;
        } else {
            fog.environmentalStart = 0.25F;
            fog.environmentalEnd = 1.0F;
        }
        fog.skyEnd = fog.environmentalEnd;
        fog.cloudEnd = fog.environmentalEnd;
    }

    @Override
    public Vector3fc getBaseColor(ClientLevel level, Camera camera, int renderDistance, float partialTicks) {
        ThatchFluid fluid = getThatch(camera.entity());
        return ARGB.vector3fFromRGB24(fluid == null ? -1 : fluid.getReferenceHolder().color());
    }

    @Override
    public boolean isApplicable(FogType fogType, Entity entity) {
        return getThatch(entity) != null;
    }

    private static ThatchFluid getThatch(Entity entity) {
        Vec3 eyes = entity.getEyePosition();
        BlockPos pos = BlockPos.containing(eyes);
        var state = entity.level().getFluidState(pos);
        return state.getType() instanceof ThatchFluid fluid && eyes.y < pos.getY() + state.getHeight(entity.level(), pos) ? fluid : null;
    }
}
