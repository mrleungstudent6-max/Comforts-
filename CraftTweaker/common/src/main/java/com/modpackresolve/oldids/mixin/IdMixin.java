package com.modpackresolve.oldids.mixin;

import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Only marks the ID class, {@link com.modpackresolve.oldids.OldIdsPlugin} adds the hooks.
 */
@Mixin(Identifier.class)
public class IdMixin {}
