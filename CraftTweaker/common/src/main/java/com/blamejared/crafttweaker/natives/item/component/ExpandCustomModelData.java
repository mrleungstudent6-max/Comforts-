package com.blamejared.crafttweaker.natives.item.component;

import java.util.List;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.item.component.CustomModelData;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/component/CustomModelData")
@NativeTypeRegistration(value = CustomModelData.class, zenCodeName = "crafttweaker.api.item.component.CustomModelData")
public class ExpandCustomModelData {
    
    /**
     * Creates a new CustomModelData with the given value.
     *
     * @param value The value to create the CustomModelData with.
     *
     * @return The new CustomModelData.
     */
    @ZenCodeType.StaticExpansionMethod
    public static CustomModelData of(int value) {

        return new CustomModelData(List.of((float) value), List.of(), List.of(), List.of());
    }
    
    /**
     * Gets the value of the CustomModelData.
     *
     * @return The value of the CustomModelData.
     */
    @ZenCodeType.Getter("value")
    public static int value(CustomModelData internal) {

        final Float value = internal.getFloat(0);
        return value == null ? 0 : value.intValue();
    }
    
    /**
     * Creates custom model data out of the lists that item model definitions can select on.
     *
     * @docParam floats [1.0 as float]
     * @docParam flags [true]
     * @docParam strings ["example"]
     * @docParam colors [0xFF0000]
     */
    @ZenCodeType.StaticExpansionMethod
    public static CustomModelData of(List<Float> floats, List<Boolean> flags, List<String> strings, List<Integer> colors) {
        
        return new CustomModelData(floats, flags, strings, colors);
    }
    
    @ZenCodeType.Getter("floats")
    public static List<Float> floats(CustomModelData internal) {
        
        return internal.floats();
    }
    
    @ZenCodeType.Getter("flags")
    public static List<Boolean> flags(CustomModelData internal) {
        
        return internal.flags();
    }
    
    @ZenCodeType.Getter("strings")
    public static List<String> strings(CustomModelData internal) {
        
        return internal.strings();
    }
    
    @ZenCodeType.Getter("colors")
    public static List<Integer> colors(CustomModelData internal) {
        
        return internal.colors();
    }
    
}
