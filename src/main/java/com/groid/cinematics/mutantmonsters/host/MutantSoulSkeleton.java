package com.groid.cinematics.mutantmonsters.host;

import com.groid.cinematics.geckolib.host.Telegraphs;
import com.groid.cinematics.lore.helvar.Bearers;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.Units;
import fuzs.mutantmonsters.world.entity.mutant.MutantSkeleton;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Mutant Soul Skeleton: Mutant Monsters' Mutant Skeleton (its body, its bow, its ribs) in the soul-bleached bone of Helvar's castle,
 * the elite of his host. It is what he does to a soul, walking: a cage of ribs.
 * <ul>
 * <li><b>The cage.</b> When it closes its ribs round you (the mod's own grab), you are held where it keeps souls: every half second a
 * thread of yours is drawn out (magic damage, withering), and what it takes heals it and the host round it. Strike it hard enough while
 * you are held ({@link #BREAK_FREE}) and the ribs open.</li>
 * <li><b>The volley.</b> When it looses its fan of arrows, soul fire marks the ground round you too, and a breath later more come down
 * there (the archers' volley, Telegraphs): keep moving.</li>
 * <li>Nothing of Helvar's is its enemy, and fire does not take it.</li>
 * </ul>
 */
public class MutantSoulSkeleton extends MutantSkeleton {
    private static final float BREAK_FREE = 24;
    private boolean volleyDone;
    private float takenWhileHolding;
    private com.groid.cinematics.lore.helvar.army.SoulFx cage;

    public MutantSoulSkeleton(EntityType<? extends MutantSkeleton> type, Level level) {
        super(type, level);
        xpReward = 80;
        com.groid.cinematics.lore.helvar.army.SoulBlows.mark(this);
    }

    public static AttributeSupplier.Builder attributes() {
        return MutantSkeleton.registerAttributes().add(Attributes.MAX_HEALTH, 260).add(Attributes.ARMOR, 12).add(Attributes.ARMOR_TOUGHNESS, 4)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof LivingEntity le && com.groid.cinematics.lore.helvar.army.Aggro.hosts(le) || super.isAlliedTo(other);
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    /** Whoever is shut in its ribs (the mod's constrict makes them ride it). */
    private LivingEntity held() {
        for (Entity e : getPassengers()) if (e instanceof LivingEntity le && !isAlliedTo(le)) return le;
        return null;
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        LivingEntity h = held();
        if (hit && h != null && level() instanceof ServerLevel level) {
            takenWhileHolding += amount;
            if (takenWhileHolding >= BREAK_FREE) {                       // struck hard enough: the ribs open
                takenWhileHolding = 0;
                h.stopRiding();
                level.playSound(null, blockPosition(), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 2F, 0.4F);
                level.sendParticles(ParticleTypes.SOUL, h.getX(), h.getY() + 1, h.getZ(), 16, 0.4, 0.5, 0.4, 0.06);
            }
        }
        return hit;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0)                                     // the souls it keeps, glimpsed through its ribs
                level().addParticle(ParticleTypes.SOUL_FIRE_FLAME, getX() + (random.nextDouble() - 0.5), getY() + 2.2 + random.nextDouble(),
                        getZ() + (random.nextDouble() - 0.5), 0, 0.02, 0);
            return;
        }
        ServerLevel level = (ServerLevel) level();
        LivingEntity h = held();
        if (h == null) {
            takenWhileHolding = 0;
            if (cage != null && cage.isAlive()) cage.discard();
            cage = null;
        }
        else if (tickCount % 10 == 0) {
            // the cage: a thread of the soul drawn out of whoever is in it, into the host
            com.groid.cinematics.lore.helvar.army.SoulBlows.drink(this, h, com.groid.cinematics.CineConfig.HOST_DRAIN.get().floatValue(), true);
            h.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 1));
            heal(6);
            for (Mob m : level.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(14), m -> m != this && m.isAlive() && isAlliedTo(m)))
                m.heal(2);
            if (cage == null || !cage.isAlive()) cage = com.groid.cinematics.lore.helvar.army.SoulFx.stream(level, h, this, 24);
            level.playSound(null, blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1F, 0.5F + random.nextFloat() * 0.2F);
        }
        // its fan of arrows: the volley comes down round you as well
        boolean multi = getAnimation() == MULTI_SHOT_ANIMATION;
        if (multi && !volleyDone && getAnimationTick() >= 10 && getTarget() != null) {
            volleyDone = true;
            Telegraphs.volley(level, this, getTarget(), 4, 9);
        }
        if (!multi) volleyDone = false;
    }
}
