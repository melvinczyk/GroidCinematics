package com.groid.cinematics.added.infinitygolem.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class HasNoTargetProcedure {
    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean execute(Entity entity) {
        LivingEntity livingEntity;
        if (entity == null) {
            return false;
        }
        if (!(entity instanceof Mob)) return true;
        Mob _mobEnt = (Mob)entity;
        LivingEntity livingEntity2 = _mobEnt.getTarget();
        if (livingEntity2 == null) return true;
        if (entity instanceof Mob) {
            Mob _mobEnt2 = (Mob)entity;
            livingEntity = _mobEnt2.getTarget();
        } else {
            livingEntity = null;
        }
        if (livingEntity.isAlive()) return false;
        return true;
    }
}

