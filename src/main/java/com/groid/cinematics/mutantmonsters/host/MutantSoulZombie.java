package com.groid.cinematics.mutantmonsters.host;

import com.groid.cinematics.geckolib.host.Telegraphs;
import com.groid.cinematics.lore.helvar.Bearers;
import com.groid.cinematics.lore.helvar.army.HostEntities;
import com.groid.cinematics.lore.helvar.army.Units;
import fuzs.mutantmonsters.world.entity.mutant.MutantZombie;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * The Mutant Soul Zombie: Mutant Monsters' Mutant Zombie (its body, its slam, its throw, its roar, its lives) in soul sand cracked with
 * soul light, made one of Helvar's. What he added:
 * <ul>
 * <li>its <b>slam</b> leaves a wake of soul fire along the quake (Telegraphs#fire, which spares his own): stand in it and you wither and sink;</li>
 * <li>its <b>roar</b> calls the dead of his host up beside it (two Soul Zombies);</li>
 * <li>as before, it gets up again unless it burns.</li>
 * </ul>
 */
public class MutantSoulZombie extends MutantZombie {
    private boolean slamDone, roarDone;

    public MutantSoulZombie(EntityType<? extends MutantZombie> type, Level level) {
        super(type, level);
        xpReward = 60;
    }

    public static AttributeSupplier.Builder attributes() {
        return MutantZombie.registerAttributes().add(Attributes.MAX_HEALTH, 220).add(Attributes.ARMOR, 10).add(Attributes.ATTACK_DAMAGE, 16)
                .add(Attributes.FOLLOW_RANGE, 48);
    }

    @Override
    public boolean isAlliedTo(Entity other) {
        return other.getPersistentData().contains(Units.HOST) || other instanceof HostEntities.Acts
                || other.getPersistentData().getBoolean(Bearers.KEPT) || super.isAlliedTo(other);
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            if (random.nextInt(3) == 0) level().addParticle(ParticleTypes.SOUL, getRandomX(1.0), getY() + 1.5 + random.nextDouble() * 1.5, getRandomZ(1.0), 0, 0.03, 0);
            return;
        }
        ServerLevel level = (ServerLevel) level();
        boolean slam = getAnimation() == SLAM_GROUND_ANIMATION, roar = getAnimation() == ROAR_ANIMATION;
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
        if (roar && !roarDone) {
            roarDone = true;
            String host = getPersistentData().getString(Units.HOST);
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Math.PI * 2;
                BlockPos at = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(getX() + Math.cos(a) * 3, 0, getZ() + Math.sin(a) * 3));
                Mob z = Units.unit(level, "zombie", at, host.isEmpty() ? getUUID() : java.util.UUID.fromString(host));
                if (z == null) continue;
                String camp = getPersistentData().getString("GroidCamp");
                if (!camp.isEmpty()) z.getPersistentData().putString("GroidCamp", camp);
                z.setTarget(getTarget());
                level.addFreshEntity(z);
                level.sendParticles(ParticleTypes.SOUL, z.getX(), z.getY() + 0.3, z.getZ(), 16, 0.4, 0.2, 0.4, 0.05);
            }
        }
        if (!roar) roarDone = false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
