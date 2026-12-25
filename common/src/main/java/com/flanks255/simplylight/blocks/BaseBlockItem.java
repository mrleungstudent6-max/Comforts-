package com.flanks255.simplylight.blocks;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import com.flanks255.simplylight.SLBlockReg;
import com.google.common.base.Suppliers;
import net.minecraft.ChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

public class BaseBlockItem extends BlockItem {
    public BaseBlockItem(Block blockIn, Item.Properties builder)
    {
        super(blockIn, builder.equippableUnswappable(EquipmentSlot.HEAD));
        this.block = blockIn;
        this.alternateTooltipBlock = null;
    }

    public BaseBlockItem(Block block, Properties properties, SLBlockReg<?,?> alternateTooltipBlock) {
        super(block, properties.equippableUnswappable(EquipmentSlot.HEAD));
        this.block = block;
        this.alternateTooltipBlock = alternateTooltipBlock;
    }

    private final Supplier<Identifier> lazyRes = Suppliers.memoize(() -> BuiltInRegistries.ITEM.getKey(this));

    public Identifier getRegistryName() {
        return lazyRes.get();
    }

    private final Block block;
    private final SLBlockReg<?,?> alternateTooltipBlock;

    public String getTooltipBase() {
        if (alternateTooltipBlock != null)
            return alternateTooltipBlock.getBlock().getDescriptionId();
        return block.getDescriptionId();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flagIn) {
        super.appendHoverText(stack, context, display, tooltip, flagIn);
        String tooltipBase = getTooltipBase();

        boolean redstoneFlag = block instanceof LampBlock;
        if (Minecraft.getInstance().hasShiftDown() && Language.getInstance().has(tooltipBase + ".info")) {
            tooltip.accept(Component.translatable(tooltipBase + ".info").withStyle(ChatFormatting.GRAY));
            if (Language.getInstance().has(tooltipBase+".info2")) {
                if (redstoneFlag)
                    tooltip.accept(Component.translatable(tooltipBase + ".info2", Component.translatable("simplylight.redstone").withStyle(ChatFormatting.DARK_RED)).withStyle(ChatFormatting.GRAY));
                else
                    tooltip.accept(Component.translatable(tooltipBase + ".info2").withStyle(ChatFormatting.GRAY));
            }
        }
        else {
            tooltip.accept(Component.translatable("simplylight.shift", Component.translatable("simplylight.key.shift").withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)).withStyle(ChatFormatting.GRAY));
        }
    }

}
