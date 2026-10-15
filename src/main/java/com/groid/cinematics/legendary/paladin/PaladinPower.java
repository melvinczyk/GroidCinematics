package com.groid.cinematics.legendary.paladin;

import com.groid.cinematics.armor.power.ArmorPower;
import com.groid.cinematics.armor.power.Powers;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.FallingSoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulBladeEntity;
import net.miauczel.legendary_monsters.entity.AnimatedMonster.AnimatedEntity.SoulShieldEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * <b>The Possessed Paladin's armor</b>, the light of Orion, warden of the Collapsed Kingdom, robbed of him by Helvar's curse. Its wearer
 * calls up the curse's own soul blades (Legendary Monsters' own, as the Paladin calls them):
 * <ul>
 * <li><b>Soul Rend</b>: the sword driven into the ground; a line of soul blades tears out of the floor toward where they look, and blades
 * fall on what they look at.</li>
 * <li><b>Fractured Omen</b>: a backflip out of the fight; where they land, two rings of soul blades burst out round them, blades fall on
 * every foe near, and the curse hardens them a while.</li>
 * <li><b>Soul Bulwark</b> (third key): two rings of the curse's soul shields rise round the wearer and sweep outward through everything
 * near; while they stand the wearer is hard to hurt.</li>
 * <li>Always: when the wearer falls low, the soul trapped in the armor rallies (once a minute).</li>
 * </ul>
 */
public final class PaladinPower extends ArmorPower {
    private static final float BLADE = 12F;

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 160 : slot == Powers.ULTIMATE ? 480 : 400;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return slot == Powers.PRIMARY ? rend(level, p) : slot == Powers.ULTIMATE ? omen(level, p, u) : shields(level, p);
    }

    /**
     * Soul Bulwark: the curse's own soul shields rise round the wearer, two rings of them, and sweep outward, cutting whatever they pass
     * through; while they stand the wearer is hard to hurt.
     */
    private static boolean shields(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paladin_shield");
        Powers.sound(level, p.position(), "legendary_monsters:soul_shield_smash", 1.2F, 0.9F);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 4, 2));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 10, 1));
        Powers.at(p, 8, () -> {
            Vec3 c = p.position();
            Powers.shake(level, c, 8, 0.35F, 10);
            for (int ring = 0; ring < 2; ring++) {
                int n = ring == 0 ? 8 : 12;
                for (int i = 0; i < n; i++) {
                    // each shield sweeps out along its own heading (the entity turns its yaw into a heading a radian aside)
                    double out = i * Math.PI * 2 / n + ring * 0.2;
                    float yawRad = (float) (out - 1 + Math.PI / 2);
                    double r = 1.2 + ring * 0.8;
                    level.addFreshEntity(Powers.own(new SoulShieldEntity(level, c.x + Math.cos(out) * r, c.y, c.z + Math.sin(out) * r, yawRad, ring * 6, p, BLADE,
                            0, 0, 0, true, false), p));
                }
            }
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, c.x, c.y + 1, c.z, 30, 1.2, 0.6, 1.2, 0.05);
        });
        return true;
    }

    private static boolean rend(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "paladin_rend");
        Powers.sound(level, p.position(), "legendary_monsters:posessed_paladin_swing", 1F, 0.9F);
        LivingEntity aimed = Powers.aimed(p, 24);
        float yaw = p.getYRot();
        Vec3 dir = Vec3.directionFromRotation(0, yaw);
        Vec3 from = p.position();
        // the sword lands at 9 ticks: the line runs out from there, a blade every block and a half, each a tick behind the last
        Powers.at(p, 9, () -> {
            Powers.sound(level, p.position(), "legendary_monsters:soul_shield_smash", 1F, 1F);
            Powers.shake(level, p.position(), 6, 0.25F, 8);
            for (int i = 0; i < 12; i++) {
                Vec3 at = from.add(dir.scale(1.8 + i * 1.45));
                blade(level, p, at.x, at.z, p.getY() - 3, p.getY() + 2, (yaw + 90) * Mth.DEG_TO_RAD, i, false);
            }
            if (aimed != null && aimed.isAlive()) rain(level, p, aimed, 4, 2);
        });
        return true;
    }

    private static boolean omen(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "paladin_backflip");
        Powers.sound(level, p.position(), "legendary_monsters:possessed_paladin_roll", 1F, 1F);
        Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-0.7);
        p.setDeltaMovement(back.x, 0.62, back.z);
        p.hurtMarked = true;
        u.noFallUntil = level.getGameTime() + 60;
        u.data.put("omenAt", level.getGameTime());
        return true;
    }

    /** The backflip is done when they are down again (or after two seconds): the blades burst round where they landed. */
    @Override
    public void tick(ServerPlayer p, Powers.Use u) {
        Long at = u.get("omenAt");
        if (at == null) return;
        ServerLevel level = p.serverLevel();
        long since = level.getGameTime() - at;
        if (since < 6 || !p.onGround() && since < 40) return;
        u.data.remove("omenAt");
        land(level, p);
    }

    private static void land(ServerLevel level, ServerPlayer p) {
        Vec3 c = p.position();
        Powers.sound(level, c, "legendary_monsters:posessed_paladin_spin", 1.2F, 0.8F);
        Powers.shake(level, c, 8, 0.4F, 12);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 6, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 6, 0));
        for (int ring = 0; ring < 2; ring++) {
            double r = 2.4 + ring * 2.2;
            int n = 8 + ring * 6;
            for (int i = 0; i < n; i++) {
                float a = (float) (i * Math.PI * 2 / n + ring * 0.2);
                blade(level, p, c.x + Mth.cos(a) * r, c.z + Mth.sin(a) * r, c.y - 3, c.y + 2, a, ring * 6, false);
            }
        }
        int k = 0;
        for (LivingEntity v : Powers.foes(p, c, 12, 6)) if (k++ < 6) rain(level, p, v, 2, 6 + k * 2);
        level.sendParticles(ParticleTypes.SOUL, c.x, c.y + 0.2, c.z, 40, 2.5, 0.1, 2.5, 0.02);
    }

    /** {@code n} blades fall on and round {@code v}, starting {@code delay} ticks from now. */
    private static void rain(ServerLevel level, ServerPlayer p, LivingEntity v, int n, int delay) {
        for (int i = 0; i < n; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = i == 0 ? 0 : 0.8 + level.random.nextDouble() * 1.2;
            blade(level, p, v.getX() + Math.cos(a) * r, v.getZ() + Math.sin(a) * r, v.getY() - 4, v.getY() + 2, (float) a, delay + i * 3, true);
        }
    }

    /** One of the curse's blades at (x, z), on the floor between {@code minY} and {@code maxY} (none if there is no floor there). */
    private static void blade(ServerLevel level, ServerPlayer p, double x, double z, double minY, double maxY, float rot, int delay, boolean falling) {
        Double y = floorY(level, x, z, minY, maxY);
        if (y == null) return;
        if (falling) level.addFreshEntity(Powers.own(new FallingSoulBladeEntity(level, x, y, z, rot, delay, p, BLADE, false), p));
        else level.addFreshEntity(Powers.own(new SoulBladeEntity(level, x, y, z, rot, delay, p, BLADE, false), p));
    }

    /** The top of the first solid floor at (x, z) going down from {@code maxY} to {@code minY}, or null. */
    @Nullable
    private static Double floorY(ServerLevel level, double x, double z, double minY, double maxY) {
        BlockPos at = BlockPos.containing(x, maxY, z);
        while (at.getY() >= Mth.floor(minY) - 1) {
            BlockPos below = at.below();
            if (level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
                var shape = level.getBlockState(at).getCollisionShape(level, at);
                return at.getY() + (shape.isEmpty() ? 0 : shape.max(Direction.Axis.Y));
            }
            at = below;
        }
        return null;
    }

    @Override
    public float hurt(ServerPlayer p, net.minecraft.world.damagesource.DamageSource source, float amount, Powers.Use u) {
        long now = p.level().getGameTime();
        Long next = u.get("rally");
        if (p.getHealth() - amount < p.getMaxHealth() * 0.3F && (next == null || now >= next)) {
            u.data.put("rally", now + 20 * 60);
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20 * 5, 2));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 5, 1));
            ServerLevel level = p.serverLevel();
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1, p.getZ(), 30, 0.4, 0.8, 0.4, 0.05);
            Powers.sound(level, p.position(), "legendary_monsters:soul_fly", 1F, 0.7F);
            return amount * 0.5F;
        }
        return amount;
    }
}
