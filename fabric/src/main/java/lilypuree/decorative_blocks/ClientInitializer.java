package lilypuree.decorative_blocks;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import lilypuree.decorative_blocks.entity.DummyEntityForSitting;

public class ClientInitializer implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Registry.<EntityRendererProvider<?>, EntityRendererProvider<DummyEntityForSitting>>register(BuiltInClientRegistries.ENTITY_RENDERER, Registration.DUMMY_ENTITY_TYPE.getId(), EmptyRenderer::new);
        registerThatchlike(Registration.referenceHolder);
    }

    public static void registerThatchlike(ThatchFluid.FluidReferenceHolder referenceHolder) {
        FluidRenderingRegistry.register(referenceHolder.getFluid(), ClientSetup.fluidModel(referenceHolder));
    }
}
