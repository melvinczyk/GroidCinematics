package com.groid.cinematics.added.devourer.network;

import com.groid.cinematics.added.devourer.client.DeathTauntController;
import com.groid.cinematics.added.devourer.client.overlay.BossQuoteOverlay;
import com.groid.cinematics.added.devourer.client.sound.DogBossMusic;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

public final class ClientboundBossQuotePacket {
    public static final byte MODE_SUMMON = 0;
    public static final byte MODE_TAUNT = 1;
    public static final byte MODE_IMPACT_TAUNT = 2;
    public static final byte MODE_DEATH_TAUNT = 3;
    public static final byte MODE_TITLE_CARD = 4;
    private final byte mode;
    private final String translationKey;

    public ClientboundBossQuotePacket() {
        this((byte)0, "");
    }

    public ClientboundBossQuotePacket(byte mode, String translationKey) {
        this.mode = mode;
        this.translationKey = translationKey;
    }

    public static void encode(ClientboundBossQuotePacket packet, FriendlyByteBuf buf) {
        buf.writeByte((int)packet.mode);
        buf.writeUtf(packet.translationKey);
    }

    public static ClientboundBossQuotePacket decode(FriendlyByteBuf buf) {
        return new ClientboundBossQuotePacket(buf.readByte(), buf.readUtf());
    }

    public static void handle(ClientboundBossQuotePacket packet, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> {
            if (packet.mode == 0) {
                BossQuoteOverlay.trigger();
            } else if (packet.mode == 4) {
                BossQuoteOverlay.triggerTitleCard();
            } else if (packet.mode == 3) {
                String text = Component.translatable((String)packet.translationKey).getString();
                BossQuoteOverlay.triggerDeathTaunt(text);
                DeathTauntController.arm();
                DogBossMusic.fadeOut();
            } else {
                BossQuoteOverlay.triggerTaunt(Component.translatable((String)packet.translationKey).getString(), packet.mode == 2, "dog.taunt.hp25".equals(packet.translationKey));
            }
        }));
        ctx.get().setPacketHandled(true);
    }
}

