package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

/**
 * Dwarven Sphere Prime (Dwemer Ruin miniboss): bow and blade at once, a shield on each forearm. Raises its guard when you draw a bow or a shot
 * flies at it, and a heavy blow breaks the guard into a stagger; rolls up and rams; whirls when crowded; vents steam and overdrives when hurt.
 */
public class SpherePrime extends Construct {
    private int guardTicks;
    private boolean overdriven;

    public SpherePrime(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("slash", "attack1", 30, 20, 0, 3.6, 6, false, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 12) {
                sound(ModSounds.SWING, 1, 1);
                hitArc(3.4, 70, dmg(), 0.6);
            }
        });
        move("double_slash", "attack_double", 40, 50, 0, 3.6, 4, false, e -> true, (tg, t) -> {
            if (t < 10 || t > 16 && t < 24) track(tg);                   // the second cut re-aims at where you stepped to
            if (t == 12 || t == 26) {
                sound(ModSounds.SWING, 1, t == 12 ? 1 : 1.2f);
                hitArc(3.4, 75, dmg() * 0.85f, 0.5);
            }
        });
        move("shield_bash", "shield_bash", 16, 70, 0, 4.5, 3, false, e -> true, (tg, t) -> {
            if (t < 6) track(tg);
            if (t == 6 && tg != null) dashTowards(tg.position().subtract(position()), 0.9);
            if (t == 8 && hitArc(2.8, 60, dmg() * 0.7f, 1.6) > 0)
                for (LivingEntity e : foes(position().add(facing().scale(1.8)), 1.8)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
        });
        move("volley", "volley", 32, 90, 5, 22, 5, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (tg == null) return;
            track(tg);
            if (t == 4) sound(ModSounds.DWARVEN_SPHERE_BOW_DRAW, 1, 1);
            if (t == 8 || t == 13 || t == 18 || t == 23) {
                double d = distanceTo(tg);
                shoot(lead(tg, d / 2.6), 2.6f, t == 23 ? 0 : 2.5f);      // leads you by its flight time; the last shot is dead on
            }
        });
        move("ram", "sm_move_forward", 34, 160, 6, 18, 3, false, e -> hasLineOfSight(e), (tg, t) -> {
            if (tg == null) return;
            if (t < 8) {
                track(tg);
                getNavigation().stop();
                return;
            }
            Vec3 want = lead(tg, 6).subtract(position());
            Vec3 now = getDeltaMovement().multiply(1, 0, 1);
            Vec3 dir = now.lengthSqr() < 0.01 ? want : now.normalize().scale(0.8).add(want.normalize().scale(0.2));   // steers, but wide
            dashTowards(dir, 0.75);
            turnTowards(position().add(dir), 12);
            if (hitArc(1.6, 80, dmg() * 1.3f, 1.8) > 0) stopMove();
            else if (horizontalCollision && t > 12) {                    // hit a wall: stunned
                hurt(damageSources().generic(), 2);
                stopMove();
                start("stagger", tg);
            }
        });
        move("blade_whirl", "blade_whirl", 24, 150, 0, 4, 3,
                true, e -> getHealth() < getMaxHealth() * 0.7f || foes(position(), 4).size() > 1, (tg, t) -> {
            if (t >= 6 && t <= 21 && t % 4 == 1) {
                sound(ModSounds.SWING, 1, 0.8f + t * 0.02f);
                hitAround(position(), 3.6, dmg() * 0.6f, 0.8);
            }
        });
        move("vent", "vent", 30, 300, 0, 6, 2, true, e -> getHealth() < getMaxHealth() * 0.5f, (tg, t) -> {
            if (t == 6) sound(SoundEvents.FIRE_EXTINGUISH, 1.5f, 0.6f);
            if (t >= 6 && t <= 24) {
                particles(ParticleTypes.CLOUD, position().add(0, 2.2, 0.3), 6, 0.6, 0.06);
                if (t % 4 == 0) hitAround(position(), 3.2, 3, 0.3);
            }
        });
        move("overdrive", "overdrive", 20, 100000, 0, 64, 100, true, e -> !overdriven && getHealth() < getMaxHealth() * 0.4f, (tg, t) -> {
            overdriven = true;
            if (t == 8) {
                sound(SoundEvents.BEACON_POWER_SELECT, 1.5f, 0.6f);
                addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 40, 1));
                addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 40, 0));
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 2.5, 0), 40, 0.8, 0.2);
            }
        });
        move("guard", "guard", 40, 40, 0, 64, 0, false, e -> true, (tg, t) -> {
            if (tg != null) track(tg);
            getNavigation().stop();
        });
        move("stagger", "stagger", 22, 0, 0, 64, 0, true, e -> true, (tg, t) -> {});
        cool("ram", 100);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 220).add(Attributes.ARMOR, 10).add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.ATTACK_DAMAGE, 10).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7);
    }

    private float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private void shoot(Vec3 at, float speed, float spread) {
        DwarvenArrowEntity a = new DwarvenArrowEntity(ModEntities.DWARVEN_ARROW, level(), this);
        a.setPos(getX(), getY() + 2.1, getZ());
        Vec3 d = at.subtract(a.position());
        a.shoot(d.x, d.y + d.horizontalDistance() * 0.08, d.z, speed, spread);
        a.setBaseDamage(4);
        level().addFreshEntity(a);
        sound(ModSounds.DWARVEN_SPHERE_BOW_RELEASE, 1, 0.9f + random.nextFloat() * 0.2f);
    }

    /** Guards when you draw a bow at it, or when a shot is in the air towards it. */
    @Override
    protected boolean react(LivingEntity target, double dist) {
        if (!ready("guard")) return false;
        boolean aiming = target.isUsingItem() && target.getUseItem().getItem() instanceof ProjectileWeaponItem && dist > 4;
        boolean incoming = !level().getEntitiesOfClass(Projectile.class, getBoundingBox().inflate(6),
                p -> p.getOwner() != this && p.getDeltaMovement().dot(position().subtract(p.position())) > 0).isEmpty();
        if (aiming || incoming) {
            start("guard", target);
            guardTicks = 40;
            return true;
        }
        return false;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if ("guard".equals(doing()) && src.getSourcePosition() != null) {
            Vec3 from = src.getSourcePosition().subtract(position()).multiply(1, 0, 1);
            boolean front = from.lengthSqr() > 1e-4 && from.normalize().dot(facing()) > 0.2;
            if (front) {
                if (amount >= 9 && src.getDirectEntity() instanceof LivingEntity) {           // a heavy melee blow breaks the guard
                    stopMove();
                    start("stagger", getTarget());
                    sound(SoundEvents.SHIELD_BREAK, 1, 0.8f);
                    return super.hurt(src, amount * 1.2f);
                }
                sound(SoundEvents.SHIELD_BLOCK, 1, 0.9f);
                return super.hurt(src, amount * (src.getDirectEntity() instanceof Projectile ? 0.1f : 0.4f));
            }
        }
        if ("stagger".equals(doing())) amount *= 1.4f;
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 3;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "move_forward" : "idle_combat");
    }

    @Override
    protected int deathTicks() {
        return 44;
    }
}
