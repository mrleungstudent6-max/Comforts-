package com.blamejared.crafttweaker.platform;

import com.blamejared.crafttweaker.mixin.common.access.item.AccessItemForge;
import net.minecraft.core.component.DataComponentMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraftforge.common.crafting.ingredients.AbstractIngredient;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import com.blamejared.crafttweaker.mixin.common.access.loot.AccessLootModifierManager;
import com.blamejared.crafttweaker.mixin.common.access.forge.AccessForgeInternalHandler;
import com.blamejared.crafttweaker.impl.loot.CraftTweakerPrivilegedLootModifierMap;
import com.blamejared.crafttweaker.api.fluid.ForgeFluidComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStackTemplate;
import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.api.fluid.IFluidStack;
import com.blamejared.crafttweaker.api.fluid.MCFluidStack;
import com.blamejared.crafttweaker.api.fluid.MCFluidStackMutable;
import com.blamejared.crafttweaker.api.ingredient.IIngredient;
import com.blamejared.crafttweaker.api.ingredient.condition.IngredientConditions;
import com.blamejared.crafttweaker.api.ingredient.transformer.IngredientTransformers;
import com.blamejared.crafttweaker.api.ingredient.vanilla.CraftTweakerIngredients;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.blamejared.crafttweaker.api.item.MCItemStack;
import com.blamejared.crafttweaker.api.item.MCItemStackMutable;
import com.blamejared.crafttweaker.api.loot.modifier.ILootModifier;
import com.blamejared.crafttweaker.api.mod.Mod;
import com.blamejared.crafttweaker.api.mod.PlatformMod;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.impl.loot.ForgeLootModifierMapAdapter;
import com.blamejared.crafttweaker.impl.mod.ForgeMod;
import com.blamejared.crafttweaker.platform.helper.inventory.IItemHandlerWrapper;
import com.blamejared.crafttweaker.platform.services.IPlatformHelper;
import com.google.common.base.Suppliers;
import com.mojang.authlib.GameProfile;
import com.mojang.datafixers.util.Either;
import net.minecraft.util.Util;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.data.loading.DatagenModLoader;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.forgespi.language.ModFileScanData;
import net.minecraftforge.forgespi.locating.IModFile;
import org.objectweb.asm.Type;

import java.lang.annotation.Annotation;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class ForgePlatformHelper implements IPlatformHelper {
    
    public final Supplier<List<Mod>> modList = Suppliers.memoize(() -> ModList.getMods()
            .stream()
            .map(iModInfo -> new Mod(iModInfo.getModId(), iModInfo.getDisplayName(), iModInfo.getVersion().toString()))
            .toList());
    
    public final Function<String, Optional<Mod>> modFinder = Util.memoize(modid -> modList.get()
            .stream()
            .filter(modObject -> modObject.id().equals(modid))
            .findFirst());
    
    @Override
    public String getLogFormat() {
        
        return "[%d{HH:mm:ss.SSS}][%level][%markerSimpleName]: %minecraftFormatting{%msg}{strip}%n%throwable";
    }
    
    @Override
    public String getPlatformName() {
        
        return "Forge";
    }
    
    @Override
    public boolean isModLoaded(String modId) {
        
        return ModList.isLoaded(modId);
    }
    
    @Override
    public boolean isDevelopmentEnvironment() {
        
        return !FMLLoader.isProduction();
    }
    
    @Override
    public boolean isDataGen() {
        
        return DatagenModLoader.isRunningDataGen();
    }
    
    @Override
    public List<Mod> getMods() {
        
        return modList.get();
    }
    
    @Override
    public Optional<Mod> getMod(String modid) {
        
        return modFinder.apply(modid);
    }
    
    @Override
    public IItemStack createItemStack(ItemStack stack, IngredientConditions conditions, IngredientTransformers transformers) {
        
        return new MCItemStack(stack, conditions, transformers);
    }
    
    @Override
    public IItemStack createItemStackMutable(ItemStack stack, IngredientConditions conditions, IngredientTransformers transformers) {
        
        return new MCItemStackMutable(stack, conditions, transformers);
    }
    
    @Override
    public IFluidStack createFluidStack(Fluid fluid, long amount, DataComponentPatch patch) {
        
        return new MCFluidStack(ForgeFluidComponents.create(fluid, Math.toIntExact(amount), patch));
    }
    
    @Override
    public IFluidStack createFluidStackMutable(Fluid fluid, long amount, DataComponentPatch patch) {
        
        return new MCFluidStackMutable(ForgeFluidComponents.create(fluid, Math.toIntExact(amount), patch));
    }
    
    @Override
    public <T> IFluidStack createFluidStack(T stack) {
        
        if(stack instanceof FluidStack fluidStack) {
            return new MCFluidStack(fluidStack);
        }
        throw new IllegalArgumentException("Unable to create IFluidStack from '" + stack + "'!");
    }
    
    @Override
    public <T> IFluidStack createFluidStackMutable(T stack) {
        
        if(stack instanceof FluidStack fluidStack) {
            return new MCFluidStackMutable(fluidStack);
        }
        throw new IllegalArgumentException("Unable to create IFluidStack from '" + stack + "'!");
    }
    
    @Override
    public Fluid getBucketContent(BucketItem item) {
        
        return item.getFluid();
    }
    
    @Override
    public Path getGameDirectory() {
        
        return FMLPaths.GAMEDIR.get();
    }
    
    @Override
    public void setLootTableId(net.minecraft.world.level.storage.loot.LootTable table, Identifier id) {
        
        table.setLootTableId(id);
    }
    
    @Override
    public <T extends Annotation> Stream<? extends Class<?>> findClassesWithAnnotation(
            final Class<T> annotationClass,
            final Consumer<PlatformMod> classProviderConsumer,
            final Predicate<Either<T, Map<String, Object>>> annotationFilter) {
        
        final Type annotationType = Type.getType(annotationClass);
        return ModList.getAllScanData()
                .stream()
                .flatMap(it -> this.fromScanData(annotationType, classProviderConsumer, annotationFilter, it))
                .map(ForgePlatformHelper::getClassFromType)
                .filter(Objects::nonNull);
    }
    
    @Override
    public Map<Identifier, ILootModifier> getLootModifiersMap() {
        
        try {
            final AccessLootModifierManager manager = GenericUtil.uncheck(AccessForgeInternalHandler.crafttweaker$getLootModifierManager());
            if(!(manager.crafttweaker$getModifiers() instanceof CraftTweakerPrivilegedLootModifierMap)) {
                // Scripts need a mutable map, and their modifiers have to be last
                manager.crafttweaker$setModifiers(CraftTweakerPrivilegedLootModifierMap.of(manager.crafttweaker$getModifiers()));
            }
            return ForgeLootModifierMapAdapter.adapt(manager.crafttweaker$getModifiers());
        } catch(final IllegalStateException e) {
            // There are no loot modifiers when connected to a server
            return Collections.emptyMap();
        }
    }
    
    @Override
    public IItemHandlerWrapper getPlayerInventory(Player player) {
        
        return new IItemHandlerWrapper(player.getCapability(ForgeCapabilities.ITEM_HANDLER)
                .orElseThrow(() -> new IllegalStateException("The player has no inventory")));
    }
    
    @Override
    public Set<MutableComponent> getFluidsForDump(ItemStack stack, Player player, InteractionHand hand) {
        
        return stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                .map(handler -> IntStream.range(0, handler.getTanks())
                        .mapToObj(handler::getFluidInTank)
                        .<MutableComponent> map(it -> Component.literal(IFluidStack.of(it).getCommandString()))
                        .collect(Collectors.toSet()))
                .orElseGet(Set::of);
    }
    
    private <T extends Annotation> Stream<Type> fromScanData(
            final Type annotationType,
            final Consumer<PlatformMod> classProviderConsumer,
            final Predicate<Either<T, Map<String, Object>>> annotationFilter,
            final ModFileScanData data) {
        
        return data.getAnnotations()
                .stream()
                .filter(it -> annotationType.equals(it.annotationType()))
                .filter(it -> annotationFilter.test(Either.right(it.annotationData())))
                .peek(ignored -> data.getIModInfoData()
                        .stream()
                        .flatMap(it -> it.getMods().stream())
                        .map(it -> {
                            final Mod mod = new Mod(it.getModId(), it.getDisplayName(), it.getVersion().toString());
                            final IModFile file = it.getOwningFile().getFile();
                            return new ForgeMod(mod, file.getFilePath(), file.getFilePath());
                        })
                        .forEach(classProviderConsumer))
                .map(ModFileScanData.AnnotationData::clazz);
    }
    
    private static Class<?> getClassFromType(Type type) {
        
        try {
            return Class.forName(type.getClassName(), false, CraftTweakerCommon.class.getClassLoader());
        } catch(ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    @Override
    public CompoundTag getCustomData(Entity entity) {
        
        return entity.getPersistentData();
    }
    
    @Override
    public CompoundTag getPersistentData(ServerPlayer player) {
        
        return player.getPersistentData().getCompoundOrEmpty(ServerPlayer.PERSISTED_NBT_TAG);
    }
    
    @Override
    public boolean doesIngredientRequireTesting(Ingredient ingredient) {
        
        return !ingredient.isSimple();
    }
    
    @Override
    public IItemStack getRemainingItem(ItemStack stack) {
        
        final ItemStackTemplate remainder = stack.getItem().getCraftingRemainder(stack);
        return remainder == null ? IItemStack.empty() : IItemStack.of(remainder.create());
    }
    
    @Override
    public Ingredient getIngredientAny() {
        
        return CraftTweakerIngredients.Ingredients.any();
    }
    
    @Override
    public Ingredient getIngredientList(List<Ingredient> children) {
        
        return CraftTweakerIngredients.Ingredients.list(children);
    }
    
    @Override
    public Ingredient getCraftTweakerIngredient(IIngredient internal) {
        
        return CraftTweakerIngredients.Ingredients.crafttweaker(internal);
    }
    
    @Override
    public Ingredient getIItemStackIngredient(IItemStack internal) {
        
        return CraftTweakerIngredients.Ingredients.iitemstack(internal);
    }
    
    @Override
    public boolean isCustomIngredient(Ingredient ingredient) {
        
        return ingredient instanceof AbstractIngredient;
    }
    
    @Override
    public Stream<GameProfile> fakePlayers() {
        
        // Forge has no fake players of its own
        return Stream.empty();
    }
    
    @Override
    public boolean isFakePlayer(Player player) {
        
        // Forge has no class for fake players, but mods have to extend the server player to make one
        return player instanceof ServerPlayer && player.getClass() != ServerPlayer.class;
    }
    
    @Override
    public void sendReloadFeedback(MutableComponent message) {
        
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if(server != null) {
            server.getPlayerList().broadcastSystemMessage(message, false);
        } else {
            CraftTweakerCommon.logger().info(message.getString());
        }
    }
    
    @Override
    public void bindComponents(Item item, DataComponentMap components) {
        
        IPlatformHelper.super.bindComponents(item, components);
        // Forge remembers the components, and it lets mods add to them, which already happened
        ((AccessItemForge) item).crafttweaker$setBuiltComponents(components);
    }
    
}
