package com.blamejared.crafttweaker.mixin.common.transform.brewing;

import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BrewingStandBlockEntity.class)
public abstract class MixinBrewingStandBlockEntity {
    
    @Inject(method = "canPlaceItem", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$allowScriptedInputs(int slot, ItemStack itemStack, CallbackInfoReturnable<Boolean> cir) {
        
        if(slot >= 0 && slot < 3 && ((Container) this).getItem(slot).isEmpty() && ScriptedBrewing.isInput(itemStack)) {
            cir.setReturnValue(true);
        }
    }
    
}
