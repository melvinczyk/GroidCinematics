package com.groid.cinematics.bfb.helvar;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.lore.helvar.army.Units;
import com.groid.cinematics.scene.ActiveScene;
import com.groid.cinematics.scene.SceneManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.unusual.block_factorys_bosses.entity.boss.knight.UnderworldKnightEntity;
import net.unusual.block_factorys_bosses.init.BossesRiseEntities;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The War Tableau ({@code /groidcine helvar tableau}): a still life for panoramas. Where the player stands and looks, {@link #DIST} blocks
 * off, Helvar sits on his throne (a dais of black stone, the throne drawn by the scene) over the whole of his host: ranks lining the
 * aisle to the dais, his Charred guard ringing it, bearers and banners everywhere, and, all round the viewer, the rest of the host
 * at war with iron golems (the last defenders of some village). Everything is built from what already exists: his host's own units
 * ({@link Units}), vanilla blocks, the scene's own throne and fog. Nothing here is part of the game: it is built when asked and
 * cleared when the scene ends ({@code .. tableau clear}).
 */
public final class HelvarTableau {
    /** Marks everything this made (mobs); removed with the scene. */
    static final String MOB_TAG = "GroidTableau";
    /** How far the throne is from whoever runs it (blocks). */
    private static final double DIST = 30;
    /** The dressed ground reaches this far from the throne. */
    private static final int REACH = 62;
    /** The hall that closes the field in, in the scene's frame: out from the throne ({@code fw}) and across ({@code rt}, half width), wall height at the sides and at the middle of the vault. */
    private static final int HALL_BACK = -17, HALL_FRONT = 52, HALL_HALF = 22, WALL_H = 18, VAULT_H = 6;
    /** Pillars (and, between them, windows and banners) down each side wall: this far apart, the first this far from the back wall. */
    private static final double BAY = 9, BAY0 = HALL_BACK + 6;
    /** A stand-in host id for units made here (none of them is a live host's, so they are not tracked by the real one). */
    private static final UUID HOST = new UUID(0x7461626C6561L, 1);

    /**
     * Block Factory's seated pose (his {@code intro_animation} held at its start) is made for the throne of his own arena, which stands behind
     * and above where he is: his body is drawn this far from his feet, in his own frame (measured: hips are 20.4 behind, 7.6 up, 0.83 right of
     * them). So he is put that far in front of and below the seat, and his body is where he sits.
     */
    private static final double BODY_BACK = 20.4, BODY_UP = 7.63, BODY_RIGHT = 0.83;
    /** The seat of the drawn throne ({@code HelvarFx.throne}, scale 1.6): its middle, 0.8 in front of the throne's anchor, and where his hips rest. */
    private static final double SEAT_FRONT = 0.8, SEAT_UP = 3.9;

    private HelvarTableau() {}

    /** Where his feet go so that, seated, his body is on the throne. */
    private static Vec3 feet(Vec3 a, Vec3 front) {
        Vec3 right = new Vec3(-front.z, 0, front.x);
        return a.add(front.scale(SEAT_FRONT + BODY_BACK)).subtract(right.scale(BODY_RIGHT)).add(0, SEAT_UP - BODY_UP, 0);
    }

    /** Everything one tableau is made of, so it can be run and removed as one. */
    private static final class Set {
        final ServerLevel level;
        final List<Mob> all = new ArrayList<>();
        final Vec3 a, f, r;
        final double groundY;

        Set(ServerLevel level, Vec3 a, Vec3 f) {
            this.level = level;
            this.a = a;
            this.f = f;
            this.r = new Vec3(-f.z, 0, f.x);
            this.groundY = a.y;
        }

        /** The point {@code f} blocks out from the throne towards the viewer and {@code r} to his right (the scene's own frame). */
        Vec3 w(double fw, double rt) {
            return a.add(f.scale(fw)).add(r.scale(rt));
        }
    }

    private static float yawOf(Vec3 d) {
        return (float) Math.toDegrees(Math.atan2(-d.x, d.z));
    }

    /** The first free block above the ground at {@code x, z} (as it is now). */
    private static int top(ServerLevel level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z));
    }

    static int play(CommandSourceStack src) {
        ServerLevel level = src.getLevel();
        for (ActiveScene s : SceneManager.active()) {
            if (s.key.equals(HelvarBeats.TABLEAU)) {
                src.sendFailure(Component.literal("The tableau is already up (/groidcine helvar tableau clear)."));
                return 0;
            }
        }
        Vec3 from = src.getPosition();
        float look = src.getRotation().y;
        Vec3 ahead = Vec3.directionFromRotation(0, look);
        double x = Mth.floor(from.x + ahead.x * DIST) + 0.5, z = Mth.floor(from.z + ahead.z * DIST) + 0.5;
        if (!level.hasChunkAt(BlockPos.containing(x, from.y, z))) {
            src.sendFailure(Component.literal("The ground ahead is not loaded."));
            return 0;
        }
        Vec3 front = ahead.scale(-1);                       // from the throne back to the viewer
        int g0 = top(level, x, z);
        Set st = new Set(level, new Vec3(x, g0 + 3, z), front);
        long t0 = System.currentTimeMillis();
        dress(st, g0);
        dais(st, g0);
        // the viewer (a spectator): in front of him, up where his eyes are, over the ranks
        Entity viewer = src.getEntity();
        if (viewer instanceof net.minecraft.server.level.ServerPlayer sp) sp.teleportTo(level, from.x, st.a.y + 7, from.z, look, 0);
        else if (viewer != null) viewer.teleportTo(from.x, st.a.y + 7, from.z);
        GroidCinematics.LOG.info("[cine] tableau: ground dressed in {} ms", System.currentTimeMillis() - t0);
        Vec3 feet = feet(st.a, front);
        UnderworldKnightEntity h = helvar(st, feet, yawOf(front));
        if (h == null) {
            src.sendFailure(Component.literal("Helvar could not be made."));
            return 0;
        }
        muster(st);
        hall(st, g0);                                        // last: it would hide the ground from the heightmap
        lava(st, g0);
        Vec3 at = st.a;
        float yaw = yawOf(front);
        ActiveScene scene = SceneManager.start(level, HelvarBeats.TABLEAU, at, yaw, HelvarBeats.TABLEAU_HOLD, (s, t) -> {
            if (!h.isAlive() || h.isRemoved()) {
                s.stop();
                return;
            }
            HelvarDirector.park(h, "intro", -100000);
            h.setDeltaMovement(Vec3.ZERO);
            h.setPos(feet.x, feet.y, feet.z);
            HelvarDirector.face(h, yaw);
            ServerBossEvent bar = HelvarDirector.bossEvent(h);
            if (bar != null) bar.setVisible(false);
        }, () -> remove(level));
        scene.setSubject((Entity) h);
        GroidCinematics.LOG.info("[cine] tableau: Helvar at {}, {} units", at, st.all.size());
        src.sendSuccess(() -> Component.literal("Tableau: " + st.all.size() + " units, throne at " + at.toString()), true);
        return 1;
    }

    static int clear(CommandSourceStack src) {
        for (ActiveScene s : SceneManager.active()) if (s.key.equals(HelvarBeats.TABLEAU)) s.stop();
        int n = remove(src.getLevel());
        src.sendSuccess(() -> Component.literal("Tableau: " + n + " removed"), true);
        return 1;
    }

    private static int remove(ServerLevel level) {
        int n = 0;
        List<Entity> all = new ArrayList<>();
        level.getAllEntities().forEach(all::add);
        for (Entity e : all) {
            if (e.getPersistentData().getBoolean(MOB_TAG) || e.getPersistentData().getBoolean(HelvarVillain.TAG)) {
                e.discard();
                n++;
            }
        }
        return n;
    }

    // ------------------------------------------------------------------ the ground

    /** Nether ground in patches (a patch is a few blocks across): netherrack, blackstone, basalt and soul soil, a little magma. */
    private static BlockState pick(int x, int z, RandomSource rnd) {
        int cell = Math.floorDiv(x, 5) * 73856093 ^ Math.floorDiv(z, 5) * 19349663;
        int n = Math.floorMod(cell * 0x9E3779B1 >>> 7, 100);
        if (rnd.nextInt(4) == 0) n = rnd.nextInt(100);             // a little noise inside each patch
        if (n < 40) return Blocks.NETHERRACK.defaultBlockState();
        if (n < 62) return Blocks.BLACKSTONE.defaultBlockState();
        if (n < 78) return Blocks.SOUL_SOIL.defaultBlockState();
        if (n < 94) return Blocks.BASALT.defaultBlockState();
        return Blocks.NETHERRACK.defaultBlockState();
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState s) {
        level.setBlock(new BlockPos(x, y, z), s, Block.UPDATE_CLIENTS);
    }

    /** The floor of the cavern: Nether ground, a few soul fires, and soul lanterns lining the way to the throne. */
    private static void dress(Set st, int g0) {
        ServerLevel level = st.level;
        RandomSource rnd = RandomSource.create(20261009L);
        int cx = Mth.floor(st.a.x), cz = Mth.floor(st.a.z);
        for (int dx = -REACH; dx <= REACH; dx++) {
            for (int dz = -REACH; dz <= REACH; dz++) {
                if (dx * dx + dz * dz > REACH * REACH) continue;
                int x = cx + dx, z = cz + dz;
                if (!level.hasChunkAt(new BlockPos(x, g0, z))) continue;
                int y = top(level, x, z) - 1;
                BlockState ground = pick(x, z, rnd);
                set(level, x, y, z, ground);
                if (ground.is(Blocks.SOUL_SOIL) && rnd.nextInt(160) == 0) set(level, x, y + 1, z, Blocks.SOUL_FIRE.defaultBlockState());
            }
        }
        for (double fw = 8; fw <= 52; fw += 11) {
            for (int side : new int[]{-1, 1}) {
                Vec3 p = st.w(fw, side * 14.5);
                int px = Mth.floor(p.x), pz = Mth.floor(p.z);
                if (!level.hasChunkAt(new BlockPos(px, g0, pz))) continue;
                int base = top(level, px, pz);
                for (int y = 0; y < 3; y++) set(level, px, base + y, pz, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
                set(level, px, base + 3, pz, Blocks.SOUL_LANTERN.defaultBlockState());
            }
        }
    }

    /** A few real pools of lava in the corners of the hall, the only red in the dark. */
    private static void lava(Set st, int g0) {
        double[][] pools = {{-11, -18}, {-11, 18}, {47, -18}, {47, 18}};
        for (double[] p : pools) {
            Vec3 c = st.w(p[0], p[1]);
            for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
                if (dx * dx + dz * dz > 10) continue;
                int x = Mth.floor(c.x) + dx, z = Mth.floor(c.z) + dz;
                if (!st.level.hasChunkAt(new BlockPos(x, g0, z))) continue;
                int y = top(st.level, x, z) - 1;
                set(st.level, x, y - 1, z, Blocks.BLACKSTONE.defaultBlockState());
                set(st.level, x, y, z, Blocks.LAVA.defaultBlockState());
            }
        }
    }

    /** The throne hall: walls with windows, a barrel-vaulted roof ribbed over each pillar, and a row of pillars down each side: a room in a castle, no sky, no open ground. */
    private static void hall(Set st, int g0) {
        ServerLevel level = st.level;
        RandomSource rnd = RandomSource.create(1009L);
        int cx = Mth.floor(st.a.x), cz = Mth.floor(st.a.z);
        int reach = 62;
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                double fw = dx * st.f.x + dz * st.f.z, rt = dx * st.r.x + dz * st.r.z;
                double ar = Math.abs(rt);
                if (ar > HALL_HALF + 3 || fw < HALL_BACK - 3 || fw > HALL_FRONT + 3) continue;
                int x = cx + dx, z = cz + dz;
                if (!level.hasChunkAt(new BlockPos(x, g0, z))) continue;
                double u = Math.min(ar, HALL_HALF) / HALL_HALF;
                int roof = g0 + WALL_H + (int) Math.round(VAULT_H * (1 - u * u));
                boolean wall = ar > HALL_HALF || fw < HALL_BACK || fw > HALL_FRONT;
                double bay = fw >= BAY0 && fw <= HALL_FRONT - 4 ? ((fw - BAY0) % BAY + BAY) % BAY : -1;
                boolean rib = !wall && bay >= 0 && bay < 1.5;                    // the arch over each pillar
                boolean window = ar > HALL_HALF && ar <= HALL_HALF + 3 && bay >= 3 && bay <= 6;
                int lo = wall ? Math.min(top(level, x, z), g0) - 1 : roof - (rib ? 2 : 0);
                for (int y = lo; y <= roof + 1; y++) {
                    BlockState b;
                    if (window && y >= g0 + 4 && y <= g0 + 12) {
                        b = ar <= HALL_HALF + 1 ? Blocks.BLUE_STAINED_GLASS.defaultBlockState() : Blocks.SEA_LANTERN.defaultBlockState();
                    } else if (wall) {
                        b = (rnd.nextInt(6) == 0 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState();
                    } else if (rib) {
                        b = Blocks.POLISHED_BLACKSTONE.defaultBlockState();
                    } else {
                        b = (rnd.nextInt(5) == 0 ? Blocks.CRACKED_NETHER_BRICKS : Blocks.NETHER_BRICKS).defaultBlockState();
                    }
                    set(level, x, y, z, b);
                }
            }
        }
        // pillars down both sides, carrying the roof
        for (double fw = BAY0; fw <= HALL_FRONT - 4; fw += BAY) {
            for (int side : new int[]{-1, 1}) {
                Vec3 c = st.w(fw, side * (HALL_HALF - 1.5));
                for (int dx = 0; dx < 2; dx++) for (int dz = 0; dz < 2; dz++) {
                    int x = Mth.floor(c.x) + dx, z = Mth.floor(c.z) + dz;
                    int ceil = g0 + WALL_H + 2;
                    for (int y = top(level, x, z); y < ceil; y++) {
                        set(level, x, y, z, y % 6 == 5 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                    }
                }
            }
        }
    }

    /** His dais: three tiers of black stone, the throne's own rise (the scene draws the throne on it). */
    private static void dais(Set st, int g0) {
        ServerLevel level = st.level;
        int cx = Mth.floor(st.a.x), cz = Mth.floor(st.a.z);
        int[] radius = {14, 11, 8};
        for (int tier = 0; tier < 3; tier++) {
            int r = radius[tier];
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d > r + 0.3) continue;
                    BlockState s = d > r - 1.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState()
                            : ((dx + dz) & 1) == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
                    // fill the whole column up to the tier, so nothing is hollow
                    for (int y = g0 - 3; y <= g0 + tier; y++) set(level, cx + dx, y, cz + dz, y == g0 + tier ? s : Blocks.POLISHED_BLACKSTONE.defaultBlockState());
                }
            }
        }
        // a ring of soul fire on the lowest tier's edge
        for (int i = 0; i < 28; i++) {
            double ang = i * Math.PI * 2 / 28;
            {
                int fx = cx + (int) Math.round(Math.cos(ang) * 13), fz = cz + (int) Math.round(Math.sin(ang) * 13);
                set(level, fx, g0, fz, Blocks.SOUL_SOIL.defaultBlockState());
                set(level, fx, g0 + 1, fz, Blocks.SOUL_FIRE.defaultBlockState());
            }
        }
    }

    // ------------------------------------------------------------------ the host

    private static UnderworldKnightEntity helvar(Set st, Vec3 feet, float yaw) {
        UnderworldKnightEntity h = BossesRiseEntities.UNDERWORLD_KNIGHT.get().create(st.level);
        if (h == null) return null;
        h.getPersistentData().putBoolean(HelvarVillain.TAG, true);
        h.moveTo(feet.x, feet.y, feet.z, yaw, 0);
        h.setNoAi(true);
        h.setInvulnerable(true);
        h.setSilent(true);
        h.setNoGravity(true);
        h.setPersistenceRequired();
        h.getEntityData().set(UnderworldKnightEntity.DATA_CINEMATIC, true);
        h.setBossPhase(-1);
        HelvarDirector.park(h, "intro", -100000);
        HelvarDirector.face(h, yaw);
        st.level.addFreshEntity(h);
        return h;
    }

    /** One unit of {@code kind} standing at {@code p} (its feet on the ground there unless {@code y} is given), facing {@code yaw}. */
    private static Mob spawn(Set st, String kind, Vec3 p, float yaw, boolean still) {
        double y = p.y > 0 ? p.y : top(st.level, p.x, p.z);
        Mob m = Units.unit(st.level, kind, BlockPos.containing(p.x, y, p.z), HOST);
        if (m == null) return null;
        m.getPersistentData().remove(Units.HOST);               // not a live host's: kept, not culled
        m.getPersistentData().putBoolean(MOB_TAG, true);
        m.moveTo(p.x, y, p.z, yaw, 0);
        m.yBodyRot = yaw;
        m.yHeadRot = yaw;
        if (still) {
            m.setNoAi(true);
            m.setInvulnerable(true);
        }
        m.setPersistenceRequired();
        st.level.addFreshEntity(m);
        st.all.add(m);
        return m;
    }

    private static Vec3 ring(Set st, double deg, double radius) {
        // 0° is straight at the viewer, positive towards his right
        Vec3 d = st.f.scale(Math.cos(Math.toRadians(deg))).add(st.r.scale(Math.sin(Math.toRadians(deg))));
        return st.a.add(d.scale(radius));
    }

    private static Vec3 flat(Vec3 v) {
        return new Vec3(v.x, 0, v.z).normalize();
    }

    /** A point at {@code deg} (0: straight out towards the viewer, positive to his right) and {@code radius} from the throne. */
    private static Vec3 at(Set st, double deg, double radius) {
        return ring(st, deg, radius);
    }

    /** All of it: the guard on the dais, the host drawn up in ranks before him, the banners, the bearers. None of it moves. */
    private static void muster(Set st) {
        RandomSource rnd = RandomSource.create(7461L);
        Vec3 down = st.f;                                        // looking out from the throne
        // the guard on the dais: his Charred knights and revenants, ringed round the throne, looking out
        for (int k = 0; k < 11; k++) {
            double deg = -100 + k * 20;
            if (Math.abs(deg) < 14) deg += deg < 0 ? -12 : 12;
            Vec3 p = ring(st, deg, 9.8);
            p = new Vec3(p.x, top(st.level, p.x, p.z), p.z);
            spawn(st, k % 3 == 2 ? "revenant" : "charred", p, yawOf(flat(p.subtract(st.a))), true);
        }
        // his bearers, drummers, binders and clerks about the foot of the dais
        for (int side : new int[]{-1, 1}) {
            spawn(st, "standard", st.w(12.5, side * 11.5), yawOf(down), true);
            spawn(st, "drummer", st.w(15, side * 4.5), yawOf(down), true);
            spawn(st, "binder", st.w(9.5, side * 6.2), yawOf(down), true);
            spawn(st, "clerk", st.w(3.2, side * 5.2), yawOf(st.r.scale(-side).add(down.scale(0.6))), true);
        }
        // the ranks: arcs round the throne, each unit turned to him; the aisle to the dais left open
        String[][] arcs = {
                {"legionary"},
                {"archer", "legionary"},
                {"charred", "legionary", "legionary", "revenant"},
                {"legionary", "zombie", "legionary"},
                {"cav"},
                {"zombie", "ossuary"},
                {"ossuary", "zombie", "zombie", "mutant"}};
        int arc = 0;
        for (double d = 17; d <= 45; d += 4.5, arc++) {
            double span = Math.min(60, Math.toDegrees(Math.asin(Math.min(1.0, (HALL_HALF - 5) / d)))), step = Math.toDegrees(3.8 / d);
            int n = 0;
            for (double deg = -span; deg <= span; deg += step, n++) {
                if (Math.abs(Math.sin(Math.toRadians(deg)) * d) < 4.5) continue;            // the aisle
                double j = (rnd.nextDouble() - 0.5) * 0.8;
                Vec3 p = at(st, deg + j, d + (rnd.nextDouble() - 0.5) * 1.2);
                String[] kinds = arcs[arc];
                spawn(st, kinds[n % kinds.length], p, yawOf(flat(st.a.subtract(p))), true);
            }
        }
        for (int side : new int[]{-1, 1}) {
            Vec3 p = at(st, side * 40, 30), q = at(st, side * 38, 24);
            spawn(st, "beast", p, yawOf(flat(st.a.subtract(p))), true);
            spawn(st, "beast", q, yawOf(flat(st.a.subtract(q))), true);
        }
        // the banners: down both walls between the pillars, and a ring behind the dais
        for (double fw = BAY0 + BAY / 2; fw <= HALL_FRONT - 4; fw += BAY) {
            for (int side : new int[]{-1, 1}) spawn(st, "banner", st.w(fw, side * (HALL_HALF - 4)), yawOf(st.r.scale(-side)), true);
        }
        for (int k = 0; k < 10; k++) {
            Vec3 p = ring(st, -125 + k * (250.0 / 9), 12.2);
            spawn(st, "banner", p, yawOf(flat(st.a.subtract(p)).scale(-1).add(down.scale(0.5))), true);
        }
    }
}
