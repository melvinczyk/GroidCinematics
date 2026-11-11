package com.groid.cinematics.added.antarchy.entity.basilisk;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Basilisk's mind and its new moves (docs/ANTARCHY_OVERHAUL.md, the Basilisk: looking at it is the mistake). The brain picks by fit:
 * its bite (the cone it had), Strike (the neck drawn back into an S and shot out eight blocks at where the target is going, its body following
 * through; it hangs extended after, the opening), Coil (the tail sweeps round and closes its ring on a target at its back or flank, which it
 * squeezes three times) and, once below half health, Shed (it leaves its skin where it lay and slips off unseen to strike from the side). Its gaze
 * stays its own (the entity's hiss): the brain makes it readable (`basilisk_glare`, a cone of light from the eyes while it charges) and, when it
 * lands, crusts the ground under the victim to stone for a while. Temperament: patient and still, then sudden.
 */
final class BasiliskBrain {
    static final double SCALE = 1.0;
    static final int LAG = 3;          // brain_action's blend

    static final int NONE = 0, STRIKE = 1, COIL = 2, SHED = 3;

    static final List<Reach.Pt> HEAD = List.of(new Reach.Pt("neck_1", 0, 18, -40), new Reach.Pt("neck_2", 0, 30, -38), new Reach.Pt("neck_3", 0, 40, -40),
            new Reach.Pt("head", 0, 45, -50), new Reach.Pt("head", 0, 42, -62));
    static final List<Reach.Pt> TAIL = List.of(new Reach.Pt("tail_2", 0, 10, 40), new Reach.Pt("tail_3", 0, 10, 69), new Reach.Pt("tail_4", 0, 7, 90),
            new Reach.Pt("tail_5", 0, 6, 110));

    private final BasiliskEntity b;
    final TargetRead read;
    final Mind mind;
    private final Reach reach;
    private @Nullable String forced;
    private int move = NONE, ticks, exposed;
    private float lockYaw = Float.NaN;
    private boolean shedDone;
    // coil
    private int heldId = -1;
    private float heldHurt;
    // gaze
    private @Nullable AntarchyProp glare;
    private record Crust(BlockPos pos, BlockState was, long until) {}
    private final List<Crust> crust = new ArrayList<>();

    BasiliskBrain(BasiliskEntity basilisk) {
        this.b = basilisk;
        this.read = new TargetRead(basilisk);
        this.mind = new Mind(basilisk.getRandom(), 0.9);
        this.reach = new Reach(basilisk, Rig.of("geo/antarchy/basilisk.geo.json", "animations/antarchy/basilisk.animation.json"), SCALE, LAG, "idle");
        mind.runs(2, 3);
        mind.add("bite", r -> b.brainCanBite(r.target()) ? 4 : 0, r -> b.brainBite()).cooldown(20);
        mind.add("strike", r -> canStrike(r) ? 4 + (r.fleeing() ? 3 : 0) + (r.ranged() ? 3 : 0) + (r.habit() != TargetRead.Dodge.STILL ? 2 : 0) : 0,
                r -> startStrike(r.target())).cooldown(70);
        mind.add("coil", r -> canCoil(r) ? 3 + (r.bearing() != TargetRead.Bearing.FRONT ? 5 : 0) + (r.shielding() ? 3 : 0) : 0, r -> startCoil(r.target()))
                .cooldown(240).then("bite", 0.6);
        mind.add("shed", r -> 0, r -> startShed()).then("strike", 1.0);
        mind.add("gaze", r -> 0, r -> b.brainGazeNow());          // its own (the entity's hiss); forced only, for the dev shots
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    boolean exposed() { return exposed > 0; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
        if (b.level() instanceof ServerLevel level) tickCrust(level);
    }

    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || b.getTarget() == null) return false;
        clear();
        forced = name;
        return act(b.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (move == COIL && heldId >= 0 && (heldHurt += dealt) >= b.getMaxHealth() * 0.05F) {
            // hit hard enough to let go
            heldId = -1;
            exposed = 30;
            b.level().playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.TURTLE_HURT, SoundSource.HOSTILE, 1.4F, 0.5F);
            finish(30);
        }
        if (!shedDone && b.getHealth() <= b.getMaxHealth() * 0.5F && b.getTarget() != null) {
            shedDone = true;
            clear();
            forced = "shed";
        }
    }

    void tickMove(@Nullable LivingEntity target) {
        if (!(b.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case STRIKE -> tickStrike(level, target);
            case COIL -> tickCoil(level, target);
            case SHED -> tickShed(level, target);
            default -> clear();
        }
    }

    void clear() {
        move = NONE;
        ticks = 0;
        heldId = -1;
        lockYaw = Float.NaN;
        reach.reset();
    }

    private void finish(int recover) {
        clear();
        if (recover > 0) mind.recover(recover);
    }

    // ---- Strike: the neck drawn back, then shot at where the target is going

    private boolean canStrike(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.distance() >= 5 && r.distance() <= 12 && Math.abs(r.height()) < 3 && b.hasLineOfSight(t);
    }

    private void startStrike(@Nullable LivingEntity t) {
        if (t == null) return;
        move = STRIKE;
        ticks = 0;
        reach.reset();
        read.tell(b.position());
        b.brainClip("strike");
        b.playSound(SoundEvents.CAT_HISS, 1.6F, 0.5F);
    }

    private void tickStrike(ServerLevel level, @Nullable LivingEntity t) {
        if (ticks <= 11 && t != null) {
            // the draw: it tracks where the target will be when the neck arrives
            Vec3 aim = read.aim(b.position(), 6, 1.6);
            lockYaw = (float) (Mth.atan2(aim.z - b.getZ(), aim.x - b.getX()) * Mth.RAD_TO_DEG) - 90F;
            b.brainYaw(Mth.approachDegrees(b.getYRot(), lockYaw, 14));
            b.setDeltaMovement(b.getDeltaMovement().multiply(0.3, 1, 0.3));
        } else if (!Float.isNaN(lockYaw)) b.brainYaw(lockYaw);
        if (ticks >= 12 + LAG && ticks <= 16 + LAG) {
            // the shot: the body follows the neck
            Vec3 f = Vec3.directionFromRotation(0, lockYaw);
            b.setDeltaMovement(f.scale(0.95).add(0, b.getDeltaMovement().y, 0));
            b.hasImpulse = true;
            if (ticks == 13 + LAG) read.resolve();
            for (LivingEntity v : reach.sweep("strike", HEAD, ticks, 1.3, b::brainFoe)) {
                if (v.hurt(b.brainDamage(), b.brainAttackDamage() * 0.75F)) {
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                    level.sendParticles(ParticleTypes.ITEM_SLIME, v.getX(), v.getY(0.6), v.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
                    level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 1.3F, 0.6F);
                }
            }
        }
        if (ticks > 16 + LAG) b.setDeltaMovement(b.getDeltaMovement().multiply(0.5, 1, 0.5));
        if (ticks == 18 + LAG) exposed = 22;           // hung out at full length: its neck is open
        if (ticks >= 28) finish(8);
    }

    // ---- Coil: the tail sweeps round and closes on a target at its back or flank

    private boolean canCoil(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.edge() <= 4.5 && !r.aloft() && !t.isPassenger() && t.getBbWidth() < 1.6;
    }

    private void startCoil(@Nullable LivingEntity t) {
        if (t == null) return;
        move = COIL;
        ticks = 0;
        heldId = -1;
        heldHurt = 0;
        read.tell(b.position());
        b.brainClip("coil");
        b.playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 2.0F, 0.4F);
    }

    /** The middle of the tail's ring now (the clip's frame for this tick). */
    private Vec3 ring() {
        Vec3[] pts = reach.now("coil", TAIL, ticks, Map.of());
        Vec3 c = Vec3.ZERO;
        for (Vec3 p : pts) c = c.add(p);
        return c.scale(1.0 / pts.length);
    }

    private void tickCoil(ServerLevel level, @Nullable LivingEntity t) {
        b.setDeltaMovement(b.getDeltaMovement().multiply(0.2, 1, 0.2));
        if (heldId < 0 && ticks == 12 + LAG) {
            read.resolve();
            Vec3 c = ring();
            if (t != null && t.position().distanceToSqr(c.x, t.getY(), c.z) <= 5.5 * 5.5 && !read.aloft()) {
                heldId = t.getId();
                level.playSound(null, t.getX(), t.getY(), t.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.6F, 0.4F);
            } else {
                exposed = 20;                      // it closed on nothing
                finish(24);
                return;
            }
        }
        if (heldId >= 0) {
            if (!(level.getEntity(heldId) instanceof LivingEntity v) || !v.isAlive()) {
                finish(10);
                return;
            }
            Vec3 c = ring();
            Vec3 to = new Vec3(c.x, v.getY(), c.z).subtract(v.position());
            v.setDeltaMovement(to.scale(0.5).add(0, Math.min(0, v.getDeltaMovement().y), 0));
            v.hurtMarked = true;
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 4, false, false, false));
            for (int squeeze : new int[] {18, 30, 42})
                if (ticks == squeeze + LAG) {
                    v.hurt(b.brainDamage(), b.brainAttackDamage() * 0.28F);
                    level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.SKELETON_HURT, SoundSource.HOSTILE, 1.0F, 0.5F);
                    level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, v.getX(), v.getY(0.6), v.getZ(), 4, 0.3, 0.3, 0.3, 0.1);
                }
            if (ticks >= 52 + LAG) {
                b.brainKnock(v, 0.9);
                finish(6);
            }
        } else if (ticks > 60) finish(10);
    }

    // ---- Shed: once, below half health; its skin stays where it was and it is gone

    private void startShed() {
        if (!(b.level() instanceof ServerLevel level)) return;
        move = SHED;
        ticks = 0;
        b.brainClip("shed");
        level.playSound(null, b.getX(), b.getY(), b.getZ(), SoundEvents.ARMOR_EQUIP_ELYTRA, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    private void tickShed(ServerLevel level, @Nullable LivingEntity t) {
        b.setDeltaMovement(b.getDeltaMovement().multiply(0.2, 1, 0.2));
        if (ticks == 14) {
            AntarchyProp.spawn(level, "basilisk_shed", b.position(), b.yBodyRot + 180, 0, 1, 300, b).play("still>slump").seeThrough().fade(40);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState()), b.getX(), b.getY(1), b.getZ(), 40, 1.5, 1.0, 1.5, 0.1);
            b.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 70, 0, false, false));
            b.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 2, false, false));
        }
        if (ticks > 14 && t != null) {
            // unseen, round to its flank
            Vec3 to = read.blindSide(7).subtract(b.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 1) {
                b.setDeltaMovement(to.normalize().scale(0.32).add(0, b.getDeltaMovement().y, 0));
                b.brainYaw(Mth.approachDegrees(b.getYRot(), (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F, 12));
            }
        }
        if (ticks >= 44) finish(0);
    }

    // ---- the gaze: made readable, and it crusts the ground

    /** The entity's hiss has begun on {@code p}: the glare grows from its eyes toward them. */
    void gazeCharging(LivingEntity p, int ticksLeft) {
        if (!(b.level() instanceof ServerLevel level)) return;
        Vec3 eye = b.brainEye();
        Vec3 to = p.getEyePosition().subtract(eye);
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F;
        float pitch = (float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
        if (glare == null || glare.isRemoved()) glare = AntarchyProp.spawn(level, "basilisk_glare", eye, yaw, pitch, 1, ticksLeft + 8, b).play("~charge").seeThrough();
        glare.setPos(eye.x, eye.y, eye.z);
        glare.face(yaw, pitch);
    }

    void gazeStopped() {
        if (glare != null && !glare.isRemoved()) glare.discard();
        glare = null;
    }

    /** The gaze landed on {@code p}: the glare flashes and the ground round its feet turns to stone for twelve seconds. */
    void gazeLanded(LivingEntity p) {
        if (!(b.level() instanceof ServerLevel level)) return;
        if (glare != null && !glare.isRemoved()) glare.play("flash").life(glare.tickCount + 8);
        glare = null;
        level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.STONE_PLACE, SoundSource.HOSTILE, 1.6F, 0.5F);
        if (!level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos at = p.blockPosition().below();
        long until = level.getGameTime() + 240;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 1, 2))) {
            if (q.distSqr(at) > 5) continue;
            BlockState s = level.getBlockState(q);
            if (!(s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.SAND) || s.is(Blocks.PODZOL) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.MOSS_BLOCK))) continue;
            if (!level.getBlockState(q.above()).isAir() && !level.getBlockState(q.above()).canBeReplaced()) continue;
            crust.add(new Crust(q.immutable(), s, until));
            level.setBlock(q, (q.hashCode() & 1) == 0 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState(), 3);
        }
    }

    private void tickCrust(ServerLevel level) {
        if (crust.isEmpty() || level.getGameTime() % 10 != 0) return;
        long now = level.getGameTime();
        crust.removeIf(c -> {
            if (c.until > now && b.isAlive()) return false;
            BlockState s = level.getBlockState(c.pos);
            if (s.is(Blocks.COBBLESTONE) || s.is(Blocks.STONE)) level.setBlock(c.pos, c.was, 3);
            return true;
        });
    }

    /** It died or unloaded: the stone goes back now. */
    void restoreAll() {
        if (!(b.level() instanceof ServerLevel level)) return;
        for (Crust c : crust) {
            BlockState s = level.getBlockState(c.pos);
            if (s.is(Blocks.COBBLESTONE) || s.is(Blocks.STONE)) level.setBlock(c.pos, c.was, 3);
        }
        crust.clear();
        gazeStopped();
    }
}
