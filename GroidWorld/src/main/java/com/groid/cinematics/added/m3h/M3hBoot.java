package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.client.renderer.*;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: switches on the M3H monsters (Monster Hunter: Heaven and Hell by its MCreator author, docs/THIRD_PARTY.md), ported 1:1 by tools/port_m3h.py: the original
 * entities, AI procedures, hitboxes, projectiles and effects, under {@code groidcinematics:m3h_*}. Nothing spawns them but {@code /groid m3h summon}. This holds what
 * the original's main class did for them: its registers and its server work queue ({@link #queueServerWork}).
 */
public final class M3hBoot {
    private M3hBoot() {}

    /**
     * GROID tuning: how much faster than the original the monsters move, animate and land their queued blows (the attacks' {@link #queueServerWork} delays and
     * their slowness shrink by it; tools/port_m3h.py writes it into the ported code). 1 is the original.
     */
    public static final float SPEED = 2.0F;
    /** GROID: how much bigger than the original (fitted) size they are drawn and boxed, and how far round their target each blow reaches. */
    public static final float SCALE = 1.5F;   // tools/port_m3h.py SPEED must match (the attack clocks are scaled at port time)

    /**
     * GROID: how hard a monster's blows land: its attack-damage attribute over the base of 1 the port gives it (Bulldrome, Popo and Bullfango keep the original's
     * base, their melee is their attack). Anything that raises the attribute (a command, a pack's scaling, a difficulty mod) raises every attack, projectile and
     * wild assault with it. 1 for anything that is not an M3H monster.
     */
    public static float power(net.minecraft.world.entity.Entity e) {
        if (!(e instanceof net.minecraft.world.entity.LivingEntity l) || !isMonster(e)) return 1F;
        var a = l.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        return a == null || a.getBaseValue() <= 0 ? 1F : (float) (a.getValue() / a.getBaseValue());
    }

    /** {@link #power} of the nearest M3H monster (a wild assault's hitbox has no owner of its own: it is spawned at its monster's feet). */
    public static float powerNear(net.minecraft.world.level.LevelAccessor world, double x, double y, double z) {
        var c = new net.minecraft.world.phys.Vec3(x, y, z);
        return world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(16), M3hBoot::isMonster).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(c))).map(M3hBoot::power).orElse(1F);
    }

    private static boolean isMonster(net.minecraft.world.entity.Entity e) {
        return SUMMONABLE.values().stream().anyMatch(t -> t.get() == e.getType());
    }

    /** GROID: how close a monster comes before it strikes, squared, centre to centre: its edge within a block of the target's (the original's reach stopped it well short). */
    public static double reachSqr(net.minecraft.world.entity.Entity mob, net.minecraft.world.entity.Entity target) {
        double r = mob.getBbWidth() * 0.5 + target.getBbWidth() * 0.5 + 1.0;
        return r * r;
    }

    /**
     * GROID: the monsters' leap, aimed. The original shoved it toward a point 10 blocks along its view at half that distance a tick (40 blocks of flight, past
     * its target); here it jumps as high (1 block a tick up) and far enough to come down at the target's edge: in the air a mob keeps 0.91 of its speed a tick, so
     * over the ~25 ticks of the jump it travels about 10.4 times its starting speed.
     */
    public static void leap(net.minecraft.world.entity.Entity e) {
        net.minecraft.world.entity.LivingEntity t = e instanceof net.minecraft.world.entity.Mob m ? m.getTarget() : null;
        if (t == null) {
            e.push(0, 1.0D, 0);
            return;
        }
        double dx = t.getX() - e.getX(), dz = t.getZ() - e.getZ(), d = Math.sqrt(dx * dx + dz * dz);
        double go = Math.max(0, d - e.getBbWidth() * 0.5 - t.getBbWidth() * 0.5);
        double v = Math.min(2.5D, go / 10.4D);
        if (d > 1.0E-3) e.push(dx / d * v, 1.0D, dz / d * v);
        else e.push(0, 1.0D, 0);
        e.hurtMarked = true;
    }

    /** GROID: in a move: the originals freeze a monster with Slowness X for each attack, roar and leap (the brutal moves too), or a stun holds it. */
    public static boolean busy(net.minecraft.world.entity.LivingEntity e) {
        var slow = e.getEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN);
        return (slow != null && slow.getAmplifier() >= 10) || e.hasEffect(M3hMobEffects.STUN.get());
    }

    /** GROID: the box the game culls by: the body's, grown by what the moves throw the model through (leaps up, lunges along). */
    public static net.minecraft.world.phys.AABB cullBox(net.minecraft.world.entity.Entity e) {
        double w = e.getBbWidth() + 6, h = e.getBbHeight() * 2 + 10;
        return e.getBoundingBox().inflate(w, h, w);
    }

    /** What {@code /groid m3h summon} can name. */
    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        M3hEntities.REGISTRY.register(modBus);
        M3hMobEffects.REGISTRY.register(modBus);
        M3hSounds.REGISTRY.register(modBus);
        M3hParticles.REGISTRY.register(modBus);
        modBus.addListener(M3hEntities::attributes);
        MinecraftForge.EVENT_BUS.addListener(M3hBoot::tick);
        MinecraftForge.EVENT_BUS.addListener(M3hAnimations::onTick);
        SUMMONABLE.put("arzuros", M3hEntities.ARZUROS);
        SUMMONABLE.put("barioth", M3hEntities.BARIOTH);
        SUMMONABLE.put("basarios", M3hEntities.BASARIOS);
        SUMMONABLE.put("bulldrome", M3hEntities.BULLDROME);
        SUMMONABLE.put("nargacuga", M3hEntities.NARGACUGA);
        SUMMONABLE.put("plesioth", M3hEntities.PLESIOTH);
        SUMMONABLE.put("popo", M3hEntities.POPO);
        SUMMONABLE.put("rhenokaika", M3hEntities.RHENOKAIKA);
        SUMMONABLE.put("tetsucabra", M3hEntities.TETSUCABRA);
        SUMMONABLE.put("uragaan", M3hEntities.URAGAAN);
        SUMMONABLE.put("zamtrios", M3hEntities.ZAMTRIOS);
        CineCommand.branch(M3hBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            modBus.addListener(Client::renderers);
            modBus.addListener(M3hParticles::providers);
        });
    }

    // ---- the original's server work queue (MhheavenandhellMod.queueServerWork) ----------------------------------------------------------

    private static final Collection<AbstractMap.SimpleEntry<Runnable, Integer>> WORK = new ConcurrentLinkedQueue<>();

    public static void queueServerWork(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) WORK.add(new AbstractMap.SimpleEntry<>(action, Math.max(1, Math.round(tick / SPEED))));
    }

    /** GROID: the same queue in plain server ticks (not scaled by SPEED): per-tick work such as a grab's hold. */
    public static void queueServerTicks(int tick, Runnable action) {
        if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER) WORK.add(new AbstractMap.SimpleEntry<>(action, Math.max(1, tick)));
    }

    private static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        List<AbstractMap.SimpleEntry<Runnable, Integer>> due = new ArrayList<>();
        WORK.forEach(w -> {
            w.setValue(w.getValue() - 1);
            if (w.getValue() == 0) due.add(w);
        });
        due.forEach(w -> w.getKey().run());
        WORK.removeAll(due);
    }

    // ---- /groid m3h summon <mob> | cleanup ------------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("m3h");
        var summon = Commands.literal("summon");
        SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
            return 1;
        })));
        d.then(summon);
        // /groid m3h brutal <move>: the nearest M3H monster runs one of its brutal moves now
        d.then(Commands.literal("brutal").then(Commands.argument("move", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
            String move = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "move");
            var pos = ctx.getSource().getPosition();
            var m = ctx.getSource().getLevel().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(pos, pos).inflate(96),
                    x -> com.groid.cinematics.added.m3h.brutal.Brutal.names(x).contains(move)).stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(pos))).orElse(null);
            if (m == null || !com.groid.cinematics.added.m3h.brutal.Brutal.force(m, move)) {
                ctx.getSource().sendFailure(Component.literal("No M3H monster near with the move " + move + "."));
                return 0;
            }
            return 1;
        })));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("m3h_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " M3H entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    // ---- renderers (the original's MhheavenandhellModEntityRenderers, cut down) -----------------------------------------------------------

    private static final class Client {
        @SuppressWarnings({"unchecked", "rawtypes"})
        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(M3hEntities.ARZUROS.get(), ArzurosRenderer::new);
            e.registerEntityRenderer(M3hEntities.BARIOTH.get(), BariothRenderer::new);
            e.registerEntityRenderer(M3hEntities.BASARIOS.get(), BasariosRenderer::new);
            e.registerEntityRenderer(M3hEntities.BULLDROME.get(), BulldromeRenderer::new);
            e.registerEntityRenderer(M3hEntities.BULLFANGO.get(), BullfangoRenderer::new);
            e.registerEntityRenderer(M3hEntities.NARGACUGA.get(), NargacugaRenderer::new);
            e.registerEntityRenderer(M3hEntities.PLESIOTH.get(), PlesiothRenderer::new);
            e.registerEntityRenderer(M3hEntities.POPO.get(), PopoRenderer::new);
            e.registerEntityRenderer(M3hEntities.RHENOKAIKA.get(), RhenokaikaRenderer::new);
            e.registerEntityRenderer(M3hEntities.TETSUCABRA.get(), TetsucabraRenderer::new);
            e.registerEntityRenderer(M3hEntities.URAGAAN.get(), UragaanRenderer::new);
            e.registerEntityRenderer(M3hEntities.ZAMTRIOS.get(), ZamtriosRenderer::new);
            e.registerEntityRenderer(M3hEntities.TORNADO.get(), TornadoRenderer::new);
            e.registerEntityRenderer(M3hEntities.ARZU_WA_HITBOX.get(), ArzuWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.BARI_WA_HITBOX.get(), BariWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.BASAR_WA_HITBOX.get(), BasarWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.NARGA_WA_HITBOX.get(), NargaWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.PLES_WA_HITBOX.get(), PlesWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.RHENO_WA_HITBOX.get(), RhenoWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.TETSU_WA_HITBOX.get(), TetsuWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.URAG_WA_HITBOX.get(), UragWAHitboxRenderer::new);
            e.registerEntityRenderer(M3hEntities.ZAM_WA_HITBOX.get(), ZamWAHitboxRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.NARGACUGA_BULLET.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.STRONG_FIREBALL.get(), ThrownItemRenderer::new);
            e.registerEntityRenderer((EntityType) M3hEntities.WIND_BALL.get(), ThrownItemRenderer::new);
        }
    }
}
