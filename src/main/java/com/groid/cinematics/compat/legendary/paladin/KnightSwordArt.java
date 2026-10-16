package com.groid.cinematics.compat.legendary.paladin;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.weapon.WeaponArt;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.legendary.paladin.PaladinMoves.WEIGHT;
import static com.groid.cinematics.compat.legendary.paladin.PaladinMoves.beat;

/**
 * <b>The Knight's Sword</b>, the Paladin's blade before the curse took it (in steel; his first-phase moves), each with his own clip on
 * the holder and his own beats at the holder's pace:
 * <ul>
 * <li><b>Double Slash</b> (his double_slash): a dashing cut across, then back.</li>
 * <li><b>Flip Smash</b> (sneak; his flip_smash, then flip_smash_end): the leap and front flip at the foe, the blade brought over and down:
 * soul pillars burst out in a line ahead and everything on it is cut and thrown; then he steps back out of it.</li>
 * <li>Always: its blows stagger.</li>
 * </ul>
 */
public final class KnightSwordArt extends WeaponArt {
    @Override
    public int cooldown(int form, int move) {
        return move == 0 ? 100 : 180;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return move == 0 ? doubleSlash(level, p) : flipSmash(level, p, u);
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        if (p.getAttackStrengthScale(0.5F) > 0.9F) v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, false, false));
        return amount * 1.25F;
    }

    /** double_slash: cuts at his 20 and 36, the sweep and the dash three ticks before each. */
    private static boolean doubleSlash(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "knight_double_slash");
        Powers.at(p, beat(17), () -> {
            PaladinMoves.sweep(level, p, false, false, false);
            PaladinMoves.dash(p, 0.8);
        });
        PaladinMoves.swing(level, p, beat(20), 4, 180, 15F * WEIGHT, 0.5, 0.15, false);
        Powers.at(p, beat(33), () -> {
            PaladinMoves.sweep(level, p, false, true, false);
            PaladinMoves.dash(p, 0.8);
        });
        PaladinMoves.swing(level, p, beat(36), 4, 180, 17F * WEIGHT, 0.6, 0.2, false);
        return true;
    }

    /**
     * flip_smash: the leap at the foe at his tick 6, the overhead sweep at 16, the smash at 19 (pillars in a line, the line cut, and the
     * arc right in front); then flip_smash_end (from 1.63 s of his): the step back at its 18.
     */
    private static boolean flipSmash(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "knight_flip_smash");
        LivingEntity target = Powers.aimed(p, 20);
        Powers.at(p, beat(6), () -> {
            PaladinMoves.leap(p, target, 0.62);
            u.noFallUntil = level.getGameTime() + 60;
            Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1F);
        });
        Powers.at(p, beat(16), () -> PaladinMoves.sweep(level, p, false, false, true));
        Powers.at(p, beat(19), () -> PaladinMoves.lineSlam(level, p, 6, 18F * WEIGHT, 5, false));
        PaladinMoves.swing(level, p, beat(19), 2.5, 140, 18F * WEIGHT, 0.4, 0.6, false);
        Powers.at(p, beat(33 + 18), () -> {
            Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-0.6);
            p.setDeltaMovement(back.x, 0.3, back.z);
            p.hurtMarked = true;
        });
        return true;
    }
}
