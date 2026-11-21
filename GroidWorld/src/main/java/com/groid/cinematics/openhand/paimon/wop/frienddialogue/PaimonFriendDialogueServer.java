// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.frienddialogue;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerPlayer;

public final class PaimonFriendDialogueServer {
    private PaimonFriendDialogueServer() {}
    public static boolean open(PaimonEntity boss, ServerPlayer player) { return false; }
}
