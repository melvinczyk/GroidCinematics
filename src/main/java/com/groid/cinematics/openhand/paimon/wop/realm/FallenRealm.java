// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.realm;

import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class FallenRealm {
    private FallenRealm() {}
    public static boolean contains(Level level) { return false; }
    public static Vec3 center(Vec3 point) { return point; }
    public static Vec3 ground(Vec3 wanted) { return wanted; }
}
