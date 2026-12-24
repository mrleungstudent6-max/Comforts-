package com.blamejared.crafttweaker.impl.script;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.MappedRegistry;
import com.blamejared.crafttweaker.CraftTweakerCommon;
import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.CraftTweakerConstants;
import com.blamejared.crafttweaker.api.tag.CraftTweakerTagRegistry;
import com.blamejared.crafttweaker.api.util.sequence.SequenceManager;
import com.blamejared.crafttweaker.api.util.sequence.SequenceType;
import com.blamejared.crafttweaker.api.zencode.scriptrun.ScriptRunConfiguration;
import com.blamejared.crafttweaker.impl.recipe.RecipeMaps;
import com.blamejared.crafttweaker.impl.script.recipefs.RecipeFileSystemProvider;
import com.blamejared.crafttweaker.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeManager;

import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Runs the scripts of a remote server on the client.
 */
public final class ClientScriptLoader {
    
    private ClientScriptLoader() {}
    
    public static void load(final List<SyncedScript> scripts) {
        
        SequenceManager.clearSequences(SequenceType.CLIENT_THREAD_LEVEL);
        if(Services.CLIENT.isSingleplayer()) {
            // The integrated server already ran them in this process
            return;
        }
        final ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if(connection == null || scripts.isEmpty()) {
            return;
        }
        
        final RegistryAccess registryAccess = connection.registryAccess();
        CraftTweakerAPI.getAccessibleElementsProvider().client().registryAccess(registryAccess);
        CraftTweakerTagRegistry.INSTANCE.bind(registryAccess);
        
        // The client does not know the recipes of the server, recipe actions are run on an empty manager
        final RecipeManager manager = emptyRecipeManager();
        RecipeMaps.makeMutable(manager);
        CraftTweakerAPI.getAccessibleElementsProvider().recipeManager(manager);
        
        final ScriptRunConfiguration configuration = new ScriptRunConfiguration(
                CraftTweakerConstants.DEFAULT_LOADER_NAME,
                CraftTweakerConstants.CLIENT_RECIPES_UPDATED_SOURCE_ID,
                ScriptRunConfiguration.RunKind.EXECUTE
        );
        try {
            execute(scripts, configuration);
        } catch(final Throwable e) {
            CraftTweakerCommon.logger().error("Unable to execute script run", e);
        }
    }
    
    private static void execute(final List<SyncedScript> scripts, final ScriptRunConfiguration configuration) throws Throwable {
        
        final URI uri = new URI(RecipeFileSystemProvider.SCHEME + ":" + RecipeFileSystemProvider.FILE_SYSTEM_NAME);
        final Map<String, ?> env = Map.of("recipes", scripts);
        try(final FileSystem fs = FileSystems.newFileSystem(uri, env)) {
            final Path root = fs.getRootDirectories().iterator().next();
            CraftTweakerAPI.getScriptRunManager().createScriptRun(root, configuration).execute();
        }
    }
    
    /**
     * Recipes are not sent to clients, so scripts work on a manager that starts empty.
     */
    private static RecipeManager emptyRecipeManager() {
        
        return new RecipeManager(new RegistryAccess.ImmutableRegistryAccess(List.of(new MappedRegistry<>(Registries.RECIPE, Lifecycle.stable()).freeze())));
    }
    
}
