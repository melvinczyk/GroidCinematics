package com.groid.cinematics.added.abyssal.block.entity;

import com.groid.cinematics.added.abyssal.block.AbyssalSummoningAltarBlock;
import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import com.groid.cinematics.added.abyssal.init.BlockEntityInit;
import com.groid.cinematics.added.abyssal.init.EntityInit;
import com.groid.cinematics.added.abyssal.world.AbyssalRitualSite;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AbyssalSummoningAltarBlockEntity
extends BlockEntity {
    private static final double BOSS_CHECK_RADIUS = 96.0;
    private static final int RITUAL_CLEAR_HEIGHT = 30;
    private static final int RITUAL_COLUMNS_PER_TICK = 64;
    private int summoningTicks;
    private int cooldownTicks;
    private int ritualTotalTicks;
    private UUID summonerId;
    private AbyssalRitualSite activeRitualSite;
    private final List<RitualColumn> pendingRitualColumns = new ArrayList<RitualColumn>();
    private int pendingRitualColumnIndex;
    private boolean ritualDecorationsBuilt = true;

    public AbyssalSummoningAltarBlockEntity(BlockPos pos, BlockState blockState) {
        super((BlockEntityType)BlockEntityInit.ABYSSAL_SUMMONING_ALTAR.get(), pos, blockState);
    }

    public boolean tryStartSummoning(Player player, ItemStack catalyst) {
        if (this.level == null) {
            return false;
        }
        if (this.level.isClientSide()) {
            return true;
        }
        ServerLevel serverLevel = (ServerLevel)this.level;
        if (this.summoningTicks > 0) {
            player.displayClientMessage((Component)Component.translatable((String)"message.groidcinematics.abyssal.altar.already_summoning"), true);
            return false;
        }
        if (this.cooldownTicks > 0) {
            player.displayClientMessage((Component)Component.translatable((String)"message.groidcinematics.abyssal.altar.cooldown"), true);
            return false;
        }
        if (AbyssalSummoningAltarBlockEntity.hasNearbyBoss(serverLevel, this.worldPosition)) {
            player.displayClientMessage((Component)Component.translatable((String)"message.groidcinematics.abyssal.altar.boss_nearby"), true);
            return false;
        }
        if (((Boolean)AbyssalConfig.COMMON.altarConsumesCatalyst.get()).booleanValue() && !player.getAbilities().instabuild) {
            if (!catalyst.is(Items.ECHO_SHARD)) {
                player.displayClientMessage((Component)Component.translatable((String)"message.groidcinematics.abyssal.altar.needs_catalyst"), true);
                return false;
            }
            catalyst.shrink(1);
        }
        this.startRitualSiteGeneration(serverLevel);
        this.showRitualTitle(serverLevel, RitualTitleStage.OPENING);
        this.summonerId = player.getUUID();
        this.summoningTicks = this.ritualTotalTicks = this.calculateRitualDuration();
        this.setActive(true);
        this.setChanged();
        AbyssalEffects.play(serverLevel, Vec3.atCenterOf((Vec3i)this.worldPosition), SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.8f, 0.65f);
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbyssalSummoningAltarBlockEntity altar) {
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (altar.cooldownTicks > 0) {
            --altar.cooldownTicks;
            if (altar.cooldownTicks == 0) {
                altar.setChanged();
            }
        }
        if (altar.summoningTicks <= 0) {
            return;
        }
        altar.tickRitualSiteGeneration(serverLevel);
        if (serverLevel.getGameTime() % 20L == 0L) {
            altar.clearRitualDrops(serverLevel);
        }
        int totalTicks = Math.max(20, altar.ritualTotalTicks);
        int elapsed = totalTicks - altar.summoningTicks;
        Vec3 center = Vec3.atCenterOf((Vec3i)pos).add(0.0, 0.25, 0.0);
        altar.renderSummoning(serverLevel, center, elapsed, totalTicks);
        --altar.summoningTicks;
        if (altar.summoningTicks <= 0) {
            if (!altar.isRitualSiteGenerationComplete()) {
                altar.summoningTicks = 1;
                return;
            }
            altar.finishSummon(serverLevel);
        }
    }

    public void load(CompoundTag tag) {
        super.load(tag);
        this.summoningTicks = tag.getInt("SummoningTicks");
        this.cooldownTicks = tag.getInt("CooldownTicks");
        this.ritualTotalTicks = tag.getInt("RitualTotalTicks");
        if (this.ritualTotalTicks <= 0 && this.summoningTicks > 0) {
            this.ritualTotalTicks = this.summoningTicks;
        }
        this.summonerId = tag.hasUUID("Summoner") ? tag.getUUID("Summoner") : null;
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("SummoningTicks", this.summoningTicks);
        tag.putInt("CooldownTicks", this.cooldownTicks);
        tag.putInt("RitualTotalTicks", this.ritualTotalTicks);
        if (this.summonerId != null) {
            tag.putUUID("Summoner", this.summonerId);
        }
    }

    public void setRemoved() {
        Level level;
        if (this.activeRitualSite != null && (level = this.level) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            this.activeRitualSite.restore(serverLevel);
            this.activeRitualSite = null;
        }
        this.clearRitualGenerationState();
        super.setRemoved();
    }

    private void renderSummoning(ServerLevel serverLevel, Vec3 center, int elapsed, int totalTicks) {
        int sealTick;
        float progress = (float)elapsed / (float)Math.max(1, totalTicks);
        double ritualRadius = Math.max(60.0, (double)((Integer)AbyssalConfig.COMMON.altarRitualRadius.get()).intValue());
        double radius = 4.0 + (double)progress * (ritualRadius - 4.0);
        if (elapsed == 20) {
            AbyssalEffects.play(serverLevel, center, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.8f, 0.58f);
        }
        if (elapsed == 60) {
            AbyssalEffects.play(serverLevel, center, SoundEvents.WARDEN_HEARTBEAT, 2.4f, 0.6f);
        }
        if (elapsed == (sealTick = Math.max(40, totalTicks / 2))) {
            this.showRitualTitle(serverLevel, RitualTitleStage.SEAL);
            AbyssalEffects.play(serverLevel, center, SoundEvents.SCULK_CATALYST_BLOOM, 2.0f, 0.48f);
        }
        if (elapsed == Math.max(0, totalTicks - 20)) {
            AbyssalEffects.play(serverLevel, center, SoundEvents.ELDER_GUARDIAN_CURSE, 2.2f, 0.55f);
            this.applyRitualScreenPressure(serverLevel, 100, 1, 96.0);
        }
        if (AbyssalConfig.shouldEmitDetailParticle(serverLevel.getGameTime(), 2)) {
            AbyssalEffects.spawnInfectionCloud(serverLevel, center.add(0.0, 0.45, 0.0), 0.75 + (double)progress, 0.35);
        }
        if (AbyssalConfig.shouldEmitDetailParticle(serverLevel.getGameTime(), 4)) {
            int points = Math.min(84, Math.max(28, (int)Math.ceil(ritualRadius * 2.2)));
            for (int i = 0; i < points; ++i) {
                double angle = Math.PI * 2 * (double)i / (double)points - (double)progress * Math.PI * 3.0;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                AbyssalEffects.send(serverLevel, (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, center.y + 0.03, z, 1, 0.03, 0.01, 0.03, 0.0);
                if (i % 2 != 0) continue;
                AbyssalEffects.send(serverLevel, (ParticleOptions)ParticleTypes.SCULK_SOUL, x, center.y + 0.08, z, 1, 0.02, 0.02, 0.02, 0.0);
            }
        }
        if (elapsed % 10 == 0) {
            AbyssalEffects.send(serverLevel, (ParticleOptions)ParticleTypes.REVERSE_PORTAL, center.add(0.0, 1.0 + (double)progress * 0.8, 0.0), 12, 0.8, 0.5, 0.8, 0.06);
        }
    }

    private void finishSummon(ServerLevel serverLevel) {
        Vec3 spawnPos = Vec3.atCenterOf((Vec3i)this.worldPosition).add(0.0, 1.0, 0.0);
        TideSourcerEntity boss = (TideSourcerEntity)((EntityType)EntityInit.ABYSSAL_CORRUPTER.get()).create((Level)serverLevel);
        if (boss != null) {
            Player summoner;
            boss.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, serverLevel.random.nextFloat() * 360.0f, 0.0f);
            boss.setPersistenceRequired();
            boss.beginEntrance((Integer)AbyssalConfig.COMMON.entranceInvulnerableTicks.get());
            boss.claimSummoningRitual(this.activeRitualSite);
            this.activeRitualSite = null;
            this.clearRitualGenerationState();
            Player player = summoner = this.summonerId == null ? null : serverLevel.getPlayerByUUID(this.summonerId);
            if (summoner != null && summoner.isAlive()) {
                boss.setTarget((LivingEntity)summoner);
            }
            serverLevel.addFreshEntity((Entity)boss);
            this.clearRitualDrops(serverLevel);
            AbyssalEffects.spawnImpact(serverLevel, spawnPos, 1.6, 1.0);
            AbyssalEffects.play(serverLevel, spawnPos, SoundEvents.WARDEN_ROAR, 3.0f, 0.72f);
            this.showRitualTitle(serverLevel, RitualTitleStage.ARRIVAL);
        } else if (this.activeRitualSite != null) {
            this.activeRitualSite.restore(serverLevel);
            this.activeRitualSite = null;
            this.clearRitualGenerationState();
        }
        this.summoningTicks = 0;
        this.ritualTotalTicks = 0;
        this.cooldownTicks = Math.max(0, (Integer)AbyssalConfig.COMMON.altarCooldownTicks.get());
        this.summonerId = null;
        this.setActive(false);
        this.setChanged();
    }

    private void startRitualSiteGeneration(ServerLevel serverLevel) {
        int radius = Math.max(60, (Integer)AbyssalConfig.COMMON.altarRitualRadius.get());
        this.activeRitualSite = new AbyssalRitualSite(this.worldPosition, radius);
        this.clearRitualGenerationState();
        if (!((Boolean)AbyssalConfig.COMMON.allowTerrainChanges.get()).booleanValue() || !((Boolean)AbyssalConfig.COMMON.altarBuildsRitualSite.get()).booleanValue()) {
            this.ritualDecorationsBuilt = true;
            return;
        }
        double maxDistance = (double)radius + 0.35;
        double maxDistanceSquared = maxDistance * maxDistance;
        for (int offsetX = -radius; offsetX <= radius; ++offsetX) {
            for (int offsetZ = -radius; offsetZ <= radius; ++offsetZ) {
                double distanceSquared = offsetX * offsetX + offsetZ * offsetZ;
                if (!(distanceSquared <= maxDistanceSquared)) continue;
                this.pendingRitualColumns.add(new RitualColumn(offsetX, offsetZ, distanceSquared));
            }
        }
        this.pendingRitualColumns.sort(Comparator.comparingDouble(RitualColumn::distanceSquared));
        this.ritualDecorationsBuilt = this.pendingRitualColumns.isEmpty();
    }

    private int calculateRitualDuration() {
        int configuredTicks = Math.max(20, (Integer)AbyssalConfig.COMMON.altarSummonTicks.get());
        if (this.pendingRitualColumns.isEmpty()) {
            return configuredTicks;
        }
        int buildTicks = (int)Math.ceil((double)this.pendingRitualColumns.size() / 64.0);
        return Math.max(configuredTicks, buildTicks + 40);
    }

    private void tickRitualSiteGeneration(ServerLevel serverLevel) {
        if (this.activeRitualSite == null || this.pendingRitualColumns.isEmpty()) {
            return;
        }
        int radius = this.activeRitualSite.radius();
        int baseY = this.worldPosition.getY() - 1;
        int budget = 64;
        while (budget-- > 0 && this.pendingRitualColumnIndex < this.pendingRitualColumns.size()) {
            RitualColumn column = this.pendingRitualColumns.get(this.pendingRitualColumnIndex++);
            this.buildRitualColumn(serverLevel, this.activeRitualSite, column, radius, baseY);
        }
        if (this.pendingRitualColumnIndex >= this.pendingRitualColumns.size() && !this.ritualDecorationsBuilt) {
            this.buildRitualDecorations(serverLevel, this.activeRitualSite, radius);
            this.ritualDecorationsBuilt = true;
        }
    }

    private boolean isRitualSiteGenerationComplete() {
        return this.pendingRitualColumnIndex >= this.pendingRitualColumns.size() && this.ritualDecorationsBuilt;
    }

    private void clearRitualGenerationState() {
        this.pendingRitualColumns.clear();
        this.pendingRitualColumnIndex = 0;
        this.ritualDecorationsBuilt = true;
    }

    private void buildRitualColumn(ServerLevel serverLevel, AbyssalRitualSite ritualSite, RitualColumn column, int radius, int baseY) {
        BlockPos floorPos = new BlockPos(this.worldPosition.getX() + column.offsetX(), baseY, this.worldPosition.getZ() + column.offsetZ());
        if (this.canReplaceRitualFloor(serverLevel, floorPos)) {
            ritualSite.place(serverLevel, floorPos, this.ritualFloorState(column.offsetX(), column.offsetZ(), radius, column.distanceSquared()));
        }
        this.clearRitualColumn(serverLevel, ritualSite, column.offsetX(), column.offsetZ());
    }

    private void buildRitualDecorations(ServerLevel serverLevel, AbyssalRitualSite ritualSite, int radius) {
        int pillarOffset = Math.max(60, radius);
        int diagonalOffset = Math.max(42, (int)Math.round((double)radius * 0.7));
        this.buildCentralDais(serverLevel, ritualSite);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(diagonalOffset, 0, diagonalOffset), true);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(-diagonalOffset, 0, diagonalOffset), true);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(diagonalOffset, 0, -diagonalOffset), true);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(-diagonalOffset, 0, -diagonalOffset), true);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(pillarOffset, 0, 0), false);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(-pillarOffset, 0, 0), false);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(0, 0, pillarOffset), false);
        this.buildRitualPillar(serverLevel, ritualSite, this.worldPosition.offset(0, 0, -pillarOffset), false);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(pillarOffset, 0, 0), 4);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(-pillarOffset, 0, 0), 4);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(0, 0, pillarOffset), 4);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(0, 0, -pillarOffset), 4);
        this.buildInnerCrown(serverLevel, ritualSite, Math.max(10, radius / 2));
        Vec3 center = Vec3.atCenterOf((Vec3i)this.worldPosition);
        AbyssalEffects.spawnImpact(serverLevel, center, 6.0, 1.0);
        AbyssalEffects.spawnAftershock(serverLevel, center, (double)radius + 0.5);
        AbyssalEffects.play(serverLevel, center, SoundEvents.SCULK_CATALYST_BLOOM, 2.1f, 0.62f);
        AbyssalEffects.play(serverLevel, center, SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.5f, 0.42f);
        this.spawnRitualPillars(serverLevel, pillarOffset);
        this.spawnRitualPillars(serverLevel, diagonalOffset);
    }

    private void clearRitualColumn(ServerLevel serverLevel, AbyssalRitualSite ritualSite, int offsetX, int offsetZ) {
        int x = this.worldPosition.getX() + offsetX;
        int z = this.worldPosition.getZ() + offsetZ;
        for (int yOffset = 0; yOffset < 30; ++yOffset) {
            BlockState state;
            BlockPos pos = new BlockPos(x, this.worldPosition.getY() + yOffset, z);
            if (pos.equals((Object)this.worldPosition) || serverLevel.getBlockEntity(pos) != null || (state = serverLevel.getBlockState(pos)).isAir() || !(state.getDestroySpeed((BlockGetter)serverLevel, pos) >= 0.0f)) continue;
            ritualSite.place(serverLevel, pos, Blocks.AIR.defaultBlockState());
        }
    }

    private BlockState ritualFloorState(int offsetX, int offsetZ, int radius, double distanceSquared) {
        boolean majorLine;
        int absX = Math.abs(offsetX);
        int absZ = Math.abs(offsetZ);
        int noise = Math.floorMod(offsetX * 31 + offsetZ * 17 + this.worldPosition.getX() * 7 + this.worldPosition.getZ() * 11, 12);
        if (absX <= 2 && absZ <= 2) {
            return noise % 4 == 0 ? Blocks.SCULK.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        }
        boolean bl = majorLine = absX <= 1 || absZ <= 1 || Math.abs(absX - absZ) <= 1;
        if (majorLine && absX + absZ > 2) {
            return noise % 3 == 0 ? Blocks.SCULK.defaultBlockState() : Blocks.SOUL_SOIL.defaultBlockState();
        }
        if (absX == absZ && absX > 1 && noise % 2 == 0) {
            return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        }
        double innerEdge = Math.max(1, radius - 2);
        if (distanceSquared >= innerEdge * innerEdge) {
            return noise % 5 == 0 ? Blocks.REINFORCED_DEEPSLATE.defaultBlockState() : Blocks.DEEPSLATE_TILES.defaultBlockState();
        }
        if (noise == 0 || noise == 7) {
            return Blocks.SCULK.defaultBlockState();
        }
        return noise % 3 == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
    }

    private void buildCentralDais(ServerLevel serverLevel, AbyssalRitualSite ritualSite) {
        for (int offsetX = -3; offsetX <= 3; ++offsetX) {
            for (int offsetZ = -3; offsetZ <= 3; ++offsetZ) {
                int distance;
                if (offsetX == 0 && offsetZ == 0 || (distance = Math.abs(offsetX) + Math.abs(offsetZ)) > 4 || Math.abs(offsetX) != 3 && Math.abs(offsetZ) != 3 && distance > 2) continue;
                BlockState state = distance <= 2 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : Blocks.CHISELED_DEEPSLATE.defaultBlockState();
                this.placeDecoration(serverLevel, ritualSite, this.worldPosition.offset(offsetX, 0, offsetZ), state);
            }
        }
    }

    private void buildRitualPillar(ServerLevel serverLevel, AbyssalRitualSite ritualSite, BlockPos basePos, boolean tall) {
        int height = tall ? 9 : 7;
        for (int y = 0; y < height; ++y) {
            BlockState state = y == height - 1 ? Blocks.SCULK_CATALYST.defaultBlockState() : (y % 3 == 1 ? Blocks.CRYING_OBSIDIAN.defaultBlockState() : (y % 3 == 2 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.CHISELED_DEEPSLATE.defaultBlockState()));
            this.placeDecoration(serverLevel, ritualSite, basePos.above(y), state);
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (Math.floorMod(basePos.getX() + basePos.getZ() + direction.get2DDataValue(), 2) != 0) continue;
            this.placeDecoration(serverLevel, ritualSite, basePos.relative(direction), Blocks.CRACKED_DEEPSLATE_TILES.defaultBlockState());
            this.placeDecoration(serverLevel, ritualSite, basePos.relative(direction).above(), Blocks.SCULK.defaultBlockState());
            if (!tall) continue;
            this.placeDecoration(serverLevel, ritualSite, basePos.relative(direction).above(2), Blocks.CRYING_OBSIDIAN.defaultBlockState());
        }
    }

    private void buildRitualFang(ServerLevel serverLevel, AbyssalRitualSite ritualSite, BlockPos basePos, int height) {
        for (int y = 0; y < height; ++y) {
            BlockState state = y == height - 1 ? Blocks.SCULK.defaultBlockState() : (y % 2 == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : Blocks.CRYING_OBSIDIAN.defaultBlockState());
            this.placeDecoration(serverLevel, ritualSite, basePos.above(y), state);
        }
    }

    private void buildInnerCrown(ServerLevel serverLevel, AbyssalRitualSite ritualSite, int offset) {
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(offset, 0, offset), 3);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(-offset, 0, offset), 3);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(offset, 0, -offset), 3);
        this.buildRitualFang(serverLevel, ritualSite, this.worldPosition.offset(-offset, 0, -offset), 3);
    }

    private void spawnRitualPillars(ServerLevel serverLevel, int pillarOffset) {
        double y = (double)this.worldPosition.getY() + 0.2;
        AbyssalEffects.spawnRiftPillar(serverLevel, (double)(this.worldPosition.getX() + pillarOffset) + 0.5, y, (double)(this.worldPosition.getZ() + pillarOffset) + 0.5);
        AbyssalEffects.spawnRiftPillar(serverLevel, (double)(this.worldPosition.getX() - pillarOffset) + 0.5, y, (double)(this.worldPosition.getZ() + pillarOffset) + 0.5);
        AbyssalEffects.spawnRiftPillar(serverLevel, (double)(this.worldPosition.getX() + pillarOffset) + 0.5, y, (double)(this.worldPosition.getZ() - pillarOffset) + 0.5);
        AbyssalEffects.spawnRiftPillar(serverLevel, (double)(this.worldPosition.getX() - pillarOffset) + 0.5, y, (double)(this.worldPosition.getZ() - pillarOffset) + 0.5);
    }

    private void placeDecoration(ServerLevel serverLevel, AbyssalRitualSite ritualSite, BlockPos pos, BlockState state) {
        if (AbyssalSummoningAltarBlockEntity.canReplaceDecoration(serverLevel, pos)) {
            ritualSite.place(serverLevel, pos, state);
        }
    }

    private boolean canReplaceRitualFloor(ServerLevel serverLevel, BlockPos pos) {
        BlockState state = serverLevel.getBlockState(pos);
        return !pos.equals((Object)this.worldPosition) && serverLevel.getBlockEntity(pos) == null && state.getDestroySpeed((BlockGetter)serverLevel, pos) >= 0.0f;
    }

    private static boolean canReplaceDecoration(ServerLevel serverLevel, BlockPos pos) {
        BlockState state = serverLevel.getBlockState(pos);
        return serverLevel.getBlockEntity(pos) == null && (state.isAir() || state.canBeReplaced());
    }

    private void showRitualTitle(ServerLevel serverLevel, RitualTitleStage stage) {
        AABB area = new AABB(this.worldPosition).inflate(96.0, 48.0, 96.0);
        Component title = this.ritualTitleComponent(stage);
        Component subtitle = this.ritualSubtitleComponent(stage);
        int stayTicks = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> 90;
            case SEAL -> 70;
            case ARRIVAL -> 80;
        };
        int darknessTicks = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> 80;
            case SEAL -> 70;
            case ARRIVAL -> 120;
        };
        int darknessAmplifier = stage == RitualTitleStage.ARRIVAL ? 1 : 0;
        for (ServerPlayer player : serverLevel.getEntitiesOfClass(ServerPlayer.class, area, LivingEntity::isAlive)) {
            player.connection.send((Packet)new ClientboundSetTitlesAnimationPacket(8, stayTicks, 18));
            player.connection.send((Packet)new ClientboundSetTitleTextPacket(title));
            player.connection.send((Packet)new ClientboundSetSubtitleTextPacket(subtitle));
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, darknessTicks, darknessAmplifier, false, false, false));
        }
    }

    private Component ritualTitleComponent(RitualTitleStage stage) {
        String key = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> "title.groidcinematics.abyssal.ritual.opening.title";
            case SEAL -> "title.groidcinematics.abyssal.ritual.seal.title";
            case ARRIVAL -> "title.groidcinematics.abyssal.ritual.arrival.title";
        };
        ChatFormatting mainColor = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> ChatFormatting.DARK_AQUA;
            case SEAL -> ChatFormatting.DARK_PURPLE;
            case ARRIVAL -> ChatFormatting.RED;
        };
        ChatFormatting accentColor = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> ChatFormatting.AQUA;
            case SEAL -> ChatFormatting.LIGHT_PURPLE;
            case ARRIVAL -> ChatFormatting.DARK_RED;
        };
        return Component.literal((String)"<< ").withStyle(new ChatFormatting[]{accentColor, ChatFormatting.BOLD}).append((Component)Component.translatable((String)key).withStyle(new ChatFormatting[]{mainColor, ChatFormatting.BOLD})).append((Component)Component.literal((String)" >>").withStyle(new ChatFormatting[]{accentColor, ChatFormatting.BOLD}));
    }

    private Component ritualSubtitleComponent(RitualTitleStage stage) {
        String key = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> "title.groidcinematics.abyssal.ritual.opening.subtitle";
            case SEAL -> "title.groidcinematics.abyssal.ritual.seal.subtitle";
            case ARRIVAL -> "title.groidcinematics.abyssal.ritual.arrival.subtitle";
        };
        ChatFormatting color = switch (stage) {
            default -> throw new IncompatibleClassChangeError();
            case OPENING -> ChatFormatting.GRAY;
            case SEAL -> ChatFormatting.AQUA;
            case ARRIVAL -> ChatFormatting.GOLD;
        };
        return Component.translatable((String)key).withStyle(new ChatFormatting[]{color, ChatFormatting.ITALIC});
    }

    private void applyRitualScreenPressure(ServerLevel serverLevel, int duration, int amplifier, double radius) {
        AABB area = new AABB(this.worldPosition).inflate(radius, 48.0, radius);
        List<Player> players = serverLevel.getEntitiesOfClass(Player.class, area, LivingEntity::isAlive);
        for (Player player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, duration, amplifier, false, false, false));
        }
    }

    private void clearRitualDrops(ServerLevel serverLevel) {
        double radius = this.activeRitualSite == null ? 60.0 : (double)this.activeRitualSite.radius() + 2.0;
        double radiusSquared = radius * radius;
        AABB area = new AABB(this.worldPosition).inflate(radius, 38.0, radius);
        Vec3 center = Vec3.atCenterOf((Vec3i)this.worldPosition);
        for (ItemEntity itemEntity : serverLevel.getEntitiesOfClass(ItemEntity.class, area)) {
            if (!(AbyssalSummoningAltarBlockEntity.horizontalDistanceSquared(center, itemEntity.position()) <= radiusSquared)) continue;
            itemEntity.discard();
        }
        for (ExperienceOrb orb : serverLevel.getEntitiesOfClass(ExperienceOrb.class, area)) {
            if (!(AbyssalSummoningAltarBlockEntity.horizontalDistanceSquared(center, orb.position()) <= radiusSquared)) continue;
            orb.discard();
        }
    }

    private static double horizontalDistanceSquared(Vec3 center, Vec3 pos) {
        double dx = pos.x - center.x;
        double dz = pos.z - center.z;
        return dx * dx + dz * dz;
    }

    private void setActive(boolean active) {
        if (this.level == null) {
            return;
        }
        BlockState state = this.getBlockState();
        if (state.hasProperty((Property)AbyssalSummoningAltarBlock.ACTIVE) && (Boolean)state.getValue((Property)AbyssalSummoningAltarBlock.ACTIVE) != active) {
            this.level.setBlock(this.worldPosition, (BlockState)state.setValue((Property)AbyssalSummoningAltarBlock.ACTIVE, (Comparable)Boolean.valueOf(active)), 3);
        }
    }

    private static boolean hasNearbyBoss(ServerLevel serverLevel, BlockPos pos) {
        AABB area = new AABB(pos).inflate(96.0);
        return !serverLevel.getEntitiesOfClass(TideSourcerEntity.class, area, entity -> !entity.isClone && entity.isAlive()).isEmpty();
    }

    private static enum RitualTitleStage {
        OPENING,
        SEAL,
        ARRIVAL;

    }

    private record RitualColumn(int offsetX, int offsetZ, double distanceSquared) {
    }
}

