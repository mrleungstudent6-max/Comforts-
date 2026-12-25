package com.blamejared.crafttweaker.api.recipe.serializer;

import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.recipe.MirrorAxis;
import com.blamejared.crafttweaker.api.recipe.fun.RecipeFunction2D;
import com.blamejared.crafttweaker.api.recipe.type.CTShapedRecipe;
import com.blamejared.crafttweaker.api.util.RecipeUtil;
import com.blamejared.crafttweaker.impl.helper.AccessibleElementsProvider;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

import javax.annotation.Nullable;
import java.util.Arrays;

public final class CTShapedRecipeSerializer {
    
    
    public static final MapCodec<CTShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IItemStack.CODEC.fieldOf("output").forGetter(CTShapedRecipe::getCtOutput),
            IIngredient.CODEC.listOf().listOf().fieldOf("ingredients")
                    .xmap(lists -> lists.stream()
                                    .map(ingredients -> ingredients.toArray(IIngredient[]::new))
                                    .toArray(IIngredient[][]::new),
                            ingredients -> Arrays.stream(ingredients)
                                    .map(iIngredients -> Arrays.stream(iIngredients).toList())
                                    .toList())
                    .forGetter(CTShapedRecipe::getCtIngredients), MirrorAxis.CODEC.fieldOf("mirror_axis")
                    .forGetter(CTShapedRecipe::getMirrorAxis)).apply(instance, CTShapedRecipe::new));
    
    public static final StreamCodec<RegistryFriendlyByteBuf, CTShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            CTShapedRecipe::getHeight,
            ByteBufCodecs.VAR_INT,
            CTShapedRecipe::getWidth,
            IIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()),
            CTShapedRecipe::getFlatCtIngredients,
            IItemStack.STREAM_CODEC,
            CTShapedRecipe::getCtOutput, // TODO 1.21 when mojang eventually makes an enum stream codec, use it.
            new StreamCodec<>() {
                @Override
                public MirrorAxis decode(RegistryFriendlyByteBuf buffer) {
                    
                    return buffer.readEnum(MirrorAxis.class);
                }
                
                @Override
                public void encode(RegistryFriendlyByteBuf buffer, MirrorAxis axis) {
                    
                    buffer.writeEnum(axis);
                }
            },
            CTShapedRecipe::getMirrorAxis,
            (height, width, ingredients, output, mirrorAxis) -> new CTShapedRecipe(output, RecipeUtil.inflate(ingredients, width, height), mirrorAxis)
    );
    
    
    public static final RecipeSerializer<CTShapedRecipe> INSTANCE = new RecipeSerializer<>() {
        
        @Override
        public MapCodec<CTShapedRecipe> codec() {
            
            return CODEC;
        }
        
        @Override
        public StreamCodec<RegistryFriendlyByteBuf, CTShapedRecipe> streamCodec() {
            
            return STREAM_CODEC;
        }
        
    };
    
    private CTShapedRecipeSerializer() {}
    
}
