package com.groid.cinematics.dragon;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * The Ender Dragon remade (config {@code minecraft.dragon}). The real vanilla dragon stays (the End's fight, portal, egg, Better End
 * Island's summoning and the Obliterator waking at its death all keep working); it is drawn as the bbv dragon and flown by
 * {@link DragonBrain}. Docs: {@code docs/bosses/DRAGON.md}.
 */
public final class GroidDragon {
    private GroidDragon() {}

    public static void init(IEventBus modBus) {
        DragonPhase.register();
        com.groid.cinematics.core.command.CineCommand.branch(DragonCommands::command);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onJoin);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onLeave);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onTick);
        MinecraftForge.EVENT_BUS.addListener(GroidDragon::onTrack);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, GroidDragon::onDeath);   // a death that holds
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, GroidDragon::onSwing);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGHEST, GroidDragon::onShot);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, GroidDragon::onSwingRefused);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.groid.cinematics.dragon.client.DragonClient.init(modBus));
    }

    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getEntity() instanceof EnderDragon d && e.getLevel() instanceof ServerLevel level && level.dimension() == Level.END && DragonBrain.enabled()) {
            boolean fresh = !e.loadedFromDisk();
            level.getServer().execute(() -> {
                if (d.isAlive() && d.level() == level) DragonBrain.adopt(d, level, fresh);
            });
        }
    }

    private static void onLeave(EntityLeaveLevelEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !e.getLevel().isClientSide()) DragonBrain.forget(d);
    }

    /** Before the dragon's own tick: keep it in our phase (the game puts a dragon struck hard on the ground back in the air its own way). */
    private static void onTick(LivingEvent.LivingTickEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !d.level().isClientSide) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) b.watch();
        }
    }

    private static void onTrack(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof EnderDragon d && e.getEntity() instanceof ServerPlayer p) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) DragonNet.anim(p, d, b.grounded, b.eyes);
        }
    }

    /**
     * A player's blow or shot is about to land on an end crystal while one of our dragons fights there: whatever warded it (the game's own
     * respawn, another mod), it can be broken. In the first fights the crystals could not all be broken, and the dragon never came down.
     */
    private static void onSwing(AttackEntityEvent e) {
        if (e.getTarget() instanceof EndCrystal c) open(c, "struck");
    }

    private static void onShot(ProjectileImpactEvent e) {
        if (e.getRayTraceResult() instanceof EntityHitResult r && r.getEntity() instanceof EndCrystal c) open(c, "shot");
    }

    /** Another mod cancelled a player's blow on one of the fight's crystals: it breaks all the same. */
    private static void onSwingRefused(AttackEntityEvent e) {
        if (!e.isCanceled() || !(e.getTarget() instanceof EndCrystal c) || !(e.getEntity() instanceof ServerPlayer p) || fight(c) == null) return;
        GroidCinematics.LOG.warn("[dragon] {}'s blow on the crystal at {} was cancelled by another mod; breaking it anyway", p.getGameProfile().getName(), c.blockPosition().toShortString());
        c.hurt(p.damageSources().playerAttack(p), 1);
    }

    private static void open(EndCrystal c, String how) {
        if (!c.isInvulnerable() || fight(c) == null) return;
        GroidCinematics.LOG.warn("[dragon] the crystal at {} was invulnerable when {}; opening it", c.blockPosition().toShortString(), how);
        c.setInvulnerable(false);
    }

    /** The dragon fighting near this crystal, if any. */
    @org.jetbrains.annotations.Nullable
    private static DragonBrain fight(Entity c) {
        if (!(c.level() instanceof ServerLevel level) || level.dimension() != Level.END) return null;
        for (DragonBrain b : DragonBrain.in(level)) if (b.stage == DragonBrain.Stage.FIGHT && c.position().distanceToSqr(b.home) < 200 * 200) return b;
        return null;
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof EnderDragon d && !d.level().isClientSide) {
            DragonBrain b = DragonBrain.of(d);
            if (b != null) b.crystals.release();
        }
    }
}
