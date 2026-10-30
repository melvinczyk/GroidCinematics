package com.groid.cinematics.compat.holyhell;

import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.openhand.mob.LadderBoss;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

/**
 * What every one of the cult's HolyHell bodies shares (the Seraph, the Zealot, the Offering, the Veilkeeper, the Penitent): it is the Open Hand's ({@link OccultMob#TAG},
 * so the cult never fights itself and Helvar's systems never claim it), it belongs to one altar ({@link #SITE}) and goes when that altar goes, its health and damage follow
 * {@code handHardness}, and its workings strike through armour ({@link LadderBoss#WORKING}).
 */
public final class Cult {
    /** The altar (its Calling id) a HolyHell body of the cult belongs to. */
    public static final String SITE = "GroidCultSite";

    private Cult() {}

    /** Makes {@code m} the cult's, of the altar {@code site} (null: of none, a dev spawn): tagged, hardened, kept. */
    public static void enlist(Mob m, @Nullable UUID site) {
        m.getPersistentData().putBoolean(OccultMob.TAG, true);
        if (site != null) m.getPersistentData().putUUID(SITE, site);
        m.setPersistenceRequired();
        OccultMob.harden(m);
    }

    @Nullable
    public static UUID site(Entity e) {
        return e.getPersistentData().hasUUID(SITE) ? e.getPersistentData().getUUID(SITE) : null;
    }

    public static boolean ours(Entity e, UUID site) {
        return site.equals(site(e));
    }

    /** A body whose altar is gone (it ended while this one was in an unloaded chunk) sinks back into the ground. Call every few seconds from its tick. */
    public static boolean orphaned(Mob m) {
        if (m.tickCount % 100 != 7 || !(m.level() instanceof ServerLevel sl)) return false;
        UUID s = site(m);
        if (s == null) return false;
        for (Calling.Altar a : Calling.living(sl.getServer())) if (a.id().equals(s)) return false;
        sink(m);
        return true;
    }

    /** Gone into the ground: a sigil where it stood, and nothing left behind. */
    public static void sink(Entity e) {
        if (e.level() instanceof ServerLevel sl) HandCast.sendNear(sl, HandCast.SIGIL, e.position(), e.position(), Math.max(1.0, e.getBbWidth()), 14);
        e.ejectPassengers();
        e.discard();
    }

    public static DamageSource working(Entity by) {
        return new DamageSource(by.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(LadderBoss.WORKING), by);
    }

    public static boolean prey(@Nullable Entity e) {
        return e instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator();
    }

    /** Players (never creative or spectator) within {@code r} of a point (horizontally; {@code h} up and down). */
    public static List<Player> players(Level level, Vec3 c, double r, double h) {
        return level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, h, r), p -> prey(p) && p.position().subtract(c).multiply(1, 0, 1).length() <= r);
    }

    /** A working lands on every player within {@code r} of {@code c}: through armour, {@code dmg}, thrown out from {@code c} by {@code out} and up by {@code up}. */
    public static List<Player> strike(LivingEntity by, Vec3 c, double r, float dmg, double out, double up) {
        List<Player> hit = players(by.level(), c, r, 3.5);
        for (Player p : hit) {
            p.hurt(working(by), dmg);
            Vec3 away = p.position().subtract(c).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? Vec3.ZERO : away.normalize();
            p.push(away.x * out, up, away.z * out);
            p.hurtMarked = true;
        }
        return hit;
    }

    /** Slowed and weighed down for {@code ticks} (an answer to the players' speed). */
    public static void weigh(LivingEntity p, int ticks, int level) {
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, level, false, false, true));
    }

    /** Can {@code from} see the point {@code to} (no block between)? */
    public static boolean clear(Level level, Vec3 from, Vec3 to, Entity self) {
        return level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, self)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }
}
