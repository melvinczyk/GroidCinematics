package com.groid.cinematics.added.lab.iron;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** GROID: a fiery burst (flame, smoke, an explosion puff) where Iron's drew its own. */
public class FieryExplosionParticlesPacket {
    private final Vec3 pos;
    private final float radius;

    public FieryExplosionParticlesPacket(Vec3 pos, float radius) { this.pos = pos; this.radius = radius; }

    public FieryExplosionParticlesPacket(FriendlyByteBuf buf) { this.pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble()); this.radius = buf.readFloat(); }

    public void toBytes(FriendlyByteBuf buf) { buf.writeDouble(pos.x); buf.writeDouble(pos.y); buf.writeDouble(pos.z); buf.writeFloat(radius); }

    public boolean handle(Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            var r = level.random;
            level.addParticle(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y, pos.z, 0, 0, 0);
            int n = (int) (radius * 25);
            for (int i = 0; i < n; i++) {
                Vec3 v = new Vec3(r.nextGaussian(), r.nextGaussian(), r.nextGaussian()).normalize().scale(radius * 0.12 * (0.5 + r.nextDouble()));
                level.addParticle(i % 3 == 0 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.FLAME, pos.x, pos.y, pos.z, v.x, v.y, v.z);
            }
        }));
        return true;
    }
}
