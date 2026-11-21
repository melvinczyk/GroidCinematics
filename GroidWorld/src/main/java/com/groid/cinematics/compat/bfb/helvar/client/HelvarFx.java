package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cine.client.SceneCtx;
import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.groid.cine.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The props of Helvar's scenes, all drawn on the client from the scene's clock (nothing is placed in the world):
 * <ul>
 * <li>{@link #ledger}: the ledger of the kept, open in the air before him, names writing themselves as he reads them (the
 *     one he cannot read scratched out and crawling, the village by the river, and last, in fresh ink, yours: NOT YET
 *     ENTERED).</li>
 * <li>{@link #throne}: the Fire King's throne, too big for him, rising out of the floor of his hall in soul-fire.</li>
 * <li>{@link #sigil}: his seal burnt into the floor round him: a closed eye over a key.</li>
 * <li>{@link Candles}: the hall's candles snuffed (on this client only) and relit in pairs down the hall; guttered out
 *     again at his death; always put back.</li>
 * <li>{@link #spectre}: visions in soul-light: his dead in rows, Ignis on the throne in chains, the Netherite Monstrosity
 *     with its charter rewritten.</li>
 * </ul>
 */
public final class HelvarFx {
    public static final ResourceLocation FLARE = GroidCinematics.id("textures/fx/flare.png");
    public static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** Soul-fire colours. */
    public static final int SOUL = 0x38E8FF, SOUL_DEEP = 0x1A6CFF, INK = 0xBFF6FF, EMBER = 0xFF8A2A, BLOOD = 0xFF2A3A;

    private HelvarFx() {}

    public static float ramp(float t, float a, float b) {
        return b <= a ? (t >= a ? 1 : 0) : Mth.clamp((t - a) / (b - a), 0, 1);
    }

    public static float smooth(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    /** Multiplies {@code pose} by a frame at {@code o} with axes x (right on the page), y (down the page), z. */
    static void frame(PoseStack pose, Vec3 cam, Vec3 o, Vec3 x, Vec3 y, Vec3 z) {
        Matrix4f m = new Matrix4f((float) x.x, (float) x.y, (float) x.z, 0, (float) y.x, (float) y.y, (float) y.z, 0,
                (float) z.x, (float) z.y, (float) z.z, 0, (float) (o.x - cam.x), (float) (o.y - cam.y), (float) (o.z - cam.z), 1);
        pose.last().pose().mul(m);
    }

    // ------------------------------------------------------------------ the ledger

    /** One line of the ledger: who, what became of them, when it is written (scene tick), how it is written. */
    public record Entry(String name, String status, int at, int color, boolean scratched, boolean main, int struck) {
        public Entry(String name, String status, int at, int color, boolean scratched, boolean main) {
            this(name, status, at, color, scratched, main, -1);
        }
    }

    /** A full page of his kept, every one struck out from {@code from} to {@code to} (scene ticks), top to bottom: Not Yet's ledger let go. */
    static List<Entry> released(int from, int to) {
        String[] names = {"A farmer of the river village", "Captain Cornelia's crew, eleven", "The Champion of the Lich Prison", "Scylla, Guardian of the Sea",
                "A wanderer, name unknown", "The river village, six more", "A knight of the Builders", "A mason of the stone cities", "A shepherd, and his son",
                "A miner, lost below", "A sailor, washed ashore", "Three hunters, together", "A smith, at his anvil", "A priest of the old roads",
                "A child, unnamed", "A guard of the gate, nine nights", "A traveller, by the lava sea", "Two brothers", "A merchant, and her mules",
                "A soldier of his own army", "A soldier of his own army", "A woman of the burned village", "A knight, kneeling", "A beggar, of no city",
                "An archer, at the wall", "The village at the river's mouth", "A Builder's scribe", "Another one"};
        List<Entry> e = new ArrayList<>();
        for (int i = 0; i < names.length; i++)
            e.add(new Entry(names[i], i % 3 == 0 ? "KEPT" : "MINE", -400, i < 4 ? INK : 0x8FD8E8, false, i < 4, from + (to - from) * i / names.length));
        return e;
    }

    /**
     * The page: names a player knows from the world (bosses they have fought or will, villages his Undead Army burned), the
     * ones he reads aloud at their beats ({@code beats}: farmer, Orion, the Champion, Scylla, the challenger), and the
     * player's own name last: NOT YET ENTERED.
     */
    static List<Entry> entries(int[] beats, String player) {
        List<Entry> e = new ArrayList<>();
        int faint = 0x5FA9B8;
        e.add(new Entry("Captain Cornelia's crew, eleven", "KEPT", beats[0] - 40, faint, false, false));
        e.add(new Entry("Ignis, King of the Nether", "IN CHAINS", beats[0] - 34, 0xFF9A50, false, false));
        e.add(new Entry("MALEDICTUS", "", beats[0] - 22, BLOOD, true, false));
        e.add(new Entry("A farmer of the river village", "ENTERED", beats[0], INK, false, true));
        // the player killed both: their lines burn in struck through, crawling, as he says they are not in his ledger anymore
        int gone = beats[1] + com.groid.cine.scene.VoiceBank.ticks("helvar", "x_freed", 220) * 11 / 20;
        e.add(new Entry("Orion, the Possessed Paladin", "", gone, BLOOD, true, true));
        e.add(new Entry("The Hadean Enforcer", "", gone + 6, BLOOD, true, true));
        e.add(new Entry("The Champion of the Lich Prison", "MINE", beats[2], INK, false, true));
        e.add(new Entry("Scylla, Guardian of the Sea", "HER SOUL, OWED", beats[3], INK, false, true));
        e.add(new Entry("The river village, six more", "KEPT", beats[3] + 70, faint, false, false));
        e.add(new Entry("A wanderer, name unknown", "ENTERED", beats[4], INK, false, true));
        e.add(new Entry(player, "NOT YET ENTERED", beats[5], 0xFFFFFF, false, true));
        return e;
    }

    /**
     * The ledger at {@code at} (its top middle), facing {@code front}, {@code open} 0..1 (unrolling down), {@code alpha} its
     * light; entries written up to {@code time}.
     */
    static void ledger(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, Vec3 front, float open, float alpha,
                       List<Entry> entries, float time) {
        ledger(pose, buffers, cam, at, front, open, alpha, entries, time, 1F);
    }

    /** The same ledger, {@code scale} times its size (the cutscene's is 1). */
    public static void ledger(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, Vec3 front, float open, float alpha,
                              List<Entry> entries, float time, float size) {
        if (alpha <= 0.01F || open <= 0.01F) return;
        Vec3 right = new Vec3(front.z, 0, -front.x);       // the reader's right (they face back along front)
        double w = 3.4 * size, h = 4.4 * size * open;
        Vec3 tl = at.add(right.scale(-w / 2)), tr = at.add(right.scale(w / 2));
        Vec3 bl = tl.add(0, -h, 0), br = tr.add(0, -h, 0);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int sheet = Draw.argb(0.10F * alpha, 0.25F, 0.75F, 0.9F), edge = Draw.argb(0.55F * alpha, 0.35F, 0.95F, 1F);
        Vec3 back = front.scale(-0.02);
        Draw.quad(g, pose, cam, tl.add(back), tr.add(back), br.add(back), bl.add(back), sheet, sheet, sheet, sheet);
        // the rods at top and bottom, and a faint rule down each side
        Draw.quad(g, pose, cam, tl.add(0, 0.06, 0), tr.add(0, 0.06, 0), tr.add(0, -0.04, 0), tl.add(0, -0.04, 0), edge, edge, edge, edge);
        Draw.quad(g, pose, cam, bl.add(0, 0.04, 0), br.add(0, 0.04, 0), br.add(0, -0.06, 0), bl.add(0, -0.06, 0), edge, edge, edge, edge);
        int rule = Draw.argb(0.18F * alpha, 0.3F, 0.9F, 1F);
        Draw.quad(g, pose, cam, tl.add(right.scale(0.1)), tl.add(right.scale(0.12)), bl.add(right.scale(0.12)), bl.add(right.scale(0.1)), rule, rule, rule, rule);
        Draw.quad(g, pose, cam, tr.add(right.scale(-0.12)), tr.add(right.scale(-0.1)), br.add(right.scale(-0.1)), br.add(right.scale(-0.12)), rule, rule, rule, rule);
        buffers.endBatch(CineRenderTypes.glow());
        // the writing
        Font font = Minecraft.getInstance().font;
        double s = 0.0115 * size;
        pose.pushPose();
        frame(pose, cam, tl.add(right.scale(0.22 * size)).add(0, -0.22 * size, 0).add(front.scale(0.01 * size)), right.scale(s), new Vec3(0, -s, 0), front.scale(s));
        float y = 0;
        float lineH = 13;
        for (Entry e : entries) {
            if (time < e.at) continue;
            if (y * s > h - 0.35 * size) break;
            float age = time - e.at;
            int len = e.name.length();
            int shown = e.scratched ? len : Math.min(len, (int) (age * (e.main ? 0.9F : 2.2F)) + 1);
            float a = alpha * Math.min(1F, age / 6F);
            int col = e.color;
            if (e.main && e.status.startsWith("NOT")) {
                // fresh ink: burning white, settling to soul-blue
                float cool = ramp(age, 20, 70);
                col = lerp(0xFFF4D8, SOUL, cool * 0.6F);
            }
            Style st = Style.EMPTY;
            if (e.scratched) st = st.withObfuscated(age > 4).withStrikethrough(true);
            // struck out: a line of fire through it, the name burning red, then going dark
            if (e.struck >= 0 && time >= e.struck) {
                float burn = ramp(time - e.struck, 0, 6);
                st = st.withStrikethrough(true);
                col = lerp(lerp(col, 0xFFFFFF, 1 - burn), BLOOD, burn * 0.8F);
                a *= 1 - 0.55F * ramp(time - e.struck, 8, 30);
            }
            Component name = Component.literal(e.name.substring(0, shown)).withStyle(st);
            float scale = e.main ? 1.0F : 0.82F;
            pose.pushPose();
            pose.scale(scale, scale, 1);
            float flick = e.scratched ? 0.55F + 0.45F * Mth.sin(time * 1.7F + y) : 1F;
            font.drawInBatch(name, 0, y / scale, argbA(col, a * flick), false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            if (shown >= len && !e.status.isEmpty()) {
                float sa = a * ramp(age, len / (e.main ? 0.9F : 2.2F), len / (e.main ? 0.9F : 2.2F) + 8);
                String status = e.status;
                float sx = (float) ((w - 0.44 * size) / s / scale) - font.width(status);
                // a leader of dots between the name and what became of them
                int nameEnd = font.width(e.name) + 4;
                StringBuilder dots = new StringBuilder();
                while (font.width(dots + " .") < sx - nameEnd - 4) dots.append(" .");
                font.drawInBatch(dots.toString(), nameEnd, y / scale, argbA(0x3C7F8C, sa), false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                int sc = status.startsWith("NOT") ? 0xFFE7B0 : col;
                font.drawInBatch(Component.literal(status).withStyle(ChatFormatting.BOLD), sx, y / scale, argbA(sc, sa), false, pose.last().pose(), buffers,
                        Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            }
            pose.popPose();
            y += e.main ? lineH : lineH * 0.85F;
        }
        pose.popPose();
        buffers.endBatch();
    }

    static int argbA(int rgb, float a) {
        return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF);
    }

    static int lerp(int a, int b, float k) {
        return com.groid.cine.client.CineHud.lerpColor(a, b, k);
    }

    // ------------------------------------------------------------------ the throne

    private record Part(int x, int y, int z, BlockState state) {}

    private static List<Part> throneParts;

    /** The Fire King's throne in blocks (x across, y up, z back), before scaling. */
    private static List<Part> throneParts() {
        if (throneParts != null) return throneParts;
        List<Part> p = new ArrayList<>();
        BlockState bricks = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), chis = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState(),
                gilded = Blocks.GILDED_BLACKSTONE.defaultBlockState(), pol = Blocks.POLISHED_BLACKSTONE.defaultBlockState(),
                magma = Blocks.MAGMA_BLOCK.defaultBlockState(), chain = Blocks.CHAIN.defaultBlockState(),
                lantern = Blocks.SOUL_LANTERN.defaultBlockState(), basalt = Blocks.POLISHED_BASALT.defaultBlockState(),
                crack = Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        for (int x = -3; x <= 3; x++) for (int z = -1; z <= 3; z++) p.add(new Part(x, 0, z, (x + z) % 3 == 0 ? crack : bricks));
        for (int x = -2; x <= 2; x++) for (int z = 0; z <= 2; z++) p.add(new Part(x, 1, z, x == 0 && z == 1 ? magma : pol));
        for (int x : new int[]{-2, 2}) {
            p.add(new Part(x, 2, 0, chis));
            p.add(new Part(x, 2, 1, bricks));
            p.add(new Part(x, 3, 0, gilded));
            p.add(new Part(x, 4, 0, lantern));
        }
        for (int y = 2; y <= 8; y++) for (int x = -2; x <= 2; x++) {
            if (Math.abs(x) == 2 && y > 6) continue;
            p.add(new Part(x, y, 2, y == 5 && x == 0 ? chis : (y == 8 || Math.abs(x) == 2) ? gilded : (y % 3 == 0 ? crack : bricks)));
        }
        for (int y = 2; y <= 10; y++) for (int x : new int[]{-3, 3}) if (y <= 7 || y % 2 == 0) p.add(new Part(x, y, 2, basalt));
        p.add(new Part(-1, 9, 2, gilded));
        p.add(new Part(1, 9, 2, gilded));
        p.add(new Part(0, 9, 2, chis));
        p.add(new Part(0, 10, 2, gilded));
        p.add(new Part(-3, 11, 2, gilded));
        p.add(new Part(3, 11, 2, gilded));
        for (int y = 3; y <= 8; y++) {
            p.add(new Part(-3, y, 1, chain));
            p.add(new Part(3, y, 1, chain));
        }
        throneParts = p;
        return p;
    }

    /**
     * The throne, its front middle on the floor at {@code at}, facing {@code front}, {@code scale} times block size, risen
     * {@code rise} (0 sunk below the floor, 1 up); {@code light} the block light it is drawn in (0-15).
     */
    static void throne(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, Vec3 front, float scale, float rise, int light) {
        if (rise <= 0.001F) return;
        Vec3 right = new Vec3(-front.z, 0, front.x);
        Vec3 back = front.scale(-1);
        double sink = (1 - smooth(rise)) * 12.5 * scale;
        var br = Minecraft.getInstance().getBlockRenderer();
        int packed = LightTexture.pack(light, 0);
        pose.pushPose();
        frame(pose, cam, at.add(0, -sink, 0), right.scale(scale), new Vec3(0, scale, 0), back.scale(scale));
        for (Part part : throneParts()) {
            pose.pushPose();
            pose.translate(part.x - 0.5, part.y, part.z);
            br.renderSingleBlock(part.state, pose, buffers, packed, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            pose.popPose();
        }
        pose.popPose();
        buffers.endBatch();
    }

    /** Where a sitter sits on the throne (its seat), and its top. */
    static Vec3 throneSeat(Vec3 at, Vec3 front, float scale) {
        return at.add(front.scale(-1.5 * scale)).add(0, 2 * scale, 0);
    }

    // ------------------------------------------------------------------ the seal

    /** His seal on the floor round {@code c}: a ring, a closed eye, a key beneath it; {@code k} how much of it burns. */
    public static void sigil(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 front, double r, float k, float time) {
        if (k <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 right = new Vec3(-front.z, 0, front.x);
        Vec3 o = c.add(0, 0.06, 0);
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.25F);
        int core = Draw.argb(0.85F * k * pulse, 0.3F, 0.9F, 1F), edge = Draw.argb(0, 0.1F, 0.4F, 1F);
        int segs = 64;
        double drawn = Math.PI * 2 * smooth(k * 1.3F);
        for (double[] ring : new double[][]{{r, 0.16}, {r * 0.86, 0.07}}) {
            for (int i = 0; i < segs; i++) {
                double a0 = Math.PI * 2 * i / segs, a1 = Math.PI * 2 * (i + 1) / segs;
                if (a1 > drawn) break;
                Vec3 p0 = o.add(right.scale(Math.cos(a0) * ring[0])).add(front.scale(Math.sin(a0) * ring[0]));
                Vec3 p1 = o.add(right.scale(Math.cos(a1) * ring[0])).add(front.scale(Math.sin(a1) * ring[0]));
                Draw.strip(g, pose, cam, p0, p1, ring[1] * 2.2, core, edge);
            }
        }
        float inner = ramp(k, 0.35F, 1F);
        if (inner <= 0) return;
        int ic = Draw.argb(0.9F * inner * pulse, 0.45F, 0.95F, 1F);
        // the closed eye: the lid's curve and its lashes, towards the front
        Vec3 eye = o.add(front.scale(r * 0.25));
        double ew = r * 0.48;
        Vec3 prev = null;
        for (int i = 0; i <= 16; i++) {
            double u = -1 + 2 * i / 16.0;
            Vec3 p = eye.add(right.scale(u * ew)).add(front.scale(-(1 - u * u) * r * 0.16));
            if (prev != null) Draw.strip(g, pose, cam, prev, p, 0.16, ic, edge);
            if (i % 3 == 1 && i > 1 && i < 15) {
                Vec3 lash = p.add(front.scale(-0.35 * r * 0.18)).add(right.scale(u * 0.2));
                Draw.strip(g, pose, cam, p, lash, 0.1, ic, edge);
            }
            prev = p;
        }
        // the key below it: a ring for its bow, a shaft, two wards
        Vec3 bow = o.add(front.scale(-r * 0.12));
        for (int i = 0; i < 20; i++) {
            double a0 = Math.PI * 2 * i / 20, a1 = Math.PI * 2 * (i + 1) / 20, rr = r * 0.12;
            Draw.strip(g, pose, cam, bow.add(right.scale(Math.cos(a0) * rr)).add(front.scale(Math.sin(a0) * rr)),
                    bow.add(right.scale(Math.cos(a1) * rr)).add(front.scale(Math.sin(a1) * rr)), 0.12, ic, edge);
        }
        Vec3 s0 = bow.add(front.scale(-r * 0.12)), s1 = bow.add(front.scale(-r * 0.62));
        Draw.strip(g, pose, cam, s0, s1, 0.16, ic, edge);
        for (double d : new double[]{0.5, 0.6}) {
            Vec3 w0 = bow.add(front.scale(-r * d));
            Draw.strip(g, pose, cam, w0, w0.add(right.scale(r * 0.12)), 0.14, ic, edge);
        }
    }

    // ------------------------------------------------------------------ the visions

    /** A vision: an entity of {@code type} drawn in light (null type or a missing mod: nothing). */
    static void spectre(String type, String key, Vec3 at, float yaw, float scale, int argb, PoseStack pose,
                        MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        var e = Ghost.actor(type, key);
        if (e == null) return;
        Ghost.draw(e, at, yaw, scale, argb, pose, buffers, cam, partial, null);
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A soft light billboard (glow texture), additive. */
    public static void light(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 p, float r, int argb, ResourceLocation tex, float spin) {
        if (((argb >>> 24) & 255) < 2) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, p, r, spin, argb);
    }

    /** A glowing chain of light between two points (a line of links). */
    public static void chain(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, int argb, float time) {
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 d = b.subtract(a);
        int links = Math.max(2, (int) (d.length() / 0.35));
        int edge = argb & 0xFFFFFF;
        for (int i = 0; i < links; i += 1) {
            Vec3 p0 = a.add(d.scale(i / (double) links)), p1 = a.add(d.scale((i + 0.7) / links));
            float sway = 0.04F * Mth.sin(time * 0.3F + i);
            Draw.strip(g, pose, cam, p0.add(0, sway, 0), p1.add(0, sway, 0), i % 2 == 0 ? 0.16 : 0.08, argb, edge);
        }
    }

    // ------------------------------------------------------------------ the candles

    /**
     * The hall's candles (every block with a LIT state: its candles, tall candelabra and crosses, which the arena generates
     * unlit), snuffed on this client when a scene starts and lit on its beats. They are left lit when it ends (on this
     * client only: the hall stays lit for the fight, until the chunk is next sent).
     */
    static final class Candles {
        record Flame(BlockPos pos, BlockState lit, double along, double across) {}

        final List<Flame> flames = new ArrayList<>();
        private boolean dark;

        /** Every lit flame within the hall in front of {@code c}'s anchor (and a little behind it). */
        void find(SceneCtx c) {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            BlockPos a = BlockPos.containing(c.anchor);
            for (BlockPos p : BlockPos.betweenClosed(a.offset(-70, -4, -70), a.offset(70, 24, 70))) {
                BlockState s = level.getBlockState(p);
                if (!s.hasProperty(BlockStateProperties.LIT)) continue;
                var id = ForgeRegistries.BLOCKS.getKey(s.getBlock());
                if (id == null || !(id.getPath().contains("candle") || id.getNamespace().equals("block_factorys_bosses"))) continue;
                Vec3 d = Vec3.atCenterOf(p).subtract(c.anchor);
                double along = d.dot(c.front), across = d.dot(c.right);
                if (along < -14 || along > 110 || Math.abs(across) > 24) continue;
                flames.add(new Flame(p.immutable(), s.setValue(BlockStateProperties.LIT, true), along, across));
            }
            flames.sort(Comparator.comparingDouble(f -> -f.along));
            GroidCinematics.LOG.info("[cine] Helvar's hall: {} flames", flames.size());
        }

        void snuff() {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            for (Flame f : flames) {
                if (level.getBlockState(f.pos) == f.lit) level.setBlock(f.pos, f.lit.setValue(BlockStateProperties.LIT, false), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
            if (!flames.isEmpty()) dark = true;
        }

        void light(Flame f) {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            BlockState unlit = f.lit.setValue(BlockStateProperties.LIT, false);
            if (level.getBlockState(f.pos) == unlit) level.setBlock(f.pos, f.lit, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        void put(Flame f, boolean lit) {
            Level level = Minecraft.getInstance().level;
            if (level == null) return;
            BlockState unlit = f.lit.setValue(BlockStateProperties.LIT, false);
            BlockState now = level.getBlockState(f.pos);
            if (now == unlit || now == f.lit) level.setBlock(f.pos, lit ? f.lit : unlit, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        void restore() {
            for (Flame f : flames) light(f);
            dark = false;
        }
    }
}
