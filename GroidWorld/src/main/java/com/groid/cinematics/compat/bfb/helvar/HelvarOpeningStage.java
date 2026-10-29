package com.groid.cinematics.compat.bfb.helvar;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.scene.Staged;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The real mobs of the opening's fighting parts ({@link HelvarOpening}), spawned where the part is run and fought for the camera
 * ({@link Staged}: heroes take no harm, his host falls to the first blow, nothing drops). Times are song ticks.
 * <ul>
 * <li><b>nether / overworld</b>: a column of his host formed up behind the stage, marching across it on the drums; a soul rider charging past;
 * on the last bar they halt and raise their shields.</li>
 * <li><b>a player's introduction</b>: six of his host ({@link HelvarOpeningMoves}) closing on an unseen stand-in that goes where the player
 * (a client actor) goes, swinging at it; each of the player's blows fells its own.</li>
 * <li><b>paladin / enforcer</b>: the boss in his own place, his host coming at him in waves, every one of them aggroed onto him and he onto them:
 * his own moves, theirs; later a stand-in where a player duels him.</li>
 * <li><b>hall</b>: his guard standing: a charred knight and a mutant soul knight, his host down the aisle.</li>
 * </ul>
 */
final class HelvarOpeningStage {
    private final ServerLevel level;
    private final HelvarOpening.Part part;
    private final Vec3 a, front, right;
    private final float yaw;
    private final List<Mob> cast = new ArrayList<>();
    private final Map<String, Mob> named = new HashMap<>();
    private final RandomSource rnd = RandomSource.create(0x0FE1L);

    static final String LEGIONARY = "groidcinematics:kept_legionary", ARCHER = "groidcinematics:kept_archer", STANDARD = "groidcinematics:standard_bearer",
            DRUMMER = "groidcinematics:dirge_drummer", CAVALIER = "groidcinematics:kept_cavalier", CHARRED = "groidcinematics:charred_knight",
            MUTANT = "groidcinematics:mutant_soul_knight", ZOMBIE = "groidcinematics:soul_zombie", SOUL_KNIGHT = "block_factorys_bosses:soul_knight_wither_skeleton",
            WITHER = "minecraft:wither_skeleton", RIDER = "groidcinematics:soul_rider", PALADIN = "legendary_monsters:posessed_paladin",
            ENFORCER = "hadean_breathe:hadean_enforcer", STAND_IN = "minecraft:villager";

    HelvarOpeningStage(ServerLevel level, HelvarOpening.Part part, Vec3 anchor, float yaw) {
        this.level = level;
        this.part = part;
        this.a = anchor;
        this.yaw = yaw;
        this.front = Vec3.directionFromRotation(0, yaw);
        this.right = new Vec3(-front.z, 0, front.x);
    }

    private Vec3 at(double f, double r) {
        return a.add(front.scale(f)).add(right.scale(r));
    }

    /** Standing ground near {@code p}: a solid block (not lava) with two free blocks over it, within a few blocks up or down; null if none. */
    @Nullable
    private Vec3 ground(Vec3 p) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        int x = (int) Math.floor(p.x), z = (int) Math.floor(p.z), y0 = (int) Math.floor(p.y);
        for (int dy = 0; dy <= 8; dy++) {
            for (int y : new int[]{y0 + dy, y0 - dy}) {
                q.set(x, y - 1, z);
                var below = level.getBlockState(q);
                if (below.getCollisionShape(level, q).isEmpty() || !below.getFluidState().isEmpty()) continue;
                q.set(x, y, z);
                var at = level.getBlockState(q);
                q.set(x, y + 1, z);
                var over = level.getBlockState(q);
                if (at.getCollisionShape(level, q.below()).isEmpty() && at.getFluidState().isEmpty() && over.getCollisionShape(level, q).isEmpty())
                    return new Vec3(p.x, y, p.z);
            }
        }
        return null;
    }

    @Nullable
    private Mob spawn(String type, String name, String role, Vec3 p, float facing) {
        Vec3 g = ground(p);
        // the hero and the stand-in stand where they are put; one of the host with no ground under it (lava, a drop) is left out
        if (g == null) {
            if (!Staged.HERO.equals(role) && !Staged.PROP.equals(role)) return null;
            g = p;
        }
        Mob m = Staged.spawn(level, type, name, role, g, facing);
        if (m == null && !type.equals(WITHER) && !Staged.HERO.equals(role) && !type.equals(STAND_IN)) m = Staged.spawn(level, WITHER, name, role, g, facing);
        if (m == null) return null;
        cast.add(m);
        named.put(name, m);
        return m;
    }

    @Nullable
    private Mob get(String name) {
        Mob m = named.get(name);
        return m == null || m.isRemoved() || !m.isAlive() ? null : m;
    }

    private float yawTo(Vec3 from, Vec3 to) {
        Vec3 d = to.subtract(from);
        return (float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90F;
    }

    void tick(int t) {
        float s = part.song(t);
        // no outlines: the host's own systems mark some of their kind glowing (elites, bearers); not on film
        if (t % 10 == 0) for (Mob m : cast) {
            if (m.isCurrentlyGlowing()) {
                m.setGlowingTag(false);
                m.removeEffect(net.minecraft.world.effect.MobEffects.GLOWING);
            }
        }
        try {
            switch (part) {
                case NETHER, OVERWORLD -> host(t, s);
                case ZERO, MEX, BLIND, MELVIN -> intro(t, s);
                case PALADIN -> boss(t, s, PALADIN, "paladin", new int[]{1027, 1068, 1110, 1150, 1192, 1234, 1276}, HelvarOpening.P_DUEL, 1365);
                case ENFORCER -> boss(t, s, ENFORCER, "enforcer", new int[]{1027, 1062, 1100, 1140, 1182, 1226, 1270}, HelvarOpening.E_DUEL, 1436);
                case HALL -> hall(t);
                default -> {
                }
            }
        } catch (Throwable e) {
            GroidCinematics.LOG.error("[cine] opening stage {} failed at {}", part, t, e);
        }
    }

    void end() {
        for (Mob m : cast) if (!m.isRemoved()) m.discard();
        cast.clear();
        named.clear();
    }

    // ------------------------------------------------------------------ his host on the march

    private void host(int t, float s) {
        boolean nether = part == HelvarOpening.Part.NETHER;
        if (t == 2) {
            int i = 0;
            for (int row = 0; row < 9; row++) {
                for (int lane = -3; lane <= 3; lane++, i++) {
                    double f = -14 - row * 3.0, r = lane * 2.4 + (row % 2) * 0.6;
                    String type;
                    String name = "host" + i;
                    if (row == 0 && lane == 0) {
                        type = LEGIONARY;
                        name = "lead";
                    } else if (row == 2 && Math.abs(lane) == 2) {
                        type = DRUMMER;
                        if (lane == 2) name = "drummer";
                    } else if (row % 3 == 1 && lane == 0) {
                        type = STANDARD;
                        if (row == 1) name = "bearer";
                    } else if (row == 4 && lane == 1) {
                        type = MUTANT;
                        name = "mutant";
                    } else if (Math.abs(lane) == 3 && row % 2 == 0) {
                        type = CAVALIER;
                        if (row == 2 && lane == 3) name = "cavalier";
                    } else if (row == 5) {
                        type = ARCHER;
                        if (lane == 0) name = "archer";
                    } else {
                        float p = rnd.nextFloat();
                        type = p < 0.5F ? LEGIONARY : p < 0.72F ? CHARRED : nether ? (p < 0.86F ? WITHER : SOUL_KNIGHT) : ZOMBIE;
                        if (row == 1 && lane == -1) {
                            type = CHARRED;
                            name = "charred";
                        }
                    }
                    Mob m = spawn(type, name, Staged.FOE, at(f, r), yaw);
                    if (m != null) m.setNoAi(true);
                }
            }
            // the soul rider, off to the right flank, to charge past the column
            Mob rider = spawn(RIDER, "rider", Staged.FOE, at(-6, 14), yaw);
            if (rider != null) rider.setNoAi(true);
        }
        float march0 = HelvarOpening.DRUMS, halt = HelvarOpening.beat(31.6F);
        if (s >= march0 && s < march0 + 1) for (Mob m : cast) m.setNoAi(false);
        if (s >= march0 && s < halt && t % 20 == 0) {
            for (Mob m : cast) {
                if (m.isRemoved() || "rider".equals(name(m))) continue;
                m.setTarget(null);
                Vec3 to = m.position().add(front.scale(40));
                m.getNavigation().moveTo(to.x, to.y, to.z, 0.8);
            }
        }
        // the rider's charge, on the beats of its shot
        Mob rider = get("rider");
        if (rider != null && s >= HelvarOpening.beat(9) - 6 && t % 10 == 0) {
            Vec3 to = rider.position().add(front.scale(30));
            rider.getNavigation().moveTo(to.x, to.y, to.z, 1.6);
        }
        if (s >= halt && s < halt + 1) {
            for (Mob m : cast) {
                m.getNavigation().stop();
                if (m instanceof com.groid.cinematics.helvar.army.HostEntities.Acts acts) acts.act("raise_shield");
            }
        }
    }

    private static String name(Mob m) {
        var n = m.getCustomName();
        return n == null ? "" : n.getString().startsWith(Staged.NAME) ? n.getString().substring(Staged.NAME.length()) : "";
    }

    // ------------------------------------------------------------------ a player's introduction

    private void intro(int t, float s) {
        float u = s - part.from;
        var plan = HelvarOpeningMoves.plan(Math.max(0, part.player()));
        double[] at = HelvarOpeningMoves.place(plan, u);
        Vec3 p = HelvarOpeningMoves.at(a, front, at[0], at[1]);
        if (t == 2) {
            Mob in = spawn(STAND_IN, "hidden", Staged.PROP, p, yaw + 180);
            if (in != null) in.setInvisible(true);
            var foes = plan.foes();
            for (int i = 0; i < foes.length; i++) {
                Vec3 q = HelvarOpeningMoves.at(a, front, foes[i].ahead(), foes[i].side());
                Mob m = spawn(foes[i].type(), "foe" + i, Staged.FOE, q, yawTo(q, p));
                // no ground there (water, a drop): on the stage's own level, so the player always has their foes
                if (m == null) m = Staged.spawn(level, foes[i].type(), "foe" + i, Staged.FOE, new Vec3(q.x, a.y, q.z), yawTo(q, p));
                if (m == null) continue;
                if (!cast.contains(m)) {
                    cast.add(m);
                    named.put("foe" + i, m);
                }
                m.setNoAi(true);
            }
            GroidCinematics.LOG.info("[cine] opening {}: {} of {} foes on stage", part, cast.size() - 1, foes.length);
        }
        Mob in = get("hidden");
        // the stand-in goes where the player goes (the foes swing at the player, not at an empty spot)
        if (in != null) {
            Vec3 g = ground(p);
            in.teleportTo(p.x, g != null ? g.y : in.getY(), p.z);
        }
        if (u >= HelvarOpeningMoves.RELEASE && in != null) {
            for (int i = 0; i < plan.foes().length; i++) {
                Mob m = get("foe" + i);
                if (m == null) continue;
                if (m.isNoAi()) m.setNoAi(false);
                if (m.getTarget() != in) m.setTarget(in);
            }
        }
        // each blow fells its foes as it lands
        for (var mv : plan.moves()) if (Math.abs(u - mv.hit()) < 0.5F) strike(p, mv.foes(), in, mv.lift());
    }

    private void strike(Vec3 from, int[] who, @Nullable LivingEntity by, double up) {
        for (int i : who) {
            Mob m = get("foe" + i);
            if (m == null) continue;
            Vec3 away = m.position().subtract(from).multiply(1, 0, 1).normalize();
            var src = by != null ? level.damageSources().mobAttack(by) : level.damageSources().generic();
            m.hurt(src, 1000);
            // a blow taken on a shield, or turned by its own armour: it falls all the same, as the choreography has it
            if (m.isAlive()) {
                com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(0));
                m.die(src);
            }
            m.setDeltaMovement(away.x * 0.9, up, away.z * 0.9);
            m.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ the Paladin's and the Enforcer's last stands

    /**
     * The boss at the anchor, aggroed on his host's waves (song ticks {@code waves}, the first already on him when the picture starts); from
     * {@code duel} a stand-in two blocks in front of him (the player who comes for him) is his target, the host that is left gone, until
     * {@code gone} (his end is an actor's). The fight never stops before the duel: the camera always has him.
     */
    private void boss(int t, float s, String type, String name, int[] waves, int duel, int gone) {
        if (t == 2) {
            Mob b = spawn(type, name, Staged.HERO, a, yaw);
            if (b != null) {
                if (ModList.get().isLoaded("legendary_monsters")) PaladinReady.ready(b);
                if (ModList.get().isLoaded("hadean_breathe")) EnforcerReady.ready(b);
                b.setPersistenceRequired();
            }
        }
        Mob b = get(name);
        if (b == null) return;
        for (int w = 0; w < waves.length; w++) {
            int at = waves[w] - (w == 0 ? 70 : 30);
            if ((int) s != at) continue;
            int n = w == 2 ? 7 : 5;
            String[] mix = {LEGIONARY, CHARRED, ZOMBIE, SOUL_KNIGHT, LEGIONARY, CHARRED, WITHER};
            for (int i = 0; i < n; i++) {
                double th = Math.toRadians(-70 + 140.0 * i / Math.max(1, n - 1) + (w % 2) * 12);
                double d = 6.5 + rnd.nextDouble() * 2.5;
                Vec3 q = a.add(front.scale(Math.cos(th) * d)).add(right.scale(Math.sin(th) * d));
                spawn(mix[(i + w) % mix.length], "w" + w + "_" + i, Staged.FOE, q, yawTo(q, a));
            }
        }
        // every one of them on him, and he on the nearest of them; at rest between the waves and the duel
        boolean duelling = s >= duel && s < gone;
        if (duelling && get("hidden") == null && (int) s == duel) {
            Mob in = spawn(STAND_IN, "hidden", Staged.PROP, a.add(front.scale(2.4)), yaw + 180);
            if (in != null) in.setInvisible(true);
        }
        Mob in = get("hidden");
        LivingEntity nearest = null;
        double nd = Double.MAX_VALUE;
        for (Mob m : cast) {
            if (m == b || m == in || !m.isAlive() || !Staged.FOE.equals(Staged.role(m))) continue;
            if (m.getTarget() != b) m.setTarget(b);
            double d = m.distanceToSqr(b);
            if (d < nd) {
                nd = d;
                nearest = m;
            }
        }
        if ((int) s == duel) for (Mob m : new ArrayList<>(cast)) if (Staged.FOE.equals(Staged.role(m)) && m.isAlive()) m.discard();
        if (duelling && in != null) {
            if (b.getTarget() != in) b.setTarget(in);
        } else if (s < duel && nearest != null) {
            if (b.getTarget() != nearest) b.setTarget(nearest);
        }
        if (t % 40 == 0 && ModList.get().isLoaded("legendary_monsters") && PALADIN.equals(type)) GroidCinematics.LOG.info("[cine] opening paladin: {}", PaladinReady.state(b));
        // he stays on his ground
        if (b.position().distanceToSqr(a) > 9 * 9 && t % 20 == 0) b.getNavigation().moveTo(a.x, a.y, a.z, 1.0);
    }

    // ------------------------------------------------------------------ his hall

    private void hall(int t) {
        if (t != 2) return;
        // his guard before the throne: a charred knight and a mutant soul knight
        Vec3 seat = a;
        spawn(CHARRED, "guard_charred", Staged.PROP, seat.add(front.scale(7)).add(right.scale(6.5)), yaw);
        spawn(MUTANT, "guard_knight", Staged.PROP, seat.add(front.scale(7)).subtract(right.scale(6.5)), yaw);
        for (int row = 0; row < 6; row++) {
            for (int side = -1; side <= 1; side += 2) {
                spawn(row % 3 == 2 ? STANDARD : LEGIONARY, "aisle" + row + (side < 0 ? "l" : "r"), Staged.PROP,
                        seat.add(front.scale(11 + row * 2.6)).add(right.scale(side * 4.2)), yaw - 90 * side);
            }
        }
    }

    /** The bosses' own setup, each in a class of its own so nothing of their mods loads without them. */
    private static final class PaladinReady {
        static void ready(Mob m) {
            com.groid.cinematics.compat.legendary.paladin.PaladinDirector.stageReady(m);
        }

        static String state(Mob m) {
            return com.groid.cinematics.compat.legendary.paladin.PaladinDirector.stageState(m);
        }
    }

    private static final class EnforcerReady {
        static void ready(Mob m) {
            com.groid.cinematics.compat.hadean.HadeanDirector.stageReady(m);
        }
    }
}
