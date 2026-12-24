package com.blamejared.crafttweaker.natives.text;

import java.util.Locale;
import net.minecraft.network.chat.TextColor;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.BracketEnum;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/text/ChatFormatting")
@NativeTypeRegistration(value = ChatFormatting.class, zenCodeName = "crafttweaker.api.text.ChatFormatting")
@BracketEnum("minecraft:formatting")
public class ExpandChatFormatting {
    
    @ZenCodeType.Method
    public static char getChar(ChatFormatting internal) {
        
        return internal.toString().charAt(1);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("id")
    public static int getId(ChatFormatting internal) {
        
        return isColor(internal) ? internal.ordinal() : -1;
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("isFormat")
    public static boolean isFormat(ChatFormatting internal) {
        
        return !isColor(internal) && internal != ChatFormatting.RESET;
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Getter("isColor")
    public static boolean isColor(ChatFormatting internal) {
        
        return TextColor.fromLegacyFormat(internal) != null;
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Method("color")
    public static Integer getColor(ChatFormatting internal) {
        
        final TextColor color = TextColor.fromLegacyFormat(internal);
        return color == null ? null : color.getValue();
    }
    
    @ZenCodeType.Method
    public static String getName(ChatFormatting internal) {
        
        return internal.name().toLowerCase(Locale.ROOT);
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Caster(implicit = true)
    public static String toString(ChatFormatting internal) {
        
        return internal.toString();
    }
    
    @ZenCodeType.Method
    @ZenCodeType.Caster(implicit = true)
    public static Style asStyle(ChatFormatting internal) {
        
        return Style.EMPTY.applyFormat(internal);
    }
    
}
