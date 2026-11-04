package com.groid.cinematics.memory.delve;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * The Defend goal's pylon (docs/delve/ENCOUNTERS.md, "Defend"), rebuilt 2026-11-04. It was janky: raiders were picked by the parity of their UUID (shooters
 * and flyers that could never reach it among them), shoved at it by velocity twice a second, it drained with no blow to be seen, its health was floating text,
 * and once it fell the player waited out the clock behind barred doors.
 *
 * <p>Now: at most two <b>raiders</b> at a time, chosen from the foes that walk (melee, skirmishers, brutes, disruptors) and can path to it, nearest first;
 * they glow, walk there on their own feet and <b>strike</b> it (a swing, sparks, a clang, the bar dropping) once a second for a share of their attack. Hit a
 * raider and it turns on you: peeling raiders off is the job. A raider that cannot get closer for five seconds gives up and another is chosen. The pylon's
 * health is a <b>bar</b> (blue, yellow under 60%, red under 30%, with the seconds left); a <b>ring</b> on the floor marks its shelter: inside it you stand
 * under Resistance. If it falls, the clock stops, no more foes come, and the room is an ordinary fight to finish; it pays nothing.
 */
final class Pylon {
    static final double RADIUS = 5.5;
    private static final int RAIDERS = 2, STUCK = 100;

    final BlockPos pos;
    private final ServerLevel level;
    private final Element fx;
    private final BlockState was, wasTop;
    private final ServerBossEvent bar;
    private final Map<UUID, int[]> raiders = new HashMap<>();                                       // id -> {since, best distance x10, when best}
    private float hp = 100;
    private int t, hitAt = -99;
    private boolean fell;

    Pylon(ServerLevel level, BlockPos pos, Element fx, ServerPlayer p) {
        this.level = level;
        this.pos = pos;
        this.fx = fx;
        this.was = level.getBlockState(pos);
        this.wasTop = level.getBlockState(pos.above());
        level.setBlock(pos, Blocks.LODESTONE.defaultBlockState(), 3);
        level.setBlock(pos.above(), Blocks.END_ROD.defaultBlockState(), 3);
        bar = new ServerBossEvent(Component.literal("Pylon"), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
        bar.addPlayer(p);
        level.playSound(null, pos, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.2f, 1.2f);
    }

    int percent() {
        return Mth.ceil(hp);
    }

    boolean raider(UUID id) {
        return !fell && raiders.containsKey(id);
    }

    /** A tick: the ring, the shelter, the raiders. True on the tick it falls. {@code left}: ticks on the clock. */
    boolean tick(ServerPlayer p, Map<Mob, Theme.Role> foes, int left) {
        if (fell) return false;
        t++;
        Vec3 at = Vec3.atBottomCenterOf(pos);
        if (t % 10 == 0) {
            boolean struck = t - hitAt < 20;
            for (int k = 0; k < 28; k++) {
                double a = k * Math.PI * 2 / 28 + t * 0.01;
                level.sendParticles(struck ? fx.telegraph() : ParticleTypes.END_ROD, at.x + Math.cos(a) * RADIUS, at.y + 0.15, at.z + Math.sin(a) * RADIUS, 1, 0, 0, 0, 0);
            }
        }
        if (t % 20 == 0 && p.distanceToSqr(at) <= RADIUS * RADIUS && Math.abs(p.getY() - at.y) < 3)
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 0, false, false, true));
        if (t % 10 == 0) bar.setName(Component.literal("Pylon  " + Math.max(0, (left + 19) / 20) + "s"));
        raiders(p, foes);
        return fell;
    }

    private void raiders(ServerPlayer p, Map<Mob, Theme.Role> foes) {
        Vec3 at = Vec3.atBottomCenterOf(pos);
        for (Iterator<Map.Entry<UUID, int[]>> it = raiders.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, int[]> e = it.next();
            Mob m = null;
            for (Mob q : foes.keySet()) if (q.getUUID().equals(e.getKey())) m = q;
            if (m == null || !m.isAlive()) {
                it.remove();
                continue;
            }
            int[] s = e.getValue();
            boolean peeled = m.getLastHurtByMob() == p && m.tickCount - m.getLastHurtByMobTimestamp() < 10;
            int dist = (int) (Math.sqrt(m.distanceToSqr(at.x, m.getY(), at.z)) * 10);
            if (dist < s[1] - 5) {
                s[1] = dist;
                s[2] = t;
            }
            if (peeled || t - s[2] > STUCK && dist > 30) {                                          // hit by you, or stuck: it turns on you
                it.remove();
                m.removeEffect(MobEffects.GLOWING);
                m.setTarget(p);
                continue;
            }
            if (t % 10 == 0) m.setTarget(null);
            if (dist <= 26 && Math.abs(m.getY() - at.y) < 2) {
                m.getNavigation().stop();
                m.getLookControl().setLookAt(at.x, at.y + 1, at.z);
                if ((t + s[0]) % 20 == 0) strike(m);
            } else if (t % 20 == 0) walk(m);
        }
        if (t % 20 != 0 || raiders.size() >= RAIDERS) return;
        Mob best = null;
        double bestD = Double.MAX_VALUE;
        for (Map.Entry<Mob, Theme.Role> e : foes.entrySet()) {
            Mob m = e.getKey();
            Theme.Role role = e.getValue();
            if (!m.isAlive() || raiders.containsKey(m.getUUID()) || m instanceof FlyingMob || m.isNoGravity()) continue;
            if (role != Theme.Role.MELEE && role != Theme.Role.SKIRMISHER && role != Theme.Role.BRUTE && role != Theme.Role.DISRUPTOR) continue;
            if (m.getLastHurtByMob() == p && m.tickCount - m.getLastHurtByMobTimestamp() < 100) continue;
            double d = m.distanceToSqr(at);
            if (d >= bestD) continue;
            Path path = m.getNavigation().createPath(pos, 2);                                       // to beside it: the pylon itself is solid
            if (path == null || path.getEndNode() == null || path.getEndNode().asBlockPos().distSqr(pos) > 9) continue;
            best = m;
            bestD = d;
        }
        if (best == null) return;
        raiders.put(best.getUUID(), new int[]{t % 20, Integer.MAX_VALUE, t});
        if (Boolean.getBoolean("groidcine.fightlog")) com.groid.cinematics.GroidCinematics.LOG.info("[delve-fight] raider: {}", best.getType().getDescription().getString());
        best.addEffect(new MobEffectInstance(MobEffects.GLOWING, 20 * 60, 0, false, false));
        best.setTarget(null);
        walk(best);
        level.sendParticles(fx.telegraph(), best.getX(), best.getY() + best.getBbHeight() + 0.4, best.getZ(), 6, 0.2, 0.1, 0.2, 0.01);
    }

    /** Off to the pylon: a path to beside it (the pylon itself is solid, a path into it goes nowhere). */
    private void walk(Mob m) {
        Path path = m.getNavigation().createPath(pos, 2);
        if (path != null) m.getNavigation().moveTo(path, 1.15);
    }

    private void strike(Mob m) {
        m.swing(InteractionHand.MAIN_HAND);
        double atk = m.getAttribute(Attributes.ATTACK_DAMAGE) == null ? 3 : m.getAttributeValue(Attributes.ATTACK_DAMAGE);
        hp -= (float) Mth.clamp(1.5 + atk * 0.3, 1.5, 4.5);                                  // two raiders left alone take it in about 12 s: peel them
        if (Boolean.getBoolean("groidcine.fightlog")) com.groid.cinematics.GroidCinematics.LOG.info("[delve-fight] pylon struck by {}: {}%", m.getType().getDescription().getString(), Mth.ceil(hp));
        hitAt = t;
        Vec3 c = Vec3.atCenterOf(pos);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LODESTONE.defaultBlockState()), c.x, c.y + 0.3, c.z, 10, 0.3, 0.4, 0.3, 0.1);
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y + 0.6, c.z, 8, 0.3, 0.4, 0.3, 0.3);
        level.playSound(null, pos, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5f, 1.6f);
        bar.setProgress(Mth.clamp(hp / 100f, 0, 1));
        bar.setColor(hp < 30 ? BossEvent.BossBarColor.RED : hp < 60 ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.BLUE);
        if (hp > 0) return;
        fell = true;
        level.setBlock(pos.above(), wasTop, 3);
        level.setBlock(pos, was, 3);
        level.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 3, 0.4, 0.4, 0.4, 0);
        level.playSound(null, pos, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, 1f, 0.9f);
        bar.removeAllPlayers();
        for (Mob q : level.getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(pos).inflate(40), q -> raiders.containsKey(q.getUUID()))) q.removeEffect(MobEffects.GLOWING);
        raiders.clear();
    }

    /** The fight is over or the floor goes: the pylon and its bar gone. */
    void end() {
        bar.removeAllPlayers();
        if (!fell) {
            if (level.getBlockState(pos.above()).is(Blocks.END_ROD)) level.setBlock(pos.above(), wasTop, 3);
            if (level.getBlockState(pos).is(Blocks.LODESTONE)) level.setBlock(pos, was, 3);
        }
        fell = true;
    }
}
