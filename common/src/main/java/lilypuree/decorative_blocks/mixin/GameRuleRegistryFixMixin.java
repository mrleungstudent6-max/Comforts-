package lilypuree.decorative_blocks.mixin;

import com.mojang.serialization.Dynamic;
import lilypuree.decorative_blocks.core.GameRuleNames;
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
    // The call is in a lambda, which has another name in the obfuscated game, so any method is searched for it. The new
    // call is in another class to not be found as well.
    @Redirect(method = "*", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Dynamic;remove(Ljava/lang/String;)Lcom/mojang/serialization/Dynamic;", ordinal = 0, remap = false))
    private static Dynamic<?> renameThatchRule(Dynamic<?> gameRules, String key) {
        return GameRuleNames.removeAndRename(gameRules, key);
    }
}
