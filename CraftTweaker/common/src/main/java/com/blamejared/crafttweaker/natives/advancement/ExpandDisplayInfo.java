package com.blamejared.crafttweaker.natives.advancement;

import net.minecraft.core.ClientAsset;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/advancement/DisplayInfo")
@NativeTypeRegistration(value = DisplayInfo.class, zenCodeName = "crafttweaker.api.advancement.DisplayInfo")
public class ExpandDisplayInfo {
    
    /**
     * Gets the title of the display info.
     *
     * @return The title of the display info.
     */
    @ZenCodeType.Getter("title")
    public static Component getTitle(DisplayInfo internal) {
        
        return internal.title();
    }
    
    /**
     * Gets the description of the display info.
     *
     * @return The description of the display info.
     */
    @ZenCodeType.Getter("description")
    public static Component getDescription(DisplayInfo internal) {
        
        return internal.description();
    }
    
    /**
     * Gets the icon of the display info.
     *
     * @return The icon of the display info.
     */
    @ZenCodeType.Getter("icon")
    public static ItemStack getIcon(DisplayInfo internal) {
        
        return internal.icon().create();
    }
    
    /**
     * Gets the background of the display info, or null if it is not set.
     *
     * @return The background of the display info, or null if it is not set.
     */
    @ZenCodeType.Nullable
    @ZenCodeType.Getter("background")
    public static Identifier getBackground(DisplayInfo internal) {
        
        return internal.background().map(ClientAsset.ResourceTexture::id).orElse(null);
    }
    
    /**
     * Gets the type of the display info.
     *
     * @return The type of the display info.
     */
    @ZenCodeType.Getter("type")
    public static AdvancementType getFrame(DisplayInfo internal) {
        
        return internal.type();
    }
    
    /**
     * Gets whether the toast should be shown for the display info.
     *
     * @return Whether the toast should be shown for the display info.
     */
    @ZenCodeType.Getter("shouldShowToast")
    public static boolean shouldShowToast(DisplayInfo internal) {
        
        return internal.showToast();
    }
    
    /**
     * Gets whether the advancement should be displayed in chat when earned.
     *
     * @return Whether the advancement should be displayed in chat when earned.
     */
    @ZenCodeType.Getter("shouldAnnounceChat")
    public static boolean shouldAnnounceChat(DisplayInfo internal) {
        
        return internal.announceToChat();
    }
    
    /**
     * Gets whether the advancement should be hidden.
     *
     * @return Whether the advancement should be hidden.
     */
    @ZenCodeType.Getter("isHidden")
    public static boolean isHidden(DisplayInfo internal) {
        
        return internal.hidden();
    }
    
}
