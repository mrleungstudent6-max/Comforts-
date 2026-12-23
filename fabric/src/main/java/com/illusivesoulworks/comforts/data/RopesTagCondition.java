package com.illusivesoulworks.comforts.data;

import com.illusivesoulworks.comforts.ComfortsConstants;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.api.resource.conditions.v1.ResourceConditionType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public record RopesTagCondition() implements ResourceCondition {

  public static final RopesTagCondition INSTANCE = new RopesTagCondition();

  public static MapCodec<RopesTagCondition> CODEC = MapCodec.unit(INSTANCE).stable();

  public static final ResourceConditionType<?> TYPE = ResourceConditionType.create(
      Identifier.fromNamespaceAndPath(ComfortsConstants.MOD_ID, "ropes_tag_has_items"),
      CODEC);

  @NonNull
  @Override
  public ResourceConditionType<?> getType() {
    return TYPE;
  }

  // Tags are not bound yet when conditions are evaluated, so their contents are recorded while the
  // tag reload is being prepared
  private static volatile boolean hasRopes = false;

  public static void setHasRopes(boolean value) {
    hasRopes = value;
  }

  @Override
  public boolean test(RegistryOps.@Nullable RegistryInfoLookup registryInfoLookup) {
    return hasRopes;
  }
}
