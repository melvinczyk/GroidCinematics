package com.groid.cinematics.compat.roaring;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.weapon.WeaponArt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Roaring Blade</b> (the mod's own, forged from what the Knight leaves), drawn as the curved blade he holds, and cutting as he
 * does with his own slashes (drawn for the holder: his slash entities answer only to him). The blade keeps the mod's bar (filled by its
 * hits) and its swooning criticals; its right-click is his now.
 * <ul>
 * <li><b>Dark Slash</b>: three of his slashes thrown from the blade one after another, crossing as they go, cutting all along their way.</li>
 * <li><b>Final Cut</b> (sneak): his ultra slash. The dark drawn into the raised blade, then two of his great slashes cross the ground
 * ahead. With the blade's bar full it is spent on it: the cuts are wider and heavier, his blades fall on all that is left, and the ring
 * of his roar throws them.</li>
 * </ul>
 */
public final class RoaringBladeArt extends WeaponArt {
    /** The mod's own bar on the blade (filled by its hits), and how full it gets. */
    private static final String BAR = "roaring_blade_charge_px";
    private static final int FULL = 40;
    /** The thrown slash goes this far over this many ticks (it eases in, as his actors do). */
    private static final double THROW = 14;
    private static final int FLIGHT = 10;

    @Override
    public int cooldown(int form, int move) {
        return move == 0 ? 70 : 360;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return move == 0 ? darkSlash(level, p) : finalCut(level, p, weapon);
    }

    /** Thrown at ticks 3, 8 and 13, each crossing the last. */
    private static boolean darkSlash(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "roaring_blade_slash");
        float[] tilt = {45, -45, 90};
        for (int i = 0; i < 3; i++) {
            float t = tilt[i];
            Powers.at(p, 3 + i * 5, () -> {
                Vec3 dir = Vec3.directionFromRotation(0, p.getYRot());
                Vec3 from = p.position().add(0, 1.1, 0).add(dir.scale(1.2));
                // short of the first wall
                double reach = 1;
                while (reach < THROW && level.noCollision(new AABB(from.add(dir.scale(reach)), from.add(dir.scale(reach))).inflate(0.3))) reach += 0.5;
                Vec3 to = from.add(dir.scale(reach));
                Powers.sound(level, from, "roaring:entity.knight.swing", 1F, 1.1F);
                Powers.sound(level, from, "roaring:item.roaring_blade.shoot", 0.8F, 1F);
                Powers.actor(level, RoaringPower.slash(p.getYRot() + t, true), from, to, 0, 0, FLIGHT, FLIGHT + 4, 1.4F);
                Set<UUID> hit = new HashSet<>();
                for (int k = 1; k <= FLIGHT; k++) {
                    double a = Math.pow((k - 1) / (double) FLIGHT, 2), b = Math.pow(k / (double) FLIGHT, 2);
                    Vec3 s0 = from.lerp(to, a), s1 = from.lerp(to, b);
                    Powers.at(p, k, () -> {
                        level.sendParticles(RoaringPower.fx("smoke"), s1.x, s1.y, s1.z, 1, 0.2, 0.2, 0.2, 0);
                        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(s0, s1).inflate(1.3), v -> Powers.isFoe(p, v))) {
                            if (!hit.add(v.getUUID())) continue;
                            Vec3 c = v.getBoundingBox().getCenter();
                            level.sendParticles(RoaringPower.fx("cut"), c.x, c.y, c.z, 6, 0.3, 0.4, 0.3, 0.2);
                            Powers.hit(p, v, 8F, s0, 0.3, 0.1);
                        }
                    });
                }
            });
        }
        return true;
    }

    /** The dark is drawn in for 28 ticks; the first great slash shows then and falls with his (CUT ticks later), the second crosses it 6 after. */
    private static boolean finalCut(ServerLevel level, ServerPlayer p, ItemStack weapon) {
        boolean full = weapon.hasTag() && weapon.getTag().getInt(BAR) >= FULL;
        if (full) weapon.getTag().putInt(BAR, 0);
        Powers.anim(p, "roaring_blade_ultra");
        Powers.sound(level, p.position(), full ? "roaring:entity.knight.draw_strong_power" : "roaring:entity.knight.draw_power", 1F, 1F);
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 4, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 1, false, false));
        for (int t = 0; t < 28; t += 2) {
            int tt = t;
            Powers.at(p, t, () -> {
                // the dark drawn in to the raised blade
                double a = tt * 0.5;
                for (int k = 0; k < 3; k++) {
                    double ang = a + k * Math.PI * 2 / 3, r = 3.5 - tt * 0.1;
                    level.sendParticles(RoaringPower.fx("smoke"), p.getX() + Math.cos(ang) * r, p.getY() + 0.4 + tt * 0.06, p.getZ() + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                }
                if (tt % 8 == 0) level.sendParticles(RoaringPower.fx("eye"), p.getEyePosition().x, p.getEyePosition().y, p.getEyePosition().z, 1, 0.1, 0.05, 0.1, 0);
            });
        }
        float scale = full ? 3.2F : 2.3F, dmg = full ? 26F : 18F;
        double r = full ? 5.5 : 4;
        Powers.at(p, 28, () -> {
            Vec3 dir = Vec3.directionFromRotation(0, p.getYRot());
            Vec3 c = Powers.floor(level, p.position().add(dir.scale(r + 1))).add(0, 1, 0);
            Powers.sound(level, c, "roaring:entity.knight.prepare_cut", 1.2F, 1F);
            for (int w = 0; w < 2; w++) {
                int ww = w;
                float yaw = p.getYRot() + (w == 0 ? 45 : -45);
                Powers.at(p, w * 6, () -> Powers.actor(level, RoaringPower.slash(yaw, false), c, c, 0, 0, 0, RoaringPower.CUT + 12, scale));
                Powers.at(p, w * 6 + RoaringPower.CUT, () -> {
                    Powers.sound(level, c, "roaring:entity.knight.slash", 1.3F, ww == 0 ? 0.9F : 0.8F);
                    Powers.shake(level, c, 12, full ? 1F : 0.6F, 10);
                    level.sendParticles(RoaringPower.fx(ww == 0 ? "black" : "red"), c.x, c.y, c.z, 4, r * 0.4, 0.5, r * 0.4, 0);
                    for (LivingEntity v : Powers.foes(p, c, r, 3)) {
                        Vec3 at = v.getBoundingBox().getCenter();
                        level.sendParticles(RoaringPower.fx("cut"), at.x, at.y, at.z, 8, 0.3, 0.4, 0.3, 0.2);
                        Powers.hit(p, v, dmg, c, ww == 1 ? 0.8 : 0.1, ww == 1 ? 0.5 : 0.1);
                    }
                });
            }
            if (!full) return;
            // the bar spent: his roar's ring, and his blades on whatever is still standing
            Powers.at(p, RoaringPower.CUT + 10, () -> {
                Vec3 o = p.position();
                Powers.sound(level, o, "roaring:entity.knight.roar", 1.2F, 1.1F);
                level.sendParticles(RoaringPower.fx("ring"), o.x, o.y + 1, o.z, 1, 0, 0, 0, 0);
                List<LivingEntity> left = Powers.foes(p, o, 14, 6);
                for (int i = 0; i < Math.min(8, left.size() * 2); i++) {
                    LivingEntity v = left.get(i % left.size());
                    double a = Math.toRadians(p.getYRot() + 90 + (i - 3.5) * 26);
                    Vec3 hang = o.add(Math.cos(a) * 1.9, 2.4 + (i % 2) * 0.5, Math.sin(a) * 1.9);
                    Vec3 strike = v.getBoundingBox().getCenter();
                    int still = 8 + i * 2;
                    Powers.actor(level, RoaringPower.blade(strike.subtract(hang)), hang, strike, 0, still, 6, still + 10, 1F);
                    Powers.at(p, still + 6, () -> {
                        if (!v.isAlive()) return;
                        Vec3 at = v.getBoundingBox().getCenter();
                        level.sendParticles(RoaringPower.fx("black"), at.x, at.y, at.z, 1, 0.2, 0.2, 0.2, 0);
                        Powers.sound(level, at, "roaring:item.roaring_blade.shoot", 0.8F, 1.1F);
                        Powers.hit(p, v, 9F, hang, 0.4, 0.1);
                    });
                }
            });
        });
        return true;
    }
}
