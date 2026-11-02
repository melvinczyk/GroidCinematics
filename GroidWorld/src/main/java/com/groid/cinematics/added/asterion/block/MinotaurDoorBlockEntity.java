package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.network.MazeShiftPayload;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlock;
import com.groid.cinematics.added.asterion.block.MinotaurDoorMotion;
import com.groid.cinematics.added.asterion.game.PlayerNotices;
import com.groid.cinematics.added.asterion.port.compat.GeometryCompat;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import com.groid.cinematics.added.asterion.port.compat.NbtCompat;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import com.groid.cinematics.added.asterion.port.legacy.network.ServerPlayNetworking;
import com.groid.cinematics.added.asterion.worldgen.ArenaDebris;
import com.groid.cinematics.added.asterion.worldgen.BossArenaEncounter;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import com.groid.cinematics.added.asterion.worldgen.WorldGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

public final class MinotaurDoorBlockEntity
extends BlockEntity
implements GeoBlockEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache((GeoAnimatable)this);
    private boolean unlocked;
    private boolean unlockedWithKey;
    private boolean breaching;
    private long motionStart;
    private float startAngle;
    private float targetAngle;
    private float previousDustAngle = Float.NaN;

    public MinotaurDoorBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.MINOTAUR_DOOR_BLOCK_ENTITY, pos, state);
    }

    public Direction facing() {
        return (Direction)this.getBlockState().getValue(MinotaurDoorBlock.FACING);
    }

    public boolean allowsArenaEntry() {
        return this.unlockedWithKey && !this.breaching && (Boolean)this.getBlockState().getValue((Property)MinotaurDoorBlock.OPEN) != false;
    }

    public float angle(float partialTick) {
        if (this.level == null) {
            return this.targetAngle;
        }
        float elapsed = (float)Math.max(0L, this.level.getGameTime() - this.motionStart) + partialTick;
        return this.breaching ? MinotaurDoorMotion.breachAngle(elapsed) : this.startAngle + (this.targetAngle - this.startAngle) * MinotaurDoorMotion.ease(elapsed / 72.0f);
    }

    public float movementRumble(float partialTick) {
        if (this.level == null || this.breaching) {
            return 0.0f;
        }
        float t = ((float)(this.level.getGameTime() - this.motionStart) + partialTick) / 72.0f;
        if (t <= 0.0f || t >= 1.0f) {
            return 0.0f;
        }
        float travel = Math.abs(this.targetAngle - this.startAngle) / MinotaurDoorMotion.OPEN_ANGLE;
        return (float)Math.sin((double)t * Math.PI) * Math.min(1.0f, travel);
    }

    public void interact(Player player, ItemStack held) {
        boolean insertedKey;
        if (this.level == null || this.breaching) {
            return;
        }
        if (this.level.dimension().equals(Asterion.ASTERION_LEVEL) && this.worldPosition.equals((Object)MinotaurArenaEntrances.door(MinotaurArenaEntrances.BOSS_ENTRANCE))) {
            return;
        }
        if (BossArenaEncounter.sealsDoor(this.level, this.worldPosition, this.facing())) {
            return;
        }
        if (false) {
            PlayerNotices.show(player, (Component)Component.translatable((String)"message.asterion.minotaur_door_locked"));
            this.level.playSound(null, this.worldPosition, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.5f, 0.6f);
            return;
        }
        boolean bl = insertedKey = held.is(Asterion.MINOTAUR_KEY) && !this.unlockedWithKey;
        if (insertedKey) {
            ServerPlayer serverPlayer;
            this.unlockedWithKey = true;
            this.unlocked = true;
            if (!player.isCreative()) {
                held.shrink(1);
                if (player instanceof ServerPlayer) {
                    serverPlayer = (ServerPlayer)player;
                    if (this.worldPosition.equals((Object)MinotaurArenaEntrances.door(MinotaurArenaEntrances.PLAYER_ENTRANCE))) {
                    }
                }
            }
            if (player instanceof ServerPlayer) {
                serverPlayer = (ServerPlayer)player;
                if (this.worldPosition.equals((Object)MinotaurArenaEntrances.door(MinotaurArenaEntrances.PLAYER_ENTRANCE))) {
                    WorldGenerator.requestBossArenaStart(serverPlayer);
                }
            }
            this.level.playSound(null, this.worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0f, 0.65f);
            this.sync();
        }
        if (!this.unlocked) {
            this.unlocked = true;
            this.level.playSound(null, this.worldPosition, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.0f, 0.65f);
        }
        if (this.targetAngle > 0.0f && this.occupied()) {
            return;
        }
        this.startAngle = this.angle(0.0f);
        this.targetAngle = this.targetAngle > 0.0f ? 0.0f : MinotaurDoorMotion.OPEN_ANGLE;
        this.motionStart = this.level.getGameTime();
        MinotaurDoorBlock.setOpen(this.level, this.worldPosition, this.facing(), true);
        this.sync();
    }

    private boolean occupied() {
        BlockPos b;
        BlockPos a = MinotaurDoorBlock.part(this.worldPosition, this.facing(), 0, 0);
        return !this.level.getEntities((Entity)null, GeometryCompat.fullBlocks(a, b = MinotaurDoorBlock.part(this.worldPosition, this.facing(), 6, 4)), e -> e.isAlive() && !e.isSpectator()).isEmpty();
    }

    public void closeForEncounter() {
        if (this.level == null || this.breaching || this.targetAngle == 0.0f) {
            return;
        }
        this.startAngle = this.angle(0.0f);
        this.targetAngle = 0.0f;
        this.motionStart = this.level.getGameTime();
        this.sync();
    }

    public void openAfterVictory() {
        if (this.level == null || this.level.isClientSide() || this.breaching) {
            return;
        }
        this.unlocked = true;
        this.startAngle = this.angle(0.0f);
        this.targetAngle = MinotaurDoorMotion.OPEN_ANGLE;
        this.motionStart = this.level.getGameTime();
        MinotaurDoorBlock.setOpen(this.level, this.worldPosition, this.facing(), true);
        this.sync();
    }

    public void beginBreach() {
        if (this.level == null || this.level.isClientSide() || this.breaching) {
            return;
        }
        this.breaching = true;
        this.motionStart = this.level.getGameTime();
        this.targetAngle = 0.0f;
        this.startAngle = 0.0f;
        MinotaurDoorBlock.setOpen(this.level, this.worldPosition, this.facing(), false);
        this.sync();
    }

    public void breakOff() {
        Level level = this.level;
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel server = (ServerLevel)level;
        Direction facing = this.facing();
        for (ServerPlayer player : server.players()) {
            if (!(player.distanceToSqr(Vec3.atCenterOf((Vec3i)this.worldPosition)) < 9216.0)) continue;
            if (!ServerPlayNetworking.canSend(player, MazeShiftPayload.TYPE)) continue;
            ServerPlayNetworking.send(player, new MazeShiftPayload(this.worldPosition, 64.0f, 1.8f, 22));
        }
        server.playSound(null, this.worldPosition, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.BLOCKS, 3.5f, 0.55f);
        server.playSound(null, this.worldPosition, Asterion.METAL_HIT, SoundSource.BLOCKS, 2.5f, 0.85f);
        Vec3 inward = Vec3.atLowerCornerOf((Vec3i)facing.getOpposite().getNormal());
        Vec3 across = Vec3.atLowerCornerOf((Vec3i)facing.getClockWise().getNormal());
        Vec3 smokeCenter = Vec3.atBottomCenterOf((Vec3i)this.worldPosition).add(inward.scale(1.15)).add(0.0, 3.2, 0.0);
        server.sendParticles((ParticleOptions)Asterion.DOOR_SMOKE, smokeCenter.x, smokeCenter.y, smokeCenter.z, 110, 3.8, 3.1, 2.2, 0.075);
        server.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, smokeCenter.x, smokeCenter.y - 1.2, smokeCenter.z, 55, 3.2, 2.1, 1.7, 0.12);
        for (int i = 0; i < 18; ++i) {
            double side = (server.getRandom().nextDouble() - 0.5) * 6.0;
            Vec3 fragment = Vec3.atBottomCenterOf((Vec3i)this.worldPosition).add(across.scale(side)).add(0.0, 0.5 + server.getRandom().nextDouble() * 4.5, 0.0);
            ArenaDebris.queue(server, fragment, inward.scale(0.45 + server.getRandom().nextDouble() * 0.65).add(across.scale(side * 0.07)).add(0.0, 0.25 + server.getRandom().nextDouble() * 0.4, 0.0));
        }
        MinotaurDoorBlock.removeDoor(this.level, this.worldPosition, facing);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MinotaurDoorBlockEntity door) {
        long elapsed = level.getGameTime() - door.motionStart;
        if (level.isClientSide()) {
            door.scrapeDust();
            return;
        }
        if (door.breaching) {
            if (elapsed == 14L || elapsed == 44L || elapsed == 78L) {
                level.playSound(null, pos, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.BLOCKS, 2.6f, 0.5f);
                if (level instanceof ServerLevel) {
                    ServerLevel server = (ServerLevel)level;
                    for (ServerPlayer viewer : server.players()) {
                        if (!(viewer.distanceToSqr(Vec3.atCenterOf((Vec3i)pos)) < 4096.0) || !ServerPlayNetworking.canSend(viewer, MazeShiftPayload.TYPE)) continue;
                        ServerPlayNetworking.send(viewer, new MazeShiftPayload(pos, 72.0f, elapsed == 78L ? 1.15f : (elapsed == 44L ? 0.72f : 0.48f), 16));
                    }
                    server.sendParticles((ParticleOptions)Asterion.DOOR_DUST, (double)pos.getX() + 0.5, (double)pos.getY() + 0.18, (double)pos.getZ() + 0.5, elapsed == 78L ? 54 : 30, 3.2, 0.18, 0.7, 0.055);
                    door.dropCeilingRubble(server, elapsed == 78L ? 42 : (elapsed == 44L ? 24 : 14));
                }
            }
            if (elapsed >= 112L) {
                door.breakOff();
            }
        } else if (((Boolean)state.getValue((Property)MinotaurDoorBlock.OPEN)).booleanValue() && door.targetAngle == 0.0f && elapsed >= 72L) {
            if (door.occupied()) {
                door.startAngle = 0.0f;
                door.targetAngle = MinotaurDoorMotion.OPEN_ANGLE;
                door.motionStart = level.getGameTime();
            } else {
                MinotaurDoorBlock.setOpen(level, pos, door.facing(), false);
            }
            door.sync();
        }
    }

    private void dropCeilingRubble(ServerLevel level, int count) {
        Direction acrossDirection = this.facing().getClockWise();
        Vec3 across = Vec3.atLowerCornerOf((Vec3i)acrossDirection.getNormal());
        Vec3 inward = Vec3.atLowerCornerOf((Vec3i)this.facing().getOpposite().getNormal());
        Vec3 ceiling = Vec3.atBottomCenterOf((Vec3i)this.worldPosition).add(0.0, 22.5, 0.0).add(inward.scale(2.0));
        for (int i = 0; i < count; ++i) {
            double side = (level.getRandom().nextDouble() - 0.5) * 9.0;
            Vec3 origin = ceiling.add(across.scale(side)).add(inward.scale(level.getRandom().nextDouble() * 4.0));
            ArenaDebris.queue(level, origin, new Vec3((level.getRandom().nextDouble() - 0.5) * 0.12, -0.32 - level.getRandom().nextDouble() * 0.28, (level.getRandom().nextDouble() - 0.5) * 0.12));
        }
        level.sendParticles((ParticleOptions)Asterion.RUMBLE_SMOKE, ceiling.x, ceiling.y, ceiling.z, count * 2, 4.5, 0.7, 3.0, 0.04);
    }

    private void scrapeDust() {
        long elapsed = this.level.getGameTime() - this.motionStart;
        if (this.breaching && elapsed >= 78L && elapsed < 112L) {
            Vec3 inward = Vec3.atLowerCornerOf((Vec3i)this.facing().getOpposite().getNormal());
            for (int i = 0; i < 3; ++i) {
                Vec3 point = Vec3.atBottomCenterOf((Vec3i)this.worldPosition).add(inward.scale(0.65)).add(Vec3.atLowerCornerOf((Vec3i)this.facing().getClockWise().getNormal()).scale((this.level.getRandom().nextDouble() - 0.5) * 6.0));
                this.level.addParticle((ParticleOptions)Asterion.DOOR_SMOKE, point.x, point.y + 0.25, point.z, inward.x * 0.04, 0.05 + this.level.getRandom().nextDouble() * 0.03, inward.z * 0.04);
            }
        }
        float current = this.angle(0.0f);
        float movement = Float.isFinite(this.previousDustAngle) ? Math.abs(current - this.previousDustAngle) : 0.0f;
        this.previousDustAngle = current;
        if (movement < 0.001f) {
            return;
        }
        int count = MathCompat.clamp((long)((int)(movement * 60.0f)), 1, 5);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 point = MinotaurDoorMotion.emitter(this.worldPosition, this.facing(), side, current);
            for (int i = 0; i < count; ++i) {
                this.level.addParticle((ParticleOptions)Asterion.DOOR_DUST, point.x + ((double)this.level.getRandom().nextFloat() - 0.5) * 0.24, point.y, point.z + ((double)this.level.getRandom().nextFloat() - 0.5) * 0.24, ((double)this.level.getRandom().nextFloat() - 0.5) * 0.045, 0.006, ((double)this.level.getRandom().nextFloat() - 0.5) * 0.045);
            }
        }
    }

    private void sync() {
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 2);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag out, HolderLookup.Provider registries) {
        super.saveAdditional(out, registries);
        out.putBoolean("unlocked", this.unlocked);
        out.putBoolean("breaching", this.breaching);
        out.putBoolean("unlockedWithKey", this.unlockedWithKey);
        out.putLong("motionStart", this.motionStart);
        out.putFloat("startAngle", this.startAngle);
        out.putFloat("targetAngle", this.targetAngle);
    }

    @Override
    protected void loadAdditional(CompoundTag in, HolderLookup.Provider registries) {
        super.loadAdditional(in, registries);
        this.unlocked = NbtCompat.getBoolean(in, "unlocked", false);
        this.breaching = NbtCompat.getBoolean(in, "breaching", false);
        this.unlockedWithKey = NbtCompat.getBoolean(in, "unlockedWithKey", false);
        this.motionStart = NbtCompat.getLong(in, "motionStart", 0L);
        this.startAngle = NbtCompat.getFloat(in, "startAngle", 0.0f);
        this.targetAngle = NbtCompat.getFloat(in, "targetAngle", 0.0f);
        this.previousDustAngle = Float.NaN;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveCustomOnly(registries);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((net.minecraft.world.level.block.entity.BlockEntity)this);
    }

    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
    }

    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}

