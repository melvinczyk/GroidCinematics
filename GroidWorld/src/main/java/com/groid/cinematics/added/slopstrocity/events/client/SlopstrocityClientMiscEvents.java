package com.groid.cinematics.added.slopstrocity.events.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableBoss;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectObjectImmutablePair;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.ViewportEvent;
import org.apache.commons.lang3.tuple.Triple;
import org.jetbrains.annotations.Nullable;

public class SlopstrocityClientMiscEvents {
    private static final String BOSSBAR_TEXTURE_DIR = "textures/slopstrocity/gui/bossbar/";
    private static final String BOSSBAR_OVERLAY_TEXTURE_SUFFIX = "/overlay.png";
    private static final String BOSSBAR_SHELL_TEXTURE_SUFFIX = "/shell.png";
    private static final String BOSSBAR_FILLING_TEXTURE_SUFFIX = "/filling.png";
    private static final int BOSSBAR_WIDTH = 200;
    private static final int BOSSBAR_HEIGHT = 64;
    private static final int BOSSBAR_FRAME_TOP = 2;
    private static final int BOSSBAR_DRAWN_HEIGHT = 62;
    private static final int BOSSBAR_FILL_START = 13;
    private static final int BOSSBAR_FILL_END = 190;
    private static final int BOSSBAR_VERTICAL_SPACING = -30;
    private static final int BOSSBAR_VERTICAL_SIZE = 32;
    private static final Object2ObjectOpenHashMap<ResourceLocation, Triple<ResourceLocation, ResourceLocation, ResourceLocation>> MAPPED_BOSSBAR_CACHE = new Object2ObjectOpenHashMap();

    @SubscribeEvent
    public static void onComputeCameraAnglesEvent(ViewportEvent.ComputeCameraAngles event) {
        if (ScreenShakeEffect.getEnqueuedShakes().isEmpty()) {
            return;
        }
        Camera mainCam = event.getCamera();
        ScreenShakeEffect.getEnqueuedShakes().removeIf(shake -> shake == null || shake.data().getDuration() <= 0.0f);
        for (ScreenShakeEffect shake2 : ScreenShakeEffect.getEnqueuedShakes()) {
            if (shake2 == null || !(shake2.data().getDuration() > 0.0f) || Minecraft.getInstance().isPaused()) continue;
            shake2.data().setDuration(shake2.data().getDuration() - 1.0f);
            if (!(mainCam.getEntity().distanceToSqr(Vec3.atCenterOf((Vec3i)shake2.data().getOriginPos())) <= Math.pow(shake2.data().getRange(), 2.0))) continue;
            float delta = Minecraft.getInstance().getDeltaFrameTime();   // GROID: 1.21's DeltaTracker#getGameTimeDeltaTicks
            float ticksExistedDelta = (float)mainCam.getEntity().tickCount + delta;
            double distance = mainCam.getEntity().getEyePosition().distanceTo(Vec3.atCenterOf((Vec3i)shake2.data().getOriginPos()));
            float distanceScale = Math.max(0.0f, 1.0f - (float)(distance / shake2.data().getRange()));
            float finalAmp = (float)((double)(shake2.data().getMagnitude() * (shake2.data().getDuration() / (shake2.data().getFadeOut() == 0.0f ? 1.0f : shake2.data().getFadeOut()))) * Math.pow(distanceScale, 2.0));
            event.setYaw((float)((double)event.getYaw() + (double)finalAmp * Math.cos(ticksExistedDelta * 5.0f + 1.0f) * 25.0));
            event.setPitch((float)((double)event.getPitch() + (double)finalAmp * Math.cos(ticksExistedDelta * 3.0f + 2.0f) * 25.0));
            event.setRoll((float)((double)event.getRoll() + (double)finalAmp * Math.cos(ticksExistedDelta * 4.0f) * 25.0));
        }
    }

    @SubscribeEvent
    public static void onRegisterClientReloadListenersEvent(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((PreparableReloadListener)((ResourceManagerReloadListener)resourceManager -> MAPPED_BOSSBAR_CACHE.clear()));
    }

    /** GROID: ClientLevel#getEntities is protected on 1.20.1 (his access transformer opened it); reached under its SRG name. */
    private static final java.lang.reflect.Method GET_ENTITIES = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findMethod(ClientLevel.class, "m_142646_");

    private static net.minecraft.world.level.entity.LevelEntityGetter<Entity> entities(ClientLevel level) {
        try {
            return (net.minecraft.world.level.entity.LevelEntityGetter<Entity>)GET_ENTITIES.invoke(level);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @SubscribeEvent
    public static void onRenderBossBarEvent(CustomizeGuiOverlayEvent.BossEventProgress event) {
        AnimatableBoss trackedAnimatableBoss;
        ObjectObjectImmutablePair curEntry;
        if (event.isCanceled()) {
            return;
        }
        Minecraft curMCInstance = Minecraft.getInstance();
        ClientLevel curLevel = curMCInstance.level;
        if (curLevel == null) {
            return;
        }
        LerpingBossEvent curTrackedBossEvent = event.getBossEvent();
        Entity trackedBossOwner = (Entity)entities(curLevel).get(curTrackedBossEvent.getId());
        if (trackedBossOwner == null) {
            return;
        }
        if (trackedBossOwner instanceof AnimatableBoss && (curEntry = (ObjectObjectImmutablePair)(trackedAnimatableBoss = (AnimatableBoss)trackedBossOwner).getTextureCache().object2ObjectEntrySet().stream().filter(entry -> ((Predicate)entry.getValue()).test(trackedAnimatableBoss)).map(Map.Entry::getKey).findFirst().orElse(null)) != null) {
            ((BiConsumer)curEntry.right()).accept((Triple)curEntry.left(), event);
            event.setCanceled(true);
            return;
        }
        Triple barTexture = (Triple)MAPPED_BOSSBAR_CACHE.computeIfAbsent(BuiltInRegistries.ENTITY_TYPE.getKey(trackedBossOwner.getType()), SlopstrocityClientMiscEvents::resolveBossBarTextures);
        if (barTexture.getMiddle() == null && barTexture.getRight() == null) {
            return;
        }
        SlopstrocityClientMiscEvents.renderBossBar((Triple<ResourceLocation, ResourceLocation, ResourceLocation>)barTexture, event);
    }

    private static void renderBossBar(Triple<ResourceLocation, ResourceLocation, ResourceLocation> barTexture, CustomizeGuiOverlayEvent.BossEventProgress event) {
        ResourceLocation overlayTexture = (ResourceLocation)barTexture.getLeft();
        ResourceLocation shellTexture = (ResourceLocation)barTexture.getMiddle();
        ResourceLocation fillingTexture = (ResourceLocation)barTexture.getRight();
        GuiGraphics guiGraphics = event.getGuiGraphics();
        float progress = Mth.clamp((float)event.getBossEvent().getProgress(), (float)0.0f, (float)1.0f);
        int barX = guiGraphics.guiWidth() / 2 - 100;
        int barY = event.getY() - 10;
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        if (fillingTexture != null && progress > 0.0f) {
            int fillWidth = Math.round(13.0f + progress * 177.0f);
            guiGraphics.blit(fillingTexture, barX, barY, 0.0f, 2.0f, fillWidth, 62, 200, 64);
        }
        if (shellTexture != null) {
            guiGraphics.blit(shellTexture, barX, barY, 0.0f, 2.0f, 200, 62, 200, 64);
        }
        if (overlayTexture != null) {
            guiGraphics.blit(overlayTexture, barX, barY, 0.0f, 2.0f, 200, 62, 200, 64);
        }
        RenderSystem.disableBlend();
        Minecraft curMCInstance = Minecraft.getInstance();
        Component barDisplayName = event.getBossEvent().getName();
        event.setIncrement(32);
        event.setCanceled(true);
    }

    private static Triple<ResourceLocation, ResourceLocation, ResourceLocation> resolveBossBarTextures(ResourceLocation entityTypeId) {
        ResourceLocation barDirectory = entityTypeId.withPrefix(BOSSBAR_TEXTURE_DIR);
        return Triple.of(SlopstrocityClientMiscEvents.resolveBossBarTexture(barDirectory.withSuffix(BOSSBAR_OVERLAY_TEXTURE_SUFFIX)), SlopstrocityClientMiscEvents.resolveBossBarTexture(barDirectory.withSuffix(BOSSBAR_SHELL_TEXTURE_SUFFIX)), SlopstrocityClientMiscEvents.resolveBossBarTexture(barDirectory.withSuffix(BOSSBAR_FILLING_TEXTURE_SUFFIX)));
    }

    @Nullable
    private static ResourceLocation resolveBossBarTexture(ResourceLocation candidate) {
        return Minecraft.getInstance().getResourceManager().getResource(candidate).isPresent() ? candidate : null;
    }
}

