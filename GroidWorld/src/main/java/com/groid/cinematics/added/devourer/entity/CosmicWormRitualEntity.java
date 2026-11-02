package com.groid.cinematics.added.devourer.entity;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.SkyRip;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.network.ClientboundPhase2Packet;
import com.groid.cinematics.added.devourer.network.DogNetwork;
import com.groid.cinematics.added.devourer.registry.ModEntities;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

public class CosmicWormRitualEntity
extends Entity {
    private static final int FLOAT_TICKS = 110;
    private static final int VANISH_AT = 110;
    private boolean vanished = false;
    private static final int[] STAGE_TICKS = new int[]{140, 160, 200, 260, 300};
    private static final int RIP_AT = 360;
    private static final int HOLE_OPEN_TICKS = 30;
    private static final int HOLE_HOLD_TICKS = 20;
    private static final int HEAD_SPAWN_AT = 410;
    private static final double SPAWN_HEIGHT = 90.0;
    private static final double SPAWN_OFFSET = 40.0;
    private static final double ITEM_FLOAT_HEIGHT = 4.5;
    private static final long TIME_SLEW_STEP = 120L;
    private static final EntityDataAccessor<Float> DATA_FLOAT = SynchedEntityData.defineId(CosmicWormRitualEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_STAGE = SynchedEntityData.defineId(CosmicWormRitualEntity.class, (EntityDataSerializer)EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_HOLE = SynchedEntityData.defineId(CosmicWormRitualEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private double summonerX;
    private double summonerY;
    private double summonerZ;
    private boolean headSpawned = false;

    public CosmicWormRitualEntity(EntityType<? extends CosmicWormRitualEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void setSummoner(Vec3 pos) {
        this.summonerX = pos.x;
        this.summonerY = pos.y;
        this.summonerZ = pos.z;
        this.setPos(pos.x, pos.y, pos.z);
    }

    protected void defineSynchedData() {
        this.entityData.define(DATA_FLOAT, Float.valueOf(0.0f));
        this.entityData.define(DATA_STAGE, 0);
        this.entityData.define(DATA_HOLE, Float.valueOf(0.0f));
    }

    public float getFloatProgress() {
        return ((Float)this.entityData.get(DATA_FLOAT)).floatValue();
    }

    public int getCrackStage() {
        return (Integer)this.entityData.get(DATA_STAGE);
    }

    public float getHoleProgress() {
        return ((Float)this.entityData.get(DATA_HOLE)).floatValue();
    }

    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        ServerLevel level = (ServerLevel)this.level();
        int t = this.tickCount;
        this.entityData.set(DATA_FLOAT, Float.valueOf(Mth.clamp((float)((float)t / 110.0f), (float)0.0f, (float)1.0f)));
        if (t >= 110 && !this.vanished) {
            this.vanished = true;
            Vec3 itemPos = new Vec3(this.summonerX, this.summonerY + 4.5, this.summonerZ);
            this.broadcast((byte)15, itemPos);
            level.playSound(null, BlockPos.containing((Position)itemPos), (SoundEvent)ModSounds.RIFT_TELEPORT.get(), SoundSource.HOSTILE, 6.0f, 1.3f);
        }
        for (int s = 0; s < STAGE_TICKS.length; ++s) {
            if (t != STAGE_TICKS[s]) continue;
            this.entityData.set(DATA_STAGE, (s + 1));
            level.playSound(null, this.blockPosition(), (SoundEvent)(s == STAGE_TICKS.length - 1 ? ModSounds.RIFT_BREAK : ModSounds.RIFT_CRACK).get(), SoundSource.HOSTILE, 8.0f + (float)s, 1.15f - (float)s * 0.08f);
        }
        if (t >= STAGE_TICKS[0] && t <= STAGE_TICKS[STAGE_TICKS.length - 1]) {
            CosmicWormRitualEntity.stepTowardSummonTime(level);
        }
        if (t >= 360 && t < 410) {
            this.entityData.set(DATA_HOLE, Float.valueOf(Mth.clamp((float)((float)(t - 360) / 30.0f), (float)0.0f, (float)1.0f)));
            if (t == 360) {
                this.broadcast((byte)16, this.position());
                level.playSound(null, this.blockPosition(), (SoundEvent)ModSounds.RIFT_OPEN.get(), SoundSource.HOSTILE, 12.0f, 0.9f);
            }
        }
        if (t >= 410 && !this.headSpawned) {
            this.spawnHead(level);
            this.headSpawned = true;
            this.discard();
        }
    }

    private void spawnHead(ServerLevel level) {
        DevourerHeadEntity head = (DevourerHeadEntity)((EntityType)ModEntities.HEAD.get()).create((Level)level);
        if (head == null) {
            return;
        }
        Vec3 toRip = SkyRip.direction();
        double distance = 90.0 / toRip.y;
        double spawnX = this.summonerX + toRip.x * distance;
        double spawnZ = this.summonerZ + toRip.z * distance;
        Vec3 dive = new Vec3(this.summonerX - spawnX, -90.0, this.summonerZ - spawnZ).normalize();
        float yRot = (float)(Math.atan2(dive.z, dive.x) * 57.29577951308232) - 90.0f;
        float xRot = (float)(-(Math.atan2(dive.y, dive.horizontalDistance()) * 57.29577951308232));
        head.moveTo(spawnX, this.summonerY + 90.0, spawnZ, yRot, xRot);
        level.addFreshEntity((Entity)head);
    }

    private static void stepTowardSummonTime(ServerLevel level) {
        long next;
        long current;
        long day;
        if (!((Boolean)DogConfig.COMMON.shiftTimeOnSummon.get()).booleanValue()) {
            return;
        }
        long target = ((Integer)DogConfig.COMMON.summonTimeOfDay.get()).intValue();
        long diff = target - (day = Math.floorMod(current = level.getDayTime(), 24000L));
        if (diff > 12000L) {
            diff -= 24000L;
        } else if (diff < -12000L) {
            diff += 24000L;
        }
        if (diff == 0L) {
            return;
        }
        long step = (long)Math.signum(diff) * Math.min(Math.abs(diff), 120L);
        for (next = current + step; next < 0L; next += 24000L) {
        }
        level.setDayTime(next);
    }

    private void broadcast(byte stage, Vec3 pos) {
        ClientboundPhase2Packet packet = new ClientboundPhase2Packet(stage, pos.x, pos.y, pos.z);
        for (ServerPlayer player : ((ServerLevel)this.level()).players()) {
            if (!(player.distanceToSqr((Entity)this) < 65536.0)) continue;
            DogNetwork.sendToPlayer(player, packet);
        }
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket((Entity)this);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return true;
    }
}

