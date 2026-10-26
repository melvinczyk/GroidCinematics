package com.groid.cinematics.gear.armor.power.client;

import com.groid.cinematics.core.net.CineNetwork;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The powers' borrowed models ({@link CineNetwork.PowerActor}): a boss mod's own entity (the Roaring Knight's blades, his slashes) made on
 * the client only, never joining the world, aged so its own animation plays, moved along its path and drawn where it is. It strikes
 * nothing: that is done on the server by the power that sent it.
 */
public final class PowerActors {
    private static final class Actor {
        final CineNetwork.PowerActor spec;
        final Entity body;
        int age;

        Actor(CineNetwork.PowerActor spec, Entity body) {
            this.spec = spec;
            this.body = body;
        }

        Vec3 at(float t) {
            float k = Mth.clamp((t - spec.still()) / Math.max(1F, spec.move()), 0, 1);
            k = k * k;  // they set off slowly and strike fast
            return spec.from().lerp(spec.to(), k);
        }
    }

    private static final List<Actor> ACTORS = new ArrayList<>();

    private PowerActors() {}

    public static void add(CineNetwork.PowerActor spec) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(spec.type()));
        if (type == null || !ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(spec.type()))) return;
        Entity body;
        try {
            body = type.create(level);
        } catch (Exception e) {
            return;
        }
        if (body == null) return;
        body.setYRot(spec.yaw());
        body.yRotO = spec.yaw();
        if (body instanceof net.minecraft.world.entity.LivingEntity l) {
            l.yBodyRot = l.yBodyRotO = l.yHeadRot = l.yHeadRotO = spec.yaw();
        }
        body.setPos(spec.from());
        body.xo = spec.from().x;
        body.yo = spec.from().y;
        body.zo = spec.from().z;
        ACTORS.add(new Actor(spec, body));
        while (ACTORS.size() > 96) ACTORS.remove(0);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ACTORS.isEmpty() || Minecraft.getInstance().isPaused()) return;
        var level = Minecraft.getInstance().level;
        for (Iterator<Actor> it = ACTORS.iterator(); it.hasNext(); ) {
            Actor a = it.next();
            if (level == null || a.body.level() != level || ++a.age > a.spec.life()) {
                it.remove();
                continue;
            }
            Vec3 now = a.at(a.age);
            a.body.xo = a.body.getX();
            a.body.yo = a.body.getY();
            a.body.zo = a.body.getZ();
            a.body.setPos(now);
            a.body.tickCount = a.age;
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ACTORS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        var buffers = mc.renderBuffers().bufferSource();
        PoseStack pose = e.getPoseStack();
        Vec3 cam = e.getCamera().getPosition();
        float pt = e.getPartialTick();
        for (Actor a : ACTORS) {
            Vec3 at = a.at(a.age + pt);
            pose.pushPose();
            pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
            float s = a.spec.scale();
            if (s != 1F) pose.scale(s, s, s);
            try {
                mc.getEntityRenderDispatcher().getRenderer(a.body).render(a.body, a.spec.yaw(), pt, pose, buffers, 0xF000F0);
            } catch (Exception ignored) {
                // a model that cannot be drawn off the world: nothing shown, nothing broken
            }
            pose.popPose();
        }
        buffers.endBatch();
    }
}
