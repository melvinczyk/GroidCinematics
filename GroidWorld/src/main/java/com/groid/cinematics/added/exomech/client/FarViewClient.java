/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.vertex.BufferBuilder
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.MultiBufferSource$BufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderDispatcher
 *  net.minecraft.network.syncher.SynchedEntityData$DataValue
 *  net.minecraft.util.Mth
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.material.FogType
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ClientPlayerNetworkEvent$LoggingOut
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.opengl.GL11
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.ExoProjectileEntity;
import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.MechEntity;
import com.groid.cinematics.added.exomech.MechPart;
import com.groid.cinematics.added.exomech.client.ShaderPackCompat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid="groidcinematics", value={Dist.CLIENT})
public final class FarViewClient {
    private static final Map<Integer, Proxy> PROXIES = new HashMap<Integer, Proxy>();
    private static final Set<Integer> RECEIVED = new HashSet<Integer>();
    private static final MultiBufferSource.BufferSource BUFFERS = MultiBufferSource.immediate((BufferBuilder)new BufferBuilder(262144));
    private static ClientLevel level;
    private static long sequence;
    private static int clock;
    private static boolean rendering;

    public static boolean rendering() {
        return rendering;
    }

    static MechEntity sourceMech(int id) {
        MechEntity m;
        Entity entity;
        MechEntity m2;
        if (level == null) {
            return null;
        }
        Entity real = level.getEntity(id);
        if (real instanceof MechEntity && level.hasChunkAt((m2 = (MechEntity)real).blockPosition())) {
            return m2;
        }
        Proxy proxy = PROXIES.get(id);
        return proxy != null && (entity = proxy.entity) instanceof MechEntity ? (m = (MechEntity)entity) : null;
    }

    static Collection<MechEntity> atmosphereMechs() {
        MechEntity m;
        FarViewClient.world();
        HashMap<Integer, MechEntity> result = new HashMap<Integer, MechEntity>();
        if (level == null) {
            return result.values();
        }
        for (Proxy proxy : PROXIES.values()) {
            Entity entity = proxy.entity;
            if (!(entity instanceof MechEntity)) continue;
            m = (MechEntity)entity;
            result.put(m.getId(), m);
        }
        for (Entity e : level.entitiesForRendering()) {
            if (!(e instanceof MechEntity)) continue;
            m = (MechEntity)e;
            result.put(m.getId(), m);
        }
        return result.values();
    }

    private static void clear() {
        PROXIES.clear();
        RECEIVED.clear();
        sequence = Long.MIN_VALUE;
        clock = 0;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        FarViewClient.clear();
        level = null;
    }

    private static void world() {
        ClientLevel current = Minecraft.getInstance().level;
        if (level != current) {
            FarViewClient.clear();
            level = current;
        }
    }

    private static <T> SynchedEntityData.DataValue<T> initial(Entity entity, SynchedEntityData.DataValue<T> value) {
        T original = entity.getEntityData().get(value.serializer().createAccessor(value.id()));
        return new SynchedEntityData.DataValue<T>(value.id(), value.serializer(), value.serializer().copy(original));
    }

    public static void accept(FarViewNetwork.Frame frame) {
        FarViewClient.world();
        if (level == null || !level.dimension().location().equals(frame.dimension())) {
            return;
        }
        if (frame.first()) {
            sequence = frame.sequence();
            RECEIVED.clear();
        }
        if (sequence != frame.sequence()) {
            return;
        }
        for (FarViewNetwork.Snapshot snapshot : frame.entities()) {   // GROID: by hand (CFR lost the switch's assignment; FernFlower's logic)
            RECEIVED.add(snapshot.id());
            Proxy proxy = PROXIES.get(snapshot.id());
            boolean fresh = proxy == null || !proxy.entity.getUUID().equals(snapshot.uuid());
            if (fresh) {
                Entity made = switch (snapshot.kind()) {
                    case 0 -> GeneratedMod.MECH.get().create(level);
                    case 1 -> GeneratedMod.PROJECTILE.get().create(level);
                    default -> GeneratedMod.EFFECT.get().create(level);
                };
                if (made == null) continue;
                made.setId(snapshot.id());
                made.setUUID(snapshot.uuid());
                made.moveTo(snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch());
                made.setOldPosAndRot();
                proxy = new Proxy(made);
                PROXIES.put(snapshot.id(), proxy);
            }
            final Entity entity = proxy.entity;
            if (entity instanceof MechEntity mech) {
                mech.applyFarViewMetadata(snapshot.arena(), snapshot.maximum());
            }
            HashSet<Integer> current = new HashSet<Integer>();
            ArrayList<SynchedEntityData.DataValue<?>> values = new ArrayList<>(snapshot.data());
            for (SynchedEntityData.DataValue<?> value : snapshot.data()) {
                current.add(value.id());
                proxy.defaults.computeIfAbsent(value.id(), id -> FarViewClient.initial(entity, value));
            }
            for (int id2 : proxy.previous) {
                if (!current.contains(id2)) values.add(proxy.defaults.get(id2));
            }
            entity.getEntityData().assignValues(values);
            proxy.previous = current;
            proxy.updated = clock;
            if (fresh) {
                entity.tick();
                entity.setOldPosAndRot();
                if (entity instanceof MechEntity mech) {
                    for (MechPart part : mech.getParts()) part.setOldPosAndRot();
                }
                continue;
            }
            entity.lerpTo(snapshot.x(), snapshot.y(), snapshot.z(), snapshot.yaw(), snapshot.pitch(), 2, false);
        }
        if (frame.last()) {
            PROXIES.keySet().removeIf(id -> !RECEIVED.contains(id));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        FarViewClient.world();
        if (level == null || Minecraft.getInstance().isPaused()) {
            return;
        }
        ++clock;
        PROXIES.values().removeIf(p -> clock - p.updated > 40);
        for (Proxy proxy : PROXIES.values()) {
            proxy.entity.setOldPosAndRot();
            proxy.entity.tick();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        LivingEntity living;
        Entity entity;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || ShaderPackCompat.shadowPass()) {
            return;
        }
        FarViewClient.world();
        if (level == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        HashMap<Integer, Entity> draw = new HashMap<Integer, Entity>();
        for (Proxy proxy : PROXIES.values()) {
            draw.put(proxy.entity.getId(), proxy.entity);
        }
        for (Entity entity2 : level.entitiesForRendering()) {
            if (!FarViewNetwork.supported(entity2) || !level.hasChunkAt(entity2.blockPosition())) continue;
            draw.put(entity2.getId(), entity2);
        }
        if (draw.isEmpty()) {
            return;
        }
        Vec3 camera = event.getCamera().getPosition();
        float partial = event.getPartialTick();
        Matrix4f original = new Matrix4f((Matrix4fc)RenderSystem.getProjectionMatrix());
        boolean depthClamp = GL11.glIsEnabled((int)34383);
        Matrix4f extended = new Matrix4f((Matrix4fc)original);
        float near = original.m32() / (original.m22() - 1.0f);
        float far = 3072.0f;
        if (Float.isFinite(near) && near > 0.0f && original.m23() == -1.0f) {
            extended.m22(-(far + near) / (far - near));
            extended.m32(-2.0f * far * near / (far - near));
        }
        Frustum frustum = new Frustum(event.getPoseStack().last().pose(), extended);
        frustum.prepare(camera.x, camera.y, camera.z);
        float fogStart = RenderSystem.getShaderFogStart();
        float fogEnd = RenderSystem.getShaderFogEnd();
        boolean clearAir = event.getCamera().getFluidInCamera() == FogType.NONE && (!((entity = event.getCamera().getEntity()) instanceof LivingEntity) || !(living = (LivingEntity)entity).hasEffect(MobEffects.BLINDNESS) && !living.hasEffect(MobEffects.DARKNESS));
        rendering = true;
        try {
            GL11.glEnable((int)34383);
            if (clearAir) {
                RenderSystem.setShaderFogStart((float)Math.max(fogStart, 1740.8f));
                RenderSystem.setShaderFogEnd((float)Math.max(fogEnd, far));
            }
            EntityRenderDispatcher dispatcher = mc.getEntityRenderDispatcher();
            ArrayList<Entity> ordered = new ArrayList<Entity>(draw.values());
            ordered.sort(Comparator.<Entity>comparingDouble(e -> e.distanceToSqr(camera)).reversed());
            for (Entity entity3 : ordered) {
                if (entity3.isRemoved() || !FarViewNetwork.inRange(FarViewNetwork.bounds(entity3), camera.x, camera.y, camera.z) || !dispatcher.shouldRender(entity3, frustum, camera.x, camera.y, camera.z)) continue;
                Vec3 position = entity3.getPosition(partial);
                int light = level.hasChunkAt(entity3.blockPosition()) ? dispatcher.getPackedLightCoords(entity3, partial) : 0xF000F0;
                dispatcher.render(entity3, position.x - camera.x, position.y - camera.y, position.z - camera.z, Mth.rotLerp((float)partial, (float)entity3.yRotO, (float)entity3.getYRot()), partial, event.getPoseStack(), (MultiBufferSource)BUFFERS, light);
            }
            BUFFERS.endBatch();
        }
        finally {
            rendering = false;
            if (!depthClamp) {
                GL11.glDisable((int)34383);
            }
            RenderSystem.setShaderFogStart((float)fogStart);
            RenderSystem.setShaderFogEnd((float)fogEnd);
        }
    }

    private FarViewClient() {
    }

    static {
        sequence = Long.MIN_VALUE;
    }

    private static final class Proxy {
        final Entity entity;
        final Map<Integer, SynchedEntityData.DataValue<?>> defaults = new HashMap();
        Set<Integer> previous = Set.of();
        int updated;

        Proxy(Entity entity) {
            this.entity = entity;
        }
    }
}

