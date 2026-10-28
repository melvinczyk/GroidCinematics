package com.groid.cinematics.board.client;

import com.groid.cinematics.board.Boards;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** The bulletin board's client side: the last data the server sent, the in-world screen and the grid screen. */
public final class BoardClient {
    private static CineNetwork.BoardData data = new CineNetwork.BoardData(java.util.List.of(), java.util.List.of());

    private BoardClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerBlockEntityRenderer(Boards.ENTITY.get(), c -> new BulletinRenderer()));
    }

    public static CineNetwork.BoardData data() {
        return data;
    }

    public static void set(CineNetwork.BoardData d) {
        data = d;
        for (var r : d.overall()) SoloHud.skin(r.id(), r.name());                                       // start the skin fetches before anyone looks
        for (var b : d.bosses()) for (var r : b.rows()) SoloHud.skin(r.id(), r.name());
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new BoardScreen());
    }
}
