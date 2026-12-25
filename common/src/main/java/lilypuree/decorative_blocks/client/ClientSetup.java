package lilypuree.decorative_blocks.client;

import java.util.function.BiConsumer;
import lilypuree.decorative_blocks.core.DBBlocks;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

public class ClientSetup {

    public static void initRenderLayers(BiConsumer<Block, ChunkSectionLayer> register) {
        register.accept(DBBlocks.BAR_PANEL.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.LATTICE.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.BONFIRE.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.SOUL_BONFIRE.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.BRAZIER.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.SOUL_BRAZIER.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.CHANDELIER.get(), ChunkSectionLayer.CUTOUT);
        register.accept(DBBlocks.SOUL_CHANDELIER.get(), ChunkSectionLayer.CUTOUT);
    }
}
