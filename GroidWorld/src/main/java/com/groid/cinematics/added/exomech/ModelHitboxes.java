/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.phys.AABB
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.NativeModelBindings;
import net.minecraft.world.phys.AABB;

public final class ModelHitboxes {
    public static AABB bounds(MechEntity mech, int part) {
        return NativeModelBindings.bounds(mech, part);
    }

    private ModelHitboxes() {
    }
}

