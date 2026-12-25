package com.blamejared.crafttweaker.api.tag;

import net.minecraft.core.RegistryAccess;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker.api.tag.manager.ITagManager;
import com.blamejared.crafttweaker.api.tag.manager.TagManagerFactory;
import com.blamejared.crafttweaker.api.tag.manager.type.KnownTagManager;
import com.blamejared.crafttweaker.api.tag.manager.type.UnknownTagManager;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.api.util.InstantiationUtil;
import com.blamejared.crafttweaker.platform.Services;
import com.google.common.base.Suppliers;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.openzen.zencode.java.ZenCodeGlobals;
import org.openzen.zencode.java.ZenCodeType;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@ZenRegister(loaders = {CraftTweakerConstants.DEFAULT_LOADER_NAME, CraftTweakerConstants.TAGS_LOADER_NAME})
@ZenCodeType.Name("crafttweaker.api.tag.TagManager")
public final class CraftTweakerTagRegistry {
    
    private static final Supplier<Set<ResourceLocation>> SERVER_ONLY_FOLDERS = Suppliers.memoize(() -> Services.REGISTRY.serverOnlyRegistries()
            .stream()
            .map(CraftTweakerTagRegistry.INSTANCE::makeTagFolder)
            .map(ResourceLocation::tryParse)
            .filter(Objects::nonNull)
            .collect(Collectors.toSet()));
    
    public static final String GLOBAL_NAME = "tags";
    
    @ZenCodeGlobals.Global(GLOBAL_NAME)
    public static final CraftTweakerTagRegistry INSTANCE = new CraftTweakerTagRegistry();
    
    private CraftTweakerTagRegistry() {}
    
    private Consumer<ResourceKey<? extends Registry<?>>> changeListener = key -> {};
    
    private final Map<ResourceKey<? extends Registry<?>>, ITagManager<?>> registeredManagers = new HashMap<>();
    private final Set<ResourceKey<? extends Registry<?>>> knownManagers = new HashSet<>();
    private final Set<ResourceKey<? extends Registry<?>>> knownManagersView = Collections.unmodifiableSet(knownManagers);
    
    /**
     * Adds a new {@link ITagManager} to the registry.
     *
     * @param cls The class of the {@link ITagManager} to add.
     *
     * @return The {@link ITagManager} that was added.
     */
    public ITagManager<?> addManager(Class<? extends ITagManager<?>> cls) {
        
        ITagManager<?> manager = InstantiationUtil.getOrCreateInstance(cls);
        Objects.requireNonNull(manager, "Error while creating tag manager from class: '" + cls + "'! Make sure it has a default constructor or a public static INSTANCE field!");
        return addManager(manager);
    }
    
    /**
     * Adds a new {@link ITagManager} to the registry.
     *
     * @param manager The {@link ITagManager} to add.
     *
     * @return The {@link ITagManager} that was added.
     */
    public ITagManager<?> addManager(ITagManager<?> manager) {
        
        registeredManagers.put(manager.resourceKey(), manager);
        if(manager.getClass().equals(KnownTagManager.class)) {
            knownManagers.add(manager.resourceKey());
        }
        return manager;
    }
    
    /**
     * Gets all registered {@link ITagManager}'s
     *
     * @return All registered {@link ITagManager}'s
     */
    public Collection<ITagManager<?>> managers() {
        
        return Collections.unmodifiableCollection(registeredManagers.values());
    }
    
    /**
     * Gets all {@link KnownTagManager}'s
     *
     * @return All registered {@link KnownTagManager}
     */
    public Collection<ResourceKey<? extends Registry<?>>> knownManagers() {
        
        return knownManagersView;
    }
    
    /**
     * Finds a {@link  ITagManager} for the given {@link ResourceKey}
     *
     * @param key The key to find.
     *
     * @return An optional {@link ITagManager} if found, an empty optional otherwise.
     */
    public <T> Optional<ITagManager<?>> findManager(ResourceKey<? extends Registry<T>> key) {
        
        return Optional.ofNullable(registeredManagers.get(key));
    }
    
    /**
     * Finds a {@link  KnownTagManager} for the given {@link ResourceKey}
     *
     * @param key The key to find.
     *
     * @return An optional {@link KnownTagManager} if found, an empty optional otherwise.
     */
    public <T> Optional<KnownTagManager<T>> findKnownManager(ResourceKey<? extends Registry<T>> key) {
        
        return Optional.ofNullable(registeredManagers.get(key))
                .map(it -> it instanceof KnownTagManager ? (KnownTagManager<T>) it : null);
    }
    
    /**
     * Tries to get an {@link ITagManager} from the given tag folder.
     *
     * @param tagFolder The tag folder to get the manager of.
     *
     * @return An optional {@link ITagManager} if found, an empty optional otherwise.
     */
    public <T> Optional<? extends ITagManager<?>> tagManagerFromFolder(ResourceLocation tagFolder) {
        
        return this.registeredManagers.values()
                .stream()
                .filter(iTagManager -> tagFolder
                        .equals(ResourceLocation.tryParse(iTagManager.tagFolder())))
                .findFirst();
    }
    
    public boolean isServerOnly(ResourceLocation tagFolder) {
        
        return SERVER_ONLY_FOLDERS.get().contains(tagFolder);
    }
    
    /**
     * Checks if the given {@link ResourceKey} is a {@link KnownTagManager}
     *
     * @param key The key of the manager to look for.
     *
     * @return True if there is a {@link KnownTagManager} for the given key.
     */
    public boolean isKnownManager(ResourceKey<? extends Registry<?>> key) {
        
        return knownManagers.contains(key);
    }
    
    /**
     * Checks if the given tagFolder corresponds to a {@link KnownTagManager}
     *
     * @param tagFolder The tag folder of the manager to look for.
     *
     * @return True if there is a {@link KnownTagManager} for the given folder.
     */
    public boolean isKnownManager(ResourceLocation tagFolder) {
        
        return tagManagerFromFolder(tagFolder).map(manager -> isKnownManager(manager.resourceKey())).orElse(false);
    }
    
    /**
     * Gets the {@link ITagManager} corresponding to the given {@link ResourceKey}
     *
     * @param key The key to look for.
     *
     * @return The {@link ITagManager} for the given key.
     */
    public <T> ITagManager<?> tagManager(ResourceKey<? extends Registry<T>> key) {
        
        return findManager(key).orElseThrow(() -> new NoSuchElementException("No tag manager found for given key: " + key));
    }
    
    /**
     * Gets the {@link KnownTagManager} corresponding to the given {@link ResourceKey}
     *
     * @param key The key to look for.
     *
     * @return The {@link KnownTagManager} for the given key.
     */
    public <T> KnownTagManager<T> knownTagManager(ResourceKey<? extends Registry<T>> key) {
        
        return findKnownManager(key).orElseThrow(() -> new NoSuchElementException("No known tag manager found for given key: " + key));
    }
    
    /**
     * Gets the {@link ITagManager} corresponding to the given {@link ResourceLocation}
     *
     * @param registryLocation The location to look for.
     *
     * @return The {@link ITagManager} for the given location.
     */
    @ZenCodeType.Method
    public <T extends ITagManager<?>> T tagManager(ResourceLocation registryLocation) {
        
        return (T) findManager(ResourceKey.createRegistryKey(registryLocation)).orElseThrow(() -> new NoSuchElementException("No tag manager found for given location: " + registryLocation));
    }
    
    /**
     * Binds the tags that are currently in the given registries.
     */
    public void bind(RegistryAccess registryAccess) {
        
        List<TagLoadResult<?>> results = new ArrayList<>();
        registryAccess.registries().forEach(entry -> results.add(TagLoadResult.of(entry.value())));
        bind(results);
    }
    
    /**
     * Binds the given results to the registry.
     *
     * <p>Note: This will clear all registered managers.</p>
     *
     * @param results The results to bind.
     */
    public void bind(List<TagLoadResult<?>> results) {
        
        bind(results, new BindContext());
    }
    
    /**
     * Binds the given results to the registry.
     *
     * <p>Note: This will clear all registered managers.</p>
     *
     * @param results The results to bind.
     * @param context The bind context.
     */
    @SuppressWarnings("rawtypes")
    public void bind(List<TagLoadResult<?>> results, BindContext context) {
        
        this.registeredManagers.clear();
        this.knownManagers.clear();
        for(TagLoadResult loadResult : results) {
            Optional<? extends Class<?>> taggableElement = CraftTweakerAPI.getRegistry()
                    .getTaggableElementFor(loadResult.key());
            
            if(context.registerKnownManagers()) {
                TagManagerFactory taggableElementFactory = CraftTweakerAPI.getRegistry()
                        .getTaggableElementFactory(loadResult.key());
                taggableElement.ifPresentOrElse(it -> this.addManager(taggableElementFactory.apply(loadResult.key(), it))
                                .bind(loadResult),
                        () -> this.addManager(new UnknownTagManager(loadResult.key())).bind(loadResult));
            } else {
                this.addManager(new UnknownTagManager(loadResult.key())).bind(loadResult);
            }
            
        }
    }
    
    /**
     * Sets what is called after the tags of a registry were changed.
     *
     * @param listener Receives the key of the registry. Does nothing if it is null.
     */
    public void changeListener(@Nullable Consumer<ResourceKey<? extends Registry<?>>> listener) {
        
        this.changeListener = listener == null ? key -> {} : listener;
    }
    
    /**
     * Has to be called after the tags of a registry were changed, so that the game sees the change.
     */
    public void onTagsChanged(ResourceKey<? extends Registry<?>> key) {
        
        this.changeListener.accept(key);
    }
    
    public String makeTagFolder(ResourceKey<? extends Registry<?>> key) {
        
        String tagDir = Registries.tagsDirPath(key);
        
        // Modders would *really* need to go out of their way to use a different folder, if they do, that's on them
        if(tagDir.startsWith("tags/")) {
            tagDir = tagDir.substring("tags/".length());
        }
        return tagDir;
    }
    
    public record BindContext(boolean registerKnownManagers) {
        
        public BindContext() {
            
            this(true);
        }
        
    }
    
}
