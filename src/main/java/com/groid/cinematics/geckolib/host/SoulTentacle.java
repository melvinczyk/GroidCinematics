package com.groid.cinematics.geckolib.host;

import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.SoulFx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * A soul tentacle: Block Factory's ghost tentacle (the Kraken's), drowned in soul-light, that rises through the ground under whoever
 * Helvar's servants mean to take a soul from. <b>It grips</b> (they cannot walk away), and while it holds, the soul is drawn out of them
 * along a stream of souls into whoever called it (damage that no armour turns, healing the caller). Cut it down and it lets go.
 * Nothing in the ledger: it is a working of the host, not one of it.
 */
public class SoulTentacle extends KeptMob implements HostEntities.Ephemeral {
    public static final int RISE = 26, REACH_AT = 36;
    private UUID caster, victim;
    private int holdTicks = 60, gripAt = -1, endAt = -1;
    private float drain = 0.06F;
    private SoulFx stream;
    private boolean ended;

    public SoulTentacle(EntityType<? extends Monster> type, Level level) {
        super(type, level, "soul_tentacle");
        xpReward = 0;
        noCulling = true;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(70, 0, 0, 0).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    /**
     * A tentacle rises at {@code at} (where it was shown), for {@code victim}, called by {@code caster}: it grips for {@code hold} ticks and draws {@code drainFraction} of the
     * victim's life a second tenth. Null if the tentacle's mod is absent.
     */
    public static SoulTentacle grab(ServerLevel level, LivingEntity caster, LivingEntity victim, net.minecraft.world.phys.Vec3 at, int hold, float drainFraction) {
        if (HostMobs.TENTACLE == null) return null;
        SoulTentacle t = HostMobs.TENTACLE.get().create(level);
        if (t == null) return null;
        t.caster = caster.getUUID();
        t.victim = victim.getUUID();
        t.holdTicks = hold;
        t.drain = drainFraction;
        // it rises just behind where they stand (away from who called it), so it looms over them rather than swallowing the view
        net.minecraft.world.phys.Vec3 away = at.subtract(caster.position()).multiply(1, 0, 1);
        away = away.lengthSqr() < 1e-4 ? net.minecraft.world.phys.Vec3.ZERO : away.normalize().scale(1.2);
        t.moveTo(at.x + away.x, at.y, at.z + away.z, caster.getYRot() + 180F, 0);
        level.addFreshEntity(t);
        return t;
    }

    @Override
    protected void registerGoals() {}

    @Override
    protected String[] moves() {
        return new String[]{"spawn", "attack", "despawn"};
    }

    @Override
    protected int deathTicks() {
        return 30;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void knockback(double strength, double x, double z) {}

    @Override
    public boolean shouldDropExperience() {
        return false;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide() || isDeadOrDying()) return;
        LivingEntity v = victim != null && server().getEntity(victim) instanceof LivingEntity le ? le : null;
        LivingEntity c = caster != null && server().getEntity(caster) instanceof LivingEntity le ? le : null;
        if (tickCount == 1) {
            act("spawn");
            sound(SoundEvents.ROOTED_DIRT_BREAK, 1.6F, 0.5F);
            sound(SoundEvents.SOUL_ESCAPE, 1.2F, 0.5F);
        }
        if (v == null || !v.isAlive() || c == null || !c.isAlive()) {
            release();
            return;
        }
        if (gripAt < 0) {
            if (tickCount < RISE) {
                // under the ground it follows them a little: they have a moment to see it and move
                return;
            }
            if (tickCount == RISE) act("attack");
            getLookControl().setLookAt(v, 60F, 60F);
            if (tickCount >= REACH_AT) {
                if (v.distanceTo(this) < 2.4 + v.getBbWidth()) {
                    gripAt = tickCount;
                    endAt = tickCount + holdTicks;
                    stream = SoulFx.stream(server(), v, c, holdTicks);
                    sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.5F, 0.6F);
                    sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1F, 1.4F);
                } else release();                          // they were not where it struck
            }
            return;
        }
        // held
        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 6, true, false));
        v.setDeltaMovement(0, Math.min(0, v.getDeltaMovement().y), 0);
        v.hurtMarked = true;
        if (v.distanceTo(this) > 1.5) {
            var pull = position().subtract(v.position()).multiply(1, 0, 1).scale(0.35);
            v.setPos(v.getX() + pull.x, v.getY(), v.getZ() + pull.z);
        }
        if ((tickCount - gripAt) % 10 == 5) {
            float take = com.groid.cinematics.lore.helvar.army.SoulBlows.drink(c, v, Math.max(0.05F, drain), true);
            if (take > 0) {
                c.heal(take * 1.5F);
                sound(SoundEvents.SOUL_ESCAPE, 1.4F, 0.5F + random.nextFloat() * 0.3F);
            }
        }
        if (tickCount >= endAt) release();
    }

    /** Lets go: it sinks back into the ground. */
    private void release() {
        if (ended) return;
        ended = true;
        if (stream != null && stream.isAlive()) stream.discard();
        if (!isDeadOrDying()) {
            act("despawn");
            hurt(damageSources().genericKill(), 1000F);
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (!level().isClientSide()) {
            ended = true;
            if (stream != null && stream.isAlive()) stream.discard();
        }
    }

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        // it is untouchable while it comes up and strikes: afterwards it can be cut down
        return (tickCount < REACH_AT && !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) || super.isInvulnerableTo(source);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.SCULK_CLICKING;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.SOUL_ESCAPE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected void clientFx() {}
}
