package com.groid.cinematics.openhand.paimon;

import com.groid.cinematics.cinema.scene.ActiveScene;
import com.groid.cinematics.cinema.scene.SceneManager;
import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Paimon's three scenes (docs/PAIMON.md), the server half; the client half is {@code client/PaimonScripts}. Voiced ({@link PaimonBeats}: the timings come
 * from his recorded lines).
 * <ul>
 * <li><b>The Summoning</b> ({@link #DOOR}): the rite (or the Mansion's door) is answered by the True Paimon: the room goes dark, ash gathers into him in the
 *     air, he throws himself open and speaks, held aloft until it ends and then set down.</li>
 * <li><b>Ash</b> ({@link #ASH}): the True Paimon's final fall, played over his own death (his body is kept until it ends, {@code PaimonEntity.groidAsh}); it
 *     runs into the Chariot's Descent ({@link PaimonGate#ashed}).</li>
 * <li><b>Rebirth</b> ({@link #REBIRTH}): a full-strength altar's pillar opens and an Echo of him rises, held still until it ends.</li>
 * </ul>
 */
public final class PaimonScenes {
    public static final String DOOR = "paimon_door", ASH = "paimon_ash", REBIRTH = "paimon_rebirth", APOTHEOSIS = "paimon_apotheosis";

    public static int doorLength() { return new PaimonBeats.Door().end; }
    public static int ashLength() { return new PaimonBeats.Ash().end; }
    public static int rebirthLength() { return new PaimonBeats.Rebirth().end; }
    public static int apotheosisLength() { return new PaimonBeats.Apotheosis().end; }

    private PaimonScenes() {}

    /** The scene's front: from where he stands toward the nearest player (the shots are laid out toward whoever came). */
    private static float yawToward(ServerLevel level, Vec3 at, float fallback) {
        Player p = level.getNearestPlayer(at.x, at.y, at.z, 64, false);
        if (p == null) return fallback;
        Vec3 d = p.position().subtract(at);
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    /** How high he hangs through the Summoning. */
    public static final double ALOFT = 3.2;

    private static void hold(ServerLevel level, PaimonEntity p, String key, int length, int wake) {
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = length + 2;
        p.heldAt = at;
        face(p, yaw);
        p.animate(4);                                                    // his rise
        ActiveScene s = SceneManager.start(level, key, at, yaw, length, (scene, t) -> {
            if (!p.isAlive()) scene.stop();
            else if (t == wake) p.animate(26);                           // the awakening, on his last word
        }, () -> p.held = 0);
        s.setSubject(p);
    }

    private static void face(PaimonEntity p, float yaw) {
        p.setYRot(yaw);
        p.setYHeadRot(yaw);
        p.setYBodyRot(yaw);
    }

    /** The scene's front as a direction on the floor (toward whoever came), from its yaw. */
    private static Vec3 front(float yaw) {
        double r = Math.toRadians(yaw);
        return new Vec3(-Math.sin(r), 0, Math.cos(r));
    }

    /**
     * The Summoning: unseen until the ash closes on him, then curled in the air, the bloom, the hover; his working (the show, {@link Show}: his own effects,
     * none of them striking anyone); his roar; set down to fight.
     */
    public static void door(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Door b = new PaimonBeats.Door();
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = b.end + 2;
        p.heldAt = at.add(0, ALOFT, 0);                                  // unseen until the ash closes on him (the client draws him, PaimonLook)
        face(p, yaw);
        Show show = new Show(p, b, at, front(yaw));
        ActiveScene s = SceneManager.start(level, DOOR, at, yaw, b.end, (scene, t) -> {
            if (!p.isAlive()) {
                scene.stop();
                return;
            }
            face(p, yaw);
            if (t == b.curl) p.animate(PaimonEntity.ANIM_ASH_FORM);     // curled while the ash closes on him; the bloom 3.45 s in
            if (t == b.hover) p.animate(PaimonEntity.ANIM_HOVER);
            show.tick(t);
            if (t == b.roar) p.animate(26);                              // the awakening, on his last word
            if (t >= b.land) {                                           // set down before the fight
                float k = Math.min(1F, (t - b.land) / (float) (b.end - 6 - b.land));
                p.heldAt = at.add(0, ALOFT * (1 - k * k), 0);
            }
            p.fallDistance = 0;
        }, () -> {
            p.held = 0;
            p.fallDistance = 0;
            p.effects().clear();
        });
        s.setSubject(p);
    }

    /**
     * What the dust does in his hands (the Summoning's {@code power} to {@code never}): a halo behind him with five spears standing in it, the spears thrown one by
     * one into the floor before whoever came, a crimson beam from his hand, and a pillar of fire with a ring of light out of it. Only his effects (his
     * {@code PaimonEffects}, drawn by every client): nothing is struck and nothing broken.
     */
    private static final class Show {
        final PaimonEntity p;
        final PaimonBeats.Door b;
        final Vec3 floor, front, side, mark;
        final Vec3[] from = new Vec3[PaimonBeats.Door.SPEARS], to = new Vec3[PaimonBeats.Door.SPEARS];
        final int[] spear = new int[PaimonBeats.Door.SPEARS];
        int halo = -1, beam = -1;

        Show(PaimonEntity p, PaimonBeats.Door b, Vec3 floor, Vec3 front) {
            this.p = p;
            this.b = b;
            this.floor = floor;
            this.front = front;
            this.side = new Vec3(-front.z, 0, front.x);
            this.mark = floor.add(front.scale(5.5)).add(0, 0.05, 0);
            java.util.Arrays.fill(spear, -1);
        }

        Vec3 body() {
            return floor.add(0, ALOFT, 0);
        }

        /** Where spear {@code i} stands in the halo (a fan over his head and shoulders). */
        Vec3 socket(int i) {
            double[] sideOff = {-4.6, -2.4, 0, 2.4, 4.6}, up = {2.6, 4.2, 5.0, 4.2, 2.6};
            return body().subtract(front.scale(1.6)).add(side.scale(sideOff[i])).add(0, up[i], 0);
        }

        void tick(int t) {
            var fx = p.effects();
            if (t == b.power + 6) {
                p.animate(20);                                           // his hand up: the halo
                Vec3 c = body().add(0, 3.8, 0).subtract(front.scale(1.8));
                halo = fx.add(MoveId.IMPERIAL_HALO_BARRAGE, 4, c, c.add(front), 7.5F, b.beam - b.power + 20, 860);
            }
            for (int i = 0; i < spear.length; i++) {
                if (t == b.power + 14 + i * 4) {                        // each spear stands in the halo, pointing at the floor before you
                    from[i] = socket(i);
                    to[i] = mark.add(side.scale((i - 2) * 2.8)).add(front.scale(Math.abs(i - 2) * -0.8));
                    Vec3 d = to[i].subtract(from[i]).normalize();
                    spear[i] = fx.add(MoveId.IMPERIAL_HALO_BARRAGE, 3, from[i].subtract(d.scale(2.3)), from[i].add(d.scale(2.9)), 1.2F, b.strike(i) - t + 2, 900 + i);
                }
                if (spear[i] >= 0 && t >= b.launch(i) && t <= b.strike(i)) {   // in flight, quicker as it goes
                    float k = (t - b.launch(i)) / (float) PaimonBeats.Door.SPEAR_FLIGHT;
                    Vec3 d = to[i].subtract(from[i]).normalize();
                    Vec3 c = from[i].lerp(to[i], k * k);
                    fx.move(spear[i], c.subtract(d.scale(2.3)), c.add(d.scale(2.9)));
                    if (t == b.launch(i)) fx.add(MoveId.IMPERIAL_HALO_BARRAGE, 1, from[i].subtract(d.scale(0.6)), from[i].add(d.scale(1.8)), 1.5F, 8, 950 + i);
                }
                if (t == b.strike(i)) {                                  // it strikes: a crater of light
                    if (spear[i] >= 0) fx.remove(spear[i]);
                    spear[i] = -1;
                    fx.add(MoveId.IMPERIAL_HALO_BARRAGE, 2, to[i], to[i].add(0, 1, 0), 3.4F, 16, 980 + i);
                }
            }
            if (t == b.beam - 10) {                                      // he points: the beam gathers in his hand
                p.animate(18);
                fx.add(MoveId.CRIMSON_HORIZON, 4, hand(), mark, 0.9F, 10, 1700);
            }
            if (t == b.beam) {
                if (halo >= 0) fx.remove(halo);
                halo = -1;
                beam = fx.add(MoveId.CRIMSON_HORIZON, 3, hand(), mark, 0.9F, b.pillar - b.beam + 6, 1800);
            }
            if (t == b.pillar) {                                         // and the floor answers: a pillar of fire, a ring through the hall
                fx.add(MoveId.THRONEBREAKER, 2, mark, mark.add(0, 40, 0), 7.5F, 64, 7200);
                fx.add(MoveId.HEAVENBREAKER_RUSH, 2, mark, mark.add(0, 0.01, 0), 22F, 60, 3000);
            }
            if (t == b.never) p.animate(PaimonEntity.ANIM_HOVER);
            fx.tick();                                                   // held, his own tick does not run them: age and send them here
        }

        Vec3 hand() {
            return body().add(0, 3.3, 0).add(front.scale(1.6)).add(side.scale(-1.1));
        }
    }

    /**
     * The Apotheosis: the True Paimon's first fall, into his second shape (the fight holds him in REVIVING until it ends, then {@code apotheosisDone} stands him
     * up in it). Held where he fell, lifted as the dust comes in, curled and thrown open in the air ({@code ash_form}, the client draws the dust and his new
     * shape), a pillar and a ring of his own effects on the bloom (nothing struck), set down at the end.
     */
    public static void apotheosis(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Apotheosis b = new PaimonBeats.Apotheosis();
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        p.held = b.end + 2;
        p.heldAt = at;
        face(p, yaw);
        p.effects().clear();
        p.hazards().clear();
        ActiveScene s = SceneManager.start(level, APOTHEOSIS, at, yaw, b.end, (scene, t) -> {
            if (!p.isAlive()) {
                scene.stop();
                return;
            }
            face(p, yaw);
            if (t == 0) p.animate(PaimonEntity.ANIM_KNEEL_BROKEN);         // on his knees
            if (t == b.take) p.animate(PaimonEntity.ANIM_DUST_RISE);       // he rises into the dust
            if (t == b.curl) p.animate(PaimonEntity.ANIM_ASH_FORM);        // curled in the dust; the bloom 3.45 s in
            if (t == b.hover) p.animate(PaimonEntity.ANIM_APO_REVEAL);     // his second shape, held in the air
            if (t == b.apo3) p.animate(26);                                // the awakening, on his last word
            if (t == b.title) p.animate(PaimonEntity.ANIM_APO_REVEAL);
            double up;                                                     // lifted with the dust, held aloft, set down
            if (t < b.take) up = 0;
            else if (t < b.curl) up = ALOFT * ramp(t, b.take, b.curl);
            else if (t < b.land) up = ALOFT;
            else up = ALOFT * (1 - ramp(t, b.land, b.end - 6));
            p.heldAt = at.add(0, up, 0);
            if (t == b.bloom) {
                Vec3 mid = at.add(0, ALOFT + 1.6, 0);
                p.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 4, mid.add(0, 2.4, 0), mid.add(0, 2.4, 1), 5.5F, b.land - b.bloom, 860);
            }
            p.fallDistance = 0;
            p.effects().tick();                                            // held, his own tick does not run them
        }, () -> {
            p.held = 0;
            p.fallDistance = 0;
            p.effects().clear();
            p.apotheosisDone();
        });
        s.setSubject(p);
    }

    private static float ramp(int t, int a, int z) {
        float k = Math.max(0F, Math.min(1F, (t - a) / (float) (z - a)));
        return k * k * (3 - 2 * k);
    }

    public static void rebirth(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Rebirth b = new PaimonBeats.Rebirth();
        hold(level, p, REBIRTH, b.end, b.shadow);
    }

    /** How high the dust lifts him before he bursts. */
    public static final double LIFT = 2.6;

    /**
     * His final fall, where he fell (he is gone before it ends): reeling, down, then pulled up off the floor, cracking with light, and burst into the dust he was
     * made of (the client draws it; a pillar and a ring of his own effects with it).
     */
    public static void ash(ServerLevel level, PaimonEntity p) {
        PaimonBeats.Ash b = new PaimonBeats.Ash();
        Vec3 at = p.position();
        float yaw = yawToward(level, at, p.getYRot());
        face(p, yaw);
        p.effects().clear();                                             // whatever he was casting goes with him
        p.hazards().clear();
        p.animate(7);                                                    // struck through: he reels
        p.setNoGravity(true);
        ActiveScene s = SceneManager.start(level, ASH, at, yaw, b.end, (scene, t) -> {
            face(p, yaw);
            if (t == b.fall) p.animate(3);                               // down
            if (t == b.crack) p.animate(26);                             // pulled up, arms thrown wide
            if (t >= b.crack && t < b.burst) {
                float k = Math.min(1F, (t - b.crack) / (float) (b.door - b.crack + 20));
                double shake = t >= b.door ? 0.06 * (t - b.door) / (double) (b.burst - b.door) : 0;
                Vec3 up = at.add((p.getRandom().nextDouble() - 0.5) * shake, LIFT * k * (2 - k), (p.getRandom().nextDouble() - 0.5) * shake);
                if (p.held > 0) p.heldAt = up;                           // held (the dev command): his hold takes him there
                p.setPos(up);
            }
            if (t == b.burst) {
                Vec3 mid = at.add(0, LIFT + 1.6, 0);
                p.effects().add(MoveId.THRONEBREAKER, 2, at, at.add(0, 44, 0), 6.5F, 50, 7200);
                p.effects().add(MoveId.HEAVENBREAKER_RUSH, 2, at.add(0, 0.05, 0), at.add(0, 0.06, 0), 24F, 60, 3000);
                p.effects().add(MoveId.IMPERIAL_HALO_BARRAGE, 2, mid, mid.add(0, 1, 0), 6F, 20, 980);
            }
            if (t == b.gone) p.setInvisible(true);
            p.effects().tick();
        }, () -> p.effects().clear());
        s.setSubject(p);
    }
}
