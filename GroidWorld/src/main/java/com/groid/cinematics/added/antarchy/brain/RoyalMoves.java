package com.groid.cinematics.added.antarchy.brain;

import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.brain.AntBrain.Attack;
import com.groid.cinematics.added.antarchy.entity.royal.QueenEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalElementalProjectileEntity;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalIceSpikeEntity;
import com.groid.cinematics.added.antarchy.entity.royal.beam.RoyalBeamElement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the King's and the Queen's brain moves (docs/ANTARCHY_BEASTS.md), each built from Antarchy's own models. The King: his crown, the Royal
 * Guardian Sword, the battle axe, his ice spikes and fireballs. The Queen: the temporal bubble, her dimensional tears and lucid bolts, her black
 * hole, the ground itself, the Royal Assailant's staff. They run while the heads go on biting and firing.
 */
public final class RoyalMoves {
    private RoyalMoves() {}

    public static AntBrain brain(RoyalBossEntity r) {
        return r instanceof QueenEntity ? queen(r) : king(r);
    }

    // ===================================================== the King =====================================================

    private static AntBrain king(RoyalBossEntity k) {
        AntBrain b = new AntBrain(k, k).gap(18);
        b.add(Attack.ranged("crown_throw", 6, 70, 5, 150, 40, t -> {
            crown(b, k, t, 1);
            if (b.enraged()) b.after(12, () -> crown(b, k, t, -1));
        }));
        b.add(Attack.ranged("guardians_verdict", 0, 90, 5, 190, 50, t -> verdict(b, k, t)));
        b.add(Attack.melee("headsman", 30, 6, 170, 70, t -> headsman(b, k, t)));
        b.add(Attack.ranged("glacier_pen", 0, 80, 4, 220, 50, t -> glacier(b, k, t)));
        b.add(Attack.ranged("three_thrones", 0, 60, 4, 300, 90, t -> thrones(b, k, t)).rage());
        return b;
    }

    /** He throws his crown: a spinning blade that curves out through you and comes back to him. */
    private static void crown(AntBrain b, RoyalBossEntity k, LivingEntity t, int way) {
        b.play("shoot", 30);
        b.sound(AntarchySoundEvents.KING_DECREE_CAST.get(), 5F, 1.2F);
        Vec3 start = k.brainHead(1), aim = t.position().add(0, 1.0, 0);
        Vec3 out = aim.subtract(start), flat = new Vec3(out.x, 0, out.z).normalize(), side = new Vec3(-flat.z, 0, flat.x).scale(way * 9);
        int flight = 46;
        Map<Integer, Integer> struck = new HashMap<>();
        AntPropEntity crown = b.prop("crown", start, 7F, flight + 2).spin(42F * way).glowing();
        crown.tick(e -> {
            double s = e.age() / (double) flight, reach = Math.sin(Math.PI * s) * 1.3;     // out past you and home again
            Vec3 at = start.add(out.scale(reach)).add(side.scale(Math.sin(Math.PI * 2 * s)));
            e.setPos(at.x, at.y, at.z);
            if (e.age() % 4 == 0) b.soundAt(at, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 0.6F);
            b.particles(ParticleTypes.ELECTRIC_SPARK, at, 3, 1.2, 0.05);
            for (LivingEntity v : b.foes(at, 2.8)) {
                if (Math.abs(v.getY() + v.getBbHeight() * 0.5 - at.y) > 2.2 || e.age() - struck.getOrDefault(v.getId(), -99) < 12) continue;
                struck.put(v.getId(), e.age());
                if (b.hurt(v, 0.85)) b.fling(v, at, 1.1, 0.4);
            }
        });
    }

    /** Royal Guardian Swords the height of towers fall in a closing pattern; each then goes off in fire, ice or lightning. */
    private static void verdict(AntBrain b, RoyalBossEntity k, LivingEntity t) {
        b.play("wing_gust", 40);
        b.sound(AntarchySoundEvents.KING_JUDGEMENT.get(), 5F, 0.9F);
        Vec3 c = b.lead(t, 14);
        double turn = k.getRandom().nextDouble() * Math.PI * 2;
        List<double[]> spots = new ArrayList<>();
        for (int i = 0; i < 4; i++) spots.add(new double[] {12, turn + Math.PI / 2 * i, i * 3});
        for (int i = 0; i < 3; i++) spots.add(new double[] {6, turn + 0.6 + Math.PI * 2 / 3 * i, 14 + i * 3});
        spots.add(new double[] {0, 0, 26});
        if (b.enraged()) for (int i = 0; i < 4; i++) spots.add(new double[] {9, turn + Math.PI / 4 + Math.PI / 2 * i, 30 + i * 2});
        int n = 0;
        for (double[] s : spots) {
            int element = n++ % 3;
            b.after((int) s[2], () -> {
                Vec3 at = s[0] == 0 ? b.lead(t, 16) : b.ground(c.add(Math.cos(s[1]) * s[0], 0, Math.sin(s[1]) * s[0]));
                b.dust(at, 1.5, 16);
                AntPropEntity sword = b.prop("guardian_sword", at.add(0, 42, 0), 6F, 80).face(k.getRandom().nextFloat() * 360, 180).motion(new Vec3(0, -2.7, 0)).solid();
                sword.land(e -> {
                    e.setPos(e.getX(), e.getY() - 1.3, e.getZ());
                    e.anim("quiver");
                    b.burst(at, 3.2, 0.7, 0.9, 0.5);
                    b.dust(at, 2.5, 40);
                    b.shake(at, 28, 8);
                    b.soundAt(at, SoundEvents.ANVIL_LAND, 3F, 0.5F);
                    int landed = e.age();
                    e.tick(x -> {
                        int since = x.age() - landed;
                        if (since < 14 && since % 2 == 0)
                            b.particles(element == 0 ? ParticleTypes.FLAME : element == 1 ? ParticleTypes.SNOWFLAKE : ParticleTypes.ELECTRIC_SPARK, at.add(0, 1 + since * 0.5, 0), 6, 0.6, 0.05);
                        if (since == 14) detonate(b, k, at, element);
                        if (since == 26) {
                            b.dust(at, 2, 30);
                            x.discard();
                        }
                    });
                });
            });
        }
    }

    /** What a sword, or a third of the arena, goes off as: 0 his fireball, 1 his ice spikes, 2 lightning. */
    private static void detonate(AntBrain b, RoyalBossEntity k, Vec3 at, int element) {
        if (element == 0) {
            AntPropEntity fire = b.prop("fire_ball", at.add(0, 1.5, 0), 0.5F, 12).anim("idle").glowing().seeThrough();
            fire.tick(e -> e.scaleTo(0.5F + e.age() * 0.16F));
            for (LivingEntity v : b.foes(at, 5.2)) if (b.hurt(v, 0.7)) {
                v.setSecondsOnFire(6);
                b.fling(v, at, 0.9, 0.5);
            }
            b.particles(ParticleTypes.LAVA, at.add(0, 1, 0), 30, 2.5, 0.1);
            b.particles(ParticleTypes.FLAME, at.add(0, 1, 0), 80, 2.5, 0.25);
            b.soundAt(at, AntarchySoundEvents.KING_FIREBALL_SHOOT.get(), 3F, 0.7F);
        } else if (element == 1) {
            b.level().addFreshEntity(RoyalIceSpikeEntity.create(b.level(), at, k, b.dmg(0.6), 4.5, 120, 100, 2));
            b.soundAt(at, AntarchySoundEvents.KING_ICE_SPIKES.get(), 3F, 1.0F);
        } else {
            b.lightning(at);
            b.burst(at, 5.5, 0.6, 0.7, 0.4);
            b.particles(ParticleTypes.ELECTRIC_SPARK, at.add(0, 1, 0), 80, 3.0, 0.5);
        }
    }

    /**
     * A battle axe as long as the hall stands up out of him, falls level and sweeps the arena at neck height, then back along the ground: crouch
     * under the first, jump the second. Close in to him, inside the blade, neither reaches.
     */
    private static void headsman(AntBrain b, RoyalBossEntity k, LivingEntity t) {
        b.play("stomp", 60);
        b.sound(AntarchySoundEvents.KING_ROAR.get(), 5F, 0.8F);
        double floor = b.ground(t.position()).y;
        Vec3 pivot = new Vec3(k.getX(), floor, k.getZ());
        float size = 8F, mid = AntBrain.yaw(pivot, t.position());
        int way = k.getRandom().nextBoolean() ? 1 : -1;
        Set<Integer> high = new HashSet<>(), low = new HashSet<>();
        AntPropEntity axe = b.prop("battle_axe", pivot.add(0, 1.7, 0), size, 72).face(mid - 110 * way, 0);
        axe.tick(e -> {
            int a = e.age();
            if (a >= 8 && a <= 16) e.setXRot(-90F * (a - 8) / 8F);            // it falls level
            if (a == 16) {
                b.shake(pivot, 60, 6);
                b.soundAt(pivot, SoundEvents.ANVIL_PLACE, 4F, 0.4F);
            }
            boolean first = a >= 18 && a <= 40, second = a >= 48 && a <= 68;
            if (a == 44) e.setPos(pivot.x, pivot.y + 0.45, pivot.z);          // down to the floor for the way back
            if (!first && !second) return;
            float yaw = first ? mid - 110 * way + 220F * way * (a - 18) / 22F : mid + 110 * way - 220F * way * (a - 48) / 20F;
            e.setYRot(yaw);
            if (a % 3 == 0) b.soundAt(pivot.add(AntBrain.dir(yaw).scale(17)), SoundEvents.PLAYER_ATTACK_SWEEP, 3F, 0.4F);
            if (second && a % 2 == 0) b.dust(pivot.add(AntBrain.dir(yaw).scale(13 + k.getRandom().nextDouble() * 9)), 2, 10);
            for (LivingEntity v : b.foes(pivot, 24)) {
                double d = Math.sqrt(v.distanceToSqr(pivot.x, v.getY(), pivot.z));
                if (d < 11.5 || Math.abs(Mth.wrapDegrees(AntBrain.yaw(pivot, v.position()) - yaw)) > 21) continue;
                double feet = v.getY() - floor;
                if (first ? feet + v.getBbHeight() < 1.62 || feet > 2.2 : feet > 0.75) continue;      // ducked under it; jumped it
                if (!(first ? high : low).add(v.getId())) continue;
                if (b.hurt(v, 1.1)) b.fling(v, pivot, 1.8, 0.6);
            }
        });
    }

    /** His ice spikes come up as four walls round you, and his fireballs come over the top. */
    private static void glacier(AntBrain b, RoyalBossEntity k, LivingEntity t) {
        b.play("stomp", 30);
        b.sound(AntarchySoundEvents.KING_ICE_SPIKES.get(), 5F, 0.7F);
        Vec3 c = b.ground(t.position());
        float yaw = AntBrain.yaw(k.position(), c);
        for (int wall = 0; wall < 4; wall++) {
            Vec3 out = AntBrain.dir(yaw + wall * 90F), along = new Vec3(-out.z, 0, out.x);
            for (int i = -1; i <= 1; i++) {
                Vec3 at = b.ground(c.add(out.scale(8)).add(along.scale(i * 5.5)));
                b.dust(at, 2, 12);
                b.after(8 + wall * 3, () -> b.level().addFreshEntity(RoyalIceSpikeEntity.create(b.level(), at, k, b.dmg(0.35), 3.2, 60, 100, 1)));
            }
        }
        for (int i = 0; i < (b.enraged() ? 5 : 3); i++) {
            int head = i % 3;
            b.after(26 + i * 9, () -> {
                if (!t.isAlive()) return;
                b.play("shoot", 10);
                Vec3 from = k.brainHead(head);
                RoyalBeamElement el = head == 2 ? RoyalBeamElement.ICE : RoyalBeamElement.FIRE;
                b.level().addFreshEntity(RoyalElementalProjectileEntity.create(b.level(), k, el, from, RoyalElementalProjectileEntity.aimDirection(from, t, el)));
                b.soundAt(from, AntarchySoundEvents.KING_FIREBALL_SHOOT.get(), 4F, 0.8F);
            });
        }
    }

    /** Each head takes a third of the arena for its element (fire, ice, lightning), and the thirds turn: three beats, a different death each time. */
    private static void thrones(AntBrain b, RoyalBossEntity k, LivingEntity t) {
        b.play("minion_spawn", 80);
        b.sound(AntarchySoundEvents.KING_DECREE.get(), 6F, 0.8F);
        double floor = b.ground(t.position()).y;
        Vec3 c = new Vec3(k.getX(), floor, k.getZ());
        float base = AntBrain.yaw(c, t.position()) - 60;
        for (int beat = 0; beat < 3; beat++) {
            int n = beat;
            for (int sector = 0; sector < 3; sector++) {
                int element = (sector + n) % 3;
                for (int i = 0; i < 6; i++) {
                    float yaw = base + sector * 120F + k.getRandom().nextFloat() * 120F;
                    Vec3 at = b.ground(c.add(AntBrain.dir(yaw).scale(9 + k.getRandom().nextDouble() * 24)));
                    int when = 6 + n * 26 + i * 2;
                    b.after(when, () -> b.dust(at, 1.6, 14));
                    if (element == 0) b.after(when, () -> {
                        AntPropEntity ball = b.prop("fire_ball", at.add(0, 26, 0), 0.6F, 40).anim("idle").glowing().motion(new Vec3(0, -1.7, 0)).solid();
                        ball.land(e -> {
                            detonate(b, k, at, 0);
                            e.discard();
                        });
                    });
                    else b.after(when + 14, () -> detonate(b, k, at, element));
                }
            }
        }
    }

    // ===================================================== the Queen =====================================================

    private static AntBrain queen(RoyalBossEntity q) {
        AntBrain b = new AntBrain(q, q).gap(16);
        b.add(Attack.ranged("temporal_bubble", 0, 90, 5, 240, 40, t -> bubble(b, q, t)));
        b.add(Attack.ranged("tear_lattice", 0, 90, 5, 220, 50, t -> lattice(b, q, t)));
        b.add(Attack.ranged("orbiting_holes", 0, 80, 5, 260, 60, t -> holes(b, q, t)));
        b.add(Attack.ranged("uprooted", 0, 70, 5, 200, 60, t -> uprooted(b, q, t)));
        b.add(Attack.ranged("assailants_staff", 0, 80, 4, 300, 40, t -> staff(b, q, t)).rage());
        return b;
    }

    /** The temporal bubble swells round you: time crawls inside it for you, not for her dream fire. */
    private static void bubble(AntBrain b, RoyalBossEntity q, LivingEntity t) {
        b.play("wing_gust", 40);
        b.sound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 5F, 0.4F);
        Vec3 c = b.ground(t.position()).add(0, 2.5, 0);
        double r = 7.5;
        AntPropEntity bubble = b.prop("temporal_bubble", c, (float) (r * 2), 170).once("grow").seeThrough().glowing();
        bubble.tick(e -> {
            int a = e.age();
            if (a == 12) e.anim("spin");
            if (a % 5 == 0) for (LivingEntity v : b.foes(c, r)) {
                v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 14, 4, false, false));
                v.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 14, 3, false, false));
                v.addEffect(new MobEffectInstance(MobEffects.JUMP, 14, 128, false, false));        // no jumping out of a second that will not pass
                b.particles(ParticleTypes.END_ROD, v.position().add(0, 1, 0), 2, 0.4, 0.01);
            }
            if (a == 40 || a == 70 || a == 100 || (b.enraged() && a == 130)) {
                if (!t.isAlive()) return;
                b.play("shoot", 10);
                Vec3 from = q.brainHead(a / 30 % 3);
                b.level().addFreshEntity(RoyalElementalProjectileEntity.create(b.level(), q, RoyalBeamElement.DREAM_FIRE, from, RoyalElementalProjectileEntity.aimDirection(from, t, RoyalBeamElement.DREAM_FIRE)));
                b.soundAt(from, AntarchySoundEvents.QUEEN_BEAM_SHOOT.get(), 4F, 1.2F);
            }
        });
    }

    /** Nine dimensional tears open in a grid over you and throw lucid bolts down a row or a column of it, the lit lane changing every beat. */
    private static void lattice(AntBrain b, RoyalBossEntity q, LivingEntity t) {
        b.play("minion_spawn", 50);
        b.sound(AntarchySoundEvents.QUEEN_BEAM_START.get(), 5F, 0.8F);
        Vec3 c = b.lead(t, 10).add(0, 1.6, 0);
        double gap = 9;
        AntPropEntity[][] tears = new AntPropEntity[3][3];
        int beats = b.enraged() ? 8 : 6, life = 30 + beats * 16 + 14;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++) {
                Vec3 at = c.add((i - 1) * gap, 0, (j - 1) * gap);
                tears[i][j] = b.prop("tear", at, 0.3F, life).once("opening").glowing().seeThrough().face(AntBrain.yaw(at, q.position()), 0);
            }
        tears[1][1].tick(e -> {
            int a = e.age();
            if (a == 20) for (AntPropEntity[] row : tears) for (AntPropEntity x : row) x.anim("idle");
            if (a == life - 10) for (AntPropEntity[] row : tears) for (AntPropEntity x : row) x.once("closing");
            int beat = (a - 26) / 16, at = (a - 26) % 16;
            if (a < 26 || beat >= beats) return;
            if (at == 0) e.getPersistentData().putInt("lane", q.getRandom().nextInt(6));      // 0-2 a row, 3-5 a column
            int lane = e.getPersistentData().getInt("lane");
            boolean row = lane < 3;
            int k = lane % 3;
            Vec3 from = row ? c.add(-gap * 1.4, 0, (k - 1) * gap) : c.add((k - 1) * gap, 0, -gap * 1.4);
            Vec3 d = row ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
            if (at == 0) for (int n = 0; n < 3; n++) (row ? tears[n][k] : tears[k][n]).anim("idle2");
            if (at < 9 && at % 2 == 0) for (double s = 0; s < gap * 2.8; s += 1.5) b.particles(ParticleTypes.END_ROD, from.add(d.scale(s)), 1, 0.15, 0.0);
            if (at == 9 || at == 11) {
                boolean back = at == 11;
                Vec3 start = back ? from.add(d.scale(gap * 2.8)) : from, v = d.scale(back ? -1.7 : 1.7);
                Set<Integer> struck = new HashSet<>();
                AntPropEntity bolt = b.prop("lucid_bolt", start, 2.4F, 15).anim("idle").glowing().face(AntBrain.yaw(Vec3.ZERO, v), 0).motion(v);
                bolt.tick(x -> {
                    for (LivingEntity f : b.foes(x.position(), 1.8)) {
                        if (!struck.add(f.getId()) || !b.hurt(f, 0.6)) continue;
                        b.prop("lucid_impact", f.position().add(0, 1, 0), 1.2F, 28).once("animation").glowing();
                        b.fling(f, x.position(), 0.6, 0.35);
                    }
                });
                b.soundAt(start, AntarchySoundEvents.QUEEN_BEAM_SHOOT.get(), 2F, 1.6F);
            }
            if (at == 15) for (int n = 0; n < 3; n++) (row ? tears[n][k] : tears[k][n]).anim("idle");
        });
    }

    /** Four small black holes circle her, bending you toward them, and then she throws them at you one by one. */
    private static void holes(AntBrain b, RoyalBossEntity q, LivingEntity t) {
        b.play("wing_gust", 50);
        b.sound(AntarchySoundEvents.QUEEN_ROAR.get(), 5F, 0.6F);
        int n = b.enraged() ? 6 : 4, orbit = 60;
        for (int i = 0; i < n; i++) {
            int index = i, thrown = orbit + i * 9;
            double phase = Math.PI * 2 * i / n;
            Vec3[] aim = new Vec3[2];
            AntPropEntity hole = b.prop("black_hole", q.position(), 0.2F, thrown + 60).anim("animation").glowing();
            hole.tick(e -> {
                int a = e.age();
                if (a < thrown) {
                    double ang = phase + a * 0.085, r = Math.min(17, 4 + a * 0.5);
                    e.setPos(q.getX() + Math.cos(ang) * r, q.getY() + 5 + Math.sin(a * 0.1 + index) * 1.5, q.getZ() + Math.sin(ang) * r);
                } else {
                    if (a == thrown) {
                        aim[0] = e.position();
                        aim[1] = t.position().add(0, 1, 0).add(t.getDeltaMovement().multiply(12, 0, 12));
                        b.soundAt(aim[0], SoundEvents.ENDER_DRAGON_SHOOT, 3F, 0.5F);
                    }
                    double s = (a - thrown) / 16.0;
                    if (s >= 1) {
                        Vec3 at = aim[1];
                        for (LivingEntity v : b.foes(at, 5.5)) if (b.hurt(v, 0.9)) b.fling(v, at, -0.9, 0.5);       // dragged in as it shuts
                        b.particles(ParticleTypes.REVERSE_PORTAL, at, 120, 3.0, 0.4);
                        b.soundAt(at, SoundEvents.GENERIC_EXPLODE, 3F, 0.4F);
                        b.shake(at, 24, 8);
                        e.discard();
                        return;
                    }
                    Vec3 at = aim[0].lerp(aim[1], s);
                    e.setPos(at.x, at.y, at.z);
                }
                b.particles(ParticleTypes.PORTAL, e.position(), 4, 1.2, 0.3);
                for (LivingEntity v : b.foes(e.position(), 9)) {
                    Vec3 pull = e.position().subtract(v.position());
                    double d = pull.length();
                    if (d < 2.4) {
                        if (a % 10 == 0) b.hurt(v, 0.45);
                    } else b.nudge(v, pull.scale(0.11 / d));
                }
            });
        }
    }

    /** She tears pieces of the arena's floor out, lifts them over you and lets go: the real blocks, and they land back as blocks. */
    private static void uprooted(AntBrain b, RoyalBossEntity q, LivingEntity t) {
        b.play("stomp", 50);
        b.sound(SoundEvents.RESPAWN_ANCHOR_DEPLETE.get(), 5F, 0.4F);
        int clusters = b.enraged() ? 6 : 4;
        for (int cl = 0; cl < clusters; cl++) {
            double a = Math.PI * 2 * cl / clusters + q.getRandom().nextDouble();
            Vec3 from = b.ground(t.position().add(Math.cos(a) * 9, 0, Math.sin(a) * 9));
            BlockPos o = BlockPos.containing(from.x, from.y - 0.5, from.z);
            Vec3 offset = new Vec3(Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5);
            List<FallingBlockEntity> pieces = new ArrayList<>();
            int wait = cl * 5;
            b.after(wait, () -> {
                b.dust(from, 2.5, 40);
                b.soundAt(from, SoundEvents.DEEPSLATE_BREAK, 3F, 0.5F);
                for (BlockPos p : BlockPos.betweenClosed(o.offset(-1, -1, -1), o.offset(1, 0, 1))) {
                    BlockState s = b.level().getBlockState(p);
                    if (s.isAir() || !s.getFluidState().isEmpty() || s.hasBlockEntity() || s.getDestroySpeed(b.level(), p) < 0) continue;
                    BlockPos at = p.immutable();
                    FallingBlockEntity piece = FallingBlockEntity.fall(b.level(), at, s);
                    if (!b.griefing()) b.level().setBlock(at, s, 3);          // the floor stays; only its likeness is thrown
                    piece.setNoGravity(true);
                    piece.dropItem = false;
                    piece.setHurtsEntities(3.0F, 40);
                    piece.setDeltaMovement(0, 0.5, 0);
                    pieces.add(piece);
                }
            });
            for (int i = 1; i <= 44; i++) {
                int step = i;
                b.after(wait + i, () -> {
                    for (FallingBlockEntity piece : pieces) {
                        if (!piece.isAlive()) continue;
                        if (step < 16) piece.setDeltaMovement(0, 0.5 - step * 0.02, 0);                  // up and slowing
                        else if (step < 38) {                                                             // over you
                            Vec3 want = t.position().add(offset).subtract(piece.position());
                            Vec3 h = new Vec3(want.x, 0, want.z);
                            piece.setDeltaMovement(h.lengthSqr() > 0.5 ? h.normalize().scale(0.55).add(piece.getDeltaMovement().multiply(0.3, 0, 0.3)) : Vec3.ZERO);
                        } else if (step == 38) {
                            piece.setNoGravity(false);
                            piece.setDeltaMovement(0, -0.4, 0);
                            piece.fallDistance = 10;
                        }
                        piece.hurtMarked = true;
                    }
                });
            }
            if (!b.griefing()) for (int i = 39; i <= 80; i++) b.after(wait + i, () -> {                  // where the floor may not change, they break on it
                for (FallingBlockEntity piece : pieces)
                    if (piece.isAlive() && !b.level().getBlockState(piece.blockPosition().below()).isAir()) {
                        b.burst(piece.position(), 1.6, 0.5, 0.5, 0.3);
                        b.dust(piece.position(), 1, 8);
                        piece.discard();
                    }
            });
        }
    }

    /** The Royal Assailant's staff falls and plants itself: round it you float helpless, and each beat of it throws you back down. */
    private static void staff(AntBrain b, RoyalBossEntity q, LivingEntity t) {
        b.play("minion_spawn", 40);
        b.sound(AntarchySoundEvents.QUEEN_ROAR.get(), 5F, 1.0F);
        Vec3 at = b.lead(t, 12);
        double r = 10;
        b.dust(at, 1.5, 20);
        AntPropEntity staff = b.prop("staff", at.add(0, 34, 0), 5F, 190).face(AntBrain.yaw(at, q.position()), 0).motion(new Vec3(0, -2.4, 0)).solid();
        staff.land(e -> {
            b.burst(at, 3, 0.6, 0.9, 0.5);
            b.shake(at, 24, 8);
            b.soundAt(at, SoundEvents.ANVIL_LAND, 3F, 0.6F);
            e.anim("idle");
            int landed = e.age();
            e.tick(x -> {
                int since = x.age() - landed, beat = since % 44;
                if (since % 3 == 0) {
                    double a = q.getRandom().nextDouble() * Math.PI * 2, d = q.getRandom().nextDouble() * r;
                    b.particles(ParticleTypes.REVERSE_PORTAL, at.add(Math.cos(a) * d, 0.2, Math.sin(a) * d), 4, 0.3, 0.05);
                }
                if (beat < 30 && since % 5 == 0) for (LivingEntity v : b.foes(at, r)) v.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 4, false, false));
                if (beat == 26) x.once("use");
                if (beat == 32) {
                    for (LivingEntity v : b.foes(at.add(0, 6, 0), r + 2)) {
                        v.removeEffect(MobEffects.LEVITATION);
                        if (v.onGround()) continue;
                        v.setDeltaMovement(0, -2.2, 0);
                        v.fallDistance = Math.max(v.fallDistance, 6);
                        v.hurtMarked = true;
                        b.hurt(v, 0.4);
                    }
                    b.soundAt(at, SoundEvents.WARDEN_SONIC_BOOM, 2F, 1.4F);
                    b.shake(at, 20, 6);
                }
                if (beat == 43) x.anim("idle");
            });
        });
    }
}
