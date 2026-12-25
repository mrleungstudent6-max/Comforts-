package com.blamejared.crafttweaker.natives.item.armortrim;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/armortrim/ArmorTrim")
@NativeTypeRegistration(value = ArmorTrim.class, zenCodeName = "crafttweaker.api.item.armortrim.ArmorTrim")
public class ExpandArmorTrim {
    
    /**
     * Creates a new ArmorTrim.
     *
     * @param material      The material of the armor trim.
     * @param pattern       The pattern of the armor trim.
     * @param showInTooltip Whether the armor trim should show in the tooltip.
     *
     * @return The new ArmorTrim.
     */
    @ZenCodeType.StaticExpansionMethod
    public static ArmorTrim of(TrimMaterial material, TrimPattern pattern) {
        
        return new ArmorTrim(Services.REGISTRY.holderOrThrow(Registries.TRIM_MATERIAL, material), Services.REGISTRY.holderOrThrow(Registries.TRIM_PATTERN, pattern));
    }
    
    /**
     * Checks if the armor trim has a pattern and material.
     *
     * @param pattern  The pattern of the armor trim.
     * @param material The material of the armor trim.
     *
     * @return Whether the armor trim has a pattern and material.
     */
    @ZenCodeType.Method
    public static boolean hasPatternAndMaterial(ArmorTrim internal, TrimPattern pattern, TrimMaterial material) {
        
        return internal.pattern().value().equals(pattern) && internal.material().value().equals(material);
    }
    
    /**
     * Gets the material of the armor trim.
     *
     * @return The material of the armor trim.
     */
    @ZenCodeType.Getter("material")
    public static TrimMaterial material(ArmorTrim internal) {
        
        return internal.material().value();
    }
    
    /**
     * Gets the pattern of the armor trim.
     *
     * @return The pattern of the armor trim.
     */
    @ZenCodeType.Getter("pattern")
    public static TrimPattern pattern(ArmorTrim internal) {
        
        return internal.pattern().value();
    }
    
}
