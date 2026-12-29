/*
 * Copyright (c) 2026 mrleungstudent6-max
 *
 * MIT License, see META-INF/licenses/LICENSE-Red-Sandstone-Upper.txt
 */

package cozyhome;

import net.minecraft.resources.ResourceLocation;

public final class CozyNamespaces {

    private CozyNamespaces() {
    }

    /** Used in place of getNamespace() by code that looks for something of one mod. tools/merge_doors.py puts it into the doors. */
    public static String of(ResourceLocation id) {
        String namespace = id.getNamespace();
        return CozyIds.origin(namespace, id.getPath());
    }
}
