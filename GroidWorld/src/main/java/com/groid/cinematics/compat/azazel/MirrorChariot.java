package com.groid.cinematics.compat.azazel;

import com.benji.netherman.entity.AzazelEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * A Mirror Chariot, from the Mask Falls ({@link AzazelWrath#mirrors}): the Chariot's own body and model (the mod's class, its renderer ours,
 * as his), but empty: no mind of its own (the mod's tick, AI and boss bar are not run), moved and made to cast by {@link AzazelWrath}. A
 * blow shatters it (the blow does nothing else); it gathers again a while later. Not saved; never taken for the Chariot by our scenes and
 * fight ({@link #isMirror}).
 */
public class MirrorChariot extends AzazelEntity {
    /** Whose mirror it is. */
    AzazelEntity of;

    public MirrorChariot(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        setNoGravity(true);
        setPersistenceRequired();
    }

    /** Is {@code e} a mirror, not the Chariot? */
    public static boolean isMirror(Object e) {
        return e instanceof MirrorChariot;
    }

    @Override
    public void tick() {
        if (level().isClientSide()) {
            super.tick();
            return;
        }
        // the mod's own state machine is his, not a mirror's; ours moves it
        baseTick();
        if (of == null || !of.isAlive() || of.isRemoved()) discard();
    }

    /** No boss bar of its own. */
    @Override
    public void startSeenByPlayer(ServerPlayer p) {
    }

    /** Struck, it shatters: nothing is hurt. */
    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (level().isClientSide() || isRemoved()) return false;
        if (src.getEntity() == null && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (level() instanceof ServerLevel sl) AzazelWrath.shatter(sl, this);
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
