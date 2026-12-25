package lilypuree.decorative_blocks.client;

import java.util.function.BiConsumer;
import java.util.function.ToIntFunction;
import lilypuree.decorative_blocks.blocks.SeatBlock;
import lilypuree.decorative_blocks.blocks.SupportBlock;
import lilypuree.decorative_blocks.core.DBBlocks;
import lilypuree.decorative_blocks.items.SeatItem;
import lilypuree.decorative_blocks.items.SupportItem;
import lilypuree.decorative_blocks.items.SwitchableBlockItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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

    /**
     * The item properties that the overrides of the models of seats and supports use.
     */
    public static void initItemProperties(ItemPropertyRegistrar registrar) {
        BuiltInRegistries.BLOCK.forEach(block -> {
            if (block instanceof SupportBlock) {
                registrar.register(block.asItem(), SupportItem.OVERRIDE_TAG, stack -> SwitchableBlockItem.getValueTag(stack, SupportItem.OVERRIDE_TAG.getPath()));
            } else if (block instanceof SeatBlock) {
                registrar.register(block.asItem(), SeatItem.OVERRIDE_TAG, stack -> SwitchableBlockItem.getValueTag(stack, SeatItem.OVERRIDE_TAG.getPath()));
            }
        });
    }

    public interface ItemPropertyRegistrar {
        void register(Item item, ResourceLocation name, ToIntFunction<ItemStack> value);
    }
}
