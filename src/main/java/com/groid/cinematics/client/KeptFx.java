package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.bfb.helvar.client.HelvarFx;
import com.groid.cinematics.client.fx.Draw;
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

    private static final class Ledger {
        final Vec3 corpse, front, at, target;
        final boolean rogue;
        final List<HelvarFx.Entry> entries = new ArrayList<>();
        int age;

        Ledger(Vec3 corpse, Vec3 front, String mob, boolean rogue) {
            this.corpse = corpse;
            this.front = front;
            this.rogue = rogue;
            Vec3 right = new Vec3(front.z, 0, -front.x);
            at = corpse.add(right.scale(2.0)).add(front.scale(0.8)).add(0, 3.4, 0);
            target = at.add(right.scale(-0.9 * SIZE)).add(0, -0.65 * SIZE, 0).add(front.scale(0.05));
            List<String[]> old = new ArrayList<>(List.of(OLD));
            Collections.shuffle(old, RNG);
            for (int i = 0; i < 3; i++) entries.add(new HelvarFx.Entry(old.get(i)[0], old.get(i)[1], 6 + i * 3, FAINT, false, false));
            String name = rogue ? mob + ", risen to take my pages" : "Bearer of my banner: " + mob;
            entries.add(new HelvarFx.Entry(name, rogue ? "RETURNED" : "ENTERED", ARRIVE + 4, HelvarFx.INK, false, true));
        }
    }

    private static final int ARRIVE = 60;
    private static final float SIZE = 0.75F;

    private static final class Rise {
        final Vec3 pos;
        int age;

        Rise(Vec3 pos) {
            this.pos = pos;
        }
    }

    private static final List<Ledger> LEDGERS = new ArrayList<>();
    private static final List<Rise> RISES = new ArrayList<>();

    private KeptFx() {}

    /** One of the kept falls at {@code pos}: its ledger opens beside it, towards you. */
    public static void death(String mobKey, Vec3 pos, boolean rogue) {
        if (ClientScenes.running()) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Vec3 to = mc.player.position().subtract(pos);
        Vec3 front = new Vec3(to.x, 0, to.z);
        front = front.lengthSqr() < 0.01 ? new Vec3(0, 0, 1) : front.normalize();
        String mob = Component.translatable(mobKey).getString();
        LEDGERS.add(new Ledger(pos, front, mob, rogue));
        while (LEDGERS.size() > 4) LEDGERS.remove(0);
    }

    /** A rogue soul rises at {@code pos}. */
    public static void rise(Vec3 pos) {
        if (ClientScenes.running()) return;
        RISES.add(new Rise(pos));
        CineSound.at("minecraft:entity.warden.sonic_charge", pos, 3F, 0.5F);
        CineSound.at("minecraft:entity.wither.ambient", pos, 3F, 0.4F);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || Minecraft.getInstance().isPaused()) return;
        for (var it = LEDGERS.iterator(); it.hasNext(); ) {
            Ledger l = it.next();
            l.age++;
            if (l.age == 1) CineSound.at("minecraft:item.book.page_turn", l.at, 2F, 0.6F);
            if (l.age == 5) CineSound.at("minecraft:particle.soul_escape", l.corpse.add(0, 1, 0), 2F, 0.7F);
            if (l.age == ARRIVE - 2) CineSound.at("minecraft:block.enchantment_table.use", l.at, 2F, 0.55F);
            if (l.age > ARRIVE + 2 && l.age < ARRIVE + 50 && l.age % 3 == 0) CineSound.at("minecraft:item.brush.brushing.generic", l.at, 0.5F, 1.7F + RNG.nextFloat() * 0.3F);
            if (l.age > LEDGER_LIFE) it.remove();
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
            HelvarFx.sigil(pose, buffers, cam, r.pos, new Vec3(0, 0, 1), 3.8, seal, t);
            // the pillar: soul-light climbing out of the seal, high and then gone
            float tall = 15F * HelvarFx.smooth(HelvarFx.ramp(t, 30, 62)) * (1 - HelvarFx.smooth(HelvarFx.ramp(t, 122, 150)));
            for (int i = 0; i < 26 && tall > 0.1F; i++) {
                float h = tall * i / 26F, a = 0.55F * (1 - i / 26F * 0.7F), rad = 0.6F + (float) Math.sin(t * 0.2F + i) * 0.1F;
                HelvarFx.light(pose, buffers, cam, r.pos.add(Math.sin(t * 0.25 + i * 0.7) * 0.45, h, Math.cos(t * 0.25 + i * 0.7) * 0.45), rad * 1.5F,
                        Draw.argb(a, 0.2F, 0.8F, 1F), HelvarFx.GLOW, t * 0.06F + i);
            }
            // Helvar's chains: out of the ring, drawn tight on what is coming up
            float pull = HelvarFx.ramp(t, 34, 60) * (1 - HelvarFx.ramp(t, 118, 132));
            if (pull > 0.01F) {
                Vec3 centre = r.pos.add(0, 0.5 + 2.2 * HelvarFx.smooth(HelvarFx.ramp(t, 42, 118)), 0);
                for (int i = 0; i < 6; i++) {
                    double ang = i * Math.PI / 3 + 0.3;
                    Vec3 ground = r.pos.add(Math.cos(ang) * 3.6, 0.15, Math.sin(ang) * 3.6);
                    HelvarFx.chain(pose, buffers, cam, ground, centre, Draw.argb(0.8F * pull, 0.3F, 0.85F, 1F), t + i * 3);
                }
            }
            // when it stands: a shockwave out of the seal
            if (t > 133 && t < 176) {
                float k = (t - 133) / 43F;
                var g = buffers.getBuffer(com.groid.cinematics.client.fx.CineRenderTypes.glow());
                Draw.ring(g, pose, cam, r.pos.add(0, 0.12, 0), k * 14F, k * 14F + 0.9F + k * 0.8F, 48, Draw.argb(0.8F * (1 - k), 0.5F, 0.95F, 1F), Draw.argb(0, 0.2F, 0.6F, 1F));
            }
            buffers.endBatch();
        }
        for (Ledger l : LEDGERS) {
            float t = l.age + pt;
            float open = HelvarFx.smooth(HelvarFx.ramp(t, 0, 18));
            float alpha = Mth.clamp((LEDGER_LIFE - t) / 25F, 0, 1);
            HelvarFx.ledger(pose, buffers, cam, l.at, l.front, open, alpha, l.entries, t, SIZE);
            // the soul: out of the body, up and across in an arc, into the page
            float k = HelvarFx.smooth(HelvarFx.ramp(t, 4, ARRIVE));
            if (t > 4 && t < ARRIVE + 14) {
                Vec3 a = l.corpse.add(0, 1.0, 0), c = l.corpse.add(0, 3.4, 0).add(l.front.scale(0.3)), b = l.target;
                for (int i = 0; i < 9; i++) {
                    float ki = Mth.clamp(k - i * 0.035F, 0, 1);
                    Vec3 p = a.scale((1 - ki) * (1 - ki)).add(c.scale(2 * ki * (1 - ki))).add(b.scale(ki * ki));
                    float fade = (1 - i / 9F) * (t < ARRIVE ? 1F : Mth.clamp((ARRIVE + 14 - t) / 14F, 0, 1));
                    int col = Draw.argb(0.9F * fade, 0.3F, 0.9F, 1F);
                    HelvarFx.light(pose, buffers, cam, p, (i == 0 ? 0.55F : 0.36F) * (1 + 0.15F * Mth.sin(t + i)), col, HelvarFx.GLOW, t * 0.1F);
                }
                if (t >= ARRIVE - 2 && t < ARRIVE + 10) {
                    float f = 1 - Math.abs(t - ARRIVE) / 10F;
                    HelvarFx.light(pose, buffers, cam, l.target, 1.4F * Math.max(0, f), Draw.argb(Math.max(0, f), 0.7F, 1F, 1F), HelvarFx.FLARE, t);
                }
                buffers.endBatch();
            }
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
