package lilypuree.decorative_blocks.client;

import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector4f;

/**
 * The view from inside of thatch.
 */
public class ThatchFog {

    public static FogParameters setupFog(Entity entity, FogParameters fog, float renderDistance) {
        if (getThatch(entity) == null) {
            return fog;
        }
        boolean spectator = entity.isSpectator();
        return new FogParameters(spectator ? -8.0F : 0.25F, spectator ? renderDistance * 0.5F : 1.0F, fog.shape(), fog.red(), fog.green(), fog.blue(), fog.alpha());
    }

    public static Vector4f getColor(Entity entity, Vector4f color) {
        ThatchFluid fluid = getThatch(entity);
        if (fluid == null) {
            return color;
        }
        int thatch = fluid.getReferenceHolder().color();
        return new Vector4f(ARGB.red(thatch) / 255.0F, ARGB.green(thatch) / 255.0F, ARGB.blue(thatch) / 255.0F, color.w);
    }

    private static ThatchFluid getThatch(Entity entity) {
        Vec3 eyes = entity.getEyePosition();
        BlockPos pos = BlockPos.containing(eyes);
        var state = entity.level().getFluidState(pos);
        return state.getType() instanceof ThatchFluid fluid && eyes.y < pos.getY() + state.getHeight(entity.level(), pos) ? fluid : null;
    }
}
