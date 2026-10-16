package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.github.L_Ender.cataclysm.client.model.CMModelLayers;
import com.github.L_Ender.cataclysm.client.render.entity.Maledictus_Renderer;
import com.github.L_Ender.cataclysm.entity.InternalAnimationMonster.IABossMonsters.Maledictus.Maledictus_Entity;
import com.groid.cinematics.compat.cataclysm.maledictus.MaledictusBeats;
import com.groid.cinematics.cinema.client.ClientScenes;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** Cataclysm's Maledictus renderer with our posable model in place of its own (its layers draw whatever model the renderer has). Registered after Cataclysm's own. */
public final class MaledictusCineRenderer extends Maledictus_Renderer {
    public MaledictusCineRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new MaledictusPoseModel(ctx.bakeLayer(CMModelLayers.MALEDICTUS_MODEL));
    }

    /** In his death scene he does not topple over like any dying mob: he kneels, and falls when the scene says (his own animation). */
    @Override
    protected float getFlipDegrees(Maledictus_Entity e) {
        return ClientScenes.running(MaledictusBeats.DEATH) ? 0F : super.getFlipDegrees(e);
    }
}
