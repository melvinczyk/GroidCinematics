package com.groid.cinematics.compat.mutantmonsters.host;

import com.groid.cinematics.helvar.host.SoulTentacle;
import com.groid.cinematics.helvar.host.Telegraphs;
import com.groid.cinematics.helvar.army.Aggro;
import com.groid.cinematics.helvar.army.SoulFx;
import com.groid.cinematics.helvar.army.Units;
import fuzs.mutantmonsters.animation.AnimatedEntity;
import fuzs.mutantmonsters.animation.Animation;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The Mutant Soul Zombie: Mutant Monsters' Mutant Zombie (its body, its slam, its throw, its lives) drowned in the soul sea, and given a
 * maul of grave-stone and a trick of its own:
 * <ul>
 * <li><b>the drowned call</b>: it throws its arms up (the mod's roar) while a danger zone is drawn under each of you; then it brings them
 * down in its slam, and a soul tentacle bursts up under every zone, grips what stands in it and drinks it;</li>
 * <li>its ordinary <b>slam</b> leaves a wake of soul fire (sprites, not particles) that withers and slows;</li>
 * <li>it still gets up again unless it burns.</li>
 * </ul>
 */
public class MutantSoulZombie extends MutantZombie {
    private static final int WARN = 38, CALL_COOLDOWN = 20 * 16;
    private boolean slamDone;
    private int nextCall = 120;
    private long callAt = -1;
    private final List<Mark> marks = new ArrayList<>();

    private record Mark(UUID victim, Vec3 at) {}

    public MutantSoulZombie(EntityType<? extends MutantZombie> type, Level level) {
        super(type, level);
        xpReward = 60;
        if (!com.groid.cinematics.CineConfig.MOB_GRIEFING.get()) noTerrain();
    }

    /** Its slam's seismic waves tear up the ground whenever the mobGriefing game rule is on; ours must not, so every wave is made harmless to terrain. */
    private void noTerrain() {
        try {
            var list = MutantZombie.class.getDeclaredField("seismicWaveList");
            list.setAccessible(true);
            var affects = fuzs.mutantmonsters.core.SeismicWave.class.getDeclaredField("affectsTerrain");
            affects.setAccessible(true);
            list.set(this, new ArrayList<fuzs.mutantmonsters.core.SeismicWave>() {
                @Override
                public boolean add(fuzs.mutantmonsters.core.SeismicWave w) {
                    try {
                        affects.setBoolean(w, false);
                    } catch (IllegalAccessException ignored) {
                    }
                    return super.add(w);
                }
            });
        } catch (ReflectiveOperationException e) {
            com.groid.cinematics.GroidCinematics.LOG.warn("Mutant Soul Zombie: could not lock its slam to the ground", e);
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return MutantZombie.registerAttributes().add(Attributes.MAX_HEALTH, 260).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other instanceof LivingEntity le && Aggro.hosts(le) || super.isAlliedTo(other);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0) level().addParticle(net.minecraft.core.particles.ParticleTypes.SOUL, getRandomX(1.0), getY() + 1.5 + random.nextDouble() * 1.5, getRandomZ(1.0), 0, 0.03, 0);
            return;
        }
        ServerLevel level = (ServerLevel) level();
        // its ordinary slam leaves a wake of soul fire
        boolean slam = getAnimation() == SLAM_GROUND_ANIMATION;
        if (slam && getAnimationTick() >= 8 && !slamDone) {
            slamDone = true;
            Vec3 f = Vec3.directionFromRotation(0, getYRot());
            for (int i = 1; i <= 4; i++) {
                Vec3 p = position().add(f.scale(i * 2.6));
                Telegraphs.fire(level, this, new Vec3(p.x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(p.x), (int) Math.floor(p.z)), p.z), 2.0, 120);
            }
            level.playSound(null, blockPosition(), SoundEvents.SOUL_SAND_BREAK, SoundSource.HOSTILE, 3F, 0.5F);
        }
        if (!slam) slamDone = false;
        // a move we started ourselves must end (the mod's goals end the ones they start)
        if (isAnimationPlaying() && getAnimationTick() > getAnimation().duration() + 10) AnimatedEntity.sendAnimationPacket(this, Animation.NONE);
        call(level);
    }

    /** The drowned call: arms up, zones drawn, then the slam and the tentacles. */
    private void call(ServerLevel level) {
        LivingEntity t = getTarget();
        if (callAt < 0) {
            if (t == null || tickCount < nextCall || isAnimationPlaying() || !onGround() || distanceTo(t) < 5 || distanceTo(t) > 22 || !hasLineOfSight(t)) return;
            List<Player> who = level.getEntitiesOfClass(Player.class, getBoundingBox().inflate(24, 8, 24), p -> p.isAlive() && !p.isCreative() && !p.isSpectator() && hasLineOfSight(p));
            if (who.isEmpty()) return;
            marks.clear();
            for (Player p : who.subList(0, Math.min(3, who.size()))) {
                marks.add(new Mark(p.getUUID(), p.position()));
                SoulFx.decal(level, p.position(), 1.8F, WARN);
            }
            callAt = tickCount + WARN;
            nextCall = tickCount + CALL_COOLDOWN + random.nextInt(100);
            AnimatedEntity.sendAnimationPacket(this, ROAR_ANIMATION);
            level.playSound(null, blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.HOSTILE, 3F, 0.55F);
            return;
        }
        getNavigation().stop();
        if (t != null) getLookControl().setLookAt(t, 30F, 30F);
        if (tickCount < callAt) return;
        callAt = -1;
        AnimatedEntity.sendAnimationPacket(this, SLAM_GROUND_ANIMATION);
        level.playSound(null, blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 2.5F, 0.5F);
        for (Mark m : marks)
            if (level.getEntity(m.victim()) instanceof LivingEntity v && v.isAlive()) SoulTentacle.grab(level, this, v, m.at(), 80, 0.07F);
        marks.clear();
        // the roar's own call: the dead of the host stand up beside it
        String host = getPersistentData().getString(Units.HOST);
        for (int i = 0; i < 2; i++) {
            double a = random.nextDouble() * Math.PI * 2;
            BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(getX() + Math.cos(a) * 3.5, 0, getZ() + Math.sin(a) * 3.5));
            Mob z = Units.unit(level, "zombie", at, host.isEmpty() ? getUUID() : UUID.fromString(host));
            if (z == null) continue;
            String camp = getPersistentData().getString("GroidCamp");
            if (!camp.isEmpty()) z.getPersistentData().putString("GroidCamp", camp);
            z.setTarget(getTarget());
            level.addFreshEntity(z);
        }
    }
}
