package lilypuree.decorative_blocks;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.commands.arguments.BooleanArgument;
import com.mojang.serialization.Codec;
import net.minecraft.world.flag.FeatureFlagSet;
import com.illusivesoulworks.comforts.common.registry.RegistryObject;
import com.illusivesoulworks.comforts.common.registry.RegistryProvider;
import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.fluid.ThatchFluid;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.Map;

public class CommonAPI {

    private static final RegistryProvider<GameRule<?>> GAME_RULES = RegistryProvider.get(Registries.GAME_RULE, Constants.MOD_ID);
    public static final RegistryObject<GameRule<Boolean>> RULE_DISABLE_THATCH = GAME_RULES.register("disable_thatch", () -> new GameRule<>(GameRuleCategory.MISC, GameRuleType.BOOL,
            BooleanArgument.INSTANCE, GameRuleTypeVisitor::visitBoolean, Codec.BOOL, value -> value ? 1 : 0, false, FeatureFlagSet.of()));

    public static Map<Block, Block> bonfireMap = new HashMap<>();

    public static Map<Block, ThatchFluid.FluidReferenceHolder> shearMap = new HashMap<>();

    public static void init() {
    }

    public static void addThatchlikeFluid(ThatchFluid.FluidReferenceHolder referenceHolder) {
        shearMap.put(referenceHolder.getSourceBlock(), referenceHolder);
    }
}
