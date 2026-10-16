// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.realm;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class RealmController {
    private RealmController() {}
    public static boolean locked(PaimonEntity boss) { return false; }
    public static boolean preventPrematureDeath(PaimonEntity boss, DamageSource source) { return false; }
    public static boolean tick(PaimonEntity boss) { return false; }
    public static ServerPlayer combatTarget(PaimonEntity boss) { return null; }
    public static boolean completeDeath(PaimonEntity boss, DamageSource source) { return false; }
}
