package com.blamejared.crafttweaker.natives.resource;

import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.StringData;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.resources.Identifier;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister(loaders = {CraftTweakerConstants.DEFAULT_LOADER_NAME, CraftTweakerConstants.TAGS_LOADER_NAME})
@Document("vanilla/api/resource/ResourceLocation")
@NativeTypeRegistration(value = Identifier.class, zenCodeName = ExpandResourceLocation.ZC_CLASS_NAME)
public class ExpandResourceLocation {
    
    public static final String ZC_CLASS_NAME = "crafttweaker.api.resource.ResourceLocation";
    
    /**
     * Creates a new Identifier from the given string.
     *
     * @param id The Identifier to parse.
     *
     * @return A new Identifier from the given id
     *
     * @docParam id "crafttweaker:some-path/to.1"
     */
    @ZenCodeType.StaticExpansionMethod
    public static Identifier parse(String id) {
        
        return Identifier.parse(id);
    }
    
    /**
     * Creates a new Identifier from the given namespace and path
     *
     * @param namespace The namespace of the resource, usually a modid
     * @param path      The path of the resource, May only contain lower-cased alphanumeric values, as well as / and _
     *
     * @return A new Identifier from the given values.
     *
     * @docParam namespace "crafttweaker"
     * @docParam path "some-path/to.1"
     */
    @ZenCodeType.StaticExpansionMethod
    public static Identifier fromNamespaceAndPath(String namespace, String path) {
        
        return Identifier.fromNamespaceAndPath(namespace, path);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Operator(ZenCodeType.OperatorType.COMPARE)
    public static int compareTo(Identifier internal, Identifier other) {
        
        return internal.compareTo(other);
    }
    
    @ZenCodeType.Method
    public static int hashCode(Identifier internal) {
        
        return internal.hashCode();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("path")
    public static String getPath(Identifier internal) {
        
        return internal.getPath();
    }
    
    
    @ZenCodeType.Method
    @ZenCodeType.Caster(implicit = true)
    public static String toString(Identifier internal) {
        
        return internal.toString();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Caster(implicit = true)
    public static IData asData(Identifier internal) {
        
        return new StringData(toString(internal));
    }
    
    
    @ZenCodeType.Method
    @ZenCodeType.Operator(ZenCodeType.OperatorType.EQUALS)
    public static boolean equals(Identifier internal, Object other) {
        
        return internal.equals(other);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("namespace")
    public static String getNamespace(Identifier internal) {
        
        return internal.getNamespace();
    }
    
    @ZenCodeType.Getter("commandString")
    public static String getCommandString(Identifier internal) {
        
        return "<resource:" + internal + ">";
    }
    
}
