package com.groid.cinematics.added.m3h;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

/**
 * GROID: keeps the M3H monsters fighting. The originals start their moves from two events only: a landed body bump (LivingAttackEvent: their attacks, once the
 * attack clock has armed them) and a change of target (LivingChangeTargetEvent: the roar, the leap, and the wild assault). Once a monster had its target it
 * rarely changed it, so a wild assault the clock had armed (which disarms the attacks) waited forever, and an armed attack waited on a bump that a big body
 * standing on its target often never landed: it stood there looking. Each server tick while it has a target and is not in a move (the original's Slowness X
 * freeze, or a stun), this runs the same procedures those events run: every half second the target-change one (the leap and the armed wild assault come from it, on
 * the original's own clocks and odds), and the attack one as soon as an attack is armed and the target is in reach. The procedures, flags and odds are the
 * original's; only what calls them is new.
 */
public final class M3hDirector {
    private M3hDirector() {}

    /** Per monster class: its attack and wild-assault flags, and its attacks and target-change procedures. */
    private record Brain(EntityDataAccessor<Boolean> attack, EntityDataAccessor<Boolean> wa, EntityDataAccessor<Boolean> projectile, Method attacks, Method roar) {}

    private static final Map<Class<?>, Brain> BRAINS = new HashMap<>();
    private static final String[][] PROCS = {   // entity class, procedure prefix
            {"ArzurosEntity", "Arzuros"}, {"BariothEntity", "Barioth"}, {"BasariosEntity", "Basarios"}, {"NargacugaEntity", "Nargacuga"},
            {"PlesiothEntity", "Plesioth"}, {"RhenokaikaEntity", "Rhenokaika"}, {"TetsucabraEntity", "Tetsucabra"}, {"UragaanEntity", "Uragaan"},
            {"ZamtriosEntity", "Zamtrios"}};

    private static Brain brain(Class<?> c) {
        return BRAINS.computeIfAbsent(c, k -> {
            String prefix = null;
            for (String[] p : PROCS) if (p[0].equals(k.getSimpleName())) prefix = p[1];
            if (prefix == null) return null;
            try {
                EntityDataAccessor<Boolean> attack = null, wa = null, projectile = null;
                for (Field f : k.getFields()) {
                    if (!Modifier.isStatic(f.getModifiers()) || !f.getName().startsWith("DATA_")) continue;
                    String n = f.getName().toLowerCase();
                    if (n.endsWith("attack") || n.endsWith("attacks")) attack = cast(f.get(null));
                    if (f.getName().endsWith("WA")) wa = cast(f.get(null));
                    if (n.endsWith("projectiletimer")) projectile = cast(f.get(null));
                }
                String pkg = M3hDirector.class.getPackageName() + ".procedures.";
                return new Brain(attack, wa, projectile, execute(Class.forName(pkg + prefix + "AttacksProcedure")), execute(Class.forName(pkg + prefix + "ROARProcedure")));
            } catch (ReflectiveOperationException ex) {
                org.slf4j.LoggerFactory.getLogger(M3hDirector.class).error("m3h director: " + k.getSimpleName(), ex);
                return null;
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static EntityDataAccessor<Boolean> cast(Object o) {
        return (EntityDataAccessor<Boolean>) o;
    }

    /** The procedure's public {@code execute} without the event: (world, x, y, z, [victim,] monster). */
    private static Method execute(Class<?> proc) {
        Method best = null;
        for (Method m : proc.getMethods())
            if (m.getName().equals("execute") && Modifier.isStatic(m.getModifiers()) && m.getParameterTypes()[0] == LevelAccessor.class) best = m;
        return best;
    }

    static void tick(LivingEntity e) {
        if (!(e instanceof Mob mob)) return;
        hold(e, mob);
        Brain b = brain(e.getClass());
        if (b == null) {                     // Bulldrome, Popo: no original procedures, only their brutal moves
            LivingEntity t0 = mob.getTarget();
            if (t0 != null && t0.isAlive() && !busy(e)) com.groid.cinematics.added.m3h.brutal.Brutal.tick(e, t0);
            return;
        }
        LivingEntity t = mob.getTarget();
        if (t == null || !t.isAlive()) return;
        armSpecials(e, b);
        if (busy(e)) return;
        if (com.groid.cinematics.added.m3h.brutal.Brutal.tick(e, t)) return;     // the brutal moves (docs/proposals/M3H_BRUTAL_ATTACKS.md)
        Boolean waArmed = b.wa() == null ? null : e.getEntityData().get(b.wa());
        Boolean attackArmed = b.attack() == null ? null : e.getEntityData().get(b.attack());
        // the attack: armed, and the target within reach of its front (the original waited on a body bump landing)
        if (Boolean.TRUE.equals(attackArmed) && e.distanceToSqr(t) <= M3hBoot.reachSqr(e, t) * 1.44) {   // a little past its melee reach
            mob.getLookControl().setLookAt(t, 30, 30);
            run(b.attacks(), e, t, t.getX(), t.getY(), t.getZ());
            return;
        }
        // the target-change procedure, as if the target had just been taken again: a waiting wild assault goes off at once, the leap on its own clock
        if (Boolean.TRUE.equals(waArmed) || e.tickCount % 10 == 0) run(b.roar(), e, t, e.getX(), e.getY(), e.getZ());
    }

    /**
     * The wild assault and the projectile arm on their own clocks. The originals armed them only if, on the tick the clock ran out, an attack happened to be
     * armed and waiting (the wild assault) or none was (the projectile); with attacks going off as soon as they arm, the wild assault almost never armed. Here,
     * as the clock runs out, the flag is set as the original's timer would set it (the wild assault takes the armed attack's place, as there).
     */
    private static void armSpecials(LivingEntity e, Brain b) {
        var pd = e.getPersistentData();
        for (String k : pd.getAllKeys()) {
            if (k.endsWith("WATimer") && b.wa() != null && pd.getDouble(k) == 1.0D && !e.getEntityData().get(b.wa())) {
                e.getEntityData().set(b.wa(), true);
                if (b.attack() != null) e.getEntityData().set(b.attack(), false);
            }
            if (k.endsWith("ProjectileTimer") && b.projectile() != null && pd.getDouble(k) == 1.0D) e.getEntityData().set(b.projectile(), true);
        }
    }

    /** In a move: the original freezes a monster with Slowness X for each attack, roar and leap, and a stun holds it. */
    private static boolean busy(LivingEntity e) {
        return M3hBoot.busy(e);
    }

    /** The facing a move holds (frozen in a move it still turned: the move-control and look goals kept at it, and its lunges curved). */
    private static final Map<LivingEntity, Float> LOCK = new java.util.WeakHashMap<>();

    /** A move faced its target on purpose: hold this facing now. */
    public static void relock(LivingEntity e) {
        if (LOCK.containsKey(e)) LOCK.put(e, e.getYRot());
    }

    /** Each tick, target or not: in a move it holds its facing and does not walk; out of one it is never left invisible (a vanish or a dive cut short). */
    private static void hold(LivingEntity e, Mob mob) {
        if (busy(e)) {
            Float yaw = LOCK.computeIfAbsent(e, k -> e.yBodyRot);
            e.setYRot(yaw);
            e.yBodyRot = yaw;
            e.yHeadRot = yaw;
            mob.getNavigation().stop();
        } else {
            LOCK.remove(e);
            if (e.isInvisible()) e.setInvisible(false);
        }
    }

    private static void run(Method m, Entity monster, Entity victim, double x, double y, double z) {
        if (m == null) return;
        try {
            if (m.getParameterCount() == 5) m.invoke(null, monster.level(), x, y, z, monster);
            else m.invoke(null, monster.level(), x, y, z, victim, monster);
        } catch (ReflectiveOperationException ex) {
            org.slf4j.LoggerFactory.getLogger(M3hDirector.class).error("m3h director: " + m.getDeclaringClass().getSimpleName(), ex);
        }
    }
}
