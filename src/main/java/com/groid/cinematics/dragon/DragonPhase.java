package com.groid.cinematics.dragon;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;

/**
 * The one phase our dragon is ever in while we fly it. It has no target of its own (so the game's steering does nothing) and hands
 * its tick to {@link DragonBrain}, which moves the dragon itself; the game still places its hit parts, flaps, heals from crystals and
 * hurts what its head touches. Registered beside the game's own phases (both sides, at load, so the synced phase id means the same).
 */
public final class DragonPhase extends AbstractDragonPhaseInstance {
    public static EnderDragonPhase<DragonPhase> PHASE;

    public DragonPhase(EnderDragon dragon) {
        super(dragon);
    }

    /** {@code EnderDragonPhase.create} is private; {@code m_31402_} is its name in the game's own build. */
    @SuppressWarnings("unchecked")
    static void register() {
        if (PHASE != null) return;
        try {
            Method create = ObfuscationReflectionHelper.findMethod(EnderDragonPhase.class, "m_31402_", Class.class, String.class);
            PHASE = (EnderDragonPhase<DragonPhase>) create.invoke(null, DragonPhase.class, "GroidScripted");
        } catch (Throwable e) {
            GroidCinematics.LOG.error("[dragon] could not add the dragon's phase; the vanilla fight stays", e);
        }
    }

    @Override
    public boolean isSitting() {
        if (dragon.level().isClientSide) return false;   // the brains are the server's (and in single player share nothing with the client's thread)
        DragonBrain b = DragonBrain.of(dragon);
        return b != null && b.grounded();
    }

    @Override
    public void doServerTick() {
        DragonBrain b = DragonBrain.of(dragon);
        if (b == null) dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
        else b.tick();
    }

    @Override
    public float onHurt(DamageSource source, float amount) {
        if (dragon.level().isClientSide) return amount;
        DragonBrain b = DragonBrain.of(dragon);
        return b == null ? amount : b.onHurt(source, amount);
    }

    @Override
    public void onCrystalDestroyed(EndCrystal crystal, BlockPos pos, DamageSource source, @Nullable Player player) {
        DragonBrain b = DragonBrain.of(dragon);
        if (b != null) b.crystals.destroyed(crystal, player);
    }

    @Override
    public float getFlySpeed() {
        return 0;
    }

    @Override
    public float getTurnSpeed() {
        return 0;
    }

    @Nullable
    @Override
    public Vec3 getFlyTargetLocation() {
        return null;
    }

    @Override
    public EnderDragonPhase<? extends DragonPhaseInstance> getPhase() {
        return PHASE;
    }
}
