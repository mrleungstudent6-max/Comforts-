package lilypuree.decorative_blocks;

import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.CommonAPI;
import lilypuree.decorative_blocks.core.*;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fluids.FluidType;
import lilypuree.decorative_blocks.events.ClientEventHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class DecorativeBlocks {

    public DecorativeBlocks(FMLJavaModLoadingContext context) {
        DBTags.init();
        CommonAPI.init();
        Registration.init();
        DBBlocks.init();
        DBItems.init();
        
        BusGroup busGroup = context.getModBusGroup();
        FMLCommonSetupEvent.getBus(busGroup).addListener(event -> event.enqueueWork(DecorativeBlocksCommon::init));
        RegisterEvent.getBus(busGroup).addListener(this::onRegisterEvent);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientEventHandler.init(busGroup);
        }
    }

    private void onRegisterEvent(RegisterEvent event) {
        if (event.getRegistryKey() == ForgeRegistries.FLUID_TYPES.get().getRegistryKey()) {
            registerFluidTypes(event.getForgeRegistry());
        }
    }

    private void registerFluidTypes(IForgeRegistry<FluidType> registry) {
        registry.register(DBNames.STILL_THATCH, Registration.STILL_THATCH.get().getFluidType());
        registry.register(DBNames.FLOWING_THATCH, Registration.FLOWING_THATCH.get().getFluidType());
    }
}
