package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.beast.theme.SignatureTheme;
import com.groid.cinematics.added.beast.theme.SignatureTheme.Burst;
import com.groid.cinematics.added.beast.theme.ZinogreTheme;
import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmEntities;
import com.groid.cinematics.added.unnamed.entity.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import org.joml.Vector3f;

/**
 * GROID: which beasts fight as bodies (the Hunt), with each one's clip prefix, blood, theme and hunt moves (docs/beasts/HUNT.md, "Themes").
 * Zinogre's theme is its own class; the others are {@link SignatureTheme}s, each built from the verbs that fit the beast.
 */
public final class HuntBeasts {
    private HuntBeasts() {}

    private static boolean done;

    private static final ParticleOptions SPARK = ParticleTypes.ELECTRIC_SPARK, FLAME = ParticleTypes.FLAME, SNOW = ParticleTypes.SNOWFLAKE,
            SOUL = ParticleTypes.SOUL_FIRE_FLAME, SMOKE = ParticleTypes.LARGE_SMOKE, SPLASH = ParticleTypes.SPLASH;
    private static final ParticleOptions MUD = new DustParticleOptions(new Vector3f(0.36F, 0.25F, 0.14F), 1.6F),
            VENOM = new DustParticleOptions(new Vector3f(0.55F, 0.2F, 0.7F), 1.4F), HONEY = new DustParticleOptions(new Vector3f(0.95F, 0.7F, 0.15F), 1.4F),
            ROCK = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState()),
            LAVA = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState());

    private static Consumer<LivingEntity> eff(net.minecraft.world.effect.MobEffect e, int sec, int amp) {
        return v -> v.addEffect(new MobEffectInstance(e, sec * 20, amp));
    }

    private static final Consumer<LivingEntity> BURN = v -> v.setSecondsOnFire(4), FREEZE = v -> {
        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
        v.setTicksFrozen(v.getTicksRequiredToFreeze() + 60);
    }, PARALYZE = v -> {
        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5));
        v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1));
    };

    /**
     * Its own hunt moves (tools/hunt_anims.py STYLE: each beast has its own set, done its own way): {@code "g_clip=Name"} pairs, the clip from its
     * animation file, the name its kit knows the move by. The blow's window is the template's (ATTACK_HITS).
     */
    private static void moves(Class<?> c, String p, ParticleOptions fx, String... own) {
        List<BeastKit.Def> m = new ArrayList<>();
        for (String o : own) {
            String clip = o.substring(0, o.indexOf('=')), name = o.substring(o.indexOf('=') + 1);
            m.add(switch (clip) {
                case "g_lunge_bite" -> BeastKit.move(name, BeastKit.Kind.STRIKE, p + clip, 2.5, 10, 110, 0.48).dmg(BeastDamage.Move.BITE).zones("head", "jaw", "tusk", "chin").a(0.7).arc(6.5, 45).front().turn(14).n(5).weight(14);
                case "g_tail_slam" -> BeastKit.move(name, BeastKit.Kind.STRIKE, p + clip, 0, 8, 170, 0.55).dmg(BeastDamage.Move.TAIL).zones("tail").a(0.8).arc(7.5, 60).behind().n(6).weight(12).knock(0.6, 0.9);
                case "g_flip_slam" -> BeastKit.move(name, BeastKit.Kind.SHOCK, p + clip, 0, 7.5, 240, 0.62).dmg(BeastDamage.Move.SLAM).a(5.5).from(BeastKit.Origin.BODY).fx(fx).front().weight(10).shake(1.0F);
                case "g_hop_slam" -> BeastKit.move(name, BeastKit.Kind.SHOCK, p + clip, 0, 7, 220, 0.58).dmg(BeastDamage.Move.SLAM).a(6).from(BeastKit.Origin.BODY).fx(fx).weight(11).shake(1.2F);
                case "g_double_slam" -> BeastKit.move(name, BeastKit.Kind.SHOCK, p + clip, 0, 6.5, 200, 0.78).dmg(BeastDamage.Move.SLAM).a(4.5).from(BeastKit.Origin.MOUTH).fx(fx).front().weight(12);
                case "g_claw_combo" -> BeastKit.move(name, BeastKit.Kind.STRIKE, p + clip, 0, 5.5, 140, 0.30).dmg(BeastDamage.Move.CLAW).zones("front", "arm", "claw", "blade", "hand").a(0.7).arc(4.8, 60).front().turn(10).n(26).weight(14);
                default -> throw new IllegalArgumentException("no hunt move " + clip);
            });
        }
        BeastKit.extend(c, m);
    }

    public static void init() {
        if (done) return;
        done = true;
        double um = UmCombat.TEMPO, m3 = M3hCombat.TEMPO;

        // ---- the KOTM calamities: the light Hunt (wounds, breaks, bleeding, weakening; no reactions)
        for (Class<?> c : new Class<?>[] {com.groid.cinematics.added.kotm.vissiyah.VissiyahEntity.class, com.groid.cinematics.added.kotm.titanoserpant.TitanoserpantEntity.class,
                com.groid.cinematics.added.kotm.grugantuar.GrugantuarEntity.class, com.groid.cinematics.added.kotm.anguirus.AnguirusEntity.class,
                com.groid.cinematics.added.kotm.kinghog.KinghogEntity.class, com.groid.cinematics.added.kotm.caligan.CaliganEntity.class,
                com.groid.cinematics.added.kotm.dragan.DraganEntity.class, com.groid.cinematics.added.kotm.lucimus.LucimusEntity.class,
                com.groid.cinematics.added.kotm.nostarion.NostarionEntity.class, com.groid.cinematics.added.kotm.nectra.NectraEntity.class,
                com.groid.cinematics.added.kotm.fishnectra.FishNectraEntity.class, com.groid.cinematics.added.kotm.titanosalmon.TitanosalmonEntity.class,
                com.groid.cinematics.added.kotm.skewdan.SkewdanEntity.class, com.groid.cinematics.added.kotm.grumpzilla.GrumpzillaEntity.class,
                com.groid.cinematics.added.kotm.anglopine.AnglopineEntity.class, com.groid.cinematics.added.kotm.jetoxuwar.JetOxuwarEntity.class})
            Hunt.enableLight(c, 0x7A1414);

        // ---- Unnamed Monster
        String z = "animation.zinogre.";
        Hunt.enable(ZinogreEntity.class, z, 0x7A1414, new ZinogreTheme(z), um);
        Hunt.enable(StygianZinogreEntity.class, z, 0x3A0F2E, new SignatureTheme("stygian", z).fx(SOUL, 0x7FE0FF).burst(Burst.DRAGON, 2.8, eff(MobEffects.WITHER, 3, 1))
                .build("roar", 50, SoundEvents.WITHER_AMBIENT).parts("head", "back", 0.06F).power(800, 0.15F, 2.5, SoundEvents.WITHER_SPAWN)
                .gated("Soul Orbs", "Thunderfall Somersault", "Triple Thunder Slam", "Thunder Storm", "Lightning Zigzag").reads("Tail Hammer", "Back Press", "Wraith Leap", "Shoulder Charge"), um);   // its kit: BeastKits.zinogre

        String a = "animation.anjanath.";   // the nose sail: hot, it breathes fire; a broken nose (head) puts it out
        Hunt.enable(AnjanathEntity.class, a, 0x7A1A0A, new SignatureTheme("anjanath", a).fx(FLAME, 0xFF7A2A).burst(Burst.FLAME, 2.6, BURN)
                .build("g_enrage_roar", 45, SoundEvents.BLAZE_AMBIENT).gains(6, 0.3F).parts("head", "head", 0.05F).power(700, 0.12F, 2.0, SoundEvents.BLAZE_SHOOT)
                .gated("Fire Breath", "Fireball Spit", "Scorching Roar").reads("Tail Sweep", "Stomp", "Lunge", "Fireball Spit"), um);
        moves(AnjanathEntity.class, a, FLAME, "g_lunge_bite=Jaw Lunge", "g_tail_slam=Tail Crash");

        String b = "animation.barroth.";   // mud armor: it wallows to put its head plate back on; covered, its mud splashes and slows
        Hunt.enable(BarrothEntity.class, b, 0x5A2A10, new SignatureTheme("barroth", b).fx(MUD, 0x6B4A2A).burst(Burst.MUD, 3.0, eff(MobEffects.MOVEMENT_SLOWDOWN, 4, 2))
                .build("g_rest_down", 40, SoundEvents.MUD_STEP).regrow("head").parts("head", "head", 0.07F).power(700, 0.1F, 2.0, SoundEvents.MUD_BREAK)
                .gated("Mud Fling", "Mud Wave").reads("Tail Slam", "Body Press", "Persecution", "Mud Wave"), um);
        // GROID 0.271: its old generic Hunt moves are gone with their clips: its own additions are in BeastKits
        Hunt.enable(JadeBarrothEntity.class, b, 0x2A3A4A, new SignatureTheme("jade_barroth", b).fx(SNOW, 0xBFE8FF).burst(Burst.FROST, 3.0, FREEZE)
                .build("g_rest_down", 40, SoundEvents.POWDER_SNOW_STEP).regrow("head").parts("head", "head", 0.07F).power(700, 0.1F, 2.0, SoundEvents.GLASS_BREAK)
                .gated("Snowball Fling", "Ice Wave").reads("Tail Slam", "Body Press", "Persecution", "Ice Wave"), um);
        // GROID 0.271: its old generic Hunt moves are gone with their clips: its own additions are in BeastKits

        String gg = "animation.great_girros.";   // the pack leader: it calls its girros; its fangs paralyze
        Hunt.enable(GreatGirrosEntity.class, gg, 0x3A1A4A, new SignatureTheme("great_girros", gg).fx(SPARK, 0xE8E060).burst(Burst.VENOM, 2.4, PARALYZE)
                .build("g_enrage_roar", 40, SoundEvents.WOLF_HOWL).summon(() -> UmEntities.GIRROS.get(), 3).parts("head", "head", 0.05F).power(600, 0.15F, 0, SoundEvents.RAVAGER_ROAR)
                .gated("Venom Lob").reads("Tail Whirl", "Bite", "Fang Rush", "Rampage"), um);
        // GROID 0.271: its old generic Hunt moves are gone with their clips: its own additions are in BeastKits

        String gj = "animation.great_jagras.";   // the glutton: it gorges to heal and swells; its swollen belly is the weak point
        Hunt.enable(GreatJagrasEntity.class, gj, 0x6A2A10, new SignatureTheme("great_jagras", gj).fx(ParticleTypes.SNEEZE, 0xC8B060).burst(Burst.MUD, 3.2, eff(MobEffects.CONFUSION, 4, 0))
                .build("g_rest_down", 55, SoundEvents.GENERIC_EAT).heal(0.08F).parts("head", "belly", 0.05F).power(600, -0.1F, 0, SoundEvents.PLAYER_BURP)
                .gated("Belly Slam", "Belly Charge").reads("Tail Slam", "Belly Slam", "Belly Charge", "Gunk Spit"), um);
        // GROID 0.271: its old generic Hunt moves are gone with their clips: its own additions are in BeastKits

        String j = "animation.jyuratodus.";   // the mud fish: it soaks in mud and its coat hardens; dry, it is quick
        Hunt.enable(JyuratodusEntity.class, j, 0x4A2A10, new SignatureTheme("jyuratodus", j).fx(MUD, 0x5A3A1A).burst(Burst.MUD, 3.0, eff(MobEffects.MOVEMENT_SLOWDOWN, 5, 3))
                .build("g_rest_down", 45, SoundEvents.MUD_STEP).regrow("mud_body").parts("head", "head", 0.06F).power(700, 0.0F, 2.2, SoundEvents.MUD_BREAK)
                .gated("Mud Ball Barrage", "Mud Wave Line").reads("Tail Slam", "Mud Splash", "Mud Dive", "Mud Wave Line"), um);
        // GROID 0.271: its old generic Hunt moves are gone with their clips: its own additions are in BeastKits

        String r = "animation.rathalos.";   // the fire wyvern: it stokes its fire; poisoned talons; its tail tip is the prize
        Hunt.enable(RathalosEntity.class, r, 0x7A1010, new SignatureTheme("rathalos", r).fx(FLAME, 0xFF5A1A).burst(Burst.FLAME, 3.0, v -> { BURN.accept(v); v.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1)); })
                .build("g_enrage_roar", 50, SoundEvents.ENDER_DRAGON_GROWL).parts("head", "tail_tip", 0.05F).power(700, 0.12F, 2.0, SoundEvents.BLAZE_SHOOT)
                .gated("Fireball", "Fire Breath", "Meteor Rain").reads("Tail Flip", "Wingbeat Gale", "Dive Charge", "Fireball"), um);
        moves(RathalosEntity.class, r, FLAME, "g_flip_slam=Backflip Tail", "g_lunge_bite=Bite Lunge");

        // ---- M3H
        Hunt.enable(ArzurosEntity.class, "", 0x5A1A0A, new SignatureTheme("arzuros", "").fx(HONEY, 0xF0B020).burst(Burst.ROCK, 2.6, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 1))
                .build("g_rest_down", 40, SoundEvents.HONEY_DRINK).heal(0.1F).parts("head", "head", 0.06F).power(600, 0.18F, 0, SoundEvents.POLAR_BEAR_WARNING)
                .reads(null, "Ground Pound", "Bruiser Rush", null), m3);
        // GROID 0.259: Arzuros's own kit carries its theme moves (Rend Combo, Bear Hug, Ground Pound)
        Hunt.enable(BariothEntity.class, "", 0x2A2A4A, new SignatureTheme("barioth", "").fx(SNOW, 0xCFF0FF).burst(Burst.FROST, 3.0, FREEZE)
                .build("g_enrage_roar", 50, SoundEvents.POLAR_BEAR_WARNING).parts("head", "right_wing", 0.05F).power(750, 0.2F, 2.4, SoundEvents.GLASS_BREAK)
                .gated("Frost Spike Line").reads("Tail Lash", "Tail Lash", "Ice Pounce", "Frost Spike Line"), m3);
        Hunt.enable(BasariosEntity.class, "", 0x4A3A2A, new SignatureTheme("basarios", "").fx(ROCK, 0x9A8A7A).burst(Burst.ROCK, 3.2, eff(MobEffects.POISON, 4, 1))
                .build("g_rest_down", 50, SoundEvents.STONE_BREAK).regrow("back").parts("head", "back", 0.07F).power(800, -0.05F, 2.6, SoundEvents.DEEPSLATE_BREAK)
                .gated("Quake Cry").reads("Wing Slam", "Wing Slam", "Rolling Crush", "Quake Cry"), m3);
        // GROID 0.262: Basarios's own kit carries its theme moves (Stalagmite Burst, Cliff Collapse, Tail Hammer)
        Hunt.enable(NargacugaEntity.class, "", 0x1A1A1A, new SignatureTheme("nargacuga", "").fx(SMOKE, 0x3A3A4A).burst(Burst.SHADOW, 2.4, eff(MobEffects.BLINDNESS, 2, 0))
                .build("g_enrage_roar", 45, SoundEvents.PHANTOM_AMBIENT).stealth().parts("head", "tail_tip", 0.05F).power(700, 0.25F, 0, SoundEvents.PHANTOM_SWOOP)
                .gated("Tail Spike Fan").reads("Tail Sweep", "Tail Sweep", "Shadow Dash", "Tail Spike Fan"), m3);
        moves(NargacugaEntity.class, "", SMOKE, "g_tail_slam=Tail Guillotine", "g_flip_slam=Shadow Backflip", "g_lunge_bite=Night Lunge");
        Hunt.enable(RhenokaikaEntity.class, "", 0x4A2A1A, new SignatureTheme("rhenokaika", "").fx(ROCK, 0x8A6A4A).burst(Burst.ROCK, 3.0, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 2))
                .build("g_enrage_roar", 45, SoundEvents.RAVAGER_ROAR).regrow("shell").parts("head", "shell", 0.07F).power(700, 0.1F, 2.2, SoundEvents.DEEPSLATE_BREAK)
                .gated("Quill Barrage").reads("Tail Whip", "Tail Whip", "Horn Rush", "Quill Barrage"), m3);
        moves(RhenokaikaEntity.class, "", ROCK, "g_claw_combo=Pincer Pair", "g_tail_slam=Tail Smash", "g_lunge_bite=Horn Snap");
        Hunt.enable(TetsucabraEntity.class, "", 0x5A3A1A, new SignatureTheme("tetsucabra", "").fx(MUD, 0x7A5A3A).burst(Burst.ROCK, 3.2, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 2))
                .build("g_rest_down", 45, SoundEvents.ROOTED_DIRT_BREAK).regrow("tusks").parts("tusks", "tusks", 0.06F).power(700, 0.1F, 0, SoundEvents.RAVAGER_STEP)
                .gated("Mud Spit").reads(null, "Slam Quake", "Tusk Charge", "Mud Spit"), m3);
        // GROID 0.267: Tetsucabra's own kit carries its theme moves
        Hunt.enable(UragaanEntity.class, "", 0x5A1A0A, new SignatureTheme("uragaan", "").fx(LAVA, 0xFF6A1A).burst(Burst.FLAME, 3.4, BURN)
                .build("g_rest_down", 50, SoundEvents.LAVA_AMBIENT).regrow("chin").parts("chin", "chin", 0.07F).power(800, 0.05F, 2.6, SoundEvents.GENERIC_EXPLODE)
                .gated("Boulder Toss").reads(null, "Rock Bash", "Chin Quake", "Boulder Toss"), m3);
        // GROID 0.268: Uragaan's own kit carries its theme moves
        ;
        Hunt.enable(ZamtriosEntity.class, "", 0x1A2A4A, new SignatureTheme("zamtrios", "").fx(SNOW, 0xBFE8FF).burst(Burst.FROST, 3.2, FREEZE)
                .build("g_rest_down", 50, SoundEvents.POWDER_SNOW_PLACE).regrow("head_ice", "body_ice").parts("head", "body_ice", 0.07F).power(800, 0.08F, 2.4, SoundEvents.GLASS_BREAK)
                .gated("Ice Shard Barrage", "Freezing Breath").reads(null, "Belly Crush", "Slide Charge", "Ice Shard Barrage"), m3);
        moves(ZamtriosEntity.class, "", SNOW, "g_hop_slam=Belly Drop", "g_lunge_bite=Shark Lunge", "g_claw_combo=Ice Claws");
        // 0.255: the second batch
        Hunt.enable(BlangongaEntity.class, "", 0x2A3A5A, new SignatureTheme("blangonga", "").fx(SNOW, 0xCFE8FF).burst(Burst.FROST, 3.0, FREEZE)
                .build("g_rest_down", 45, SoundEvents.POWDER_SNOW_STEP).regrow("mane").parts("head", "mane", 0.07F).power(700, 0.12F, 0, SoundEvents.POLAR_BEAR_WARNING)
                .gated("Permafrost Slam").reads("Fang Rush", "Frost Pounce", "Fang Rush", "Permafrost Slam"), m3);
        // GROID 0.264: Blangonga's own kit carries its theme moves
        Hunt.enable(KhezuEntity.class, "", 0x3A3A5A, new SignatureTheme("khezu", "").fx(SPARK, 0xE8E060).burst(Burst.SHADOW, 2.6, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 2))
                .build("g_enrage_roar", 40, SoundEvents.LIGHTNING_BOLT_THUNDER).parts("head", "tail_tip", 0.05F).power(600, 0.15F, 0, SoundEvents.LIGHTNING_BOLT_IMPACT)
                .gated("Thunder Nova").reads("Static Leap", "Shock Rush", "Thunder Bolts", "Thunder Nova"), m3);
        Hunt.enable(DeepSeaSomnacanthEntity.class, "", 0x1A2A4A, new SignatureTheme("somnacanth", "").fx(SPLASH, 0x5A8AFF).burst(Burst.WATER, 3.0, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 1))
                .build("g_enrage_roar", 45, SoundEvents.GUARDIAN_AMBIENT).parts("head", "head", 0.06F).power(700, 0.1F, 0, SoundEvents.GENERIC_SPLASH)
                .gated("Tidal Slam").reads("Tail Cyclone", "Belly Flop", null, "Tidal Slam"), m3);
        moves(DeepSeaSomnacanthEntity.class, "", SPLASH, "g_tail_slam=Tail Splash", "g_lunge_bite=Water Snap");
        Hunt.enable(PlesiothEntity.class, "", 0x1A3A4A, new SignatureTheme("plesioth", "").fx(SPLASH, 0x5AA0FF).burst(Burst.WATER, 3.0, eff(MobEffects.MOVEMENT_SLOWDOWN, 3, 1))
                .build("g_enrage_roar", 45, SoundEvents.GUARDIAN_AMBIENT).parts("head", "head", 0.06F).power(700, 0.1F, 0, SoundEvents.GENERIC_SPLASH)
                .gated("Water Jet").reads("Tail Cyclone", "Belly Flop", null, "Water Jet"), m3);
        moves(PlesiothEntity.class, "", SPLASH, "g_tail_slam=Tail Splash", "g_lunge_bite=Water Snap");

        // ---- MHEF and Dinosauria
        Hunt.enable(com.groid.cinematics.added.mhef.MhefAnjanath.class, "", 0x7A1A0A, new SignatureTheme("mhef_anjanath", "").fx(FLAME, 0xFF7A2A).burst(Burst.FLAME, 2.6, BURN)
                .build("g_enrage_roar", 45, SoundEvents.BLAZE_AMBIENT).gains(6, 0.3F).parts("head", "head", 0.05F).power(700, 0.12F, 2.0, SoundEvents.BLAZE_SHOOT), m3);
        moves(com.groid.cinematics.added.mhef.MhefAnjanath.class, "", FLAME, "g_lunge_bite=Jaw Lunge", "g_tail_slam=Tail Crash");
        Hunt.enable(com.groid.cinematics.added.mhef.MhefRathalos.class, "", 0x7A1010, new SignatureTheme("mhef_rathalos", "").fx(FLAME, 0xFF5A1A).burst(Burst.FLAME, 3.0, BURN)
                .build("g_enrage_roar", 50, SoundEvents.ENDER_DRAGON_GROWL).parts("head", "tail_tip", 0.05F).power(700, 0.12F, 2.0, SoundEvents.BLAZE_SHOOT), m3);
        // GROID 0.258: its own set has the backflip and the tail moves (BeastKits); no generated extras
        Hunt.enable(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, "", 0x6A0A0A, new SignatureTheme("torvosaurus", "").fx(ParticleTypes.DAMAGE_INDICATOR, 0xAA2020)
                .burst(Burst.ROCK, 2.8, eff(MobEffects.WEAKNESS, 5, 1)).build("g_enrage_roar", 40, SoundEvents.RAVAGER_ROAR).gains(8, 0.5F).parts("head", "head", 0.05F)
                .power(600, 0.2F, 0, SoundEvents.RAVAGER_ROAR), m3);
        moves(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, "", ParticleTypes.CRIT, "g_lunge_bite=Crushing Lunge", "g_tail_slam=Tail Swat");

        // ---- Antarchy's small ten (docs/beasts/ANTARCHY.md): wounds, breaks and reactions; they stand and fight (no flight, no rest), their brains wait while the Hunt holds them
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.stratoshark.StratosharkEntity.class, "", 0x7A1A1A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.basilisk.BasiliskEntity.class, "", 0x3A6A22, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity.class, "", 0x2A0A3A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.ManticoreEntity.class, "", 0x7A1A1A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.MantisEntity.class, "", 0x8AA02A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.HerculesBeetleEntity.class, "", 0x5A3A1A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity.class, "", 0xB0A030, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.SpitBugEntity.class, "", 0x6A8A2A, null, 1.0);
        Hunt.enable(com.groid.cinematics.added.antarchy.entity.SpringbugEntity.class, "", 0x5A7A2A, null, 1.0);
    }
}
