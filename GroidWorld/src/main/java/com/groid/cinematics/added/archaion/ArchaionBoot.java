package com.groid.cinematics.added.archaion;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.groid.cinematics.added.archaion.client.animations.*;
import com.groid.cinematics.added.archaion.client.misc.AncientKeepClientData;
import com.groid.cinematics.added.archaion.client.misc.BossbarRenderers;
import com.groid.cinematics.added.archaion.client.misc.ClientBossBarData;
import com.groid.cinematics.added.archaion.client.misc.LODSoundInstance;
import com.groid.cinematics.added.archaion.client.models.*;
import com.groid.cinematics.added.archaion.client.renderers.*;
import com.groid.cinematics.added.archaion.entities.*;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import com.groid.cinematics.added.archaion.entities.projectile.*;
import com.groid.cinematics.added.archaion.network.ACNetwork;
import com.groid.cinematics.added.archaion.registry.*;
import com.groid.cinematics.core.command.CineCommand;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * GROID: switches on the ported Archaion ("Archaion" 1.21.1-1.4.4 by Ratrod, NeoForge, All Rights Reserved, ported to Forge 1.20.1 with the author's permission;
 * docs/notices/NOTICE-archaion.txt): the Last of Deepslate and his Archaics (Slated, Wight, Brave, Deepslate Sentinel, Haunter, Grimoray), the Ancient Keep dungeon and its
 * blocks. Not ported: its items (the Echo Mace, Echo's Grace, Echo Charge, Impact Pearl), trial spawners and vaults, its Effekseer particles (aaa_particles is
 * replaced by vanilla bursts, {@code fx/}), the datagen, the Keep's world generation (it is placed by command or by a Memory) and the structure fog.
 * Registered from {@code HandMobs.init}. Commands: {@code /groid archaion summon|wake|cleanup|keep}.
 */
public final class ArchaionBoot {
    private ArchaionBoot() {}

    public static void init(IEventBus modBus) {
        ACBlocks.BLOCK.register(modBus);
        ACItems.ITEM.register(modBus);
        ACEffects.MOB_EFFECT.register(modBus);
        ACSounds.SOUND_EVENT.register(modBus);
        ACBlockEntities.BLOCK_ENTITIES.register(modBus);
        ACEntityTypes.ENTITY_TYPE.register(modBus);
        ACEntityDataSerializers.ENTITY_DATA_SERIALIZERS.register(modBus);
        ACStructureProcessorTypes.STRUCTURE_PROCESSOR.register(modBus);
        modBus.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(ACNetwork::register));
        modBus.addListener(ArchaionBoot::attributes);
        MinecraftForge.EVENT_BUS.addListener(ArchaionBoot::tickActions);
        MinecraftForge.EVENT_BUS.addListener(ArchaionBoot::armorBreak);
        CineCommand.branch(ArchaionBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(ACEntityTypes.LAST_OF_DEEPSLATE.get(), LastOfDeepslate.createAttributes().build());
        event.put(ACEntityTypes.BRAVE.get(), Brave.createAttributes().build());
        event.put(ACEntityTypes.SLATED.get(), Slated.createAttributes().build());
        event.put(ACEntityTypes.WIGHT.get(), Wight.createAttributes().build());
        event.put(ACEntityTypes.DEEPSLATE_SENTINEL.get(), DeepslateSentinel.createAttributes().build());
        event.put(ACEntityTypes.GRIMORAY.get(), Grimoray.createAttributes().build());
        event.put(ACEntityTypes.HAUNTER.get(), Haunter.createAttributes().build());
    }

    /** The standalone mod mixed this into LivingEntity#aiStep: its action managers tick on the server for every ACEntity that has AI. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void tickActions(LivingEvent.LivingTickEvent event) {
        LivingEntity self = event.getEntity();
        if (self.level().isClientSide() || !(self instanceof ACEntity ac)) return;
        if (self instanceof net.minecraft.world.entity.Mob mob && mob.isNoAi()) return;
        for (Object m : ac.getActionManagers()) ((com.groid.cinematics.added.archaion.api.entity.ActionManager) m).tick();
    }

    /** Armor Break (the Last of Deepslate's blows): 7.5% more damage taken per level. */
    private static void armorBreak(LivingHurtEvent event) {
        MobEffectInstance ab = event.getEntity().getEffect(ACEffects.ARMOR_BREAK.get());
        if (ab != null) event.setAmount(event.getAmount() / (1.0f - 0.075f * (ab.getAmplifier() + 1)));
    }

    private static EntityType<?> type(String name) {
        return switch (name) {
            case "lod" -> ACEntityTypes.LAST_OF_DEEPSLATE.get();
            case "brave" -> ACEntityTypes.BRAVE.get();
            case "slated" -> ACEntityTypes.SLATED.get();
            case "wight" -> ACEntityTypes.WIGHT.get();
            case "sentinel" -> ACEntityTypes.DEEPSLATE_SENTINEL.get();
            case "grimoray" -> ACEntityTypes.GRIMORAY.get();
            case "haunter" -> ACEntityTypes.HAUNTER.get();
            default -> null;
        };
    }

    private static final List<String> NAMES = List.of("lod", "brave", "slated", "wight", "sentinel", "grimoray", "haunter");

    /** {@code /groid archaion summon <name>|wake|cleanup|keep} (operators; for testing the fight and placing the dungeon). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("archaion");
        d.then(Commands.literal("summon").then(Commands.argument("name", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(NAMES, b))
                .executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    EntityType<?> t = type(StringArgumentType.getString(ctx, "name"));
                    if (t == null) { src.sendFailure(Component.literal("One of " + NAMES)); return 0; }
                    Entity e = t.spawn(src.getLevel(), BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
                    if (e == null) { src.sendFailure(Component.literal("Could not spawn it.")); return 0; }
                    src.sendSuccess(() -> Component.literal("Summoned " + e.getName().getString() + "."), true);
                    return 1;
                })));
        d.then(Commands.literal("wake").executes(ctx -> {
            int n = 0;
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e instanceof LastOfDeepslate lod && lod.isAlive()) { for (int i = 0; i < 4; i++) lod.feedEchoCharge(); n++; }
            int woke = n;
            ctx.getSource().sendSuccess(() -> Component.literal("Woke " + woke + " Last of Deepslate (feeding one an Echo Shard wakes it too)."), true);
            return n;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities())
                if (e instanceof LastOfDeepslate || e instanceof Brave || e instanceof Slated || e instanceof Wight || e instanceof DeepslateSentinel || e instanceof Grimoray
                        || e instanceof Haunter || e instanceof GrimoraySpellProjectile || e instanceof EchoStarProjectile || e instanceof LODInterceptBlast
                        || e instanceof LODSlamEffect || e instanceof LODFallingBlock) found.add(e);
            for (Entity e : found) e.discard();
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Archaion entit" + (n == 1 ? "y" : "ies") + " from this dimension."), true);
            return n;
        }));
        d.then(Commands.literal("keep").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            ServerLevel level = src.getLevel();
            var pools = level.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
            var pool = pools.getHolder(net.minecraft.resources.ResourceKey.create(Registries.TEMPLATE_POOL, new ResourceLocation("groidcinematics", "archaion/ancient_keep/main_path")));
            if (pool.isEmpty()) { src.sendFailure(Component.literal("The Ancient Keep pool did not load.")); return 0; }
            BlockPos at = BlockPos.containing(src.getPosition());
            boolean ok = JigsawPlacement.generateJigsaw(level, pool.get(), new ResourceLocation("groidcinematics", "archaion/arena_mainhall"), 15, at, false);
            if (!ok) { src.sendFailure(Component.literal("The Ancient Keep could not be placed here.")); return 0; }
            src.sendSuccess(() -> Component.literal("The Ancient Keep is laid out around " + at.toShortString() + " (its start is the arena hall; it spreads up to 110 blocks)."), true);
            return 1;
        }));
        root.then(d);
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::setup);
            modBus.addListener(Client::renderers);
            modBus.addListener(Client::layers);
            MinecraftForge.EVENT_BUS.addListener(Client::bossbar);
            MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ClientTickEvent e) -> {
                if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) LODSoundInstance.tryToRepair();
            });
        }

        static void setup(FMLClientSetupEvent event) {
            ClientAnimationRegistry.register(ACEntityTypes.LAST_OF_DEEPSLATE.get(), List.of(LastOfDeepslateAnimations.DYING, LastOfDeepslateAnimations.WAKING, LastOfDeepslateAnimations.SHOOT_LAND, LastOfDeepslateAnimations.SMASH_GROUND, LastOfDeepslateAnimations.SPIN_SWING, LastOfDeepslateAnimations.INTERCEPT_SHOOT, LastOfDeepslateAnimations.ROLL, LastOfDeepslateAnimations.SUMMON_ARCHAICS, LastOfDeepslateAnimations.BODY_SLAM));
            ClientAnimationRegistry.register(ACEntityTypes.BRAVE.get(), List.of(BraveAnimations.JUMPING, BraveAnimations.TEST));
            ClientAnimationRegistry.register(ACEntityTypes.DEEPSLATE_SENTINEL.get(), List.of(DeepslateSentinelAnimations.CHARGE));
            ClientAnimationRegistry.register(ACEntityTypes.GRIMORAY.get(), List.of(GrimorayAnimations.SHOOT));
            ClientAnimationRegistry.register(ACEntityTypes.HAUNTER.get(), List.of(HaunterAnimations.EXPLODE));
        }

        static void bossbar(CustomizeGuiOverlayEvent.BossEventProgress event) {
            if (ClientBossBarData.getBossIdx(event.getBossEvent().getId()) == 0) {
                event.setCanceled(true);
                BossbarRenderers.renderLastOfDeepslate(event);
            }
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(ACEntityTypes.LAST_OF_DEEPSLATE.get(), LastOfDeepslateRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.SLATED.get(), SlatedRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.WIGHT.get(), WightRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.ECHO_STAR.get(), EchoStarProjectileRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.BRAVE.get(), BraveRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.LOD_INTERCEPT_BLAST.get(), LODInterceptBlastRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.LOD_SLAM.get(), LODSlamRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.LOD_FALLING_BLOCK.get(), LODFallingBlockRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.DEEPSLATE_SENTINEL.get(), DeepslateSentinelRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.GRIMORAY.get(), GrimorayRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.GRIMORAY_SPELL.get(), GrimoraySpellProjectileRenderer::new);
            event.registerEntityRenderer(ACEntityTypes.HAUNTER.get(), HaunterRenderer::new);
            event.registerBlockEntityRenderer(ACBlockEntities.HOLOGRAM.get(), HologramRenderer::new);
            event.registerBlockEntityRenderer(ACBlockEntities.TELEPORTER.get(), TeleporterRenderer::new);
        }

        static void layers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(LastOfDeepslateModel.LAYER_LOCATION, () -> LastOfDeepslateModel.createBodyLayer(CubeDeformation.NONE));
            event.registerLayerDefinition(LastOfDeepslateModel.CHARGED_LAYER_LOCATION, () -> LastOfDeepslateModel.createBodyLayer(new CubeDeformation(2.0f)));
            event.registerLayerDefinition(BraveModel.LAYER_LOCATION, () -> BraveModel.createBodyLayer(CubeDeformation.NONE));
            event.registerLayerDefinition(BraveModel.CHARGED_LAYER_LOCATION, () -> BraveModel.createBodyLayer(new CubeDeformation(2.0f)));
            event.registerLayerDefinition(DeepslateSentinelModel.LAYER_LOCATION, DeepslateSentinelModel::createBodyLayer);
            event.registerLayerDefinition(GrimorayModel.LAYER_LOCATION, GrimorayModel::createBodyLayer);
            event.registerLayerDefinition(HaunterModel.LAYER_LOCATION, HaunterModel::createBodyLayer);
            event.registerLayerDefinition(HaunterModel.CHARGED_LAYER_LOCATION, () -> HaunterModel.createBodyLayer(new CubeDeformation(2.0f)));
        }
    }
}
