package com.groid.cinematics.openhand.paimon.wop.combat.moves;

import com.groid.cinematics.openhand.paimon.wop.combat.MoveId;
import com.groid.cinematics.openhand.paimon.wop.combat.PaimonMove;
import com.groid.cinematics.openhand.paimon.wop.compat.AzazelCompat;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import com.groid.cinematics.openhand.paimon.wop.finish.WopAudio;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * GROID (new, ours): Shardfall. His second shape: his hand up, a halo over him, and shards of gem dust fall on everyone near, one after another where each
 * of them is going (a falling blade and its mark on the floor, then a crater; his Heavenbreaker's and Halo Barrage's looks). Keep moving and change direction.
 */
public final class ShardfallHandler extends PaimonMove {
    private static final int GAP = 5, SHARDS = 8, WARN = 14, MAX_TARGETS = 4;
    private static final double REACH = 32.0D, RADIUS = 2.6D, LEAD = 9.0D;
    private static final float DAMAGE = 10.0F;
    private final List<Mark> marks = new ArrayList<>();

    private record Mark(Vec3 at, int strike, boolean last) {}

    public ShardfallHandler(PaimonEntity boss) {
        super(boss, MoveId.SHARDFALL);
    }

    @Override
    protected void begin() {
        this.boss.getNavigation().stop();
        this.boss.animate(20);
        Vec3 halo = this.boss.position().add(0, 6.2D, 0);
        this.fxAs(MoveId.IMPERIAL_HALO_BARRAGE, 4, halo, halo.add(this.direction), 3.2F, SHARDS * GAP + WARN, 1);
        this.castSound(0.75F);
    }

    @Override
    protected void update() {
        this.boss.getNavigation().stop();
        this.boss.setDeltaMovement(Vec3.ZERO);
        if (this.tick % GAP == 0 && this.tick / GAP < SHARDS) {             // a shard for each of them, where they are going
            int n = this.tick / GAP;
            List<Player> near = this.players(REACH);
            for (int i = 0; i < Math.min(MAX_TARGETS, near.size()); i++) {
                Player p = near.get(i);
                Vec3 lead = p.getDeltaMovement().multiply(LEAD, 0, LEAD);
                Vec3 at = this.ground(p.position().add(lead));
                this.fxAs(MoveId.HEAVENBREAKER_RUSH, 3, at.add(0, 16, 0), at.add(0, 0.1D, 0), (float) RADIUS, WARN + 4, 100 + n * 8 + i);
                this.marks.add(new Mark(at, this.tick + WARN, n == SHARDS - 1));
            }
            WopAudio.at(this.boss, "spear", this.boss.position(), 0.6F, 1.1F + n * 0.04F, 2);
        }
        for (Mark m : this.marks) {
            if (m.strike() != this.tick) continue;
            this.clearHit();
            this.burst(m.at().add(0, 0.6D, 0), RADIUS, m.last() ? DAMAGE * 1.3F : DAMAGE);
            this.fxAs(MoveId.IMPERIAL_HALO_BARRAGE, 2, m.at(), m.at().add(0, 1, 0), (float) RADIUS + 0.6F, 14, m.strike());
            WopAudio.impact(this.boss, m.at());
            if (m.last()) AzazelCompat.impact(this.boss.server(), m.at(), false);
        }
        this.marks.removeIf(m -> m.strike() < this.tick);
    }

    @Override
    public boolean recovering() {
        return this.tick >= SHARDS * GAP + WARN - 2;
    }
}
