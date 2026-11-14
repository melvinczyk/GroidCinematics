/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.network.NetworkEvent$Context
 *  net.minecraftforge.network.NetworkRegistry
 *  net.minecraftforge.network.simple.SimpleChannel
 */
package com.groid.cinematics.added.bestiary.neo.neoforge.network.registration;

import com.groid.cinematics.added.bestiary.neo.ClientPlayer;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.handling.IPayloadContext;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.handling.IPayloadHandler;
import com.groid.cinematics.added.bestiary.v21.RegistryFriendlyByteBuf;
import com.groid.cinematics.added.bestiary.v21.codec.StreamCodec;
import com.groid.cinematics.added.bestiary.v21.custom.CustomPacketPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class PayloadRegistrar {
    public static final PayloadRegistrar INSTANCE = new PayloadRegistrar();
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel((ResourceLocation)new ResourceLocation("bestiary", "main"), () -> "1", v -> true, v -> true);
    private static final Map<ResourceLocation, Entry> BY_ID = new HashMap<ResourceLocation, Entry>();

    private PayloadRegistrar() {
    }

    private static void handle(Envelope msg, Supplier<NetworkEvent.Context> ctx) {
        final NetworkEvent.Context c = ctx.get();
        c.setPacketHandled(true);
        BY_ID.get(msg.payload().type().id()).handler().handle(msg.payload(), new IPayloadContext(){

            @Override
            public Player player() {
                return c.getSender() != null ? c.getSender() : ClientPlayer.get();
            }

            @Override
            public CompletableFuture<Void> enqueueWork(Runnable task) {
                return c.enqueueWork(task);
            }
        });
    }

    private <T extends CustomPacketPayload> PayloadRegistrar add(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        BY_ID.put(type.id(), new Entry((StreamCodec) codec, (IPayloadHandler) handler));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return this.add(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return this.add(type, codec, handler);
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        return this.add(type, codec, handler);
    }

    public PayloadRegistrar optional() {
        return this;
    }

    public PayloadRegistrar versioned(String version) {
        return this;
    }

    static {
        CHANNEL.registerMessage(0, Envelope.class, (msg, buf) -> {
            ResourceLocation id = msg.payload().type().id();
            buf.writeResourceLocation(id);
            BY_ID.get(id).codec().encode(RegistryFriendlyByteBuf.of(buf), msg.payload());
        }, buf -> {
            Entry e = BY_ID.get(buf.readResourceLocation());
            return new Envelope((CustomPacketPayload)e.codec().decode(RegistryFriendlyByteBuf.of(buf)));
        }, PayloadRegistrar::handle);
    }

    public record Envelope(CustomPacketPayload payload) {
    }

    private record Entry(StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> codec, IPayloadHandler<CustomPacketPayload> handler) {
    }
}

