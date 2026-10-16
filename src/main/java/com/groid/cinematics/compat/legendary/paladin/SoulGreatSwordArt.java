package com.groid.cinematics.compat.legendary.paladin;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.weapon.WeaponArt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.legendary.paladin.PaladinMoves.WEIGHT;
import static com.groid.cinematics.compat.legendary.paladin.PaladinMoves.beat;

/**
 * <b>The Soul Great Sword</b>, the Possessed Paladin's own (the item's own parry and phantom daggers give way to his moves), in the two
 * states he fights in: swap hands (F) turns it from one to the other. Each move is one of his, with his own clip on the holder
 * (retargeted, a quarter quicker) and his own beats at that pace (his tick in a comment, ours from {@link PaladinMoves#beat}).
 * <ul>
 * <li>Soul (blue): <b>Side-Roll Spin Slash</b> (his side_roll_spin): a roll aside, then two whirling cuts all round as he dashes on
 * through, soul pillars rising behind. <b>Jump Smash</b> (sneak; his jump_pre, jump_fall, jump_smash): the leap at the foe, and where the
 * holder lands the blade goes in: the ring, and two zigzags of soul blades tearing out ahead.</li>
 * <li>Fractured Omen (red, his second phase, the blade burning with red souls): <b>Double Slash Slam</b> (his double_slash_end): two
 * dashing cuts, then the overhead slam down a line of soul pillars. <b>Phantom Daggers</b> (sneak; his throw_double): three volleys of red
 * daggers, which come back to the hand.</li>
 * <li>Always: its blows cut deeper; in the Omen they drink what they cut.</li>
 * </ul>
 */
public final class SoulGreatSwordArt extends WeaponArt {
    public static final int SOUL = 0, OMEN = 1;
    private static final String LAND = "soulSwordLeap";

    @Override
    public int forms() {
        return 2;
    }

    @Override
    public int cooldown(int form, int move) {
        if (form == SOUL) return move == 0 ? 140 : 200;
        return move == 0 ? 160 : 180;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (form == SOUL) return move == 0 ? spin(level, p) : jump(level, p, u);
        return move == 0 ? doubleSlash(level, p) : daggers(level, p);
    }

    @Override
    public void formed(ServerPlayer p, ItemStack weapon, int form) {
        ServerLevel level = p.serverLevel();
        Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, -0.5, 0);
        boolean red = form == OMEN;
        level.sendParticles(PaladinMoves.particle(red ? "soul_explosion_red" : "soul_explosion", ParticleTypes.SOUL), hand.x, hand.y, hand.z, 1, 0, 0, 0, 0);
        Powers.sound(level, p.position(), "legendary_monsters:soul_fly", 1.1F, red ? 0.6F : 1.2F);
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        if (form == OMEN) {
            p.heal(amount * 0.1F);
            Vec3 at = v.getBoundingBox().getCenter();
            p.serverLevel().sendParticles(PaladinMoves.particle("ghostly_soul_red", ParticleTypes.SOUL_FIRE_FLAME), at.x, at.y, at.z, 4, 0.3, 0.4, 0.3, 0.02);
            return amount * 1.5F;
        }
        return amount * 1.25F;
    }

    @Override
    public void held(ServerPlayer p, ItemStack weapon, int form, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        // red souls curl off the Omen blade
        if (form == OMEN && (level.getGameTime() + p.getId()) % 4 == 0) {
            Vec3 f = Vec3.directionFromRotation(0, p.yBodyRot), at = p.position().add(f.x * 0.7, 1.0 + level.random.nextDouble() * 0.8, f.z * 0.7);
            level.sendParticles(PaladinMoves.particle("ghostly_soul_red", ParticleTypes.SOUL_FIRE_FLAME), at.x, at.y, at.z, 1, 0.25, 0.3, 0.25, 0.01);
        }
        Object at = u.data.get(LAND);
        if (!(at instanceof Long since)) return;
        long age = level.getGameTime() - since;
        if (!p.onGround()) u.data.put(LAND + "Air", true);
        if (!(p.onGround() && u.data.containsKey(LAND + "Air")) && age < 60) return;
        u.data.remove(LAND);
        u.data.remove(LAND + "Air");
        land(level, p);
    }

    // ------------------------------------------------------------------ Soul

    /** side_roll_spin: the roll at his tick 4; the first cut at 41 (its sweep at 38, the dash from there to 54); the second at 54. */
    private static boolean spin(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_spin");
        Vec3 f = Vec3.directionFromRotation(0, p.getYRot());
        Vec3 side = new Vec3(-f.z, 0, f.x);
        Powers.at(p, beat(4), () -> {
            Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1F);
            p.setDeltaMovement(side.x * 0.75, 0.1, side.z * 0.75);
            p.hurtMarked = true;
        });
        Powers.at(p, beat(38), () -> PaladinMoves.sweep(level, p, false, true, false));
        PaladinMoves.every(p, beat(38), beat(54), t -> {
            PaladinMoves.dash(p, 0.45);
            // his pillars rise behind him as he goes, three abreast
            if (t % 3 == 0) {
                Vec3 back = p.position().subtract(Vec3.directionFromRotation(0, p.getYRot()));
                for (int k = -1; k <= 1; k++) PaladinMoves.pillar(level, p, back.add(Vec3.directionFromRotation(0, p.getYRot() + 90).scale(k * 2)), 1, false);
            }
        });
        PaladinMoves.swing(level, p, beat(41), 4, 360, 17F * WEIGHT, 0.8, 0.2, false);
        Powers.at(p, beat(54), () -> PaladinMoves.sweep(level, p, false, true, false));
        PaladinMoves.swing(level, p, beat(54), 4, 360, 17F * WEIGHT, 1.0, 0.3, false);
        return true;
    }

    /** jump_pre: the leap at his tick 24; jump_fall till the ground; then jump_smash (see {@link #land}). */
    private static boolean jump(ServerLevel level, ServerPlayer p, Powers.Use u) {
        if (!p.onGround()) return false;
        Powers.anim(p, "soul_sword_jump");
        LivingEntity target = Powers.aimed(p, 24);
        Powers.at(p, beat(24), () -> {
            Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.8F);
            PaladinMoves.leap(p, target, 0.8);
            u.noFallUntil = level.getGameTime() + 100;
            u.data.put(LAND, level.getGameTime());
        });
        return true;
    }

    /** jump_smash: at his tick 4 the blade goes in (an arc ahead, the ring, a zigzag of blades), at 7 a second zigzag. */
    private static void land(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_smash");
        Powers.at(p, beat(4), () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "legendary_monsters:soul_shield_smash", 1.2F, 0.75F);
            PaladinMoves.ring(level, c, 5, false);
            PaladinMoves.zigzag(level, p, 12, 10F * WEIGHT, false, false);
        });
        PaladinMoves.swing(level, p, beat(4), 3.5, 180, 24F * WEIGHT, 0.6, 0.5, false);
        Powers.at(p, beat(7), () -> PaladinMoves.zigzag(level, p, 12, 12F * WEIGHT, true, false));
    }

    // ------------------------------------------------------------------ Fractured Omen

    /** double_slash_end: cuts at his 20 and 36 (sweeps and dashes 3 before), the overhead sweep and dash at 59, the slam at 62. */
    private static boolean doubleSlash(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_omen_slash");
        Powers.at(p, beat(17), () -> {
            PaladinMoves.sweep(level, p, true, false, false);
            PaladinMoves.dash(p, 0.8);
        });
        PaladinMoves.swing(level, p, beat(20), 4, 180, 15F * WEIGHT, 0.5, 0.15, true);
        Powers.at(p, beat(33), () -> {
            PaladinMoves.sweep(level, p, true, true, false);
            PaladinMoves.dash(p, 0.8);
        });
        PaladinMoves.swing(level, p, beat(36), 4, 180, 17F * WEIGHT, 0.5, 0.15, true);
        Powers.at(p, beat(59), () -> {
            PaladinMoves.sweep(level, p, true, false, true);
            PaladinMoves.dash(p, 0.6);
        });
        Powers.at(p, beat(62), () -> PaladinMoves.lineSlam(level, p, 6, 18F * WEIGHT, 5, true));
        return true;
    }

    /** throw_double: daggers at his 12 (three), 30 (four) and 32 (three). */
    private static boolean daggers(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_daggers");
        LivingEntity target = Powers.aimed(p, 32);
        Powers.at(p, beat(12), () -> PaladinMoves.daggers(level, p, target, 3, 30, 8F * WEIGHT, true));
        Powers.at(p, beat(30), () -> PaladinMoves.daggers(level, p, target, 4, 30, 8F * WEIGHT, true));
        Powers.at(p, beat(32), () -> PaladinMoves.daggers(level, p, target, 3, 30, 8F * WEIGHT, true));
        return true;
    }
}
