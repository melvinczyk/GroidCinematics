package com.groid.cinematics.wisp.client;

import com.groid.cine.client.ClientScenes;

import com.groid.cinematics.wisp.WispText;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.army.HostEntities;
import com.groid.cinematics.wisp.Wisp;
import com.groid.cinematics.wisp.WispColor;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.List;
import net.minecraftforge.eventbus.api.IEventBus;

/** The Wisp's body: the small spirit shape of Jaden's Nether Expansion's wisp, recoloured warm amber, drawn full-bright. */
public final class WispRenderer extends MobRenderer<Wisp, WispRenderer.Model> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(GroidCinematics.id("wisp"), "main");
    private static final ResourceLocation TEX = GroidCinematics.id("textures/entity/wisp.png"), GLOW = GroidCinematics.id("textures/entity/wisp_glow.png");
    /** The dark-red war body it wears in battle mode, whatever colour its owner chose (tinted in the model). */
    private static final ResourceLocation BATTLE = GroidCinematics.id("textures/entity/wisp_red_battle.png");

    private static final java.util.Map<String, ResourceLocation> TEXTURES = new java.util.HashMap<>();
    private static final ResourceLocation GLOW_HAPPY = GroidCinematics.id("textures/entity/wisp_glow_happy.png"), GLOW_SAD = GroidCinematics.id("textures/entity/wisp_glow_sad.png");
    private static final ResourceLocation GLOW_BATTLE = GroidCinematics.id("textures/entity/wisp_glow_battle.png");

    /** Its face for how it feels about its player (tools/gen_wisp_faces.py draws them): "_happy", "_sad" or "". The war face is a separate overlay. */
    private static String mood(Wisp w) {
        return w.face() > 0 ? "_happy" : w.face() < 0 ? "_sad" : "";
    }

    public WispRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model(ctx.bakeLayer(LAYER)), 0F);
        addLayer(new WarBody(this));
        addLayer(new Eyes(this));
    }

    @Override
    public ResourceLocation getTextureLocation(Wisp w) {
        WispColor c = w.color();
        String m = mood(w);
        if (c == WispColor.BLUE && m.isEmpty()) return TEX;
        String key = (c == WispColor.BLUE ? "" : c.suffix) + m;
        return TEXTURES.computeIfAbsent(key, k -> GroidCinematics.id("textures/entity/wisp" + k + ".png"));
    }

    @Override
    protected void scale(Wisp w, PoseStack ps, float partial) {
        float fade = w.battleFade(w.tickCount + partial);
        float s = 0.8F * w.size(partial) * (1F + 0.12F * (float) Math.sin(fade * Math.PI));      // a little swell as it goes to war and as it comes back
        ps.scale(s, s, s);
    }

    /** The body only: its words are drawn after the particles ({@link #bubbles}), so nothing is ever drawn over them. */
    @Override
    public void render(Wisp w, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        // hidden under other scenes; its own farewell is about it
        if (ClientScenes.running() && !ClientScenes.running(com.groid.cinematics.wisp.WispFarewell.KEY)) return;
        Vec3 d = w.orbitShift(partial);
        if (d == null) {
            super.render(w, yaw, partial, ps, buffers, light);
            carried(w, ps, buffers, partial);
            return;
        }
        // drawn at its place at its player's side, which is wherever their own settings put it, not where the server had it: so it turns to face them from where it is drawn
        Player owner = w.orbitPlayer();
        if (owner != null) {
            double dx = Mth.lerp(partial, owner.xo, owner.getX()) - (Mth.lerp(partial, w.xo, w.getX()) + d.x), dz = Mth.lerp(partial, owner.zo, owner.getZ()) - (Mth.lerp(partial, w.zo, w.getZ()) + d.z);
            float face = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
            w.yBodyRot = w.yBodyRotO = w.yHeadRot = w.yHeadRotO = face;
            w.setYRot(face);
            w.yRotO = face;
        }
        ps.pushPose();
        ps.translate(d.x, d.y, d.z);
        super.render(w, yaw, partial, ps, buffers, light);
        carried(w, ps, buffers, partial);
        ps.popPose();
    }

    /** What it is carrying (fetching, putting away, a gift), big over its head and turning, so anyone can see which thing it is taking. */
    private static void carried(Wisp w, PoseStack ps, MultiBufferSource buffers, float partial) {
        var st = w.carried();
        if (st.isEmpty() || w.isInvisible()) return;
        float t = w.tickCount + partial;
        ps.pushPose();
        ps.translate(0.0, 1.05 + 0.05 * Math.sin(t * 0.15), 0.0);                     // on top of its head, big: everyone can see what it took
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(t * 3F));
        ps.scale(0.9F, 0.9F, 0.9F);
        Minecraft.getInstance().getItemRenderer().renderStatic(st, net.minecraft.world.item.ItemDisplayContext.GROUND, 0xF000F0, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, ps, buffers, w.level(), w.getId());
        ps.popPose();
    }

    /** In orbit it is drawn beside its player wherever the server last had it, so it is never culled for being a few ticks behind. */
    @Override
    public boolean shouldRender(Wisp w, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return w.orbitShift(0F) != null || super.shouldRender(w, frustum, x, y, z);
    }

    /** After the world's particles: every wisp's speech bubble, over everything that is in the world. */
    private static void bubbles(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || ClientScenes.running()) return;
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        Vec3 cam = e.getCamera().getPosition();
        boolean any = false;
        for (Wisp w : com.groid.cinematics.core.client.ClientEntities.of(Wisp.class)) {
            if (w.leaving() || w.isInvisible() || w.tickCount < w.pop() || w.said().isEmpty() || w.distanceToSqr(cam) > 48 * 48) continue;
            float partial = e.getPartialTick();
            PoseStack ps = e.getPoseStack();
            ps.pushPose();
            Vec3 d = w.orbitShift(partial);
            if (d == null) d = Vec3.ZERO;
            ps.translate(Mth.lerp(partial, w.xo, w.getX()) - cam.x + d.x, Mth.lerp(partial, w.yo, w.getY()) - cam.y + d.y, Mth.lerp(partial, w.zo, w.getZ()) - cam.z + d.z);
            any |= bubble(mc, w, partial, ps, buffers);
            ps.popPose();
        }
        if (any) buffers.endBatch();
    }

    private static boolean bubble(Minecraft mc, Wisp w, float partial, PoseStack ps, MultiBufferSource buffers) {
        String said = w.said();
        float age = w.bubbleAge(partial), life = Wisp.duration(said);
        float in = Math.min(1F, age / 6F), out = Math.max(0F, Math.min(1F, (life - age) / 8F)), a = in * out;
        if (a <= 0.03F) return false;
        Font font = mc.font;
        List<FormattedCharSequence> lines = font.split(com.groid.cinematics.wisp.WispText.style(said), 150);
        int width = 0;
        for (FormattedCharSequence l : lines) width = Math.max(width, font.width(l));
        float pad = 5F, lh = 10F, bw = width + pad * 2, bh = lines.size() * lh + pad * 2 - 2F;
        float pop = 1F + 0.12F * (float) Math.sin(Math.min(1F, age / 6F) * Math.PI);          // a little bounce as it opens
        ps.pushPose();
        ps.translate(0F, 1.0F, 0F);
        ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        float s = 0.022F * pop;
        ps.scale(-s, -s, s);
        Matrix4f m = ps.last().pose();
        VertexConsumer vc = buffers.getBuffer(RenderType.textBackgroundSeeThrough());
        int x0 = Math.round(-bw / 2F), x1 = Math.round(bw / 2F), y1 = -8, y0 = Math.round(y1 - bh);
        boolean alarm = w.alarmed();                                                           // danger: red words, a red rim
        boolean battle = w.inBattle() && !alarm;                                               // battle mode: a dark crimson rim
        int border = ((int) (a * 235) << 24) | (alarm ? 0xD02020 : battle ? 0x8C0D16 : w.color().border), fill = ((int) (a * 225) << 24) | (alarm ? 0x2A0606 : battle ? 0x1E0508 : w.color().fill);
        rounded(vc, m, x0 - 1, y0 - 1, x1 + 1, y1 + 1, border, 0F);
        rounded(vc, m, x0, y0, x1, y1, fill, -0.01F);
        quad(vc, m, -3, y1 + 1, 3, y1 + 1, 0, y1 + 7, 0, y1 + 7, border, 0F);                 // the tail
        quad(vc, m, -2, y1, 2, y1, 0, y1 + 5, 0, y1 + 5, fill, -0.01F);
        int text = ((int) (a * 255) << 24) | (alarm ? 0xFF4040 : 0xFFFFFF);
        Matrix4f tm = new Matrix4f(m).translate(0F, 0F, -0.03F);
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence l = lines.get(i);
            float[] x = {-font.width(l) / 2F};
            float y = y0 + pad + i * lh, clock = w.tickCount + partial;
            int[] n = {0};
            l.accept((idx, style, cp) -> {                                                   // a letter at a time, so a keyword can wiggle
                int rgb = style.getColor() != null ? style.getColor().getValue() : -1;
                float k = clock * 0.45F + n[0] * 0.8F, dx = 0F, dy = 0F;
                var drawn = style;
                if (rgb == WispText.KEY) dy = (float) Math.sin(k) * 1.3F;                                                           // a command: wiggles
                else if (rgb == WispText.ITEM) dy = -Math.abs((float) Math.sin(clock * 0.3F + n[0] * 0.55F)) * 2.2F;                // an item: hops
                else if (rgb == WispText.THING) dx = (float) Math.sin(clock * 0.18F + n[0] * 0.5F) * 1.1F;                         // a thing or place: sways
                else if (rgb == WispText.EQUIP) {                                                                                   // equipment: a glint runs along it
                    float g = Math.max(0F, (float) Math.sin(clock * 0.35F - n[0] * 0.7F));
                    drawn = style.withColor(lighten(rgb, g * g * 0.75F));
                    dy = -g * 0.8F;
                } else if (rgb == WispText.MOB) {                                                                                   // a mob: shakes
                    dx = (float) Math.sin(clock * 1.9F + n[0] * 2.3F) * 0.8F;
                    dy = (float) Math.cos(clock * 2.3F + n[0] * 1.7F) * 0.7F;
                } else if (rgb == WispText.LORE) {                                                                                  // lore: drifts, and glows slowly
                    dy = (float) Math.sin(clock * 0.12F + n[0] * 0.35F) * 1.5F;
                    drawn = style.withColor(lighten(rgb, 0.25F + 0.25F * (float) Math.sin(clock * 0.1F + n[0] * 0.3F)));
                }
                var one = FormattedCharSequence.codepoint(cp, drawn);
                font.drawInBatch(one, x[0] + dx, y + dy, text, false, tm, buffers, Font.DisplayMode.SEE_THROUGH, 0, 0xF000F0);
                x[0] += font.width(one);
                n[0]++;
                return true;
            });
        }
        ps.popPose();
        return true;
    }

    /** {@code rgb} toward white by {@code t} (0..1). */
    private static int lighten(int rgb, float t) {
        t = Math.max(0F, Math.min(1F, t));
        int r = (rgb >> 16 & 255), g = (rgb >> 8 & 255), b = rgb & 255;
        return (int) (r + (255 - r) * t) << 16 | (int) (g + (255 - g) * t) << 8 | (int) (b + (255 - b) * t);
    }

    /** A rectangle with its corners cut, so a bubble is not a box. */
    private static void rounded(VertexConsumer vc, Matrix4f m, int x0, int y0, int x1, int y1, int color, float z) {
        quad(vc, m, x0 + 1, y0, x1 - 1, y0, x1 - 1, y1, x0 + 1, y1, color, z);
        quad(vc, m, x0, y0 + 1, x1, y0 + 1, x1, y1 - 1, x0, y1 - 1, color, z);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy, int color, float z) {
        vc.vertex(m, ax, ay, z).color(color).uv2(0xF000F0).endVertex();
        vc.vertex(m, dx, dy, z).color(color).uv2(0xF000F0).endVertex();
        vc.vertex(m, cx, cy, z).color(color).uv2(0xF000F0).endVertex();
        vc.vertex(m, bx, by, z).color(color).uv2(0xF000F0).endVertex();
    }

    @Override
    protected int getBlockLightLevel(Wisp w, BlockPos at) {
        return 15;
    }

    @Override
    protected float getFlipDegrees(Wisp w) {
        return 0F;
    }

    public static final class Model extends EntityModel<Wisp> {
        private final ModelPart root, wisp, body, tail, mouth;
        private float fade;                                                                      // 0..1 how far into the war body (set each frame in setupAnim)
        private float tint;                                                                      // 0..1 darkening applied to the draw in progress (the war body's overlay only)

        public Model(ModelPart root) {
            this.root = root;
            this.wisp = root.getChild("wisp");
            this.body = wisp.getChild("body");
            this.tail = body.getChild("tail");
            this.mouth = body.getChild("mouth");
        }

        public static LayerDefinition layer() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition wisp = mesh.getRoot().addOrReplaceChild("wisp", CubeListBuilder.create(), PartPose.offset(0F, 24F, 0F));
            PartDefinition body = wisp.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -4.5F, -4F, 8F, 9F, 8F), PartPose.offset(0F, -7.5F, 0F));
            body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 17).addBox(-4F, 0F, -4F, 8F, 3F, 8F), PartPose.offset(0F, 4.5F, 0F));
            body.addOrReplaceChild("mouth", CubeListBuilder.create().texOffs(0, 28).addBox(-1F, 1.5F, -4.02F, 2F, 3F, 1F), PartPose.ZERO);        // the glowing mouth: its own part, so it can come and go
            return LayerDefinition.create(mesh, 32, 32);
        }

        @Override
        public void setupAnim(Wisp w, float limb, float limbAmount, float age, float headYaw, float headPitch) {
            // the Nether Expansion wisp's own idle, slowed to half its pace and gentler so it does not pull the eye: a soft bob, the body tilting round a
            // slow square, the flame of its tail stretching and settling. The tail never spins (a spinning skirt read as tentacles).
            float sec = age / 20F;
            float bob = sec % 1F / 0.5F;
            wisp.y = 24F - 0.7F * (bob <= 1F ? 1F - bob : bob - 1F);
            wisp.xRot = wisp.yRot = wisp.zRot = 0F;
            float loop = sec % 4F / 1F;                                                      // which of the four legs of the tilt, and how far along
            int leg = (int) loop;
            float f = loop - leg;
            f = f * f * (3 - 2 * f);
            float[][] corner = {{8F, 8F}, {8F, -8F}, {-8F, -8F}, {-8F, 8F}};
            float[] a = corner[leg % 4], b = corner[(leg + 1) % 4];
            body.xRot = (a[0] + (b[0] - a[0]) * f) * Mth.DEG_TO_RAD;
            body.zRot = (a[1] + (b[1] - a[1]) * f) * Mth.DEG_TO_RAD;
            body.yRot = 0F;
            tail.xRot = tail.yRot = tail.zRot = 0F;
            float pulse = sec % 2F;
            tail.yScale = 1F + 0.25F * (pulse <= 1F ? pulse : 2F - pulse);
            emote(w, age);
            // talking: the glowing mouth goes (it is the body's own colour then) and comes back, quickly, only for as long as the words take; at rest it is open
            String said = w.said();
            boolean talking = !said.isEmpty() && w.bubbleAge(0F) < 6 + said.length() * 0.8F;
            mouth.visible = !talking || (Math.sin(age * 1.9F) > -0.2 && Math.sin(age * 0.6F) > -0.6);
            boolean small = w.face() < 0;                                                    // cold with them: a small, tight mouth (one pixel tall, at the top)
            mouth.yScale = small ? 0.34F : 1F;
            mouth.y = small ? 0.99F : 0F;
            fade = w.battleFade(age);                                                        // cross-fade toward the dark-red war body (0 normal .. 1 war)
        }

        /** Its body language on top of the idle (see {@link Wisp#emote}): a slow spin when bored, a nod, a head-shake, a hop, a wiggle, looking about, drooping sleepily. */
        private void emote(Wisp w, float age) {
            int k = w.emoteKind();
            if (k == 0) return;
            float t = age - (w.tickCount - w.emoteAge(0F));
            float ease;
            switch (k) {
                case Wisp.SPIN -> {
                    if (t > 50) return;
                    float x = t / 50F;
                    wisp.yRot = x * x * (3 - 2 * x) * Mth.TWO_PI;
                }
                case Wisp.TWIRL -> {
                    if (t > 24) return;
                    float x = t / 24F;
                    wisp.yRot = x * x * (3 - 2 * x) * Mth.TWO_PI * 2;
                }
                case Wisp.FLIP -> {
                    if (t > 20) return;
                    float x = t / 20F;
                    body.xRot = x * x * (3 - 2 * x) * Mth.TWO_PI;
                    wisp.y -= Mth.sin(x * Mth.PI) * 4F;
                }
                case Wisp.NOD -> {
                    if (t > 24) return;
                    body.xRot += Mth.sin(t * 0.8F) * 0.35F * (1 - t / 24F);
                }
                case Wisp.SHAKE -> {
                    if (t > 24) return;
                    wisp.yRot = Mth.sin(t * 0.9F) * 0.45F * (1 - t / 24F);
                }
                case Wisp.HOP, Wisp.BOUNCE -> {
                    int len = k == Wisp.HOP ? 14 : 30;
                    if (t > len) return;
                    wisp.y -= Mth.abs(Mth.sin(t / len * Mth.PI * (k == Wisp.HOP ? 1 : 3))) * 3F;
                    tail.yScale *= 1F + 0.25F * Mth.sin(t / len * Mth.PI);
                }
                case Wisp.WIGGLE -> {
                    if (t > 30) return;
                    wisp.zRot = Mth.sin(t * 0.9F) * 0.3F * (1 - t / 30F);
                }
                case Wisp.LOOK -> {
                    if (t > 70) return;
                    ease = Mth.sin(t / 70F * Mth.PI);
                    wisp.yRot = Mth.sin(t * 0.09F) * 0.9F * ease;
                }
                case Wisp.SCARED -> {                                                                                             // it cowers and shakes: a hard tremble, leaning back, the tail flickering
                    if (t > 160) return;
                    float f = Math.min(1F, (160 - t) / 30F);
                    wisp.zRot = Mth.sin(t * 2.7F) * 0.16F * f;
                    wisp.xRot = Mth.sin(t * 3.3F + 1F) * 0.1F * f;
                    wisp.y += Mth.sin(t * 4.1F) * 0.9F * f + 1F * f;
                    body.xRot -= 0.28F * f;
                    tail.yScale *= 1F + 0.35F * Mth.sin(t * 2.2F) * f;
                }
                case Wisp.DROOP -> {
                    if (t > 90) return;
                    ease = Mth.sin(t / 90F * Mth.PI);
                    body.xRot += 0.45F * ease;
                    wisp.y += 1.5F * ease;
                }
                default -> {
                }
            }
        }

        @Override
        public void renderToBuffer(PoseStack ps, VertexConsumer vc, int light, int overlay, float r, float g, float b, float a) {
            if (tint > 0F) {                                                                 // the war body: the red battle texture taken down to a dark red
                r = Mth.lerp(tint, r, 0.52F);
                g = Mth.lerp(tint, g, 0.06F);
                b = Mth.lerp(tint, b, 0.06F);
            }
            root.render(ps, vc, light, overlay, r, g, b, a);
        }
    }

    /** The war body: the same shape with the dark-red battle texture, drawn over the ordinary body and cross-faded in and out with it. */
    private static final class WarBody extends RenderLayer<Wisp, Model> {
        WarBody(RenderLayerParent<Wisp, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, Wisp w, float limb, float limbAmount, float partial, float age, float headYaw, float headPitch) {
            Model model = getParentModel();
            float f = model.fade;
            if (f <= 0.01F) return;
            model.tint = 1F;                                                                 // the war body is the battle texture taken to a dark red
            model.renderToBuffer(ps, buffers.getBuffer(RenderType.entityTranslucent(BATTLE)), light, OverlayTexture.NO_OVERLAY, 1F, 1F, 1F, f);
            model.tint = 0F;
        }
    }

    /** The eyes and the glint, full-bright and gently pulsing, cross-faded between its ordinary face and its war face. */
    private static final class Eyes extends RenderLayer<Wisp, Model> {
        Eyes(RenderLayerParent<Wisp, Model> parent) {
            super(parent);
        }

        @Override
        public void render(PoseStack ps, MultiBufferSource buffers, int light, Wisp w, float limb, float limbAmount, float partial, float age, float headYaw, float headPitch) {
            float pulse = 0.8F + 0.2F * (float) Math.sin(age * 0.2F);
            Model model = getParentModel();
            float f = model.fade;
            model.tint = 0F;                                                                 // the glow keeps its own colour, not the war body's dark red
            if (f < 0.999F) {
                ResourceLocation glow = w.face() > 0 ? GLOW_HAPPY : w.face() < 0 ? GLOW_SAD : GLOW;
                model.renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(glow)), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse * (1F - f), pulse * (1F - f), pulse * (1F - f), 1F);
            }
            if (f > 0.001F) {
                model.renderToBuffer(ps, buffers.getBuffer(RenderType.eyes(GLOW_BATTLE)), 0xF000F0, OverlayTexture.NO_OVERLAY, pulse * f, pulse * f, pulse * f, 1F);
            }
        }
    }

    public static void register(IEventBus modBus) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(WispRenderer::bubbles);
        com.groid.cine.client.ClientScenes.register(com.groid.cinematics.wisp.WispFarewell.KEY, WispFarewellScript::new);
        modBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions e) -> e.registerLayerDefinition(LAYER, Model::layer));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(HostEntities.WISP.get(), WispRenderer::new));
    }
}
