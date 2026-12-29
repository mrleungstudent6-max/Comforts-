/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package net.mcreator.upper;

import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import com.illusivesoulworks.comforts.common.registry.RegistryProvider;
import lilypuree.decorative_blocks.blocks.types.VanillaWoodTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

public class LiftPillars {

    public static final String MOD_ID = "upper";
    private static final RegistryProvider<Block> BLOCKS = RegistryProvider.get(Registries.BLOCK, MOD_ID);
    private static final RegistryProvider<Item> ITEMS = RegistryProvider.get(Registries.ITEM, MOD_ID);

    public static final List<RegistryObject<Item>> ALL = new ArrayList<>();

    static {
        for (VanillaWoodTypes wood : VanillaWoodTypes.values()) {
            String name = wood + "_lift_pillar";
            RegistryObject<Block> block = BLOCKS.register(name, () -> new LiftPillarBlock(wood.getProperties().strength(1.2F).noOcclusion().setId(key(Registries.BLOCK, name))));
            ALL.add(ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties().setId(key(Registries.ITEM, name)).useBlockDescriptionPrefix())));
        }
    }

    public static void init() {
    }

    private static <T> ResourceKey<T> key(ResourceKey<? extends net.minecraft.core.Registry<T>> registry, String name) {
        return ResourceKey.create(registry, ResourceLocation.fromNamespaceAndPath(MOD_ID, name));
    }
}
