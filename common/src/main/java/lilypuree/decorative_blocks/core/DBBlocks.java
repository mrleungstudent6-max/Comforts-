package lilypuree.decorative_blocks.core;

import java.util.function.Function;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import com.google.common.collect.ImmutableMap;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.blocks.*;
import lilypuree.decorative_blocks.blocks.types.IWoodType;
import lilypuree.decorative_blocks.blocks.types.VanillaWoodTypes;
import lilypuree.decorative_blocks.platform.Services;
import com.illusivesoulworks.comforts.common.registry.BlockRegistryObject;
import com.illusivesoulworks.comforts.common.registry.RegistryProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

import static lilypuree.decorative_blocks.blocks.types.WoodDecorativeBlockTypes.*;

public class DBBlocks {
    private static final RegistryProvider<Block> BLOCK_REGISTRY = RegistryProvider.get(Registries.BLOCK, Constants.MOD_ID);

    public static final BlockRegistryObject<Block> BONFIRE;
    public static final BlockRegistryObject<Block> CHANDELIER;
    public static final BlockRegistryObject<Block> BRAZIER;
    public static final BlockRegistryObject<Block> SOUL_CHANDELIER;
    public static final BlockRegistryObject<Block> SOUL_BRAZIER;
    public static final BlockRegistryObject<Block> SOUL_BONFIRE;
    public static final BlockRegistryObject<Block> BAR_PANEL;
    public static final BlockRegistryObject<Block> LATTICE;
    public static final BlockRegistryObject<Block> CHAIN;
    public static final BlockRegistryObject<Block> STONE_PILLAR;
    public static final BlockRegistryObject<Block> ROCKY_DIRT;
    public static final BlockRegistryObject<LiquidBlock> THATCH;

    public static final ImmutableMap<IWoodType, BlockRegistryObject<BeamBlock>> BEAMS;
    public static final ImmutableMap<IWoodType, BlockRegistryObject<PalisadeBlock>> PALISADES;
    public static final ImmutableMap<IWoodType, BlockRegistryObject<SupportBlock>> SUPPORTS;
    public static final ImmutableMap<IWoodType, BlockRegistryObject<SeatBlock>> SEATS;

    static {
        BlockBehaviour.Properties chainProperties = Block.Properties.of().mapColor(MapColor.METAL).strength(4.3F).sound(BlockSoundSets.METAL).noOcclusion();
        BlockBehaviour.Properties thatchProperties = Block.Properties.of().liquid().replaceable().noCollision().randomTicks().noLootTable()
                .mapColor(MapColor.COLOR_YELLOW).pushReaction(PushReaction.POPPED).strength(100.0F);

        BlockBehaviour.Properties bonfire = BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOL).strength(0).mapColor(MapColor.FIRE).pushReaction(PushReaction.POPPED).replaceable().noCollision().lightLevel(state -> 15).noLootTable();
        BlockBehaviour.Properties soul_bonfire = BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOL).strength(0).mapColor(MapColor.COLOR_CYAN).pushReaction(PushReaction.POPPED).replaceable().noCollision().lightLevel(state -> 14).noLootTable();
        BlockBehaviour.Properties chandelier = BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOD).strength(0.3f).pushReaction(PushReaction.POPPED).replaceable().noCollision().noOcclusion().lightLevel(state -> 15);
        BlockBehaviour.Properties soul_chandelier = BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOD).strength(0.3f).pushReaction(PushReaction.POPPED).replaceable().noCollision().noOcclusion().lightLevel(state -> 11);
        BlockBehaviour.Properties brazier = BlockBehaviour.Properties.of().sound(BlockSoundSets.METAL).strength(3.0f).mapColor(MapColor.METAL).noOcclusion().lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 15 : 0);
        BlockBehaviour.Properties soul_brazier = BlockBehaviour.Properties.of().sound(BlockSoundSets.METAL).strength(3.0f).mapColor(MapColor.METAL).noOcclusion().lightLevel(state -> state.getValue(BlockStateProperties.LIT) ? 10 : 0);
        BlockBehaviour.Properties bar_banel = BlockBehaviour.Properties.of().sound(BlockSoundSets.METAL).strength(5.0f).mapColor(MapColor.METAL).noOcclusion();
        BlockBehaviour.Properties lattice = BlockBehaviour.Properties.of().sound(BlockSoundSets.WOOD).strength(1.2f).mapColor(MapColor.WOOD).noOcclusion();
        BlockBehaviour.Properties pillar = BlockBehaviour.Properties.of().sound(BlockSoundSets.STONE).strength(1.5F, 6.5F).mapColor(MapColor.STONE);

        BONFIRE = registerBlock("bonfire", bonfire, p -> new BonfireBlock(p));
        CHANDELIER = registerBlock("chandelier", chandelier, p -> new ChandelierBlock(p, false));
        BRAZIER = registerBlock("brazier", brazier, p -> new BrazierBlock(p, false));
        SOUL_BONFIRE = registerBlock("soul_bonfire", soul_bonfire, p -> new BonfireBlock(p));
        SOUL_CHANDELIER = registerBlock("soul_chandelier", soul_chandelier, p -> new ChandelierBlock(p, true));
        SOUL_BRAZIER = registerBlock("soul_brazier", soul_brazier, p -> new BrazierBlock(p, true));
        BAR_PANEL = registerBlock("bar_panel", bar_banel, p -> new BarPanelBlock(p));
        LATTICE = registerBlock("lattice", lattice, p -> new LatticeBlock(p));
        CHAIN = registerBlock("chain", chainProperties, p -> new ChainBlock(p));
        STONE_PILLAR = registerBlock("stone_pillar", pillar, p -> new PillarBlock(p));
        ROCKY_DIRT = registerBlock("rocky_dirt", BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(1.0F, 6.0F).sound(BlockSoundSets.GRAVEL), RockyDirtBlock::new);
        THATCH = registerBlock("thatch", thatchProperties, p -> Services.PLATFORM.createThatchFluidBlock(Registration.THATCH, p));

        ImmutableMap.Builder<IWoodType, BlockRegistryObject<BeamBlock>> beams = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, BlockRegistryObject<PalisadeBlock>> palisades = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, BlockRegistryObject<SupportBlock>> supports = new ImmutableMap.Builder<>();
        ImmutableMap.Builder<IWoodType, BlockRegistryObject<SeatBlock>> seats = new ImmutableMap.Builder<>();
        for (IWoodType woodType : VanillaWoodTypes.values()) {
            if (woodType != VanillaWoodTypes.BAMBOO)
                beams.put(woodType, registerBlock(DBNames.name(woodType, BEAM), woodType.getProperties().strength(1.2F), p -> new BeamBlock(p, woodType)));
            palisades.put(woodType, registerBlock(DBNames.name(woodType, PALISADE), woodType.getProperties().strength(2.0F, 4.0F), p -> new PalisadeBlock(p, woodType)));
            supports.put(woodType, registerBlock(DBNames.name(woodType, SUPPORT), woodType.getProperties().strength(1.2F), p -> new SupportBlock(p, woodType)));
            seats.put(woodType, registerBlock(DBNames.name(woodType, SEAT), woodType.getProperties().strength(1.2F), p -> new SeatBlock(p, woodType)));
        }
        BEAMS = beams.build();
        PALISADES = palisades.build();
        SUPPORTS = supports.build();
        SEATS = seats.build();

    }

    public static void init() {
    }

    private static <T extends Block> BlockRegistryObject<T> registerBlock(String name, BlockBehaviour.Properties properties, Function<BlockBehaviour.Properties, T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        return BlockRegistryObject.wrap(BLOCK_REGISTRY.register(name, () -> factory.apply(properties.setId(ResourceKey.create(Registries.BLOCK, id)))));
    }

}
