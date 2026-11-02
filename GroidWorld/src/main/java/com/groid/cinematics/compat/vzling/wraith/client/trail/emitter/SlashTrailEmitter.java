package com.groid.cinematics.compat.vzling.wraith.client.trail.emitter;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.groid.cinematics.compat.vzling.wraith.client.trail.Trail;
import com.groid.cinematics.compat.vzling.wraith.client.trail.TrailEmitter;
import com.groid.cinematics.compat.vzling.wraith.client.trail.TrailManager;
import com.groid.cinematics.compat.vzling.wraith.client.trail.TrailPoint;
import com.groid.cinematics.compat.vzling.wraith.client.util.ModelAnchorUtil;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import vzling.lib.client.renderer.VzlingRenderType;

@OnlyIn(Dist.CLIENT)
public class SlashTrailEmitter implements TrailEmitter<LivingEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/soul_slash_trail.png");
    private static final double MAX_SEGMENT = 0.08D;
    private static final int MAX_SUBDIVISIONS = 16;
    private final float red;
    private final float green;
    private final float blue;
    private final int lifetime;
    private final float width;
    private final int lengthTicks;
    private final float retractStep;
    private final String groupA;
    private final String groupB;
    private final List<SlashTrailEmitter.Sample> samples = new ArrayList();
    private int age;
    private float windowStart;
    private float windowStep = 1.0F;
    private boolean retracting;

    public SlashTrailEmitter(LivingEntity entity, int r, int g, int b, int lifetime, float width, String groupA, String groupB) {
        this.red = (float)r / 255.0F;
        this.green = (float)g / 255.0F;
        this.blue = (float)b / 255.0F;
        this.lifetime = lifetime;
        this.width = width;
        this.lengthTicks = AnkaMobsConfig.SLASH_TRAIL_LENGTH.get();
        this.retractStep = (float)this.lengthTicks / (float)((Integer)AnkaMobsConfig.SLASH_TRAIL_RETRACT.get()).intValue();
        this.groupA = groupA;
        this.groupB = groupB;
        ModelAnchorUtil.request(entity.getId(), groupA, groupB);
    }

    public Object key() {
        return this.groupA + ":" + this.groupB;
    }

    public void tick(LivingEntity entity, Trail trail) {
        if (this.age++ < this.lifetime) {
            this.windowStep = 1.0F;
            this.windowStart = (float)this.age - (float)this.lengthTicks;
        } else {
            this.retracting = true;
            this.windowStep = this.retractStep;
            this.windowStart += this.retractStep;
        }

        this.samples.removeIf((sample) -> sample.time() < this.windowStart);
    }

    public void frame(LivingEntity entity, Trail trail, float partialTicks) {
        if (!this.retracting) {
            SlashTrailEmitter.Edge edge = this.getEdge(entity);
            if (edge != null) {
                this.samples.add(new SlashTrailEmitter.Sample((float)this.age + partialTicks, edge));
            }
        }

        float tail = this.windowStart + this.windowStep * partialTicks;
        List<SlashTrailEmitter.Edge> edges = new ArrayList();

        for(SlashTrailEmitter.Sample sample : this.samples) {
            if (sample.time() >= tail) {
                edges.add(sample.edge());
            }
        }

        trail.clear();
        if (edges.size() < 2) {
            trail.setLength(0.0F);
        } else {
            float length = 0.0F;
            Vec3 previous = null;

            for(int i = 0; i < edges.size() - 1; ++i) {
                SlashTrailEmitter.Edge e0 = (SlashTrailEmitter.Edge)edges.get(Math.max(i - 1, 0));
                SlashTrailEmitter.Edge e1 = (SlashTrailEmitter.Edge)edges.get(i);
                SlashTrailEmitter.Edge e2 = (SlashTrailEmitter.Edge)edges.get(i + 1);
                SlashTrailEmitter.Edge e3 = (SlashTrailEmitter.Edge)edges.get(Math.min(i + 2, edges.size() - 1));
                int steps = subdivisions(e1, e2);

                for(int s = 0; s < steps; ++s) {
                    TrailPoint point = this.point(edgeAt(e0, e1, e2, e3, (double)s / (double)steps));
                    trail.update(point);
                    if (previous != null) {
                        length += (float)previous.distanceTo(point.pos());
                    }

                    previous = point.pos();
                }
            }

            TrailPoint head = this.point((SlashTrailEmitter.Edge)edges.get(edges.size() - 1));
            trail.update(head);
            if (previous != null) {
                length += (float)previous.distanceTo(head.pos());
            }

            trail.setLength(length);
        }
    }

    private static int subdivisions(SlashTrailEmitter.Edge from, SlashTrailEmitter.Edge to) {
        return Mth.clamp((int)Math.ceil(from.mid().distanceTo(to.mid()) / 0.08D), 1, 16);
    }

    private TrailPoint point(SlashTrailEmitter.Edge edge) {
        return TrailPoint.fixed(edge.inner(this.width), edge.outer(this.width)).color(this.red, this.green, this.blue, 1.0F);
    }

    private static SlashTrailEmitter.Edge edgeAt(SlashTrailEmitter.Edge e0, SlashTrailEmitter.Edge e1, SlashTrailEmitter.Edge e2, SlashTrailEmitter.Edge e3, double t) {
        double t0 = 0.0D;
        double t1 = t0 + knot(e0.mid(), e1.mid());
        double t2 = t1 + knot(e1.mid(), e2.mid());
        double t3 = t2 + knot(e2.mid(), e3.mid());
        double time = t1 + (t2 - t1) * t;
        return new SlashTrailEmitter.Edge(interpolate(e0.from(), e1.from(), e2.from(), e3.from(), t0, t1, t2, t3, time), interpolate(e0.to(), e1.to(), e2.to(), e3.to(), t0, t1, t2, t3, time));
    }

    private static double knot(Vec3 from, Vec3 to) {
        return Math.pow(Math.max(from.distanceTo(to), 1.0E-4D), 0.5D);
    }

    private static Vec3 interpolate(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, double t0, double t1, double t2, double t3, double t) {
        Vec3 a1 = lerp(p0, p1, (t - t0) / (t1 - t0));
        Vec3 a2 = lerp(p1, p2, (t - t1) / (t2 - t1));
        Vec3 a3 = lerp(p2, p3, (t - t2) / (t3 - t2));
        Vec3 b1 = lerp(a1, a2, (t - t0) / (t2 - t0));
        Vec3 b2 = lerp(a2, a3, (t - t1) / (t3 - t1));
        return lerp(b1, b2, (t - t1) / (t2 - t1));
    }

    private static Vec3 lerp(Vec3 from, Vec3 to, double progress) {
        return from.add(to.subtract(from).scale(progress));
    }

    public int getLight(LivingEntity entity) {
        return 15728880;
    }

    public RenderType getRenderType(LivingEntity entity, Trail trail) {
        return VzlingRenderType.trail(TEXTURE);
    }

    public boolean shouldRemove(LivingEntity entity, Trail trail) {
        boolean remove = entity.isRemoved() || this.retracting && this.samples.size() < 2;
        if (remove) {
            ModelAnchorUtil.release(entity.getId(), this.groupA, this.groupB);
        }

        return remove;
    }

    @Nullable
    private SlashTrailEmitter.@Nullable Edge getEdge(LivingEntity owner) {
        Vec3[] captured = ModelAnchorUtil.captured(owner.getId(), this.groupA, this.groupB);
        return captured != null && captured[0] != null && captured[1] != null ? new SlashTrailEmitter.Edge(captured[0], captured[1]) : null;
    }

    private static record Edge(Vec3 from, Vec3 to) {
        private Vec3 mid() {
            return this.from.add(this.to).scale(0.5D);
        }

        private Vec3 inner(float width) {
            return this.mid().subtract(this.to.subtract(this.from).scale((double)width * 0.5D));
        }

        private Vec3 outer(float width) {
            return this.mid().add(this.to.subtract(this.from).scale((double)width * 0.5D));
        }
    }

    @OnlyIn(Dist.CLIENT)
    public static class Provider implements ParticleProvider<SlashTrailParticleOptions> {
        public Particle createParticle(@NotNull SlashTrailParticleOptions options, @NotNull ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
            Entity entity = level.getEntity(options.getEntityId());
            if (entity instanceof LivingEntity living) {
                TrailManager.add(living, new SlashTrailEmitter(living, options.getR(), options.getG(), options.getB(), options.getLifetime(), options.getWidth(), options.getGroupA(), options.getGroupB()));
            }

            return null;
        }
    }

    private static record Sample(float time, SlashTrailEmitter.Edge edge) {
    }
}
