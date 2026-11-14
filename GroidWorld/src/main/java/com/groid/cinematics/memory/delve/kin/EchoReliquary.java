package com.groid.cinematics.memory.delve.kin;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.RawAnimation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Echo Reliquary (Ancient Keep summoner): a reliquary of the keep's dead that cannot move. Every foe that falls within fourteen blocks of it
 * leaves an echo; every five seconds it raises one (its ribs flare, its heart lifts) where that foe fell, glowing, at half strength: three at
 * most. When the reliquary breaks, its echoes go with it. Answer: break it first, or the room fights twice.
 */
public class EchoReliquary extends Kin {
    public static final String ECHO = "groid_echo";
    private record Fallen(EntityType<?> type, Vec3 at) {}

    private final Deque<Fallen> fallen = new ArrayDeque<>();
    private final Set<UUID> seen = new HashSet<>();
    private final List<Mob> echoes = new ArrayList<>();

    public EchoReliquary(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        move("raise", "raise", 24, 100, 0, 64, 10, true, e -> !fallen.isEmpty() && echoes.size() < 3, (tg, t) -> {
            Fallen f = fallen.peekFirst();
            if (f != null && t < 10) ring(f.at(), 1.2, t / 10.0);
            if (t == 2) play(SoundEvents.SCULK_CATALYST_BLOOM, 1.6f, 0.7f);
            if (t == 10 && f != null) raise(fallen.pollFirst(), tg);
        });
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50).add(Attributes.ARMOR, 6).add(Attributes.ATTACK_DAMAGE, 0)
                .add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.FOLLOW_RANGE, 32);
    }

    @Override
    protected int tint() {
        return 0x2FB8B0;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide) return;
        setDeltaMovement(0, getDeltaMovement().y, 0);
        if (tickCount % 5 == 0) watch();
        echoes.removeIf(m -> !m.isAlive());
        if (tickCount % 10 == 0) particles(ParticleTypes.SCULK_SOUL, position().add(0, 1.0, 0), 1, 0.3, 0.02);
    }

    /** Every foe that has just fallen near it, once: its kind and where it fell. Echoes leave no echo. */
    private void watch() {
        for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(14), m -> m.isDeadOrDying() && m instanceof Enemy && m != this)) {
            if (!seen.add(m.getUUID()) || m.getTags().contains(ECHO) || m instanceof EchoReliquary) continue;
            if (fallen.size() < 6) fallen.addLast(new Fallen(m.getType(), m.position()));
        }
        if (seen.size() > 200) seen.clear();
    }

    private void raise(Fallen f, LivingEntity tg) {
        if (!(level() instanceof ServerLevel s)) return;
        if (!(f.type().create(s) instanceof Mob m)) return;
        m.moveTo(f.at().x, f.at().y, f.at().z, random.nextFloat() * 360, 0);
        m.addTag(ECHO);
        m.setPersistenceRequired();
        m.addEffect(new MobEffectInstance(MobEffects.GLOWING, Integer.MAX_VALUE, 0, false, false));
        if (!s.addFreshEntity(m)) return;
        m.setHealth(m.getMaxHealth() * 0.5f);
        if (tg != null) m.setTarget(tg);
        echoes.add(m);
        particles(ParticleTypes.SCULK_SOUL, f.at().add(0, 0.8, 0), 20, 0.5, 0.05);
        s.playSound(null, m.blockPosition(), SoundEvents.SCULK_SHRIEKER_SHRIEK, getSoundSource(), 0.8f, 1.6f);
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        for (Mob m : echoes) {
            if (!m.isAlive()) continue;
            particles(ParticleTypes.SCULK_SOUL, m.position().add(0, 1, 0), 12, 0.4, 0.05);
            m.discard();
        }
        echoes.clear();
    }

    @Override
    protected void approach(LivingEntity target, double dist) {
        getNavigation().stop();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected RawAnimation locomotion(boolean moving) {
        return raw("idle");
    }

    @Override
    protected int deathTicks() {
        return 32;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.SCULK_CATALYST_STEP;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource src) {
        return SoundEvents.BONE_BLOCK_HIT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.BONE_BLOCK_BREAK;
    }
}
