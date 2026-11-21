package com.groid.cinematics.memory.delve;

import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What a room does while it is fought (docs/delve/ROOMS.md). A room's template carries data markers: structure blocks in DATA mode whose metadata names an event and
 * its arguments ({@code "pulse every=60 phase=20"}). {@link Floor} reads them when it places the room and puts {@code base} in their place; this runs them from the
 * moment the doors bar until the room is cleared, then puts everything back.
 * <ul>
 * <li>{@code pulse every phase len from base}: a redstone block for {@code len} ticks every {@code every}: it fires the dispensers, pistons and trap blocks it touches
 * (Asterion's fire burst and spewer, Legendary Monsters' spike traps, Hadean Breathe's flame traps).</li>
 * <li>{@code crumble r depth at}: when wave {@code at} comes the floor within {@code r} of it cracks, then falls away.</li>
 * <li>{@code rise fluid h r every from}: lava or water fills the basin within {@code r} one layer every {@code every} ticks, {@code h} layers at most; drained when
 * the room is cleared.</li>
 * <li>{@code lights at flicker}: when wave {@code at} comes every light in the room goes out ({@code flicker}: they stutter back now and then) until it is cleared.</li>
 * </ul>
 */
final class RoomEvents {
    /** A data marker: an event, its arguments, and where it stands in the world. */
    record Mark(String kind, Map<String, String> args, BlockPos pos) {
        int i(String k, int def) {
            try {
                return args.containsKey(k) ? Integer.parseInt(args.get(k)) : def;
            } catch (NumberFormatException e) {
                return def;
            }
        }

        String s(String k, String def) {
            return args.getOrDefault(k, def);
        }
    }

    /** {@code "kind a=1 b=x"}, or null when the metadata names no event. */
    static Mark parse(String meta, BlockPos pos) {
        String[] w = meta.trim().split("\\s+");
        if (w.length == 0 || w[0].isEmpty()) return null;
        Map<String, String> args = new LinkedHashMap<>();
        for (int i = 1; i < w.length; i++) {
            int eq = w[i].indexOf('=');
            if (eq > 0) args.put(w[i].substring(0, eq).toLowerCase(Locale.ROOT), w[i].substring(eq + 1));
        }
        return new Mark(w[0].toLowerCase(Locale.ROOT), args, pos.immutable());
    }

    static BlockState state(String spec) {
        try {
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), spec, false).blockState();
        } catch (Exception e) {
            return Blocks.AIR.defaultBlockState();
        }
    }

    private final ServerLevel level;
    private final Floor.Chamber room;
    private final RandomSource r;
    private final Map<BlockPos, Integer> pulseOff = new HashMap<>();
    private final Map<BlockPos, BlockState> dark = new HashMap<>(), filled = new HashMap<>();
    private final List<Fall> falls = new ArrayList<>();
    private final Map<FallingBlockEntity, Integer> debris = new HashMap<>();
    private final int[] risen;
    private int t, wave;
    private boolean lightsOut;

    /** A crumbling floor: cracking from {@code warn}, the cells falling one by one after. */
    private record Fall(List<BlockPos> cells, int warn) {}

    RoomEvents(ServerLevel level, Floor.Chamber room, RandomSource r) {
        this.level = level;
        this.room = room;
        this.r = r;
        this.risen = new int[room.events.size()];
    }

    boolean any() {
        return !room.events.isEmpty();
    }

    /** A wave is let loose: {@code n} counts from 1. */
    void wave(int n) {
        wave = n;
        for (Mark m : room.events) {
            if (m.kind().equals("crumble") && m.i("at", 2) == n) crumble(m);
            if (m.kind().equals("lights") && m.i("at", 2) == n) lightsOut(m);
        }
    }

    void tick() {
        t++;
        for (int k = 0; k < room.events.size(); k++) {
            Mark m = room.events.get(k);
            switch (m.kind()) {
                case "pulse" -> {
                    int every = Math.max(4, m.i("every", 60));
                    if (wave >= m.i("from", 1) && (t + m.i("phase", 0)) % every == 0 && !pulseOff.containsKey(m.pos())) {
                        level.setBlock(m.pos(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
                        pulseOff.put(m.pos(), t + Math.max(2, m.i("len", 4)));
                    }
                }
                case "rise" -> {
                    int every = Math.max(20, m.i("every", 200));
                    if (wave >= m.i("from", 1) && risen[k] < m.i("h", 2) && t % every == every / 2) rise(m, risen[k]++);
                }
                default -> {}
            }
        }
        for (var it = pulseOff.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            if (t < e.getValue()) continue;
            Mark m = mark(e.getKey());
            level.setBlock(e.getKey(), m == null ? Blocks.AIR.defaultBlockState() : state(m.s("base", "minecraft:air")), 3);
            it.remove();
        }
        for (var it = falls.iterator(); it.hasNext(); ) {
            Fall f = it.next();
            if (t < f.warn()) {
                if (t % 4 == 0) for (BlockPos p : f.cells()) if (r.nextInt(6) == 0) crack(p);
                continue;
            }
            for (int n = 0; n < 3 && !f.cells().isEmpty(); n++) {
                BlockPos p = f.cells().remove(f.cells().size() - 1);
                BlockState s = level.getBlockState(p);
                if (!s.isAir() && s.getFluidState().isEmpty()) {
                    FallingBlockEntity e = FallingBlockEntity.fall(level, p, s);
                    e.dropItem = false;
                    debris.put(e, t + 30);                                                      // gone before it lands on anything below
                }
            }
            if (f.cells().isEmpty()) it.remove();
        }
        debris.entrySet().removeIf(e -> {
            if (t < e.getValue() && e.getKey().isAlive()) return false;
            e.getKey().discard();
            return true;
        });
        if (lightsOut && !dark.isEmpty() && t % 10 == 0) flicker();
    }

    /** The room is cleared (or the floor is going): pulses off, the flood drained, the lights back. */
    void end() {
        for (BlockPos p : pulseOff.keySet()) {
            Mark m = mark(p);
            level.setBlock(p, m == null ? Blocks.AIR.defaultBlockState() : state(m.s("base", "minecraft:air")), 3);
        }
        pulseOff.clear();
        for (BlockPos p : filled.keySet()) if (!level.getFluidState(p).isEmpty()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        filled.clear();
        BoundingBox b = room.box();                                                            // the fluid that ran out of the basin
        for (Mark m : room.events) if (m.kind().equals("rise")) {
            int rad = m.i("r", 6) + 3;
            for (BlockPos p : BlockPos.betweenClosed(m.pos().offset(-rad, 0, -rad), m.pos().offset(rad, m.i("h", 2) + 1, rad)))
                if (b.isInside(p) && !level.getFluidState(p).isEmpty() && !level.getFluidState(p).isSource()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        }
        for (var e : dark.entrySet()) level.setBlock(e.getKey(), e.getValue(), 3);
        dark.clear();
        lightsOut = false;
        falls.clear();
        for (FallingBlockEntity e : debris.keySet()) e.discard();
        debris.clear();
    }

    private Mark mark(BlockPos p) {
        for (Mark m : room.events) if (m.pos().equals(p)) return m;
        return null;
    }

    private void crumble(Mark m) {
        int rad = m.i("r", 3), depth = Math.max(1, m.i("depth", 1));
        List<BlockPos> cells = new ArrayList<>();
        for (int dy = 0; dy < depth; dy++)
            for (int x = -rad; x <= rad; x++)
                for (int z = -rad; z <= rad; z++) {
                    if (x * x + z * z > rad * rad + rad) continue;
                    BlockPos p = m.pos().offset(x, -dy, z);
                    if (room.box().isInside(p) && !level.getBlockState(p).isAir()) cells.add(p);
                }
        Collections.shuffle(cells, new java.util.Random(r.nextLong()));
        cells.sort((a, b) -> Integer.compare(b.getY(), a.getY()));                              // cells are taken from the end: the lowest layer goes first, so nothing lands
        falls.add(new Fall(cells, t + 50));
        level.playSound(null, m.pos(), SoundEvents.DEEPSLATE_BREAK, SoundSource.BLOCKS, 2f, 0.5f);
        level.playSound(null, m.pos(), SoundEvents.WARDEN_ROAR, SoundSource.AMBIENT, 0.25f, 1.8f);
    }

    private void crack(BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir()) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, s), p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 4, 0.3, 0.02, 0.3, 0.05);
        if (r.nextInt(5) == 0) level.playSound(null, p, SoundEvents.GRAVEL_BREAK, SoundSource.BLOCKS, 0.5f, 0.6f);
    }

    private void rise(Mark m, int layer) {
        String kind = m.s("fluid", "lava");
        BlockState fluid = switch (kind) {
            case "water" -> Blocks.WATER.defaultBlockState();
            case "acid" -> {                                                                          // Alex's Caves' acid, when it is installed
                BlockState acid = BuiltInRegistries.BLOCK.get(new ResourceLocation("alexscaves:acid")).defaultBlockState();
                yield acid.isAir() ? Blocks.WATER.defaultBlockState() : acid;
            }
            default -> Blocks.LAVA.defaultBlockState();
        };
        int rad = m.i("r", 6);
        BlockPos c = m.pos().above(layer);
        for (int x = -rad; x <= rad; x++)
            for (int z = -rad; z <= rad; z++) {
                if (x * x + z * z > rad * rad + rad) continue;
                BlockPos p = c.offset(x, 0, z);
                if (!room.box().isInside(p)) continue;
                BlockState s = level.getBlockState(p);
                if (s.isAir() || (!s.getFluidState().isEmpty() && !s.getFluidState().isSource())) {
                    level.setBlock(p, fluid, 3);
                    filled.put(p.immutable(), s);
                }
            }
        level.playSound(null, c, fluid.is(Blocks.LAVA) ? SoundEvents.LAVA_AMBIENT : SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 2f, 0.6f);
    }

    private void lightsOut(Mark m) {
        BoundingBox b = room.box();
        for (BlockPos p : BlockPos.betweenClosed(b.minX(), b.minY(), b.minZ(), b.maxX(), b.maxY(), b.maxZ())) {
            BlockState s = level.getBlockState(p);
            if (s.getLightEmission(level, p) > 0 && s.getFluidState().isEmpty() && !s.is(Blocks.FIRE) && !s.is(Blocks.SOUL_FIRE) && !s.is(Blocks.MAGMA_BLOCK))
                dark.put(p.immutable(), s);
        }
        for (BlockPos p : dark.keySet()) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        lightsOut = m.s("flicker", "false").equals("true");
        level.playSound(null, m.pos(), SoundEvents.BEACON_DEACTIVATE, SoundSource.AMBIENT, 2f, 0.5f);
    }

    /** A few lights stutter on for a moment and die again. */
    private void flicker() {
        for (var e : dark.entrySet()) {
            boolean on = !level.getBlockState(e.getKey()).isAir();
            if (on) level.setBlock(e.getKey(), Blocks.AIR.defaultBlockState(), 2);
            else if (r.nextInt(14) == 0) level.setBlock(e.getKey(), e.getValue(), 2);
        }
    }
}
