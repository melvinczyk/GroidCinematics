package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackScheduler;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Queen's mind and her new moves (docs/ANTARCHY_OVERHAUL.md, the Queen: the sovereign of the hours). She keeps her distance and bends where
 * the target is: Blink (a skip through time when it closes in or presses her, leaving shattered glass and an Echo), Echo (her afterimage repeats a cast
 * two seconds later, aimed where the target went), Heavy and light (gravity halos on the ground: pinned or lifted, then the heavy one crushes),
 * Reversal (bolts and arrows fired at her turn back on the shooter), Orbit (a lens drags the target round itself, faster each turn). Her original
 * abilities keep their own lanes; these go on the BODY lane.
 */
final class QueenBrain {
    static final int LAG = 4;

    private final QueenEntity queen;
    final TargetRead read;
    final Mind mind;
    final Reach reach;
    final QueenKit kit;
    private float aimYaw = Float.NaN;
    private int groundTicks;
    private @Nullable String forced;
    private int exposed, outOfPhase, recentHits, recentHitsAt, blinkCooldown, reversal;

    private record Echo(AntarchyProp prop, Vec3 at, int fireAt) {}

    private final List<Echo> echoes = new ArrayList<>();

    private record Ring(Vec3 at, boolean heavy, int from, int until) {}

    private final List<Ring> rings = new ArrayList<>();

    QueenBrain(QueenEntity queen) {
        this.queen = queen;
        this.read = new TargetRead(queen);
        this.mind = new Mind(queen.getRandom(), 1.2);
        mind.runs(2, 3);
        mind.add("heavy_light", r -> r.distance() <= 44 && !r.covered() ? 4 + (r.aloft() ? 4 : 0) : 0, r -> rings()).cooldown(200).then("orbit", 0.35);
        mind.add("reversal", r -> r.ranged() && reversal <= 0 ? 8 : 0, r -> reversal()).cooldown(260);
        mind.add("orbit", r -> r.distance() <= 32 && queen.hasLineOfSight(r.target()) ? 4 + (r.fleeing() ? 3 : 0) : 0, r -> orbit()).cooldown(220);
        mind.add("echo_volley", r -> r.distance() >= 8 && r.distance() <= 48 ? 3 + (r.habit() != TargetRead.Dodge.STILL ? 3 : 0) : 0, r -> volley()).cooldown(90);
        // GROID (gem-fed, docs/GEMFED_OVERHAUL.md, the Queen): the flee-blink is gone; closed on, she blinks to the target's back and bites
        // (QueenKit.blinkStrike). Her body blows measure their reach on her own rig at the renderer's scale (QueenReachTest).
        this.reach = new Reach(queen, Rig.of("geo/antarchy/queen.geo.json", "animations/antarchy/queen.animation.json"), 2.0, LAG, "idle");
        this.kit = new QueenKit(this, queen);
    }

    boolean fits(String clip, List<Reach.Pt> limb, double from, double to, double radius, int turn) {
        LivingEntity t = read.target();
        double drop = drop(t);
        return t != null && drop <= MAX_STOOP && !Double.isNaN(reach.bestTurn(t, clip, limb, from, to, radius, turn, drop));
    }

    /** Turn her (over the next ticks) by the amount that brings the limb's path through the target. */
    void aim(String clip, List<Reach.Pt> limb, double from, double to) {
        LivingEntity t = read.target();
        double turn = t == null ? Double.NaN : reach.bestTurn(t, clip, limb, from, to, 5.0, 35, drop(t));
        aimYaw = Double.isNaN(turn) ? Float.NaN : queen.yBodyRot + (float) turn;
    }

    // GROID (gem-fed, filmed 2026-11-13): her clips reach the ground from her feet, but she hovers 6 to 10 over it, so the tail and wing blows
    // swept over a grounded target. A body blow from the air now stoops: she sinks until her feet are just over the target's ground and holds
    // there through the hit window (MOB_ART pitfall 14). The gates measure reach from where she will be.
    static final double MAX_STOOP = 11;
    private int stoopTicks;
    private double stoopY;

    /** How far she must sink for a body blow on {@code t}: 0 on foot or already low. */
    double drop(@Nullable LivingEntity t) {
        if (t == null || !queen.isRoyalFlying() || !(queen.level() instanceof ServerLevel level)) return 0;
        return Math.max(0, queen.getY() - (KingBrain.ground(level, t.position()).y + 0.3));
    }

    /** Sink to just over the target's ground and stay there for {@code ticks}. */
    void stoop(int ticks) {
        LivingEntity t = read.target();
        double d = drop(t);
        if (d <= 0.2) return;
        stoopY = queen.getY() - d;
        stoopTicks = ticks;
    }

    /** A move drives her body (a dive, a blink, The Hour Falls). */
    boolean holdsBody() { return kit.holdsBody(); }

    /** She lands only to fight on foot: the target on the ground within 20 for 3 s. */
    boolean wantsGround() { return groundTicks >= 60; }

    void expose(int ticks) { exposed = Math.max(exposed, ticks); }

    DamageSource src() { return queen.damageSources().mobAttack(queen); }

    Set<String> moveNames() { return mind.names(); }

    boolean exposed() { return exposed > 0 || outOfPhase > 0; }

    /** Out of phase after a blink: she cannot act. */
    boolean outOfPhase() { return outOfPhase > 0; }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        groundTicks = target != null && target.onGround() && read.distance() <= 20 ? groundTicks + 1 : 0;
        if (exposed > 0) exposed--;
        if (outOfPhase > 0) outOfPhase--;
        if (blinkCooldown > 0) blinkCooldown--;
        if (!(queen.level() instanceof ServerLevel level)) return;
        kit.tick(level);
        if (stoopTicks > 0) {
            stoopTicks--;
            double y = Math.max(stoopY, queen.getY() - 0.8);
            if (level.noCollision(queen, queen.getBoundingBox().move(0, y - queen.getY(), 0))) {
                queen.setPos(queen.getX(), y, queen.getZ());
                Vec3 v = queen.getDeltaMovement();
                queen.setDeltaMovement(v.x, 0, v.z);
            }
        }
        if (!Float.isNaN(aimYaw)) {          // turning into a body blow
            if (!queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) aimYaw = Float.NaN;
            else {
                float d = Mth.clamp(Mth.wrapDegrees(aimYaw - queen.yBodyRot), -10F, 10F);
                queen.setYRot(queen.yBodyRot + d);
                queen.yBodyRot += d;
                queen.yHeadRot = queen.yBodyRot;
            }
        }
        tickEchoes(level);
        tickRings(level);
        if (reversal > 0) tickReversal(level);
        // a blink is a reflex, not a choice: when it is closed on or pressed she is gone
        if (target != null && blinkCooldown <= 0 && outOfPhase <= 0 && (recentHits >= 2 || read.edge() < 1 && (read.bearing() == TargetRead.Bearing.LEFT || read.bearing() == TargetRead.Bearing.RIGHT)) && !queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {
            blinkCooldown = 140;
            recentHits = 0;
            kit.blinkStrike();
        }
    }

    boolean act() {
        if (outOfPhase > 0 || queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) return false;
        String f = forced;
        forced = null;
        mind.temperature(queen.phase() == RoyalBossEntity.Phase.THREE ? 1.6 : 1.2);
        if (f == null) f = kit.react(read);         // REACT before ATTACK: under her, at her back
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || queen.getTarget() == null) return false;
        queen.attackScheduler.cancel(RoyalAttackLane.BODY);
        outOfPhase = 0;
        forced = name;
        return act();
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (queen.tickCount - recentHitsAt > 40) recentHits = 0;
        recentHits++;
        recentHitsAt = queen.tickCount;
        Entity by = source.getEntity();
        kit.hurt(by != null ? by.position() : queen.position(), dealt);
    }

    boolean begin(String id, int ticks, @Nullable String clip, IntConsumer tick, Runnable end) {
        return queen.beginRoyalAttack(id, RoyalAttackLane.BODY, 1, 0, ticks, 0, new RoyalAttackScheduler.Action() {
            public void onStart() {
                if (clip != null) queen.triggerAnim("brain_action", clip);
            }

            public void onActive(int elapsed) {
                tick.accept(elapsed);
            }

            public void onComplete() {
                end.run();
            }
        });
    }

    float dmg(float k) {
        return queen.royalAttackDamage() * k;
    }

    boolean foe(LivingEntity e) {
        return e != queen && e.isAlive() && !(e instanceof com.groid.cinematics.added.antarchy.entity.ManticoreEntity) && queen.canDamageWithRoyalAttack(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    // ---- Echo

    /** Leaves her afterimage where she is; 40 ticks on it casts a volley at where the target is going. */
    void echo() {
        if (!(queen.level() instanceof ServerLevel level)) return;
        AntarchyProp p = AntarchyProp.spawn(level, "queen_echo", queen.position(), queen.yBodyRot + 180, 0, 2.0F, 56, queen).play("~idle").fade(14);
        echoes.add(new Echo(p, queen.position(), queen.tickCount + 40));
        level.playSound(null, queen.getX(), queen.getY(), queen.getZ(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.HOSTILE, 3F, 0.6F);
    }

    private void tickEchoes(ServerLevel level) {
        for (var it = echoes.iterator(); it.hasNext(); ) {
            Echo e = it.next();
            if (queen.tickCount == e.fireAt - 16) e.prop.play("shoot_1");
            if (queen.tickCount < e.fireAt) continue;
            it.remove();
            LivingEntity t = read.target();
            if (t == null) continue;
            // the echo's heads are where hers were: 27 blocks before its body at her scale
            float yaw = (e.prop.getYRot() - 180) * Mth.DEG_TO_RAD;
            Vec3 head = e.at.add(-Mth.sin(yaw) * 20, 9, Mth.cos(yaw) * 20);
            for (int i = 0; i < 3; i++) {
                Vec3 aim = read.aim(head, 12, 4).add((i - 1) * 2.5, 1, 0);
                Vec3 dir = aim.subtract(head).normalize();
                level.addFreshEntity(RoyalElementalProjectileEntity.create(level, queen, RoyalBeamElement.DREAM_FIRE, head.add(dir.scale(2)), dir));
            }
            read.tell(head);
        }
    }

    private void volley() {
        echo();
        LivingEntity t = read.target();
        queen.playRoyalSound(SoundEvents.EVOKER_CAST_SPELL, 0.5F);
        begin("echo_volley", 28, "hover_cast", e -> {
            if (e != LAG + 10 || t == null || !(queen.level() instanceof ServerLevel level)) return;
            Vec3 head = queen.position().add(queen.getLookAngle().multiply(1, 0, 1).normalize().scale(20)).add(0, 9, 0);
            for (int i = 0; i < 3; i++) {
                Vec3 dir = t.getEyePosition().add((i - 1) * 3, 0, 0).subtract(head).normalize();
                level.addFreshEntity(RoyalElementalProjectileEntity.create(level, queen, RoyalBeamElement.DREAM_FIRE, head.add(dir.scale(2)), dir));
            }
        }, () -> {});
    }

    // ---- Heavy and light

    private void rings() {
        LivingEntity t = read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        echo();
        Vec3 c = ground(level, read.aim(queen.position(), 10, 0));
        Vec3 f = c.subtract(queen.position()).multiply(1, 0, 1);
        f = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
        Vec3 side = new Vec3(-f.z, 0, f.x);
        int now = queen.tickCount;
        rings.add(new Ring(c, true, now + 14, now + 90));
        for (int s : new int[] {-1, 1}) rings.add(new Ring(ground(level, c.add(side.scale(s * 11))), false, now + 14, now + 90));
        for (Ring r : rings.subList(rings.size() - 3, rings.size()))
            AntarchyProp.spawn(level, r.heavy ? "queen_ring_heavy" : "queen_ring_light", r.at.add(0, 0.05, 0), 0, 0, 2.0F, 92, queen).play("rise>~turn").fade(10);
        queen.playRoyalSound(SoundEvents.BEACON_ACTIVATE, 0.5F);
        begin("heavy_light", 30, "hover_cast", e -> {}, () -> {});
    }

    private void tickRings(ServerLevel level) {
        rings.removeIf(r -> queen.tickCount >= r.until);
        for (Ring r : rings) {
            if (queen.tickCount < r.from) {
                if (queen.tickCount % 3 == 0) level.sendParticles(r.heavy ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.END_ROD, r.at.x, r.at.y + 0.2, r.at.z, 8, 4, 0.1, 4, 0.02);
                continue;
            }
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(r.at, r.at).inflate(6.2, 30, 6.2), this::foe)) {
                if (v.distanceToSqr(r.at.x, v.getY(), r.at.z) > 6 * 6) continue;
                if (r.heavy) {
                    Vec3 m = v.getDeltaMovement();
                    if (!v.onGround()) v.setDeltaMovement(m.x * 0.6, Math.min(m.y, 0) - 0.35, m.z * 0.6);
                    if (v instanceof Player p && p.isFallFlying()) p.stopFallFlying();
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 2, false, false));
                    v.hurtMarked = true;
                    if (queen.tickCount == r.from + 46) {
                        v.hurt(queen.damageSources().mobAttack(queen), dmg(1.0F));
                        level.sendParticles(ParticleTypes.EXPLOSION, v.getX(), v.getY(), v.getZ(), 2, 0.5, 0, 0.5, 0);
                    }
                } else {
                    v.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 12, 2, false, false));
                }
            }
            if (r.heavy && queen.tickCount == r.from + 46) level.playSound(null, r.at.x, r.at.y, r.at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3F, 0.4F);
        }
    }

    // ---- Reversal

    private void reversal() {
        reversal = 100;
        if (queen.level() instanceof ServerLevel level) {
            AntarchyProp ring = AntarchyProp.spawn(level, "queen_ring_light", queen.position().add(0, 6, 0), 0, 0, 4.0F, 100, queen).play("rise>~turn").fade(14);
            ring.tick(p -> p.setPos(queen.getX(), queen.getY() + 6, queen.getZ()));
        }
        queen.playRoyalSound(SoundEvents.BEACON_POWER_SELECT, 0.6F);
        begin("reversal", 20, "hover_cast", e -> {}, () -> {});
    }

    private void tickReversal(ServerLevel level) {
        reversal--;
        for (Projectile p : level.getEntitiesOfClass(Projectile.class, queen.getBoundingBox().inflate(14))) {
            Entity owner = p.getOwner();
            if (owner == queen || owner == null) continue;
            Vec3 v = p.getDeltaMovement();
            Vec3 to = queen.getBoundingBox().getCenter().subtract(p.position());
            if (v.dot(to) <= 0) continue;
            Vec3 back = owner.getEyePosition().subtract(p.position()).normalize().scale(Math.max(1.2, v.length() * 1.1));
            p.setDeltaMovement(back);
            p.setOwner(queen);
            p.hurtMarked = true;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY(), p.getZ(), 10, 0.3, 0.3, 0.3, 0.05);
            level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 2F, 0.5F);
        }
    }

    // ---- Orbit

    private void orbit() {
        LivingEntity t = read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        Vec3 toQ = queen.position().subtract(t.position()).multiply(1, 0, 1);
        Vec3 c = t.position().add(toQ.lengthSqr() < 1e-4 ? Vec3.ZERO : toQ.normalize().scale(4)).add(0, 1.5, 0);
        AntarchyProp lens = AntarchyProp.spawn(level, "queen_lens", c, 0, 0, 2.0F, 80, queen).play("~spin");
        lens.end(p -> AntarchyProp.spawn(level, "queen_lens", p.position(), 0, 0, 2.0F, 10, queen).play("collapse"));
        queen.playRoyalSound(SoundEvents.CONDUIT_ACTIVATE, 0.5F);
        final double[] angle = {Math.atan2(t.getZ() - c.z, t.getX() - c.x)};
        final boolean[] held = {false};
        begin("orbit", 80, "orbit_cast", e -> {
            LivingEntity tt = read.target();
            if (tt == null || e < 10) return;
            double d = tt.position().distanceTo(c);
            if (d > 10) {                 // broke free (a pearl, a rocket, a sprint out at the right moment)
                if (held[0]) {
                    held[0] = false;
                    exposed = 40;
                }
                return;
            }
            held[0] = true;
            angle[0] += 0.07 + 0.0018 * e;
            Vec3 want = c.add(Math.cos(angle[0]) * 5, -1 + Math.sin(e * 0.15) * 0.8, Math.sin(angle[0]) * 5);
            Vec3 pull = want.subtract(tt.position()).scale(0.45);
            if (pull.lengthSqr() > 2.25) pull = pull.normalize().scale(1.5);
            tt.setDeltaMovement(pull);
            tt.resetFallDistance();
            tt.hurtMarked = true;
            if (e == 79 && queen.level() instanceof ServerLevel lv) {
                tt.hurt(queen.damageSources().mobAttack(queen), dmg(1.4F));
                Vec3 out = tt.position().subtract(c).normalize().scale(2.2);
                tt.setDeltaMovement(out.add(0, 0.8, 0));
                lv.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.5F);
            }
        }, () -> exposed = Math.max(exposed, 40));         // spent: she hangs exhausted
    }

    private static Vec3 ground(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
        if (Math.abs(y - at.y) > 12) y = (int) Math.floor(at.y);
        return new Vec3(at.x, y, at.z);
    }
}
