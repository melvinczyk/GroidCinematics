package com.groid.cinematics.added.monsterexpansion.util;

import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.damagesource.DamageSource;

/**
 * GROID: the original's DamageSourceMixin made every DamageSource an {@link ICombatData}. The port has no mixins: the data lives in a weak map beside the
 * source instead, which is all the mobs' weak-point system reads.
 */
public final class CombatData implements ICombatData {
    private static final Map<DamageSource, CombatData> DATA = Collections.synchronizedMap(new WeakHashMap<>());

    private boolean has;
    private DamageTypes.WeaponType weaponType = DamageTypes.WeaponType.SLASHING;
    private DamageTypes.ElementType elementType = DamageTypes.ElementType.NONE;
    private float elementalDamage;

    private CombatData() {}

    public static ICombatData of(DamageSource source) {
        return DATA.computeIfAbsent(source, s -> new CombatData());
    }

    @Override public boolean hasCombatData() { return has; }
    @Override public DamageTypes.WeaponType getWeaponType() { return weaponType; }
    @Override public DamageTypes.ElementType getElementType() { return elementType; }
    @Override public float getElementalDamage() { return elementalDamage; }
    @Override public void setWeaponType(DamageTypes.WeaponType t) { has = true; weaponType = t; }
    @Override public void setElementType(DamageTypes.ElementType t) { has = true; elementType = t; }
    @Override public void setElementalDamage(float d) { has = true; elementalDamage = d; }
}
