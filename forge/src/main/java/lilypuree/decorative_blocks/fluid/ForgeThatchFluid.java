package lilypuree.decorative_blocks.fluid;

import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;

public class ForgeThatchFluid {
    private static final FluidType.Properties FLUID_PROPERTIES = FluidType.Properties.create()
            .sound(SoundActions.BUCKET_FILL, SoundEvents.CROP_BREAK)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.CROP_BREAK)
            .density(200)
            .viscosity(2000)
            .motionScale(1)
            .fallDistanceModifier(1)
            .canPushEntity(false)
            .canSwim(false)
            .canDrown(false);

    private static class ThatchFluidType extends FluidType {
        private final ThatchFluid.FluidReferenceHolder referenceHolder;

        private ThatchFluidType(ThatchFluid.FluidReferenceHolder referenceHolder) {
            super(FLUID_PROPERTIES);
            this.referenceHolder = referenceHolder;
        }

        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            // called by the constructor of FluidType, before the field is set
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return referenceHolder.thatchStillTexture();
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return referenceHolder.thatchFlowingTexture();
                }
            });
        }
    }

    public static class Flowing extends ThatchFluid.Flowing{
        private final FluidType fluidType;

        public Flowing(FluidReferenceHolder referenceHolder) {
            super(referenceHolder);
            this.fluidType = new ThatchFluidType(referenceHolder);
        }

        @Override
        public FluidType getFluidType() {
            return this.fluidType;
        }
    }

    public static class Source extends ThatchFluid.Source{
        private final FluidType fluidType;

        public Source(FluidReferenceHolder referenceHolder) {
            super(referenceHolder);
            this.fluidType = new ThatchFluidType(referenceHolder);
        }

        @Override
        public FluidType getFluidType() {
            return fluidType;
        }
        
        
        
    }
}
