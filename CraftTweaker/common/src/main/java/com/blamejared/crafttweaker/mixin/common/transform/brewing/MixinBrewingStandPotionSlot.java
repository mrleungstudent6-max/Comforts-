package com.blamejared.crafttweaker.mixin.common.transform.brewing;

import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.inventory.BrewingStandMenu$PotionSlot")
public abstract class MixinBrewingStandPotionSlot {
    
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$allowScriptedInputs(ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        
        if(ScriptedBrewing.isInput(itemStack)) {
            cir.setReturnValue(true);
        }
    }
    
}
