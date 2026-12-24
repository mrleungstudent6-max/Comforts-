package com.blamejared.crafttweaker.api.fluid;

import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.op.IDataOps;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.openzen.zencode.java.ZenCodeType;

import java.util.function.BiFunction;
import java.util.function.UnaryOperator;

public class MCFluidStackMutable implements IFluidStack {
    
    private final FluidStack stack;
    
    public MCFluidStackMutable(FluidStack stack) {
        
        this.stack = stack;
    }
    
    @Override
    public boolean isEmpty() {
        
        return getInternal().isEmpty();
    }
    
    @Override
    public long getAmount() {
        
        return getInternal().getAmount();
    }
    
    @Override
    public IFluidStack setAmount(int amount) {
        
        getInternal().setAmount(amount);
        return this;
    }
    
    @Override
    public boolean isImmutable() {
        
        return false;
    }
    
    @Override
    public Fluid getFluid() {
        
        return getInternal().getFluid();
    }
    
    @Override
    public Codec<IFluidStack> codec() {
        
        return FluidStack.CODEC.xmap(IFluidStack::ofMutable, IFluidStack::getInternal);
    }
    
    @Override
    public DataComponentMap getComponents() {
        
        return ForgeFluidComponents.get(getInternal());
    }
    
    @Override
    public DataComponentPatch getComponentsPatch() {
        
        return ForgeFluidComponents.get(getInternal()).asPatch();
    }
    
    @Override
    public <T> IFluidStack with(DataComponentType<T> type, @ZenCodeType.Nullable T value) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.set(type, value));
        return this;
    }
    
    @Override
    public IFluidStack withJsonComponent(DataComponentType type, @ZenCodeType.Nullable IData value) {
        
        DataResult<Pair<DataComponentPatch, IData>> decoded = DataComponentPatch.CODEC.decode(IDataOps.INSTANCE.withRegistryAccess(), value);
        Pair<DataComponentPatch, IData> pair = decoded.getOrThrow();
        ForgeFluidComponents.edit(getInternal(), it -> it.applyPatch(pair.getFirst()));
        return this;
    }
    
    @Override
    public IFluidStack withJsonComponents(IData value) {
        
        DataResult<Pair<DataComponentPatch, IData>> decoded = DataComponentPatch.CODEC.decode(IDataOps.INSTANCE.withRegistryAccess(), value);
        Pair<DataComponentPatch, IData> pair = decoded.getOrThrow();
        ForgeFluidComponents.edit(getInternal(), it -> it.applyPatch(pair.getFirst()));
        return this;
    }
    
    @Override
    public <T> IFluidStack remove(DataComponentType<T> type) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.remove(type));
        return this;
    }
    
    @Override
    public <T, U> IFluidStack update(DataComponentType<T> type, T defaultValue, U data, BiFunction<T, U, T> operator) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.set(type, operator.apply(it.getOrDefault(type, defaultValue), data)));
        return this;
    }
    
    @Override
    public <T> IFluidStack update(DataComponentType<T> type, T defaultValue, UnaryOperator<T> operator) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.set(type, operator.apply(it.getOrDefault(type, defaultValue))));
        return this;
    }
    
    @Override
    public IFluidStack applyComponents(DataComponentMap map) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.setAll(map));
        return this;
    }
    
    @Override
    public IFluidStack applyComponents(DataComponentPatch patch) {
        
        ForgeFluidComponents.edit(getInternal(), it -> it.applyPatch(patch));
        return this;
    }
    
    @Override
    public FluidStack getInternal() {
        
        return stack;
    }
    
    @Override
    public FluidStack getImmutableInternal() {
        
        return stack.copy();
    }
    
    @Override
    @ZenCodeType.Operator(ZenCodeType.OperatorType.EQUALS)
    public boolean equals(Object o) {
        
        if(this == o) {
            return true;
        }
        if(o == null || getClass() != o.getClass()) {
            return false;
        }
        
        final FluidStack thatStack = ((MCFluidStackMutable) o).getInternal();
        final FluidStack thisStack = getInternal();
        return thisStack.isFluidStackIdentical(thatStack);
    }
    
    @Override
    public int hashCode() {
        
        return getInternal().getAmount() * 31 + getInternal().hashCode();
    }
    
}
