package com.groid.cinematics.added.antarchy;

import com.groid.cinematics.added.antarchy.boss.BossCombatUtil;
import com.groid.cinematics.added.antarchy.client.AntarchyClientState;
import com.groid.cinematics.added.antarchy.client.renderer.*;
import com.groid.cinematics.added.antarchy.config.AntarchySettings;
import com.groid.cinematics.added.antarchy.effect.AntarchyEffects;
import com.groid.cinematics.added.antarchy.entity.royal.KingEntity;
import com.groid.cinematics.added.antarchy.lib.shake.client.CameraShake;
import com.groid.cinematics.added.antarchy.network.AntarchyNetwork;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: switches on the Antarchy Beasts (Antarchy by CraisinLord, with permission; docs/THIRD_PARTY.md), ported by tools/port_antarchy.py: Basilisk, Hercules
 * Beetle, King, Queen, Kraken, Manticore, Mantis, Nightmare, Spit Bug, Springbug, Stratoshark and Emperor Scorpion with their own AI, under
 * {@code groidcinematics:antarchy_*}. Nothing spawns them but {@code /groid antarchy summon}. This holds what the original's main classes did for them: the
 * registers, the event hooks (No Respite's sealed healing, paralysis, the bosses' magic-burst ward) and the client's renderers, camera shake and flash.
 * Not ported: items, taming and riding, the glimmer variants, the King's judgment menu and Royal Muster, the gravity and time-dilation systems.
 */
public final class AntarchyBoot {
    private AntarchyBoot() {}

    private static final Map<String, RegistryObject<? extends EntityType<?>>> SUMMONABLE = new LinkedHashMap<>();

    public static void init(IEventBus modBus) {
        AntarchyObjects.REGISTRY.register(modBus);
        AntarchySoundEvents.REGISTRY.register(modBus);
        AntarchyEffects.REGISTRY.register(modBus);
        com.groid.cinematics.added.antarchy.fx.AntarchyParticles.init(modBus);
        modBus.addListener(AntarchyObjects::attributes);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(AntarchyNetwork::register));
        MinecraftForge.EVENT_BUS.addListener(AntarchyBoot::noRespite);
        MinecraftForge.EVENT_BUS.addListener(AntarchyBoot::magicBurst);
        MinecraftForge.EVENT_BUS.addListener(AntarchyBoot::paralyzedAttack);
        MinecraftForge.EVENT_BUS.addListener(AntarchyBoot::paralyzedInteract);
        SUMMONABLE.put("basilisk", AntarchyObjects.BASILISK);
        SUMMONABLE.put("emperor_scorpion", AntarchyObjects.EMPEROR_SCORPION);
        SUMMONABLE.put("hercules_beetle", AntarchyObjects.HERCULES_BEETLE);
        SUMMONABLE.put("king", AntarchyObjects.KING);
        SUMMONABLE.put("kraken", AntarchyObjects.KRAKEN);
        SUMMONABLE.put("manticore", AntarchyObjects.MANTICORE);
        SUMMONABLE.put("mantis", AntarchyObjects.MANTIS);
        SUMMONABLE.put("nightmare", AntarchyObjects.NIGHTMARE);
        SUMMONABLE.put("queen", AntarchyObjects.QUEEN);
        SUMMONABLE.put("spit_bug", AntarchyObjects.SPIT_BUG);
        SUMMONABLE.put("springbug", AntarchyObjects.SPRINGBUG);
        SUMMONABLE.put("stratoshark", AntarchyObjects.STRATOSHARK);
        CineCommand.branch(AntarchyBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    // ---- the original's event hooks (AntarchyForgeEvents, its NoRespite mixin) ---------------------------------------------------------------

    /** The King's NO RESPITE decree seals healing round him (the original's RoyalNoRespiteMixin on LivingEntity.heal). */
    private static void noRespite(LivingHealEvent e) {
        if (KingEntity.blocksHealingAround(e.getEntity())) e.setCanceled(true);
    }

    /** handleBossMagicBurstMitigation: a spell-resistant boss takes at most a share of its health from magic bursts, per hit and per window; breaching it raises a ward. */
    private static void magicBurst(LivingHurtEvent event) {
        LivingEntity boss = event.getEntity();
        if (!boss.getType().is(AntarchyTags.Entities.SPELL_RESISTANT_BOSS) || !BossCombatUtil.isMagicBurstSource(event.getSource())) return;
        float maxHealth = boss.getMaxHealth();
        float amount = Math.min(event.getAmount(), maxHealth * (float) AntarchySettings.bossMagicPerHitCapFraction());
        float remainingBudget = BossCombatUtil.remainingWindowBudget(boss, maxHealth * (float) AntarchySettings.bossMagicWindowCapFraction());
        boolean breached = amount > remainingBudget;
        if (breached) amount = Math.max(0.0F, remainingBudget);
        BossCombatUtil.trackMagicBurstWindow(boss, amount, AntarchySettings.bossMagicWindowTicks());
        if (breached && BossCombatUtil.recordMagicWindowBreach(boss) >= AntarchySettings.bossMagicWardTriggerBreaches())
            BossCombatUtil.triggerMagicWard(boss, AntarchySettings.bossMagicWardDurationTicks());
        event.setAmount(amount);
    }

    private static boolean paralyzed(Player p) {
        return p.hasEffect(AntarchyEffects.PARALYZED.get());
    }

    private static void paralyzedAttack(AttackEntityEvent e) {
        if (paralyzed(e.getEntity())) e.setCanceled(true);
    }

    /** A paralysed player can not use, break or place anything (the original's six handlers in one). */
    private static void paralyzedInteract(PlayerInteractEvent e) {
        if (!e.isCancelable() || !paralyzed(e.getEntity())) return;
        if (e instanceof PlayerInteractEvent.RightClickBlock || e instanceof PlayerInteractEvent.RightClickItem
                || e instanceof PlayerInteractEvent.EntityInteract || e instanceof PlayerInteractEvent.EntityInteractSpecific) {
            e.setCancellationResult(InteractionResult.FAIL);
        }
        e.setCanceled(true);
    }

    // ---- /groid antarchy summon <mob> | cleanup ---------------------------------------------------------------------------------------------

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("antarchy");
        var summon = Commands.literal("summon");
        SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            Entity mob = type.get().spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
            if (mob == null) {
                src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                return 0;
            }
            if (mob instanceof Mob m) m.setPersistenceRequired();
            src.sendSuccess(() -> Component.literal("The " + name.replace('_', ' ') + " arrives."), true);
            return 1;
        })));
        d.then(summon);
        // dev: the King's and Queen's wounds (RoyalWounds): "wounds" prints them, "wound <part> <health>" lands a blow on a box (body, left_head, center_head, right_head, left_wing, right_wing)
        d.then(Commands.literal("wounds").executes(ctx -> royalWounds(ctx.getSource(), null, 0)));
        d.then(Commands.literal("wound").then(Commands.argument("part", com.mojang.brigadier.arguments.StringArgumentType.word())
                .then(Commands.argument("amount", com.mojang.brigadier.arguments.FloatArgumentType.floatArg(0)).executes(ctx -> royalWounds(ctx.getSource(),
                        com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "part"), com.mojang.brigadier.arguments.FloatArgumentType.getFloat(ctx, "amount"))))));
        // the bosses on the brain (docs/beasts/ANTARCHY.md): force a move by name on the nearest one; "list" names them
        d.then(Commands.literal("move").then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            String name = com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name");
            Entity best = null;
            for (Entity e : src.getLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(160), e -> e instanceof com.groid.cinematics.added.antarchy.brain.BrainBoss))
                if (best == null || knows(e, name) && !knows(best, name) || knows(e, name) == knows(best, name) && e.distanceToSqr(src.getPosition()) < best.distanceToSqr(src.getPosition())) best = e;   // the nearest that knows the move (not her manticore)
            if (!(best instanceof com.groid.cinematics.added.antarchy.brain.BrainBoss boss)) {
                src.sendFailure(Component.literal("No Antarchy boss within 160 blocks."));
                return 0;
            }
            if (name.equals("list")) {
                src.sendSuccess(() -> Component.literal(String.join(", ", boss.moveNames())), false);
                return 1;
            }
            // dev: a boss that has not picked anyone yet takes whoever forced the move
            if (best instanceof net.minecraft.world.entity.Mob m && m.getTarget() == null && src.getEntity() instanceof net.minecraft.world.entity.LivingEntity le) m.setTarget(le);
            if (!boss.forceMove(name)) {
                src.sendFailure(Component.literal("It cannot " + name + " now (no target, or no such move: " + String.join(", ", boss.moveNames()) + ")."));
                return 0;
            }
            return 1;
        })));
        root.then(d);
    }

    // ---- client: renderers (AntarchyForgeClient, cut down), camera shake and the judgment flash (AnthologyForgeClient) --------------------------

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::overlays);
            modBus.addListener((net.minecraftforge.client.event.RegisterParticleProvidersEvent e) -> e.registerSpriteSet(
                    com.groid.cinematics.added.antarchy.fx.AntarchyParticles.BLACK_SPARK, com.groid.cinematics.added.antarchy.client.particle.BlackSparkParticle.Provider::new));
            MinecraftForge.EVENT_BUS.addListener(Client::tick);
            MinecraftForge.EVENT_BUS.addListener(Client::camera);
            AntarchyClientState.init();
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(AntarchyObjects.STRATOSHARK.get(), StratosharkRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.KRAKEN.get(), KrakenRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.TENTACLE.get(), TentacleRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.MISSILE_SQUID.get(), MissileSquidRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.OCTOPUS_BOMB.get(), OctopusBombRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.NIGHTMARE.get(), NightmareRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.NIGHTMARE_PORTAL.get(), NightmarePortalRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.DIMENSIONAL_TEAR.get(), DimensionalTearRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.NIGHTMARE_BITE.get(), NightmareBiteRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.BASILISK.get(), BasiliskRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.ROYAL_BLACK_HOLE.get(), RoyalBlackHoleRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.SCORPION.get(), ScorpionRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.EMPEROR_SCORPION.get(), EmperorScorpionRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.MANTICORE.get(), ManticoreRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.HERCULES_BEETLE.get(), HerculesBeetleRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.MANTIS.get(), MantisRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.KING.get(), RoyalBossRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.QUEEN.get(), RoyalBossRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.ROYAL_BOLT.get(), RoyalBoltRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.ROYAL_ELEMENTAL_PROJECTILE.get(), RoyalElementalProjectileRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.ROYAL_ICE_SPIKE.get(), RoyalIceSpikeRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.SPRINGBUG.get(), SpringbugRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.SPIT_BUG.get(), SpitBugRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.SPIT_BUG_PROJECTILE.get(), SpitBugProjectileRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.TIME_FIELD.get(), NoopRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.PROP.get(), com.groid.cinematics.added.antarchy.client.renderer.AntarchyPropRenderer::new);
        }

        static void overlays(RegisterGuiOverlaysEvent e) {
            e.registerAboveAll("antarchy_king_judgment_flash", (gui, g, partialTick, w, h) -> AntarchyClientState.renderFlash(g));
        }

        static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            AntarchyClientState.tick();
            CameraShake.tick();
        }

        static void camera(ViewportEvent.ComputeCameraAngles e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                CameraShake.clear();
                return;
            }
            CameraShake.Angles a = CameraShake.angles(e.getCamera().getPosition(), (float) (mc.player.tickCount + e.getPartialTick()));
            if (a != null) {
                e.setYaw(e.getYaw() + a.yaw());
                e.setPitch(e.getPitch() + a.pitch());
                e.setRoll(e.getRoll() + a.roll());
            }
        }
    }

    private static int royalWounds(CommandSourceStack src, String part, float amount) {
        com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity best = null;
        for (Entity e : src.getLevel().getEntities((Entity) null, new net.minecraft.world.phys.AABB(src.getPosition(), src.getPosition()).inflate(160), e -> e instanceof com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity))
            if (best == null || e.distanceToSqr(src.getPosition()) < best.distanceToSqr(src.getPosition())) best = (com.groid.cinematics.added.antarchy.entity.royal.RoyalBossEntity) e;
        if (best == null) {
            src.sendFailure(Component.literal("No King or Queen within 160 blocks."));
            return 0;
        }
        var w = best.groid$wounds();
        if (part != null) {
            int i = com.groid.cinematics.added.antarchy.entity.royal.RoyalWounds.index(part);
            if (i < 0) {
                src.sendFailure(Component.literal("No such box: " + String.join(", ", com.groid.cinematics.added.antarchy.entity.royal.RoyalWounds.NAMES)));
                return 0;
            }
            w.hit(i, amount);
        }
        String out = w.describe();
        src.sendSuccess(() -> Component.literal(out), false);
        return 1;
    }

    private static boolean knows(Entity e, String move) {
        return e instanceof com.groid.cinematics.added.antarchy.brain.BrainBoss b && b.moveNames().contains(move);
    }
}
