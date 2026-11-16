package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: the real body of a ported beast (M3H, Unnamed Monster), as its model draws it, against the box the game moves it with.
 * <p>
 * The Unnamed beasts are 1.9-2.3 blocks wide boxes on 9-17 block long models (Anjanath's jaws are 8.7 blocks ahead of its middle), and the M3H beasts'
 * boxes stop short of their heads too. Their fights went by the box: they walked in until the player was within a few blocks of their middle, which is
 * inside their necks, and the M3H ones neither push nor are pushed, so a player could stand in them. Measured from the geo models (tools: min/max cube
 * extents times the renderer's scale): {@code front} is the muzzle's distance ahead of the middle, {@code back} the tail's behind it, {@code radius}
 * the trunk's half width (wings and fins left out: one stands under a wing, not in a chest). {@code front} is never past the reach its skills check
 * (UmCombat's clock reach, the procedures' own distance test).
 * <ul>
 * <li>{@link #standoff}: where its fight goal stops, the target in under its head and in reach of its close moves; {@link #under}: one in under its
 * trunk, which its body moves answer.</li>
 * <li>{@link #separate}: anyone standing in the trunk (a capsule along the spine) is eased out sideways, the beast never moved: the box is unchanged.</li>
 * <li>{@link #head}: the point a head attack (bite, head slam, ram) hits, ahead of the middle along the way it faces.</li>
 * </ul>
 */
public final class BeastBody {
    private BeastBody() {}

    /** {@code style}: how it fights between its moves (see {@link BeastEngageGoal}). */
    public record Profile(double front, double back, double radius, Style style) {}

    public enum Style {
        /** Walks straight in and holds its ground: heavy, armoured, slow to turn. */
        BRUTE,
        /** Paces sideways at the edge of its reach, then darts in: the agile hunters. */
        STALKER,
        /** Backs off a few steps after a move to come again with a run-up: the chargers and rammers. */
        CHARGER,
        /** Keeps a little more distance and turns its flank to the target: tail and body swingers. */
        SWEEPER
    }

    private static final Map<Class<?>, Profile> PROFILES = new IdentityHashMap<>();

    static {
        // M3H, scale 1.0
        put(ArzurosEntity.class, 2.5, 2.3, 1.4, Style.BRUTE);
        put(BariothEntity.class, 5.1, 8.5, 2.4, Style.STALKER);
        put(BasariosEntity.class, 4.7, 3.8, 2.8, Style.BRUTE);
        put(BulldromeEntity.class, 3.2, 2.4, 1.1, Style.CHARGER);
        put(BullfangoEntity.class, 1.6, 1.6, 0.8, Style.CHARGER);
        put(NargacugaEntity.class, 5.9, 7.5, 2.3, Style.STALKER);
        put(PlesiothEntity.class, 8.9, 10.6, 3.8, Style.SWEEPER);
        put(RhenokaikaEntity.class, 3.1, 6.0, 2.5, Style.SWEEPER);
        put(TetsucabraEntity.class, 4.4, 4.5, 2.7, Style.CHARGER);
        put(UragaanEntity.class, 6.3, 5.2, 3.0, Style.CHARGER);
        put(ZamtriosEntity.class, 6.3, 5.7, 2.5, Style.SWEEPER);
        put(BlangongaEntity.class, 3.0, 3.0, 1.5, Style.STALKER);   // 0.255
        put(KhezuEntity.class, 2.9, 3.0, 1.3, Style.STALKER);
        put(DeepSeaSomnacanthEntity.class, 4.5, 6.3, 2.0, Style.SWEEPER);
        put(PopoEntity.class, 2.8, 2.0, 1.3, Style.CHARGER);   // 0.269: its own two moves (BeastKits)
        // Unnamed Monster, model extents times the renderer's scale
        put(AnjanathEntity.class, 7.0, 8.5, 1.5, Style.BRUTE);   // jaws at 8.7, but its skills reach 8 from its middle: the target stands in its bite
        put(BarrothEntity.class, 5.1, 6.8, 1.2, Style.CHARGER);
        put(JadeBarrothEntity.class, 5.5, 7.4, 1.3, Style.CHARGER);
        put(GreatGirrosEntity.class, 3.7, 4.5, 1.3, Style.STALKER);
        put(GreatJagrasEntity.class, 4.1, 8.4, 2.0, Style.SWEEPER);
        put(JyuratodusEntity.class, 4.9, 5.4, 1.5, Style.SWEEPER);
        put(RathalosEntity.class, 7.0, 8.7, 2.0, Style.BRUTE);
        put(ZinogreEntity.class, 4.6, 7.7, 2.0, Style.STALKER);
        put(StygianZinogreEntity.class, 4.7, 8.0, 2.1, Style.STALKER);
        // MHEF and Dinosauria (added/mhef), at their renderer scale
        put(com.groid.cinematics.added.mhef.MhefAnjanath.class, 6.0, 9.0, 1.4, Style.BRUTE);
        put(com.groid.cinematics.added.mhef.MhefRathalos.class, 5.6, 9.8, 1.8, Style.BRUTE);
        put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, 5.5, 7.9, 1.2, Style.STALKER);
    }

    private static void put(Class<?> c, double front, double back, double radius, Style style) {
        float k = BeastScale.of(c);
        PROFILES.put(c, new Profile(front * k, back * k, radius * k, style));
    }

    public static Profile of(Entity e) {
        return e == null ? null : PROFILES.get(e.getClass());
    }

    static Profile ofClass(Class<?> c) {
        return PROFILES.get(c);
    }

    /** The way its body faces (body yaw, not head). */
    public static Vec3 forward(Entity e) {
        float yaw = e instanceof LivingEntity l ? l.yBodyRot : e.getYRot();
        return Vec3.directionFromRotation(0, yaw);
    }

    /** Distance from its middle to the target's middle when their boxes touch. */
    public static double contact(Entity mob, LivingEntity target) {
        return (mob.getBbWidth() + target.getBbWidth()) / 2.0 + 0.1;
    }

    /**
     * Distance from its middle to the target's middle where its fight goal stops: the target in under its head, inside the reach of its close moves
     * ({@link BeastKit#engage}), never further out than its boxes touching. GROID 0.199: 0.198's trunk edge left the long-necked ones standing with their
     * jaws 9-11 blocks off a player who was out of reach of their close moves, and the moves that were in reach fired from there: a bite that stopped
     * 2-3 blocks short of the player, every time.
     */
    public static double standoff(Entity mob, LivingEntity target) {
        Profile p = of(mob);
        double touch = contact(mob, target);
        if (p == null) return touch;
        double head = p.front() * 0.8;
        if (mob.getClass().getName().contains(".m3h.")) head = Math.min(head, p.radius() + 3.5);   // its swings' reach (BeastDamage.reaches)
        double kit = BeastKit.engage(mob);
        if (kit > 0) head = Math.min(head, kit);
        return Math.max(touch, head);
    }

    /**
     * Where {@code o} stands against its trunk: {x, z} the flat way out from under it (square off the spine, on o's side; ahead or behind past the
     * chest and hips), and how deep in it is (blocks inside the trunk's edge; 0 or less: clear of it). Null with no profile.
     */
    public static double[] outOf(Entity mob, Entity o) {
        Profile p = of(mob);
        if (p == null) return null;
        Vec3 f = forward(mob);
        double dx = o.getX() - mob.getX(), dz = o.getZ() - mob.getZ();
        double along = dx * f.x + dz * f.z, side = dx * -f.z + dz * f.x;
        double front = p.front() * 0.35, back = p.back() * 0.5, r = p.radius() + o.getBbWidth() / 2.0;
        double deepSide = r - Math.abs(side), deepAlong = Math.min(front - along, along + back);
        double sx = side >= 0 ? -f.z : f.z, sz = side >= 0 ? f.x : -f.x;   // square off the spine, its side (dead on it: its left)
        if (deepAlong < deepSide)   // nearer an end than a flank: out that end
            return along > 0 ? new double[] {f.x, f.z, Math.min(deepAlong, deepSide)} : new double[] {-f.x, -f.z, Math.min(deepAlong, deepSide)};
        return new double[] {sx, sz, Math.min(deepAlong, deepSide)};
    }

    /** The target is in under it: within its trunk, from the hips to the chest, give or take a block. */
    public static boolean under(Entity mob, Entity target) {
        Profile p = of(mob);
        if (p == null) return false;
        Vec3 f = forward(mob);
        double dx = target.getX() - mob.getX(), dz = target.getZ() - mob.getZ();
        double along = dx * f.x + dz * f.z, side = Math.abs(dx * -f.z + dz * f.x);
        return along > -p.back() * 0.45 && along < p.front() * 0.45 && side < p.radius() + 1.0 && target.getY() < mob.getY() + mob.getBbHeight();
    }

    /**
     * Where a head attack lands: {@code frac} of the way out to its muzzle. Falls back to the position the procedure passed for a beast with no
     * profile (or one already gone).
     */
    public static Vec3 head(Entity mob, double x, double y, double z, double frac) {
        Profile p = of(mob);
        if (p == null || mob.isRemoved()) return new Vec3(x, y, z);
        return mob.position().add(forward(mob).scale(p.front() * frac));
    }

    /** Server tick: eases out of its trunk whoever stands in it. */
    public static void separate(LivingEvent.LivingTickEvent event) {
        // GROID 0.198.0: off. It treated the whole neck and tail as solid and shoved anyone at the snout along with it, which, once the beasts walk up to
        // touch their target, carried the player ahead of the beast at its own speed (it never got to attack). The box (the model's trunk, vanilla
        // pushing) is the only body now, like any mob.
        if (true) return;
        LivingEntity mob = event.getEntity();
        if (mob.level().isClientSide() || !mob.isAlive()) return;
        Profile p = of(mob);
        if (p == null) return;
        Vec3 f = forward(mob);
        double spineFront = p.front() * 0.75, spineBack = p.back() * 0.7;   // the neck and tail tip thin out: only the trunk is solid
        double reach = Math.max(spineFront, spineBack) + p.radius() + 1.0;
        for (LivingEntity o : mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(reach, 0.5, reach),
                o -> o != mob && o.isAlive() && !o.isSpectator() && !o.noPhysics && of(o) == null && !(o instanceof Mob m && m.isPassengerOfSameVehicle(mob)))) {
            if (o.getY() > mob.getY() + mob.getBbHeight() * 0.9 || o.getY() + o.getBbHeight() < mob.getY()) continue;   // on its back or under it
            double dx = o.getX() - mob.getX(), dz = o.getZ() - mob.getZ();
            double along = Mth.clamp(dx * f.x + dz * f.z, -spineBack, spineFront);
            double lx = dx - f.x * along, lz = dz - f.z * along;   // from the nearest point of the spine
            double dist = Math.sqrt(lx * lx + lz * lz), min = p.radius() + o.getBbWidth() / 2.0;
            if (dist >= min - 0.05) {
                // at its snout: if it is pressing forward, it shoves the target along with it
                double fwd = mob.getDeltaMovement().x * f.x + mob.getDeltaMovement().z * f.z;
                double nose = dx * f.x + dz * f.z;
                if (fwd > 0.01 && nose > spineFront - 0.5 && nose < p.front() + o.getBbWidth() / 2.0 + 0.6 && dist < p.radius() + 1.0) {
                    Vec3 v = o.getDeltaMovement();
                    double shove = Math.min(0.5, fwd * 1.6 + 0.06);
                    o.setDeltaMovement(v.x * 0.5 + f.x * shove, v.y, v.z * 0.5 + f.z * shove);
                    if (o instanceof ServerPlayer) o.hurtMarked = true;
                }
                continue;
            }
            if (dist < 1.0E-3) { lx = -f.z; lz = f.x; dist = 1.0; }   // dead on the spine: to its side
            double push = Math.min(0.45, (min - dist) * 0.35 + 0.08);
            Vec3 v = o.getDeltaMovement();
            o.setDeltaMovement(v.x * 0.5 + lx / dist * push, v.y, v.z * 0.5 + lz / dist * push);
            // and it gives a little the other way, the more the smaller it is (not mid-move: a move holds its ground)
            if (!BeastEngageGoal.busy(mob)) {
                double give = push * Mth.clamp(1.6 / (p.front() + p.back()), 0.04, 0.35);
                mob.setDeltaMovement(mob.getDeltaMovement().add(-lx / dist * give, 0, -lz / dist * give));
            }
            if (o instanceof ServerPlayer) o.hurtMarked = true;   // a player's motion is its client's: this sends it
        }
    }
}
