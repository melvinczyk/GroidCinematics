// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.realm;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class RealmController {
    private RealmController() {}
    public static boolean locked(PaimonEntity boss) { return false; }
    public static boolean preventPrematureDeath(PaimonEntity boss, DamageSource source) { return false; }
    /** GROID: the hook his tick asks before any of his fight runs; here it holds him for our scenes (PaimonScenes). */
    public static boolean tick(PaimonEntity boss) {
        if (boss.held <= 0) return false;
        boss.held--;
        if (boss.heldAt != null) boss.setPos(boss.heldAt);
        boss.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        boss.getNavigation().stop();
        return true;
    }
    public static ServerPlayer combatTarget(PaimonEntity boss) { return null; }
    public static boolean completeDeath(PaimonEntity boss, DamageSource source) { return false; }
}
