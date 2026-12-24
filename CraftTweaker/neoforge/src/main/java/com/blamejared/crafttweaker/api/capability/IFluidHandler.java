package com.blamejared.crafttweaker.api.capability;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Views a handler as tanks with fluids, without transactions. NeoForge had the same view until 26.3.
 */
public record IFluidHandler(ResourceHandler<FluidResource> handler) {
    
    public static IFluidHandler of(final ResourceHandler<FluidResource> handler) {
        
        return new IFluidHandler(handler);
    }
    
    public int getTanks() {
        
        return this.handler.size();
    }
    
    public FluidStack getFluidInTank(final int tank) {
        
        final int amount = this.handler.getAmountAsInt(tank);
        return amount <= 0 ? FluidStack.EMPTY : this.handler.getResource(tank).toStack(amount);
    }
    
    public int getTankCapacity(final int tank) {
        
        return this.handler.getCapacityAsInt(tank, FluidResource.EMPTY);
    }
    
    public boolean isFluidValid(final int tank, final FluidStack stack) {
        
        return !stack.isEmpty() && this.handler.isValid(tank, FluidResource.of(stack));
    }
    
    public int fill(final FluidStack stack, final FluidAction action) {
        
        if(stack.isEmpty()) {
            return 0;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int filled = this.handler.insert(FluidResource.of(stack), stack.getAmount(), transaction);
            if(action.execute()) {
                transaction.commit();
            }
            return filled;
        }
    }
    
    public FluidStack drain(final FluidStack stack, final FluidAction action) {
        
        return stack.isEmpty() ? FluidStack.EMPTY : this.drain(FluidResource.of(stack), stack.getAmount(), action);
    }
    
    public FluidStack drain(final int amount, final FluidAction action) {
        
        for(int tank = 0; tank < this.handler.size(); tank++) {
            final FluidResource resource = this.handler.getResource(tank);
            if(!resource.isEmpty()) {
                final FluidStack drained = this.drain(resource, amount, action);
                if(!drained.isEmpty()) {
                    return drained;
                }
            }
        }
        return FluidStack.EMPTY;
    }
    
    private FluidStack drain(final FluidResource resource, final int amount, final FluidAction action) {
        
        if(amount <= 0) {
            return FluidStack.EMPTY;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int drained = this.handler.extract(resource, amount, transaction);
            if(action.execute()) {
                transaction.commit();
            }
            return drained == 0 ? FluidStack.EMPTY : resource.toStack(drained);
        }
    }
    
    public enum FluidAction {
        EXECUTE,
        SIMULATE;
        
        public boolean execute() {
            
            return this == EXECUTE;
        }
        
        public boolean simulate() {
            
            return this == SIMULATE;
        }
    }
    
}
