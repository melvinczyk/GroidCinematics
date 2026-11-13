package com.groid.cinematics.memory.delve.draugr;

import com.groid.cinematics.added.mebahel.draugr.entity.ModEntities;
import com.groid.cinematics.added.mebahel.draugr.sound.ModSounds;
import com.groid.cinematics.added.mebahel.draugr.util.ProjectileUtil;
import com.groid.cinematics.vfx.Vfx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * The Skull Herald's head, flying on its own once it comes off: it circles above you casting Mebahel's ice spikes, and calls to the blind body
 * (the body then knows where you are for a few seconds). If the body falls first, it flies to the nearest of the barrow's Skeleton Warriors and
 * takes it over. A soul flame trails from its neck.
 */
public class HeraldHead extends Barrow {
    private final ProjectileUtil shots = new ProjectileUtil();
    private int bodyId = -1;
    private boolean orphan;
    private double orbit;

    public HeraldHead(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        orbit = level.random.nextDouble() * Math.PI * 2;
        move("cast", "cast", 20, 36, 2, 24, 6, true, e -> hasLineOfSight(e) && !orphan, (tg, t) -> {
            if (t == 11 && tg != null) {
                sound(ModSounds.DRAUGR_ICE_SPIKE, 1.2f, 1.2f);
                shots.shootProjectile(tg, this, dmg(), Vec3.ZERO);
            }
        });
        move("call", "call", 32, 140, 0, 40, 4, true, e -> body() != null && !orphan, (tg, t) -> {
            if (t == 10 && tg != null) {
                sound(ModSounds.SKELETON_WARRIOR_AMBIENT_2, 2.5f, 0.6f);
                fx("horn", position(), null, 0.4);
                SkullHerald b = body();
                if (b != null) b.reveal(tg.position(), 100);                   // the body hears where you are
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ARMOR, 4).add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FLYING_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40);
    }

    void setBody(SkullHerald b) {
        bodyId = b.getId();
    }

    private SkullHerald body() {
        return level().getEntity(bodyId) instanceof SkullHerald b && b.isAlive() ? b : null;
    }

    /** The body fell: off to find a Skeleton Warrior to wear. */
    void orphan() {
        orphan = true;
        stopMove();
    }

    @Override
    protected boolean hasIntro() {
        return false;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();                                                // it flies (aiStep), it does not walk
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (tickCount % 4 == 0 && level() instanceof ServerLevel s)
            Vfx.at(s, "delve/draugr/neck_flame", position().add(0, 0.05, 0)).tint(SOUL, DEEP).send();
        Vec3 goal = null;
        if (orphan) {
            Mob host = host();
            if (host != null) {
                goal = host.position().add(0, host.getBbHeight() + 0.2, 0);
                if (distanceToSqr(goal) < 1.5) {
                    possess(host);
                    return;
                }
            }
        }
        LivingEntity tg = getTarget();
        if (goal == null && tg != null) {                                     // circles above you, out of sword reach
            orbit += 0.03;
            goal = tg.position().add(Math.cos(orbit) * 4.5, 3.2 + Math.sin(tickCount * 0.05) * 0.5, Math.sin(orbit) * 4.5);
            if (!busy()) track(tg);
        }
        if (goal == null) {
            setDeltaMovement(getDeltaMovement().scale(0.8));
            return;
        }
        Vec3 d = goal.subtract(position());
        double sp = orphan ? 0.35 : 0.2;
        Vec3 v = d.lengthSqr() > sp * sp ? d.normalize().scale(sp) : d;
        setDeltaMovement(getDeltaMovement().scale(0.6).add(v.scale(0.4)));
        hasImpulse = true;
    }

    private Mob host() {
        if (ModEntities.SKELETON_WARRIOR == null) return null;
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(24), m -> m.getType() == ModEntities.SKELETON_WARRIOR && m.isAlive())
                .stream().min((a, b) -> Double.compare(distanceToSqr(a), distanceToSqr(b))).orElse(null);
    }

    /** It takes a Skeleton Warrior over: the warrior fights on with the Herald's strength. */
    private void possess(Mob host) {
        host.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 600, 1));
        host.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 600, 0));
        host.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 600, 0));
        host.heal(host.getMaxHealth());
        host.setTarget(getTarget());
        fx("wraith_smoke", host.position(), null, 0.8);
        sound(ModSounds.SKELETON_WARRIOR_AMBIENT_1, 2, 0.5f);
        discard();
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        SkullHerald b = body();
        if (b != null) b.headDied();
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    protected int deathTicks() {
        return 28;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.SKELETON_WARRIOR_AMBIENT_2;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return ModSounds.SKELETON_WARRIOR_HURT_3;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return ModSounds.SKELETON_WARRIOR_DEATH_2;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(getDeltaMovement().lengthSqr() > 0.02 ? "fly" : "idle");
    }
}
