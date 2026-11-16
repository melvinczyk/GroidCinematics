package com.groid.cinematics.added.lab.iron;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class SpellDamageSource extends DamageSource {
    public SpellDamageSource(Holder<DamageType> type, Entity direct, Entity cause) { super(type, direct, cause); }
}
