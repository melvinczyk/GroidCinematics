package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostSfx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

/**
 * The Kept Cavalier: a knight of Helvar's castle on a skeleton horse barded in his plate, one body. It rides faster than you run and has
 * two ways to kill you, both shown before they land:
 * <ul>
 * <li><b>the charge</b>: it wheels, lowers its sword like a lance and a lane of cold fire is drawn on the ground ahead of it
 * ({@link #CHARGE_WIND} ticks); then it rides the lane end to end and cannot turn. Whatever is in the lane is trampled and thrown.
 * Step out of the line.</li>
 * <li><b>the rear and cut</b>: close in, the horse rears and the rider raises his sword (an arc of cold fire marks where), then cuts
 * the arc ({@link #SLASH_WIND} ticks).</li>
 * </ul>
 */
public class KeptCavalier extends KeptMob {
    public static final int CHARGE_WIND = 20, CHARGE_RIDE = 26, SLASH_WIND = 16;
    private static final EntityDataAccessor<Boolean> CHARGING = SynchedEntityData.defineId(KeptCavalier.class, EntityDataSerializers.BOOLEAN);
    private static final RawAnimation CHARGE = loop("kept_cavalier", "charge"), GALLOP = loop("kept_cavalier", "gallop");
    private int chargeAt = -1, chargeEnd = -1, slashAt = -1, nextCharge = 60, nextSlash, nextKick;
    private Vec3 lane = Vec3.ZERO, laneFrom = Vec3.ZERO;
    private float slashYaw;
    private final Set<Integer> trampled = new HashSet<>();

    public KeptCavalier(EntityType<? extends Monster> type, Level level) {
        super(type, level, "kept_cavalier");
        setMaxUpStep(1.1F);
        xpReward = 40;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(120, 14, 9, 0.36).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(CHARGING, false);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Ride());
    }

    @Override
    protected String[] moves() {
        return new String[]{"rear", "attack"};
    }

    @Nullable
    @Override
    protected RawAnimation holdLoop() {
        if (entityData.get(CHARGING)) return CHARGE;
        return walkAnimation.speed() > 0.5F ? GALLOP : null;
    }

    @Override
    protected int deathTicks() {
        return 34;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(getDeltaMovement().horizontalDistanceSqr() > 0.04 ? SoundEvents.HORSE_GALLOP : SoundEvents.HORSE_STEP_WOOD, 0.5F, 0.6F);
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getAmbientSound() {
        return HostSfx.CAV_NEIGH;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource s) {
        return HostSfx.CAV_HURT;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return HostSfx.CAV_DEATH;
    }

    @Override
    protected void clientFx() {
        if (getDeltaMovement().horizontalDistanceSqr() > 0.004 && random.nextInt(2) == 0)                  // soul fire off its hooves
            level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.7), getY() + 0.1, getRandomZ(0.7), 0, 0.02, 0);
        if (random.nextInt(4) == 0) {
            double a = Math.toRadians(yBodyRot);
            level().addParticle(ParticleTypes.SOUL, getX() - Math.sin(a) * 0.9, getY() + 2.0, getZ() + Math.cos(a) * 0.9, 0, 0.03, 0);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) return;
        long now = tickCount;
        if (chargeAt >= 0) {
            // the lane, drawn on the ground ahead of it
            if (now % 2 == 0) for (int i = 2; i < 22; i += 2) {
                Vec3 p = laneFrom.add(lane.scale(i));
                int y = level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(p.x), (int) Math.floor(p.z));
                server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, y + 0.1, p.z, 1, 0.3, 0, 0.3, 0);
            }
            setYRot((float) Math.toDegrees(Math.atan2(-lane.x, lane.z)));
            yBodyRot = getYRot();
            if (now >= chargeAt) {
                chargeAt = -1;
                chargeEnd = (int) now + CHARGE_RIDE;
                trampled.clear();
                sound(HostSfx.CAV_NEIGH, 2.5F, 0.8F);
                sound(SoundEvents.RAVAGER_ROAR, 1F, 1.4F);
            }
            return;
        }
        if (chargeEnd >= 0) {
            setDeltaMovement(lane.x * 0.95, getDeltaMovement().y, lane.z * 0.95);
            setYRot((float) Math.toDegrees(Math.atan2(-lane.x, lane.z)));
            yBodyRot = getYRot();
            for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.8, 0.5, 0.8), v -> v != this && !isAlliedTo(v))) {
                if (!trampled.add(v.getId())) continue;
                v.hurt(damageSources().mobAttack(this), 18);
                v.push(lane.x * 1.2, 0.6, lane.z * 1.2);
                v.hurtMarked = true;
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            }
            boolean blocked = horizontalCollision;
            if (now >= chargeEnd || blocked) {
                chargeEnd = -1;
                entityData.set(CHARGING, false);
                busyUntil = tickCount + (blocked ? 40 : 14);         // a wall stuns it: your opening
                if (blocked) {
                    sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 1.5F, 0.5F);
                    server().sendParticles(ParticleTypes.CRIT, getX(), getY() + 1, getZ(), 20, 0.6, 0.6, 0.6, 0.2);
                }
            }
            return;
        }
        if (slashAt >= 0) {
            float prog = 1F - (slashAt - now) / (float) SLASH_WIND;
            arc(4.6, Math.min(1F, prog * 1.4F), false);
            setYRot(slashYaw);
            yBodyRot = slashYaw;
            if (now >= slashAt) {
                slashAt = -1;
                arc(3.4, 1F, true);
                arc(5.2, 1F, true);
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.45F);
                for (LivingEntity v : inArc(5.6, 80, slashYaw)) {
                    v.hurt(damageSources().mobAttack(this), 22);
                    v.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 1));
                    Vec3 f = Vec3.directionFromRotation(0, slashYaw);
                    v.push(f.x * 1.1, 0.3, f.z * 1.1);
                    v.hurtMarked = true;
                }
            }
        }
    }

    private void arc(double r, float progress, boolean full) {
        int n = (int) (22 * progress);
        for (int i = 0; i <= n; i++) {
            double a = Math.toRadians(slashYaw + (-80 + 160 * (i / 22.0)));
            Vec3 p = position().add(-Math.sin(a) * r, 0.35, Math.cos(a) * r);
            server().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, 0, 0.02, 0, 0);
            if (full) server().sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y + 0.4, p.z, 1, 0, 0, 0, 0);
        }
    }

    private final class Ride extends Goal {
        Ride() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            if (chargeAt >= 0 || chargeEnd >= 0 || slashAt >= 0 || busy()) {
                getNavigation().stop();
                return;
            }
            getLookControl().setLookAt(t, 30F, 30F);
            double d = distanceTo(t);
            if (d < 2.6 && tickCount >= nextKick) {
                t.hurt(damageSources().mobAttack(KeptCavalier.this), 8);
                nextKick = tickCount + 30;
            }
            if (d < 6.5 && tickCount >= nextSlash && hasLineOfSight(t)) {
                slashAt = tickCount + SLASH_WIND;
                slashYaw = (float) Math.toDegrees(Math.atan2(-(t.getX() - getX()), t.getZ() - getZ()));
                nextSlash = tickCount + 20 * 5 + random.nextInt(40);
                play("rear", SLASH_WIND + 10);
                sound(HostSfx.CAV_NEIGH, 2.5F, 1F);
                sound(SoundEvents.WITHER_SHOOT, 1.2F, 0.6F);
                return;
            }
            if (d > 8 && d < 26 && tickCount >= nextCharge && hasLineOfSight(t)) {
                Vec3 to = t.position().subtract(position()).multiply(1, 0, 1);
                lane = to.normalize();
                laneFrom = position();
                chargeAt = tickCount + CHARGE_WIND;
                nextCharge = tickCount + 20 * 9 + random.nextInt(80);
                entityData.set(CHARGING, true);
                getNavigation().stop();
                sound(HostSfx.CAV_NEIGH, 2F, 1F);
                return;
            }
            if (tickCount % 8 == 0) getNavigation().moveTo(t, d > 14 ? 1.5 : 1.25);
        }
    }

    @Override
    public float getVoicePitch() {
        return 0.95F + random.nextFloat() * 0.12F;
    }

    @Override
    public boolean isPushable() {
        return chargeEnd < 0;
    }
}
