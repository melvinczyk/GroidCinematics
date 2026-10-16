package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.ClientScenes;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.scene.VoiceBank;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Helvar outside a cutscene: a laugh, a line, and (rarely) his face for a moment, like the Elder Guardian's curse. */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class HelvarClient {
    private static final int FACE_TICKS = 28;
    private static int faceLeft;
    private static int lineIn = -1;
    private static String pendingLine = "";

    private HelvarClient() {}

    public static void speak(String line, String laugh, boolean face) {
        if (ClientScenes.running()) return;
        int wait = 0;
        if (!laugh.isEmpty()) {
            CineSound.bark("helvar", laugh);
            wait = VoiceBank.ticks("helvar", laugh, 36) + 6;
        }
        if (face && CineConfig.HELVAR_FACE.get()) {
            faceLeft = FACE_TICKS;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ELDER_GUARDIAN_CURSE, 0.55F, 0.45F));
        }
        if (wait == 0) CineSound.bark("helvar", line);
        else {
            pendingLine = line;
            lineIn = wait;
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        if (faceLeft > 0) faceLeft--;
        if (lineIn >= 0 && --lineIn < 0) CineSound.bark("helvar", pendingLine);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (faceLeft <= 0 || ClientScenes.running()) return;
        float t = FACE_TICKS - faceLeft + e.getPartialTick();
        float a = t < 4 ? t / 4F : faceLeft < 12 ? Math.max(0, (faceLeft - e.getPartialTick()) / 12F) : 1F;
        GuiGraphics g = e.getGuiGraphics();
        int w = g.guiWidth(), h = g.guiHeight(), cx = w / 2, cy = h / 2;
        g.fill(0, 0, w, h, argb(0.62F * a, 0x02, 0x03, 0x04));
        if (hasHelvarTexture()) {
            helvar(g, w, h, a, t);
            return;
        }
        float u = h / 100F;                       // the helm is drawn in hundredths of the screen's height
        int helm = argb(a, 0x0B, 0x0D, 0x11), edge = argb(a, 0x1B, 0x20, 0x26), slit = argb(a, 0x00, 0x00, 0x00);
        g.fill(cx - (int) (17 * u), cy - (int) (30 * u), cx + (int) (17 * u), cy + (int) (22 * u), edge);
        g.fill(cx - (int) (16 * u), cy - (int) (29 * u), cx + (int) (16 * u), cy + (int) (21 * u), helm);
        g.fill(cx - (int) (11 * u), cy + (int) (21 * u), cx + (int) (11 * u), cy + (int) (34 * u), helm);     // jaw plate
        g.fill(cx - (int) (1.4F * u), cy - (int) (26 * u), cx + (int) (1.4F * u), cy + (int) (14 * u), slit);   // the visor's seam
        g.fill(cx - (int) (13 * u), cy - (int) (9 * u), cx + (int) (13 * u), cy - (int) (5 * u), slit);        // the eye slot
        float flick = 0.85F + 0.15F * (float) Math.sin(t * 1.7F);
        int eye = argb(a * flick, 0xA8, 0xEE, 0xFF), halo = argb(a * 0.22F * flick, 0x6A, 0xD8, 0xFF);
        for (int s = -1; s <= 1; s += 2) {
            int x = cx + (int) (s * 6.5F * u);
            g.fill(x - (int) (3.6F * u), cy - (int) (10.5F * u), x + (int) (3.6F * u), cy - (int) (3.5F * u), halo);
            g.fill(x - (int) (2.2F * u), cy - (int) (8F * u), x + (int) (2.2F * u), cy - (int) (6F * u), eye);
        }
    }

    private static final ResourceLocation KNIGHT = new ResourceLocation("block_factorys_bosses", "textures/entity/knight_boss.png");
    private static final ResourceLocation KNIGHT_GLOW = new ResourceLocation("block_factorys_bosses", "textures/entity/knight_boss_emissive.png");
    private static Boolean haveTexture;

    private static boolean hasHelvarTexture() {
        if (haveTexture == null) haveTexture = Minecraft.getInstance().getResourceManager().getResource(KNIGHT).isPresent();
        return haveTexture;
    }

    /** His own helm, cut from his texture: the dark visor (172,151), the crowned helm over it (40,165), the cold eyes (212,183), each a 14-wide face. */
    private static void helvar(GuiGraphics g, int w, int h, float a, float t) {
        int px = Math.max(1, (int) (h * 0.74F / 26F)), fw = 14 * px, fh = 26 * px, x = (w - fw) / 2, y = (h - fh) / 2 - h / 40;
        float shudder = t < 6 ? (6 - t) * 0.6F : 0;                    // it arrives with a jolt
        x += (int) (Math.sin(t * 9) * shudder);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(0.75F, 0.8F, 0.85F, a);
        g.blit(KNIGHT, x, y + 8 * px, fw, 18 * px, 186F, 165F, 14, 18, 320, 320);        // the face behind the helm
        g.blit(KNIGHT, x, y, fw, fh, 54F, 179F, 14, 26, 320, 320);                       // the helm with its crown
        float flick = 0.8F + 0.2F * (float) Math.sin(t * 1.9F);
        RenderSystem.setShaderColor(0.4F, 0.9F, 1F, a * 0.35F * flick);                  // the glow round his eyes
        g.blit(KNIGHT_GLOW, x - px, y + 15 * px - px, fw + 2 * px, 7 * px + 2 * px, 212F, 183F, 14, 7, 320, 320);
        RenderSystem.setShaderColor(1F, 1F, 1F, a * flick);
        g.blit(KNIGHT_GLOW, x, y + 15 * px, fw, 7 * px, 212F, 183F, 14, 7, 320, 320);   // the eyes
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.disableBlend();
    }

    private static int argb(float a, int r, int gr, int b) {
        return ((int) (Math.min(1F, Math.max(0F, a)) * 255) << 24) | (r << 16) | (gr << 8) | b;
    }
}
