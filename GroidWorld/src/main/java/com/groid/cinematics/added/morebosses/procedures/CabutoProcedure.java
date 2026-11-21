package com.groid.cinematics.added.morebosses.procedures;

import com.groid.cinematics.added.morebosses.entity.CopperMonstrosityEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level.ExplosionInteraction;

/** GROID: the Wind Burst's hit on an entity (anything but the Copper Monstrosity): the same break-nothing explosion and particle sphere as {@link CargaDeVentoProcedure}. */
public class CabutoProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || entity instanceof CopperMonstrosityEntity) return;
        if (world instanceof Level level && !level.isClientSide()) level.explode((Entity) null, x, y, z, 3.0F, ExplosionInteraction.NONE);
        CargaDeVentoProcedure.sphere(world, x, y, z);
    }
}
