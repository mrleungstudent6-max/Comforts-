package com.blamejared.crafttweaker.mixin.client.transform.entity;

import com.blamejared.crafttweaker.api.entity.NameTagResult;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.natives.entity.ExpandEntityType;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker.CraftTweakerCommon;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class MixinEntityRenderer {
    
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V", at = @At("TAIL"))
    private void crafttweaker$applyNameTags(Entity entity, EntityRenderState state, float partialTicks, CallbackInfo ci) {
        
        // This is the distance in which name tags are shown
        if(Services.CLIENT.NAMETAGS.isEmpty() || state.distanceToCameraSq >= 4096.0) {
            return;
        }
        final Component originalContent = state.nameTag == null ? entity.getDisplayName() : state.nameTag;
        Services.CLIENT.NAMETAGS.forEach((predicate, function) -> {
            if(!predicate.test(entity)) {
                return;
            }
            try {
                final Component content = state.nameTag == null ? originalContent : state.nameTag;
                final NameTagResult result = new NameTagResult(null, content, originalContent);
                function.apply(entity, result);
                final boolean visible = result.getResult() == null ? state.nameTag != null : result.getResult();
                state.nameTag = visible ? result.getContent() : null;
                if(visible && state.nameTagAttachment == null) {
                    state.nameTagAttachment = entity.getAttachments()
                            .getNullable(EntityAttachment.NAME_TAG, 0, entity.getYRot(partialTicks));
                }
            } catch(final Exception exception) {
                CraftTweakerCommon.logger().error(
                        "Unable to run one of the name tag functions for {} due to an error (for experts, refer to {})",
                        ExpandEntityType.getCommandString(GenericUtil.uncheck(entity.getType())),
                        function.getClass().getName(),
                        exception
                );
            }
        });
    }
    
}
