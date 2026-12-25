package com.blamejared.crafttweaker.platform.client;

import com.mojang.blaze3d.platform.Window;
import com.blamejared.crafttweaker.mixin.client.access.AccessKeyMapping;
import com.blamejared.crafttweaker.platform.services.IClientHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public class FabricClientHelper implements IClientHelper {
    
    @Override
    public boolean isKeyDown(KeyMapping keyBinding) {
        
        InputConstants.Key key = ((AccessKeyMapping) keyBinding).crafttweaker$getKey();
        int keyCode = key.getValue();
        if(keyCode != InputConstants.UNKNOWN.getValue()) {
            Window window = Minecraft.getInstance().getWindow();
            try {
                if(key.getType() == InputConstants.Type.KEYSYM) {
                    return InputConstants.isKeyDown(window.getWindow(), keyCode);
                } else if(key.getType() == InputConstants.Type.MOUSE) {
                    return GLFW.glfwGetMouseButton(window.getWindow(), keyCode) == GLFW.GLFW_PRESS;
                }
            } catch(Exception ignored) {
            }
        }
        return false;
    }
    
    @Override
    public boolean isKeyDownExtra(KeyMapping keyBinding) {
        
        return isKeyDown(keyBinding);
    }
    
}
