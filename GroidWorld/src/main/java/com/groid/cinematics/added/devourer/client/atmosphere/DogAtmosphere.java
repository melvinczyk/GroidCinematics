package com.groid.cinematics.added.devourer.client.atmosphere;

import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogAtmosphere {
    private static final int SCAN_INTERVAL_TICKS = 20;
    private static final double BOSS_RANGE = 256.0;
    private static final float INTENSITY_STEP = 0.016f;
    private static final float PALETTE_SLEW = 0.11f;
    private static final float SWAP_FLASH_DECAY = 0.94f;
    private static final float[] FOG_PASSIVE = new float[]{0.015f, 0.055f, 0.105f};
    private static final float[] FOG_AGGRESSIVE = new float[]{0.095f, 0.012f, 0.075f};
    private static final float[] FOG_LASER = new float[]{0.04f, 0.008f, 0.08f};
    private static final float[] FOG_TRANSITION = new float[]{0.008f, 0.004f, 0.018f};
    private static final int NEBULA_PASSIVE = 4178687;
    private static final int NEBULA_AGGRESSIVE = 15876052;
    private static final int NEBULA_LASER = 8004320;
    private static final int NEBULA_TRANSITION = 14272767;
    private static final int NEBULA_ENRAGE_TINT = 0xFF2A2A;
    private static final float[] FOG_ENRAGE_TINT = new float[]{0.11f, 0.008f, 0.02f};
    private static final float ENRAGE_SHIFT = 0.45f;
    private static final int NEBULA_P2_TINT = 16725432;
    private static final float P2_NEBULA_SHIFT = 0.45f;
    private static final float[] FOG_P2_TINT = new float[]{0.102f, 0.02f, 0.071f};
    private static final float P2_FOG_SHIFT = 0.55f;
    private static final float P2_FOG_FAR_MULT = 0.85f;
    private static final float FOG_FAR_PASSIVE = 160.0f;
    private static final float FOG_FAR_AGGRESSIVE = 135.0f;
    private static final float FOG_FAR_LASER = 100.0f;
    private static final float FOG_FAR_TRANSITION = 80.0f;
    private static final float FOG_FAR_SLEW = 0.04f;
    @Nullable
    private static DevourerHeadEntity boss;
    @Nullable
    private static CosmicWormRitualEntity ritual;
    private static int scanCooldown;
    private static float intensity;
    private static final float[] fogCurrent;
    private static final float[] nebulaCurrent;
    @Nullable
    private static DevourerPhase lastPhase;
    private static float swapFlash;
    private static float laserBlend;
    private static float fogFarCurrent;
    private static float crackStage;
    private static float crackHole;

    private DogAtmosphere() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        float enrage;
        float p2;
        DevourerPhase phase;
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            boss = null;
            lastPhase = null;
            intensity = 0.0f;
            swapFlash = 0.0f;
            laserBlend = 0.0f;
            fogFarCurrent = 160.0f;
            crackStage = 0.0f;
            crackHole = 0.0f;
            ritual = null;
            return;
        }
        if (boss != null && (boss.isRemoved() || !boss.isAlive())) {
            boss = null;
        }
        if (ritual != null && ritual.isRemoved()) {
            ritual = null;
        }
        if (--scanCooldown <= 0) {
            scanCooldown = 20;
            if (boss == null || ritual == null) {
                for (Entity entity : minecraft.level.entitiesForRendering()) {
                    CosmicWormRitualEntity r;
                    DevourerHeadEntity head;
                    if (boss == null && entity instanceof DevourerHeadEntity && (head = (DevourerHeadEntity)entity).isAlive() && head.getPhase() != DevourerPhase.DEVOUR && (double)head.distanceTo((Entity)minecraft.player) < 256.0) {
                        boss = head;
                        lastPhase = head.getPhase();
                        continue;
                    }
                    if (ritual != null || !(entity instanceof CosmicWormRitualEntity)) continue;
                    ritual = r = (CosmicWormRitualEntity)entity;
                }
            }
        }
        float intensityTarget = boss != null ? 1.0f : (ritual != null ? (float)ritual.getCrackStage() / 5.0f : 0.0f);
        if (intensity < intensityTarget) {
            intensity = Math.min(intensityTarget, intensity + 0.016f);
        } else if (intensity > intensityTarget) {
            intensity = Math.max(intensityTarget, intensity - 0.016f);
        }
        float stageTarget = boss != null ? 5.0f : (ritual != null ? (float)ritual.getCrackStage() : 0.0f);
        float holeTarget = boss != null ? 1.0f : (ritual != null ? ritual.getHoleProgress() : 0.0f);
        crackStage += (stageTarget - crackStage) * 0.08f;
        crackHole += (holeTarget - crackHole) * 0.1f;
        if (boss != null && (phase = boss.getPhase()) != lastPhase) {
            if (lastPhase != null && DogAtmosphere.targetNebula(phase) != DogAtmosphere.targetNebula(lastPhase)) {
                swapFlash = 1.0f;
            }
            lastPhase = phase;
        }
        DevourerPhase active = lastPhase;
        float[] fogTarget = DogAtmosphere.targetFog(active);
        int nebulaTarget = DogAtmosphere.targetNebula(active);
        float f3 = p2 = DogAtmosphere.isPhaseTwo() ? 0.45f : 0.0f;
        if (p2 > 0.0f) {
            nebulaTarget = DogAtmosphere.blendRgb(nebulaTarget, 16725432, p2);
        }
        float f4 = enrage = DogAtmosphere.isEnraged() ? 0.45f : 0.0f;
        if (enrage > 0.0f) {
            nebulaTarget = DogAtmosphere.blendRgb(nebulaTarget, 0xFF2A2A, enrage);
        }
        for (int c = 0; c < 3; ++c) {
            float fogChannel = fogTarget[c];
            if (p2 > 0.0f) {
                fogChannel = Mth.lerp((float)0.55f, (float)fogChannel, (float)FOG_P2_TINT[c]);
            }
            fogChannel = Mth.lerp((float)enrage, (float)fogChannel, (float)FOG_ENRAGE_TINT[c]);
            int n = c;
            fogCurrent[n] = fogCurrent[n] + (fogChannel - fogCurrent[c]) * 0.11f;
            int channel = nebulaTarget >> 16 - c * 8 & 0xFF;
            int n2 = c;
            nebulaCurrent[n2] = nebulaCurrent[n2] + ((float)channel - nebulaCurrent[c]) * 0.11f;
        }
        swapFlash *= 0.94f;
        float laserTarget = active == DevourerPhase.LASER && boss != null ? 1.0f : 0.0f;
        laserBlend += (laserTarget - laserBlend) * 0.08f;
        fogFarCurrent += (DogAtmosphere.targetFogFar(active) - fogFarCurrent) * 0.04f;
    }

    private static float targetFogFar(@Nullable DevourerPhase phase) {
        float far;
        if (phase == null) {
            far = 160.0f;
        } else {
            switch (phase) {
                case AGGRESSIVE: 
                case MAELSTROM: {
                    far = 135.0f;
                    break;
                }
                case LASER: {
                    far = 100.0f;
                    break;
                }
                case TRANSITION: 
                case DYING: {
                    far = 80.0f;
                    break;
                }
                default: {
                    far = 160.0f;
                }
            }
        }
        if (DogAtmosphere.isPhaseTwo()) {
            far *= 0.85f;
        }
        return DogAtmosphere.isEnraged() ? far - 15.0f : far;
    }

    private static float[] targetFog(@Nullable DevourerPhase phase) {
        if (phase == null) {
            return FOG_PASSIVE;
        }
        return switch (phase) {
            case AGGRESSIVE, MAELSTROM -> FOG_AGGRESSIVE;
            case LASER -> FOG_LASER;
            case TRANSITION, DYING -> FOG_TRANSITION;
            default -> FOG_PASSIVE;
        };
    }

    private static int targetNebula(@Nullable DevourerPhase phase) {
        if (phase == null) {
            return 4178687;
        }
        return switch (phase) {
            case AGGRESSIVE, MAELSTROM -> 15876052;
            case LASER -> 8004320;
            case TRANSITION, DYING -> 14272767;
            default -> 4178687;
        };
    }

    public static float getIntensity() {
        return intensity;
    }

    public static float getCrackStage() {
        return crackStage;
    }

    public static float getCrackHole() {
        return crackHole;
    }

    public static float getSwapFlash() {
        return swapFlash;
    }

    public static int getNebulaColor() {
        int rgb = (int)nebulaCurrent[0] << 16 | (int)nebulaCurrent[1] << 8 | (int)nebulaCurrent[2];
        return DogAtmosphere.blendRgb(rgb, 0xFFFFFF, swapFlash * 0.6f);
    }

    public static boolean isLaserPhase() {
        return boss != null && boss.getPhase() == DevourerPhase.LASER;
    }

    public static float getLaserBlend() {
        return laserBlend;
    }

    public static boolean isEnraged() {
        return boss != null && boss.isEnraged();
    }

    public static boolean isPhaseTwo() {
        return boss != null && boss.isPhaseTwo();
    }

    @Nullable
    public static DevourerHeadEntity trackedBoss() {
        return boss;
    }

    public static float getBossHealthFraction() {
        if (boss == null || boss.getMaxHealth() <= 0.0f) {
            return 1.0f;
        }
        return Mth.clamp((float)(boss.getHealth() / boss.getMaxHealth()), (float)0.0f, (float)1.0f);
    }

    @SubscribeEvent
    public static void onComputeFogColor(ViewportEvent.ComputeFogColor event) {
        if (intensity <= 0.0f) {
            return;
        }
        float r = fogCurrent[0];
        float g = fogCurrent[1];
        float b = fogCurrent[2];
        float lift = swapFlash * 0.35f;
        event.setRed(Mth.lerp((float)intensity, (float)event.getRed(), (float)Math.min(1.0f, r + lift)));
        event.setGreen(Mth.lerp((float)intensity, (float)event.getGreen(), (float)Math.min(1.0f, g + lift)));
        event.setBlue(Mth.lerp((float)intensity, (float)event.getBlue(), (float)Math.min(1.0f, b + lift)));
    }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (intensity <= 0.0f || event.getType() != FogType.NONE) {
            return;
        }
        float far = Math.min(event.getFarPlaneDistance(), Mth.lerp((float)intensity, (float)event.getFarPlaneDistance(), (float)fogFarCurrent));
        float near = Math.min(event.getNearPlaneDistance(), far * 0.35f);
        event.setFarPlaneDistance(far);
        event.setNearPlaneDistance(near);
        event.setCanceled(true);
    }

    public static int blendRgb(int from, int to, float factor) {
        float f = Mth.clamp((float)factor, (float)0.0f, (float)1.0f);
        int r = (int)Mth.lerp((float)f, (float)(from >> 16 & 0xFF), (float)(to >> 16 & 0xFF));
        int g = (int)Mth.lerp((float)f, (float)(from >> 8 & 0xFF), (float)(to >> 8 & 0xFF));
        int b = (int)Mth.lerp((float)f, (float)(from & 0xFF), (float)(to & 0xFF));
        return r << 16 | g << 8 | b;
    }

    static {
        scanCooldown = 0;
        intensity = 0.0f;
        fogCurrent = new float[]{FOG_PASSIVE[0], FOG_PASSIVE[1], FOG_PASSIVE[2]};
        nebulaCurrent = new float[]{63.0f, 194.0f, 255.0f};
        lastPhase = null;
        swapFlash = 0.0f;
        laserBlend = 0.0f;
        fogFarCurrent = 160.0f;
        crackStage = 0.0f;
        crackHole = 0.0f;
    }
}

