package lilypuree.decorative_blocks.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import lilypuree.decorative_blocks.items.SwitchableBlockItem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Whether a seat or support is switched to its other form, for the item models. The game itself can only look into the
 * custom data of an item since 1.21.5.
 */
public record SwitchedItemProperty(String tag) implements ConditionalItemModelProperty {

    public static final MapCodec<SwitchedItemProperty> MAP_CODEC = Codec.STRING.fieldOf("tag").xmap(SwitchedItemProperty::new, SwitchedItemProperty::tag);

    @Override
    public boolean get(ItemStack stack, ClientLevel level, LivingEntity entity, int seed, ItemDisplayContext context) {
        return SwitchableBlockItem.getValueTag(stack, tag) > 0;
    }

    @Override
    public MapCodec<SwitchedItemProperty> type() {
        return MAP_CODEC;
    }
}
