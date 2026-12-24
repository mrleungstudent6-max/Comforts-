package com.blamejared.crafttweaker.mixin.common.transform.brewing;

import com.blamejared.crafttweaker.impl.brewing.ScriptedBrewing;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionBrewing;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(PotionBrewing.class)
public abstract class MixinPotionBrewing {
    
    @Shadow
    public abstract ItemStack mix(ItemStack ingredient, ItemStack source);
    
    @Inject(method = "isIngredient", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$isIngredient(ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        
        if(ScriptedBrewing.isReagent(ingredient)) {
            cir.setReturnValue(true);
        }
    }
    
    @Inject(method = "hasMix", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$hasScriptedMix(ItemStack source, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        
        if(ScriptedBrewing.brew(source, ingredient).isPresent()) {
            cir.setReturnValue(true);
        }
    }
    
    @Inject(method = "hasMix", at = @At("RETURN"), cancellable = true)
    private void crafttweaker$hasRemovedMix(ItemStack source, ItemStack ingredient, CallbackInfoReturnable<Boolean> cir) {
        
        // Mixing returns the same stack when nothing can be brewed
        if(cir.getReturnValueZ() && !ScriptedBrewing.removals().isEmpty() && this.mix(ingredient, source) == source) {
            cir.setReturnValue(false);
        }
    }
    
    @Inject(method = "mix", at = @At("HEAD"), cancellable = true)
    private void crafttweaker$brewScriptedMix(ItemStack ingredient, ItemStack source, CallbackInfoReturnable<ItemStack> cir) {
        
        final Optional<ItemStack> output = ScriptedBrewing.brew(source, ingredient);
        output.ifPresent(cir::setReturnValue);
    }
    
    @Inject(method = "mix", at = @At("RETURN"), cancellable = true)
    private void crafttweaker$cancelRemovedMix(ItemStack ingredient, ItemStack source, CallbackInfoReturnable<ItemStack> cir) {
        
        final ItemStack output = cir.getReturnValue();
        if(output != source && ScriptedBrewing.isRemoved(source, ingredient, output)) {
            cir.setReturnValue(source);
        }
    }
    
}
