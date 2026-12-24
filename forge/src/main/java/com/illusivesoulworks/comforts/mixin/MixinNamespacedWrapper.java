package com.illusivesoulworks.comforts.mixin;

import com.illusivesoulworks.comforts.data.RopesTagCondition;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraftforge.registries.NamespacedWrapper", remap = false)
public class MixinNamespacedWrapper<T> {

  @Unique
  private static final TagKey<?> comforts$ROPES =
      TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath("c", "ropes"));

  @Inject(at = @At("RETURN"), method = "prepareTagReload")
  private void comforts$recordRopes(TagLoader.LoadResult<T> tags,
                                    CallbackInfoReturnable<Registry.PendingTags<T>> cir) {

    if (((Registry<?>) this).key().equals(Registries.ITEM)) {
      List<?> ropes = tags.tags().get(comforts$ROPES);
      RopesTagCondition.setHasRopes(ropes != null && !ropes.isEmpty());
    }
  }
}
