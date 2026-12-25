package lilypuree.decorative_blocks.events;

import net.minecraft.client.renderer.block.FluidModel;
import net.minecraftforge.client.event.ModelEvent;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.client.ClientSetup;
import lilypuree.decorative_blocks.core.Registration;
import lilypuree.decorative_blocks.entity.EmptyRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import lilypuree.decorative_blocks.entity.DummyEntityForSitting;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ClientEventHandler {

    // Fired on the mod bus, which the annotation of this class does not cover
    public static void init(BusGroup busGroup) {
        RegisterEvent.getBus(busGroup).addListener(ClientEventHandler::onEntityRendererRegistry);
    }

    private static void onEntityRendererRegistry(RegisterEvent event) {
        event.register(ClientRegistries.ENTITY_RENDERER, helper -> helper.register(Registration.DUMMY_ENTITY_TYPE.getId(), (EntityRendererProvider<DummyEntityForSitting>) EmptyRenderer::new));
    }

    @SubscribeEvent
    public static void onFluidModels(ModelEvent.BakeFluidModels event) {
        FluidModel model = ClientSetup.fluidModel(Registration.referenceHolder).bake(event.materials(), () -> "Thatch");
        event.register(Registration.THATCH.get(), model);
    }
}
