package com.modpackresolve.workshop;

import com.modpackresolve.workshop.gui.HubScreen;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import lumien.custommainmenu.compat.Compat;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** The world in which recipes, loot, and menus are changed with the mouse. */
public final class Workshop {

    public static final Logger LOG = LogManager.getLogger("ChangeAndFix");
    /** Also how the title screen of Custom Main Menu finds the button, so it is not translated. */
    public static final String NAME = "Change & Fix 5-in-1";
    private static final String FOLDER = "change_and_fix_workshop";
    private static final String MARKER = "change_and_fix.txt";

    /** Folder of the workshop that is being created. */
    private static String creating;
    private static MinecraftServer seen;
    private static boolean workshop;
    private static boolean started;
    private static boolean applying;
    private static String status = "";
    private static List<String> errors = new ArrayList<>();

    private Workshop() {}

    /** From the title screen: opens the workshop world, and creates it the first time. */
    public static void enter(Screen parent) {
        if (WorkCompat.server() != null) {
            Compat.setScreen(new HubScreen(parent));
        } else if (WorkCompat.worldExists(FOLDER)) {
            creating = null;
            Compat.loadWorld(parent, FOLDER);
        } else {
            creating = FOLDER;
            WorkCompat.createWorld(parent, FOLDER, NAME);
        }
    }

    /** From the screen for new worlds; null when another game mode was chosen. */
    public static void creating(String folder) {
        creating = folder;
    }

    /** Once per client tick. */
    public static void tick() {
        if (!started) { // The mods may have changed since the scripts were written
            started = true;
            Changes.writeScripts();
        }
        MinecraftServer server = WorkCompat.server();
        if (server != seen && (server == null || WorkCompat.inGame())) {
            if (seen != null && workshop) Changes.writeScripts(); // nothing is lost when the world is left without applying
            seen = server;
            workshop = server != null && isWorkshop(server);
            status = "";
            errors = new ArrayList<>();
            WorkCompat.forgetTags();
            if (workshop) open = true;
        }
        if (open && WorkCompat.inGame() && WorkCompat.screen() == null) {
            open = false;
            Compat.setScreen(new HubScreen(null));
        }
    }

    private static boolean open;

    private static boolean isWorkshop(MinecraftServer server) {
        Path folder = WorkCompat.worldFolder(server);
        Path marker = folder.resolve(MARKER);
        if (creating != null && creating.equals(folder.getFileName().toString()) && !Files.exists(marker)) {
            try {
                Files.write(marker, "This file makes the world a Change & Fix 5-in-1 workshop. Delete it to get a normal world.\n".getBytes(StandardCharsets.UTF_8));
            } catch (IOException e) {
                LOG.error("Could not mark the workshop", e);
            }
            creating = null;
            return true;
        }
        creating = null;
        return Files.exists(marker);
    }

    /** True in the workshop world, where the pause menu gets a button. */
    public static boolean active() {
        return workshop && WorkCompat.server() != null;
    }

    public static boolean applying() {
        return applying;
    }

    public static String status() {
        return status;
    }

    public static List<String> errors() {
        return errors;
    }

    /** Writes the scripts and runs them. */
    public static void apply(Runnable done) {
        if (applying || WorkCompat.server() == null) return;
        applying = true;
        status = "changefix.applying";
        Changes.writeScripts();
        long start = size();
        WorkCompat.reload(error -> {
            applying = false;
            WorkCompat.forgetTags();
            errors = newErrors(start);
            if (error != null) {
                LOG.error("Could not apply the changes", error);
                errors.add(0, String.valueOf(error.getMessage()));
            }
            status = errors.isEmpty() ? "changefix.applied" : "changefix.applied_errors";
            done.run();
        });
    }

    private static long size() {
        try {
            return Files.size(WorkCompat.scriptLog());
        } catch (IOException e) {
            return 0;
        }
    }

    private static List<String> newErrors(long start) {
        List<String> found = new ArrayList<>();
        try (RandomAccessFile log = new RandomAccessFile(WorkCompat.scriptLog().toFile(), "r")) {
            if (log.length() < start) start = 0;
            log.seek(start);
            byte[] bytes = new byte[(int) Math.min(log.length() - start, 1 << 20)];
            log.readFully(bytes);
            for (String line : new String(bytes, StandardCharsets.UTF_8).split("\r?\n")) {
                if (line.contains("[ERROR]")) found.add(line.substring(line.indexOf("[ERROR]") + "[ERROR]".length()));
            }
        } catch (IOException e) {
            LOG.debug("No script log", e);
        }
        return found;
    }
}
