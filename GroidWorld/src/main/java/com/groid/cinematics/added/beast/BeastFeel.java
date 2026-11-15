package com.groid.cinematics.added.beast;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * GROID: what makes a ported Unnamed beast feel huge as it walks (the way Luxtructosaurus and our titans do it):
 * <ul>
 * <li>A <b>stride</b>: the clip it walks on carries it {@link BeastGait#stride} blocks a step (half a cycle), left and right feet alternating.</li>
 * <li>A <b>footfall</b> each step: a heavy step sound, dust and chips of the ground it stands on at that foot, a camera shake for players within
 * 28 blocks, and the foot crushes (and throws) a player under it ({@link BeastDamage.Move#FOOT}).</li>
 * GROID 0.199: no more lurch (its speed surged and sagged on a stride of its own, out of step with the legs on the client: it read as the body sliding).
 * </ul>
 * Only while it walks on the ground (not mid-move: its moves have their own weight, see {@link BeastKit}).
 */
public final class BeastFeel {
    private BeastFeel() {}

    private static final Map<LivingEntity, double[]> STATE = BeastMaps.weak();   // distance since the last step, which foot

    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide() || !(e.level() instanceof ServerLevel level) || !e.isAlive()) return;
        if (!e.getClass().getName().contains(".unnamed.") && !e.getClass().getName().contains(".mhef.")) return;   // GROID 0.254: the MHEF beasts shake the ground too
        BeastBody.Profile p = BeastBody.of(e);
        if (p == null) return;
        // what it walked since its last tick, from its own last position (xo is reset to the current one just before each tick: x - xo is 0 here)
        double[] st = STATE.computeIfAbsent(e, k -> new double[] {0, 0, e.getX(), e.getZ()});
        double mx = e.getX() - st[2], mz = e.getZ() - st[3];
        st[2] = e.getX();
        st[3] = e.getZ();
        if (!e.onGround() || BeastKit.active(e) || BeastEngageGoal.busy(e)) return;
        double sp = Math.sqrt(mx * mx + mz * mz);
        if (sp < 0.05 || sp > 4) return;
        double stride = BeastGait.stride(e, sp * 20.0);
        if (stride <= 0) stride = p.radius() * 2.2;
        st[0] += sp;
        if (st[0] >= stride) {
            st[0] -= stride;
            st[1] = st[1] == 0 ? 1 : 0;
            footfall(level, e, p, st[1] == 0, sp * 20.0);
        }
    }

    private static void footfall(ServerLevel level, LivingEntity e, BeastBody.Profile p, boolean left, double bps) {
        Vec3 f = BeastBody.forward(e), side = new Vec3(-f.z, 0, f.x);
        // a theropod's feet are under its hips, behind its middle (MHEF Anjanath: 2 blocks back); the others' a little ahead
        double along = e.getClass().getName().contains(".mhef.") ? -p.back() * 0.22 : p.front() * 0.2;
        Vec3 foot = e.position().add(f.scale(along)).add(side.scale((left ? 1 : -1) * p.radius() * 0.55));
        BlockPos under = BlockPos.containing(foot.x, e.getY() - 0.2, foot.z);
        BlockState ground = level.getBlockState(under);
        double s = p.radius();
        if (!ground.isAir())
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), foot.x, e.getY() + 0.1, foot.z, 16, s * 0.3, 0.1, s * 0.3, 0.12);
        level.sendParticles(ParticleTypes.POOF, foot.x, e.getY() + 0.2, foot.z, 4, s * 0.3, 0.05, s * 0.3, 0.02);
        level.playSound(null, BlockPos.containing(foot), SoundEvents.RAVAGER_STEP, SoundSource.HOSTILE, 3.0F, 0.45F);
        level.playSound(null, BlockPos.containing(foot), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 0.35F, 0.5F);
        // the ground shakes, harder the faster it comes (a sprinting Anjanath: 0.35)
        com.groid.cinematics.added.kotm.fx.KotmFx.shake(level, foot, 32F, (float) Math.min(0.5, 0.1 + s * 0.08 + Math.min(0.15, bps * 0.012)), 6);
        double r = s * 0.8;
        for (net.minecraft.world.entity.player.Player v : level.getEntitiesOfClass(net.minecraft.world.entity.player.Player.class,
                new net.minecraft.world.phys.AABB(foot.x - r, e.getY() - 1, foot.z - r, foot.x + r, e.getY() + 2, foot.z + r), q -> q.isAlive() && !q.isSpectator())) {
            if (BeastDamage.hurtDirect(v, level.damageSources().mobAttack(e), e, BeastDamage.Move.FOOT)) {
                Vec3 out = new Vec3(v.getX() - foot.x, 0, v.getZ() - foot.z).normalize();
                v.setDeltaMovement(out.x * 0.6, 0.3, out.z * 0.6);
                v.hurtMarked = true;
            }
        }
    }
}
