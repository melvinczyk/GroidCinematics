package com.groid.cinematics.compat.skarrier;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Four more attacks for the Voidrake, one at a time with a gap between, each telegraphed with particles first. Damage is a share of its attack
 * damage (so the Boss Base Armor and Auto Leveling numbers carry through), and only players are hurt.
 * <ul>
 * <li><b>Void exhale</b> (within 16): a cone of void fire in front of it, with Wither.</li>
 * <li><b>Dive-bomb</b> (8 to 32): climbs, then dives where the target stood; a shockwave on landing.</li>
 * <li><b>Rift shards</b> (from 6): five marked patches round the target, each struck a moment after.</li>
 * <li><b>Gravity well</b> (within 20): drags nearby players in, then bursts.</li>
 * </ul>
 */
final class VoidrakeMoves extends Goal {
    private enum Move { EXHALE, DIVE, SHARDS, WELL }

    private final Mob m;
    private Move move, last;
    private int t, nextAt;
    private boolean done;
    private Vec3 aim = Vec3.ZERO;
    private final List<Vec3> shards = new ArrayList<>();

    VoidrakeMoves(Mob m) {
        this.m = m;
        this.nextAt = 100;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    private ServerLevel level() {
        return (ServerLevel) m.level();
    }

    private double hit() {
        return m.getAttributeValue(Attributes.ATTACK_DAMAGE);
    }

    @Override
    public boolean canUse() {
        LivingEntity tg = m.getTarget();
        if (tg == null || !tg.isAlive() || m.tickCount < nextAt || m.distanceTo(tg) > 32) return false;
        double d = m.distanceTo(tg);
        List<Move> ok = new ArrayList<>();
        if (d <= 16) ok.add(Move.EXHALE);
        if (d >= 8) ok.add(Move.DIVE);
        if (d >= 6) ok.add(Move.SHARDS);
        if (d <= 20) ok.add(Move.WELL);
        ok.remove(last);
        if (ok.isEmpty()) return false;
        move = ok.get(m.getRandom().nextInt(ok.size()));
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return !done && move != null && m.isAlive() && m.getTarget() != null && m.getTarget().isAlive();
    }

    @Override
    public void start() {
        t = 0;
        done = false;
        shards.clear();
        m.getNavigation().stop();
        aim = m.getTarget().position();
        m.playSound(SoundEvents.ENDER_DRAGON_GROWL, 2F, 1.2F);
    }

    @Override
    public void stop() {
        last = move;
        nextAt = m.tickCount + 100 + m.getRandom().nextInt(80);
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity tg = m.getTarget();
        if (tg == null) return;
        m.getLookControl().setLookAt(tg, 60F, 60F);
        t++;
        switch (move) {
            case EXHALE -> exhale(tg);
            case DIVE -> dive(tg);
            case SHARDS -> shardsTick(tg);
            case WELL -> well();
        }
    }

    private void end() {
        done = true;
    }

    private void hurt(Player p, double amount) {
        p.hurt(m.damageSources().mobProjectile(m, m), (float) amount);   // not a bite: ArmorIgnore splits it
    }

    private List<Player> players(Vec3 at, double r) {
        return level().getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(at, at).inflate(r), p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && p.position().distanceTo(at) <= r + 1);
    }

    private void puff(ParticleOptions type, Vec3 at, int n, double spread) {
        level().sendParticles(type, at.x, at.y, at.z, n, spread, spread, spread, 0.02);
    }

    private void exhale(LivingEntity tg) {
        Vec3 mouth = m.getEyePosition(), dir = m.getLookAngle();
        if (t < 20) {
            puff(ParticleTypes.PORTAL, mouth.add(dir.scale(1.5)), 6, .4);
            return;
        }
        if (t > 60) { end(); return; }
        if (t % 2 == 0) {
            for (int i = 1; i <= 7; i++) puff(ParticleTypes.DRAGON_BREATH, mouth.add(dir.scale(i * 2)), 6, 0.25 * i);
            for (Player p : players(mouth.add(dir.scale(7)), 9)) {
                Vec3 to = p.getEyePosition().subtract(mouth);
                if (to.length() <= 15 && to.normalize().dot(dir) > .85) {
                    hurt(p, hit() * .2);
                    if (t % 10 == 0) p.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1));
                }
            }
        }
        if (t == 20) m.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 2F, .7F);
    }

    private void dive(LivingEntity tg) {
        if (t <= 20) {                                            // climbs above the target
            Vec3 up = new Vec3(tg.getX() - m.getX(), tg.getY() + 9 - m.getY(), tg.getZ() - m.getZ());
            m.setDeltaMovement(m.getDeltaMovement().scale(.6).add(up.normalize().scale(.12)));
            aim = tg.position();
            puff(ParticleTypes.REVERSE_PORTAL, m.position().add(0, 1, 0), 4, .5);
            return;
        }
        Vec3 dir = aim.add(0, 1, 0).subtract(m.position());
        boolean hit = dir.length() < 3 || m.horizontalCollision || m.verticalCollision || m.onGround() || t > 55;
        if (!hit) {
            m.setDeltaMovement(dir.normalize().scale(1.5));
            puff(ParticleTypes.END_ROD, m.position(), 3, .3);
            return;
        }
        m.setDeltaMovement(Vec3.ZERO);
        Vec3 at = m.position();
        level().playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, .6F);
        puff(ParticleTypes.EXPLOSION, at, 6, 2.5);
        puff(ParticleTypes.PORTAL, at, 60, 3);
        for (Player p : players(at, 6)) {
            hurt(p, hit() * 1.2);
            Vec3 away = p.position().subtract(at).multiply(1, 0, 1).normalize();
            p.push(away.x * 1.4, .6, away.z * 1.4);
            p.hurtMarked = true;
        }
        end();
    }

    private void shardsTick(LivingEntity tg) {
        if (t == 1) {
            Vec3 lead = tg.position().add(tg.getDeltaMovement().scale(20));
            for (int i = 0; i < 5; i++) shards.add(lead.add((m.getRandom().nextDouble() - .5) * 7, 0, (m.getRandom().nextDouble() - .5) * 7));
        }
        for (Vec3 s : shards) puff(ParticleTypes.END_ROD, s.add(0, .2, 0), 2, .6);
        if (t < 16) return;
        int i = (t - 16) / 3;
        if ((t - 16) % 3 == 0 && i < shards.size()) {
            Vec3 s = shards.get(i);
            level().playSound(null, net.minecraft.core.BlockPos.containing(s), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.HOSTILE, 2F, .5F);
            for (int y = 0; y < 8; y++) puff(ParticleTypes.PORTAL, s.add(0, y * .6, 0), 6, .35);
            puff(ParticleTypes.EXPLOSION, s.add(0, .5, 0), 1, .3);
            for (Player p : players(s, 2.2)) hurt(p, hit() * .5);
        }
        if (i >= shards.size() + 1) end();
    }

    private void well() {
        Vec3 c = m.position().add(0, 1, 0);
        if (t < 25) {
            puff(ParticleTypes.REVERSE_PORTAL, c, 10, 4);
            return;
        }
        if (t < 65) {
            puff(ParticleTypes.REVERSE_PORTAL, c, 8, 6);
            for (Player p : players(c, 18)) {
                Vec3 pull = c.subtract(p.position()).normalize().scale(.16);
                p.setDeltaMovement(p.getDeltaMovement().scale(.85).add(pull));
                p.hurtMarked = true;
            }
            return;
        }
        level().playSound(null, m.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 3F, .8F);
        puff(ParticleTypes.EXPLOSION_EMITTER, c, 1, 0);
        puff(ParticleTypes.PORTAL, c, 80, 3);
        for (Player p : players(c, 7)) {
            hurt(p, hit());
            Vec3 away = p.position().subtract(c).multiply(1, 0, 1).normalize();
            p.push(away.x * 1.2, .4, away.z * 1.2);
            p.hurtMarked = true;
        }
        end();
    }
}
