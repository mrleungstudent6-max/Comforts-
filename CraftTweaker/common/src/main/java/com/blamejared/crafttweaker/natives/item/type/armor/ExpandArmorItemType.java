package com.blamejared.crafttweaker.natives.item.type.armor;

import net.minecraft.world.item.equipment.ArmorType;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.BracketEnum;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.entity.EquipmentSlot;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/type/armor/ArmorItemType")
@NativeTypeRegistration(value = ArmorType.class, zenCodeName = "crafttweaker.api.item.type.armor.ArmorItem.Type")
@BracketEnum("minecraft:armor/type")
public class ExpandArmorItemType {
    
    @ZenCodeType.Getter("name")
    public static String getName(ArmorType internal) {
        
        return internal.getName();
    }
    
    @ZenCodeType.Getter("slot")
    public static EquipmentSlot getSlot(ArmorType internal) {
        
        return internal.getSlot();
    }
    
    
}
