package com.groid.cinematics.added.kotm;

import com.groid.cinematics.added.kotm.fx.KotmFx;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * The building blocks of the KOTM beasts' signature moves (docs/beasts/KOTM_OVERHAUL.md): a blow on the ground, a cone, a lane of bursts, a rain, a pull.
 * Every one is an effect from the beast's own vfx folder plus a direct blow (never a harmful projectile or wave: KotmRosterTest). A move is a clip, its
 * contact ticks and a few of these.
 */
public final class KotmSig {
    private KotmSig() {}

    private static Vec3 ground(KotmBeast b, Vec3 p) {
        return new Vec3(p.x, KotmFx.groundY(b.level(), p.x, p.y + 3, p.z), p.z);
    }

    /** A blow on the ground at {@code at}: the effect, a crater (r > 0), whoever is within {@code r} struck and thrown out and up. */
    public static void slam(KotmBeast b, Vec3 at, double r, float damage, String fx, float scale, double out, double up) {
        Vec3 g = ground(b, at);
        if (fx != null) b.fx(fx, g).scale(scale).send();
        if (r >= 3) KotmFx.crater(b.server(), g, r * 0.4, (int) (r * 2.5));
        KotmFx.shake(b.server(), g, 30, Math.min(2F, 0.4F + (float) r * 0.15F), 12);
        b.level().playSound(null, g.x, g.y, g.z, SoundEvents.GENERIC_EXPLODE, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F + (float) r * 0.2F, 0.7F);
        for (LivingEntity v : KotmFx.around(b.level(), b, g, r)) if (KotmFx.hit(b, v, b.dmg(damage), true)) KotmFx.fling(v, g, out, up);
    }

    /** A cone in front of it (range, arc in degrees either side): struck, thrown, set alight for {@code burn} s; {@code fx} plays in front of it. */
    public static void cone(KotmBeast b, double range, double arc, float damage, double out, double up, int burn, String fx, double fwd, double high) {
        if (fx != null) b.fxOn(fx, fwd, high, 0).send();
        float yaw = b.getYRot();
        for (LivingEntity v : KotmFx.around(b.level(), b, b.position(), range)) {
            Vec3 o = v.position().subtract(b.position());
            double a = Math.abs(Mth.wrapDegrees((float) (Math.toDegrees(Math.atan2(-o.x, o.z)) - yaw)));
            if (a <= arc && KotmFx.hit(b, v, b.dmg(damage), true)) {
                KotmFx.fling(v, b.position(), out, up);
                if (burn > 0) v.setSecondsOnFire(burn);
            }
        }
    }

    /** A lane of bursts out from it along {@code angle} (radians off its facing): one every {@code step} blocks, each {@code every} ticks after the last. */
    public static void lane(KotmBeast b, double angle, double len, double step, int every, int start, String fx, float scale, double r, float damage) {
        float yaw = (float) Math.toRadians(b.getYRot()) + (float) angle;
        for (int i = 0, k = 0; i * step < len; i++, k++) {
            double d = 2 + i * step;
            Vec3 p = b.position().add(-Math.sin(yaw) * d, 0, Math.cos(yaw) * d);
            b.after(start + k * every, () -> slam(b, p, r, damage, fx, scale, 0.4, 0.9));
        }
    }

    /** {@code n} bursts at random spots within {@code spread} of {@code c}, one every {@code every} ticks from {@code start}, each shown {@code warn} ticks before by {@code marker}. */
    public static void rain(KotmBeast b, Vec3 c, int n, double spread, int start, int every, String marker, String fx, float scale, double r, float damage) {
        for (int i = 0; i < n; i++) {
            double a = b.getRandom().nextDouble() * Math.PI * 2, d = Math.sqrt(b.getRandom().nextDouble()) * spread;
            Vec3 p = c.add(Math.cos(a) * d, 0, Math.sin(a) * d);
            if (marker != null) b.after(Math.max(0, start + i * every - 12), () -> b.fx(marker, ground(b, p)).send());
            b.after(start + i * every, () -> slam(b, p, r, damage, fx, scale, 0.5, 0.8));
        }
    }

    /** Draws everything within {@code r} toward it, {@code strength} blocks per tick of impulse (a vacuum before the blow). */
    public static void pull(KotmBeast b, double r, double strength) {
        for (LivingEntity v : KotmFx.around(b.level(), b, b.position(), r)) {
            Vec3 d = b.position().subtract(v.position());
            Vec3 n = new Vec3(d.x, 0, d.z).normalize().scale(strength);
            v.setDeltaMovement(v.getDeltaMovement().add(n.x, 0.05, n.z));
            v.hurtMarked = true;
        }
    }

    /** A ring of {@code n} bursts at radius {@code rad} round it. */
    public static void ring(KotmBeast b, int n, double rad, int start, int every, String fx, float scale, double r, float damage) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            Vec3 p = b.position().add(Math.cos(a) * rad, 0, Math.sin(a) * rad);
            b.after(start + i * every, () -> slam(b, p, r, damage, fx, scale, 0.5, 0.8));
        }
    }

    public static void sound(KotmBeast b, SoundEvent s, float vol, float pitch) {
        b.level().playSound(null, b.getX(), b.getY(), b.getZ(), s, net.minecraft.sounds.SoundSource.HOSTILE, vol, pitch);
    }
}
