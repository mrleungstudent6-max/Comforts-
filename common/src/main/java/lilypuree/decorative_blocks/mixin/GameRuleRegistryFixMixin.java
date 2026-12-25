package lilypuree.decorative_blocks.mixin;

import com.mojang.serialization.Dynamic;
import net.minecraft.util.datafix.fixes.GameRuleRegistryFix;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Game rules are registry entries now and their names cannot have capital letters. Without the new name, the game would
 * fail to read all the game rules of an older world and reset them.
 */
@Mixin(GameRuleRegistryFix.class)
public class GameRuleRegistryFixMixin {
    @Redirect(method = "/^lambda\\$makeRule\\$/", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Dynamic;remove(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;", ordinal = 0))
    private static Dynamic<?> renameThatchRule(Dynamic<?> gameRules, String key) {
        return gameRules.remove(key).renameAndFixField("decorative_blocks:disableThatch", "decorative_blocks:disable_thatch",
                value -> value.createBoolean(Boolean.parseBoolean(value.asString(""))));
    }
}
