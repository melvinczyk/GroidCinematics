package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.geckolib.host.Telegraphs;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Land Helvar has taken. A camp is <b>only his own</b>: no block is placed or changed (a structure could overwrite someone's build or another
 * mod's), just the kneeling Standard, the War Banners round it with their soul braziers, and the garrison.
 * <ul>
 * <li><b>Planted.</b> The Standard-Bearer drives the great standard into the ground and kneels to it; {@link #banners(int)} War Banners rise
 * round him ({@code geckolib.host.WarBanner}).</li>
 * <li><b>Warded.</b> While any banner stands the Standard cannot be harmed. A banner struck calls the garrison on whoever struck it.
 * Tear them all down and the Standard-Bearer stands up to fight for it; kill him and the land is released.</li>
 * <li><b>It grows if left alone.</b> Every {@code campGrowDays} ticks of world time its strength rises (to {@code campMaxStrength}): another banner,
 * a bigger garrison and patrols, a richer prize. A strong camp sends out a host of its own at the nearest village.</li>
 * <li><b>Not a chore.</b> Never within {@link #HOME} blocks of anyone's bed, never more than {@code campMax} in the world, and nothing
 * spawns from a camp with no player near it.</li>
 * </ul>
 */
public final class Camps {
    private static final String NAME = "groid_helvar_camps";
    private static long grow() { return 24000L * CineConfig.CAMP_GROW_DAYS.get(); }

    public static final int NEAR = 72, HOME = 96;
    private static final int PATROL_EVERY = 20 * 40, RALLY_EVERY = 20 * 50, MUSTER_EVERY = 24000 * 3, BANNER_R = 9, LEASH = 22;

    public static final class Camp {
        public UUID standard;
        public ResourceKey<Level> dim;
        public BlockPos pos;
        public long nextPatrol, plantedAt, nextMuster, nextRally, nextDrums, alarmAt, nextVolley, nextLink;
        public int patrols, strength = 1, grace = 100;
        public double warpR = 6;                                   // how far the ground has turned (blocks); grows toward {@link #warpMax}
        public long warpSaved;
        public final java.util.Set<Long> warped = new java.util.HashSet<>();     // columns already turned (transient; rebuilt from {@code changed})
        public final List<UUID> banners = new ArrayList<>();
        // camps planted before 0.x changed the ground; what they changed is still given back when they fall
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
                k.strength = Math.max(1, c.getInt("strength"));
                k.plantedAt = c.getLong("plantedAt");
                k.nextMuster = c.getLong("nextMuster");
                if (c.contains("warpR")) k.warpR = c.getDouble("warpR");
                for (Tag b : c.getList("banners", Tag.TAG_INT_ARRAY)) k.banners.add(NbtUtils.loadUUID(b));
                if (c.contains("pal")) {
                    List<BlockState> pal = new ArrayList<>();
                    for (Tag t2 : c.getList("pal", Tag.TAG_COMPOUND)) pal.add(NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) t2));
                    long[] pat = c.getLongArray("pat");
                    int[] pix = c.getIntArray("pix");
                    for (int i = 0; i < pat.length && i < pix.length; i++) {
                        k.changed.add(BlockPos.of(pat[i]));
                        k.before.add(pal.get(pix[i]));
                        k.warped.add(pat[i]);
                    }
                }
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
                c.putInt("strength", k.strength);
                c.putLong("plantedAt", k.plantedAt);
                c.putLong("nextMuster", k.nextMuster);
                c.putDouble("warpR", k.warpR);
                ListTag b = new ListTag();
                for (UUID u : k.banners) b.add(NbtUtils.createUUID(u));
                c.put("banners", b);
                if (!k.changed.isEmpty()) {
                    // a palette of the blocks that were there, and for every changed position an index into it
                    List<BlockState> pal = new ArrayList<>();
                    long[] at = new long[k.changed.size()];
                    int[] pi = new int[at.length];
                    for (int i = 0; i < at.length; i++) {
                        at[i] = k.changed.get(i).asLong();
                        int ix = pal.indexOf(k.before.get(i));
                        if (ix < 0) { pal.add(k.before.get(i)); ix = pal.size() - 1; }
                        pi[i] = ix;
                    }
                    ListTag pl = new ListTag();
                    for (BlockState ps : pal) pl.add(NbtUtils.writeBlockState(ps));
                    c.put("pal", pl);
                    c.putLongArray("pat", at);
                    c.putIntArray("pix", pi);
                }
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

    static int banners(int strength) {
        return Math.min(5, 2 + strength);
    }

    private static int cap(int strength) {
        return Math.max(6, (int) Math.round((30 + strength * 15) * CineConfig.CAMP_SCALE.get()));
    }

    private static final java.util.Set<String> HEAVY = java.util.Set.of("charred", "revenant", "mutant", "mknight", "ossuary", "beast");

    private static int heavyStanding(List<Mob> garrison) {
        int n = 0;
        for (Mob m : garrison) if (HEAVY.contains(m.getPersistentData().getString(Units.KIND))) n++;
        return n;
    }

    /** Keeps a batch within what the camp may have: the basic kinds scaled by {@code campGarrisonScale}, and no more heavy ones than {@code campHeavyMax} less those already standing. */
    private static List<String> limit(List<String> kinds, int heavyStanding) {
        double s = CineConfig.CAMP_SCALE.get();
        int room = Math.max(0, CineConfig.CAMP_HEAVY_MAX.get() - heavyStanding), basic = 0, total = 0;
        for (String kind : kinds) if (!HEAVY.contains(kind) && !kind.equals("cav")) total++;
        int allow = Math.max(3, (int) Math.round(total * s));
        List<String> out = new ArrayList<>();
        for (String kind : kinds) {
            if (HEAVY.contains(kind) || kind.equals("cav")) {
                if (room-- > 0) out.add(kind);
            } else if (basic++ < allow) out.add(kind);
        }
        return out;
    }

    /** May a camp be planted here? Not near another, not near anyone's bed or base, not on water, and only so many in the world. */
    public static boolean canPlant(ServerLevel level, BlockPos at) {
        if (data(level).camps.size() >= CineConfig.CAMP_MAX.get() || near(level, at, CineConfig.CAMP_SPACING.get())) return false;
        if (!level.getFluidState(at).isEmpty() || !level.getFluidState(at.below()).isEmpty()) return false;
        if (com.groid.cinematics.lore.helvar.wisp.WispBases.near(level, at)) return false;                 // a base: dense with players' storage
        for (ServerPlayer o : level.getServer().getPlayerList().getPlayers()) {
            BlockPos home = o.getRespawnPosition();
            if (home != null && o.getRespawnDimension() == level.dimension() && home.distSqr(at) < (double) HOME * HOME) return false;
        }
        return level.getSharedSpawnPos().distSqr(at) >= (double) HOME * HOME;
    }

    /** The standard goes in with its animation (a StandardBearer kneels and drives it home, then {@link #plant} runs). */
    public static void plantSoon(ServerLevel level, Mob standard) {
        if (standard instanceof com.groid.cinematics.lore.helvar.army.HostEntities.Planter p) p.plantStandard();
        else plant(level, standard);
    }

    /** At once (a siege that no one saw end, the test command). */
    public static void plantNow(ServerLevel level, Mob standard) {
        if (standard instanceof com.groid.cinematics.lore.helvar.army.HostEntities.Planter p) p.setPlanted(true);
        plant(level, standard);
    }

    /** The camp is made round its Standard: the record, the banners rising, the titles. Nothing in the world but entities. */
    public static void plant(ServerLevel level, Mob bearer) {
        BlockPos c = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bearer.blockPosition());
        Camp k = new Camp();
        k.standard = bearer.getUUID();
        k.dim = level.dimension();
        k.pos = c;
        k.plantedAt = level.getGameTime();
        k.nextPatrol = level.getGameTime() + 20 * 60;
        k.nextMuster = level.getGameTime() + MUSTER_EVERY;
        Data d = data(level);
        d.camps.add(k);
        d.setDirty();
        bearer.getPersistentData().putBoolean("GroidStandard", true);
        bearer.getPersistentData().putString("GroidCamp", bearer.getUUID().toString());
        bearer.getPersistentData().putString(Units.KIND, "standard");
        bearer.getNavigation().stop();
        if (!(bearer instanceof HostEntities.Planter)) Units.team(bearer, Units.T_STANDARD);     // a stand-in: HelvarBannerRender gives it the great banner
        if (level.getNearestPlayer(c.getX(), c.getY(), c.getZ(), 120, false) instanceof net.minecraft.server.level.ServerPlayer near)
            com.groid.cinematics.lore.helvar.wisp.Wisps.warn(near, com.groid.cinematics.lore.helvar.wisp.Wisps.Kind.CAMP);
        bearer.setCustomName(Component.literal("Helvar's Standard").withStyle(net.minecraft.ChatFormatting.AQUA));
        bearer.setCustomNameVisible(true);
        Units.scale(bearer, net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0);
        bearer.setPersistenceRequired();
        for (int i = 0; i < banners(k.strength); i++) raiseBanner(level, k, i, banners(k.strength));
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(c).inflate(48), m -> m != bearer && m.isAlive()
                && bearer.getPersistentData().getString(Units.HOST).equals(m.getPersistentData().getString(Units.HOST)) && !m.getPersistentData().getString(Units.HOST).isEmpty()))
            m.getPersistentData().putString("GroidCamp", bearer.getUUID().toString());                 // the host that planted it stays as its garrison
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.getX() + 0.5, c.getY() + 0.2, c.getZ() + 0.5, 160, 4.5, 0.3, 4.5, 0.3);
        level.sendParticles(ParticleTypes.SONIC_BOOM, c.getX() + 0.5, c.getY() + 1.5, c.getZ() + 0.5, 1, 0, 0, 0, 0);
        level.playSound(null, c, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3F, 0.6F);
        HostSfx.horn(level, c.getX(), c.getZ(), HostDirector.HEAR + 80);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(c.getX(), c.getY(), c.getZ()) < 160 * 160) title(p, "HIS STANDARD IS PLANTED", "Tear down his banners, then the Standard");
    }

    private static void raiseBanner(ServerLevel level, Camp k, int i, int n) {
        double a = i * Math.PI * 2 / n + level.random.nextDouble() * 0.4;
        BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                k.pos.offset((int) Math.round(Math.cos(a) * BANNER_R), 0, (int) Math.round(Math.sin(a) * BANNER_R)));
        if (!level.getFluidState(at.below()).isEmpty() || Math.abs(at.getY() - k.pos.getY()) > 6) at = k.pos.offset(i - n / 2, 0, 3);
        Mob b = Units.unit(level, "banner", at, k.standard);
        if (b == null) return;
        Units.scale(b, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 0.6 * k.strength);          // a banner is held, not a post
        b.setHealth(b.getMaxHealth());
        b.getPersistentData().putString("GroidCamp", k.standard.toString());
        b.setYRot((float) Math.toDegrees(Math.atan2(-(k.pos.getX() - at.getX()), k.pos.getZ() - at.getZ())) + 180F);
        level.addFreshEntity(b);
        k.banners.add(b.getUUID());
    }

    static void title(ServerPlayer p, String main, String sub) {
        // no captions: what happens is plain to see
    }

    // ------------------------------------------------------------------ the ward

    public static Camp campOf(ServerLevel level, UUID standard) {
        for (Camp k : data(level).camps) if (k.standard.equals(standard)) return k;
        return null;
    }

    /** Is this Standard still held by its banners? */
    public static boolean warded(Mob standard) {
        if (!(standard.level() instanceof ServerLevel level)) return false;
        Camp k = campOf(level, standard.getUUID());
        return k != null && livingBanners(level, k) > 0;
    }

    static int livingBanners(ServerLevel level, Camp k) {
        int n = 0;
        for (UUID u : k.banners) if (level.getEntity(u) instanceof LivingEntity b && b.isAlive()) n++;
        return n;
    }

    /** A banner was struck: its garrison turns on whoever did it. */
    public static void bannerStruck(ServerLevel level, Mob banner, LivingEntity by) {
        String camp = banner.getPersistentData().getString("GroidCamp");
        if (camp.isEmpty() || by == null) return;
        for (Mob m : level.getEntitiesOfClass(Mob.class, banner.getBoundingBox().inflate(40), m -> m != banner && m.isAlive()
                && camp.equals(m.getPersistentData().getString("GroidCamp")) && !m.getPersistentData().getBoolean("GroidStandard")))
            if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(by);
    }

    /** A banner fell. The last one leaves the Standard open. */
    public static void bannerFell(ServerLevel level, Mob banner) {
        String camp = banner.getPersistentData().getString("GroidCamp");
        for (Camp k : data(level).camps) {
            if (!k.standard.toString().equals(camp)) continue;
            k.banners.remove(banner.getUUID());
            data(level).setDirty();
            int left = livingBanners(level, k);
            // backlash: the soul in its brazier spills (stay out of it) and the warp sends a rank for whoever broke it
            Telegraphs.fire(level, null, banner.position(), 4.5, 20 * 7);
            Player culprit = level.getNearestPlayer(banner, 60);
            if (culprit != null && !culprit.isCreative() && !culprit.isSpectator() && left > 0) {
                k.nextRally = level.getGameTime() + 20 * 20;
                rally(level, k, culprit, 4 + k.strength * 2);
            }
            for (ServerPlayer p : level.players()) {
                if (p.distanceToSqr(banner) > 96 * 96) continue;
                if (left == 0) title(p, "THE STANDARD IS OPEN", "Its banners are down");
            }
            if (left == 0) {
                level.playSound(null, k.pos, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 3F, 0.6F);
                level.sendParticles(ParticleTypes.SOUL, k.pos.getX() + 0.5, k.pos.getY() + 1.5, k.pos.getZ() + 0.5, 60, 1.5, 1, 1.5, 0.08);
            }
        }
    }

    // ------------------------------------------------------------------ every second

    /** Every second, for the camps in this level: grow, keep the garrison, send a patrol or a host, notice the Standard fall. */
    public static void tick(ServerLevel level) {
        Data d = data(level);
        long now = level.getGameTime();
        for (Camp k : new ArrayList<>(d.camps)) {
            if (k.dim != level.dimension() || !level.isPositionEntityTicking(k.pos)) continue;
            if (k.grace > 0) { k.grace--; continue; }       // entities load a moment after their chunk
            Entity standard = level.getEntity(k.standard);
            if (standard == null || !standard.isAlive()) { fall(level, d, k, null); continue; }
            // it grows while it is left to stand (caught up when someone comes back to it)
            int grown = Math.min(CineConfig.CAMP_MAX_STRENGTH.get(), 1 + (int) ((now - k.plantedAt) / grow()));
            if (grown > k.strength) {
                k.strength = grown;
                if (livingBanners(level, k) > 0 || k.banners.isEmpty()) raiseBanner(level, k, k.banners.size(), banners(k.strength));
                d.setDirty();
            }
            if (now % 60 == 0) beacon(level, k);
            Player p = level.getNearestPlayer(k.pos.getX(), k.pos.getY(), k.pos.getZ(), NEAR, true);
            if (p == null) continue;
            Warp.tick(level, k, now);
            if (now % 100 == 0) level.sendParticles(ParticleTypes.SOUL, k.pos.getX() + 0.5, k.pos.getY() + 3, k.pos.getZ() + 0.5, 6, 3, 1.5, 3, 0.02);
            if (now % 900 == 0) level.playSound(null, k.pos, SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 3F, 0.5F);
            List<Mob> garrison = level.getEntitiesOfClass(Mob.class, new AABB(k.pos).inflate(NEAR + 10), m -> m.isAlive()
                    && k.standard.toString().equals(m.getPersistentData().getString("GroidCamp")) && !"banner".equals(m.getPersistentData().getString(Units.KIND)));
            garrison.removeIf(m -> m.getUUID().equals(k.standard));
            // the alarm: the first sight of someone in its ground sounds the horn and turns the whole garrison on them
            if (now - k.alarmAt > 20 * 150 && p.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) < 60 * 60) {
                k.alarmAt = now;
                HostSfx.horn(level, k.pos.getX(), k.pos.getZ(), HostDirector.HEAR);
                if (level.getEntity(k.standard) instanceof HostEntities.Acts a) a.act("horn");
            }
            boolean rattled = false;
            for (Mob m : garrison) {
                // none of the garrison ignores anyone in its ground: the nearest player within reach, seen or not
                if (m.getTarget() == null || !m.getTarget().isAlive() || m.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) > (NEAR + 30) * (NEAR + 30)) {
                    ServerPlayer prey = Aggro.nearestPlayer(level, m, Aggro.HOST_REACH);
                    if (prey != null && prey.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) < (NEAR + 30) * (NEAR + 30)) m.setTarget(prey);
                    else m.setTarget(null);
                }
                if (m.getTarget() != null) { rattled = true; continue; }
                if (m.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) > LEASH * LEASH && now % 60 == m.getId() % 60)
                    m.getNavigation().moveTo(k.pos.getX() + 0.5, k.pos.getY(), k.pos.getZ() + 0.5, 0.9);
            }
            // while a banner stands its garrison is hard to hurt (one more reason to tear them down)
            if (livingBanners(level, k) > 0)
                for (Mob m : garrison) m.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 50, 0, true, false));
            duties(level, k, p, now);
            // the drums, heard across the country: you know where it is before you see it
            if (now >= k.nextDrums) {
                k.nextDrums = now + 20 * 14;
                for (ServerPlayer o : level.players()) {
                    double od = Math.hypot(o.getX() - k.pos.getX(), o.getZ() - k.pos.getZ());
                    if (od <= HostDirector.HEAR && od > 40) HostSfx.drumsFrom(level, o, k.pos.getX(), k.pos.getZ(), 4F);
                }
            }
            // blood drawn calls the warp: when the garrison is thinned and someone is in the camp, a fresh rank rises out of the ground
            if (rattled && garrison.size() < cap(k.strength) / 2 && now >= k.nextRally && p.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) < 50 * 50) {
                k.nextRally = now + RALLY_EVERY;
                rally(level, k, p, 6 + k.strength * 4, heavyStanding(garrison));
            }
            // a strong camp sends a host of its own at the nearest village
            if (k.strength >= 3 && now >= k.nextMuster) {
                k.nextMuster = now + MUSTER_EVERY;
                BlockPos village = HostDirector.village(level, k.pos, 220);
                if (village != null) HostDirector.muster(level, null, k.pos);
                d.setDirty();
            }
            if (now < k.nextPatrol) continue;
            if (garrison.size() >= cap(k.strength)) { k.nextPatrol = now + 20 * 30; continue; }
            patrol(level, k, p, heavyStanding(garrison));
            k.nextPatrol = now + 20L * CineConfig.CAMP_PATROL_SECONDS.get() / (level.isNight() ? 2 : 1);          // the dark is theirs: twice as often
            k.patrols++;
            d.setDirty();
        }
    }

    /**
     * What a banner does. Each is bound to the Standard by a stream of souls (the ward you can see), and while someone stands within its reach it
     * marks the ground under them for a volley of soul arrows, more and faster as the camp grows: no one tears down a banner at their leisure.
     */
    private static void duties(ServerLevel level, Camp k, Player p, long now) {
        Entity standard = level.getEntity(k.standard);
        if (standard == null) return;
        Mob nearest = null;
        for (UUID u : k.banners) {
            if (!(level.getEntity(u) instanceof Mob b) || !b.isAlive()) continue;
            if (now >= k.nextLink) SoulFx.stream(level, b, standard, 90);
            if (b.distanceToSqr(p) < 34 * 34 && b.hasLineOfSight(p) && (nearest == null || b.distanceToSqr(p) < nearest.distanceToSqr(p))) nearest = b;
        }
        if (now >= k.nextLink) k.nextLink = now + 20 * 4;
        if (nearest != null && now >= k.nextVolley && !p.isCreative() && !p.isSpectator()) {
            k.nextVolley = now + 20 * (13 - 2 * k.strength);
            Telegraphs.volley(level, nearest, p, 2 + k.strength, 4F + k.strength);
        }
    }

    /** A thin column of soul-fire over the camp, seen from as far as the world is loaded: you find it by looking for the light. */
    private static void beacon(ServerLevel level, Camp k) {
        for (ServerPlayer o : level.players()) {
            if (o.distanceToSqr(k.pos.getX(), o.getY(), k.pos.getZ()) < 24 * 24) continue;
            for (int y = 4; y < 70; y += 6)
                level.sendParticles(o, ParticleTypes.SOUL_FIRE_FLAME, true, k.pos.getX() + 0.5, k.pos.getY() + y, k.pos.getZ() + 0.5, 2, 0.15, 1.5, 0.15, 0.0);
        }
    }

    /** A patrol marches out of the warped ground: Legionaries, Archers and Zombies in numbers, drummers to beat for them, and the larger things as the camp grows. */
    private static void patrol(ServerLevel level, Camp k, Player target, int heavy) {
        raise(level, k, limit(kinds(level, k), heavy), target);
        level.playSound(null, k.pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2F, 0.5F);
        HostSfx.horn(level, k.pos.getX(), k.pos.getZ(), HostDirector.HEAR);
        if (level.getEntity(k.standard) instanceof HostEntities.Acts a) a.act("horn");
    }

    private static List<String> kinds(ServerLevel level, Camp k) {
        List<String> kinds = new ArrayList<>();
        for (int i = 0; i < 2 + k.strength; i++) { kinds.add("legionary"); kinds.add("legionary"); kinds.add("archer"); kinds.add("zombie"); }
        if (k.patrols % 3 == 2) for (int i = 0; i < k.strength; i++) kinds.add("cav");
        if (k.strength >= 2) { kinds.add("binder"); kinds.add("drummer"); kinds.add(level.random.nextBoolean() ? "charred" : "mutant"); kinds.add("charred"); }
        if (k.strength >= 3) { kinds.add("charred"); kinds.add("revenant"); kinds.add("revenant"); kinds.add("drummer"); }
        if (k.strength >= 4) { kinds.add("mknight"); kinds.add("ossuary"); kinds.add("drummer"); kinds.add("revenant"); if (k.patrols % 2 == 0) kinds.add("beast"); }
        return kinds;
    }

    /**
     * Helvar's claim on the land, found by exploring ({@link Claims}): a Standard already planted at {@code at} with {@code strength}'s banners and
     * a garrison standing in the warp, as if it had been there for days. Returns false if it could not be planted.
     */
    public static boolean claim(ServerLevel level, BlockPos at, int strength) {
        Mob m = Units.unit(level, "standard", at, UUID.randomUUID());
        if (m == null) return false;
        m.getPersistentData().putString("GroidCamp", m.getUUID().toString());
        level.addFreshEntity(m);
        plantNow(level, m);
        Camp k = campOf(level, m.getUUID());
        if (k == null) { m.discard(); return false; }
        int s = Math.max(1, Math.min(CineConfig.CAMP_MAX_STRENGTH.get(), strength));
        k.strength = s;
        k.plantedAt = level.getGameTime() - (long) (s - 1) * grow();
        k.warpR = 8 + 7 * s;
        for (int i = k.banners.size(); i < banners(s); i++) raiseBanner(level, k, i, banners(s));
        raise(level, k, kinds(level, k), null);
        data(level).setDirty();
        return true;
    }

    /** A fresh rank out of the warp: a mix of the camp's kinds, hardened as the camp is, already on the one who thinned the last. */
    private static void rally(ServerLevel level, Camp k, Player target, int n) {
        List<Mob> there = level.getEntitiesOfClass(Mob.class, new AABB(k.pos).inflate(NEAR + 10), m -> m.isAlive() && k.standard.toString().equals(m.getPersistentData().getString("GroidCamp")));
        rally(level, k, target, n, heavyStanding(there));
    }

    private static void rally(ServerLevel level, Camp k, Player target, int n, int heavy) {
        List<String> kinds = new ArrayList<>();
        for (int i = 0; i < n; i++) kinds.add(i % 4 == 3 ? "archer" : i % 4 == 2 && k.strength >= 2 ? "charred" : i % 4 == 1 ? "zombie" : "legionary");
        if (k.strength >= 2) kinds.add("drummer");
        raise(level, k, limit(kinds, heavy), target);
        HostSfx.boom(level, net.minecraft.world.phys.Vec3.atCenterOf(k.pos), 9F, 0.6F);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, k.pos.getX() + 0.5, k.pos.getY() + 1, k.pos.getZ() + 0.5, 80, 6, 1, 6, 0.1);
    }

    private static void raise(ServerLevel level, Camp k, List<String> kinds, Player target) {
        int i = 0;
        for (String kind : kinds) {
            BlockPos at = spot(level, k, i++, kinds.size());
            if (at == null) continue;
            Mob m = Units.unit(level, kind, at, k.standard);
            if (m == null) continue;
            HostDirector.harden(m, k.strength + 1);                      // a camp's own are the match of a medium host's and better
            m.getPersistentData().putString("GroidCamp", k.standard.toString());
            level.addFreshEntity(m);
            m.setTarget(target);
        }
    }

    /** Dry open ground round the Standard (never water, never beneath it), or null. */
    private static BlockPos spot(ServerLevel level, Camp k, int i, int n) {
        double a = i * Math.PI * 2 / n + level.random.nextDouble() * 0.5, r = 6 + level.random.nextDouble() * 8;
        return Land.find(level, k.pos.getX() + Math.cos(a) * r, k.pos.getZ() + Math.sin(a) * r, 12);
    }

    // ------------------------------------------------------------------ falling

    /** The Standard has fallen: the garrison and banners go with it, the land is released (and old camps give their ground back). */
    public static void fall(ServerLevel level, Data d, Camp k, ServerPlayer by) {
        d.camps.remove(k);
        d.setDirty();
        Warp.heal(level, k);
        Claims.cleared(level, k.pos);
        for (Mob m : level.getEntitiesOfClass(Mob.class, new AABB(k.pos).inflate(NEAR + 40), m -> k.standard.toString().equals(m.getPersistentData().getString("GroidCamp")))) {
            if (m.getUUID().equals(k.standard)) continue;
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 14, 0.25, 0.4, 0.25, 0.07);
            m.discard();
        }
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, k.pos.getX() + 0.5, k.pos.getY() + 2, k.pos.getZ() + 0.5, 120, 4, 1, 4, 0.2);
        level.playSound(null, k.pos, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 4F, 0.5F);
        for (ServerPlayer p : level.players())
            if (p.distanceToSqr(k.pos.getX(), k.pos.getY(), k.pos.getZ()) < 160 * 160) title(p, "THE STANDARD HAS FALLEN", "The land is released");
        HostDirector.attend(level.getServer(), 2);
    }

    /** Called when a Standard dies: finds its camp (if it was planted). Returns the camp's strength (0 if it had none). */
    public static int standardDied(ServerLevel level, Mob standard, ServerPlayer by) {
        Data d = data(level);
        for (Camp k : new ArrayList<>(d.camps))
            if (k.standard.equals(standard.getUUID())) {
                int s = k.strength;
                fall(level, d, k, by);
                return s;
            }
        return 0;
    }
}
