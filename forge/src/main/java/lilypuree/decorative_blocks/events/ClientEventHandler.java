package lilypuree.decorative_blocks.events;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;

public class ClientEventHandler {

    private static void onEntityRendererRegistry(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Registration.DUMMY_ENTITY_TYPE.get(), EmptyRenderer::new);
    }

    public static void init(BusGroup busGroup) {
        EntityRenderersEvent.RegisterRenderers.getBus(busGroup).addListener(ClientEventHandler::onEntityRendererRegistry);
        FMLClientSetupEvent.getBus(busGroup).addListener(ClientEventHandler::clientSetup);
    }

    private static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientSetup.initRenderLayers(ItemBlockRenderTypes::setRenderLayer);
        });
    }
}
