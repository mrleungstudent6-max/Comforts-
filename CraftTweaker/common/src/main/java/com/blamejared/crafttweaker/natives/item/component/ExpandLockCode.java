package com.blamejared.crafttweaker.natives.item.component;

import net.minecraft.network.chat.Component;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentExactPredicate;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import net.minecraft.advancements.predicates.ItemPredicate;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.LockCode;
import org.openzen.zencode.java.ZenCodeType;

@ZenRegister
@Document("vanilla/api/item/component/LockCode")
@NativeTypeRegistration(value = LockCode.class, zenCodeName = "crafttweaker.api.item.component.LockCode")
public class ExpandLockCode {
    
    /**
     * The item hover name that will allow unlocking this code.
     *
     * @param name The hover name to compare against.
     * @return A new LockCode instance.
     */
    @ZenCodeType.StaticExpansionMethod
    public static LockCode of(String name) {

        return new LockCode(ItemPredicate.Builder.item()
                .withComponents(DataComponentMatchers.Builder.components()
                        .exact(DataComponentExactPredicate.expect(DataComponents.CUSTOM_NAME, Component.literal(name)))
                        .build())
                .build());
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static LockCode of(IItemStack item) {

        return of(item.getHoverName().getString());
    }
    
    @ZenCodeType.StaticExpansionMethod
    public static LockCode of(ItemPredicate predicate) {
        
        return new LockCode(predicate);
    }
    
    @ZenCodeType.Getter("predicate")
    public static ItemPredicate getPredicate(LockCode internal) {
        
        return internal.predicate();
    }
    
    @ZenCodeType.Method
    public static boolean unlocksWith(LockCode internal, IItemStack stack) {
        
        return internal.unlocksWith(stack.getInternal());
    }
    
}
