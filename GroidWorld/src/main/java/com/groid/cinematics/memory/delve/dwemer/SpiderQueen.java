package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.added.mebahel.dwarven.entity.ModEntities;
import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.List;

/**
 * Brass Spider Queen (Dwemer Ruin miniboss): builds Dwarven Spiders in the bay on her back and drops them through the hatch; welds her hurt workers
 * whole; her crown drives them on; she pounces where you are going, rears and slams, drops forge embers under herself, and backs off when pressed.
 */
public class SpiderQueen extends Construct {
    private static final int MAX_WORKERS = 5;
    private boolean landed = true;

    public SpiderQueen(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("bite", "attack", 15, 15, 0, 3, 6, false, e -> true, (tg, t) -> {
            if (t < 5) track(tg);
            if (t == 8) {
                sound(ModSounds.DWARVEN_SPIDER_ATTACK_1, 1, 0.8f);
                hitArc(3, 60, dmg(), 0.4);
            }
        });
        move("double", "attack_double", 40, 50, 0, 3.2, 4, false, e -> true, (tg, t) -> {
            if (t < 10 || t > 16 && t < 24) track(tg);
            if (t == 14 || t == 28) {
                sound(ModSounds.DWARVEN_SPIDER_ATTACK_DOUBLE_1, 1, 0.8f);
                hitArc(3, 70, dmg() * 0.8f, 0.5);
            }
        });
        move("pounce", "jump_attack", 35, 90, 4, 11, 4, false, e -> onGround(), (tg, t) -> {
            if (tg == null) return;
            if (t < 10) track(tg);
            if (t == 10) {                                                 // leaps for where you will be when she lands
                Vec3 to = lead(tg, 12).subtract(position());
                double h = to.horizontalDistance();
                setDeltaMovement(to.x / h * Math.min(1.3, h / 10), 0.62, to.z / h * Math.min(1.3, h / 10));
                hasImpulse = true;
                landed = false;
                sound(ModSounds.DWARVEN_SPIDER_JUMP_ATTACK, 1.2f, 0.8f);
            }
            if (t > 13 && !landed && onGround()) {
                landed = true;
                hitAround(position(), 2.8, dmg() * 1.2f, 1.0);
                particles(ParticleTypes.POOF, position(), 20, 1.2, 0.05);
                sound(SoundEvents.ANVIL_LAND, 0.8f, 0.6f);
            }
        });
        move("birth", "birth", 32, 200, 0, 40, 5, true, e -> workers().size() < MAX_WORKERS, (tg, t) -> {
            if (t == 8) sound(ModSounds.DWARVEN_SPHERE_OPEN, 1.2f, 0.7f);
            if (t == 18 || t == 24) spawnWorker(tg);
        });
        move("weld", "weld", 30, 150, 0, 40, 6, true, e -> hurtWorker() != null || getHealth() < getMaxHealth() * 0.6f, (tg, t) -> {
            LivingEntity w = hurtWorker();
            Vec3 from = position().add(0, 2.4, 0);
            if (t % 5 == 0) {
                if (w != null) {
                    w.heal(3);
                    line(ParticleTypes.ELECTRIC_SPARK, from, w.position().add(0, 0.5, 0), 0.4);
                } else heal(2);
                particles(ParticleTypes.LAVA, from, 1, 0.3, 0);
                sound(SoundEvents.FIRECHARGE_USE, 0.4f, 1.6f);
            }
        });
        move("crown_pulse", "crown_pulse", 20, 220, 0, 40, 4, true, e -> workers().size() >= 2, (tg, t) -> {
            if (t == 6) {
                sound(SoundEvents.BELL_RESONATE, 1, 1.4f);
                particles(ParticleTypes.ELECTRIC_SPARK, position().add(0, 2.6, -0.8), 30, 0.5, 0.2);
                for (DwemerSpiderEntity w : workers()) {
                    w.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 1));
                    w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 200, 0));
                    if (tg != null) w.setTarget(tg);
                }
            }
        });
        move("forge_drop", "forge_drop", 24, 160, 0, 4.5, 3, true, e -> true, (tg, t) -> {
            if (t == 10) sound(SoundEvents.BLAZE_SHOOT, 1, 0.6f);
            if (t >= 10 && t % 3 == 1) {
                particles(ParticleTypes.FLAME, position().add(0, 0.2, 0), 14, 1.6, 0.02);
                for (LivingEntity e : foes(position(), 3.2)) {
                    e.hurt(damageSources().onFire(), 3);
                    e.setSecondsOnFire(3);
                }
            }
        });
        move("rear_slam", "rear_slam", 24, 120, 0, 4, 4, true, e -> true, (tg, t) -> {
            if (t < 10) track(tg);
            if (t == 14) {
                sound(SoundEvents.ANVIL_LAND, 1, 0.5f);
                particles(ParticleTypes.POOF, position().add(facing().scale(2)), 16, 0.8, 0.03);
                for (LivingEntity e : foes(position().add(facing().scale(2)), 2.4))
                    if (e.hurt(damageSources().mobAttack(this), dmg() * 1.3f)) e.push(0, 0.7, 0);
            }
        });
        move("skitter", "skitter_back", 12, 110, 0, 2.6, 5, false, e -> getHealth() < getMaxHealth() * 0.65f, (tg, t) -> {
            if (tg != null) {
                track(tg);
                dashTowards(position().subtract(tg.position()), 0.55);
            }
        });
        cool("birth", 60);
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ARMOR, 12).add(Attributes.ARMOR_TOUGHNESS, 2)
                .add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.FOLLOW_RANGE, 40)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    private float dmg() {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    private List<DwemerSpiderEntity> workers() {
        return level().getEntitiesOfClass(DwemerSpiderEntity.class, new AABB(blockPosition()).inflate(24), LivingEntity::isAlive);
    }

    private LivingEntity hurtWorker() {
        for (DwemerSpiderEntity w : workers()) if (w.getHealth() < w.getMaxHealth() * 0.6f && w.distanceTo(this) < 10) return w;
        return null;
    }

    private void spawnWorker(LivingEntity target) {
        DwemerSpiderEntity w = ModEntities.DWARVEN_SPIDER.create(level());
        if (w == null) return;
        Vec3 back = position().subtract(facing().scale(1.6));
        w.moveTo(back.x, getY() + 0.2, back.z, getYRot() + 180, 0);
        w.setDeltaMovement(facing().scale(-0.3).add(0, 0.25, 0));
        if (target != null) w.setTarget(target);
        level().addFreshEntity(w);
        particles(ParticleTypes.POOF, back.add(0, 0.6, 0), 10, 0.4, 0.02);
        sound(ModSounds.DWARVEN_SPIDER_AMBIENT_1, 1, 1.3f);
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw(moving ? "walk" : "idle");
    }

    @Override
    protected int deathTicks() {
        return 44;
    }
}
