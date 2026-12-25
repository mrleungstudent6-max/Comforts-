package lilypuree.decorative_blocks.events;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

public class ClientEventHandler {

    private static void onEntityRendererRegistry(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Registration.DUMMY_ENTITY_TYPE.get(), EmptyRenderer::new);
    }

    public static void init(IEventBus eventBus) {
        eventBus.addListener(ClientEventHandler::onEntityRendererRegistry);
        eventBus.addListener(ClientEventHandler::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientSetup.initRenderLayers(ItemBlockRenderTypes::setRenderLayer);
            ClientSetup.initItemProperties((item, name, value) -> ItemProperties.register(item, name, (stack, level, entity, seed) -> value.applyAsInt(stack)));
        });
    }
}
