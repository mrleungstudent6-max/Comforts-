package lilypuree.decorative_blocks.core;

import lilypuree.decorative_blocks.Constants;
import lilypuree.decorative_blocks.blocks.types.IWoodType;
import lilypuree.decorative_blocks.blocks.types.WoodDecorativeBlockTypes;
import net.minecraft.resources.Identifier;

public class DBNames {

    public static Identifier FLOWING_THATCH = create("flowing_thatch");
    public static Identifier STILL_THATCH = create("thatch");

    protected static Identifier create(String name) {
        return Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
    }

    public static String name(IWoodType wood, WoodDecorativeBlockTypes type) {
        return wood + "_" + type;
    }
}
