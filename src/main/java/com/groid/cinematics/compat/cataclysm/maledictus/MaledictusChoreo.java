package com.groid.cinematics.compat.cataclysm.maledictus;

import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.cinema.perform.Ease;
import com.groid.cinematics.cinema.perform.Track;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Where Maledictus is, and which way he faces, through the Rising: the server walks him (he is held with no AI, so nothing else
 * would) along a path laid out from the scene's beats and where you stand. In the stone's own frame: {@code f} along the
 * line from the stone to you, {@code r} to its right. The client plays his walk from his real movement, so his feet keep up.
 * <pre>
 *  emerge  hangs in the air over the stone, in the roar; scans the hall; sinks to the floor
 *  walk    to you, slowly: stops {@link #STAND_OFF} short of you, there through the death on your hands
 *  away    turns his back and trudges back to the stone: the debt
 *  spin    turns on you
 *  stride  at you again for the challenge; springs back as he calls for the dead
 * </pre>
 */
final class MaledictusChoreo {
    /** How near he comes to you (blocks), and the nearest he will ever be asked to come to the stone's side of you. */
    static final double STAND_OFF = 3.3;

    private final ServerLevel level;
    private final Vec3 anchor, front, right;
    private final float faceYaw;
    private final boolean hover;
    private final int downTick;
    private double groundY;
    /** f (blocks along the stone-to-you line), lift (blocks above the floor), yaw offset from facing you (degrees). */
    private final Track f, lift, turn;

    MaledictusChoreo(ServerLevel level, Vec3 anchor, Player near, MaledictusBeats.Rise b, boolean hover) {
        this.level = level;
        this.anchor = anchor;
        this.hover = hover;
        this.downTick = b.down;
        Vec3 d = near == null ? new Vec3(0, 0, 1) : near.position().subtract(anchor);
        double dist = Math.sqrt(d.x * d.x + d.z * d.z);
        if (dist < 1e-3) {
            d = new Vec3(0, 0, 1);
            dist = 1;
        }
        this.front = new Vec3(d.x / dist, 0, d.z / dist);
        this.right = new Vec3(-front.z, 0, front.x);
        this.faceYaw = (float) (Mth.atan2(front.z, front.x) * Mth.RAD_TO_DEG) - 90F;
        this.groundY = anchor.y;
        double s = Mth.clamp(dist - STAND_OFF, 1.6, 12), s2 = Mth.clamp(dist - STAND_OFF - 0.4, 1.4, 12), home = Math.min(0.9, s * 0.4);
        // along the line to you
        f = Track.of()
                .key(b.walk, 0)
                .key(b.dead + 2, (float) s, Ease.INOUT)
                .key(b.away + 22, (float) s)
                .key(b.atStone, (float) home, Ease.INOUT)
                .key(b.stride, (float) home)
                .key(b.point - 6, (float) s2, Ease.INOUT)
                .key(b.leap, (float) s2)
                .key(b.land, (float) Math.max(0.6, s2 - 3.4), Ease.OUT)
                .build();
        // above the floor: hung in the air over the stone, then sinking; the spring back
        lift = Track.of()
                .key(b.emerge, hover ? 2.0F : 0F)
                .key(b.down, hover ? 2.0F : 0F)
                .key(b.settle, 0F, Ease.INOUT)
                .key(b.leap, 0F)
                .key(b.leap + 8, 0.9F, Ease.OUT)
                .key(b.land, 0F, Ease.IN)
                .build();
        // which way he faces: searching the hall, then you; his back to you on the way to the stone; round on you at the debt
        turn = Track.of()
                .key(b.emerge, 0)
                .key(b.scan, 0)
                .key(b.scan + 14, -38, Ease.INOUT)
                .key(b.scan + 30, 34, Ease.INOUT)
                .key(b.settle, 0, Ease.INOUT)
                .key(b.away, 0)
                .key(b.away + 26, 180, Ease.INOUT)
                .key(b.spin, 180)
                .key(b.spin + 14, 360, Ease.SNAP)
                .build();
    }

    float yawAt(int t) {
        return faceYaw + turn.at(t);
    }

    /** Puts him where he is at scene tick {@code t}. */
    void tick(Maledictus_Entity m, int t) {
        double fv = f.at(t);
        double x = anchor.x + front.x * fv, z = anchor.z + front.z * fv;
        double target = floor(x, z, anchor.y);
        groundY += (target - groundY) * (Math.abs(target - groundY) > 1.2 ? 1.0 : 0.4);
        double y = groundY + lift.at(t);
        if (hover && t < downTick) y += 0.1 * Math.sin(t * 0.14);
        m.setPos(x, y, z);
        m.setDeltaMovement(Vec3.ZERO);
        m.fallDistance = 0;
        float yaw = yawAt(t);
        m.setYRot(yaw);
        m.setYBodyRot(yaw);
        m.setYHeadRot(yaw);
        m.setXRot(0);
    }

    /** The floor under (x, z): the top of the first solid block down from just above {@code ref}. */
    private double floor(double x, double z, double ref) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(ref) + 2, Mth.floor(z));
        for (int i = 0; i < 8; i++, p.move(0, -1, 0)) {
            VoxelShape shape = level.getBlockState(p).getCollisionShape(level, p);
            if (shape.isEmpty()) continue;
            double top = p.getY() + shape.max(net.minecraft.core.Direction.Axis.Y);
            if (top <= ref + 2.4) return top;
        }
        return ref;
    }

}
