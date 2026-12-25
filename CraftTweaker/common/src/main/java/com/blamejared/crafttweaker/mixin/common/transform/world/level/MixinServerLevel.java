package com.blamejared.crafttweaker.mixin.common.transform.world.level;

import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import com.blamejared.crafttweaker.api.level.CraftTweakerSavedData;
import com.blamejared.crafttweaker.api.level.CraftTweakerSavedDataHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.DimensionDataStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerLevel.class)
public abstract class MixinServerLevel implements CraftTweakerSavedDataHolder {
    
    @Shadow
    public abstract DimensionDataStorage getDataStorage();
    
    @Unique
    private CraftTweakerSavedData crafttweaker$crafttweakerSavedData;
    
    @Inject(method = "<init>", at = @At("TAIL"))
    private void crafttweaker$init(CallbackInfo ci) {
        
        this.crafttweaker$crafttweakerSavedData = this.getDataStorage().computeIfAbsent(new SavedData.Factory<>(CraftTweakerSavedData::new, CraftTweakerSavedData::load, DataFixTypes.OPTIONS), "crafttweaker_saved_data");
    }
    
    @Override
    public CraftTweakerSavedData crafttweaker$getSavedData() {
        
        return crafttweaker$crafttweakerSavedData;
    }
    
}
