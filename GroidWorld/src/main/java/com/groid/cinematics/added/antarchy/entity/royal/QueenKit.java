package com.groid.cinematics.added.antarchy.entity.royal;

import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.brain.Reach;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import com.groid.cinematics.added.antarchy.entity.royal.attack.RoyalAttackLane;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import com.groid.cinematics.vfx.Vfx;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Queen's gem-fed kit (docs/beasts/GEMFED.md, the Queen): Event Horizon, Void Maw, Tidal Lock, Twelve Hours, Wing Shear, Rewind,
 * Blink Strike, The Hour Falls and the gravity downbeat, with her reactions (flinches, the air stagger, the phase roar). Moves go on
 * {@link QueenBrain}'s mind; body blows hit on clip ticks (+ {@link QueenBrain#LAG}) from the limb's posed position, windows measured by
 * QueenReachTest.
 */
final class QueenKit {
    static final int VIOLET = 0x5B2A8C, VIOLET2 = 0xB58CFF, BLOOD = 0xC8203A, BLOOD2 = 0xFF8A9A, SAND = 0xB9A27A, SAND2 = 0xF0E2B8;
    private static final int L = QueenBrain.LAG;
    static final List<Reach.Pt> C_HEAD = KingBrain.C_HEAD, R_HEAD = KingBrain.R_HEAD, TAIL = KingBrain.TAIL;
    static final List<Reach.Pt> L_WING = List.of(new Reach.Pt("L_wing", 26, 94.5, -48), new Reach.Pt("L_wing2", 75, 95, -36),
            new Reach.Pt("L_wing3", 144, 95, -40), new Reach.Pt("L_wing3", 227, 95, 6));
    static final List<Reach.Pt> R_WING = List.of(new Reach.Pt("R_wing", -26, 94.5, -48), new Reach.Pt("R_wing2", -75, 95, -36),
            new Reach.Pt("R_wing3", -144, 95, -40), new Reach.Pt("R_wing3", -227, 95, 6));

    private final QueenBrain b;
    private final QueenEntity queen;

    private record Ev(int at, Runnable run) {}

    private final List<Ev> evs = new ArrayList<>();
    private boolean bodyHeld;
    private int flinchCooldown;
    private RoyalBossEntity.Phase roaredFor = RoyalBossEntity.Phase.ONE;
    private boolean hadTarget;
    // Tidal Lock: who the tail holds, where its tip was
    private final Set<Integer> held = new HashSet<>();
    private Vec3 tipWas = Vec3.ZERO;
    private float holdBroken;
    // Rewind
    private @Nullable AntarchyProp hourglass;
    private Vec3 mark = Vec3.ZERO;
    private int rewindAt, rewindHits, rewindId = -1;

    QueenKit(QueenBrain brain, QueenEntity queen) {
        this.b = brain;
        this.queen = queen;
        var m = brain.mind;
        m.add("event_horizon", r -> r.distance() >= 10 && r.distance() <= 40 && !r.covered() ? 4 + (r.fleeing() ? 3 : 0) + (r.ranged() ? 2 : 0) : 0,
                r -> horizon()).cooldown(320);
        m.add("void_maw", r -> b.fits("void_maw", C_HEAD, 0.75, 1.0, 4.0, 30) ? 6 + (r.standingStill() || r.shielding() ? 3 : 0) : 0, r -> maw()).cooldown(140);
        m.add("tidal_lock", r -> b.fits("tidal_lock", TAIL, 0.6, 1.05, 4.0, 25)
                ? (r.bearing() == TargetRead.Bearing.BEHIND ? 9 : r.bearing() == TargetRead.Bearing.FRONT ? 1 : 6) : 0, r -> tidal()).cooldown(120);
        m.add("twelve_hours", r -> r.distance() >= 8 && r.distance() <= 40 && !r.covered()
                ? 4 + (r.habit() != TargetRead.Dodge.STILL ? 2 : 0) + (r.fleeing() ? 2 : 0) : 0, r -> hours()).cooldown(360);
        m.add("wing_shear", r -> queen.isRoyalFlying() && b.fits("wing_shear", L_WING, 0.4, 0.7, 3.5, 35) ? 6 + (r.fleeing() ? 3 : 0) : 0,
                r -> shear()).cooldown(110);
        m.add("rewind", r -> r.distance() <= 40 && !r.covered() && rewindAt <= 0 ? 3 + (r.fleeing() ? 4 : 0) + (r.ranged() ? 2 : 0) : 0, r -> rewind()).cooldown(300);
        m.add("gravity_downbeat", r -> underHer(r) ? 9 : 0, r -> downbeat()).cooldown(120);
        m.add("blink_strike", r -> 0, r -> blinkStrike()).cooldown(140);     // a reflex (QueenBrain.tick); here so it can be forced
        m.add("hour_falls", r -> queen.phase() != RoyalBossEntity.Phase.ONE && r.distance() <= 44 && !r.covered() ? 3 : 0, r -> hourFalls()).cooldown(1000);
    }

    /** A move is driving her body (a dive, a blink, The Hour Falls): her own steering keeps off. */
    boolean holdsBody() { return bodyHeld; }

    private static boolean underHer(TargetRead r) {
        return r.target() != null && r.edge() <= 1.5 && r.height() < 0.5;
    }

    // ---------------------------------------------------------------------------------------------- the clock, reactions

    void tick(ServerLevel level) {
        if (flinchCooldown > 0) flinchCooldown--;
        if (bodyHeld && !queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) bodyHeld = false;       // its move was cut off
        int now = queen.tickCount;
        List<Ev> due = new ArrayList<>();
        evs.removeIf(e -> {
            if (e.at > now) return false;
            due.add(e);
            return true;
        });
        due.forEach(e -> e.run.run());
        tickRewind(level);
        LivingEntity t = b.read.target();
        boolean free = !queen.attackScheduler.laneBusy(RoyalAttackLane.BODY);
        if (t != null && !hadTarget && free && !queen.isRoyalFlying()) display("threat_hourglass", 60);
        hadTarget = t != null;
        RoyalBossEntity.Phase ph = queen.phase();
        if (ph.ordinal() > roaredFor.ordinal() && free) {
            roaredFor = ph;
            display("roar_queen", 52);
        }
    }

    private void later(int ticks, Runnable r) {
        evs.add(new Ev(queen.tickCount + ticks, r));
    }

    private void display(String clip, int ticks) {
        queen.playRoyalSound(AntarchySoundEvents.QUEEN_ROAR.get(), clip.equals("roar_queen") ? 0.7F : 0.9F);
        b.begin(clip, ticks, clip, e -> {}, () -> {});
    }

    /** REACT: a foe under her chest is driven into the ground; one at her back is swept up by the tail. */
    @Nullable
    String react(TargetRead r) {
        if (b.mind.recovering() || r.target() == null) return null;
        if (underHer(r) && b.mind.ready("gravity_downbeat")) return "gravity_downbeat";
        if (r.bearing() == TargetRead.Bearing.BEHIND && r.distance() <= 30 && b.mind.ready("tidal_lock")) return "tidal_lock";
        return null;
    }

    void hurt(Vec3 from, float dealt) {
        if (rewindAt > 0 && ++rewindHits >= 2) breakHourglass();         // the mark's counter: press her
        if (!held.isEmpty() && (holdBroken += dealt) >= queen.getMaxHealth() * 0.02F) {   // the tail's hold broken: she tumbles
            held.clear();
            queen.attackScheduler.cancel(RoyalAttackLane.BODY);
            later(1, () -> b.begin("stagger", 32, "stagger_air", e -> {}, () -> {}));
            b.mind.recover(30);
            b.expose(30);
            return;
        }
        if (flinchCooldown > 0 || dealt < queen.getMaxHealth() * 0.025F || queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) return;
        flinchCooldown = 60;
        Vec3 d = from.subtract(queen.position()).multiply(1, 0, 1);
        double f = d.dot(fwd()), s = d.dot(right());
        String clip = Math.abs(s) > Math.abs(f) ? (s > 0 ? "flinch_right" : "flinch_left") : (f < 0 ? "flinch_rear" : "flinch_front");
        if (dealt >= queen.getMaxHealth() * 0.08F) clip = "flinch_heavy";   // one huge blow: she is flung and rights herself
        queen.triggerAnim("brain_action", clip);
    }

    // ---------------------------------------------------------------------------------------------- Event Horizon

    private void horizon() {
        horizon(() -> {});
    }

    /** She blinks above the target and falls on it like a stone; the ground under it caves into a ring that drags everyone in. */
    private void horizon(Runnable after) {
        LivingEntity t = b.read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        Vec3 centre = KingBrain.ground(level, b.read.aim(queen.position(), 20, 1.0));
        Vec3 over = centre.add(0, 16, 0);
        if (!level.noCollision(queen, queen.getBoundingBox().move(over.subtract(queen.position())))) over = centre.add(0, 10, 0);
        final Vec3 top = over;
        bodyHeld = true;
        queen.triggerAnim("brain_action", "blink_out");
        Vfx.at(level, "antarchy/queen/blink_burst", queen.position()).tint(VIOLET, BLOOD2).send();
        level.playSound(null, queen.getX(), queen.getY(), queen.getZ(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4F, 0.5F);
        double[] y = {top.y};
        int[] landed = {-1};
        b.begin("event_horizon", 8 + 16 + 24 + 34, null, e -> {
            if (landed[0] >= 0) return;
            if (e == 8) {
                queen.teleportTo(top.x, top.y, top.z);
                queen.triggerAnim("brain_action", "horizon_dive");
                level.playSound(null, top.x, top.y, top.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 4F, 0.4F);
                AntarchyProp.spawn(level, "queen_ring_heavy", centre.add(0, 0.05, 0), 0, 0, 1.8F, 60, queen).play("rise>~turn").fade(10);
                Vfx.at(level, "antarchy/queen/horizon_mark", centre).tint(VIOLET, VIOLET2).send();
            }
            if (e < 8) return;
            if (e >= 24) y[0] = Math.max(centre.y, y[0] - (0.5 + 0.14 * (e - 24)));
            queen.setPos(top.x, y[0], top.z);
            queen.setDeltaMovement(Vec3.ZERO);
            for (LivingEntity v : foes(level, centre, 7)) {       // the ring drags in, weak at the rim
                Vec3 in = centre.subtract(v.position()).multiply(1, 0, 1);
                double d = in.length();
                if (d < 0.6) continue;
                v.setDeltaMovement(v.getDeltaMovement().add(in.normalize().scale(0.03 + 0.05 * (1 - d / 7))));
                v.hurtMarked = true;
            }
            if (y[0] <= centre.y + 0.01) {
                landed[0] = e;
                impact(level, centre);
                after.run();
            }
        }, () -> bodyHeld = false);
    }

    private void impact(ServerLevel level, Vec3 at) {
        bodyHeld = false;
        queen.triggerAnim("brain_action", "horizon_impact");
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 4F, 0.4F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 3F, 0.4F);
        Vfx.at(level, "antarchy/queen/horizon_impact", at).tint(VIOLET, VIOLET2).send();
        for (LivingEntity v : foes(level, at, 9)) {
            double d = Math.sqrt(v.distanceToSqr(at.x, v.getY(), at.z));
            hit(v, (float) Mth.clamp(1.9 - d * 0.15, 0.6, 1.9), "event_horizon");
            v.setDeltaMovement(away(v, at, 1.6 - d * 0.08).add(0, 0.8, 0));
            v.hurtMarked = true;
        }
        b.mind.recover(30);         // she heaves herself up: the opening
        b.expose(30);
    }

    // ---------------------------------------------------------------------------------------------- Void Maw

    private void maw() {
        b.stoop(L + 20);
        b.aim("void_maw", C_HEAD, 0.75, 1.0);
        queen.playRoyalSound(AntarchySoundEvents.QUEEN_ROAR.get(), 1.3F);
        b.begin("void_maw", L + 34, "void_maw", e -> {
            if (!(queen.level() instanceof ServerLevel level)) return;
            int c = e - L;
            if (c == 15) b.reach.reset();
            if (c >= 15 && c <= 20)
                for (LivingEntity v : b.reach.sweep("void_maw", C_HEAD, e, 2.8, b::foe)) {
                    hit(v, 1.3F, "void_maw");
                    v.setDeltaMovement(away(v, -0.4).add(0, 0.2, 0));
                    v.hurtMarked = true;
                }
            if (c == 18) {           // the jaw closes and leaves a hole where it bit
                Vec3[] h = b.reach.now("void_maw", C_HEAD, e, Map.of());
                Vec3 at = KingBrain.ground(level, h[h.length - 1]).add(0, 1.4, 0);
                RoyalBlackHoleEntity hole = RoyalBlackHoleEntity.create(level, at, 4.0, 40, queen.getUUID());
                level.addFreshEntity(hole);
                Vfx.at(level, "antarchy/queen/maw_snap", at).tint(VIOLET, BLOOD2).send();
                level.playSound(null, at.x, at.y, at.z, SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 3F, 0.5F);
            }
        }, () -> {});
    }

    // ---------------------------------------------------------------------------------------------- Tidal Lock

    private void tidal() {
        b.stoop(L + 21);
        b.aim("tidal_lock", TAIL, 0.6, 1.05);
        held.clear();
        holdBroken = 0;
        b.begin("tidal_lock", L + 38, "tidal_lock", e -> {
            if (!(queen.level() instanceof ServerLevel level)) return;
            int c = e - L;
            Vec3[] tail = b.reach.now("tidal_lock", TAIL, e, Map.of());
            Vec3 tip = tail[tail.length - 1];
            if (c == 12) {
                b.reach.reset();
                level.playSound(null, tip.x, tip.y, tip.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3F, 0.4F);
            }
            if (c >= 12 && c <= 21) {
                for (LivingEntity v : b.reach.sweep("tidal_lock", TAIL, e, 4.0, b::foe)) {
                    hit(v, 1.1F, "tidal_lock");
                    held.add(v.getId());
                }
                if (c % 3 == 0) Vfx.at(level, "antarchy/queen/tail_drag", KingBrain.ground(level, tip)).dir(tip.subtract(tipWas)).tint(VIOLET, SAND2).send();
                for (int id : held)          // carried round with the tail
                    if (level.getEntity(id) instanceof LivingEntity v && v.isAlive()) {
                        Vec3 pull = tip.add(0, -1, 0).subtract(v.position()).scale(0.5);
                        if (pull.lengthSqr() > 2.25) pull = pull.normalize().scale(1.5);
                        v.setDeltaMovement(pull);
                        v.resetFallDistance();
                        v.hurtMarked = true;
                    }
            }
            if (c == 22) {                   // flung out on the far side
                Vec3 out = tip.subtract(tipWas).multiply(1, 0, 1);
                out = out.lengthSqr() < 1e-4 ? fwd().scale(-1) : out.normalize();
                for (int id : held)
                    if (level.getEntity(id) instanceof LivingEntity v && v.isAlive()) {
                        v.setDeltaMovement(out.scale(1.9).add(0, 0.6, 0));
                        v.hurtMarked = true;
                    }
                held.clear();
            }
            tipWas = tip;
        }, held::clear);
    }

    // ---------------------------------------------------------------------------------------------- Twelve Hours

    private record Shard(AntarchyProp prop, Vec3 from, Vec3 dir, int fireAt, Set<Integer> hit) {}

    /** Twelve crystal shards on a clock face round the target; each fires across it as the hand (the order they fire in) passes. */
    private void hours() {
        LivingEntity t = b.read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        Vec3 centre = t.position();
        double a0 = Math.atan2(queen.getX() - centre.x, queen.getZ() - centre.z);       // the hand starts pointing at her
        List<Shard> shards = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            double a = a0 - i * Math.PI / 6;           // clockwise
            Vec3 at = centre.add(Math.sin(a) * 9, 1.3, Math.cos(a) * 9);
            Vec3 dir = centre.add(0, 1.3, 0).subtract(at).normalize();
            float yaw = (float) Math.toDegrees(Math.atan2(-dir.x, dir.z));
            AntarchyProp p = AntarchyProp.spawn(level, "queen_clock_shard", at, yaw, 0, 1.6F, 160, queen).play("form>~spin").fade(6);
            shards.add(new Shard(p, at, dir, 26 + i * 4, new HashSet<>()));
            Vfx.at(level, "antarchy/queen/shard_form", at).tint(BLOOD, BLOOD2).send();
        }
        queen.playRoyalSound(SoundEvents.BELL_RESONATE, 0.6F);
        b.begin("twelve_hours", 26 + 11 * 4 + 20, "twelve_hours_cast", e -> {
            for (Shard s : shards) {
                if (e < s.fireAt || !s.prop.isAlive()) continue;
                if (e == s.fireAt) level.playSound(null, s.from.x, s.from.y, s.from.z, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 3F, 0.6F);
                double run = 1.3 * (e - s.fireAt);
                Vec3 at = s.from.add(s.dir.scale(run));
                s.prop.setPos(at.x, at.y, at.z);
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(1.4), b::foe))
                    if (s.hit.add(v.getId())) {
                        hit(v, 0.8F, "twelve_hours");
                        v.setDeltaMovement(s.dir.scale(0.8).add(0, 0.3, 0));
                        v.hurtMarked = true;
                        Vfx.at(level, "antarchy/queen/shard_hit", at).tint(BLOOD, BLOOD2).send();
                    }
                if (run > 19) s.prop.discard();
            }
        }, () -> {
            shards.forEach(s -> s.prop.discard());
            b.mind.recover(20);          // wings frozen a moment: the opening
            b.expose(40);
        });
    }

    // ---------------------------------------------------------------------------------------------- Wing Shear

    private void shear() {
        b.stoop(L + 14);
        b.aim("wing_shear", L_WING, 0.4, 0.7);
        queen.playRoyalSound(AntarchySoundEvents.QUEEN_FLY_LOOP.get(), 1.2F);
        b.begin("wing_shear", L + 26, "wing_shear", e -> {
            if (!(queen.level() instanceof ServerLevel level)) return;
            int c = e - L;
            if (c < 16) {                    // the pass: she carries on through
                Vec3 v = queen.getDeltaMovement();
                Vec3 f = fwd().scale(0.6);
                queen.setDeltaMovement(f.x, v.y, f.z);
            }
            if (c == 8) b.reach.reset();
            if (c >= 8 && c <= 14)
                for (LivingEntity v : b.reach.sweep("wing_shear", L_WING, e, 3.0, b::foe)) {
                    hit(v, 1.1F, "wing_shear");
                    v.setDeltaMovement(away(v, 1.3).add(0, 0.45, 0));
                    v.hurtMarked = true;
                }
            if (c == 10) {
                Vec3[] w = b.reach.now("wing_shear", L_WING, e, Map.of());
                Vfx.at(level, "antarchy/queen/shear_cut", KingBrain.ground(level, w[w.length - 1])).dir(fwd()).tint(VIOLET, BLOOD).send();
                level.playSound(null, w[3].x, w[3].y, w[3].z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 3F, 0.5F);
            }
        }, () -> {});
    }

    // ---------------------------------------------------------------------------------------------- Rewind

    /** An hourglass over the target's head; when it runs out the target is pulled back in time to where it stood, into her fire. */
    private void rewind() {
        LivingEntity t = b.read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        mark = t.position();
        rewindId = t.getId();
        rewindHits = 0;
        rewindAt = queen.tickCount + 60;
        hourglass = AntarchyProp.spawn(level, "queen_hourglass", t.position().add(0, t.getBbHeight() + 0.8, 0), 0, 0, 0.7F, 70, queen).play("appear>run").fade(6);
        hourglass.tick(p -> {
            if (level.getEntity(rewindId) instanceof LivingEntity v) p.setPos(v.getX(), v.getY() + v.getBbHeight() + 0.8, v.getZ());
        });
        AntarchyProp.spawn(level, "queen_ring_light", mark.add(0, 0.05, 0), 0, 0, 0.5F, 64, queen).play("rise>~turn").fade(8);
        queen.playRoyalSound(SoundEvents.BELL_BLOCK, 0.5F);
        b.begin("rewind", L + 30, "rewind_mark", e -> {}, () -> {});
    }

    private void tickRewind(ServerLevel level) {
        if (rewindAt <= 0 || queen.tickCount < rewindAt) return;
        rewindAt = 0;
        if (!(level.getEntity(rewindId) instanceof LivingEntity v) || !v.isAlive()) return;
        Vfx.at(level, "antarchy/queen/rewind_snap", v.position()).tint(VIOLET, SAND2).send();
        v.teleportTo(mark.x, mark.y, mark.z);
        v.setDeltaMovement(Vec3.ZERO);
        v.hurtMarked = true;
        Vfx.at(level, "antarchy/queen/rewind_snap", mark).tint(VIOLET, SAND2).send();
        level.playSound(null, mark.x, mark.y, mark.z, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 3F, 1.4F);
        if (hourglass != null) hourglass.play("break");
        hourglass = null;
        // the Echo's aim: three dream fireballs from her crown head onto the mark
        Vec3 head = queen.beamAnchor(queen.royalHead(RoyalHead.Slot.CENTER));
        for (int i = 0; i < 3; i++) {
            int k = i;
            later(4 + 3 * i, () -> {
                Vec3 to = mark.add((k - 1) * 1.2, 0.6, 0);
                Vec3 dir = to.subtract(head).normalize();
                level.addFreshEntity(RoyalElementalProjectileEntity.create(level, queen, RoyalBeamElement.DREAM_FIRE, head.add(dir.scale(2)), dir));
            });
        }
    }

    private void breakHourglass() {
        rewindAt = 0;
        if (hourglass != null) hourglass.play("break");
        hourglass = null;
        if (queen.level() instanceof ServerLevel level)
            level.playSound(null, mark.x, mark.y, mark.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 2F, 1.2F);
    }

    // ---------------------------------------------------------------------------------------------- Blink Strike

    /** REACT (from QueenBrain): closed on or pressed, she skips through time to the target's back and bites on arrival. */
    boolean blinkStrike() {
        LivingEntity t = b.read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return false;
        Vec3 look = t.getLookAngle().multiply(1, 0, 1);
        look = look.lengthSqr() < 1e-4 ? fwd() : look.normalize();
        Vec3 dest = null;
        for (int i = 0; i < 5 && dest == null; i++) {
            Vec3 d = KingBrain.rot(look.scale(-1), (i % 2 == 0 ? 1 : -1) * 25 * ((i + 1) / 2));
            Vec3 p = t.position().add(d.scale(17)).add(0, 0.5, 0);     // her centre 17 off and at its height: her heads (18 ahead) land on it
            if (level.noCollision(queen, queen.getBoundingBox().move(p.subtract(queen.position())))) dest = p;
        }
        if (dest == null) return false;
        final Vec3 to = dest;
        bodyHeld = true;
        queen.triggerAnim("brain_action", "blink_out");
        Vec3 from = queen.position();
        b.echo();
        Vfx.at(level, "antarchy/queen/blink_burst", from).tint(VIOLET, BLOOD2).send();
        AntarchyProp.spawn(level, "queen_hourglass_shards", from.add(0, 8, 0), queen.getRandom().nextFloat() * 360, 0, 2.2F, 20, queen).play("shatter");
        level.playSound(null, from.x, from.y, from.z, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 4F, 0.5F);
        return b.begin("blink_strike", 7 + L + 24, null, e -> {
            if (e == 7) {
                queen.teleportTo(to.x, to.y, to.z);
                Vec3 d = t.position().subtract(to);
                float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
                queen.setYRot(yaw);
                queen.yBodyRot = yaw;
                queen.yHeadRot = yaw;
                queen.triggerAnim("brain_action", "blink_strike");
                level.playSound(null, to.x, to.y, to.z, SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 4F, 0.5F);
                bodyHeld = false;
                b.reach.reset();
                b.aim("blink_strike", R_HEAD, 0.2, 0.4);         // the frost-side head strikes 9 off her line: turn it onto the target
            }
            if (e == 7 + L + 5) b.aim("blink_strike", C_HEAD, 0.4, 0.6);
            int c = e - 7 - L;
            if (c == 8) b.reach.reset();
            if (c >= 4 && c <= 8) bite(e - 7, R_HEAD, 1.0F, "blink_strike");
            if (c >= 8 && c <= 12) bite(e - 7, C_HEAD, 1.2F, "blink_strike");
        }, () -> bodyHeld = false);
    }

    private void bite(int e, List<Reach.Pt> head, float k, String clip) {
        for (LivingEntity v : b.reach.sweep(clip, head, e, 2.6, b::foe)) {
            hit(v, k, "blink_strike");
            v.setDeltaMovement(away(v, 0.8).add(0, 0.3, 0));
            v.hurtMarked = true;
            if (queen.level() instanceof ServerLevel level) Vfx.at(level, "antarchy/queen/maw_snap", v.position().add(0, v.getBbHeight() / 2, 0)).tint(VIOLET, BLOOD2).send();
        }
    }

    // ---------------------------------------------------------------------------------------------- the downbeat

    private void downbeat() {
        queen.playRoyalSound(AntarchySoundEvents.QUEEN_FLY_LOOP.get(), 0.6F);
        b.begin("gravity_downbeat", L + 28, "gravity_downbeat", e -> {
            if (!(queen.level() instanceof ServerLevel level)) return;
            int c = e - L;
            if (c == 10) b.reach.reset();
            if (c < 10 || c > 15) return;
            Set<LivingEntity> struck = new HashSet<>(b.reach.sweep("gravity_downbeat", L_WING, e, 3.0, b::foe));
            struck.addAll(b.reach.sweep("gravity_downbeat", R_WING, e, 3.0, b::foe));
            if (c == 11) {
                AABB under = queen.getBoundingBox().inflate(2, 0, 2).expandTowards(0, -14, 0);
                struck.addAll(level.getEntitiesOfClass(LivingEntity.class, under, b::foe));
                Vfx.at(level, "antarchy/queen/downbeat", KingBrain.ground(level, queen.position())).tint(VIOLET, SAND2).send();
                level.playSound(null, queen.getX(), queen.getY(), queen.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
            }
            for (LivingEntity v : struck) {
                if (!held.add(-v.getId() - 1)) continue;          // once each (negative ids: not the tail's)
                hit(v, 1.0F, "gravity_downbeat");
                v.setDeltaMovement(away(v, 1.2).add(0, -1.0, 0));
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2));
                v.hurtMarked = true;
            }
        }, () -> held.removeIf(id -> id < 0));
    }

    // ---------------------------------------------------------------------------------------------- The Hour Falls

    /** Her signature: she climbs, an hourglass forms over the field and its sand falls in a spiral that closes on the target; Event Horizon ends it. */
    private void hourFalls() {
        LivingEntity t = b.read.target();
        if (t == null || !(queen.level() instanceof ServerLevel level)) return;
        bodyHeld = true;
        Vec3 start = queen.position();
        Vec3 apex = start.add(0, 14, 0);
        Vec3[] centre = {KingBrain.ground(level, t.position())};
        double a0 = queen.getRandom().nextDouble() * Math.PI * 2;
        AntarchyProp glass = AntarchyProp.spawn(level, "queen_hourglass", centre[0].add(0, 22, 0), 0, 0, 5.0F, 120, queen).play("appear>run").fade(12);
        queen.playRoyalSound(AntarchySoundEvents.QUEEN_ROAR.get(), 0.6F);
        b.begin("hour_falls", 112, "hour_falls_cast", e -> {
            if (e < 30) {
                double u = (double) e / 30;
                Vec3 p = start.lerp(apex, u * u * (3 - 2 * u));
                queen.setPos(p.x, p.y, p.z);
                queen.setDeltaMovement(Vec3.ZERO);
            }
            LivingEntity tt = b.read.target();
            if (tt != null) {
                centre[0] = centre[0].lerp(KingBrain.ground(level, tt.position()), 0.03);
                glass.setPos(centre[0].x, centre[0].y + 22, centre[0].z);
            }
            if (e >= 30 && e < 110 && e % 3 == 0) {
                double u = (e - 30) / 80.0;
                double r = 20 * (1 - u) + 1.5, a = a0 + u * 4 * Math.PI;
                Vec3 p = KingBrain.ground(level, centre[0].add(Math.sin(a) * r, 0, Math.cos(a) * r));
                Vfx.at(level, "antarchy/queen/sand_mark", p).tint(VIOLET, SAND2).send();
                later(10, () -> {
                    Vfx.at(level, "antarchy/queen/sand_fall", p).tint(VIOLET, SAND).send();
                    for (LivingEntity v : foes(level, p, 2.4)) {
                        hit(v, 0.7F, "hour_falls");
                        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1));
                        v.setDeltaMovement(v.getDeltaMovement().add(0, 0.3, 0));
                        v.hurtMarked = true;
                    }
                    level.playSound(null, p.x, p.y, p.z, SoundEvents.SAND_FALL, SoundSource.HOSTILE, 2F, 0.6F);
                });
            }
        }, () -> {
            bodyHeld = false;
            glass.play("break");
            later(2, () -> {
                if (!queen.attackScheduler.laneBusy(RoyalAttackLane.BODY)) horizon();       // the last beat: she falls on what is left
            });
        });
    }

    // ---------------------------------------------------------------------------------------------- helpers

    private void hit(LivingEntity v, float k, String move) {
        v.hurt(b.src(), b.dmg(k));
        if (com.groid.cinematics.added.antarchy.brain.Mind.devRig)
            org.slf4j.LoggerFactory.getLogger("antarchy-brain").info("[antbrain] queen {} hits {} for {}", move, v.getName().getString(), b.dmg(k));
    }

    private Vec3 fwd() {
        float yaw = queen.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    private Vec3 right() {
        float yaw = queen.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
    }

    private List<LivingEntity> foes(ServerLevel level, Vec3 at, double r) {
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, 4, r),
                v -> b.foe(v) && v.distanceToSqr(at.x, v.getY(), at.z) <= r * r);
    }

    private Vec3 away(LivingEntity v, double k) {
        return away(v, queen.position(), k);
    }

    private static Vec3 away(LivingEntity v, Vec3 from, double k) {
        Vec3 d = v.position().subtract(from).multiply(1, 0, 1);
        return (d.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : d.normalize()).scale(k);
    }
}
