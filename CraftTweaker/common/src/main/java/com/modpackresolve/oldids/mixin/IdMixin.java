package com.modpackresolve.oldids.mixin;

import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Only marks the ID class, {@link com.modpackresolve.oldids.OldIdsPlugin} adds the hooks.
 */
@Mixin(ResourceLocation.class)
public class IdMixin {}
