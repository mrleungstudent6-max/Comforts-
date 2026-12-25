package com.flanks255.simplylight.blocks;

import com.flanks255.simplylight.SLBlockReg;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.Block;

public class LampPostItem extends BaseBlockItem {
    public LampPostItem(Block pBlock, Properties properties, SLBlockReg<?,?> alternateTooltipBlock) {
        super(pBlock, properties.attributes(createAttributes()), alternateTooltipBlock);
    }

    public LampPostItem(Block blockIn, Properties builder) {
        super(blockIn, builder);
    }

    private static ItemAttributeModifiers createAttributes() {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        builder.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID,4.0f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        builder.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -2.0f, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return builder.build();
    }
}
