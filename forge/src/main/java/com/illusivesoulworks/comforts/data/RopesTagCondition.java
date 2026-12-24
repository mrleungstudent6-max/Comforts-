package com.illusivesoulworks.comforts.data;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nonnull;
import net.minecraftforge.common.crafting.conditions.ICondition;

public record RopesTagCondition() implements ICondition {

  public static final RopesTagCondition INSTANCE = new RopesTagCondition();

  public static MapCodec<RopesTagCondition> CODEC = MapCodec.unit(INSTANCE).stable();

  // Forge does not give any tags to the conditions of recipes and advancements on this version, so
  // the contents are recorded while the tag reload is being prepared
  private static volatile boolean hasRopes = false;

  public static void setHasRopes(boolean value) {
    hasRopes = value;
  }

  @Override
  public boolean test(IContext context, DynamicOps<?> ops) {
    return hasRopes;
  }

  @Nonnull
  @Override
  public MapCodec<? extends ICondition> codec() {
    return CODEC;
  }
}
