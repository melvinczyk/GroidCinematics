package com.groid.cinematics.memory.delve.dwemer;

import com.groid.cinematics.memory.delve.foe.Foe;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** A Dwemer construct of the Delve (docs/delve/DWEMER.md): a {@link Foe} whose kin are the other constructs. */
public abstract class Construct extends Foe {
    protected Construct(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Override
    protected Class<? extends Foe> kin() {
        return Construct.class;
    }
}
