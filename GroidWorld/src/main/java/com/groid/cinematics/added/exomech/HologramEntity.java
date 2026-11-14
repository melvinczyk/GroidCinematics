/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.network.NetworkHooks
 */
package com.groid.cinematics.added.exomech;

import com.groid.cinematics.added.exomech.ArenaService;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.MechEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public final class HologramEntity
extends Entity {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(HologramEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> START = SynchedEntityData.defineId(HologramEntity.class, (EntityDataSerializer)EntityDataSerializers.LONG);
    private static final EntityDataAccessor<BlockPos> TERMINAL = SynchedEntityData.defineId(HologramEntity.class, (EntityDataSerializer)EntityDataSerializers.BLOCK_POS);
    private UUID owner;
    private int remaining = 1200;
    private boolean selected;
    private float targetYaw;
    private int turnTicks;

    public HologramEntity(EntityType<? extends HologramEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    protected void defineSynchedData() {
        this.entityData.define(KIND, 0);
        this.entityData.define(START, 0L);
        this.entityData.define(TERMINAL, BlockPos.ZERO);
    }

    public int kind() {
        return (Integer)this.entityData.get(KIND);
    }

    public int age() {
        return (int)Math.max(0L, Math.min(2400L, this.level().getGameTime() - (Long)this.entityData.get(START)));
    }

    public BlockPos terminal() {
        return (BlockPos)this.entityData.get(TERMINAL);
    }

    public int first() {
        return this.kind() == 1 ? 2 : (this.kind() == 2 ? 0 : 1);
    }

    public EntityDimensions getDimensions(Pose pose) {
        return this.kind() == 0 ? EntityDimensions.fixed((float)1.8f, (float)2.9f) : EntityDimensions.fixed((float)1.3f, (float)1.25f);
    }

    public float getPickRadius() {
        return 0.12f;
    }

    private static InteractionResult fail(ServerPlayer player, String reason) {
        return InteractionResult.FAIL;
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (KIND.equals(key)) {
            this.refreshDimensions();
        }
    }

    public boolean isPickable() {
        return this.age() >= 35 && !this.selected;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean canChangeDimensions() {
        return false;
    }

    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        this.setPos(x, y, z);
        this.targetYaw = yaw;
        this.turnTicks = Math.max(1, Math.min(20, steps + 6));
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 4096.0;
    }

    public InteractionResult interactAt(Player player, Vec3 point, InteractionHand hand) {
        return this.interact(player, hand);
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!this.level().isClientSide && player instanceof ServerPlayer) {
            BlockPos pos;
            ServerPlayer sp = (ServerPlayer)player;
            if (!sp.isAlive() || sp.isSpectator()) {
                return InteractionResult.FAIL;
            }
            if (this.selected) {
                return HologramEntity.fail(sp, "busy");
            }
            if (this.age() < 35) {
                return HologramEntity.fail(sp, "hologram_loading");
            }
            if (sp.distanceToSqr((Entity)this) > 49.0 || this.getBoundingBox().distanceToSqr(sp.getEyePosition()) > 36.0 || !sp.hasLineOfSight((Entity)this)) {
                return HologramEntity.fail(sp, "hologram_reach");
            }
            if (this.owner == null || !this.owner.equals(sp.getUUID())) {
                return InteractionResult.FAIL;
            }
            if (this.kind() == 0) {
                return InteractionResult.CONSUME;
            }
            ServerLevel level = sp.serverLevel();
            if (!(level.hasChunkAt(pos = this.terminal()) && level.getBlockState(pos).is((Block)GeneratedMod.RELAY.get()) && level.getWorldBorder().isWithinBounds(pos))) {
                return HologramEntity.fail(sp, "hologram_expired");
            }
            if (!level.mayInteract((Player)sp, pos)) {
                return HologramEntity.fail(sp, "protected");
            }
            if (ArenaService.begin(level, pos, sp, this.first())) {
                for (HologramEntity e : HologramEntity.session(level, pos)) {
                    e.selected = true;
                    if (e.kind() != 0) {
                        e.discard();
                        continue;
                    }
                    e.remaining = 165;
                }
                level.playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)GeneratedMod.PROJECTION_CONFIRM.get(), SoundSource.BLOCKS, 0.85f, 1.0f);
            }
        }
        return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.yRotO = this.getYRot();
            if (this.turnTicks > 0) {
                this.setYRot(this.getYRot() + Mth.wrapDegrees((float)(this.targetYaw - this.getYRot())) / (float)this.turnTicks);
                --this.turnTicks;
            }
            return;
        }
        Level level = this.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            if (--this.remaining <= 0 || !level2.getBlockState(this.terminal()).is((Block)GeneratedMod.RELAY.get())) {
                this.discard();
                return;
            }
            if (this.tickCount % 20 == 0) {
                ServerPlayer player;
                ServerPlayer serverPlayer = player = this.owner == null ? null : level2.getServer().getPlayerList().getPlayer(this.owner);
                if (player == null || player.level() != level2 || !player.isAlive() || player.isSpectator() || player.distanceToSqr((Entity)this) > 2304.0) {
                    this.discard();
                    return;
                }
                if (this.kind() == 0) {
                    Vec3 delta = player.position().subtract(this.position());
                    this.setYRot((float)Math.toDegrees(Math.atan2(-delta.x, delta.z)));
                }
            }
        }
    }

    private static List<HologramEntity> session(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(HologramEntity.class, new AABB(pos).inflate(20.0), e -> e.terminal().equals(pos));
    }

    public static boolean closeOwned(ServerLevel level, BlockPos pos, ServerPlayer player) {
        List<HologramEntity> list = HologramEntity.session(level, pos).stream().filter(e -> player.getUUID().equals(e.owner) || player.hasPermissions(2)).toList();
        list.forEach(Entity::discard);
        return !list.isEmpty();
    }

    public static boolean open(ServerLevel level, BlockPos pos, ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) {
            return false;
        }
        if (!level.mayInteract((Player)player, pos)) {
            HologramEntity.fail(player, "protected");
            return false;
        }
        if (!level.getEntitiesOfClass(MechEntity.class, new AABB(pos).inflate(75.0)).isEmpty()) {
            return false;
        }
        List<HologramEntity> previous = HologramEntity.session(level, pos);
        if (previous.stream().anyMatch(e -> e.owner != null && !e.owner.equals(player.getUUID()))) {
            return false;
        }
        if (previous.size() == 4 && previous.stream().allMatch(e -> player.getUUID().equals(e.owner)) && previous.stream().filter(e -> e.kind() != 0).allMatch(e -> player.distanceToSqr((Entity)e) < 36.0)) {
            previous.forEach(e -> {
                e.remaining = 1200;
            });
            return true;
        }
        long now = level.getGameTime();
        CompoundTag data = player.getPersistentData();
        if (data.contains("ExoProjectionTime") && now - data.getLong("ExoProjectionTime") >= 0L && now - data.getLong("ExoProjectionTime") < 20L) {
            HologramEntity.fail(player, "hologram_loading");
            return false;
        }
        Vec3 forward = new Vec3(player.getLookAngle().x, 0.0, player.getLookAngle().z).normalize();
        if (forward.lengthSqr() < 0.1) {
            forward = new Vec3(0.0, 0.0, 1.0);
        }
        Vec3[] choices = null;
        for (int attempt = 0; attempt < 8 && choices == null; ++attempt) {
            double angle = (double)attempt * Math.PI / 4.0;
            double co = Math.cos(angle);
            double si = Math.sin(angle);
            Vec3 dir = new Vec3(forward.x * co - forward.z * si, 0.0, forward.x * si + forward.z * co);
            Vec3 right = new Vec3(-dir.z, 0.0, dir.x);
            Vec3 middle = player.position().add(dir.scale(2.25)).add(0.0, 0.8, 0.0);
            Vec3[] test = new Vec3[]{middle.add(right.scale(-1.5)), middle, middle.add(right.scale(1.5))};
            boolean clear = true;
            for (Vec3 point : test) {
                BlockPos cell = BlockPos.containing((Position)point);
                AABB box = new AABB(point.x - 0.65, point.y, point.z - 0.65, point.x + 0.65, point.y + 1.25, point.z + 0.65);
                if (level.hasChunkAt(cell) && level.getWorldBorder().isWithinBounds(cell) && level.noCollision(box) && !box.intersects(new AABB(pos).inflate(1.0, 4.0, 1.0))) continue;
                clear = false;
                break;
            }
            if (!clear) continue;
            choices = test;
        }
        if (choices == null) {
            return false;
        }
        Vec3 npc = Vec3.atBottomCenterOf((Vec3i)pos).add(0.0, 1.02, 0.0);
        if (!level.noCollision(new AABB(npc.x - 0.9, npc.y, npc.z - 0.9, npc.x + 0.9, npc.y + 2.9, npc.z + 0.9))) {
            return false;
        }
        level.getEntitiesOfClass(HologramEntity.class, player.getBoundingBox().inflate(64.0), e -> player.getUUID().equals(e.owner)).forEach(Entity::discard);
        ArrayList<HologramEntity> spawned = new ArrayList<HologramEntity>();
        for (int kind = 0; kind < 4; ++kind) {
            HologramEntity e2 = (HologramEntity)((EntityType)GeneratedMod.HOLOGRAM.get()).create((Level)level);
            if (e2 == null) {
                spawned.forEach(Entity::discard);
                HologramEntity.fail(player, "spawn_failed");
                return false;
            }
            e2.owner = player.getUUID();
            e2.entityData.set(KIND, kind);
            e2.entityData.set(START, now);
            e2.entityData.set(TERMINAL, pos.immutable());
            e2.refreshDimensions();
            Vec3 at = kind == 0 ? npc : choices[kind - 1];
            Vec3 delta = player.position().subtract(at);
            e2.moveTo(at.x, at.y, at.z, (float)Math.toDegrees(Math.atan2(-delta.x, delta.z)), 0.0f);
            if (!level.addFreshEntity((Entity)e2)) {
                spawned.forEach(Entity::discard);
                HologramEntity.fail(player, "spawn_failed");
                return false;
            }
            spawned.add(e2);
        }
        data.putLong("ExoProjectionTime", now);
        level.playSound(null, pos, (SoundEvent)GeneratedMod.PROJECTION_OPEN.get(), SoundSource.BLOCKS, 0.9f, 1.0f);
        return true;
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.remaining = 1;
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }
}

