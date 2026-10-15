package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.armor.power.Powers;
import com.groid.cinematics.weapon.WeaponArt;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.miauczel.legendary_monsters.Particle.custom.SoulSweepParticle;
import net.miauczel.legendary_monsters.Particle.custom.SoulSweepRedParticle;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.FallingSoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.SoulPillarEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.Projectile.ThrownPhantomDaggerEntity;

import java.util.List;
import java.util.function.IntConsumer;

/**
 * <b>The Soul Great Sword</b>, the Possessed Paladin's own (the item's own parry and phantom daggers give way to his moves), in the two
 * states he fights in: swap hands (F) turns it from one to the other. His own beats, a little quicker than he is, at more than his weight.
 * <ul>
 * <li>Soul (blue): <b>Side-Roll Spin Slash</b>: a roll aside, the sword drawn back, then two full spins, each a sweep round every foe near,
 * the holder dashing through them with soul pillars rising behind. <b>Jump Smash</b> (sneak): a leap at the foe and the blade driven
 * down where they land: soul blades tear out of the ground in a line; a beat later the second smash makes blades fall on what is aimed at.</li>
 * <li>Fractured Omen (red, Orion's second phase, the blade glowing with red souls): <b>Double Slash Slam</b>: two red sweeps as the holder
 * dashes, and the slam: red blades in a ring and falling on every foe near. <b>Phantom Daggers</b> (sneak): seven red daggers thrown
 * in a fan, which come back to the hand.</li>
 * <li>Always: its blows cut deeper; in the Omen they drink what they cut.</li>
 * </ul>
 */
public final class SoulGreatSwordArt extends WeaponArt {
    public static final int SOUL = 0, OMEN = 1;
    private static final String LAND = "swordSmashAt";
    /** The blade's weight over the mod's (spin, smash and Omen moves hit this much harder than his own do). */
    private static final float WEIGHT = 1.4F;

    @Override
    public int forms() {
        return 2;
    }

    @Override
    public int cooldown(int form, int move) {
        if (form == SOUL) return move == 0 ? 150 : 220;
        return move == 0 ? 140 : 200;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (form == SOUL) return move == 0 ? spin(level, p) : smash(level, p, u, false);
        return move == 0 ? doubleSlash(level, p) : daggers(level, p);
    }

    @Override
    public void formed(ServerPlayer p, ItemStack weapon, int form) {
        ServerLevel level = p.serverLevel();
        Powers.anim(p, "soul_sword_form");
        Vec3 hand = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, -0.5, 0);
        if (form == OMEN) {
            level.sendParticles(red("soul_explosion_red", ParticleTypes.SOUL_FIRE_FLAME), hand.x, hand.y, hand.z, 24, 0.6, 0.6, 0.6, 0.05);
            Powers.sound(level, p.position(), "legendary_monsters:soul_fly", 1.2F, 0.6F);
            Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_spin", 1F, 0.7F);
        } else {
            level.sendParticles(ParticleTypes.SOUL, hand.x, hand.y, hand.z, 16, 0.5, 0.5, 0.5, 0.03);
            Powers.sound(level, p.position(), "legendary_monsters:soul_fly", 1F, 1.2F);
        }
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        if (form == OMEN) {
            p.heal(amount * 0.1F);
            Vec3 at = v.getBoundingBox().getCenter();
            p.serverLevel().sendParticles(red("ghostly_soul_red", ParticleTypes.SOUL_FIRE_FLAME), at.x, at.y, at.z, 4, 0.3, 0.4, 0.3, 0.02);
            return amount * 1.5F;
        }
        return amount * 1.25F;
    }

    /** Red souls curl off the Omen blade (a few every few ticks, only near the holder). */
    @Override
    public void held(ServerPlayer p, ItemStack weapon, int form, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        if (form == OMEN && (level.getGameTime() + p.getId()) % 4 == 0) {
            Vec3 f = Vec3.directionFromRotation(0, p.yBodyRot), at = p.position().add(f.x * 0.7, 1.0 + level.random.nextDouble() * 0.8, f.z * 0.7);
            level.sendParticles(red("ghostly_soul_red", ParticleTypes.SOUL_FIRE_FLAME), at.x, at.y, at.z, 1, 0.25, 0.3, 0.25, 0.01);
        }
        Object at = u.data.get(LAND);
        if (!(at instanceof Long since)) return;
        long age = level.getGameTime() - since;
        // down again, once it has been off the ground (or after three seconds): the first smash
        if (!p.onGround()) u.data.put(LAND + "Air", true);
        if (age < 6 || !(p.onGround() && u.data.containsKey(LAND + "Air")) && age < 60) return;
        u.data.remove(LAND);
        u.data.remove(LAND + "Air");
        boolean omen = Boolean.TRUE.equals(u.data.remove(LAND + "Red"));
        slam(level, p, 18F * WEIGHT, 1, omen);
        Powers.at(p, 14, () -> slam(level, p, 18F * WEIGHT, 2, omen));
    }

    // ------------------------------------------------------------------ shared

    /** A registered particle of the mod's by its name, or {@code fallback}. */
    static ParticleOptions red(String name, ParticleOptions fallback) {
        var t = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("legendary_monsters", name));
        return t instanceof ParticleOptions o ? o : fallback;
    }

    /** His sweep, as he makes it (a wide arc round him), blue or red. */
    static void sweep(ServerLevel level, ServerPlayer p, boolean red, float size) {
        float yaw = (float) Math.toRadians(-p.yBodyRot + 180F);
        ParticleOptions arc = red ? new SoulSweepRedParticle.SweepData(size, yaw, 0.6F) : new SoulSweepParticle.SweepData(size, yaw, 0.6F);
        level.sendParticles(arc, p.getX(), p.getY() + p.getBbHeight() / 2 + 0.5, p.getZ(), 0, 0, 0, 0, 0);
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.75F);
    }

    /** A round of his 360-degree blow: everything near is cut, and thrown. */
    static void round(ServerLevel level, ServerPlayer p, float dmg, boolean red) {
        Vec3 c = p.position();
        Powers.shake(level, c, 8, 0.2F, 8);
        Powers.sound(level, c, "legendary_monsters:posessed_paladin_spin", 1F, 1F);
        ParticleOptions soul = red ? red("ghostly_soul_red", ParticleTypes.SOUL_FIRE_FLAME) : ParticleTypes.SOUL;
        level.sendParticles(soul, c.x, c.y + 1, c.z, 14, 1.6, 0.5, 1.6, 0.05);
        for (LivingEntity v : Powers.foes(p, c, 4.2, 2.5)) {
            Powers.hit(p, v, dmg, c, 0.9, 0.25);
            Vec3 at = v.getBoundingBox().getCenter();
            level.sendParticles(red ? red("soul_strike_red", ParticleTypes.SOUL_FIRE_FLAME) : ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, 6, 0.3, 0.4, 0.3, 0.05);
        }
    }

    /** A soul pillar rising {@code ahead} blocks in front of the holder and {@code aside} to the side. */
    static void pillar(ServerLevel level, ServerPlayer p, Vec3 fwd, double ahead, double aside, boolean red) {
        Vec3 side = new Vec3(-fwd.z, 0, fwd.x), at = p.position().add(fwd.scale(ahead)).add(side.scale(aside));
        Double y = PaladinPower.floorY(level, at.x, at.z, p.getY() - 3, p.getY() + 2);
        if (y == null) return;
        level.addFreshEntity(Powers.own(new SoulPillarEntity(level, at.x, y, at.z, (float) Math.toRadians(p.getYRot() + 90F), 1, p, 20, 8F * WEIGHT, red), p));
    }

    /** {@code each} runs at every tick from {@code from} to {@code to}: one task alive at a time, not one per tick. */
    static void every(ServerPlayer p, int from, int to, IntConsumer each) {
        Powers.at(p, from, new Runnable() {
            int t = from;

            @Override
            public void run() {
                each.accept(t);
                if (++t < to) Powers.at(p, 1, this);
            }
        });
    }

    /** The dash through a blow: forward {@code speed} a tick, with a pillar at every third tick. */
    static void dash(ServerLevel level, ServerPlayer p, int from, int to, double speed, boolean red) {
        every(p, from, to, t -> {
            Vec3 dir = Vec3.directionFromRotation(0, p.getYRot());
            p.setDeltaMovement(dir.x * speed, p.getDeltaMovement().y, dir.z * speed);
            p.hurtMarked = true;
            if (t % 3 == 0) for (int s = -1; s <= 1; s++) pillar(level, p, dir, 1.5, s * 2, red);
        });
    }

    // ------------------------------------------------------------------ Soul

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
        dash(level, p, 18, 34, 0.5, false);
        Powers.at(p, 18, () -> sweep(level, p, false, 2.4F));
        Powers.at(p, 21, () -> round(level, p, 14F * WEIGHT, false));
        Powers.at(p, 29, () -> sweep(level, p, false, 2.4F));
        Powers.at(p, 32, () -> round(level, p, 17F * WEIGHT, false));
        return true;
    }

    /** His jump smash: up toward the foe at tick 4; the smashes land with the holder (see {@link #held}). */
    static boolean smash(ServerLevel level, ServerPlayer p, Powers.Use u, boolean red) {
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
            if (red) u.data.put(LAND + "Red", true);
        });
        return true;
    }

    /** One smash: the ring round the holder, blades in a zigzag line out ahead, and (the second) blades fallen on what is near. */
    static void slam(ServerLevel level, ServerPlayer p, float dmg, int which, boolean red) {
        Vec3 c = p.position();
        Powers.sound(level, c, "legendary_monsters:soul_shield_smash", 1.2F, 0.75F);
        Powers.shake(level, c, 10, 0.3F, 12);
        level.sendParticles(red ? red("ground_soul_red", ParticleTypes.SOUL) : ParticleTypes.SOUL, c.x, c.y + 0.2, c.z, 30, 2.2, 0.1, 2.2, 0.03);
        for (LivingEntity v : Powers.foes(p, c, 5, 4)) Powers.hit(p, v, dmg, c, which == 2 ? 0.9 : 0.2, which == 2 ? 0.5 : 0.1);
        float yaw = p.getYRot();
        Vec3 dir = Vec3.directionFromRotation(0, yaw), side = new Vec3(-dir.z, 0, dir.x);
        for (int i = 0; i < 12; i++) {
            // zigzag across the line, the second smash's the other way
            double zig = Math.sin(i * 1.3 + which * Math.PI) * 1.4;
            Vec3 at = c.add(dir.scale(2 + i * 1.4)).add(side.scale(zig));
            blade(level, p, at.x, at.z, (yaw + 90) * Mth.DEG_TO_RAD, i, false, red);
        }
        if (which == 2) {
            int k = 0;
            for (LivingEntity v : Powers.foes(p, c, 12, 6)) if (k++ < 4) rain(level, p, v, 3, 4 + k * 2, red);
        }
    }

    /** One of the curse's blades at (x, z) on the floor near the holder (none if there is none there), blue or red. */
    static void blade(ServerLevel level, ServerPlayer p, double x, double z, float rot, int delay, boolean falling, boolean red) {
        Double y = PaladinPower.floorY(level, x, z, p.getY() - 3, p.getY() + 2);
        if (y == null) return;
        level.addFreshEntity(Powers.own(falling ? new FallingSoulBladeEntity(level, x, y, z, rot, delay, p, 12F * WEIGHT, red)
                : new SoulBladeEntity(level, x, y, z, rot, delay, p, 12F * WEIGHT, red), p));
    }

    /** {@code n} blades fall on and round {@code v}. */
    static void rain(ServerLevel level, ServerPlayer p, LivingEntity v, int n, int delay, boolean red) {
        for (int i = 0; i < n; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 0.8 + level.random.nextDouble() * 1.2;
            Double y = PaladinPower.floorY(level, v.getX() + Math.cos(a) * r, v.getZ() + Math.sin(a) * r, v.getY() - 4, v.getY() + 2);
            if (y == null) continue;
            level.addFreshEntity(Powers.own(new FallingSoulBladeEntity(level, v.getX() + Math.cos(a) * r, y, v.getZ() + Math.sin(a) * r, (float) a, delay + i * 3, p,
                    12F * WEIGHT, red), p));
        }
    }

    // ------------------------------------------------------------------ Fractured Omen

    /** His double slash into the slam (red): sweeps at ticks 8 and 17, dashing through, the slam at 30. */
    private static boolean doubleSlash(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_omen_slash");
        Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 0.8F);
        dash(level, p, 5, 28, 0.42, true);
        Powers.at(p, 5, () -> sweep(level, p, true, 2.6F));
        Powers.at(p, 8, () -> round(level, p, 15F * WEIGHT, true));
        Powers.at(p, 14, () -> sweep(level, p, true, 2.6F));
        Powers.at(p, 17, () -> round(level, p, 17F * WEIGHT, true));
        Powers.at(p, 30, () -> {
            slam(level, p, 20F * WEIGHT, 2, true);
            level.sendParticles(red("soul_explosion_red", ParticleTypes.SOUL_FIRE_FLAME), p.getX(), p.getY() + 0.3, p.getZ(), 1, 0, 0, 0, 0);
        });
        return true;
    }

    /** Seven red daggers in a fan, thrown at tick 10; they home back to the holder's hand. */
    private static boolean daggers(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "soul_sword_daggers");
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 1.3F);
        LivingEntity aimed = Powers.aimed(p, 24);
        Powers.at(p, 10, () -> {
            Vec3 look = aimed != null ? aimed.getBoundingBox().getCenter().subtract(p.getEyePosition()).normalize() : p.getLookAngle();
            double yaw = Math.atan2(look.z, look.x);
            Vec3 o = p.getEyePosition().add(0, -0.3, 0);
            List<Vec3> dirs = new java.util.ArrayList<>(7);
            for (int i = 0; i < 7; i++) {
                double a = yaw + (i - 3) * 0.2;
                dirs.add(new Vec3(Math.cos(a) * Math.sqrt(1 - look.y * look.y), look.y, Math.sin(a) * Math.sqrt(1 - look.y * look.y)));
            }
            for (Vec3 d : dirs) {
                var type = net.miauczel.legendary_monsters.entity.ModEntities.THROWN_PHANTOM_DAGGER.get();
                ThrownPhantomDaggerEntity dagger = new ThrownPhantomDaggerEntity((EntityType<? extends ThrownPhantomDaggerEntity>) type, level);
                dagger.setPos(o.x, o.y, o.z);
                dagger.setOwner(p);
                dagger.setReturnEntity(p);
                dagger.setReturnTick(24);
                dagger.setDamage(9F * WEIGHT);
                dagger.setRed(true);
                dagger.shoot(d.x, d.y, d.z, 2.2F, 0F);
                level.addFreshEntity(Powers.own(dagger, p));
            }
            level.playSound(null, p.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.2F, 0.7F);
        });
        return true;
    }
}
