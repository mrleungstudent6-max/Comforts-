package com.blamejared.crafttweaker.natives.loot;

import net.minecraft.core.Holder;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.FromInt;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.level.storage.loot.LootContext;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/loot/NumberProvider")
@NativeTypeRegistration(value = ContextFloatProvider.class, zenCodeName = "crafttweaker.api.loot.NumberProvider")
public final class ExpandNumberProvider {
    
    @ZenCodeType.StaticExpansionMethod
    public static ContextFloatProvider between(final float min, final float max) {
        
        return ContextFloatProviders.between(min, max).value();
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static ContextFloatProvider binomial(final int n, final float p) {
        
        return new FromInt(ContextIntProviders.binomial(n, p));
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static ContextFloatProvider exactly(final float value) {
        
        return ContextFloatProviders.exactly(value).value();
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static ContextFloatProvider scoreboard(final LootContext.EntityTarget target, final String score, @ZenCodeType.OptionalFloat(1.0F) final float scale) {
        
        return ContextFloatProviders.mul(Holder.direct(new FromInt(ContextIntProviders.fromScoreboard(target, score))), ContextFloatProviders.exactly(scale)).value();
    }
    
}
