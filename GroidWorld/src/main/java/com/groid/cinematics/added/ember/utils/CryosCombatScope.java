package com.groid.cinematics.added.ember.utils;

import com.groid.cinematics.added.ember.entity.ISHighspikeatkEntity;
import com.groid.cinematics.added.ember.entity.ISIceBeamATKEntity;
import com.groid.cinematics.added.ember.entity.ISIceSpikeEntity;
import com.groid.cinematics.added.ember.entity.ISMissileProjectileEntity;
import com.groid.cinematics.added.ember.entity.ISSpikeBombProjectileEntity;
import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

/**
 * GROID (written by hand, tools/port_memory_mobs.py never overwrites it): the original's CryosCombatScope, 2,500 lines tying the Ice Sentinel to its
 * Technomantic Vault (rooms, scanners, spawners, the statue that wakes it, the vault's rewards and resets). In the Memory Hall the Sentinel is never an
 * "official" vault boss, so every call here answers as the original did for a Sentinel outside a vault: it targets any player, resets when it loses its
 * target, gives no vault rewards. The faction checks (its own casts never hurt it) are kept as they were.
 */
public final class CryosCombatScope {
    private CryosCombatScope() {}

    public static boolean isCryosFactionMember(Entity e) {
        return e instanceof IceSentinelEntity;
    }

    public static boolean isCryosAuxiliaryEntity(Entity e) {
        return e instanceof ISIceBeamATKEntity || e instanceof ISIceSpikeEntity || e instanceof ISHighspikeatkEntity || e instanceof ISMissileProjectileEntity || e instanceof ISSpikeBombProjectileEntity;
    }

    public static boolean isCryosFactionOrAuxiliary(Entity e) {
        return isCryosFactionMember(e) || isCryosAuxiliaryEntity(e);
    }

    public static boolean isFriendlyCryosTarget(Entity actor, Entity candidate) {
        if (candidate == null) return false;
        if (actor != null && (actor == candidate || actor.isAlliedTo(candidate))) return true;
        return (actor == null || isCryosFactionOrAuxiliary(actor)) && isCryosFactionOrAuxiliary(candidate);
    }

    public static boolean isCryosFriendlyDamageSource(Entity victim, DamageSource source) {
        if (source == null) return false;
        Entity direct = source.getDirectEntity(), causer = source.getEntity();
        if (direct != null && isFriendlyCryosTarget(victim, direct)) return true;
        if (direct instanceof OwnableEntity o && o.getOwner() != null && isFriendlyCryosTarget(victim, o.getOwner())) return true;
        if (causer != null && isFriendlyCryosTarget(victim, causer)) return true;
        return causer instanceof OwnableEntity o && o.getOwner() != null && isFriendlyCryosTarget(victim, o.getOwner());
    }

    public static ServerPlayer resolveAttackingServerPlayer(DamageSource source) {
        if (source == null) return null;
        Entity causer = source.getEntity(), direct = source.getDirectEntity();
        if (causer instanceof ServerPlayer sp) return sp;
        if (causer instanceof OwnableEntity o && o.getOwner() instanceof ServerPlayer sp) return sp;
        if (direct instanceof ServerPlayer sp) return sp;
        if (direct instanceof Projectile p && p.getOwner() instanceof ServerPlayer sp) return sp;
        if (direct instanceof OwnableEntity o && o.getOwner() instanceof ServerPlayer sp) return sp;
        return null;
    }

    /** Outside a vault the original lets the Sentinel pick any living, non-creative player. */
    public static boolean isPlayerEligibleForBossTargetSelection(ServerLevel level, IceSentinelEntity boss, Player candidate) {
        return candidate instanceof ServerPlayer sp && sp.isAlive() && !sp.isSpectator() && !sp.isCreative();
    }

    public static boolean isOfficialEncounterBoss(IceSentinelEntity boss) {
        return false;
    }

    public static boolean canOfficialBossResetNow(ServerLevel level, IceSentinelEntity boss) {
        return true;
    }

    public static void onPlayerAttackedBoss(ServerLevel level, IceSentinelEntity boss, ServerPlayer attacker, float rawAmount, boolean hadShieldActive) {}

    public static void onBossServerTick(ServerLevel level, IceSentinelEntity boss) {}

    public static void onOfficialBossReset(ServerLevel level, IceSentinelEntity boss) {}

    public static void onOfficialBossDefeated(ServerLevel level, IceSentinelEntity boss) {}

    public static void onOfficialBossDefeated(ServerLevel level, IceSentinelEntity boss, DamageSource killingSource) {}

    public static void deliverOfficialBossRewardsNow(ServerLevel level, IceSentinelEntity boss) {}

    public static void onOfficialBossRemoved(ServerLevel level, IceSentinelEntity boss, Entity.RemovalReason reason) {}

    public static void saveBossEncounterTags(IceSentinelEntity boss, CompoundTag compound) {}

    public static void loadBossEncounterTags(IceSentinelEntity boss, CompoundTag compound) {}

    @SuppressWarnings("unused")
    private static boolean living(Entity e) {
        return e instanceof LivingEntity l && l.isAlive();
    }
}
