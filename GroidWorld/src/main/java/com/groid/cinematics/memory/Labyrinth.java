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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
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
 * <b>The Labyrinth</b>: a maze in total darkness, the player with nothing but one torch, and the Shy Guys roaming its halls looking for them: they do not know where the player is.
 * They must find the goal, carry it to the exit and not be caught. The walls shift while they run, hidden traps wait in the cells, the torch burns out, and the longer they take the
 * more hunters wake. One run of it; {@link MemoryRealm} owns the player's gear and the plot, this owns what happens in the maze.
 * <ul>
 * <li><b>The hunters:</b> the first wakes at 15 seconds and another every {@link #WAKE} seconds after (up to {@link #MAX}). Each roams from one place in the maze to the next at
 *     {@link #STALK} blocks a second. It notices the player by <em>hearing</em> (a few cells, fewer when sneaking, more when sprinting) or by <em>seeing the torch</em> down a straight,
 *     open corridor; then it chases faster with a scream until it loses them for a while, when it searches where it last knew them. Loud things (the bell trap, the goat, taking the goal,
 *     the decoy) send the hunters that hear them to the place. A touch is death: the run is lost.</li>
 * <li><b>The goal</b> is a random Minecraft thing ({@link Goal}): a pig on a leash, a heavy block that slows, a goat that screams, or a relic. Taking it opens the exit.</li>
 * <li><b>The walls:</b> every half minute a few passages close and a few open elsewhere (never one that would cut a cell off, nor one beside the player or a hunter).</li>
 * <li><b>The traps:</b> a draft that snuffs the torch, a bell, cobwebs, a dart, blinding dust, spikes, a drop, a decoy cry.</li>
 * <li><b>The torch:</b> a faint light that follows the player and burns down; when it goes, nothing is lit.</li>
 * </ul>
 */
public final class Labyrinth {
    public enum Result { WON, LOST }

    public enum Trap { SNUFF, ALARM, WEB, DART, BLIND, SPIKES, DROP, DECOY, SHRIEK, RATTLE }

    /** What is to be carried out: only Minecraft's own things. */
    public enum Goal {
        PIG(true, "You take the pig by its leash."), SLAB(false, "It is heavy. Everything is slow now."), GOAT(true, "The goat is leashed. It will scream."), RELIC(false, "You have it.");
        final boolean animal;
        final String said;

        Goal(boolean animal, String said) {
            this.animal = animal;
            this.said = said;
        }
    }

    /** Tests: the goal of the next labyrinth, or null for a random one. */
    public static Goal forceGoal;

    public static final SoundEvent CRY = ev("shy_guy.cry"), SCREAM = ev("shy_guy.scream"), SPAWN = ev("shy_guy.spawn"), TRIGGER = ev("shy_guy.trigger"), KILL = ev("shy_guy.kill");
    public static final double STALK = 3.4, SEARCH = 4.9, CHASE = 6.4, BOT_STALK = 4.2, BOT_SEARCH = 5.4, BOT_CHASE = 7.0;                 // a sprinting player makes 5.6
    public static final int MAX = 4, WAKE = 100;
    private static final int SPAWN_DELAY = 20 * 15, BURN = 20 * 60 * 5, FIRST_SHIFT = 20 * 20, CATCH_DELAY = 8;
    private static final float DEEP = 0.6f;                              // the hunters' voices, pitched down
    private static final String GOAL_TAG = "groid_goal", TORCH_TAG = "groid_torch";

    /** One hunter: 0 roaming, 1 searching a place it heard or last knew, 2 chasing the player it has noticed. */
    private static final class Hunter {
        UUID id;
        Vec3 waypoint, lastPos;
        boolean bot;
        int nextStep, nextVoice, state, tx = -1, ty = -1, lostFor, nextCry, nextScream, stuck, stuckAgain, mapX = -1, mapY = -1, mapShift = -1;
        int[][] map;
    }

    private final ServerLevel level;
    private final Maze maze;
    private final RandomSource rnd;
    private final boolean unquiet;
    private final Goal goal;
    private final int startX, startY, payX, payY;
    private final List<int[]> traps = new ArrayList<>();               // x, y, Trap ordinal, done (0/1)
    private final List<BlockPos> webs = new ArrayList<>();
    private final List<Integer> webUntil = new ArrayList<>();
    private final List<BlockPos> pulsed = new ArrayList<>();           // ceiling tiles swapped for a redstone block, and when they go back
    private final List<Integer> pulsedUntil = new ArrayList<>();
    private final List<Hunter> hunters = new ArrayList<>();
    private UUID goalEntity;
    private BlockPos light, payLight;
    private int spawned, age, burn, nextShift = FIRST_SHIFT, nextHunter = SPAWN_DELAY, nextBleat, caught = -1, shifts, triggered;
    private boolean carrying, torchOut, torchLit;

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
        goal = forceGoal != null ? forceGoal : Goal.values()[rnd.nextInt(Goal.values().length)];
        GroidCinematics.LOG.info("[memory] labyrinth goal: {}", goal);
        placeGoal();
        int count = 26 + (unquiet ? 10 : 0);
        for (int tries = 0; traps.size() < count && tries < 500; tries++) {
            int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
            if (Math.abs(x - startX) + Math.abs(y - startY) < 3 || (x == payX && y == payY) || Math.abs(x - (Maze.N - 1)) + Math.abs(y - maze.exitRow()) < 2) continue;
            boolean taken = false;
            for (int[] t : traps) taken |= t[0] == x && t[1] == y;
            if (!taken) traps.add(new int[]{x, y, rnd.nextInt(Trap.values().length), 0});
        }
        for (int[] t : traps) buildTrap(t);
    }

    private ItemStack goalStack() {
        ItemStack st = new ItemStack(goal == Goal.SLAB ? Items.OBSIDIAN : Items.ECHO_SHARD);
        st.setHoverName(Component.literal(goal == Goal.SLAB ? "Heavy Block" : "Relic").withStyle(net.minecraft.ChatFormatting.WHITE));
        st.getOrCreateTag().putBoolean(GOAL_TAG, true);
        return st;
    }

    private static boolean isGoal(ItemStack st) {
        return st.hasTag() && st.getTag().getBoolean(GOAL_TAG);
    }

    /** Puts the goal where it lies at the start (and again if it is ever lost). */
    /** A trap is in plain sight: a pressure plate on the floor and, in the ceiling above it, the machine that does it (a dispenser, a piston, ...), all real blocks. */
    private void buildTrap(int[] t) {
        int bx = (int) Math.floor(maze.cx(t[0])), bz = (int) Math.floor(maze.cz(t[1])), fy = maze.floorY(), top = fy + Maze.H;
        BlockPos plate = new BlockPos(bx, fy + 1, bz), dev = new BlockPos(bx, top, bz);
        level.setBlock(plate, Blocks.STONE_PRESSURE_PLATE.defaultBlockState(), 2 | 16);
        switch (Trap.values()[t[2]]) {
            case SNUFF -> level.setBlock(dev, Blocks.BLUE_ICE.defaultBlockState(), 2 | 16);
            case ALARM -> level.setBlock(dev, Blocks.BELL.defaultBlockState().setValue(net.minecraft.world.level.block.BellBlock.ATTACHMENT, net.minecraft.world.level.block.state.properties.BellAttachType.CEILING), 2 | 16);
            case SHRIEK -> level.setBlock(dev, Blocks.SCULK_SHRIEKER.defaultBlockState(), 2 | 16);
            case RATTLE -> {
                level.setBlock(dev, Blocks.CHAIN.defaultBlockState(), 2 | 16);
                level.setBlock(dev.below(), Blocks.CHAIN.defaultBlockState(), 2 | 16);
                level.setBlock(dev.below(2), Blocks.IRON_BARS.defaultBlockState(), 2 | 16);
            }
            case WEB -> {
                for (int dx = -1; dx <= 1; dx += 2) for (int dz = -1; dz <= 1; dz += 2) level.setBlock(dev.offset(dx, 0, dz), Blocks.COBWEB.defaultBlockState(), 2 | 16);
                level.setBlock(dev, Blocks.COBWEB.defaultBlockState(), 2 | 16);
            }
            case DART -> {
                level.setBlock(dev, Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, net.minecraft.core.Direction.DOWN), 2 | 16);
                if (level.getBlockEntity(dev) instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity d) d.addItem(new ItemStack(Items.ARROW, 16));
            }
            case BLIND -> {
                level.setBlock(dev, Blocks.DROPPER.defaultBlockState().setValue(net.minecraft.world.level.block.DropperBlock.FACING, net.minecraft.core.Direction.DOWN), 2 | 16);
                if (level.getBlockEntity(dev) instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity d) d.addItem(new ItemStack(Items.BONE_MEAL, 16));
            }
            case SPIKES -> level.setBlock(dev, Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, net.minecraft.core.Direction.DOWN), 2 | 16);
            case DROP -> level.setBlock(dev, Blocks.OBSERVER.defaultBlockState().setValue(net.minecraft.world.level.block.ObserverBlock.FACING, net.minecraft.core.Direction.DOWN), 2 | 16);
            case DECOY -> level.setBlock(dev, Blocks.JUKEBOX.defaultBlockState(), 2 | 16);
        }
    }

    /** The machine fires: a redstone block takes the place of the ceiling tile above it for a moment. */
    private void pulse(int cx, int cy) {
        BlockPos tile = new BlockPos((int) Math.floor(maze.cx(cx)), maze.floorY() + Maze.H + 1, (int) Math.floor(maze.cz(cy)));
        level.setBlock(tile, Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        pulsed.add(tile);
        pulsedUntil.add(age + 30);
    }

    private void placeGoal() {
        double x = maze.cx(payX), z = maze.cz(payY);
        if (goal.animal) {
            Mob a = (goal == Goal.PIG ? EntityType.PIG : EntityType.GOAT).create(level);
            if (a == null) return;
            a.moveTo(x, maze.floorY() + 1, z, rnd.nextFloat() * 360f, 0f);
            a.setPersistenceRequired();
            a.setInvulnerable(true);
            a.setNoAi(true);
            a.addTag(MemoryRealm.TAG);
            a.setCustomName(Component.literal(goal == Goal.PIG ? "Pig" : "Goat"));
            level.addFreshEntity(a);
            goalEntity = a.getUUID();
        } else {
            ItemEntity it = new ItemEntity(level, x, maze.floorY() + 1.2, z, goalStack());
            it.setUnlimitedLifetime();
            it.setPickUpDelay(0);
            it.setInvulnerable(true);
            it.setDeltaMovement(Vec3.ZERO);
            it.addTag(MemoryRealm.TAG);
            level.addFreshEntity(it);
            goalEntity = it.getUUID();
        }
        payLight = BlockPos.containing(x, maze.floorY() + Maze.H, z);
        level.setBlock(payLight, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 2), 2 | 16);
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

    private static boolean hasGoalItem(ServerPlayer p) {
        for (ItemStack st : p.getInventory().items) if (isGoal(st)) return true;
        for (ItemStack st : p.getInventory().offhand) if (isGoal(st)) return true;
        return false;
    }

    private Mob animal() {
        return goalEntity == null ? null : level.getEntity(goalEntity) instanceof Mob a && a.isAlive() ? a : null;
    }

    /** Is the goal in the player's keeping right now? */
    private boolean holding(ServerPlayer p) {
        if (goal.animal) {
            Mob a = animal();
            return a != null && a.getLeashHolder() == p;
        }
        return hasGoalItem(p);
    }

    /** Removes everything of the maze (its light blocks, webs, hunter, payload) and the maze itself. */
    public void clear() {
        Arena.clearBox(level, maze.bounds());
    }

    private Mob body(Hunter h) {
        return level.getEntity(h.id) instanceof Mob s && s.isAlive() ? s : null;
    }

    // ---- each tick ----

    /** One tick of the maze for {@code p}; the result when the run is decided. */
    @Nullable
    public Result tick(ServerPlayer p) {
        age++;
        torch(p);
        goal(p);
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
        if (carrying && holding(p) && maze.inExit(p.getX()) && Math.abs(p.getZ() - maze.cz(maze.exitRow())) < 3) return Result.WON;
        return null;
    }

    private void torch(ServerPlayer p) {
        boolean lit = burn > 0 && hasTorch(p);
        torchLit = lit;
        if (burn > 0 && hasTorch(p)) {
            burn--;
            if (burn == 20 * 30) p.displayClientMessage(Component.literal("The torch is low."), true);
            if (burn == 0) {
                torchOut = true;
                for (ItemStack s : p.getInventory().items) if (s.hasTag() && s.getTag().getBoolean(TORCH_TAG)) s.setCount(0);
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0f, 0.6f);
                lit = false;
                torchLit = false;
            }
        }
        BlockPos head = p.blockPosition().above();
        BlockPos want = lit ? head : null;
        if (light != null && !light.equals(want)) {
            if (level.getBlockState(light).is(Blocks.LIGHT)) level.setBlock(light, Blocks.AIR.defaultBlockState(), 2 | 16);
            light = null;
        }
        if (want != null && level.getBlockState(want).isAir() || want != null && level.getBlockState(want).is(Blocks.LIGHT)) {
            int lvl = 2 + 2 * burn / BURN;                                // a small pool of light, shrinking
            if (burn < 200) lvl = 1 + rnd.nextInt(3);                     // it gutters
            lvl = Math.max(1, Math.min(15, lvl));
            BlockState s = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, lvl);
            if (!level.getBlockState(want).equals(s)) level.setBlock(want, s, 2 | 16);
            light = want;
        }
    }

    private void goal(ServerPlayer p) {
        if (goal.animal) {
            Mob a = animal();
            if (a == null) {
                placeGoal();
                return;
            }
            if (a.getLeashHolder() == null && a.distanceToSqr(p) < 9) {
                a.setLeashedTo(p, true);
                a.setNoAi(false);
            }
            if (a.getLeashHolder() == p) {
                if (!carrying) took(p);
                if (a.distanceToSqr(p) > 49) a.teleportTo(p.getX(), p.getY(), p.getZ());              // the leash never breaks
                if (goal == Goal.GOAT && age >= nextBleat) {
                    level.playSound(null, a.blockPosition(), SoundEvents.GOAT_SCREAMING_AMBIENT, SoundSource.HOSTILE, 2.5f, 1.0f);
                    noise(maze.cellX(a.getX()), maze.cellZ(a.getZ()), 14);
                    nextBleat = age + 20 * (10 + rnd.nextInt(8));
                }
            }
            return;
        }
        boolean has = hasGoalItem(p);
        if (has && !carrying) took(p);
        if (has && goal == Goal.SLAB) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, false));
        if (!has && age % 20 == 0 && level.getEntitiesOfClass(ItemEntity.class, maze.bounds(), e -> isGoal(e.getItem())).isEmpty()) placeGoal();       // never lost
    }

    /** The goal is taken: the exit opens, and everything that hears it comes to where the player stands. */
    private void took(ServerPlayer p) {
        carrying = true;
        maze.closeExit(level, false);
        if (payLight != null && level.getBlockState(payLight).is(Blocks.LIGHT)) level.setBlock(payLight, Blocks.AIR.defaultBlockState(), 2 | 16);
        level.playSound(null, p.blockPosition(), TRIGGER, SoundSource.HOSTILE, 2.5f, DEEP + 0.1f);
        nextShift = Math.min(nextShift, age + 20 * 6);
        nextBleat = age + 20 * 6;
        noise(maze.cellX(p.getX()), maze.cellZ(p.getZ()), 99);
        p.displayClientMessage(Component.literal(goal.said + " Something heard that. The exit is open."), true);
    }

    /** A sound at cell {@code (cx, cy)}: every hunter within {@code range} steps that is not already on the player's trail goes to look. */
    private void noise(int cx, int cy, int range) {
        int[][] d = maze.distances(cx, cy);
        for (Hunter h : hunters) {
            Mob m = body(h);
            if (m == null || h.state == 2) continue;
            int steps = d[maze.cellX(m.getX())][maze.cellZ(m.getZ())];
            if (steps < 0 || steps > range) continue;
            h.state = 1;
            h.tx = cx;
            h.ty = cy;
        }
    }

    private void webs() {
        for (int i = pulsed.size() - 1; i >= 0; i--)
            if (age >= pulsedUntil.get(i)) {
                level.setBlock(pulsed.get(i), Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
                pulsed.remove(i);
                pulsedUntil.remove(i);
            }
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
        for (Hunter h : hunters) {
            Mob m = body(h);
            if (m == null) continue;
            int mcx = maze.cellX(m.getX()), mcy = maze.cellZ(m.getZ());
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) avoid.add(Maze.key(mcx + dx, mcy + dy));
            if (h.waypoint != null) avoid.add(Maze.key(maze.cellX(h.waypoint.x), maze.cellZ(h.waypoint.z)));
        }
        maze.shift(level, rnd, carrying ? 3 : 2, avoid);
        shifts++;
        for (BlockPos at : maze.moved) level.playSound(null, at, SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.BLOCKS, 3.0f, 0.5f);
        if (!maze.moved.isEmpty()) level.playSound(null, p.blockPosition(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0f, 0.4f);
        for (Hunter h : hunters) h.waypoint = null;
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
        pulse(cx, cy);
        switch (trap) {
            case SNUFF -> {
                burn = Math.max(1, burn - 20 * 45);
                level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0f, 0.8f);
                p.displayClientMessage(Component.literal("A cold draft."), true);
            }
            case ALARM -> {
                level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 1.5f, 0.5f);
                noise(cx, cy, 99);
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
            case DART -> {                                                 // the dispenser overhead fires arrows down
                level.playSound(null, p.blockPosition(), SoundEvents.DISPENSER_LAUNCH, SoundSource.BLOCKS, 1.5f, 0.8f);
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
                for (int tries = 0; tries < 60; tries++) {
                    int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
                    boolean near = Math.abs(x - cx) + Math.abs(y - cy) < 4;
                    for (Hunter h : hunters) {
                        Mob m = body(h);
                        if (m != null && Math.abs(x - maze.cellX(m.getX())) + Math.abs(y - maze.cellZ(m.getZ())) < 4) near = true;
                    }
                    if (near) continue;
                    p.teleportTo(maze.cx(x), maze.floorY() + 1, maze.cz(y));
                    break;
                }
                p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 30, 0, false, false, false));
                level.playSound(null, p.blockPosition(), SoundEvents.DEEPSLATE_BRICKS_BREAK, SoundSource.HOSTILE, 2.0f, 0.4f);
            }
            case SHRIEK -> {                                               // the shrieker wails: everything within 40 steps comes to this cell
                level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.HOSTILE, 1.5f, 0.6f);
                p.displayClientMessage(Component.literal("Something shrieked."), true);
                noise(cx, cy, 40);
            }
            case RATTLE -> {                                               // chains crash down: the nearer hunters come
                level.playSound(null, p.blockPosition(), SoundEvents.CHAIN_BREAK, SoundSource.HOSTILE, 2.0f, 0.5f);
                level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1.5f, 0.5f);
                noise(cx, cy, 20);
            }
            case DECOY -> {                                                // the hunter's cry, from the wrong place
                int x = rnd.nextInt(Maze.N), y = rnd.nextInt(Maze.N);
                level.playSound(null, BlockPos.containing(maze.cx(x), maze.floorY() + 2, maze.cz(y)), SCREAM, SoundSource.HOSTILE, 3.0f, DEEP);
                noise(x, y, 12);
                level.playSound(null, p.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0f, 0.8f);
            }
        }
    }

    private void hunt(ServerPlayer p) {
        int pcx = maze.cellX(p.getX()), pcy = maze.cellZ(p.getZ());
        int[][] walk = maze.distances(pcx, pcy);
        hunters.removeIf(h -> body(h) == null);
        if (age >= nextHunter && hunters.size() < MAX) {
            Hunter h = spawn(walk);
            if (h != null) {
                if (!hunters.isEmpty()) p.displayClientMessage(Component.literal("Another one wakes."), true);
                hunters.add(h);
            }
            nextHunter = age + 20 * (unquiet ? WAKE * 4 / 5 : WAKE);
        }
        for (Hunter h : new ArrayList<>(hunters)) {
            Mob m = body(h);
            if (m != null) step(h, m, p, walk, pcx, pcy);
        }
    }

    private void step(Hunter h, Mob m, ServerPlayer p, int[][] walk, int pcx, int pcy) {
        int mcx = maze.cellX(m.getX()), mcy = maze.cellZ(m.getZ());
        int steps = walk[mcx][mcy] < 0 ? 99 : walk[mcx][mcy];
        // it does not know where the player is: it hears them close by (less when sneaking, more when sprinting) or sees their torch down a straight open corridor
        int hear = (p.isShiftKeyDown() ? 2 : p.isSprinting() ? 6 : 4) + (h.bot ? 2 : 0);
        boolean spots = steps <= hear || torchLit && steps <= 10 && straight(mcx, mcy, pcx, pcy);
        if (spots) {
            if (h.state != 2) {
                if (h.bot) Dread.play(level, rnd, m.blockPosition(), 2.0f, 0.85f, Dread.SPOTTED);
                else level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 3.0f, DEEP);
                if (h.bot) Dread.play(level, rnd, m.blockPosition(), 1.5f, 0.8f, Dread.STING);
                h.nextScream = age + 20 * 14;
            }
            h.state = 2;
            h.lostFor = 0;
            h.tx = pcx;
            h.ty = pcy;
        } else if (h.state == 2 && ++h.lostFor > (h.bot ? 20 * 25 : 20 * 8)) h.state = 1;                    // lost them: it searches where it last knew them
        boolean atTarget = mcx == h.tx && mcy == h.ty;
        if (atTarget && !spots && (h.state != 0 || h.tx < 0) || h.tx < 0) {
            h.state = 0;
            roamTarget(h, mcx, mcy, pcx, pcy);
        }
        if (h.map == null || h.mapX != h.tx || h.mapY != h.ty || h.mapShift != shifts) {
            h.map = maze.distances(h.tx, h.ty);
            h.mapX = h.tx;
            h.mapY = h.ty;
            h.mapShift = shifts;
        }
        // where to: the player themselves once in their cell; otherwise down the walk to the next cell, keeping to the corridor's middle lane so it never clips a corner
        if (mcx == h.tx && mcy == h.ty) h.waypoint = spots ? new Vec3(p.getX(), m.getY(), p.getZ()) : new Vec3(maze.cx(mcx), m.getY(), maze.cz(mcy));
        else {
            int nx = mcx, ny = mcy, best = h.map[mcx][mcy] < 0 ? Integer.MAX_VALUE : h.map[mcx][mcy];
            for (int d = 0; d < 4; d++) {
                int tx = mcx + DX4[d], ty = mcy + DY4[d];
                if (tx >= 0 && ty >= 0 && tx < Maze.N && ty < Maze.N && maze.open(mcx, mcy, d) && h.map[tx][ty] >= 0 && h.map[tx][ty] < best) {
                    best = h.map[tx][ty];
                    nx = tx;
                    ny = ty;
                }
            }
            double lane = nx != mcx ? Math.abs(m.getZ() - maze.cz(mcy)) : Math.abs(m.getX() - maze.cx(mcx));
            if (nx == mcx && ny == mcy || lane > 0.25) h.waypoint = new Vec3(maze.cx(mcx), m.getY(), maze.cz(mcy));
            else h.waypoint = new Vec3(maze.cx(nx), m.getY(), maze.cz(ny));
        }
        boolean moving = h.lastPos != null && Math.hypot(m.getX() - h.lastPos.x, m.getZ() - h.lastPos.z) > 0.04;
        unstick(h, m, mcx, mcy);
        if (m instanceof ShyGuy sg) sg.mode(h.state == 2 ? 2 : 1);
        if (moving && age >= h.nextStep) {                                       // heavy steps, Cave Dweller's, pitched down
            Dread.play(level, rnd, m.blockPosition(), h.state == 2 ? 1.3f : 0.9f, 0.8f + rnd.nextFloat() * 0.1f, Dread.STEP);
            h.nextStep = age + (h.state == 2 ? 6 : 11);
        }
        if (h.state == 2 && age >= h.nextScream) {
            if (h.bot) Dread.play(level, rnd, m.blockPosition(), 1.8f, 0.8f, Dread.CHASE);
            else level.playSound(null, m.blockPosition(), SCREAM, SoundSource.HOSTILE, 3.0f, DEEP + rnd.nextFloat() * 0.05f);
            h.nextScream = age + 20 * (h.bot ? 6 + rnd.nextInt(3) : 10 + rnd.nextInt(8));
        }
        if (h.state == 0 && age >= h.nextCry) {
            if (h.bot) Dread.play(level, rnd, m.blockPosition(), 1.5f, 0.8f, Dread.AMBIENT);
            else level.playSound(null, m.blockPosition(), CRY, SoundSource.HOSTILE, 2.0f, DEEP + rnd.nextFloat() * 0.08f);
            h.nextCry = age + 20 * (14 + rnd.nextInt(16));
        }
        double speed = (h.state == 2 ? (h.bot ? BOT_CHASE : CHASE) : h.state == 1 ? (h.bot ? BOT_SEARCH : SEARCH) : (h.bot ? BOT_STALK : STALK)) * (1.0 + age / (20.0 * 60.0) * 0.02) * (unquiet ? 1.15 : 1.0);
        if (m instanceof ShyGuy sg) sg.go(h.waypoint, speed);
        else drive(m, h.waypoint, speed);
        double dx = m.getX() - p.getX(), dz = m.getZ() - p.getZ();
        if (dx * dx + dz * dz < 1.7 * 1.7 && Math.abs(m.getY() - p.getY()) < 3.5) caught(p, m);
    }

    /** A borrowed body has no AI of ours: it is walked there in a straight line, as the Shy Guy is. */
    private static void drive(Mob m, Vec3 to, double blocksPerSecond) {
        Vec3 d = new Vec3(to.x - m.getX(), 0, to.z - m.getZ());
        double len = d.length();
        if (len < 0.02) return;
        Vec3 dir = d.scale(1.0 / len);
        m.move(net.minecraft.world.entity.MoverType.SELF, dir.scale(Math.min(len, blocksPerSecond / 20.0)));
        m.setDeltaMovement(Vec3.ZERO);
        float yaw = (float) (net.minecraft.util.Mth.atan2(dir.z, dir.x) * (180.0 / Math.PI)) - 90.0F;
        m.setYRot(yaw);
        m.yBodyRot = yaw;
        m.yHeadRot = yaw;
    }

    /** A clear corridor from one cell to another in a straight line (same row or column)? */
    private boolean straight(int ax, int ay, int bx, int by) {
        if (ax != bx && ay != by) return false;
        int d = ax != bx ? (bx > ax ? 0 : 2) : (by > ay ? 1 : 3);
        int x = ax, y = ay;
        while (x != bx || y != by) {
            if (!maze.open(x, y, d)) return false;
            x += DX4[d];
            y += DY4[d];
        }
        return true;
    }

    /** A new place to roam to: mostly anywhere, now and then somewhere near the player (it does not know where they are, but it hunts these halls). */
    private void roamTarget(Hunter h, int mcx, int mcy, int pcx, int pcy) {
        for (int tries = 0; tries < 40; tries++) {
            int x, y;
            if (rnd.nextInt(10) < 3) {
                x = Math.max(0, Math.min(Maze.N - 1, pcx + rnd.nextInt(11) - 5));
                y = Math.max(0, Math.min(Maze.N - 1, pcy + rnd.nextInt(11) - 5));
            } else {
                x = rnd.nextInt(Maze.N);
                y = rnd.nextInt(Maze.N);
            }
            if (Math.abs(x - mcx) + Math.abs(y - mcy) < 5) continue;
            h.tx = x;
            h.ty = y;
            return;
        }
        h.tx = rnd.nextInt(Maze.N);
        h.ty = rnd.nextInt(Maze.N);
    }

    private static final int[] DX4 = {1, 0, -1, 0}, DY4 = {0, 1, 0, -1};

    /** It cannot be held up: if it has hardly moved for half a second it is put back on its cell's centre, and if that does not free it, on the next cell's. */
    private void unstick(Hunter h, Mob m, int mcx, int mcy) {
        if (h.lastPos != null && Math.hypot(m.getX() - h.lastPos.x, m.getZ() - h.lastPos.z) < STALK / 20.0 * 0.25) h.stuck++;
        else {
            h.stuck = 0;
            if (h.lastPos != null) h.stuckAgain = Math.max(0, h.stuckAgain - 1);
        }
        h.lastPos = m.position();
        if (h.stuck < 10) return;
        h.stuck = 0;
        h.stuckAgain++;
        Vec3 to = h.stuckAgain >= 3 && h.waypoint != null ? h.waypoint : new Vec3(maze.cx(mcx), m.getY(), maze.cz(mcy));
        m.setPos(to.x, m.getY(), to.z);
        h.lastPos = m.position();
    }

    private void caught(ServerPlayer p, Mob m) {
        caught = CATCH_DELAY;
        if (m instanceof ShyGuy sg) {
            sg.go(null, 0);
            sg.mode(2);
        }
        Dread.play(level, rnd, m.blockPosition(), 2.0f, 0.8f, Dread.BONES);
        level.playSound(null, p.blockPosition(), KILL, SoundSource.HOSTILE, 2.0f, 0.8f);
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false, false));
    }

    /** A hunter wakes somewhere well away from the player. */
    @Nullable
    private Hunter spawn(int[][] fromPlayer) {
        List<int[]> cells = new ArrayList<>();
        int far = 0;
        for (int x = 0; x < Maze.N; x++)
            for (int y = 0; y < Maze.N; y++) {
                far = Math.max(far, fromPlayer[x][y]);
                if (fromPlayer[x][y] >= 8 && !(x == payX && y == payY)) cells.add(new int[]{x, y});
            }
        if (cells.isEmpty()) return null;
        int[] c = cells.get(rnd.nextInt(cells.size()));
        List<EntityType<?>> bots = spawned > 0 ? Dread.bots() : List.of();
        boolean bot = !bots.isEmpty() && rnd.nextInt(10) < 7;                    // the first is always the Shy Guy
        Mob m;
        if (bot) {
            m = (Mob) bots.get(rnd.nextInt(bots.size())).create(level);
            if (m == null) return null;
            m.setNoAi(true);
            m.setNoGravity(true);
            m.setInvulnerable(true);
            m.setPersistenceRequired();
            m.setSilent(true);                                                    // its own voice is ours to place
        } else {
            m = MemoryEntities.SHY_GUY.get().create(level);
            if (m == null) return null;
            ((ShyGuy) m).mode(1);
        }
        spawned++;
        m.moveTo(maze.cx(c[0]), maze.floorY() + 1, maze.cz(c[1]), 0f, 0f);
        m.addTag(MemoryRealm.TAG);
        level.addFreshEntity(m);
        if (bot) Dread.play(level, rnd, m.blockPosition(), 2.0f, 0.8f, Dread.GLITCH);
        else level.playSound(null, m.blockPosition(), SPAWN, SoundSource.HOSTILE, 3.0f, DEEP);
        Hunter h = new Hunter();
        h.id = m.getUUID();
        h.bot = bot;
        h.nextCry = age + 20 * 8;
        GroidCinematics.LOG.info("[memory] a hunter wakes: {}", net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(m.getType()));
        return h;
    }

    // ---- for tests ----

    public ShyGuy monsterNow() {
        for (Hunter h : hunters) if (body(h) instanceof ShyGuy sg) return sg;
        return null;
    }

    public int hunterCount() {
        return hunters.size();
    }

    public Goal goalKind() {
        return goal;
    }

    /** Tests: the animal goal is moved to the player (they teleport; the leash would have pulled it along). */
    public void devBring(ServerPlayer p) {
        Mob a = animal();
        if (a != null) a.teleportTo(p.getX(), p.getY(), p.getZ());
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
        for (Hunter h : hunters) {
            Mob m = body(h);
            if (m != null) m.setPos(p.getX(), m.getY(), p.getZ());
        }
        hunt(p);
    }
}
