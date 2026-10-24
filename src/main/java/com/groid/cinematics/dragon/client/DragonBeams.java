package com.groid.cinematics.dragon.client;

import com.groid.cinematics.core.titan.client.TitanBolts;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * The void beams on screen: the dragon's breath beam from its real mouth (the posed head, {@link DragonAnimState#head}) to where it is
 * aimed, and the crystals' bolts; each opens and closes over a few ticks and burns the ground where it lands. The pillars that burst out
 * of the ground are drawn by {@link TitanBolts} with this beam.
 */
public final class DragonBeams {
    private static final class Beam {
        Vec3 at;
        Vec3 aim;
        float width;
        boolean on = true;
        float open;
    }

    private static final Map<Integer, Beam> BEAMS = new HashMap<>();

    private DragonBeams() {}

    static void init() {
        MinecraftForge.EVENT_BUS.addListener(DragonBeams::render);
        MinecraftForge.EVENT_BUS.addListener(DragonBeams::tick);
        TitanBolts.look(TitanBolts.DRAGON, (by, pose, source, partial, width, length) ->
                DragonBeamDraw.draw(pose, source, width, length, by.tickCount + partial, 1F));
    }

    public static void receive(int entity, boolean on, double x, double y, double z, float width) {
        Beam b = BEAMS.get(entity);
        if (!on) {
            if (b != null) b.on = false;
            return;
        }
        if (b == null) BEAMS.put(entity, b = new Beam());
        b.on = true;
        b.aim = new Vec3(x, y, z);
        if (b.at == null) b.at = b.aim;
        b.width = width;
    }

    private static Vec3 origin(Entity e, float partial) {
        if (e instanceof EnderDragon) {
            Vec3 h = DragonAnimState.head(e.getId());
            if (h != null) return h;
        }
        return e.getPosition(partial).add(0, 1.2, 0);
    }

    private static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BEAMS.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) {
            BEAMS.clear();
            return;
        }
        for (Iterator<Map.Entry<Integer, Beam>> it = BEAMS.entrySet().iterator(); it.hasNext(); ) {
            Beam b = it.next().getValue();
            b.open = Mth.clamp(b.open + (b.on ? 0.25F : -0.2F), 0, 1);
            if (!b.on && b.open <= 0) {
                it.remove();
                continue;
            }
            // the aim eases toward the server's (sent every other tick)
            b.at = b.at.lerp(b.aim, 0.5);
            if (b.on && level.random.nextInt(2) == 0) {
                level.addParticle(ParticleTypes.END_ROD, b.at.x, b.at.y + 0.3, b.at.z, (level.random.nextDouble() - 0.5) * 0.4, 0.25, (level.random.nextDouble() - 0.5) * 0.4);
                level.addParticle(ParticleTypes.DRAGON_BREATH, b.at.x, b.at.y + 0.2, b.at.z, (level.random.nextDouble() - 0.5) * 0.2, 0.05, (level.random.nextDouble() - 0.5) * 0.2);
            }
        }
    }

    private static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BEAMS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        for (var en : BEAMS.entrySet()) {
            Entity e = mc.level.getEntity(en.getKey());
            Beam b = en.getValue();
            if (e == null || b.at == null) continue;
            Vec3 from = origin(e, partial);
            Vec3 d = b.at.subtract(from);
            float len = (float) d.length();
            if (len < 0.1F) continue;
            float open = b.open * b.open * (3 - 2 * b.open);
            pose.pushPose();
            pose.translate(from.x - cam.x, from.y - cam.y, from.z - cam.z);
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z)));
            pose.mulPose(Axis.XP.rotation((float) -Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))));
            pose.mulPose(Axis.ZP.rotationDegrees(45F));
            DragonBeamDraw.draw(pose, source, b.width * (0.4F + 0.6F * open), len, mc.level.getGameTime() + partial, open);
            pose.popPose();
        }
        source.endBatch();
    }
}
