package com.blamejared.crafttweaker.api.capability;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Views a handler as slots with stacks, without transactions. NeoForge had the same view until 26.3.
 */
public record IItemHandler(ResourceHandler<ItemResource> handler) {
    
    public static IItemHandler of(final ResourceHandler<ItemResource> handler) {
        
        return new IItemHandler(handler);
    }
    
    public int getSlots() {
        
        return this.handler.size();
    }
    
    public ItemStack getStackInSlot(final int slot) {
        
        final int amount = this.handler.getAmountAsInt(slot);
        return amount <= 0 ? ItemStack.EMPTY : this.handler.getResource(slot).toStack(amount);
    }
    
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        
        if(stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int inserted = this.handler.insert(slot, ItemResource.of(stack), stack.getCount(), transaction);
            if(!simulate) {
                transaction.commit();
            }
            return stack.copyWithCount(stack.getCount() - inserted);
        }
    }
    
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        
        final ItemResource resource = this.handler.getResource(slot);
        if(resource.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int extracted = this.handler.extract(slot, resource, Math.min(amount, resource.getMaxStackSize()), transaction);
            if(!simulate) {
                transaction.commit();
            }
            return extracted == 0 ? ItemStack.EMPTY : resource.toStack(extracted);
        }
    }
    
    public int getSlotLimit(final int slot) {
        
        return this.handler.getCapacityAsInt(slot, ItemResource.EMPTY);
    }
    
    public boolean isItemValid(final int slot, final ItemStack stack) {
        
        return !stack.isEmpty() && this.handler.isValid(slot, ItemResource.of(stack));
    }
    
}
