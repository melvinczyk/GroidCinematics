package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Land Helvar has taken. When his Standard-Bearer plants the banner the ground round it is hardened to blackstone, soul-fires are lit, and
 * a garrison holds it; every few minutes (only while someone is near, and never more than a handful at once) a patrol is sent out of it.
 * It lasts until the Standard-Bearer falls: then the ground is given back, the garrison goes with him, and the land is released.
 */
public final class Camps {
    private static final String NAME = "groid_helvar_camps";
    private static final int RADIUS = 7, PATROL_EVERY = 20 * 200, CAP = 9, NEAR = 72;

    public static final class Camp {
        public UUID standard;
        public ResourceKey<Level> dim;
        public BlockPos pos;
        public long nextPatrol;
        public int patrols, grace = 100;
        public final List<BlockPos> changed = new ArrayList<>();
        public final List<BlockState> before = new ArrayList<>();
    }

    public static final class Data extends SavedData {
        public final List<Camp> camps = new ArrayList<>();

        static Data load(CompoundTag tag) {
            Data d = new Data();
            for (Tag t : tag.getList("camps", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) t;
                Camp k = new Camp();
                k.standard = c.getUUID("standard");
                k.dim = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, new net.minecraft.resources.ResourceLocation(c.getString("dim")));
                k.pos = BlockPos.of(c.getLong("pos"));
                k.patrols = c.getInt("patrols");
                ListTag at = c.getList("at", Tag.TAG_LONG), was = c.getList("was", Tag.TAG_COMPOUND);
                for (int i = 0; i < at.size() && i < was.size(); i++) {
                    k.changed.add(BlockPos.of(((net.minecraft.nbt.LongTag) at.get(i)).getAsLong()));
                    k.before.add(NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), was.getCompound(i)));
                }
                d.camps.add(k);
            }
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            for (Camp k : camps) {
                CompoundTag c = new CompoundTag();
                c.putUUID("standard", k.standard);
                c.putString("dim", k.dim.location().toString());
                c.putLong("pos", k.pos.asLong());
                c.putInt("patrols", k.patrols);
                ListTag at = new ListTag(), was = new ListTag();
                for (int i = 0; i < k.changed.size(); i++) {
                    at.add(net.minecraft.nbt.LongTag.valueOf(k.changed.get(i).asLong()));
                    was.add(NbtUtils.writeBlockState(k.before.get(i)));
                }
                c.put("at", at);
                c.put("was", was);
                list.add(c);
            }
            tag.put("camps", list);
            return tag;
        }
    }

    private Camps() {}

    public static Data data(ServerLevel any) {
        return any.getServer().overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    public static boolean near(ServerLevel level, BlockPos p, double r) {
        for (Camp c : data(level).camps) if (c.dim == level.dimension() && c.pos.distSqr(p) < r * r) return true;
        return false;
    }

    /** The Standard-Bearer plants his banner here: the ground is taken and he becomes the Standard (immobile, huge banner). */
    public static void plant(ServerLevel level, Mob bearer) {
        BlockPos c = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bearer.blockPosition()).below();
        Camp k = new Camp();
        k.standard = bearer.getUUID();
        k.dim = level.dimension();
        k.pos = c;
        k.nextPatrol = level.getGameTime() + 20 * 60;
        build(level, k);
        Data d = data(level);
        d.camps.add(k);
        d.setDirty();
        bearer.getPersistentData().putBoolean("GroidStandard", true);
        bearer.setNoAi(true);
        bearer.moveTo(c.getX() + 0.5, c.getY() + 2, c.getZ() + 0.5);
        Units.team(bearer, Units.T_STANDARD);
        bearer.setCustomName(Component.literal("Helvar's Standard").withStyle(net.minecraft.ChatFormatting.AQUA));
        bearer.setCustomNameVisible(true);
        Units.scale(bearer, net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0);
        bearer.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1.0);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX() + 0.5, c.getY() + 2, c.getZ() + 0.5, 160, 4.5, 0.3, 4.5, 0.3);
        level.sendParticles(ParticleTypes.SONIC_BOOM, c.getX() + 0.5, c.getY() + 2, c.getZ() + 0.5, 1, 0, 0, 0, 0);
        level.playSound(null, c, SoundEvents.ENDER_DRAGON_GROWL, SoundSource.HOSTILE, 4F, 0.5F);
        level.playSound(null, c, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3F, 0.6F);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(c.getX(), c.getY(), c.getZ()) < 160 * 160) title(p, "HELVAR'S STANDARD IS PLANTED", "The land is his until it falls");
    }

    static void title(ServerPlayer p, String main, String sub) {
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(10, 70, 25));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal(sub).withStyle(net.minecraft.ChatFormatting.GRAY, net.minecraft.ChatFormatting.ITALIC)));
        p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal(main).withStyle(net.minecraft.ChatFormatting.AQUA, net.minecraft.ChatFormatting.BOLD)));
    }

    private static void set(ServerLevel level, Camp k, BlockPos p, BlockState s) {
        k.changed.add(p.immutable());
        k.before.add(level.getBlockState(p));
        level.setBlock(p, s, 2);
    }

    private static void build(ServerLevel level, Camp k) {
        var r = level.random;
        BlockState[] floor = {Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState(),
                Blocks.BLACKSTONE.defaultBlockState(), Blocks.POLISHED_BLACKSTONE.defaultBlockState()};
        for (int dx = -RADIUS; dx <= RADIUS; dx++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                int d2 = dx * dx + dz * dz;
                if (d2 > RADIUS * RADIUS - 6) continue;
                BlockPos g = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, k.pos.offset(dx, 0, dz)).below();
                if (!level.getBlockState(g).getFluidState().isEmpty() || Math.abs(g.getY() - k.pos.getY()) > 4) continue;
                set(level, k, g, r.nextInt(14) == 0 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : floor[r.nextInt(floor.length)]);
                for (int y = 1; y <= 4; y++) {
                    BlockPos a = g.above(y);
                    if (!level.getBlockState(a).isAir() && level.getBlockState(a).canBeReplaced()) set(level, k, a, Blocks.AIR.defaultBlockState());
                }
            }
        }
        // the dais the Standard stands on
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) if (dx * dx + dz * dz <= 5) set(level, k, k.pos.offset(dx, 1, dz), Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        // soul-fires at the corners, tall watch-poles with soul lanterns at the gates
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) set(level, k, k.pos.offset(sx * 4, 1, sz * 4), Blocks.SOUL_CAMPFIRE.defaultBlockState());
        int[][] gates = {{RADIUS - 1, 0}, {-(RADIUS - 1), 0}, {0, RADIUS - 1}, {0, -(RADIUS - 1)}};
        for (int[] gt : gates) {
            for (int y = 1; y <= 4; y++) set(level, k, k.pos.offset(gt[0], y, gt[1]), Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
            set(level, k, k.pos.offset(gt[0], 5, gt[1]), Blocks.SOUL_LANTERN.defaultBlockState());
            set(level, k, k.pos.offset(gt[0] + (gt[0] == 0 ? 1 : 0), 1, gt[1] + (gt[1] == 0 ? 1 : 0)), Blocks.WITHER_SKELETON_SKULL.defaultBlockState());
        }
    }

    /** Every second, for the camps in this level: keep the garrison, send a patrol, notice the Standard fall. */
    public static void tick(ServerLevel level) {
        Data d = data(level);
        long now = level.getGameTime();
        for (var it = new ArrayList<>(d.camps).iterator(); it.hasNext(); ) {
            Camp k = it.next();
            if (k.dim != level.dimension() || !level.isPositionEntityTicking(k.pos)) continue;
            if (k.grace > 0) { k.grace--; continue; }       // entities load a moment after their chunk
            var standard = level.getEntity(k.standard);
            if (standard == null || !standard.isAlive()) { fall(level, d, k, null); continue; }
            Player p = level.getNearestPlayer(k.pos.getX(), k.pos.getY(), k.pos.getZ(), NEAR, true);
            if (p == null) continue;
            if (now % 100 == 0) level.sendParticles(ParticleTypes.SOUL, k.pos.getX() + 0.5, k.pos.getY() + 3, k.pos.getZ() + 0.5, 6, 3, 1.5, 3, 0.02);
            if (now % 900 == 0) level.playSound(null, k.pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3F, 0.5F);
            if (now < k.nextPatrol) continue;
            AABB box = new AABB(k.pos).inflate(NEAR + 10);
            long alive = level.getEntitiesOfClass(Mob.class, box, m -> m.isAlive() && standard.getUUID().toString().equals(m.getPersistentData().getString("GroidCamp"))).size();
            if (alive >= CAP) { k.nextPatrol = now + 20 * 30; continue; }
            patrol(level, k, p);
            k.nextPatrol = now + PATROL_EVERY;
            k.patrols++;
            d.setDirty();
        }
    }

    private static void patrol(ServerLevel level, Camp k, Player target) {
        UUID id = k.standard;
        boolean cav = k.patrols % 3 == 2;
        List<Mob> out = new ArrayList<>();
        for (int i = 0; i < 3; i++) out.add(Units.knight(level, spot(level, k, i), id));
        out.add(Units.soulSkeleton(level, spot(level, k, 3), id));
        if (cav) {
            Units.cavalier(level, spot(level, k, 4), id, id.toString());
        }
        for (Mob m : out) {
            if (m == null) continue;
            m.getPersistentData().putString("GroidCamp", id.toString());
            level.addFreshEntity(m);
            m.setTarget(target);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, m.getX(), m.getY() + 0.3, m.getZ(), 14, 0.3, 0.2, 0.3, 0.08);
        }
        level.playSound(null, k.pos, SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 6F, 0.7F);
    }

    private static BlockPos spot(ServerLevel level, Camp k, int i) {
        double a = i * Math.PI * 2 / 5 + level.random.nextDouble() * 0.5, r = 3.5 + level.random.nextDouble() * 2;
        return level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, k.pos.offset((int) (Math.cos(a) * r), 0, (int) (Math.sin(a) * r)));
    }

    /** The Standard has fallen: the ground is given back, the garrison goes, the land is released. */
    public static void fall(ServerLevel level, Data d, Camp k, ServerPlayer by) {
        d.camps.remove(k);
        d.setDirty();
        for (int i = k.changed.size() - 1; i >= 0; i--) level.setBlock(k.changed.get(i), k.before.get(i), 2);
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(k.pos).inflate(NEAR + 40), m -> k.standard.toString().equals(m.getPersistentData().getString("GroidCamp")))) {
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 14, 0.25, 0.4, 0.25, 0.07);
            m.discard();
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, k.pos.getX() + 0.5, k.pos.getY() + 2, k.pos.getZ() + 0.5, 120, 4, 1, 4, 0.2);
        level.playSound(null, k.pos, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 4F, 0.5F);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) < 160 * 160) title(p, "THE STANDARD HAS FALLEN", "The land is released");
    }

    /** Called when a Standard dies: finds its camp (if it was planted). */
    public static void standardDied(ServerLevel level, Mob standard, ServerPlayer by) {
        Data d = data(level);
        for (Camp k : new ArrayList<>(d.camps)) if (k.standard.equals(standard.getUUID())) fall(level, d, k, by);
    }

    /** What the Standard drops: the host's whole prize. */
    public static void reward(ServerLevel level, double x, double y, double z) {
        for (var s : com.groid.cinematics.lore.helvar.RogueSummon.bounty(level.random, 2, 3, 0.7F))
            level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, x, y + 0.5, z, s));
        net.minecraft.world.entity.ExperienceOrb.award(level, new net.minecraft.world.phys.Vec3(x, y, z), 700);
    }
}
