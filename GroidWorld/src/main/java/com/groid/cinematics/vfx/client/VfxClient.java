package com.groid.cinematics.vfx.client;

import com.groid.cine.fx.CineRenderTypes;
import com.groid.cinematics.vfx.Vfx;
import com.groid.cinematics.vfx.VfxDef;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Vector3f;

/**
 * GROID: the effect library's client (docs/VFX.md): reads every {@code assets/groidcinematics/vfx/**.json} on resource reload (F3+T reloads edited
 * effects without a restart), plays what the server sends, steps every effect at 20 a second and draws them between ticks, grouped by texture and
 * blend into one draw call each (blended layers first, then added light).
 * <ul>
 * <li>Budget: {@link #MAX_LIVE} particles in all; past it, births are skipped. The game's particle setting scales counts (decreased: half,
 * minimal: a quarter); effects far from the camera emit less, and past {@link #FAR} not at all (meshes still draw).</li>
 * <li>An unknown effect id is logged once and ignored.</li>
 * </ul>
 */
public final class VfxClient {
    static final int MAX_LIVE = 6000;
    static final float FADE = 6F;
    static final double FAR = 112, NEAR = 48;
    static int live;

    private static final Map<String, VfxDef> DEFS = new HashMap<>();
    private static final Map<String, Integer> FRAMES = new HashMap<>();
    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private static final List<VfxInstance> ALL = new ArrayList<>();
    private static final java.util.Set<String> WARNED = new java.util.HashSet<>();
    private static ClientLevel lastLevel;

    private VfxClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(VfxClient::reloaders);
        MinecraftForge.EVENT_BUS.addListener(VfxClient::tick);
        MinecraftForge.EVENT_BUS.addListener(VfxClient::render);
    }

    private static void reloaders(RegisterClientReloadListenersEvent e) {
        e.registerReloadListener((ResourceManagerReloadListener) VfxClient::load);
    }

    private static void load(ResourceManager rm) {
        DEFS.clear();
        FRAMES.clear();
        WARNED.clear();
        rm.getResource(new ResourceLocation("groidcinematics", "vfx/_sprites.json")).ifPresent(r -> {
            try (var in = new InputStreamReader(r.open(), StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                o.entrySet().forEach(en -> FRAMES.put(en.getKey(), en.getValue().getAsInt()));
            } catch (Exception ex) {
                com.groid.cinematics.GroidCinematics.LOG.error("[vfx] sprites manifest", ex);
            }
        });
        rm.listResources("vfx", p -> p.getNamespace().equals("groidcinematics") && p.getPath().endsWith(".json") && !p.getPath().contains("/_")).forEach((loc, res) -> {
            String id = loc.getPath().substring("vfx/".length(), loc.getPath().length() - ".json".length());
            try (var in = res.open()) {
                DEFS.put(id, VfxDef.parse(id, new String(in.readAllBytes(), StandardCharsets.UTF_8)));
            } catch (Exception ex) {
                com.groid.cinematics.GroidCinematics.LOG.error("[vfx] {}: {}", id, ex.getMessage());
            }
        });
        com.groid.cinematics.GroidCinematics.LOG.info("[vfx] {} effects, {} sprites", DEFS.size(), FRAMES.size());
    }

    public static boolean has(String id) {
        return DEFS.containsKey(id);
    }

    public static void play(Vfx.Msg m) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        VfxDef def = DEFS.get(m.id);
        if (def == null) {
            if (WARNED.add(m.id)) com.groid.cinematics.GroidCinematics.LOG.warn("[vfx] no effect '{}'", m.id);
            return;
        }
        ALL.add(new VfxInstance(def, mc.level, m));
    }

    public static void stop(int handle) {
        for (VfxInstance in : ALL) if (in.handle == handle && !in.stopped) in.stop();
    }

    private static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != lastLevel) {
            for (VfxInstance in : ALL) for (VfxEmitter em : in.emitters) if (em != null) em.clear();
            ALL.clear();
            live = 0;
            lastLevel = mc.level;
        }
        if (mc.level == null || mc.isPaused() || ALL.isEmpty()) return;
        float setting = mc.options.particles().get() == ParticleStatus.ALL ? 1F : mc.options.particles().get() == ParticleStatus.DECREASED ? 0.5F : 0.25F;
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        for (int i = 0; i < ALL.size(); ) {
            VfxInstance in = ALL.get(i);
            double d = Math.sqrt(cam.distanceToSqr(in.bx + in.cx, in.by + in.cy, in.bz + in.cz));
            float lod = d > FAR ? 0F : d > NEAR ? (float) (1 - (d - NEAR) / (FAR - NEAR) * 0.7) : 1F;
            if (in.tick(lod * setting)) i++;
            else {
                for (VfxEmitter em : in.emitters) if (em != null) em.clear();
                ALL.set(i, ALL.get(ALL.size() - 1));
                ALL.remove(ALL.size() - 1);
            }
        }
    }

    // ---- drawing ----------------------------------------------------------------------------------------------------------------------

    /** One draw call per texture and blend: what goes in it this frame. */
    private static final class Bucket {
        final RenderType type;
        final String tex;
        final List<VfxInstance> in = new ArrayList<>();
        final List<Integer> layer = new ArrayList<>();

        Bucket(RenderType type, String tex) {
            this.type = type;
            this.tex = tex;
        }
    }

    private static final Map<RenderType, Bucket> ADD = new IdentityHashMap<>(), ALPHA = new IdentityHashMap<>();

    static ResourceLocation tex(String name) {
        return TEX.computeIfAbsent(name, n -> new ResourceLocation("groidcinematics", "textures/vfx/" + n + ".png"));
    }

    static int frames(VfxDef.Layer l) {
        return l.frames > 0 ? l.frames : FRAMES.getOrDefault(l.tex, 1);
    }

    private static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || ALL.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        float pt = e.getPartialTick();
        Camera camera = e.getCamera();
        Vec3 cam = camera.getPosition();
        Vector3f left = camera.getLeftVector(), up = camera.getUpVector();
        VfxDraw.lx = left.x();
        VfxDraw.ly = left.y();
        VfxDraw.lz = left.z();
        VfxDraw.upx = up.x();
        VfxDraw.upy = up.y();
        VfxDraw.upz = up.z();
        for (Bucket b : ADD.values()) clear(b);
        for (Bucket b : ALPHA.values()) clear(b);
        for (VfxInstance in : ALL) {
            VfxDef.Layer[] ls = in.def.layers;
            for (int i = 0; i < ls.length; i++) {
                VfxDef.Layer l = ls[i];
                if (in.emitters[i] != null ? in.emitters[i].count == 0 : !meshLive(in, l, pt)) continue;
                boolean add = l.blend == VfxDef.Blend.ADD;
                ResourceLocation t = tex(l.tex);
                RenderType rt = add ? CineRenderTypes.additive(t) : CineRenderTypes.plain(t);
                Bucket b = (add ? ADD : ALPHA).computeIfAbsent(rt, k -> new Bucket(k, l.tex));
                b.in.add(in);
                b.layer.add(i);
            }
        }
        PoseStack pose = e.getPoseStack();
        VfxDraw.mat = pose.last().pose();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        draw(ALPHA, buf, cam, pt);
        draw(ADD, buf, cam, pt);
    }

    private static void clear(Bucket b) {
        b.in.clear();
        b.layer.clear();
    }

    private static boolean meshLive(VfxInstance in, VfxDef.Layer l, float pt) {
        float t = in.age - 1 + pt - l.delay;
        return t >= 0 && t < l.dur && in.fade(pt) > 0;
    }

    private static void draw(Map<RenderType, Bucket> set, MultiBufferSource.BufferSource buf, Vec3 cam, float pt) {
        for (Bucket b : set.values()) {
            if (b.in.isEmpty()) continue;
            VfxDraw.vc = buf.getBuffer(b.type);
            for (int k = 0; k < b.in.size(); k++) {
                VfxInstance in = b.in.get(k);
                int i = b.layer.get(k);
                VfxDef.Layer l = in.def.layers[i];
                VfxDraw.camX = (float) (cam.x - in.bx);
                VfxDraw.camY = (float) (cam.y - in.by);
                VfxDraw.camZ = (float) (cam.z - in.bz);
                VfxEmitter em = in.emitters[i];
                if (em != null) {
                    VfxDraw.sprites(in, em, frames(l), pt);
                    if (em.trail != null) VfxDraw.trails(in, em, pt);
                } else {
                    float age = in.age - 1 + pt, tl = (age - l.delay) / Math.max(1, l.dur);
                    VfxDraw.mesh(in, i, Math.min(1F, Math.max(0F, tl)), age, pt);
                }
            }
            buf.endBatch(b.type);
        }
    }
}
