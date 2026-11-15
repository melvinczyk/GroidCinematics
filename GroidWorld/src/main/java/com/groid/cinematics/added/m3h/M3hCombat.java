package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.entity.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: our tuning of the M3H monsters' fights (the originals were slow and loose). The AI procedures call into this where they used to hard-code:
 * <ul>
 * <li>{@link #TEMPO}: the attack, roar, leap and wild-assault animations play this much faster (the "procedure" controller), and every delayed hit
 * ({@link M3hBoot#queueServerWork}) and every freeze that holds a monster still through its animation ({@link #beat}) shortens with them, so hits stay on
 * their frames.</li>
 * <li>{@link #knock}: a hit throws its victim away from the monster (the originals threw along world X, by the sign of the victim's X coordinate).</li>
 * <li>{@link #tick}: the wild assault (each monster's signature move) is armed by its clock only while an ordinary attack is armed and not yet thrown,
 * a window of a tick or two once attacks come quickly, so it all but never came: half its clock's turns, the attack is armed for it. The projectiles
 * (Barioth, Basarios) wanted the opposite, no attack armed: half their clock's turns, the pending attack gives way.</li>
 * <li>{@link #pounce}: the wild assault lands the monster against its target, not on it.</li>
 * <li>{@link #leap}: a leap lands beside the target (the originals flew at a point 10 blocks along the monster's view, overshooting by a dozen blocks).</li>
 * </ul>
 * The clocks between attacks are shortened in the timer procedures themselves (tools/port_m3h.py {@code tune}).
 */
public final class M3hCombat {
    private M3hCombat() {}

    public static final double TEMPO = 1.7;   // 0.198: was 1.3, which left every windup long enough to walk out of

    /**
     * Mid-move: every attack, roar, leap and wild assault holds its monster still with slowness 10 for as long as its animation plays. Nothing new starts
     * then (the swing that fires an armed attack, the roar procedure's leap, wild assault and roar): the originals let them cut each other off mid-animation.
     */
    public static boolean busy(Entity e) {
        if (!(e instanceof LivingEntity l)) return false;
        var slow = l.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        return slow != null && slow.getAmplifier() >= 10;
    }

    /** A duration in ticks at {@link #TEMPO}. */
    public static int beat(int ticks) {
        return Math.max(1, (int) Math.round(ticks / TEMPO));
    }

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e instanceof Mob m) || m.getTarget() == null) return;
        rage(e);
        if (e instanceof ArzurosEntity) wild(e, "ArzurosWATimer", ArzurosEntity.DATA_arzurosattack);
        else if (e instanceof BariothEntity) {
            wild(e, "BariothWATimer", BariothEntity.DATA_bariothattack);
            shot(e, "BariothProjectileTimer", BariothEntity.DATA_bariothattack);
        } else if (e instanceof BasariosEntity) {
            wild(e, "BasariosWATimer", BasariosEntity.DATA_basariosattack);
            shot(e, "BasariosProjectileTimer", BasariosEntity.DATA_basariosattack);
        }
        else if (e instanceof NargacugaEntity) wild(e, "NargaWATimer", NargacugaEntity.DATA_nargaattack);
        else if (e instanceof PlesiothEntity) wild(e, "PlesiothWATimer", PlesiothEntity.DATA_plesattacks);
        else if (e instanceof RhenokaikaEntity) wild(e, "RhenoWATimer", RhenokaikaEntity.DATA_rhenoattack);
        else if (e instanceof TetsucabraEntity) wild(e, "TetsucabraWATimer", TetsucabraEntity.DATA_tetsuattack);
        else if (e instanceof UragaanEntity) wild(e, "UraWATimer", UragaanEntity.DATA_uragaanattack);
        else if (e instanceof ZamtriosEntity) wild(e, "ZamtriosWATimer", ZamtriosEntity.DATA_zamattacks);
        else if (e instanceof BlangongaEntity) wild(e, "BlangongaWATimer", BlangongaEntity.DATA_blangoattack);
        else if (e instanceof KhezuEntity) wild(e, "KhezuWATimer", KhezuEntity.DATA_khezuattack);
        else if (e instanceof DeepSeaSomnacanthEntity) wild(e, "DSSWATimer", DeepSeaSomnacanthEntity.DATA_somnaattacks);
    }

    private static final java.util.Map<Class<?>, String> ATTACK_CLOCK = java.util.Map.ofEntries(
            java.util.Map.entry(ArzurosEntity.class, "ArzurosAttackTimer"),
            java.util.Map.entry(BariothEntity.class, "BariothAttackTimer"),
            java.util.Map.entry(BasariosEntity.class, "BasariosAttackTimer"),
            java.util.Map.entry(NargacugaEntity.class, "NargaAttackTimer"),
            java.util.Map.entry(PlesiothEntity.class, "PlesiothAttackTimer"),
            java.util.Map.entry(RhenokaikaEntity.class, "RhenoAttackTimer"),
            java.util.Map.entry(TetsucabraEntity.class, "TetsucabraAttackTimer"),
            java.util.Map.entry(UragaanEntity.class, "UraAttackTimer"),
            java.util.Map.entry(ZamtriosEntity.class, "ZamtriosAttackTimer"),
            java.util.Map.entry(BlangongaEntity.class, "BlangongaAttackTimer"),
            java.util.Map.entry(KhezuEntity.class, "KhezuAttackTimer"),
            java.util.Map.entry(DeepSeaSomnacanthEntity.class, "DSSAttackTimer"));

    /** Enraged (a zone broken, or low: {@code BeastParts}): its attack clock runs half again as fast, never past 2 (the timer's own 1 and 0 stand). */
    private static void rage(LivingEntity e) {
        String k = ATTACK_CLOCK.get(e.getClass());
        if (k == null || !com.groid.cinematics.added.beast.BeastParts.enraged(e) || e.tickCount % 2 != 0) return;
        double c = e.getPersistentData().getDouble(k);
        if (c > 2.0D) e.getPersistentData().putDouble(k, c - 1.0D);
    }

    /** The timer runs after this in the tick: at 1 it steps its clock to 0 and looks for an armed attack to turn into the wild assault. */
    private static void wild(LivingEntity e, String clock, EntityDataAccessor<Boolean> attack) {
        if (e.getPersistentData().getDouble(clock) != 1.0D) return;
        if (busy(e)) e.getPersistentData().putDouble(clock, 2.0D);   // held till the move playing ends
        else if (e.getRandom().nextBoolean()) e.getEntityData().set(attack, true);
    }

    /** The projectile is the other way about: its clock arms it only with no attack armed, which at our pace there nearly always is. */
    private static void shot(LivingEntity e, String clock, EntityDataAccessor<Boolean> attack) {
        if (e.getPersistentData().getDouble(clock) != 1.0D) return;
        if (busy(e)) e.getPersistentData().putDouble(clock, 2.0D);
        else if (e.getRandom().nextBoolean()) e.getEntityData().set(attack, false);
    }

    /** Throws {@code victim} away from {@code from}: {@code h} blocks/tick out, {@code v} up. */
    public static void knock(Entity victim, Entity from, double h, double v) {
        Vec3 d = new Vec3(victim.getX() - from.getX(), 0, victim.getZ() - from.getZ());
        if (d.lengthSqr() < 1.0E-4) d = Vec3.directionFromRotation(0, from.getYRot());
        d = d.normalize().scale(h * 0.9);   // GROID 0.199 had h * 1.5; 0.260 (owner: the jumps push the player OUT of the next blow's reach) a push that keeps them in the fight
        victim.setDeltaMovement(d.x, Math.max(v * 1.3, 0.4), d.z);
        victim.hurtMarked = true;   // a player's motion is the client's: this sends it
    }

    /** The wild assault's pounce: {@code mob} lands with {@code target} just inside its front (0.6 of its half-width out, on the side it came from),
     *  well within the assault's hitbox, rather than dead in its middle. */
    public static void pounce(Entity mob, Entity target) {
        Vec3 d = new Vec3(mob.getX() - target.getX(), 0, mob.getZ() - target.getZ());
        d = d.lengthSqr() < 1.0E-4 ? Vec3.directionFromRotation(0, target.getYRot()) : d.normalize();
        d = d.scale(mob.getBbWidth() * 0.3);
        mob.teleportTo(target.getX() + d.x, target.getY(), target.getZ() + d.z);
        mob.setYRot((float) (Math.atan2(-d.z, -d.x) * 180.0 / Math.PI) - 90.0F);
    }

    /**
     * The wild assault's pounce, and again {@code hitDelay} - 14 ticks later (owner: the attacks that leave and come back never damaged the player: the
     * hitbox was round where the player stood when the beast LEFT). It re-lands on where the player is then, leaving 14 ticks (0.4 s at the tempo) to react.
     */
    public static void pounce(Entity mob, Entity target, int hitDelay) {
        pounce(mob, target);
        if (hitDelay < 24 || !(mob instanceof Mob m)) return;
        M3hBoot.queueServerWork(hitDelay - 14, () -> {
            if (!mob.isAlive() || !target.isAlive() || mob.level() != target.level()) return;
            LivingEntity t = m.getTarget() != null ? m.getTarget() : target instanceof LivingEntity l ? l : null;
            if (t == null) return;
            pounce(mob, t);
            if (t instanceof net.minecraft.server.level.ServerPlayer sp) sp.connection.teleport(sp.getX(), sp.getY(), sp.getZ(), sp.getYRot(), sp.getXRot());
        });
    }

    /** Launches {@code mob} at its target with upward speed {@code vy}, to land touching it; with no target, a short hop the way it faces. */
    public static void leap(Entity mob, double vy) {
        // airborne ~22 ticks at vy 0.8, ~26 at 1.0; horizontal drag (0.91 a tick) sums that to ~9.7 and ~10.2 ticks of the launch speed
        double ticks = vy * 25.5;   // in the air (gravity 0.08, drag 0.98); the horizontal speed's drag (0.91 a tick) sums that to (1 - 0.91^t) / 0.09 ticks of the launch speed
        double reach = (1 - Math.pow(0.91, ticks)) / 0.09;
        LivingEntity t = mob instanceof Mob m ? m.getTarget() : null;
        Vec3 d;
        if (t != null) {
            d = new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ());
            double len = d.length(), stop = (mob.getBbWidth() + t.getBbWidth()) / 2.0 + 0.5;
            d = len < 1.0E-3 ? Vec3.ZERO : d.scale(Math.max(0, len - stop) / len);
        } else {
            d = Vec3.directionFromRotation(0, mob.getYRot()).scale(4.0);
        }
        mob.setDeltaMovement(d.x / reach, vy, d.z / reach);
        mob.hurtMarked = true;
    }
}
