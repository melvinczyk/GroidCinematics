/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.network.FriendlyByteBuf
 *  net.minecraft.network.syncher.SynchedEntityData$DataValue
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.event.TickEvent$LevelTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.entity.EntityJoinLevelEvent
 *  net.minecraftforge.event.level.LevelEvent$Unload
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.network.PacketDistributor
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.ExoProjectileEntity;
import com.groid.cinematics.added.exomech.FarViewRules;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber(modid="groidcinematics")
public final class FarViewNetwork {
    private static final Map<ServerLevel, Set<Entity>> ENTITIES = new IdentityHashMap<ServerLevel, Set<Entity>>();

    public static boolean supported(Entity e) {
        return e instanceof MechEntity || e instanceof ExoProjectileEntity || e instanceof GeometryEffectEntity;
    }

    public static AABB bounds(Entity e) {
        AABB aABB;
        AABB box = e.getBoundingBox();
        if (e instanceof MechEntity) {
            MechEntity m = (MechEntity)e;
            for (int i = 0; i < m.partCount(); ++i) {
                box = box.minmax(m.part(i).getBoundingBox());
            }
            return box.inflate(16.0);
        }
        if (e instanceof ExoProjectileEntity) {
            ExoProjectileEntity p = (ExoProjectileEntity)e;
            if (p.beamEffect()) {
                return new AABB(p.beamStart(1.0f), p.beamEnd(1.0f)).inflate((double)Math.max(3.0f, p.warningRadius() * 3.0f));
            }
            if (p.kind() == 3) {
                box = box.minmax(new AABB(p.blastTarget(), p.blastTarget()).inflate((double)p.effectRange()));
            }
            if (p.groundEffect()) {
                box = box.minmax(box.move(0.0, (double)p.length(), 0.0));
            }
            if (p.kind() == 2 && p.linked() != null) {
                box = box.minmax(p.linked().getBoundingBox());
            }
            return box.inflate((double)Math.max(4.0f, Math.max(p.width(), p.effectRange())));
        }
        if (e instanceof GeometryEffectEntity) {
            GeometryEffectEntity f = (GeometryEffectEntity)e;
            aABB = box.inflate((double)f.size() * 3.2 + 2.0);
        } else {
            aABB = box;
        }
        return aABB;
    }

    public static boolean inRange(AABB box, double x, double y, double z) {
        return FarViewRules.inRange(FarViewRules.boxDistanceSquared(x, y, z, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        Level level = event.getLevel();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            if (FarViewNetwork.supported(event.getEntity())) {
                ENTITIES.computeIfAbsent(level2, k -> Collections.newSetFromMap(new IdentityHashMap())).add(event.getEntity());
            }
        }
    }

    @SubscribeEvent
    public static void unload(LevelEvent.Unload event) {
        LevelAccessor levelAccessor = event.getLevel();
        if (levelAccessor instanceof ServerLevel) {
            ServerLevel level = (ServerLevel)levelAccessor;
            ENTITIES.remove(level);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        ServerLevel level;
        Level level2;
        if (event.phase != TickEvent.Phase.END || !((level2 = event.level) instanceof ServerLevel) || (level = (ServerLevel)level2).getGameTime() % 2L != 0L) {
            return;
        }
        Set<Entity> tracked = ENTITIES.get(level);
        if (tracked == null) {
            return;
        }
        tracked.removeIf(Entity::isRemoved);
        IdentityHashMap<Entity, Snapshot> snapshots = new IdentityHashMap<Entity, Snapshot>();
        IdentityHashMap<Entity, AABB> boxes = new IdentityHashMap<Entity, AABB>();
        for (Entity e : tracked) {
            boxes.put(e, FarViewNetwork.bounds(e));
        }
        for (ServerPlayer player : level.players()) {
            ArrayList<Snapshot> visible = new ArrayList<Snapshot>();
            for (Entity e : tracked) {
                if (!FarViewNetwork.inRange((AABB)boxes.get(e), player.getX(), player.getY(), player.getZ())) continue;
                visible.add(snapshots.computeIfAbsent(e, Snapshot::capture));
            }
            int total = visible.size();
            for (int start = 0; start < Math.max(1, total); start += 32) {
                int end = Math.min(total, start + 32);
                SelectionNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Frame(level.dimension().location(), level.getGameTime(), start == 0, end == total, List.copyOf(visible.subList(start, end))));
            }
        }
        if (tracked.isEmpty()) {
            ENTITIES.remove(level);
        }
    }

    private FarViewNetwork() {
    }

    public record Snapshot(int id, UUID uuid, int kind, double x, double y, double z, float yaw, float pitch, float maximum, BlockPos arena, List<SynchedEntityData.DataValue<?>> data) {
        static Snapshot capture(Entity e) {
            BlockPos blockPos;
            float f;
            MechEntity m;
            List values = e.getEntityData().getNonDefaultValues();
            int n = e.getId();
            UUID uUID = e.getUUID();
            int n2 = e instanceof MechEntity ? 0 : (e instanceof ExoProjectileEntity ? 1 : 2);
            double d = e.getX();
            double d2 = e.getY();
            double d3 = e.getZ();
            float f2 = e.getYRot();
            float f3 = e.getXRot();
            if (e instanceof MechEntity) {
                m = (MechEntity)e;
                f = m.maxHealth();
            } else {
                f = 0.0f;
            }
            if (e instanceof MechEntity) {
                m = (MechEntity)e;
                blockPos = m.arena();
            } else {
                blockPos = BlockPos.ZERO;
            }
            return new Snapshot(n, uUID, n2, d, d2, d3, f2, f3, f, blockPos, values == null ? List.of() : List.copyOf(values));
        }

        void encode(FriendlyByteBuf b) {
            b.writeVarInt(this.id);
            b.writeUUID(this.uuid);
            b.writeByte(this.kind);
            b.writeDouble(this.x);
            b.writeDouble(this.y);
            b.writeDouble(this.z);
            b.writeFloat(this.yaw);
            b.writeFloat(this.pitch);
            b.writeFloat(this.maximum);
            b.writeBlockPos(this.arena);
            b.writeVarInt(this.data.size());
            for (SynchedEntityData.DataValue<?> value : this.data) {
                value.write(b);
            }
        }

        static Snapshot decode(FriendlyByteBuf b) {
            int id = b.readVarInt();
            UUID uuid = b.readUUID();
            short kind = b.readUnsignedByte();
            if (kind > 2) {
                throw new IllegalArgumentException("\u672a\u77e5\u8fdc\u666f\u5b9e\u4f53\u7c7b\u578b");
            }
            double x = b.readDouble();
            double y = b.readDouble();
            double z = b.readDouble();
            float yaw = b.readFloat();
            float pitch = b.readFloat();
            float maximum = b.readFloat();
            BlockPos arena = b.readBlockPos();
            int count = b.readVarInt();
            if (count < 0 || count > 255) {
                throw new IllegalArgumentException("\u8fdc\u666f\u6570\u636e\u6570\u91cf\u8d8a\u754c");
            }
            ArrayList<SynchedEntityData.DataValue<?>> values = new ArrayList<SynchedEntityData.DataValue<?>>(count);
            for (int i = 0; i < count; ++i) {
                values.add(SynchedEntityData.DataValue.read((FriendlyByteBuf)b, (int)b.readUnsignedByte()));
            }
            return new Snapshot(id, uuid, kind, x, y, z, yaw, pitch, maximum, arena, List.copyOf(values));
        }
    }

    public record Frame(ResourceLocation dimension, long sequence, boolean first, boolean last, List<Snapshot> entities) {
        public static void encode(Frame f, FriendlyByteBuf b) {
            b.writeResourceLocation(f.dimension);
            b.writeLong(f.sequence);
            b.writeBoolean(f.first);
            b.writeBoolean(f.last);
            b.writeVarInt(f.entities.size());
            for (Snapshot s : f.entities) {
                s.encode(b);
            }
        }

        public static Frame decode(FriendlyByteBuf b) {
            ResourceLocation dimension = b.readResourceLocation();
            long sequence = b.readLong();
            boolean first = b.readBoolean();
            boolean last = b.readBoolean();
            int count = b.readVarInt();
            if (count < 0 || count > 32) {
                throw new IllegalArgumentException("\u8fdc\u666f\u5206\u5305\u6570\u91cf\u8d8a\u754c");
            }
            ArrayList<Snapshot> entities = new ArrayList<Snapshot>(count);
            for (int i = 0; i < count; ++i) {
                entities.add(Snapshot.decode(b));
            }
            return new Frame(dimension, sequence, first, last, List.copyOf(entities));
        }
    }
}

