package com.blamejared.crafttweaker.api.fluid;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.PatchedDataComponentMap;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import java.util.function.Consumer;

/**
 * Fluid stacks of Forge do not have data components, just a tag. The tag is what the {@code minecraft:custom_data} component is for,
 * so that is the only component that fluids can have on Forge.
 */
public final class ForgeFluidComponents {
    
    private ForgeFluidComponents() {}
    
    public static FluidStack create(final Fluid fluid, final int amount, final DataComponentPatch patch) {
        
        final FluidStack stack = new FluidStack(fluid, amount);
        if(!stack.isEmpty()) {
            edit(stack, it -> it.applyPatch(patch));
        }
        return stack;
    }
    
    public static PatchedDataComponentMap get(final FluidStack stack) {
        
        final PatchedDataComponentMap components = new PatchedDataComponentMap(DataComponentMap.EMPTY);
        if(stack.hasTag()) {
            components.set(DataComponents.CUSTOM_DATA, CustomData.of(stack.getTag()));
        }
        return components;
    }
    
    public static void edit(final FluidStack stack, final Consumer<PatchedDataComponentMap> editor) {
        
        final PatchedDataComponentMap components = get(stack);
        editor.accept(components);
        components.keySet().stream().filter(it -> it != DataComponents.CUSTOM_DATA).findFirst().ifPresent(it -> {
            throw new IllegalArgumentException("Fluids can only have the component 'minecraft:custom_data' on Forge, but got '" + it + "'!");
        });
        final CustomData data = components.get(DataComponents.CUSTOM_DATA);
        stack.setTag(data == null || data.isEmpty() ? null : data.copyTag());
    }
    
}
