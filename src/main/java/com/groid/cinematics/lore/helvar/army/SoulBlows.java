package com.groid.cinematics.lore.helvar.army;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * <b>Soul-sucking blows.</b> A mob of his marked {@link #TAG} (the Charred knights, the Mutant Soul Skeleton's bolts, the Mutant Soul
 * Knight's blades) does not wound: whatever it strikes is hurt by the same damage as magic that bypasses armour, a stream of souls runs
 * from the victim into it, and it heals on part of what it takes. Applies to what it fires as well as what it swings.
 */
public final class SoulBlows {
    public static final String TAG = "GroidSoulSucker";

    private SoulBlows() {}

    public static <T extends Mob> T mark(T m) {
        m.getPersistentData().putBoolean(TAG, true);
        return m;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void blow(LivingAttackEvent e) {
        if (!(e.getSource().getEntity() instanceof Mob knight) || !knight.getPersistentData().getBoolean(TAG) || e.getSource().is(DamageTypes.INDIRECT_MAGIC)
                || e.getSource().is(DamageTypes.MAGIC) || Aggro.hosts(e.getEntity())) return;
        if (!(knight.level() instanceof ServerLevel level) || e.getAmount() <= 0 || e.getEntity() == knight) return;
        e.setCanceled(true);
        LivingEntity v = e.getEntity();
        v.invulnerableTime = 0;
        if (v.hurt(knight.damageSources().indirectMagic(knight, knight), e.getAmount())) {
            knight.heal(e.getAmount() * 0.5F);
            if (v instanceof Player) {
                SoulFx.stream(level, v, knight, 14);
                level.playSound(null, v.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.4F, 0.5F);
            }
        }
    }
}
