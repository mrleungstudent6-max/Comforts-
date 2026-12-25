package lilypuree.decorative_blocks.events;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraftforge.client.event.ModelEvent;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientEventHandler {

    @SubscribeEvent
    public static void onEntityRendererRegistry(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Registration.DUMMY_ENTITY_TYPE.get(), EmptyRenderer::new);
    }

    @SubscribeEvent
    public static void onFluidModels(ModelEvent.BakeFluidModels event) {
        FluidModel model = ClientSetup.fluidModel(Registration.referenceHolder).bake(event.materials(), () -> "Thatch");
        event.register(Registration.STILL_THATCH.get(), model);
        event.register(Registration.FLOWING_THATCH.get(), model);
    }
}
