package com.blamejared.crafttweaker.natives.item.component;

import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import java.util.stream.Stream;
import java.util.Optional;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.PotDecorations;
import org.openzen.zencode.java.ZenCodeType;

import java.util.List;

@ZenRegister
@Document("vanilla/api/item/component/PotDecorations")
@NativeTypeRegistration(value = PotDecorations.class, zenCodeName = "crafttweaker.api.item.component.PotDecorations")
public class ExpandPotDecorations {
    
    @ZenCodeType.StaticExpansionMethod
    public static PotDecorations of(@ZenCodeType.Nullable Item back, @ZenCodeType.Nullable Item left, @ZenCodeType.Nullable Item right, @ZenCodeType.Nullable Item front) {
        
        return new PotDecorations(template(back), template(left), template(right), template(front));
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Getter("back")
    public static Item back(PotDecorations internal) {
        
        return internal.back().map(it -> it.item().value()).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Getter("front")
    public static Item front(PotDecorations internal) {
        
        return internal.front().map(it -> it.item().value()).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Getter("right")
    public static Item right(PotDecorations internal) {
        
        return internal.right().map(it -> it.item().value()).orElse(null);
    }
    
    @ZenCodeType.Nullable
    @ZenCodeType.Getter("left")
    public static Item left(PotDecorations internal) {
        
        return internal.left().map(it -> it.item().value()).orElse(null);
    }
    
    @ZenCodeType.Getter("ordered")
    public static List<Item> ordered(PotDecorations internal) {
        
        return Stream.of(internal.back(), internal.left(), internal.right(), internal.front())
                .map(it -> it.map(template -> template.item().value()).orElse(Items.BRICK))
                .toList();
    }
    
    private static Optional<ItemStackTemplate> template(@Nullable Item item) {
        
        return Optional.ofNullable(item).map(ItemStackTemplate::new);
    }
    
}
