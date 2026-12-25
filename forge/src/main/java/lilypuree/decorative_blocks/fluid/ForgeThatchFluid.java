package lilypuree.decorative_blocks.fluid;

import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;

public class ForgeThatchFluid extends ThatchFluid {
    private static final FluidType.Properties FLUID_PROPERTIES = FluidType.Properties.create()
            .sound(SoundActions.BUCKET_FILL, SoundEvents.CROP_BREAK.value())
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.CROP_BREAK.value())
            .density(200)
            .viscosity(2000)
            .motionScale(1)
            .fallDistanceModifier(1)
            .canPushEntity(false)
            .canSwim(false)
            .canDrown(false);

    private final FluidType fluidType = new FluidType(FLUID_PROPERTIES);

    public ForgeThatchFluid(FluidReferenceHolder referenceHolder) {
        super(referenceHolder, Properties.of());
    }

    @Override
    public FluidType getFluidType() {
        return this.fluidType;
    }
}
