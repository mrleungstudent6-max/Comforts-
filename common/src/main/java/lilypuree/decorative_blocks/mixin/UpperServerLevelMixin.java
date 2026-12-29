/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package lilypuree.decorative_blocks.mixin;

import net.mcreator.upper.RedSandstoneWallElevator;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(ServerLevel.class)
public class UpperServerLevelMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void upper$tick(BooleanSupplier hasTimeLeft, CallbackInfo ci) {
        RedSandstoneWallElevator.onLevelTick((ServerLevel) (Object) this);
    }
}
