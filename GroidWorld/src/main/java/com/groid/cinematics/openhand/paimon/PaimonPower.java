package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonFxS2C;
import com.groid.cinematics.openhand.paimon.wop.network.PaimonNetwork;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>Paimon's armor</b>, in his two shapes (its look picks the moves: {@code paimon}, his own; {@code paimon_gem}, the gem dust incarnate's). Every
 * move is one of his own workings, drawn with his own effects (his {@code PaimonFxS2C} casts, sent under the wearer's name: they need no Paimon
 * to draw them) and his own sounds; the blows are the wearer's.
 * <p>His shape:
 * <ul>
 * <li><b>Royal Cleave</b>: the blade drawn, a blink to the aimed foe's side, and the great cleave swept round through everything ahead.</li>
 * <li><b>Crimson Cross</b>: his crimson beam out of the hand for three seconds where the wearer looks, its foot scoring a trail across the
 * ground that erupts when the beam ends.</li>
 * <li><b>Black Star Cascade</b> (third key): black stars called down, one on each foe near every quarter second, bursting where they land.</li>
 * <li><b>Storm of the Throne</b> (fourth key): his halo over the wearer and five of his spears in it, loosed one by one, each hunting a foe.</li>
 * </ul>
 * The gem dust's:
 * <ul>
 * <li><b>Thousand-Facet Cut</b>: three steps, three cleaves, each throwing a line of crimson that erupts along the ground.</li>
 * <li><b>Shardfall</b>: his halo raised, and shards of gem dust fall on every foe near, one after another, where each is going.</li>
 * <li><b>Starfall Chain</b> (third key): a chain of falling stars down the line of sight, each bursting in turn.</li>
 * <li><b>Apotheosis Nova</b> (fourth key): a sun of gem dust grows over the wearer, rings of it rolling out, and bursts on everything near.</li>
 * </ul>
 */
public final class PaimonPower extends ArmorPower {
    private static int serial;

    @Override
    public boolean has(int slot) {
        return slot >= Powers.PRIMARY && slot <= Powers.FOURTH;
    }

    @Override
    public int cooldown(int slot) {
        return switch (slot) {
            case Powers.PRIMARY -> 140;
            case Powers.ULTIMATE -> 420;
            case Powers.THIRD -> 320;
            default -> 600;
        };
    }

    /** Whether the wearer wears the gem dust shape. */
    private static boolean gem(ServerPlayer p) {
        return Powers.look(p).equals("paimon_gem");
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (gem(p)) return switch (slot) {
            case Powers.PRIMARY -> facet(level, p);
            case Powers.ULTIMATE -> shardfall(level, p);
            case Powers.THIRD -> starfall(level, p);
            default -> nova(level, p);
        };
        return switch (slot) {
            case Powers.PRIMARY -> cleave(level, p);
            case Powers.ULTIMATE -> cross(level, p, u);
            case Powers.THIRD -> cascade(level, p);
            default -> storm(level, p);
        };
    }

    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        Long end = u.get("crossEnd");
        if (end != null) crossTick(p.serverLevel(), p, u, end);
    }

    // ------------------------------------------------------------------ his effects, sent under the wearer's name

    /** One of his casts (its look {@code look}, its cue) from {@code from} to {@code to}, for {@code ticks}; the id it can be moved or ended by. */
    private static int fx(ServerPlayer p, MoveId look, int cue, Vec3 from, Vec3 to, float radius, int ticks, int seed) {
        int id = ++serial;
        send(p, new PaimonFxS2C(p.level().dimension().location(), p.getId(), p.getUUID(), id, 0, look.ordinal(), cue, from, to, radius, 0, ticks, seed));
        return id;
    }

    /** A cast that moves (a beam's foot, a spear in flight): where it is now, {@code age} ticks into it. */
    private static void move(ServerPlayer p, int id, MoveId look, int cue, Vec3 from, Vec3 to, float radius, int age, int ticks, int seed) {
        send(p, new PaimonFxS2C(p.level().dimension().location(), p.getId(), p.getUUID(), id, 0, look.ordinal(), cue, from, to, radius,
                Mth.clamp(age, 0, ticks), ticks, seed));
    }

    private static void end(ServerPlayer p, int id, MoveId look) {
        send(p, new PaimonFxS2C(p.level().dimension().location(), p.getId(), p.getUUID(), id, 1, look.ordinal(), 0, p.position(), p.position(), 0, 0, 1, 0));
    }

    private static void send(ServerPlayer p, Object packet) {
        PaimonNetwork.tracking(p, packet);
        PaimonNetwork.send(p, packet);
    }

    private static Vec3 face(ServerPlayer p) {
        return Vec3.directionFromRotation(0, p.getYRot());
    }

    /** The foes near, nearest first (the aimed one ahead of them all). */
    private static List<LivingEntity> near(ServerPlayer p, double r) {
        List<LivingEntity> foes = new ArrayList<>(Powers.foes(p, p.position(), r, r / 2));
        foes.sort(Comparator.comparingDouble(v -> v.distanceToSqr(p)));
        LivingEntity aimed = Powers.aimed(p, r * 1.5);
        if (aimed != null) {
            foes.remove(aimed);
            foes.add(0, aimed);
        }
        return foes;
    }

    /** Every foe within {@code r} of {@code at} struck once (into {@code hit}), pushed out from it. */
    private static void burst(ServerPlayer p, Vec3 at, double r, float dmg, Set<UUID> hit, double push, double lift) {
        for (LivingEntity v : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r, r, r), v -> Powers.isFoe(p, v)))
            if (v.getBoundingBox().getCenter().distanceTo(at) <= r + v.getBbWidth() / 2 && (hit == null || hit.add(v.getUUID())))
                Powers.hit(p, v, dmg, at, push, lift);
    }

    // ------------------------------------------------------------------ his shape

    /** Royal Cleave: the blade drawn (tick 0), a blink to the aimed foe's side (tick 8), the cleave at tick 12 (paimon_cleave). */
    private static boolean cleave(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paimon_cleave");
        WopAudio.play(p, "blade_draw", 0.8F, 0.95F, 2);
        fx(p, MoveId.ROYAL_CLEAVE_CHAIN, 0, p.position().add(0, 1.1, 0), p.position().add(face(p).scale(5.2)).add(0, 1.1, 0), 2.2F, 14, 70);
        LivingEntity aim = Powers.aimed(p, 14);
        Powers.at(p, 8, () -> {
            if (aim == null || !aim.isAlive() || aim.distanceTo(p) < 3) return;
            Vec3 from = aim.position().subtract(p.position()).multiply(1, 0, 1).normalize();
            Vec3 to = Powers.floor(level, aim.position().subtract(from.scale(2.6)));
            if (!level.noCollision(p, p.getBoundingBox().move(to.subtract(p.position())))) return;
            WopAudio.play(p, "teleport", 0.7F, 1.1F, 2);
            p.teleportTo(to.x, to.y, to.z);
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, aim.getEyePosition());
        });
        Powers.at(p, 12, () -> {
            Vec3 c = p.position(), f = face(p);
            WopAudio.play(p, "slash", 1.0F, 0.9F, 2);
            fx(p, MoveId.ROYAL_CLEAVE_CHAIN, 1, c.add(0, 1.16, 0), c.add(f.scale(6.8)).add(0, 1.16, 0), 6.8F, 15, 201);
            double cos = Math.cos(Math.toRadians(72));
            for (LivingEntity v : Powers.foes(p, c, 6.8, 3)) {
                Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                if (to.lengthSqr() > 0.8 && to.normalize().dot(f) < cos) continue;
                Powers.hit(p, v, 18F, c, 1.5, 0.5);
            }
            Powers.shake(level, c, 8, 0.3F, 8);
        });
        Powers.at(p, 14, () -> {
            Vec3 c = p.position(), f = face(p);
            fx(p, MoveId.ROYAL_CLEAVE_CHAIN, 2, c.add(f.scale(2.6)).add(0, 0.72, 0), c.add(f.scale(10.5)).add(0, 0.72, 0), 7.5F, 18, 301);
        });
        return true;
    }

    /** Crimson Cross: the beam charges in the hand (20 ticks), pours for 60, scoring the ground; the trail erupts when it ends. */
    private static final int CROSS_CHARGE = 20, CROSS_BEAM = 60;
    private static final double CROSS_REACH = 32;

    private static boolean cross(ServerLevel level, ServerPlayer p, Powers.Use u) {
        if (u.get("crossEnd") != null) return false;
        Powers.loop(p, "paimon_cross");
        WopAudio.play(p, "beam_charge", 0.9F, 1.0F, 2);
        long now = level.getGameTime();
        u.data.put("crossStart", now + CROSS_CHARGE);
        u.data.put("crossEnd", now + CROSS_CHARGE + CROSS_BEAM);
        u.data.put("crossTrail", new ArrayList<Vec3>());
        u.data.put("crossFx", fx(p, MoveId.CRIMSON_HORIZON, 4, muzzle(p), foot(level, p), 0.72F, CROSS_CHARGE + 4, 1700));
        return true;
    }

    private static Vec3 muzzle(ServerPlayer p) {
        Vec3 side = Vec3.directionFromRotation(0, p.getYRot() - 90).scale(0.35);
        return p.getEyePosition().add(p.getLookAngle().scale(0.9)).add(side).add(0, -0.35, 0);
    }

    private static Vec3 foot(ServerLevel level, ServerPlayer p) {
        Vec3 from = p.getEyePosition(), to = from.add(p.getLookAngle().scale(CROSS_REACH));
        HitResult hit = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return hit.getType() == HitResult.Type.MISS ? to : hit.getLocation();
    }

    @SuppressWarnings("unchecked")
    private static void crossTick(ServerLevel level, ServerPlayer p, Powers.Use u, long end) {
        long now = level.getGameTime(), start = u.get("crossStart");
        List<Vec3> trail = (List<Vec3>) u.data.get("crossTrail");
        Vec3 from = muzzle(p), foot = foot(level, p);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 2, false, false, false));
        if (now < start) return;
        if (now == start) {
            WopAudio.play(p, "beam", 1.0F, 1.0F, 2);
            u.data.put("crossFx", fx(p, MoveId.CRIMSON_HORIZON, 3, from, foot, 0.72F, CROSS_BEAM + 4, 1800));
        } else if ((now - start) % 2 == 0) move(p, u.get("crossFx"), MoveId.CRIMSON_HORIZON, 3, from, foot, 0.72F, (int) (now - start), CROSS_BEAM + 4, 1800);
        if ((now - start) % 3 == 0) {
            Vec3 ground = Powers.floor(level, foot);
            if (trail.isEmpty() || trail.get(trail.size() - 1).distanceTo(ground) > 0.9) {
                if (!trail.isEmpty() && trail.size() < 64)
                    fx(p, MoveId.CRIMSON_HORIZON, 1, trail.get(trail.size() - 1), ground, 3.2F, (int) (end - now) + 8, 2100 + trail.size());
                trail.add(ground);
            }
        }
        if ((now - start) % 6 == 0) {
            double len = foot.distanceTo(from);
            Vec3 dir = foot.subtract(from).normalize();
            for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, foot).inflate(1.2), v -> Powers.isFoe(p, v))) {
                Vec3 c = v.getBoundingBox().getCenter();
                double along = Mth.clamp(c.subtract(from).dot(dir), 0, len);
                if (c.distanceTo(from.add(dir.scale(along))) <= 0.9 + v.getBbWidth() / 2) Powers.hit(p, v, 3F, from, 0.1, 0.05);
            }
        }
        if (now < end && p.isAlive()) return;
        // the trail erupts, segment by segment from where it began
        u.data.remove("crossEnd");
        Powers.stopLoop(p);
        end(p, u.get("crossFx"), MoveId.CRIMSON_HORIZON);
        Set<UUID> hit = new HashSet<>();
        for (int i = 1; i < trail.size(); i++) {
            Vec3 a = trail.get(i - 1), b = trail.get(i);
            int k = i;
            Powers.at(p, 4 + i / 2, () -> {
                fx(p, MoveId.CRIMSON_HORIZON, 2, a, b, 2.4F, 30, 3000 + k);
                if (k % 3 == 1) WopAudio.at(p, "impact", b, 0.8F, 0.9F, 1);
                burst(p, b, 2.2, 12F, hit, 0.4, 0.7);
            });
        }
    }

    /** Black Star Cascade: a black star on each foe near (up to four) every fifth tick from tick 10 to 50; each lands 30 ticks after it is called. */
    private static boolean cascade(ServerLevel level, ServerPlayer p) {
        if (near(p, 20).isEmpty()) return false;
        Powers.anim(p, "paimon_call");
        WopAudio.play(p, "comet", 0.9F, 1.0F, 2);
        fx(p, MoveId.SERAPHIC_COMET, 4, p.position().add(0, 1.1, 0), p.position().add(0, 8.4, 0), 2.1F, 24, 1000);
        int[] serialN = {0};
        for (int t = 10; t <= 50; t += 5) {
            Powers.at(p, t, () -> {
                List<LivingEntity> foes = near(p, 20);
                Set<UUID> wave = new HashSet<>();   // the stars of one wave strike a foe once, however close together they fall
                for (int i = 0; i < Math.min(4, foes.size()); i++) {
                    LivingEntity v = foes.get(i);
                    Vec3 target = Powers.floor(level, v.position().add(v.getDeltaMovement().multiply(10, 0, 10)));
                    Vec3 spawn = p.position().add((level.random.nextDouble() - 0.5) * 6, 8.8, (level.random.nextDouble() - 0.5) * 6);
                    int n = ++serialN[0];
                    fx(p, MoveId.SERAPHIC_COMET, 1, spawn, target.add(0, 0.12, 0), 0.92F, 34, 2000 + n);
                    Powers.at(p, 30, () -> {
                        burst(p, target.add(0, 0.58, 0), 1.85, 4F, wave, 0.3, 0.5);
                        fx(p, MoveId.SERAPHIC_COMET, 2, target.add(0, 0.08, 0), target.add(0, 4.4, 0), 1.85F, 18, 6000 + n);
                        WopAudio.at(p, "impact", target, 0.7F, 1.0F, 1);
                    });
                }
            });
        }
        return true;
    }

    /** Storm of the Throne: his halo and five spears behind the wearer, loosed at ticks 22, 36, 50, 64 and 78, each hunting a foe for up to 54 ticks. */
    private static final int SPEARS = 5, FIRST = 22, GAP = 14, FLIGHT = 54;

    private static boolean storm(ServerLevel level, ServerPlayer p) {
        if (near(p, 28).isEmpty()) return false;
        Powers.anim(p, "paimon_storm");
        WopAudio.play(p, "halo", 0.9F, 1.0F, 2);
        int life = FIRST + GAP * (SPEARS - 1) + 6;
        int halo = fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 4, formation(p, 0), formation(p, 0).add(face(p)), 4.2F, life, 860);
        int[] spears = new int[SPEARS];
        boolean[] loosed = new boolean[SPEARS];
        for (int i = 0; i < SPEARS; i++) spears[i] = fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 3, spearBase(p, i), spearBase(p, i).add(0, 2.6, 0), 1.0F, life + FLIGHT, 900 + i);
        // the spears ride the halo over the wearer until each is loosed
        for (int t = 1; t < life; t++) {
            int tt = t;
            Powers.at(p, t, () -> {
                if (tt % 2 == 0) move(p, halo, MoveId.IMPERIAL_HALO_BARRAGE, 4, formation(p, 0), formation(p, 0).add(face(p)), 4.2F, tt, life, 860);
                for (int i = 0; i < SPEARS; i++)
                    if (!loosed[i] && tt % 2 == 0) move(p, spears[i], MoveId.IMPERIAL_HALO_BARRAGE, 3, spearBase(p, i), spearBase(p, i).add(0, 2.6, 0), 1.0F, tt, life + FLIGHT, 900 + i);
            });
        }
        for (int i = 0; i < SPEARS; i++) {
            int k = i;
            Powers.at(p, FIRST + i * GAP, () -> {
                loosed[k] = true;
                List<LivingEntity> foes = near(p, 28);
                if (foes.isEmpty()) {
                    end(p, spears[k], MoveId.IMPERIAL_HALO_BARRAGE);
                    return;
                }
                LivingEntity mark = foes.get(k % foes.size());
                WopAudio.play(p, "spear", 0.8F, 1.0F + k * 0.05F, 1);
                Vec3[] at = {spearBase(p, k).add(0, 1.3, 0)};
                Vec3[] vel = {mark.getBoundingBox().getCenter().subtract(at[0]).normalize().scale(0.9)};
                boolean[] done = {false};
                fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 1, at[0], at[0].add(vel[0].scale(2)), 1.35F, 8, 950 + k);
                for (int t = 1; t <= FLIGHT; t++) {
                    int tt = t;
                    Powers.at(p, t, () -> {
                        if (done[0]) return;
                        if (mark.isAlive()) {
                            Vec3 want = mark.getBoundingBox().getCenter().subtract(at[0]).normalize();
                            double turn = tt < 22 ? 0.35 : 0.12;
                            vel[0] = vel[0].normalize().lerp(want, turn).normalize().scale(Math.min(1.7, 0.9 + tt * 0.04));
                        }
                        at[0] = at[0].add(vel[0]);
                        Vec3 tip = at[0].add(vel[0].normalize().scale(2.6));
                        move(p, spears[k], MoveId.IMPERIAL_HALO_BARRAGE, 3, at[0], tip, 1.0F, tt, FLIGHT, 900 + k);
                        LivingEntity hit = null;
                        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(at[0], tip).inflate(0.6), v -> Powers.isFoe(p, v))) {
                            hit = v;
                            break;
                        }
                        boolean wall = !level.getBlockState(net.minecraft.core.BlockPos.containing(tip)).getCollisionShape(level, net.minecraft.core.BlockPos.containing(tip)).isEmpty();
                        if (hit == null && !wall && tt < FLIGHT) return;
                        done[0] = true;
                        end(p, spears[k], MoveId.IMPERIAL_HALO_BARRAGE);
                        fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 2, tip, tip.add(vel[0]), 2.2F, 11, 980 + k);
                        WopAudio.at(p, "impact", tip, 0.8F, 1.0F, 1);
                        burst(p, tip, 1.4, 13F, null, 0.6, 0.3);
                    });
                }
            });
        }
        return true;
    }

    /** Where the halo hangs: over and behind the wearer. */
    private static Vec3 formation(ServerPlayer p, int i) {
        return p.position().add(0, 3.0, 0).subtract(face(p).scale(1.2));
    }

    private static final double[] SIDE = {-2.4, -1.2, 0.0, 1.2, 2.4}, UP = {0.0, 0.6, 0.9, 0.6, 0.0};

    /** Spear {@code i}'s foot in the halo's fan. */
    private static Vec3 spearBase(ServerPlayer p, int i) {
        Vec3 side = Vec3.directionFromRotation(0, p.getYRot() + 90);
        return formation(p, i).add(side.scale(SIDE[i])).add(0, UP[i] - 0.8, 0);
    }

    // ------------------------------------------------------------------ the gem dust's

    /** Thousand-Facet Cut: three steps and cleaves (ticks 8, 16, 24 of paimon_facet), each throwing a crimson line that erupts six ticks on. */
    private static boolean facet(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paimon_facet");
        WopAudio.play(p, "blade_draw", 0.8F, 1.15F, 2);
        for (int k = 0; k < 3; k++) {
            int step = k;
            Powers.at(p, 8 * (k + 1) - 3, () -> {
                Vec3 f = face(p);
                p.setDeltaMovement(f.x * 0.6, 0.02, f.z * 0.6);
                p.hurtMarked = true;
            });
            Powers.at(p, 8 * (k + 1), () -> {
                Vec3 c = p.position(), f = face(p);
                WopAudio.play(p, "slash", 0.9F, 1.1F + step * 0.08F, 1);
                fx(p, MoveId.ROYAL_CLEAVE_CHAIN, 1, c.add(0, 1.16, 0), c.add(f.scale(5.5)).add(0, 1.16, 0), 5.5F, 14, 80 + step);
                double cos = Math.cos(Math.toRadians(70));
                for (LivingEntity v : Powers.foes(p, c, 5.5, 3)) {
                    Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                    if (to.lengthSqr() > 0.8 && to.normalize().dot(f) < cos) continue;
                    Powers.hit(p, v, 4F, c, 0.6, 0.25);
                }
                Vec3 a = Powers.floor(level, c.add(f.scale(1.5))), b = Powers.floor(level, c.add(f.scale(11)));
                fx(p, MoveId.CRIMSON_HORIZON, 1, a.add(0, 0.6, 0), b.add(0, 0.6, 0), 1.1F, 8, 90 + step);
                Set<UUID> hit = new HashSet<>();
                Powers.at(p, 6, () -> {
                    fx(p, MoveId.CRIMSON_HORIZON, 3, a.add(0, 0.6, 0), b.add(0, 0.6, 0), 0.45F, 10, 95 + step);
                    fx(p, MoveId.CRIMSON_HORIZON, 2, b, b, 2.6F, 12, 99 + step);
                    for (double d = 0; d <= 1.0; d += 0.125) burst(p, a.lerp(b, d).add(0, 0.6, 0), 1.2, 2F, hit, 0.2, 0.6);
                });
            });
        }
        return true;
    }

    /** Shardfall: his halo raised (cue 4 over the wearer), a shard of gem dust on each foe near (up to four) every fifth tick, eight times; each falls
     * fourteen ticks after its mark shows, where the foe was going. */
    private static boolean shardfall(ServerLevel level, ServerPlayer p) {
        if (near(p, 24).isEmpty()) return false;
        Powers.anim(p, "paimon_call");
        Vec3 halo = p.position().add(0, 4.2, 0);
        fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 4, halo, halo.add(face(p)), 3.2F, 8 * 5 + 14, 1);
        WopAudio.play(p, "halo", 0.8F, 1.15F, 2);
        for (int n = 0; n < 8; n++) {
            int k = n;
            Powers.at(p, n * 5, () -> {
                List<LivingEntity> foes = near(p, 24);
                Set<UUID> wave = new HashSet<>();
                WopAudio.play(p, "spear", 0.6F, 1.1F + k * 0.04F, 1);
                for (int i = 0; i < Math.min(4, foes.size()); i++) {
                    LivingEntity v = foes.get(i);
                    Vec3 at = Powers.floor(level, v.position().add(v.getDeltaMovement().multiply(9, 0, 9)));
                    fx(p, MoveId.HEAVENBREAKER_RUSH, 3, at.add(0, 16, 0), at.add(0, 0.1, 0), 2.6F, 18, 100 + k * 8 + i);
                    boolean last = k == 7;
                    int seed = 300 + k * 8 + i;
                    Powers.at(p, 14, () -> {
                        burst(p, at.add(0, 0.6, 0), 2.6, last ? 8F : 5F, wave, 0.4, 0.5);
                        fx(p, MoveId.IMPERIAL_HALO_BARRAGE, 2, at, at.add(0, 1, 0), 3.2F, 14, seed);
                        WopAudio.at(p, "impact", at, 0.7F, 1.1F, 1);
                    });
                }
            });
        }
        return true;
    }

    /** Starfall Chain: a comet called up (cue 4), then seven stars fall down the line of sight, one every five ticks, each bursting where it lands. */
    private static boolean starfall(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paimon_call");
        WopAudio.play(p, "comet", 0.9F, 1.15F, 2);
        fx(p, MoveId.SERAPHIC_COMET, 4, p.position().add(0, 1.1, 0), p.position().add(0, 9, 0), 2.0F, 20, 10);
        Vec3 c = p.position(), f = face(p);
        for (int n = 0; n < 7; n++) {
            int k = n;
            Vec3 mark = Powers.floor(level, c.add(f.scale(3 + n * 2.6)));
            Powers.at(p, 10 + n * 5, () -> {
                fx(p, MoveId.HEAVENBREAKER_RUSH, 3, mark.add(0, 14, 0), mark.add(0, 0.1, 0), 2.8F, 16, 20 + k);
                Powers.at(p, 12, () -> {
                    burst(p, mark.add(0, 0.6, 0), 2.8, 12F, null, 0.5, 0.6);
                    fx(p, MoveId.SERAPHIC_COMET, 2, mark.add(0, 0.08, 0), mark.add(0, 4.4, 0), 2.8F, 18, 40 + k);
                    WopAudio.at(p, "impact", mark, 0.8F, 1.0F + k * 0.04F, 1);
                    Powers.shake(level, mark, 6, 0.25F, 6);
                });
            });
        }
        return true;
    }

    /** Apotheosis Nova: a sun of gem dust grows over the wearer (to tick 40 of paimon_nova), its rings rolling out; then it bursts on all within 12. */
    private static final int NOVA = 40;
    private static final double NOVA_REACH = 12;

    private static boolean nova(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paimon_nova");
        WopAudio.play(p, "verdict", 1.0F, 1.0F, 2);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, NOVA + 6, 3, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, NOVA + 6, 2, false, false));
        Vec3 floor = Powers.floor(level, p.position());
        fx(p, MoveId.BLACK_SUN_COLLAPSE, 4, floor.add(0, 5, 0), floor, 5.5F, NOVA + 4, 9100);
        for (int i = 0; i < NOVA / 8; i++) {
            int k = i;
            Powers.at(p, 4 + i * 8, () -> fx(p, MoveId.PHANTOM_PROCESSION, 5, floor.add(0, 0.05, 0), floor.add(0, 0.05, 1),
                    (float) (NOVA_REACH * (0.3 + 0.15 * k)), 8, 4100 + k));
        }
        Powers.at(p, NOVA - 10, () -> WopAudio.play(p, "edict", 1.0F, 1.0F, 2));
        Powers.at(p, NOVA, () -> {
            fx(p, MoveId.BLACK_SUN_COLLAPSE, 2, floor, floor, 6.0F, 50, 9300);
            WopAudio.at(p, "impact", floor, 1.2F, 0.7F, 1);
            Powers.shake(level, floor, 24, 1.0F, 20);
            for (LivingEntity v : Powers.foes(p, floor, NOVA_REACH, 6)) {
                double d = v.position().distanceTo(floor);
                Powers.hit(p, v, (float) (48F * (1 - 0.4 * d / NOVA_REACH)), floor, 2.2, 0.8);
            }
        });
        return true;
    }
}
