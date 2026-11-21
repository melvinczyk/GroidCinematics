package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Labyrinth's score and air, client side. Three loops cut from one piece (tools/make_dread_music.py) are always playing, silent or not, and their volumes slide toward the
 * level the server sends: 0 the hunters roam (calm), 1 one is searching or near (tense), 2 one is locked on (intense), so the music blends rather than switches. Minecraft's own
 * music is silenced in the memory dimension. The fog closes in as the dread rises.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DreadMusic {
    private static final String[] NAMES = {"dread.calm", "dread.tense", "dread.intense"};
    private static final float[][] MIX = {{0.65F, 0F, 0F}, {0.28F, 0.7F, 0F}, {0F, 0.22F, 1F}};      // volume of each loop at each level
    private static final Layer[] LAYERS = new Layer[3];
    private static int level;
    private static float fog;                                                                          // 0 calm .. 1 locked on, smoothed

    private DreadMusic() {}

    private static long lastDread = -1;                                                                // game time of the Labyrinth's last word

    /** The Labyrinth speaks every few seconds; only then is the memory dreadful (a trial or a delve is not). */
    public static void set(int l) {
        level = Mth.clamp(l, 0, 2);
        var mc = Minecraft.getInstance();
        if (mc.level != null) lastDread = mc.level.getGameTime();
    }

    private static final net.minecraft.resources.ResourceLocation MEMORY = GroidCinematics.id("memory");

    private static boolean inMemory() {
        var mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension().location().equals(MEMORY);
    }

    /** In the Labyrinth: the memory dimension with the hunters' score still coming. */
    private static boolean inside() {
        if (!inMemory()) {
            lastDread = -1;
            return false;
        }
        return lastDread >= 0 && Minecraft.getInstance().level.getGameTime() - lastDread < 260;
    }

    /** One loop: always running while we are inside, its volume eased toward {@code goal}: up fast when it is the danger, down slowly. */
    private static final class Layer extends AbstractTickableSoundInstance {
        float goal;
        boolean over;

        Layer(String name) {
            super(SoundEvent.createVariableRangeEvent(GroidCinematics.id(name)), SoundSource.AMBIENT, RandomSource.create());
            looping = true;
            delay = 0;
            volume = 0.001F;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            if (over) {
                stop();
                return;
            }
            volume = Mth.clamp(goal > volume ? Math.min(goal, volume + 0.03F) : Math.max(goal, volume - 0.012F), 0.001F, 1F);
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        boolean in = inside();
        if (inMemory()) mc.getMusicManager().stopPlaying();                                   // none of Minecraft's own music in any memory
        for (int i = 0; i < 3; i++) {
            if (in && (LAYERS[i] == null || LAYERS[i].isStopped())) {
                LAYERS[i] = new Layer(NAMES[i]);
                mc.getSoundManager().play(LAYERS[i]);
            }
            if (LAYERS[i] == null) continue;
            if (!in) {
                LAYERS[i].over = true;
                LAYERS[i] = null;
            } else LAYERS[i].goal = MIX[level][i];
        }
        if (!in) level = 0;
        fog += ((level == 2 ? 1F : level == 1 ? 0.45F : 0F) - fog) * 0.04F;
    }

    /** Minecraft's own music does not start in the memory dimension. */
    @SubscribeEvent
    public static void silence(PlaySoundEvent e) {
        if (e.getSound() != null && e.getSound().getSource() == SoundSource.MUSIC && inMemory() && !HallClient.ours(e.getSound())) e.setSound(null);
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        if (!inside()) return;
        e.setRed(0.015F + 0.02F * fog);
        e.setGreen(0.017F);
        e.setBlue(0.016F);
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        if (!inside() || e.getCamera().getFluidInCamera() != FogType.NONE) return;
        e.setNearPlaneDistance(0F);
        e.setFarPlaneDistance(Mth.lerp(fog, 7F, 5.5F));
        e.setFogShape(com.mojang.blaze3d.shaders.FogShape.SPHERE);
        e.setCanceled(true);
    }

    /** No vignette in the dark: the fog is the only edge. */
    @SubscribeEvent
    public static void noVignette(net.minecraftforge.client.event.RenderGuiOverlayEvent.Pre e) {
        if (e.getOverlay().id().equals(net.minecraftforge.client.gui.overlay.VanillaGuiOverlay.VIGNETTE.id()) && inside()) e.setCanceled(true);
    }
}
