// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.spy;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;

public final class SpyQuest {
    private SpyQuest() {}
    public static void onMercyChosen(PaimonEntity boss, ServerPlayer player, boolean spare) {}
    public static void onFinalDeath(PaimonEntity boss, DamageSource source) {}
}
