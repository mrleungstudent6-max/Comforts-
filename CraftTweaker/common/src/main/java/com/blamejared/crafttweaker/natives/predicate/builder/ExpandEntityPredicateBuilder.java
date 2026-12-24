package com.blamejared.crafttweaker.natives.predicate.builder;

import net.minecraft.advancements.predicates.entity.FishingHookPredicate;
import net.minecraft.advancements.predicates.entity.RaiderPredicate;
import net.minecraft.advancements.predicates.entity.CubeMobPredicate;
import net.minecraft.advancements.predicates.entity.SheepPredicate;
import net.minecraft.advancements.predicates.entity.LightningBoltPredicate;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.predicates.DistancePredicate;
import net.minecraft.advancements.predicates.entity.EntityEquipmentPredicate;
import net.minecraft.advancements.predicates.entity.EntityFlagsPredicate;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.predicates.entity.EntitySubPredicate;
import net.minecraft.advancements.predicates.entity.EntityTypePredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.predicates.MobEffectsPredicate;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.advancements.predicates.entity.PlayerPredicate;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/predicate/builder/EntityPredicateBuilder")
@NativeTypeRegistration(value = EntityPredicate.Builder.class, zenCodeName = "crafttweaker.api.predicate.builder.EntityPredicateBuilder")
public final class ExpandEntityPredicateBuilder {
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder entityType(final EntityPredicate.Builder internal, final EntityTypePredicate predicate) {
        
        return internal.entityType(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder distance(final EntityPredicate.Builder internal, final DistancePredicate predicate) {
        
        return internal.distance(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder located(final EntityPredicate.Builder internal, final LocationPredicate.Builder predicate) {
        
        return internal.located(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder steppingOn(final EntityPredicate.Builder internal, final LocationPredicate.Builder predicate) {
        
        return internal.steppingOn(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder effects(final EntityPredicate.Builder internal, final MobEffectsPredicate.Builder predicate) {
        
        return internal.effects(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder nbt(final EntityPredicate.Builder internal, final NbtPredicate predicate) {
        
        return internal.nbt(predicate);
    }
    
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder flags(final EntityPredicate.Builder internal, final EntityFlagsPredicate.Builder predicate) {
        
        return internal.flags(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder equipment(final EntityPredicate.Builder internal, final EntityEquipmentPredicate predicate) {
        
        return internal.equipment(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder equipment(final EntityPredicate.Builder internal, final EntityEquipmentPredicate.Builder predicate) {
        
        return equipment(internal, predicate.build());
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder subPredicate(final EntityPredicate.Builder internal, final EntitySubPredicate predicate) {
        
        return switch(predicate) {
            case LightningBoltPredicate lightningBolt -> internal.lightingBolt(lightningBolt);
            case PlayerPredicate player -> internal.player(player);
            case SheepPredicate sheep -> internal.sheep(sheep);
            case CubeMobPredicate cubeMob -> internal.cubeMob(cubeMob);
            case RaiderPredicate raider -> internal.raider(raider);
            case FishingHookPredicate fishingHook -> internal.fishingHook(fishingHook);
            case EntityTypePredicate type -> internal.entityType(type);
            case EntityEquipmentPredicate equipment -> internal.equipment(equipment);
            default -> throw new IllegalArgumentException("Unable to use '" + predicate + "' as a sub predicate, use the method of the builder that is made for it!");
        };
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder subPredicate(final EntityPredicate.Builder internal, final PlayerPredicate.Builder predicate) {
        
        return subPredicate(internal, predicate.build());
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder vehicle(final EntityPredicate.Builder internal, final EntityPredicate.Builder predicate) {
        
        return internal.vehicle(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder passenger(final EntityPredicate.Builder internal, final EntityPredicate.Builder predicate) {
        
        return internal.passenger(predicate);
    }
    
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder target(final EntityPredicate.Builder internal, final EntityPredicate.Builder predicate) {
        
        return internal.targetedEntity(predicate);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate.Builder team(final EntityPredicate.Builder internal, final String team) {
        
        return internal.team(team);
    }
    
    @ZenCodeType.Method
    public static EntityPredicate build(final EntityPredicate.Builder internal) {
        
        return internal.build();
    }
    
}
