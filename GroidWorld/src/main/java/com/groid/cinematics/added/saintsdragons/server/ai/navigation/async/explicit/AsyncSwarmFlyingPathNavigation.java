package com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.explicit;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class AsyncSwarmFlyingPathNavigation extends FlyingPathNavigation {
    private final AsyncSwarmFlightController controller;

    public AsyncSwarmFlyingPathNavigation(Mob mob, Level level, AsyncSwarmFlightController controller) {
        super(mob, level);
        this.controller = controller;
    }

    public boolean moveTo(double x, double y, double z, double speedModifier) {
        this.controller.setWaypoint(new Vec3(x, y, z), speedModifier);
        return true;
    }

    public boolean moveTo(Entity entity, double speedModifier) {
        this.controller.setWaypoint(entity.position().add(0.0D, (double)entity.getBbHeight() * 0.5D, 0.0D), speedModifier);
        return true;
    }

    public void stop() {
        this.path = null;
        this.controller.clearWaypoint();
    }

    public boolean isDone() {
        return this.controller.isIdle();
    }

    public boolean isInProgress() {
        return !this.controller.isIdle();
    }

    public void tick() {
    }
}
