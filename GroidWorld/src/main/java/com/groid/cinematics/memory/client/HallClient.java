package com.groid.cinematics.memory.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Memory Hall, client side (docs/delve/MEMORY_HALL.md): golden hour. The memory dimension stays night (the Delve and the Labyrinth want it), but inside
 * the hall's box the sky is a low warm sun with long streaks of cloud, the light is day's and warm, the fog a golden haze, and the owner's Firelink Shrine
 * plays (tools/make_hall_music.py: one seamless cycle), fading in and out at the box's edge.
 */
public final class HallClient {
    private static final ResourceLocation MEMORY = GroidCinematics.id("memory");
    private static final ResourceLocation SUN = new ResourceLocation("textures/environment/sun.png");
    /** The hall's box (memory/Hall.ORIGIN and its structure's size, and a hundred blocks round; the run plots are far off). */
    private static final int X0 = -160, X1 = 160, Z0 = 4500, Z1 = 4860, Y0 = 0, Y1 = 256;   // the hall and the air round it: its golden hour seen from anywhere near
    /** The sun: low in the west, seven degrees up. */
    private static final float SUN_AZ = (float) Math.toRadians(250), SUN_EL = (float) Math.toRadians(7);

    private static float glow;              // 0 outside .. 1 inside, eased: the light and the fog slide rather than snap
    private static float pale;              // 0 .. 1 in a fight with "mood": "pale" (the daylight effect at amplifier 1): a pale night, cold and close
    private static float haze;              // 0 .. 1 in a flat world memory (daylight amplifier 2): the far edge dissolves into the golden haze
    private static float ash;               // 0 .. 1 in the hall itself (not a fight): Firelink's dusk, ash and candlelight over the golden hour
    private static float dark;              // 0 .. 1 while a portal stands open in the hall: everything goes black but the portal (eased)
    private static Song song;
    private static long songAt = -1, songEnd;   // the next start, and when the playing one begins to fade (the song comes and goes: 0.245.0)
    private static long clock;
    private static final float SONG_VOLUME = 0.3F;

    private HallClient() {}

    /** In the hall, or in one of its fights fought by day (the server's hidden daylight effect on the player). */
    static boolean lit() {
        var mc = Minecraft.getInstance();
        return inHall() || mc.player != null && mc.level != null && mc.level.dimension().location().equals(MEMORY)
                && mc.player.hasEffect(com.groid.cinematics.memory.MemoryEntities.DAYLIGHT.get());
    }

    static boolean inHall() {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !mc.level.dimension().location().equals(MEMORY)) return false;
        Vec3 p = mc.player.position();
        return p.x >= X0 && p.x <= X1 && p.z >= Z0 && p.z <= Z1 && p.y >= Y0 && p.y <= Y1;
    }

    /** Is this sound the hall's own song (the memory dimension silences every other piece of music)? */
    static boolean ours(SoundInstance s) {
        return s instanceof Song || s instanceof DelveAmbience.Track;
    }

    // ---- the song ----

    private static final class Song extends AbstractTickableSoundInstance {
        float goal;
        boolean over;

        Song() {
            super(SoundEvent.createVariableRangeEvent(GroidCinematics.id("memory.firelink")), SoundSource.MUSIC, RandomSource.create());
            looping = true;
            delay = 0;
            volume = 0.001F;
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
        }

        @Override
        public void tick() {
            if (over && volume <= 0.002F) {
                stop();
                return;
            }
            float g = over ? 0F : goal;
            volume = Mth.clamp(g > volume ? Math.min(g, volume + 0.0012F) : Math.max(g, volume - 0.004F), 0.001F, 1F);   // in over ~15 s, out over ~5 s
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }

    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class Events {
        private Events() {}

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            boolean in = inHall();
            glow += ((lit() ? 1F : 0F) - glow) * 0.08F;
            ash += ((in ? 1F : 0F) - ash) * 0.08F;
            dark += ((in && portalOpen() ? 1F : 0F) - dark) * 0.045F;
            var dl = mc0().player == null ? null : mc0().player.getEffect(com.groid.cinematics.memory.MemoryEntities.DAYLIGHT.get());
            pale += ((!in && dl != null && dl.getAmplifier() == 1 ? 1F : 0F) - pale) * 0.08F;
            haze += ((!in && dl != null && dl.getAmplifier() == 2 ? 1F : 0F) - haze) * 0.08F;
            var mc = Minecraft.getInstance();
            if (in && !mc.isPaused()) cinders(mc);
            clock++;
            if (!in) songAt = -1;
            else if (songAt < 0) songAt = clock + 20 * 20;                                      // a quiet start: the hall first, the song after twenty seconds
            if (in && (song == null || song.isStopped()) && clock >= songAt) {
                song = new Song();
                mc.getSoundManager().play(song);
                songEnd = clock + 20 * 120;                                                     // two minutes, then it fades and the hall is quiet for two to four
            }
            if (song != null) {
                song.goal = SONG_VOLUME;
                if (!in || clock >= songEnd) {
                    if (!song.over && in) songAt = clock + 20 * (120 + new java.util.Random().nextInt(120));
                    song.over = true;
                    if (song.isStopped()) song = null;
                } else song.over = false;
            }
        }

        @SubscribeEvent
        public static void fogColor(ViewportEvent.ComputeFogColor e) {
            if (glow < 0.01F) return;
            float r = Mth.lerp(ash, 0.96F, 0.46F), g = Mth.lerp(ash, 0.76F, 0.44F), b = Mth.lerp(ash, 0.55F, 0.45F);   // the hall: an ash-grey haze
            r = Mth.lerp(pale, r, 0.70F); g = Mth.lerp(pale, g, 0.71F); b = Mth.lerp(pale, b, 0.69F);                     // the pale night: a white-grey fog
            e.setRed(Mth.lerp(glow, e.getRed(), r));
            e.setGreen(Mth.lerp(glow, e.getGreen(), g));
            e.setBlue(Mth.lerp(glow, e.getBlue(), b));
            float k = 1F - 0.985F * dark;                                              // a portal is open: the fog goes black, the portal is the only light
            e.setRed(e.getRed() * k);
            e.setGreen(e.getGreen() * k);
            e.setBlue(e.getBlue() * k);
        }

        @SubscribeEvent
        public static void fog(ViewportEvent.RenderFog e) {
            if (ash < 0.01F && pale < 0.01F && haze < 0.01F && dark < 0.01F || e.getMode() != net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN) return;
            float near = Mth.lerp(ash, Mth.lerp(haze, e.getNearPlaneDistance(), 60F), 18F), far = Mth.lerp(ash, Mth.lerp(haze, e.getFarPlaneDistance(), 200F), 150F);   // the far shrine fades into the haze
            near = Mth.lerp(dark, near, 2F);                                           // a portal is open: black fog closes in, whatever the light does (the portal's pool still reaches the floor)
            far = Mth.lerp(dark, far, 34F);
            e.setNearPlaneDistance(Mth.lerp(pale, near, 2F));                          // the pale night: you see the room, and not much past its middle
            e.setFarPlaneDistance(Mth.lerp(pale, far, 26F));
            e.setCanceled(true);
        }
    }

    /** An open (not closing) portal stands in the client's level. */
    private static boolean portalOpen() {
        var mc = Minecraft.getInstance();
        if (mc.level == null) return false;
        for (var e : mc.level.entitiesForRendering()) if (e instanceof com.groid.cinematics.memory.MemoryPortal p && !p.closing()) return true;
        return false;
    }

    /** What a dark hall leaves of a colour: almost nothing. */
    private static float dim() {
        return 1F - 0.97F * dark;
    }

    private static Minecraft mc0() {
        return Minecraft.getInstance();
    }

    /** Ash drifting down through the hall, and the bonfire's embers rising: client particles only, round the player. */
    private static void cinders(Minecraft mc) {
        var r = mc.level.random;
        Vec3 p = mc.player.position();
        for (int i = 0; i < 3; i++)
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.WHITE_ASH, p.x + (r.nextDouble() - 0.5) * 32, p.y + r.nextDouble() * 14, p.z + (r.nextDouble() - 0.5) * 32, 0, -0.02, 0);
        var f = com.groid.cinematics.memory.Hall.flameClient();
        if (f != null && p.distanceToSqr(Vec3.atCenterOf(f)) < 48 * 48 && r.nextInt(3) == 0) {
            mc.level.addParticle(r.nextInt(6) == 0 ? net.minecraft.core.particles.ParticleTypes.LAVA : net.minecraft.core.particles.ParticleTypes.SMALL_FLAME,
                    f.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.6, f.getY() + 0.6, f.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.5) * 0.02, 0.06 + r.nextDouble() * 0.05, (r.nextDouble() - 0.5) * 0.02);
        }
    }

    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Setup {
        private Setup() {}

        @SubscribeEvent
        public static void effects(RegisterDimensionSpecialEffectsEvent e) {
            e.register(MEMORY, new Sky());
        }
    }

    // ---- the sky and the light ----

    /** The memory dimension's effects: the overworld's everywhere, golden hour in the hall. */
    static final class Sky extends DimensionSpecialEffects {
        Sky() {
            super(192F, true, SkyType.NORMAL, false, false);
        }

        @Override
        public Vec3 getBrightnessDependentFogColor(Vec3 c, float bright) {
            return c.multiply(bright * 0.94F + 0.06F, bright * 0.94F + 0.06F, bright * 0.91F + 0.09F);
        }

        @Override
        public boolean isFoggyAt(int x, int y) {
            return false;
        }

        @Override
        public boolean renderClouds(ClientLevel level, int ticks, float partialTick, PoseStack pose, double x, double y, double z, Matrix4f proj) {
            return lit();                                                                 // the night's grey clouds are not drawn over the hall
        }

        @Override
        public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack pose, Camera camera, Matrix4f proj, boolean foggy, Runnable setupFog) {
            if (!lit()) return false;
            if (pale > 0.5F) return true;                                                // the pale night: no sky, only its fog
            drawSky(pose.last().pose(), (ticks + partialTick) / 20F);
            return true;
        }

        @Override
        public void adjustLightmapColors(ClientLevel level, float partialTicks, float skyDarken, float flicker, float skyLight, int blockX, int skyY, Vector3f c) {
            if (glow < 0.01F) return;
            float b = 0.82F + 0.18F * blockX / 15F;                                       // a fight by day: day's light everywhere, a torch still brighter
            float dr = Math.max(c.x, 1.00F * b), dg = Math.max(c.y, 0.90F * b), db = Math.max(c.z, 0.76F * b);
            // the hall: Firelink at dusk. A cool, dim ashen light that falls off indoors, and the candles and the bonfire carrying the warmth.
            // DS3-dim (2026-11-14, the owner): little ambient where no sky reaches, so the bonfire, the candelabras and Andre's hearth make the pools of light
            // 2026-11-14 (second pass): the stone was lost in black. A cold blue-grey base where no light reaches (the shape of the hall always reads), the
            // sky's pale light under the open roof, and firelight steeper and more saturated, so a candle is a warm pool and the bonfire the brightest thing.
            float sky = skyY / 15F, warm = (float) Math.pow(blockX / 15F, 1.5);
            float amb = 0.10F + 0.40F * (float) Math.pow(sky, 1.6);
            float hr = Math.min(1F, amb * 0.78F + warm * 1.22F), hg = Math.min(1F, amb * 0.86F + warm * 0.74F), hb = Math.min(1F, amb * 1.06F + warm * 0.30F);
            // the pale night: a cold dim grey everywhere, the room's amber and its glow-flowers bright against it
            float pw = (float) Math.pow(blockX / 15F, 0.8);
            float pr = Math.min(1F, 0.20F + pw * 1.10F), pg = Math.min(1F, 0.22F + pw * 0.78F), pb = Math.min(1F, 0.25F + pw * 0.45F);
            float fr = Mth.lerp(pale, Mth.lerp(ash, dr, hr), pr), fg = Mth.lerp(pale, Mth.lerp(ash, dg, hg), pg), fb = Mth.lerp(pale, Mth.lerp(ash, db, hb), pb);
            float k = 1F - 0.955F * dark;                                                 // a portal is open: the hall's light goes out (candles, fire and sky alike)
            c.set(Mth.lerp(glow, c.x, fr) * k, Mth.lerp(glow, c.y, fg) * k, Mth.lerp(glow, c.z, fb) * k);
        }
    }

    /** A direction on the sky: azimuth and elevation (radians), 100 blocks out. */
    private static float[] dir(float az, float el) {
        float r = 100F, h = (float) Math.cos(el);
        return new float[]{(float) Math.cos(az) * h * r, (float) Math.sin(el) * r, (float) Math.sin(az) * h * r};
    }

    /** The sky's colour at elevation {@code el}, {@code toward} 1 facing the sun, 0 away: gold at the sun's horizon, rose opposite, a soft blue above. */
    private static float[] colour(float el, float toward) {
        float[] zen = {0.36F, 0.52F, 0.80F}, mid = {0.70F, 0.74F, 0.86F};
        float[] hor = {Mth.lerp(toward, 0.88F, 1.00F), Mth.lerp(toward, 0.62F, 0.66F), Mth.lerp(toward, 0.62F, 0.34F)};
        float[] low = {0.62F, 0.46F, 0.40F};
        float d = (float) Math.toDegrees(el);
        if (d < 0) return mix(low, hor, Mth.clamp(1 + d / 20F, 0, 1));
        if (d < 18) return mix(hor, mid, d / 18F);
        return mix(mid, zen, Mth.clamp((d - 18) / 60F, 0, 1));
    }

    /** The golden hour turned to Firelink's overcast: most of its colour drained to ash grey in the hall. */
    private static float[] ashen(float[] c) {
        float g = (c[0] + c[1] + c[2]) / 3F * 0.78F;
        float[] m = mix(c, new float[]{g, g * 0.99F, g * 1.03F}, ash * 0.72F);
        float k = dim();                                                                   // a portal is open: the sky goes dark with the rest
        return new float[]{m[0] * k, m[1] * k, m[2] * k};
    }

    private static float[] mix(float[] a, float[] b, float t) {
        return new float[]{Mth.lerp(t, a[0], b[0]), Mth.lerp(t, a[1], b[1]), Mth.lerp(t, a[2], b[2])};
    }

    private static final float[] RINGS = {-60, -20, -6, 0, 3, 7, 12, 18, 28, 42, 60, 78, 90};

    private static void drawSky(Matrix4f m, float time) {
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        int seg = 48;
        for (int r = 0; r + 1 < RINGS.length; r++) {                                       // the dome
            float e0 = (float) Math.toRadians(RINGS[r]), e1 = (float) Math.toRadians(RINGS[r + 1]);
            for (int i = 0; i < seg; i++) {
                float a0 = Mth.TWO_PI * i / seg, a1 = Mth.TWO_PI * (i + 1) / seg;
                quad(bb, m, a0, a1, e0, e1, 1F);
            }
        }
        for (int i = 0; i < 16; i++) {                                                   // long streaks of lit cloud, drifting slowly
            float a = SUN_AZ + (i * 2.39996F) + time * 0.0015F * (i % 2 == 0 ? 1 : -1), w = 0.18F + 0.08F * (i % 3);
            float el = (float) Math.toRadians(2.5F + (i * 37 % 11) * 1.1F), th = (float) Math.toRadians(0.6F + (i % 4) * 0.25F);
            float toward = (float) (0.5 + 0.5 * Math.cos(a - SUN_AZ));
            float[] c = ashen(new float[]{1.0F, Mth.lerp(toward, 0.62F, 0.74F), Mth.lerp(toward, 0.66F, 0.46F)});
            streak(bb, m, a - w, a + w, el, th, c, 0.32F + 0.25F * toward);
        }
        BufferUploader.drawWithShader(bb.end());
        // the sun: a warm disc and a wide halo, added light
        RenderSystem.blendFuncSeparate(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE,
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO);
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SUN);
        float dk = dim();
        RenderSystem.setShaderColor(dk, Mth.lerp(ash, 0.78F, 0.86F) * dk, Mth.lerp(ash, 0.45F, 0.72F) * dk, Mth.lerp(ash, 0.35F, 0.22F));
        billboard(m, 60F);
        RenderSystem.setShaderColor(dk, Mth.lerp(ash, 0.86F, 0.92F) * dk, Mth.lerp(ash, 0.58F, 0.80F) * dk, Mth.lerp(ash, 1F, 0.45F));
        billboard(m, 16F);
        RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
    }

    private static void quad(BufferBuilder bb, Matrix4f m, float a0, float a1, float e0, float e1, float alpha) {
        float[][] p = {dir(a0, e0), dir(a1, e0), dir(a1, e1), dir(a0, e1)};
        float[] el = {e0, e0, e1, e1}, az = {a0, a1, a1, a0};
        for (int k = 0; k < 4; k++) {
            float toward = (float) Math.pow(0.5 + 0.5 * Math.cos(az[k] - SUN_AZ), 3);
            float[] c = ashen(colour(el[k], toward));
            bb.vertex(m, p[k][0], p[k][1], p[k][2]).color(c[0], c[1], c[2], alpha).endVertex();
        }
    }

    /** A thin band of cloud between azimuths {@code a0}..{@code a1}, faded at its ends and edges. */
    private static void streak(BufferBuilder bb, Matrix4f m, float a0, float a1, float el, float th, float[] c, float alpha) {
        int n = 8;
        for (int i = 0; i < n; i++) {
            float t0 = (float) i / n, t1 = (float) (i + 1) / n;
            float s0 = (float) Math.sin(Math.PI * t0) * alpha, s1 = (float) Math.sin(Math.PI * t1) * alpha;
            float b0 = Mth.lerp(t0, a0, a1), b1 = Mth.lerp(t1, a0, a1);
            float[][] p = {dir(b0, el - th), dir(b1, el - th), dir(b1, el + th), dir(b0, el + th)};
            float[] a = {s0 * 0.4F, s1 * 0.4F, s1, s0};
            for (int k = 0; k < 4; k++) bb.vertex(m, p[k][0], p[k][1], p[k][2]).color(c[0], c[1], c[2], a[k]).endVertex();
        }
    }

    /** The sun's texture as a square of half-size {@code r}, facing the camera from the sun's direction. */
    private static void billboard(Matrix4f m, float r) {
        float[] s = dir(SUN_AZ, SUN_EL);
        Vector3f f = new Vector3f(s[0], s[1], s[2]).normalize();
        Vector3f right = new Vector3f(0, 1, 0).cross(f).normalize().mul(r), up = new Vector3f(f).cross(right).normalize().mul(r);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        float[][] corner = {{-1, -1, 0, 0}, {1, -1, 1, 0}, {1, 1, 1, 1}, {-1, 1, 0, 1}};
        for (float[] k : corner)
            bb.vertex(m, s[0] + right.x * k[0] + up.x * k[1], s[1] + right.y * k[0] + up.y * k[1], s[2] + right.z * k[0] + up.z * k[1]).uv(k[2], k[3]).endVertex();
        BufferUploader.drawWithShader(bb.end());
    }
}
