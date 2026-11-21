package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import com.groid.cinematics.compat.alexscaves.PrimalMagma;
import com.groid.cinematics.vfx.Vfx;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the King's gem-fed kit (docs/beasts/GEMFED.md): Gilded Scales, Regal Cross, Wall of Succession, Triune Sweep, Sovereign Dive,
 * Coronation, Bite Combo, Head Sweep, Tail Hammer, Wing Buffet, and his reactions (flinches, stagger, knockdown, the phase roar). Moves are added
 * to {@link KingBrain}'s mind; hit ticks are clip ticks plus {@link KingBrain#LAG}, read from the clips through the brain's rig.
 */
final class KingKit {
    static final int GOLD = 0xFFC94A, GOLD2 = 0xFFF2B0, EMBER = 0xFF6A1A, EMBER2 = 0xFFD27A, ICE = 0x8FD4FF, ICE2 = 0xE8F8FF;
    private static final int L = KingBrain.LAG;
    private static final double G = 0.08;              // prop gravity, blocks per tick squared

    private final KingBrain b;
    private final KingEntity king;

    private record Ev(int at, Runnable run) {}

    private record Placed(BlockPos pos, BlockState was, int until) {}

    private final List<Ev> evs = new ArrayList<>();
    private final List<Placed> placed = new ArrayList<>();
    private boolean bodyHeld;
    private int flinchCooldown;
    private RoyalBossEntity.Phase roaredFor = RoyalBossEntity.Phase.ONE;

    KingKit(KingBrain brain, KingEntity king) {
        this.b = brain;
        this.king = king;
        var m = brain.mind;
        m.add("gilded_scales", r -> b.grounded() && r.distance() >= 8 && r.distance() <= 40 && !r.aloft() ? 4 + (r.standingStill() || r.ranged() ? 4 : 0) : 0,
                r -> scales()).cooldown(260);
        m.add("regal_cross", r -> r.distance() >= 10 && r.distance() <= 42 && !r.covered() ? 4 + (r.habit() == TargetRead.Dodge.STILL ? 3 : 0) + (r.ranged() ? 2 : 0) : 0,
                r -> cross()).cooldown(220);
        m.add("succession_wall", r -> b.grounded() && r.distance() >= 8 && r.distance() <= 26 && r.bearing() == TargetRead.Bearing.FRONT
                ? 5 + (r.shielding() ? 2 : 0) : 0, r -> wall()).cooldown(300);
        m.add("triune_sweep", r -> b.grounded() && r.distance() >= 12 && r.distance() <= 30 && r.bearing() == TargetRead.Bearing.FRONT
                ? 4 + (r.fleeing() ? 2 : 0) + (r.habit() == TargetRead.Dodge.LEFT || r.habit() == TargetRead.Dodge.RIGHT ? 2 : 0) : 0, r -> sweep()).cooldown(280);
        m.add("sovereign_dive", r -> sky() && r.distance() >= 18 && r.distance() <= 64 && !r.covered()
                ? 3 + (r.fleeing() ? 5 : 0) + (b.grounded() ? 0 : 4) : 0, r -> dive()).cooldown(360);
        m.add("coronation", r -> king.phase() != RoyalBossEntity.Phase.ONE && b.grounded() && sky() && r.distance() <= 40 && !r.covered() ? 3 : 0,
                r -> coronation()).cooldown(900);
        m.add("bite_combo", r -> b.grounded() && b.fits("bite_combo", KingBrain.L_HEAD, 0.3, 0.5, 4.0, 30) ? 6 : 0, r -> bite()).cooldown(80);
        m.add("head_sweep", r -> b.grounded() && b.fits("head_sweep", KingBrain.C_HEAD, 0.4, 0.65, 4.0, 25)
                ? 5 + (r.habit() == TargetRead.Dodge.LEFT || r.habit() == TargetRead.Dodge.RIGHT ? 3 : 0) : 0, r -> headSweep()).cooldown(90);
        m.add("tail_hammer", r -> b.grounded() && r.bearing() == TargetRead.Bearing.BEHIND && r.distance() <= 30 ? 8 : 0, r -> tailHammer()).cooldown(120);
        m.add("wing_buffet", r -> b.grounded() && r.distance() <= 13 ? 8 : 0, r -> buffet()).cooldown(140);
    }

    /** A move is driving his body (the dive, Coronation): the King's own movement keeps off. */
    boolean holdsBody() { return bodyHeld; }

    // ---------------------------------------------------------------------------------------------- the clock, reactions

    void tick(ServerLevel level) {
        if (flinchCooldown > 0) flinchCooldown--;
        if (bodyHeld && !king.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {      // its move was cut off: put him down
            bodyHeld = false;
            king.kingTouchDown();
        }
        int now = king.tickCount;
        List<Ev> due = new ArrayList<>();
        evs.removeIf(e -> {
            if (e.at > now) return false;
            due.add(e);
            return true;
        });
        due.forEach(e -> e.run.run());
        placed.removeIf(p -> {
            if (p.until > now) return false;
            restore(level, p);
            return true;
        });
        RoyalBossEntity.Phase ph = king.phase();
        if (ph.ordinal() > roaredFor.ordinal() && b.grounded() && !king.attackScheduler.laneBusy(RoyalAttackLane.BODY)) {
            roaredFor = ph;
            roar();
        }
    }

    private void later(int ticks, Runnable r) {
        evs.add(new Ev(king.tickCount + ticks, r));
    }

    /** REACT: answers that never wait behind a pick (a hugger under him, someone at his back); null when none applies. */
    @Nullable
    String react(TargetRead r) {
        if (!b.grounded() || b.mind.recovering() || r.target() == null) return null;
        if (r.distance() <= 11 && b.mind.ready("wing_buffet")) return "wing_buffet";
        if (r.bearing() == TargetRead.Bearing.BEHIND && r.distance() <= 26 && b.mind.ready("tail_hammer")) return "tail_hammer";
        return null;
    }

    /** From the King's hurt: a flinch toward where the blow came from when nothing holds his body. */
    void flinch(Vec3 from, float dealt) {
        if (flinchCooldown > 0 || dealt < king.getMaxHealth() * 0.025F || king.attackScheduler.laneBusy(RoyalAttackLane.BODY) || !b.grounded()) return;
        flinchCooldown = 60;
        Vec3 d = from.subtract(king.position()).multiply(1, 0, 1);
        float yaw = king.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        double f = d.dot(fwd), s = d.dot(right);
        String clip = Math.abs(s) > Math.abs(f) ? (s > 0 ? "flinch_right" : "flinch_left") : (f < 0 ? "flinch_rear" : "flinch_front");
        if (dealt >= king.getMaxHealth() * 0.08F) clip = "flinch_heavy";    // one huge blow: he rears and roars whatever side it came from
        king.triggerAnim("brain_action", clip);
    }

    /** His pin broken: he staggers back (the opening). */
    void stagger() {
        king.attackScheduler.cancel(RoyalAttackLane.BODY);
        king.triggerAnim("brain_action", "stagger_heavy");
    }

    /** Charged into the rampart: felled, then he gets up (held on the BODY lane so nothing else starts meanwhile). */
    void knockdown() {
        later(1, () -> b.begin("knocked", 84 + 40, "knockdown", e -> {
            if (e == 1 && king.level() instanceof ServerLevel level) {
                level.playSound(null, king.getX(), king.getY(), king.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2F, 0.5F);
                Vfx.at(level, "antarchy/king/dive_shock", king.position()).scale(0.6).tint(GOLD, GOLD2).send();
            }
            if (e == 84) {
                king.triggerAnim("brain_action", "get_up");
                king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.7F);
            }
        }, () -> {}));
    }

    private void roar() {
        b.faceTarget();
        king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.55F);
        b.begin("roar_triune", L + 60, "roar_triune", e -> {
            if (e == L + 20 && king.level() instanceof ServerLevel level) {
                Vfx.at(level, "antarchy/king/buffet", king.position()).scale(1.6).tint(GOLD, GOLD2).send();
                for (LivingEntity v : foes(level, king.position(), 14)) {
                    Vec3 out = away(v, 1.6);
                    v.setDeltaMovement(out.add(0, 0.5, 0));
                    v.hurtMarked = true;
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                }
            }
        }, () -> {});
    }

    // ---------------------------------------------------------------------------------------------- Gilded Scales

    private void scales() {
        LivingEntity t = b.read.target();
        if (t == null || !(king.level() instanceof ServerLevel level)) return;
        b.faceTarget();
        king.playRoyalSound(AntarchySoundEvents.KING_WING_FLAP.get(), 0.7F);
        Vec3 centre = b.read.aim(king.position(), 30, 3.0);
        b.begin("gilded_scales", L + 40, "scales_shed", e -> {
            if (e != L + 27) return;
            int n = 14 + king.getRandom().nextInt(7) + (king.phase() == RoyalBossEntity.Phase.THREE ? 4 : 0);
            Vec3 toward = centre.subtract(king.position()).multiply(1, 0, 1);
            toward = toward.lengthSqr() < 1e-4 ? fwd() : toward.normalize();
            king.playRoyalSound(SoundEvents.ARMOR_EQUIP_GOLD, 0.6F);
            for (int i = 0; i < n; i++) {
                double a = king.getRandom().nextDouble() * Math.PI * 2, r = 1.5 + Math.sqrt(king.getRandom().nextDouble()) * 8.5;
                Vec3 land = KingBrain.ground(level, centre.add(Math.cos(a) * r, 0, Math.sin(a) * r).add(toward.scale(-1.5)));
                Vec3 from = king.position().add(0, 9 + king.getRandom().nextDouble() * 2, 0).add(KingBrain.rot(toward, (i % 2 == 0 ? 1 : -1) * 70).scale(5));
                int flight = 16 + king.getRandom().nextInt(8);
                lob(level, "king_scale", from, land.add(0, 0.2, 0), flight, 1.7F, flight + 30 + i * 2 + 4, "~spin", "stuck>~fuse",
                        p -> Vfx.at(level, "antarchy/king/scale_fuse", land).tint(EMBER, GOLD2).send());
                Vec3 at = land;
                later(flight + 30 + i * 2, () -> blast(level, at, 2.8, 0.7F));
            }
        }, () -> {});
    }

    private void blast(ServerLevel level, Vec3 at, double radius, float k) {
        Vfx.at(level, "antarchy/king/scale_blast", at).tint(EMBER, GOLD2).send();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F, 1.3F);
        for (LivingEntity v : foes(level, at, radius)) {
            v.hurt(b.src(), b.dmg(k));
            v.setDeltaMovement(away(v, at, 0.9).add(0, 0.5, 0));
            v.hurtMarked = true;
            v.setSecondsOnFire(2);
        }
    }

    // ---------------------------------------------------------------------------------------------- Regal Cross

    private void cross() {
        LivingEntity t = b.read.target();
        if (t == null || !(king.level() instanceof ServerLevel level)) return;
        b.faceTarget();
        Vec3 land = KingBrain.ground(level, b.read.aim(king.position(), 24, 2.5));
        b.begin("regal_cross", L + 34, "regal_cross", e -> {
            if (e != L + 23) return;
            Vec3[] head = b.reach.now("regal_cross", KingBrain.C_HEAD, e, Map.of());
            king.playRoyalSound(AntarchySoundEvents.KING_BEAM_SHOOT.get(), 0.8F);
            int flight = 20;
            lob(level, "king_cross_orb", head[head.length - 1], land.add(0, 1.2, 0), flight, 1.6F, flight + 34, "~fly", "swell", p -> {});
            float yaw0 = king.getRandom().nextFloat() * 90;
            later(flight, () -> markCross(level, land, yaw0));
            later(flight + 16, () -> strikeCross(level, land, yaw0));
            if (king.phase() != RoyalBossEntity.Phase.ONE) {
                later(flight + 6, () -> markCross(level, land, yaw0 + 45));
                later(flight + 26, () -> strikeCross(level, land, yaw0 + 45));
            }
        }, () -> {});
    }

    private void markCross(ServerLevel level, Vec3 c, float yaw) {
        for (int k = 0; k < 4; k++) Vfx.at(level, "antarchy/king/cross_mark", c).dir(dir(yaw + 90 * k)).tint(GOLD, GOLD2).send();
        level.playSound(null, c.x, c.y, c.z, SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 1.5F, 1.4F);
    }

    private void strikeCross(ServerLevel level, Vec3 c, float yaw) {
        Set<Integer> hit = new HashSet<>();
        for (int s = 0; s < 8; s++) {
            int step = s;
            later(s, () -> {
                for (int k = 0; k < 4; k++) {
                    Vec3 p = KingBrain.ground(level, c.add(dir(yaw + 90 * k).scale(1.0 + step * 1.85)));
                    if (step % 2 == 0) bolt(level, p);
                    Vfx.at(level, "antarchy/king/cross_strike", p).tint(GOLD, GOLD2).send();
                    for (LivingEntity v : foes(level, p, 1.7))
                        if (hit.add(v.getId())) {
                            v.hurt(king.damageSources().lightningBolt(), b.dmg(1.2F));
                            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2));
                        }
                }
            });
        }
    }

    // ---------------------------------------------------------------------------------------------- Wall of Succession

    private void wall() {
        if (!(king.level() instanceof ServerLevel level)) return;
        b.faceTarget();
        king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.8F);
        b.begin("succession_wall", L + 44, "succession_wall", e -> {
            if (e != L + 25) return;
            Vec3 o = king.position(), f = fwd();
            king.playRoyalSound(AntarchySoundEvents.KING_STOMP.get(), 0.6F);
            Vfx.at(level, "antarchy/king/tail_crack", o.add(f.scale(10))).tint(EMBER, EMBER2).send();
            Set<Integer> hit = new HashSet<>();
            for (int s = 0; s < 10; s++) {
                int step = s;
                later(s * 3, () -> {
                    double r = 6 + step * 2.1;
                    double ground = o.y;
                    for (double a = -60; a <= 60; a += 20) {
                        Vec3 p = KingBrain.ground(level, o.add(KingBrain.rot(f, a).scale(r)));
                        Vfx.at(level, "antarchy/king/wall_embers", p).tint(EMBER, EMBER2).send();
                    }
                    if (step == 1 || step == 4 || step == 7 || step == 9) {
                        float size = (float) (1.0 + step * 0.12);
                        int count = Math.max(3, (int) Math.round(r * 2.09 / (3.0 * size)));
                        boolean last = step == 9;
                        for (int i = 0; i < count; i++) {
                            double a = -60 + 120.0 * (i + 0.5) / count;
                            Vec3 dir = KingBrain.rot(f, a);
                            Vec3 p = KingBrain.ground(level, o.add(dir.scale(r)));
                            float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
                            AntarchyProp.spawn(level, "king_fire_wall", p, yaw, 0, size, last ? 120 : 16, king).play("rise>~roll").fade(last ? 20 : 6);
                            if (last) b.addLane(p, 120, true);
                        }
                    }
                    for (LivingEntity v : foes(level, o, r + 2)) {
                        Vec3 d = v.position().subtract(o).multiply(1, 0, 1);
                        double dist = d.length();
                        if (dist < r - 1.8 || dist > r + 1.8 || d.normalize().dot(f) < Math.cos(Math.toRadians(62))) continue;
                        if (v.getY() > ground + 1.2 + step * 0.22) continue;            // over the low leading edge
                        if (!hit.add(v.getId())) continue;
                        v.hurt(king.damageSources().inFire(), b.dmg(1.3F));
                        v.setSecondsOnFire(5);
                        v.setDeltaMovement(d.normalize().scale(1.2).add(0, 0.45, 0));
                        v.hurtMarked = true;
                    }
                    if (step % 3 == 0) level.playSound(null, o.x + f.x * r, o.y, o.z + f.z * r, SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.4F, 0.6F);
                });
            }
        }, () -> {});
    }

    // ---------------------------------------------------------------------------------------------- Triune Sweep

    private void sweep() {
        if (!(king.level() instanceof ServerLevel level)) return;
        b.faceTarget();
        king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.65F);
        Set<Integer> hit = new HashSet<>();
        b.begin("triune_sweep", L + 68, "triune_sweep", e -> {
            int c = e - L;
            breath(level, e, c, RoyalHead.Slot.LEFT, KingBrain.L_HEAD, RoyalBeamElement.FIRE, 31, -55, 25, hit);
            breath(level, e, c, RoyalHead.Slot.RIGHT, KingBrain.R_HEAD, RoyalBeamElement.ICE, 24, 55, -25, hit);
            breath(level, e, c, RoyalHead.Slot.CENTER, KingBrain.C_HEAD, RoyalBeamElement.KING_GOLD, 24, 0, 0, hit);
            if (c == 24) king.playRoyalSound(AntarchySoundEvents.KING_BEAM_SHOOT.get(), 0.7F);
        }, this::hideBeams);
    }

    private void breath(ServerLevel level, int e, int c, RoyalHead.Slot slot, List<Reach.Pt> head, RoyalBeamElement el, int start, double from, double to, Set<Integer> hit) {
        if (c < start || c > start + 32) {
            if (c == start + 33) king.showRoyalBeam(slot, el, null);
            return;
        }
        double u = (c - start) / 32.0;
        Vec3[] pts = b.reach.now("triune_sweep", head, e, Map.of());
        Vec3 o = pts[pts.length - 1];
        double yaw = from + (to - from) * u;
        double pitch = slot == RoyalHead.Slot.CENTER ? Mth.lerp(u, 6, 22) : 14;     // the crown head's line walks in toward him
        Vec3 flat = KingBrain.rot(fwd(), yaw);
        Vec3 dir = flat.scale(Math.cos(Math.toRadians(pitch))).add(0, -Math.sin(Math.toRadians(pitch)), 0).normalize();
        Vec3 end = o.add(dir.scale(34));
        var clip = level.clip(new ClipContext(o, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, king));
        end = clip.getLocation();
        king.showRoyalBeam(slot, el, end);
        if (c % 3 == 0)
            Vfx.at(level, el == RoyalBeamElement.ICE ? "antarchy/king/rime" : el == RoyalBeamElement.FIRE ? "antarchy/king/burn" : "antarchy/king/cross_strike", end)
                    .tint(el == RoyalBeamElement.ICE ? ICE : el == RoyalBeamElement.FIRE ? EMBER : GOLD, el == RoyalBeamElement.ICE ? ICE2 : GOLD2).send();
        if (c % 4 != 0) return;
        AABB box = new AABB(o, end).inflate(2);
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, box, b::foe)) {
            if (Reach.segDist(v.getBoundingBox().getCenter(), o, end) > 1.6 + v.getBbWidth() / 2) continue;
            switch (el) {
                case FIRE -> {
                    v.hurt(king.damageSources().inFire(), b.dmg(0.35F));
                    v.setSecondsOnFire(4);
                }
                case ICE -> {
                    v.hurt(king.damageSources().freeze(), b.dmg(0.3F));
                    v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
                    v.setTicksFrozen(Math.min(v.getTicksRequiredToFreeze() + 60, v.getTicksFrozen() + 40));
                }
                default -> v.hurt(king.damageSources().lightningBolt(), b.dmg(hit.add(v.getId()) ? 0.7F : 0.4F));
            }
        }
    }

    private void hideBeams() {
        king.showRoyalBeam(RoyalHead.Slot.LEFT, RoyalBeamElement.FIRE, null);
        king.showRoyalBeam(RoyalHead.Slot.RIGHT, RoyalBeamElement.ICE, null);
        king.showRoyalBeam(RoyalHead.Slot.CENTER, RoyalBeamElement.KING_GOLD, null);
    }

    // ---------------------------------------------------------------------------------------------- Sovereign Dive (and Coronation's end)

    private boolean sky() {
        return king.level().canSeeSky(BlockPos.containing(king.position().add(0, 16, 0)));
    }

    private void dive() {
        if (!(king.level() instanceof ServerLevel level) || b.read.target() == null) return;
        boolean fromGround = b.grounded();
        int up = fromGround ? 30 : 0;               // takeoff
        int hover = 12;
        Vec3 start = king.position();
        Vec3 apex = start.add(0, 14, 0);
        bodyHeld = true;
        king.kingLiftOff();
        if (fromGround) {
            king.triggerAnim("brain_action", "takeoff");
            king.playRoyalSound(AntarchySoundEvents.KING_WING_FLAP.get(), 0.8F);
        }
        Vec3[] fold = new Vec3[2];      // where the stoop starts, where it lands
        int[] impact = {-1};
        b.begin("sovereign_dive", up + hover + 26 + 34, null, e -> {
            LivingEntity t = b.read.target();
            if (impact[0] < 0) {
                Vec3 p;
                if (e < up) {
                    double u = ease((double) e / up);
                    p = start.lerp(apex, u);
                } else if (e < up + hover) {
                    if (e == up) king.triggerAnim("brain_action", "hover");
                    Vec3 here = fromGround ? apex : start;
                    Vec3 over = t == null ? here : new Vec3(t.getX(), Math.max(here.y, t.getY() + 12), t.getZ());
                    p = here.lerp(over, 0.15 * (e - up) / hover);
                    if (t != null) b.faceToward(t.position());
                } else {
                    if (fold[0] == null) {
                        fold[0] = king.position();
                        fold[1] = KingBrain.ground(level, t == null ? fold[0].add(fwd().scale(16)) : b.read.aim(king.position(), 10, 2.0));
                        king.triggerAnim("brain_action", "dive");
                        king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.9F);
                        Vfx.on(king, "antarchy/king/dive_trail", 0, 0, 0).tint(GOLD, GOLD2).send();
                        Vfx.at(level, "antarchy/king/cross_mark", fold[1]).dir(fwd()).scale(0.6).tint(GOLD, EMBER2).send();
                    }
                    int d = e - up - hover;
                    int len = (int) Mth.clamp(fold[0].distanceTo(fold[1]) / 1.7, 8, 24);
                    double u = Math.min(1, (double) d / len);
                    p = fold[0].lerp(fold[1], u * u);
                    b.faceToward(fold[1]);
                    if (u >= 1) {
                        impact[0] = e;
                        land(level, fold[1]);
                    }
                }
                king.setPos(p.x, p.y, p.z);
                king.setDeltaMovement(Vec3.ZERO);
                king.getMoveControl().setWantedPosition(p.x, p.y, p.z, 0.0);
            }
        }, () -> {
            bodyHeld = false;
            if (impact[0] < 0) king.kingTouchDown();
        });
    }

    private static double ease(double u) {
        return u * u * (3 - 2 * u);
    }

    private void land(ServerLevel level, Vec3 at) {
        bodyHeld = false;
        king.setPos(at.x, at.y, at.z);
        king.kingTouchDown();
        king.triggerAnim("brain_action", "dive_impact");
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.5F);
        king.playRoyalSound(AntarchySoundEvents.KING_STOMP.get(), 0.5F);
        AntarchyProp.spawn(level, "king_crater", at, king.yBodyRot, 0, 1.6F, 120, king).play("heave>settle").fade(30);
        Vfx.at(level, "antarchy/king/dive_shock", at).tint(GOLD, EMBER2).send();
        for (LivingEntity v : foes(level, at, 10)) {
            double d = Math.sqrt(v.distanceToSqr(at.x, v.getY(), at.z));
            float k = (float) Mth.clamp(1.9 - d * 0.12, 0.6, 1.9);
            v.hurt(b.src(), b.dmg(k));
            v.setDeltaMovement(away(v, at, 1.8 - d * 0.08).add(0, 0.9, 0));
            v.hurtMarked = true;
        }
        magmaRim(level, at);
        b.mind.recover(20);
    }

    /** The crater's rim turns to Primal Magma (Alex's Caves) or magma for 8 s, then back as it was. */
    private void magmaRim(ServerLevel level, Vec3 at) {
        if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(level, king)) return;
        BlockState magma = PrimalMagma.state();
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40, r = 6.5 + (i % 3) * 0.6;
            int x = Mth.floor(at.x + Math.cos(a) * r), z = Mth.floor(at.z + Math.sin(a) * r);
            BlockPos top = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z);
            if (Math.abs(top.getY() - at.y) > 3 || i % 2 == 1) continue;
            BlockState was = level.getBlockState(top);
            if (was.isAir() || level.getBlockEntity(top) != null || !was.isCollisionShapeFullBlock(level, top) || was.getDestroySpeed(level, top) < 0) continue;
            if (placed.stream().anyMatch(p -> p.pos.equals(top))) continue;
            level.setBlockAndUpdate(top, magma);
            placed.add(new Placed(top, was, king.tickCount + 160));
        }
    }

    private void restore(ServerLevel level, Placed p) {
        if (level.getBlockState(p.pos).is(PrimalMagma.state().getBlock())) level.setBlockAndUpdate(p.pos, p.was);
    }

    /** On death or removal: every block he changed goes back now. */
    void restoreAll() {
        if (king.level() instanceof ServerLevel level) placed.forEach(p -> restore(level, p));
        placed.clear();
        evs.clear();
        bodyHeld = false;
    }

    // ---------------------------------------------------------------------------------------------- Coronation

    private void coronation() {
        if (!(king.level() instanceof ServerLevel level)) return;
        bodyHeld = true;
        king.kingLiftOff();
        Vec3 start = king.position(), high = start.add(0, 16, 0);
        king.triggerAnim("brain_action", "takeoff");
        king.playRoyalSound(AntarchySoundEvents.KING_WING_FLAP.get(), 0.75F);
        AntarchyProp[] halo = new AntarchyProp[1];
        b.begin("coronation", 112, null, e -> {
            Vec3 p = e < 30 ? start.lerp(high, ease(e / 30.0)) : high.add(0, Math.sin(e * 0.2) * 0.4, 0);
            king.setPos(p.x, p.y, p.z);
            king.setDeltaMovement(Vec3.ZERO);
            king.getMoveControl().setWantedPosition(p.x, p.y, p.z, 0.0);
            LivingEntity t = b.read.target();
            if (t != null) b.faceToward(t.position());
            if (e == 30) {
                king.triggerAnim("brain_action", "coronation_cast");
                king.playRoyalSound(AntarchySoundEvents.KING_DECREE_CAST.get(), 0.6F);
                halo[0] = AntarchyProp.spawn(level, "king_crown_halo", high.add(0, 12, 0), 0, 0, 2.6F, 84, king).play("charge>~spin").fade(8);
                Vfx.on(king, "antarchy/king/crown_charge", 0, 4, 0).tint(GOLD, GOLD2).send();
            }
            if (e == 82) king.triggerAnim("brain_action", "hover");
            if (e >= 40 && e < 110 && (e - 40) % 5 == 0 && t != null) {
                int k = (e - 40) / 5;
                double r = Math.max(2, 16 - k * 1.05), a = k * 0.9;
                Vec3 at = KingBrain.ground(level, t.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
                switch (k % 3) {
                    case 0 -> {
                        lob(level, "king_scale", at.add(0, 22, 0), at.add(0, 0.2, 0), 14, 1.7F, 14 + 12, "~spin", "stuck>~fuse", q -> {});
                        later(14 + 10, () -> blast(level, at, 2.8, 0.8F));
                    }
                    case 1 -> level.addFreshEntity(RoyalIceSpikeEntity.create(level, at, king, b.dmg(0.6F), 2.0, 40, 60, 1));
                    default -> {
                        Vfx.at(level, "antarchy/king/cross_mark", at).dir(dir(king.getRandom().nextFloat() * 180)).scale(0.25).tint(GOLD, GOLD2).send();
                        later(10, () -> {
                            bolt(level, at);
                            for (LivingEntity v : foes(level, at, 2.2)) v.hurt(king.damageSources().lightningBolt(), b.dmg(0.9F));
                        });
                    }
                }
            }
            if (e == 108 && halo[0] != null && halo[0].isAlive()) halo[0].play("burst");
        }, () -> {
            bodyHeld = false;
            later(1, () -> {
                if (!b.force("sovereign_dive")) king.kingTouchDown();
            });
        });
    }

    // ---------------------------------------------------------------------------------------------- close moves

    private void bite() {
        // the clip strikes fire head 0.40 s, frost head 0.775 s, crown head 1.25 s (KingReachTest): the first bite must land, so it gates the move
        b.aim("bite_combo", KingBrain.L_HEAD, 0.3, 0.5);
        king.playRoyalSound(AntarchySoundEvents.KING_BITE.get(), 0.9F);
        b.begin("bite_combo", L + 38, "bite_combo", e -> {
            if (!(king.level() instanceof ServerLevel level)) return;
            int c = e - L;
            bitesAt(level, e, c, 6, KingBrain.L_HEAD, 0.9F, EMBER);
            bitesAt(level, e, c, 14, KingBrain.R_HEAD, 0.9F, ICE);
            bitesAt(level, e, c, 23, KingBrain.C_HEAD, 1.4F, GOLD);
        }, () -> {});
    }

    private void bitesAt(ServerLevel level, int e, int c, int from, List<Reach.Pt> head, float k, int tint) {
        if (c == from) {
            b.reach.reset();
            king.playRoyalSound(AntarchySoundEvents.KING_BITE.get(), 1.0F + (from - 6) * 0.01F);
        }
        if (c < from || c > from + 4) return;
        for (LivingEntity v : b.reach.sweep("bite_combo", head, e, 2.6, b::foe)) {
            v.hurt(b.src(), b.dmg(k));
            Vfx.at(level, "antarchy/king/bite", v.position().add(0, v.getBbHeight() * 0.5, 0)).dir(fwd()).tint(tint, GOLD2).send();
            v.setDeltaMovement(away(v, -0.5).add(0, 0.2, 0));
            v.hurtMarked = true;
        }
    }

    private void headSweep() {
        b.aim("head_sweep", KingBrain.C_HEAD, 0.4, 0.65);       // the crown head sweeps, lowest at 0.525 s (KingReachTest)
        b.begin("head_sweep", L + 20, "head_sweep", e -> {
            if (!(king.level() instanceof ServerLevel level)) return;
            int c = e - L;
            if (c == 7) king.playRoyalSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.4F);
            if (c < 8 || c > 13) return;
            for (List<Reach.Pt> head : List.of(KingBrain.L_HEAD, KingBrain.C_HEAD, KingBrain.R_HEAD))
                for (LivingEntity v : b.reach.sweep("head_sweep", head, e, 3.0, b::foe)) {
                    v.hurt(b.src(), b.dmg(1.0F));
                    Vec3 side = KingBrain.rot(fwd(), -90);
                    v.setDeltaMovement(side.scale(1.6).add(0, 0.45, 0));
                    v.hurtMarked = true;
                    Vfx.at(level, "antarchy/king/sweep_dust", v.position()).dir(side).tint(GOLD, GOLD2).send();
                }
        }, () -> {});
    }

    private void tailHammer() {
        b.aim("tail_hammer", KingBrain.TAIL, 0.6, 0.7);
        king.playRoyalSound(AntarchySoundEvents.KING_ROAR.get(), 0.75F);
        b.begin("tail_hammer", L + 38, "tail_hammer", e -> {
            if (!(king.level() instanceof ServerLevel level) || e != L + 25) return;
            Vec3[] tail = b.reach.now("tail_hammer", KingBrain.TAIL, e, Map.of());
            Vec3 tip = KingBrain.ground(level, tail[tail.length - 1]);
            Vec3 along = tip.subtract(king.position()).multiply(1, 0, 1);
            along = along.lengthSqr() < 1e-4 ? fwd().scale(-1) : along.normalize();
            Vfx.at(level, "antarchy/king/tail_crack", tip).dir(along).tint(GOLD, EMBER2).send();
            level.playSound(null, tip.x, tip.y, tip.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
            Set<Integer> hit = new HashSet<>();
            for (LivingEntity v : foes(level, tip, 4.5))
                if (hit.add(v.getId())) {
                    v.hurt(b.src(), b.dmg(1.5F));
                    v.setDeltaMovement(away(v, tip, 0.6).add(0, 1.0, 0));
                    v.hurtMarked = true;
                }
            for (LivingEntity v : foes(level, tip.add(along.scale(4)), 6))
                if (Reach.segDist(v.position(), tip, tip.add(along.scale(8))) < 1.5 && hit.add(v.getId())) {
                    v.hurt(b.src(), b.dmg(0.8F));
                    v.setDeltaMovement(v.getDeltaMovement().add(0, 0.8, 0));
                    v.hurtMarked = true;
                }
        }, () -> {});
    }

    private void buffet() {
        king.playRoyalSound(AntarchySoundEvents.KING_WING_FLAP.get(), 1.0F);
        b.begin("wing_buffet", L + 24, "wing_buffet", e -> {
            if (!(king.level() instanceof ServerLevel level) || e != L + 12) return;
            Vfx.on(king, "antarchy/king/buffet", 4, 2, 0).scale(1.6).tint(GOLD, GOLD2).send();
            king.playRoyalSound(AntarchySoundEvents.KING_WING_FLAP.get(), 0.7F);
            for (LivingEntity v : foes(level, king.position(), 15)) {
                v.hurt(b.src(), b.dmg(0.5F));
                v.setDeltaMovement(away(v, 2.4).add(0, 0.55, 0));
                v.hurtMarked = true;
            }
            for (Projectile p : level.getEntitiesOfClass(Projectile.class, king.getBoundingBox().inflate(14), p -> p.getOwner() != king)) {
                Vec3 out = p.position().subtract(king.position()).normalize().scale(1.4);
                p.setDeltaMovement(out);
                p.hurtMarked = true;
            }
        }, () -> {});
    }

    // ---------------------------------------------------------------------------------------------- helpers

    /** A prop thrown from {@code from} to land at {@code to} after {@code flight} ticks (a ballistic arc), then {@code landed} played there. */
    private void lob(ServerLevel level, String model, Vec3 from, Vec3 to, int flight, float size, int life, String flying, String landed,
                     java.util.function.Consumer<AntarchyProp> onLand) {
        Vec3 d = to.subtract(from);
        Vec3 v0 = new Vec3(d.x / flight, (d.y + 0.5 * G * flight * flight) / flight, d.z / flight);
        float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        AntarchyProp p = AntarchyProp.spawn(level, model, from, yaw, 0, size, life, king).play(flying).fade(6);
        p.setDeltaMovement(v0);
        p.tick(q -> {
            if (q.tickCount < flight) q.setDeltaMovement(q.getDeltaMovement().add(0, -G, 0));
            else if (q.tickCount == flight) {
                q.setDeltaMovement(Vec3.ZERO);
                q.setPos(to.x, to.y, to.z);
                q.play(landed);
                onLand.accept(q);
            }
        });
    }

    private void bolt(ServerLevel level, Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(at.x, at.y, at.z);
        bolt.setVisualOnly(true);
        level.addFreshEntity(bolt);
    }

    private List<LivingEntity> foes(ServerLevel level, Vec3 at, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, r * 0.6 + 2, r),
                v -> b.foe(v) && v.distanceToSqr(at.x, v.getY(), at.z) <= r * r);
    }

    private Vec3 fwd() {
        float yaw = king.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    private static Vec3 dir(float yawDeg) {
        float a = yawDeg * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(a), 0, Mth.cos(a));
    }

    private Vec3 away(LivingEntity v, double speed) {
        return away(v, king.position(), speed);
    }

    private static Vec3 away(LivingEntity v, Vec3 from, double speed) {
        Vec3 d = v.position().subtract(from).multiply(1, 0, 1);
        return (d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize()).scale(speed);
    }
}
