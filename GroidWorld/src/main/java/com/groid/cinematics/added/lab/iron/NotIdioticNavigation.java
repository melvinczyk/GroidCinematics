package com.groid.cinematics.added.lab.iron;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;

/** GROID: Groid World's own stand-in for an Iron's Spellbooks class of the same name (tools/port_lab.py): Travel Optics' lab fights without Iron's. */
public class NotIdioticNavigation extends GroundPathNavigation {
    public NotIdioticNavigation(Mob mob, Level level) { super(mob, level); }

    @Override
    protected PathFinder createPathFinder(int maxVisited) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisited * 2);
    }
}
