package com.groid.cinematics.added.kotm.vissiyah;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: Vissiyah, from Kaiju Calamity's boss form by kodyd: a 500 tick clock while it hunts, regeneration every 12 seconds, the end of the chain {@link VissiyahPhase} hatches. The tamed form's
 * beam and the rider's sky blasts go to the AI. The beam stops at its first solid block (the original set off a power 12 blast on all of its 90 steps each tick, too slow to keep), and aims at the
 * target (it had a rider's look). Not ported: taming, riding, flight (only a rider flew it), the red fog (it read a flag no client ever had), the camera shake, the drops, the theme.
 */
public class VissiyahEntity extends KotmBeast {
    private int clock;
    private int regen;
    private int beam;

    public VissiyahEntity(EntityType<? extends VissiyahEntity> type, Level level) {
        super(type, level);
        this.xpReward = 1995;
        this.moveControl = new SlowRotMoveControl(this);
        this.setMaxUpStep(3.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.2D).add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ARMOR, 20.0D).add(Attributes.ATTACK_DAMAGE, 30.0D)
                .add(Attributes.FOLLOW_RANGE, 128.0D).add(Attributes.KNOCKBACK_RESISTANCE, 3.0D).add(Attributes.ATTACK_KNOCKBACK, 6.0D);
    }

    @Override
    protected void registerMoves(Map<String, Runnable> moves) {
        moves.put("sweep", this::sweep);
        moves.put("roar", this::roar);
        moves.put("skyblasts", this::skyBlasts);
        moves.put("slam", this::slam);
        moves.put("beam", this::startBeam);
        moves.put("quake", this::quake);
    }

    @Override
    protected String defaultTexture() {
        return "des_four";
    }

    @Override
    protected String loopAnim(boolean moving) {
        if (!onGround()) return "fly";
        if (moving) return isAggressive() ? "aggressive" : "walk";
        return "idle";
    }

    @Override
    protected String deathAnim() {
        return "hurt";
    }

    @Override
    protected String meleeAnim() {
        return "attack_1";
    }

    @Override
    protected boolean immuneTo(DamageSource s) {
        return s.is(DamageTypes.FALL) || s.is(DamageTypes.CACTUS) || s.is(DamageTypes.EXPLOSION) || s.is(DamageTypes.WITHER) || s.is(DamageTypes.WITHER_SKULL);
    }

    @Override
    protected void combatTick(LivingEntity target) {
        if (tickCount % 10 == 0 && level().getFluidState(blockPosition()).isEmpty()) carve(4, 11, 3.0F);
        if (++regen == 80) {
            addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 3));
            addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 1));
        } else if (regen == 240) {
            regen = 0;
        }
        if (beam > 0) beamTick();
        if (!isAggressive()) return;
        clock++;
        switch (clock) {
            case 144 -> sweep();
            case 192 -> roar();
            case 288 -> slam();
            case 340 -> skyBlasts();
            case 440 -> startBeam();
            case 500 -> {
                quake();
                clock = 0;
            }
            default -> {}
        }
    }

    private void throwFrom(LivingEntity t, double horizontal, double vertical) {
        Vec3 d = t.position().subtract(position()).normalize();
        fling(t, d.x * horizontal * 0.5D, d.y * horizontal * 0.5D + vertical, d.z * horizontal * 0.5D);
    }

    /** attack_2: throws the target. */
    private void sweep() {
        play("attack_2", 40);
        after(10, () -> {
            LivingEntity t = getTarget();
            if (t == null || !t.isAlive()) return;
            throwFrom(t, 3.0D, 0.5D);
            server().sendParticles(ParticleTypes.ENCHANTED_HIT, t.getX(), t.getY() + 1.0D, t.getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** Roars: wither on the target, regeneration and strength to itself. */
    private void roar() {
        play("roar", 160);
        LivingEntity t = getTarget();
        if (t != null) t.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0));
        addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0));
        addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0));
        after(30, () -> sound(VissiyahReg.ROAR.get(), 1.0F));
    }

    /** attack_3: 12 and thrown to all within 12, 12 ticks in. */
    private void slam() {
        play("attack_3", 25);
        addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 6, false, false));
        after(12, () -> {
            for (LivingEntity t : foes(12.0D)) {
                t.hurt(hit(), 12.0F);
                throwFrom(t, 3.0D, 3.0D);
            }
            server().sendParticles(ParticleTypes.EXPLOSION, getX(), getY(), getZ(), 20, 1.0D, 1.0D, 1.0D, 1.0D);
        });
    }

    /** attack_4: throws all within 20 skyward. */
    private void quake() {
        play("attack_4", 40);
        for (LivingEntity t : foes(20.0D)) throwFrom(t, 3.0D, 3.0D);
    }

    /** ability_fly (the rider's): small blasts just in front of it for almost four seconds. */
    private void skyBlasts() {
        play("ability_fly", 120);
        root(95);
        after(20, () -> {
            for (int i = 0; i < 75; i += 2) {
                after(i, () -> {
                    Vec3 l = getLookAngle();
                    blast(getX() + l.x * 4.0D, getY() + l.y * 4.0D, getZ() + l.z * 4.0D, 4.0F);
                });
            }
        });
    }

    /** ability (the tamed form's): three seconds of beam, 90 long, 30 magic a touch, burning what it lands on. */
    private void startBeam() {
        play("ability", 120);
        root(60);
        sound(VissiyahReg.ROAR.get(), 1.0F);
        beam = 60;
    }

    private void beamTick() {
        beam--;
        LivingEntity t = getTarget();
        Vec3 eye = getEyePosition(1.0F);
        Vec3 look = t != null ? t.getEyePosition(1.0F).subtract(eye).normalize() : getLookAngle().normalize();
        ServerLevel s = server();
        for (double d = 0.0D; d <= 90.0D; d++) {
            Vec3 p = eye.add(look.scale(d));
            s.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 3, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 2, 0.02D, 0.02D, 0.02D, 0.0D);
            s.sendParticles(ParticleTypes.SMOKE, p.x, p.y, p.z, 2, 0.1D, 0.1D, 0.1D, 0.01D);
            for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, new AABB(p.x - 0.5D, p.y - 0.5D, p.z - 0.5D, p.x + 0.5D, p.y + 0.5D, p.z + 0.5D), e -> e != this && !(e instanceof KotmBeast))) {
                e.hurt(damageSources().magic(), 30.0F);
            }
            if (d > 6.0D && !level().getBlockState(BlockPos.containing(p)).isAir()) {
                if (beam % 2 == 0) blast(p.x, p.y, p.z, 12.0F);
                break;
            }
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return VissiyahReg.IDLE.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return VissiyahReg.HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return VissiyahReg.ROAR.get();
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState block) {
        playSound(VissiyahReg.WALK.get(), 0.15F, 1.0F);
    }
}
