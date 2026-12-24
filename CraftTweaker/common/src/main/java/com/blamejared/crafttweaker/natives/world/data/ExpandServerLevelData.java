package com.blamejared.crafttweaker.natives.world.data;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.ServerLevelData;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/world/data/ServerLevelData")
@NativeTypeRegistration(value = ServerLevelData.class, zenCodeName = "crafttweaker.api.world.data.ServerLevelData")
public class ExpandServerLevelData {
    
    
    @ZenCodeType.Getter("levelName")
    public static String getLevelName(ServerLevelData internal) {
        
        return internal.getLevelName();
    }
    
    @ZenCodeType.Getter("gameType")
    public static GameType getGameType(ServerLevelData internal) {
        
        return internal.getGameType();
    }
    
    @ZenCodeType.Getter("initialized")
    public static boolean isInitialized(ServerLevelData internal) {
        
        return internal.isInitialized();
    }
    
    @ZenCodeType.Getter("allowCommands")
    public static boolean isAllowCommands(ServerLevelData internal) {
        
        return internal.isAllowCommands();
    }
    
    @ZenCodeType.Setter("gameType")
    public static void setGameType(ServerLevelData internal, GameType gameType) {
        
        internal.setGameType(gameType);
    }
    
    @ZenCodeType.Setter("gameTime")
    public static void setGameTime(ServerLevelData internal, long time) {
        
        internal.setGameTime(time);
    }
    
}
