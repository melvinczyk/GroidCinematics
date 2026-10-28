package com.groid.cinematics.board.client;

import com.groid.cinematics.board.Boards;
import com.groid.cinematics.board.BulletinEntity;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** The plinth's client side: the last data the server sent, the statues drawn from it, and right-clicking the champion to open the standings. */
public final class BoardClient {
    private static CineNetwork.BoardData data = new CineNetwork.BoardData(List.of(), List.of());
    private static final Map<UUID, Statue> STATUES = new HashMap<>();

    private BoardClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerBlockEntityRenderer(Boards.ENTITY.get(), BulletinRenderer::new));
        MinecraftForge.EVENT_BUS.addListener((RenderNameTagEvent e) -> {
            if (e.getEntity() instanceof Statue) e.setResult(Event.Result.DENY);
        });
        MinecraftForge.EVENT_BUS.addListener(BoardClient::use);
    }

    public static CineNetwork.BoardData data() {
        return data;
    }

    public static void set(CineNetwork.BoardData d) {
        data = d;
        for (var r : d.standings()) SoloHud.skin(r.id(), r.name());                                     // start the skin fetches before anyone looks
        for (var b : d.bosses()) for (var r : b.rows()) SoloHud.skin(r.id(), r.name());
    }

    /** The champion: rank 1 once they hold a record, else none. */
    public static CineNetwork.Standing champion() {
        return data.standings().isEmpty() || data.standings().get(0).score() <= 0 ? null : data.standings().get(0);
    }

    /** {@code s} as a statue in the current level, in the gear the server last sent. */
    public static Statue statue(CineNetwork.Standing s) {
        Minecraft mc = Minecraft.getInstance();
        Statue t = STATUES.get(s.id());
        if (t == null || t.level() != mc.level) {
            t = new Statue(mc.level, s);
            STATUES.put(s.id(), t);
        }
        t.dress(s.gear());
        return t;
    }

    public static void open(UUID selected) {
        Minecraft.getInstance().setScreen(new BoardScreen(selected));
    }

    /** The champion standing on a plinth answers a right-click like the plinth does. */
    private static void use(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        CineNetwork.Standing champ = champion();
        if (!e.isUseItem() || champ == null || mc.player == null || mc.level == null || mc.screen != null) return;
        Vec3 eye = mc.player.getEyePosition(), to = eye.add(mc.player.getViewVector(1).scale(5));
        double reach = mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS ? mc.hitResult.getLocation().distanceTo(eye) : 5;
        BlockPos at = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-5, -5, -5), at.offset(5, 5, 5))) {
            if (!(mc.level.getBlockEntity(p) instanceof BulletinEntity)) continue;
            var hit = new AABB(p.getX() + 0.2, p.getY() + 1, p.getZ() + 0.2, p.getX() + 0.8, p.getY() + 2.9, p.getZ() + 0.8).clip(eye, to);
            if (hit.isEmpty() || hit.get().distanceTo(eye) > reach + 0.01) continue;
            open(champ.id());
            e.setSwingHand(false);
            e.setCanceled(true);
            return;
        }
    }
}
