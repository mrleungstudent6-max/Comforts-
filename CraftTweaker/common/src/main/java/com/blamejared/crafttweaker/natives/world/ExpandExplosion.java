package com.blamejared.crafttweaker.natives.world;

import com.blamejared.crafttweaker.mixin.common.access.level.AccessServerExplosion;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ServerExplosion;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeConstructor;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.openzen.zencode.java.ZenCodeType;

import java.util.List;
import java.util.Map;

@ZenRegister
@Document("vanilla/api/world/Explosion")
@NativeTypeRegistration(value = Explosion.class, zenCodeName = "crafttweaker.api.world.Explosion")
public class ExpandExplosion {
    
    /**
     * Creates an explosion. Call `explode()` on the result to set it off.
     *
     * @param level      The level to spawn the explosion in.
     * @param entity     The entity that spawned the explosion.
     * @param x          The x position.
     * @param y          The y position.
     * @param z          The z position.
     * @param size       How big is the explosion.
     * @param causesFire Does the explosion cause fire.
     * @param mode       How should the explosion interact with blocks.
     *
     * @docParam level level
     * @docParam entity player
     * @docParam x 0
     * @docParam y 0
     * @docParam z 0
     * @docParam size 1.0
     * @docParam causesFire true
     * @docParam mode <constant:minecraft:explosion/blockinteraction:destroy>
     */
    @ZenCodeType.StaticExpansionMethod
    public static Explosion create(ServerLevel level, @ZenCodeType.Nullable Entity entity, double x, double y, double z, float size, boolean causesFire, Explosion.BlockInteraction mode) {
        
        return new ServerExplosion(level, entity, null, null, new Vec3(x, y, z), size, causesFire, mode);
    }
    
    /**
     * Performs the first part of the explosion which is destroying the blocks.
     */
    @ZenCodeType.Method
    public static void explode(Explosion internal) {
        
        if(internal instanceof ServerExplosion explosion) {
            explosion.explode();
        }
    }
    
    /**
     * Gets the damage source of this Explosion.
     *
     * @return The damage source of this Explosion.
     */
    @ZenCodeType.Method
    @ZenCodeType.Getter("damageSource")
    public static DamageSource getDamageSource(Explosion internal) {
        
        return internal instanceof ServerExplosion explosion ? ((AccessServerExplosion) explosion).crafttweaker$getDamageSource() : internal.level().damageSources().explosion(internal);
    }
    
    /**
     * Gets the player knockback map for this Explosion.
     *
     * This map is only populated in {@link Explosion#explode()} so calling it before will return nothing.
     *
     * This map is used to calculate the vectors that players around the explosion will be pushed back by.
     *
     * @return A Map of PlayerEntity to Vector3d depicting knockback vectors.
     */
    @ZenCodeType.Method
    @ZenCodeType.Getter("playerKnockbackMap")
    public static Map<Player, Vec3> getHitPlayers(Explosion internal) {
        
        return internal instanceof ServerExplosion explosion ? explosion.getHitPlayers() : Map.of();
    }
    
    /**
     * Gets the LivingEntity that caused this Explosion.
     *
     * For example:
     * If the Explosion was caused by TNT, it will return the PlayerEntity that placed it.
     * If the Explosion was caused by a Creeper or another Entity directly, it will return that Entity.
     * If the Explosion was caused by a Ghast fireball, it will return the Ghast.
     *
     * If no Entity caused this Explosion (for example, if the Explosion was caused by TNT in a Desert Temple that
     * generated in the world), then `null` is returned.
     *
     * You may need to cast the returned LivingEntity to not be nullable.
     *
     * @return The LivingEntity that caused this Explosion. `null` if no LivingEntity caused it.
     */
    @ZenCodeType.Method
    @ZenCodeType.Getter("indirectSourceEntity")
    @ZenCodeType.Nullable
    public static LivingEntity getIndirectSourceEntity(Explosion internal) {
        
        return internal.getIndirectSourceEntity();
    }
    
}
