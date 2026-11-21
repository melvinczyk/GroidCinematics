package com.groid.cinematics.compat.roaring;

import com.groid.cinematics.gear.armor.power.ArmorPower;
import com.groid.cinematics.gear.armor.power.Powers;
import net.mcreator.roaring.entity.StarShardEntity;
import net.mcreator.roaring.init.RoaringModEntities;
import net.mcreator.roaring.init.RoaringModParticleTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * <b>The Roaring Knight's armor</b>, black as the Builder blade that sealed the first Ward of the Overworld in the Dark World. Its wearer
 * moves as he does (his own slashes and blades, drawn for the wearer since his entities answer only to him; his star shards; his
 * rings and shade-smoke):
 * <ul>
 * <li><b>Dark Step</b>: gone through the dark to ten blocks ahead; a breath later everything on the line between is cut.</li>
 * <li><b>Roaring</b>: he draws the dark into the blade, roars, and the air round him is cut to ribbons: a red ring bursts out, a storm of
 * black slashes falls on every foe near, and the last cut throws them up.</li>
 * <li><b>Knives of the Dark World</b> (third key): eight of his blades hang round the wearer, then fall on their marks one by one, and
 * his star shards pour out behind them.</li>
 * <li><b>Final Cut</b> (fourth key): his ultra slash: the blade raised behind the head as the dark is drawn in, then two great cuts fall
 * along the look, twenty blocks long, each of his slashes laid down the line and every foe on it cut.</li>
 * <li>Always: <b>Shade</b>. A heavy blow is turned aside into the dark: the wearer steps out of it behind whoever struck (once every
 * fifteen seconds).</li>
 * </ul>
 */
public final class RoaringPower extends ArmorPower {
    /** How long his slash shows before it falls (the boss's own: it cuts at its twentieth tick). */
    static final int CUT = 20;
    /** His quick slash falls almost as it shows. */
    private static final int QUICK_CUT = 6;
    private static final String[] BLADES = {"roaring_blade_north", "roaring_blade_northeast", "roaring_blade_east", "roaring_blade_southeast", "roaring_blade",
            "roaring_blade_southwest", "roaring_blade_west", "roaring_blade_northwest"};

    @Override
    public boolean has(int slot) {
        return true;
    }

    @Override
    public int cooldown(int slot) {
        return slot == Powers.PRIMARY ? 120 : slot == Powers.ULTIMATE ? 500 : slot == Powers.THIRD ? 360 : 440;
    }

    @Override
    public boolean use(ServerPlayer p, int slot, Powers.Use u) {
        ServerLevel level = p.serverLevel();
        return slot == Powers.PRIMARY ? step(level, p, u) : slot == Powers.ULTIMATE ? roar(level, p, u) : slot == Powers.THIRD ? swarm(level, p) : finalCut(level, p);
    }

    /**
     * His slash entity for a cut along {@code yaw} (degrees; his slashes lie on the world's own axes: north-south, west-east and the two
     * diagonals), the quick kind or the full one.
     */
    static String slash(float yaw, boolean quick) {
        int k = Math.floorMod(Math.round(yaw / 45F), 4);
        String[] full = {"north_to_south_slash", "northeast_to_southwest_slash", "west_to_east_slash", "northwest_to_southeast_slash"};
        String[] fast = {"north_to_south_quick_slash", "northeast_to_southwest_quickslash", "west_to_east_quick_slash", "northwest_to_southeast_quick_slash"};
        return "roaring:" + (quick ? fast : full)[k];
    }

    /** His blade pointing the way it flies (his blades are made one per heading). */
    static String blade(Vec3 dir) {
        double ang = Math.toDegrees(Math.atan2(dir.x, -dir.z));
        return "roaring:" + BLADES[Math.floorMod((int) Math.round(ang / 45.0), 8)];
    }

    /**
     * Knives of the Dark World: eight of his blades come up round the wearer and hang there, turned on their marks, then fall on them one after
     * another; behind them his star shards pour out at every foe near.
     */
    private static boolean swarm(ServerLevel level, ServerPlayer p) {
        List<LivingEntity> foes = new ArrayList<>(Powers.foes(p, p.position(), 20, 10));
        foes.removeIf(v -> !p.hasLineOfSight(v));
        LivingEntity aimed = Powers.aimed(p, 28);
        if (aimed != null && !foes.contains(aimed)) foes.add(0, aimed);
        if (foes.isEmpty()) return false;
        Powers.anim(p, "roaring_swarm");
        Powers.sound(level, p.position(), "roaring:entity.knight.summon_blade", 1.1F, 1F);
        Vec3 c = p.position();
        for (int i = 0; i < 8; i++) {
            LivingEntity v = foes.get(i % foes.size());
            double a = Math.toRadians(p.getYRot() + 90 + (i - 3.5) * 26);
            Vec3 hang = c.add(Math.cos(a) * 1.9, 2.4 + (i % 2) * 0.5, Math.sin(a) * 1.9);
            Vec3 strike = v.getBoundingBox().getCenter();
            int still = 16 + i * 3;
            Powers.actor(level, blade(strike.subtract(hang)), hang, strike, 0, still, 6, still + 10, 1F);
            Powers.at(p, still + 6, () -> {
                if (!v.isAlive()) return;
                Vec3 at = v.getBoundingBox().getCenter();
                level.sendParticles(fx("black"), at.x, at.y, at.z, 1, 0.2, 0.2, 0.2, 0);
                level.sendParticles(fx("cut"), at.x, at.y, at.z, 6, 0.3, 0.4, 0.3, 0.2);
                Powers.sound(level, at, "roaring:item.roaring_blade.shoot", 0.8F, 1.1F);
                Powers.hit(p, v, 9F, hang, 0.4, 0.1);
            });
        }
        // the star shards: out of the dark behind the wearer, a volley at each foe
        for (int i = 0; i < 18; i++) {
            int n = i;
            Powers.at(p, 30 + i * 2, () -> {
                List<LivingEntity> live = new ArrayList<>(foes);
                live.removeIf(v -> !v.isAlive());
                if (live.isEmpty()) return;
                LivingEntity v = live.get(n % live.size());
                Vec3 back = Vec3.directionFromRotation(0, p.getYRot()).scale(-0.8);
                Vec3 from = p.position().add(back).add((level.random.nextDouble() - 0.5) * 3, 1.6 + level.random.nextDouble() * 1.6,
                        (level.random.nextDouble() - 0.5) * 3);
                Vec3 to = v.getBoundingBox().getCenter().subtract(from).normalize();
                StarShardEntity shard = new StarShardEntity(RoaringModEntities.STAR_SHARD.get(), p, level);
                shard.setPos(from);
                shard.setNoGravity(true);
                shard.noPhysics = true;
                shard.pickup = AbstractArrow.Pickup.DISALLOWED;
                shard.shoot(to.x, to.y, to.z, 2.2F, 0F);
                shard.setBaseDamage(4.0);
                level.addFreshEntity(Powers.own(shard, p));
                level.sendParticles(fx("smoke"), from.x, from.y, from.z, 2, 0.1, 0.1, 0.1, 0);
            });
        }
        Powers.at(p, 30, () -> Powers.sound(level, p.position(), "roaring:item.roaring_blade.strong_shoot", 1F, 1F));
        return true;
    }

    /** Final Cut's two great cuts fall at these ticks (2.4 s and 2.7 s of roaring_blade_ultra); how long they run and how wide. */
    private static final int[] FINAL = {48, 54};
    private static final double FINAL_REACH = 20, FINAL_WIDTH = 2.2;

    /** Final Cut: the dark drawn into the raised blade, then two great cuts along the look, his slashes laid all the way down them. */
    private static boolean finalCut(ServerLevel level, ServerPlayer p) {
        Powers.anim(p, "roaring_blade_ultra");
        Powers.sound(level, p.position(), "roaring:entity.knight.draw_strong_power", 1.2F, 0.9F);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, FINAL[1] + 4, 3, false, false));
        for (int t = 0; t < 40; t += 3) {
            int tt = t;
            Powers.at(p, t, () -> {
                double a = tt * 0.5;
                for (int k = 0; k < 5; k++) {
                    double ang = a + k * Math.PI * 2 / 5, r = 4 - tt * 0.08;
                    level.sendParticles(fx("smoke"), p.getX() + Math.cos(ang) * r, p.getY() + 1 + k * 0.25, p.getZ() + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                }
            });
        }
        Powers.at(p, 30, () -> level.sendParticles(fx("eye"), p.getX(), p.getEyeY(), p.getZ(), 1, 0, 0, 0, 0));
        for (int k = 0; k < FINAL.length; k++) {
            int n = k;
            Powers.at(p, FINAL[k], () -> {
                Vec3 from = p.position().add(0, 1.0, 0);
                Vec3 look = p.getLookAngle();
                Vec3 dir = new Vec3(look.x, Math.max(-0.25, Math.min(0.25, look.y)), look.z).normalize();
                Vec3 to = from.add(dir.scale(FINAL_REACH));
                Powers.sound(level, from, "roaring:entity.knight.slash", 1.6F, 0.8F + n * 0.15F);
                Powers.sound(level, from, "roaring:item.roaring_blade.strong_shoot", 1.2F, 0.9F);
                Powers.shake(level, from, 14, 0.6F, 10);
                String along = slash(p.getYRot() + (n == 0 ? 45 : -45), false);
                for (double d = 2; d <= FINAL_REACH; d += 3) {
                    Vec3 at = from.add(dir.scale(d));
                    Powers.actor(level, along, at, at, 0, 0, 0, 16, 1.4F);
                    level.sendParticles(fx(n == 0 ? "black" : "red"), at.x, at.y, at.z, 1, 0.2, 0.2, 0.2, 0);
                }
                for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(FINAL_WIDTH), v -> Powers.isFoe(p, v))) {
                    Vec3 c = v.getBoundingBox().getCenter();
                    double along2 = Math.max(0, Math.min(FINAL_REACH, c.subtract(from).dot(dir)));
                    if (c.distanceTo(from.add(dir.scale(along2))) > FINAL_WIDTH + v.getBbWidth() / 2) continue;
                    level.sendParticles(fx("cut"), c.x, c.y, c.z, 10, 0.3, 0.4, 0.3, 0.25);
                    Powers.hit(p, v, 26F, from, n == 1 ? 1.4 : 0.2, n == 1 ? 0.6 : 0.1);
                }
            });
        }
        return true;
    }

    static SimpleParticleType fx(String which) {
        return switch (which) {
            case "black" -> RoaringModParticleTypes.BLACK_SLASH.get();
            case "red" -> RoaringModParticleTypes.RED_SLASH.get();
            case "sword" -> RoaringModParticleTypes.SWORD_SLASH.get();
            case "cut" -> RoaringModParticleTypes.CUT.get();
            case "ring" -> RoaringModParticleTypes.SHOCKWAVE.get();
            case "smoke" -> RoaringModParticleTypes.DARK_SMOKE.get();
            case "shade" -> RoaringModParticleTypes.SHADE_SMOKE.get();
            case "eye" -> RoaringModParticleTypes.EYE_SHINE.get();
            default -> RoaringModParticleTypes.SLASH.get();
        };
    }

    private static boolean step(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Vec3 look = p.getLookAngle();
        Vec3 dir = new Vec3(look.x, Math.max(-0.3, Math.min(0.3, look.y)), look.z).normalize();
        Vec3 from = p.position();
        // as far as ten blocks, short of the first wall (body-sized)
        double reach = 0;
        for (double d = 0.5; d <= 10; d += 0.5) {
            Vec3 at = from.add(dir.scale(d));
            if (!level.noCollision(p, p.getBoundingBox().move(at.subtract(from)))) break;
            reach = d;
        }
        if (reach < 2) return false;
        double len = reach;
        Vec3 to = from.add(dir.scale(reach));
        Powers.anim(p, "roaring_step");
        Powers.sound(level, from, "roaring:entity.knight.warp", 0.9F, 1.1F);
        // the afterimage left behind, smoke all along the line, then he is there
        for (double d = 0; d <= reach; d += 0.7) {
            Vec3 at = from.add(dir.scale(d)).add(0, 1, 0);
            level.sendParticles(fx("smoke"), at.x, at.y, at.z, 2, 0.2, 0.4, 0.2, 0.01);
        }
        level.sendParticles(fx("shade"), from.x, from.y + 1, from.z, 12, 0.3, 0.6, 0.3, 0.02);
        p.teleportTo(to.x, to.y, to.z);
        p.setDeltaMovement(dir.scale(0.3));
        p.hurtMarked = true;
        p.invulnerableTime = Math.max(p.invulnerableTime, 12);
        u.noFallUntil = level.getGameTime() + 30;
        level.sendParticles(fx("shade"), to.x, to.y + 1, to.z, 12, 0.3, 0.6, 0.3, 0.02);
        Set<UUID> hit = new HashSet<>();
        List<LivingEntity> cut = new ArrayList<>();
        for (LivingEntity v : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.4), v -> Powers.isFoe(p, v)))
            if (v.getBoundingBox().inflate(1.2).clip(from.add(0, 1, 0), to.add(0, 1, 0)).isPresent() && hit.add(v.getUUID())) cut.add(v);
        // his own slash across each one on the line, laid across the way the wearer went; it falls when his falls
        String across = slash(p.getYRot() + 90, true);
        for (LivingEntity v : cut) Powers.actor(level, across, v.getBoundingBox().getCenter(), v.getBoundingBox().getCenter(), 0, 0, 0, QUICK_CUT + 14, 1F);
        Powers.at(p, QUICK_CUT, () -> {
            Powers.sound(level, p.position(), "roaring:entity.knight.slash", 1F, 1F);
            for (double d = 0; d <= len; d += 1.6) {
                Vec3 at = from.add(dir.scale(d)).add(0, 1.1, 0);
                level.sendParticles(fx("black"), at.x, at.y, at.z, 1, 0.1, 0.2, 0.1, 0);
            }
            for (LivingEntity v : cut) {
                if (!v.isAlive()) continue;
                Vec3 c = v.getBoundingBox().getCenter();
                level.sendParticles(fx("cut"), c.x, c.y, c.z, 8, 0.3, 0.4, 0.3, 0.2);
                Powers.hit(p, v, 14F, from, 0.3, 0.2);
            }
        });
        return true;
    }

    private static boolean roar(ServerLevel level, ServerPlayer p, Powers.Use u) {
        Powers.anim(p, "roaring_roar");
        Powers.sound(level, p.position(), "roaring:entity.knight.draw_strong_power", 1F, 1F);
        Vec3 c0 = p.position();
        for (int t = 0; t < 24; t += 3) {
            int tt = t;
            Powers.at(p, t, () -> {
                // the dark drawn in to the blade
                double a = tt * 0.6;
                for (int k = 0; k < 4; k++) {
                    double ang = a + k * Math.PI / 2, r = 3.2 - tt * 0.1;
                    level.sendParticles(fx("smoke"), p.getX() + Math.cos(ang) * r, p.getY() + 0.6 + k * 0.3, p.getZ() + Math.sin(ang) * r, 1, 0, 0, 0, 0);
                }
            });
        }
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 26, 3, false, false));
        Powers.at(p, 26, () -> {
            Vec3 c = p.position();
            Powers.sound(level, c, "roaring:entity.knight.roar", 1.3F, 1F);
            Powers.shake(level, c, 12, 0.7F, 20);
            level.sendParticles(fx("ring"), c.x, c.y + 1, c.z, 1, 0, 0, 0, 0);
            level.sendParticles(fx("eye"), p.getEyePosition().x, p.getEyePosition().y, p.getEyePosition().z, 2, 0.1, 0.05, 0.1, 0);
            List<LivingEntity> foes = Powers.foes(p, c, 10, 5);
            for (LivingEntity v : foes) Powers.hit(p, v, 4F, c, 0.6, 0.15);
            // the storm: his slashes, three across every foe near from three ways, each falling a breath after it shows; then the throw
            for (int w = 0; w < 3; w++) {
                int ww = w;
                Powers.at(p, w * 5, () -> {
                    for (LivingEntity v : foes)
                        if (v.isAlive()) Powers.actor(level, slash(level.random.nextFloat() * 360, false), v.getBoundingBox().getCenter(),
                                v.getBoundingBox().getCenter(), 0, 0, 0, CUT + 12, 1.2F);
                });
                Powers.at(p, w * 5 + CUT, () -> {
                    Powers.sound(level, p.position(), "roaring:entity.knight.slash", 0.9F, 0.9F + ww * 0.1F);
                    for (LivingEntity v : foes) {
                        if (!v.isAlive()) continue;
                        Vec3 at = v.getBoundingBox().getCenter();
                        level.sendParticles(fx(ww % 2 == 0 ? "black" : "slash"), at.x, at.y, at.z, 2, 0.6, 0.6, 0.6, 0);
                        level.sendParticles(fx("cut"), at.x, at.y, at.z, 4, 0.3, 0.3, 0.3, 0.15);
                        Powers.hit(p, v, 6F, at, 0, 0);
                    }
                });
            }
            Powers.at(p, CUT + 16, () -> {
                Powers.sound(level, p.position(), "roaring:entity.knight.strong_charge", 1.1F, 1F);
                for (LivingEntity v : foes) {
                    if (!v.isAlive()) continue;
                    Vec3 at = v.getBoundingBox().getCenter();
                    level.sendParticles(fx("red"), at.x, at.y, at.z, 3, 0.4, 0.5, 0.4, 0);
                    level.sendParticles(fx("sword"), at.x, at.y + 0.3, at.z, 1, 0, 0, 0, 0);
                    Powers.hit(p, v, 12F, c0, 0.5, 0.9);
                }
            });
        });
        return true;
    }

    @Override
    public float hurt(ServerPlayer p, DamageSource source, float amount, Powers.Use u) {
        if (amount < 6 || !(source.getEntity() instanceof LivingEntity attacker) || attacker == p) return amount;
        long now = p.level().getGameTime();
        Long next = u.get("shade");
        if (next != null && now < next) return amount;
        ServerLevel level = p.serverLevel();
        // out of the dark, behind whoever struck (or aside, if behind them is a wall)
        Vec3 behind = attacker.position().add(Vec3.directionFromRotation(0, attacker.getYRot()).scale(-2.2));
        HitResult wall = level.clip(new ClipContext(attacker.position().add(0, 1, 0), behind.add(0, 1, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (wall.getType() != HitResult.Type.MISS || !level.noCollision(p, p.getBoundingBox().move(behind.subtract(p.position()))))
            behind = p.position().add(Vec3.directionFromRotation(0, p.getYRot() + 90).scale(2.5));
        if (!level.noCollision(p, p.getBoundingBox().move(behind.subtract(p.position())))) return amount;
        u.data.put("shade", now + 300);
        level.sendParticles(fx("shade"), p.getX(), p.getY() + 1, p.getZ(), 16, 0.3, 0.7, 0.3, 0.03);
        Vec3 to = attacker.getEyePosition().subtract(behind.add(0, p.getEyeHeight(), 0));
        float yaw = (float) (Math.toDegrees(Math.atan2(to.z, to.x)) - 90), pitch = (float) -Math.toDegrees(Math.atan2(to.y, to.horizontalDistance()));
        p.connection.teleport(behind.x, behind.y, behind.z, yaw, pitch);
        level.sendParticles(fx("smoke"), behind.x, behind.y + 1, behind.z, 10, 0.3, 0.6, 0.3, 0.02);
        Powers.sound(level, behind, "roaring:entity.knight.warp", 0.8F, 1.3F);
        level.playSound(null, BlockPos.containing(behind), net.minecraft.sounds.SoundEvents.ENDERMAN_TELEPORT, net.minecraft.sounds.SoundSource.PLAYERS, 0.3F, 0.5F);
        return 0;
    }
}
