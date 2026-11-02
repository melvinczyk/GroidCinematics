package com.groid.cinematics.added.mechmonstrosity.combat;

import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModSounds;
import com.groid.cinematics.added.mechmonstrosity.procedures.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * GROID: decides what the Mech Monstrosity does, replacing the original's six-second timer that picked one attack from a queue of four ({@code MBMODE}).
 * It never starts a move while another runs, waits a short beat between moves (shorter as it is hurt), never repeats a move twice running, picks among the moves
 * that fit the range to its target (weighted), and walks up to a target that is out of reach.
 */
public final class MechDirector {
    private final Random rng = new Random();
    private final List<MechAttack> pool = new ArrayList<>();
    private MechAttack current;
    private int t;
    private long nextAt;
    private String last = "";

    public MechDirector() {
        pool.add(new LaserSweepAttack());
        pool.add(new GatlingAttack());
        pool.add(new TeslaAttack());
        pool.add(new MissileSalvoAttack());
        pool.add(new EmpAttack());
        // the originals, by range: close (A01 .. A16), mid (A09, A17, A03) and far (A13 closes the gap)
        pool.add(new LegacyAttack("A01", 105, 0, 11, 7, b -> A01SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A02", 128, 0, 9, 6, b -> A02SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A04", 130, 0, 10, 4, b -> A04SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A05", 118, 0, 14, 5, b -> A05SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A06", 90, 0, 10, 5, b -> {
            b.getPersistentData().putDouble("MODEA06HIT", 8.0);
            b.getPersistentData().putDouble("MODEA06GL", 1.0);
            A06SETProcedure.execute(b.level(), b);
        }));
        pool.add(new LegacyAttack("A12", 98, 0, 11, 6, b -> A12SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A16", 98, 0, 9, 6, b -> A16SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A09", 98, 9, 24, 6, b -> A09SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A17", 76, 9, 24, 4, b -> A17SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A03", 122, 12, 40, 5, b -> A03SETProcedure.execute(b.level(), b)));
        pool.add(new LegacyAttack("A13", 108, 20, 80, 8, b -> A13SETProcedure.execute(b.level(), b)));
    }

    public boolean busy() { return current != null; }

    public String currentName() { return current == null ? "" : current.name(); }

    /** Starts a named move now (the test command and the director itself). */
    public boolean start(MechMonstrosityEntity boss, String name) {
        for (MechAttack a : pool)
            if (a.name().equalsIgnoreCase(name)) {
                begin(boss, a);
                return true;
            }
        return false;
    }

    public List<String> names() {
        List<String> n = new ArrayList<>();
        for (MechAttack a : pool) n.add(a.name().toLowerCase());
        return n;
    }

    private void begin(MechMonstrosityEntity boss, MechAttack a) {
        if (current != null) current.end(boss);
        current = a;
        t = 0;
        last = a.name();
        com.groid.cinematics.GroidCinematics.LOG.info("[mech] {} (target {} blocks)", a.name(), boss.getTarget() == null ? "none" : String.format("%.0f", (double) boss.distanceTo(boss.getTarget())));
        a.start(boss);
    }

    public void tick(MechMonstrosityEntity boss) {
        if (boss.level().isClientSide || !boss.isAlive()) return;
        long now = boss.level().getGameTime();
        if (current != null) {
            current.tick(boss, t++);
            if (t >= current.duration()) {
                current.end(boss);
                current = null;
                double hp = boss.getHealth() / boss.getMaxHealth();
                nextAt = now + (hp > 0.66 ? 44 : hp > 0.33 ? 34 : 24) + rng.nextInt(16);
            }
            return;
        }
        LivingEntity target = boss.getTarget();
        if (target == null || !target.isAlive()) return;
        double dist = boss.distanceTo(target);
        if (now < nextAt) {
            approach(boss, target, dist);
            return;
        }
        List<MechAttack> fits = new ArrayList<>();
        int total = 0;
        for (MechAttack a : pool)
            if (a.fits(dist) && !a.name().equals(last)) {
                fits.add(a);
                total += a.weight(dist);
            }
        if (fits.isEmpty()) {
            approach(boss, target, dist);
            return;
        }
        int roll = rng.nextInt(Math.max(1, total));
        for (MechAttack a : fits) {
            roll -= a.weight(dist);
            if (roll < 0) {
                begin(boss, a);
                return;
            }
        }
    }

    /** Between moves: turn to the target, and walk to it if it is far. */
    private void approach(MechMonstrosityEntity boss, LivingEntity target, double dist) {
        MechFx.face(boss, target.position(), 5.0f);
        if (dist > 13) {
            Vec3 f = MechFx.forward(boss);
            double sp = dist > 30 ? 0.22 : 0.15;
            boss.setDeltaMovement(f.x * sp, boss.getDeltaMovement().y, f.z * sp);
            if (boss.tickCount % 14 == 0) boss.level().playSound(null, boss.getX(), boss.getY(), boss.getZ(), MechmonstrosityModSounds.WALK.get(), net.minecraft.sounds.SoundSource.HOSTILE, 2.0f, 1.0f);
        }
    }
}
