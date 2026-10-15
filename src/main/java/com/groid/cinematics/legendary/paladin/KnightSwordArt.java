package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.armor.power.Powers;
import com.groid.cinematics.weapon.WeaponArt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * <b>The Knight's Sword</b>, the blade the Paladin carried before the curse hardened it (his old attacks, ATTACK1 to ATTACK7), in steel:
 * <ul>
 * <li><b>Knight's Combo</b>: two dashing slashes, each cutting the arc ahead, and a spin to finish, as his triple combo does.</li>
 * <li><b>Stab and Slam</b> (sneak): a lunge at the foe aimed at; the point takes hold of it, drags it back, and the blade comes down
 * on it with a ring of soul fire's weight.</li>
 * <li>Always: its blows stagger.</li>
 * </ul>
 */
public final class KnightSwordArt extends WeaponArt {
    private static final float WEIGHT = 1.4F;

    @Override
    public int cooldown(int form, int move) {
        return move == 0 ? 120 : 220;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return move == 0 ? combo(level, p) : stab(level, p);
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        if (p.getAttackStrengthScale(0.5F) > 0.9F) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
        return amount * 1.25F;
    }

    /** His combo's beats (dashes at 43 and 60, blows at 47 and 64, the spin at 82) at the holder's pace: blows at 7, 15 and 25. */
    private static boolean combo(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "knight_combo");
        SoulGreatSwordArt.dash(level, p, 2, 8, 0.55, false);
        SoulGreatSwordArt.dash(level, p, 10, 16, 0.55, false);
        SoulGreatSwordArt.dash(level, p, 19, 26, 0.45, false);
        for (int i = 0; i < 3; i++) {
            boolean last = i == 2;
            int at = new int[] {7, 15, 25}[i];
            Powers.at(p, at - 2, () -> SoulGreatSwordArt.sweep(level, p, false, last ? 2.8F : 2.2F));
            Powers.at(p, at, () -> {
                Vec3 c = p.position(), face = Vec3.directionFromRotation(0, p.getYRot());
                for (LivingEntity v : Powers.foes(p, c, last ? 4.4 : 3.8, 2.5)) {
                    Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                    if (!last && to.lengthSqr() > 1 && to.normalize().dot(face) < 0.1) continue;
                    Powers.hit(p, v, (last ? 18F : 13F) * WEIGHT, c, last ? 1.0 : 0.5, last ? 0.35 : 0.15);
                    Vec3 b = v.getBoundingBox().getCenter();
                    level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, b.x, b.y, b.z, 5, 0.3, 0.4, 0.3, 0.05);
                }
                Powers.shake(level, c, 6, last ? 0.3F : 0.15F, 6);
            });
        }
        return true;
    }

    /** The lunge at tick 6, the point taking hold (and dragging the foe back) at 9, the blade down at 28. */
    private static boolean stab(ServerLevel level, ServerPlayer p) {
        LivingEntity target = Powers.aimed(p, 10);
        if (target == null) return false;
        Powers.anim(p, "knight_stab");
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 1.1F);
        Powers.at(p, 6, () -> {
            Vec3 d = target.position().subtract(p.position()).multiply(1, 0, 1);
            if (d.lengthSqr() < 1e-4) return;
            d = d.normalize();
            p.setDeltaMovement(d.x * 0.9, 0.1, d.z * 0.9);
            p.hurtMarked = true;
        });
        Powers.at(p, 9, () -> {
            if (!target.isAlive() || target.distanceToSqr(p) > 100) return;
            Vec3 front = p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(1.8));
            Powers.hit(p, target, 10F * WEIGHT, p.position(), 0, 0);
            target.teleportTo(front.x, p.getY(), front.z);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 5, false, false));
            Powers.sound(level, front, "legendary_monsters:soul_shield_smash", 0.8F, 1.3F);
        });
        Powers.at(p, 28, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "legendary_monsters:soul_shield_smash", 1.2F, 0.8F);
            Powers.shake(level, c, 10, 0.3F, 12);
            level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.2, c.z, 26, 2, 0.1, 2, 0.03);
            for (LivingEntity v : Powers.foes(p, c, 4.5, 3)) Powers.hit(p, v, 22F * WEIGHT, c, 0.9, 0.5);
            SoulGreatSwordArt.slam(level, p, 0F, 1, false);
        });
        return true;
    }
}
