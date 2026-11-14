package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.List;

/**
 * Dwarven Bellows (Dwemer Ruin support): a Sphere carrying a forge bellows on its back. It hangs back behind the line and pumps: the board
 * drives down twice and each stroke breathes a ring of hot steam that mends every construct within six blocks and hastens them. The
 * bellows is its weak point: blows from behind land x1.75, and a hard one (5+) punctures it: it leaks steam and cannot pump for ten seconds.
 * Answer: get round it, or kill it before the fight drags on.
 */
public class DwarvenBellows extends Kin {
    private int puncturedUntil;

    public DwarvenBellows(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("pump", "pump", 28, 90, 0, 18, 10, true, e -> tickCount >= puncturedUntil && !allies(true).isEmpty(), (tg, t) -> {
            if (t == 0) sound(SoundEvents.FIRE_EXTINGUISH, 0.9f, 0.6f);
            if (t == 7 || t == 19) breathe();
        });
        move("punch", "attack1", 30, 24, 0, 2.6, 6, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 16) hitArc(2.6, 55, dmg(), 0.7);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 24);
    }

    /** Constructs (any dungeon foe) within six blocks; hurt ones only when asked. */
    private List<Mob> allies(boolean hurtOnly) {
        return level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(6),
                m -> m != this && m.isAlive() && friend(m) && (!hurtOnly || m.getHealth() < m.getMaxHealth() * 0.9f));
    }

    private void breathe() {
        sound(SoundEvents.LAVA_EXTINGUISH, 1.2f, 0.7f);
        Vec3 c = position().add(0, 1.6, 0);
        particles(ParticleTypes.CLOUD, c.add(facing().scale(-0.6)), 18, 0.4, 0.08);
        for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2 * i / 24;
            particles(ParticleTypes.CLOUD, position().add(Math.cos(a) * 3, 0.4, Math.sin(a) * 3), 1, 0.2, 0.02);
        }
        heal(1);
        for (Mob m : allies(false)) {
            m.heal(3);
            m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 0));
            particles(ParticleTypes.HAPPY_VILLAGER, m.position().add(0, m.getBbHeight(), 0), 2, 0.3, 0);
        }
    }

    private boolean fromBehind(Entity by) {
        if (by == null) return false;
        Vec3 to = by.position().subtract(position()).multiply(1, 0, 1);
        return to.lengthSqr() > 0.01 && to.normalize().dot(facing()) < -0.3;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide || !fromBehind(src.getDirectEntity() != null ? src.getDirectEntity() : src.getEntity())) return super.hurt(src, amount);
        if (amount >= 5 && tickCount >= puncturedUntil) {
            puncturedUntil = tickCount + 200;
            sound(SoundEvents.FIRE_EXTINGUISH, 1.4f, 1.4f);
            if ("pump".equals(doing())) stopMove();
        }
        return super.hurt(src, amount * 1.75f);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount < puncturedUntil && tickCount % 4 == 0)
            particles(ParticleTypes.POOF, position().add(0, 2.0, 0).add(facing().scale(-0.5)), 1, 0.1, 0.02);
    }

    @Override
    protected double preferredRange() {
        return getTarget() != null && !allies(false).isEmpty() ? 6 : 2.2;
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        if (dist < 3.5 && !allies(false).isEmpty()) {
            Vec3 away = position().subtract(target.position()).multiply(1, 0, 1).normalize().scale(4);
            getNavigation().moveTo(getX() + away.x, getY(), getZ() + away.z, 1.0);
            return;
        }
        super.approach(target, dist);
    }

    @Override
    protected int tint() {
        return 0xE8A33A;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "move_forward" : "idle_combat");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PISTON_EXTEND;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.COPPER_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.COPPER_BREAK;
    }
}
