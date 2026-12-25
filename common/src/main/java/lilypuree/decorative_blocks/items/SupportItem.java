package lilypuree.decorative_blocks.items;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import lilypuree.decorative_blocks.Constants;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class SupportItem extends SwitchableBlockItem<BooleanProperty, Boolean> {
    public static final ResourceLocation OVERRIDE_TAG = ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "up");

    public SupportItem(Block blockIn, Properties builder) {
        super(blockIn, builder, BlockStateProperties.UP, OVERRIDE_TAG.getPath());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        if (Minecraft.getInstance().hasShiftDown()) {
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.condition1"));
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.behavior1"));
            tooltip.accept(Component.literal(""));
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.condition2"));
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.behavior2"));
            tooltip.accept(Component.literal(""));
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.condition3"));
            tooltip.accept(Component.translatable("wiki.decorative_blocks.support.behavior3"));
        }
        super.appendHoverText(stack, context, display, tooltip, flagIn);
    }
}
