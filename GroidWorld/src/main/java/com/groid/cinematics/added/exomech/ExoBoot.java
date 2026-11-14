package com.groid.cinematics.added.exomech;

import com.groid.cinematics.core.command.CineCommand;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * GROID: switches on the Exo Mechs (Exo Mech 1.6.0, All Rights Reserved, on the owner's instruction for the private pack; docs/THIRD_PARTY.md), ported
 * by tools/port_exo.py: XF-09 Ares, XS-01 Artemis and XS-03 Apollo, XM-05 Thanatos, fought as one memory in open sky (a world memory, beside the
 * Devourer). Nothing spawns them but the Memory Hall and {@code /groid exo summon}: the four mechs are assembled round the spot without Draedon's relay
 * or his hologram (the first mech is chosen at random, as the hologram would let you choose), the leader nearest it, so the Hall tracks the leader.
 */
public final class ExoBoot {
    private ExoBoot() {}

    public static void init(IEventBus modBus) {
        GeneratedMod.init(modBus);
        CineCommand.branch(ExoBoot::command);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ExoBoot::hurt);
    }

    /** The Hall fixed the leader for a memory: the other three are the memory's too (no drops of their own), and Ascended as it is. */
    public static void matchTeam(net.minecraft.world.entity.LivingEntity boss, boolean ascended) {
        if (!(boss instanceof MechEntity leader)) return;
        for (MechEntity m : leader.team()) {
            if (m == leader) continue;
            m.addTag(com.groid.cinematics.memory.MemoryRealm.TAG);
            if (!ascended) continue;
            var hp = m.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            if (hp != null && hp.getModifier(ASCENDED_HP) == null)
                hp.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(ASCENDED_HP, "groid ascended", com.groid.cinematics.memory.Ascend.HEALTH - 1,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
            com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> m.setHealth(m.getMaxHealth()));
            com.groid.cinematics.memory.Ascend.apply(m);
        }
    }

    private static final java.util.UUID ASCENDED_HP = java.util.UUID.fromString("6a1f3c52-0e7d-4b8a-9c41-5d2e7f80a913");

    /** Their beams and shots take their damage from the mod's config, not the attack attribute: an Ascended mech's hit lands harder here. */
    private static void hurt(net.minecraftforge.event.entity.living.LivingHurtEvent e) {
        Entity by = e.getSource().getEntity();
        if (by instanceof MechPart part) by = part.getParent();
        if (by instanceof MechEntity m && com.groid.cinematics.memory.Ascend.is(m)) e.setAmount((float) (e.getAmount() * com.groid.cinematics.memory.Ascend.DAMAGE));
    }

    /** The four mechs round {@code at}, for the player nearest it: ArenaService.begin without the relay, its checks or its messages. */
    public static boolean begin(ServerLevel level, BlockPos at) {
        ServerPlayer player = level.getPlayers(p -> p.isAlive() && !p.isSpectator()).stream()
                .min(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(at.getX(), at.getY(), at.getZ()))).orElse(null);
        if (player == null) return false;
        MechEntity[] all = new MechEntity[4];
        for (int i = 0; i < 4; i++) {
            all[i] = GeneratedMod.MECH.get().create(level);
            if (all[i] == null) return false;
        }
        double[][] positions = {{0.0D, 10.0D}, {-27.0D, -14.0D}, {24.0D, -25.0D}, {27.0D, 14.0D}};   // the leader nearest the spot (the original's 32 out)
        for (int i = 0; i < 4; i++) {
            all[i].initialize(i, at, all[0].getUUID(), player.getUUID(), (float) MechHealthConfig.maximum(i));
            all[i].moveTo(at.getX() + 0.5D + positions[i][0], at.getY() + 1, at.getZ() + 0.5D + positions[i][1], 180.0F, 0.0F);
        }
        all[0].setPartners(all[1], all[2], all[3]);
        for (MechEntity m : all) {
            if (!level.addFreshEntity(m)) {
                for (MechEntity s : all) s.discard();
                return false;
            }
        }
        all[0].maintainBattleChunks();
        all[0].chooseFirst(level.random.nextInt(3));
        return true;
    }

    private static boolean dismissing;

    /** The Memory Hall leaves the Exo Mechs' end to them: a mech's death is one of four, and a defeated mech lingers (STATE 5) before the encounter ends. */
    public static boolean endsItself(@javax.annotation.Nullable Entity e) {
        return e instanceof MechEntity;
    }

    public static boolean endsItself(@javax.annotation.Nullable net.minecraft.resources.ResourceLocation boss) {
        return boss != null && boss.equals(GeneratedMod.MECH.getId());
    }

    /** The Hall ends the fight (lost, won, time up): the whole encounter goes, all four mechs and their fire, without reporting back. */
    public static void dismiss(Entity e) {
        if (!(e instanceof MechEntity m) || m.isRemoved()) return;
        dismissing = true;
        try {
            m.abort();
        } finally {
            dismissing = false;
        }
    }

    /** The leader ends the encounter (MechEntity.abort, GROID): won, the memory is won; given up (the player gone, the fight broken off), it is lost. */
    static void ended(MechEntity leader, boolean won) {
        if (dismissing) return;
        if (won) com.groid.cinematics.memory.Hall.bossDied(leader);
        else com.groid.cinematics.memory.Hall.bossFled(leader);
    }

    private static void command(LiteralArgumentBuilder<CommandSourceStack> root) {
        var d = Commands.literal("exo");
        d.then(Commands.literal("summon").executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            if (!begin(src.getLevel(), BlockPos.containing(src.getPosition()))) {
                src.sendFailure(Component.literal("Could not assemble the Exo Mechs (no player near?)."));
                return 0;
            }
            src.sendSuccess(() -> Component.literal("The Exo Mechs assemble."), true);
            return 1;
        }));
        d.then(Commands.literal("cleanup").executes(ctx -> {
            List<Entity> found = new ArrayList<>();
            for (Entity e : ctx.getSource().getLevel().getAllEntities())
                if (e.getType().builtInRegistryHolder().key().location().getPath().startsWith("exo_")) found.add(e);
            found.forEach(Entity::discard);
            int n = found.size();
            ctx.getSource().sendSuccess(() -> Component.literal("Removed " + n + "."), true);
            return n;
        }));
        root.then(d);
    }
}
