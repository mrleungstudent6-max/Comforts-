package lilypuree.decorative_blocks.client;

import java.util.function.BiConsumer;
import lilypuree.decorative_blocks.core.DBBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;

public class ClientSetup {

    public static void initRenderLayers(BiConsumer<Block, RenderType> register) {
        register.accept(DBBlocks.BAR_PANEL.get(), RenderType.cutout());
        register.accept(DBBlocks.LATTICE.get(), RenderType.cutout());
        register.accept(DBBlocks.BONFIRE.get(), RenderType.cutout());
        register.accept(DBBlocks.SOUL_BONFIRE.get(), RenderType.cutout());
        register.accept(DBBlocks.BRAZIER.get(), RenderType.cutout());
        register.accept(DBBlocks.SOUL_BRAZIER.get(), RenderType.cutout());
        register.accept(DBBlocks.CHANDELIER.get(), RenderType.cutout());
        register.accept(DBBlocks.SOUL_CHANDELIER.get(), RenderType.cutout());
    }
}
