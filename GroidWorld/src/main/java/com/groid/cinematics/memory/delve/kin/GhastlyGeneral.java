package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Ghastly General (Draugr Barrow miniboss; Fights &amp; Frights' Ghastly General, ported whole): the barrow's dead commander, crowned, caped,
 * a scimitar in his fist, floating over the floor. He calls his guard out of the barrow walls (arms raised for three seconds, then two draugr
 * rise at his side) and while any of his guard stands he is a ghost: blows pass half through him. He throws a fan of soul skulls, and he
 * steps through the dark: soul fire gathers behind you for most of a second, then he is there and cuts. Under half health he calls three.
 * Answer: cut down the guard to make him solid; turn when the soul fire gathers behind you.
 */
public class GhastlyGeneral extends Flier {
    private final List<UUID> guard = new ArrayList<>();
    private Vec3 blink;

    public GhastlyGeneral(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("summon", "Summon", 80, 360, 0, 30, 6, true, e -> guardAlive() == 0, (tg, t) -> {
            if (t % 6 == 0) particles(ParticleTypes.SOUL, position().add(0, 2.4, 0), 3, 0.5, 0.03);
            if (t == 65) raiseGuard();
        });
        move("shoot", "Shoot", 30, 50, 4, 20, 6, true, e -> hasLineOfSight(e), (tg, t) -> {
            if (t < 12) track(tg);
            if (t == 14 && tg != null) {
                Vec3 to = lead(tg, 10).subtract(getEyePosition());
                for (int i = -1; i <= 1; i++) {
                    Vec3 d = to.yRot((float) Math.toRadians(i * 14)).normalize();
                    WitherSkull s = new WitherSkull(level(), this, d.x, d.y, d.z);
                    s.setPos(getX() + d.x, getEyeY() - 0.2, getZ() + d.z);
                    level().addFreshEntity(s);
                }
                sound(SoundEvents.WITHER_SHOOT, 1.0f, 1.3f);
            }
        });
        move("blink", "Teleport", 20, 100, 4, 24, 5, true, e -> true, (tg, t) -> {
            if (t == 0 && tg != null) {
                Vec3 back = tg.position().subtract(tg.getLookAngle().multiply(1, 0, 1).normalize().scale(2.5));
                blink = level().noCollision(this, getBoundingBox().move(back.subtract(position()))) ? back : null;
                sound(SoundEvents.SOUL_ESCAPE, 1.6f, 0.6f);
            }
            if (blink == null) return;
            if (t < 16 && t % 2 == 0) particles(ParticleTypes.SOUL_FIRE_FLAME, blink.add(0, 1, 0), 6, 0.4, 0.02);
            if (t == 16) {
                particles(ParticleTypes.SOUL, position().add(0, 1, 0), 20, 0.5, 0.05);
                teleportTo(blink.x, blink.y, blink.z);
                blink = null;
            }
        }, "slash");
        move("slash", "Attack", 12, 10, 0, 3.0, 8, true, e -> true, (tg, t) -> {
            if (t < 2) track(tg);
            if (t == 3) {
                sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0f, 0.7f);
                hitArc(3.0, 70, dmg(), 0.6);
            }
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 9)
                .add(Attributes.MOVEMENT_SPEED, 0.28).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected String intro() {
        return "summon";
    }

    private int guardAlive() {
        if (!(level() instanceof ServerLevel s)) return 0;
        guard.removeIf(id -> {
            Entity e = s.getEntity(id);
            return e == null || !e.isAlive();
        });
        return guard.size();
    }

    private void raiseGuard() {
        if (!(level() instanceof ServerLevel s)) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("groidcinematics", "mb_draugr"));
        if (type == null) return;
        int n = getHealth() < getMaxHealth() / 2 ? 3 : 2;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + getYRot() * Math.PI / 180;
            Vec3 at = position().add(Math.cos(a) * 2.5, 0, Math.sin(a) * 2.5);
            Entity e = type.create(s);
            if (!(e instanceof Mob m)) continue;
            m.moveTo(at.x, getY(), at.z, getYRot(), 0);
            if (!s.noCollision(m)) m.moveTo(getX(), getY(), getZ(), getYRot(), 0);
            m.finalizeSpawn(s, s.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
            m.getTags().addAll(getTags());
            if (getTarget() != null) m.setTarget(getTarget());
            s.addFreshEntity(m);
            guard.add(m.getUUID());
            s.sendParticles(ParticleTypes.SOUL, at.x, getY() + 0.5, at.z, 20, 0.4, 0.6, 0.4, 0.05);
        }
        sound(SoundEvents.WITHER_SKELETON_AMBIENT, 1.4f, 0.6f);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && tickCount % 8 == 0 && guardAlive() > 0)                // a ghost while his guard stands
            particles(ParticleTypes.SOUL, position().add(0, 1.2, 0), 2, 0.5, 0.02);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (!level().isClientSide && guardAlive() > 0) {
            amount *= 0.5f;
            particles(ParticleTypes.SOUL, position().add(0, 1.2, 0), 6, 0.4, 0.05);
        }
        return super.hurt(src, amount);
    }

    @Override
    protected double preferredRange() {
        return 2.4;
    }

    @Override
    protected double hover() {
        return 0.4;
    }

    @Override
    protected int tint() {
        return 0x8FD8FF;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("Fly");
    }

    @Override
    protected int deathTicks() {
        return 40;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.WITHER_SKELETON_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.WITHER_SKELETON_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.WITHER_SKELETON_DEATH;
    }
}
