package com.groid.cinematics.gear.armor.power;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;
import java.util.UUID;

/**
 * What a wearer raised (Helvar's ledger) fights for: what its keeper strikes, what strikes its keeper, and hostile things near them; it keeps
 * at their heels, and when its time is up it goes back into the ground. Its old target goals are taken away when it is raised
 * ({@link #raise}).
 */
public final class KeptGuard extends TargetGoal {
    public static final String UNTIL = "GroidKeptUntil";
    private final UUID owner;
    private int next;

    private KeptGuard(Mob mob, UUID owner) {
        super(mob, false, false);
        this.owner = owner;
        setFlags(EnumSet.of(Flag.TARGET));
    }

    /** {@code mob} is {@code owner}'s now, for {@code ticks}: it hunts for them, follows them, and never turns on them or theirs. */
    public static void raise(PathfinderMob mob, Player owner, int ticks) {
        mob.getPersistentData().putUUID(Powers.OWN, owner.getUUID());
        mob.getPersistentData().putLong(UNTIL, mob.level().getGameTime() + ticks);
        mob.targetSelector.removeAllGoals(g -> true);
        mob.targetSelector.addGoal(1, new KeptGuard(mob, owner.getUUID()));
        mob.goalSelector.addGoal(6, new Heel(mob, owner.getUUID()));
        mob.setPersistenceRequired();
    }

    private Player owner() {
        return mob.level().getPlayerByUUID(owner);
    }

    @Override
    public boolean canUse() {
        if (mob.level().getGameTime() > mob.getPersistentData().getLong(UNTIL)) {
            if (mob.level() instanceof ServerLevel level) {
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.SOUL, mob.getX(), mob.getY() + 1, mob.getZ(), 16, 0.3, 0.6, 0.3, 0.02);
                level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.SOUL_ESCAPE, net.minecraft.sounds.SoundSource.NEUTRAL, 1F, 0.6F);
            }
            mob.discard();
            return false;
        }
        if (--next > 0) return false;
        next = 10;
        Player p = owner();
        if (p == null) return false;
        LivingEntity want = pick(p);
        if (want == null || want == mob.getTarget()) return false;
        targetMob = want;
        return true;
    }

    private LivingEntity pick(Player p) {
        if (ok(p, p.getLastHurtMob())) return p.getLastHurtMob();
        if (ok(p, p.getLastHurtByMob())) return p.getLastHurtByMob();
        LivingEntity best = null;
        double bd = 14 * 14;
        for (LivingEntity v : mob.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(14), v -> v instanceof Enemy && ok(p, v))) {
            double d = v.distanceToSqr(p);
            if (d < bd) {
                bd = d;
                best = v;
            }
        }
        return best;
    }

    private boolean ok(Player p, LivingEntity v) {
        return v != null && v != mob && Powers.isFoe(p, v) && v.distanceToSqr(p) < 24 * 24;
    }

    @Override
    public boolean canContinueToUse() {
        if (mob.level().getGameTime() > mob.getPersistentData().getLong(UNTIL)) return false;   // canUse lays it down next tick
        return super.canContinueToUse();
    }

    @Override
    public void start() {
        mob.setTarget(targetMob);
        super.start();
    }

    /** Keeps near its keeper when there is nothing to fight; too far behind, it comes up out of the ground beside them. */
    private static final class Heel extends Goal {
        private final PathfinderMob mob;
        private final UUID owner;

        Heel(PathfinderMob mob, UUID owner) {
            this.mob = mob;
            this.owner = owner;
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            Player p = mob.level().getPlayerByUUID(owner);
            return p != null && mob.getTarget() == null && mob.distanceToSqr(p) > 6 * 6;
        }

        @Override
        public void tick() {
            Player p = mob.level().getPlayerByUUID(owner);
            if (p == null) return;
            if (mob.distanceToSqr(p) > 28 * 28) mob.teleportTo(p.getX() + mob.getRandom().nextGaussian(), p.getY(), p.getZ() + mob.getRandom().nextGaussian());
            else mob.getNavigation().moveTo(p, 1.2);
        }
    }
}
