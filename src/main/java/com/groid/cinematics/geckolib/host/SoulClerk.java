package com.groid.cinematics.geckolib.host;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;
import java.util.UUID;

/**
 * The Soul Clerk: Helvar's scribe of the kept, a crowned skeleton drifting in a robe that trails to nothing, his ledger open on its arm.
 * It never comes to blows. It keeps its distance and points its quill at you: a thread of your soul is drawn out across the field
 * (you see it coming; break its line of sight and the thread snaps), it is written in, and what it took heals the host.
 * <p>
 * Each soul it takes <b>enters</b> you in the ledger. At {@link #SENTENCE} entries you are <b>sentenced</b>: a third of your life, and
 * withering. Killing the clerk strikes your name out. Entries fade a minute after the last.
 */
public class SoulClerk extends KeptMob {
    public static final int STEAL_WIND = 30, SENTENCE = 3;
    private static final String ENTRIES = "GroidEntered", ENTRY_BY = "GroidEnteredBy", ENTRY_AT = "GroidEnteredAt";
    private int stealAt = -1, nextSteal = 60;
    private UUID victim;
    private com.groid.cinematics.lore.helvar.army.SoulFx thread;

    public SoulClerk(EntityType<? extends Monster> type, Level level) {
        super(type, level, "soul_clerk");
        xpReward = 30;
    }

    public static AttributeSupplier.Builder attributes() {
        return kept(110, 6, 2, 0.26).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.6);
    }

    @Override
    protected String walkName() {
        return "move";
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new Keep());
    }

    @Override
    protected String[] moves() {
        return new String[]{"steal"};
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0)
                level().addParticle(random.nextInt(4) == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME, getRandomX(0.5), getY() + 0.3, getRandomZ(0.5), 0, -0.01, 0);
            return;
        }
        if (stealAt < 0) return;
        Player p = victim == null ? null : level().getPlayerByUUID(victim);
        if (p == null || !p.isAlive() || p.distanceTo(this) > 30 || !hasLineOfSight(p)) {          // the thread snaps
            stealAt = -1;
            dropThread();
            sound(SoundEvents.CHAIN_BREAK, 1F, 0.6F);
            return;
        }
        if (tickCount < stealAt) return;
        stealAt = -1;
        dropThread();
        float take = Math.max(5F, p.getMaxHealth() * 0.15F);
        p.hurt(damageSources().indirectMagic(this, this), take);
        heal(getMaxHealth() * 0.08F);
        for (Mob m : level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(18), m -> m != this && m.isAlive() && isAlliedTo(m)))
            m.heal(m.getMaxHealth() * 0.08F);
        sound(SoundEvents.SOUL_ESCAPE, 2F, 0.5F);
        enter(p);
    }

    private void dropThread() {
        if (thread != null && thread.isAlive()) thread.discard();
        thread = null;
    }

    /** Writes the player in; at {@link #SENTENCE} the sentence is carried out. */
    private void enter(Player p) {
        CompoundTag d = p.getPersistentData();
        long now = level().getGameTime();
        int n = now - d.getLong(ENTRY_AT) > 20 * 60 ? 1 : d.getInt(ENTRIES) + 1;
        d.putLong(ENTRY_AT, now);
        d.putString(ENTRY_BY, getStringUUID());
        if (n >= SENTENCE) {
            d.putInt(ENTRIES, 0);
            p.hurt(damageSources().indirectMagic(this, this), p.getMaxHealth() * 0.33F);
            p.addEffect(new MobEffectInstance(MobEffects.WITHER, 140, 2));
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
            sound(SoundEvents.WITHER_SPAWN, 1F, 1.6F);
        } else {
            d.putInt(ENTRIES, n);
        }
    }

    @Override
    public void die(DamageSource src) {
        super.die(src);
        if (level().isClientSide()) return;
        for (Player p : level().players()) {
            if (getStringUUID().equals(p.getPersistentData().getString(ENTRY_BY)) && p.getPersistentData().getInt(ENTRIES) > 0) {
                p.getPersistentData().putInt(ENTRIES, 0);
            }
        }
    }

    /** Never close enough to be struck, never so far it cannot reach you; it draws when it sees you. */
    private final class Keep extends Goal {
        private int repath;

        Keep() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity t = getTarget();
            return t != null && t.isAlive();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            getLookControl().setLookAt(t, 30F, 30F);
            if (stealAt >= 0) {
                getNavigation().stop();
                return;
            }
            double d = distanceTo(t);
            if (--repath <= 0) {
                repath = 10;
                if (d < 10) {
                    Vec3 away = DefaultRandomPos.getPosAway(SoulClerk.this, 12, 5, t.position());
                    if (away != null) getNavigation().moveTo(away.x, away.y, away.z, 1.15);
                } else if (d > 18) getNavigation().moveTo(t, 0.9);
                else getNavigation().stop();
            }
            if (t instanceof Player p && tickCount >= nextSteal && d < 26 && hasLineOfSight(p)) {
                stealAt = tickCount + STEAL_WIND;
                victim = p.getUUID();
                nextSteal = tickCount + 20 * 9 + random.nextInt(60);
                play("steal", STEAL_WIND + 10);
                dropThread();
                thread = com.groid.cinematics.lore.helvar.army.SoulFx.stream(server(), p, SoulClerk.this, STEAL_WIND + 4);
                sound(SoundEvents.SCULK_SHRIEKER_SHRIEK, 1.2F, 0.6F);
            }
        }
    }
}
