package com.groid.cinematics.added.lab.entity.mobs.dungeon_guardian;

import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabSounds;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackGoal.AttackType;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathAttackHelper;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.visual.TOScreenShakeEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.iron.MagicManager;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The Dungeon Guardians' signature attacks (docs/delve/KEEPERS.md, the table "The eleven"): a <b>verse</b> (any phase) and a <b>finale</b> (the last phase) for each
 * set but Toxic, whose keeper is the base Zaevorath. Each is an {@link AttackType} on one of his clips (so the body animates properly) with its payload built here from a
 * few mechanics: strikes (a telegraphed spot, then a burst, an effect and sometimes a lingering patch), expanding or closing rings with a safe gap, riders crossing the
 * room, safe circles, pulses, a storm, a weighing. Everything is telegraphed on the floor in the phase's colour first (BossKit rule); numbers are multiples of the
 * keeper's own attack damage and a share of the victim's health, like his other attacks, and the delve's Norm sets the keeper's attack itself.
 */
public final class KeeperAttacks {
    private KeeperAttacks() {}

    /** Per set: {verse, finale}. */
    private static final Map<String, AttackType[]> SIG = Map.ofEntries(
            Map.entry("frozen", new AttackType[]{AttackType.FROZEN_VERSE, AttackType.FROZEN_FINALE}),
            Map.entry("tomb", new AttackType[]{AttackType.TOMB_VERSE, AttackType.TOMB_FINALE}),
            Map.entry("copper", new AttackType[]{AttackType.COPPER_VERSE, AttackType.COPPER_FINALE}),
            Map.entry("stone_labyrinth", new AttackType[]{AttackType.STONE_VERSE, AttackType.STONE_FINALE}),
            Map.entry("magnetic", new AttackType[]{AttackType.MAGNETIC_VERSE, AttackType.MAGNETIC_FINALE}),
            Map.entry("archaion", new AttackType[]{AttackType.ARCHAION_VERSE, AttackType.ARCHAION_FINALE}),
            Map.entry("asterion", new AttackType[]{AttackType.ASTERION_VERSE, AttackType.ASTERION_FINALE}),
            Map.entry("draugr", new AttackType[]{AttackType.DRAUGR_VERSE, AttackType.DRAUGR_FINALE}),
            Map.entry("dwemer", new AttackType[]{AttackType.DWEMER_VERSE, AttackType.DWEMER_FINALE}),
            Map.entry("sanctum", new AttackType[]{AttackType.SANCTUM_VERSE, AttackType.SANCTUM_FINALE}));
    /** Per set: its third attack, drawn on its own cooldown (a different shape of fight from the verse and the finale). */
    private static final Map<String, AttackType> EXTRA = Map.of(
            "frozen", AttackType.FROZEN_EXTRA, "tomb", AttackType.TOMB_EXTRA, "copper", AttackType.COPPER_EXTRA, "stone_labyrinth", AttackType.STONE_EXTRA,
            "magnetic", AttackType.MAGNETIC_EXTRA, "archaion", AttackType.ARCHAION_EXTRA, "asterion", AttackType.ASTERION_EXTRA, "draugr", AttackType.DRAUGR_EXTRA,
            "dwemer", AttackType.DWEMER_EXTRA, "sanctum", AttackType.SANCTUM_EXTRA);
    private static final Set<AttackType> ALL = EnumSet.noneOf(AttackType.class);

    static {
        for (AttackType[] a : SIG.values()) {
            ALL.add(a[0]);
            ALL.add(a[1]);
        }
        ALL.addAll(EXTRA.values());
    }

    public static boolean isSignature(AttackType a) {
        return a != null && ALL.contains(a);
    }

    /** The keeper's live state: pending effects, the cooldowns of its two attacks, the dead it raised, where its target has been. */
    public static final class State {
        final List<Ev> events = new ArrayList<>();
        final List<UUID> adds = new ArrayList<>();
        final List<Vec3> trail = new ArrayList<>();
        int verseCd = 160, finaleCd = 260, extraCd = 240;
        Vec3 home;                                   // where the fight began: the arena rule works round it
        int ruleT;
        final List<Patch> acid = new ArrayList<>();
        final java.util.Map<UUID, Vec3> corpses = new java.util.HashMap<>();
    }

    interface Ev {
        /** True when finished. */
        boolean tick(DungeonGuardianEntity g);
    }

    /** The signature the keeper starts next, or null: a verse now and then, the finale once the last phase is on. Called as it picks its next attack. */
    public static AttackType pick(ZaevorathBossEntity z) {
        if (!(z instanceof DungeonGuardianEntity g)) return null;
        AttackType[] s = SIG.get(g.profile().id());
        if (s == null) return null;
        State st = g.keeper();
        if (g.getTags().remove("keeper_verse")) return s[0];                         // dev: /tag <keeper> add keeper_verse | keeper_finale starts it next
        if (g.getTags().remove("keeper_finale")) return s[1];
        if (g.getTags().remove("keeper_extra")) return EXTRA.get(g.profile().id());
        if (g.phaseIndex() == 2 && st.finaleCd <= 0) {
            st.finaleCd = 900;
            return s[1];
        }
        if (st.extraCd <= 0 && g.getRandom().nextFloat() < 0.5f) {
            st.extraCd = 380;
            return EXTRA.get(g.profile().id());
        }
        if (st.verseCd <= 0 && g.getRandom().nextFloat() < 0.5f) {
            st.verseCd = 340;
            return s[0];
        }
        return null;
    }

    /** Each entity tick (server): its cooldowns, its pending effects, the raised dead's shield, the trail of its target. */
    public static void step(DungeonGuardianEntity g) {
        State st = g.keeper();
        if (st.verseCd > 0) st.verseCd--;
        if (st.finaleCd > 0) st.finaleCd--;
        if (st.extraCd > 0) st.extraCd--;
        LivingEntity tg = g.getTarget();
        if (tg != null) {
            st.trail.add(tg.position());
            if (st.trail.size() > 60) st.trail.remove(0);
        }
        if (tg != null && tg.isAlive()) {
            if (st.home == null) st.home = g.position();
            rule(g, st, tg);
        }
        for (Ev e : new ArrayList<>(st.events)) if (e.tick(g)) st.events.remove(e);
        if (!st.adds.isEmpty()) {                                                          // Horn of the Barrow: a ghost shield while any of the dead stand
            st.adds.removeIf(id -> !(((net.minecraft.server.level.ServerLevel) g.level()).getEntity(id) instanceof LivingEntity l) || !l.isAlive());
            if (!st.adds.isEmpty()) {
                g.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 6, 3, false, false));
                if (g.tickCount % 4 == 0) fx(g, ParticleTypes.SOUL, g.position().add(0, 6, 0), 6, 4, 5, 4, 0.02);
            }
        }
    }

    /** It died or left: its pending effects and the dead it raised go with it. */
    public static void clear(DungeonGuardianEntity g) {
        State st = g.keeper();
        st.events.clear();
        if (!(g.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        for (UUID id : st.adds) if (sl.getEntity(id) != null) sl.getEntity(id).discard();
        st.adds.clear();
    }

    // ---- the attacks, by animation tick (t) ----

    public static void tick(ZaevorathBossEntity z, AttackType a, int t, LivingEntity target) {
        if (!(z instanceof DungeonGuardianEntity g) || g.level().isClientSide || target == null) return;
        State st = g.keeper();
        Vec3 me = g.position(), tp = target.position();
        if (t == 1) com.groid.cinematics.GroidCinematics.LOG.info("[keeper] {} starts {} (target {} blocks away)", g.profile().id(), a, (int) me.distanceTo(tp));
        switch (a) {
            case FROZEN_VERSE -> {                                                      // Rime Shackle: ice lances ring the target, then a chain hauls it in
                if (t == 8) {
                    cry(g);
                    for (int i = 0; i < 6; i++) {
                        double r = 4.5, an = i * Math.PI / 3 + g.getRandom().nextFloat() * 0.3;
                        st.events.add(new Strike(g, tp.add(Math.cos(an) * r, 0, Math.sin(an) * r), 2.2f, 28, 0.5f, 0.06f, Eff.SLOW, 0));
                    }
                }
                if (t == 40 && me.distanceTo(tp) > 6) {
                    for (int i = 1; i < 14; i++) fx(g, ParticleTypes.SNOWFLAKE, me.add(tp.subtract(me).scale(i / 14.0)).add(0, 3.5 - i * 0.2, 0), 4, 0.2, 0.2, 0.2, 0.02);
                    pull(g, target, 1.5);
                    hit(g, target, 0.3f, 0.03f);
                }
            }
            case FROZEN_FINALE -> {                                                     // Whiteout: only lantern circles are warm
                if (t == 10) {
                    cry(g);
                    st.events.add(new Safe(g, circles(g, 4, 9, 18, 4.5), 4.5f, 12, 120, true, 0xFFC060));
                }
            }
            case TOMB_VERSE -> {                                                        // Plague of Sand: a storm drags and withers
                if (t == 22) {
                    mark(g, tp, 7.5f, 14, g.getShieldColorHex());
                }
                if (t == 36) st.events.add(new Storm(g, tp, 7.5f, 80));
            }
            case TOMB_FINALE -> {                                                       // Weighing: the floor splits; stand on the lighter side
                if (t == 10) {
                    cry(g);
                    st.events.add(new Weighing(g, me, g.getRandom().nextFloat() * (float) Math.PI * 2, g.getRandom().nextBoolean() ? 1 : -1, 70));
                }
            }
            case COPPER_VERSE -> {                                                      // Rod Storm: bolts on marked circles
                if (t == 8) {
                    cry(g);
                    st.events.add(new Strike(g, tp, 2.6f, 30, 0.6f, 0.07f, Eff.NONE, 0));
                    for (int i = 0; i < 6; i++) {
                        double an = g.getRandom().nextFloat() * Math.PI * 2, r = 3 + g.getRandom().nextFloat() * 8;
                        st.events.add(new Strike(g, tp.add(Math.cos(an) * r, 0, Math.sin(an) * r), 2.6f, 22 + i * 4, 0.6f, 0.07f, Eff.NONE, 0));
                    }
                }
            }
            case COPPER_FINALE -> {                                                     // Overcharge: it plates itself, then discharges a ring: jump
                if (t == 4) g.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, 2, false, false));
                if (t >= 4 && t < 70 && t % 3 == 0) fx(g, ParticleTypes.ELECTRIC_SPARK, me.add(0, 5, 0), 8 + t / 4, 4, 5, 4, 0.2);
                if (t == 50) mark(g, me, 28, 22, g.getShieldColorHex());
                if (t == 72) {
                    shake(g);
                    st.events.add(new Ring(g, me, 3, 29, 0.9, Float.NaN, 0, 1.0f, 0.16f, false));
                }
            }
            case STONE_VERSE -> {                                                       // Wall Raise: mossy ridges rise round the target
                if (t == 30) {
                    cry(g);
                    Vec3 away = me.subtract(tp).normalize();
                    for (int i = 0; i < 9; i++) {
                        double an = i * Math.PI * 2 / 9;
                        Vec3 dir = new Vec3(Math.cos(an), 0, Math.sin(an));
                        if (dir.dot(away) > 0.85) continue;                              // the lane toward it stays open
                        st.events.add(new Strike(g, tp.add(dir.scale(5.5)), 2.3f, 26 + i, 0.5f, 0.05f, Eff.LIFT, 30));
                    }
                }
            }
            case STONE_FINALE -> {                                                      // Collapse: the ceiling drops chunks on marked tiles
                if (t == 8) {
                    cry(g);
                    for (int i = 0; i < 18; i++) {
                        double an = g.getRandom().nextFloat() * Math.PI * 2, r = 4 + g.getRandom().nextFloat() * 20;
                        st.events.add(new Strike(g, me.add(Math.cos(an) * r, 0, Math.sin(an) * r), 3.2f, 30 + i * 3, 0.9f, 0.1f, Eff.LIFT, 0));
                    }
                    st.events.add(new Strike(g, tp, 3.2f, 36, 0.9f, 0.1f, Eff.LIFT, 0));
                }
            }
            case MAGNETIC_VERSE -> {                                                    // Polarity Pulse: scarlet pulls, azure pushes
                if (t == 22 || t == 47 || t == 72) {
                    boolean pull = t != 47;
                    mark(g, me, 26, 14, pull ? 0xE03050 : 0x3070FF);
                    st.events.add(new Pulse(g, 14, pull, 26, 0.6f, 0.05f));
                }
            }
            case MAGNETIC_FINALE -> {                                                   // Flux Storm: charged bolts fly at you by polarity
                if (t >= 10 && t <= 62 && t % 6 == 4) ZaevorathAttackHelper.spawnHomingCatalyticBolt(g, target);
                if (t == 40) st.events.add(new Pulse(g, 14, false, 26, 0.8f, 0.08f));
                if (t == 26) mark(g, me, 26, 14, 0x3070FF);
            }
            case ARCHAION_VERSE -> {                                                    // Shriek: it listens, so it strikes where the noise was
                Vec3 spot = target.isSprinting() || target.swinging || st.trail.size() < 40 ? tp : st.trail.get(st.trail.size() - 40);
                if (t == 22) st.events.add(new Strike(g, spot, 7f, 26, 0.7f, 0.08f, Eff.DARK, 0));
            }
            case ARCHAION_FINALE -> {                                                   // Warden's Sweep: darkness, then a wave with one quiet pocket
                if (t == 4) for (LivingEntity e : victims(g, me, 40)) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 110, 0));
                if (t == 30) {
                    shake(g);
                    st.events.add(new Ring(g, me, 3, 32, 0.55, (float) (g.getRandom().nextFloat() * Math.PI * 2), 0.5f, 1.0f, 0.15f, false));
                }
            }
            case ASTERION_VERSE -> {                                                    // Gore and Fire: a lane of Greek fire runs at you
                if (t == 40 || t == 110) {
                    cry(g);
                    Vec3 dir = new Vec3(tp.x - me.x, 0, tp.z - me.z).normalize();
                    for (int i = 0; i < 12; i++) st.events.add(new Strike(g, me.add(dir.scale(5 + i * 2.6)), 2.4f, 8 + i * 3, 0.45f, 0.04f, Eff.FIRE, 40));
                }
            }
            case ASTERION_FINALE -> {                                                   // The Maze Turns: a bronze wall closes in with one gap
                if (t == 10) {
                    cry(g);
                    st.events.add(new Ring(g, me, 30, 5, 0.42, (float) (g.getRandom().nextFloat() * Math.PI * 2), 0.42f, 1.0f, 0.16f, true));
                }
            }
            case DRAUGR_VERSE -> {                                                      // Horn of the Barrow: the dead rise, a ghost shield while any stand
                if (t == 15 && st.adds.isEmpty()) {
                    cry(g);
                    summon(g, target, 3);
                }
            }
            case DRAUGR_FINALE -> {                                                     // Wild Hunt: spectral riders cross the room on lines
                if (t == 8) {
                    cry(g);
                    double an = g.getRandom().nextFloat() * Math.PI * 2;
                    Vec3 dir = new Vec3(Math.cos(an), 0, Math.sin(an)), side = new Vec3(-dir.z, 0, dir.x);
                    for (int i = -2; i <= 2; i++) {
                        Vec3 start = me.add(dir.scale(-30)).add(side.scale(i * 7.5));
                        st.events.add(new Rider(g, start, dir, 0.85, 74, (i + 2) * 7, 0.8f, 0.09f));
                        for (int k = 0; k < 20; k++) fx(g, ParticleTypes.SNOWFLAKE, start.add(dir.scale(k * 1.5)).add(0, 0.2, 0), 1, 0.1, 0.1, 0.1, 0);
                    }
                }
            }
            case DWEMER_VERSE -> {                                                      // Steam Vent: vents open in a line, jets sweep
                if (t == 45 || t == 70 || t == 96) {
                    Vec3 dir = new Vec3(tp.x - me.x, 0, tp.z - me.z).normalize();
                    for (int i = 0; i < 5; i++) st.events.add(new Strike(g, me.add(dir.scale(6 + i * 5)), 3f, 12 + i * 2, 0.5f, 0.05f, Eff.LIFT, 0));
                }
            }
            case DWEMER_FINALE -> {                                                     // Pressure Release: it builds pressure, then vents room-wide; one alcove is shielded
                if (t == 6) {
                    cry(g);
                    st.events.add(new Safe(g, circles(g, 1, 12, 20, 4.8), 4.8f, 8, 78, false, 0x70C0FF));
                }
                if (t > 6 && t < 78 && t % 2 == 0) fx(g, ParticleTypes.CAMPFIRE_COSY_SMOKE, me.add(0, 6, 0), 3, 2 + t * 0.05, 1, 2 + t * 0.05, 0.05);
            }
            case SANCTUM_VERSE -> {                                                     // Soul Tithe: it marks you; the mark is hunted by spirits
                if (t == 12) {
                    target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0));
                    cry(g);
                }
                if (t == 12 || t == 26 || t == 40) ZaevorathAttackHelper.spawnHomingCatalyticBolt(g, target);
                if (t % 4 == 0 && t >= 12 && t < 60) fx(g, ParticleTypes.SOUL, target.position().add(0, target.getBbHeight() + 0.6, 0), 3, 0.2, 0.2, 0.2, 0.02);
            }
            case SANCTUM_FINALE -> {                                                    // Soul Pyre (the candle ward's place): soul fire follows you and lingers
                if (t >= 10 && t <= 100 && t % 9 == 1) st.events.add(new Strike(g, target.position(), 2.8f, 22, 0.5f, 0.05f, Eff.FIRE, 70));
            }
            case FROZEN_EXTRA -> {                                                      // Icicle Storm: icicles drop from the ceiling onto marked spots, one always on you
                if (t >= 20 && t <= 70 && t % 4 == 0) {
                    cry(g);
                    Vec3 at = t % 8 == 0 ? tp : tp.add((g.getRandom().nextFloat() - 0.5) * 16, 0, (g.getRandom().nextFloat() - 0.5) * 16);
                    st.events.add(new Drop(g, at, 2.2f, 26, "icicle"));
                }
            }
            case TOMB_EXTRA -> {                                                        // Sinking Sand: the floor turns to a pit that drags you to the middle, where an obelisk erupts
                if (t == 24) {
                    cry(g);
                    st.events.add(new Pit(g, tp, 8f, 90));
                }
            }
            case COPPER_EXTRA -> {                                                      // Molten Lob: it spits globs of molten copper that land as burning pools
                if (t == 22 || t == 40 || t == 58) {
                    cry(g);
                    Vec3 aim = t == 22 ? tp : tp.add((g.getRandom().nextFloat() - 0.5) * 8, 0, (g.getRandom().nextFloat() - 0.5) * 8);
                    st.events.add(new Glob(g, me.add(new Vec3(tp.x - me.x, 0, tp.z - me.z).normalize().scale(6)).add(0, 8, 0), aim, 26));
                }
            }
            case STONE_EXTRA -> {                                                       // Rolling Stones: boulders roll across the room in lanes; one lane is open
                if (t == 30 || t == 80) {
                    cry(g);
                    Vec3 dir = new Vec3(tp.x - me.x, 0, tp.z - me.z).normalize(), side = new Vec3(-dir.z, 0, dir.x);
                    int gap = -1 + g.getRandom().nextInt(3);
                    for (int k = -2; k <= 2; k++) {
                        if (k == gap) continue;
                        st.events.add(new Roller(g, me.add(dir.scale(5)).add(side.scale(k * 7.5)), dir, 0.8, 52, 30 + Math.abs(k) * 4));
                    }
                }
            }
            case MAGNETIC_EXTRA -> {                                                    // Polarity: two great magnets rise either side of you; the field pulls you to one and pushes you from the other, then swaps. Iron armour is dragged harder
                if (t == 14) {
                    cry(g);
                    Vec3 dir = new Vec3(tp.x - me.x, 0, tp.z - me.z).normalize(), side = new Vec3(-dir.z, 0, dir.x);
                    st.events.add(new Magnet(g, tp.add(side.scale(13)), tp.add(side.scale(-13)), 130));
                }
            }
            case ARCHAION_EXTRA -> {                                                    // Stillness: the sensors listen; whatever moves, sprints, jumps or strikes in the listening is struck
                if (t == 16) {
                    cry(g);
                    st.events.add(new Listen(g, tp));
                }
            }
            case ASTERION_EXTRA -> {                                                    // Daedalus's Spokes: a great brazier lights and three arms of Greek fire sweep round it; jump them
                if (t == 30) {
                    cry(g);
                    st.events.add(new Sweep(g, tp, 3, 15f, 0.03, 130, 40));
                }
            }
            case DRAUGR_EXTRA -> {                                                      // Grave Call: bone tusks break the ground and skeletons climb out
                if (t == 26) {
                    cry(g);
                    for (int i = 0; i < 5; i++) {
                        double an = i * Math.PI * 2 / 5 + 0.4;
                        st.events.add(new Strike(g, tp.add(Math.cos(an) * 4.5, 0, Math.sin(an) * 4.5), 2.4f, 20 + i * 3, 0.5f, 0.06f, Eff.SLOW, 20));
                    }
                }
                if (t == 40 && st.adds.isEmpty()) summonSkeletons(g, target, 3);
            }
            case DWEMER_EXTRA -> {                                                      // Pressure Lines: brass pipes rise round the room and blast lines of steam across it
                if (t == 26) {
                    cry(g);
                    double base = g.getRandom().nextFloat() * Math.PI * 2;
                    for (int i = 0; i < 6; i++) {
                        double an = base + i * Math.PI / 3;
                        Vec3 pipe = tp.add(Math.cos(an) * 11, 0, Math.sin(an) * 11);
                        Vec3 dir = new Vec3(tp.x - pipe.x, 0, tp.z - pipe.z).normalize();
                        st.events.add(new Jet(g, pipe, dir, 26, 34 + i * 9));
                    }
                }
            }
            case SANCTUM_EXTRA -> {                                                     // Candle Vigil: soul candles are lit round you; each sends a hunting wisp after you, one after another
                if (t == 18) {
                    cry(g);
                    st.events.add(new Vigil(g, tp, 5));
                }
            }
            default -> {
            }
        }
    }

    // ---- mechanics ----

    enum Eff { NONE, SLOW, LIFT, FIRE, WITHER, DARK }

    /** A telegraphed spot: a decal for {@code delay} ticks, then a burst that hurts what stands in it and may leave a patch. */
    static final class Strike implements Ev {
        final Vec3 pos;
        final float r, mult, hp;
        final int delay, linger;
        final Eff eff;
        int age;

        Strike(DungeonGuardianEntity g, Vec3 pos, float r, int delay, float mult, float hp, Eff eff, int linger) {
            this.pos = pos; this.r = r; this.delay = delay; this.mult = mult; this.hp = hp; this.eff = eff; this.linger = linger;
            mark(g, pos, r, delay, g.getShieldColorHex());
            if (leads(g, eff)) props(g, pos, r, eff, delay + Math.max(linger, 0) + 14);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            ParticleOptions[] lk = look(g);
            if (age == delay && !leads(g, eff)) props(g, pos, r, eff, Math.max(linger, 0) + 30);
            if (age < delay && age % 3 == 0) fx(g, lk[1], pos.add(0, 0.2, 0), 2, r * 0.5, 0.1, r * 0.5, 0.01);
            if (age == delay) {
                for (int h = 0; h < 9; h++) fx(g, lk[0], pos.add(0, h * 0.8, 0), 5, r * 0.3, 0.2, r * 0.3, 0.05);
                fx(g, lk[1], pos.add(0, 0.3, 0), 30, r * 0.7, 0.2, r * 0.7, 0.12);
                if (eff == Eff.NONE && g.getShieldColorHex() != 0 && lk[0] == ParticleTypes.ELECTRIC_SPARK) bolt(g, pos);
                g.level().playSound(null, net.minecraft.core.BlockPos.containing(pos), LabSounds.ZAEVORATH_STOMP.get(), g.getSoundSource(), 2.5f, 1.4f);
                List<LivingEntity> vs = victims(g, pos, r);
                if (!vs.isEmpty()) com.groid.cinematics.GroidCinematics.LOG.info("[keeper] strike at {} hits {}", pos, vs.size());
                for (LivingEntity e : vs) {
                    hit(g, e, mult, hp);
                    apply(g, e, eff);
                }
            }
            if (age > delay && linger > 0) {
                if (age % 3 == 0) fx(g, lk[0], pos.add(0, 0.3, 0), 3, r * 0.5, 0.3, r * 0.5, 0.02);
                if (age % 10 == 0) for (LivingEntity e : victims(g, pos, r)) {
                    hit(g, e, mult * 0.2f, hp * 0.25f);
                    apply(g, e, eff == Eff.LIFT ? Eff.SLOW : eff);
                }
            }
            return age >= delay + Math.max(1, linger);
        }
    }

    /** A ring crossing the room: out (a shock on the floor: jump) or in (a wall: find the gap). {@code gapHalf} radians either side of {@code gap}: safe. */
    static final class Ring implements Ev {
        final Vec3 c;
        final double to, speed;
        final float gap, gapHalf, mult, hp;
        final boolean inward;
        double r;
        final Set<UUID> hit = new java.util.HashSet<>();

        Ring(DungeonGuardianEntity g, Vec3 c, double from, double to, double speed, float gap, float gapHalf, float mult, float hp, boolean inward) {
            this.c = c; this.r = from; this.to = to; this.speed = speed; this.gap = gap; this.gapHalf = gapHalf; this.mult = mult; this.hp = hp; this.inward = inward;
            if (!Float.isNaN(gap)) {                                                       // the gap shown from the start: soul light at its middle
                for (int k = 0; k < 10; k++) fx(g, ParticleTypes.SOUL_FIRE_FLAME, c.add(Math.cos(gap) * (inward ? from : 8 + k * 2.2), 0.3, Math.sin(gap) * (inward ? from : 8 + k * 2.2)), 2, 0.2, 0.2, 0.2, 0.01);
            }
        }

        boolean safe(Vec3 p) {
            if (Float.isNaN(gap)) return false;
            double d = Math.atan2(p.z - c.z, p.x - c.x) - gap;
            d = Math.atan2(Math.sin(d), Math.cos(d));
            return Math.abs(d) < gapHalf;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            r += inward ? -speed : speed;
            ParticleOptions[] lk = look(g);
            for (int k = 0; k < 72; k++) {
                double an = k * Math.PI / 36;
                Vec3 p = c.add(Math.cos(an) * r, 0.25, Math.sin(an) * r);
                if (safe(p)) continue;
                fx(g, lk[1], p, 1, 0.1, inward ? 0.2 : 0.05, 0.1, 0.02);
                if (inward && k % 2 == 0) for (int h = 1; h < 5; h++) fx(g, lk[0], p.add(0, h * 0.9, 0), 1, 0.1, 0.1, 0.1, 0.01);
            }
            for (LivingEntity e : victims(g, c, r + 3)) {
                double d = Math.hypot(e.getX() - c.x, e.getZ() - c.z);
                if (Math.abs(d - r) > 1.7 || hit.contains(e.getUUID()) || safe(e.position())) continue;
                if (!inward && e.getY() - c.y > 0.6) continue;                              // jumped it
                hit.add(e.getUUID());
                hit(g, e, mult, hp);
                Vec3 push = new Vec3(e.getX() - c.x, 0, e.getZ() - c.z).normalize().scale(inward ? -0.6 : 0.8);
                e.setDeltaMovement(e.getDeltaMovement().add(push.x, 0.35, push.z));
                e.hurtMarked = true;
            }
            return inward ? r <= to : r >= to;
        }
    }

    /** A rider crossing the room along a line: a moving circle of cold and soul. */
    static final class Rider implements Ev {
        final Vec3 o, dir;
        final double speed;
        final int life, delay;
        final float mult, hp;
        int age;
        final Set<UUID> hit = new java.util.HashSet<>();

        Rider(DungeonGuardianEntity g, Vec3 o, Vec3 dir, double speed, int life, int delay, float mult, float hp) {
            this.o = o; this.dir = dir; this.speed = speed; this.life = life; this.delay = delay; this.mult = mult; this.hp = hp;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age < delay) return false;
            Vec3 p = o.add(dir.scale(speed * (age - delay)));
            for (int h = 0; h < 4; h++) fx(g, ParticleTypes.SOUL, p.add(0, h * 0.9, 0), 2, 0.5, 0.2, 0.5, 0.03);
            fx(g, ParticleTypes.SNOWFLAKE, p.add(0, 1.5, 0), 6, 1.2, 1.2, 1.2, 0.05);
            for (LivingEntity e : victims(g, p, 2.6)) {
                if (!hit.add(e.getUUID())) continue;
                hit(g, e, mult, hp);
                apply(g, e, Eff.SLOW);
                e.setDeltaMovement(e.getDeltaMovement().add(-dir.z * 0.7, 0.3, dir.x * 0.7));
                e.hurtMarked = true;
            }
            return age - delay > life;
        }
    }

    /** Safe circles: while on, whoever stands outside all of them is hurt (every half second, or once at the end). */
    static final class Safe implements Ev {
        final Vec3[] centers;
        final float r, mult;
        final int delay, life;
        final boolean periodic;
        int age;

        Safe(DungeonGuardianEntity g, Vec3[] centers, float r, int delay, int life, boolean periodic, int color) {
            this.centers = centers; this.r = r; this.delay = delay; this.life = life; this.periodic = periodic;
            this.mult = periodic ? 0.18f : 1.3f;
            for (Vec3 c : centers) mark(g, c, r, life, color);
        }

        boolean inside(Vec3 p) {
            for (Vec3 c : centers) if (Math.hypot(p.x - c.x, p.z - c.z) < r) return true;
            return false;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age % 4 == 0) for (Vec3 c : centers) for (int k = 0; k < 12; k++) {
                double an = k * Math.PI / 6;
                fx(g, ParticleTypes.END_ROD, c.add(Math.cos(an) * r, 0.3 + (age % 8) * 0.1, Math.sin(an) * r), 1, 0, 0.1, 0, 0.01);
            }
            if (periodic && age > delay && age % 10 == 0) {
                for (LivingEntity e : victims(g, g.position(), 36)) {
                    fx(g, ParticleTypes.SNOWFLAKE, e.position().add(0, 1, 0), 10, 0.6, 0.8, 0.6, 0.05);
                    if (inside(e.position())) continue;
                    hit(g, e, mult, 0.02f);
                    e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 40, e.getTicksFrozen() + 40));
                    apply(g, e, Eff.SLOW);
                }
            }
            if (!periodic && age == life) {
                shake(g);
                fx(g, ParticleTypes.CLOUD, g.position().add(0, 3, 0), 120, 12, 3, 12, 0.5);
                for (LivingEntity e : victims(g, g.position(), 40)) {
                    if (inside(e.position())) continue;
                    hit(g, e, mult, 0.14f);
                    Vec3 push = new Vec3(e.getX() - g.getX(), 0, e.getZ() - g.getZ()).normalize().scale(1.4);
                    e.setDeltaMovement(e.getDeltaMovement().add(push.x, 0.5, push.z));
                    e.hurtMarked = true;
                }
            }
            return age >= life;
        }
    }

    /** A pulse across the room: pulls toward the keeper or pushes from it, harder on iron armour (the polarity). */
    static final class Pulse implements Ev {
        final int at;
        final boolean pull;
        final float r, mult, hp;
        int age;

        Pulse(DungeonGuardianEntity g, int at, boolean pull, float r, float mult, float hp) {
            this.at = at; this.pull = pull; this.r = r; this.mult = mult; this.hp = hp;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            if (++age < at) return false;
            Vector3f col = pull ? new Vector3f(0.9f, 0.2f, 0.3f) : new Vector3f(0.2f, 0.45f, 1f);
            for (int k = 0; k < 90; k++) {
                double an = k * Math.PI / 45, rr = pull ? r * 0.6 : 3;
                fx(g, new DustParticleOptions(col, 1.8f), g.position().add(Math.cos(an) * rr, 0.5, Math.sin(an) * rr), 1, 0, 0.1, 0, 0);
            }
            for (LivingEntity e : victims(g, g.position(), r)) {
                int iron = 0;
                for (ItemStack s : e.getArmorSlots()) if (s.getItem() instanceof ArmorItem ai && ai.getMaterial() == ArmorMaterials.IRON) iron++;
                double k = 1.5 + 0.5 * iron;
                Vec3 d = new Vec3(g.getX() - e.getX(), 0, g.getZ() - e.getZ()).normalize().scale(pull ? k : -k);
                e.setDeltaMovement(e.getDeltaMovement().add(d.x, 0.3, d.z));
                e.hurtMarked = true;
                hit(g, e, mult * (1 + 0.2f * iron), hp);
            }
            shake(g);
            return true;
        }
    }

    /** A storm of sand: drags what is in it to the middle and withers it. */
    static final class Storm implements Ev {
        final Vec3 c;
        final float r;
        final int life;
        int age;

        Storm(DungeonGuardianEntity g, Vec3 c, float r, int life) {
            this.c = c; this.r = r; this.life = life;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            ParticleOptions[] lk = look(g);
            for (int k = 0; k < 6; k++) {
                double an = age * 0.35 + k * Math.PI / 3, h = (age * 0.25 + k) % 7, rr = r * (0.35 + 0.65 * (h / 7));
                fx(g, lk[0], c.add(Math.cos(an) * rr, h, Math.sin(an) * rr), 2, 0.1, 0.1, 0.1, 0);
            }
            if (age % 5 == 0) for (LivingEntity e : victims(g, c, r)) {
                Vec3 d = new Vec3(c.x - e.getX(), 0, c.z - e.getZ()).normalize().scale(0.28);
                e.setDeltaMovement(e.getDeltaMovement().add(d.x, 0.04, d.z));
                e.hurtMarked = true;
                hit(g, e, 0.12f, 0.012f);
                if (age % 20 == 0) apply(g, e, Eff.WITHER);
            }
            return age >= life;
        }
    }

    /** The floor splits along a line: one side is lit (light), the other is judged: when the scales settle, a beam falls on the heavy half. */
    static final class Weighing implements Ev {
        final Vec3 c;
        final float axis;
        final int lightSide, land;
        int age;

        Weighing(DungeonGuardianEntity g, Vec3 c, float axis, int lightSide, int land) {
            this.c = c; this.axis = axis; this.lightSide = lightSide; this.land = land;
            mark(g, c, 26, land, 0xFFC84A);
        }

        double side(Vec3 p) {
            return (p.x - c.x) * Math.cos(axis) + (p.z - c.z) * Math.sin(axis);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age % 3 == 0) for (int k = -24; k <= 24; k += 2) {
                Vec3 on = c.add(-Math.sin(axis) * k, 0.3, Math.cos(axis) * k);
                fx(g, ParticleTypes.END_ROD, on, 1, 0, 0.05, 0, 0.01);                       // the line
                Vec3 lit = on.add(Math.cos(axis) * lightSide * (3 + (age % 9)), 0, Math.sin(axis) * lightSide * (3 + (age % 9)));
                fx(g, ParticleTypes.FLAME, lit, 1, 0.1, 0.05, 0.1, 0.0);                     // the lighter side shows in gold
            }
            if (age == land) {
                shake(g);
                for (int k = -24; k <= 24; k += 3) for (int s = 1; s < 11; s += 2) {
                    Vec3 on = c.add(-Math.sin(axis) * k + Math.cos(axis) * -lightSide * s * 2.4, 0, Math.cos(axis) * k + Math.sin(axis) * -lightSide * s * 2.4);
                    for (int h = 0; h < 10; h += 2) fx(g, ParticleTypes.END_ROD, on.add(0, h, 0), 1, 0.2, 0.2, 0.2, 0.01);
                }
                for (LivingEntity e : victims(g, c, 32)) {
                    if (side(e.position()) * lightSide > 0) continue;
                    hit(g, e, 1.3f, 0.16f);
                    apply(g, e, Eff.WITHER);
                }
            }
            return age >= land + 2;
        }
    }


    // ---- the arena rules: what the room does all fight long (docs/delve/KEEPERS.md, "arena rule") ----

    enum PK { SLIDE, SAND, FROST, SOUL, ACID }

    /** A hazard patch on the floor: a decal for a second, then it works on whoever stands in it until it is spent (or, for acid, drained). */
    static final class Patch implements Ev {
        final Vec3 pos;
        final float r;
        final PK kind;
        int age, life;

        Patch(DungeonGuardianEntity g, Vec3 pos, float r, PK kind, int life) {
            this.pos = pos; this.r = r; this.kind = kind; this.life = life;
            mark(g, pos, r, 30, switch (kind) {
                case SLIDE, FROST -> 0x9FD8FF;
                case SAND -> 0xE8C060;
                case SOUL -> 0x49F0FF;
                case ACID -> 0x7CFF3A;
            });
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            if (life <= 0) return true;
            age++;
            life--;
            ParticleOptions[] lk = look(g);
            ParticleOptions pf = switch (kind) {
                case SLIDE, FROST -> ParticleTypes.SNOWFLAKE;
                case SAND -> new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SOUL_SAND.defaultBlockState());
                case SOUL -> ParticleTypes.SOUL_FIRE_FLAME;
                case ACID -> new DustParticleOptions(new Vector3f(0.45f, 1f, 0.2f), 1.6f);
            };
            if (age % 4 == 0) fx(g, pf, pos.add(0, 0.15, 0), 3, r * 0.6, 0.05, r * 0.6, 0.01);
            if (age < 30) return false;
            for (LivingEntity e : victims(g, pos, r)) {
                if (e.getY() - pos.y > 1.5) continue;
                switch (kind) {
                    case SLIDE -> {                                                         // no brake: it keeps you going the way you were
                        if (age % 2 == 0) {
                            Vec3 m = e.getDeltaMovement();
                            Vec3 h = new Vec3(m.x, 0, m.z);
                            if (h.length() > 0.04) {
                                h = h.normalize().scale(Math.min(0.62, h.length() * 1.18 + 0.04));
                                e.setDeltaMovement(h.x, m.y, h.z);
                                e.hurtMarked = true;
                            }
                        }
                    }
                    case SAND -> {
                        if (age % 20 == 0) apply(g, e, Eff.WITHER);
                    }
                    case FROST -> {
                        if (age % 10 == 0) {
                            apply(g, e, Eff.SLOW);
                            hit(g, e, 0.04f, 0.004f);
                        }
                    }
                    case SOUL -> {
                        if (age % 10 == 0) {
                            e.setSecondsOnFire(2);
                            hit(g, e, 0.05f, 0.005f);
                        }
                    }
                    case ACID -> {
                        if (age % 10 == 0) {
                            e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                            hit(g, e, 0.05f, 0.005f);
                        }
                    }
                }
            }
            return false;
        }
    }

    /** Copper: rods stand up out of the floor and a bolt jumps between two of them now and then. */
    static final class RodField implements Ev {
        final List<Vec3> rods = new ArrayList<>();
        int age;

        RodField(DungeonGuardianEntity g, Vec3 home, int n) {
            for (int i = 0; i < n; i++) {
                double an = g.getRandom().nextFloat() * Math.PI * 2, d = 6 + g.getRandom().nextFloat() * 18;
                Vec3 p = home.add(Math.cos(an) * d, 0, Math.sin(an) * d);
                rods.add(p);
                mark(g, p, 1.6f, 40, g.getShieldColorHex());
            }
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age < 40) return false;
            for (Vec3 p : rods) if (age % 3 == 0) for (int h = 0; h < 5; h++) fx(g, ParticleTypes.ELECTRIC_SPARK, p.add(0, 0.5 + h * 0.8, 0), 1, 0.1, 0.1, 0.1, 0.02);
            if (age % 50 == 0 && rods.size() > 1) {
                Vec3 a = rods.get(g.getRandom().nextInt(rods.size())), b = rods.get(g.getRandom().nextInt(rods.size()));
                if (a != b) {
                    for (int i = 0; i <= 24; i++) fx(g, ParticleTypes.ELECTRIC_SPARK, a.add(b.subtract(a).scale(i / 24.0)).add(0, 4 + Math.sin(i * 0.8) * 0.6, 0), 3, 0.15, 0.15, 0.15, 0.05);
                    g.level().playSound(null, net.minecraft.core.BlockPos.containing(a), LabSounds.ZAEVORATH_STOMP.get(), g.getSoundSource(), 1.5f, 2f);
                    Vec3 ab = b.subtract(a);
                    for (LivingEntity e : victims(g, a.add(ab.scale(0.5)), ab.length() / 2 + 2)) {
                        Vec3 ap = e.position().subtract(a);
                        double t = Math.max(0, Math.min(1, ap.dot(ab) / ab.lengthSqr()));
                        if (a.add(ab.scale(t)).distanceTo(new Vec3(e.getX(), a.y, e.getZ())) < 1.8) hit(g, e, 0.5f, 0.05f);
                    }
                }
            }
            return age > 520;
        }
    }

    /** Dwemer: vents in the floor that cycle: steam builds, then a jet. */
    static final class VentField implements Ev {
        final Vec3[] vents;
        int age;

        VentField(DungeonGuardianEntity g, Vec3 home) {
            vents = new Vec3[4];
            for (int i = 0; i < 4; i++) {
                double an = Math.PI / 4 + i * Math.PI / 2;
                vents[i] = home.add(Math.cos(an) * 14, 0, Math.sin(an) * 14);
                mark(g, vents[i], 2.8f, 50, 0x70C0FF);
            }
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            for (int i = 0; i < 4; i++) {
                int ph = (age + i * 40) % 160;                                          // 0-100 quiet, 100-140 steam, 140-160 the jet
                Vec3 v = vents[i];
                if (ph >= 100 && ph < 140 && ph % 3 == 0) fx(g, ParticleTypes.CLOUD, v.add(0, 0.3, 0), 3, 0.5, 0.1, 0.5, 0.03);
                if (ph >= 140 && ph < 160) {
                    for (int h = 0; h < 8; h++) fx(g, ParticleTypes.CAMPFIRE_COSY_SMOKE, v.add(0, h, 0), 2, 0.4, 0.2, 0.4, 0.05);
                    if (ph == 140) for (LivingEntity e : victims(g, v, 2.8)) {
                        hit(g, e, 0.5f, 0.05f);
                        apply(g, e, Eff.LIFT);
                    }
                }
            }
            return age > 5000;
        }
    }

    /** What the arena does: one rule per set, running while the keeper fights (Toxic's too: the base keeper). */
    static void rule(DungeonGuardianEntity g, State st, LivingEntity tg) {
        st.ruleT++;
        int t = st.ruleT;
        Vec3 home = st.home, tp = tg.position();
        net.minecraft.util.RandomSource rnd = g.getRandom();
        switch (g.profile().id()) {
            case "toxic" -> {                                                          // acid pools gather; killing what it vomits drains them
                if (t % 140 == 20 && st.acid.size() < 8) {
                    Vec3 p = home.add((rnd.nextFloat() - 0.5) * 36, 0, (rnd.nextFloat() - 0.5) * 36);
                    Patch pa = new Patch(g, p, 3.6f, PK.ACID, 999999);
                    st.acid.add(pa);
                    st.events.add(pa);
                }
                if (t % 500 == 250) {
                    for (int i = 0; i < 2; i++) {
                        double an = rnd.nextFloat() * Math.PI * 2;
                        Mob m = EntityType.ZOMBIE.create(g.level());
                        if (m != null) {
                            m.setPos(g.getX() + Math.cos(an) * 8, g.getY(), g.getZ() + Math.sin(an) * 8);
                            m.setPersistenceRequired();
                            m.setTarget(tg);
                            g.level().addFreshEntity(m);
                            st.corpses.put(m.getUUID(), m.position());
                        }
                    }
                }
                for (UUID id : new ArrayList<>(st.corpses.keySet())) {
                    net.minecraft.world.entity.Entity e = ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(id);
                    if (e != null && e.isAlive()) { st.corpses.put(id, e.position()); continue; }
                    st.corpses.remove(id);
                    if (!st.acid.isEmpty()) st.acid.remove(0).life = 0;                // one pool drains per vomited foe killed
                }
            }
            case "frozen" -> {
                if (t % 90 == 30) for (int i = 0; i < 2; i++)
                    st.events.add(new Patch(g, home.add((rnd.nextFloat() - 0.5) * 40, 0, (rnd.nextFloat() - 0.5) * 40), 4.2f, PK.SLIDE, 420));
                if (t % 90 == 30) st.events.add(new Patch(g, tp, 3.8f, PK.SLIDE, 360));
            }
            case "tomb" -> {                                                           // cursed sand spreads in from the walls
                if (t % 100 == 40) {
                    double an = rnd.nextFloat() * Math.PI * 2, d = Math.max(6, 26 - (t / 100) * 2.5 % 20);
                    st.events.add(new Patch(g, home.add(Math.cos(an) * d, 0, Math.sin(an) * d), 4.4f, PK.SAND, 560));
                }
            }
            case "copper" -> {
                if (t % 200 == 60) st.events.add(new RodField(g, home, 4));
            }
            case "stone_labyrinth" -> {                                                // walls rise and fall
                if (t % 150 == 50) {
                    double an = rnd.nextFloat() * Math.PI * 2;
                    Vec3 c = home.add(Math.cos(an) * 12, 0, Math.sin(an) * 12), dir = new Vec3(-Math.sin(an), 0, Math.cos(an));
                    for (int i = -3; i <= 3; i++) st.events.add(new Strike(g, c.add(dir.scale(i * 3.2)), 1.9f, 40, 0.3f, 0.03f, Eff.LIFT, 90));
                }
            }
            case "magnetic" -> {                                                       // the floor field flips every 12 s
                boolean pull = (t / 240) % 2 == 0;
                if (t % 240 == 1) mark(g, home, 28, 40, pull ? 0xE03050 : 0x3070FF);
                if (t % 2 == 0) for (LivingEntity e : victims(g, g.position(), 34)) {
                    Vec3 d = new Vec3(g.getX() - e.getX(), 0, g.getZ() - e.getZ());
                    if (d.length() < 4) continue;
                    d = d.normalize().scale(pull ? 0.07 : -0.07);
                    e.setDeltaMovement(e.getDeltaMovement().add(d.x, 0, d.z));
                    e.hurtMarked = true;
                }
                if (t % 6 == 0) for (int k = 0; k < 8; k++) {
                    double an = k * Math.PI / 4 + t * 0.02, r = pull ? 22 - (t % 24) : 6 + (t % 24);
                    fx(g, new DustParticleOptions(pull ? new Vector3f(0.9f, 0.2f, 0.3f) : new Vector3f(0.2f, 0.45f, 1f), 1.4f), g.position().add(Math.cos(an) * r, 0.4, Math.sin(an) * r), 1, 0, 0, 0, 0);
                }
            }
            case "archaion" -> {                                                       // the light drains; noise draws the head
                if (t % 220 == 40) for (LivingEntity e : victims(g, g.position(), 40)) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0));
                if (t % 70 == 0 && (tg.isSprinting() || tg.swinging)) st.events.add(new Strike(g, tp, 3.4f, 34, 0.5f, 0.05f, Eff.DARK, 0));
            }
            case "asterion" -> {                                                       // fire lanes cross the floor in a rhythm
                if (t % 180 == 70) {
                    double an = rnd.nextFloat() * Math.PI * 2;
                    Vec3 dir = new Vec3(Math.cos(an), 0, Math.sin(an)), side = new Vec3(-dir.z, 0, dir.x);
                    for (int l = -1; l <= 1; l++) for (int i = -6; i <= 6; i++)
                        st.events.add(new Strike(g, home.add(side.scale(l * 10)).add(dir.scale(i * 3.4)), 1.9f, 40 + (l + 1) * 22, 0.3f, 0.03f, Eff.FIRE, 50));
                }
            }
            case "draugr" -> {                                                         // frost grows where the dead fall
                for (UUID id : new ArrayList<>(st.corpses.keySet())) {
                    net.minecraft.world.entity.Entity e = ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(id);
                    if (e != null && e.isAlive()) { st.corpses.put(id, e.position()); continue; }
                    Vec3 last = st.corpses.remove(id);
                    st.events.add(new Patch(g, last == null ? g.position() : last, 4.0f, PK.FROST, 480));
                }
                for (UUID id : st.adds) if (!st.corpses.containsKey(id) && ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(id) != null) st.corpses.put(id, ((net.minecraft.server.level.ServerLevel) g.level()).getEntity(id).position());
            }
            case "dwemer" -> {
                if (t == 40) st.events.add(new VentField(g, home));
            }
            case "sanctum" -> {                                                        // soul fire on the floor follows you
                if (t % 34 == 10) {
                    long near = st.events.stream().filter(e -> e instanceof Patch pa && pa.kind == PK.SOUL).count();
                    if (near < 7) st.events.add(new Patch(g, tp, 2.2f, PK.SOUL, 150));
                }
            }
            default -> {
            }
        }
    }

    // ---- helpers ----

    /** The set's particles: {the burst, the ground}. */
    static ParticleOptions[] look(DungeonGuardianEntity g) {
        return switch (g.profile().id()) {
            case "frozen" -> new ParticleOptions[]{new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()), ParticleTypes.SNOWFLAKE};
            case "tomb" -> new ParticleOptions[]{new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), ParticleTypes.FLAME};
            case "copper" -> new ParticleOptions[]{ParticleTypes.ELECTRIC_SPARK, ParticleTypes.CRIT};
            case "stone_labyrinth" -> new ParticleOptions[]{new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState()), ParticleTypes.SPORE_BLOSSOM_AIR};
            case "magnetic" -> new ParticleOptions[]{new DustParticleOptions(new Vector3f(0.4f, 0.5f, 1f), 1.6f), ParticleTypes.ELECTRIC_SPARK};
            case "archaion" -> new ParticleOptions[]{ParticleTypes.SCULK_SOUL, ParticleTypes.SCULK_CHARGE_POP};
            case "asterion" -> new ParticleOptions[]{ParticleTypes.FLAME, ParticleTypes.LAVA};
            case "draugr" -> new ParticleOptions[]{ParticleTypes.SNOWFLAKE, ParticleTypes.SOUL};
            case "dwemer" -> new ParticleOptions[]{ParticleTypes.CLOUD, ParticleTypes.CAMPFIRE_COSY_SMOKE};
            case "sanctum" -> new ParticleOptions[]{ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.SOUL};
            default -> new ParticleOptions[]{ParticleTypes.CLOUD, ParticleTypes.SMOKE};
        };
    }

    static void fx(DungeonGuardianEntity g, ParticleOptions o, Vec3 p, int n, double dx, double dy, double dz, double sp) {
        MagicManager.spawnParticles((Level) g.level(), o, p.x, p.y, p.z, n, dx, dy, dz, sp, true);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void mark(DungeonGuardianEntity g, Vec3 p, float r, int ticks, int color) {
        AttackIndicatorRadiusEntity ind = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>) ((EntityType) LabEntities.ATTACK_INDICATOR_RADIUS.get()), g.level());
        ind.setPos(p.x, p.y, p.z);
        ind.setRadius(r);
        ind.setDuration(Math.max(2, ticks));
        ind.setColor(color);
        ind.setReverse(true);
        ind.setFading(true, true);
        g.level().addFreshEntity(ind);
    }

    static void cry(DungeonGuardianEntity g) {
        g.level().playSound(null, g.blockPosition(), LabSounds.BOSS_ATTACK_WARNING.get(), g.getSoundSource(), 3f, 1f);
    }

    static void shake(DungeonGuardianEntity g) {
        TOScreenShakeEntity.createScreenShake(g.level(), g.position(), 64.0f, 0.03f, 8, 0, 5, false);
    }

    static void bolt(DungeonGuardianEntity g, Vec3 p) {
        LightningBolt b = EntityType.LIGHTNING_BOLT.create(g.level());
        if (b == null) return;
        b.moveTo(p.x, p.y, p.z);
        b.setVisualOnly(true);
        g.level().addFreshEntity(b);
    }

    /** What an enemy of the keeper's can be hurt: living, not the keeper, not a monster (its raised dead and the delve's foes stand with it). */
    static List<LivingEntity> victims(DungeonGuardianEntity g, Vec3 c, double r) {
        return g.level().getEntitiesOfClass(LivingEntity.class, new AABB(c.x - r, c.y - 3, c.z - r, c.x + r, c.y + 8, c.z + r),
                e -> e != g && e.isAlive() && !(e instanceof Enemy) && (e instanceof Player p ? !p.isCreative() && !p.isSpectator() : true)
                        && Math.hypot(e.getX() - c.x, e.getZ() - c.z) <= r);
    }

    static void hit(DungeonGuardianEntity g, LivingEntity e, float mult, float hpShare) {
        float d = (float) (g.getAttributeValue(Attributes.ATTACK_DAMAGE) * mult) + e.getMaxHealth() * hpShare;
        e.hurt(g.damageSources().mobAttack(g), g.getDevourScaledPostAttack(d));
    }

    static void apply(DungeonGuardianEntity g, LivingEntity e, Eff eff) {
        switch (eff) {
            case SLOW -> {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 1));
                e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze() + 20, e.getTicksFrozen() + 60));
            }
            case LIFT -> {
                e.setDeltaMovement(e.getDeltaMovement().add(0, 0.85, 0));
                e.hurtMarked = true;
            }
            case FIRE -> e.setSecondsOnFire(4);
            case WITHER -> e.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0));
            case DARK -> e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 90, 0));
            default -> {
            }
        }
    }

    static void pull(DungeonGuardianEntity g, LivingEntity e, double s) {
        Vec3 d = new Vec3(g.getX() - e.getX(), 0, g.getZ() - e.getZ()).normalize().scale(s);
        e.setDeltaMovement(e.getDeltaMovement().add(d.x, 0.3, d.z));
        e.hurtMarked = true;
    }

    /** n circle centres between rMin and rMax of the keeper, spread round it. */
    static Vec3[] circles(DungeonGuardianEntity g, int n, double rMin, double rMax, double r) {
        Vec3[] out = new Vec3[n];
        double base = g.getRandom().nextFloat() * Math.PI * 2;
        for (int i = 0; i < n; i++) {
            double an = base + i * Math.PI * 2 / n, d = rMin + g.getRandom().nextFloat() * (rMax - rMin);
            out[i] = g.position().add(Math.cos(an) * d, 0, Math.sin(an) * d);
        }
        return out;
    }

    /** Three of the dead of its set (the Cataclysm draugr where it is installed, else zombies) round the keeper, sent at its target. */
    static void summon(DungeonGuardianEntity g, LivingEntity target, int n) {
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("cataclysm", "draugr"));
        if (type == null || type == EntityType.PIG) type = EntityType.ZOMBIE;
        for (int i = 0; i < n; i++) {
            double an = i * Math.PI * 2 / n + 0.5;
            if (!(type.create(g.level()) instanceof Mob m)) return;
            m.setPos(g.getX() + Math.cos(an) * 8, g.getY(), g.getZ() + Math.sin(an) * 8);
            m.setPersistenceRequired();
            m.setTarget(target);
            g.level().addFreshEntity(m);
            g.keeper().adds.add(m.getUUID());
            fx(g, ParticleTypes.SOUL, m.position().add(0, 1, 0), 20, 0.4, 0.8, 0.4, 0.05);
        }
    }

    // ---- props: the models the attacks raise (KeeperProp, tools/keepers/props.py) ----

    /** The prop an attack of this set and kind raises, or null (then it stays particles). */
    static String propKind(DungeonGuardianEntity g, Eff eff) {
        return switch (g.profile().id()) {
            case "frozen" -> "ice_spike";
            case "tomb" -> "sand_spire";
            case "copper" -> eff == Eff.NONE ? "copper_rod" : eff == Eff.FIRE ? "copper_pool" : null;
            case "stone_labyrinth" -> "stone_ridge";
            case "magnetic" -> g.getRandom().nextBoolean() ? "galena_red" : "galena_blue";
            case "archaion" -> "sculk_tendril";
            case "asterion" -> eff == Eff.FIRE ? "greek_brazier" : null;
            case "draugr" -> "bone_spike";
            case "dwemer" -> "pipe_vent";
            case "sanctum" -> eff == Eff.FIRE ? "soul_candle" : null;
            default -> null;
        };
    }

    /** Pipes, braziers and candles stand up with the telegraph (they are the warning); the rest burst out when it lands. */
    static boolean leads(DungeonGuardianEntity g, Eff eff) {
        String id = g.profile().id();
        return id.equals("dwemer") || id.equals("asterion") && eff == Eff.FIRE || id.equals("sanctum") && eff == Eff.FIRE;
    }

    /** Plants the set's props over a circle: one in the middle, a ring of more as it grows. */
    static void props(DungeonGuardianEntity g, Vec3 pos, float r, Eff eff, int life) {
        String kind = propKind(g, eff);
        if (kind == null) return;
        if (kind.equals("copper_pool")) {                                         // the pool is as wide as the splash
            KeeperProp.spawn(g.level(), kind, pos, life, r / 1.75f, 0, 0);
            return;
        }
        int n = r < 2.5f ? 1 : Math.min(5, Math.round(r / 1.8f));
        float sc = Math.min(1.5f, Math.max(0.7f, r / 2.6f));
        for (int i = 0; i < n; i++) {
            Vec3 at = i == 0 ? pos : pos.add(Math.cos(i * 2.4) * r * 0.55, 0, Math.sin(i * 2.4) * r * 0.55);
            KeeperProp.spawn(g.level(), i == 0 ? kind : kind.equals("ice_spike") ? "ice_cluster" : propKind(g, eff), at, life, i == 0 ? sc : sc * 0.75f, g.getRandom().nextFloat() * 360f, 0);
        }
    }

    /** Copper: a thrown glob of molten copper flying an arc to a marked spot, where it splashes into a pool that burns. */
    static final class Glob implements Ev {
        final Vec3 from, to;
        final int flight;
        KeeperProp prop;
        int age;

        Glob(DungeonGuardianEntity g, Vec3 from, Vec3 to, int flight) {
            this.from = from; this.to = to; this.flight = flight;
            mark(g, to, 3.2f, flight, g.getShieldColorHex());
            prop = KeeperProp.spawn(g.level(), "copper_glob", from, flight + 4, 1.8f, 0, 1);
            g.level().playSound(null, net.minecraft.core.BlockPos.containing(from), LabSounds.BOSS_ATTACK_WARNING.get(), g.getSoundSource(), 1.5f, 1.6f);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            double u = Math.min(1.0, age / (double) flight);
            Vec3 p = from.lerp(to, u).add(0, 7 * 4 * u * (1 - u), 0);
            if (prop != null && prop.isAlive()) prop.setPos(p.x, Math.max(p.y, to.y), p.z);
            if (age % 2 == 0) fx(g, ParticleTypes.LAVA, p, 1, 0.2, 0.2, 0.2, 0);
            if (age >= flight) {
                if (prop != null) prop.discard();
                g.keeper().events.add(new Strike(g, to, 3.2f, 1, 0.6f, 0.07f, Eff.FIRE, 90));
                return true;
            }
            return false;
        }
    }

    /** Draugr: skeletons climb out of the barrow: archers in the set's own bone, part of the shield that the dead give it. */
    static void summonSkeletons(DungeonGuardianEntity g, LivingEntity target, int n) {
        EntityType<?> type = EntityType.SKELETON;
        for (int i = 0; i < n; i++) {
            double an = i * Math.PI * 2 / n + 1.1;
            if (!(type.create(g.level()) instanceof Mob m)) return;
            m.setPos(g.getX() + Math.cos(an) * 9, g.getY(), g.getZ() + Math.sin(an) * 9);
            m.setPersistenceRequired();
            m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.BOW));
            m.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.IRON_HELMET));
            m.setTarget(target);
            g.level().addFreshEntity(m);
            g.keeper().adds.add(m.getUUID());
            KeeperProp.spawn(g.level(), "bone_spike", m.position(), 26, 0.6f, g.getRandom().nextFloat() * 360f, 0);
            fx(g, ParticleTypes.SOUL, m.position().add(0, 1, 0), 20, 0.4, 0.8, 0.4, 0.05);
        }
    }

    // ---- the third attacks' own mechanics ----

    static int iron(LivingEntity e) {
        int n = 0;
        for (ItemStack s : e.getArmorSlots()) if (s.getItem() instanceof ArmorItem a && (a.getMaterial() == ArmorMaterials.IRON || a.getMaterial() == ArmorMaterials.CHAIN)) n++;
        return n;
    }

    /** Distance from p to the segment a-b on the floor plane. */
    static double segDist(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = new Vec3(b.x - a.x, 0, b.z - a.z), ap = new Vec3(p.x - a.x, 0, p.z - a.z);
        double u = Math.max(0, Math.min(1, ap.dot(ab) / Math.max(1e-6, ab.lengthSqr())));
        return Math.hypot(ap.x - ab.x * u, ap.z - ab.z * u);
    }

    /** Frozen: a prop falls from the ceiling onto a marked spot and shatters there. */
    static final class Drop implements Ev {
        final Vec3 pos;
        final float r;
        final int delay;
        final KeeperProp prop;
        int age;

        Drop(DungeonGuardianEntity g, Vec3 pos, float r, int delay, String kind) {
            this.pos = pos; this.r = r; this.delay = delay;
            mark(g, pos, r, delay, g.getShieldColorHex());
            prop = KeeperProp.spawn(g.level(), kind, pos.add(0, 24, 0), delay + 4, 1.2f, g.getRandom().nextFloat() * 360f, 2);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            double u = Math.min(1.0, age / (double) delay);
            if (prop.isAlive()) prop.setPos(pos.x, pos.y + 24 * (1 - u * u), pos.z);
            if (age == delay) {
                prop.discard();
                ParticleOptions[] lk = look(g);
                fx(g, lk[0], pos.add(0, 0.5, 0), 40, r * 0.5, 0.4, r * 0.5, 0.15);
                fx(g, lk[1], pos.add(0, 0.8, 0), 20, r * 0.4, 0.5, r * 0.4, 0.1);
                g.level().playSound(null, net.minecraft.core.BlockPos.containing(pos), net.minecraft.sounds.SoundEvents.GLASS_BREAK, g.getSoundSource(), 3f, 0.7f);
                for (LivingEntity e : victims(g, pos, r)) {
                    hit(g, e, 0.55f, 0.06f);
                    apply(g, e, Eff.SLOW);
                }
                KeeperProp.spawn(g.level(), "ice_spike", pos, 40, 0.5f, g.getRandom().nextFloat() * 360f, 0);       // the shards left standing
                return true;
            }
            return false;
        }
    }

    /** Tomb: the floor is a pit that drags everything in it to the middle; after {@code ticks} an obelisk erupts there. */
    static final class Pit implements Ev {
        final Vec3 c;
        final float r;
        final int ticks;
        int age;

        Pit(DungeonGuardianEntity g, Vec3 c, float r, int ticks) {
            this.c = c; this.r = r; this.ticks = ticks;
            mark(g, c, r, ticks, g.getShieldColorHex());
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            ParticleOptions sand = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
            if (age % 2 == 0) for (int k = 0; k < 3; k++) {
                double an = g.getRandom().nextFloat() * Math.PI * 2, rr = r * (0.3 + 0.7 * g.getRandom().nextFloat());
                fx(g, sand, c.add(Math.cos(an) * rr, 0.1, Math.sin(an) * rr), 2, 0.1, 0.1, 0.1, 0.0);
                fx(g, ParticleTypes.SMOKE, c.add(Math.cos(an) * rr, 0.2, Math.sin(an) * rr), 1, -Math.sin(an) * 0.2, 0.05, Math.cos(an) * 0.2, 0.02);   // the swirl
            }
            for (LivingEntity e : victims(g, c, r)) {
                Vec3 d = new Vec3(c.x - e.getX(), 0, c.z - e.getZ());
                if (d.length() > 0.8) e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale(0.085)));
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 8, 1, false, false));
                e.hurtMarked = true;
            }
            if (age == ticks - 8) KeeperProp.spawn(g.level(), "sand_spire", c, 40, 2.2f, 0, 0);            // it rises as the pit closes
            if (age >= ticks) {
                shake(g);
                fx(g, sand, c.add(0, 1, 0), 60, 2.5, 2, 2.5, 0.25);
                g.level().playSound(null, net.minecraft.core.BlockPos.containing(c), LabSounds.ZAEVORATH_STOMP.get(), g.getSoundSource(), 3f, 0.6f);
                for (LivingEntity e : victims(g, c, 3.4)) {
                    hit(g, e, 1.0f, 0.12f);
                    apply(g, e, Eff.WITHER);
                    e.setDeltaMovement(e.getDeltaMovement().add(0, 0.9, 0));
                    e.hurtMarked = true;
                }
                return true;
            }
            return false;
        }
    }

    /** Stone Labyrinth: a boulder rolls along a lane (its path shown first), crushing what it meets. */
    static final class Roller implements Ev {
        final Vec3 from, dir;
        final double speed;
        final int len, delay;
        final Set<UUID> hit = new java.util.HashSet<>();
        KeeperProp prop;
        double travelled;
        int age;

        Roller(DungeonGuardianEntity g, Vec3 from, Vec3 dir, double speed, int ticks, int delay) {
            this.from = from; this.dir = dir; this.speed = speed; this.len = ticks; this.delay = delay;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            ParticleOptions dust = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            if (age < delay) {                                                            // the lane: a line of dust, brighter as it nears
                if (age % 3 == 0) for (int i = 0; i < 28; i++) fx(g, dust, from.add(dir.scale(i * 2.0)).add(0, 0.15, 0), 1, 0.4, 0.02, 0.4, 0);
                return false;
            }
            if (prop == null) prop = KeeperProp.spawn(g.level(), "boulder", from, len + 8, 2.0f, 0, 1);
            travelled += speed;
            Vec3 p = from.add(dir.scale(travelled));
            if (prop.isAlive()) prop.setPos(p.x, p.y, p.z);
            fx(g, dust, p.add(0, 0.4, 0), 3, 1.0, 0.3, 1.0, 0.05);
            if (age % 4 == 0) g.level().playSound(null, net.minecraft.core.BlockPos.containing(p), net.minecraft.sounds.SoundEvents.STONE_BREAK, g.getSoundSource(), 1.6f, 0.5f);
            for (LivingEntity e : victims(g, p, 2.5)) {
                if (!hit.add(e.getUUID())) continue;
                hit(g, e, 0.9f, 0.1f);
                e.setDeltaMovement(dir.x * 1.2, 0.6, dir.z * 1.2);
                e.hurtMarked = true;
            }
            if (age - delay >= len) {
                if (prop != null) prop.discard();
                fx(g, dust, p.add(0, 1, 0), 40, 1.2, 1, 1.2, 0.15);
                return true;
            }
            return false;
        }
    }

    /** Magnetic: two great magnets either side of the room, red and blue. The field pulls toward one pole and pushes from the other, swapping every 30 ticks; iron armour feels it harder. */
    static final class Magnet implements Ev {
        final Vec3 a, b;
        final int ticks;
        final java.util.Map<UUID, Integer> cool = new java.util.HashMap<>();
        int age;

        Magnet(DungeonGuardianEntity g, Vec3 a, Vec3 b, int ticks) {
            this.a = a; this.b = b; this.ticks = ticks;
            float ya = (float) Math.toDegrees(Math.atan2(b.x - a.x, -(b.z - a.z)));
            KeeperProp.spawn(g.level(), "magnet_red", a, ticks + 12, 1.7f, -ya + 90, 0);
            KeeperProp.spawn(g.level(), "magnet_blue", b, ticks + 12, 1.7f, -ya - 90, 0);
            mark(g, a, 2.6f, 20, 0xE03050);
            mark(g, b, 2.6f, 20, 0x3070FF);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age < 20) return false;
            int phase = ((age - 20) / 30) % 2;
            Vec3 pullAt = phase == 0 ? a : b, pushAt = phase == 0 ? b : a;
            Vector3f red = new Vector3f(0.95f, 0.2f, 0.3f), blue = new Vector3f(0.25f, 0.5f, 1f);
            Vector3f pc = phase == 0 ? red : blue, uc = phase == 0 ? blue : red;
            for (int i = 0; i <= 18; i++) {                                              // field lines between the poles, flowing toward the pulling one
                double u = ((i + age * 0.7) % 18) / 18.0;
                Vec3 p = pushAt.lerp(pullAt, u).add(0, 1.2 + Math.sin(u * Math.PI) * 1.6, 0);
                fx(g, new DustParticleOptions(pc, 1.1f), p, 1, 0.05, 0.05, 0.05, 0);
            }
            if (age % 2 == 0) fx(g, ParticleTypes.ELECTRIC_SPARK, pullAt.add(0, 3.2, 0), 4, 0.6, 0.6, 0.6, 0.1);
            fx(g, new DustParticleOptions(uc, 1.6f), pushAt.add(0, 3.2, 0), 2, 0.5, 0.5, 0.5, 0);
            for (LivingEntity e : victims(g, a.lerp(b, 0.5), 30)) {
                int fe = iron(e);
                double k = 0.05 + 0.03 * fe;
                Vec3 toPull = new Vec3(pullAt.x - e.getX(), 0, pullAt.z - e.getZ()), fromPush = new Vec3(e.getX() - pushAt.x, 0, e.getZ() - pushAt.z);
                Vec3 f = toPull.normalize().scale(k).add(fromPush.normalize().scale(k * 0.6));
                e.setDeltaMovement(e.getDeltaMovement().add(f.x, 0, f.z));
                e.hurtMarked = true;
                if (toPull.length() < 2.4 && age - cool.getOrDefault(e.getUUID(), -99) > 15) {     // slammed into the pole
                    cool.put(e.getUUID(), age);
                    hit(g, e, 0.8f * (1 + 0.2f * fe), 0.09f);
                    e.setDeltaMovement(-toPull.normalize().x * 1.1, 0.5, -toPull.normalize().z * 1.1);
                    fx(g, ParticleTypes.ELECTRIC_SPARK, e.position().add(0, 1, 0), 20, 0.5, 0.8, 0.5, 0.3);
                }
            }
            return age >= ticks;
        }
    }

    /** Ancient Keep: three listening rounds; in each, anything that moves, sprints, jumps or strikes is struck under its feet. Stand still. */
    static final class Listen implements Ev {
        final Vec3 c;
        final java.util.Map<UUID, Vec3> last = new java.util.HashMap<>();
        final java.util.Map<UUID, Integer> cool = new java.util.HashMap<>();
        int age;

        Listen(DungeonGuardianEntity g, Vec3 c) {
            this.c = c;
            for (int i = 0; i < 5; i++) {
                double an = i * Math.PI * 2 / 5 + 0.3;
                KeeperProp.spawn(g.level(), "sculk_tendril", c.add(Math.cos(an) * 8, 0, Math.sin(an) * 8), 210, 1.0f, g.getRandom().nextFloat() * 360f, 0);
            }
        }

        boolean listening() {
            int u = age - 24;
            return u >= 0 && u < 180 && (u % 60) < 40;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            boolean on = listening();
            if (on && (age - 24) % 60 == 0) {
                cry(g);
                g.level().playSound(null, g.blockPosition(), net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, g.getSoundSource(), 4f, 0.7f);
            }
            if (age % 5 == 0) fx(g, on ? ParticleTypes.SCULK_CHARGE_POP : ParticleTypes.SCULK_SOUL, c.add(0, 4, 0), on ? 6 : 2, 9, 2, 9, 0.02);
            for (LivingEntity e : victims(g, c, 26)) {
                Vec3 p = e.position(), q = last.put(e.getUUID(), p);
                if (!on || q == null) continue;
                boolean noisy = Math.hypot(p.x - q.x, p.z - q.z) > 0.09 || p.y - q.y > 0.1 || e.swinging || e.isSprinting();
                if (noisy && age - cool.getOrDefault(e.getUUID(), -99) > 30) {
                    cool.put(e.getUUID(), age);
                    g.keeper().events.add(new Strike(g, p, 2.4f, 10, 0.6f, 0.07f, Eff.DARK, 12));
                }
            }
            return age >= 24 + 180 + 20;
        }
    }

    /** Asterion: a great brazier lit in the middle of a circle; arms of Greek fire sweep round it. They burn at ground level only: jump them. */
    static final class Sweep implements Ev {
        final Vec3 c;
        final int arms, ticks, delay;
        final float len;
        final double spin;
        final java.util.Map<UUID, Integer> cool = new java.util.HashMap<>();
        double ang;
        int age;

        Sweep(DungeonGuardianEntity g, Vec3 c, int arms, float len, double spin, int ticks, int delay) {
            this.c = c; this.arms = arms; this.len = len; this.spin = spin; this.ticks = ticks; this.delay = delay;
            this.ang = g.getRandom().nextFloat() * Math.PI * 2;
            KeeperProp.spawn(g.level(), "greek_brazier", c, delay + ticks + 14, 1.6f, 0, 0);
            mark(g, c, len, delay, g.getShieldColorHex());
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            if (age < delay) {
                if (age % 4 == 0) for (int i = 0; i < arms; i++) {                         // the arms' first positions, faint
                    Vec3 d = new Vec3(Math.cos(ang + i * Math.PI * 2 / arms), 0, Math.sin(ang + i * Math.PI * 2 / arms));
                    for (int k = 2; k < len; k += 2) fx(g, ParticleTypes.SMALL_FLAME, c.add(d.scale(k)).add(0, 0.2, 0), 1, 0.05, 0, 0.05, 0);
                }
                return false;
            }
            ang += spin * (1 + Math.min(1.0, (age - delay) / 60.0));                      // it spins up
            for (int i = 0; i < arms; i++) {
                double an = ang + i * Math.PI * 2 / arms;
                Vec3 d = new Vec3(Math.cos(an), 0, Math.sin(an)), tip = c.add(d.scale(len));
                for (int k = 1; k <= len; k++) fx(g, ParticleTypes.FLAME, c.add(d.scale(k)).add(0, 0.35, 0), 2, 0.1, 0.15, 0.1, 0.01);
                for (LivingEntity e : victims(g, c, len + 2)) {
                    if (e.getY() > c.y + 0.9 || segDist(e.position(), c, tip) > 1.3 || age - cool.getOrDefault(e.getUUID(), -99) < 12) continue;
                    cool.put(e.getUUID(), age);
                    hit(g, e, 0.6f, 0.07f);
                    apply(g, e, Eff.FIRE);
                }
            }
            return age >= delay + ticks;
        }
    }

    /** Dwemer: a pipe stands up at the edge, then fires a line of steam along the aim it was given. */
    static final class Jet implements Ev {
        final Vec3 pipe, dir;
        final int len, fire;
        final java.util.Map<UUID, Integer> cool = new java.util.HashMap<>();
        int age;

        Jet(DungeonGuardianEntity g, Vec3 pipe, Vec3 dir, int len, int fire) {
            this.pipe = pipe; this.dir = dir; this.len = len; this.fire = fire;
            KeeperProp.spawn(g.level(), "pipe_vent", pipe, fire + 40, 1.0f, (float) Math.toDegrees(Math.atan2(-dir.x, dir.z)), 0);
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            Vec3 mouth = pipe.add(0, 2.7, 0), end = pipe.add(dir.scale(len));
            if (age < fire) {                                                              // the aim, as a thin hiss of steam
                if (age % 3 == 0) for (int i = 2; i < len; i += 3) fx(g, ParticleTypes.CLOUD, pipe.add(dir.scale(i)).add(0, 0.3, 0), 1, 0.05, 0.02, 0.05, 0);
                if (age == fire - 12) g.level().playSound(null, net.minecraft.core.BlockPos.containing(pipe), net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, g.getSoundSource(), 3f, 0.6f);
                return false;
            }
            for (int i = 1; i <= len; i++) {
                Vec3 p = mouth.add(dir.scale(i)).subtract(0, i * 0.08, 0);
                fx(g, ParticleTypes.CLOUD, p, 2, 0.35, 0.25, 0.35, 0.05);
            }
            for (LivingEntity e : victims(g, pipe.add(dir.scale(len / 2.0)), len / 2.0 + 3)) {
                if (segDist(e.position(), pipe, end) > 1.5 || age - cool.getOrDefault(e.getUUID(), -99) < 6) continue;
                cool.put(e.getUUID(), age);
                hit(g, e, 0.4f, 0.04f);
                e.setDeltaMovement(e.getDeltaMovement().add(dir.x * 0.7, 0.15, dir.z * 0.7));
                e.hurtMarked = true;
            }
            return age >= fire + 22;
        }
    }

    /** Sanctum: candles are lit round the target; one after another each sends a hunting wisp that turns slowly toward it. */
    static final class Vigil implements Ev {
        final Vec3[] candles;
        final List<Wisp> wisps = new ArrayList<>();
        int age;

        Vigil(DungeonGuardianEntity g, Vec3 c, int n) {
            candles = new Vec3[n];
            for (int i = 0; i < n; i++) {
                double an = i * Math.PI * 2 / n + 0.6;
                candles[i] = c.add(Math.cos(an) * 7.5, 0, Math.sin(an) * 7.5);
                KeeperProp.spawn(g.level(), "soul_candle", candles[i], 150, 2.0f, (float) (i * 72), 0);
                mark(g, candles[i], 1.8f, 16, g.getShieldColorHex());
            }
        }

        static final class Wisp {
            KeeperProp prop;
            Vec3 pos, vel = Vec3.ZERO;
            int age;
        }

        @Override
        public boolean tick(DungeonGuardianEntity g) {
            age++;
            int k = (age - 20) / 14;
            if (age >= 20 && (age - 20) % 14 == 0 && k < candles.length * 2) {
                Wisp w = new Wisp();
                w.pos = candles[k % candles.length].add(0, 4.4, 0);
                w.prop = KeeperProp.spawn(g.level(), "soul_wisp", w.pos, 90, 2.4f, 0, 2);
                wisps.add(w);
                g.level().playSound(null, net.minecraft.core.BlockPos.containing(w.pos), net.minecraft.sounds.SoundEvents.SOUL_ESCAPE, g.getSoundSource(), 2.5f, 0.8f);
            }
            for (Wisp w : new ArrayList<>(wisps)) {
                w.age++;
                LivingEntity tg = g.getTarget();
                if (tg != null && tg.isAlive()) {
                    Vec3 want = tg.position().add(0, tg.getBbHeight() * 0.5, 0).subtract(w.pos);
                    w.vel = w.vel.scale(0.9).add(want.normalize().scale(0.045));
                    if (w.vel.length() > 0.38) w.vel = w.vel.normalize().scale(0.38);
                }
                w.pos = w.pos.add(w.vel);
                if (w.prop.isAlive()) {
                    w.prop.setPos(w.pos.x, w.pos.y - 0.4, w.pos.z);
                    w.prop.setYRot((float) Math.toDegrees(Math.atan2(-w.vel.x, w.vel.z)));
                }
                fx(g, ParticleTypes.SOUL_FIRE_FLAME, w.pos, 1, 0.1, 0.1, 0.1, 0.01);
                boolean done = w.age > 80;
                for (LivingEntity e : victims(g, new Vec3(w.pos.x, g.getY(), w.pos.z), 1.5)) {
                    if (Math.abs(e.getY() + e.getBbHeight() / 2 - w.pos.y) > 2.2) continue;
                    hit(g, e, 0.55f, 0.06f);
                    e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0));
                    done = true;
                }
                if (done) {
                    fx(g, ParticleTypes.SOUL_FIRE_FLAME, w.pos, 25, 0.5, 0.5, 0.5, 0.12);
                    w.prop.discard();
                    wisps.remove(w);
                }
            }
            return age > 20 + candles.length * 2 * 14 + 90;
        }
    }
}
