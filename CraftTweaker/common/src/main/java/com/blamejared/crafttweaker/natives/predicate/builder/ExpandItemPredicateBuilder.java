package com.blamejared.crafttweaker.natives.predicate.builder;

import net.minecraft.core.component.predicates.CustomDataPredicate;
import net.minecraft.core.component.predicates.PotionsPredicate;
import net.minecraft.core.component.predicates.DamagePredicate;
import net.minecraft.core.component.predicates.EnchantmentsPredicate;
import net.minecraft.core.component.predicates.DataComponentPredicates;
import net.minecraft.advancements.predicates.DataComponentMatchers;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.data.IData;
import com.blamejared.crafttweaker.api.data.MapData;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.tag.type.KnownTag;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import net.minecraft.advancements.predicates.EnchantmentPredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.NbtPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import org.openzen.zencode.java.ZenCodeType;

import java.util.Arrays;
import java.util.List;

@ZenRegister
@Document("vanilla/api/predicate/builder/ItemPredicateBuilder")
@NativeTypeRegistration(value = ItemPredicate.Builder.class, zenCodeName = "crafttweaker.api.predicate.builder.ItemPredicateBuilder")
public final class ExpandItemPredicateBuilder {
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder items(final ItemPredicate.Builder internal, final Item... items) {
        
        return internal.of(BuiltInRegistries.ITEM, items);
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder items(final ItemPredicate.Builder internal, final IItemStack... items) {
        
        return items(internal, Arrays.stream(items)
                .map(IItemStack::getInternal)
                .map(ItemStack::getItem)
                .toArray(Item[]::new));
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder tag(final ItemPredicate.Builder internal, final KnownTag<Item> tag) {
        
        return internal.of(BuiltInRegistries.ITEM, tag.getTagKey());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder amount(final ItemPredicate.Builder internal, final MinMaxBounds.Ints amount) {
        
        return internal.withCount(amount);
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder durability(final ItemPredicate.Builder internal, final MinMaxBounds.Ints durability) {
        
        return internal.withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.DAMAGE, DamagePredicate.durability(durability))
                        .build());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder potion(final ItemPredicate.Builder internal, final Potion potion) {
        
        return internal.withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.POTIONS, new PotionsPredicate(HolderSet.direct(Services.REGISTRY.holderOrThrow(Registries.POTION, potion))))
                        .build());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder customData(final ItemPredicate.Builder internal, final MapData nbt) {
        
        return internal.withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.CUSTOM_DATA, new CustomDataPredicate(new NbtPredicate(nbt.getInternal())))
                        .build());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder customData(final ItemPredicate.Builder internal, final IData nbt) {
        
        return customData(internal, new MapData(nbt.asMap()));
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder enchantedWith(final ItemPredicate.Builder internal, final EnchantmentPredicate predicate) {
        
        return internal.withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.ENCHANTMENTS, EnchantmentsPredicate.enchantments(List.of(predicate)))
                        .build());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate.Builder storingEnchantment(final ItemPredicate.Builder internal, final EnchantmentPredicate predicate) {
        
        return internal.withComponents(DataComponentMatchers.Builder.components()
                        .partial(DataComponentPredicates.STORED_ENCHANTMENTS, EnchantmentsPredicate.storedEnchantments(List.of(predicate)))
                        .build());
    }
    
    @ZenCodeType.Method
    public static ItemPredicate build(final ItemPredicate.Builder internal) {
        
        return internal.build();
    }
    
}
