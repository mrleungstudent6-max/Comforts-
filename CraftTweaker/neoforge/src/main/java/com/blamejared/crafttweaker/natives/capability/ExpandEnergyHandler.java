package com.blamejared.crafttweaker.natives.capability;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import com.blamejared.crafttweaker.api.capability.IEnergyStorage;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.openzen.zencode.java.ZenCodeType;

/**
 * Stores energy. Changing the content is done through the energy storage view.
 */
@ZenRegister
@Document("neoforge/api/capability/EnergyHandler")
@NativeTypeRegistration(value = EnergyHandler.class, zenCodeName = "crafttweaker.neoforge.api.capability.EnergyHandler")
public class ExpandEnergyHandler {
    
    @ZenCodeType.Getter("amount")
    public static long getAmount(EnergyHandler internal) {
        
        return internal.getAmountAsLong();
    }
    
    @ZenCodeType.Getter("capacity")
    public static long getCapacity(EnergyHandler internal) {
        
        return internal.getCapacityAsLong();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Caster(implicit = true)
    public static IEnergyStorage asEnergyStorage(EnergyHandler internal) {
        
        return IEnergyStorage.of(internal);
    }
    
}
