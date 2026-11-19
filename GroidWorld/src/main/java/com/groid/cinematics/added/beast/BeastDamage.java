package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.List;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

/**
 * GROID: what a ported beast's hit deals, and where it lands. Like our other bosses: its {@code ATTACK_DAMAGE} attribute times the move's share
 * ({@link Move}), not the originals' numbers written into each hit (Barioth's first claw was a flat 34, Anjanath's bite 6: no scale between them).
 * <ul>
 * <li>{@link #hurt}: every hit in the M3H and Unnamed procedures comes through here (tools/beast_moves.py wrote the M3H move table from what each
 * animation moves; the Unnamed hits are typed by the skill they are in). The source names the beast as the attacker, keeping its damage type.</li>
 * <li>{@link #area}: a bite, claw, tail, charge or pounce lands where that part of the body is on the frame it lands ({@link BeastParts}' zones),
 * not on the spot the target stood when the move began; slams keep their shockwave round the old spot too. Roars, breath and shots keep theirs.</li>
 * <li>{@link #projectile}: a beast's shot (wind ball, fireball, quill, spit, snowball) deals its {@link Move#SHOT} share.</li>
 * </ul>
 * The beasts' attack damage is set on the pack's scale (the 750-1250 health beasts deal 15-38) in their {@code createAttributes}.
 */
public final class BeastDamage {
    private BeastDamage() {}

    public enum Move {
        BITE(1.00F), CLAW(0.85F), TAIL(0.75F), SLAM(1.10F), CHARGE(1.20F), POUNCE(1.40F), GRAB(1.30F), BREATH(0.25F), SHOT(0.80F), ROAR(0.30F),
        /** The new kit moves (BeastKit): a quick hit of a combo, a ring or burst on the ground, an eruption, a falling strike. */
        COMBO(0.50F), FOOT(0.35F), WAVE(0.95F), SPIKE(0.95F), STRIKE(1.15F);
        public final float share;

        Move(float share) {
            this.share = share;
        }
    }

    /** M3H moves by animation (tools/beast_moves.py --java). */
    private static final Map<String, Move> M3H = Map.ofEntries(
            Map.entry("TETSUCABRAWILDASSAULT", Move.POUNCE),
            Map.entry("arzurosattack1", Move.CLAW),
            Map.entry("arzurosattack2", Move.CLAW),
            Map.entry("arzurosattack3", Move.CLAW),
            Map.entry("arzurosroar", Move.ROAR),
            Map.entry("arzuroswildassault", Move.POUNCE),
            Map.entry("bariothattack1", Move.CHARGE),
            Map.entry("bariothattack2", Move.CLAW),
            Map.entry("bariothattack3", Move.CLAW),
            Map.entry("bariothattack4", Move.CLAW),
            Map.entry("bariothattack5", Move.CHARGE),
            Map.entry("bariothattack6", Move.CLAW),
            Map.entry("bariothprojectile", Move.SHOT),
            Map.entry("bariothroar", Move.ROAR),
            Map.entry("bariothwildassault", Move.POUNCE),
            Map.entry("basariosattack1", Move.CLAW),
            Map.entry("basariosattack2", Move.CLAW),
            Map.entry("basariosattack3", Move.SLAM),
            Map.entry("basariosattack4", Move.CLAW),
            Map.entry("basariosattack5", Move.CLAW),
            Map.entry("basariosattack6", Move.CLAW),
            Map.entry("basariosprojectile", Move.SHOT),
            Map.entry("basariosroar", Move.ROAR),
            Map.entry("basarioswildassault", Move.POUNCE),
            Map.entry("leap", Move.POUNCE),
            Map.entry("nargaattack1", Move.CLAW),
            Map.entry("nargaattack2", Move.CHARGE),
            Map.entry("nargaattack3", Move.CHARGE),
            Map.entry("nargaattack4", Move.CLAW),
            Map.entry("nargaattack5", Move.CHARGE),
            Map.entry("nargaroar", Move.ROAR),
            Map.entry("nargawildassault", Move.POUNCE),
            Map.entry("plesiothattack1", Move.BITE),
            Map.entry("plesiothattack2", Move.CHARGE),
            Map.entry("plesiothattack3", Move.SLAM),
            Map.entry("plesiothattack4", Move.TAIL),
            Map.entry("plesiothattack5", Move.CLAW),
            Map.entry("plesiothattack6", Move.CHARGE),
            Map.entry("plesiothroar", Move.ROAR),
            Map.entry("plesiothwildassault", Move.POUNCE),
            Map.entry("popoattack", Move.BITE),
            Map.entry("rhenokaikaattack1", Move.CLAW),
            Map.entry("rhenokaikaattack2", Move.CLAW),
            Map.entry("rhenokaikaattack3", Move.SLAM),
            Map.entry("rhenokaikaattack4", Move.CLAW),
            Map.entry("rhenokaikaroar", Move.ROAR),
            Map.entry("rhenokaikawildassault", Move.POUNCE),
            Map.entry("tetsucabraattack1", Move.CLAW),
            Map.entry("tetsucabraattack2", Move.CLAW),
            Map.entry("tetsucabraattack3", Move.CLAW),
            Map.entry("tetsucabraattack4", Move.CLAW),
            Map.entry("tetsucabraroar", Move.ROAR),
            Map.entry("uragaanattack1", Move.SLAM),
            Map.entry("uragaanattack2", Move.BITE),
            Map.entry("uragaanattack3", Move.SLAM),
            Map.entry("uragaanattack4", Move.SLAM),
            Map.entry("uragaanattack5", Move.BITE),
            Map.entry("uragaanroar", Move.ROAR),
            Map.entry("uragaanwildassault", Move.POUNCE),
            Map.entry("zamtriosattack1", Move.CHARGE),
            Map.entry("zamtriosattack2", Move.CLAW),
            Map.entry("zamtriosattack3", Move.CLAW),
            Map.entry("zamtriosattack4", Move.SLAM),
            Map.entry("zamtriosattack5", Move.CLAW),
            Map.entry("zamtriosroar", Move.ROAR),
            Map.entry("zamtrioswildassault", Move.POUNCE),
            Map.entry("blangongaattack1", Move.CLAW),
            Map.entry("blangongaattack2", Move.CLAW),
            Map.entry("blangongaattack3", Move.CLAW),
            Map.entry("blangongaattack4", Move.SLAM),
            Map.entry("blangongaroar", Move.ROAR),
            Map.entry("blangongawildassault", Move.POUNCE),
            Map.entry("khezuattack1", Move.CLAW),
            Map.entry("khezuattack2", Move.BITE),
            Map.entry("khezuattack3", Move.CLAW),
            Map.entry("khezuattack4", Move.CLAW),
            Map.entry("khezuprojectile", Move.SHOT),
            Map.entry("khezuroar", Move.ROAR),
            Map.entry("khezuwildassault", Move.POUNCE),
            Map.entry("somnaattack1", Move.BITE),
            Map.entry("somnaattack2", Move.TAIL),
            Map.entry("somnaattack3", Move.CLAW),
            Map.entry("somnaattack4", Move.SLAM),
            Map.entry("DSsomnaroar", Move.ROAR),
            Map.entry("somnawildassault", Move.POUNCE)
    );

    /** Which zones a move strikes with (by zone name). */
    private static boolean strikes(Move m, String zone) {
        return switch (m) {
            case BITE, GRAB -> zone.matches("head|neck|chin|tusks|head_ice");
            case CLAW -> zone.matches(".*(arm|claw|blade|front|fin|wing).*");
            case TAIL -> zone.startsWith("tail");
            case CHARGE -> zone.matches("head|neck|chin|tusks|head_ice|body|back|shell|belly|mud_body|body_ice|front.*");
            case SLAM, POUNCE -> true;
            default -> false;
        };
    }

    /**
     * The beast a hit belongs to. The M3H wild assault is dealt by a separate hitbox entity that is not the beast: this is the beast itself, the one
     * the hitbox rides, or else the nearest beast of the hitbox's own family within 16 blocks (damage and zones are the beast's).
     */
    public static Entity owner(Entity e) {
        if (e == null || BeastParts.isBeast(e)) return e;
        if (e.getVehicle() != null && BeastParts.isBeast(e.getVehicle())) return e.getVehicle();
        String fam = e.getType().builtInRegistryHolder().key().location().getPath().replace("_wa_hitbox", "").replace("wa_hitbox", "");
        Entity best = null;
        double bd = 256.0;
        for (Mob m : e.level().getEntitiesOfClass(Mob.class, e.getBoundingBox().inflate(16.0), BeastParts::isBeast)) {
            String n = m.getType().builtInRegistryHolder().key().location().getPath();
            double d = m.distanceToSqr(e) * (fam.length() > 2 && (n.contains(fam) || fam.contains(n)) ? 0.25 : 1.0);
            if (d < bd) { bd = d; best = m; }
        }
        return best != null ? best : e;
    }

    /** The move a beast is playing: its animation's (M3H), or null. */
    public static Move playing(Entity mob) {
        return M3H.get(BeastParts.playing(mob));
    }

    public static float amount(Entity mob, Move m) {
        if (!(mob instanceof LivingEntity l) || l.getAttribute(Attributes.ATTACK_DAMAGE) == null) return 0F;
        return (float) l.getAttributeValue(Attributes.ATTACK_DAMAGE) * m.share * (BeastParts.enraged(mob) ? 1.1F : 1F) * BeastBreaks.damage(mob, m);
    }

    /**
     * A hit from {@code mob} on {@code victim}: {@code move} (null: the move it is playing, a claw if none), {@code source} the original's (its damage type
     * kept, the beast named as attacker), {@code strength} the M3H beasts' rage counter (+3% a point).
     */
    public static boolean hurt(Entity victim, DamageSource source, Entity mob, Move move, double strength) {
        if (mob == null) return victim.hurt(source, 0F);
        // GROID 0.262 (owner: "some damage Basarios itself"): the procedures hurt everything in their box, which now reaches the beast's own parts and its
        // wild-assault hitbox; a beast never hurts itself, its parts, or another beast (the originals tagged the last out by entity type)
        if (victim == mob || victim instanceof net.minecraftforge.entity.PartEntity<?> pe && pe.getParent() == mob || BeastParts.isBeast(victim)) return false;
        Move m = move != null ? move : playing(mob);
        if (m == null) m = Move.CLAW;
        if (!reaches(victim, mob, m)) return false;
        DamageSource src = source.getEntity() == null ? new DamageSource(source.typeHolder(), mob) : source;
        return victim.hurt(src, amount(mob, m) * (float) (1.0 + 0.03 * Math.max(0, strength)));
    }

    /**
     * A blow of an M3H beast only lands on someone within the swing of its body, like any mob's melee: the originals' areas were round the point where the
     * target stood when the move began (and the beast's box was a sea wider than its model), so they hurt from a long way off. Shots, breath, roars and
     * the pounce (it lands on the target) are not gated.
     */
    static boolean reaches(Entity victim, Entity mob, Move m) {
        if (!(mob.getClass().getName().contains(".m3h."))) return true;
        BeastBody.Profile p = BeastBody.of(mob);
        if (p == null) return true;
        double reach = switch (m) {
            case BITE, CLAW, SLAM, GRAB, COMBO -> p.radius() + 2.6 * BeastScale.of(mob);
            case TAIL -> p.radius() + p.back() * 0.55;
            case CHARGE -> p.radius() + 3.2 * BeastScale.of(mob);
            default -> -1;
        };
        if (reach < 0) return true;
        double dx = victim.getX() - mob.getX(), dz = victim.getZ() - mob.getZ();
        return Math.sqrt(dx * dx + dz * dz) <= reach + victim.getBbWidth() / 2.0;
    }

    /** The kit moves ({@link BeastKit}) test their own geometry: no reach gate on top. */
    public static boolean hurtDirect(Entity victim, DamageSource source, Entity mob, Move move) {
        if (mob == null) return victim.hurt(source, 0F);
        DamageSource src = source.getEntity() == null ? new DamageSource(source.typeHolder(), mob) : source;
        return victim.hurt(src, amount(mob, move) * 1F);
    }

    public static boolean hurt(Entity victim, DamageSource source, Entity mob, Move move) {
        return hurt(victim, source, mob, move, 0);
    }

    /** Where a hit looks for its victims: the striking zones, grown a little; or the original's box round {@code c}. */
    public static AABB area(Entity mob, Vec3 c, double r, Move move) {
        // GROID 0.260 (owner: the claws and the rend never hit): the original procedures box 'r' round the beast's MIDDLE, but the fight goal stops the
        // target at the trunk's edge, a body-length out. The box grows by how far the body reaches ahead (its profile's front), so a target standing where
        // the beast stands it is inside the swing.
        BeastBody.Profile prof = BeastBody.of(mob);
        double reach = prof == null ? 0 : prof.front() * 0.8;
        AABB old = new AABB(c, c).inflate(r + reach);
        BeastParts bp = BeastParts.get(mob);
        Move m = move != null ? move : playing(mob);
        if (bp == null || m == null) return old;
        AABB box = null;
        for (var p : bp.parts())
            if (strikes(m, ((BeastPart) p).partName())) box = box == null ? p.getBoundingBox() : box.minmax(p.getBoundingBox());
        if (box == null) return old;
        box = box.inflate(1.25 + reach * 0.6);
        return m == Move.SLAM ? box.minmax(new AABB(c, c).inflate(r * 0.7)) : box;   // a slam's shockwave still spreads round the spot
    }

    /** Projectiles: a beast's shot deals its {@link Move#SHOT} share of the beast's attack. */
    public static void projectile(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof Projectile pr && pr.getOwner() != null && BeastParts.isBeast(pr.getOwner()))
            event.setAmount(amount(pr.getOwner(), Move.SHOT));
    }

    /** The zone list a test may print. */
    public static List<String> moves() {
        return M3H.keySet().stream().sorted().toList();
    }
}
