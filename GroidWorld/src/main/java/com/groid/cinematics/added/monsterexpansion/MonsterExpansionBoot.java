package com.groid.cinematics.added.monsterexpansion;

import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.ModEntities;
import com.groid.cinematics.added.monsterexpansion.entity.client.*;
import com.groid.cinematics.added.monsterexpansion.entity.custom.AbstractLargeMonster;
import com.groid.cinematics.added.monsterexpansion.entity.custom.LargeMonsterPartEntity;
import com.groid.cinematics.added.monsterexpansion.event.ModEventBusEvents;
import com.groid.cinematics.added.monsterexpansion.event.ModEventBusEventsClient;
import com.groid.cinematics.added.monsterexpansion.event.PlayerCapabilityEvents;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: switches on the ported mobs of Monster Expansion by Saksolm (1.20.1-v0.7.6, All Rights Reserved, ported with the author's permission; docs/notices/NOTICE-monsterexpansion.txt):
 * Skrythe, Rhyza, Rakoth and Leivekilth (their tails, parts and attack projectiles). Registered from {@code HandMobs.init}; the original's {@code @Mod} class, its items, armour,
 * weapons, quests, screens, riding, taming and mixins are not ported (docs/THIRD_PARTY.md), so every one is a hostile boss. Its static {@code @EventBusSubscriber}
 * classes carry a modid nothing matches; they are registered here on purpose, so nothing of them loads unless this boot ran.
 */
public final class MonsterExpansionBoot {
    /** Whether the Monster Expansion mobs are registered. */
    public static boolean active;

    /** The four mobs, by the name {@code /groid monsterexpansion summon} takes. */
    private static final String[] MOBS = {"skrythe", "rhyza", "rakoth", "leivekilth"};

    private MonsterExpansionBoot() {}

    public static void init(IEventBus modBus) {
        active = true;
        ModEntities.register(modBus);
        ModEffects.register(modBus);
        ModParticles.register(modBus);
        ModSounds.register(modBus);
        ModNetwork.register();
        modBus.addListener(ModEventBusEvents::registerAttributes);
        modBus.addListener(PlayerCapabilityEvents::registerCapabilities);
        for (Class<?> c : new Class<?>[]{PlayerCapabilityEvents.class,
                com.groid.cinematics.added.monsterexpansion.entity.ai.control.PathfindingEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.BleedingEffectEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.BlindedEffectEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.CloakedEffectEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.FlareveinEffectEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.FrostveinEffectEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.LargeMonsterUninterruptibleEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.LethargyInflictionEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.RhyzaInvisiblityEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.RoarStunEffectCommonEvents.class,
                com.groid.cinematics.added.monsterexpansion.event.StunnedEffectEvents.CommonEvents.class,
                com.groid.cinematics.added.monsterexpansion.util.ServerDelayedTasks.class}) {
            MinecraftForge.EVENT_BUS.register(c);
        }
        CineCommand.branch(MonsterExpansionBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    private static RegistryObject<? extends EntityType<?>> type(String name) {
        return switch (name) {
            case "skrythe" -> ModEntities.SKRYTHE;
            case "rhyza" -> ModEntities.RHYZA;
            case "rakoth" -> ModEntities.RAKOTH;
            case "leivekilth" -> ModEntities.LEIVEKILTH;
            default -> null;
        };
    }

    /** {@code /groid monsterexpansion summon <mob>|cleanup} (operators; for testing the fights). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("monsterexpansion");
        for (String name : MOBS) {
            d.then(Commands.literal("summon").then(Commands.literal(name).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                ServerLevel level = src.getLevel();
                Entity mob = type(name).get().spawn(level, BlockPos.containing(src.getPosition()), MobSpawnType.COMMAND);
                if (mob == null) {
                    src.sendFailure(Component.literal("Could not spawn the " + name + "."));
                    return 0;
                }
                src.sendSuccess(() -> Component.literal("The " + name + " arrives."), true);
                return 1;
            })));
        }
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof AbstractLargeMonster<?, ?> || e instanceof LargeMonsterPartEntity<?>) found.add(e);
            for (Entity e : found) e.discard();
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " Monster Expansion entities from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
            modBus.addListener(ModEventBusEvents::registerLayers);
            modBus.addListener(ModEventBusEventsClient::registerParticles);
            modBus.addListener((RegisterShadersEvent e) -> {
                try {
                    ModEventBusEventsClient.onRegisterShaders(e);
                } catch (java.io.IOException ex) {
                    MonsterExpansion.LOGGER.error("Monster Expansion shaders failed to load", ex);
                }
            });
            for (Class<?> c : new Class<?>[]{com.groid.cinematics.added.monsterexpansion.client.AnimationEvents.class,
                    com.groid.cinematics.added.monsterexpansion.client.ClientFlashHandler.class,
                    com.groid.cinematics.added.monsterexpansion.client.DamageIndicatorRenderer.class,
                    com.groid.cinematics.added.monsterexpansion.client.DistortionFieldHandler.class,
                    com.groid.cinematics.added.monsterexpansion.event.CloakedEffectInvisibilityEvents.class,
                    com.groid.cinematics.added.monsterexpansion.event.DistortionRenderEvents.class,
                    com.groid.cinematics.added.monsterexpansion.event.ForgeClientEvents.class,
                    com.groid.cinematics.added.monsterexpansion.event.RoarStunEffectClientEvents.class,
                    com.groid.cinematics.added.monsterexpansion.event.StunnedEffectEvents.CommonEvents.ClientEvents.class}) {
                MinecraftForge.EVENT_BUS.register(c);
            }
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(ModEntities.SKRYTHE.get(), SkrytheRenderer::new);
            e.registerEntityRenderer(ModEntities.SKRYTHE_TAIL.get(), SkrytheTailRenderer::new);
            e.registerEntityRenderer(ModEntities.RHYZA.get(), RhyzaRenderer::new);
            e.registerEntityRenderer(ModEntities.RHYZA_TAIL.get(), RhyzaTailRenderer::new);
            e.registerEntityRenderer(ModEntities.LEIVEKILTH.get(), LeivekilthRenderer::new);
            e.registerEntityRenderer(ModEntities.LEIVEKILTH_TAIL.get(), LeivekilthTailRenderer::new);
            e.registerEntityRenderer(ModEntities.RAKOTH.get(), RakothRenderer::new);
            e.registerEntityRenderer(ModEntities.RAKOTH_TAIL.get(), RakothTailRenderer::new);
            e.registerEntityRenderer(ModEntities.SUPERCOOLED_ORB.get(), SupercooledOrbRenderer::new);
            e.registerEntityRenderer(ModEntities.VOLATILE_GLOB.get(), EmptyRenderer::new);
            e.registerEntityRenderer(ModEntities.ICE_SPIKE_MARKER.get(), IceSpikeMarkerRenderer::new);
            e.registerEntityRenderer(ModEntities.TAR_SLUG_MARKER.get(), TarSlugMarkerRenderer::new);
            e.registerEntityRenderer(ModEntities.DISTORTION_ORB.get(), DistortionOrbRenderer::new);
            e.registerEntityRenderer(ModEntities.SOUND_MINE.get(), SoundMineRenderer::new);
            e.registerEntityRenderer(ModEntities.SHOCKWAVE.get(), ShockwaveRenderer::new);
            e.registerEntityRenderer(ModEntities.SOUND_SPHERE.get(), SoundSphereRenderer::new);
            e.registerEntityRenderer(ModEntities.HEAVING_GROUND_EFFECT.get(), HeavingGroundRenderer::new);
            e.registerEntityRenderer(ModEntities.SMASHED_GROUND_EFFECT.get(), SmashedGroundRenderer::new);
            e.registerEntityRenderer(ModEntities.YELLOW_LIGHTNING_MARKER.get(), YellowLightningMarkerRenderer::new);
            e.registerEntityRenderer(ModEntities.SKRYTHE_PART.get(), EmptyRenderer::new);
            e.registerEntityRenderer(ModEntities.RHYZA_PART.get(), EmptyRenderer::new);
            e.registerEntityRenderer(ModEntities.LEIVEKILTH_PART.get(), EmptyRenderer::new);
            e.registerEntityRenderer(ModEntities.RAKOTH_PART.get(), EmptyRenderer::new);
        }
    }
}
