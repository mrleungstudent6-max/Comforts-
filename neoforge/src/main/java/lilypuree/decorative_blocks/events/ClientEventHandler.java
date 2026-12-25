package lilypuree.decorative_blocks.events;

import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import lilypuree.decorative_blocks.entity.DummyEntityForSitting;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(value = Dist.CLIENT, modid = Constants.MOD_ID)
public class ClientEventHandler {

    @SubscribeEvent
    public static void onEntityRendererRegistry(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> helper.register(Registration.DUMMY_ENTITY_TYPE.getId(), (EntityRendererProvider<DummyEntityForSitting>) EmptyRenderer::new));
    }

    @SubscribeEvent
    public static void onFluidModels(RegisterFluidModelsEvent event) {
        event.register(Registration.THATCH.get(), ClientSetup.fluidModel(Registration.referenceHolder));
    }
}
