package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.Rig;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackScheduler;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntConsumer;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the King's mind and his new body moves (docs/beasts/ANTARCHY.md, the King: the tyrant). He fights on foot; the brain picks his body moves
 * on the BODY lane by their fit (his heads', tail's and foot's real reach from the {@link Rig}), while the original heads keep biting and shooting on
 * their own lanes and his decrees keep judging. Moves: Three-crown pincer, Tail flail (either side), Pin, Steam rupture (fire lane x frost lane),
 * Glacier rampart, Ground charge (ends in a winded skid: the opening).
 */
final class KingBrain {
    static final int LAG = 4;
    static final double SCALE = 2.0;     // RoyalBossRenderer

    private static List<Reach.Pt> neck(String a, String b, String c, String head, double x, double y) {
        return List.of(new Reach.Pt(a, x, y - 10, -74), new Reach.Pt(b, x, y + 4, -105), new Reach.Pt(c, x, y + 4, -145), new Reach.Pt(head, x, y + 1, -184),
                new Reach.Pt(head, x, y + 4, -219));
    }

    static final List<Reach.Pt> L_HEAD = neck("L_neck", "L_neck2", "L_neck3", "L_head", 21, 78);
    static final List<Reach.Pt> R_HEAD = neck("R_neck", "R_neck2", "R_neck3", "R_head", -21, 78);
    static final List<Reach.Pt> C_HEAD = neck("neck", "neck3", "neck4", "head", 0, 87);
    static final List<Reach.Pt> TAIL = List.of(new Reach.Pt("Tail", 0, 83, 34), new Reach.Pt("Tail2", 0, 86, 87), new Reach.Pt("Tail3", 0, 88, 140),
            new Reach.Pt("Tail4", 0, 90, 193), new Reach.Pt("Tail4", 0, 90, 272));
    static final List<Reach.Pt> R_FOOT = List.of(new Reach.Pt("R_leg", -28.5, 36, 36.6), new Reach.Pt("R_foot", -29, 3.7, 37.5), new Reach.Pt("R_foot", -27, 2, 12));

    private final KingEntity king;
    final TargetRead read;
    final Mind mind;
    final Reach reach;
    private float aimYaw = Float.NaN;
    private int exposed;
    private @Nullable String forced;
    private int pinnedId = -1;
    private float pinDamage;
    private Vec3 chargeDir = Vec3.ZERO;
    private boolean charging;

    private record Lane(Vec3 at, int until, boolean fire) {}

    private final List<Lane> lanes = new ArrayList<>();
    final KingKit kit;

    KingBrain(KingEntity king) {
        this.king = king;
        this.read = new TargetRead(king);
        this.mind = new Mind(king.getRandom(), 0.8);
        this.reach = new Reach(king, Rig.of("geo/antarchy/king.geo.json", "animations/antarchy/king.animation.json"), SCALE, LAG, "idle");
        mind.runs(3, 5);
        mind.add("pincer", r -> grounded() && fits("pincer", C_HEAD, 0.8, 1.0, 4.0, 30) ? 5 + (r.habit() == TargetRead.Dodge.LEFT || r.habit() == TargetRead.Dodge.RIGHT ? 4 : 0) : 0,
                r -> pincer()).cooldown(70);
        mind.add("tail_flail_l", r -> grounded() && fits("tail_flail_l", TAIL, 0.55, 1.05, 3.5, 15) ? (r.bearing() == TargetRead.Bearing.FRONT ? 1 : 7) : 0,
                r -> tail(true)).cooldown(60);
        mind.add("tail_flail_r", r -> grounded() && fits("tail_flail_r", TAIL, 0.55, 1.05, 3.5, 15) ? (r.bearing() == TargetRead.Bearing.FRONT ? 1 : 7) : 0,
                r -> tail(false)).cooldown(60);
        mind.add("pin", r -> grounded() && fits("pin", R_FOOT, 0.6, 0.72, 3.0, 25) ? 6 + (r.standingStill() || r.shielding() ? 4 : 0) : 0, r -> pin()).cooldown(140);
        mind.add("steam_rupture", r -> r.distance() >= 12 && r.distance() <= 46 && !r.aloft() ? 4 + (r.ranged() ? 2 : 0) : 0, r -> steam()).cooldown(240);
        mind.add("rampart", r -> grounded() && r.distance() >= 14 && r.distance() <= 36 && !r.aloft() && (r.fleeing() || r.ranged()) ? 7 : 0, r -> rampart())
                .cooldown(300).then("ground_charge", 1.0);
        mind.add("ground_charge", r -> grounded() && r.distance() >= 12 && r.distance() <= 42 && !r.aloft() ? 3 + (r.fleeing() ? 3 : 0) : 0, r -> charge()).cooldown(180);
        this.kit = new KingKit(this, king);
    }

    boolean grounded() { return king.groundedForBrain(); }

    boolean fits(String clip, List<Reach.Pt> limb, double from, double to, double radius, int turn) {
        LivingEntity t = read.target();
        return t != null && !Double.isNaN(reach.bestTurn(t, clip, limb, from, to, radius, turn));
    }

    void aim(String clip, List<Reach.Pt> limb, double from, double to) {
        LivingEntity t = read.target();
        double turn = t == null ? Double.NaN : reach.bestTurn(t, clip, limb, from, to, 5.0, 35);
        aimYaw = Double.isNaN(turn) ? Float.NaN : king.yBodyRot + (float) turn;
    }

    Set<String> moveNames() { return mind.names(); }

    boolean exposed() { return exposed > 0; }

    void expose(int ticks) { exposed = Math.max(exposed, ticks); }

    boolean charging() { return charging; }

    /** A move drives his body (the charge, the dive, Coronation): his own movement keeps off. */
    boolean holdsBody() { return charging || kit.holdsBody(); }

    /** Turn to the target for a move that has no limb to aim. */
    void faceTarget() {
        LivingEntity t = read.target();
        if (t != null) faceToward(t.position());
    }

    void faceToward(Vec3 at) {
        Vec3 d = at.subtract(king.position());
        if (d.horizontalDistanceSqr() > 1e-4) aimYaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    void addLane(Vec3 at, int ticks, boolean fire) {
        lanes.add(new Lane(at, king.tickCount + ticks, fire));
    }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (exposed > 0) exposed--;
        if (king.level() instanceof ServerLevel level) {
            tickLanes(level);
            kit.tick(level);
        }
    }

    /** Called from the King's whole-body tick (BODY lane free, no decree holding him): true if a brain move started. */
    boolean act() {
        if (king.attackScheduler.laneBusy(RoyalAttackLane.BODY)) return false;
        String f = forced;
        forced = null;
        mind.temperature(king.phase() == RoyalBossEntity.Phase.THREE ? 1.1 : 0.8);
        if (f == null) f = kit.react(read);         // REACT before ATTACK: a hugger or someone at his back is answered now
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || king.getTarget() == null) return false;
        king.attackScheduler.cancel(RoyalAttackLane.BODY);
        forced = name;
        return act();
    }

    /** After the King's own rotation: turn toward the move's aim. */
    void face() {
        if (charging || kit.holdsBody()) return;
        if (Float.isNaN(aimYaw)) {          // no move aiming: on foot he keeps squared up to the target
            LivingEntity t = read.target();
            if (t == null || !grounded() || king.attackScheduler.laneBusy(RoyalAttackLane.BODY)) return;
            Vec3 d = t.position().subtract(king.position());
            if (d.horizontalDistanceSqr() < 1e-4) return;
            float want = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
            float y = Mth.approachDegrees(king.getYRot(), want, 3.5F);
            king.setYRot(y);
            king.yBodyRot = y;
            return;
        }
        float y = Mth.approachDegrees(king.getYRot(), aimYaw, 6F);
        king.setYRot(y);
        king.yBodyRot = y;
        king.yHeadRot = y;
    }

    boolean begin(String id, int ticks, String clip, IntConsumer tick, Runnable end) {
        reach.reset();
        if (!(king.level() instanceof ServerLevel)) return false;
        return king.beginRoyalAttack(id, RoyalAttackLane.BODY, 1, 0, ticks, 0, new RoyalAttackScheduler.Action() {
            public void onStart() {
                if (clip != null) king.triggerAnim("brain_action", clip);
            }

            public void onActive(int elapsed) {
                tick.accept(elapsed);
            }

            public void onComplete() {
                aimYaw = Float.NaN;
                end.run();
            }
        });
    }

    float dmg(float k) {
        return king.royalAttackDamage() * k;
    }

    DamageSource src() {
        return king.damageSources().mobAttack(king);
    }

    boolean foe(LivingEntity e) {
        return e != king && e.isAlive() && king.canDamageWithRoyalAttack(e) && !(e instanceof net.minecraft.world.entity.player.Player p && (p.isCreative() || p.isSpectator()));
    }

    // ---- Three-crown pincer: the side heads close the flanks, the centre head drives down the middle

    private void pincer() {
        aim("pincer", C_HEAD, 0.8, 1.0);
        read.tell(king.position());
        king.playRoyalSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 0.6F);
        begin("pincer", 32 + LAG, "pincer", e -> {
            if (!(king.level() instanceof ServerLevel level)) return;
            if (e >= LAG + 9 && e <= LAG + 13)
                for (List<Reach.Pt> side : List.of(L_HEAD, R_HEAD))
                    for (LivingEntity v : reach.sweep("pincer", side, e, 2.6, this::foe)) {
                        v.hurt(src(), dmg(1.1F));
                        Vec3 in = king.position().subtract(v.position()).multiply(1, 0, 1).normalize().scale(0.8);
                        v.setDeltaMovement(in.add(0, 0.3, 0));
                        v.hurtMarked = true;
                    }
            if (e == LAG + 16) read.resolve();
            if (e >= LAG + 16 && e <= LAG + 20)
                for (LivingEntity v : reach.sweep("pincer", C_HEAD, e, 3.0, this::foe)) {
                    v.hurt(src(), dmg(1.6F));
                    v.setDeltaMovement(v.getDeltaMovement().multiply(1, 0, 1).add(0, -0.6, 0));
                    v.hurtMarked = true;
                    level.sendParticles(ParticleTypes.EXPLOSION, v.getX(), v.getY(), v.getZ(), 1, 0, 0, 0, 0);
                }
            if (e == LAG + 18) king.playRoyalSound(SoundEvents.GENERIC_EXPLODE, 0.6F);
        }, () -> {});
    }

    // ---- Tail flail

    private void tail(boolean left) {
        String clip = left ? "tail_flail_l" : "tail_flail_r";
        aim(clip, TAIL, 0.55, 1.05);
        king.playRoyalSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4F);
        begin(clip, 32 + LAG, clip, e -> {
            if (e < LAG + 11 || e > LAG + 21) return;
            for (LivingEntity v : reach.sweep(clip, TAIL, e, 2.8, this::foe)) {
                v.hurt(src(), dmg(1.2F));
                Vec3 out = v.position().subtract(king.position()).multiply(1, 0, 1).normalize().scale(2.2);
                v.setDeltaMovement(out.add(0, 0.7, 0));
                v.hurtMarked = true;
            }
            if (e == LAG + 14) king.playRoyalSound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 0.5F);
        }, () -> {});
    }

    // ---- Pin: the foot comes down on the target and holds it for the bite

    private void pin() {
        aim("pin", R_FOOT, 0.6, 0.72);
        pinnedId = -1;
        pinDamage = 0;
        begin("pin", 40 + LAG, "pin", e -> {
            if (!(king.level() instanceof ServerLevel level)) return;
            if (e >= LAG + 12 && e <= LAG + 14 && pinnedId < 0)
                for (LivingEntity v : reach.sweep("pin", R_FOOT, e, 2.4, this::foe)) {
                    v.hurt(src(), dmg(0.9F));
                    if (pinnedId < 0 && v.getBbWidth() < 3) pinnedId = v.getId();
                    level.sendParticles(ParticleTypes.EXPLOSION, v.getX(), v.getY(), v.getZ(), 2, 0.5, 0, 0.5, 0);
                    king.playRoyalSound(net.minecraft.sounds.SoundEvents.ANVIL_LAND, 0.4F);
                }
            if (pinnedId >= 0 && level.getEntity(pinnedId) instanceof LivingEntity v && v.isAlive()) {
                if (e < LAG + 30) {
                    Vec3[] foot = reach.now("pin", R_FOOT, e, Map.of());
                    Vec3 at = foot[1];
                    v.setDeltaMovement(Vec3.ZERO);
                    if (v.position().distanceToSqr(at.x, v.getY(), at.z) > 1)
                        if (v instanceof ServerPlayer sp) sp.connection.teleport(at.x, v.getY(), at.z, v.getYRot(), v.getXRot());
                        else v.moveTo(at.x, v.getY(), at.z);
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 6, false, false));
                    v.hurtMarked = true;
                }
                if (e == LAG + 24) {
                    v.hurt(src(), dmg(1.6F));
                    king.playRoyalSound(SoundEvents.RAVAGER_ATTACK, 0.5F);
                }
            }
        }, () -> pinnedId = -1);
    }

    /** From the King's hurt: hitting him while he pins breaks it (an opening). */
    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
        if (pinnedId >= 0 && (pinDamage += dealt) >= king.getMaxHealth() * 0.03F) {
            pinnedId = -1;
            exposed = 40;
            mind.recover(36);
            kit.stagger();
            king.playRoyalSound(SoundEvents.RAVAGER_STUNNED, 0.6F);
        } else if (source.getEntity() != null) {
            kit.flinch(source.getEntity().position(), dealt);
        }
    }

    // ---- Steam rupture: a lane of fire and a lane of frost crossing under the target; where they meet the ground bursts

    private void steam() {
        LivingEntity t = read.target();
        if (t == null || !(king.level() instanceof ServerLevel level)) return;
        Vec3 cross = ground(level, read.aim(king.position(), 20, 3.5));
        Vec3 f = cross.subtract(king.position()).multiply(1, 0, 1);
        f = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
        Vec3 fire = rot(f, 40), frost = rot(f, -40);
        king.triggerAnim("head_left", "shoot");
        king.triggerAnim("head_right", "shoot");
        king.playRoyalSound(SoundEvents.BLAZE_SHOOT, 0.5F);
        Vec3 c = cross;
        begin("steam_rupture", 64, null, e -> {
            if (e >= 4 && e < 20 && e % 2 == 0) {
                int i = (e - 4) / 2;                       // 8 slabs each, from the far ends in to the crossing
                double d = 12 - i * 3;
                layLane(level, c.add(fire.scale(-d)), fire, true);
                layLane(level, c.add(frost.scale(d)), frost.scale(-1), false);
            }
            if (e >= 22 && e < 44 && e % 2 == 0) {
                level.sendParticles(ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 8, 1.2, 0.1, 1.2, 0.05);
                if (e % 6 == 0) level.playSound(null, c.x, c.y, c.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 2F, 0.5F);
            }
            if (e == 44) {
                AntarchyProp.spawn(level, "king_steam_geyser", c, 0, 0, 1.3F, 50, king).play("erupt>~vent").fade(14);
                level.playSound(null, c.x, c.y, c.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, 0.6F);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(4, 6, 4), this::foe))
                    if (v.distanceToSqr(c.x, v.getY(), c.z) < 3.8 * 3.8) {
                        v.hurt(src(), dmg(1.8F));
                        v.setDeltaMovement(v.getDeltaMovement().add(0, 1.6, 0));
                        v.hurtMarked = true;
                    }
            }
        }, () -> {});
    }

    private void layLane(ServerLevel level, Vec3 at, Vec3 dir, boolean fire) {
        Vec3 g = ground(level, at);
        float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
        AntarchyProp.spawn(level, fire ? "king_cinder_lane" : "king_frost_lane", g.add(dir.scale(-1.5)), yaw, 0, 1F, 120, king).play(fire ? "lay>~smoulder" : "grow").fade(20);
        lanes.add(new Lane(g, king.tickCount + 120, fire));
        level.playSound(null, g.x, g.y, g.z, fire ? SoundEvents.FIRECHARGE_USE : SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1F, 0.6F);
    }

    private void tickLanes(ServerLevel level) {
        lanes.removeIf(l -> king.tickCount >= l.until);
        if (king.tickCount % 10 != 0) return;
        for (Lane l : lanes)
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(l.at, l.at).inflate(1.8, 2, 1.8), this::foe)) {
                if (l.fire) {
                    v.hurt(king.damageSources().inFire(), dmg(0.12F));
                    v.setSecondsOnFire(3);
                } else {
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                    v.setTicksFrozen(Math.min(v.getTicksRequiredToFreeze() + 40, v.getTicksFrozen() + 30));
                }
            }
    }

    // ---- Glacier rampart, then the charge into it

    private void rampart() {
        LivingEntity t = read.target();
        if (t == null || !(king.level() instanceof ServerLevel level)) return;
        king.triggerAnim("head_right", "shoot");
        king.playRoyalSound(SoundEvents.GLASS_BREAK, 0.4F);
        Vec3 f = t.position().subtract(king.position()).multiply(1, 0, 1);
        f = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
        Vec3 behind = t.position().add(f.scale(6));
        Vec3 ff = f;
        begin("rampart", 24, null, e -> {
            if (e % 2 != 0 || e > 12) return;
            int i = e / 2;                      // seven spikes, the middle first, out to both sides
            for (int s : i == 0 ? new int[] {0} : new int[] {i, -i}) {
                Vec3 p = ground(level, behind.add(rot(ff, 90).scale(s * 2.6)).add(ff.scale(Math.abs(s) * -0.6)));
                RoyalIceSpikeEntity spike = RoyalIceSpikeEntity.create(level, p, king, dmg(0.5F), 2.0, 40, 60, 1);
                level.addFreshEntity(spike);
            }
        }, () -> {});
    }

    private void charge() {
        LivingEntity t = read.target();
        if (t == null) return;
        Vec3 f = t.position().subtract(king.position()).multiply(1, 0, 1);
        chargeDir = f.lengthSqr() < 1e-4 ? new Vec3(0, 0, 1) : f.normalize();
        chargeStruck.clear();
        king.playRoyalSound(net.minecraft.sounds.SoundEvents.RAVAGER_ROAR, 0.5F);
        begin("ground_charge", 44, "charge", e -> {
            if (!(king.level() instanceof ServerLevel level)) return;
            LivingEntity tt = read.target();
            if (e < 6) return;
            charging = true;
            if (tt != null) {     // a wide turn: two and a half degrees a tick at most
                Vec3 want = tt.position().subtract(king.position()).multiply(1, 0, 1);
                if (want.lengthSqr() > 1e-4) {
                    double have = Math.atan2(chargeDir.z, chargeDir.x), w = Math.atan2(want.z, want.x);
                    double d = Mth.clamp(Mth.wrapDegrees(Math.toDegrees(w - have)), -2.5, 2.5);
                    chargeDir = rot(chargeDir, d);
                }
            }
            float yaw = (float) Math.toDegrees(Math.atan2(chargeDir.z, chargeDir.x)) - 90;
            king.setYRot(yaw);
            king.yBodyRot = yaw;
            Vec3 v = king.getDeltaMovement();
            king.setDeltaMovement(chargeDir.x * 0.85, v.y, chargeDir.z * 0.85);
            for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, king.getBoundingBox().inflate(2).move(chargeDir.scale(6)), this::foe)) {
                if (!reachStruck(victim)) continue;
                victim.hurt(src(), dmg(1.4F));
                victim.setDeltaMovement(chargeDir.scale(2.2).add(0, 0.9, 0));
                victim.hurtMarked = true;
            }
            boolean spike = !level.getEntitiesOfClass(RoyalIceSpikeEntity.class, king.getBoundingBox().inflate(3).move(chargeDir.scale(6))).isEmpty();
            if (king.horizontalCollision || spike || e >= 40) {
                level.getEntitiesOfClass(RoyalIceSpikeEntity.class, king.getBoundingBox().inflate(6)).forEach(net.minecraft.world.entity.Entity::discard);
                skid(level, spike ? 124 : 45);
                king.attackScheduler.cancel(RoyalAttackLane.BODY);
                if (spike) kit.knockdown();             // into his own rampart: felled, the long opening
            }
        }, () -> charging = false);
    }

    private final java.util.Set<Integer> chargeStruck = new java.util.HashSet<>();

    private boolean reachStruck(LivingEntity v) {
        return chargeStruck.add(v.getId());
    }

    private void skid(ServerLevel level, int stun) {
        charging = false;
        king.setDeltaMovement(king.getDeltaMovement().scale(0.2));
        king.triggerAnim("brain_action", "skid");
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, king.getX(), king.getY() + 0.5, king.getZ(), 30, 4, 0.5, 4, 0.02);
        king.playRoyalSound(SoundEvents.RAVAGER_STUNNED, 0.5F);
        exposed = stun;
        mind.recover(stun);
    }

    // ---- helpers

    static Vec3 rot(Vec3 v, double deg) {
        double a = Math.toRadians(deg), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(v.x * c - v.z * s, v.y, v.x * s + v.z * c);
    }

    static Vec3 ground(ServerLevel level, Vec3 at) {
        BlockPos p = BlockPos.containing(at);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
        if (Math.abs(y - at.y) > 12) y = (int) Math.floor(at.y);
        return new Vec3(at.x, y, at.z);
    }
}
