package com.modpackresolve.workshop;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.util.Arrays;
import net.minecraft.world.level.GameType;

/** The game mode "Change & Fix 5-in-1" on the screen for new worlds: creative, and the world is a workshop. */
public final class WorkshopMode {

    /** One more value of an enum that only Minecraft itself can see; null until the screen was open. */
    private static Object mode;

    private WorkshopMode() {}

    public static boolean is(Object value) {
        return mode != null && mode == value;
    }

    public static Object[] with(Object[] modes) {
        try {
            if (mode == null) mode = create(((Enum<?>) modes[0]).getDeclaringClass());
        } catch (Throwable e) { // new worlds are more important
            Workshop.LOG.error("Could not add the game mode", e);
            return modes;
        }
        Object[] all = Arrays.copyOf(modes, modes.length + 1);
        all[modes.length] = mode;
        return all;
    }

    private static Object create(Class<?> type) throws Throwable {
        for (Constructor<?> constructor : type.getDeclaredConstructors()) {
            if (!Arrays.equals(constructor.getParameterTypes(), new Class<?>[] {String.class, int.class, String.class, GameType.class})) continue;
            constructor.setAccessible(true);
            return MethodHandles.lookup().unreflectConstructor(constructor).invokeWithArguments("CHANGE_FIX", type.getEnumConstants().length, "change_fix", GameType.CREATIVE);
        }
        throw new NoSuchMethodException("constructor of " + type);
    }
}
