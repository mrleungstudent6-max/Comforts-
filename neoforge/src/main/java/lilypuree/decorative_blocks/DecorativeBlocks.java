package lilypuree.decorative_blocks;

import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.CommonAPI;
import lilypuree.decorative_blocks.core.DBBlocks;
import lilypuree.decorative_blocks.core.DBItems;
import lilypuree.decorative_blocks.core.DBNames;
import lilypuree.decorative_blocks.core.DBTags;
import lilypuree.decorative_blocks.core.Registration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class DecorativeBlocks {

    public DecorativeBlocks(IEventBus modBus) {
        DBTags.init();
        CommonAPI.init();
        Registration.init();
        DBBlocks.init();
        DBItems.init();
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(DecorativeBlocksCommon::init));
        modBus.addListener(this::registerFluidTypes);
    }

    private void registerFluidTypes(RegisterEvent event) {
        event.register(NeoForgeRegistries.Keys.FLUID_TYPES, registry -> {
            registry.register(DBNames.STILL_THATCH, Registration.STILL_THATCH.get().getFluidType());
            registry.register(DBNames.FLOWING_THATCH, Registration.FLOWING_THATCH.get().getFluidType());
        });
    }
}
