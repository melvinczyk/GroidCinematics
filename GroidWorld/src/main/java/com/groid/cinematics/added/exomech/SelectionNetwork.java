/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.fml.DistExecutor
 *  net.minecraftforge.network.NetworkDirection
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.PacketDistributor
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.DialogueRules;
import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.HologramEntity;
import com.groid.cinematics.added.exomech.HologramSelection;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.StormNetwork;
import com.groid.cinematics.added.exomech.client.BossAtmosphere;
import com.groid.cinematics.added.exomech.client.DraedonDialogue;
import com.groid.cinematics.added.exomech.client.FarViewClient;
import com.groid.cinematics.added.exomech.client.HitFeedback;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public final class SelectionNetwork {
    private static final String VERSION = "7";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)GeneratedMod.id("selection"), () -> "7", "7"::equals, "7"::equals);

    public static void dialogue(ServerPlayer player, UUID encounter, int event) {
        if (encounter != null && DialogueRules.valid(event)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Dialogue(encounter, event));
        }
    }

    public static void register() {
        CHANNEL.messageBuilder(StormNetwork.Burst.class, 4, NetworkDirection.PLAY_TO_CLIENT).encoder(StormNetwork.Burst::encode).decoder(StormNetwork.Burst::decode).consumerMainThread((message, context) -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> BossAtmosphere.accept(message))).add();
        CHANNEL.messageBuilder(Select.class, 3, NetworkDirection.PLAY_TO_SERVER).encoder(Select::encode).decoder(Select::decode).consumerMainThread((message, context) -> {
            ServerPlayer player = ((NetworkEvent.Context)context.get()).getSender();
            if (player == null) {
                return;
            }
            long now = player.level().getGameTime();
            CompoundTag data = player.getPersistentData();
            if (data.contains("ExoSelectTime") && now >= data.getLong("ExoSelectTime") && now - data.getLong("ExoSelectTime") < 4L) {
                return;
            }
            data.putLong("ExoSelectTime", now);
            HologramEntity target = HologramSelection.target((Player)player);
            if (target != null && target.getId() == message.entity()) {
                target.interact((Player)player, InteractionHand.MAIN_HAND);
            }
        }).add();
        CHANNEL.messageBuilder(FarViewNetwork.Frame.class, 2, NetworkDirection.PLAY_TO_CLIENT).encoder(FarViewNetwork.Frame::encode).decoder(FarViewNetwork.Frame::decode).consumerMainThread((message, context) -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> FarViewClient.accept(message))).add();
        CHANNEL.messageBuilder(Dialogue.class, 1, NetworkDirection.PLAY_TO_CLIENT).encoder(Dialogue::encode).decoder(Dialogue::decode).consumerMainThread((message, context) -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> DraedonDialogue.accept(message))).add();
        CHANNEL.messageBuilder(Hit.class, 0, NetworkDirection.PLAY_TO_CLIENT).encoder(Hit::encode).decoder(Hit::decode).consumerMainThread((message, context) -> DistExecutor.unsafeRunWhenOn((Dist)Dist.CLIENT, () -> () -> HitFeedback.accept(message))).add();
    }

    public static void hit(ServerPlayer player, MechEntity mech, float damage, boolean absorbed) {
        if (Float.isFinite(damage) && damage > 0.0f) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Hit(mech.getId(), mech.variant(), damage, absorbed));
        }
    }

    private SelectionNetwork() {
    }

    public record Dialogue(UUID encounter, int event) {
        static void encode(Dialogue m, FriendlyByteBuf b) {
            b.writeUUID(m.encounter);
            b.writeVarInt(m.event);
        }

        static Dialogue decode(FriendlyByteBuf b) {
            return new Dialogue(b.readUUID(), b.readVarInt());
        }
    }

    public record Select(int entity) {
        static void encode(Select m, FriendlyByteBuf b) {
            b.writeVarInt(m.entity);
        }

        static Select decode(FriendlyByteBuf b) {
            return new Select(b.readVarInt());
        }
    }

    public record Hit(int entity, int variant, float amount, boolean absorbed) {
        static void encode(Hit m, FriendlyByteBuf b) {
            b.writeVarInt(m.entity);
            b.writeVarInt(m.variant);
            b.writeFloat(m.amount);
            b.writeBoolean(m.absorbed);
        }

        static Hit decode(FriendlyByteBuf b) {
            return new Hit(b.readVarInt(), b.readVarInt(), b.readFloat(), b.readBoolean());
        }
    }
}

