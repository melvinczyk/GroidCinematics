package com.groid.cinematics.memory.delve;

import com.groid.cinematics.memory.MemoryRealm;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Live dangers in a fight room, all telegraphed first and all hurting the delve's mobs as well as the player (so the room is a weapon for whoever is clever):
 * floor traps that light up then strike, a sweeping beam to jump, lanes of fire across the room, a quadrant of the floor that ignites, crumbling planks.
 * Blocks they swap are put back in {@link #end}.
 */
abstract class Hazard {
    /** What a theme's dangers look like and do. */
    enum Kind {
        SPIKE(ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT), FIRE(ParticleTypes.SMALL_FLAME, ParticleTypes.FLAME), FROST(ParticleTypes.SNOWFLAKE, ParticleTypes.CLOUD),
        SURGE(ParticleTypes.BUBBLE, ParticleTypes.SPLASH);

        final ParticleOptions warn, strike;

        Kind(ParticleOptions warn, ParticleOptions strike) {
            this.warn = warn;
            this.strike = strike;
        }

        void apply(LivingEntity e) {
            switch (this) {
                case FIRE -> e.setSecondsOnFire(3);
                case FROST -> e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                case SURGE -> {
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.8, 0));
                    e.hurtMarked = true;
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
                }
                default -> { }
            }
        }
    }

    /** What a hazard needs each tick. */
    static final class Ctx {
        final ServerLevel lv;
        final Room room;
        final Kind kind;
        final int depth;
        final RandomSource r;
        int age;

        Ctx(ServerLevel lv, Room room, Kind kind, int depth, RandomSource r) {
            this.lv = lv;
            this.room = room;
            this.kind = kind;
            this.depth = depth;
            this.r = r;
        }

        float dmg() {
            return 3.5f + depth * 0.3f;
        }

        /** The players and the delve's mobs in {@code b}. */
        List<LivingEntity> victims(AABB b) {
            return lv.getEntitiesOfClass(LivingEntity.class, b, e -> e.isAlive() && (e instanceof ServerPlayer || e.getTags().contains(MemoryRealm.TAG)));
        }

        void hit(LivingEntity e, float mult) {
            e.hurt(lv.damageSources().magic(), dmg() * mult);
            kind.apply(e);
        }

        void particles(ParticleOptions p, double x, double y, double z, int n, double spread) {
            lv.sendParticles(p, x, y, z, n, spread, 0.1, spread, 0.02);
        }

        void sound(BlockPos at, net.minecraft.sounds.SoundEvent s, float vol, float pitch) {
            lv.playSound(null, at, s, SoundSource.HOSTILE, vol, pitch);
        }
    }

    abstract void tick(Ctx c);

    /** Puts back what the hazard changed. */
    void end(Ctx c) { }

    /**
     * The hazards for a room, chosen from what the theme allows and the layout can host; they mark the blueprint (trap tiles, a sweeper's post) so the room is drawn with them.
     * {@code bonus}: elites and guardians get one more.
     */
    static List<Hazard> choose(Theme t, Blueprint bp, int depth, int bonus, RandomSource r) {
        List<Hazard> out = new ArrayList<>();
        if (!bp.crumbleCells().isEmpty()) out.add(new Crumble(bp.crumbleCells()));
        List<String> kinds = new ArrayList<>();
        for (String h : t.hazards()) {
            if (h.equals("trap") && bp.trapSpots.size() < 8) continue;
            if (h.equals("sweeper") && bp.anchors.isEmpty()) continue;
            kinds.add(h);
        }
        Collections.shuffle(kinds, new java.util.Random(r.nextLong()));
        int n = 1 + (depth >= 5 ? 1 : 0) + (depth >= 11 ? 1 : 0) + bonus;
        for (int i = 0; i < Math.min(n, kinds.size()); i++) {
            switch (kinds.get(i)) {
                case "trap" -> out.add(new Tiles(bp, r));
                case "sweeper" -> {
                    int count = bp.layout == Blueprint.Layout.GAUNTLET && bp.anchors.size() >= 2 ? 2 : 1;
                    List<int[]> a = new ArrayList<>(bp.anchors);
                    Collections.shuffle(a, new java.util.Random(r.nextLong()));
                    for (int k = 0; k < count && k < a.size(); k++) out.add(new Sweeper(bp, a.get(k), depth, r));
                }
                case "lane" -> out.add(new Lanes(bp, depth));
                case "pulse" -> out.add(new Pulse(bp));
                default -> { }
            }
        }
        return out;
    }

    // ---- floor traps: tiles that glow, then strike ----

    static final class Tiles extends Hazard {
        private static final int PERIOD = 110, WARN = 30, STRIKE = 4;
        private final int[][] cells;
        private final int[] off;
        private final boolean[] lit;

        Tiles(Blueprint bp, RandomSource r) {
            List<int[]> spots = new ArrayList<>(bp.trapSpots);
            Collections.shuffle(spots, new java.util.Random(r.nextLong()));
            int n = Math.max(6, Math.min(22, spots.size() / 9));
            cells = new int[n][];
            off = new int[n];
            lit = new boolean[n];
            for (int i = 0; i < n; i++) {
                cells[i] = spots.get(i);
                off[i] = r.nextInt(PERIOD);
                bp.mark(cells[i][0], cells[i][1], Blueprint.Mat.TRAP);
            }
        }

        @Override
        void tick(Ctx c) {
            for (int i = 0; i < cells.length; i++) {
                int t = Math.floorMod(c.age + off[i], PERIOD);
                BlockPos p = c.room.floorAt(cells[i][0], cells[i][1]);
                if (t == PERIOD - WARN) {
                    Room.set(c.lv, p, c.room.theme.warn().defaultBlockState());
                    lit[i] = true;
                    c.sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 0.5f, 0.7f);
                }
                if (lit[i] && c.age % 4 == 0) c.particles(c.kind.warn, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, 2, 0.25);
                if (t == PERIOD - STRIKE) {
                    c.particles(c.kind.strike, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 14, 0.3);
                    c.sound(p, SoundEvents.GENERIC_EXPLODE, 0.25f, 1.6f);
                    for (LivingEntity e : c.victims(new AABB(p.getX() - 0.1, p.getY() + 0.9, p.getZ() - 0.1, p.getX() + 1.1, p.getY() + 3.0, p.getZ() + 1.1))) c.hit(e, 1.2f);
                }
                if (t == 0 && lit[i]) {
                    Room.set(c.lv, p, c.room.theme.tile().defaultBlockState());
                    lit[i] = false;
                }
            }
        }

        @Override
        void end(Ctx c) {
            for (int i = 0; i < cells.length; i++)
                if (lit[i]) {
                    Room.set(c.lv, c.room.floorAt(cells[i][0], cells[i][1]), c.room.theme.tile().defaultBlockState());
                    lit[i] = false;
                }
        }
    }

    // ---- a beam that turns around a post: jump it ----

    static final class Sweeper extends Hazard {
        private final int ax, az, arms;
        private final double len, speed;
        private double angle;
        private final Map<UUID, Integer> last = new HashMap<>();

        Sweeper(Blueprint bp, int[] anchor, int depth, RandomSource r) {
            ax = anchor[0];
            az = anchor[1];
            arms = depth >= 11 ? 4 : 2;
            len = bp.layout == Blueprint.Layout.GAUNTLET ? 4 : Math.min(7, bp.half - 3);
            speed = (0.03 + depth * 0.0015) * (r.nextBoolean() ? 1 : -1);
            angle = r.nextDouble() * Math.PI;
            bp.column(ax, az, 3);
        }

        @Override
        void tick(Ctx c) {
            angle += speed;
            BlockPos post = c.room.floorAt(ax, az);
            double cx = post.getX() + 0.5, cz = post.getZ() + 0.5, base = post.getY() + 1.0;
            for (int k = 0; k < arms; k++) {
                double a = angle + k * Math.PI * 2 / arms, dx = Math.cos(a), dz = Math.sin(a);
                if (c.age % 2 == 0) for (double r = 1.5; r <= len; r += 1.0) c.particles(c.kind.warn, cx + dx * r, base + 0.4, cz + dz * r, 1, 0.05);
                AABB box = new AABB(cx - len, base - 0.7, cz - len, cx + len, base + 2.2, cz + len);
                for (LivingEntity e : c.victims(box)) {
                    double px = e.getX() - cx, pz = e.getZ() - cz, along = px * dx + pz * dz;
                    if (along < 0.8 || along > len + 0.4) continue;
                    double side = Math.abs(px * -dz + pz * dx);
                    if (side > 0.9 || e.getY() > base + 0.85 || e.getY() < base - 0.6) continue;
                    if (c.age - last.getOrDefault(e.getUUID(), -100) < 24) continue;
                    last.put(e.getUUID(), c.age);
                    c.hit(e, 1.0f);
                    double sign = Math.signum(px * -dz + pz * dx);
                    e.setDeltaMovement(-dz * sign * 0.9, 0.35, dx * sign * 0.9);
                    e.hurtMarked = true;
                }
            }
        }
    }

    // ---- lanes: a stripe across the room lights up, then everything in it burns ----

    static final class Lanes extends Hazard {
        private static final int PERIOD = 150, WARN = 40;
        private final int count;
        private final int[] pos = new int[2];
        private final boolean[] alongX = new boolean[2];
        private final int base, half;

        Lanes(Blueprint bp, int depth) {
            count = depth >= 9 ? 2 : 1;
            half = bp.half;
            base = bp.minFloor();
        }

        @Override
        void tick(Ctx c) {
            int t = Math.floorMod(c.age, PERIOD);
            if (t == PERIOD - WARN) {
                for (int i = 0; i < count; i++) {
                    alongX[i] = c.r.nextBoolean() ? i == 0 : i != 0;
                    pos[i] = c.r.nextInt(2 * half - 12) - half + 6;
                }
                c.sound(c.room.o, SoundEvents.BELL_BLOCK, 0.6f, 0.6f);
            }
            if (t < PERIOD - WARN) return;
            for (int i = 0; i < count; i++) {
                boolean strike = t == PERIOD - 4;
                if (c.age % 3 != 0 && !strike) continue;
                for (int s = -half; s <= half; s += 2) {
                    int x = alongX[i] ? s : pos[i], z = alongX[i] ? pos[i] : s;
                    if (!c.room.bp.in(x, z) || c.room.bp.f(x, z) == Blueprint.HOLE && !strike) continue;
                    BlockPos p = c.room.o.offset(x, Math.max(c.room.bp.f(x, z), base), z);
                    c.particles(strike ? c.kind.strike : c.kind.warn, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, strike ? 6 : 1, 0.3);
                }
                if (!strike) continue;
                double o = alongX[i] ? c.room.o.getZ() + pos[i] : c.room.o.getX() + pos[i];
                AABB box = alongX[i] ? new AABB(c.room.o.getX() - half, c.room.o.getY() + base, o - 0.5, c.room.o.getX() + half + 1, c.room.o.getY() + base + 8, o + 1.5)
                        : new AABB(o - 0.5, c.room.o.getY() + base, c.room.o.getZ() - half, o + 1.5, c.room.o.getY() + base + 8, c.room.o.getZ() + half + 1);
                c.sound(c.room.o, SoundEvents.GENERIC_EXPLODE, 0.5f, 1.2f);
                for (LivingEntity e : c.victims(box)) c.hit(e, 1.3f);
            }
        }
    }

    // ---- a quadrant of the floor catches: leave it or jump ----

    static final class Pulse extends Hazard {
        private static final int PERIOD = 260, START = 110, ACTIVE = 160, STOP = 225;
        private final List<List<int[]>> quads = new ArrayList<>();
        private int quad = -1;
        private final List<BlockPos> changed = new ArrayList<>();
        private final List<BlockState> was = new ArrayList<>();

        Pulse(Blueprint bp) {
            for (int i = 0; i < 4; i++) quads.add(new ArrayList<>());
            for (int x = -bp.half + 1; x < bp.half; x++)
                for (int z = -bp.half + 1; z < bp.half; z++) {
                    if (!bp.walkable(x, z) || bp.entryPad(x, z) || bp.doorBand(x, z) || bp.m(x, z) == Blueprint.Mat.CRUMBLE || bp.m(x, z) == Blueprint.Mat.BRIDGE) continue;
                    quads.get((x >= 0 ? 1 : 0) + (z >= 0 ? 2 : 0)).add(new int[]{x, z});
                }
        }

        @Override
        void tick(Ctx c) {
            int t = Math.floorMod(c.age, PERIOD);
            if (t == START) {
                quad = c.r.nextInt(4);
                swap(c, true);
                c.sound(c.room.center(), SoundEvents.BELL_BLOCK, 0.8f, 0.5f);
            } else if (t == ACTIVE && quad >= 0) swap(c, false);
            else if (t == STOP && quad >= 0) {
                restore(c);
                quad = -1;
            }
            if (quad < 0) return;
            boolean active = t >= ACTIVE && t < STOP;
            if (c.age % 5 == 0) for (int i = 0; i < 6 && !quads.get(quad).isEmpty(); i++) {
                int[] cell = quads.get(quad).get(c.r.nextInt(quads.get(quad).size()));
                BlockPos p = c.room.floorAt(cell[0], cell[1]);
                c.particles(active ? c.kind.strike : c.kind.warn, p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5, active ? 3 : 1, 0.3);
            }
            if (active && c.age % 10 == 0) {
                for (LivingEntity e : c.victims(c.room.bounds)) {
                    int dx = (int) Math.floor(e.getX()) - c.room.o.getX(), dz = (int) Math.floor(e.getZ()) - c.room.o.getZ();
                    if (!c.room.bp.in(dx, dz) || c.room.bp.f(dx, dz) == Blueprint.HOLE || quadOf(dx, dz) != quad) continue;
                    if (e.getY() > c.room.o.getY() + c.room.bp.f(dx, dz) + 1.6) continue;                     // jumping clears it
                    c.hit(e, 0.5f);
                }
            }
        }

        private static int quadOf(int x, int z) {
            return (x >= 0 ? 1 : 0) + (z >= 0 ? 2 : 0);
        }

        /** Lights the quadrant's floor: in a chequer while it warns, all of it once it burns. */
        private void swap(Ctx c, boolean chequer) {
            restore(c);
            BlockState warn = c.room.theme.warn().defaultBlockState();
            for (int[] cell : quads.get(quad)) {
                if (chequer && ((cell[0] + cell[1]) & 1) != 0) continue;
                BlockPos p = c.room.floorAt(cell[0], cell[1]);
                changed.add(p);
                was.add(c.lv.getBlockState(p));
                Room.set(c.lv, p, warn);
            }
        }

        private void restore(Ctx c) {
            for (int i = 0; i < changed.size(); i++) Room.set(c.lv, changed.get(i), was.get(i));
            changed.clear();
            was.clear();
        }

        @Override
        void end(Ctx c) {
            restore(c);
            quad = -1;
        }
    }

    // ---- planks that give way under you and come back ----

    static final class Crumble extends Hazard {
        private final int[][] cells;
        private final int[] state, timer;
        private final BlockState[][] saved;

        Crumble(List<int[]> list) {
            cells = list.toArray(new int[0][]);
            state = new int[cells.length];
            timer = new int[cells.length];
            saved = new BlockState[cells.length][2];
        }

        @Override
        void tick(Ctx c) {
            for (int i = 0; i < cells.length; i++) {
                BlockPos p = c.room.floorAt(cells[i][0], cells[i][1]);
                if (state[i] == 0) {
                    boolean on = false;
                    for (LivingEntity e : c.victims(new AABB(p.getX(), p.getY() + 0.9, p.getZ(), p.getX() + 1, p.getY() + 1.6, p.getZ() + 1))) on |= e.onGround();
                    if (on) {
                        state[i] = 1;
                        timer[i] = 14;
                        c.sound(p, SoundEvents.STONE_HIT, 0.5f, 0.6f);
                    }
                } else if (state[i] == 1 && --timer[i] <= 0) {
                    saved[i][0] = c.lv.getBlockState(p);
                    saved[i][1] = c.lv.getBlockState(p.below());
                    Room.set(c.lv, p, Blocks.AIR.defaultBlockState());
                    Room.set(c.lv, p.below(), Blocks.AIR.defaultBlockState());
                    c.particles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, saved[i][0]), p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 16, 0.3);
                    c.sound(p, SoundEvents.STONE_BREAK, 0.7f, 0.8f);
                    state[i] = 2;
                    timer[i] = 110;
                } else if (state[i] == 2 && --timer[i] <= 0) {
                    if (!c.victims(new AABB(p.getX(), p.getY() - 1, p.getZ(), p.getX() + 1, p.getY() + 2, p.getZ() + 1)).isEmpty()) {
                        timer[i] = 10;
                        continue;
                    }
                    Room.set(c.lv, p, saved[i][0]);
                    Room.set(c.lv, p.below(), saved[i][1]);
                    state[i] = 0;
                }
            }
        }

        @Override
        void end(Ctx c) {
            for (int i = 0; i < cells.length; i++)
                if (state[i] == 2) {
                    BlockPos p = c.room.floorAt(cells[i][0], cells[i][1]);
                    Room.set(c.lv, p, saved[i][0]);
                    Room.set(c.lv, p.below(), saved[i][1]);
                    state[i] = 0;
                }
        }
    }
}
