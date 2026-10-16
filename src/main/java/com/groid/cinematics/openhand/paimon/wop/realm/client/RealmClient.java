// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.realm.client;

import net.minecraft.world.phys.Vec3;

public final class RealmClient {
    private RealmClient() {}
    public static void prepareFrame() {}
    public static void realmFramePresented() {}
    public static Vec3 transitionAnchor() { return Vec3.ZERO; }
    public static Vec3 transitionAxis() { return new Vec3(0, 0, 1); }
    public static float passageClock() { return 0; }
    public static boolean active() { return false; }
    public static float age() { return 0; }
    public static double centerX() { return 0; }
    public static double centerZ() { return 0; }
    public static float ritualStrength() { return 0; }
    public static float veil() { return 0; }
}
