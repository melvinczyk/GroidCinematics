package com.groid.cinematics.geckolib.host;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Pale Knight: its own entity ({@code groidcinematics:pale_soul_rider_knight}), the RiderKnight in its pale form (see {@link RiderBoss#makePale}). */
public class PaleKnight extends RiderKnight {
    public PaleKnight(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        makePale();
    }

    @Override
    protected boolean paleForm() {
        return true;
    }
}
