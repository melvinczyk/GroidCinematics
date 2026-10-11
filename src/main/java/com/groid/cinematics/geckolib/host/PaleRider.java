package com.groid.cinematics.geckolib.host;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** The Pale Rider: its own entity ({@code groidcinematics:pale_soul_rider}), the SoulRider in its pale form (see {@link RiderBoss#makePale}). */
public class PaleRider extends SoulRider {
    public PaleRider(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        makePale();
    }

    @Override
    protected boolean paleForm() {
        return true;
    }
}
