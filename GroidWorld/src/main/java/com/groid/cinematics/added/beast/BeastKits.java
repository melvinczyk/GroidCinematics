package com.groid.cinematics.added.beast;

import static com.groid.cinematics.added.beast.BeastKit.Kind.*;
import static com.groid.cinematics.added.beast.BeastKit.Origin.*;
import static com.groid.cinematics.added.beast.BeastKit.kit;
import static com.groid.cinematics.added.beast.BeastKit.move;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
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
 * Anjanath      a closer, ranged fire   Lunge              Fireball Spit (volley)            Scorching Roar (ring)
 * Barroth       ranged, ground          Quake Stomp        Mud Fling (lob), Mud Wave (line)
 * Jade Barroth  as Barroth, in frost
 * Great Girros  mobility                Fang Rush          Venom Lob (volley)                Tail Whirl (sweep)
 * Great Jagras  ranged, wide            Belly Charge       Gunk Spit (lob)                   Tail Cyclone (sweep)
 * Jyuratodus    ranged mud              Mud Dive           Mud Ball Barrage, Mud Wave Line
 * Rathalos      ranged fire, area       Wingbeat Gale      Fire Breath (cone), Meteor Rain
 * Zinogre       ranged, mobility        Static Leap        Thunder Orbs (volley), Lightning Strike (rain)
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
                move("Bruiser Rush", DASH, "arzurosattack2", 5.0, 14, 240, 0.40).dmg(BeastDamage.Move.CHARGE).a(0.85).n(14).b(1.6).fx(ROCK),
                move("Ground Pound", SHOCK, "arzurosattack3", 0, 6, 260, 0.69).dmg(BeastDamage.Move.WAVE).a(6.5*0.55).from(TARGET).fx(ROCK),
                move("Rend Combo", COMBO, "arzurosattack1", 0, 5.5, 200, 0.50).dmg(BeastDamage.Move.COMBO).n(3).b(2.4).weight(14));
        kit(BariothEntity.class,
                move("Ice Pounce", LEAP, "leap", 8.5, 20, 300, 0.38).dmg(BeastDamage.Move.POUNCE).b(4.5).fx(FROST).hits(freeze(3)),
                move("Frost Spike Line", ERUPT, "bariothattack6", 6.5, 18, 280, 0.30).dmg(BeastDamage.Move.SPIKE).a(15).n(6).b(2.2).fx(SNOWROCK).hits(freeze(2)),
                move("Tail Lash", SPIN, "bariothattack4", 0, 8, 220, 0.40).dmg(BeastDamage.Move.TAIL).a(9).n(14).fx(FROST).hits(slow(2, 1)));
        kit(BasariosEntity.class,
                move("Rolling Crush", DASH, "basariosattack2", 7, 18, 300, 0.30).dmg(BeastDamage.Move.CHARGE).a(0.7).n(20).b(2.8).fx(ROCK).hits(slow(2, 1)),
                move("Quake Cry", RAIN, "basariosroar", 4, 22, 340, 0.28).dmg(BeastDamage.Move.STRIKE).n(7).a(6.5).b(2.6).fx(ROCK),
                move("Wing Slam", SHOCK, "basariosattack3", 0, 7.5, 240, 0.66).dmg(BeastDamage.Move.WAVE).a(8*0.55).from(TARGET).fx(ROCK));
        kit(NargacugaEntity.class,
                move("Shadow Dash", DASH, "nargaattack5", 7, 18, 260, 0.50).dmg(BeastDamage.Move.CHARGE).a(1.25).n(16).b(1.8).fx(ParticleTypes.LARGE_SMOKE),
                move("Tail Spike Fan", VOLLEY, "nargaattack4", 7.5, 24, 220, 0.50).dmg(BeastDamage.Move.SHOT).n(7).a(1.6).b(26).from(TAIL).fx(BONE),
                move("Razor Flurry", COMBO, "nargaattack1", 0, 7.5, 180, 0.48).dmg(BeastDamage.Move.COMBO).n(4).b(2.6).weight(14));
        kit(PlesiothEntity.class,
                move("Water Jet", BREATH, "plesiothattack1", 11, 24, 280, 0.55).dmg(BeastDamage.Move.BREATH).n(34).a(20).b(2.4).fx(WATER).hits(slow(2, 1)).weight(14),
                move("Tail Cyclone", SPIN, "plesiothattack4", 0, 13, 220, 0.36).dmg(BeastDamage.Move.TAIL).a(13).n(16).fx(WATER),
                move("Belly Flop", LEAP, "plesiothattack3", 11, 22, 320, 0.50).dmg(BeastDamage.Move.POUNCE).b(6).fx(WATER));
        kit(RhenokaikaEntity.class,
                move("Horn Rush", DASH, "rhenokaikaattack2", 6, 16, 240, 0.58).dmg(BeastDamage.Move.CHARGE).a(0.95).n(13).b(1.9).fx(ParticleTypes.CRIT),
                move("Quill Barrage", VOLLEY, "rhenokaikaattack1", 7, 22, 260, 0.78).dmg(BeastDamage.Move.SHOT).n(5).a(1.5).b(14).from(BODY).fx(BONE),
                move("Tail Whip", SPIN, "rhenokaikaattack3", 0, 8.5, 200, 0.80).dmg(BeastDamage.Move.TAIL).a(9.5).n(12).fx(ParticleTypes.CRIT));
        kit(TetsucabraEntity.class,
                move("Tusk Charge", DASH, "tetsucabraattack3", 7, 18, 260, 0.58).dmg(BeastDamage.Move.CHARGE).a(1.0).n(14).b(2.0).fx(ROCK),
                move("Mud Spit", VOLLEY, "tetsucabraattack4", 7, 22, 230, 0.30).dmg(BeastDamage.Move.SHOT).n(4).a(1.1).b(8).flag().fx(MUD).hits(slow(3, 1)),
                move("Slam Quake", SHOCK, "tetsucabraattack2", 0, 7, 240, 0.54).dmg(BeastDamage.Move.WAVE).a(7*0.55).from(TARGET).fx(MUD));
        kit(UragaanEntity.class,
                move("Chin Quake", ERUPT, "uragaanattack1", 7, 18, 260, 0.53).dmg(BeastDamage.Move.SPIKE).a(15).n(7).b(2.4).fx(ROCK),
                move("Rock Bash", SHOCK, "uragaanattack4", 0, 8.5, 240, 0.60).dmg(BeastDamage.Move.WAVE).a(9*0.55).from(TARGET).fx(ROCK),
                move("Boulder Toss", VOLLEY, "uragaanattack3", 9, 24, 260, 0.59).dmg(BeastDamage.Move.SHOT).n(3).a(1.1).b(9).flag().from(MOUTH).fx(ROCK));
        kit(ZamtriosEntity.class,
                move("Slide Charge", DASH, "zamtriosattack1", 8, 18, 250, 0.60).dmg(BeastDamage.Move.CHARGE).a(1.1).n(14).b(2.0).fx(FROST).hits(slow(2, 1)),
                move("Ice Shard Barrage", VOLLEY, "zamtriosattack5", 8, 24, 220, 0.68).dmg(BeastDamage.Move.SHOT).n(6).a(1.5).b(18).fx(FROST).hits(freeze(2)),
                move("Freezing Breath", BREATH, "zamtriosattack2", 8.5, 20, 300, 0.50).dmg(BeastDamage.Move.BREATH).n(30).a(15).b(2.4).fx(FROST).hits(freeze(3)));
        // ---- Unnamed Monster (full clip names).
        kit(AnjanathEntity.class,
                move("Lunge", DASH, "animation.anjanath.hit", 9.5, 20, 240, 0.30).dmg(BeastDamage.Move.CHARGE).a(1.1).n(10).b(2.4).fx(FLAME).hits(burn(3)),
                move("Fireball Spit", VOLLEY, "animation.anjanath.hit3", 10, 26, 250, 0.64).dmg(BeastDamage.Move.SHOT).n(3).a(1.3).b(10).fx(FLAME).hits(burn(4)),
                move("Scorching Roar", SHOCK, "animation.anjanath.roar", 0, 9.5, 300, 0.30).dmg(BeastDamage.Move.WAVE).a(10).n(8).from(BODY).fx(FLAME).hits(burn(3)));
        kit(BarrothEntity.class,
                move("Quake Stomp", SHOCK, "animation.barroth.hit5", 0, 7.5, 230, 0.53).dmg(BeastDamage.Move.WAVE).a(7.5*0.55).from(TARGET).fx(MUD).hits(slow(3, 1)),
                move("Mud Fling", VOLLEY, "animation.barroth.hit4", 8, 22, 220, 0.52).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(9).flag().fx(MUD).hits(slow(3, 1)),
                move("Mud Wave", ERUPT, "animation.barroth.hit2", 8, 18, 270, 0.50).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(MUD));
        kit(JadeBarrothEntity.class,
                move("Frost Stomp", SHOCK, "animation.barroth.hit5", 0, 8, 230, 0.53).dmg(BeastDamage.Move.WAVE).a(8*0.55).from(TARGET).fx(SNOWROCK).hits(freeze(2)),
                move("Snowball Fling", VOLLEY, "animation.barroth.hit4", 8, 22, 220, 0.52).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(9).flag().fx(SNOWROCK).hits(freeze(3)),
                move("Ice Wave", ERUPT, "animation.barroth.hit2", 8, 18, 270, 0.50).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(SNOWROCK).hits(freeze(2)));
        kit(GreatGirrosEntity.class,
                move("Fang Rush", DASH, "animation.great_girros.hit2", 6.5, 16, 230, 0.39).dmg(BeastDamage.Move.CHARGE).a(1.15).n(11).b(1.5).fx(VENOM).hits(poison(4)),
                move("Venom Lob", VOLLEY, "animation.great_girros.hit1", 7, 20, 200, 0.40).dmg(BeastDamage.Move.SHOT).n(3).a(1.2).b(10).flag().fx(VENOM).hits(poison(5)),
                move("Tail Whirl", SPIN, "animation.great_girros.hit3", 0, 6.5, 210, 0.31).dmg(BeastDamage.Move.TAIL).a(7).n(12).fx(VENOM).hits(poison(3)));
        kit(GreatJagrasEntity.class,
                move("Belly Charge", DASH, "animation.great_jagras.hit1", 7, 17, 250, 0.29).dmg(BeastDamage.Move.CHARGE).a(0.9).n(14).b(2.4).fx(CLOUD),
                move("Gunk Spit", VOLLEY, "animation.great_jagras.hit2", 7, 20, 210, 0.50).dmg(BeastDamage.Move.SHOT).n(4).a(1.2).b(14).flag().fx(MUD).hits(weak(4)),
                move("Tail Cyclone", SPIN, "animation.great_jagras.hit3", 0, 8, 220, 0.50).dmg(BeastDamage.Move.TAIL).a(9).n(14).fx(CLOUD));
        kit(JyuratodusEntity.class,
                move("Mud Ball Barrage", VOLLEY, "animation.jyuratodus.mud_hit1", 7.5, 24, 230, 0.21).dmg(BeastDamage.Move.SHOT).n(5).a(1.15).b(18).flag().fx(MUD).hits(slow(3, 1)),
                move("Mud Wave Line", ERUPT, "animation.jyuratodus.hit3", 7.5, 18, 270, 0.35).dmg(BeastDamage.Move.SPIKE).a(14).n(6).b(2.3).fx(MUD),
                move("Mud Dive", DASH, "animation.jyuratodus.hit2", 8, 17, 260, 0.54).dmg(BeastDamage.Move.CHARGE).a(1.0).n(13).b(2.0).fx(MUD).hits(slow(2, 1)));
        kit(RathalosEntity.class,
                move("Fire Breath", BREATH, "animation.rathalos.hit2", 9, 24, 270, 0.41).dmg(BeastDamage.Move.BREATH).n(32).a(18).b(2.6).fx(FLAME).hits(burn(4)).weight(14),
                move("Meteor Rain", RAIN, "animation.rathalos.hit4", 5, 26, 340, 0.48).dmg(BeastDamage.Move.STRIKE).n(6).a(7).b(2.8).fx(FLAME).hits(burn(4)),
                move("Wingbeat Gale", SHOCK, "animation.rathalos.hit3", 0, 9.5, 250, 0.34).dmg(BeastDamage.Move.WAVE).a(11).n(7).from(BODY).fx(CLOUD));
        kit(ZinogreEntity.class,
                move("Static Leap", LEAP, "animation.zinogre.hit3", 8, 20, 280, 0.40).dmg(BeastDamage.Move.POUNCE).b(4.2).fx(SPARK).hits(shock(3)),
                move("Thunder Orbs", VOLLEY, "animation.zinogre.hit2", 7.5, 24, 230, 0.62).dmg(BeastDamage.Move.SHOT).n(3).a(1.0).b(12).fx(SPARK).hits(shock(3)),
                move("Lightning Strike", RAIN, "animation.zinogre.hit4", 4, 22, 330, 0.45).dmg(BeastDamage.Move.STRIKE).n(5).a(6).b(2.4).fx(SPARK).hits(shock(2)));
        kit(StygianZinogreEntity.class,
                move("Wraith Leap", LEAP, "animation.zinogre.hit3", 8, 20, 270, 0.40).dmg(BeastDamage.Move.POUNCE).b(4.5).fx(SOUL).hits(weak(4)),
                move("Soul Orbs", VOLLEY, "animation.zinogre.hit2", 7.5, 24, 220, 0.62).dmg(BeastDamage.Move.SHOT).n(4).a(1.0).b(16).fx(SOUL).hits(weak(4)),
                move("Cursed Strike", RAIN, "animation.zinogre.hit4", 4, 22, 320, 0.45).dmg(BeastDamage.Move.STRIKE).n(6).a(7).b(2.6).fx(SOUL).hits(daze(2)));
    }
}
