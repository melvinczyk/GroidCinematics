package com.groid.cinematics.added.archaion.entities.ai.actions;

import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.api.entity.ManagedAction;
import com.groid.cinematics.added.archaion.entities.Archaic;
import com.groid.cinematics.added.archaion.entities.LastOfDeepslate;
import com.groid.cinematics.added.archaion.entities.Slated;
import com.groid.cinematics.added.archaion.entities.Wight;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.misc.LODTheme;
import com.groid.cinematics.added.archaion.registry.ACEntityTypes;
import com.groid.cinematics.added.archaion.registry.ACSounds;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import com.groid.cinematics.added.archaion.fx.AAALevel;
import com.groid.cinematics.added.archaion.fx.ParticleEmitterInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class LODSpawnArchaicsAction
extends ManagedAction<LastOfDeepslate> {
    private static final Map<EquipmentSlot, Float> NO_DROP = Arrays.stream(EquipmentSlot.values()).collect(Collectors.toMap(Function.identity(), e -> Float.valueOf(0.0f)));
    private float statMultiplier = 1.2f;
    private final int[] batchSizes = new int[3];
    private int batchIndex = 0;
    private int smashIdx = 0;
    private int regenTicksLeft = 0;
    private float regenPerTick = 0.0f;

    public LODSpawnArchaicsAction(LastOfDeepslate entity) {
        super(entity);
    }

    @Override
    public boolean canStart() {
        if (((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 2) {
            return false;
        }
        float hpRatio = ((LastOfDeepslate)this.entity).getHealth() / ((LastOfDeepslate)this.entity).getMaxHealth();
        return hpRatio <= 0.5f;
    }

    @Override
    public void onStart() {
        this.timer = 0;
        this.smashIdx = 0;
        ((LastOfDeepslate)this.entity).getArchaicSystem().updatePhase();
        ((LastOfDeepslate)this.entity).sendPhaseSwitchMessage();
        int summonPhase = ((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered();
        ((LastOfDeepslate)this.entity).sendBossMusic(LODTheme.STOP);
        float f = this.statMultiplier = summonPhase >= 2 ? 1.2f : 1.1f;
        if (summonPhase == 1) {
            float maxHealth = ((LastOfDeepslate)this.entity).getMaxHealth();
            this.regenPerTick = maxHealth / 40.0f;
            this.regenTicksLeft = 40;
        } else {
            this.regenTicksLeft = 0;
        }
        int players = ((LastOfDeepslate)this.entity).getArchaicSystem().countNearbyPlayers();
        int spawnCount = Math.max(4, 4 + 6 * (players - 1));
        if (summonPhase >= 2) {
            spawnCount = Math.max(5, 5 + 7 * (players - 1));
        }
        int base = spawnCount / 3;
        int rem = spawnCount % 3;
        this.batchSizes[0] = base + (rem >= 1 ? 1 : 0);
        this.batchSizes[1] = base + (rem >= 2 ? 1 : 0);
        this.batchSizes[2] = base;
        this.batchIndex = 0;
        int alivePhase = ((LastOfDeepslate)this.entity).getArchaicSystem().countChargedArchaics();
        int existingTotal = Math.max(alivePhase, 0);
        ((LastOfDeepslate)this.entity).getArchaicSystem().setArchaicsIntended(existingTotal + spawnCount);
        ((LastOfDeepslate)this.entity).spawnArchaicsAnim.forceStart();
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_ACTION_START.get(), 3.0f, 1.0f);
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_WARN_ARCHAICS.get(), 3.0f, 1.0f);
    }

    @Override
    public boolean onTick() {
        ++this.timer;
        if (this.regenTicksLeft > 0) {
            --this.regenTicksLeft;
            ((LastOfDeepslate)this.entity).setHealth(Math.min(((LastOfDeepslate)this.entity).getMaxHealth(), ((LastOfDeepslate)this.entity).getHealth() + this.regenPerTick));
        }
        if (this.timer >= 45 && this.smashIdx == 0) {
            this.spawnArchaicBatch();
            this.applySmashDamage();
            ++this.smashIdx;
            int summonPhase = ((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered();
            if (summonPhase == 1) {
                ((LastOfDeepslate)this.entity).musicPhase = LODTheme.PHASE_2;
                ((LastOfDeepslate)this.entity).sendBossMusic(LODTheme.PHASE_2);
            } else if (summonPhase == 2) {
                ((LastOfDeepslate)this.entity).musicPhase = LODTheme.PHASE_3;
                ((LastOfDeepslate)this.entity).sendBossMusic(LODTheme.PHASE_3);
            }
        } else if (this.timer >= 50 && this.smashIdx == 1) {
            this.spawnArchaicBatch();
            this.applySmashDamage();
            ++this.smashIdx;
        } else if (this.timer >= 64 && this.smashIdx == 2) {
            this.spawnArchaicBatch();
            this.applySmashDamage();
            ++this.smashIdx;
        }
        return this.timer <= 70;
    }

    private void applySmashDamage() {
        Level level = ((LastOfDeepslate)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        ((LastOfDeepslate)this.entity).playSound((SoundEvent)ACSounds.LOD_SMASH.get(), 3.0f, 1.0f);
        float yaw = ((LastOfDeepslate)this.entity).getYHeadRot() * ((float)Math.PI / 180);
        Vec3 flatLook = new Vec3((double)(-Mth.sin((float)yaw)), 0.0, (double)Mth.cos((float)yaw));
        Vec3 center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(0.1308997f).scale(7.5));
        if (this.smashIdx == 1) {
            center = ((LastOfDeepslate)this.entity).position().add(flatLook.yRot(-0.1308997f).scale(7.5));
        } else if (this.smashIdx == 2) {
            center = ((LastOfDeepslate)this.entity).position().add(flatLook.scale(7.5));
        }
        float scaleMult = this.smashIdx == 2 ? 1.2f : 1.0f;
        ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_boom_ground"));
        AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(center.add(0.0, 0.2, 0.0)).scale(3.0f * scaleMult));
        AABB area = AABB.ofSize((Vec3)center, (double)(12.0f * scaleMult), (double)6.0, (double)(12.0f * scaleMult));
        List<LivingEntity> targets = ((LastOfDeepslate)this.entity).level().getEntitiesOfClass(LivingEntity.class, area, e -> e != this.entity && e.isAlive() && ((LastOfDeepslate)this.entity).canAttack((LivingEntity)e));
        for (LivingEntity target : targets) {
            ((LastOfDeepslate)this.entity).attackTarget((Entity)target, scaleMult, ACEntity.Operation.MULTIPLY);
            Vec3 knockback = target.position().subtract(center).normalize().scale(1.5 * (double)scaleMult).add(0.0, 0.35, 0.0);
            target.setDeltaMovement(target.getDeltaMovement().add(knockback));
            target.hurtMarked = true;
        }
    }

    private void spawnArchaicBatch() {
        if (((LastOfDeepslate)this.entity).level().isClientSide()) {
            return;
        }
        Level level = ((LastOfDeepslate)this.entity).level();
        if (!(level instanceof ServerLevel)) {
            return;
        }
        ServerLevel serverLevel = (ServerLevel)level;
        if (this.batchIndex >= this.batchSizes.length) {
            return;
        }
        int count = this.batchSizes[this.batchIndex];
        ++this.batchIndex;
        for (int i = 0; i < count; ++i) {
            this.spawnArchaic(serverLevel);
        }
    }

    private EntityType<? extends Monster> pickArchaicType() {
        boolean phaseTwo = ((LastOfDeepslate)this.entity).getArchaicSystem().getPhasesTriggered() >= 2;
        SimpleWeightedRandomList<EntityType<?>> choices = SimpleWeightedRandomList.<EntityType<?>>builder().add(((EntityType)ACEntityTypes.HAUNTER.get()), phaseTwo ? 3 : 2).add(((EntityType)ACEntityTypes.BRAVE.get()), phaseTwo ? 1 : 0).add(((EntityType)ACEntityTypes.WIGHT.get()), 3).add(((EntityType)ACEntityTypes.SLATED.get()), 3).add(((EntityType)ACEntityTypes.DEEPSLATE_SENTINEL.get()), 3).build();
        return (EntityType<? extends Monster>)choices.getRandomValue(((LastOfDeepslate)this.entity).getRandom()).orElse((EntityType)ACEntityTypes.BRAVE.get());
    }

    private void spawnArchaic(ServerLevel serverLevel) {
        Monster mob = (Monster)this.pickArchaicType().create((Level)serverLevel);
        Vec3 center = ((LastOfDeepslate)this.entity).position();
        for (int attempt = 0; attempt < 20; ++attempt) {
            double angle = ((LastOfDeepslate)this.entity).getRandom().nextDouble() * Math.PI * 2.0;
            double radius = 4.0 + ((LastOfDeepslate)this.entity).getRandom().nextDouble() * 7.0;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            double y = center.y;
            mob.moveTo(x, y, z, ((LastOfDeepslate)this.entity).getRandom().nextFloat() * 360.0f, 0.0f);
            if (!serverLevel.noCollision((Entity)mob, mob.getBoundingBox())) continue;
            ((Archaic)mob).setCharged(true);
            ((Archaic)mob).setOwnerUUID(((LastOfDeepslate)this.entity).getUUID());
            if (mob instanceof Wight) {
                this.gear(mob, true);
            } else if (mob instanceof Slated) {
                this.gear(mob, false);
            }
            this.scaleStats(mob);
            serverLevel.addFreshEntity((Entity)mob);
            ParticleEmitterInfo info = new ParticleEmitterInfo(Archaion.prefix("lod_archaic_summon"));
            AAALevel.addParticle((Level)serverLevel, (ParticleEmitterInfo)info.position(mob.position()).scale(0.2f));
            mob.playSound((SoundEvent)ACSounds.LOD_SPAWN_ARCHAICS.get(), 3.0f, 1.0f);
            return;
        }
        mob.discard();
    }

    private void scaleStats(Monster mob) {
        if (this.statMultiplier <= 1.0f) {
            return;
        }
        AttributeInstance maxHealth = mob.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance damage = mob.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance armor = mob.getAttribute(Attributes.ARMOR);
        if (maxHealth != null) {
            maxHealth.setBaseValue(maxHealth.getBaseValue() * (double)this.statMultiplier);
        }
        if (damage != null) {
            damage.setBaseValue(damage.getBaseValue() * (double)this.statMultiplier);
        }
        if (armor != null) {
            armor.setBaseValue(armor.getBaseValue() * (double)this.statMultiplier);
        }
        mob.setHealth(mob.getMaxHealth());
    }

    @Override
    public void onStop() {
        ((LastOfDeepslate)this.entity).spawnArchaicsAnim.stop();
    }

    /** GROID: the standalone mod rolled a loot table for the Archaics' gear; this gives a fixed set that never drops. */
    private void gear(Monster mob, boolean ranged) {
        mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new net.minecraft.world.item.ItemStack(ranged ? net.minecraft.world.item.Items.BOW : net.minecraft.world.item.Items.IRON_SWORD));
        if (!ranged) {
            mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHAINMAIL_HELMET));
            mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHAINMAIL_CHESTPLATE));
        }
        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            mob.setDropChance(slot, 0.0f);
        }
    }
}
