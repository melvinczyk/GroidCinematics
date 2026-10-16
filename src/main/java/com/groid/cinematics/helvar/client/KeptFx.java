package com.groid.cinematics.helvar.client;

import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.ClientScenes;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.bfb.helvar.client.HelvarFx;
import com.groid.cinematics.cinema.fx.Draw;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Helvar's hand in the world, drawn on the client: his ledger (the same one as in his hall) opening beside one of his kept as it falls, its
 * soul drawn in and its name written; and his seal burning into the ground where a rogue soul rises.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class KeptFx {
    private static final Random RNG = new Random();
    private static final int LEDGER_LIFE = 200, RISE_LIFE = 180, FAINT = 0x5FA9B8;
    private static final String[][] OLD = {{"A farmer of the river village", "KEPT"}, {"Captain Cornelia's crew, eleven", "KEPT"}, {"The river village, six more", "KEPT"},
            {"Orion, the Possessed Paladin", "MINE"}, {"A challenger with a sword", "ENTERED"}, {"A smith of Varn", "KEPT"}, {"The Champion of the Lich Prison", "MINE"}};

    /** A soul on its way into a ledger: out of the body at {@code corpse}, starting at ledger-age {@code from}. */
    private record Soul(Vec3 corpse, int from) {}

    /**
     * One ledger over a stretch of battlefield. The first of his to fall opens it; every other that falls near it while it is open sends
     * its soul into the same page and is written under the last, and the page stays open while the fight goes on.
     */
    private static final class Ledger {
        Vec3 front, at, target;
        final List<HelvarFx.Entry> entries = new ArrayList<>();
        final List<Soul> souls = new ArrayList<>();
        int age, until = LEDGER_LIFE;
        /** A wearer of Helvar's armor whose own ledger this is: it hangs at their shoulder and goes with them (-1: his, where it opened). */
        final int follow;

        Ledger(Vec3 corpse, Vec3 front) {
            this.follow = -1;
            place(corpse.add(new Vec3(front.z, 0, -front.x).scale(2.0)).add(front.scale(0.8)).add(0, 3.4, 0), front);
            List<String[]> old = new ArrayList<>(List.of(OLD));
            Collections.shuffle(old, RNG);
            for (int i = 0; i < 3; i++) entries.add(new HelvarFx.Entry(old.get(i)[0], old.get(i)[1], 6 + i * 3, FAINT, false, false));
        }

        Ledger(int follow) {
            this.follow = follow;
            front = new Vec3(0, 0, 1);
            at = target = Vec3.ZERO;
            follow(1);
        }

        private void place(Vec3 at, Vec3 front) {
            this.front = front;
            this.at = at;
            Vec3 right = new Vec3(front.z, 0, -front.x);
            target = at.add(right.scale(-0.9 * SIZE)).add(0, -0.65 * SIZE, 0).add(front.scale(0.05));
        }

        /** Ahead of the wearer and off to their right, a little above their eyes, turned to them: where they can watch it written. */
        void follow(float pt) {
            var level = Minecraft.getInstance().level;
            if (follow < 0 || level == null || !(level.getEntity(follow) instanceof net.minecraft.world.entity.LivingEntity w)) return;
            Vec3 face = Vec3.directionFromRotation(0, Mth.rotLerp(pt, w.yHeadRotO, w.yHeadRot));
            Vec3 right = new Vec3(-face.z, 0, face.x);
            Vec3 off = right.scale(1.1).add(face.scale(1.7));
            Vec3 pos = w.getPosition(pt).add(off).add(0, w.getEyeHeight() + 0.45 + 0.06 * Math.sin((age + pt) * 0.08), 0);
            place(pos, off.scale(-1).normalize());
        }

        void take(Vec3 corpse, String mob, int kind) {
            souls.add(new Soul(corpse, age));
            String name = mob;                                                       // the name and one word: the page says no more
            String status = kind == 1 ? "RETURNED" : kind == 2 ? "ENTERED" : kind == 3 ? "MINE" : "KEPT";
            entries.add(new HelvarFx.Entry(name, status, age + ARRIVE + 4, HelvarFx.INK, false, true));
            while (entries.size() > MAX_LINES) entries.remove(0);                    // the page scrolls: the oldest lines go first
            until = Math.max(until, age + ARRIVE + 110);
        }
    }

    private static final int ARRIVE = 60, MAX_LINES = 8, JOIN = 18;
    private static final float SIZE = 0.75F;

    private static final class Rise {
        final Vec3 pos;
        final float scale;
        int age;

        Rise(Vec3 pos, float scale) {
            this.pos = pos;
            this.scale = scale;
        }
    }

    private static final List<Ledger> LEDGERS = new ArrayList<>();
    private static final List<Rise> RISES = new ArrayList<>();

    private KeptFx() {}

    /** One of his falls at {@code pos}: its soul goes into the ledger already open near it, or a new one opens beside it, towards you. */
    public static void death(String mobKey, Vec3 pos, int kind) {
        if (ClientScenes.running()) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        String mob = Component.translatable(mobKey).getString();
        for (Ledger l : LEDGERS)
            if (l.follow < 0 && l.age < l.until - 40 && l.at.subtract(pos).horizontalDistance() < JOIN) {
                l.take(pos, mob, kind);
                return;
            }
        Vec3 to = mc.player.position().subtract(pos);
        Vec3 front = new Vec3(to.x, 0, to.z);
        front = front.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : front.normalize();
        Ledger l = new Ledger(pos, front);
        l.take(pos, mob, kind);
        LEDGERS.add(l);
        while (LEDGERS.size() > 4) LEDGERS.remove(0);
    }

    /**
     * Something fell near a wearer of Helvar's armor ({@code wearer}, an entity id): its soul arcs into the wearer's own ledger, open at their
     * shoulder, and its name is written there as theirs.
     */
    public static void harvest(String mobKey, Vec3 pos, int wearer) {
        var mc = Minecraft.getInstance();
        if (ClientScenes.running() || mc.player == null) return;
        String mob = Component.translatable(mobKey).getString();
        for (Ledger l : LEDGERS)
            if (l.follow == wearer && l.age < l.until - 40) {
                l.take(pos, mob, 3);
                return;
            }
        Ledger l = new Ledger(wearer);
        l.take(pos, mob, 3);
        LEDGERS.add(l);
        while (LEDGERS.size() > 4) LEDGERS.remove(0);
    }

    /** A rogue soul rises at {@code pos}. */
    public static void rise(Vec3 pos, float scale) {
        if (ClientScenes.running()) return;
        RISES.add(new Rise(pos, scale));
        CineSound.at("minecraft:entity.warden.sonic_charge", pos, 3F, 0.5F);
        CineSound.at("minecraft:entity.wither.ambient", pos, 3F, 0.4F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        for (var it = LEDGERS.iterator(); it.hasNext(); ) {
            Ledger l = it.next();
            l.age++;
            l.follow(1);
            if (l.age == 1) CineSound.at("minecraft:item.book.page_turn", l.at, 2F, 0.6F);
            for (Soul s : l.souls) {
                int t = l.age - s.from();
                if (t == 5) CineSound.at("minecraft:particle.soul_escape", s.corpse().add(0, 1, 0), 2F, 0.7F);
                if (t == ARRIVE - 2) CineSound.at("minecraft:block.enchantment_table.use", l.at, 1.6F, 0.55F + RNG.nextFloat() * 0.1F);
                if (t > ARRIVE + 2 && t < ARRIVE + 40 && t % 4 == 0) CineSound.at("minecraft:item.brush.brushing.generic", l.at, 0.4F, 1.7F + RNG.nextFloat() * 0.3F);
            }
            l.souls.removeIf(s -> l.age - s.from() > ARRIVE + 16);
            if (l.age > l.until) it.remove();
        }
        for (var it = RISES.iterator(); it.hasNext(); ) {
            Rise r = it.next();
            if (++r.age > RISE_LIFE) it.remove();
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || (LEDGERS.isEmpty() && RISES.isEmpty())) return;
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        var pose = e.getPoseStack();
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick();
        for (Rise r : RISES) {
            float t = r.age + pt;
            float seal = t < 150 ? HelvarFx.ramp(t, 0, 40) : Mth.clamp((RISE_LIFE - t) / 30F, 0, 1);
            HelvarFx.sigil(pose, buffers, cam, r.pos, new Vec3(0, 0, 1), 3.8 * r.scale, seal, t);
            // the pillar: soul-light climbing out of the seal, high and then gone
            float tall = 15F * r.scale * HelvarFx.smooth(HelvarFx.ramp(t, 30, 62)) * (1 - HelvarFx.smooth(HelvarFx.ramp(t, 122, 150)));
            for (int i = 0; i < 26 && tall > 0.1F; i++) {
                float h = tall * i / 26F, a = 0.55F * (1 - i / 26F * 0.7F), rad = (0.6F + (float) Math.sin(t * 0.2F + i) * 0.1F) * r.scale;
                HelvarFx.light(pose, buffers, cam, r.pos.add(Math.sin(t * 0.25 + i * 0.7) * 0.45, h, Math.cos(t * 0.25 + i * 0.7) * 0.45), rad * 1.5F,
                        Draw.argb(a, 0.2F, 0.8F, 1F), HelvarFx.GLOW, t * 0.06F + i);
            }
            // Helvar's chains: out of the ring, drawn tight on what is coming up
            float pull = HelvarFx.ramp(t, 34, 60) * (1 - HelvarFx.ramp(t, 118, 132));
            if (pull > 0.01F) {
                Vec3 centre = r.pos.add(0, (0.5 + 2.2 * HelvarFx.smooth(HelvarFx.ramp(t, 42, 118))) * r.scale, 0);
                for (int i = 0; i < 6; i++) {
                    double ang = i * Math.PI / 3 + 0.3;
                    Vec3 ground = r.pos.add(Math.cos(ang) * 3.6 * r.scale, 0.15, Math.sin(ang) * 3.6 * r.scale);
                    HelvarFx.chain(pose, buffers, cam, ground, centre, Draw.argb(0.8F * pull, 0.3F, 0.85F, 1F), t + i * 3);
                }
            }
            // when it stands: a shockwave out of the seal
            if (t > 133 && t < 176) {
                float k = (t - 133) / 43F;
                var g = buffers.getBuffer(com.groid.cinematics.cinema.fx.CineRenderTypes.glow());
                Draw.ring(g, pose, cam, r.pos.add(0, 0.12, 0), k * 14F * r.scale, k * 14F * r.scale + 0.9F + k * 0.8F, 48, Draw.argb(0.8F * (1 - k), 0.5F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.6F, 1F));
            }
            buffers.endBatch();
        }
        for (Ledger l : LEDGERS) {
            float t = l.age + pt;
            l.follow(pt);
            float open = HelvarFx.smooth(HelvarFx.ramp(t, 0, 18));
            float alpha = Mth.clamp((l.until - t) / 25F, 0, 1);
            HelvarFx.ledger(pose, buffers, cam, l.at, l.front, open, alpha, l.entries, t, SIZE);
            // each soul: out of its body, up and across in an arc, into the page
            for (Soul s : l.souls) {
                float st = t - s.from();
                if (st <= 4 || st >= ARRIVE + 14) continue;
                float k = HelvarFx.smooth(HelvarFx.ramp(st, 4, ARRIVE));
                Vec3 a = s.corpse().add(0, 1.0, 0), c = s.corpse().add(0, 3.4, 0).add(l.front.scale(0.3)), b = l.target;
                for (int i = 0; i < 9; i++) {
                    float ki = Mth.clamp(k - i * 0.035F, 0, 1);
                    Vec3 p = a.scale((1 - ki) * (1 - ki)).add(c.scale(2 * ki * (1 - ki))).add(b.scale(ki * ki));
                    float fade = (1 - i / 9F) * (st < ARRIVE ? 1F : Mth.clamp((ARRIVE + 14 - st) / 14F, 0, 1));
                    int col = Draw.argb(0.9F * fade, 0.3F, 0.9F, 1F);
                    HelvarFx.light(pose, buffers, cam, p, (i == 0 ? 0.55F : 0.36F) * (1 + 0.15F * Mth.sin(st + i)), col, HelvarFx.GLOW, st * 0.1F);
                }
                if (st >= ARRIVE - 2 && st < ARRIVE + 10) {
                    float f = 1 - Math.abs(st - ARRIVE) / 10F;
                    HelvarFx.light(pose, buffers, cam, l.target, 1.4F * Math.max(0, f), Draw.argb(Math.max(0, f), 0.7F, 1F, 1F), HelvarFx.FLARE, st);
                }
            }
            buffers.endBatch();
        }
    }

    /** The ground shakes while a soul rises nearby. */
    @SubscribeEvent
    public static void shake(ViewportEvent.ComputeCameraAngles e) {
        var mc = Minecraft.getInstance();
        if (RISES.isEmpty() || mc.player == null) return;
        for (Rise r : RISES) {
            double d = mc.player.position().distanceTo(r.pos);
            float amp = r.age < 42 ? r.age / 42F * 0.7F : r.age < 135 ? 1.0F : Mth.clamp((RISE_LIFE - r.age) / 45F, 0, 1);
            float k = (float) Mth.clamp(1 - d / 34, 0, 1) * amp * 1.4F;
            if (k <= 0) continue;
            float t = (r.age + (float) e.getPartialTick()) * 1.7F;
            e.setPitch(e.getPitch() + Mth.sin(t * 2.1F) * 0.7F * k);
            e.setYaw(e.getYaw() + Mth.sin(t * 1.3F + 1F) * 0.7F * k);
            e.setRoll(e.getRoll() + Mth.sin(t * 1.9F + 2F) * 0.5F * k);
            return;
        }
    }
}
