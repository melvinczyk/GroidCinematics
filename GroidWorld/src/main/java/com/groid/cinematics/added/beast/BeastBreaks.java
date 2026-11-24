package com.groid.cinematics.added.beast;

import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

/**
 * GROID: what a broken part costs the beast for good (on top of {@link Hunt}'s reel, limp and lost moves). Per broken part:
 * <ul>
 * <li><b>Head</b>: bites, grabs and charges deal 40% less; the beast fixes on whoever hurt it last (it will not drop its target for another,
 * its sight grows by half) and the blows that do not use the head hit 10% harder.</li>
 * <li><b>Fore leg or arm</b>: claws, slams and its strikes deal 35% less; 6% slower.</li>
 * <li><b>Hind leg</b>: charges and pounces deal 40% less; 12% slower (the limp's own slowness is on top).</li>
 * <li><b>Tail</b>: the tail's blows deal half; 3% slower (it has lost its balance).</li>
 * <li><b>Wing</b>: claws with it deal 30% less; 8% slower.</li>
 * <li><b>Body</b> (back, shell, hide): every blow 10% weaker, 5% slower.</li>
 * </ul>
 * One cut never takes a blow under 35% of its size; the slowing never passes 45%.
 */
public final class BeastBreaks {
    private BeastBreaks() {}

    private static final UUID SLOW = UUID.fromString("6b1c1e1a-6f0e-4d2b-9d7d-2b7c4c1a7e02");
    private static final UUID SIGHT = UUID.fromString("6b1c1e1a-6f0e-4d2b-9d7d-2b7c4c1a7e03");

    /** Which kinds of broken part weaken a move, and by how much each. */
    private static float cut(BeastDamage.Move m, Hunt.Kind k) {
        return switch (m) {
            case BITE, GRAB -> k == Hunt.Kind.HEAD ? 0.60F : 1F;
            case CLAW -> k == Hunt.Kind.LEG_FORE ? 0.65F : k == Hunt.Kind.WING ? 0.70F : 1F;
            case TAIL -> k == Hunt.Kind.TAIL ? 0.50F : 1F;
            case CHARGE -> k == Hunt.Kind.HEAD || k == Hunt.Kind.LEG_HIND ? 0.60F : 1F;
            case POUNCE -> k == Hunt.Kind.LEG_HIND ? 0.60F : k == Hunt.Kind.LEG_FORE ? 0.80F : 1F;
            case SLAM -> k == Hunt.Kind.LEG_FORE ? 0.65F : k == Hunt.Kind.HEAD ? 0.80F : 1F;
            case STRIKE, COMBO, FOOT, WAVE, SPIKE -> k == Hunt.Kind.LEG_FORE ? 0.65F : 1F;
            default -> 1F;
        };
    }

    private static boolean isHeadMove(BeastDamage.Move m) {
        return m == BeastDamage.Move.BITE || m == BeastDamage.Move.GRAB || m == BeastDamage.Move.CHARGE || m == BeastDamage.Move.SLAM;
    }

    /** The multiplier on a blow of {@code m} from this beast. */
    public static float damage(net.minecraft.world.entity.Entity mob, BeastDamage.Move m) {
        BeastParts bp = mob instanceof Mob mb ? BeastParts.get(mb) : null;
        if (bp == null || m == null) return 1F;
        float f = 1F;
        boolean head = false, body = false;
        for (int i = 0; i < bp.size(); i++) {
            BeastParts.Spec sp = bp.spec(i);
            if (!bp.broken(sp)) continue;
            Hunt.Kind k = Hunt.kind(sp.name());
            f *= cut(m, k);
            if (k == Hunt.Kind.HEAD) head = true;
            if (k == Hunt.Kind.BODY) body = true;
        }
        if (head && !isHeadMove(m)) f *= 1.10F;
        if (body) f *= 0.90F;
        f = Math.max(0.35F, f);
        if (BeastKit.LOG && f != 1F) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   breaks cut {} to x{}", m, f);
        return f;
    }

    /** Server: blood from every hurt part, steadier the worse it is (hurt: now and then; wounded: a drip; broken: a stream). */
    static void bleed(ServerLevel level, Mob mob, BeastParts bp, Hunt.State s) {
        if (bp == null || s.parts == null) return;
        int now = mob.tickCount;
        for (int i = 0; i < bp.size(); i++) {
            int st = Hunt.partState(mob, bp, i, s);
            if (st <= 0 || (now + i * 3) % (st == 1 ? 14 : st == 2 ? 5 : 2) != 0) continue;
            net.minecraft.world.phys.Vec3 at = bp.at(bp.spec(i).name());
            if (at == null) continue;
            com.groid.cinematics.vfx.Vfx.at(level, st >= 3 ? "beast/bleed_heavy" : "beast/bleed", at).send();
        }
    }

    /** Server: a part has just broken: a gush. */
    static void gush(ServerLevel level, net.minecraft.world.phys.Vec3 at) {
        if (at != null) com.groid.cinematics.vfx.Vfx.at(level, "beast/gush", at).send();
    }

    private static double slow(Hunt.Kind k) {
        return switch (k) {
            case LEG_FORE -> 0.06;
            case LEG_HIND -> 0.12;
            case TAIL -> 0.03;
            case WING -> 0.08;
            case BODY -> 0.05;
            default -> 0;
        };
    }

    /** A calamity's blows do not name a move, so a break cuts them as a whole: each broken part takes a share off (arms most, then the head, legs, body, tail, wings). */
    static float blended(Mob mob) {
        BeastParts bp = BeastParts.get(mob);
        if (bp == null) return 1F;
        float f = 1F;
        for (int i = 0; i < bp.size(); i++) {
            BeastParts.Spec sp = bp.spec(i);
            if (!bp.broken(sp)) continue;
            f *= switch (Hunt.kind(sp.name())) {
                case LEG_FORE -> 0.85F;
                case HEAD -> 0.85F;
                case LEG_HIND -> 0.9F;
                case BODY -> 0.92F;
                case TAIL, WING -> 0.95F;
            };
        }
        return Math.max(0.5F, f);
    }

    /** A calamity (light Hunt) hurting something: its broken parts weaken the blow. */
    public static void hurt(net.minecraftforge.event.entity.living.LivingHurtEvent e) {
        net.minecraft.world.entity.Entity by = e.getSource().getEntity();
        if (by == null || by.level().isClientSide()) return;
        MultipartWounds mw = by instanceof com.groid.cinematics.added.antarchy.entity.kraken.KrakenEntity k ? k.groid$wounds()
                : by instanceof com.groid.cinematics.added.kotm.gumborah.KingGumborahEntity g ? g.groid$wounds() : null;
        if (mw != null) {   // the beasts with boxes of their own
            float c = mw.blowCut();
            if (c < 1F) e.setAmount(e.getAmount() * c);
            return;
        }
        if (!(by instanceof com.groid.cinematics.added.kotm.KotmBeast kb)) return;
        float f = blended(kb);
        if (f < 1F) {
            if (BeastKit.LOG) org.apache.logging.log4j.LogManager.getLogger("beastkit").info("[beastkit]   breaks cut {} blow to x{}", kb.getType().getDescriptionId(), f);
            e.setAmount(e.getAmount() * f);
        }
    }

    /** Server, each tick of a Hunt beast: its slowing, its sight, a head-broken beast's grudge. */
    static void tick(ServerLevel level, Mob mob, BeastParts bp) {
        if (bp == null) return;
        double slow = 0;
        boolean head = false;
        for (int i = 0; i < bp.size(); i++) {
            BeastParts.Spec sp = bp.spec(i);
            if (!bp.broken(sp)) continue;
            Hunt.Kind k = Hunt.kind(sp.name());
            slow += slow(k);
            if (k == Hunt.Kind.HEAD) head = true;
        }
        modifier(mob, Attributes.MOVEMENT_SPEED, SLOW, slow > 0, -Math.min(0.45, slow), AttributeModifier.Operation.MULTIPLY_TOTAL);
        modifier(mob, Attributes.FOLLOW_RANGE, SIGHT, head, 0.5, AttributeModifier.Operation.MULTIPLY_TOTAL);
        if (head && !Hunt.away(mob) && mob.tickCount % 10 == 0) {
            LivingEntity by = mob.getLastHurtByMob();
            if (by instanceof Player p && p.isAlive() && !p.isCreative() && !p.isSpectator() && mob.getTarget() != by && mob.distanceToSqr(p) < 48 * 48) mob.setTarget(p);
        }
    }

    private static void modifier(Mob mob, net.minecraft.world.entity.ai.attributes.Attribute a, UUID id, boolean on, double v, AttributeModifier.Operation op) {
        AttributeInstance at = mob.getAttribute(a);
        if (at == null) return;
        AttributeModifier cur = at.getModifier(id);
        if (on && (cur == null || cur.getAmount() != v)) {
            if (cur != null) at.removeModifier(id);
            at.addTransientModifier(new AttributeModifier(id, "groid break", v, op));
        } else if (!on && cur != null) at.removeModifier(id);
    }
}
