package com.groid.cinematics.compat.hadean;

import com.groid.cinematics.gear.armor.power.Powers;
import com.groid.cinematics.gear.weapon.WeaponArt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import vzling.hadean.breathe.entity.misc.EmberSpikeEntity;
import vzling.hadean.breathe.init.ModSoundEvent;
import vzling.hadean.breathe.particle.SweepParticleOptions;
import vzling.lib.init.VLMobEffect;
import vzling.lib.particle.HorizontalRippleParticleOptions;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>Ember</b>, the Enforcer's own sword (he draws it for his second phase): its holder fights as he did with it, with the mod's own
 * workings (its sweeps, its ripples, its ember spikes, which already answer to whoever raised them).
 * <ul>
 * <li><b>Hadean Sweep</b>: his three blows: across, back, and down. Everything in the arc ahead is cut by each; the last is overhead,
 * splits the ground and leaves them reeling.</li>
 * <li><b>Ember Rupture</b> (sneak): the sword driven into the ground; the ground ripples out, throwing everything close back and leaving it
 * reeling, and his ember spikes break out under every foe near, one after another.</li>
 * <li>Always: what it cuts burns.</li>
 * </ul>
 */
public final class EmberArt extends WeaponArt {
    @Override
    public int cooldown(int form, int move) {
        return move == 0 ? 100 : 320;
    }

    @Override
    public boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return move == 0 ? sweep(level, p) : rupture(level, p, u);
    }

    @Override
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        v.setSecondsOnFire(4);
        return amount;
    }

    /** His sweep's three blows land at ticks 7, 14 and 23 (his own come at 9, 18 and 29: the holder is quicker than he is). */
    private static boolean sweep(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "ember_sweep");
        int[] at = {7, 14, 23};
        Set<UUID> stunned = new HashSet<>();
        for (int i = 0; i < 3; i++) {
            boolean last = i == 2;
            int n = i;
            // the arc shows a few ticks before the blow, as his does (his sweep particle follows its wielder)
            Powers.at(p, at[i] - 3, () -> {
                float yaw = p.yBodyRot;
                Vec3 off = Vec3.directionFromRotation(0, yaw).add(0, p.getBbHeight() / 2, 0);
                SweepParticleOptions arc = n == 0 ? new SweepParticleOptions(90F, yaw, -190F, off.x, off.y, off.z, p.getId())
                        : n == 1 ? new SweepParticleOptions(90F, -yaw, 10F, off.x, off.y, off.z, p.getId())
                        : new SweepParticleOptions(90F - yaw, 0F, 90F, off.x, off.y, off.z, p.getId());
                level.sendParticles(arc, p.getX(), p.getY(), p.getZ(), 0, 0, 0, 0, 0);
                level.playSound(null, p.blockPosition(), ModSoundEvent.HEAVY_SWING.get(), SoundSource.PLAYERS, 1F, last ? 0.75F : 1F);
            });
            Powers.at(p, at[i], () -> {
                Vec3 c = p.position();
                Vec3 face = Vec3.directionFromRotation(0, p.getYRot());
                double reach = last ? 4.2 : 3.8;
                for (LivingEntity v : Powers.foes(p, c, reach, 2.5)) {
                    Vec3 to = v.position().subtract(c).multiply(1, 0, 1);
                    // the arc ahead (the overhead blow: a narrower one)
                    if (to.lengthSqr() > 1 && to.normalize().dot(face) < (last ? 0.5 : 0.1)) continue;
                    if (!Powers.hit(p, v, last ? 13F : 8F, c, last ? 0.9 : 0.5, last ? 0.35 : 0.15)) continue;
                    v.setSecondsOnFire(4);
                    if (last && stunned.add(v.getUUID())) v.addEffect(new MobEffectInstance(VLMobEffect.VERTIGO.get(), 60, 0, false, false));
                }
                level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1F, 0.75F);
                if (last) {
                    Vec3 hit = c.add(face.scale(2.2));
                    level.sendParticles(new HorizontalRippleParticleOptions(6F, 10), hit.x, c.y + 0.1, hit.z, 0, 0, 0, 0, 0);
                    level.sendParticles(ParticleTypes.LAVA, hit.x, c.y + 0.2, hit.z, 8, 0.6, 0.1, 0.6, 0);
                    level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8F, 0.8F);
                    Powers.shake(level, hit, 8, 0.5F, 8);
                }
            });
        }
        return true;
    }

    /** The plunge lands at tick 12; the spikes break out from tick 16, three ticks apart. */
    private static boolean rupture(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "ember_rupture");
        level.playSound(null, p.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1F, 0.6F);
        p.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 20, 4, false, false));
        Powers.at(p, 12, () -> {
            Vec3 c = p.position();
            level.playSound(null, p.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.2F, 0.7F);
            level.playSound(null, p.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.6F, 0.5F);
            level.sendParticles(new HorizontalRippleParticleOptions(8F, 12), c.x, c.y + 0.1, c.z, 0, 0, 0, 0, 0);
            level.sendParticles(ParticleTypes.FLAME, c.x, c.y + 0.2, c.z, 30, 1.6, 0.1, 1.6, 0.05);
            Powers.shake(level, c, 12, 0.8F, 12);
            for (LivingEntity v : Powers.foes(p, c, 3.2, 2)) {
                if (!Powers.hit(p, v, 9F, c, 1.5, 0.4)) continue;
                v.addEffect(new MobEffectInstance(VLMobEffect.VERTIGO.get(), 60, 0, false, false));
            }
            // his spikes: under every foe near, the nearest first; up to six
            List<LivingEntity> foes = new ArrayList<>(Powers.foes(p, c, 14, 6));
            foes.removeIf(v -> !p.hasLineOfSight(v));
            foes.sort((a, b) -> Double.compare(a.distanceToSqr(p), b.distanceToSqr(p)));
            if (foes.isEmpty()) {
                // nothing near: a line of them ahead, where the holder looks
                Vec3 face = Vec3.directionFromRotation(0, p.getYRot());
                for (int i = 0; i < 5; i++) {
                    Vec3 at = Powers.floor(level, c.add(face.scale(2.5 + i * 1.8)));
                    Powers.at(p, 4 + i * 2, () -> spike(level, p, at));
                }
                return;
            }
            for (int i = 0; i < Math.min(6, foes.size()); i++) {
                LivingEntity v = foes.get(i);
                Powers.at(p, 4 + i * 3, () -> {
                    if (v.isAlive()) spike(level, p, Powers.floor(level, v.position()));
                });
            }
        });
        u.noFallUntil = level.getGameTime() + 30;
        return true;
    }

    private static void spike(ServerLevel level, ServerPlayer p, Vec3 at) {
        EmberSpikeEntity spike = new EmberSpikeEntity(level, p);
        spike.setPos(at);
        level.addFreshEntity(Powers.own(spike, p));
        level.sendParticles(ParticleTypes.LAVA, at.x, at.y + 0.2, at.z, 4, 0.3, 0.1, 0.3, 0);
    }
}
