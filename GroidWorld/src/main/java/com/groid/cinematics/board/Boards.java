package com.groid.cinematics.board;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.trophy.Trophies;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The bulletin board: a placeable block that shows a large screen in the world (the top kills ranking, then each boss's best players in turn)
 * and opens a boss grid with every player's record on a right-click. The data is the fight log's ({@code SoloBoard}), sent to every player when
 * they join and each time the log changes.
 */
public final class Boards {
    private static final int MAX = 10;
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GroidCinematics.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, GroidCinematics.MOD_ID);
    public static final RegistryObject<Block> BLOCK = BLOCKS.register("bulletin_board", BulletinBlock::new);
    public static final RegistryObject<Item> ITEM = ITEMS.register("bulletin_board", () -> new BlockItem(BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<BulletinEntity>> ENTITY =
            TYPES.register("bulletin_board", () -> BlockEntityType.Builder.of(BulletinEntity::new, BLOCK.get()).build(null));
    private static long sent = Long.MIN_VALUE;

    private Boards() {}

    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TYPES.register(bus);
        bus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) e.accept(ITEM.get());
        });
        MinecraftForge.EVENT_BUS.register(Boards.class);
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.board.client.BoardClient.init(bus));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 0) return;
        MinecraftServer s = e.getServer();
        long v = SoloBoard.version(s);
        if (v == sent) return;
        sent = v;
        CineNetwork.BoardData data = build(s);
        for (ServerPlayer p : s.getPlayerList().getPlayers()) CineNetwork.send(p, data);
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) CineNetwork.send(p, build(p.server));
    }

    private static CineNetwork.BoardData build(MinecraftServer s) {
        List<SoloBoard.Stat> overall = new ArrayList<>();
        for (Map.Entry<String, Integer> r : SoloBoard.ranking(s)) {
            if (overall.size() >= MAX) break;
            overall.add(new SoloBoard.Stat(r.getKey(), SoloBoard.uuid(s, r.getKey()), r.getValue(), -1, -1));
        }
        List<CineNetwork.BossBoard> bosses = new ArrayList<>();
        for (Trophies.Row row : Trophies.ROWS.values()) {
            List<SoloBoard.Stat> all = SoloBoard.stats(s, row.boss().toString());
            bosses.add(new CineNetwork.BossBoard(row.boss().toString(), all.size(), new ArrayList<>(all.subList(0, Math.min(MAX, all.size())))));
        }
        return new CineNetwork.BoardData(overall, bosses);
    }
}
