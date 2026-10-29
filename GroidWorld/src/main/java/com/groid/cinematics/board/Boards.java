package com.groid.cinematics.board;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.boss.BossFights;
import com.groid.cinematics.boss.BossLedger;
import com.groid.cinematics.boss.BossRoster;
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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * The champion's forge (registry name {@code bulletin_board}, kept so placed ones survive): raises a board with the champion standing on a dais
 * in front of it, and opens to the standings, every boss of tiers 1 to 5 and each player's records (docs/BOSS_FIGHTS.md). The data is the boss ledger's, sent
 * to every player when they join and each time the ledger or someone's gear changes.
 */
public final class Boards {
    private static final int MAX = 64, GEAR_TICKS = 100;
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
        if (e.phase != TickEvent.Phase.END) return;
        if (e.getServer().getTickCount() % 5 == 0) Rivalry.tick(e.getServer());
        if (e.getServer().getTickCount() % 20 != 0) return;
        MinecraftServer s = e.getServer();
        BoardGear gear = BoardGear.of(s);
        if (s.getTickCount() % GEAR_TICKS == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) gear.take(p);
        long v = (SoloBoard.version(s) * 31 + gear.version()) * 31 + BoardFeed.of(s).version();
        if (v == sent) return;
        sent = v;
        CineNetwork.BoardData data = build(s);
        for (ServerPlayer p : s.getPlayerList().getPlayers()) CineNetwork.send(p, data);
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        BoardGear.of(p.server).take(p);
        CineNetwork.send(p, build(p.server));
        Rivalry.login(p);
    }

    /** Sneak and right-click a forge (with anything in hand) to step its board to the next size; everyone sees it. */
    @SubscribeEvent
    public static void sneakUse(PlayerInteractEvent.RightClickBlock e) {
        if (!e.getEntity().isShiftKeyDown() || !(e.getLevel().getBlockEntity(e.getPos()) instanceof BulletinEntity be)) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(e.getLevel().isClientSide));
        if (e.getLevel().isClientSide || e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        be.cycle();
        e.getEntity().displayClientMessage(net.minecraft.network.chat.Component.literal("Board: " + BulletinEntity.label(be.size()))
                .withStyle(net.minecraft.ChatFormatting.GOLD), true);
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) BoardGear.of(p.server).take(p);
    }

    private static CineNetwork.BoardData build(MinecraftServer s) {
        BoardGear gear = BoardGear.of(s);
        List<CineNetwork.Standing> standings = new ArrayList<>();
        for (BossLedger.PlayerSum p : BossFights.ledger().summary(BossFights.CATALOGUE).ranked()) {
            if (standings.size() == MAX) break;
            standings.add(new CineNetwork.Standing(p.name, p.id, p.rank, p.score, p.records, p.kills, p.solos, p.firsts, p.assists, p.bosses,
                    p.stars.clone(), gear.get(s, p.id)));
        }
        BossLedger l = BossFights.ledger();
        var sum = l.summary(BossFights.CATALOGUE).bosses();
        List<CineNetwork.BossBoard> bosses = new ArrayList<>();
        for (String id : BossRoster.ids()) {                                                            // every boss of tiers 1 to 5, fought or not
            int tier = BossRoster.tier(id);
            if (tier < 1) continue;
            List<SoloBoard.Stat> all = SoloBoard.stats(s, id);
            BossLedger.BossSum b = sum.get(id);
            long fastest = -1, recordAt = -1;
            List<String> firstBy = List.of();
            if (b != null) {
                for (BossLedger.Record r : b.players.values()) if (r.best > 0 && (fastest < 0 || r.best < fastest)) fastest = r.best;
                List<java.util.UUID> soloists = b.soloists();
                if (!soloists.isEmpty()) recordAt = b.players.get(soloists.get(0)).soloAt;
                firstBy = b.pioneers.stream().map(l::name).toList();
            }
            bosses.add(new CineNetwork.BossBoard(id, BossRoster.name(id), tier, b == null ? 0 : b.kills, b == null ? 0 : b.abandoned, fastest, recordAt, firstBy,
                    b == null ? -1 : b.pioneerAt, all.size(), new ArrayList<>(all.subList(0, Math.min(MAX, all.size())))));
        }
        bosses.sort(java.util.Comparator.comparingInt((CineNetwork.BossBoard b) -> -b.tier()).thenComparing(CineNetwork.BossBoard::name));
        return new CineNetwork.BoardData(standings, bosses, BoardFeed.of(s).events().stream().filter(e -> e.boss().isEmpty() || BossRoster.tier(e.boss()) > 0).collect(java.util.stream.Collectors.toCollection(ArrayList::new)));
    }
}
