package com.groid.cinematics.added.bestiary;

import com.groid.cinematics.added.bestiary.beasts.BeastFx;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.beasts.Telegraph;
import com.groid.cinematics.added.bestiary.block.SkarrnBlocks;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.fx.FxPayload;
import com.groid.cinematics.added.bestiary.fx.SkarrnParticles;
import com.groid.cinematics.added.bestiary.neo.Bus;
import com.groid.cinematics.added.bestiary.neo.fml.ModContainer;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingDamageEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.LevelTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.PlayerTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.event.tick.ServerTickEvent;
import com.groid.cinematics.added.bestiary.neo.neoforge.network.registration.PayloadRegistrar;
import com.groid.cinematics.added.bestiary.neo.neoforge.registries.DeferredRegister;
import com.groid.cinematics.added.bestiary.world.grand.LairBlocks;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

/**
 * GROID: switches on Vaskar's Bestiary's lair bosses (bestiary 0.3.1, All Rights Reserved, on the owner's instruction for the private pack; docs/THIRD_PARTY.md),
 * ported by tools/port_bestiary.py: Skarrn, the Sand Maw, the Deep Mother, the Ember Heart, the Ice Colossus and the Trap Crown, memory bosses only. In place of
 * the mod's ForgeMain and ForgeClient (its NeoForge shim, neo/): the registries, the configs, its three fx packets, and the Forge events it reads relayed onto
 * its own bus. Nothing spawns them but the Memory Hall and {@code /summon groidcinematics:bs_<name>}.
 */
public final class BsBoot {
    private static final Bus BUS = Bus.INSTANCE;
    private static final Map<LivingEntity, Float> INCOMING = new WeakHashMap<>();

    private BsBoot() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(EventPriority.HIGH, (RegisterEvent e) -> DeferredRegister.onRegister(e));
        ModContainer container = new ModContainer("groidcinematics");
        container.registerConfig(ModConfig.Type.COMMON, SkarrnConfig.SPEC, "bestiary-skarrn-common.toml");
        container.registerConfig(ModConfig.Type.CLIENT, SkarrnConfig.CLIENT_SPEC, "bestiary-skarrn-client.toml");
        MobConfig.register(container);
        SkarrnMod.ENTITIES.register(BUS);
        SkarrnBlocks.register(BUS);
        SkarrnSounds.SOUNDS.register(BUS);
        SkarrnParticles.register(BUS);
        LairBlocks.register(BUS);
        Beasts.register(BUS);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(SkarrnMod.SKARRN.get(), SkarrnEntity.createAttributes().build());
            Beasts.attributes(e);
        });
        BUS.register(com.groid.cinematics.added.bestiary.beasts.StormStrikes.class);
        PayloadRegistrar r = PayloadRegistrar.INSTANCE;
        r.playToClient(FxPayload.TYPE, FxPayload.CODEC, (p, ctx) -> FxPayload.CLIENT.accept(p));
        r.playToClient(Telegraph.TYPE, Telegraph.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> Telegraph.CLIENT.accept(p)));
        r.playToClient(BeastFx.Batch.TYPE, BeastFx.Batch.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> BeastFx.CLIENT.accept(p)));
        relay();
        if (FMLEnvironment.dist == Dist.CLIENT) com.groid.cinematics.added.bestiary.beasts.client.BsClient.init(modBus);
    }

    /** A memory fight's tick (Hall): Skarrn is a grazing deer until struck, and its combat goal lets a far foe go; in a memory the player is always its foe. */
    public static void engage(net.minecraft.world.entity.Entity boss, net.minecraft.server.level.ServerPlayer p) {
        if (boss instanceof SkarrnEntity s && s.isAlive() && s.getTarget() == null && p.isAlive() && !p.isCreative() && !p.isSpectator()) s.setTarget(p);
    }

    /** The Forge events its code reads, as the shim's own (ForgeMain). */
    private static void relay() {
        var game = MinecraftForge.EVENT_BUS;
        game.addListener((TickEvent.ServerTickEvent e) -> BUS.post(e.phase == TickEvent.Phase.START ? new ServerTickEvent.Pre(e.getServer()) : new ServerTickEvent.Post(e.getServer())));
        game.addListener((TickEvent.LevelTickEvent e) -> BUS.post(e.phase == TickEvent.Phase.START ? new LevelTickEvent.Pre(e.level) : new LevelTickEvent.Post(e.level)));
        game.addListener((TickEvent.PlayerTickEvent e) -> BUS.post(e.phase == TickEvent.Phase.START ? new PlayerTickEvent.Pre(e.player) : new PlayerTickEvent.Post(e.player)));
        game.addListener(EventPriority.HIGH, (net.minecraftforge.event.entity.living.LivingAttackEvent e) -> {
            if (e.getEntity().level().isClientSide) return;
            LivingIncomingDamageEvent n = BUS.post(new LivingIncomingDamageEvent(e.getEntity(), e.getSource(), e.getAmount()));
            if (n.isCanceled()) e.setCanceled(true);
            else if (n.getAmount() != e.getAmount()) synchronized (INCOMING) {
                INCOMING.put(e.getEntity(), n.getAmount() / Math.max(e.getAmount(), 1.0E-6f));
            }
        });
        game.addListener(EventPriority.HIGH, (net.minecraftforge.event.entity.living.LivingHurtEvent e) -> {
            Float k;
            synchronized (INCOMING) {
                k = INCOMING.remove(e.getEntity());
            }
            if (k != null) e.setAmount(e.getAmount() * k);
        });
        game.addListener((net.minecraftforge.event.entity.living.LivingDamageEvent e) -> e.setAmount(BUS.post(new LivingDamageEvent.Pre(e.getEntity(), e.getSource(), e.getAmount())).getNewDamage()));
        game.addListener(EventPriority.LOWEST, (net.minecraftforge.event.entity.living.LivingDamageEvent e) -> {
            if (!e.isCanceled()) BUS.post(new LivingDamageEvent.Post(e.getEntity(), e.getSource(), e.getAmount(), e.getAmount()));
        });
        game.addListener((net.minecraftforge.event.level.ExplosionEvent.Detonate e) -> com.groid.cinematics.added.bestiary.v21.Blasts.detonate(e));
    }
}
