/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Holder
 *  net.minecraft.core.Position
 *  net.minecraft.core.Vec3i
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.ClipContext
 *  net.minecraft.world.level.ClipContext$Block
 *  net.minecraft.world.level.ClipContext$Fluid
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.RenderShape
 *  net.minecraft.world.level.block.SoundType
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.bestiary.ability;

import com.groid.cinematics.added.bestiary.ability.Casts;
import com.groid.cinematics.added.bestiary.ability.PowerBlock;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.ColossusIce;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class Craft {
    private Craft() {
    }

    static void fly(ServerLevel l, ParticleOptions o, Vec3 at, Vec3 v) {
        l.sendParticles(o, at.x, at.y, at.z, 0, v.x, v.y, v.z, 1.0);
    }

    static void puff(ServerLevel l, ParticleOptions o, Vec3 at, int n, double spread, double speed) {
        l.sendParticles(o, at.x, at.y, at.z, n, spread, spread * 0.6, spread, speed);
    }

    static void sound(ServerLevel l, Vec3 at, SoundEvent s, float volume, float pitch) {
        l.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, volume, pitch);
    }

    static void sound(ServerLevel l, Vec3 at, Holder<SoundEvent> s, float volume, float pitch) {
        l.playSound(null, at.x, at.y, at.z, (SoundEvent)s.value(), SoundSource.PLAYERS, volume, pitch);
    }

    static boolean tooth(ServerLevel l, Player p, BlockPos q, int h, int life) {
        int n;
        for (n = 0; n < h; ++n) {
            BlockPos r = q.above(n);
            BlockState s = l.getBlockState(r);
            if (!p.mayInteract((Level)l, r) || !s.isAir() && !Beasts.soft((BlockGetter)l, r, s)) break;
        }
        return n > 0 && ColossusIce.stabFor(l, q, n, (Block)ColossusIce.SAND_SPIKE.get(), life);
    }

    static void smash(ServerLevel l, Vec3 at) {
        l.levelEvent(2013, BlockPos.containing((Position)at), 750);
    }

    static void groundSound(ServerLevel l, Vec3 at, float volume, float pitch) {
        BlockState g = Craft.top(l, at);
        if (g == null) {
            return;
        }
        SoundType st = g.getSoundType();
        l.playSound(null, at.x, at.y, at.z, st.getBreakSound(), SoundSource.PLAYERS, volume * st.getVolume(), pitch * st.getPitch());
    }

    static BlockState top(ServerLevel l, Vec3 at) {
        BlockPos b = Craft.surface(l, at);
        return b == null ? null : l.getBlockState(b);
    }

    public static BlockPos surface(ServerLevel l, Vec3 at) {
        BlockPos b = BlockPos.containing((Position)at);
        for (int dy = 2; dy >= -4; --dy) {
            BlockPos q = b.offset(0, dy, 0);
            BlockState s = l.getBlockState(q);
            if (!s.isFaceSturdy((BlockGetter)l, q, Direction.UP) || !l.getBlockState(q.above()).getCollisionShape((BlockGetter)l, q.above()).isEmpty()) continue;
            return Craft.heavable(s) ? q.immutable() : null;
        }
        return null;
    }

    private static boolean heavable(BlockState s) {
        return !s.isAir() && s.getRenderShape() == RenderShape.MODEL && s.getFluidState().isEmpty() && !s.hasBlockEntity();
    }

    static void heave(ServerLevel l, BlockPos q, BlockState s, double h, float tilt, int up, int down) {
        Craft.heave(l, q, s, h, tilt, up, 0, down);
    }

    public static void heave(ServerLevel l, BlockPos q, BlockState s, double h, float tilt, int up, int hold, int down) {
        float yaw = l.random.nextFloat() * 4.0f - 2.0f;
        float ax = (l.random.nextFloat() - 0.5f) * 2.0f * tilt;
        float az = (l.random.nextFloat() - 0.5f) * 2.0f * tilt;
        Craft.heave(l, q, s, h, new Quaternionf().rotationXYZ(ax * ((float)Math.PI / 180), yaw * ((float)Math.PI / 180), az * ((float)Math.PI / 180)), up, hold, down);
    }

    static void heave(ServerLevel l, BlockPos q, BlockState s, double h, Quaternionf tip, int up, int hold, int down) {
        Vec3 at = Vec3.atCenterOf((Vec3i)q);
        PowerBlock b = PowerBlock.spawn(l, s, at, up + hold + down + 3);
        if (b == null) {
            return;
        }
        Vector3f size = new Vector3f(1.004f);
        b.pose(new Quaternionf(), size, PowerBlock.Pivot.CENTRE, 0);
        Casts.run(l, t -> {
            if (!b.isAlive()) {
                return true;
            }
            if (t == 1) {
                b.pose(new Quaternionf((Quaternionfc)tip), size, PowerBlock.Pivot.CENTRE, up).to(at.add(0.0, h, 0.0), up);
            }
            if (t == 1 + up + hold) {
                b.pose(new Quaternionf(), size, PowerBlock.Pivot.CENTRE, down).to(at, down);
            }
            return t > up + hold + down;
        });
    }

    static void quake(ServerLevel l, Vec3 c, double r0, double r1, double speed, double height) {
        HashSet done = new HashSet();
        int y = Mth.floor((double)c.y);
        Casts.run(l, t -> {
            double inner = r0 + (double)(t - 1) * speed;
            double outer = Math.min(r1, inner + speed);
            int R2 = (int)Math.ceil(outer);
            for (int dx = -R2; dx <= R2; ++dx) {
                for (int dz = -R2; dz <= R2; ++dz) {
                    BlockPos q;
                    BlockPos col;
                    double d = Math.sqrt(dx * dx + dz * dz);
                    if (d < inner || d >= outer || !done.add((col = BlockPos.containing((double)(c.x + (double)dx), (double)y, (double)(c.z + (double)dz))).asLong()) || (q = Craft.surface(l, Vec3.atBottomCenterOf((Vec3i)col))) == null || l.random.nextInt(9) == 0) continue;
                    double k = 1.0 - (d - r0) / Math.max(0.1, r1 - r0);
                    Craft.heave(l, q, l.getBlockState(q), height * (0.45 + 0.55 * k) * (0.75 + l.random.nextDouble() * 0.5), 10.0f + 14.0f * (float)k, 2, 4);
                    if (l.random.nextInt(3) != 0) continue;
                    l.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, l.getBlockState(q)), (double)q.getX() + 0.5, (double)q.getY() + 1.05, (double)q.getZ() + 0.5, 3, 0.3, 0.05, 0.3, 0.15);
                }
            }
            if (t % 2 == 1) {
                Craft.groundSound(l, c, 0.9f, 0.7f + (float)inner * 0.03f);
            }
            return outer >= r1;
        });
    }

    static void furrow(ServerLevel l, Vec3 a, Vec3 dir, double length, double width, double speed, double height) {
        HashSet done = new HashSet();
        Vec3 d = dir.multiply(1.0, 0.0, 1.0).normalize();
        Vec3 side = new Vec3(-d.z, 0.0, d.x);
        Casts.run(l, t -> {
            double s0 = (double)(t - 1) * speed;
            double s1 = Math.min(length, (double)t * speed);
            for (double s = s0; s < s1; s += 0.5) {
                for (double w = -width / 2.0; w <= width / 2.0 + 0.001; w += 0.5) {
                    Vec3 at = a.add(d.scale(s)).add(side.scale(w));
                    BlockPos q = Craft.surface(l, at);
                    if (q == null || !done.add(q.asLong())) continue;
                    double k = 1.0 - Math.abs(w) / Math.max(0.5, width / 2.0 + 0.5);
                    Craft.heave(l, q, l.getBlockState(q), height * (0.5 + 0.5 * k) * (0.8 + l.random.nextDouble() * 0.4), 12.0f, 2, 5);
                }
            }
            return s1 >= length;
        });
    }

    static final class Gaze {
        Vec3 pos;
        Vec3 eye;
        Vec3 look;
        float yRot;
        float xRot;

        Gaze(Player p) {
            this.read(p);
        }

        Gaze read(Player p) {
            if (this.eye == null || !p.isSpectator()) {
                this.pos = p.position();
                this.eye = p.getEyePosition();
                this.look = p.getLookAngle();
                this.yRot = p.getYRot();
                this.xRot = p.getXRot();
            }
            return this;
        }

        Vec3 flat() {
            return Vec3.directionFromRotation((float)0.0f, (float)this.yRot);
        }

        Vec3 hand() {
            Vec3 f = this.flat();
            Vec3 right = new Vec3(f.z, 0.0, -f.x);
            return this.eye.add(this.look.scale(0.5)).add(right.scale(0.38)).add(0.0, -0.4, 0.0);
        }

        Vec3 aim(ServerLevel l, Entity by, double reach) {
            return l.clip(new ClipContext(this.eye, this.eye.add(this.look.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, by)).getLocation();
        }
    }
}

