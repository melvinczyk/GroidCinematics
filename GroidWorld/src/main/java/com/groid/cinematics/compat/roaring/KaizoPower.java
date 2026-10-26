package com.groid.cinematics.compat.roaring;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.mcreator.roaring.entity.StarShardEntity;
import net.mcreator.roaring.init.RoaringModEntities;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>The Kaizo Knight's armor</b>, the Roaring armor made over. Its wearer fights as the Knight's second phase does, faster than the first
 * ({@link RoaringPower} has the first phase's moves):
 * <ul>
 * <li><b>Crystal Barrage</b>: the Knight's dark crystals fan out of the wearer in volleys, at whoever is aimed at (or near).</li>
 * <li><b>Prism Rain</b>: dark prisms fall out of the sky on every foe near, one after another, each bursting where it lands.</li>
 * <li><b>Knife Dance</b> (third key): ten of his blades wheel round the wearer, then all fall on the foes at once.</li>
 * <li><b>Rapid Cut</b> (fourth key): his quick slashes, in two waves across every foe near, and the star shards the second wave throws out.</li>
 * </ul>
 * The armor's parry (right-click) and its resistance to the dark are in {@link com.groid.cinematics.compat.roaring.armor.RoaringArmorEvents}.
 */
public final class KaizoPower extends ArmorPower {
    private static final String[] BLADES = {"roaring_blade_north", "roaring_blade_northeast", "roaring_blade_east", "roaring_blade_southeast", "roaring_blade",
            "roaring_blade_southwest", "roaring_blade_west", "roaring_blade_northwest"};

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return switch (slot) {
            case Powers.PRIMARY -> 140;
            case Powers.ULTIMATE -> 460;
            case Powers.THIRD -> 300;
            default -> 220;
        };
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        List<LivingEntity> foes = nearFoes(p);
        if (foes.isEmpty()) return false;
        return switch (slot) {
            case Powers.PRIMARY -> barrage(level, p, foes);
            case Powers.ULTIMATE -> prismRain(level, p, foes);
            case Powers.THIRD -> knifeDance(level, p, foes);
            default -> rapidCut(level, p, foes);
        };
    }

    /** The foes in sight within twenty blocks, the one aimed at first. */
    private static List<LivingEntity> nearFoes(ServerPlayer p) {
        List<LivingEntity> foes = new ArrayList<>(Powers.foes(p, p.position(), 20, 10));
        foes.removeIf(v -> !p.hasLineOfSight(v));
        LivingEntity aimed = Powers.aimed(p, 28);
        if (aimed != null) {
            foes.remove(aimed);
            foes.add(0, aimed);
        }
        return foes;
    }

    private static boolean barrage(ServerLevel level, ServerPlayer p, List<LivingEntity> foes) {
        Powers.anim(p, "roaring_swarm");
        Powers.sound(level, p.position(), "roaring:entity.knight.summon_blade", 1F, 1.3F);
        LivingEntity target = foes.get(0);
        for (int wave = 0; wave < 4; wave++) {
            Powers.at(p, 8 + wave * 9, () -> {
                if (!target.isAlive()) return;
                Vec3 look = p.getLookAngle();
                Vec3 muzzle = p.position().add(look.x * 1.4, 1.5, look.z * 1.4);
                for (int i = 0; i < 5; i++) {
                    Vec3 aim = target.getBoundingBox().getCenter().add((level.random.nextDouble() - 0.5) * 3, (level.random.nextDouble() - 0.5) * 2,
                            (level.random.nextDouble() - 0.5) * 3);
                    int flight = 7 + (int) (muzzle.distanceTo(aim) / 2.5);
                    Powers.actor(level, "roaring:dark_crystal", muzzle, aim, 0, 0, flight, flight + 2, 1F);
                    Powers.at(p, flight, () -> {
                        level.sendParticles(RoaringPower.fx("cut"), aim.x, aim.y, aim.z, 3, 0.2, 0.2, 0.2, 0.1);
                        for (LivingEntity v : Powers.foes(p, aim, 1.7, 1.7)) Powers.hit(p, v, 4F, muzzle, 0.15, 0.05);
                    });
                }
                Powers.sound(level, muzzle, "roaring:item.roaring_blade.shoot", 0.9F, 1.4F);
            });
        }
        return true;
    }

    private static boolean prismRain(ServerLevel level, ServerPlayer p, List<LivingEntity> foes) {
        Powers.anim(p, "roaring_roar");
        Powers.sound(level, p.position(), "roaring:entity.knight.draw_strong_power", 1F, 1.2F);
        for (int i = 0; i < 9; i++) {
            LivingEntity v = foes.get(i % foes.size());
            int start = 12 + i * 5;
            Powers.at(p, start, () -> {
                if (!v.isAlive()) return;
                Vec3 on = Powers.floor(level, v.position().add((level.random.nextDouble() - 0.5) * 5, 0, (level.random.nextDouble() - 0.5) * 5));
                Vec3 top = on.add(0, 9, 0);
                Powers.actor(level, "roaring:dark_prism", top, on, 0, 0, 14, 16, 1.2F);
                Powers.at(p, 14, () -> {
                    level.sendParticles(RoaringPower.fx("ring"), on.x, on.y + 0.2, on.z, 1, 0, 0, 0, 0);
                    level.sendParticles(RoaringPower.fx("smoke"), on.x, on.y + 0.5, on.z, 12, 0.8, 0.5, 0.8, 0.02);
                    Powers.sound(level, on, "roaring:generic.dark_prism.explode", 1F, 1F);
                    Powers.shake(level, on, 6, 0.3F, 6);
                    for (LivingEntity f : Powers.foes(p, on, 3.2, 3)) Powers.hit(p, f, 8F, on, 0.5, 0.3);
                });
            });
        }
        return true;
    }

    private static boolean knifeDance(ServerLevel level, ServerPlayer p, List<LivingEntity> foes) {
        Powers.anim(p, "roaring_blade_slash");
        Powers.sound(level, p.position(), "roaring:item.knife.charge", 1F, 1.2F);
        Vec3 c = p.position();
        for (int i = 0; i < 10; i++) {
            LivingEntity v = foes.get(i % foes.size());
            double a = Math.PI * 2 * i / 10;
            Vec3 hang = c.add(Math.cos(a) * 2.6, 1.6 + (i % 2) * 0.7, Math.sin(a) * 2.6);
            Vec3 strike = v.getBoundingBox().getCenter();
            int still = 22 + i;
            String blade = BLADES[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(strike.x - hang.x, -(strike.z - hang.z))) / 45.0), 8)];
            Powers.actor(level, "roaring:" + blade, hang, strike, 0, still, 5, still + 8, 1F);
            Powers.at(p, still + 5, () -> {
                if (!v.isAlive()) return;
                Vec3 at = v.getBoundingBox().getCenter();
                level.sendParticles(RoaringPower.fx("cut"), at.x, at.y, at.z, 5, 0.3, 0.4, 0.3, 0.2);
                level.sendParticles(RoaringPower.fx("black"), at.x, at.y, at.z, 1, 0.2, 0.2, 0.2, 0);
                Powers.sound(level, at, "roaring:item.black_knife.slash", 0.8F, 1.2F);
                Powers.hit(p, v, 7F, hang, 0.3, 0.1);
            });
        }
        return true;
    }

    private static boolean rapidCut(ServerLevel level, ServerPlayer p, List<LivingEntity> foes) {
        Powers.anim(p, "roaring_step");
        Powers.sound(level, p.position(), "roaring:entity.knight.prepare_slash", 1F, 1.3F);
        for (int wave = 0; wave < 2; wave++) {
            int ww = wave;
            int t = 6 + wave * 12;
            Powers.at(p, t, () -> {
                for (LivingEntity v : foes)
                    if (v.isAlive()) {
                        Vec3 c = v.getBoundingBox().getCenter();
                        Powers.actor(level, RoaringPower.slash(level.random.nextFloat() * 360, true), c, c, 0, 0, 0, 12, 1F);
                    }
            });
            Powers.at(p, t + 6, () -> {
                Powers.sound(level, p.position(), "roaring:entity.knight.slash", 0.9F, 1.2F + ww * 0.1F);
                for (LivingEntity v : foes) {
                    if (!v.isAlive()) continue;
                    Vec3 at = v.getBoundingBox().getCenter();
                    level.sendParticles(RoaringPower.fx("cut"), at.x, at.y, at.z, 6, 0.3, 0.4, 0.3, 0.2);
                    Powers.hit(p, v, 6F, p.position(), 0.2, 0.05);
                }
            });
        }
        // the second wave's star shards: a ring of them thrown out from the wearer
        Powers.at(p, 24, () -> {
            Vec3 c = p.position().add(0, 1.3, 0);
            Powers.sound(level, c, "roaring:item.roaring_blade.strong_shoot", 1F, 1.3F);
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12;
                StarShardEntity shard = new StarShardEntity(RoaringModEntities.STAR_SHARD.get(), p, level);
                shard.setPos(c.add(Math.cos(a) * 0.8, 0, Math.sin(a) * 0.8));
                shard.setNoGravity(true);
                shard.noPhysics = true;
                shard.pickup = AbstractArrow.Pickup.DISALLOWED;
                shard.shoot(Math.cos(a), 0.05, Math.sin(a), 2F, 0F);
                shard.setBaseDamage(4.0);
                level.addFreshEntity(Powers.own(shard, p));
            }
        });
        return true;
    }
}
