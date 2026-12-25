package com.blamejared.crafttweaker.impl.script;

import com.blamejared.crafttweaker.mixin.common.access.registry.AccessHolderSetNamed;
import net.minecraft.core.HolderSet;
import java.util.IdentityHashMap;
import java.util.Collections;
import java.util.Set;
import com.blamejared.crafttweaker.api.ingredient.IngredientItemsCache;
import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.tag.CraftTweakerTagRegistry;
import com.blamejared.crafttweaker.api.tag.TagLoadResult;
import com.blamejared.crafttweaker.api.util.GenericUtil;
import com.blamejared.crafttweaker.api.util.sequence.SequenceManager;
import com.blamejared.crafttweaker.api.zencode.scriptrun.IScriptRun;
import com.blamejared.crafttweaker.api.zencode.scriptrun.ScriptDiscoveryConfiguration;
import com.blamejared.crafttweaker.api.zencode.scriptrun.ScriptRunConfiguration;
import com.blamejared.crafttweaker.impl.recipe.RecipeMaps;
import com.blamejared.crafttweaker.platform.Services;
import com.blamejared.crafttweaker.platform.helper.IAccessibleServerElementsProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.world.item.crafting.RecipeManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Runs the scripts when the server resources are loaded, both when a server starts and when {@code /reload} is used.
 */
public final class ScriptReloader {
    
    private record RunPreparation(IScriptRun run, Path root, List<Path> scripts) {}
    
    /**
     * The tags of a registry, bound to the tag registry, together with what they were before the scripts were run.
     */
    private record TrackedTags<T>(Registry<T> registry, TagLoadResult<T> result, Map<ResourceLocation, List<Holder<T>>> before, Set<HolderSet.Named<T>> replaced) {
        
        static <T> TrackedTags<T> of(final Registry<T> registry, final TagLoadResult<T> result) {
            
            return new TrackedTags<>(registry, result, result.snapshot(), Collections.newSetFromMap(new IdentityHashMap<>()));
        }
        
        boolean changed() {
            
            return !this.before().equals(this.result().snapshot());
        }
        
        Registry.PendingTags<T> prepare() {
            
            return this.registry().prepareTagReload(this.result().toVanilla());
        }
        
        /**
         * Applies the changes. The game makes new tags when it does that, but ingredients that are already loaded keep
         * the old ones and look at their content, so the old ones are updated as well.
         */
        void apply() {
            
            this.registry().getTags().forEach(this.replaced()::add);
            this.prepare().apply();
            this.replaced().forEach(it -> {
                final List<Holder<?>> contents = new ArrayList<>();
                this.registry().get(it.key()).ifPresent(tag -> tag.forEach(contents::add));
                ((AccessHolderSetNamed) (Object) it).crafttweaker$bind(contents);
            });
            IngredientItemsCache.invalidate();
        }
        
    }
    
    private ScriptReloader() {}
    
    /**
     * Runs the scripts of the tag loader.
     *
     * @param pendingTags    The tags that were loaded, but that are not applied yet.
     * @param registryAccess The registries.
     *
     * @return The given tags, with the changes made by the scripts.
     */
    public static List<Registry.PendingTags<?>> runTagScripts(final List<Registry.PendingTags<?>> pendingTags, final RegistryAccess registryAccess) {
        
        final Map<ResourceKey<?>, Registry.PendingTags<?>> tagsByRegistry = new LinkedHashMap<>();
        pendingTags.forEach(it -> tagsByRegistry.put(it.key(), it));
        
        final List<TrackedTags<?>> tracked = track(registryAccess, tagsByRegistry);
        CraftTweakerTagRegistry.INSTANCE.bind(results(tracked), new CraftTweakerTagRegistry.BindContext(false));
        
        final IAccessibleServerElementsProvider asep = CraftTweakerAPI.getAccessibleElementsProvider().server();
        asep.registryAccess(registryAccess);
        try {
            CraftTweakerAPI.getScriptRunManager()
                    .createScriptRun(new ScriptRunConfiguration(
                            CraftTweakerConstants.TAGS_LOADER_NAME,
                            CraftTweakerConstants.RELOAD_LISTENER_SOURCE_ID, // TODO("Custom load source?")
                            ScriptRunConfiguration.RunKind.EXECUTE
                    ))
                    .execute();
        } catch(final Throwable e) {
            CraftTweakerCommon.logger().error("Unable to run tag scripts due to an error", e);
        }
        asep.registryAccess(null);
        
        tracked.stream()
                .filter(TrackedTags::changed)
                .forEach(it -> tagsByRegistry.put(it.registry().key(), it.prepare()));
        return tagsByRegistry.values()
                .stream()
                .<Registry.PendingTags<?>> map(it -> wrap(registryAccess, it))
                .toList();
    }
    
    private static <T> Registry.PendingTags<T> wrap(final RegistryAccess registryAccess, final Registry.PendingTags<T> pendingTags) {
        
        final Registry<T> registry = registryAccess.lookupOrThrow(GenericUtil.uncheck(pendingTags.key()));
        return new ScriptedPendingTags<>(registry, pendingTags);
    }
    
    /**
     * Runs the scripts of the default loader.
     */
    public static void runScripts(final ReloadableServerResources resources) {
        
        SequenceManager.clearSequences();
        
        final RegistryAccess registryAccess = (RegistryAccess) resources.fullRegistries().lookup();
        final IAccessibleServerElementsProvider asep = CraftTweakerAPI.getAccessibleElementsProvider().server();
        asep.resources(resources);
        asep.registryAccess(registryAccess);
        final List<TrackedTags<?>> tracked = track(registryAccess, Map.of());
        CraftTweakerTagRegistry.INSTANCE.bind(results(tracked));
        
        final RecipeManager manager = resources.getRecipeManager();
        RecipeMaps.makeMutable(manager);
        CraftTweakerAPI.getAccessibleElementsProvider().recipeManager(manager);
        
        Services.PLATFORM.sendReloadFeedback(Component.translatable("crafttweaker.reload.start"));
        final RunPreparation preparation = prepareRun();
        CraftTweakerTagRegistry.INSTANCE.changeListener(key -> tracked.stream()
                .filter(it -> it.registry().key().equals(key))
                .forEach(TrackedTags::apply));
        try {
            preparation.run().execute();
        } catch(final Throwable e) {
            CraftTweakerCommon.logger().error("Unable to execute script run", e);
            return;
        } finally {
            CraftTweakerTagRegistry.INSTANCE.changeListener(null);
            tracked.stream()
                    .filter(TrackedTags::changed)
                    .forEach(TrackedTags::apply);
        }
        ScriptSynchronizer.scripts(preparation.scripts().stream().map(it -> read(it, preparation.root())).toList());
        Services.PLATFORM.sendReloadFeedback(Component.translatable("crafttweaker.reload.complete"));
        if(!preparation.scripts().isEmpty() && preparation.run().specificRunInfo().displayBranding()) {
            displayPatreonBranding();
        }
    }
    
    private static List<TrackedTags<?>> track(final RegistryAccess registryAccess, final Map<ResourceKey<?>, Registry.PendingTags<?>> pendingTags) {
        
        final List<TrackedTags<?>> tracked = new ArrayList<>();
        registryAccess.registries().forEach(entry -> tracked.add(track(entry.value(), pendingTags.get(entry.key()))));
        return tracked;
    }
    
    private static <T> TrackedTags<T> track(final Registry<T> registry, final Registry.PendingTags<?> pendingTags) {
        
        if(pendingTags == null) {
            return TrackedTags.of(registry, TagLoadResult.of(registry));
        }
        return PendingTagContents.get(pendingTags)
                .map(it -> TrackedTags.of(registry, TagLoadResult.of(registry.key(), GenericUtil.uncheck(it))))
                .orElseGet(() -> TrackedTags.of(registry, TagLoadResult.of(registry)));
    }
    
    private static List<TagLoadResult<?>> results(final List<TrackedTags<?>> tracked) {
        
        final List<TagLoadResult<?>> results = new ArrayList<>();
        tracked.forEach(it -> results.add(it.result()));
        return results;
    }
    
    private static RunPreparation prepareRun() {
        
        class Retainer implements ScriptDiscoveryConfiguration.DiscoveryRetainer {
            
            Path root;
            List<Path> scripts;
            
            @Override
            public void retain(final Path root, final List<Path> discoveryResults) {
                
                this.root = root;
                this.scripts = discoveryResults;
            }
            
        }
        
        final Retainer retainer = new Retainer();
        final ScriptDiscoveryConfiguration discoveryConfiguration = new ScriptDiscoveryConfiguration(
                ScriptDiscoveryConfiguration.SuspiciousNamesBehavior.WARN,
                retainer
        );
        final ScriptRunConfiguration runConfiguration = new ScriptRunConfiguration(
                CraftTweakerConstants.DEFAULT_LOADER_NAME,
                CraftTweakerConstants.RELOAD_LISTENER_SOURCE_ID,
                ScriptRunConfiguration.RunKind.EXECUTE
        );
        final IScriptRun run = CraftTweakerAPI.getScriptRunManager()
                .createScriptRun(CraftTweakerAPI.getScriptsDirectory(), discoveryConfiguration, runConfiguration);
        return new RunPreparation(run, retainer.root, retainer.scripts);
    }
    
    private static SyncedScript read(final Path file, final Path root) {
        
        final String fileName = root.relativize(file).toString().replace('\\', '/');
        try {
            return new SyncedScript(fileName, String.join("\n", Files.readAllLines(file)));
        } catch(final IOException e) {
            CraftTweakerCommon.logger().info("Unable to read script file " + file, e);
            return new SyncedScript(fileName, "");
        }
    }
    
    private static void displayPatreonBranding() {
        
        final Collection<String> patronList = CraftTweakerCommon.getPatronList();
        if(patronList.isEmpty()) {
            return;
        }
        patronList.stream()
                .skip(ThreadLocalRandom.current().nextInt(patronList.size()))
                .findFirst()
                .ifPresent(name -> CraftTweakerCommon.logger()
                        .info("This reload was made possible by {} and more! Become a patron at https://patreon.com/jaredlll08?s=crtmod", name));
    }
    
}
