package com.blamejared.crafttweaker.platform.client;

import net.minecraft.client.MouseHandler;
import com.blamejared.crafttweaker.mixin.client.access.AccessKeyMapping;
import com.blamejared.crafttweaker.platform.services.IClientHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class FabricClientHelper implements IClientHelper {
    
    @Override
    public boolean isKeyDown(KeyMapping keyBinding) {
        
        InputConstants.Key key = ((AccessKeyMapping) keyBinding).crafttweaker$getKey();
        int keyCode = key.getValue();
        if(keyCode != InputConstants.UNKNOWN.getValue()) {
            if(key.getType() == InputConstants.Type.KEYBOARD) {
                return InputConstants.isKeyDown(keyCode);
            }
            final MouseHandler mouse = Minecraft.getInstance().mouseHandler;
            return switch(keyCode) {
                case InputConstants.MOUSE_BUTTON_LEFT -> mouse.isLeftPressed();
                case InputConstants.MOUSE_BUTTON_MIDDLE -> mouse.isMiddlePressed();
                case InputConstants.MOUSE_BUTTON_RIGHT -> mouse.isRightPressed();
                default -> keyBinding.isDown();
            };
        }
        return false;
    }
    
    @Override
    public boolean isKeyDownExtra(KeyMapping keyBinding) {
        
        return isKeyDown(keyBinding);
    }
    
}
