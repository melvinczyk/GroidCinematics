package com.groid.cinematics.added.beast;

import static com.groid.cinematics.added.beast.BeastKit.Kind.*;
import static com.groid.cinematics.added.beast.BeastKit.Origin.*;
import static com.groid.cinematics.added.beast.BeastKit.kit;
import static com.groid.cinematics.added.beast.BeastKit.move;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/**
 * GROID: each ported beast's own extra moves (engine: {@link BeastKit}). Chosen from what each one lacked, so no two kits are alike:
 * <pre>
 *               lacked                  closer             ranged / area                     other
 * Arzuros       a way in, ground        Bruiser Rush       Ground Pound (ring)               Rend Combo (3 blows)
 * Barioth       mobility, ice at range  Ice Pounce         Frost Spike Line (eruption)       Tail Lash (sweep)
 * Basarios      area denial             Rolling Crush      Quake Cry (rock rain)             Wing Slam (ring)
 * Nargacuga     vanishing, ranged tail  Shadow Dash        Tail Spike Fan (volley)           Razor Flurry (combo)
 * Plesioth      reach                   Belly Flop         Water Jet (cone)                  Tail Cyclone (sweep)
 * Rhenokaika    a charge, ranged        Horn Rush          Quill Barrage (volley)            Tail Whip (sweep)
 * Tetsucabra    range                   Tusk Charge        Mud Spit (lobbed volley)          Slam Quake (ring)
 * Uragaan       range, line control     Rock Bash (ring)   Chin Quake (eruption), Boulder Toss (lob)
 * Zamtrios      close pressure          Slide Charge       Ice Shard Barrage, Freezing Breath
 * Blangonga     ice, a way in           Fang Rush          Frost Pounce (leap)               Permafrost Slam (ring)
 * Khezu         shock, mobility         Shock Rush         Static Leap, Thunder Bolts        Thunder Nova (ring)
 * Somnacanth    reach, water            Belly Flop         Tail Cyclone (sweep)              Tidal Slam (ring)
 * Anjanath      a closer, ranged fire   Lunge              Fireball Spit (volley)            Scorching Roar (ring)
 * Barroth       ranged, ground          Quake Stomp        Mud Fling (lob), Mud Wave (line)
 * Jade Barroth  as Barroth, in frost
 * Great Girros  mobility                Fang Rush          Venom Lob (volley)                Tail Whirl (sweep)
 * Great Jagras  ranged, wide            Belly Charge       Gunk Spit (lob)                   Tail Cyclone (sweep)
 * Jyuratodus    ranged mud              Mud Dive           Mud Ball Barrage, Mud Wave Line
 * Rathalos      ranged fire, area       Wingbeat Gale      Fire Breath (cone), Meteor Rain
 * Zinogre       its own kit (BeastKits.zinogre, 0.256): paw slams, the Thunder Flip, thunder ultras
 * Stygian       as Zinogre, in soulfire
 * </pre>
 * Damage is each move's share of the beast's attack (see {@link BeastDamage.Move}); distances are blocks from the beast's middle (see
 * {@link BeastBody} for each one's jaws): close moves sit within its reach, distance moves start where it would otherwise have to walk in, so
 * backing off from a beast is answered. Impact fractions are each clip's own peak (limb rotation speed over the animation file).
 */
public final class BeastKits {
    private BeastKits() {}

    private static final ParticleOptions FLAME = ParticleTypes.FLAME, FROST = ParticleTypes.SNOWFLAKE, SPARK = ParticleTypes.ELECTRIC_SPARK,
            WATER = ParticleTypes.SPLASH, SOUL = ParticleTypes.SOUL_FIRE_FLAME, CLOUD = ParticleTypes.CLOUD;
    private static final ParticleOptions MUD = new DustParticleOptions(new Vector3f(0.36F, 0.25F, 0.14F), 1.5F),
            ROCK = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
            SNOWROCK = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
            VENOM = new DustParticleOptions(new Vector3f(0.55F, 0.2F, 0.7F), 1.3F),
            BONE = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());

    private static Consumer<LivingEntity> slow(int sec, int amp) {
        return v -> v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, sec * 20, amp));
    }

    private static Consumer<LivingEntity> freeze(int sec) {
        return v -> {
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, sec * 20, 1));
            v.setTicksFrozen(v.getTicksRequiredToFreeze() + sec * 20);
        };
    }

    private static Consumer<LivingEntity> burn(int sec) {
        return v -> v.setSecondsOnFire(sec);
    }

    private static Consumer<LivingEntity> poison(int sec) {
        return v -> v.addEffect(new MobEffectInstance(MobEffects.POISON, sec * 20, 0));
    }

    private static Consumer<LivingEntity> weak(int sec) {
        return v -> v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, sec * 20, 0));
    }

    private static Consumer<LivingEntity> daze(int sec) {
        return v -> v.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, sec * 20, 0));
    }

    private static Consumer<LivingEntity> shock(int sec) {
        return v -> {
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, sec * 20, 0));
            v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, sec * 20, 0));
        };
    }

    /** Registers every kit; once, at boot. */
    public static void init() {
        // ---- M3H. Clips are the beast's own ("arzurosattack2"); impact = the fraction of the clip where its limbs peak.
        kit(ArzurosEntity.class,
                // the mod's own three (kept, retargeted onto the re-rig; its attack and wild-assault procedures still run too)
                move("Bruiser Rush", DASH, "arzurosattack2", 5.0, 14, 240, 0.40).dmg(BeastDamage.Move.CHARGE).a(0.85).n(14).b(1.6).fx(ROCK),
                move("Ground Pound", SHOCK, "arzurosattack3", 0, 6, 260, 0.69).dmg(BeastDamage.Move.WAVE).a(6.5*0.55).from(TARGET).fx(ROCK),
                move("Rend Combo", COMBO, "arzurosattack1", 0, 5.5, 200, 0.50).dmg(BeastDamage.Move.COMBO).n(3).b(2.4).weight(14),
                // GROID 0.259 (tools/arzuros_anims.py, docs/beasts/ARZUROS.md): ADDITIONS in the source's own style (stand-ups copied from its slam), one move
                // per idea, every blow its paws, jaws and weight or the ground it tears up (ArzurosMoves)
                move("Claw Swipe", STRIKE, "claw_swipe", 0, 7, 60, 0.350).dmg(BeastDamage.Move.CLAW).zones("right_arm", "left_arm").a(1.0).arc(6, 65).front().turn(12).n(4).knock(1.0, 0.4).weight(16).then("Claw Swipe L", 0.4),
                move("Claw Swipe L", STRIKE, "claw_swipe_l", 0, 7, 60, 0.350).dmg(BeastDamage.Move.CLAW).zones("left_arm", "right_arm").a(1.0).arc(6, 65).front().turn(12).n(4).knock(1.0, 0.4).weight(12),
                move("Rend Pair", STRIKE, "rend_pair", 0, 7, 100, 0.265).dmg(BeastDamage.Move.COMBO).zones("right_arm", "left_arm").a(1.0).arc(6, 65).front().turn(10).n(24).knock(0.8, 0.4).weight(14),
                move("Maul", STRIKE, "maul", 0, 6, 100, 0.275).dmg(BeastDamage.Move.BITE).zones("head", "jaw").a(0.9).arc(6, 45).front().turn(12).n(14).knock(0.6, 0.3).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 90, 0.367).dmg(BeastDamage.Move.SLAM).zones("body", "hips", "right_leg", "left_leg").a(1.4).arc(4.5, 120).trunk().n(4).knock(1.8, 0.4).weight(12),
                move("Back Kick", STRIKE, "back_kick", 0, 6.5, 100, 0.365).dmg(BeastDamage.Move.SLAM).zones("right_leg", "left_leg", "hips").a(1.2).arc(6.5, 80).behind().n(4).knock(2.0, 0.6).weight(14),
                move("Spin Swat", STRIKE, "spin_swat", 0, 7, 160, 0.375).dmg(BeastDamage.Move.CLAW).zones("right_arm", "left_arm", "body").a(1.3).arc(7, 180).n(14).knock(1.6, 0.5).weight(11),
                move("Stomp", SHOCK, "stomp", 0, 5, 120, 0.489).dmg(BeastDamage.Move.SLAM).a(4.0).from(BODY).trunk().weight(12).shake(0.9F).run(com.groid.cinematics.added.m3h.ArzurosMoves::stomp),
                move("Bull Rush", DASH, "bruiser_rush", 6, 20, 240, 0.70).dmg(BeastDamage.Move.CHARGE).a(1.0).n(16).b(1.8).fx(ROCK).knock(0.5, 0.3).runClip("run").weight(9),
                move("Leap Slam", LEAP, "leap_slam", 7.5, 18, 280, 0.317).air(0.317, 0.78).dmg(BeastDamage.Move.POUNCE).b(4.0).fx(ROCK).knock(0.4, 0.3).weight(11).run(com.groid.cinematics.added.m3h.ArzurosMoves::land),
                move("Rock Heave", CUSTOM, "rock_heave", 6, 22, 240, 0.438).front().turn(10).weight(10).run(com.groid.cinematics.added.m3h.ArzurosMoves::rockHeave),
                move("Hop L", HOP, "hop_l", 0, 9, 80, 0.25).a(1.4).n(-1).weight(7).then("Claw Swipe", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 80, 0.25).a(1.4).n(1).weight(7).then("Claw Swipe L", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 100, 0.25).a(1.5).n(0).weight(6).then("Leap Slam", 0.3),
                // ultras: Ground Pound and Rend Combo on long clocks, Bear Hug and Wild Assault when enraged or hunting
                move("Double Hammer", CUSTOM, "ground_pound", 0, 9, 360, 0.4250).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.ArzurosMoves::groundPound),
                move("Rend Trio", STRIKE, "rend_combo", 0, 6.5, 300, 0.182).dmg(BeastDamage.Move.COMBO).zones("right_arm", "left_arm").a(1.2).arc(6.5, 70).front().turn(8).n(52).weight(8).knock(1.0, 0.5),
                move("Rock Juggler", CUSTOM, "rock_juggler", 3, 18, 330, 0.346).front().turn(10).weight(9).run(com.groid.cinematics.added.m3h.ArzurosMoves::juggle),
                move("Rubble Cyclone", CUSTOM, "rubble_cyclone", 0, 9, 380, 0.265).weight(8).run(com.groid.cinematics.added.m3h.ArzurosMoves::cyclone),
                move("Bear Hug", CUSTOM, "bear_hug", 0, 6, 500, 0.152).front().turn(10).weight(6).when(BeastParts::enraged).run(com.groid.cinematics.added.m3h.ArzurosMoves::bearHug));
        kit(BariothEntity.class,
                // the mod's own three (kept, retargeted onto the re-rig; its attack, wild-assault and fireball procedures run again too)
                move("Ice Pounce", LEAP, "leap", 8.5, 20, 300, 0.38).air(0.35, 0.65).dmg(BeastDamage.Move.POUNCE).b(4.5).fx(FROST).hits(freeze(3)).knock(0.4, 0.3),
                move("Frost Spike Line", ERUPT, "bariothattack6", 6.5, 18, 280, 0.30).dmg(BeastDamage.Move.SPIKE).a(15).n(6).b(2.2).fx(SNOWROCK).hits(freeze(2)),
                move("Tail Lash", SPIN, "bariothattack4", 0, 8, 220, 0.40).dmg(BeastDamage.Move.TAIL).a(9).n(14).fx(FROST).hits(slow(2, 1)),
                // GROID 0.258 (tools/barioth_anims.py, docs/beasts/BARIOTH.md): its own clips on the re-rigged model, one move per idea, every blow its
                // body or a real thing (the ground's blocks, pillars of ice: BariothMoves); the ultras only enraged or on long clocks
                move("Sabre Stab", STRIKE, "sabre_stab", 0, 7, 70, 0.4105).dmg(BeastDamage.Move.BITE).zones("head", "jaw").a(0.9).arc(7, 45).front().turn(12).n(3).b(1.2).knock(0.6, 0.5).weight(16),
                move("Frost Claws", STRIKE, "frost_claws", 0, 6.5, 120, 0.2583).dmg(BeastDamage.Move.CLAW).zones("right_arm", "left_arm", "right_wing", "left_wing").a(1.1).arc(6, 60).front().turn(8).n(22).weight(14).hits(slow(2, 1)),
                move("Blade Spin", STRIKE, "blade_spin", 0, 8, 220, 0.413).dmg(BeastDamage.Move.CLAW).zones("right_wing", "left_wing", "right_arm", "left_arm").a(1.3).arc(8, 180).n(18).knock(1.8, 0.5).weight(11),
                move("Tail Whip", STRIKE, "tail_whip", 0, 10, 110, 0.3647).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.1).arc(10, 120).n(5).knock(1.8, 0.5).fx(FROST).hits(slow(2, 1)).weight(13),
                move("Tail Hammer", STRIKE, "tail_hammer", 0, 10, 130, 0.353).dmg(BeastDamage.Move.TAIL).zones("tail_tip", "tail").a(1.2).arc(10, 100).behind().n(4).knock(1.6, 0.6).shake(0.9F).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 90, 0.40).dmg(BeastDamage.Move.SLAM).zones("body", "hips", "right_leg", "left_leg").a(1.4).arc(4.5, 120).trunk().n(4).knock(1.8, 0.4).weight(12),
                move("Rear Crash", STRIKE, "rear_crash", 0, 5.5, 200, 0.4615).dmg(BeastDamage.Move.SLAM).zones("body", "hips", "neck", "right_arm", "left_arm").a(1.5).arc(5.5, 180).trunk().n(8).shake(1.2F).weight(14)
                        .run(com.groid.cinematics.added.m3h.BariothMoves::rearCrash),
                move("Ice Roll", DASH, "ice_roll", 6, 20, 260, 0.667).dmg(BeastDamage.Move.CHARGE).a(1.2).n(18).b(2.0).fx(SNOWROCK).hits(slow(2, 1)).runClip("roll_loop").weight(10),
                move("Fang Charge", DASH, "fang_charge", 8, 24, 240, 0.70).dmg(BeastDamage.Move.CHARGE).a(1.1).n(16).b(2.0).fx(FROST).hits(freeze(2)).runClip("charge_run").weight(10),
                move("Snow Pounce", LEAP, "snow_pounce", 8.5, 20, 300, 0.38).air(0.38, 0.73).dmg(BeastDamage.Move.POUNCE).b(4.5).fx(FROST).hits(freeze(3)).knock(0.4, 0.3).weight(12).then("Sabre Stab", 0.35),
                move("Snow Fling", CUSTOM, "snow_fling", 5, 22, 240, 0.4348).front().turn(10).weight(10).run(com.groid.cinematics.added.m3h.BariothMoves::snowFling),
                move("Ice Shards", VOLLEY, "ice_shards", 7, 24, 230, 0.4167).dmg(BeastDamage.Move.SHOT).n(3).a(1.2).b(12).from(MOUTH).fx(SNOWROCK).hits(freeze(2)).weight(10),
                move("Glacier Line", ERUPT, "glacier_line", 6.5, 18, 280, 0.40).dmg(BeastDamage.Move.SPIKE).a(15).n(6).b(2.2).fx(SNOWROCK).hits(freeze(2)).weight(10)
                        .run(com.groid.cinematics.added.m3h.BariothMoves::glacierLine),
                move("Hop L", HOP, "hop_l", 0, 9, 80, 0.25).a(1.4).n(-1).weight(7).then("Frost Claws", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 80, 0.25).a(1.4).n(1).weight(7).then("Frost Claws", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 100, 0.25).a(1.5).n(0).weight(6).then("Ice Pounce", 0.3),
                // ultras: Glacier Roll and Pin and Maul on long clocks, Whiteout Pounce and Permafrost Quake only when enraged
                move("Whiteout Pounce", CUSTOM, "whiteout", 6, 24, 600, 0.5556).weight(6).when(BeastParts::enraged)
                        .start(com.groid.cinematics.added.m3h.BariothMoves::whiteoutStart).run(com.groid.cinematics.added.m3h.BariothMoves::whiteoutLand),
                move("Glacier Roll", CUSTOM, "glacier_roll", 4, 20, 500, 0.152).front().turn(8).weight(7).start(com.groid.cinematics.added.m3h.BariothMoves::glacierRoll),
                move("Pin and Maul", CUSTOM, "pin_maul", 5, 16, 420, 0.28125).front().turn(8).weight(7)
                        .start(com.groid.cinematics.added.m3h.BariothMoves::leapIn).run(com.groid.cinematics.added.m3h.BariothMoves::pinMaul),
                move("Permafrost Quake", CUSTOM, "permafrost_quake", 0, 14, 650, 0.38).front().turn(8).weight(6).when(BeastParts::enraged)
                        .start(com.groid.cinematics.added.m3h.BariothMoves::quake));
        kit(BasariosEntity.class,
                move("Rolling Crush", DASH, "basariosattack2", 7, 18, 300, 0.30).dmg(BeastDamage.Move.CHARGE).a(0.7).n(20).b(2.8).fx(ROCK).hits(slow(2, 1)).runClip("run"),
                move("Rock Leap", LEAP, "leap", 8, 22, 260, 0.37).air(0.38, 0.6).dmg(BeastDamage.Move.POUNCE).b(4.5).fx(ROCK).knock(0.4, 0.3).weight(10),
                move("Quake Cry", RAIN, "basariosroar", 4, 22, 340, 0.28).dmg(BeastDamage.Move.STRIKE).n(7).a(6.5).b(2.6).fx(ROCK),
                move("Wing Slam", SHOCK, "basariosattack3", 0, 7.5, 240, 0.66).dmg(BeastDamage.Move.WAVE).a(8*0.55).from(TARGET).fx(ROCK),
                // GROID 0.262 (tools/basarios_anims.py, docs/beasts/BASARIOS.md): ADDITIONS beside the mod's own three (its attack, wild-assault and projectile
                // procedures run too): a heavy rock wyvern's slow wind-ups and blows that arrive at once; every blow its body or the ground it breaks
                move("Stone Bite", STRIKE, "stone_bite", 0, 9, 90, 0.350).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(1.1).arc(9, 50).front().turn(10).n(14).knock(0.6, 0.3).weight(15),
                move("Wing Swat", STRIKE, "wing_swat", 0, 10, 120, 0.350).dmg(BeastDamage.Move.CLAW).zones("right_wing", "left_wing").a(1.4).arc(10, 110).turn(8).n(10).knock(1.0, 0.4).weight(12),
                move("Tail Hammer", STRIKE, "tail_hammer", 0, 11, 150, 0.357).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.3).arc(11, 110).behind().n(6).knock(1.0, 0.5).shake(0.9F).weight(14),
                move("Boulder Stomp", SHOCK, "boulder_stomp", 0, 6, 160, 0.425).dmg(BeastDamage.Move.SLAM).a(4.5).from(BODY).trunk().weight(12).shake(1.0F).run(com.groid.cinematics.added.m3h.BasariosMoves::stomp),
                move("Rock Spit", CUSTOM, "rock_spit", 6, 24, 240, 0.409).front().turn(10).weight(10).run(com.groid.cinematics.added.m3h.BasariosMoves::rockSpit),
                move("Hop L", HOP, "hop_l", 0, 10, 100, 0.231).a(0.9).n(-1).weight(6).then("Stone Bite", 0.4),
                move("Hop R", HOP, "hop_r", 0, 10, 100, 0.231).a(0.9).n(1).weight(6).then("Stone Bite", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 11, 120, 0.231).a(1.0).n(0).weight(5).then("Rock Spit", 0.3),
                // signatures: the spears on a long clock, the collapse only enraged
                move("Stalagmite Burst", CUSTOM, "stalagmite_burst", 3, 20, 420, 0.375).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.BasariosMoves::stalagmites),
                move("Cliff Collapse", CUSTOM, "cliff_collapse", 0, 24, 600, 0.350).weight(6).when(BeastParts::enraged).run(com.groid.cinematics.added.m3h.BasariosMoves::collapse));
        kit(NargacugaEntity.class,
                // GROID 0.255 (tools/nargacuga_anims.py, docs/beasts/NARGACUGA.md): one move per idea (owner: no near-copies), every move a blow of
                // its body or a real thing (its own spikes, the ground's blocks), the specials in the Wild Assault's idiom
                move("Shadow Dash", DASH, "nargaattack5", 7, 18, 260, 0.50).dmg(BeastDamage.Move.CHARGE).a(1.25).n(16).b(1.8).fx(ParticleTypes.LARGE_SMOKE),
                move("Razor Flurry", COMBO, "nargaattack1", 0, 7.5, 180, 0.48).dmg(BeastDamage.Move.COMBO).n(4).b(2.6).weight(12),
                move("Tail Sweep", SPIN, "nargaattack4", 0, 9, 200, 0.50).dmg(BeastDamage.Move.TAIL).a(9).n(14).fx(ParticleTypes.LARGE_SMOKE).weight(10),
                move("Quick Bite", STRIKE, "quick_bite", 0, 7, 70, 0.423).dmg(BeastDamage.Move.BITE).zones("head").a(0.9).arc(7, 45).front().turn(12).n(3).b(1.2).weight(16),
                move("Cutwing Barrage", STRIKE, "cutwing_barrage", 2, 12, 160, 0.30).dmg(BeastDamage.Move.CLAW).zones("right_blade", "left_blade", "right_arm", "left_arm").a(1.1).arc(8, 55).front().turn(8).n(16).weight(14).run(com.groid.cinematics.added.m3h.NargacugaMoves::frenzy),
                move("Leaping Cutwing", STRIKE, "leaping_cutwing", 3, 14, 200, 0.54).dmg(BeastDamage.Move.CLAW).zones("right_blade", "right_arm").a(1.2).arc(8, 55).front().turn(6).n(4).weight(10).start(com.groid.cinematics.added.m3h.NargacugaMoves::leapingCutwing),
                move("Rising Cut", STRIKE, "rising_cut", 0, 7, 130, 0.447).dmg(BeastDamage.Move.CLAW).zones("right_blade", "right_arm").a(1.0).arc(6, 45).front().turn(10).n(4).knock(0.6, 1.3).weight(11),
                move("Paw Swipe", STRIKE, "paw_swipe", 0, 5, 50, 0.417).dmg(BeastDamage.Move.CLAW).zones("right_arm").a(0.9).arc(5, 60).front().turn(14).n(3).knock(1.0, 0.3).weight(12),
                move("Pounce", LEAP, "pounce", 7, 20, 200, 0.417).dmg(BeastDamage.Move.POUNCE).b(2.6).fx(ParticleTypes.LARGE_SMOKE).weight(12).then("Quick Bite", 0.4),
                move("Side Hop L", HOP, "hop_l", 0, 9, 80, 0.30).a(1.4).n(-1).weight(8).then("Cutwing Barrage", 0.4),
                move("Side Hop R", HOP, "hop_r", 0, 9, 80, 0.30).a(1.4).n(1).weight(8).then("Cutwing Barrage", 0.4),
                move("Tail Whip", STRIKE, "tail_whip", 0, 10, 110, 0.447).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_mid", "tail_tip").a(1.1).arc(10, 120).n(5).knock(1.8, 0.5).weight(13),
                move("Tail Lash", STRIKE, "tail_lash_back", 0, 10, 100, 0.417).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_mid", "tail_tip").a(1.1).arc(10, 100).behind().n(4).knock(1.8, 0.5).weight(14),
                move("Tail Stab", STRIKE, "tail_stab", 0, 12, 110, 0.425).dmg(BeastDamage.Move.SPIKE).zones("tail_tip", "tail_mid").a(1.0).arc(11, 45).front().turn(8).n(3).weight(12),
                move("Furious Tail Slam", STRIKE, "furious_slam", 4, 12, 280, 0.472).dmg(BeastDamage.Move.TAIL).zones("tail_tip", "tail_mid").a(1.5).arc(11, 45).front().turn(8).n(10).shake(1.0F).weight(9).when(BeastParts::enraged).start(com.groid.cinematics.added.m3h.NargacugaMoves::sideStalk).run(com.groid.cinematics.added.m3h.NargacugaMoves::furious),
                move("Tail Spike Fan", CUSTOM, "tail_spike_fan", 6, 26, 160, 0.46).front().turn(10).weight(11).run(com.groid.cinematics.added.m3h.NargacugaMoves::spikeFan),
                move("Back-hop Quills", CUSTOM, "backhop_quills", 0, 10, 200, 0.548).front().turn(10).weight(10).start(com.groid.cinematics.added.m3h.NargacugaMoves::hopBack).run(com.groid.cinematics.added.m3h.NargacugaMoves::spikeFan),
                move("Hind Kick", STRIKE, "hind_kick", 0, 7, 100, 0.437).dmg(BeastDamage.Move.SLAM).zones("right_leg", "left_leg").a(1.2).arc(7, 70).behind().n(4).knock(2.0, 0.6).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 90, 0.40).dmg(BeastDamage.Move.SLAM).zones("body", "right_leg", "right_arm").a(1.4).arc(4, 120).trunk().n(4).knock(1.8, 0.4).weight(12),
                move("Paw Stomp", SHOCK, "stomp_paws", 0, 4, 70, 0.474).dmg(BeastDamage.Move.SLAM).a(4.5).n(5).from(BODY).knock(1.4, 0.6).weight(24).shake(0.8F),
                move("Belly Roll", STRIKE, "belly_roll", 0, 4.5, 160, 0.346).dmg(BeastDamage.Move.SLAM).zones("body", "left_leg", "right_leg").a(1.2).arc(4.5, 180).trunk().n(12).weight(16),
                // specials
                move("Pin and Maul", STRIKE, "pin_maul", 6, 16, 360, 0.279).dmg(BeastDamage.Move.POUNCE).zones("right_arm", "left_arm", "head").a(1.2).arc(6, 50).front().turn(8).n(4).weight(8).start(com.groid.cinematics.added.m3h.NargacugaMoves::leapIn).run(com.groid.cinematics.added.m3h.NargacugaMoves::pinMaul),
                move("Tail Impale", STRIKE, "tail_impale", 0, 12, 300, 0.317).dmg(BeastDamage.Move.SPIKE).zones("tail_tip").a(1.2).arc(11, 35).front().turn(8).n(3).shake(0.8F).weight(9).run(com.groid.cinematics.added.m3h.NargacugaMoves::impale),
                move("Ground Rake", STRIKE, "ground_rake", 0, 10, 300, 0.346).dmg(BeastDamage.Move.CLAW).zones("right_blade", "left_blade").a(1.0).arc(5, 40).front().turn(8).n(2).weight(9).run(com.groid.cinematics.added.m3h.NargacugaMoves::rake),
                move("Wall Leap", STRIKE, "wall_leap", 4, 20, 420, 0.733).dmg(BeastDamage.Move.POUNCE).zones("right_blade", "left_blade", "head").a(1.3).arc(6, 70).n(5).knock(1.8, 0.7).weight(8).start(com.groid.cinematics.added.m3h.NargacugaMoves::wallLeap),
                move("Spike Field", CUSTOM, "spike_field", 5, 22, 420, 0.462).front().turn(10).weight(8).run(com.groid.cinematics.added.m3h.NargacugaMoves::spikeField),
                // ultras
                move("Shadow Spiral", STRIKE, "shadow_spiral", 0, 10, 400, 0.2125).dmg(BeastDamage.Move.CLAW).zones("right_blade", "left_blade").a(1.2).arc(8, 90).n(20).fx(ParticleTypes.LARGE_SMOKE).weight(8).run(com.groid.cinematics.added.m3h.NargacugaMoves::spiral),
                move("Silent Ambush", CUSTOM, "silent_ambush", 6, 24, 500, 0.21).weight(7).when(BeastParts::enraged).run(com.groid.cinematics.added.m3h.NargacugaMoves::ambush),
                move("Eclipse Slam", STRIKE, "eclipse_slam", 6, 22, 600, 0.658).dmg(BeastDamage.Move.SLAM).zones("tail_tip", "tail_mid", "body").a(1.5).arc(6, 180).n(4).shake(1.2F).weight(6).when(BeastParts::enraged).start(com.groid.cinematics.added.m3h.NargacugaMoves::eclipseLaunch).run(com.groid.cinematics.added.m3h.NargacugaMoves::eclipseImpact),
                move("Blade Cyclone", STRIKE, "blade_cyclone", 0, 8, 500, 0.25).dmg(BeastDamage.Move.CLAW).zones("right_blade", "left_blade", "right_arm", "left_arm").a(1.4).arc(8, 180).n(28).knock(2.0, 0.6).shake(0.8F).weight(6).when(BeastParts::enraged));
        // 0.255: the second batch, each on its own source clips at the hit the original's procedure lands (queueServerWork / clip length)
        kit(BlangongaEntity.class,
                move("Frost Pounce", LEAP, "leap", 8, 20, 300, 0.31).dmg(BeastDamage.Move.POUNCE).b(3.5).fx(FROST).hits(freeze(2)),
                move("Fang Rush", DASH, "blangongaattack2", 6, 16, 260, 0.73).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(2.0).fx(FROST).hits(slow(2, 1)),
                move("Permafrost Slam", SHOCK, "blangongaattack4", 0, 7, 240, 0.79).dmg(BeastDamage.Move.WAVE).a(7*0.55).from(TARGET).fx(SNOWROCK).hits(freeze(2)),
                // GROID 0.264 (tools/blangongaremaster_anims.py, docs/beasts/BLANGONGA.md): ADDITIONS beside the mod's own three (its attack, wild-assault procedures run
                // too); stand-ups blended from its own roar and rear-up poses
                move("Frost Hook", STRIKE, "frost_hook", 0, 8, 40, 0.350).dmg(BeastDamage.Move.CLAW).zones("right_arm", "left_arm").a(1.0).arc(7, 65).front().turn(12).n(4).knock(0.8, 0.4).weight(20).then("Frost Hook L", 0.55),
                move("Frost Hook L", STRIKE, "frost_hook_l", 0, 8, 40, 0.350).dmg(BeastDamage.Move.CLAW).zones("left_arm", "right_arm").a(1.0).arc(7, 65).front().turn(12).n(4).knock(0.8, 0.4).weight(12),
                move("Fang Snap", STRIKE, "fang_snap", 0, 7, 100, 0.278).dmg(BeastDamage.Move.BITE).zones("head", "jaw").a(0.9).arc(7, 45).front().turn(12).n(14).knock(0.6, 0.3).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 90, 0.367).dmg(BeastDamage.Move.SLAM).zones("body", "hips", "right_leg", "left_leg").a(1.4).arc(4.5, 120).trunk().n(4).knock(1.2, 0.4).weight(12),
                move("Back Kick", STRIKE, "back_kick", 0, 6.5, 100, 0.365).dmg(BeastDamage.Move.SLAM).zones("right_leg", "left_leg", "hips").a(1.2).arc(6.5, 80).behind().n(4).knock(1.4, 0.6).weight(14),
                move("Frost Stomp", SHOCK, "frost_stomp", 0, 5, 140, 0.474).dmg(BeastDamage.Move.SLAM).a(4.0).from(BODY).trunk().weight(12).shake(0.9F).run(com.groid.cinematics.added.m3h.BlangongaMoves::stomp),
                move("Hop L", HOP, "hop_l", 0, 9, 80, 0.25).a(1.2).n(-1).weight(7).then("Frost Hook", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 80, 0.25).a(1.2).n(1).weight(7).then("Frost Hook L", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 100, 0.25).a(1.3).n(0).weight(6).then("Frost Pounce", 0.3),
                // signatures
                move("Ice Chunk Barrage", CUSTOM, "ice_barrage", 4, 22, 360, 0.417).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.BlangongaMoves::barrage),
                move("Blizzard Spin", CUSTOM, "blizzard_spin", 0, 9, 420, 0.265).weight(8).run(com.groid.cinematics.added.m3h.BlangongaMoves::blizzard),
                move("Snowball Roll", CUSTOM, "snowball_roll", 6, 24, 300, 0.633).front().turn(10).weight(9).run(com.groid.cinematics.added.m3h.BlangongaMoves::snowball),
                move("Frostbite Flurry", STRIKE, "frostbite_flurry", 0, 7, 140, 0.200).dmg(BeastDamage.Move.COMBO).zones("right_arm", "left_arm").a(1.2).arc(7, 75).front().turn(10).n(62).knock(0.5, 0.3).weight(14),
                move("Frost Pin", CUSTOM, "frost_pin", 4, 16, 380, 0.250).front().turn(8).weight(7)
                        .start(com.groid.cinematics.added.m3h.BariothMoves::leapIn).run(com.groid.cinematics.added.m3h.BariothMoves::pinMaul),
                move("Glacier Cage", CUSTOM, "glacier_cage", 3, 22, 460, 0.471).front().turn(8).weight(7).run(com.groid.cinematics.added.m3h.BlangongaMoves::cage));
        // GROID 0.258 (tools/khezu_anims.py, docs/beasts/KHEZU.md): its own clips on the re-rigged model, one move per idea, every blow its body or a
        // real thing (the ground's blocks, the mod's own thunderbolt and Shock Shield: KhezuMoves)
        kit(KhezuEntity.class,
                // the mod's own four (kept, retargeted onto the re-rig; its attack, wild-assault and shockball procedures run too)
                move("Static Leap", LEAP, "leap", 7, 18, 280, 0.45).air(0.33, 0.68).dmg(BeastDamage.Move.POUNCE).b(3.0).fx(SPARK).hits(shock(3)).knock(0.4, 0.3),
                move("Shock Rush", DASH, "khezuattack3", 6, 16, 260, 0.56).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(1.8).fx(SPARK).hits(shock(2)).knock(0.5, 0.3),
                move("Thunder Bolts", VOLLEY, "khezuprojectile", 6, 24, 240, 0.84).dmg(BeastDamage.Move.SHOT).n(3).a(1.0).b(12).fx(SPARK).hits(shock(3)),
                move("Thunder Nova", SHOCK, "khezuattack4", 0, 8, 260, 0.78).dmg(BeastDamage.Move.WAVE).a(8*0.55).from(BODY).fx(SPARK).hits(shock(3)),
                // in front
                move("Neck Snap", STRIKE, "neck_snap", 0, 10, 100, 0.524).dmg(BeastDamage.Move.BITE).zones("head").a(1.3).arc(9, 38).front().turn(10).n(6).b(1.0).weight(14).fx(SPARK).hits(shock(2)),
                move("Rake Combo", STRIKE, "rake_combo", 0, 8, 150, 0.339).dmg(BeastDamage.Move.CLAW).zones("right_arm", "right_wing", "left_arm", "left_wing").a(1.2).arc(7, 60).front().turn(8).n(16).weight(12).fx(SPARK),
                move("Wing Clap", STRIKE, "wing_clap", 0, 8, 170, 0.5).dmg(BeastDamage.Move.SLAM).zones("right_arm", "right_wing", "left_arm", "left_wing").a(1.4).arc(6, 100).front().turn(8).n(5).knock(1.6, 0.45).shake(0.8F).weight(10).run(com.groid.cinematics.added.m3h.KhezuMoves::clap).hits(shock(2)),
                // the flanks and behind
                move("Whip Bite", STRIKE, "whip_bite", 0, 8, 140, 0.525).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(1.4).arc(7, 95).turn(8).n(10).weight(10).fx(SPARK).hits(shock(2)),
                move("Tail Whip", STRIKE, "tail_whip", 0, 9, 160, 0.475).dmg(BeastDamage.Move.TAIL).zones("tail_tip", "tail_mid", "tail").a(1.3).arc(8, 55).behind().turn(12).n(8).knock(1.2, 0.5).weight(12),
                // under it
                move("Pale Stamp", STRIKE, "stamp", 0, 5, 200, 0.4).dmg(BeastDamage.Move.SLAM).zones("right_leg", "left_leg", "body").a(2.0).arc(5, 180).n(14).trunk().knock(1.0, 0.5).shake(1.0F).weight(8).run(com.groid.cinematics.added.m3h.KhezuMoves::stamp).hits(shock(2)),
                move("Belly Flop", STRIKE, "belly_flop", 0, 8, 260, 0.482).dmg(BeastDamage.Move.SLAM).zones("body", "right_arm", "left_arm", "right_wing", "left_wing", "head").a(1.6).arc(7, 70).front().n(6).trunk().knock(2.0, 0.7).shake(1.3F).weight(8).run(com.groid.cinematics.added.m3h.KhezuMoves::flop).hits(shock(3)),
                // far
                move("Arc Leap", LEAP, "arc_leap", 7, 18, 280, 0.327).air(0.327, 0.91).dmg(BeastDamage.Move.POUNCE).b(3.0).fx(SPARK).hits(shock(3)),
                move("Shock Charge", DASH, "rush", 6, 16, 260, 0.714).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(1.8).runClip("g_gallop").fx(SPARK).hits(shock(2)),
                move("Spark Spit", CUSTOM, "spit", 6, 24, 240, 0.432).front().turn(10).weight(10).run(com.groid.cinematics.added.m3h.KhezuMoves::spit),
                // repositioning
                move("Hop L", HOP, "g_hop_l", 0, 9, 90, 0.333).a(1.3).n(-1).weight(7).then("Rake Combo", 0.4),
                move("Hop R", HOP, "g_hop_r", 0, 9, 90, 0.333).a(1.3).n(1).weight(7).then("Rake Combo", 0.4),
                move("Back Hop", HOP, "g_hop_b", 0, 7, 120, 0.333).a(1.2).n(0).weight(7).then("Thunder Bolts", 0.5),
                // ultras
                move("Nova Burst", SHOCK, "nova", 0, 8, 260, 0.725).dmg(BeastDamage.Move.WAVE).a(8 * 0.55).from(BODY).fx(SPARK).hits(shock(3)).shake(1.4F).run(com.groid.cinematics.added.m3h.KhezuMoves::nova),
                move("Shock Shield", CUSTOM, "shield", 0, 10, 420, 0.594).weight(6).when(BeastParts::enraged).run(com.groid.cinematics.added.m3h.KhezuMoves::shield),
                move("Wing Cyclone", STRIKE, "cyclone", 0, 8, 460, 0.412).dmg(BeastDamage.Move.CLAW).zones("right_arm", "right_wing", "left_arm", "left_wing", "head").a(1.4).arc(9, 180).n(28).knock(2.0, 0.6).shake(0.8F).weight(6).when(BeastParts::enraged).run(com.groid.cinematics.added.m3h.KhezuMoves::cyclone));
        kit(DeepSeaSomnacanthEntity.class,
                move("Belly Flop", LEAP, "leap", 10, 22, 320, 0.37).dmg(BeastDamage.Move.POUNCE).b(5).fx(WATER),
                move("Tail Cyclone", SPIN, "somnaattack2", 0, 11, 220, 0.56).dmg(BeastDamage.Move.TAIL).a(11).n(16).fx(WATER),
                move("Tidal Slam", SHOCK, "somnaattack4", 0, 9, 260, 0.71).dmg(BeastDamage.Move.WAVE).a(9*0.55).from(TARGET).fx(WATER).hits(slow(2, 1)));
        kit(PlesiothEntity.class,
                move("Water Jet", BREATH, "plesiothattack1", 11, 24, 280, 0.55).dmg(BeastDamage.Move.BREATH).n(34).a(20).b(2.4).fx(WATER).hits(slow(2, 1)).weight(14),
                move("Tail Cyclone", SPIN, "plesiothattack4", 0, 13, 220, 0.36).dmg(BeastDamage.Move.TAIL).a(13).n(16).fx(WATER),
                move("Belly Flop", LEAP, "plesiothattack3", 11, 22, 320, 0.50).dmg(BeastDamage.Move.POUNCE).b(6).fx(WATER));
        kit(RhenokaikaEntity.class,
                move("Horn Rush", DASH, "rhenokaikaattack2", 6, 16, 240, 0.58).dmg(BeastDamage.Move.CHARGE).a(0.95).n(13).b(1.9).fx(ParticleTypes.CRIT),
                move("Quill Barrage", VOLLEY, "rhenokaikaattack1", 7, 22, 260, 0.78).dmg(BeastDamage.Move.SHOT).n(5).a(1.5).b(14).from(BODY).fx(BONE),
                move("Tail Whip", SPIN, "rhenokaikaattack3", 0, 8.5, 200, 0.80).dmg(BeastDamage.Move.TAIL).a(9.5).n(12).fx(ParticleTypes.CRIT),
                // GROID 0.269 (tools/rhenokaikaremaster_anims.py): ADDITIONS; a horned charger: tosses, a stampede, boulders torn up, a storm of quills
                move("Horn Toss", STRIKE, "horn_toss", 0, 8, 90, 0.375).dmg(BeastDamage.Move.CHARGE).zones("head", "neck").a(1.2).arc(8, 50).front().turn(12).n(12).knock(0.4, 1.1).weight(16),
                move("Claw Swipe", STRIKE, "claw_swipe", 0, 7, 80, 0.393).dmg(BeastDamage.Move.CLAW).zones("right_claw", "left_claw").a(1.0).arc(7, 90).front().turn(10).n(8).knock(1.0, 0.4).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 7, 100, 0.367).dmg(BeastDamage.Move.WAVE).zones("shell").a(1.0).arc(7, 180).trunk().n(6).knock(1.4, 0.5).weight(12),
                move("Back Kick", STRIKE, "back_kick", 0, 8, 100, 0.4).dmg(BeastDamage.Move.CLAW).zones("right_leg", "left_leg").a(1.0).arc(8, 80).behind().n(6).knock(1.6, 0.5).weight(12),
                move("Stomp", SHOCK, "stomp", 0, 6, 120, 0.429).dmg(BeastDamage.Move.WAVE).a(5).n(6).from(BODY).fx(ROCK).weight(10).shake(0.9F),
                move("Hop L", HOP, "hop_l", 0, 9, 90, 0.3).a(0.9).n(-1).weight(5).then("Horn Toss", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 90, 0.3).a(0.9).n(1).weight(5).then("Horn Toss", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 110, 0.3).a(1.0).n(0).weight(5).then("Boulder Uproot", 0.3),
                // signatures
                move("Stampede Charge", DASH, "charge_windup", 8, 26, 240, 0.75).dmg(BeastDamage.Move.CHARGE).a(1.2).n(16).b(2.6).fx(ROCK).knock(0.5, 1.0).runClip("charge_run").weight(10),
                move("Boulder Uproot", CUSTOM, "boulder_uproot", 6, 24, 320, 0.615).front().turn(10).weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::boulderUproot),
                move("Quill Storm", CUSTOM, "quill_storm", 4, 20, 420, 0.588).weight(8).run(com.groid.cinematics.added.m3h.M3hNewMoves::quillStorm));
        kit(TetsucabraEntity.class,
                move("Tusk Charge", DASH, "tetsucabraattack3", 7, 18, 260, 0.58).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(2.0).fx(ROCK),
                move("Mud Spit", VOLLEY, "tetsucabraattack4", 7, 22, 230, 0.30).dmg(BeastDamage.Move.SHOT).n(4).a(1.1).b(8).flag().fx(MUD).hits(slow(3, 1)),
                move("Slam Quake", SHOCK, "tetsucabraattack2", 0, 7, 240, 0.54).dmg(BeastDamage.Move.WAVE).a(7*0.55).from(TARGET).fx(MUD),
                // GROID 0.267 (tools/tetsucabraremaster_anims.py, docs/beasts/TETSUCABRA.md): ADDITIONS beside the mod's own three (its attack, wild-assault and
                // mud-spit procedures run too); the leaps and slams are blended from its own leap and quake poses
                move("Tusk Gore", STRIKE, "tusk_gore", 0, 8, 80, 0.350).dmg(BeastDamage.Move.CHARGE).zones("tusks", "neck").a(1.2).arc(8, 50).front().turn(12).n(14).knock(0.6, 1.0).weight(16),
                move("Mud Slap", STRIKE, "mud_slap", 0, 8, 100, 0.324).dmg(BeastDamage.Move.CLAW).zones("right_arm", "left_arm").a(1.3).arc(8, 100).turn(8).n(10).knock(1.0, 0.4).weight(13),
                move("Hop L", HOP, "hop_l", 0, 9, 80, 0.25).a(1.0).n(-1).weight(6).then("Tusk Gore", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 80, 0.25).a(1.0).n(1).weight(6).then("Tusk Gore", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 100, 0.25).a(1.1).n(0).weight(5).then("Mud Barrage", 0.3),
                // signatures
                move("Mud Barrage", CUSTOM, "mud_barrage", 5, 24, 300, 0.324).front().turn(10).weight(10).run(com.groid.cinematics.added.m3h.TetsucabraMoves::barrage),
                move("Triple Hop Quake", CUSTOM, "triple_hop", 5, 22, 420, 0.216).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.TetsucabraMoves::tripleHop),
                move("Belly Flop Crash", CUSTOM, "belly_flop", 6, 22, 440, 0.406).front().turn(8).weight(7)
                        .start(com.groid.cinematics.added.m3h.TetsucabraMoves::bellyFlopStart).run(com.groid.cinematics.added.m3h.TetsucabraMoves::bellyFlopLand),
                move("Bog Geyser", CUSTOM, "bog_geyser", 3, 20, 400, 0.441).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.TetsucabraMoves::geysers));
        kit(UragaanEntity.class,
                move("Chin Quake", ERUPT, "uragaanattack1", 7, 18, 260, 0.53).dmg(BeastDamage.Move.SPIKE).a(15).n(7).b(2.4).fx(ROCK),
                move("Rock Bash", SHOCK, "uragaanattack4", 0, 8.5, 240, 0.60).dmg(BeastDamage.Move.WAVE).a(9*0.55).from(TARGET).fx(ROCK),
                move("Boulder Toss", VOLLEY, "uragaanattack3", 9, 24, 260, 0.59).dmg(BeastDamage.Move.SHOT).n(3).a(1.1).b(9).flag().from(MOUTH).fx(ROCK),
                // GROID 0.268 (tools/uragaanremaster_anims.py, docs/beasts/URAGAAN.md): ADDITIONS beside the mod's own three (its attack, wild-assault and boulder procedures run
                // too); a volcano brute's slow wind-ups and blows that arrive at once, its ground attacks volcanic
                move("Chin Smash", STRIKE, "chin_smash", 0, 9, 90, 0.364).dmg(BeastDamage.Move.SLAM).zones("chin", "neck").a(1.3).arc(9, 50).front().turn(10).n(14).knock(0.6, 0.6).weight(16),
                move("Tail Sweep", STRIKE, "tail_sweep", 0, 14, 140, 0.375).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.3).arc(14, 120).behind().n(8).knock(1.2, 0.5).shake(0.9F).weight(14),
                move("Hind Stomp", SHOCK, "hind_stomp", 0, 7, 150, 0.425).dmg(BeastDamage.Move.SLAM).a(5.0).from(BODY).trunk().weight(12).shake(1.0F),
                move("Hop L", HOP, "hop_l", 0, 10, 100, 0.25).a(0.9).n(-1).weight(5).then("Chin Smash", 0.4),
                move("Hop R", HOP, "hop_r", 0, 10, 100, 0.25).a(0.9).n(1).weight(5).then("Chin Smash", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 11, 120, 0.25).a(1.0).n(0).weight(5).then("Rock Salvo", 0.3),
                // signatures
                move("Magma Spine Line", CUSTOM, "magma_line", 4, 22, 400, 0.406).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.UragaanMoves::magmaLine),
                move("Tail Spike Fan", CUSTOM, "tail_fan", 3, 22, 360, 0.393).front().turn(8).weight(8).run(com.groid.cinematics.added.m3h.UragaanMoves::tailFan),
                move("Stomp Cascade", CUSTOM, "stomp_cascade", 3, 18, 440, 0.250).front().turn(8).weight(7).run(com.groid.cinematics.added.m3h.UragaanMoves::cascade),
                move("Rock Salvo", CUSTOM, "rock_salvo", 6, 24, 300, 0.300).front().turn(10).weight(9).run(com.groid.cinematics.added.m3h.UragaanMoves::salvo));
        kit(ZamtriosEntity.class,
                move("Slide Charge", DASH, "zamtriosattack1", 8, 18, 250, 0.60).dmg(BeastDamage.Move.CHARGE).a(1.1).n(14).b(2.0).fx(FROST).hits(slow(2, 1)),
                move("Ice Shard Barrage", VOLLEY, "zamtriosattack5", 8, 24, 220, 0.68).dmg(BeastDamage.Move.SHOT).n(6).a(1.5).b(18).fx(FROST).hits(freeze(2)),
                move("Freezing Breath", BREATH, "zamtriosattack2", 8.5, 20, 300, 0.50).dmg(BeastDamage.Move.BREATH).n(30).a(15).b(2.4).fx(FROST).hits(freeze(3)),
                move("Belly Crush", SHOCK, "zamtriosattack4", 0, 7, 200, 0.55).dmg(BeastDamage.Move.WAVE).a(6.5).n(7).from(BODY).fx(FROST).hits(freeze(2)).shake(1.0F),
                // GROID 0.269 (tools/zamtriosremaster_anims.py, docs/beasts/M3H_0269.md): ADDITIONS beside the mod's own; a heavy, slapping amphibian that
                // slides on its belly and puffs up into a ball of ice spikes
                move("Tail Whip", STRIKE, "tail_whip", 0, 11, 120, 0.417).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.2).arc(11, 120).behind().n(8).knock(1.4, 0.5).weight(14),
                move("Hip Check", STRIKE, "hip_check", 0, 7, 100, 0.388).dmg(BeastDamage.Move.WAVE).zones("body", "body_ice").a(1.0).arc(7, 180).trunk().n(6).knock(1.4, 0.5).weight(12),
                move("Rear Crash", SHOCK, "rear_crash", 0, 8, 200, 0.5).dmg(BeastDamage.Move.SLAM).a(5.5).from(TARGET).fx(FROST).front().hits(freeze(2)).weight(10).shake(1.1F),
                move("Hop L", HOP, "hop_l", 0, 9, 90, 0.25).a(0.9).n(-1).weight(5).then("Tail Whip", 0.4),
                move("Hop R", HOP, "hop_r", 0, 9, 90, 0.25).a(0.9).n(1).weight(5).then("Tail Whip", 0.4),
                move("Back Hop", HOP, "hop_back", 0, 10, 110, 0.25).a(1.0).n(0).weight(5).then("Ice Spike Line", 0.3),
                // signatures
                move("Ice Spike Line", CUSTOM, "ice_spike_line", 4, 22, 380, 0.5).front().turn(8).weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::iceSpikeLine),
                move("Puff-Up Shard Burst", CUSTOM, "puff_burst", 0, 9, 460, 0.667).weight(8).run(com.groid.cinematics.added.m3h.M3hNewMoves::shardBurst),
                move("Belly Slide", DASH, "slide_windup", 7, 22, 260, 0.6).dmg(BeastDamage.Move.CHARGE).a(1.2).n(16).b(2.4).fx(FROST).hits(freeze(2)).runClip("belly_slide").weight(9));
        // ---- Unnamed Monster: the whole moveset (the originals' random clock is off: BeastKit chooses and runs every move). Full clip names.
        // Close moves STRIKE with the beast's own zones plus an arc (so a head 12 blocks out cannot whiff on someone at its chest); a slam is marked on the
        // player's spot and lands there; a tail move needs the target beside or behind it; distance moves start where it would otherwise have to walk in.
        BeastKit.pace(AnjanathEntity.class, 20, 45);
        kit(AnjanathEntity.class,
                move("Bite", STRIKE, "animation.anjanath.hit", 0, 5.8, 130, 0.43).dmg(BeastDamage.Move.BITE).zones("head").a(0.6).arc(5.5, 50).front().turn(10).n(5).weight(16).shake(0.6F)
                        .knock(1.1, 0.35).hits(um(UmMobEffects.FIREBLIGHT, 20)).then("Fire Breath", 0.25),
                move("Tail Sweep", SPIN, "animation.anjanath.hit", 0, 7.5, 180, 0.30).dmg(BeastDamage.Move.TAIL).a(7.5).n(14).fx(FLAME).weight(14),
                move("Stomp", SHOCK, "animation.anjanath.hit", 0, 6, 100, 0.43).dmg(BeastDamage.Move.WAVE).a(6).n(7).from(BODY).fx(FLAME).weight(14).shake(1.0F),
                move("Fire Breath", BREATH, "animation.anjanath.hit3", 4.5, 15, 260, 0.30).dmg(BeastDamage.Move.BREATH).n(26).a(12).b(2.4).fx(FLAME).hits(um(UmMobEffects.FIREBLIGHT, 20)).weight(12),
                move("Lunge", DASH, "animation.anjanath.hit", 8.5, 20, 220, 0.30).dmg(BeastDamage.Move.CHARGE).a(1.1).n(10).b(2.4).fx(FLAME).hits(burn(3)),
                move("Fireball Spit", VOLLEY, "animation.anjanath.hit3", 8.5, 26, 240, 0.64).dmg(BeastDamage.Move.SHOT).n(3).a(1.3).b(10).fx(FLAME).hits(burn(4)),
                move("Scorching Roar", SHOCK, "animation.anjanath.roar", 0, 6, 320, 0.30).dmg(BeastDamage.Move.WAVE).a(10).n(8).from(BODY).fx(FLAME).hits(burn(3)).weight(8));
        BeastKit.pace(BarrothEntity.class, 25, 50);
        kit(BarrothEntity.class,
                move("Uppercut", STRIKE, "animation.barroth.hit5", 0, 4.6, 120, 0.53).dmg(BeastDamage.Move.BITE).zones("head").a(0.6).arc(4.4, 55).front().n(5).weight(16).shake(0.6F).knock(0.5, 1.0),
                move("Head Slam", SHOCK, "animation.barroth.hit1", 0, 7, 200, 0.31).dmg(BeastDamage.Move.SLAM).a(4.2).from(TARGET).fx(MUD).hits(um(UmMobEffects.MUDDY, 15)).front().weight(14),
                move("Tail Slam", STRIKE, "animation.barroth.hit2", 0, 6, 180, 0.57).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(5.8, 70).behind().n(8).weight(14).knock(2.0, 0.4).shake(0.7F),
                move("Persecution", DASH, "animation.barroth.hit3", 8, 26, 300, 0.25).dmg(BeastDamage.Move.CHARGE).a(0.85).n(26).b(2.4).fx(MUD).hits(um(UmMobEffects.WATERBLIGHT, 15)),
                move("Mud Fling", VOLLEY, "animation.barroth.hit4", 7, 22, 220, 0.52).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(9).flag().fx(MUD).hits(slow(3, 1)),
                move("Mud Wave", ERUPT, "animation.barroth.hit2", 7, 18, 270, 0.50).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(MUD),
                move("Body Press", SHOCK, "animation.barroth.hit1", 0, 6, 160, 0.31).dmg(BeastDamage.Move.WAVE).a(5.5).n(7).from(BODY).fx(MUD).hits(um(UmMobEffects.MUDDY, 10)).weight(10).shake(1.0F),
                // GROID 0.271 (tools/barroth_anims.py, docs/beasts/UM_0271.md): ADDITIONS beside the mod's own moves (which keep running); signatures are real props (UmNewMoves)
                move("Hip Check", STRIKE, "animation.barroth.hip_check", 0, 6, 110, 0.417).dmg(BeastDamage.Move.WAVE).zones("body", "hips").a(1.0).arc(6, 180).trunk().n(6).knock(1.4, 0.5).weight(10),
                move("Quake Stomp", SHOCK, "animation.barroth.stomp", 0, 6, 200, 0.45).dmg(BeastDamage.Move.SLAM).a(5).n(7).from(BODY).fx(MUD).weight(9).shake(1.0F),
                move("Hop L", HOP, "animation.barroth.hop_l", 0, 8, 90, 0.25).a(0.7).n(-1).weight(4).then("Hip Check", 0.4),
                move("Hop R", HOP, "animation.barroth.hop_r", 0, 8, 90, 0.25).a(0.7).n(1).weight(4).then("Hip Check", 0.4),
                move("Back Hop", HOP, "animation.barroth.hop_back", 0, 9, 110, 0.25).a(0.8).n(0).weight(4).then("Crown Plow", 0.3),
                move("Mud Shake", CUSTOM, "animation.barroth.mud_shake", 0, 8, 380, 0.467).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::mudShake),
                move("Crown Plow", DASH, "animation.barroth.plow_windup", 7, 24, 320, 0.571).dmg(BeastDamage.Move.CHARGE).a(0.85).n(22).b(2.4).fx(MUD).runClip("animation.barroth.charge_run").weight(9).run(com.groid.cinematics.added.unnamed.UmNewMoves::crownPlow));
        BeastKit.pace(JadeBarrothEntity.class, 22, 45);
        kit(JadeBarrothEntity.class,
                move("Uppercut", STRIKE, "animation.barroth.hit5", 0, 4.8, 120, 0.53).dmg(BeastDamage.Move.BITE).zones("head").a(0.6).arc(4.6, 55).front().n(5).weight(16).shake(0.6F).knock(0.5, 1.0).hits(um(UmMobEffects.SNOWMAN, 10)),
                move("Frost Slam", SHOCK, "animation.barroth.hit1", 0, 7.5, 200, 0.31).dmg(BeastDamage.Move.SLAM).a(4.6).from(TARGET).fx(SNOWROCK).hits(freeze(2)).front().weight(14),
                move("Tail Slam", STRIKE, "animation.barroth.hit2", 0, 6.5, 180, 0.57).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(6.2, 70).behind().n(8).weight(14).knock(2.0, 0.4).shake(0.7F),
                move("Persecution", DASH, "animation.barroth.hit3", 8, 26, 300, 0.25).dmg(BeastDamage.Move.CHARGE).a(0.9).n(26).b(2.5).fx(SNOWROCK).hits(um(UmMobEffects.ICEBLIGHT, 15)),
                move("Snowball Fling", VOLLEY, "animation.barroth.hit4", 7, 22, 220, 0.52).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(9).flag().fx(SNOWROCK).hits(freeze(3)),
                move("Ice Wave", ERUPT, "animation.barroth.hit2", 7, 18, 270, 0.50).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(SNOWROCK).hits(freeze(2)),
                move("Body Press", SHOCK, "animation.barroth.hit1", 0, 6.5, 160, 0.31).dmg(BeastDamage.Move.WAVE).a(5.8).n(7).from(BODY).fx(SNOWROCK).hits(freeze(2)).weight(10).shake(1.0F),
                // GROID 0.271 (tools/barroth_anims.py, docs/beasts/UM_0271.md): ADDITIONS beside the mod's own moves (which keep running); signatures are real props (UmNewMoves)
                move("Hip Check", STRIKE, "animation.barroth.hip_check", 0, 6, 110, 0.417).dmg(BeastDamage.Move.WAVE).zones("body", "hips").a(1.0).arc(6, 180).trunk().n(6).knock(1.4, 0.5).weight(10),
                move("Quake Stomp", SHOCK, "animation.barroth.stomp", 0, 6, 200, 0.45).dmg(BeastDamage.Move.SLAM).a(5).n(7).from(BODY).fx(SNOWROCK).weight(9).shake(1.0F),
                move("Hop L", HOP, "animation.barroth.hop_l", 0, 8, 90, 0.25).a(0.7).n(-1).weight(4).then("Hip Check", 0.4),
                move("Hop R", HOP, "animation.barroth.hop_r", 0, 8, 90, 0.25).a(0.7).n(1).weight(4).then("Hip Check", 0.4),
                move("Back Hop", HOP, "animation.barroth.hop_back", 0, 9, 110, 0.25).a(0.8).n(0).weight(4).then("Crown Plow", 0.3),
                move("Frost Shake", CUSTOM, "animation.barroth.mud_shake", 0, 8, 380, 0.467).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::mudShake),
                move("Crown Plow", DASH, "animation.barroth.plow_windup", 7, 24, 320, 0.571).dmg(BeastDamage.Move.CHARGE).a(0.85).n(22).b(2.4).fx(SNOWROCK).runClip("animation.barroth.charge_run").weight(9).run(com.groid.cinematics.added.unnamed.UmNewMoves::crownPlow));
        BeastKit.pace(GreatGirrosEntity.class, 8, 22);
        kit(GreatGirrosEntity.class,
                move("Bite", STRIKE, "animation.great_girros.hit1", 0, 5, 80, 0.55).dmg(BeastDamage.Move.BITE).zones("head").a(0.6).arc(4.2, 55).front().turn(12).n(5).weight(16).hits(um(UmMobEffects.PARALYSIS, 4)).then("Bite", 0.3),
                move("Fang Rush", DASH, "animation.great_girros.hit1", 6, 16, 200, 0.40).dmg(BeastDamage.Move.CHARGE).a(1.15).n(11).b(1.5).fx(VENOM).hits(poison(4)),
                move("Venom Lob", VOLLEY, "animation.great_girros.hit2", 6, 20, 190, 0.40).dmg(BeastDamage.Move.SHOT).n(3).a(1.2).b(10).flag().fx(VENOM).hits(poison(5)),
                move("Rampage", DASH, "animation.great_girros.hit3", 9, 32, 340, 0.10).dmg(BeastDamage.Move.CHARGE).a(0.8).n(34).b(1.9).fx(VENOM).hits(um(UmMobEffects.PARALYSIS, 3)).weight(8),
                move("Tail Whirl", SPIN, "animation.great_girros.hit2", 0, 6.5, 150, 0.40).dmg(BeastDamage.Move.TAIL).a(6).n(12).fx(VENOM).hits(poison(3)).weight(10),
                move("Call the Pack", CUSTOM, "animation.great_girros.roar", 0, 30, 800, 0.35).weight(4).run(summonGirros()),
                // GROID 0.271 (tools/great_girros_anims.py, docs/beasts/UM_0271.md): ADDITIONS beside the mod's own moves (which keep running); signatures are real props (UmNewMoves)
                move("Lunge Bite", STRIKE, "animation.great_girros.lunge_bite", 0, 7, 90, 0.367).dmg(BeastDamage.Move.BITE).zones("head").a(0.8).arc(7, 45).front().turn(14).n(5).hits(um(UmMobEffects.PARALYSIS, 3)).weight(14),
                move("Tail Sweep", STRIKE, "animation.great_girros.tail_sweep", 0, 6.5, 120, 0.425).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.9).arc(6.5, 140).n(8).knock(1.4, 0.4).weight(10),
                move("Hop L", HOP, "animation.great_girros.hop_l", 0, 8, 90, 0.25).a(0.9).n(-1).weight(4).then("Lunge Bite", 0.4),
                move("Hop R", HOP, "animation.great_girros.hop_r", 0, 8, 90, 0.25).a(0.9).n(1).weight(4).then("Lunge Bite", 0.4),
                move("Back Hop", HOP, "animation.great_girros.hop_back", 0, 9, 110, 0.25).a(1.0).n(0).weight(4).then("Venom Volley", 0.3),
                move("Venom Volley", CUSTOM, "animation.great_girros.venom_volley", 5, 18, 380, 0.333).front().turn(10).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::girrosVolley),
                move("Ambush Leap", LEAP, "animation.great_girros.ambush_leap", 7, 18, 300, 0.208).air(0.208, 0.396).dmg(BeastDamage.Move.POUNCE).b(3.5).fx(VENOM).hits(um(UmMobEffects.PARALYSIS, 4)).knock(0.4, 0.3).weight(10).run(com.groid.cinematics.added.unnamed.UmNewMoves::girrosLand));
        BeastKit.pace(GreatJagrasEntity.class, 18, 36);
        kit(GreatJagrasEntity.class,
                move("Hand Swipe", STRIKE, "animation.great_jagras.hit2", 0, 5.2, 110, 0.50).dmg(BeastDamage.Move.CLAW).zones("front").a(0.7).arc(4.8, 60).front().n(5).weight(16).knock(1.2, 0.35),
                move("Belly Slam", SHOCK, "animation.great_jagras.hit1", 0, 5.5, 220, 0.29).dmg(BeastDamage.Move.SLAM).a(5.2).from(BODY).fx(CLOUD).weight(10),
                move("Tail Slam", STRIKE, "animation.great_jagras.hit3", 0, 7.5, 170, 0.50).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(7, 70).behind().n(8).weight(14).knock(1.8, 0.4).shake(0.7F),
                move("Belly Charge", DASH, "animation.great_jagras.hit1", 7, 17, 250, 0.29).dmg(BeastDamage.Move.CHARGE).a(0.9).n(14).b(2.4).fx(CLOUD),
                move("Gunk Spit", VOLLEY, "animation.great_jagras.hit2", 7, 20, 210, 0.50).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(14).flag().fx(MUD).hits(weak(4)),
                // GROID 0.271 (tools/great_jagras_anims.py, docs/beasts/UM_0271.md): ADDITIONS beside the mod's own moves (which keep running); signatures are real props (UmNewMoves)
                move("Lunge Bite", STRIKE, "animation.great_jagras.lunge_bite", 0, 6, 100, 0.388).dmg(BeastDamage.Move.BITE).zones("head").a(0.8).arc(6, 50).front().turn(12).n(6).knock(0.6, 0.4).weight(14),
                move("Hip Check", STRIKE, "animation.great_jagras.hip_check", 0, 5.5, 100, 0.4).dmg(BeastDamage.Move.WAVE).zones("belly", "hips").a(1.0).arc(5.5, 180).trunk().n(6).knock(1.3, 0.4).weight(10),
                move("Hop L", HOP, "animation.great_jagras.hop_l", 0, 8, 90, 0.25).a(0.8).n(-1).weight(4).then("Lunge Bite", 0.4),
                move("Hop R", HOP, "animation.great_jagras.hop_r", 0, 8, 90, 0.25).a(0.8).n(1).weight(4).then("Lunge Bite", 0.4),
                move("Back Hop", HOP, "animation.great_jagras.hop_back", 0, 9, 110, 0.25).a(0.9).n(0).weight(4).then("Gorge Spit", 0.3),
                move("Belly Quake", CUSTOM, "animation.great_jagras.belly_quake", 0, 8, 420, 0.484).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::jagrasQuake),
                move("Gorge Spit", CUSTOM, "animation.great_jagras.gorge_spit", 5, 20, 360, 0.482).front().turn(10).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::jagrasSpit));
        BeastKit.pace(JyuratodusEntity.class, 20, 40);
        kit(JyuratodusEntity.class,
                move("Mud Bite", STRIKE, "animation.jyuratodus.hit2", 0, 5.4, 120, 0.42).dmg(BeastDamage.Move.BITE).zones("head").a(0.6).arc(4.9, 55).front().n(18).weight(16).knock(0.9, 0.3).then("Mud Bite", 0.25),
                move("Tail Slam", STRIKE, "animation.jyuratodus.hit1", 0, 7, 170, 0.25).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(6.5, 70).behind().n(8).weight(14).knock(2.0, 0.4).shake(0.7F),
                move("Mud Splash", SHOCK, "animation.jyuratodus.hit3", 0, 6, 230, 0.35).dmg(BeastDamage.Move.WAVE).a(6).n(7).from(BODY).fx(MUD).hits(um(UmMobEffects.MUDDY, 15)).weight(10),
                move("Mud Ball Barrage", VOLLEY, "animation.jyuratodus.mud_hit1", 7, 24, 230, 0.21).dmg(BeastDamage.Move.SHOT).n(5).a(1.15).b(18).flag().fx(MUD).hits(slow(3, 1)),
                move("Mud Wave Line", ERUPT, "animation.jyuratodus.mud_hit2", 7, 18, 270, 0.45).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(MUD),
                move("Mud Dive", DASH, "animation.jyuratodus.hit2", 8, 17, 260, 0.54).dmg(BeastDamage.Move.CHARGE).a(1.0).n(13).b(2.0).fx(MUD).hits(slow(2, 1)),
                // GROID 0.271 (tools/jyuratodus_anims.py, docs/beasts/UM_0271.md): ADDITIONS beside the mod's own moves (which keep running); signatures are real props (UmNewMoves)
                move("Hip Check", STRIKE, "animation.jyuratodus.hip_check", 0, 6, 110, 0.417).dmg(BeastDamage.Move.WAVE).zones("mud_body").a(1.0).arc(6, 180).trunk().n(6).knock(1.4, 0.5).weight(10),
                move("Belly Flop", SHOCK, "animation.jyuratodus.belly_flop", 0, 7, 220, 0.442).dmg(BeastDamage.Move.SLAM).a(5.5).from(TARGET).front().fx(MUD).hits(um(UmMobEffects.MUDDY, 10)).weight(9).shake(1.1F),
                move("Hop L", HOP, "animation.jyuratodus.hop_l", 0, 8, 90, 0.25).a(0.7).n(-1).weight(4).then("Hip Check", 0.4),
                move("Hop R", HOP, "animation.jyuratodus.hop_r", 0, 8, 90, 0.25).a(0.7).n(1).weight(4).then("Hip Check", 0.4),
                move("Back Hop", HOP, "animation.jyuratodus.hop_back", 0, 9, 110, 0.25).a(0.8).n(0).weight(4).then("Geyser Field", 0.3),
                move("Geyser Field", CUSTOM, "animation.jyuratodus.geyser_field", 4, 20, 400, 0.3125).weight(8).run(com.groid.cinematics.added.unnamed.UmNewMoves::geyserField),
                move("Mud Burrow", CUSTOM, "animation.jyuratodus.mud_dive", 6, 22, 420, 0.278).weight(7).run(com.groid.cinematics.added.unnamed.UmNewMoves::mudDive));
        BeastKit.pace(RathalosEntity.class, 18, 40);
        kit(RathalosEntity.class,
                move("Claw Rake", STRIKE, "animation.rathalos.hit1", 0, 5.8, 110, 0.38).dmg(BeastDamage.Move.CLAW).zones("leg", "wing").a(0.8).arc(5.5, 60).front().n(6).weight(16).knock(1.2, 0.4).hits(um(UmMobEffects.FIREBLIGHT, 8)),
                move("Tail Flip", STRIKE, "animation.rathalos.hit1", 0, 8, 190, 0.28).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(7.5, 70).behind().n(8).weight(14).knock(1.6, 0.5).hits(v -> v.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 0))),
                move("Fireball", VOLLEY, "animation.rathalos.hit2", 6, 30, 130, 0.41).dmg(BeastDamage.Move.SHOT).n(2).a(1.25).b(8).fx(FLAME).hits(burn(5)).weight(12),
                move("Fire Breath", BREATH, "animation.rathalos.hit2", 7, 24, 270, 0.41).dmg(BeastDamage.Move.BREATH).n(32).a(18).b(2.6).fx(FLAME).hits(burn(4)).weight(12),
                move("Meteor Rain", RAIN, "animation.rathalos.hit4", 5, 26, 340, 0.48).dmg(BeastDamage.Move.STRIKE).n(6).a(7).b(2.8).fx(FLAME).hits(burn(4)),
                move("Wingbeat Gale", SHOCK, "animation.rathalos.hit3", 0, 6, 250, 0.34).dmg(BeastDamage.Move.WAVE).a(11).n(7).from(BODY).fx(CLOUD).weight(8),
                move("Dive Charge", DASH, "animation.rathalos.hit4", 9, 28, 280, 0.30).dmg(BeastDamage.Move.CHARGE).a(1.0).n(20).b(2.4).fx(FLAME).hits(um(UmMobEffects.FIREBLIGHT, 12)));
        // GROID 0.256 (tools/zinogre_anims.py, docs/beasts/ZINOGRE.md): its own clips on the re-rigged model, one move per idea, every blow its body or
        // a real thing (the ground's blocks, the game's bolts: ZinogreMoves); the ultras only when supercharged or enraged (ZinogreTheme.allows)
        BeastKit.pace(ZinogreEntity.class, 8, 22);
        kit(ZinogreEntity.class, zinogre(SPARK, um(UmMobEffects.THUNDERBLIGHT, 15), "Static Leap", "Thunder Orbs"));
        BeastKit.pace(StygianZinogreEntity.class, 6, 18);
        kit(StygianZinogreEntity.class, zinogre(SOUL, um(UmMobEffects.DRAGONBLIGHT, 15), "Wraith Leap", "Soul Orbs"));
        // ---- 0.199: everyone's close fighting (brawl), 13-15 moves more each
        BeastKit.pace(ArzurosEntity.class, 24, 60);
        BeastKit.pace(BariothEntity.class, 16, 50);
        BeastKit.pace(BasariosEntity.class, 14, 40);   // GROID 0.262: it presses (owner: not aggressive enough)
        BeastKit.pace(NargacugaEntity.class, 16, 50);
        BeastKit.pace(PlesiothEntity.class, 30, 70);
        BeastKit.pace(RhenokaikaEntity.class, 24, 60);
        BeastKit.pace(TetsucabraEntity.class, 10, 30);   // GROID 0.267: it presses
        BeastKit.pace(UragaanEntity.class, 12, 36);   // GROID 0.268: it presses
        BeastKit.pace(ZamtriosEntity.class, 24, 60);
        BeastKit.pace(BlangongaEntity.class, 8, 26);   // GROID 0.265: it never stops pressing (owner: more aggressive)
        BeastKit.pace(KhezuEntity.class, 24, 60);
        BeastKit.pace(DeepSeaSomnacanthEntity.class, 30, 70);
        BeastKit.extend(NargacugaEntity.class, brawl(NargacugaEntity.class, null, false, true, ParticleTypes.LARGE_SMOKE));
        BeastKit.extend(PlesiothEntity.class, brawl(PlesiothEntity.class, null, true, true, WATER));
        // GROID 0.269 (tools/m3h_extras_anims.py, docs/beasts/M3H_0269.md): signatures for the beasts that keep the mod's own locomotion, and the boars
        BeastKit.extend(PlesiothEntity.class, List.of(
                move("Geyser Burst", CUSTOM, "geyser_burst", 4, 22, 400, 0.469).front().turn(8).weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::geysers),
                move("Riptide Spin", SPIN, "riptide_spin", 0, 12, 220, 0.417).dmg(BeastDamage.Move.TAIL).a(12).n(14).fx(WATER).weight(10),
                move("Hip Surge", CUSTOM, "hip_surge", 0, 12, 260, 0.389).trunk().weight(8).run(com.groid.cinematics.added.m3h.M3hNewMoves::surge)));
        BeastKit.extend(DeepSeaSomnacanthEntity.class, List.of(
                move("Dream Bubbles", CUSTOM, "dream_bubbles", 5, 22, 400, 0.333).front().turn(8).weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::bubbles),
                move("Abyss Tail Slam", CUSTOM, "abyss_tail", 0, 10, 300, 0.423).behind().weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::tailRing)));
        kit(BulldromeEntity.class,
                move("Tusk Toss", STRIKE, "tusk_toss", 0, 6, 80, 0.393).dmg(BeastDamage.Move.CHARGE).zones("head").a(1.1).arc(6, 50).front().turn(12).n(10).knock(0.4, 1.0).weight(16),
                move("Back Kick", STRIKE, "back_kick", 0, 6, 100, 0.429).dmg(BeastDamage.Move.CLAW).zones("hind_legs").a(1.0).arc(6, 80).behind().n(6).knock(1.4, 0.5).weight(10),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 100, 0.393).dmg(BeastDamage.Move.WAVE).zones("body").a(1.0).arc(5, 180).trunk().n(6).knock(1.2, 0.4).weight(10),
                move("Hop L", HOP, "hop_l", 0, 7, 90, 0.3).a(0.8).n(-1).weight(5).then("Tusk Toss", 0.4),
                move("Hop R", HOP, "hop_r", 0, 7, 90, 0.3).a(0.8).n(1).weight(5).then("Tusk Toss", 0.4),
                move("Boar Charge", DASH, "charge_windup", 6, 24, 200, 0.75).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(2.2).fx(ROCK).knock(0.5, 0.9).runClip("charge_run").weight(12),
                move("Root and Fling", CUSTOM, "root_fling", 5, 20, 300, 0.591).front().turn(10).weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::rootFling),
                move("Stampede Call", CUSTOM, "bellow", 0, 30, 900, 0.269).weight(5).run(com.groid.cinematics.added.m3h.M3hNewMoves::stampede));
        kit(BullfangoEntity.class,
                move("Tusk Toss", STRIKE, "tusk_toss", 0, 4, 80, 0.393).dmg(BeastDamage.Move.CHARGE).zones("head").a(1.0).arc(4, 50).front().turn(12).n(8).knock(0.3, 0.8).weight(16),
                move("Back Kick", STRIKE, "back_kick", 0, 4, 100, 0.429).dmg(BeastDamage.Move.CLAW).a(0.9).arc(4, 80).behind().n(4).knock(1.0, 0.4).weight(8),
                move("Boar Charge", DASH, "charge_windup", 5, 20, 160, 0.75).dmg(BeastDamage.Move.CHARGE).a(0.9).n(12).b(2.0).knock(0.4, 0.7).runClip("charge_run").weight(14),
                move("Root and Fling", CUSTOM, "root_fling", 4, 14, 300, 0.591).front().turn(10).weight(6).run(com.groid.cinematics.added.m3h.M3hNewMoves::rootFling));
        kit(PopoEntity.class,
                move("Tusk Sweep", STRIKE, "tusk_sweep", 0, 6, 90, 0.406).dmg(BeastDamage.Move.CHARGE).a(1.0).arc(6, 120).front().turn(10).n(8).knock(1.2, 0.5).weight(14),
                move("Snow Trample", CUSTOM, "snow_trample", 0, 7, 260, 0.5).front().weight(9).run(com.groid.cinematics.added.m3h.M3hNewMoves::trample));
        // GROID 0.269: Rhenokaika and Zamtrios fight with their own close moves (above): the generic brawl clips are gone from their files
        BeastKit.extend(DeepSeaSomnacanthEntity.class, brawl(DeepSeaSomnacanthEntity.class, null, false, true, WATER));
        // GROID 0.271: Barroth, Jade Barroth, Great Girros, Great Jagras and Jyuratodus fight with their own additions (above): the generic brawl clips are gone
        BeastKit.extend(AnjanathEntity.class, brawl(AnjanathEntity.class, "anjanath", true, true, FLAME));
        BeastKit.extend(RathalosEntity.class, brawl(RathalosEntity.class, "rathalos", false, true, FLAME));
        mhef();
    }

    /**
     * The gem-fed beasts from MHEF and Dinosauria (added/mhef): every move is one of the model's own hand-made clips (impact fractions measured from the
     * clips' keyframes: the fastest swing of the bones, by hand where a clip starts from a snap). No generated attack clips: only their reactions and
     * ways of moving are generated ({@code tools/gen_beast_anims.py}, {@code only}). Distances are blocks at the renderer's scale (the kit scales them).
     * <pre>
     *               close                                             mid / range                          its own
     * Anjanath      bites L/R, headbutts L/R, hip check, kicks,       fire breath, ember sneeze line,      sails up when enraged, scorching
     *               tail swipes L/R, tail sweep                       body slam (leap)                      roar, nose blast
     * Rathalos      bites L/R, tail spin into a second spin            fireball, the charge, roar           flight: air fireballs, blaze sweep,
     *                                                                                                       back-wing shot, talon dive (poison)
     * Torvosaurus   bite into jaw grab, claw clutch, tail swing,     the charge, smoke spit (darkness)     jaw grab: held and shaken, flung
     *               stomp
     * </pre>
     */
    private static void mhef() {
        Class<?> anj = com.groid.cinematics.added.mhef.MhefAnjanath.class, rath = com.groid.cinematics.added.mhef.MhefRathalos.class,
                torvo = com.groid.cinematics.added.mhef.DinoTorvosaurus.class;
        Consumer<LivingEntity> blight = um(UmMobEffects.FIREBLIGHT, 15);
        kit(anj,
                move("Bite R", STRIKE, "right_bite", 0, 7, 90, 0.42).dmg(BeastDamage.Move.BITE).zones("head").a(0.7).arc(6.5, 50).front().turn(10).n(5).weight(16).shake(0.5F).then("Bite L", 0.45),
                move("Bite L", STRIKE, "left_bite", 0, 7, 90, 0.42).dmg(BeastDamage.Move.BITE).zones("head").a(0.7).arc(6.5, 50).front().turn(10).n(5).weight(16).shake(0.5F).then("Headbutt R", 0.3),
                move("Headbutt L", STRIKE, "headbutt_left", 0, 7.5, 140, 0.27).dmg(BeastDamage.Move.CHARGE).zones("head", "neck").a(0.8).b(0.6).arc(7, 45).front().n(5).weight(10).knock(1.6, 0.55),
                move("Headbutt R", STRIKE, "headbutt_right", 0, 7.5, 140, 0.27).dmg(BeastDamage.Move.CHARGE).zones("head", "neck").a(0.8).b(0.6).arc(7, 45).front().n(5).weight(10).knock(1.6, 0.55),
                // GROID 0.253: a player under its feet is stamped on (its own clip: it looks straight down between its legs and stamps)
                move("Stomp", SHOCK, "stomp", 0, 3.5, 60, 0.47).dmg(BeastDamage.Move.WAVE).a(4.5).n(5).from(BODY).fx(FLAME).knock(1.4, 0.6).weight(30).shake(0.8F),
                // GROID 0.254, round 4 (owner: "a true fire beast", 10+ moves that are not filler): every one a blow of its body or a thing of real blocks
                move("Twin Fang Rush", STRIKE, "twin_fang_rush", 0, 8, 120, 0.25).dmg(BeastDamage.Move.BITE).zones("head").a(0.9).arc(6.5, 55).front().turn(12).n(9).weight(18).shake(0.5F).run(com.groid.cinematics.added.mhef.AnjanathMoves::rush),
                move("Side Swipe L", STRIKE, "side_swipe_l", 0, 8, 100, 0.40).dmg(BeastDamage.Move.SLAM).zones("head", "neck").a(1.2).arc(9, 110).n(4).knock(2.0, 0.6).weight(14).shake(0.6F),
                move("Side Swipe R", STRIKE, "side_swipe_r", 0, 8, 100, 0.40).dmg(BeastDamage.Move.SLAM).zones("head", "neck").a(1.2).arc(9, 110).n(4).knock(2.0, 0.6).weight(14).shake(0.6F),
                move("Spin Kick", STRIKE, "spin_kick", 0, 10, 140, 0.318).dmg(BeastDamage.Move.TAIL).zones("tail", "left_leg", "right_leg").a(1.0).arc(10, 120).behind().n(7).knock(1.8, 0.5).weight(14),
                move("Quake Stomp", SHOCK, "quake_stomp", 0, 9, 200, 0.45).dmg(BeastDamage.Move.SLAM).a(7).n(7).from(BODY).knock(1.4, 0.9).weight(14).shake(1.4F).run(com.groid.cinematics.added.mhef.AnjanathMoves::quake),
                move("Ground Plow", STRIKE, "ground_plow", 4, 16, 220, 0.30).dmg(BeastDamage.Move.CHARGE).zones("head").a(1.0).arc(5, 40).front().turn(10).n(3).weight(11).run(com.groid.cinematics.added.mhef.AnjanathMoves::plow),
                move("Magma Pillars", CUSTOM, "magma_pillars", 5, 22, 240, 0.45).front().turn(10).weight(13).run(com.groid.cinematics.added.mhef.AnjanathMoves::magmaLine),
                move("Inferno Ring", SHOCK, "inferno_ring", 0, 12, 500, 0.50).dmg(BeastDamage.Move.SLAM).a(5).n(6).from(BODY).knock(1.6, 0.8).weight(12).shake(1.5F).when(BeastParts::enraged).run(com.groid.cinematics.added.mhef.AnjanathMoves::infernoRing),
                move("Rampage", DASH, "rampage", 8, 24, 260, 0.64).dmg(BeastDamage.Move.CHARGE).a(0.9).n(22).b(2.6).fx(FLAME).runClip("rampage_run").weight(12).then("Stomp", 0.8),
                move("Pounce", LEAP, "pounce", 6, 18, 220, 0.45).dmg(BeastDamage.Move.POUNCE).b(2.6).fx(FLAME).hits(v -> v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN, 40, 5))).weight(10).then("Pin Bite", 1.0),
                move("Grapple Drag", STRIKE, "grapple_drag", 0, 7, 260, 0.30).dmg(BeastDamage.Move.BITE).zones("head").a(0.9).arc(6, 40).front().turn(10).b(0.8).n(3).weight(10).run(com.groid.cinematics.added.mhef.AnjanathMoves::grapple),
                move("Burning Tail Slam", STRIKE, "burning_tail_slam", 0, 11, 200, 0.333).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.2).arc(11, 120).n(8).fx(FLAME).hits(burn(4)).weight(12).shake(0.9F).run(m -> com.groid.cinematics.added.mhef.AnjanathMoves.tailPillars(m, 7)),
                move("Ember Volley", CUSTOM, "ember_volley", 7, 28, 180, 0.45).front().turn(10).weight(12).run(com.groid.cinematics.added.mhef.AnjanathMoves::volley),
                move("Sail Flare", SHOCK, "sail_flare", 0, 9, 600, 0.50).dmg(BeastDamage.Move.WAVE).a(7).n(8).from(BODY).fx(FLAME).hits(burn(5)).knock(2.6, 0.8).weight(14).shake(1.5F).when(BeastParts::enraged).run(com.groid.cinematics.added.mhef.AnjanathMoves::flare),
                move("Hip Check", STRIKE, "hip_check", 0, 4.5, 100, 0.46).dmg(BeastDamage.Move.WAVE).zones("body", "hips").a(1.0).arc(4.0, 180).trunk().n(4).weight(12).knock(1.4, 0.5).then("Tail Swipe L", 0.35),
                move("Back Kick L", STRIKE, "left_back_kick", 0, 9, 100, 0.33).dmg(BeastDamage.Move.CLAW).zones("left_leg").a(0.8).arc(9, 80).behind().n(4).weight(12).knock(1.6, 0.5),
                move("Back Kick R", STRIKE, "right_back_kick", 0, 9, 100, 0.34).dmg(BeastDamage.Move.CLAW).zones("right_leg").a(0.8).arc(9, 80).behind().n(4).weight(12).knock(1.6, 0.5),
                move("Tail Swipe L", STRIKE, "left_tail_swipe", 0, 10, 90, 0.54).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.0).arc(10, 115).behind().n(6).weight(14).knock(1.7, 0.45),
                move("Tail Swipe R", STRIKE, "right_tail_swipe", 0, 10, 90, 0.56).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.0).arc(10, 115).behind().n(6).weight(14).knock(1.7, 0.45),
                move("Tail Sweep", SPIN, "tail_sweep", 0, 10, 200, 0.62).dmg(BeastDamage.Move.TAIL).a(10).n(14).fx(FLAME).weight(10),
                move("Body Slam", LEAP, "jump_attack", 8, 22, 260, 0.45).dmg(BeastDamage.Move.POUNCE).b(2.6).fx(FLAME).weight(10),
                // GROID 0.254 (owner: no particle-only attacks): its fire moves are blows of its own body, burning. The Searing Sweep drags its open
                // jaws along the ground from its left to its right (the head and neck zones strike for the whole 16-tick sweep, a flame trail behind them)
                move("Searing Sweep", STRIKE, "fire", 0, 9, 260, 0.42).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(1.4).arc(8.5, 75).front().turn(6).n(16).fx(FLAME).hits(blight).weight(12).shake(0.4F),
                move("Ember Sneeze", STRIKE, "sneeze", 0, 7.5, 200, 0.30).dmg(BeastDamage.Move.BITE).zones("head").a(1.0).arc(7, 40).front().n(3).fx(FLAME).hits(burn(4)).weight(9).knock(1.2, 0.4),
                move("Nose Ram", STRIKE, "slime_sneeze", 0, 8, 200, 0.80).dmg(BeastDamage.Move.CHARGE).zones("head").a(1.0).arc(8, 35).front().b(0.8).n(4).fx(FLAME).hits(burn(5)).weight(9).knock(2.2, 0.6).shake(0.7F),
                // its arms: a rake into a bite, a pin and thrash
                move("Claw Rake", STRIKE, "claw_rake", 0, 5.5, 90, 0.40).dmg(BeastDamage.Move.CLAW).zones("left_arm", "right_arm", "head").a(0.9).arc(5, 60).front().turn(8).n(6).weight(16).knock(1.0, 0.3).then("Bite R", 0.4),
                move("Pin Bite", STRIKE, "pin_bite", 0, 6.5, 180, 0.33).dmg(BeastDamage.Move.BITE).zones("head", "left_arm", "right_arm").a(0.9).arc(6, 45).front().turn(8).b(0.8).n(14).weight(12).knock(0.6, 0.2).shake(0.5F),
                // whoever hugs its legs: stamped on, both feet, trampled, crushed under its belly
                move("Stomp L", SHOCK, "stomp_l", 0, 3.5, 60, 0.47).dmg(BeastDamage.Move.WAVE).a(4.5).n(5).from(BODY).fx(FLAME).knock(1.4, 0.6).weight(30).shake(0.8F),
                move("Double Stomp", STRIKE, "double_stomp", 0, 4.5, 90, 0.36).dmg(BeastDamage.Move.SLAM).zones("left_leg", "right_leg").a(1.3).arc(4.5, 180).trunk().n(7).fx(FLAME).knock(1.2, 0.5).weight(24).shake(0.7F),
                move("Trample", STRIKE, "trample", 0, 4, 140, 0.27).dmg(BeastDamage.Move.SLAM).zones("left_leg", "right_leg").a(1.3).arc(4, 180).trunk().n(12).knock(1.0, 0.4).weight(20).shake(0.5F),
                move("Belly Drop", SHOCK, "belly_drop", 0, 4, 180, 0.42).dmg(BeastDamage.Move.SLAM).a(5.5).n(6).from(BODY).knock(1.6, 0.7).weight(16).shake(1.2F),
                move("Scorching Roar", SHOCK, "enraged_roar", 0, 6, 400, 0.34).dmg(BeastDamage.Move.WAVE).a(10).n(8).from(BODY).fx(FLAME).hits(burn(3)).weight(6).shake(1.0F),
                move("Roar", SHOCK, "roar", 0, 8, 500, 0.51).dmg(BeastDamage.Move.ROAR).a(12).n(6).from(BODY).fx(CLOUD).knock(2.0, 0.4).weight(4));
        BeastKit.pace(anj, 20, 50);
        // GROID 0.258: its own set (tools/rathalos_anims.py, docs/beasts/RATHALOS.md): every move a blow of its body or a real thing (burning lumps of
        // magma for fire, the ground thrown up by its landings); the wings in every move. In front: Bite, Charging Bite, Wing Rake, Fireball, Fire
        // Breath; flanks: Hip Check, Tail Spin; behind: Tail Lash; under it: Stomp, Wing Slam; far: Talon Pounce, Charge, Backstep Fireball, Gale;
        // its signature: Flame Backflip; enraged: Sky Dive, Inferno Breath, Crown Inferno.
        kit(rath,
                move("Bite", STRIKE, "bite_left", 0, 7, 90, 0.413).dmg(BeastDamage.Move.BITE).zones("head").a(0.8).arc(6.5, 50).front().turn(10).n(5).weight(16).shake(0.4F).then("Charging Bite", 0.3),
                move("Charging Bite", STRIKE, "bite_right", 0, 12, 160, 0.229).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(0.9).arc(7, 50).front().turn(14).n(13).weight(12).run(com.groid.cinematics.added.mhef.RathalosMoves::rush),
                move("Wing Rake", STRIKE, "wing_rake", 0, 9, 110, 0.412).dmg(BeastDamage.Move.CLAW).zones("left_wing").a(1.2).arc(8, 110).n(6).knock(1.6, 0.5).weight(14).then("Bite", 0.3),
                move("Hip Check", STRIKE, "hip_check", 0, 5, 100, 0.40).dmg(BeastDamage.Move.SLAM).zones("body", "right_leg", "left_leg", "right_wing").a(1.2).arc(5, 180).trunk().n(4).knock(1.8, 0.4).weight(12).then("Tail Lash", 0.35),
                move("Tail Spin", SPIN, "tailspin_first", 0, 10.8, 160, 0.425).dmg(BeastDamage.Move.TAIL).a(10.8).n(12).fx(FLAME).hits(poison(5)).weight(16).then("Tail Spin II", 0.55),
                move("Tail Spin II", SPIN, "tailspin_first2", 0, 10.8, 160, 0.425).dmg(BeastDamage.Move.TAIL).a(10.8).n(12).fx(FLAME).hits(poison(5)).weight(1),
                move("Tail Lash", STRIKE, "tail_whip", 0, 11, 100, 0.444).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.2).arc(11, 120).behind().n(7).hits(poison(5)).knock(1.7, 0.45).weight(18).then("Tail Spin", 0.35),
                move("Tail Slam", STRIKE, "tail_slam", 0, 11, 140, 0.50).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.4).arc(10, 140).n(6).hits(poison(6)).knock(1.0, 0.9).shake(1.1F).weight(16).run(com.groid.cinematics.added.mhef.RathalosMoves::tailSlam),
                move("Stomp", SHOCK, "stomp", 0, 4, 70, 0.469).dmg(BeastDamage.Move.WAVE).a(4.5).n(5).from(BODY).trunk().knock(1.4, 0.6).hits(poison(3)).weight(30).shake(0.8F),
                move("Wing Slam", SHOCK, "wing_slam", 0, 7, 180, 0.50).dmg(BeastDamage.Move.SLAM).a(6.5).n(6).from(BODY).trunk().knock(1.6, 0.8).weight(16).shake(1.2F).run(com.groid.cinematics.added.mhef.RathalosMoves::wingSlam),
                move("Fireball", CUSTOM, "Fire_ball", 7, 30, 110, 0.474).front().turn(10).weight(16).run(com.groid.cinematics.added.mhef.RathalosMoves::fireball),
                move("Fire Breath", STRIKE, "breath", 0, 10, 240, 0.345).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(1.5).arc(9, 75).front().turn(6).n(11).hits(burn(5)).weight(16).run(com.groid.cinematics.added.mhef.RathalosMoves::breath),
                move("Wing Gale", SHOCK, "gale", 0, 11, 260, 0.425).dmg(BeastDamage.Move.WAVE).a(9).n(4).from(BODY).knock(2.8, 0.9).weight(8).run(com.groid.cinematics.added.mhef.RathalosMoves::gale),
                move("Backstep Fireball", CUSTOM, "backstep_fireball", 0, 12, 200, 0.50).front().turn(10).weight(10).start(com.groid.cinematics.added.mhef.RathalosMoves::backstep).run(com.groid.cinematics.added.mhef.RathalosMoves::fireball),
                move("Talon Pounce", LEAP, "pounce", 8, 22, 220, 0.295).dmg(BeastDamage.Move.POUNCE).b(2.8).fx(FLAME).hits(poison(6)).weight(10).run(com.groid.cinematics.added.mhef.RathalosMoves::pounce),
                move("Charge", DASH, "charge_running", 9, 28, 240, 0.444).dmg(BeastDamage.Move.CHARGE).a(1.0).n(20).b(2.4).fx(FLAME).runClip("run").weight(10),
                move("Roar", SHOCK, "roar", 0, 8, 500, 0.367).dmg(BeastDamage.Move.ROAR).a(12).n(6).from(BODY).fx(CLOUD).knock(2.0, 0.4).weight(4),
                // its signature, MH's somersault: the poison club comes up through the space in front of it, three fireballs as it lands
                move("Flame Backflip", STRIKE, "backflip", 0, 10, 300, 0.40).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.6).arc(9, 60).front().turn(8).n(6).hits(poison(8)).knock(1.2, 1.4).shake(1.0F).weight(16).run(com.groid.cinematics.added.mhef.RathalosMoves::backflip),
                // ultras (enraged)
                move("Sky Dive", SHOCK, "sky_dive", 6, 30, 600, 0.772).dmg(BeastDamage.Move.SLAM).a(7).n(6).from(BODY).knock(2.2, 1.0).shake(1.6F).weight(12).when(BeastParts::enraged)
                        .start(com.groid.cinematics.added.mhef.RathalosMoves::skyStart).run(com.groid.cinematics.added.mhef.RathalosMoves::skyImpact),
                move("Inferno Breath", STRIKE, "inferno_breath", 0, 12, 500, 0.30).dmg(BeastDamage.Move.BITE).zones("head", "neck").a(1.8).arc(11, 90).front().turn(5).n(19).hits(blight).weight(14)
                        .when(BeastParts::enraged).run(com.groid.cinematics.added.mhef.RathalosMoves::inferno),
                move("Crown Inferno", CUSTOM, "crown_inferno", 6, 30, 500, 0.452).front().turn(8).weight(10).when(BeastParts::enraged).run(com.groid.cinematics.added.mhef.RathalosMoves::crown),
                // the air's moves: only ever started by its flight (MhefRathalos, BeastKit.force); no range picks them on the ground. Its own flying clips.
                move("Air Fireball", CUSTOM, "fly_fire", 500, 600, 0, 0.417).run(com.groid.cinematics.added.mhef.RathalosMoves::airFireball),
                move("Fireball Barrage", CUSTOM, "fly_barrage", 500, 600, 0, 0.269).run(com.groid.cinematics.added.mhef.RathalosMoves::barrage),
                move("Hellfire Rain", CUSTOM, "fly_hellfire", 500, 600, 0, 0.25).run(com.groid.cinematics.added.mhef.RathalosMoves::hellfire),
                move("Hover Gale", CUSTOM, "fly_gale", 500, 600, 0, 0.455).run(com.groid.cinematics.added.mhef.RathalosMoves::airGale),
                move("Blaze Down", CUSTOM, "fly_blaze", 500, 600, 0, 0.15).run(com.groid.cinematics.added.mhef.RathalosMoves::blaze),
                move("Sky Grab", CUSTOM, "fly_grab", 500, 600, 0, 0.203).run(com.groid.cinematics.added.mhef.RathalosMoves::grab),
                move("Sky Scorch", CUSTOM, "fly_scorch", 500, 600, 0, 0.15).run(com.groid.cinematics.added.mhef.RathalosMoves::scorch),
                move("Tail Swoop", STRIKE, "fly_tail", 500, 600, 0, 0.421).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(2.0).arc(8, 180).n(8).hits(poison(8)).knock(2.0, 0.6).shake(0.8F),
                move("Talon Dive", SHOCK, "fly_dive", 500, 600, 0, 0.437).dmg(BeastDamage.Move.SLAM).a(6).n(7).from(BODY).hits(poison(6)).knock(2.0, 0.8).shake(1.4F).run(com.groid.cinematics.added.mhef.RathalosMoves::diveImpact));
        BeastKit.pace(rath, 18, 46);
        kit(torvo,
                move("Bite", STRIKE, "attack.bite", 0, 6.5, 70, 0.41).dmg(BeastDamage.Move.BITE).zones("head").a(0.7).arc(6, 45).front().turn(12).n(4).weight(16).then("Jaw Grab", 0.25),
                move("Jaw Grab", CUSTOM, "misc.grab_mouth", 0, 7, 220, 0.55).front().turn(12).weight(10).run(com.groid.cinematics.added.mhef.DinoTorvosaurus::bite),
                move("Claw Clutch", STRIKE, "misc.grab_arms", 0, 5, 80, 0.45).dmg(BeastDamage.Move.CLAW).zones("arm").a(0.8).arc(5, 60).front().n(4).weight(10).then("Bite", 0.4),
                move("Tail Swing", STRIKE, "attack.tail_swing", 0, 8.9, 80, 0.47).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.0).arc(8.9, 115).behind().n(6).weight(14).knock(1.6, 0.45),
                move("Stomp", SHOCK, "attack.feet_stomp", 0, 4.5, 100, 0.45).dmg(BeastDamage.Move.WAVE).a(4.2).n(6).from(BODY).fx(ROCK).weight(10).shake(0.9F),
                move("Charge", DASH, "move.charge", 8, 26, 200, 0.20).dmg(BeastDamage.Move.CHARGE).a(1.15).n(18).b(2.0).fx(ROCK).weight(10),
                move("Smoke Spit", BREATH, "attack.spit_smoke", 4, 14, 260, 0.45).dmg(BeastDamage.Move.BREATH).n(20).a(11).b(2.4).fx(ParticleTypes.LARGE_SMOKE).hits(smother()).weight(10),
                move("Roar", SHOCK, "misc.roar", 0, 8, 500, 0.30).dmg(BeastDamage.Move.ROAR).a(10).n(6).from(BODY).fx(CLOUD).knock(1.8, 0.4).weight(4),
                move("Angry Roar", SHOCK, "misc.angry_roar", 500, 600, 0, 0.30).dmg(BeastDamage.Move.ROAR).a(12).n(6).from(BODY).fx(CLOUD).knock(2.2, 0.5));
        BeastKit.pace(torvo, 16, 44);
    }

    /** Torvosaurus' smoke: darkness and a stagger. */
    private static Consumer<LivingEntity> smother() {
        return v -> {
            v.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 0));
            v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1));
        };
    }

    /**
     * GROID 0.199: the close fighting every beast gets on top of its own kit, on clips written over its own bones (tools/gen_beast_anims.py; each impact
     * at that template's fraction): rakes with each forelimb (a wyvern its wings, a stub-armed biped its feet), a low bite at the ground, a headbutt with a
     * lunge, a hind kick each side, a tail whip each side, a hip check each side, a stomp, a rear-up slam on the player's spot, a spinning sweep, a pounce
     * from range, and sidesteps. Blows chain (a rake into the other, a bite into a headbutt, a hip check into a tail whip). Distances are blocks at the
     * original size (the kit scales them); close blows are fitted to the part that strikes ({@code Def.fit}).
     */
    /**
     * Zinogre's whole moveset (and Stygian's, in its own element): docs/beasts/ZINOGRE.md. In front: Bite, Paw Slam, Horn Ram, Thunder Flip; at the
     * flanks: Hip Check, Tail Spin; behind: Tail Hammer; under it: Back Press, Ground Smash; far: the leap, Shoulder Charge, the orbs; its boxer's hops;
     * ultras: Thunderfall Somersault, Triple Thunder Slam, Thunder Storm, Lightning Zigzag.
     */
    private static BeastKit.Def[] zinogre(ParticleOptions fx, Consumer<LivingEntity> blight, String leap, String orbs) {
        String p = "animation.zinogre.";
        return new BeastKit.Def[] {
                move("Bite", STRIKE, p + "hit2", 0, 6, 70, 0.423).dmg(BeastDamage.Move.BITE).zones("head").a(0.9).arc(6, 45).front().turn(12).n(3).b(1.0).weight(16).hits(blight),
                move("Paw Slam", STRIKE, p + "hit5", 0, 6.5, 90, 0.472).dmg(BeastDamage.Move.CLAW).zones("front_right_leg").a(1.2).arc(6, 50).front().turn(10).n(3).shake(0.8F).weight(16)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::pawSlam).then("Bite", 0.3),
                move("Horn Ram", STRIKE, p + "headbutt", 0, 6.5, 100, 0.40).dmg(BeastDamage.Move.CHARGE).zones("head", "neck").a(1.0).arc(6, 40).front().turn(12).n(4).knock(1.0, 1.2).weight(12),
                move("Hip Check", STRIKE, p + "hip_check", 0, 5, 90, 0.40).dmg(BeastDamage.Move.SLAM).zones("back", "hips", "front_right_leg", "hind_right_leg").a(1.3).arc(4.5, 120).trunk().n(4).knock(1.8, 0.4).weight(12),
                move("Thunder Flip", STRIKE, p + "flip_slam", 3, 10, 220, 0.569).dmg(BeastDamage.Move.TAIL).zones("tail_tip", "tail").a(1.5).arc(9, 40).front().turn(8).n(4).shake(1.2F).weight(12)
                        .start(com.groid.cinematics.added.unnamed.ZinogreMoves::flipLaunch).run(com.groid.cinematics.added.unnamed.ZinogreMoves::flipImpact),
                move("Tail Spin", STRIKE, p + "hit4", 0, 9, 160, 0.375).dmg(BeastDamage.Move.TAIL).zones("tail", "tail_tip").a(1.2).arc(9, 180).n(12).knock(1.8, 0.5).weight(13),
                move("Tail Hammer", STRIKE, p + "tail_hammer", 0, 9, 120, 0.447).dmg(BeastDamage.Move.TAIL).zones("tail_tip", "tail").a(1.3).arc(9, 70).behind().n(4).shake(0.9F).weight(14)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::hammer),
                move("Back Press", STRIKE, p + "back_press", 0, 5, 200, 0.357).dmg(BeastDamage.Move.SLAM).zones("back", "hips", "neck").a(1.4).arc(5, 180).trunk().n(8).shake(1.2F).weight(14)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::press),
                move("Ground Smash", SHOCK, p + "hit1", 0, 7, 180, 0.432).dmg(BeastDamage.Move.SLAM).a(5.5).n(6).from(BODY).fx(fx).hits(blight).trunk().shake(1.2F).weight(12)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::smash),
                move(leap, LEAP, p + "pounce", 6, 20, 220, 0.288).dmg(BeastDamage.Move.POUNCE).b(3.0).fx(fx).hits(blight).weight(12).then("Bite", 0.3),
                move("Shoulder Charge", DASH, p + "hit3", 8, 24, 220, 0.40).dmg(BeastDamage.Move.CHARGE).a(1.15).n(18).b(2.0).fx(fx).hits(blight).runClip(p + "charge_run").weight(10),
                move(orbs, CUSTOM, p + "orbs", 5, 24, 230, 0.315).front().turn(10).weight(10).run(com.groid.cinematics.added.unnamed.ZinogreMoves::orbs),
                move("Rising Claw", STRIKE, p + "rising_claw", 0, 11, 260, 0.536).dmg(BeastDamage.Move.CLAW).zones("front_right_leg", "head").a(1.3).arc(7, 50).front().turn(10).n(3).knock(0.8, 1.2).shake(1.0F).weight(10).hits(blight)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::risingClaw),
                move("Hop L", HOP, p + "hop_l", 0, 9, 90, 0.25).a(1.3).n(-1).weight(7).then("Paw Slam", 0.4),
                move("Hop R", HOP, p + "hop_r", 0, 9, 90, 0.25).a(1.3).n(1).weight(7).then("Paw Slam", 0.4),
                move("Back Hop", HOP, p + "hop_back", 0, 7, 120, 0.25).a(1.2).n(0).weight(7).then("Thunder Flip", 0.5),
                // ultras (ZinogreTheme.allows: supercharged or enraged)
                move("Thunderfall Somersault", STRIKE, p + "thunderfall", 6, 22, 600, 0.6125).dmg(BeastDamage.Move.SLAM).zones("tail_tip", "tail", "back").a(1.5).arc(6, 180).n(4).shake(1.4F).weight(7)
                        .start(com.groid.cinematics.added.unnamed.ZinogreMoves::thunderfallLaunch).run(com.groid.cinematics.added.unnamed.ZinogreMoves::thunderfall),
                move("Triple Thunder Slam", STRIKE, p + "triple_slam", 0, 8, 500, 0.236).dmg(BeastDamage.Move.CLAW).zones("front_right_leg").a(1.2).arc(6, 50).front().turn(8).n(3).shake(0.9F).weight(8)
                        .run(com.groid.cinematics.added.unnamed.ZinogreMoves::tripleSlam),
                move("Thunder Storm", CUSTOM, p + "thunder_storm", 4, 26, 700, 0.217).weight(6).run(com.groid.cinematics.added.unnamed.ZinogreMoves::storm),
                move("Lightning Zigzag", CUSTOM, p + "zigzag", 5, 22, 600, 0.128).weight(7).run(com.groid.cinematics.added.unnamed.ZinogreMoves::zigzag),
                move("Thunderbomb", CUSTOM, p + "thunderbomb", 5, 26, 900, 0.643).weight(6).start(com.groid.cinematics.added.unnamed.ZinogreMoves::thunderbombStart).run(com.groid.cinematics.added.unnamed.ZinogreMoves::thunderbomb)};
    }

    private static List<BeastKit.Def> brawl(Class<?> c, String um, boolean stubArms, boolean tail, ParticleOptions fx) {
        String p = um == null ? "" : "animation." + um + ".";
        BeastBody.Profile pr = BeastBody.ofClass(c);
        double k = BeastScale.of(c), front = pr.front() / k, back = pr.back() / k, rad = pr.radius() / k;
        String[] clawR = stubArms ? new String[] {"right_leg", "right_fin"} : new String[] {"right_arm", "right_claw", "right_blade", "right_fin", "right_wing", "front_right", "front_legs"};
        String[] clawL = stubArms ? new String[] {"left_leg", "left_fin"} : new String[] {"left_arm", "left_claw", "left_blade", "left_fin", "left_wing", "front_left", "front_legs"};
        String[] trunk = {"body", "hips", "back", "belly", "shell", "mud_body", "body_ice"};
        List<BeastKit.Def> l = new ArrayList<>(List.of(
                move("Rake R", STRIKE, p + "g_claw_r", 0, 40, 60, 0.40).dmg(BeastDamage.Move.CLAW).zones(clawR).a(0.8).arc(40, 65).front().turn(12).n(4).weight(16).knock(1.0, 0.4).then("Rake L", 0.5),
                move("Rake L", STRIKE, p + "g_claw_l", 0, 40, 60, 0.40).dmg(BeastDamage.Move.CLAW).zones(clawL).a(0.8).arc(40, 65).front().turn(12).n(4).weight(16).knock(1.0, 0.4).then("Rake R", 0.35),
                move("Low Bite", STRIKE, p + "g_bite_low", 0, 40, 70, 0.42).dmg(BeastDamage.Move.BITE).zones("head").a(0.7).arc(40, 40).front().turn(12).n(4).weight(14).knock(0.9, 0.4).then("Headbutt", 0.35),
                move("Headbutt", STRIKE, p + "g_headbutt", 0, 40, 90, 0.44).dmg(BeastDamage.Move.CHARGE).zones("head", "neck", "chin", "tusks").a(0.8).arc(40, 45).front().n(4).b(0.6).weight(12).knock(1.5, 0.55).then("Low Bite", 0.25),
                move("Hind Kick R", STRIKE, p + "g_kick_r", 0, back * 0.6 + rad + 2.5, 80, 0.43).dmg(BeastDamage.Move.CLAW).zones("right_leg", "hind_right", "hind_legs", "legs").a(0.8).arc(back * 0.6 + rad + 2.5, 80).behind().n(4).weight(12).knock(1.6, 0.5),
                move("Hind Kick L", STRIKE, p + "g_kick_l", 0, back * 0.6 + rad + 2.5, 80, 0.43).dmg(BeastDamage.Move.CLAW).zones("left_leg", "hind_left", "hind_legs", "legs").a(0.8).arc(back * 0.6 + rad + 2.5, 80).behind().n(4).weight(12).knock(1.6, 0.5),
                move("Hip Check R", STRIKE, p + "g_hip_r", 0, rad + 3, 80, 0.41).dmg(BeastDamage.Move.WAVE).zones(trunk).a(1.0).arc(rad + 2.5, 180).trunk().n(4).weight(12).knock(1.4, 0.5).then(tail ? "Tail Whip L" : "Stomp", 0.35),
                move("Hip Check L", STRIKE, p + "g_hip_l", 0, rad + 3, 80, 0.41).dmg(BeastDamage.Move.WAVE).zones(trunk).a(1.0).arc(rad + 2.5, 180).trunk().n(4).weight(12).knock(1.4, 0.5).then(tail ? "Tail Whip R" : "Stomp", 0.35),
                move("Stomp", SHOCK, p + "g_stomp", 0, rad + 3, 90, 0.50).dmg(BeastDamage.Move.WAVE).a(rad + 3).n(6).from(BODY).fx(fx).weight(12).shake(0.9F),
                move("Rear Slam", SHOCK, p + "g_rear_slam", 0, front + 3, 160, 0.51).dmg(BeastDamage.Move.SLAM).a(4.5).from(TARGET).fx(fx).front().weight(10).shake(1.1F),
                move("Spinning Sweep", SPIN, p + "g_spin", 0, Math.max(back, front) + 1, 150, 0.21).dmg(BeastDamage.Move.TAIL).a(Math.max(back, front) + 1).n(12).fx(fx).weight(10),
                move("Pounce", LEAP, p + "g_pounce", front + 2, front + 16, 200, 0.33).dmg(BeastDamage.Move.POUNCE).b(rad + 1).fx(fx).weight(10),
                move("Sidestep L", HOP, p + "g_hop_l", 0, front + 2, 110, 0.32).n(-1).a(0.75).weight(6).then("Rake R", 0.5),
                move("Sidestep R", HOP, p + "g_hop_r", 0, front + 2, 110, 0.32).n(1).a(0.75).weight(6).then("Rake L", 0.5)));
        if (tail) {
            l.add(move("Tail Whip R", STRIKE, p + "g_tail_r", 0, back + 1, 80, 0.50).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.0).arc(back + 1, 115).behind().n(6).weight(14).knock(1.7, 0.45).then("Hip Check L", 0.3));
            l.add(move("Tail Whip L", STRIKE, p + "g_tail_l", 0, back + 1, 80, 0.50).dmg(BeastDamage.Move.TAIL).zones("tail").a(1.0).arc(back + 1, 115).behind().n(6).weight(14).knock(1.7, 0.45).then("Hip Check R", 0.3));
        }
        return l;
    }

    private static Consumer<LivingEntity> um(net.minecraftforge.registries.RegistryObject<net.minecraft.world.effect.MobEffect> e, int sec) {
        return v -> v.addEffect(new MobEffectInstance(e.get(), sec * 20, 0));
    }

    /** The Great Girros' roar calls two Girros out of the grass round it, already hunting its target. */
    private static Consumer<net.minecraft.world.entity.Mob> summonGirros() {
        return m -> {
            if (!(m.level() instanceof net.minecraft.server.level.ServerLevel sl)) return;
            for (int i = 0; i < 2; i++) {
                double ang = m.getRandom().nextDouble() * Math.PI * 2;
                Object g = ((net.minecraft.world.entity.EntityType<?>) com.groid.cinematics.added.unnamed.UmEntities.GIRROS.get()).spawn(sl,
                        net.minecraft.core.BlockPos.containing(m.getX() + Math.cos(ang) * 9, m.getY(), m.getZ() + Math.sin(ang) * 9), net.minecraft.world.entity.MobSpawnType.MOB_SUMMONED);
                if (g instanceof net.minecraft.world.entity.Mob gm) gm.setTarget(m.getTarget());
            }
        };
    }
}
