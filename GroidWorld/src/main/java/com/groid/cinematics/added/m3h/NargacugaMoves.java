package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.beast.BeastBody;
import com.groid.cinematics.added.beast.BeastDamage;
import com.groid.cinematics.added.beast.BeastKit;
import com.groid.cinematics.added.m3h.entity.NargacugaBulletEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import com.groid.cinematics.added.mhef.BlockProp;

/**
 * GROID 0.255: what Nargacuga's moves do beyond their blows (BeastKits has the moves, tools/nargacuga_anims.py their clips; docs/beasts/NARGACUGA.md).
 * Its spikes are its own projectile (M3H's {@link NargacugaBulletEntity}, the mod's own art), never particles.
 */
public final class NargacugaMoves {
    private NargacugaMoves() {}

    private static Vec3 tailTip(Mob mob) {
        Vec3 t = BeastKit.zone(mob, "tail_tip");
        return t != null ? t : mob.position().add(BeastBody.forward(mob).scale(-6)).add(0, 3, 0);
    }

    /** One of its spikes from `from` with velocity `v` (blocks a tick). */
    private static void spike(ServerLevel level, Mob mob, Vec3 from, Vec3 v, double dmg) {
        NargacugaBulletEntity b = new NargacugaBulletEntity(M3hEntities.NARGACUGA_BULLET.get(), mob, level);
        b.setPos(from.x, from.y, from.z);
        b.setDeltaMovement(v);
        b.setBaseDamage(dmg);
        b.setSilent(true);
        level.addFreshEntity(b);
    }

    private static double spikeDamage(Mob mob) {
        return BeastDamage.amount(mob, BeastDamage.Move.SHOT) / 2.2;   // an arrow deals about its speed x base: ~2.2 at these speeds
    }

    /** Tail Spike Fan: five spikes flicked off its tail in a fan at its prey. */
    public static void spikeFan(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTarget() == null) return;
        Vec3 from = tailTip(mob), to = mob.getTarget().getEyePosition();
        Vec3 d = to.subtract(from).normalize();
        double yaw = Math.atan2(d.z, d.x);
        for (int i = -2; i <= 2; i++) {
            double a = yaw + Math.toRadians(11 * i);
            spike(level, mob, from, new Vec3(Math.cos(a) * 2.0, d.y * 2.0 + 0.08, Math.sin(a) * 2.0), spikeDamage(mob));
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.HOSTILE, 2.0F, 0.6F);
    }



    /** One slam's spikes (the Spiked and Furious Tail Slams: each slam scatters them; Furious slams twice, 0.6 authored seconds apart). */
    public static void barrageOne(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 tip = tailTip(mob);
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2 / 5 + level.random.nextDouble() * 0.4;
            spike(level, mob, tip.add(0, 0.5, 0), new Vec3(Math.cos(a) * 1.3, 0.18, Math.sin(a) * 1.3), spikeDamage(mob));
        }
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, tip, 24F, 0.5F, 8);
    }

    /** Furious Tail Slam: the first slam's spikes now, the second slam (and its spikes, and its blow) 0.6 authored seconds on. */
    public static void furious(Mob mob) {
        barrageOne(mob);
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(0.6), () -> {
            if (!mob.isAlive()) return;
            barrageOne(mob);
            hurtNear(level, mob, tailTip(mob), 2.8, BeastDamage.Move.TAIL, 1.2, 0.5);
        });
    }

    /** Shadow Spiral: a dash across its prey's front at each pass (its clip slashes on each), from one side to the other, four times. */
    public static void spiral(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        int[] at = {0, 6, 13, 19};
        for (int i = 0; i < at.length; i++) {
            int side = i % 2 == 0 ? 1 : -1;
            BeastKit.later(level, 1 + at[i], () -> {
                LivingEntity t = mob.getTarget();
                if (t == null) return;
                Vec3 to = new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
                Vec3 across = new Vec3(-to.z * side, 0, to.x * side);
                BeastKit.push(mob, to.scale(0.55).add(across.scale(0.9)), 4);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 1.5, mob.getZ(), 12, 1.5, 0.8, 1.5, 0.02);
            });
        }
    }

    /** Silent Ambush: it vanishes in smoke; a second later it is behind its prey, and its pounce comes out of nothing. */
    public static void ambush(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        mob.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 26, 0, false, false));
        level.sendParticles(ParticleTypes.LARGE_SMOKE, mob.getX(), mob.getY() + 2, mob.getZ(), 60, 2.5, 1.5, 2.5, 0.03);
        level.playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.0F, 0.5F);
        BeastKit.later(level, 18, () -> {
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            Vec3 look = t.getLookAngle().multiply(1, 0, 1).normalize();
            Vec3 behind = t.position().subtract(look.scale(7));
            mob.teleportTo(behind.x, t.getY(), behind.z);
            float yaw = (float) (Math.atan2(t.getZ() - behind.z, t.getX() - behind.x) * 180 / Math.PI) - 90F;
            mob.setYRot(yaw);
            mob.yBodyRot = yaw;
            mob.yHeadRot = yaw;
            level.sendParticles(ParticleTypes.LARGE_SMOKE, behind.x, t.getY() + 2, behind.z, 40, 2, 1.2, 2, 0.03);
            BeastKit.push(mob, look.scale(1.0), 5);   // the pounce's leap at its back
        });
        BeastKit.later(level, 24, () -> {           // the blades come down where it lands
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            for (String z : new String[] {"right_blade", "left_blade", "head"}) {
                Vec3 c = BeastKit.zone(mob, z);
                if (c == null) continue;
                for (Player p : level.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(3.0), q -> q.isAlive() && !q.isSpectator())) {
                    if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.POUNCE)) {
                        Vec3 out = new Vec3(p.getX() - mob.getX(), 0, p.getZ() - mob.getZ()).normalize();
                        p.setDeltaMovement(out.x * 1.4, 0.6, out.z * 1.4);
                        p.hurtMarked = true;
                    }
                }
            }
        });
    }
    // ---------------------------------------------------------------------------------------------------------------- round 2 (0.255)

    /** Authored seconds to game ticks (moves play at the M3H tempo). */
    private static int at(double secs) {
        return Math.max(1, (int) Math.round(secs * 20 / com.groid.cinematics.added.m3h.M3hCombat.TEMPO));
    }

    private static Vec3 toTarget(Mob mob) {
        LivingEntity t = mob.getTarget();
        return t == null ? BeastBody.forward(mob) : new Vec3(t.getX() - mob.getX(), 0, t.getZ() - mob.getZ()).normalize();
    }

    private static void face(Mob mob, Vec3 at) {
        float yaw = (float) (Math.atan2(at.z - mob.getZ(), at.x - mob.getX()) * 180 / Math.PI) - 90F;
        mob.setYRot(yaw);
        mob.yBodyRot = yaw;
        mob.yHeadRot = yaw;
    }

    private static BlockPos ground(ServerLevel level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = BlockPos.containing(x, y + 2, z).mutable();
        for (int i = 0; i < 7; i++, p.move(0, -1, 0)) {
            BlockState s = level.getBlockState(p);
            if (!s.isAir() && s.isSolidRender(level, p) && !s.hasBlockEntity()) return p.immutable();
        }
        return null;
    }

    /** A chunk of the real ground at (x, z) flung with {@code vel}. */
    private static void fling(ServerLevel level, Mob mob, double x, double z, Vec3 vel, float size) {
        BlockPos g = ground(level, x, mob.getY(), z);
        if (g == null) return;
        BlockProp.debris(level, mob, level.getBlockState(g), new Vec3(x, g.getY() + 1.05, z), vel, size);
    }

    private static void burst(ServerLevel level, Mob mob, Vec3 c, int n, double r0, double r1, double up) {
        for (int i = 0; i < n; i++) {
            double a = (i + level.random.nextDouble() * 0.6) * Math.PI * 2 / n, r = r0 + level.random.nextDouble() * (r1 - r0);
            Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)).scale(0.12 + level.random.nextDouble() * 0.22);
            fling(level, mob, c.x + Math.cos(a) * r, c.z + Math.sin(a) * r, out.add(0, up + level.random.nextDouble() * 0.35, 0), 0.5F + level.random.nextFloat() * 0.45F);
        }
    }

    private static void hurtNear(ServerLevel level, Mob mob, Vec3 c, double r, BeastDamage.Move m, double knock, double up) {
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(c, c).inflate(r, 2.0, r), q -> q.isAlive() && !q.isSpectator())) {
            if (BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, m) && (knock > 0 || up > 0)) {
                Vec3 out = new Vec3(p.getX() - c.x, 0, p.getZ() - c.z).normalize();
                p.setDeltaMovement(out.x * knock, up, out.z * knock);
                p.hurtMarked = true;
            }
        }
    }


    /** A hop back off all fours (the back-hop quills, the back-hop whip, the Leaping Cutwing's first spring). */
    public static void hopBack(Mob mob) {
        BeastKit.push(mob, toTarget(mob).scale(-0.75).add(0, 0.35, 0), 5);
    }

    /** Leaping Cutwing: far back, then in at the hunter with the slash. */
    public static void leapingCutwing(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.push(mob, toTarget(mob).scale(-0.95).add(0, 0.4, 0), 5);
        BeastKit.later(level, at(1.0), () -> {
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            face(mob, t.position());
            double d = Math.min(18, Math.sqrt(mob.distanceToSqr(t)) - 3);
            BeastKit.push(mob, toTarget(mob).scale(Math.max(0.4, d / 4)).add(0, 0.35, 0), 4);
        });
    }

    /** Leaping Bite and the pounces' leaps: up and in, toward where the hunter is. */
    public static void leapIn(Mob mob) {
        LivingEntity t = mob.getTarget();
        double d = t == null ? 8 : Math.min(16, Math.sqrt(mob.distanceToSqr(t)) - 2.5);
        BeastKit.push(mob, toTarget(mob).scale(Math.max(0.4, d / 6)).add(0, 0.55, 0), 6);
    }

    

    /** Furious Tail Slam: its sideways walk (eyes on the hunter), then the leap. */
    public static void sideStalk(Mob mob) {
        Vec3 to = toTarget(mob);
        BeastKit.push(mob, new Vec3(-to.z, 0, to.x).scale(0.12), at(1.0));
    }

    /** Pin and Maul: whoever its paws came down on is pinned under them, bitten three times, and shoved off. */
    public static void pinMaul(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        LivingEntity t = mob.getTarget();
        Vec3 r = BeastKit.zone(mob, "right_arm"), l = BeastKit.zone(mob, "left_arm");
        if (t == null || r == null || l == null) return;
        Vec3 mid = r.add(l).scale(0.5);
        if (t.position().distanceTo(new Vec3(mid.x, t.getY(), mid.z)) > 3.5) return;
        int hold = at(1.6);
        for (int k = 0; k < hold; k++) {
            int tick = k;
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive() || !t.isAlive()) return;
                Vec3 rr = BeastKit.zone(mob, "right_arm"), ll = BeastKit.zone(mob, "left_arm");
                if (rr == null || ll == null) return;
                Vec3 m = rr.add(ll).scale(0.5);
                BlockPos g = ground(level, m.x, mob.getY(), m.z);
                t.teleportTo(m.x, g == null ? t.getY() : g.getY() + 1.0, m.z);
                t.setDeltaMovement(Vec3.ZERO);
                t.hurtMarked = true;
                if (tick == at(0.42) || tick == at(0.78) || tick == at(1.14)) {
                    BeastDamage.hurtDirect(t, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.BITE);
                    level.playSound(null, mob.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.6F, 0.5F);
                }
                if (tick == hold - 1) {
                    Vec3 f = BeastBody.forward(mob);
                    t.setDeltaMovement(f.x * 1.5, 0.6, f.z * 1.5);
                    t.hurtMarked = true;
                }
            });
        }
    }

    /** Tail Impale: the ground cracks where the tail goes in; when it tears it out, earth and spikes burst from the hole. */
    public static void impale(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 tip = tailTip(mob);
        burst(level, mob, tip, 8, 0.5, 1.8, 0.35);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, tip, 22F, 0.5F, 8);
        BeastKit.later(level, at(1.05), () -> {
            if (!mob.isAlive()) return;
            Vec3 hole = tip;
            burst(level, mob, hole, 14, 0.5, 3.0, 0.7);
            for (int i = 0; i < 8; i++) {
                double a = i * Math.PI / 4;
                spike(level, mob, hole.add(0, 0.6, 0), new Vec3(Math.cos(a) * 1.1, 0.55, Math.sin(a) * 1.1), spikeDamage(mob));
            }
            hurtNear(level, mob, hole, 2.6, BeastDamage.Move.SPIKE, 1.0, 0.7);
            level.playSound(null, BlockPos.containing(hole), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
        });
    }

    /** Ground Rake: it surges forward with its blades in the earth, the ground thrown up ahead along its furrow; whoever it reaches is cut. */
    public static void rake(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 dir = toTarget(mob);
        BeastKit.push(mob, dir.scale(0.55), at(0.9));
        java.util.Set<java.util.UUID> hit = new java.util.HashSet<>();
        for (int k = 0; k < at(0.9); k++) {
            BeastKit.later(level, 1 + k, () -> {
                if (!mob.isAlive()) return;
                for (String z : new String[] {"right_blade", "left_blade"}) {
                    Vec3 b = BeastKit.zone(mob, z);
                    if (b == null) continue;
                    fling(level, mob, b.x + dir.x * 1.2, b.z + dir.z * 1.2, dir.scale(0.3 + level.random.nextDouble() * 0.25).add(0, 0.45 + level.random.nextDouble() * 0.3, 0), 0.45F + level.random.nextFloat() * 0.35F);
                    for (Player p : level.getEntitiesOfClass(Player.class, new AABB(b, b).inflate(2.0, 1.6, 2.0), q -> q.isAlive() && !q.isSpectator()))
                        if (hit.add(p.getUUID()) && BeastDamage.hurtDirect(p, level.damageSources().mobAttack(mob), mob, BeastDamage.Move.CLAW)) {
                            p.setDeltaMovement(dir.x * 1.2, 0.8, dir.z * 1.2);
                            p.hurtMarked = true;
                        }
                }
            });
        }
    }

    /** The first wall or tree trunk within 12 blocks (a column of solid blocks at least 4 high), the spot just off its face, or null. */
    private static Vec3 wall(ServerLevel level, Mob mob) {
        Vec3 best = null;
        double bestD = 1e9;
        for (int i = 0; i < 16; i++) {
            double a = i * Math.PI / 8;
            Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a));
            for (double r = 4; r <= 12; r += 1) {
                BlockPos p = BlockPos.containing(mob.getX() + d.x * r, mob.getY() + 1, mob.getZ() + d.z * r);
                boolean col = true;
                for (int h = 0; h < 4 && col; h++) col = level.getBlockState(p.above(h)).isSolidRender(level, p.above(h));
                if (col) {
                    if (r < bestD) {
                        bestD = r;
                        best = new Vec3(mob.getX() + d.x * (r - 1.2), mob.getY() + 3.0, mob.getZ() + d.z * (r - 1.2));
                    }
                    break;
                }
                if (level.getBlockState(p).isSolidRender(level, p)) break;
            }
        }
        return best;
    }

    /** Wall Leap: it springs onto the nearest wall or trunk, clings there, and launches off it at its prey (no wall: straight up and down). */
    public static void wallLeap(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 w = wall(level, mob);
        if (w != null) {
            face(mob, w);
            Vec3 d = w.subtract(mob.position());
            BeastKit.push(mob, d.scale(1.0 / at(0.35)).add(0, 0.25, 0), at(0.35));
        } else {
            BeastKit.push(mob, new Vec3(0, 0.95, 0), 4);
        }
        BeastKit.later(level, at(0.8), () -> {
            if (!mob.isAlive()) return;
            mob.setNoGravity(true);
            mob.setDeltaMovement(Vec3.ZERO);
        });
        BeastKit.later(level, at(1.7), () -> {
            mob.setNoGravity(false);
            LivingEntity t = mob.getTarget();
            if (t == null || !mob.isAlive()) return;
            face(mob, t.position());
            Vec3 d = t.position().subtract(mob.position());
            int n = Math.max(3, at(0.5));
            BeastKit.push(mob, new Vec3(d.x / n, Math.max(0.1, d.y / n + 0.2), d.z / n), n);
            level.playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.0F, 0.7F);
        });
        BeastKit.later(level, at(2.4), () -> mob.setNoGravity(false));   // never left hanging
    }

    /** Spike Field: a fan of spikes thrown up to come down round its prey; each one bursts out of the ground a moment after it lands. */
    public static void spikeField(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level) || mob.getTarget() == null) return;
        LivingEntity t = mob.getTarget();
        Vec3 from = tailTip(mob);
        java.util.List<Vec3> spots = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2 / 9 + level.random.nextDouble() * 0.3, r = i == 0 ? 0 : 2.0 + level.random.nextDouble() * 3.0;
            Vec3 land = t.position().add(Math.cos(a) * r, 0, Math.sin(a) * r);
            spots.add(land);
            double time = 26;
            Vec3 dv = land.subtract(from);
            spike(level, mob, from, new Vec3(dv.x / time, (dv.y + 0.5 * 0.05 * time * time) / time, dv.z / time), spikeDamage(mob) * 0.6);
        }
        level.playSound(null, mob.blockPosition(), SoundEvents.TRIDENT_THROW, SoundSource.HOSTILE, 2.0F, 0.6F);
        BeastKit.later(level, 26 + 16, () -> {
            if (!mob.isAlive()) return;
            for (Vec3 s : spots) {
                burst(level, mob, s, 4, 0.2, 0.9, 0.55);
                hurtNear(level, mob, s, 1.6, BeastDamage.Move.SPIKE, 0.4, 0.8);
                level.sendParticles(ParticleTypes.CRIT, s.x, s.y + 0.5, s.z, 10, 0.4, 0.4, 0.4, 0.2);
            }
            level.playSound(null, BlockPos.containing(t.position()), SoundEvents.ROOTED_DIRT_BREAK, SoundSource.HOSTILE, 2.0F, 0.6F);
        });
    }


    
    
    /** Eclipse Slam: up and out of sight, carried over its prey, then down tail first. */
    public static void eclipseLaunch(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        BeastKit.later(level, at(0.7), () -> {
            if (!mob.isAlive()) return;
            LivingEntity t = mob.getTarget();
            Vec3 d = t == null ? Vec3.ZERO : t.position().subtract(mob.position()).multiply(1, 0, 1);
            int n = at(1.2);
            BeastKit.push(mob, new Vec3(d.x / n, 1.05, d.z / n), 5);
            BeastKit.later(level, 5, () -> BeastKit.push(mob, new Vec3(d.x / n, 0.05, d.z / n), n - 5));
            level.playSound(null, mob.blockPosition(), SoundEvents.PHANTOM_SWOOP, SoundSource.HOSTILE, 2.5F, 0.4F);
        });
    }

    /** ... and where it lands: the ground bursts in a ring and its spikes fly out round it. */
    public static void eclipseImpact(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        Vec3 c = tailTip(mob);
        burst(level, mob, c, 26, 1.5, 6.0, 0.6);
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            spike(level, mob, c.add(0, 0.8, 0), new Vec3(Math.cos(a) * 1.5, 0.25, Math.sin(a) * 1.5), spikeDamage(mob));
        }
        hurtNear(level, mob, c, 5.0, BeastDamage.Move.SLAM, 1.6, 0.8);
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, c, 36F, 1.0F, 16);
        level.playSound(null, BlockPos.containing(c), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.6F);
    }

    /** Cutwing Barrage: a lunge into each of its three slashes, turned on its prey (the first is the move's own hit); in rage its eyes leave red trails. */
    public static void frenzy(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        boolean rage = com.groid.cinematics.added.beast.BeastParts.enraged(mob);
        for (double h : new double[] {1.5, 2.1})
            BeastKit.later(level, at(h - 0.9 - 0.12), () -> {
                LivingEntity t = mob.getTarget();
                if (t == null || !mob.isAlive()) return;
                face(mob, t.position());
                BeastKit.push(mob, toTarget(mob).scale(0.6), 3);
                hurtNear(level, mob, BeastKit.zone(mob, "right_blade") != null ? BeastKit.zone(mob, "right_blade") : mob.position(), 2.8, BeastDamage.Move.CLAW, 1.0, 0.3);
                Vec3 eye = BeastKit.zone(mob, "head");
                if (rage && eye != null) level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1F, 0.05F, 0.05F), 2.0F), eye.x, eye.y + 0.3, eye.z, 14, 0.5, 0.2, 0.5, 0);
            });
    }
}
