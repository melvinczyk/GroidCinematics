package com.groid.cinematics.added.beast;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GROID (client): the Hunt's wounds, drawn on the beast where it was hurt (docs/beasts/HUNT.md 1.5). A layer over its model with a texture of wounds
 * only: for each part that is hurt, wounded or broken, cuts are stamped on the skin of that part's own cubes (their faces' places in the texture, read
 * from the baked model), more and deeper with each state, cracks on a broken part. Each wound is tinted from the skin under it and the beast's blood;
 * the same seed per part, so a wound once drawn stays where it is as more come. The texture is built once per beast texture and set of states.
 * <p>
 * Our own (Visual Health, GPL-3.0, does whole mobs by health; none of its code or art is used here).
 */
public final class HuntWounds<T extends Mob & GeoEntity> extends GeoRenderLayer<T> {
    public HuntWounds(GeoRenderer<T> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, T e, BakedGeoModel model, RenderType renderType, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
        Hunt.State s = Hunt.peek(e);
        BeastParts bp = BeastParts.get(e);
        Hunt.Profile p = Hunt.profile(e);
        if (s == null || bp == null || p == null || s.parts.length != bp.size()) return;
        boolean any = false;
        for (byte b : s.parts) any |= b > 0;
        if (!any) return;
        bleed(e, bp, s, p.blood());
        ResourceLocation base = this.getTextureResource(e);
        ResourceLocation tex = texture(base, model, bp, s.parts, p.blood());
        if (tex == null) return;
        RenderType rt = RenderType.entityTranslucent(tex);
        this.getRenderer().reRender(model, pose, buffers, e, rt, buffers.getBuffer(rt), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, 1F);
    }

    private static final Map<Integer, Integer> LAST = new HashMap<>();

    /** Blood drips and sprays from every hurt part (client particles, once a tick; more and harder with each state). */
    private static void bleed(Mob e, BeastParts bp, Hunt.State s, int blood) {
        int t = e.tickCount;
        Integer last = LAST.put(e.getId(), t);
        if (last != null && last == t) return;
        if (LAST.size() > 256) LAST.clear();
        var dust = new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(((blood >> 16) & 255) / 255F * 0.9F, ((blood >> 8) & 255) / 255F * 0.3F, (blood & 255) / 255F * 0.3F), 1.3F);
        for (int i = 0; i < s.parts.length; i++) {
            int st = s.parts[i];
            if (st <= 0 || t % (st >= 3 ? 1 : st == 2 ? 2 : 4) != 0) continue;
            net.minecraft.world.phys.Vec3 at = bp.at(bp.spec(i).name());
            if (at == null) continue;
            var r = e.getRandom();
            int n = st >= 3 ? 4 : 2;
            for (int k = 0; k < n; k++)
                e.level().addParticle(dust, at.x + (r.nextDouble() - 0.5) * 0.4, at.y + (r.nextDouble() - 0.5) * 0.4, at.z + (r.nextDouble() - 0.5) * 0.4,
                        (r.nextDouble() - 0.5) * 0.05, st >= 3 ? 0.04 : -0.01, (r.nextDouble() - 0.5) * 0.05);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------------- the texture

    private static final Map<ResourceLocation, NativeImage> SKINS = new HashMap<>();
    private static final Map<String, ResourceLocation> MADE = new LinkedHashMap<>(16, 0.75F, true);
    private static int made;

    private static ResourceLocation texture(ResourceLocation base, BakedGeoModel model, BeastParts bp, byte[] states, int blood) {
        return make(base, states, blood, (i, w, h) -> rects(model, bp.spec(i).bones(), w, h));
    }

    /** The texrect lists of one part (box) of a beast, for a skin of this size. */
    public interface Rects {
        List<int[]> of(int part, int w, int h);
    }

    /** The wound texture for these part states over this skin (cached by skin and states); null if the skin cannot be read. Shared with {@link BoxWounds}. */
    public static ResourceLocation makeFor(ResourceLocation base, byte[] states, int blood, Rects rectsOf) {
        return make(base, states, blood, rectsOf);
    }

    static ResourceLocation make(ResourceLocation base, byte[] states, int blood, Rects rectsOf) {
        return make(base, states, blood, rectsOf, "");
    }

    /** As {@link #make}; {@code tag} tells apart textures of the same skin and states that wound other bones (a worn part: PartRenderer). */
    static ResourceLocation make(ResourceLocation base, byte[] states, int blood, Rects rectsOf, String tag) {
        StringBuilder k = new StringBuilder(base.toString()).append('|').append(tag).append('|');
        for (byte b : states) k.append(b);
        String key = k.toString();
        ResourceLocation have = MADE.get(key);
        if (have != null) return have;
        NativeImage skin = SKINS.computeIfAbsent(base, HuntWounds::read);
        if (skin == null) return null;
        NativeImage out = new NativeImage(skin.getWidth(), skin.getHeight(), true);
        out.fillRect(0, 0, skin.getWidth(), skin.getHeight(), 0);
        for (int i = 0; i < states.length; i++) {
            if (states[i] <= 0) continue;
            List<int[]> rects = rectsOf.of(i, skin.getWidth(), skin.getHeight());
            stamp(out, skin, rects, states[i], blood, i);
        }
        ResourceLocation id = new ResourceLocation("groidcinematics", "hunt_wound/" + (made++));
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(out));
        MADE.put(key, id);
        if (MADE.size() > 48) {   // the oldest goes
            var it = MADE.entrySet().iterator();
            var old = it.next();
            it.remove();
            Minecraft.getInstance().getTextureManager().release(old.getValue());
        }
        return id;
    }

    private static NativeImage read(ResourceLocation rl) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().getResource(rl).orElseThrow().open()) {
            return NativeImage.read(in);
        } catch (Exception ex) {
            return null;
        }
    }

    /** The texture rectangles (x0, y0, x1, y1 in pixels) of every face of the cubes of these bones and their children. */
    static List<int[]> rects(BakedGeoModel model, List<String> bones, int w, int h) {
        List<int[]> out = new ArrayList<>();
        for (String n : bones) model.getBone(n).ifPresent(b -> collect(b, out, w, h, n.equals(b.getName())));
        return out;
    }

    private static void collect(GeoBone b, List<int[]> out, int w, int h, boolean top) {
        for (GeoCube c : b.getCubes()) {
            if (c.quads() == null) continue;
            for (GeoQuad q : c.quads()) {
                if (q == null) continue;
                float u0 = 1, v0 = 1, u1 = 0, v1 = 0;
                for (GeoVertex v : q.vertices()) {
                    u0 = Math.min(u0, v.texU());
                    v0 = Math.min(v0, v.texV());
                    u1 = Math.max(u1, v.texU());
                    v1 = Math.max(v1, v.texV());
                }
                int x0 = Math.round(u0 * w), y0 = Math.round(v0 * h), x1 = Math.round(u1 * w), y1 = Math.round(v1 * h);
                if (x1 - x0 >= 2 && y1 - y0 >= 2) out.add(new int[] {x0, y0, x1, y1});
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------------- the wounds

    /**
     * Hand-drawn marks: {@code X} the open wound's dark core, {@code x} raw flesh, {@code o} the bruised rim (the skin darkened), {@code c} a crack
     * (dark red, for a broken part).
     */
    private static final String[][] CUTS = {
            {"..o", ".xo", "Xx.", "x.."},                       // a stab, angled
            {"...ox", "..xXo", ".xXo.", "oXx..", "xo..."},      // a long slash, down-left
            {"xo...", "oXx..", ".xXo.", "..xXo", "...ox"},      // a long slash, down-right
            {"o.o.o", "x.x.x", "X.X.X", "x.x.x", ".o.o."},      // a claw rake: three furrows
            {".oo.", "oxxo", "oXxo", ".oo."},                   // a puncture, bruised round
            {"oxXxo", ".oxo."},                                 // a short gash, across
    };
    private static final String[][] CRACKS = {
            {"c...", ".c..", ".cc.", "...c", "..c."},
            {"..c..", ".c.c.", "c...c"},
            {"cc...", "..c..", "..cc.", "....c"},
    };

    private static void stamp(NativeImage out, NativeImage skin, List<int[]> rects, int state, int blood, int part) {
        if (rects.isEmpty()) return;
        double area = 0;
        for (int[] r : rects) area += (r[2] - r[0]) * (double) (r[3] - r[1]);
        // wounds for the whole part by its state; each state keeps the last's (same seed, first n)
        int n = switch (state) {
            case 1 -> (int) Math.max(4, area / 90);
            case 2 -> (int) Math.max(10, area / 45);
            default -> (int) Math.max(16, area / 28);
        };
        n = Math.min(n, 220);
        Random rnd = new Random(part * 7919L + 104729L);
        int br = (blood >> 16) & 255, bg = (blood >> 8) & 255, bb = blood & 255;
        // a wound is red: a beast's own dark or black blood is pulled toward red so it never reads as black
        br = (br * 35 + 190 * 65) / 100; bg = bg * 35 / 100 + 14; bb = bb * 35 / 100 + 18;
        for (int i = 0; i < n; i++) {
            int[] r = pick(rects, rnd, area);
            String[] cut = CUTS[rnd.nextInt(CUTS.length)];
            int x = r[0] + rnd.nextInt(Math.max(1, r[2] - r[0] - cut[0].length() + 1));
            int y = r[1] + rnd.nextInt(Math.max(1, r[3] - r[1] - cut.length + 1));
            draw(out, skin, cut, x, y, r, br, bg, bb, i < n / 2 || state >= 2);
        }
        if (state >= 3) {
            Random cr = new Random(part * 31L + 7L);
            int m = (int) Math.min(30, Math.max(4, area / 140));
            for (int i = 0; i < m; i++) {
                int[] r = pick(rects, cr, area);
                String[] c = CRACKS[cr.nextInt(CRACKS.length)];
                int x = r[0] + cr.nextInt(Math.max(1, r[2] - r[0] - c[0].length() + 1));
                int y = r[1] + cr.nextInt(Math.max(1, r[3] - r[1] - c.length + 1));
                draw(out, skin, c, x, y, r, br, bg, bb, true);
            }
        }
    }

    private static int[] pick(List<int[]> rects, Random rnd, double area) {
        double t = rnd.nextDouble() * area;
        for (int[] r : rects) {
            t -= (r[2] - r[0]) * (double) (r[3] - r[1]);
            if (t <= 0) return r;
        }
        return rects.get(rects.size() - 1);
    }

    private static void draw(NativeImage out, NativeImage skin, String[] cut, int x0, int y0, int[] clip, int br, int bg, int bb, boolean deep) {
        for (int j = 0; j < cut.length; j++)
            for (int i = 0; i < cut[j].length(); i++) {
                char ch = cut[j].charAt(i);
                if (ch == '.') continue;
                int x = x0 + i, y = y0 + j;
                if (x < clip[0] || y < clip[1] || x >= clip[2] || y >= clip[3] || x >= skin.getWidth() || y >= skin.getHeight()) continue;
                int s = skin.getPixelRGBA(x, y);   // ABGR
                if (((s >>> 24) & 255) < 128) continue;   // only on the skin
                int sr = s & 255, sg = (s >> 8) & 255, sb = (s >> 16) & 255;
                int r, g, b, a;
                switch (ch) {
                    case 'X' -> { r = br * 75 / 100; g = bg * 60 / 100; b = bb * 60 / 100; a = deep ? 245 : 210; }
                    case 'x' -> { r = (br * 7 + sr * 3) / 10; g = (bg * 7 + sg * 3) / 10; b = (bb * 7 + sb * 3) / 10; a = deep ? 225 : 170; }
                    case 'o' -> { r = sr * 50 / 100; g = sg * 45 / 100; b = sb * 45 / 100; a = deep ? 150 : 100; }
                    default -> { r = br * 55 / 100 + sr * 8 / 100; g = bg * 40 / 100; b = bb * 40 / 100; a = 235; }   // a crack: dried dark blood, still red
                }
                int prev = out.getPixelRGBA(x, y);
                if (((prev >>> 24) & 255) >= a) continue;   // the deeper mark wins
                out.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
            }
    }
}
