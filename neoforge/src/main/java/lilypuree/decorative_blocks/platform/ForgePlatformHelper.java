package lilypuree.decorative_blocks.platform;

import lilypuree.decorative_blocks.fluid.ForgeThatchFluidBlock;
import lilypuree.decorative_blocks.fluid.ThatchFluid;
import lilypuree.decorative_blocks.platform.services.IPlatformHelper;
import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.fml.ModList;

public class ForgePlatformHelper implements IPlatformHelper {

    @Override
    public boolean isModLoaded(String modid) {
        return ModList.get().isLoaded(modid);
    }

    @Override
    public LiquidBlock createThatchFluidBlock(RegistryObject<FlowingFluid> fluid, BlockBehaviour.Properties properties) {
        return new ForgeThatchFluidBlock(fluid, properties);
    }

    @Override
    public ThatchFluid createThatchFluid(ThatchFluid.FluidReferenceHolder referenceHolder) {
        return new ThatchFluid(referenceHolder, Fluid.Properties.of().canPushEntity(false).canDrown(false).canExtinguish(false));
    }

    @Override
    public CreativeModeTab.Builder createModTab() {
        return CreativeModeTab.builder();
    }

}
