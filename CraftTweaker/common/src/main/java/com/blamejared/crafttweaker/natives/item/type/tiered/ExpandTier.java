package com.blamejared.crafttweaker.natives.item.type.tiered;


import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/type/tiered/Tier")
@NativeTypeRegistration(value = ToolMaterial.class, zenCodeName = "crafttweaker.api.item.type.tiered.Tier")
public class ExpandTier {
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("uses")
    public static int getUses(ToolMaterial internal) {
        
        return internal.durability();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("speed")
    public static float getSpeed(ToolMaterial internal) {
        
        return internal.speed();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("attackDamageBonus")
    public static float getAttackDamageBonus(ToolMaterial internal) {
        
        return internal.attackDamageBonus();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("enchantmentValue")
    public static int getEnchantmentValue(ToolMaterial internal) {
        
        return internal.enchantmentValue();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("repairIngredient")
    public static IIngredient getRepairIngredient(ToolMaterial internal) {
        
        return IIngredient.fromIngredient(Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(internal.repairItems())));
    }
    
}
