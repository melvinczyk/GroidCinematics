package com.groid.cinematics.compat.legendary.obliterator.hunt;

import net.miauczel.legendary_monsters.entity.AnimatedMonster.Mobs.SpaceStation.Flameborn.AnnihilationPursuer.AnnihilationPursuerEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The <b>Annihilation Alpha</b>: the Annihilation Pursuer the Hunt sends at Mark {@link Mark#MAX}. A Pursuer in every way (it is one: its body, its moves,
 * its sounds, its loot), albino and larger, and:
 * <ul>
 * <li>{@link Pursuers#ALPHA_STAT} times its life, harm and pace ({@link Pursuers}); the pack's per-mob buffs come from the Alpha's own entries
 * ({@code tools/alpha_pack.py}), as the Pursuer's do.</li>
 * <li>Its moves come {@link #HASTE} times as fast: the ticks of a move run that much quicker, and so do its rests (the cooldowns); the client draws the
 * moves at the same speed ({@code client/AlphaModel}).</li>
 * <li>It has two melee moves of its own ({@link AlphaChain}): the Pursuer's clips in new orders, a <b>Twin Rend</b> (slash, slash, then the cut) and a
 * <b>Quake Reap</b> (the stomp combo, then the reaping sweep).</li>
 * <li>It fires an <b>eye laser</b> ({@link AlphaLaser}); {@link #getLaser} is what it is doing (0 nothing, 1 charging, 2 firing) for its pose.</li>
 * </ul>
 */
public class AnnihilationAlpha extends AnnihilationPursuerEntity {
    public static final String ID = "annihilation_alpha";
    /** How much faster than a Pursuer its moves run, and how much shorter its rests are. */
    public static final float HASTE = 1F;                               // as a Pursuer's (0.138.0): the pack's stats make it stronger
    private static final EntityDataAccessor<Integer> LASER = SynchedEntityData.defineId(AnnihilationAlpha.class, EntityDataSerializers.INT);
    /** Client: ticks the laser has been in its present state, for the pose. */
    public int laserAge;
    private int seenLaser;
    /** Ticks until it may start one of its own chains again. */
    public int chainCooldown;
    private int owed;

    public AnnihilationAlpha(EntityType<? extends AnnihilationAlpha> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(1, new AlphaChain(this, 7F, 22, 28, 11, new int[]{8, 5}, new int[]{29, 28}));       // Twin Rend: slash, slash, the cut
        goalSelector.addGoal(1, new AlphaChain(this, 7F, 18, 34, 9, new int[]{2}, new int[]{46}));                // Quake Reap: the stomp combo, the reaping sweep
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(LASER, 0);
    }

    public int getLaser() {
        return entityData.get(LASER);
    }

    public void setLaser(int state) {
        entityData.set(LASER, state);
    }

    /** It drops what the Pursuer drops. */
    @Override
    @SuppressWarnings("removal")
    protected ResourceLocation getDefaultLootTable() {
        return new ResourceLocation("legendary_monsters", "entities/annihilation_pursuer");
    }

    @Override
    public void tick() {
        super.tick();
        if (level().isClientSide()) {
            int l = getLaser();
            if (l != seenLaser) {
                seenLaser = l;
                laserAge = 0;
            } else if (l > 0) {
                laserAge++;
            }
            return;
        }
        if (!isAlive() || isSleep() || isNoAi()) return;
        // each tick it is owed (HASTE - 1) more: when a whole one has built up, the rest of the Pursuer's tick is run once more
        owed += Math.round((HASTE - 1F) * 100F);
        if (owed < 100) return;
        owed -= 100;
        if (chainCooldown > 0) chainCooldown--;
        if (teleport_slam_cooldown > 0) teleport_slam_cooldown--;
        if (stomp_combo_cooldown > 0) stomp_combo_cooldown--;
        if (shield_stun_cooldown > 0) shield_stun_cooldown--;
        if (stab_finisher_cooldown > 0) stab_finisher_cooldown--;
        if (buckshot_cooldown > 0) buckshot_cooldown--;
        if (attackCooldown > 0) attackCooldown--;
        if (attackDelayTicks > 0) attackDelayTicks--;
        if (getAttackState() > 0) {
            attackTicks++;
            UpdateWithAttack();
            goalSelector.tick();
        }
    }
}
