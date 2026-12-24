package com.blamejared.crafttweaker.natives.predicate;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.PlayerPredicate;
import net.minecraft.advancements.predicates.entity.CubeMobPredicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/predicate/SlimePredicate")
@NativeTypeRegistration(value = CubeMobPredicate.class, zenCodeName = "crafttweaker.api.predicate.SlimePredicate")
public final class ExpandSlimePredicate {
    
    @ZenCodeType.StaticExpansionMethod
    public static CubeMobPredicate create(final MinMaxBounds.Ints size) {
        
        return CubeMobPredicate.sized(size);
    }
    
    @ZenCodeType.Method
    public static boolean matches(CubeMobPredicate internal, Entity entity, ServerLevel level, @ZenCodeType.Nullable Vec3 pos) {
        
        return internal.matches(entity, level, pos);
    }
    
}
