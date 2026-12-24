package com.blamejared.crafttweaker.natives.item.component;

import net.minecraft.world.item.component.FireworkExplosion;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.BracketEnum;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.item.DyeColor;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/component/DyeColor")
@BracketEnum("minecraft:dye_color")
@NativeTypeRegistration(value = DyeColor.class, zenCodeName = "crafttweaker.api.item.component.DyeColor")
public class ExpandDyeColor {
    
    /**
     * Gets the text color of the DyeColor.
     *
     * @return The text color of the DyeColor.
     */
    @ZenCodeType.Getter("textColor")
    public static int getTextColor(DyeColor internal) {
        
        // The game only has these on the client
        return switch(internal) {
            case WHITE -> 0xFFFFFF;
            case ORANGE -> 0xFF681F;
            case MAGENTA -> 0xFF00FF;
            case LIGHT_BLUE -> 0x9AC0CD;
            case YELLOW -> 0xFFFF00;
            case LIME -> 0xBFFF00;
            case PINK -> 0xFF69B4;
            case GRAY -> 0x808080;
            case LIGHT_GRAY -> 0xD3D3D3;
            case CYAN -> 0x00FFFF;
            case PURPLE -> 0xA020F0;
            case BLUE -> 0x0000FF;
            case BROWN -> 0x8B4513;
            case GREEN -> 0x00FF00;
            case RED -> 0xFF0000;
            case BLACK -> 0x000000;
        };
    }
    
    /**
     * Gets the firework color of the DyeColor.
     *
     * @return The firework color of the DyeColor.
     */
    @ZenCodeType.Getter("fireworkColor")
    public static int getFireworkColor(DyeColor internal) {
        
        return FireworkExplosion.defaultFireworkTint(internal);
    }
    
}
