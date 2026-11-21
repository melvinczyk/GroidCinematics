package com.groid.cinematics.added.abyssal.event;

import com.groid.cinematics.added.abyssal.client.AbyssalClientEffects;
import com.groid.cinematics.added.abyssal.client.gui.AbyssalBossHud;
import com.groid.cinematics.added.abyssal.client.renderer.TideSourcerRenderer;
import com.groid.cinematics.added.abyssal.command.TideSourcerCommands;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import com.groid.cinematics.added.abyssal.init.EntityInit;
import com.groid.cinematics.added.abyssal.world.AbyssalRitualSite;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** GROID: his four event holders, registered from {@code AbyssalBoot} (not by annotation, so nothing of his loads without GeckoLib). Commands are {@code /groid abyssal}. */
public class ModEvents {

    public static class ForgeGameEvents {
        @SubscribeEvent
        public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity().level().isClientSide()) {
                return;
            }
            ForgeGameEvents.cleanupTrackedBosses((LivingEntity)event.getEntity());
        }

        @SubscribeEvent
        public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.getEntity().level().isClientSide()) {
                return;
            }
            ForgeGameEvents.cleanupTrackedBosses((LivingEntity)event.getEntity());
        }

        @SubscribeEvent
        public static void onBlockBreak(BlockEvent.BreakEvent event) {
            if (AbyssalRitualSite.isProtected(event.getLevel(), event.getPos())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
            if (AbyssalRitualSite.isProtected(event.getLevel(), event.getPos())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onBlockMultiPlace(BlockEvent.EntityMultiPlaceEvent event) {
            if (event.getReplacedBlockSnapshots().stream().anyMatch(snapshot -> AbyssalRitualSite.isProtected(event.getLevel(), snapshot.getPos()))) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
            event.getAffectedBlocks().removeIf(pos -> AbyssalRitualSite.isProtected((LevelAccessor)event.getLevel(), pos));
        }

        @SubscribeEvent
        public static void onServerStopping(ServerStoppingEvent event) {
            for (ServerLevel level : event.getServer().getAllLevels()) {
                for (TideSourcerEntity boss : TideSourcerEntity.getActiveInstances((Level)level)) {
                    boss.restoreSummoningRitual();
                    boss.interruptEncounter();
                }
            }
        }

        private static void cleanupTrackedBosses(LivingEntity target) {
            MinecraftServer server = target.getServer();
            if (server == null) {
                return;
            }
            for (ServerLevel level : server.getAllLevels()) {
                for (TideSourcerEntity boss : TideSourcerEntity.getActiveInstances((Level)level)) {
                    if (!boss.isTrackingTarget(target)) continue;
                    boss.interruptEncounter();
                }
            }
        }
    }

    public static class ClientForgeEvents {
        @SubscribeEvent
        public static void onBossBarRender(CustomizeGuiOverlayEvent.BossEventProgress event) {
            AbyssalBossHud.render(event);
        }

        @SubscribeEvent
        public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
            AbyssalClientEffects.onCameraAngles(event);
        }
    }

    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer((EntityType)EntityInit.ABYSSAL_CORRUPTER.get(), TideSourcerRenderer::new);
        }
    }

    public static class ModEventBusEvents {
        @SubscribeEvent
        public static void onAttributeCreate(EntityAttributeCreationEvent event) {
            event.put((EntityType)EntityInit.ABYSSAL_CORRUPTER.get(), TideSourcerEntity.createAttributes().build());
        }
    }
}

