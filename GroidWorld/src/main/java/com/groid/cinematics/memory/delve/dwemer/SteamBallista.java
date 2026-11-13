package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Steam Ballista (Dwemer Ruin miniboss): a siege engine on spider legs. It drives its anchors into the floor to shoot: an aimed bolt that turns
 * slowly onto you along a sighting line (run across it and it loses you), then fires where you will be and pins you; a scattershot; a sweep
 * across the room. It must reload, pull its anchors to move, and vents steam when it is hit too often while planted. Close in on it.
 */
public class SteamBallista extends Construct {
    private static final EntityDataAccessor<Boolean> ANCHORED = SynchedEntityData.defineId(SteamBallista.class, EntityDataSerializers.BOOLEAN);
    private Vec3 aim;
    private int hitsWhilePlanted;
    private int hitWindow;

    public SteamBallista(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("anchor", "anchor_down", 16, 10, 6, 30, 8, true, e -> !anchored() && hasLineOfSight(e), (tg, t) -> {
            if (t == 8) {
                entityData.set(ANCHORED, true);
                sound(SoundEvents.ANVIL_PLACE, 0.8f, 0.6f);
                particles(ParticleTypes.POOF, position(), 10, 0.8, 0.02);
            }
        });
        move("unanchor", "anchor_up", 12, 30, 0, 64, 8, true, e -> anchored() && (distanceTo(e) < 5 || distanceTo(e) > 30 || !hasLineOfSight(e)), (tg, t) -> {
            if (t == 6) entityData.set(ANCHORED, false);
        });
        move("aim", "aim", 28, 40, 5, 30, 8, true, e -> anchored() && hasLineOfSight(e), (tg, t) -> {
            if (tg == null) return;
            if (t == 0) aim = position().add(facing().scale(8)).add(0, 1, 0);
            Vec3 want = lead(tg, 2);
            aim = aim.add(want.subtract(aim).scale(0.16));                 // the sight drifts onto you: cross it and it lags behind
            turnTowards(aim, 5);
            line(ParticleTypes.ELECTRIC_SPARK, muzzle(), aim, 0.9);
        }, "fire");
        move("fire", "fire", 12, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 1 && aim != null) {
                Vec3 to = aim;
                if (tg != null && tg.position().add(0, tg.getBbHeight() / 2, 0).distanceTo(aim) < 2.5)
                    to = lead(tg, distanceTo(tg) / 3.6);                    // on target: it fires where you will be
                bolt(to, 3.6f, 0, 14, true);
                sound(ModSounds.DWARVEN_SPHERE_BOW_RELEASE, 2, 0.5f);
                particles(ParticleTypes.CLOUD, muzzle(), 6, 0.2, 0.05);
            }
        }, "reload");
        move("reload", "reload", 24, 0, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 6) sound(SoundEvents.CROSSBOW_LOADING_MIDDLE, 1, 0.6f);
            if (t == 18) sound(SoundEvents.CROSSBOW_LOADING_END, 1, 0.6f);
        });
        move("scatter", "scatter", 18, 110, 4, 16, 5, true, e -> anchored() && hasLineOfSight(e), (tg, t) -> {
            if (tg == null) return;
            if (t < 2) track(tg);
            if (t == 1 || t == 7 || t == 13) {
                Vec3 base = lead(tg, distanceTo(tg) / 2.6);
                float off = (t == 1 ? -1 : t == 7 ? 0 : 1) * 12f;          // left, centre, right of where you will be
                bolt(rotate(base, off), 2.6f, 1.5f, 7, false);
            }
        });
        move("sweep", "sweep", 32, 220, 4, 24, 3, true, e -> anchored(), (tg, t) -> {
            if (t == 0 && tg != null) track(tg);
            if (t % 5 == 2) {
                float yaw = -60 + 120 * t / 32f;
                Vec3 dir = facing().yRot(-yaw * Mth.DEG_TO_RAD).scale(20);
                bolt(position().add(dir).add(0, 1, 0), 2.4f, 1, 6, false);
            }
        });
        move("kick", "attack", 15, 25, 0, 3, 6, false, e -> !anchored(), (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) hitArc(2.8, 60, dmg(), 1.0);
        });
        move("vent", "vent", 30, 240, 0, 64, 0, true, e -> true, (tg, t) -> {
            if (t == 4) sound(SoundEvents.FIRE_EXTINGUISH, 2, 0.5f);
            if (t >= 4 && t <= 26) {
                particles(ParticleTypes.CLOUD, position().add(0, 1.2, 0), 8, 1.4, 0.08);
                if (t % 5 == 0) for (LivingEntity e : foes(position(), 4.5)) {
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0));
                    e.hurt(damageSources().mobAttack(this), 2);
                }
            }
        });
        cool("sweep", 120);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 190).add(Attributes.ARMOR, 8).add(Attributes.ATTACK_DAMAGE, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    private float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    public boolean anchored() {
        return entityData.get(ANCHORED);
    }

    private Vec3 muzzle() {
        return position().add(0, 1.35, 0).add(facing().scale(1.1));
    }

    private Vec3 rotate(Vec3 point, float deg) {
        Vec3 d = point.subtract(position());
        return position().add(d.yRot(deg * Mth.DEG_TO_RAD));
    }

    private void bolt(Vec3 at, float speed, float spread, double damage, boolean pin) {
        DwarvenArrowEntity a = new DwarvenArrowEntity(ModEntities.DWARVEN_ARROW, level(), this);
        Vec3 m = muzzle();
        a.setPos(m.x, m.y, m.z);
        Vec3 d = at.subtract(m);
        a.shoot(d.x, d.y + d.horizontalDistance() * 0.04, d.z, speed, spread);
        a.setBaseDamage(damage / speed);
        a.setPierceLevel((byte) (pin ? 2 : 0));
        if (pin) a.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 5));
        level().addFreshEntity(a);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        if (hitWindow > 0 && --hitWindow == 0) hitsWhilePlanted = 0;
        getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(anchored() ? 1.0 : 0.5);
        if (anchored() && !busy()) getNavigation().stop();
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && anchored() && !level().isClientSide && ready("vent")) {
            hitWindow = 40;
            if (++hitsWhilePlanted >= 3) {                                  // pressed while planted: it vents to blind you and buy time
                hitsWhilePlanted = 0;
                stopMove();
                start("vent", getTarget());
            }
        }
        return hit;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (anchored()) return;
        if (dist < 8) {
            Vec3 away = position().subtract(target.position()).normalize().scale(6).add(position());
            getNavigation().moveTo(away.x, away.y, away.z, 1.15);
        } else if (dist > 18 || !hasLineOfSight(target)) getNavigation().moveTo(target, 1.0);
        else getNavigation().stop();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(ANCHORED, false);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        if (anchored()) return raw("aim");
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 34;
    }
}
