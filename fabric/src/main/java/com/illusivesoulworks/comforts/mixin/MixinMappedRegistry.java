package com.illusivesoulworks.comforts.mixin;

import com.illusivesoulworks.comforts.data.RopesTagCondition;
import java.util.List;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MappedRegistry.class)
public class MixinMappedRegistry<T> {

  @Inject(at = @At("RETURN"), method = "prepareTagReload")
  private void comforts$recordRopes(TagLoader.LoadResult<T> tags,
                                    CallbackInfoReturnable<Registry.PendingTags<T>> cir) {

    if (((Registry<?>) this).key().equals(Registries.ITEM)) {
      List<?> ropes = tags.tags().get(ConventionalItemTags.ROPES);
      RopesTagCondition.setHasRopes(ropes != null && !ropes.isEmpty());
    }
  }
}
