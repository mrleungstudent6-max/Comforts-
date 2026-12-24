package com.blamejared.crafttweaker.natives.world;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.InteractionResult;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/world/InteractionResult")
@NativeTypeRegistration(value = InteractionResult.class, zenCodeName = "crafttweaker.api.world.InteractionResult")
public class ExpandInteractionResult {
    
    /**
     * The interaction succeeded and the hand swings on the client.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult success() {
        
        return InteractionResult.SUCCESS;
    }
    
    /**
     * The interaction succeeded and the server makes the hand swing.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult successServer() {
        
        return InteractionResult.SUCCESS_SERVER;
    }
    
    /**
     * The interaction succeeded without swinging the hand.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult consume() {
        
        return InteractionResult.CONSUME;
    }
    
    /**
     * The interaction failed and nothing else is tried.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult fail() {
        
        return InteractionResult.FAIL;
    }
    
    /**
     * Nothing happened, the next interaction is tried.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult pass() {
        
        return InteractionResult.PASS;
    }
    
    /**
     * The block is used as if the hand were empty.
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult tryWithEmptyHand() {
        
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }
    
    @ZenCodeType.Getter("consumesAction")
    public static boolean consumesAction(InteractionResult internal) {
        
        return internal.consumesAction();
    }
    
    @ZenCodeType.Getter("shouldSwing")
    public static boolean shouldSwing(InteractionResult internal) {
        
        return internal instanceof InteractionResult.Success success && success.swingSource() != InteractionResult.SwingSource.NONE;
    }
    
    @ZenCodeType.Getter("indicateItemUse")
    public static boolean indicateItemUse(InteractionResult internal) {
        
        return internal instanceof InteractionResult.Success success && success.wasItemInteraction();
    }
    
    /**
     * Returns true if {@code successSide} is true, this can be used to return {@code SUCCESS} on the client, but {@code SUCCESS_SERVER} on the server.
     *
     * @param successSide Is the current side the success side.
     *
     * @return {@code success()} if {@code successSide} is true, otherwise {@code successServer()}.
     *
     * @docParam successSide true
     */
    @ZenCodeType.StaticExpansionMethod
    public static InteractionResult sidedSuccess(boolean successSide) {
        
        return successSide ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER;
    }
    
}
