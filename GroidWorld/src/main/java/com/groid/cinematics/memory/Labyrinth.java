package com.groid.cinematics.memory;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Labyrinth</b>: a maze in total darkness, the player with nothing but one torch, and the Shy Guy hunting them: it knows where they are the whole time. They must find the
 * payload, carry it to the exit and not be caught. The walls shift while they run, hidden traps wait in the cells, and the torch burns out. One run of it; {@link MemoryRealm} owns
 * the player's gear and the plot, this owns what happens in the maze.
 * <ul>
 * <li><b>The hunter:</b> released after 15 seconds, it follows the shortest way through the maze to the player's cell (recomputed as the walls move) and stalks at {@link #STALK} blocks
 *     a second; near, or once the payload is taken, it chases faster with a scream. It never loses them. A touch is death: the run is lost.</li>
 * <li><b>The walls:</b> every half minute a few passages close and a few open elsewhere (never one that would cut a cell off, nor one beside the player or the hunter).
 *     Taking the payload shortens it.</li>
 * <li><b>The traps:</b> a draft that snuffs the torch, a bell that tells the hunter where you are, cobwebs, a dart.</li>
 * <li><b>The torch:</b> a light that follows the player and burns down; when it goes, nothing is lit.</li>
 * </ul>
 */
public final class Labyrinth {
    public enum Result { WON, LOST }

    public enum Trap { SNUFF, ALARM, WEB, DART, BLIND, SPIKES, DROP, DECOY }

    public static final SoundEvent CRY = ev("shy_guy.cry"), SCREAM = ev("shy_guy.scream"), SPAWN = ev("shy_guy.spawn"), TRIGGER = ev("shy_guy.trigger"), KILL = ev("shy_guy.kill");
    public static final double STALK = 3.2, CHASE = 4.6;
    private static final int SPAWN_DELAY = 20 * 15, BURN = 20 * 60 * 5, FIRST_SHIFT = 20 * 20, CATCH_DELAY = 8;
    private static final String TORCH_TAG = "groid_torch";

    private final ServerLevel level;
    private final Maze maze;
    private final RandomSource rnd;
    private final boolean unquiet;
    private final int startX, startY, payX, payY;
    private final List<int[]> traps = new ArrayList<>();               // x, y, Trap ordinal, done (0/1)
    private final List<BlockPos> webs = new ArrayList<>();
    private final List<Integer> webUntil = new ArrayList<>();
    private UUID payload, monster;
    private BlockPos light, payLight;
    private int age, burn, nextShift = FIRST_SHIFT, nextCry, nextScream, alertUntil, caught = -1, shifts, triggered;
    private boolean carrying, torchOut;
    private Vec3 waypoint;
    private int lastCx = -1, lastCy = -1;

    private static SoundEvent ev(String name) {
        return SoundEvent.createVariableRangeEvent(GroidCinematics.id(name));
    }

    /** Builds the maze on the plot centred on {@code origin} and everything in it. */
    public Labyrinth(ServerLevel level, BlockPos origin, boolean unquiet, RandomSource rnd) {
        this.level = level;
        this.rnd = rnd;
        this.unquiet = unquiet;
        this.maze = new Maze(origin);
        maze.generate(rnd);
        maze.build(level);
        startX = 0;
        startY = Maze.N / 2;
        int[][] d = maze.distances(startX, startY);
        int bx = 0, by = 0, best = -1;
        for (int x = 0; x < Maze.N; x++)
            for (int y = 0; y < Maze.N; y++)
                if (d[x][y] > best && Math.abs(x - (Maze.N - 1)) + Math.abs(y - maze.exitRow()) > 5) {
                    best = d[x][y];
                    bx = x;
                    by = y;
                }
        payX = bx;
        payY = by;
        burn = unquiet ? BURN * 4 / 5 : BURN;
        placePayload();
        int count = 26 + (unquiet ? 10 : 0);
        for (int tries = 0; traps.size() < count && tries < 500; tries++) {
            int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
            if (Math.abs(x - startX) + Math.abs(y - startY) < 3 || (x == payX && y == payY) || Math.abs(x - (Maze.N - 1)) + Math.abs(y - maze.exitRow()) < 2) continue;
            boolean taken = false;
            for (int[] t : traps) taken |= t[0] == x && t[1] == y;
            if (!taken) traps.add(new int[]{x, y, rnd.nextInt(Trap.values().length), 0});
        }
        nextCry = 20 * 8;
    }

    private void placePayload() {
        double x = maze.cx(payX), z = maze.cz(payY);
        ItemEntity it = new ItemEntity(level, x, maze.floorY() + 1.2, z, new ItemStack(Orbs.PAYLOAD.get()));
        it.setUnlimitedLifetime();
        it.setPickUpDelay(0);
        it.setInvulnerable(true);
        it.setGlowingTag(true);
        it.setDeltaMovement(Vec3.ZERO);
        level.addFreshEntity(it);
        payload = it.getUUID();
        payLight = BlockPos.containing(x, maze.floorY() + Maze.H, z);
        level.setBlock(payLight, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 3), 2 | 16);
    }

    // ---- what the run asks ----

    public Vec3 start() {
        return new Vec3(maze.cx(startX), maze.floorY() + 1, maze.cz(startY));
    }

    public Maze maze() {
        return maze;
    }

    public static ItemStack torch() {
        ItemStack t = new ItemStack(Items.TORCH);
        t.setHoverName(Component.literal("Torch"));
        t.getOrCreateTag().putBoolean(TORCH_TAG, true);
        return t;
    }

    private static boolean hasTorch(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.hasTag() && s.getTag().getBoolean(TORCH_TAG)) return true;
        for (ItemStack s : p.getInventory().offhand) if (s.hasTag() && s.getTag().getBoolean(TORCH_TAG)) return true;
        return false;
    }

    private static boolean hasPayload(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.is(Orbs.PAYLOAD.get())) return true;
        return false;
    }

    /** Removes everything of the maze (its light blocks, webs, hunter, payload) and the maze itself. */
    public void clear() {
        Arena.clearBox(level, maze.bounds());
    }

    private ShyGuy hunter() {
        return monster == null ? null : level.getEntity(monster) instanceof ShyGuy s && s.isAlive() ? s : null;
    }

    // ---- each tick ----

    /** One tick of the maze for {@code p}; the result when the run is decided. */
    @Nullable
    public Result tick(ServerPlayer p) {
        age++;
        torch(p);
        payload(p);
        webs();
        if (caught >= 0) {
            if (--caught == 0) {
                p.hurt(level.damageSources().genericKill(), 10000f);          // MemoryRealm turns the death into a lost run
                return Result.LOST;
            }
            return null;
        }
        shifts(p);
        traps(p);
        hunt(p);
        if (carrying && maze.inExit(p.getX()) && Math.abs(p.getZ() - maze.cz(maze.exitRow())) < 3) return Result.WON;
        return null;
    }

    private void torch(ServerPlayer p) {
        boolean lit = burn > 0 && hasTorch(p);
        if (burn > 0 && hasTorch(p)) {
            burn--;
            if (burn == 20 * 30) p.displayClientMessage(Component.literal("The torch is low."), true);
            if (burn == 0) {
                torchOut = true;
                for (ItemStack s : p.getInventory().items) if (s.hasTag() && s.getTag().getBoolean(TORCH_TAG)) s.setCount(0);
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0f, 0.6f);
                lit = false;
            }
        }
        BlockPos head = p.blockPosition().above();
        BlockPos want = lit ? head : null;
        if (light != null && !light.equals(want)) {
            if (level.getBlockState(light).is(Blocks.LIGHT)) level.setBlock(light, Blocks.AIR.defaultBlockState(), 2 | 16);
            light = null;
        }
        if (want != null && level.getBlockState(want).isAir() || want != null && level.getBlockState(want).is(Blocks.LIGHT)) {
            int lvl = 2 + 2 * burn / BURN;                                // barely a pool of light, shrinking
            if (burn < 200) lvl = 1 + rnd.nextInt(3);                     // it gutters
            lvl = Math.max(1, Math.min(15, lvl));
            BlockState s = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, lvl);
            if (!level.getBlockState(want).equals(s)) level.setBlock(want, s, 2 | 16);
            light = want;
        }
    }

    private void payload(ServerPlayer p) {
        if (carrying) return;
        if (hasPayload(p)) {
            carrying = true;
            maze.closeExit(level, false);
            if (payLight != null && level.getBlockState(payLight).is(Blocks.LIGHT)) level.setBlock(payLight, Blocks.AIR.defaultBlockState(), 2 | 16);
            level.playSound(null, p.blockPosition(), TRIGGER, SoundSource.HOSTILE, 4.0f, 1.0f);
            ShyGuy m = hunter();
            if (m != null) level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 8.0f, 0.9f);
            nextShift = Math.min(nextShift, age + 20 * 6);
            p.displayClientMessage(Component.literal("Something heard that. The exit is open."), true);
            return;
        }
        if (level.getEntity(payload) == null || !level.getEntity(payload).isAlive()) placePayload();       // never lost: a dropped or despawned payload comes back where it began
    }

    private void webs() {
        for (int i = webs.size() - 1; i >= 0; i--)
            if (age >= webUntil.get(i)) {
                if (level.getBlockState(webs.get(i)).is(Blocks.COBWEB)) level.setBlock(webs.get(i), Blocks.AIR.defaultBlockState(), 2 | 16);
                webs.remove(i);
                webUntil.remove(i);
            }
    }

    private void shifts(ServerPlayer p) {
        if (age < nextShift) return;
        int every = (int) ((carrying ? 20 * 18 : 20 * 30) * (unquiet ? 0.8 : 1.0));
        nextShift = age + every;
        Set<Long> avoid = new HashSet<>();
        int pcx = maze.cellX(p.getX()), pcy = maze.cellZ(p.getZ());
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) avoid.add(Maze.key(pcx + dx, pcy + dy));
        ShyGuy m = hunter();
        if (m != null) {
            int mcx = maze.cellX(m.getX()), mcy = maze.cellZ(m.getZ());
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) avoid.add(Maze.key(mcx + dx, mcy + dy));
            if (waypoint != null) avoid.add(Maze.key(maze.cellX(waypoint.x), maze.cellZ(waypoint.z)));
        }
        maze.shift(level, rnd, carrying ? 3 : 2, avoid);
        shifts++;
        for (BlockPos at : maze.moved) level.playSound(null, at, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 3.0f, 0.5f);
        if (!maze.moved.isEmpty()) level.playSound(null, p.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0f, 0.4f);
        waypoint = null;
    }

    private void traps(ServerPlayer p) {
        for (int[] t : traps) {
            if (t[3] != 0) continue;
            if (Math.abs(p.getX() - maze.cx(t[0])) > 1.4 || Math.abs(p.getZ() - maze.cz(t[1])) > 1.4) continue;
            t[3] = 1;
            triggered++;
            spring(p, Trap.values()[t[2]], t[0], t[1]);
        }
    }

    private void spring(ServerPlayer p, Trap trap, int cx, int cy) {
        switch (trap) {
            case SNUFF -> {
                burn = Math.max(1, burn - 20 * 45);
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0f, 0.8f);
                p.displayClientMessage(Component.literal("A cold draft."), true);
            }
            case ALARM -> {
                level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4.0f, 0.5f);
                alertUntil = age + 20 * 12;
                ShyGuy m = hunter();
                if (m != null) level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 8.0f, 1.0f);
            }
            case WEB -> {
                BlockPos at = p.blockPosition();
                for (int dx = -1; dx <= 1; dx++)
                    for (int dz = -1; dz <= 1; dz++)
                        for (int dy = 0; dy <= 1; dy++) {
                            BlockPos w = at.offset(dx, dy, dz);
                            if (level.getBlockState(w).isAir()) {
                                level.setBlock(w, Blocks.COBWEB.defaultBlockState(), 2 | 16);
                                webs.add(w);
                                webUntil.add(age + 20 * 25);
                            }
                        }
                level.playSound(null, at, SoundEvents.SPIDER_AMBIENT, SoundSource.HOSTILE, 1.5f, 0.6f);
            }
            case DART -> {
                int axis = rnd.nextInt(4);
                double dx = axis == 0 ? 1 : axis == 2 ? -1 : 0, dz = axis == 1 ? 1 : axis == 3 ? -1 : 0;
                Arrow a = new Arrow(level, maze.cx(cx) + dx * 1.4, maze.floorY() + 1.6, maze.cz(cy) + dz * 1.4);
                a.shoot(-dx, 0, -dz, 1.8f, 0f);
                a.setBaseDamage(3.0);
                a.pickup = AbstractArrow.Pickup.DISALLOWED;
                level.addFreshEntity(a);
                level.playSound(null, a.blockPosition(), SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1.5f, 0.8f);
            }
            case BLIND -> {                                                // a pale puff: eyes stinging, slowed
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 20 * 5, 0, false, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 4, 1, false, false, false));
                level.playSound(null, p.blockPosition(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.HOSTILE, 1.5f, 0.6f);
            }
            case SPIKES -> {
                p.hurt(level.damageSources().cactus(), 4f);
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20 * 3, 1, false, false, false));
                level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.5f, 0.5f);
                p.displayClientMessage(Component.literal("Spikes."), true);
            }
            case DROP -> {                                                 // the floor gives way: you land in another cell, away from the hunter
                ShyGuy m = hunter();
                int hx = m == null ? -1 : maze.cellX(m.getX()), hy = m == null ? -1 : maze.cellZ(m.getZ());
                for (int tries = 0; tries < 60; tries++) {
                    int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
                    if (Math.abs(x - cx) + Math.abs(y - cy) < 4 || (m != null && Math.abs(x - hx) + Math.abs(y - hy) < 4)) continue;
                    p.teleportTo(maze.cx(x), maze.floorY() + 1, maze.cz(y));
                    break;
                }
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
                level.playSound(null, p.blockPosition(), SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.HOSTILE, 2.0f, 0.4f);
            }
            case DECOY -> {                                                // the hunter's cry, from the wrong place
                int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
                level.playSound(null, BlockPos.containing(maze.cx(x), maze.floorY() + 2, maze.cz(y)), SCREAM, SoundSource.HOSTILE, 8.0f, 1.1f);
                level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0f, 0.8f);
            }
        }
    }

    private void hunt(ServerPlayer p) {
        ShyGuy m = hunter();
        if (m == null) {
            if (age < SPAWN_DELAY) return;
            m = spawn();
            if (m == null) return;
        }
        int pcx = maze.cellX(p.getX()), pcy = maze.cellZ(p.getZ()), mcx = maze.cellX(m.getX()), mcy = maze.cellZ(m.getZ());
        int[][] walk = maze.distances(pcx, pcy);                      // steps through the maze, not as the crow flies
        int near = walk[mcx][mcy] < 0 ? 99 : walk[mcx][mcy];
        boolean chasing = carrying || age < alertUntil || near <= 6;
        if (chasing && m.mode() != 2) {
            m.mode(2);
            level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 8.0f, 1.0f);
            nextScream = age + 20 * 14;
        } else if (!chasing && m.mode() != 1) m.mode(1);
        if (chasing && age >= nextScream) {
            level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 8.0f, 0.95f + rnd.nextFloat() * 0.1f);
            nextScream = age + 20 * (10 + rnd.nextInt(8));
        }
        if (!chasing && age >= nextCry) {
            level.playSound(null, m.blockPosition(), CRY, SoundSource.HOSTILE, 6.0f, 0.9f + rnd.nextFloat() * 0.2f);
            nextCry = age + 20 * (12 + rnd.nextInt(14));
        }
        // where to: the player themselves once in their cell; otherwise down the walk to the next cell, keeping to the corridor's middle lane so it never clips a corner
        if (mcx == pcx && mcy == pcy) waypoint = new Vec3(p.getX(), m.getY(), p.getZ());
        else {
            int nx = mcx, ny = mcy, best = walk[mcx][mcy];
            for (int d = 0; d < 4; d++) {
                int tx = mcx + DX4[d], ty = mcy + DY4[d];
                if (tx >= 0 && ty >= 0 && tx < Maze.N && ty < Maze.N && maze.open(mcx, mcy, d) && walk[tx][ty] >= 0 && walk[tx][ty] < best) {
                    best = walk[tx][ty];
                    nx = tx;
                    ny = ty;
                }
            }
            double lane = nx != mcx ? Math.abs(m.getZ() - maze.cz(mcy)) : Math.abs(m.getX() - maze.cx(mcx));
            if (nx == mcx && ny == mcy || lane > 0.25) waypoint = new Vec3(maze.cx(mcx), m.getY(), maze.cz(mcy));
            else waypoint = new Vec3(maze.cx(nx), m.getY(), maze.cz(ny));
        }
        unstick(m, mcx, mcy);
        double speed = (chasing ? CHASE : STALK) * (1.0 + age / (20.0 * 60.0) * 0.02) * (carrying ? 1.2 : 1.0) * (age < alertUntil ? 1.15 : 1.0) * (unquiet ? 1.15 : 1.0);
        m.go(waypoint, speed);
        double dx = m.getX() - p.getX(), dz = m.getZ() - p.getZ();
        if (dx * dx + dz * dz < 1.7 * 1.7 && Math.abs(m.getY() - p.getY()) < 3.5) caught(p, m);
    }

    private static final int[] DX4 = {1, 0, -1, 0}, DY4 = {0, 1, 0, -1};
    private Vec3 lastPos;
    private int stuck, stuckAgain;

    /** It cannot be held up: if it has hardly moved for half a second it is put back on its cell's centre, and if that does not free it, on the next cell's. */
    private void unstick(ShyGuy m, int mcx, int mcy) {
        if (lastPos != null && m.mode() != 0 && Math.hypot(m.getX() - lastPos.x, m.getZ() - lastPos.z) < STALK / 20.0 * 0.25) stuck++;
        else {
            stuck = 0;
            if (lastPos != null) stuckAgain = Math.max(0, stuckAgain - 1);
        }
        lastPos = m.position();
        if (stuck < 10) return;
        stuck = 0;
        stuckAgain++;
        Vec3 to = stuckAgain >= 3 && waypoint != null ? waypoint : new Vec3(maze.cx(mcx), m.getY(), maze.cz(mcy));
        m.setPos(to.x, m.getY(), to.z);
        lastPos = m.position();
    }

    private void caught(ServerPlayer p, ShyGuy m) {
        caught = CATCH_DELAY;
        m.go(null, 0);
        m.mode(2);
        level.playSound(null, p.blockPosition(), KILL, SoundSource.HOSTILE, 4.0f, 1.0f);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, false));
    }

    @Nullable
    private ShyGuy spawn() {
        int[][] d = maze.distances(startX, startY);
        int far = 0;
        for (int[] r : d) for (int v : r) far = Math.max(far, v);
        int bx = -1, by = -1, gap = Integer.MAX_VALUE;
        for (int x = 0; x < Maze.N; x++)
            for (int y = 0; y < Maze.N; y++) {
                if (d[x][y] < 8 || (x == payX && y == payY)) continue;
                int g = Math.abs(d[x][y] - far / 2);
                if (g < gap) {
                    gap = g;
                    bx = x;
                    by = y;
                }
            }
        if (bx < 0) return null;
        ShyGuy m = MemoryEntities.SHY_GUY.get().create(level);
        if (m == null) return null;
        m.moveTo(maze.cx(bx), maze.floorY() + 1, maze.cz(by), 0f, 0f);
        m.addTag(MemoryRealm.TAG);
        m.mode(1);
        level.addFreshEntity(m);
        monster = m.getUUID();
        level.playSound(null, m.blockPosition(), SPAWN, SoundSource.HOSTILE, 8.0f, 1.0f);
        return m;
    }

    // ---- for tests ----

    public ShyGuy monsterNow() {
        return hunter();
    }

    public Vec3 payloadAt() {
        return new Vec3(maze.cx(payX), maze.floorY() + 1, maze.cz(payY));
    }

    public Vec3 exitAt() {
        return new Vec3(maze.exitWallX() + 3.5, maze.floorY() + 1, maze.cz(maze.exitRow()));
    }

    public int trapCount() {
        return traps.size();
    }

    public Vec3 trapAt(int i) {
        return new Vec3(maze.cx(traps.get(i)[0]), maze.floorY() + 1, maze.cz(traps.get(i)[1]));
    }

    public Trap trapType(int i) {
        return Trap.values()[traps.get(i)[2]];
    }

    public int trapsSprung() {
        return triggered;
    }

    public boolean carrying() {
        return carrying;
    }

    public int burn() {
        return burn;
    }

    public int shiftCount() {
        return shifts;
    }

    public boolean torchOut() {
        return torchOut;
    }

    /** Tests: jumps the run's clock forward (the hunter's release is at 15 seconds). */
    public void devAge(int to) {
        age = Math.max(age, to);
    }

    public void shiftNow() {
        nextShift = 0;
    }

    public boolean connected() {
        return maze.connected();
    }

    public void forceCatch(ServerPlayer p) {
        ShyGuy m = hunter();
        if (m != null) {
            m.setPos(p.getX(), m.getY(), p.getZ());
            hunt(p);
        }
    }
}
