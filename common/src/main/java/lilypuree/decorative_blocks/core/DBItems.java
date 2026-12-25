package lilypuree.decorative_blocks.core;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.google.common.collect.ImmutableMap;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.blocks.types.IWoodType;
import lilypuree.decorative_blocks.blocks.types.VanillaWoodTypes;
import lilypuree.decorative_blocks.items.BlockstateCopyItem;
import lilypuree.decorative_blocks.items.SeatItem;
import lilypuree.decorative_blocks.items.SupportItem;
import com.illusivesoulworks.comforts.common.registry.BlockRegistryObject;
import com.illusivesoulworks.comforts.common.registry.RegistryProvider;
import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import static lilypuree.decorative_blocks.blocks.types.WoodDecorativeBlockTypes.SEAT;
import static lilypuree.decorative_blocks.blocks.types.WoodDecorativeBlockTypes.SUPPORT;

public class DBItems {
    private static final RegistryProvider<Item> ITEM_REGISTRY = RegistryProvider.get(Registries.ITEM, Constants.MOD_ID);
    public static final RegistryObject<Item> CHANDELIER;
    public static final RegistryObject<Item> SOUL_CHANDELIER;
    public static final RegistryObject<Item> BRAZIER;
    public static final RegistryObject<Item> SOUL_BRAZIER;
    public static final RegistryObject<Item> BAR_PANEL;
    public static final RegistryObject<Item> LATTICE;
    public static final RegistryObject<Item> CHAIN;
    public static final RegistryObject<Item> STONE_PILLAR;
    public static final RegistryObject<Item> ROCKY_DIRT;
    public static final RegistryObject<Item> BLOCKSTATE_COPY_ITEM;

    public static final ImmutableMap<IWoodType, RegistryObject<Item>> BEAM_ITEMBLOCKS;
    public static final ImmutableMap<IWoodType, RegistryObject<Item>> SEAT_ITEMBLOCKS;
    public static final ImmutableMap<IWoodType, RegistryObject<Item>> SUPPORT_ITEMBLOCKS;
    public static final ImmutableMap<IWoodType, RegistryObject<Item>> PALISADE_ITEMBLOCKS;

    static {
        CHANDELIER = registerBlockItem(DBBlocks.CHANDELIER);
        SOUL_CHANDELIER = registerBlockItem(DBBlocks.SOUL_CHANDELIER);
        BRAZIER = registerBlockItem(DBBlocks.BRAZIER);
        SOUL_BRAZIER = registerBlockItem(DBBlocks.SOUL_BRAZIER);
        BAR_PANEL = registerBlockItem(DBBlocks.BAR_PANEL);
        LATTICE = registerBlockItem(DBBlocks.LATTICE);
        CHAIN = registerBlockItem(DBBlocks.CHAIN);
        STONE_PILLAR = registerBlockItem(DBBlocks.STONE_PILLAR);
        ROCKY_DIRT = registerBlockItem(DBBlocks.ROCKY_DIRT);
        BLOCKSTATE_COPY_ITEM = registerItem("blockstate_copy_item", p -> new BlockstateCopyItem(p.stacksTo(1)));

        ImmutableMap.Builder<IWoodType, RegistryObject<Item>> beams = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, RegistryObject<Item>> palisades = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, RegistryObject<Item>> supports = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, RegistryObject<Item>> seats = new ImmutableMap.Builder<>();
        for (IWoodType woodType : VanillaWoodTypes.values()) {
            if (woodType != VanillaWoodTypes.BAMBOO)
                beams.put(woodType, registerBlockItem(DBBlocks.BEAMS.get(woodType)));
            seats.put(woodType, registerItem(DBNames.name(woodType, SEAT), p -> new SeatItem(DBBlocks.SEATS.get(woodType).get(), p.useBlockDescriptionPrefix())));
            supports.put(woodType, registerItem(DBNames.name(woodType, SUPPORT), p -> new SupportItem(DBBlocks.SUPPORTS.get(woodType).get(), p.useBlockDescriptionPrefix())));
            palisades.put(woodType, registerBlockItem(DBBlocks.PALISADES.get(woodType)));
        }
        BEAM_ITEMBLOCKS = beams.build();
        PALISADE_ITEMBLOCKS = palisades.build();
        SUPPORT_ITEMBLOCKS = supports.build();
        SEAT_ITEMBLOCKS = seats.build();
    }

    public static void init() {
    }

    /**
     * The furnace burn times: chandeliers burn like coal, wooden blocks like planks and lattices like sticks.
     */
    private static Item.Properties fuel(String name, Item.Properties properties) {
        if (name.endsWith("chandelier")) return properties.cookingFuel(ContextIntProviders.COOKING_TIME_COAL);
        if (name.equals("lattice")) return properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL);
        for (IWoodType woodType : VanillaWoodTypes.values()) {
            if (woodType.isFlammable() && name.startsWith(woodType + "_")) return properties.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_BLOCKS);
        }
        return properties;
    }

    private static RegistryObject<Item> registerItem(String name, Function<Item.Properties, Item> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        return ITEM_REGISTRY.register(name, () -> factory.apply(fuel(name, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)))));
    }

    private static RegistryObject<Item> registerBlockItem(BlockRegistryObject<?> block) {
        return registerItem(block.getId().getPath(), p -> new BlockItem(block.get(), p.useBlockDescriptionPrefix()));
    }

}
