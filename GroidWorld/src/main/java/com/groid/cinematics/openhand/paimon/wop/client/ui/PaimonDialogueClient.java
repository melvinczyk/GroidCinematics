// GROID: a stand-in for the part of "Wrath of Paimon" we do not take (the Fallen Realm, the castle quests, the dialogue): everything here does nothing.
package com.groid.cinematics.openhand.paimon.wop.client.ui;

import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonDialogueS2C;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

public final class PaimonDialogueClient {
    private PaimonDialogueClient() {}
    public static void accept(PaimonDialogueS2C packet) {}
    public static void tick() {}
    public static void worldBubble(PaimonEntity boss, PoseStack poses, MultiBufferSource buffers) {}
    public static void clear() {}
}
