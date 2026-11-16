package com.groid.cinematics.added.lab;

import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.ISSDamageTypes;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import java.util.function.Supplier;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * GROID: Travel Optics' spells, only as the damage their attack entities name (no spell is ever cast here, nothing of Iron's): the lab's attacks
 * keep their own code and deal the same damage, typed as fire, nature, aqua or plain magic.
 */
public final class LabSpells {
    public static final Supplier<AbstractSpell> TSUNAMI_SPELL = spell(TravelopticsDamageTypes.AQUA_MAGIC);
    public static final Supplier<AbstractSpell> VORTEX_OF_THE_DEEP_SPELL = spell(TravelopticsDamageTypes.AQUA_MAGIC);
    public static final Supplier<AbstractSpell> RIFT_OF_WANING_MOON_SPELL = spell(DamageTypes.INDIRECT_MAGIC);
    public static final Supplier<AbstractSpell> CATALYTIC_BLAST_FIRE = spell(ISSDamageTypes.FIRE_MAGIC);
    public static final Supplier<AbstractSpell> CATALYTIC_BLAST_AQUA = spell(TravelopticsDamageTypes.AQUA_MAGIC);
    public static final Supplier<AbstractSpell> CATALYTIC_BLAST_NATURE = spell(ISSDamageTypes.NATURE_MAGIC);
    public static final Supplier<AbstractSpell> DESCENT_OF_DECAY_SPELL = spell(ISSDamageTypes.NATURE_MAGIC);
    public static final Supplier<AbstractSpell> SUPERNOVA_SPELL = spell(DamageTypes.INDIRECT_MAGIC);

    private LabSpells() {}

    private static Supplier<AbstractSpell> spell(net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> type) {
        AbstractSpell s = new AbstractSpell(type);
        return () -> s;
    }
}
