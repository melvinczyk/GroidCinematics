package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * How a reward shows itself in the world (docs/delve/GRAND_ROOMS.md, "Rewards", 2026-11-12): no block under it and nothing to step on. What it gives hangs in
 * the air, turning and glowing in its tier's colour, over a gem of its tier with shards circling it; the rare ones stand in a cage of light. It is opened on
 * purpose, by a right-click (an interaction box round it), never by walking over it: then it rises, bursts, and the pick opens. Everything is a display
 * entity, so the room's blocks are never touched.
 */
final class Reliquary {
    private Reliquary() {}

    /** A tier's look: the gem under the reward, the shards round it (block, how many), the cage (or none), its glow, how big the reward hangs. */
    private record Look(Block core, float coreSize, Block shard, int shards, @Nullable Block cage, int glow, float icon) {}

    private static Look look(Shrines.Tier t) {
        return switch (t) {
            case CHOICE -> new Look(Blocks.AMETHYST_BLOCK, 0.3f, Blocks.AMETHYST_BLOCK, 0, null, 0xC9B3FF, 1.1f);
            case COMMON -> new Look(Blocks.RAW_GOLD_BLOCK, 0.34f, Blocks.GOLD_BLOCK, 3, null, 0xFFE07A, 1.15f);
            case UNCOMMON -> new Look(Blocks.EMERALD_BLOCK, 0.38f, Blocks.EMERALD_BLOCK, 4, null, 0x6CE06C, 1.25f);
            case RARE -> new Look(Blocks.DIAMOND_BLOCK, 0.42f, Blocks.PRISMARINE_BRICKS, 5, Blocks.LIGHT_BLUE_STAINED_GLASS, 0x6FD8FF, 1.35f);
            case SPECIAL -> new Look(Blocks.CRYING_OBSIDIAN, 0.34f, Blocks.AMETHYST_BLOCK, 6, Blocks.PURPLE_STAINED_GLASS, 0xD27CFF, 1.45f);
            case MAJOR -> new Look(Blocks.GOLD_BLOCK, 0.55f, Blocks.GOLD_BLOCK, 8, Blocks.YELLOW_STAINED_GLASS, 0xFFD24A, 1.8f);
        };
    }

    /** One standing reward: its parts (the first is the reward itself), the box that is clicked, and where it stands. */
    static final class Shown {
        final List<Entity> parts = new ArrayList<>();
        @Nullable Entity hit;
        final BlockPos at;
        final Shrines.Tier tier;

        Shown(BlockPos at, Shrines.Tier tier) {
            this.at = at;
            this.tier = tier;
        }

        void discard() {
            for (Entity e : parts) e.discard();
            if (hit != null) hit.discard();
        }
    }

    /** Raises a reward at {@code at} (the floor cell it stands over) showing {@code icon} (may be empty: the tier's gem alone). */
    static Shown raise(ServerLevel level, BlockPos at, Shrines.Tier tier, ItemStack icon) {
        Look l = look(tier);
        Shown s = new Shown(at, tier);
        double x = at.getX() + 0.5, y = at.getY(), z = at.getZ() + 0.5;
        if (!icon.isEmpty()) {
            CompoundTag t = new CompoundTag();
            t.putString("id", "minecraft:item_display");
            t.put("item", icon.save(new CompoundTag()));
            t.putString("item_display", "fixed");
            t.putInt("glow_color_override", l.glow);
            t.put("brightness", light());
            add(level, s, t, x, y + 1.45, z, true);
        }
        CompoundTag core = block(l.core);
        add(level, s, core, x, y + 0.45, z, false);
        for (int i = 0; i < l.shards; i++) add(level, s, block(l.shard), x, y + 0.75, z, false);
        if (l.cage != null) add(level, s, block(l.cage), x, y + 0.2, z, false);
        CompoundTag box = new CompoundTag();
        box.putString("id", "minecraft:interaction");
        box.putFloat("width", 1.3f);
        box.putFloat("height", 2.0f);
        box.putBoolean("response", true);
        Entity hit = EntityType.create(box, level).orElse(null);
        if (hit != null) {
            hit.setPos(x, y, z);
            level.addFreshEntity(hit);
            s.hit = hit;
        }
        pose(s, 0, 0);
        switch (tier) {
            case MAJOR -> {
                level.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.BLOCKS, 1.4f, 1.0f);
                level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, x, y + 1.2, z, 40, 0.4, 0.8, 0.4, 0.25);
            }
            case SPECIAL -> level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.2f, 0.7f);
            case RARE -> level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.4f, 1.2f);
            default -> level.sendParticles(ParticleTypes.WAX_ON, x, y + 1, z, 8, 0.3, 0.4, 0.3, 0.02);
        }
        return s;
    }

    /** The motion: every {@link #STEP} ticks each part is given its next pose, the client glides it there (display interpolation). */
    static final int STEP = 10;

    static void animate(Shown s, int age) {
        if (age % STEP == 0) pose(s, age / STEP, STEP);
    }

    private static void pose(Shown s, int n, int glide) {
        Look l = look(s.tier);
        int i = 0;
        boolean hasIcon = !s.parts.isEmpty() && s.parts.get(0).getType() == EntityType.ITEM_DISPLAY;
        float spin = (float) (n * Math.PI / 4);                                                     // an eighth of a turn a step
        if (hasIcon) {
            float bob = (float) Math.sin(n * 0.8) * 0.08f;
            transform(s.parts.get(i++), new Matrix4f().translate(0, bob, 0).rotateY(spin * 0.5f).scale(l.icon), glide);
        }
        float c = l.coreSize;
        transform(s.parts.get(i++), new Matrix4f().rotateY(-spin).rotateX(0.6155f).rotateZ(0.7854f).translate(-c / 2, -c / 2, -c / 2).scale(c), glide);
        for (int k = 0; k < l.shards; k++) {
            float a = spin + (float) (2 * Math.PI * k / l.shards), r = 0.7f + 0.1f * (s.tier.ordinal() / 2f), sh = 0.18f;
            float h = (float) Math.sin(n * 0.6 + k) * 0.15f;
            transform(s.parts.get(i++), new Matrix4f().rotateY(a).translate(r, h, 0).rotateY(spin * 2).translate(-sh / 2, -sh / 2, -sh / 2).scale(sh), glide);
        }
        if (l.cage != null) {
            float w = 0.95f, ht = 1.75f;
            transform(s.parts.get(i), new Matrix4f().rotateY(spin * 0.25f).translate(-w / 2, 0, -w / 2).scale(w, ht, w), glide);
        }
    }

    /** Taking it: it flies up and bursts. */
    static void burst(ServerLevel level, Shown s) {
        double x = s.at.getX() + 0.5, y = s.at.getY() + 1.2, z = s.at.getZ() + 0.5;
        level.sendParticles(ParticleTypes.END_ROD, x, y, z, 30 + s.tier.ordinal() * 10, 0.3, 0.4, 0.3, 0.15);
        level.sendParticles(ParticleTypes.FIREWORK, x, y + 0.4, z, 10 + s.tier.ordinal() * 8, 0.2, 0.2, 0.2, 0.2);
        if (s.tier.ordinal() >= Shrines.Tier.RARE.ordinal()) level.sendParticles(ParticleTypes.FLASH, x, y + 0.5, z, 1, 0, 0, 0, 0);
        level.playSound(null, s.at, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.BLOCKS, 1f, 1.4f);
    }

    // ---- display entities ----

    private static CompoundTag block(Block b) {
        CompoundTag t = new CompoundTag();
        t.putString("id", "minecraft:block_display");
        t.put("block_state", NbtUtils.writeBlockState(b.defaultBlockState()));
        t.put("brightness", light());
        return t;
    }

    private static CompoundTag light() {
        CompoundTag b = new CompoundTag();
        b.putInt("block", 15);
        b.putInt("sky", 15);
        return b;
    }

    private static void add(ServerLevel level, Shown s, CompoundTag t, double x, double y, double z, boolean glow) {
        Entity e = EntityType.create(t, level).orElse(null);
        if (e == null) return;
        e.setPos(x, y, z);
        if (glow) e.setGlowingTag(true);
        level.addFreshEntity(e);
        s.parts.add(e);
    }

    /** Sets a display's transformation, glided over {@code glide} ticks. */
    private static void transform(Entity e, Matrix4f m, int glide) {
        CompoundTag t = e.saveWithoutId(new CompoundTag());
        ListTag l = new ListTag();
        float[] v = new float[16];
        m.transpose().get(v);                                                                     // the tag is row-major
        for (float f : v) l.add(FloatTag.valueOf(f));
        t.put("transformation", l);
        t.putInt("interpolation_duration", glide);
        t.putInt("start_interpolation", 0);
        e.load(t);
    }
}
