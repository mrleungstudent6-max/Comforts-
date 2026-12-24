package com.blamejared.crafttweaker.api.capability;

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Views a handler without transactions. NeoForge had the same view until 26.3.
 */
public record IEnergyStorage(EnergyHandler handler) {
    
    public static IEnergyStorage of(final EnergyHandler handler) {
        
        return new IEnergyStorage(handler);
    }
    
    public int receiveEnergy(final int amount, final boolean simulate) {
        
        if(amount <= 0) {
            return 0;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int received = this.handler.insert(amount, transaction);
            if(!simulate) {
                transaction.commit();
            }
            return received;
        }
    }
    
    public int extractEnergy(final int amount, final boolean simulate) {
        
        if(amount <= 0) {
            return 0;
        }
        try(final Transaction transaction = Transaction.open(Transaction.getCurrentOpenedTransaction())) {
            final int extracted = this.handler.extract(amount, transaction);
            if(!simulate) {
                transaction.commit();
            }
            return extracted;
        }
    }
    
    public int getEnergyStored() {
        
        return this.handler.getAmountAsInt();
    }
    
    public int getMaxEnergyStored() {
        
        return this.handler.getCapacityAsInt();
    }
    
    public boolean canExtract() {
        
        return this.getEnergyStored() == 0 || this.extractEnergy(1, true) > 0;
    }
    
    public boolean canReceive() {
        
        return this.getEnergyStored() >= this.getMaxEnergyStored() || this.receiveEnergy(1, true) > 0;
    }
    
}
