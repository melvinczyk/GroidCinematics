package com.groid.cinematics.added.kotm.jetoxuwar;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Jet Oxuwar (Kaiju Calamity). The mech's attack cycle and its numbers are kept. What a pilot did is given to the AI: the sprint, the punch, the swim, breaking through blocks. The
 * original stood frozen until piloted (slowness 21 whenever empty), which a hostile cannot do, so it walks. Not ported: taming and riding, the copper repairs (items only), the pilot's
 * buffs, the copper golem build, the copper drops, the Mutated Oxygen throw (a player's item, never the mob's), the captain's voice.
 */
public class JetOxuwarEntity extends KotmBeast {
    private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(JetOxuwarEntity.class, EntityDataSerializers.BOOLEAN);
    private static final int CYCLE = 328;
    private static final double SPRINT_FROM = 16.0D;

    private int clock;

    public JetOxuwarEntity(EntityType<? extends JetOxuwarEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1973;
        this.moveControl = new SlowRotMoveControl(this);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 150.0D).add(Attributes.ARMOR, 5.0D).add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.ATTACK_KNOCKBACK, 2.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("kick", () -> kick(12));
        moves.put("kick_late", () -> kick(15));
        moves.put("flurry", this::flurry);
        moves.put("launch", this::launch);
        moves.put("punch", this::punch);
        moves.put("battle_cry", () -> play("battle_cry", 40));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(RUNNING, false);
    }

    @Override
    protected String defaultTexture() {
        return "jet_jag";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (isInWaterOrBubble() && !onGround()) return "swimming";
        if (entityData.get(RUNNING)) return "run";
        return super.loopAnim(moving);
    }

    /** No code of the original plays this: it stands for the "Oxuwar. Online." moment it had when a pilot took it. */
    @Override
    protected String birthAnim() {
        return "battle_cry";
    }

    @Override
    protected int birthAnimTicks() {
        return 40;
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected double meleeSpeed() {
        return 1.4D;
    }

    @Override
    protected double meleeReachSqr(LivingEntity target) {
        return getBbWidth() * getBbWidth() + target.getBbWidth();
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEFINED;
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.LIGHTNING_BOLT);
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(JetOxuwarReg.WALKING.get(), 0.15F, 1.0F);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void combatTick(LivingEntity target) {
        boolean inWater = isInWaterOrBubble();
        // the pilot's in water buff
        if (inWater) addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 10, 1, false, false));
        boolean run = isAggressive() && target != null && !inWater && !isActing() && distanceTo(target) > SPRINT_FROM;
        if (run) addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 5, 6, false, false));
        // a flag, not setSprinting: that adds 30% on top of the pilot's numbers
        entityData.set(RUNNING, run);
        if (!isAggressive()) return;
        // the pilot's oxuwar_air template (6 wide, 10 tall), through the chassis
        if (!inWater && tickCount % 10 == 0) carve(3, 10, 3.0F);
        // the original's clock: it holds while it is not fighting
        clock++;
        switch (clock) {
            case 45, 233 -> punch();
            case 97 -> kick(12);
            case 188 -> flurry();
            case 279 -> kick(15);
            case CYCLE -> {
                launch();
                clock = 0;
            }
            default -> {}
        }
    }

    /** Slowness 7 stops it dead for the length of the swing, as the original's did. */
    private void plant(int ticks) {
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false));
    }

    private boolean inReach(LivingEntity t) {
        return t != null && t.isAlive() && distanceTo(t) <= 6.0D;
    }

    /** attack_3: 15 and a throw. The hit comes first here: a mob's hit halves the speed its target already has. */
    private void kick(int delay) {
        play("attack_3", 20);
        plant(24);
        after(delay, () -> {
            LivingEntity t = getTarget();
            if (!inReach(t)) return;
            level().playSound(null, t.blockPosition(), SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 0.6F);
            t.hurt(hit(), 15.0F);
            Vec3 d = t.position().subtract(position()).normalize();
            fling(t, d.x * 4.0D, d.y * 4.0D + 0.5D, d.z * 4.0D);
        });
    }

    /** attack_2: 2 a tick for 18 ticks, shields stop it. Invulnerability frames let only some through, as in the original. */
    private void flurry() {
        play("attack_2", 35);
        plant(42);
        sound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F);
        for (int i = 0; i < 18; i++) {
            after(12 + i, () -> {
                LivingEntity t = getTarget();
                if (inReach(t) && !t.isBlocking()) t.hurt(hit(), 2.0F);
            });
        }
    }

    /** attack_4: 24 and up into the air. */
    private void launch() {
        play("attack_4", 30);
        plant(48);
        after(20, () -> {
            LivingEntity t = getTarget();
            if (!inReach(t)) return;
            sound(SoundEvents.IRON_GOLEM_ATTACK, 1.0F, 0.6F);
            t.hurt(hit(), 24.0F);
            Vec3 d = new Vec3(t.getX() - getX(), 1.5D, t.getZ() - getZ()).normalize().scale(1.2D);
            fling(t, d.x, d.y + 1.5D, d.z);
        });
    }

    /** The pilot's left click (KcMountPunch), given to the AI: 8 to everything within 10 of the body, on the swing. */
    private void punch() {
        play("attack_1", 20);
        AABB box = getBoundingBox().inflate(10.0D);
        for (LivingEntity t : foes(getX(), getY() + 3.0D, getZ(), 13.0D)) {
            if (box.intersects(t.getBoundingBox())) t.hurt(hit(), 8.0F);
        }
    }
}
