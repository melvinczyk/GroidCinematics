package com.groid.cinematics.compat.dnl;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import dev.hexnowloading.dungeonnowloading.entity.projectile.VertexArrowProjectileEntity;
import dev.hexnowloading.dungeonnowloading.particle.type.ScalableParticleType;
import dev.hexnowloading.dungeonnowloading.registry.DNLParticleTypes;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Fairkeepers' heads</b>: stone carved to look like a World Serpent, each worn as a helm, each with its serpent's own working
 * (Dungeon Now Loading's own arrows, light, flame and sounds; never its projectiles that break the ground, since these are worn at home too).
 */
public final class FairkeeperPowers {
    private FairkeeperPowers() {}

    /**
     * <b>Ouros</b>, the Wise Fairkeeper, the vertex-caster:
     * <ul>
     * <li><b>Vertex Orbs</b>: three of its orbs from the jaws, at what the wearer looks at; they burst and slow (drawn: the mod's own orbs dig
     * craters).</li>
     * <li><b>Vertex Storm</b>: the head opens and orbs pour out in a spiral for two seconds, each at a foe near.</li>
     * </ul>
     */
    public static final class Ouros extends ArmorPower {
        @Override
        public int cooldown(int slot) {
            return slot == Powers.PRIMARY ? 120 : 440;
        }

        @Override
        public boolean use(ServerPlayer p, int slot, Powers.Use u) {
            ServerLevel level = p.serverLevel();
            if (slot == Powers.PRIMARY) {
                Powers.anim(p, "ouros_cast");
                Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_mouth_open", 1F, 1.1F);
                LivingEntity aimed = Powers.aimed(p, 32);
                for (int i = 0; i < 3; i++) {
                    int n = i;
                    Powers.at(p, 7 + i * 4, () -> {
                        Vec3 to = aimed != null && aimed.isAlive() ? aimed.getBoundingBox().getCenter() : Powers.aimPoint(p, 32);
                        orb(level, p, to, 0.12F * n);
                    });
                }
                Powers.at(p, 18, () -> Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_mouth_close", 1F, 1.1F));
                return true;
            }
            List<LivingEntity> foes = Powers.foes(p, p.position(), 18, 8);
            if (foes.isEmpty()) return false;
            Powers.anim(p, "ouros_storm");
            Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_ouros_shoot_vertex_domain", 1.2F, 1.2F);
            for (int i = 0; i < 14; i++) {
                int n = i;
                Powers.at(p, 8 + i * 3, () -> {
                    List<LivingEntity> live = new ArrayList<>(foes);
                    live.removeIf(v -> !v.isAlive());
                    if (live.isEmpty()) return;
                    LivingEntity v = live.get(n % live.size());
                    orb(level, p, v.getBoundingBox().getCenter(), 0.15F);
                });
            }
            return true;
        }

        /**
         * One vertex orb from the jaws toward {@code to}: drawn with the serpent's own redstone light and sparks, flying a block a tick, bursting
         * on the first foe or wall it meets (the mod's own orb would blow a hole in the ground where it lands).
         */
        private static void orb(ServerLevel level, ServerPlayer p, Vec3 to, float inaccuracy) {
            Vec3 from = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, 0.1, 0);
            Vec3 dir = to.subtract(from).normalize().add((level.random.nextDouble() - 0.5) * inaccuracy, (level.random.nextDouble() - 0.5) * inaccuracy,
                    (level.random.nextDouble() - 0.5) * inaccuracy).normalize();
            Powers.sound(level, from, "dungeonnowloading:fairkeeper_ouros_cannon_shoot", 0.6F, 1.3F);
            fly(level, p, from, dir.scale(1.1), 0);
        }

        private static void fly(ServerLevel level, ServerPlayer p, Vec3 at, Vec3 vel, int step) {
            Vec3 next = at.add(vel);
            level.sendParticles(new ScalableParticleType.ScalableParticleData(DNLParticleTypes.REDSTONE_SHOCKWAVE_PARTICLE.get(), 0.35F), next.x, next.y, next.z, 1, 0, 0, 0, 0);
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F, 0.12F, 0.15F), 1.6F), at.x, at.y, at.z, 3, 0.08, 0.08, 0.08, 0);
            level.sendParticles(new ScalableParticleType.ScalableParticleData(DNLParticleTypes.VERTEX_SPARK_PARTICLE.get(), 0.5F), at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0);
            var block = level.clip(new net.minecraft.world.level.ClipContext(at, next, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
            boolean wall = block.getType() != net.minecraft.world.phys.HitResult.Type.MISS;
            boolean foe = !level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(at, next).inflate(0.6), v -> Powers.isFoe(p, v)).isEmpty();
            if (wall || foe || step > 36) {
                burst(level, p, wall ? block.getLocation() : next);
                return;
            }
            Powers.at(p, 1, () -> fly(level, p, next, vel, step + 1));
        }

        private static void burst(ServerLevel level, ServerPlayer p, Vec3 at) {
            level.sendParticles(new ScalableParticleType.ScalableParticleData(DNLParticleTypes.REDSTONE_SHOCKWAVE_PARTICLE.get(), 2.4F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
            level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F, 0.12F, 0.15F), 2F), at.x, at.y, at.z, 16, 0.6, 0.6, 0.6, 0);
            Powers.sound(level, at, "dungeonnowloading:fairkeeper_ouros_cannon_break", 0.8F, 1.2F);
            for (LivingEntity v : Powers.foes(p, at, 2.6, 2.6))
                if (Powers.hit(p, v, 7F, at, 0.3, 0.15)) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 3));
        }
    }

    /**
     * <b>Boros</b>, the Fierce Fairkeeper, the fire-breather and archer:
     * <ul>
     * <li><b>Serpent's Breath</b>: two seconds of its fire out of the jaws, a cone six blocks long that burns what it touches (the fire is the
     * serpent's own flame, drawn; nothing is set alight but foes).</li>
     * <li><b>Arrow Hail</b>: the head looses into the sky; the arrows come down on every foe near, marked a moment before they land.</li>
     * </ul>
     */
    public static final class Boros extends ArmorPower {
        @Override
        public int cooldown(int slot) {
            return slot == Powers.PRIMARY ? 180 : 440;
        }

        @Override
        public boolean use(ServerPlayer p, int slot, Powers.Use u) {
            ServerLevel level = p.serverLevel();
            if (slot == Powers.PRIMARY) {
                Powers.loop(p, "boros_breath");
                Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_mouth_open", 1F, 0.9F);
                u.data.put("breath", 40);
                return true;
            }
            List<LivingEntity> foes = Powers.foes(p, p.position(), 18, 8);
            if (foes.isEmpty()) return false;
            Powers.anim(p, "boros_volley");
            Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_boros_arrow_shoot", 1.2F, 1F);
            Vec3 up = p.getEyePosition();
            level.sendParticles(ParticleTypes.CRIT, up.x, up.y + 1, up.z, 20, 0.2, 2, 0.2, 0.4);
            int k = 0;
            for (LivingEntity v : foes) {
                if (k++ >= 8) break;
                Vec3 mark = v.position();
                level.sendParticles(new ScalableParticleType.ScalableParticleData(DNLParticleTypes.ARROW_HAZARD_INDICATOR.get(), 1.5F), mark.x, mark.y + 0.1, mark.z, 1, 0, 0, 0, 0);
                Powers.sound(level, mark, "dungeonnowloading:fairkeeper_boros_arrow_warning", 0.6F, 1F);
                for (int i = 0; i < 5; i++) {
                    int n = i;
                    Powers.at(p, 14 + i * 2, () -> {
                        Vec3 at = (v.isAlive() ? v.position() : mark).add((level.random.nextDouble() - 0.5) * (n == 0 ? 0 : 2.4), 0, (level.random.nextDouble() - 0.5) * (n == 0 ? 0 : 2.4));
                        VertexArrowProjectileEntity arrow = new VertexArrowProjectileEntity(level, p);
                        arrow.setPos(at.x, at.y + 14, at.z);
                        arrow.shoot(0, -1, 0, 2.6F, 0.5F);
                        arrow.setBaseDamage(3.0);
                        arrow.pickup = AbstractArrow.Pickup.DISALLOWED;
                        level.addFreshEntity(Powers.own(arrow, p));
                        Powers.at(p, 120, arrow::discard);
                    });
                }
            }
            return true;
        }

        @Override
        public void tick(ServerPlayer p, Powers.Use u) {
            Integer left = u.get("breath");
            if (left == null) return;
            ServerLevel level = p.serverLevel();
            if (left <= 0 || !p.isAlive()) {
                u.data.remove("breath");
                Powers.stopLoop(p);
                Powers.sound(level, p.position(), "dungeonnowloading:fairkeeper_mouth_close", 1F, 0.9F);
                return;
            }
            u.data.put("breath", left - 1);
            Vec3 look = p.getLookAngle();
            Vec3 mouth = p.getEyePosition().add(look.scale(0.5)).add(0, -0.15, 0);
            // the stream: the serpent's own big flames, thrown along the look and spreading
            for (int i = 0; i < 3; i++) {
                Vec3 v = look.scale(0.55 + level.random.nextDouble() * 0.3).add((level.random.nextDouble() - 0.5) * 0.18, (level.random.nextDouble() - 0.5) * 0.18, (level.random.nextDouble() - 0.5) * 0.18);
                level.sendParticles(new ScalableParticleType.ScalableParticleData(DNLParticleTypes.LARGE_FLAME_PARTICLE.get(), 1.5F + level.random.nextFloat()), mouth.x, mouth.y, mouth.z, 0, v.x, v.y, v.z, 1.0);
            }
            level.sendParticles(ParticleTypes.FLAME, mouth.x + look.x * 2, mouth.y + look.y * 2, mouth.z + look.z * 2, 4, 0.5, 0.4, 0.5, 0.04);
            if (left % 8 == 0) Powers.sound(level, mouth, "dungeonnowloading:fairkeeper_boros_fire_attack", 0.9F, 0.9F + level.random.nextFloat() * 0.2F);
            if (left % 4 != 0) return;
            for (LivingEntity v : Powers.foes(p, mouth, 7, 4)) {
                Vec3 to = v.getBoundingBox().getCenter().subtract(mouth);
                if (to.length() > 6.5 || to.normalize().dot(look) < 0.8 || !p.hasLineOfSight(v)) continue;
                if (Powers.hit(p, v, 3.5F, mouth, 0.15, 0.05)) v.setSecondsOnFire(4);
            }
        }
    }
}
