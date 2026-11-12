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
        modBus.addListener(AntarchyObjects::attributes);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(AntarchyNetwork::register));
        // the five with our combat brain (docs/ANTARCHY_BEASTS.md): their blows go 75% through armour, as the KOTM beasts' do
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(() -> {
            for (var t : List.of(AntarchyObjects.KRAKEN, AntarchyObjects.KING, AntarchyObjects.QUEEN, AntarchyObjects.NIGHTMARE, AntarchyObjects.EMPEROR_SCORPION))
                com.groid.cinematics.added.kotm.fx.KotmArmor.pierces(t.get());
        }));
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

    private static int brainMove(CommandSourceStack src, String name) {
        net.minecraft.world.phys.Vec3 at = src.getPosition();
        Mob boss = src.getLevel().getEntitiesOfClass(Mob.class, new net.minecraft.world.phys.AABB(at, at).inflate(160), m -> m instanceof com.groid.cinematics.added.antarchy.brain.AntBrain.Host && m.isAlive())
                .stream().min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(at))).orElse(null);
        if (boss == null) {
            src.sendFailure(Component.literal("No Antarchy boss near."));
            return 0;
        }
        var brain = ((com.groid.cinematics.added.antarchy.brain.AntBrain.Host) boss).brain();
        if (name == null) {
            src.sendSuccess(() -> Component.literal(String.join(", ", brain.moveNames())), false);
            return 1;
        }
        if (boss.getTarget() == null && src.getEntity() instanceof net.minecraft.world.entity.LivingEntity l) boss.setTarget(l);
        if (!brain.runMove(name)) {
            src.sendFailure(Component.literal("No such move, or it has no target: " + String.join(", ", brain.moveNames())));
            return 0;
        }
        return 1;
    }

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
        // move <name>: the nearest boss runs that brain move now (docs/ANTARCHY_BEASTS.md); no name lists them
        d.then(Commands.literal("move").executes(ctx -> brainMove(ctx.getSource(), null))
                .then(Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> brainMove(ctx.getSource(), com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "name")))));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("antarchy_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Antarchy entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    // ---- client: renderers (AntarchyForgeClient, cut down), camera shake and the judgment flash (AnthologyForgeClient) --------------------------

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::overlays);
            MinecraftForge.EVENT_BUS.addListener(Client::tick);
            MinecraftForge.EVENT_BUS.addListener(Client::camera);
            AntarchyClientState.init();
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(AntarchyObjects.STRATOSHARK.get(), StratosharkRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.KRAKEN.get(), KrakenRenderer::new);
            e.registerEntityRenderer(AntarchyObjects.PROP.get(), com.groid.cinematics.added.antarchy.client.renderer.AntPropRenderer::new);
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
}
