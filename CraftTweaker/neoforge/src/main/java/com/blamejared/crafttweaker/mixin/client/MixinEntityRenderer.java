package com.blamejared.crafttweaker.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * NeoForge 21.2 fires {@link RenderNameTagEvent.CanRender}, but does not use the text that is set on it.
 */
@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer<T extends Entity> {
    
    @Unique
    @Nullable
    private RenderNameTagEvent.CanRender crafttweaker$nameTagEvent;
    
    @Shadow
    @Nullable
    protected abstract Component getNameTag(T entity);
    
    @ModifyArg(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;"))
    private Event crafttweaker$rememberEvent(Event event) {
        
        if(event instanceof RenderNameTagEvent.CanRender canRender) {
            this.crafttweaker$nameTagEvent = canRender;
        }
        return event;
    }
    
    @Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;getNameTag(Lnet/minecraft/world/entity/Entity;)Lnet/minecraft/network/chat/Component;"))
    private Component crafttweaker$useNameOfEvent(EntityRenderer<T, ?> instance, T entity) {
        
        final RenderNameTagEvent.CanRender event = this.crafttweaker$nameTagEvent;
        this.crafttweaker$nameTagEvent = null;
        if(event != null && event.getEntity() == entity && event.getContent() != event.getOriginalContent()) {
            return event.getContent();
        }
        return this.getNameTag(entity);
    }
    
}
