package com.groid.cinematics.compat.holyhell;

import com.dead_comedian.holyhell.entity.HereticEntity;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * <b>The Zealot</b> (HolyHell's Heretic, gilded, its eyes crimson): the cult's hound. They run in packs over an altar's land, and they <b>take what lives there</b>.
 * <ul>
 * <li>With no player to hunt it seeks a beast (a cow, a sheep, a horse a player left out, a villager) within 24 blocks, takes it on its back and runs. Near its
 *     altar it carries it up to the dais; far from it, it runs from whoever chases it and, a while later, sinks into the ground with it. Either way the altar has
 *     its sacrifice ({@link Calling#sacrifice}): the rite quickens, or what the altar called grows stronger. Kill it before then and the beast goes free.</li>
 * <li>Its bite stuns (HolyHell's own); it strikes through armour.</li>
 * <li><b>The Pounce</b>: at 5-14 blocks a gold line runs to its quarry; it leaps along it.</li>
 * <li>A raid's Zealots march on a player's base ({@link #march}) and take its animals.</li>
 * </ul>
 */
public class Zealot extends HereticEntity {
    private static final int CARRY_TICKS = 220;

    @Nullable private BlockPos objective;
    @Nullable private UUID chosen;
    private int carried, pounceAt = -1, nextPounce = 80, nextLook;
    private Vec3 pounceTo = Vec3.ZERO;

    public Zealot(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        xpReward = 25;
    }

    public static AttributeSupplier.Builder attributes() {
        return OccultMob.stats(260, 14, 18, 0.42).add(Attributes.FOLLOW_RANGE, 40);
    }

    /** A raid's: it marches on {@code at} when it has nothing else to do. */
    public void march(BlockPos at) {
        objective = at;
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, this.new HereticAttackGoal(this, 1.25, true));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8F));
        goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, OccultMob.class).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, Cult::prey));
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return OccultMob.isHand(other) || super.isAlliedTo(other);
    }

    @Override
    public boolean doHurtTarget(Entity t) {
        boolean hit = t.hurt(Cult.working(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE));
        if (hit) playSound(SoundEvents.RAVAGER_ATTACK, 1F, 1.2F);
        setAggressive(true);                                                      // HolyHell's attack clip
        return hit;
    }

    /** Carrying, it hunts nothing: it runs. */
    @Override
    public void setTarget(@Nullable LivingEntity t) {
        if (t != null && captive() != null) return;
        super.setTarget(t);
    }

    @Nullable
    private LivingEntity captive() {
        return getFirstPassenger() instanceof LivingEntity l ? l : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) Cult.orphaned(this);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!(level() instanceof ServerLevel sl)) return;
        LivingEntity cap = captive();
        if (cap != null) {
            carry(sl, cap);
            return;
        }
        LivingEntity t = getTarget();
        if (t != null && t.isAlive()) {
            pounce(sl, t);
            return;
        }
        pounceAt = -1;
        if (tickCount >= nextLook) seek(sl);
    }

    // ------------------------------------------------------------------ taking

    /** No player to hunt: the nearest beast within 24 that no one rides and nothing tames, or the raid's objective. */
    private void seek(ServerLevel sl) {
        nextLook = tickCount + 20;
        Mob prey = chosen == null ? null : sl.getEntity(chosen) instanceof Mob m && m.isAlive() && !m.isPassenger() ? m : null;
        if (prey == null) {
            List<Mob> near = sl.getEntitiesOfClass(Mob.class, getBoundingBox().inflate(24, 6, 24), Zealot::takeable);
            near.sort((a, b) -> Double.compare(a.distanceToSqr(this), b.distanceToSqr(this)));
            prey = near.isEmpty() ? null : near.get(0);
            chosen = prey == null ? null : prey.getUUID();
        }
        if (prey == null) {
            if (objective != null && objective.distSqr(blockPosition()) > 36) getNavigation().moveTo(objective.getX() + 0.5, objective.getY(), objective.getZ() + 0.5, 1.0);
            return;
        }
        if (distanceToSqr(prey) < 2.6 * 2.6) {
            prey.stopRiding();
            prey.startRiding(this, true);
            prey.setTarget(null);
            prey.getNavigation().stop();
            chosen = null;
            carried = 0;
            sl.playSound(null, blockPosition(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.4F, 0.6F);
            HandCast.sendNear(sl, HandCast.SIGIL, position(), position(), 1.4, 12);
        } else getNavigation().moveTo(prey, 1.25);
    }

    static boolean takeable(Mob m) {
        if (!m.isAlive() || m.isPassenger() || m.isVehicle() || OccultMob.isHand(m) || m.hasCustomName()) return false;
        if (m instanceof TamableAnimal ta && ta.isTame()) return false;
        return m instanceof Animal || m instanceof AbstractVillager;
    }

    /** Carrying: up to the altar's dais when it is near, else away from whoever chases it, then down into the ground with it. */
    private void carry(ServerLevel sl, LivingEntity cap) {
        setTarget(null);
        carried++;
        UUID site = Cult.site(this);
        BlockPos altar = null;
        if (site != null) for (Calling.Altar a : Calling.living(sl.getServer())) if (a.id().equals(site)) altar = a.pos();
        if (carried % 10 == 0) HandFx.line(sl, position().add(0, 0.2, 0), position().add(getDeltaMovement().multiply(6, 0, 6)).add(0, 0.2, 0), HandFx.GOLD);
        if (altar != null && altar.distSqr(blockPosition()) < 48 * 48) {
            if (altar.distSqr(blockPosition()) < 5 * 5) {
                give(sl, cap, site);
                return;
            }
            if (carried % 20 == 1) getNavigation().moveTo(altar.getX() + 0.5, altar.getY() + 1, altar.getZ() + 0.5, 1.35);
            return;
        }
        if (carried >= CARRY_TICKS) {
            give(sl, cap, site);
            return;
        }
        if (carried % 20 == 1) {
            Player chaser = sl.getNearestPlayer(this, 32);
            Vec3 away = chaser == null ? getLookAngle() : position().subtract(chaser.position()).multiply(1, 0, 1).normalize();
            Vec3 to = position().add(away.scale(14));
            getNavigation().moveTo(to.x, to.y, to.z, 1.4);
        }
    }

    /** The beast goes into the ground: the altar has it. */
    private void give(ServerLevel sl, LivingEntity cap, @Nullable UUID site) {
        cap.stopRiding();
        Vec3 at = cap.position();
        HandCast.sendNear(sl, HandCast.PILLAR, at, at, 1.0, 22);
        sl.playSound(null, BlockPos.containing(at), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2F, 0.5F);
        cap.discard();                                                            // no drops: it is the altar's
        if (site != null) Calling.sacrifice(sl, site, at);
        carried = 0;
        if (Calling.living(sl.getServer()).stream().noneMatch(a -> a.id().equals(site) && a.pos().distSqr(blockPosition()) < 48 * 48)) Cult.sink(this);
    }

    // ------------------------------------------------------------------ the Pounce

    private void pounce(ServerLevel sl, LivingEntity t) {
        double d = distanceTo(t);
        if (pounceAt < 0) {
            if (tickCount < nextPounce || d < 5 || d > 14 || !onGround()) return;
            pounceAt = 0;
            pounceTo = t.position();
            getNavigation().stop();
            sl.playSound(null, blockPosition(), SoundEvents.WOLF_GROWL, SoundSource.HOSTILE, 1.5F, 0.6F);
        }
        pounceAt++;
        if (pounceAt <= 12) {
            pounceTo = pounceTo.lerp(t.position(), 0.2);
            getNavigation().stop();
            getLookControl().setLookAt(pounceTo);
            if (pounceAt % 4 == 1) HandFx.line(sl, position().add(0, 0.1, 0), pounceTo.add(0, 0.1, 0), HandFx.GOLD);
            return;
        }
        if (pounceAt == 13) {
            Vec3 v = pounceTo.subtract(position());
            Vec3 flat = v.multiply(1, 0, 1).normalize();
            setDeltaMovement(flat.scale(Math.min(2.2, 0.55 + v.horizontalDistance() * 0.16)).add(0, 0.55, 0));
            hurtMarked = true;
        }
        if (pounceAt > 13 && pounceAt < 30) {
            for (Player p : Cult.players(sl, position(), 1.8, 2)) {
                p.hurt(Cult.working(this), (float) (getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3));
                Cult.weigh(p, 30, 2);
                pounceAt = 30;
            }
        }
        if (pounceAt >= 30 || pounceAt > 14 && onGround()) {
            pounceAt = -1;
            nextPounce = tickCount + 90 + random.nextInt(40);
        }
    }

    // ------------------------------------------------------------------ what it is

    @Override
    public void die(DamageSource source) {
        ejectPassengers();                                                        // what it carried goes free
        super.die(source);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean causeFallDamage(float d, float m, DamageSource s) {
        return false;
    }

    @Override
    public double getPassengersRidingOffset() {
        return getBbHeight() * 0.9;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        if (objective != null) t.put("Objective", NbtUtils.writeBlockPos(objective));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Objective")) objective = NbtUtils.readBlockPos(t.getCompound("Objective"));
    }
}
