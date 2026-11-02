package com.groid.cinematics.added.stellaria;

import com.groid.cinematics.added.stellaria.client.StellariaRenderers;
import com.groid.cinematics.added.stellaria.entity.boss.einfarbig.Einfarbig;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.Messier;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.StarPhantom;
import com.groid.cinematics.added.stellaria.entity.boss.minions.einfarbig.VoidDealer;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.CosmicSpider;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.Crystalius;
import com.groid.cinematics.added.stellaria.entity.boss.minions.zregos.ZregosServant;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.Zregos;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.ZregosBody;
import com.groid.cinematics.added.stellaria.entity.boss.zregos.ZregosTail;
import com.groid.cinematics.added.stellaria.sounds.ModSounds;
import com.groid.cinematics.core.command.CineCommand;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

import java.util.ArrayList;
import java.util.List;

/**
 * GROID: Zregos and Einfarbig from Stellaria by Keko (MIT, Fabric 1.21.1, 2.0.2; docs/NOTICE-stellaria.txt), backported with their minions and what they
 * throw, and nothing else: no dimensions, stellar events, items, blocks, player weapons, Veil shaders, lights, skies or screen effects. Memory bosses, never
 * world-spawned. Their lasers, which the client measured and reported, are measured by the server here. {@code /groid stellaria zregos|einfarbig|cleanup}.
 */
public final class StellariaBoot {
    private StellariaBoot() {}

    public static net.minecraft.resources.ResourceLocation id(String path) {
        return new net.minecraft.resources.ResourceLocation("groidcinematics", path);
    }

    public static void init(IEventBus modBus) {
        StellariaEntities.ENTITIES.register(modBus);
        ModSounds.SOUND_EVENTS.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> {
            e.put(StellariaEntities.ZREGOS.get(), Zregos.setAtributes().build());
            e.put(StellariaEntities.ZREGOS_BODY.get(), ZregosBody.setAtributes().build());
            e.put(StellariaEntities.ZREGOS_TAIL.get(), ZregosTail.setAtributes().build());
            e.put(StellariaEntities.CRYSTALIUS.get(), Crystalius.setAtributes().build());
            e.put(StellariaEntities.COSMIC_SPIDER.get(), CosmicSpider.setAtributes().build());
            e.put(StellariaEntities.ZREGOS_SERVANT.get(), ZregosServant.setAtributes().build());
            e.put(StellariaEntities.STAR_PHANTOM.get(), StarPhantom.setAtributes().build());
            e.put(StellariaEntities.VOID_DEALER.get(), VoidDealer.setAtributes().build());
            e.put(StellariaEntities.MESSIER.get(), Messier.setAtributes().build());
            e.put(StellariaEntities.EINFARBIG.get(), Einfarbig.setAtributes().build());
        });
        CineCommand.branch(root -> root.then(Commands.literal("stellaria")
                .then(Commands.literal("zregos").executes(ctx -> summon(ctx.getSource(), StellariaEntities.ZREGOS.get())))
                .then(Commands.literal("einfarbig").executes(ctx -> summon(ctx.getSource(), StellariaEntities.EINFARBIG.get())))
                .then(Commands.literal("cleanup").executes(ctx -> {
                    List<Entity> found = new ArrayList<>();
                    for (Entity e : ctx.getSource().getLevel().getAllEntities())
                        if (e.getType().getDescriptionId().startsWith("entity.groidcinematics.") && StellariaEntities.ENTITIES.getEntries().stream().anyMatch(r -> r.get() == e.getType())) found.add(e);
                    found.forEach(Entity::discard);
                    ctx.getSource().sendSuccess(() -> Component.literal("Removed " + found.size() + "."), true);
                    return found.size();
                }))));
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> StellariaRenderers.register(e)));
    }

    private static int summon(net.minecraft.commands.CommandSourceStack src, EntityType<? extends Mob> type) {
        var level = src.getLevel();
        Mob m = type.create(level);
        if (m == null) return 0;
        var at = src.getPosition();
        m.moveTo(at.x, at.y, at.z, src.getRotation().y, 0);
        m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
        level.addFreshEntity(m);
        src.sendSuccess(() -> Component.literal(m.getName().getString() + " arrives."), true);
        return 1;
    }
}
