package com.blamejared.crafttweaker.natives.world;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.level.BlockAndLightGetter;

@ZenRegister
@Document("vanilla/api/world/BlockAndTintGetter")
@NativeTypeRegistration(value = BlockAndLightGetter.class, zenCodeName = "crafttweaker.api.world.BlockAndTintGetter")
public class ExpandBlockAndTintGetter {

}
