package com.blamejared.crafttweaker.mixin.common.transform.fuel;

import com.blamejared.crafttweaker.platform.Services;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.sugar.Local;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class MixinAbstractFurnaceBlockEntity {
    
    @ModifyReturnValue(method = "getBurnDuration", at = @At("RETURN"))
    private int crafttweaker$useScriptedBurnTime(final int original, @Local(argsOnly = true) final ItemStack fuel) {
        
        final RecipeType<?> type = switch((Object) this) {
            case BlastFurnaceBlockEntity ignored -> RecipeType.BLASTING;
            case SmokerBlockEntity ignored -> RecipeType.SMOKING;
            default -> RecipeType.SMELTING;
        };
        return Services.EVENT.findBurnTime(fuel, type).orElse(original);
    }
    
}
