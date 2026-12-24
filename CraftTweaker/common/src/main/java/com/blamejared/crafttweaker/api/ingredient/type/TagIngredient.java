package com.blamejared.crafttweaker.api.ingredient.type;

import com.blamejared.crafttweaker.mixin.common.access.registry.AccessHolderSetNamed;
import com.blamejared.crafttweaker.mixin.common.access.registry.AccessMappedRegistryTags;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.HolderSet;
import java.util.Collection;
import java.util.List;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.condition.IngredientConditions;
import com.blamejared.crafttweaker.api.ingredient.transformer.IngredientTransformers;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.tag.CraftTweakerTagRegistry;
import com.blamejared.crafttweaker.api.tag.type.KnownTag;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker_annotations.annotations.Document;
import com.google.common.base.Suppliers;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import org.openzen.zencode.java.ZenCodeType;

import java.util.function.Supplier;

@ZenRegister
@ZenCodeType.Name("crafttweaker.api.ingredient.type.TagIngredient")
@Document("vanilla/api/ingredient/type/TagIngredient")
public class TagIngredient implements IIngredient {
    
    private final Supplier<KnownTag<Item>> internal;
    private final TagKey<Item> key;
    
    private final IngredientConditions conditions = new IngredientConditions();
    private final IngredientTransformers transformers = new IngredientTransformers();
    
    public TagIngredient(TagKey<Item> key) {
        
        this.key = key;
        this.internal = Suppliers.memoize(() -> CraftTweakerTagRegistry.INSTANCE.findKnownManager(Registries.ITEM)
                .map(mcTags -> mcTags.tag(this.key))
                .orElseThrow(() -> new RuntimeException("Error while converting tag: '" + this.key + "' to an IIngredient!")));
    }
    
    private List<Holder<Item>> holders() {
        
        final Collection<? extends Holder<?>> holders = internal.get().getInternal();
        return holders == null ? List.of() : List.copyOf(GenericUtil.<Collection<Holder<Item>>> uncheck(holders));
    }
    
    @Override
    public boolean isEmpty() {
        
        return this.holders().isEmpty();
    }
    
    public TagKey<Item> key() {
        
        return key;
    }
    
    @Override
    public boolean matches(IItemStack stack) {
        
        return this.holders().contains(stack.getDefinition().builtInRegistryHolder());
    }
    
    
    @Override
    public Ingredient asVanillaIngredient() {
        
        final Registry<Item> registry = BuiltInRegistries.ITEM;
        return Ingredient.of(registry.get(this.key()).orElseGet(() -> {
            // The tag was created by a script: register it, so that it receives its content when tags are applied
            final HolderSet.Named<Item> tag = GenericUtil.<AccessMappedRegistryTags<Item>> uncheck(registry).crafttweaker$getOrCreateTag(this.key());
            GenericUtil.<AccessHolderSetNamed> uncheck(tag).crafttweaker$bind(GenericUtil.uncheck(this.holders()));
            return tag;
        }));
    }
    
    @Override
    public String getCommandString() {
        
        return internal.get().getCommandString();
    }
    
    @Override
    public IItemStack[] getItems() {
        
        return this.holders().stream()
                .map(Holder::value)
                .map(item -> IItemStack.of(item.getDefaultInstance(), this.conditions(), this.transformers()))
                .toArray(IItemStack[]::new);
    }
    
    @Override
    public IngredientTransformers transformers() {
        
        return transformers;
    }
    
    @Override
    public IngredientConditions conditions() {
        
        return conditions;
    }
    
    @Override
    public String toString() {
        
        return this.getCommandString();
    }
    
}
