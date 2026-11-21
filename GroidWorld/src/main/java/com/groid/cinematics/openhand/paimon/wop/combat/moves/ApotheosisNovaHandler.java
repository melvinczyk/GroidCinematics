package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonHitboxes;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): Apotheosis Nova, his second shape's ultimate (once, at under half his life). He rises over the floor with a sun of gem dust growing over
 * him, everyone near is drawn in, then four shock rings run out along the floor one after another (his Phantom Procession's floor wave, redrawn at the ring's
 * reach every other tick; his impact ring at this size would be a dome over the camera): <b>jump each ring</b>, whoever is standing on the floor when it
 * passes is struck. He comes down in a burst.
 */
public final class ApotheosisNovaHandler extends PaimonMove {
    private static final int RISE = 16, PULL_FROM = 10, PULL_TO = 42, FIRST = 46, GAP = 13, RINGS = 4, RING_TICKS = 24, DOWN = 104;
    private static final double HEIGHT = 4.5D, REACH = 26.0D, BAND = 1.1D;
    private static final float RING_DAMAGE = 14.0F, BURST_DAMAGE = 16.0F;
    private final Set<UUID>[] struck = newSets();
    private Vec3 floor = Vec3.ZERO;

    @SuppressWarnings("unchecked")
    private static Set<UUID>[] newSets() {
        Set<UUID>[] s = new Set[RINGS];
        for (int i = 0; i < RINGS; i++) s[i] = new HashSet<>();
        return s;
    }

    public ApotheosisNovaHandler(PaimonEntity boss) {
        super(boss, MoveId.APOTHEOSIS_NOVA);
    }

    @Override
    protected void begin() {
        this.floor = this.ground(this.boss.position());
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        this.boss.animate(24);
        Vec3 sun = this.floor.add(0, HEIGHT + 5.5D, 0);
        this.boss.effects().add(MoveId.BLACK_SUN_COLLAPSE, 4, sun, this.floor, 5.5F, FIRST + 4, 9100);   // the growing sun (seed 9100: his own Black Sun's)
        this.castSound(0.5F);
        AzazelCompat.play(this.boss.server(), this.floor, "azazel_phase", SoundEvents.BEACON_ACTIVATE, 1.2F, 0.5F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setNoGravity(true);
        if (this.tick < RISE) this.commitToward(this.floor.add(0, HEIGHT, 0), 0.5D, 0.45D);
        else if (this.tick < DOWN) this.boss.setDeltaMovement(Vec3.ZERO);
        if (this.tick >= PULL_FROM && this.tick <= PULL_TO) this.pull(this.floor, REACH, 0.075D, 0.0D);
        for (int i = 0; i < RINGS; i++) {
            int start = FIRST + i * GAP, age = this.tick - start;
            if (age == 0) {                                                  // a ring goes out along the floor
                this.boss.animate(i % 2 == 0 ? 22 : 18);
                WopAudio.at(this.boss, "impact", this.floor, 0.9F, 0.7F + 0.1F * i, 2);
                AzazelCompat.play(this.boss.server(), this.floor, "stomp", SoundEvents.GENERIC_EXPLODE, 1.0F, 0.6F + 0.1F * i);
            }
            if (age >= 0 && age <= RING_TICKS) {
                if (age % 2 == 0)                                            // the wave drawn where the ring is (size = radius / 0.9 for the first 24 ticks)
                    this.boss.effects().add(MoveId.PHANTOM_PROCESSION, 5, this.floor.add(0, 0.05D, 0), this.floor.add(0, 0.05D, 1), (float) (reach(age) * 0.9D), 3, 4100 + i);
                this.ring(age, this.struck[i]);
            }
        }
        if (this.tick == DOWN) {                                             // down, in a burst
            this.boss.setNoGravity(false);
            this.boss.teleportTo(this.floor.x, this.floor.y + 0.1D, this.floor.z);
            this.boss.animate(22);
            this.clearHit();
            this.burst(this.floor.add(0, 0.8D, 0), 6.0D, BURST_DAMAGE);
            this.pushOut(this.floor, 7.0D, 1.6D, 0.55D);
            this.boss.effects().add(MoveId.BLACK_SUN_COLLAPSE, 2, this.floor, this.floor, 6.0F, 50, 9300);   // his own detonation
            WopAudio.impact(this.boss, this.floor);
            AzazelCompat.impact(this.boss.server(), this.floor, true);
        }
    }

    /** The ring {@code age} ticks out: as wide as the effect draws it; anyone on the floor in its band is struck once. */
    private static double reach(int age) {
        return 1.0D + (REACH - 1.0D) * Math.min(1.0D, age / (double) RING_TICKS);
    }

    private void ring(int age, Set<UUID> struck) {
        double r = reach(age);
        AABB box = new AABB(this.floor, this.floor).inflate(r + BAND + 1, 3.0D, r + BAND + 1);
        for (Player p : this.boss.level().getEntitiesOfClass(Player.class, box, PaimonHitboxes::enemy)) {
            if (struck.contains(p.getUUID()) || !p.onGround()) continue;     // jumped it
            double d = Math.sqrt(p.distanceToSqr(this.floor.x, p.getY(), this.floor.z));
            if (Math.abs(d - r) > BAND || Math.abs(p.getY() - this.floor.y) > 2.5D) continue;
            struck.add(p.getUUID());
            if (PaimonHitboxes.hurt(this.boss, p, RING_DAMAGE)) {
                Vec3 away = PaimonHitboxes.flat(p.position().subtract(this.floor));
                p.setDeltaMovement(away.x * 0.9D, 0.5D, away.z * 0.9D);
                p.hurtMarked = true;
            }
        }
    }

    @Override
    public void finish() {
        this.boss.setNoGravity(false);
        super.finish();
    }

    @Override
    public boolean recovering() {
        return this.tick >= DOWN + 4;
    }
}
