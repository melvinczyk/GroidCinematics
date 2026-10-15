package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.armor.power.Powers;
import com.groid.cinematics.weapon.WeaponArt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.miauczel.legendary_monsters.Particle.custom.SoulSweepParticle;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.SoulPillarEntity;

/**
 * <b>The Soul Great Sword</b>, the Possessed Paladin's own (the item's own parry and phantom daggers give way to his moves): its holder
 * fights as he did with it, from his own goals' beats, a little quicker than he is.
 * <ul>
 * <li><b>Side-Roll Spin Slash</b>: a roll aside, the sword drawn back, then two full spins, each a sweep of the blade round every foe near,
 * the holder dashing through them with soul pillars rising in their wake.</li>
 * <li><b>Jump Smash</b> (sneak): a leap at the foe and the blade driven down where they land: his soul blades tear out of the ground in a
 * line and a ring shakes the ground; a beat later the second smash makes blades fall on whatever is aimed at.</li>
 * </ul>
 */
public final class SoulGreatSwordArt extends WeaponArt {
    private static final String LAND = "swordSmashAt";

    @Override
    public int cooldown(int form, int move) {
        return move == 0 ? 160 : 240;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return move == 0 ? spin(level, p) : smash(level, p, u);
    }

    /** His sweep, as he makes it (a wide pale arc round him), here for the holder. */
    private static void sweep(ServerLevel level, ServerPlayer p) {
        float yaw = (float) Math.toRadians(-p.yBodyRot + 180F);
        level.sendParticles(new SoulSweepParticle.SweepData(2.4F, yaw, 0.6F), p.getX(), p.getY() + p.getBbHeight() / 2 + 0.5, p.getZ(), 0, 0, 0, 0, 0);
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.75F);
    }

    /** A round of his 360-degree blow: everything near is cut, and thrown. */
    private static void round(ServerLevel level, ServerPlayer p, float dmg) {
        Vec3 c = p.position();
        Powers.shake(level, c, 8, 0.2F, 8);
        Powers.sound(level, c, "legendary_monsters:posessed_paladin_spin", 1F, 1F);
        level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 1, c.z, 14, 1.6, 0.5, 1.6, 0.05);
        for (LivingEntity v : Powers.foes(p, c, 4.2, 2.5)) {
            Powers.hit(p, v, dmg, c, 0.9, 0.25);
            Vec3 at = v.getBoundingBox().getCenter();
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 6, 0.3, 0.4, 0.3, 0.05);
        }
    }

    /** A soul pillar rising {@code ahead} blocks in front of the holder (his dash leaves a few at every step). */
    private static void pillar(ServerLevel level, ServerPlayer p, double ahead, double aside, int delay) {
        Vec3 f = Vec3.directionFromRotation(0, p.getYRot()), s = new Vec3(-f.z, 0, f.x);
        Vec3 at = p.position().add(f.scale(ahead)).add(s.scale(aside));
        Double y = PaladinPower.floorY(level, at.x, at.z, p.getY() - 3, p.getY() + 2);
        if (y == null) return;
        level.addFreshEntity(Powers.own(new SoulPillarEntity(level, at.x, y, at.z, (float) Math.toRadians(p.getYRot() + 90F), delay, p, 20, 8F, false), p));
    }

    /** His timings (roll at 4; spins at 38 and 54 of his 4.9 seconds) at the holder's pace: roll at 3, spins at 21 and 32. */
    private static boolean spin(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_spin");
        Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
        Vec3 side = new Vec3(-f.z, 0, f.x).scale(p.getRandom().nextBoolean() ? 1 : -1);
        Powers.at(p, 3, () -> {
            Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1F);
            p.setDeltaMovement(side.x * 0.95, 0.12, side.z * 0.95);
            p.hurtMarked = true;
        });
        // the dash through the spins: forward a step a tick, with a pillar at every third
        for (int t = 18; t < 34; t++) {
            int tt = t;
            Powers.at(p, t, () -> {
                Vec3 dir = Vec3.directionFromRotation(0, p.getYRot());
                p.setDeltaMovement(dir.x * 0.5, p.getDeltaMovement().y, dir.z * 0.5);
                p.hurtMarked = true;
                if (tt % 3 == 0) {
                    pillar(level, p, 1.5, 0, 1);
                    pillar(level, p, 1.5, 2, 1);
                    pillar(level, p, 1.5, -2, 1);
                }
            });
        }
        Powers.at(p, 18, () -> sweep(level, p));
        Powers.at(p, 21, () -> round(level, p, 14F));
        Powers.at(p, 29, () -> sweep(level, p));
        Powers.at(p, 32, () -> round(level, p, 17F));
        return true;
    }

    /** His jump smash: up toward the foe at tick 4, the blade down on landing, then again (his hits land at 4 and 31 after the landing; here 0 and 14). */
    private static boolean smash(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "soul_sword_smash");
        LivingEntity aimed = Powers.aimed(p, 24);
        Powers.at(p, 4, () -> {
            Vec3 d = aimed != null ? aimed.position().subtract(p.position()).multiply(1, 0, 1) : Vec3.directionFromRotation(0, p.getYRot()).scale(6);
            double len = Math.min(d.length(), 9);
            Vec3 dir = d.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot()) : d.normalize();
            Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.8F);
            p.setDeltaMovement(dir.x * len * 0.09, 0.78, dir.z * len * 0.09);
            p.hurtMarked = true;
            u.noFallUntil = level.getGameTime() + 80;
            u.data.put(LAND, level.getGameTime());
        });
        return true;
    }

    /** The jump is done when they are down again (or after three seconds): the first smash. */
    @Override
    public void held(ServerPlayer p, ItemStack weapon, int form, Powers.Use u) {
        Object at = u.data.get(LAND);
        if (!(at instanceof Long since)) return;
        ServerLevel level = p.serverLevel();
        long age = level.getGameTime() - since;
        if (age < 6 || !p.onGround() && age < 60) return;
        u.data.remove(LAND);
        slam(level, p, 18F, 1);
        Powers.at(p, 14, () -> slam(level, p, 18F, 2));
    }

    /** One smash: the ring round the holder, his blades in a zigzag line out ahead, and (the second) blades fallen on what was aimed at. */
    private static void slam(ServerLevel level, ServerPlayer p, float dmg, int which) {
        Vec3 c = p.position();
        Powers.sound(level, c, "legendary_monsters:soul_shield_smash", 1.2F, 0.75F);
        Powers.shake(level, c, 10, 0.3F, 12);
        level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.2, c.z, 30, 2.2, 0.1, 2.2, 0.03);
        for (LivingEntity v : Powers.foes(p, c, 5, 4)) {
            Powers.hit(p, v, dmg, c, which == 2 ? 0.9 : 0.2, which == 2 ? 0.5 : 0.1);
        }
        float yaw = p.getYRot();
        Vec3 dir = Vec3.directionFromRotation(0, yaw), side = new Vec3(-dir.z, 0, dir.x);
        for (int i = 0; i < 12; i++) {
            // zigzag across the line, the second smash's the other way
            double zig = Math.sin(i * 1.3 + which * Math.PI) * 1.4;
            Vec3 at = c.add(dir.scale(2 + i * 1.4)).add(side.scale(zig));
            PaladinPower.blade(level, p, at.x, at.z, p.getY() - 3, p.getY() + 2, (yaw + 90) * Mth.DEG_TO_RAD, i, false);
        }
        if (which == 2) {
            int k = 0;
            for (LivingEntity v : Powers.foes(p, c, 12, 6)) if (k++ < 4) PaladinPower.rain(level, p, v, 3, 4 + k * 2);
        }
    }
}
