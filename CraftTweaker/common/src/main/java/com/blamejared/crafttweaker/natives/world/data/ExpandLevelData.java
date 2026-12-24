package com.blamejared.crafttweaker.natives.world.data;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.storage.LevelData;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/world/data/LevelData")
@NativeTypeRegistration(value = LevelData.class, zenCodeName = "crafttweaker.api.world.data.LevelData")
public class ExpandLevelData {
    
    @ZenCodeType.Getter("spawnAngle")
    public static float getSpawnAngle(LevelData internal) {
        
        return internal.getRespawnData().yaw();
    }
    
    @ZenCodeType.Getter("gameTime")
    public static long getGameTime(LevelData internal) {
        
        return internal.getGameTime();
    }
    
    @ZenCodeType.Getter("hardcore")
    public static boolean isHardcore(LevelData internal) {
        
        return internal.isHardcore();
    }
    
    @ZenCodeType.Getter("difficulty")
    public static Difficulty getDifficulty(LevelData internal) {
        
        return internal.getDifficulty();
    }
    
    @ZenCodeType.Getter("isDifficultyLocked")
    public static boolean isDifficultyLocked(LevelData internal) {
        
        return internal.isDifficultyLocked();
    }
    
}
