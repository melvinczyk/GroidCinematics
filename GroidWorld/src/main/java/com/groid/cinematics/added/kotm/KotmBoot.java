package com.groid.cinematics.added.kotm;

import com.groid.cinematics.added.kotm.caligan.CaliganReg;
import com.groid.cinematics.added.kotm.dragan.DraganReg;
import com.groid.cinematics.added.kotm.skewdan.SkewdanReg;
import com.groid.cinematics.added.kotm.titanoserpant.TitanoserpantReg;
import com.groid.cinematics.added.kotm.nectra.NectraReg;
import com.groid.cinematics.added.kotm.anglopine.AnglopineReg;
import com.groid.cinematics.added.kotm.titanosalmon.TitanosalmonReg;
import com.groid.cinematics.added.kotm.anguirus.AnguirusReg;
import com.groid.cinematics.added.kotm.fishnectra.FishNectraReg;
import com.groid.cinematics.added.kotm.kinghog.KinghogReg;
import com.groid.cinematics.added.kotm.nostarion.NostarionReg;
import com.groid.cinematics.added.kotm.grumpzilla.GrumpzillaReg;
import com.groid.cinematics.added.kotm.lucimus.LucimusReg;
import com.groid.cinematics.added.kotm.jetoxuwar.JetOxuwarReg;
import com.groid.cinematics.added.kotm.vissiyah.VissiyahReg;
import com.groid.cinematics.added.kotm.gumborah.GumborahReg;
import com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity;
import com.groid.cinematics.added.kotm.grugantuar.GrugantuarReg;
import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;

/**
 * GROID: switches on the ported KOTM mobs, the gem-fed beast picks of docs/proposals/BEAST_CANDIDATES.md (docs/THIRD_PARTY.md): mobs only, all hostile to players, no items, taming, owners,
 * riding, natural spawns or drops. Nothing spawns them yet but {@code /groid kotm summon}. Each mob's package has a {@code <Mob>Reg}; a new mob adds its two lines here.
 */
public final class KotmBoot {
    private KotmBoot() {}

    public static void init(IEventBus modBus) {
        GrugantuarReg.init();
        DraganReg.init();
        NectraReg.init();
        AnglopineReg.init();
        TitanosalmonReg.init();
        AnguirusReg.init();
        FishNectraReg.init();
        KinghogReg.init();
        NostarionReg.init();
        GrumpzillaReg.init();
        LucimusReg.init();
        JetOxuwarReg.init();
        VissiyahReg.init();
        GumborahReg.init(modBus);
        CaliganReg.init();
        SkewdanReg.init();
        TitanoserpantReg.init();
        com.groid.cinematics.added.kotm.fx.KotmFx.init();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.groid.cinematics.added.kotm.fx.KotmArmor::onHurt);   // 75% through armour
        KotmRegistry.register(modBus);
        CineCommand.branch(KotmBoot::command);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(modBus));
    }

    /** {@code /groid kotm summon <mob>|move <move>|cleanup} (operators; for testing the fights). */
    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("kotm");
        var summon = Commands.literal("summon");
        KotmRegistry.SUMMONABLE.forEach((name, type) -> summon.then(Commands.literal(name).executes(ctx -> {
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
        d.then(Commands.literal("move").then(Commands.argument("name", StringArgumentType.word()).suggests((ctx, b) -> {
            KotmBeast n = nearest(ctx.getSource());
            return SharedSuggestionProvider.suggest(n == null ? List.of() : n.moveNames(), b);
        }).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            String move = StringArgumentType.getString(ctx, "name");
            KotmBeast n = nearest(src, move);
            if (n == null) {       // King Gumborah answers its own moves (KingGumborahEntity.command)
                var pos = src.getPosition();
                var gum = src.getLevel().getEntitiesOfClass(KingGumborahEntity.class, new AABB(pos, pos).inflate(128.0D)).stream().findFirst().orElse(null);
                var who = src.getEntity() instanceof net.minecraft.world.entity.LivingEntity l ? l : null;
                String err = gum == null ? "no King Gumborah near" : gum.command(move, who);
                if (err != null) {
                    src.sendFailure(Component.literal("King Gumborah " + err + "."));
                    return 0;
                }
                return 1;
            }
            if (!n.runMove(move)) {
                src.sendFailure(Component.literal("No KOTM mob near with the move " + move + "."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal(n.getName().getString() + ": " + move), false);
            return 1;
        })));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            ServerLevel level = ctx.getSource().getLevel();
            List<Entity> found = new ArrayList<>();
            for (Entity e : level.getAllEntities()) if (e instanceof KotmBeast || e instanceof KingGumborahEntity) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + " KOTM mobs from this dimension."), true);
            return n;
        }));
        root.then(d);
    }

    /** The nearest KOTM beast that has the move (a summoned hatchling near by does not stand in for its mother). */
    private static KotmBeast nearest(CommandSourceStack src, String move) {
        var pos = src.getPosition();
        return src.getLevel().getEntitiesOfClass(KotmBeast.class, new AABB(pos, pos).inflate(128.0D), b -> b.moveNames().contains(move)).stream()
                .min(java.util.Comparator.comparingDouble(b -> b.distanceToSqr(pos))).orElse(null);
    }

    private static KotmBeast nearest(CommandSourceStack src) {
        var pos = src.getPosition();
        KotmBeast best = null;
        double bestD = Double.MAX_VALUE;
        for (KotmBeast b : src.getLevel().getEntitiesOfClass(KotmBeast.class, new AABB(pos, pos).inflate(128.0D))) {
            double d = b.distanceToSqr(pos);
            if (d < bestD) {
                bestD = d;
                best = b;
            }
        }
        return best;
    }

    private static final class Client {
        static void init(IEventBus modBus) {
            modBus.addListener(Client::renderers);
            modBus.addListener(GumborahReg.Client::particles);
        }

        static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            GrugantuarReg.Client.renderers(e);
            DraganReg.Client.renderers(e);
            NectraReg.Client.renderers(e);
            AnglopineReg.Client.renderers(e);
            TitanosalmonReg.Client.renderers(e);
            AnguirusReg.Client.renderers(e);
            FishNectraReg.Client.renderers(e);
            KinghogReg.Client.renderers(e);
            NostarionReg.Client.renderers(e);
            GrumpzillaReg.Client.renderers(e);
            LucimusReg.Client.renderers(e);
            JetOxuwarReg.Client.renderers(e);
            VissiyahReg.Client.renderers(e);
            GumborahReg.Client.renderers(e);
            CaliganReg.Client.renderers(e);
            SkewdanReg.Client.renderers(e);
            TitanoserpantReg.Client.renderers(e);
            com.groid.cinematics.added.kotm.client.fx.KotmFxRenderers.register(e);
        }
    }
}
