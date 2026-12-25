package com.flanks255.simplylight;

import java.util.function.BiFunction;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;

import com.flanks255.simplylight.platform.Services;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.function.Function;
import java.util.function.Supplier;

public class SLBlockReg<B extends Block, I extends Item> implements Supplier<B> {
    private final Supplier<B> block;
    private final Supplier<I> item;

    private final ResourceLocation registryName;

    @Override
    public B get() {
        return block.get();
    }

    public SLBlockReg(String name, Function<BlockBehaviour.Properties, B> blockFactory, BiFunction<B, Item.Properties, I> itemFactory) {
        registryName = SimplyLightCommon.SLRes(name);

        block = Services.REGISTRATION.registerBlock(name, () -> blockFactory.apply(BlockBehaviour.Properties.of()
                .setId(ResourceKey.create(Registries.BLOCK, registryName))));
        item = Services.REGISTRATION.registerItem(name, () -> itemFactory.apply(block.get(), new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, registryName)).useBlockDescriptionPrefix()));
    }

    public B getBlock() {
        return block.get();
    }

    public I getItem() {
        return item.get();
    }

    public ResourceLocation getRegistryName() {
        return registryName;
    }
}
