package com.groid.cinematics.compat.holyhell;

import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.LadderBoss;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>The veil</b> (needs HolyHell): a dome of crimson light ribbed in gold over an altar's court, raised as the gathering ends. Nothing gets in: a player who walks into
 * it is thrown back out and burned through armour, what is shot into it falls apart, and nothing inside can be struck from outside. While it stands the rite runs at
 * {@link #RITE_UNDER_VEIL} of its pace, so breaking it is a race, not a lost cause.
 * <ul>
 * <li><b>Held by anchors.</b> Four {@link Veilkeeper}s hang over posts outside the court, each kept by a kneeling {@link Penitent}. The veil stands while one
 *     Veilkeeper lives.</li>
 * <li><b>Fed by the land.</b> Every body of the cult out on the altar's land ({@link Region}: Zealot packs, Offering swarms, the Seraph, raiders) mends the
 *     Veilkeepers each second, and a fallen post is raised again {@link #REFORM_SECONDS} seconds later while any of them lives. Clear the land and the veil stays down.</li>
 * <li><b>Again at the end.</b> When what the altar called is brought to half its life, the Veilkeepers come back at every post and the veil closes round it alone as
 *     a shell: it takes a tenth of every blow until they fall again.</li>
 * </ul>
 */
public final class Veil implements Calling.Hooks {
    public static final double R = 16;
    public static final int POSTS = 4, REFORM_SECONDS = 45;
    public static final float RITE_UNDER_VEIL = 0.3F, SHELL = 0.1F;
    static final String ROLE = "GroidCultRole", ANCHOR = "anchor";

    private Veil() {}

    static final Veil INSTANCE = new Veil();

    // ------------------------------------------------------------------ state (saved: whether each altar's veils have been raised, and when a post comes back)

    static final class State {
        boolean raised, second;
        final long[] reform = new long[POSTS];
        transient boolean up, shell;
        transient BlockPos centre;
        transient UUID boss;
    }

    public static final class Data extends SavedData {
        final Map<UUID, State> states = new HashMap<>();

        static Data load(CompoundTag t) {
            Data d = new Data();
            for (Tag e : t.getList("veils", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) e;
                State s = new State();
                s.raised = c.getBoolean("raised");
                s.second = c.getBoolean("second");
                long[] r = c.getLongArray("reform");
                System.arraycopy(r, 0, s.reform, 0, Math.min(r.length, POSTS));
                d.states.put(c.getUUID("id"), s);
            }
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            ListTag l = new ListTag();
            states.forEach((id, s) -> {
                CompoundTag c = new CompoundTag();
                c.putUUID("id", id);
                c.putBoolean("raised", s.raised);
                c.putBoolean("second", s.second);
                c.putLongArray("reform", s.reform);
                l.add(c);
            });
            t.put("veils", l);
            return t;
        }
    }

    static Data data(ServerLevel ow) {
        return ow.getServer().overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, "groid_veil");
    }

    private static State state(ServerLevel ow, UUID site) {
        Data d = data(ow);
        return d.states.computeIfAbsent(site, k -> {
            d.setDirty();
            return new State();
        });
    }

    // ------------------------------------------------------------------ the altar's hooks

    @Override
    public void second(ServerLevel ow, UUID site, BlockPos pos, Calling.Phase phase, long secs, double radius, @Nullable LivingEntity boss) {
        if (!com.groid.cinematics.CineConfig.HOLY_CULT.get()) return;
        State st = state(ow, site);
        st.centre = pos;
        st.boss = boss == null ? null : boss.getUUID();
        long now = ow.getGameTime();
        Veilkeeper[] at = keepers(ow, site, pos);
        boolean first = phase != Calling.Phase.CALLED;
        if (first && !st.raised && (phase == Calling.Phase.RITE || secs >= 25)) {
            st.raised = true;
            for (int i = 0; i < POSTS; i++) if (at[i] == null) at[i] = form(ow, site, pos, i);
            HandFx.bell(ow, pos, 5F, 0.4F);
            ow.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 5F, 0.4F);
        }
        if (!first && !st.second && boss != null && boss.getHealth() < boss.getMaxHealth() * 0.5F) {
            st.second = true;
            for (int i = 0; i < POSTS; i++) if (at[i] == null) at[i] = form(ow, site, pos, i);
            HandFx.bell(ow, pos, 6F, 0.35F);
            ow.playSound(null, boss.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.HOSTILE, 5F, 0.4F);
        }
        boolean held = first ? st.raised : st.second;
        int land = Region.count(site);
        if (held) for (int i = 0; i < POSTS; i++) {
            if (at[i] != null) {
                st.reform[i] = 0;
                continue;
            }
            if (st.reform[i] == 0) st.reform[i] = now + REFORM_SECONDS * 20L;
            else if (now >= st.reform[i] && land > 0) {                              // the land still has the cult on it: the post is raised again
                at[i] = form(ow, site, pos, i);
                st.reform[i] = 0;
            }
        }
        boolean any = false;
        for (Veilkeeper k : at) if (k != null) {
            any = true;
            if (land > 0) k.heal(k.getMaxHealth() * 0.005F * Math.min(land, 8));
        }
        boolean was = st.up;
        st.up = first && st.raised && any;
        st.shell = !first && st.second && any;
        if (was && !st.up && first) {
            HandCast.sendNear(ow, HandCast.IMPACT, Vec3.atBottomCenterOf(pos), Vec3.atBottomCenterOf(pos), R, 30);
            ow.playSound(null, pos, SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 5F, 0.4F);
            ow.playSound(null, pos, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 5F, 0.5F);
        }
        if (st.up) HandCast.sendNear(ow, HandCast.DOME, Vec3.atBottomCenterOf(pos), Vec3.atBottomCenterOf(pos), R, 30);
        if (st.shell && boss != null) HandCast.send(boss, HandCast.DOME, boss.position().add(0, boss.getBbHeight() * 0.5, 0), boss.position(),
                Math.max(2.2, boss.getBbHeight() * 0.7), 30, 1);
        data(ow).setDirty();
    }

    @Override
    public float riteRate(UUID site) {
        State st = known(site);
        return st != null && st.up ? RITE_UNDER_VEIL : 1F;
    }

    @Override
    public float ward(UUID site) {
        State st = known(site);
        return st != null && st.shell ? SHELL : 1F;
    }

    @Override
    public void called(ServerLevel ow, UUID site, LivingEntity boss) {
        State st = state(ow, site);
        st.up = false;
        st.boss = boss.getUUID();
    }

    @Override
    public void ended(ServerLevel ow, UUID site, boolean won) {
        List<Entity> ours = new ArrayList<>();
        for (Entity e : ow.getAllEntities()) if (Cult.ours(e, site)) ours.add(e);
        for (Entity e : ours) Cult.sink(e);
        data(ow).states.remove(site);
        data(ow).setDirty();
        Region.forget(site);
    }

    @Nullable
    private static State known(UUID site) {
        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        return server == null ? null : data(server.overworld()).states.get(site);
    }

    // ------------------------------------------------------------------ the posts

    /** Post {@code i}: between two gates (45 degrees off them), 21 blocks out, 6 above the ground there. */
    static Vec3 post(ServerLevel ow, BlockPos centre, int i) {
        double a = Math.toRadians(45 + 90 * i);
        int x = centre.getX() + (int) Math.round(Math.cos(a) * 21), z = centre.getZ() + (int) Math.round(Math.sin(a) * 21);
        int y = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).getY();
        return new Vec3(x + 0.5, y + 6, z + 0.5);
    }

    static Veilkeeper[] keepers(ServerLevel ow, UUID site, BlockPos centre) {
        Veilkeeper[] out = new Veilkeeper[POSTS];
        for (Veilkeeper k : ow.getEntitiesOfClass(Veilkeeper.class, new AABB(centre).inflate(40, 40, 40), k -> k.isAlive() && Cult.ours(k, site)))
            if (k.index >= 0 && k.index < POSTS) out[k.index] = k;
        return out;
    }

    /** A Veilkeeper rises over post {@code i}, and its Penitent beneath it if that one is gone. */
    @Nullable
    private static Veilkeeper form(ServerLevel ow, UUID site, BlockPos centre, int i) {
        if (HolyHellCompat.VEILKEEPER == null || !ow.hasChunkAt(BlockPos.containing(post(ow, centre, i)))) return null;
        Vec3 p = post(ow, centre, i);
        Penitent pen = null;
        for (Penitent q : ow.getEntitiesOfClass(Penitent.class, new AABB(BlockPos.containing(p)).inflate(10, 12, 10), q -> q.isAlive() && Cult.ours(q, site)
                && ANCHOR.equals(q.getPersistentData().getString(ROLE)))) pen = q;
        if (pen == null && HolyHellCompat.PENITENT != null) {
            pen = HolyHellCompat.PENITENT.get().create(ow);
            if (pen != null) {
                pen.moveTo(p.x + 1.5, p.y - 6, p.z, (float) Math.toDegrees(Math.atan2(centre.getZ() - p.z, centre.getX() - p.x)) - 90F, 0);
                pen.finalizeSpawn(ow, ow.getCurrentDifficultyAt(pen.blockPosition()), MobSpawnType.EVENT, null, null);
                Cult.enlist(pen, site);
                pen.getPersistentData().putString(ROLE, ANCHOR);
                pen.kneel();
                ow.addFreshEntity(pen);
                HandCast.sendNear(ow, HandCast.PILLAR, pen.position(), pen.position(), 1.0, 22);
            }
        }
        Veilkeeper k = HolyHellCompat.VEILKEEPER.get().create(ow);
        if (k == null) return null;
        k.moveTo(p.x, p.y, p.z, 0, 0);
        k.finalizeSpawn(ow, ow.getCurrentDifficultyAt(k.blockPosition()), MobSpawnType.EVENT, null, null);
        Cult.enlist(k, site);
        k.getPersistentData().putString(ROLE, ANCHOR);
        k.hold(p, i, pen == null ? null : pen.getUUID());
        ow.addFreshEntity(k);
        HandCast.sendNear(ow, HandCast.SUN, p, p, 1.4, 20);
        ow.playSound(null, BlockPos.containing(p), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 4F, 0.5F);
        return k;
    }

    /** Where a Veilkeeper's thread runs: the top of its altar's veil, or what it shells; null when neither stands. */
    @Nullable
    static Vec3 crown(ServerLevel ow, Veilkeeper k) {
        UUID site = Cult.site(k);
        State st = site == null ? null : data(ow).states.get(site);
        if (st == null || st.centre == null) return null;
        if (st.up) return Vec3.atBottomCenterOf(st.centre).add(0, R, 0);
        if (st.shell && st.boss != null && ow.getEntity(st.boss) instanceof LivingEntity b) return b.position().add(0, b.getBbHeight() * 0.6, 0);
        return null;
    }

    // ------------------------------------------------------------------ nothing gets in

    private static boolean inside(BlockPos c, Vec3 p, double pad) {
        double dy = p.y - c.getY();
        return dy > -6 && dy < R + pad && p.subtract(Vec3.atBottomCenterOf(c)).multiply(1, 0, 1).length() < R + pad;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        ServerLevel ow = e.getServer().overworld();
        Data d = data(ow);
        for (State st : d.states.values()) {
            if (!st.up || st.centre == null) continue;
            AABB box = new AABB(st.centre).inflate(R + 2, R + 2, R + 2);
            for (Player p : ow.getEntitiesOfClass(Player.class, box, Cult::prey)) if (inside(st.centre, p.position(), 0.6)) repel(ow, st.centre, (ServerPlayer) p);
            for (Projectile pr : ow.getEntitiesOfClass(Projectile.class, box, pr -> pr.getOwner() instanceof Player && inside(st.centre, pr.position(), 0))) {
                HandCast.sendNear(ow, HandCast.IMPACT, pr.position(), pr.position(), 0.8, 8);
                pr.discard();
            }
        }
    }

    /** Thrown back out through the veil's edge (set down outside it when it is deep in), burned through armour once in half a second. */
    private static void repel(ServerLevel ow, BlockPos c, ServerPlayer p) {
        Vec3 flat = p.position().subtract(Vec3.atBottomCenterOf(c)).multiply(1, 0, 1);
        Vec3 out = flat.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : flat.normalize();
        if (flat.length() < R - 3) {
            Vec3 edge = Vec3.atBottomCenterOf(c).add(out.scale(R + 2));
            int y = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(edge)).getY();
            p.teleportTo(edge.x, y, edge.z);
        } else {
            p.setDeltaMovement(out.x * 1.3, 0.35, out.z * 1.3);
            p.hurtMarked = true;
        }
        if (p.tickCount % 10 == 0) {
            DamageSource burn = new DamageSource(ow.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(LadderBoss.WORKING));
            p.hurt(burn, Math.max(6F, p.getMaxHealth() * 0.12F));
            Cult.weigh(p, 30, 2);
            HandCast.sendNear(ow, HandCast.IMPACT, p.position().add(0, 1, 0), p.position(), 1.2, 10);
            ow.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.5F, 0.6F);
        }
    }

    /** Nothing inside a standing veil is struck from outside it. */
    @SubscribeEvent
    public static void attack(LivingAttackEvent e) {
        if (!(e.getEntity().level() instanceof ServerLevel sl) || !(e.getSource().getEntity() instanceof Player by)) return;
        for (State st : data(sl).states.values()) {
            if (!st.up || st.centre == null || e.getEntity() instanceof Player) continue;
            if (inside(st.centre, e.getEntity().position(), 0) && !inside(st.centre, by.position(), 0)) {
                e.setCanceled(true);
                return;
            }
        }
    }

    /** For the commands. */
    public static List<String> status(ServerLevel ow) {
        List<String> out = new ArrayList<>();
        data(ow).states.forEach((id, s) -> out.add("veil " + id.toString().substring(0, 8) + ": raised " + s.raised + ", up " + s.up + ", second " + s.second
                + ", shell " + s.shell + ", land " + Region.count(id)));
        if (out.isEmpty()) out.add("no veil");
        return out;
    }
}
