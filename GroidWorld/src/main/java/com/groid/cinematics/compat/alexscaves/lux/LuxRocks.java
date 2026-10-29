package com.groid.cinematics.compat.alexscaves.lux;

import com.github.alexmodguy.alexscaves.server.entity.item.TephraEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.LuxtructosaurusEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * The real things the Luxtructosaurus throws: the mod's own tephra boulders (drawn by Alex's Caves, its own model) and falling blocks of
 * primordial magma, basalt and torn-up floor. Each is followed until it lands, and what happens where it lands is ours: the tephra's own
 * blast (which breaks blocks) never goes off, and a falling block never sets itself down as a block.
 */
public final class LuxRocks {
    /** What happens where a thrown thing comes down. */
    interface Impact {
        void land(ServerLevel level, Vec3 at);
    }

    /** One thing in the air: the entity, what happens when it lands (null: nothing), and the tick it is given up on. */
    private static final class Flight {
        final Entity e;
        final Impact impact;
        final long deadline;
        /** Magma blocks: true damage to whatever they pass through, once each (0: none). */
        float bite;
        final java.util.Set<Entity> bitten = new java.util.HashSet<>();

        Flight(Entity e, Impact impact, long deadline) {
            this.e = e;
            this.impact = impact;
            this.deadline = deadline;
        }
    }

    /** Marks a tephra as ours (kept on the entity, so one saved in an unloaded chunk still never blasts blocks when it comes back). */
    private static final String ROCK = "GroidLuxRock";
    private static final List<Flight> FLIGHTS = new ArrayList<>();
    /** Health a falling block of magma takes off whatever it hits (nothing turns it aside). */
    private static final float MAGMA_BITE = 0.5F;

    private LuxRocks() {}

    /**
     * One of the mod's tephra boulders, {@code scale} big (its model grows with it), from {@code from} along {@code dir} at {@code speed}; with
     * {@code arcTo} it bends toward that entity in its first second, as the mod's own do. {@code impact} runs where it comes down.
     */
    static TephraEntity tephra(ServerLevel level, LuxtructosaurusEntity m, Vec3 from, Vec3 dir, float speed, float scale, Entity arcTo, Impact impact) {
        TephraEntity t = new TephraEntity(level, m);
        t.setPos(from.x, from.y, from.z);
        t.setMaxScale(scale);
        t.setScale(scale);
        if (arcTo != null) t.setArcingTowards(arcTo.getUUID());
        t.shoot(dir.x, dir.y, dir.z, speed, 0F);
        t.getPersistentData().putBoolean(ROCK, true);
        level.addFreshEntity(t);
        FLIGHTS.add(new Flight(t, impact, level.getGameTime() + 160));
        return t;
    }

    /**
     * A falling block of {@code state} from the block {@code at} (which must be air: vanilla clears the block it starts in), moving at {@code vel}.
     * It never becomes a block; {@code hurt} &gt; 0 makes it hurt what it lands on ({@code hurt} per block fallen, at most {@code hurtMax}, both times its attack damage).
     * Null if the start is not air.
     */
    static FallingBlockEntity chunk(ServerLevel level, BlockPos at, BlockState state, Vec3 vel, float hurt, float hurtMax, Impact impact) {
        if (!level.getBlockState(at).isAir() || !level.isLoaded(at)) return null;
        FallingBlockEntity fb = FallingBlockEntity.fall(level, at, state);
        fb.disableDrop();
        fb.dropItem = false;
        boolean magma = state.is(com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry.PRIMAL_MAGMA.get());
        float atk = LuxFight.attack(LuxFight.nearestBoss(level, Vec3.atCenterOf(at)));        // its live attack damage, as its blows are
        if (hurt > 0 && !magma) fb.setHurtsEntities(hurt * atk, Math.max(1, Math.round(hurtMax * atk)));
        fb.setDeltaMovement(vel);
        fb.hurtMarked = true;                                        // its velocity to the client now, not at its next position update
        Flight f = new Flight(fb, impact, level.getGameTime() + 200);
        if (hurt > 0 && magma) f.bite = MAGMA_BITE;                  // magma is true damage, as standing on it is
        FLIGHTS.add(f);
        return fb;
    }

    /**
     * The starting velocity that takes a falling block from {@code from} to {@code to} in {@code ticks}, by its own physics (0.04 a tick down,
     * then 2% drag, as {@link FallingBlockEntity#tick} does), so it lands where it is thrown.
     */
    static Vec3 lob(Vec3 from, Vec3 to, int ticks) {
        double a = 0, c = 0, v = -0.04;
        for (int n = 0; n < ticks; n++) {
            a += Math.pow(0.98, n);                                  // how far one unit of starting speed carries
            c += v;                                                  // how far gravity alone carries (starting still)
            v = v * 0.98 - 0.04;
        }
        Vec3 d = to.subtract(from);
        Vec3 vel = new Vec3(d.x / a, (d.y - c) / a, d.z / a);
        return vel.length() > 3.2 ? vel.normalize().scale(3.2) : vel;
    }

    /** Followed every tick by the fight: a thing gone from the world has landed (or broke on a wall), one in the air too long is dropped. */
    static void tick(ServerLevel level, long now) {
        if (FLIGHTS.isEmpty()) return;
        List<Runnable> landed = new ArrayList<>();
        for (var it = FLIGHTS.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            if (f.e.level() != level) continue;
            if (f.e.isRemoved()) {
                it.remove();
                // discarded is how both come down (or break on a wall); unloaded with its chunk, it simply goes
                if (f.e.getRemovalReason() == Entity.RemovalReason.DISCARDED && f.impact != null) {
                    Vec3 at = f.e.position();                         // where it came down (its position stays with it once gone)
                    landed.add(() -> f.impact.land(level, at));
                }
                continue;
            }
            if (now > f.deadline) {
                it.remove();
                f.e.discard();
                continue;
            }
            if (f.bite > 0)
                for (var v : LuxFight.foes(level, f.e.position(), 1.2, 1.5))
                    if (f.e.getBoundingBox().inflate(0.2).intersects(v.getBoundingBox()) && f.bitten.add(v)) LuxFight.magmaHurt(level, null, v, f.bite);
        }
        landed.forEach(Runnable::run);                                // after the loop: an impact may throw more
    }

    /**
     * Every tephra the boss throws is ours, the ones its own roar rains down too (LuxtructosaurusEntity.tick): their blast breaks blocks, and four of
     * our moves are roars. Taken over as they appear; where they land, a blast that hurts and breaks nothing ({@link LuxMoves#tephraBlast}).
     */
    @SubscribeEvent
    public static void onJoin(net.minecraftforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof TephraEntity t) || !(event.getLevel() instanceof ServerLevel level) || t.getPersistentData().getBoolean(ROCK)) return;
        if (!(t.getOwner() instanceof LuxtructosaurusEntity m)) return;
        t.getPersistentData().putBoolean(ROCK, true);
        float scale = t.getMaxScale();
        FLIGHTS.add(new Flight(t, (lv, at) -> LuxMoves.tephraBlast(lv, m, at, scale), level.getGameTime() + 200));
    }

    @SubscribeEvent
    public static void onStopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        FLIGHTS.clear();
    }

    /** Our tephra: its own blast is cancelled (it breaks blocks); it passes through the boss that threw it; where it hits is ours. */
    @SubscribeEvent
    public static void onImpact(ProjectileImpactEvent event) {
        if (!(event.getProjectile() instanceof TephraEntity t) || !t.getPersistentData().getBoolean(ROCK) || !(t.level() instanceof ServerLevel level)) return;
        event.setCanceled(true);
        if (event.getRayTraceResult() instanceof EntityHitResult eh) {
            Entity x = eh.getEntity();
            if (x instanceof LuxtructosaurusEntity || x instanceof PartEntity<?> pe && pe.getParent() instanceof LuxtructosaurusEntity || x instanceof TephraEntity
                    || x instanceof Player p && (p.isCreative() || p.isSpectator())) return;
        }
        Vec3 at = event.getRayTraceResult().getLocation();
        Impact impact = null;
        for (var it = FLIGHTS.iterator(); it.hasNext(); ) {
            Flight f = it.next();
            if (f.e == t) {
                impact = f.impact;
                it.remove();
                break;
            }
        }
        t.discard();
        if (impact != null) impact.land(level, at);
    }
}
