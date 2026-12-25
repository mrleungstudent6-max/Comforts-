package lilypuree.decorative_blocks.client;

import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

public class ClientSetup {

    public static FluidModel.Unbaked fluidModel(ThatchFluid.FluidReferenceHolder referenceHolder) {
        return new FluidModel.Unbaked(new Material(referenceHolder.thatchStillTexture()), new Material(referenceHolder.thatchFlowingTexture()), null, null);
    }
}
