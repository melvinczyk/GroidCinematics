package com.groid.cinematics.added.legend.arena;

import com.groid.cinematics.added.legend.LbEntities;
import com.groid.cinematics.added.legend.entity.MonumentStatueEntity;
import com.groid.cinematics.added.legend.entity.boss.LegendBoss;
import com.groid.cinematics.added.legend.event.FlightLockHandler;
import com.groid.cinematics.added.legend.event.NullStash;
import com.groid.cinematics.added.legend.monument.Legend;
import com.groid.cinematics.added.legend.monument.MonumentLayout;
import com.groid.cinematics.added.legend.monument.MonumentTrial;
import com.groid.cinematics.added.legend.monument.domain.Domain;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import org.joml.Vector3f;

/**
 * GROID: a Legendary Boss's own arena for one memory fight (docs/delve/MEMORY_HALL.md). The mod's Monument (its MonumentPiece: the stone ring of radius 20
 * with its wall, the six alcoves with each legend's statue and Notch's gilded finale, the spokes, BlackBone's pit) is built on the memory plot in an empty
 * sky, and the chosen legend's trial runs as the mod's MonumentTrial ran it: its statue stirs while its Domain reshapes the ring (the wave), the legend steps out,
 * its Domain rises; through the fight the legend is leashed to the ring and the fighter sealed inside it, and the Domain ticks and answers the legend's
 * wounds. Cut: the offerings and summoning, the progress, the aftermath's restoration messages (the Memory Hall owns the reward). Ours, not the mod's.
 */
public final class LegendArena {
    /** The Monument's footprint: half its side (31), its height over the floor (16), the foundation (16) and BlackBone's pit (4) under it. */
    public static final int HALF = 31, UP = 17, DOWN = 21;
    private static final int EMERGE_TICK = Domain.waveTicks() + 8, RISE_TICK = EMERGE_TICK + 6;
    private static final List<Fight> FIGHTS = new ArrayList<>();
    private static boolean hooked;

    private LegendArena() {}

    /** One fight: the trial, its domain, the legend once it has stepped out. */
    public static final class Fight {
        final ServerLevel level;
        final BlockPos center;
        final Legend legend;
        final MonumentTrial trial;
        final Domain domain;
        final UUID player;
        @Nullable UUID statue, boss;
        final Set<UUID> sealed = new HashSet<>();
        int age;
        boolean fighting, over;

        Fight(ServerLevel level, BlockPos center, Legend legend, ServerPlayer player) {
            this.level = level;
            this.center = center;
            this.legend = legend;
            this.trial = new MonumentTrial(level, center, legend);
            this.domain = legend.createDomain(trial);
            this.player = player.getUUID();
        }

        /** The legend, once it has stepped out of its statue (null before, and after it is gone). */
        @Nullable
        public LegendBoss boss() {
            return boss != null && level.getEntity(boss) instanceof LegendBoss b && !b.isRemoved() ? b : null;
        }

        /** Where the fighter starts: on the ring's entrance spoke (90°), facing the middle. */
        public Vec3 start() {
            return MonumentLayout.ringPoint(center, 90.0D, 15.0D);
        }

        /** The box to clear when the fight is over: the Monument, its foundation and the pit. */
        public AABB box() {
            return new AABB(center.offset(-HALF - 1, -DOWN, -HALF - 1), center.offset(HALF + 2, UP + 8, HALF + 2));
        }
    }

    public static Legend legend(String id) {
        return Legend.byId(id);
    }

    /** Builds the Monument with its floor at {@code center} and starts {@code legend}'s trial for {@code player}. The legend steps out about three seconds later. */
    public static Fight begin(ServerLevel level, BlockPos center, Legend legend, ServerPlayer player) {
        hook();
        if (!buildOwn(level, center, legend)) build(level, center);
        Fight f = new Fight(level, center, legend, player);
        for (MonumentStatueEntity s : level.getEntitiesOfClass(MonumentStatueEntity.class, new AABB(center).inflate(HALF + 2, 20, HALF + 2), s -> s.legend() == legend))
            f.statue = s.getUUID();
        FIGHTS.add(f);
        return f;
    }

    /** The fight is over (won, lost, left): the Domain's blocks go back, the statues and the Monument are gone, the fighter's flight and Null's stash restored. */
    public static void end(Fight f, @Nullable ServerPlayer p) {
        FIGHTS.remove(f);
        f.over = true;
        f.domain.end();
        for (Entity e : f.level.getEntities((Entity) null, f.box(), e -> !(e instanceof Player))) e.discard();
        if (p != null) {
            FlightLockHandler.release(p);
            NullStash.restore(p, true);
        }
    }

    /** True while a trial for this statue's legend runs (the statue stays awake). */
    public static boolean running(MonumentStatueEntity statue) {
        for (Fight f : FIGHTS)
            if (statue.getUUID().equals(f.statue)) return true;
        return false;
    }

    private static void hook() {
        if (hooked) return;
        hooked = true;
        MinecraftForge.EVENT_BUS.addListener(LegendArena::tick);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, LegendArena::damaged);
    }

    // ---- the trial (the original's MonumentTrial, its awakening and fight stages) ----------------------------------------------------------------

    private static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || FIGHTS.isEmpty()) return;
        for (Fight f : new ArrayList<>(FIGHTS)) {
            if (f.fighting) fight(f);
            else awaken(f);
            f.age++;
        }
    }

    private static void damaged(LivingDamageEvent e) {
        if (!(e.getEntity() instanceof LegendBoss b) || e.getAmount() <= 0) return;
        for (Fight f : FIGHTS)
            if (f.fighting && b.getUUID().equals(f.boss)) f.domain.onBossHurt(b, e.getAmount());
    }

    @Nullable
    private static MonumentStatueEntity statue(Fight f) {
        return f.statue != null && f.level.getEntity(f.statue) instanceof MonumentStatueEntity s ? s : null;
    }

    private static void awaken(Fight f) {
        MonumentStatueEntity statue = statue(f);
        Vec3 at = statue != null ? statue.position() : MonumentLayout.statuePos(f.center, f.legend);
        if (f.age == 0) {
            f.trial.broadcast(Component.translatable("message.legendarybosses.monument.stirs", f.legend.displayName().withStyle(f.legend.color())).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
            f.level.playSound(null, BlockPos.containing(at), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 3.0F, 0.5F);
            f.level.playSound(null, f.center, SoundEvents.AMBIENT_CAVE.value(), SoundSource.HOSTILE, 3.0F, 0.6F);
            f.domain.beginWave();
        }
        if (f.age < EMERGE_TICK) {
            f.domain.tickWave(f.age);
            if (f.age % 4 == 0) {
                f.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), at.x, at.y + 1.5D, at.z, 6, 0.4D, 0.8D, 0.4D, 0.1D);
                f.level.playSound(null, BlockPos.containing(at), SoundEvents.STONE_HIT, SoundSource.HOSTILE, 1.0F, 0.5F + f.age / 120.0F);
            }
        } else if (f.age == EMERGE_TICK) {
            emerge(f, statue, at);
        } else if (f.age == RISE_TICK) {
            f.domain.finishWave(f.boss());
            f.fighting = true;
            f.trial.broadcast(Component.translatable("message.legendarybosses.monument.domain." + f.legend.id()).withStyle(f.legend.color(), ChatFormatting.ITALIC));
            f.trial.broadcast(Component.translatable("message.legendarybosses.monument.sealed_arena").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }
    }

    private static void emerge(Fight f, @Nullable MonumentStatueEntity statue, Vec3 from) {
        if (statue != null) statue.setAwake(true);
        f.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()), from.x, from.y + 1.5D, from.z, 80, 0.5D, 1.2D, 0.5D, 0.2D);
        f.level.sendParticles(ParticleTypes.EXPLOSION, from.x, from.y + 1.5D, from.z, 2, 0.3D, 0.6D, 0.3D, 0.0D);
        f.level.playSound(null, BlockPos.containing(from), SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        f.level.playSound(null, BlockPos.containing(from), SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.0F, 0.6F);
        LegendBoss boss = f.legend.entityType().create(f.level);
        if (boss == null) return;
        Vec3 at = f.legend.hasAlcove() ? MonumentLayout.ringPoint(f.center, f.legend.angle(), 18.0D) : MonumentLayout.floorCenter(f.center);
        boss.moveTo(at.x, at.y, at.z, MonumentLayout.yawToward(f.center, at), 0.0F);
        boss.finalizeSpawn(f.level, f.level.getCurrentDifficultyAt(BlockPos.containing(at)), MobSpawnType.EVENT, null, null);
        f.level.addFreshEntity(boss);
        f.boss = boss.getUUID();
        ServerPlayer p = f.level.getServer().getPlayerList().getPlayer(f.player);
        if (p != null && p.level() == f.level && p.isAlive()) boss.setTarget(p);
        Vec3 a = from.add(0.0D, 1.5D, 0.0D), step = at.add(0.0D, 1.0D, 0.0D).subtract(a).scale(1.0D / 16.0D);
        for (int i = 0; i <= 16; i++) {
            Vec3 q = a.add(step.scale(i));
            f.level.sendParticles(ParticleTypes.LARGE_SMOKE, q.x, q.y, q.z, 2, 0.2D, 0.2D, 0.2D, 0.01D);
        }
    }

    private static void fight(Fight f) {
        LegendBoss boss = f.boss();
        if (boss == null || boss.isDeadOrDying()) return;
        List<ServerPlayer> fighters = new ArrayList<>();
        for (ServerPlayer p : f.level.players())
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && MonumentLayout.inArena(f.center, p.position(), 1.5D)) fighters.add(p);
        leash(f, boss);
        seal(f, fighters);
        if (!boss.showcaseLocked()) f.domain.tick(boss, fighters);
    }

    private static void leash(Fight f, LegendBoss boss) {
        double distance = MonumentLayout.horizontalDistance(f.center, boss.position()), dy = boss.getY() - f.center.getY();
        boolean out = distance > 22.0D || dy < -5.0D || dy > 24.0D, farOut = distance > 32.0D || dy < -12.0D || dy > 40.0D;
        if (out && (!boss.isMidMove() || farOut)) {
            double angle = Math.toDegrees(Math.atan2(boss.getZ() - (f.center.getZ() + 0.5D), boss.getX() - (f.center.getX() + 0.5D)));
            Vec3 back = MonumentLayout.ringPoint(f.center, angle, 15.0D);
            f.level.sendParticles(ParticleTypes.REVERSE_PORTAL, boss.getX(), boss.getY() + 1.0D, boss.getZ(), 30, 0.3D, 0.8D, 0.3D, 0.05D);
            boss.teleportTo(back.x, back.y, back.z);
            boss.setDeltaMovement(Vec3.ZERO);
            boss.getNavigation().stop();
            f.level.sendParticles(ParticleTypes.REVERSE_PORTAL, back.x, back.y + 1.0D, back.z, 30, 0.3D, 0.8D, 0.3D, 0.05D);
            f.level.playSound(null, BlockPos.containing(back), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2F, 0.5F);
        }
    }

    private static void seal(Fight f, List<ServerPlayer> fighters) {
        for (ServerPlayer p : fighters) f.sealed.add(p.getUUID());
        Integer rgb = f.legend.color().getColor();
        int c = rgb == null ? 0xFFFFFF : rgb;
        DustParticleOptions glow = new DustParticleOptions(new Vector3f((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F), 1.5F);
        if (f.age % 30 == 0)
            for (int a = 0; a < 360; a += 6)
                for (double h : new double[]{1.0D, 2.5D}) {
                    Vec3 q = MonumentLayout.ringPoint(f.center, a, 21.0D).add(0.0D, h - 1.0D, 0.0D);
                    f.level.sendParticles(glow, q.x, q.y, q.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
        for (Iterator<UUID> it = f.sealed.iterator(); it.hasNext(); ) {
            ServerPlayer p = f.level.getServer().getPlayerList().getPlayer(it.next());
            if (p == null || p.level() != f.level || !p.isAlive() || p.isCreative() || p.isSpectator()) continue;
            double distance = MonumentLayout.horizontalDistance(f.center, p.position());
            double angle = Math.toDegrees(Math.atan2(p.getZ() - (f.center.getZ() + 0.5D), p.getX() - (f.center.getX() + 0.5D)));
            if (distance > 45.0D) it.remove();
            else if (distance > 21.0D) {
                Vec3 back = MonumentLayout.ringPoint(f.center, angle, 19.8D);
                p.teleportTo(back.x, Math.max(p.getY(), f.center.getY() + 1.0D), back.z);
                p.setDeltaMovement(MonumentLayout.floorCenter(f.center).subtract(back).multiply(1.0D, 0.0D, 1.0D).normalize().scale(0.5D));
                p.hurtMarked = true;
                f.level.playSound(null, p.blockPosition(), SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 1.0F, 1.6F);
                p.displayClientMessage(Component.translatable("message.legendarybosses.monument.sealed_in").withStyle(f.legend.color()), true);
                wall(f, glow, angle, p.getY());
            } else if (distance > 18.0D && f.age % 4 == 0) wall(f, glow, angle, p.getY());
        }
    }

    private static void wall(Fight f, DustParticleOptions glow, double angle, double y) {
        for (double a = angle - 14.0D; a <= angle + 14.0D; a += 2.0D)
            for (double h = -0.5D; h <= 3.0D; h += 0.7D) {
                Vec3 q = MonumentLayout.ringPoint(f.center, a, 21.0D);
                f.level.sendParticles(glow, q.x, y + h, q.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
    }

    // ---- the Monument (the original's MonumentPiece, placed at once instead of chunk by chunk) ----------------------------------------------------

    /** A legend's own arena ({@code structures/memory/arena/legend_<id>.nbt}, 63 across, its floor {@link #OWN_FLOOR} up from its foot): the same ring of 20 round the middle
     *  that the trial's leash, seal and Domain need, the legend's statue on its plinth in its alcove (at {@link MonumentLayout#pedestal}). Built by hand
     *  ({@code tools/hand_builds/memory_legend_*.py}). */
    public static final int OWN_FLOOR = 6;

    /** Places {@code legend}'s own arena with its floor at {@code center} and only that legend's statue; false when it has none (the Monument serves). */
    static boolean buildOwn(ServerLevel level, BlockPos center, Legend legend) {
        var t = level.getStructureManager().get(com.groid.cinematics.GroidCinematics.id("memory/arena/legend_" + legend.id()));
        if (t.isEmpty() || !legend.hasAlcove()) return false;
        BlockPos at = center.offset(-HALF, -OWN_FLOOR, -HALF);
        t.get().placeInWorld(level, at, at, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), level.random, 2);
        Vec3 pos = MonumentLayout.statuePos(center, legend);
        MonumentStatueEntity statue = LbEntities.MONUMENT_STATUE.get().create(level);
        if (statue != null) {
            statue.setup(legend, center);
            statue.moveTo(pos.x, pos.y, pos.z, MonumentLayout.yawToward(center, pos), 0.0F);
            level.addFreshEntity(statue);
        }
        return true;
    }

    /** Places the Monument with its floor at {@code center}: on a memory plot (empty sky) the foundation is its own, and so are its six statues. */
    public static void build(ServerLevel level, BlockPos center) {
        for (int x = center.getX() - HALF; x <= center.getX() + HALF; x++)
            for (int z = center.getZ() - HALF; z <= center.getZ() + HALF; z++) column(level, center, x, z);
        for (Legend legend : Legend.values()) {
            if (!legend.hasAlcove()) continue;
            Vec3 at = MonumentLayout.statuePos(center, legend);
            MonumentStatueEntity statue = LbEntities.MONUMENT_STATUE.get().create(level);
            if (statue != null) {
                statue.setup(legend, center);
                statue.moveTo(at.x, at.y, at.z, MonumentLayout.yawToward(center, at), 0.0F);
                level.addFreshEntity(statue);
            }
        }
        com.groid.cinematics.added.legend.monument.BlackBonePit.dig(level, center);
    }

    private static void column(ServerLevel level, BlockPos c, int x, int z) {
        int dx = x - c.getX(), dz = z - c.getZ();
        double r = Math.sqrt(dx * dx + dz * dz), angle = Math.toDegrees(Math.atan2(dz, dx));
        int y0 = c.getY();
        Legend alcove = alcoveAt(dx, dz);
        if (r < 23.5D || alcove != null) {
            for (int y = y0 + 1; y <= y0 + 16; y++) set(level, x, y, z, Blocks.AIR.defaultBlockState());
            set(level, x, y0, z, floorBlock(c, x, z, r, angle, alcove));
            for (int d = 0; d < 16; d++) set(level, x, y0 - 1 - d, z, r > 19.0D || alcove != null ? weathered(x, y0 - 1 - d, z, 0.1D) : Blocks.STONE.defaultBlockState());
        }
        if (alcove != null) alcoveColumn(level, c, x, z, dx, dz, alcove);
        else if (r >= 20.5D && r < 23.5D) wallColumn(level, c, x, z, angle);
        // the original's outside (a path, broken columns, rubble on the surrounding ground) needs ground: a memory plot has none
    }

    @Nullable
    private static Legend alcoveAt(int dx, int dz) {
        for (Legend legend : Legend.values()) {
            if (!legend.hasAlcove()) continue;
            double a = Math.toRadians(legend.angle()), u = dx * Math.cos(a) + dz * Math.sin(a), v = -dx * Math.sin(a) + dz * Math.cos(a);
            if (u >= 20.5D && u <= 28.5D && Math.abs(v) <= 3.5D) return legend;
        }
        return null;
    }

    private static BlockState floorBlock(BlockPos c, int x, int z, double r, double angle, @Nullable Legend alcove) {
        if (alcove != null) return Blocks.POLISHED_ANDESITE.defaultBlockState();
        if (r < 2.5D) return Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        if (r < 3.5D || r >= 9.0D && r < 10.0D || r >= 16.0D && r < 17.0D) return Blocks.POLISHED_ANDESITE.defaultBlockState();
        if (r >= 20.5D) return Blocks.STONE_BRICKS.defaultBlockState();
        if (onSpoke(r, angle, 90.0D)) return Blocks.POLISHED_ANDESITE.defaultBlockState();
        for (Legend legend : Legend.values())
            if (legend.hasAlcove() && onSpoke(r, angle, legend.angle())) return Blocks.POLISHED_ANDESITE.defaultBlockState();
        return weathered(x, c.getY(), z, 0.0D);
    }

    private static boolean onSpoke(double r, double angle, double spoke) {
        double diff = Math.toRadians(Mth.wrapDegrees(angle - spoke));
        return Math.cos(diff) > 0.0D && Math.abs(r * Math.sin(diff)) < 1.0D;
    }

    private static BlockState weathered(int x, int y, int z, double moss) {
        double h = hash(x, y, z, 1);
        if (h < 0.52D - moss) return Blocks.STONE_BRICKS.defaultBlockState();
        if (h < 0.7D - moss) return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
        if (h < 0.86D) return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
        if (h < 0.93D) return Blocks.ANDESITE.defaultBlockState();
        return h < 0.97D ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState();
    }

    private static void wallColumn(ServerLevel level, BlockPos c, int x, int z, double angle) {
        if (Math.abs(Mth.wrapDegrees(angle - 90.0D)) < 8.0D) return;   // the entrance
        int segment = Math.floorMod((int) Math.floor((angle + 180.0D) / 5.0D), 72);
        boolean column = segment % 6 == 0;
        int height = column ? 8 + (int) (hash(segment, 0, 0, 2) * 3.0D) : hash(segment, 0, 0, 3) < 0.12D ? 1 : 3 + (int) (hash(segment, 0, 0, 4) * 5.0D);
        int y0 = c.getY();
        for (int i = 1; i <= height; i++) {
            BlockState state;
            if (column) state = i == height ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState();
            else if (i == height && hash(x, y0 + i, z, 5) < 0.3D) state = Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
            else state = weathered(x, y0 + i, z, 0.0D);
            set(level, x, y0 + i, z, state);
        }
    }

    private static void alcoveColumn(ServerLevel level, BlockPos c, int x, int z, int dx, int dz, Legend legend) {
        int y0 = c.getY();
        double a = Math.toRadians(legend.angle()), u = dx * Math.cos(a) + dz * Math.sin(a), v = -dx * Math.sin(a) + dz * Math.cos(a);
        boolean finale = legend == Legend.NOTCH;
        int wallHeight = finale ? 8 : 6;
        BlockPos pedestal = MonumentLayout.pedestal(c, legend);
        if (Math.abs(x - pedestal.getX()) <= 1 && Math.abs(z - pedestal.getZ()) <= 1) {
            set(level, x, y0 + 1, z, finale ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.POLISHED_ANDESITE.defaultBlockState());
            if (finale) set(level, x, y0 + 2, z, Blocks.GOLD_BLOCK.defaultBlockState());
            return;
        }
        boolean side = Math.abs(v) > 2.5D, back = u > 27.5D;
        if (!side && !back) return;
        for (int i = 1; i <= wallHeight; i++) {
            BlockState state;
            if (back && Math.abs(v) < 0.5D && i == wallHeight - 1) state = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
            else if (finale && i == wallHeight) state = Blocks.GOLD_BLOCK.defaultBlockState();
            else state = weathered(x, y0 + i, z, 0.15D);
            set(level, x, y0 + i, z, state);
        }
        if (side && !back && u < 21.5D) set(level, x, y0 + wallHeight + 1, z, Blocks.SOUL_LANTERN.defaultBlockState());
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (!state.isAir() || !level.getBlockState(pos).isAir()) level.setBlock(pos, state, 2);
    }

    private static double hash(int x, int y, int z, int salt) {
        long seed = Mth.getSeed(x, y + salt * 7919, z);
        seed = seed * 25214903917L + 11L;
        return (seed >>> 17 & 16777215L) / 1.6777216E7D;
    }
}
