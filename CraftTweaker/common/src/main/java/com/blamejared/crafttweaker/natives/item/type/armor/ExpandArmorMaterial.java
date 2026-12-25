package com.blamejared.crafttweaker.natives.item.type.armor;

import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.equipment.ArmorType;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.equipment.ArmorMaterial;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/type/armor/ArmorMaterial")
@NativeTypeRegistration(value = ArmorMaterial.class, zenCodeName = "crafttweaker.api.item.type.armor.ArmorMaterial")
public class ExpandArmorMaterial {
    
    @ZenCodeType.Method
    public static int getDefense(ArmorMaterial internal, ArmorType type) {
        
        return internal.defense().getOrDefault(type, 0);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("enchantmentValue")
    public static int enchantmentValue(ArmorMaterial internal) {
        
        return internal.enchantmentValue();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("equipSound")
    public static SoundEvent equipSound(ArmorMaterial internal) {
        
        return internal.equipSound().value();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("repairIngredient")
    public static IIngredient repairIngredient(ArmorMaterial internal) {
        
        return IIngredient.fromIngredient(Ingredient.of(BuiltInRegistries.ITEM.getOrThrow(internal.repairIngredient())));
    }
    
    @ZenCodeType.Getter("registryName")
    public static ResourceLocation getName(ArmorMaterial internal) {
        
        return internal.assetId().location();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("toughness")
    public static float toughness(ArmorMaterial internal) {
        
        return internal.toughness();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("knockbackResistance")
    public static float knockbackResistance(ArmorMaterial internal) {
        
        return internal.knockbackResistance();
    }
    
}
