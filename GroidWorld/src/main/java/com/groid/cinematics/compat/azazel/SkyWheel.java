package com.groid.cinematics.compat.azazel;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.wisp.ApexGate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * The Chariot's wheel in the Nether sky (docs/AGE_OF_THE_OPEN_HAND.md §4): over the nearest Nether Mansion a great red wheel turns, its hub showing how many
 * Apex bosses still stand between this player and the door. Gone once the Chariot has fallen. The server tells each player in the Nether where (searched at most
 * once a minute per player, and only within 800 blocks) and the count; the client draws it ({@code client/SkyWheelRenderer}).
 */
public final class SkyWheel {
    private static final ResourceLocation MANSION = new ResourceLocation("netherman", "mansion_nether");
    private static final Map<UUID, BlockPos> FOUND = new HashMap<>();
    private static final Map<UUID, Long> LOOKED = new HashMap<>();
    /** Where each player last searched: the search blocks the server thread (a minute in a world without a Mansion near), so a failed one is not repeated until they have moved far or ten minutes have passed. */
    private static final Map<UUID, BlockPos> LOOKED_AT = new HashMap<>();
    /** Dev ({@code /groid azazel wheel <n>}): a wheel shown to this player wherever they are in the Nether, in place of the Mansion's. */
    private static final Map<UUID, Show> FORCED = new HashMap<>();

    public static void force(ServerPlayer p, Show s) {
        FORCED.put(p.getUUID(), s);
        CineNetwork.send(p, s);
    }

    private SkyWheel() {}

    /** {@code anywhere}: dev only, shown in any dimension (the real wheel is the Nether's). */
    public record Show(boolean on, int x, int z, int left, boolean anywhere) {
        public void encode(FriendlyByteBuf b) {
            b.writeBoolean(on);
            b.writeInt(x);
            b.writeInt(z);
            b.writeVarInt(left);
            b.writeBoolean(anywhere);
        }

        public static Show decode(FriendlyByteBuf b) {
            return new Show(b.readBoolean(), b.readInt(), b.readInt(), b.readVarInt(), b.readBoolean());
        }

        public void handle(Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.compat.azazel.client.SkyWheelRenderer.set(this)));
            ctx.get().setPacketHandled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p) || p.tickCount % 100 != 0) return;
        boolean on = CineConfig.SKY_WHEEL.get() && p.level().dimension() == Level.NETHER && !AzazelLedger.has(p.getServer(), AzazelLedger.CHARIOT_DEAD);
        Show forced = FORCED.get(p.getUUID());
        if (forced != null) {
            CineNetwork.send(p, forced);
            return;
        }
        BlockPos at = on ? mansion(p) : null;
        CineNetwork.send(p, at == null ? new Show(false, 0, 0, 0, false) : new Show(true, at.getX(), at.getZ(), ApexGate.apexLeft(p), false));
    }

    private static BlockPos mansion(ServerPlayer p) {
        long now = p.level().getGameTime();
        BlockPos known = FOUND.get(p.getUUID());
        if (known != null && known.distSqr(p.blockPosition()) < 900 * 900) return known;
        BlockPos lastAt = LOOKED_AT.get(p.getUUID());
        long since = now - LOOKED.getOrDefault(p.getUUID(), -100000L);
        if (since < 1200 || since < 12000 && lastAt != null && lastAt.distSqr(p.blockPosition()) < 800 * 800) return known;
        LOOKED.put(p.getUUID(), now);
        LOOKED_AT.put(p.getUUID(), p.blockPosition());
        ServerLevel l = p.serverLevel();
        var holder = l.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, MANSION));
        if (holder.isEmpty()) return null;
        var found = l.getChunkSource().getGenerator().findNearestMapStructure(l, HolderSet.direct(holder.get()), p.blockPosition(), 50, false);
        BlockPos at = found == null ? null : found.getFirst();
        if (at != null) FOUND.put(p.getUUID(), at);
        return at;
    }
}
