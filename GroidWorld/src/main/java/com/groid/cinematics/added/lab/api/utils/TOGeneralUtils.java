/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.gametechbc.spelllib.item.TreasurePouchItem
 *  com.groid.cinematics.added.lab.iron.Utils
 *  it.unimi.dsi.fastutil.objects.ObjectArrayList
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.GlobalPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket
 *  net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.stats.Stats
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.Entity$RemovalReason
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.TamableAnimal
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.GameRules
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.gameevent.GameEvent
 *  net.minecraft.world.level.storage.loot.LootParams
 *  net.minecraft.world.level.storage.loot.LootParams$Builder
 *  net.minecraft.world.level.storage.loot.LootTable
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
 *  net.minecraft.world.level.storage.loot.parameters.LootContextParams
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.entity.PartEntity
 *  net.minecraftforge.event.ForgeEventFactory
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.api.utils;

import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.iron.Utils;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.ForgeEventFactory;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TOGeneralUtils {
    private static final Random RANDOM = new Random();

    public static List<MutableComponent> getWetEffectTooltip(int amplifier) {
        float lightningShred = (float)(amplifier + 1) * 5.0f;
        float iceShred = (float)(amplifier + 1) * 5.0f;
        return List.of(Component.translatable((String)"ui.traveloptics.applies_wet_amp", (Object[])new Object[]{amplifier}), Component.translatable((String)"ui.traveloptics.lightning_shred", (Object[])new Object[]{Utils.stringTruncation((double)lightningShred, (int)2)}), Component.translatable((String)"ui.traveloptics.ice_shred", (Object[])new Object[]{Utils.stringTruncation((double)iceShred, (int)2)}));
    }

    public static List<MutableComponent> buildAquaSpellInfo(@Nullable Integer wetAmp, boolean includeFooter, MutableComponent ... coreStats) {
        ArrayList<MutableComponent> tooltip = new ArrayList<MutableComponent>(List.of(coreStats));
        if (wetAmp != null) {
            tooltip.addAll(TOGeneralUtils.getWetEffectTooltip(wetAmp));
        }
        if (includeFooter) {
            tooltip.add(Component.literal((String)"\u00a79T.O Magic 'n Extras"));
        }
        return tooltip;
    }

    public static List<MutableComponent> getRangedWetEffectTooltip(int minAmp, int maxAmp) {
        float minLightningShred = (float)(minAmp + 1) * 5.0f;
        float maxLightningShred = (float)(maxAmp + 1) * 5.0f;
        float minIceShred = (float)(minAmp + 1) * 5.0f;
        float maxIceShred = (float)(maxAmp + 1) * 5.0f;
        return List.of(Component.translatable((String)"ui.traveloptics.applies_wet_amp_range", (Object[])new Object[]{minAmp, maxAmp}), Component.translatable((String)"ui.traveloptics.lightning_shred_range", (Object[])new Object[]{Utils.stringTruncation((double)minLightningShred, (int)2), Utils.stringTruncation((double)maxLightningShred, (int)2)}), Component.translatable((String)"ui.traveloptics.ice_shred_range", (Object[])new Object[]{Utils.stringTruncation((double)minIceShred, (int)2), Utils.stringTruncation((double)maxIceShred, (int)2)}));
    }

    public static List<MutableComponent> buildAquaSpellInfoRanged(int minWetAmp, int maxWetAmp, boolean includeFooter, MutableComponent ... coreStats) {
        ArrayList<MutableComponent> tooltip = new ArrayList<MutableComponent>(List.of(coreStats));
        tooltip.addAll(TOGeneralUtils.getRangedWetEffectTooltip(minWetAmp, maxWetAmp));
        if (includeFooter) {
            tooltip.add(Component.literal((String)"\u00a79T.O Magic 'n Extras"));
        }
        return tooltip;
    }

    public static List<MutableComponent> buildSummonInfo(List<EntityType<?>> entityTypes, boolean isChanceBasedSummon, MutableComponent ... coreStats) {
        return TOGeneralUtils.buildSummonInfo(entityTypes, isChanceBasedSummon, null, coreStats);
    }

    public static List<MutableComponent> buildSummonInfo(List<EntityType<?>> entityTypes, boolean isChanceBasedSummon, @Nullable Integer summonCount, MutableComponent ... coreStats) {
        ArrayList<MutableComponent> tooltip = new ArrayList<MutableComponent>();
        if (!entityTypes.isEmpty()) {
            List<String> entityNames = entityTypes.stream().map(entityType -> Component.translatable((String)entityType.getDescriptionId()).getString()).toList();
            MutableComponent header = isChanceBasedSummon ? Component.translatable((String)"ui.traveloptics.chance_to_summon") : Component.translatable((String)"ui.traveloptics.summon_indicator");
            MutableComponent summonLine = header.append(String.join((CharSequence)", ", entityNames));
            if (summonCount != null) {
                summonLine = summonLine.append((Component)Component.literal((String)" [").append(summonCount.toString()).append("]"));
            }
            tooltip.add(summonLine);
        }
        tooltip.addAll(List.of(coreStats));
        return tooltip;
    }

    public static void applyFlightBoost(Player player, double boostScale, double targetSpeed, boolean normalizeSpeed, boolean hurtMarked) {
        Vec3 motion = player.getDeltaMovement();
        Vec3 boost = player.getLookAngle().scale(boostScale);
        Vec3 newMotion = motion.add(boost);
        if (normalizeSpeed && newMotion.length() > targetSpeed) {
            newMotion = newMotion.normalize().scale(targetSpeed);
        }
        player.setDeltaMovement(newMotion);
        player.hurtMarked = hurtMarked;
    }

    public static void applyFlightSpeedLimit(Player player, double targetSpeed, boolean normalizeSpeed, boolean hurtMarked) {
        Vec3 motion = player.getDeltaMovement();
        if (normalizeSpeed && motion.length() > targetSpeed) {
            motion = motion.normalize().scale(targetSpeed);
        }
        player.setDeltaMovement(motion);
        player.hurtMarked = hurtMarked;
    }

    public static void notifyPlayersInRange(Entity source, Component message, double radius) {
        if (source.level().isClientSide) {
            return;
        }
        source.level().getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius)).forEach(player -> player.connection.send((Packet)new ClientboundSetActionBarTextPacket(message)));
    }

    public static boolean isPlayerActuallyBlocking(LivingEntity target, LivingEntity attacker) {
        Vec3 attackDirection;
        Player player;
        if (!(target instanceof Player) || !(player = (Player)target).isBlocking()) {
            return false;
        }
        Vec3 playerLookAngle = player.getLookAngle();
        double dotProduct = playerLookAngle.dot(attackDirection = attacker.position().subtract(player.position()).normalize());
        return dotProduct > -0.3;
    }

    public boolean isAlly(LivingEntity owner, LivingEntity target) {
        return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
    }

    public boolean isTamed(LivingEntity target) {
        if (target instanceof TamableAnimal) {
            TamableAnimal tamableAnimal = (TamableAnimal)target;
            return tamableAnimal.isTame();
        }
        return false;
    }

    public static Vector3f hexToVector3f(String hexColor) {
        String cleanHex = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;
        int rgb = Integer.parseInt(cleanHex, 16);
        float red = (float)(rgb >> 16 & 0xFF) / 255.0f;
        float green = (float)(rgb >> 8 & 0xFF) / 255.0f;
        float blue = (float)(rgb & 0xFF) / 255.0f;
        return new Vector3f(red, green, blue);
    }

    public static Vector3f hexToVector3f(int hexColor) {
        float red = (float)(hexColor >> 16 & 0xFF) / 255.0f;
        float green = (float)(hexColor >> 8 & 0xFF) / 255.0f;
        float blue = (float)(hexColor & 0xFF) / 255.0f;
        return new Vector3f(red, green, blue);
    }

    public static int[] hexToRGB255(String hexColor) {
        String cleanHex = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;
        int rgb = Integer.parseInt(cleanHex, 16);
        int red = rgb >> 16 & 0xFF;
        int green = rgb >> 8 & 0xFF;
        int blue = rgb & 0xFF;
        return new int[]{red, green, blue};
    }

    public static int[] hexToRGB255(int hexColor) {
        int red = hexColor >> 16 & 0xFF;
        int green = hexColor >> 8 & 0xFF;
        int blue = hexColor & 0xFF;
        return new int[]{red, green, blue};
    }

    public static int hexToRed(String hexColor) {
        return TOGeneralUtils.hexToRGB255(hexColor)[0];
    }

    public static int hexToGreen(String hexColor) {
        return TOGeneralUtils.hexToRGB255(hexColor)[1];
    }

    public static int hexToBlue(String hexColor) {
        return TOGeneralUtils.hexToRGB255(hexColor)[2];
    }

    public static int vector3fToRGB(Vector3f color) {
        int r = (int)(Math.max(0.0f, Math.min(1.0f, color.x)) * 255.0f);
        int g = (int)(Math.max(0.0f, Math.min(1.0f, color.y)) * 255.0f);
        int b = (int)(Math.max(0.0f, Math.min(1.0f, color.z)) * 255.0f);
        return r << 16 | g << 8 | b;
    }

    public static int rgbToARGB(int rgbColor, float alphaPercent) {
        int alpha = (int)(Math.max(0.0f, Math.min(1.0f, alphaPercent)) * 255.0f);
        return alpha << 24 | rgbColor & 0xFFFFFF;
    }

    public static void doMobBreakSuffocatingBlocks(LivingEntity entity) {
        TOGeneralUtils.doMobBreakSuffocatingBlocks(entity, Vec3.ZERO);
    }

    public static void doMobBreakSuffocatingBlocks(LivingEntity entity, Vec3 offset) {
        if (ForgeEventFactory.getMobGriefingEvent((Level)entity.level(), entity)) {
            int l = Mth.floor((float)(entity.getBbWidth() / 2.0f + 1.0f));
            int i1 = Mth.ceil((float)entity.getBbHeight());
            Vec3i o = new Vec3i(Math.round((float)offset.x), Math.round((float)offset.y), Math.round((float)offset.z));
            for (BlockPos blockpos : BlockPos.betweenClosed((int)(entity.getBlockX() - l + o.getX()), (int)(entity.getBlockY() + o.getY()), (int)(entity.getBlockZ() - l + o.getZ()), (int)(entity.getBlockX() + l + o.getX()), (int)(entity.getBlockY() + i1 + o.getY()), (int)(entity.getBlockZ() + l + o.getZ()))) {
                BlockState blockstate = entity.level().getBlockState(blockpos);
                if (blockstate.is(Blocks.BEDROCK) || blockstate.is(Blocks.BARRIER) || blockstate.is(Blocks.COMMAND_BLOCK) || !blockstate.canEntityDestroy((BlockGetter)entity.level(), blockpos, entity) || !ForgeEventFactory.onEntityDestroyBlock((LivingEntity)entity, (BlockPos)blockpos, (BlockState)blockstate) || !entity.level().destroyBlock(blockpos, true, entity)) continue;
                entity.level().levelEvent(null, 1022, entity.blockPosition(), 0);
            }
        }
    }

    public static void applyHovering(Entity entity, double baseHoverHeight, double motionSpeed, double deadzone, boolean hurtMarked) {
        double currentY;
        BlockPos groundPos = entity.blockPosition().below();
        while (entity.level().isEmptyBlock(groundPos) && groundPos.getY() > entity.level().getMinBuildHeight()) {
            groundPos = groundPos.below();
        }
        double groundHeight = groundPos.getY() + 1;
        double targetHoverHeight = groundHeight + baseHoverHeight;
        double deltaY = targetHoverHeight - (currentY = entity.getY());
        if (Math.abs(deltaY) > deadzone) {
            Vec3 motion = entity.getDeltaMovement();
            entity.setDeltaMovement(motion.x, deltaY * motionSpeed, motion.z);
        }
        entity.hurtMarked = hurtMarked;
        entity.fallDistance = 0.0f;
        entity.setOnGround(false);
    }

    public static float getSpellPowerScaling(@Nullable LivingEntity sourceEntity, Attribute attributeStat) {
        return TOGeneralUtils.getSpellPowerScaling(sourceEntity, null, attributeStat);
    }

    public static float getSpellPowerScaling(@Nullable LivingEntity sourceEntity, Attribute mainStat, Attribute subStat) {
        double base = 1.0;
        double sub = 1.0;
        if (sourceEntity != null) {
            if (mainStat != null) {
                base = sourceEntity.getAttributeValue(mainStat);
            }
            if (subStat != null) {
                sub = sourceEntity.getAttributeValue(subStat);
            }
        }
        return (float)(base * sub);
    }

    public static float getCombinedSpellPowerScaling(@Nullable LivingEntity sourceEntity, Attribute ... stats) {
        if (sourceEntity == null) {
            return 1.0f;
        }
        double combined = 1.0;
        for (Attribute stat : stats) {
            if (stat == null) continue;
            combined *= sourceEntity.getAttributeValue(stat);
        }
        return (float)combined;
    }

    public static Quaternionf quatFromRotationXYZ(float x, float y, float z, boolean degrees) {
        if (degrees) {
            x *= (float)Math.PI / 180;
            y *= (float)Math.PI / 180;
            z *= (float)Math.PI / 180;
        }
        return new Quaternionf().rotationXYZ(x, y, z);
    }

    public static void forcePlayerDie(ServerPlayer player, DamageSource source) {
        Level level;
        if (player.isRemoved()) {
            return;
        }
        if (player.isDeadOrDying()) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        player.setHealth(0.0f);
        Entity killer = source.getEntity();
        LivingEntity killCredit = player.getKillCredit();
        if (true && killCredit != null) {
            killCredit.awardKillScore(player, 0, source);
        }
        if (player.isSleeping()) {
            player.stopSleeping();
        }
        
        player.getCombatTracker().recheckStatus();
        Component deathMessage = player.getCombatTracker().getDeathMessage();
        player.connection.send((Packet)new ClientboundPlayerCombatKillPacket(player.getId(), deathMessage));
        if (player.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
            player.server.getPlayerList().broadcastSystemMessage(deathMessage, false);
        }
        if ((level = player.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            if (killer == null || killer.killedEntity(serverLevel, (LivingEntity)player)) {
                player.gameEvent(GameEvent.ENTITY_DIE);
            }
            player.level().broadcastEntityEvent(player, (byte)3);
        }
        player.setPose(Pose.DYING);
        
        player.setDeltaMovement((double)(-Mth.cos((float)((player.getHurtDir() + player.getYRot()) * ((float)Math.PI / 180))) * 0.1f), 0.1, (double)(-Mth.sin((float)((player.getHurtDir() + player.getYRot()) * ((float)Math.PI / 180))) * 0.1f));
        player.awardStat(Stats.DEATHS);
        player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        player.clearFire();
        player.setSharedFlagOnFire(false);
        player.setLastDeathLocation(Optional.of(GlobalPos.of((ResourceKey)player.level().dimension(), (BlockPos)player.blockPosition())));
    }

    public static boolean forceDiscardEntity(Entity entity) {
        Entity target;
        if (entity == null || entity.level().isClientSide) {
            return false;
        }
        if (entity instanceof PartEntity) {
            PartEntity part = (PartEntity)entity;
            target = part.getParent();
        } else {
            target = entity;
        }
        if (target == null || target instanceof Player) {
            return false;
        }
        if (target.isRemoved()) {
            return true;
        }
        try {
            target.remove(Entity.RemovalReason.DISCARDED);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        target.setRemoved(Entity.RemovalReason.DISCARDED);
        return target.isRemoved();
    }

    public static void grantLootInPouch(ServerPlayer player, ResourceLocation table, Component pouchName) {
        if (table == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        LootTable lootTable = level.getServer().getLootData().getLootTable(table);
        if (lootTable == LootTable.EMPTY) {
            return;
        }
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, player.position()).withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck()).create(LootContextParamSets.CHEST);
        ObjectArrayList loot = lootTable.getRandomItems(params);
        if (loot.isEmpty()) {
            return;
        }
        for (Object o : loot) { ItemStack st = (ItemStack)o; if (!player.getInventory().add(st)) player.drop(st, false, false); }   // GROID: no treasure pouch
    }

    public static void spawnFlyingBlockBurst(Level level, Vec3 center, int count, double spawnRadius, double horizontalBaseSpeed, double verticalBaseSpeed, int minLifespan, int maxLifespan, boolean playSound, int particleCount, int bounceCount) {
        if (level.isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)center);
        int scanRange = Math.max(2, (int)spawnRadius);
        for (int x = -scanRange; x <= scanRange; ++x) {
            for (int z = -scanRange; z <= scanRange; ++z) {
                BlockPos checkPos = centerPos.offset(x, -1, z);
                BlockState blockState = level.getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        for (int i = 0; i < count; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(RANDOM.nextInt(nearbyBlocks.size()));
            int lifespan = Mth.nextInt((RandomSource)level.random, (int)minLifespan, (int)maxLifespan);
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), level, lifespan, randomBlock, playSound, particleCount, bounceCount);
            double angle = RANDOM.nextDouble() * 2.0 * Math.PI;
            double dist = 0.5 + RANDOM.nextDouble() * spawnRadius;
            double spawnX = center.x + Math.cos(angle) * dist;
            double spawnY = center.y + 0.3 + RANDOM.nextDouble() * 0.5;
            double spawnZ = center.z + Math.sin(angle) * dist;
            flyingBlock.setPos(spawnX, spawnY, spawnZ);
            double velX = Math.cos(angle) * (horizontalBaseSpeed + RANDOM.nextDouble() * (horizontalBaseSpeed * 0.5)) + (RANDOM.nextDouble() - 0.5) * 0.15;
            double velY = verticalBaseSpeed + RANDOM.nextDouble() * (verticalBaseSpeed * 0.5);
            double velZ = Math.sin(angle) * (horizontalBaseSpeed + RANDOM.nextDouble() * (horizontalBaseSpeed * 0.5)) + (RANDOM.nextDouble() - 0.5) * 0.15;
            flyingBlock.setDeltaMovement(velX, velY, velZ);
            level.addFreshEntity(flyingBlock);
        }
    }
}

