package com.groid.cinematics.added.antarchy.brain;

import com.groid.cinematics.added.antarchy.AntarchySoundEvents;
import com.groid.cinematics.added.antarchy.brain.AntBrain.Attack;
import com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Kraken's brain moves (docs/ANTARCHY_BEASTS.md), each built from Antarchy's own models: its tentacles, a whole arm of the Kraken, the
 * Kraken's Grasp, the Eye of the Storm and its water bombs, the Vortex, and an ink cloud its missile squids come out of.
 */
public final class KrakenMoves {
    private KrakenMoves() {}

    /** Above the waterline, between its eyes. */
    private static final double HEAD = 24;

    public static AntBrain brain(KrakenEntity k) {
        AntBrain b = new AntBrain(k, k).gap(14);
        b.add(Attack.ranged("tentacle_grove", 0, 60, 6, 150, 60, t -> grove(b, k, t)));
        b.add(Attack.ranged("long_reach", 0, 46, 5, 170, 56, t -> {
            reach(b, k, t, 1);
            if (b.enraged()) b.after(10, () -> reach(b, k, t, -1));
        }));
        b.add(Attack.ranged("grasp_volley", 0, 70, 5, 180, 44, t -> volley(b, k, t)));
        b.add(Attack.ranged("eye_of_the_storm", 0, 70, 4, 300, 30, t -> eye(b, k, t)));
        b.add(Attack.ranged("ink", 6, 60, 4, 260, 36, t -> ink(b, k, t)));
        b.add(Attack.ranged("tempest", 0, 60, 4, 320, 30, t -> tempest(b, k, t)).rage());
        return b;
    }

    /** Antarchy's tentacles burst up in a ring round you, sway, and slam inward one after another. */
    private static void grove(AntBrain b, KrakenEntity k, LivingEntity t) {
        b.play("attack", 40);
        b.sound(AntarchySoundEvents.KRAKEN_ATTACK.get(), 3F, 0.7F);
        Vec3 c = b.lead(t, 10);
        int n = b.enraged() ? 9 : 7;
        float size = 3.6F;
        double radius = 10.5, length = 53 / 16.0 * size;
        double turn = k.getRandom().nextDouble() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double a = turn + Math.PI * 2 * i / n;
            Vec3 at = b.ground(c.add(Math.cos(a) * radius, 0, Math.sin(a) * radius));
            float yaw = AntBrain.yaw(at, c);
            int slam = 26 + ((i * 3) % n) * 5;         // not round the ring in order: the next one is never the neighbour
            b.dust(at, 1.4, 14);
            b.after(4, () -> b.dust(at, 1.4, 14));
            b.after(8, () -> {
                AntPropEntity p = b.prop("tentacle", at, size, slam + 30).face(yaw, 0).once("rise");
                b.soundAt(at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5F, 0.7F);
                p.tick(e -> {
                    if (e.age() == 10) e.anim("sway");
                    if (e.age() == slam - 8) e.once("slam");
                    if (e.age() == slam + 3) {                 // 11 ticks into the slam: it is flat on the ground
                        Vec3 d = AntBrain.dir(yaw);
                        for (LivingEntity v : b.foesAlong(at, d, length, 1.3)) if (b.hurt(v, 0.9)) b.fling(v, at, 0.5, 0.75);
                        for (double s = 2; s < length; s += 2.5) b.dust(at.add(d.scale(s)), 1.2, 10);
                        b.soundAt(at, AntarchySoundEvents.KRAKEN_SPIN.get(), 1.6F, 1.2F);
                        b.shake(at, 20, 6);
                    }
                    if (e.age() == slam + 18) e.once("sink");
                });
            });
        }
    }

    /** One whole arm of the Kraken comes up beside you, lies along the ground and sweeps: whoever it catches is dragged to the beak. */
    private static void reach(AntBrain b, KrakenEntity k, LivingEntity t, int way) {
        b.play(way > 0 ? "swing_left" : "swing_right", 44);
        Vec3 to = new Vec3(t.getX() - k.getX(), 0, t.getZ() - k.getZ()).normalize(), side = new Vec3(-to.z, 0, to.x).scale(way);
        Vec3 root = b.ground(t.position().add(side.scale(13)).subtract(to.scale(3))).add(0, 0.7, 0);
        float mid = AntBrain.yaw(root, t.position()), from = mid - 80 * way, sweep = 160F * way;
        double length = 20.0;
        b.dust(root, 2.5, 30);
        b.soundAt(root, AntarchySoundEvents.KRAKEN_SPIN.get(), 3F, 0.6F);
        Set<Integer> caught = new HashSet<>();
        AntPropEntity arm = b.prop("kraken_arm", root, 1F, 70).face(from, 90).once("emerge");
        arm.tick(e -> {
            int a = e.age();
            if (a == 13) e.anim("reach");
            if (a >= 14 && a <= 44) {
                float yaw = from + sweep * (a - 14) / 30F;
                e.setYRot(yaw);
                Vec3 d = AntBrain.dir(yaw);
                if (a % 3 == 0) b.dust(root.add(d.scale(6 + k.getRandom().nextDouble() * 12)).subtract(0, 0.7, 0), 1.5, 8);
                for (LivingEntity v : b.foesAlong(root, d, length, 1.6)) {
                    if (v.getY() - root.y > 1.6 || !caught.add(v.getId())) continue;       // jumped it, or already caught
                    b.hurt(v, 0.7);
                    for (int i = 0; i < 16; i += 2) b.after(i, () -> {
                        if (!v.isAlive()) return;
                        Vec3 pull = k.position().add(0, HEAD - 12, 0).subtract(v.position()).normalize().scale(0.9);
                        v.setDeltaMovement(pull.x, Math.max(0.35, pull.y), pull.z);
                        v.hurtMarked = true;
                    });
                }
            }
            if (a == 46) e.once("coil");
        });
    }

    /** Kraken's Grasps the size of masts fall point first, stand in the ground and call lightning onto themselves three times before they sink. */
    private static void volley(AntBrain b, KrakenEntity k, LivingEntity t) {
        b.play("cry", 44);
        b.sound(AntarchySoundEvents.KRAKEN_ROAR.get(), 3F, 1.1F);
        int n = b.enraged() ? 9 : 6;
        Vec3 c = b.lead(t, 18);
        for (int i = 0; i < n; i++) {
            double a = k.getRandom().nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 4.5 + k.getRandom().nextDouble() * 6;
            Vec3 at = b.ground(c.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            float yaw = k.getRandom().nextFloat() * 360;
            b.after(i * 4, () -> {
                b.dust(at, 1.2, 10);
                AntPropEntity tri = b.prop("trident", at.add(0, 36, 0), 5F, 110).face(yaw, 180).motion(new Vec3(0, -2.3, 0)).solid();
                tri.land(e -> {
                    e.setPos(e.getX(), e.getY() - 1.6, e.getZ());        // a mast's point, driven in
                    e.anim("quiver");
                    b.burst(at, 3.0, 0.8, 0.9, 0.5);
                    b.dust(at, 2.5, 40);
                    b.shake(at, 24, 8);
                    b.soundAt(at, SoundEvents.TRIDENT_HIT_GROUND, 4F, 0.5F);
                    int landed = e.age();
                    e.tick(x -> {
                        int since = x.age() - landed;
                        if (since == 16 || since == 32 || since == 48) {
                            b.lightning(at);
                            b.burst(at, 4.8, 0.5, 0.6, 0.35);
                            b.particles(ParticleTypes.ELECTRIC_SPARK, at.add(0, 1, 0), 60, 3.0, 0.4);
                        } else if (since % 4 == 0) b.particles(ParticleTypes.ELECTRIC_SPARK, at.add(0, 1 + k.getRandom().nextDouble() * 9, 0), 4, 0.5, 0.05);
                        if (since == 58) {
                            b.dust(at, 2, 30);
                            x.discard();
                        }
                    });
                });
            });
        }
    }

    /** The Eye of the Storm opens over you and follows, dropping water bombs. */
    private static void eye(AntBrain b, KrakenEntity k, LivingEntity t) {
        b.play("cry", 30);
        b.sound(SoundEvents.TRIDENT_THUNDER, 4F, 0.7F);
        int life = b.enraged() ? 220 : 160;
        AntPropEntity eye = b.prop("storm_eye", t.position().add(0, 13, 0), 9F, life).anim("spinning_idle").glowing();
        eye.tick(e -> {
            if (!t.isAlive()) {
                e.discard();
                return;
            }
            Vec3 want = t.position().add(0, 13, 0).subtract(e.position());
            e.setDeltaMovement(want.lengthSqr() > 0.36 ? want.normalize().scale(0.36) : want);
            if (e.age() % 3 == 0) b.particles(ParticleTypes.FALLING_WATER, e.position().add(0, -1, 0), 6, 2.0, 0);
            if (e.age() > 16 && e.age() % (b.enraged() ? 7 : 10) == 0) {
                Vec3 from = e.position().add((k.getRandom().nextDouble() - 0.5) * 5, -1.5, (k.getRandom().nextDouble() - 0.5) * 5);
                AntPropEntity bomb = b.prop("water_bomb", from, 1.8F, 60).anim("idle").falling(0.07).motion(t.getDeltaMovement().multiply(0.8, 0, 0.8));
                b.soundAt(from, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.5F, 0.6F);
                bomb.land(w -> {
                    Vec3 at = w.position();
                    b.burst(at, 3.2, 0.5, 0.9, 0.55);
                    b.particles(ParticleTypes.SPLASH, at.add(0, 0.3, 0), 80, 2.2, 0.3);
                    b.particles(ParticleTypes.BUBBLE_POP, at.add(0, 0.5, 0), 30, 2.0, 0.1);
                    b.soundAt(at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2F, 0.8F);
                    w.discard();
                });
            }
        });
    }

    /** It spits a cloud of ink that hangs where you stood: blind inside it, and its missile squids come out of it. */
    private static void ink(AntBrain b, KrakenEntity k, LivingEntity t) {
        b.play("cry", 36);
        b.sound(AntarchySoundEvents.KRAKEN_ATTACK.get(), 3F, 0.5F);
        Vec3 from = b.ahead(5, HEAD, 0), to = t.position().add(0, 3, 0);
        int flight = 18;
        AntPropEntity cloud = b.prop("ink_cloud", from, 2F, 230).once("burst").seeThrough().motion(to.subtract(from).scale(1.0 / flight));
        cloud.tick(e -> {
            int a = e.age();
            if (a < flight) e.scaleTo(2F + 7F * a / flight);
            if (a == flight) {
                e.setDeltaMovement(Vec3.ZERO);
                e.anim("billow");
                b.soundAt(e.position(), SoundEvents.SQUID_SQUIRT, 3F, 0.5F);
            }
            if (a % 2 == 0) b.particles(ParticleTypes.SQUID_INK, e.position(), 6, e.scale() * 0.45, 0.02);
            if (a < flight || a % 5 != 0) return;
            for (LivingEntity v : b.foes(e.position(), 6.5)) {
                v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0, false, false));
                v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 80, 0, false, false));
                if (a % 20 == 0) b.hurt(v, 0.2);
            }
            if (a == flight + 22 || a == flight + 62 || (b.enraged() && a == flight + 102))
                for (int i = 0; i < 2; i++) k.brainSquid(e.position().add((k.getRandom().nextDouble() - 0.5) * 4, 1, (k.getRandom().nextDouble() - 0.5) * 4));
        });
    }

    /** Antarchy's Vortex, a living storm cloud, comes in behind you and blows you toward the Kraken, gust after gust. */
    private static void tempest(AntBrain b, KrakenEntity k, LivingEntity t) {
        b.play("cry", 30);
        b.sound(SoundEvents.ELDER_GUARDIAN_CURSE, 3F, 0.6F);
        Vec3 away = new Vec3(t.getX() - k.getX(), 0, t.getZ() - k.getZ()).normalize();
        Vec3 start = b.ground(t.position().add(away.scale(18))).add(0, 3.5, 0);
        AntPropEntity cloud = b.prop("tempest", start, 3F, 200).anim("walk").face(AntBrain.yaw(start, t.position()), 0);
        cloud.tick(e -> {
            if (!t.isAlive()) {
                e.discard();
                return;
            }
            int a = e.age();
            Vec3 behind = b.ground(t.position().add(new Vec3(t.getX() - k.getX(), 0, t.getZ() - k.getZ()).normalize().scale(7))).add(0, 3.5, 0);
            Vec3 want = behind.subtract(e.position());
            e.setDeltaMovement(want.lengthSqr() > 0.2 ? want.normalize().scale(0.42) : Vec3.ZERO);
            float yaw = AntBrain.yaw(e.position(), k.position());
            e.setYRot(yaw);
            if (a % 3 == 0) b.particles(ParticleTypes.CLOUD, e.position(), 3, 2.5, 0.02);
            int beat = a % 36;
            if (a < 20 || a > 180) return;
            if (beat == 0) e.once("wind_gust");
            if (beat == 10) {
                Vec3 d = AntBrain.dir(yaw), at = e.position().subtract(0, 3.5, 0);
                for (LivingEntity v : b.foesAlong(at.subtract(d.scale(2)), d, 16, 5)) {
                    b.hurt(v, 0.3);
                    v.setDeltaMovement(d.x * 2.0, 0.6, d.z * 2.0);
                    v.hurtMarked = true;
                }
                for (double s = 0; s < 16; s += 2) b.particles(ParticleTypes.CLOUD, at.add(d.scale(s)).add(0, 1.2, 0), 8, 2.0, 0.25);
                b.soundAt(at, SoundEvents.ENDER_DRAGON_FLAP, 3F, 0.5F);
                b.lightning(b.ground(at.add((k.getRandom().nextDouble() - 0.5) * 12, 0, (k.getRandom().nextDouble() - 0.5) * 12)));
            }
            if (beat == 24) e.anim("walk");
        });
    }
}
