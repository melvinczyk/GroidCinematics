package com.groid.cinematics.added.antarchy.entity;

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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Emperor Scorpion's mind and its new moves (docs/ANTARCHY_OVERHAUL.md: an armoured duelist that holds you still to sting you). The
 * brain picks its snap, sting and venom (now fired from range when the target shoots, flees or climbs, and leaving a pool of venom that eats at
 * whoever stands in it), and: Claw pin (the right claw shuts on the target and holds it up while the tail stings it twice; hit it hard and it lets
 * go), Tail sweep (a target behind or at its flank meets the tail swept flat along the ground: jump it), Burrow (it digs in, travels unseen under a
 * rolling heave of earth, and bursts up under where the target is going) and, while hardened, a riposte (hit its shell and the nearest claw snaps
 * back). Temperament: a duelist: steady, then a grab.
 */
final class EmperorScorpionBrain {
    static final double SCALE = 1.0;
    static final int LAG = 3;

    static final int NONE = 0, PIN = 1, SWEEP = 2, BURROW = 3;

    static final List<Reach.Pt> CLAW = List.of(new Reach.Pt("right_arm2", -37, 13, -21), new Reach.Pt("right_claw", -55, 13, -21),
            new Reach.Pt("right_claw", -75, 13, -22), new Reach.Pt("right_claw", -90, 13, -22));
    static final List<Reach.Pt> TAIL = List.of(new Reach.Pt("tail_base", 0, 14, 28), new Reach.Pt("tail", 0, 15, 50), new Reach.Pt("tail2", 0, 16, 75),
            new Reach.Pt("tail2", 0, 30, 100), new Reach.Pt("tail2", 0, 45, 104));

    private final EmperorScorpionEntity s;
    final TargetRead read;
    final Mind mind;
    private final Reach reach;
    private @Nullable String forced;
    private int move = NONE, ticks, exposed, riposteCooldown;
    private float aimYaw = Float.NaN;
    // pin
    private int heldId = -1;
    private float heldHurt;
    // sweep
    private boolean sweepLeft;
    // burrow
    private @Nullable AntarchyProp collar;
    private @Nullable Vec3 emergeAt;
    private boolean under;
    // venom pools
    private record Pool(AntarchyProp prop, Vec3 at, int landAt, int until) {}
    private final List<Pool> pools = new ArrayList<>();

    EmperorScorpionBrain(EmperorScorpionEntity scorpion) {
        this.s = scorpion;
        this.read = new TargetRead(scorpion);
        this.mind = new Mind(scorpion.getRandom(), 0.8);
        this.reach = new Reach(scorpion, Rig.of("geo/antarchy/emperor_scorpion.geo.json", "animations/antarchy/emperor_scorpion.animation.json"), SCALE, LAG, "idle");
        mind.runs(3, 4);
        mind.add("snap", r -> s.brainCanSnap(r.target()) ? 4 : 0, r -> s.brainSnap(r.target())).cooldown(16).then("sting", 0.35);
        mind.add("sting", r -> s.brainCanSting(r.target()) ? 4 + (r.shielding() ? 2 : 0) : 0, r -> s.brainSting(r.target())).cooldown(24);
        mind.add("venom", r -> s.brainCanVenom(r.target()) && (s.brainUnreachable() || r.ranged() || r.fleeing() || r.aloft() || r.distance() > 10)
                ? 3 + (r.ranged() ? 3 : 0) + (r.aloft() ? 3 : 0) : 0, r -> s.brainVenom(r.target())).cooldown(100);
        mind.add("pin", r -> canPin(r) ? 3 + (r.standingStill() ? 3 : 0) + (r.shielding() ? 4 : 0) : 0, r -> startPin(r.target())).cooldown(220);
        mind.add("tail_sweep", r -> canSweep(r) ? (r.bearing() == TargetRead.Bearing.FRONT ? 1 : 8) : 0, r -> startSweep(r.target())).cooldown(60)
                .then("snap", 0.4);
        mind.add("burrow", r -> canBurrow(r) ? 3 + (r.ranged() ? 3 : 0) + (r.fleeing() ? 2 : 0) + (r.covered() ? 2 : 0) : 0, r -> startBurrow(r.target()))
                .cooldown(320).then("pin", 0.5);
    }

    Set<String> moveNames() { return mind.names(); }

    boolean busy() { return move != NONE; }

    boolean exposed() { return exposed > 0; }

    /** Under the ground: nothing reaches it. */
    boolean under() { return under; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
        if (riposteCooldown > 0) riposteCooldown--;
        if (s.level() instanceof ServerLevel level) tickPools(level);
    }

    boolean act(@Nullable LivingEntity target) {
        if (target == null || busy()) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || s.getTarget() == null) return false;
        cancel();
        forced = name;
        return act(s.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (move == PIN && heldId >= 0 && (heldHurt += dealt) >= s.getMaxHealth() * 0.04F) {
            s.level().playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.HOSTILE, 1.4F, 0.6F);
            exposed = 30;
            finish(30);
        }
    }

    /** Hit while hardened: the nearest claw snaps back at whoever did it (once a second and a half). */
    void riposte(@Nullable LivingEntity attacker) {
        if (attacker == null || riposteCooldown > 0 || attacker.distanceToSqr(s) > 7 * 7 || !(s.level() instanceof ServerLevel level)) return;
        riposteCooldown = 30;
        s.brainClip("snap");
        if (attacker.hurt(s.brainDamage(), s.brainAttackDamage() * 0.55F)) s.brainKnock(attacker, 1.0, 0.3);
        level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.8F, 1.6F);
        level.sendParticles(ParticleTypes.CRIT, attacker.getX(), attacker.getY(0.6), attacker.getZ(), 10, 0.3, 0.3, 0.3, 0.2);
    }

    void tickMove(@Nullable LivingEntity target) {
        if (!(s.level() instanceof ServerLevel level)) return;
        ticks++;
        switch (move) {
            case PIN -> tickPin(level, target);
            case SWEEP -> tickSweep(level, target);
            case BURROW -> tickBurrow(level, target);
            default -> cancel();
        }
    }

    void cancel() {
        if (under) surface();
        if (collar != null && !collar.isRemoved()) collar.discard();
        collar = null;
        move = NONE;
        ticks = 0;
        heldId = -1;
        aimYaw = Float.NaN;
        reach.reset();
    }

    private void finish(int recover) {
        cancel();
        if (recover > 0) mind.recover(recover);
    }

    // ---- Claw pin

    private boolean canPin(TargetRead r) {
        LivingEntity t = r.target();
        return t != null && r.edge() <= 4.5 && !r.aloft() && !t.isPassenger() && t.getBbWidth() < 1.5 && s.brainInFront(t);
    }

    private void startPin(@Nullable LivingEntity t) {
        if (t == null) return;
        move = PIN;
        ticks = 0;
        heldId = -1;
        heldHurt = 0;
        double turn = reach.bestTurn(t, "pin", CLAW, 0.3, 0.5, 2.0, 45);
        aimYaw = Double.isNaN(turn) ? Float.NaN : s.yBodyRot + (float) turn;
        read.tell(s.position());
        s.brainClip("pin");
    }

    private Vec3 clawTip() {
        Vec3[] pts = reach.now("pin", CLAW, ticks, Map.of());
        return pts[pts.length - 2].add(pts[pts.length - 1]).scale(0.5);
    }

    private void tickPin(ServerLevel level, @Nullable LivingEntity t) {
        s.brainStop();
        if (!Float.isNaN(aimYaw) && ticks <= 6 + LAG) s.brainYaw(Mth.approachDegrees(s.getYRot(), aimYaw, 12));
        if (heldId < 0 && ticks >= 6 + LAG && ticks <= 10 + LAG) {
            for (LivingEntity v : reach.sweep("pin", CLAW, ticks, 1.6, s::brainFoe)) {
                if (v.isPassenger() || v.getBbWidth() >= 1.5) continue;
                heldId = v.getId();
                read.resolve();
                level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.HOSTILE, 1.6F, 0.5F);
                break;
            }
            if (heldId < 0 && ticks == 10 + LAG) {
                read.resolve();
                exposed = 16;                  // shut on air: the claw is out
                finish(20);
                return;
            }
        }
        if (heldId >= 0) {
            if (!(level.getEntity(heldId) instanceof LivingEntity v) || !v.isAlive()) {
                finish(10);
                return;
            }
            Vec3 tip = clawTip().subtract(0, v.getBbHeight() * 0.5, 0);
            v.setDeltaMovement(tip.subtract(v.position()).scale(0.6));
            v.hurtMarked = true;
            v.fallDistance = 0;
            if (ticks == 20 + LAG || ticks == 32 + LAG) {
                if (v.hurt(s.brainStingDamage(), s.brainAttackDamage() * 0.6F)) {
                    v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1));
                    level.sendParticles(ParticleTypes.ITEM_SLIME, v.getX(), v.getY(0.7), v.getZ(), 12, 0.3, 0.3, 0.3, 0.1);
                }
                level.playSound(null, v.getX(), v.getY(), v.getZ(), SoundEvents.BEE_STING, SoundSource.HOSTILE, 1.8F, 0.5F);
            }
            if (ticks >= 40 + LAG) {
                s.brainKnock(v, 0.6, 0.2);
                finish(8);
            }
        }
    }

    // ---- Tail sweep

    private boolean canSweep(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || r.edge() > 6) return false;
        return !Double.isNaN(reach.bestTurn(t, "tail_sweep_l", TAIL, 0.45, 0.7, 1.2, 60)) || !Double.isNaN(reach.bestTurn(t, "tail_sweep_r", TAIL, 0.45, 0.7, 1.2, 60));
    }

    private void startSweep(@Nullable LivingEntity t) {
        if (t == null) return;
        double l = reach.bestTurn(t, "tail_sweep_l", TAIL, 0.45, 0.7, 1.2, 60), r = reach.bestTurn(t, "tail_sweep_r", TAIL, 0.45, 0.7, 1.2, 60);
        sweepLeft = !Double.isNaN(l) && (Double.isNaN(r) || Math.abs(l) <= Math.abs(r));
        double turn = sweepLeft ? l : r;
        aimYaw = Double.isNaN(turn) ? Float.NaN : s.yBodyRot + (float) turn;
        move = SWEEP;
        ticks = 0;
        reach.reset();
        read.tell(s.position());
        s.brainClip(sweepLeft ? "tail_sweep_l" : "tail_sweep_r");
        s.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
    }

    private void tickSweep(ServerLevel level, @Nullable LivingEntity t) {
        s.brainStop();
        if (!Float.isNaN(aimYaw) && ticks <= 8 + LAG) s.brainYaw(Mth.approachDegrees(s.getYRot(), aimYaw, 10));
        if (ticks == 10 + LAG) read.resolve();
        if (ticks >= 9 + LAG && ticks <= 13 + LAG) {
            for (LivingEntity v : reach.sweep(sweepLeft ? "tail_sweep_l" : "tail_sweep_r", TAIL, ticks, 1.0, s::brainFoe)) {
                if (v.hurt(s.brainDamage(), s.brainAttackDamage() * 0.7F)) {
                    s.brainKnock(v, 1.3, 0.35);
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, v.getX(), v.getY(0.5), v.getZ(), 1, 0, 0, 0, 0);
                }
            }
        }
        if (ticks >= 24) finish(6);
    }

    // ---- Burrow

    private static boolean diggable(BlockState b) {
        return b.is(BlockTags.SAND) || b.is(BlockTags.DIRT) || b.is(BlockTags.BASE_STONE_OVERWORLD) || b.is(BlockTags.TERRACOTTA);
    }

    private boolean canBurrow(TargetRead r) {
        LivingEntity t = r.target();
        if (t == null || r.distance() < 8 || r.distance() > 28 || r.aloft() || !s.onGround()) return false;
        return diggable(s.level().getBlockState(s.blockPosition().below())) && diggable(s.level().getBlockState(t.blockPosition().below()));
    }

    private void startBurrow(@Nullable LivingEntity t) {
        if (t == null || !(s.level() instanceof ServerLevel level)) return;
        move = BURROW;
        ticks = 0;
        under = false;
        emergeAt = null;
        s.brainClip("burrow");
        level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
    }

    private void surface() {
        under = false;
        s.setInvisible(false);
        s.noPhysics = false;
    }

    private void tickBurrow(ServerLevel level, @Nullable LivingEntity t) {
        BlockState ground = level.getBlockState(s.blockPosition().below());
        if (ticks <= 18) {
            s.brainStop();
            if (ticks % 3 == 0 && !ground.isAir())
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), s.getX(), s.getY() + 0.3, s.getZ(), 14, 1.6, 0.2, 1.6, 0.1);
            if (ticks == 18) {
                under = true;
                s.setInvisible(true);
                collar = AntarchyProp.spawn(level, "scorpion_burrow_collar", s.position(), s.getYRot(), 0, 1.2F, 80, s).play("~trail");
                read.tell(s.position());
            }
            return;
        }
        if (t == null || !t.isAlive()) {
            emerge(level);
            return;
        }
        // under: a heave of earth runs at where the target is going
        Vec3 aim = read.aim(s.position(), 12, 1.5);
        Vec3 to = aim.subtract(s.position()).multiply(1, 0, 1);
        double d = to.length();
        if (d > 0.5) {
            Vec3 v = to.scale(Math.min(0.55, d) / d);
            s.setDeltaMovement(v.x, s.getDeltaMovement().y, v.z);
            s.brainYaw((float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90F);
        }
        if (collar != null) collar.setPos(s.getX(), s.getY(), s.getZ());
        if (ticks % 2 == 0 && !ground.isAir())
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), s.getX(), s.getY() + 0.2, s.getZ(), 6, 0.8, 0.1, 0.8, 0.05);
        if (ticks % 8 == 0) level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 1.2F, 0.5F);
        if (d < 1.2 || ticks > 18 + 50) emerge(level);
    }

    private void emerge(ServerLevel level) {
        read.resolve();
        surface();
        s.brainClip("emerge");
        if (collar != null && !collar.isRemoved()) collar.play("burst>settle").life(collar.tickCount + 30);
        collar = null;
        level.playSound(null, s.getX(), s.getY(), s.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 0.7F);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, s.getBoundingBox().inflate(2.5, 1.0, 2.5), s::brainFoe)) {
            if (v.hurt(s.brainDamage(), s.brainAttackDamage() * 0.8F)) {
                v.setDeltaMovement(v.getDeltaMovement().add(0, 0.85, 0));
                v.hurtMarked = true;
            }
        }
        move = NONE;
        ticks = 0;
        mind.recover(14);
    }

    // ---- venom pools

    /** The venom was fired at {@code aim}: a pool spreads where it lands (on the ground under the aim), after its flight. */
    void venomFired(Vec3 from, Vec3 aim) {
        if (!(s.level() instanceof ServerLevel level)) return;
        BlockPos at = BlockPos.containing(aim);
        for (int i = 0; i < 6 && level.getBlockState(at.below()).isAir(); i++) at = at.below();
        Vec3 land = new Vec3(aim.x, at.getY() + 0.02, aim.z);
        int flight = (int) Math.ceil(aim.distanceTo(from) / 1.4);
        pools.add(new Pool(null, land, s.tickCount + flight, s.tickCount + flight + 120));
    }

    private void tickPools(ServerLevel level) {
        for (int i = 0; i < pools.size(); i++) {
            Pool p = pools.get(i);
            if (p.prop == null && s.tickCount >= p.landAt) {
                AntarchyProp prop = AntarchyProp.spawn(level, "scorpion_venom_pool", p.at, s.getRandom().nextFloat() * 360, 0, 1.4F, 130, s).play("spread>~seethe");
                pools.set(i, new Pool(prop, p.at, p.landAt, p.until));
                level.playSound(null, p.at.x, p.at.y, p.at.z, SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.4F, 0.6F);
            }
        }
        pools.removeIf(p -> {
            if (s.tickCount >= p.until) {
                if (p.prop != null && !p.prop.isRemoved()) p.prop.play("dry").life(p.prop.tickCount + 20);
                return true;
            }
            return false;
        });
        if (s.tickCount % 10 != 0) return;
        for (Pool p : pools) {
            if (p.prop == null) continue;
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(p.at, p.at).inflate(1.9, 0.6, 1.9), s::brainFoe)) {
                v.hurt(s.brainStingDamage(), 1.5F);
                v.addEffect(new MobEffectInstance(MobEffects.POISON, 40, 1));
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1));
            }
        }
    }

    void clearAll() {
        cancel();
        for (Pool p : pools) if (p.prop != null && !p.prop.isRemoved()) p.prop.discard();
        pools.clear();
    }
}
