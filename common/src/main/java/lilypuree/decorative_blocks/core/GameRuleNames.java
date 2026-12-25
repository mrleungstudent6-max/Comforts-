package lilypuree.decorative_blocks.core;

import com.mojang.serialization.Dynamic;

public class GameRuleNames {

    public static Dynamic<?> removeAndRename(Dynamic<?> gameRules, String removedKey) {
        return gameRules.remove(removedKey).renameAndFixField("decorative_blocks:disableThatch", "decorative_blocks:disable_thatch",
                value -> value.createBoolean(Boolean.parseBoolean(value.asString(""))));
    }
}
