package com.blamejared.crafttweaker.platform.client;

import com.blamejared.crafttweaker.platform.services.IClientHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

public class NeoForgeClientHelper implements IClientHelper {
    
    @Override
    public boolean isKeyDown(KeyMapping keyBinding) {
        
        InputConstants.Key key = keyBinding.getKey();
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
        
        if(keyBinding.isDown()) {
            return true;
        }
        if(keyBinding.getKeyModifier().isActive(KeyConflictContext.GUI)) {
            //Manually check in case keyBinding#pressed just never got a chance to be updated
            return isKeyDown(keyBinding);
        }
        //If we failed, due to us being a key modifier as our key, check the old way
        return KeyModifier.isKeyCodeModifier(keyBinding.getKey()) && isKeyDown(keyBinding);
    }
    
}
