package com.groid.cinematics.added.antarchy.entity;

import com.groid.cinematics.added.antarchy.brain.Mind;
import com.groid.cinematics.added.antarchy.brain.TargetRead;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: the Spit Bug's mind (docs/ANTARCHY_OVERHAUL.md: it keeps its distance). Moves: its spit (now a modelled glob that leaves a sticky
 * puddle), Lob (behind cover, it arcs the spit high over what hides the target, at where it was last seen), Spray (cornered, three small gobs in a
 * fan and a hop back). Between them it holds seven to eleven blocks off: it backs away from anyone who closes.
 */
final class SpitBugBrain {
    private final SpitBugEntity b;
    final TargetRead read;
    final Mind mind;
    private @Nullable String forced;
    private @Nullable Vec3 lastSeen;

    SpitBugBrain(SpitBugEntity bug) {
        this.b = bug;
        this.read = new TargetRead(bug);
        this.mind = new Mind(bug.getRandom(), 1.0);
        mind.add("spit", r -> b.brainCanSpit(r.target(), false) ? 4 + (r.distance() > 6 ? 2 : 0) : 0, r -> b.brainSpit(null, 1)).cooldown(30);
        mind.add("lob", r -> lastSeen != null && r.target() != null && !b.hasLineOfSight(r.target()) && r.distance() <= 18 && b.brainCanSpit(r.target(), true)
                ? 5 + (r.covered() ? 2 : 0) : 0, r -> b.brainSpit(lastSeen, 1)).cooldown(50);
        mind.add("spray", r -> r.target() != null && r.distance() <= 4 && b.brainCanSpit(r.target(), false) ? 6 : 0, r -> b.brainSpit(null, 3)).cooldown(90);
    }

    Set<String> moveNames() { return mind.names(); }

    void tick(@Nullable LivingEntity target) {
        read.tick(target);
        mind.tick();
        if (target != null && b.hasLineOfSight(target)) lastSeen = target.position();
    }

    boolean act(@Nullable LivingEntity target) {
        if (target == null) return false;
        String f = forced;
        forced = null;
        return mind.act(read, f) != null;
    }

    boolean force(String name) {
        if (!mind.names().contains(name) || b.getTarget() == null) return false;
        forced = name;
        if (name.equals("lob") && lastSeen == null) lastSeen = b.getTarget().position();
        return act(b.getTarget());
    }

    void hurt(DamageSource source, float dealt) {
        read.hurtBy(source, dealt);
    }

    /** Where to stand: seven to eleven blocks off; null to stay put. */
    @Nullable
    Vec3 keepAway(LivingEntity t) {
        Vec3 away = b.position().subtract(t.position()).multiply(1, 0, 1);
        double d = away.length();
        if (d >= 7 || d < 1e-3) return null;
        return b.position().add(away.scale((9 - d) / d));
    }
}
