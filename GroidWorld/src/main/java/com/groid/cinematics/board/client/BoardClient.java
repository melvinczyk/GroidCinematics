package com.groid.cinematics.board.client;

import com.groid.cinematics.board.Boards;
import com.groid.cinematics.board.BulletinEntity;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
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

/** The projector's client side: the last data the server sent, the statues drawn from it, the thrown screen, and right-clicking that screen. */
public final class BoardClient {
    private static CineNetwork.BoardData data = new CineNetwork.BoardData(List.of(), List.of(), List.of());
    private static final Map<UUID, Statue> STATUES = new HashMap<>();

    private BoardClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerBlockEntityRenderer(Boards.ENTITY.get(), BulletinRenderer::new));
        MinecraftForge.EVENT_BUS.addListener((RenderNameTagEvent e) -> {
            if (e.getEntity() instanceof Statue) e.setResult(Event.Result.DENY);
        });
        MinecraftForge.EVENT_BUS.addListener(BoardClient::use);
        MinecraftForge.EVENT_BUS.addListener(ProjectorHolo::renderTick);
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

    /** A rivalry note: a toast, or the screens flashing gold. */
    public static void note(CineNetwork.BoardNote n) {
        if (n.kind() == CineNetwork.BoardNote.FLASH) ProjectorHolo.flash();
        else Minecraft.getInstance().getToasts().addToast(new BoardToast(n));
    }

    public static void open(CineNetwork.Standing selected) {
        Minecraft.getInstance().setScreen(new ProjectorScreen(selected));
    }

    /** The thrown screen (and the champion standing in it) answers a right-click like the projector does. */
    private static void use(InputEvent.InteractionKeyMappingTriggered e) {
        Minecraft mc = Minecraft.getInstance();
        if (!e.isUseItem() || mc.player == null || mc.level == null || mc.screen != null || mc.player.isShiftKeyDown()) return;
        Vec3 eye = mc.player.getEyePosition(), to = eye.add(mc.player.getViewVector(1).scale(8));
        double reach = mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS ? mc.hitResult.getLocation().distanceTo(eye) : 8;
        BlockPos at = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-12, -9, -12), at.offset(12, 3, 12))) {
            if (!(mc.level.getBlockEntity(p) instanceof BulletinEntity be)) continue;
            Direction f = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
            double half = be.width() / 2, x = f.getAxis() == Direction.Axis.Z ? half : 0.15, z = f.getAxis() == Direction.Axis.X ? half : 0.15;
            AABB box = new AABB(p.getX() + 0.5 - x, p.getY() + BulletinRenderer.FOOT, p.getZ() + 0.5 - z,
                    p.getX() + 0.5 + x, p.getY() + BulletinRenderer.FOOT + be.height(), p.getZ() + 0.5 + z);
            var hit = box.clip(eye, to);
            if (hit.isEmpty() || hit.get().distanceTo(eye) > reach + 0.01) continue;
            open(null);
            e.setSwingHand(false);
            e.setCanceled(true);
            return;
        }
    }
}
