package com.blamejared.crafttweaker.mixin.common.transform.composter;

import com.blamejared.crafttweaker.impl.composter.ScriptedComposting;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.OptionalDouble;

@Mixin(ComposterBlock.class)
public abstract class MixinComposterBlock {
    
    @WrapOperation(method = "addLayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/providers/number/ints/ResolvableInt;get(Lnet/minecraft/world/level/storage/loot/LootContext;I)I"))
    private static int crafttweaker$useScriptedChance(final ResolvableInt layers, final LootContext context, final int defaultValue, final Operation<Integer> original, @Local(argsOnly = true) final Compostable compostable, @Local(argsOnly = true) final BlockState state) {
        
        final OptionalDouble chance = ScriptedComposting.scriptedChance(compostable);
        if(chance.isEmpty()) {
            return original.call(layers, context, defaultValue);
        }
        // The first layer is always added, like for other items
        return state.getValue(ComposterBlock.LEVEL) == 0 || context.getRandom().nextDouble() < chance.getAsDouble() ? 1 : 0;
    }
    
}
