package com.groid.cinematics.memory.delve;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How a reward stands in the world (docs/delve/GRAND_ROOMS.md, "Rewards"): not a plain block with an icon, but a small shrine whose look says what it is
 * worth before the player reads anything. Each tier has its own base, its own furniture on the four diagonals (the four sides stay open, so it is always
 * walked onto), its own light and its own breath of particles; the rarer ones call out (a chime, a beam seen across a cavern). Every block it changes is
 * put back when it is taken.
 */
final class Shrines {
    private Shrines() {}

    enum Tier {
        /** A choice of the run (a boon, a route, a service): plain, quiet. */
        CHOICE(Blocks.POLISHED_DEEPSLATE, null, ChatFormatting.WHITE),
        /** A cache, a shop's ware: a little worth stopping for. */
        COMMON(Blocks.BARREL, Blocks.CANDLE, ChatFormatting.YELLOW),
        /** A sealed cache, the coffers, a find off the way. */
        UNCOMMON(Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.LANTERN, ChatFormatting.GREEN),
        /** A trial's prize, a hard-won find: a beam of light over it. */
        RARE(Blocks.GILDED_BLACKSTONE, Blocks.SOUL_LANTERN, ChatFormatting.AQUA),
        /** A secret, an optional boss's challenge: something that should not be there. */
        SPECIAL(Blocks.CRYING_OBSIDIAN, Blocks.AMETHYST_CLUSTER, ChatFormatting.LIGHT_PURPLE),
        /** The vault, the run's great prizes: seen from across the room. */
        MAJOR(Blocks.GOLD_BLOCK, Blocks.END_ROD, ChatFormatting.GOLD);

        final Block base;
        final Block corner;
        final ChatFormatting colour;

        Tier(Block base, Block corner, ChatFormatting colour) {
            this.base = base;
            this.corner = corner;
            this.colour = colour;
        }

        static Tier of(String s) {
            for (Tier t : values()) if (t.name().equalsIgnoreCase(s)) return t;
            return COMMON;
        }
    }

    private static final int[][] DIAG = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

    /** Raises the shrine at {@code at} (where the player stands to take it); returns every block it changed, to put back. */
    static Map<BlockPos, BlockState> raise(ServerLevel level, BlockPos at, Tier t) {
        Map<BlockPos, BlockState> was = new LinkedHashMap<>();
        set(level, was, at.below(), t.base.defaultBlockState());
        if (t == Tier.MAJOR || t == Tier.RARE) {                                            // an inlay round the base: a step of worth
            Block ring = t == Tier.MAJOR ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS;
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++) {
                    if (a == 0 && b == 0) continue;
                    BlockPos q = at.offset(a, -1, b);
                    if (solid(level, q) && level.getBlockState(q.above()).isAir()) set(level, was, q, ring.defaultBlockState());
                }
        }
        if (t.corner != null)
            for (int[] d : DIAG) {
                BlockPos q = at.offset(d[0], 0, d[1]);
                if (!level.getBlockState(q).isAir() || !solid(level, q.below())) continue;
                BlockState s = t.corner.defaultBlockState();
                if (s.hasProperty(CandleBlock.LIT)) s = s.setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 1 + (Math.abs(q.getX() + q.getZ()) % 3));
                if (s.hasProperty(LanternBlock.HANGING)) s = s.setValue(LanternBlock.HANGING, false);
                set(level, was, q, s);
            }
        if (t == Tier.MAJOR) {
            level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.4f, 1.0f);
            level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, at.getX() + 0.5, at.getY() + 1.2, at.getZ() + 0.5, 40, 0.4, 0.8, 0.4, 0.25);
        } else if (t == Tier.SPECIAL) {
            level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.2f, 0.7f);
        } else if (t == Tier.RARE) {
            level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4f, 1.2f);
        }
        return was;
    }

    /** What a standing shrine breathes, every half second ({@code age}: the run's ticks). The rarer, the further it is seen. */
    static void breathe(ServerLevel level, BlockPos at, Tier t, int age) {
        double x = at.getX() + 0.5, y = at.getY(), z = at.getZ() + 0.5;
        boolean near = false;                                                                  // nothing shows from afar: a find is found by looking, not by its glow
        for (net.minecraft.server.level.ServerPlayer sp : level.players()) if (sp.distanceToSqr(x, y, z) < 36) near = true;
        if (!near) return;
        switch (t) {
            case CHOICE -> level.sendParticles(ParticleTypes.ENCHANT, x, y + 1.2, z, 3, 0.3, 0.3, 0.3, 0.4);
            case COMMON -> level.sendParticles(ParticleTypes.WAX_ON, x, y + 0.4, z, 2, 0.35, 0.2, 0.35, 0.02);
            case UNCOMMON -> level.sendParticles(dust(0x6CE06C, 1.1f), x, y + 0.3, z, 4, 0.35, 0.5, 0.35, 0);
            case RARE -> {
                
                level.sendParticles(ParticleTypes.END_ROD, x, y + 1, z, 1, 0.25, 0.3, 0.25, 0.01);
                if (age % 80 == 0) level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.9f, 1.4f);
            }
            case SPECIAL -> {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, x, y + 0.5, z, 6, 0.3, 0.6, 0.3, 0.02);
                level.sendParticles(ParticleTypes.WITCH, x, y + 1.4, z, 1, 0.2, 0.2, 0.2, 0);
                if (age % 100 == 0) level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.7f, 0.6f);
            }
            case MAJOR -> {
                
                level.sendParticles(ParticleTypes.GLOW, x, y + 0.8, z, 2, 0.4, 0.4, 0.4, 0.01);
                if (age % 60 == 0) level.playSound(null, at, SoundEvents.BEACON_AMBIENT, SoundSource.BLOCKS, 1.0f, 1.3f);
            }
        }
    }

    /** The sound of taking it: the rarer, the grander. */
    static SoundEvent taken(Tier t) {
        return switch (t) {
            case CHOICE -> SoundEvents.ENCHANTMENT_TABLE_USE;
            case COMMON -> SoundEvents.BARREL_OPEN;
            case UNCOMMON -> SoundEvents.CHEST_OPEN;
            case RARE -> SoundEvents.AMETHYST_BLOCK_BREAK;
            case SPECIAL -> SoundEvents.ENDER_CHEST_OPEN;
            case MAJOR -> SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
        };
    }

    private static void beam(ServerLevel level, double x, double y, double z, ParticleOptions p, int h) {
        for (net.minecraft.server.level.ServerPlayer sp : level.players())                    // forced: seen from across a cavern
            for (int k = 1; k <= h; k++) level.sendParticles(sp, p, true, x, y + k, z, 1, 0.05, 0.2, 0.05, 0);
    }

    private static DustParticleOptions dust(int rgb, float size) {
        return new DustParticleOptions(new Vector3f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), size);
    }

    private static boolean solid(ServerLevel level, BlockPos q) {
        return level.getBlockState(q).isSolidRender(level, q);
    }

    private static void set(ServerLevel level, Map<BlockPos, BlockState> was, BlockPos q, BlockState s) {
        was.putIfAbsent(q.immutable(), level.getBlockState(q));
        level.setBlock(q, s, 2);
    }

    /** Puts back what {@link #raise} changed, last first. */
    static void lower(ServerLevel level, Map<BlockPos, BlockState> was) {
        var keys = new java.util.ArrayList<>(was.keySet());
        java.util.Collections.reverse(keys);
        for (BlockPos q : keys) level.setBlock(q, was.get(q), 2);
    }
}
