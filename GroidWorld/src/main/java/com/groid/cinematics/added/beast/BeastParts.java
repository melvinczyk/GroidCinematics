package com.groid.cinematics.added.beast;

import com.groid.cinematics.added.m3h.entity.*;
import com.groid.cinematics.added.unnamed.entity.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.entity.PartEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * GROID: a ported beast's hit zones (head, neck, body, legs, wings, tail), each a {@link BeastPart} on the bones of its own model, posed every tick from
 * the move it is playing ({@link BeastRig}), so a swung tail or a lowered head takes the hits where it is drawn. Like Tremorzilla's legs and tail, or
 * the Monster Expansion beasts' parts, but read from the model rather than placed by hand.
 * <ul>
 * <li>{@link Zone}: a weak zone takes {@link Zone#WEAK} times the damage (crit sparks), an armored one {@link Zone#ARMORED} (a clank and sparks), the
 * rest as dealt. The beast's own box takes no hits once it has parts: the crosshair finds the parts.</li>
 * <li>Breaking: a breakable zone that takes {@code breakAt} of its beast's health breaks: the beast flinches (held still {@link #FLINCH} ticks, its next
 * move put off), an armored zone's armor is gone for good (normal after), and the beast is enraged ({@link #enraged}).</li>
 * <li>Rage: {@link #RAGE} ticks after a break, and for good under 40% health: it recovers faster between moves ({@link BeastEngageGoal}) and its
 * clocks run faster ({@code UmCombat}, {@code M3hCombat}).</li>
 * <li>Hit from behind: it wheels round fast for a second ({@link #pivoting}).</li>
 * </ul>
 * Broken zones are kept in the beast's persistent data ({@code BeastBroken}).
 */
public final class BeastParts {
    public enum Zone {
        WEAK(1.5F), NORMAL(1.0F), ARMORED(0.45F);
        public final float mult;

        Zone(float mult) {
            this.mult = mult;
        }
    }

    /** A zone: the bones it covers, how it takes hits, and the share of its beast's health that breaks it (0: never). */
    public record Spec(String name, Zone zone, float breakAt, List<String> bones) {}

    /** A beast's layout: its model files, the renderer's scale, its zones. */
    record Layout(String geo, String anim, float scale, List<Spec> specs) {}

    public static final int FLINCH = 30, RAGE = 600;
    private static final Map<Class<?>, Layout> LAYOUTS = new IdentityHashMap<>();
    /** A beast's own flinch clip where its model has one (else the generated g_flinch). */
    private static final Map<Class<?>, String> FLINCH_CLIP = new IdentityHashMap<>();
    private static final Map<Class<?>, Field> ANIM_FIELD = new java.util.concurrent.ConcurrentHashMap<>();   // both sides, both threads

    private static Spec p(String name, Zone zone, float breakAt, String... bones) {
        return new Spec(name, zone, breakAt, List.of(bones));
    }

    private static void put(Class<?> c, String geo, String anim, float scale0, Spec... specs) {
        float scale = scale0 * BeastScale.of(c);
        LAYOUTS.put(c, new Layout(geo, anim, scale, List.of(specs)));
    }

    private static final Zone W = Zone.WEAK, N = Zone.NORMAL, A = Zone.ARMORED;

    static {
        String m = "m3h/", u = "um/";
        // M3H: heads are the weak points except where they wear their armor (Tetsucabra's tusks, Uragaan's chin, Bulldrome's tusks)
        put(ArzurosEntity.class, "geo/" + m + "arzurosremaster.geo.json", "animations/" + m + "arzurosremaster.animation.json", 1F,
                p("head", W, 0.12F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "body", "chest"), p("hips", N, 0, "pelvis"),
                p("right_arm", W, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", W, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"));
        put(BariothEntity.class, "geo/" + m + "bariothremaster.geo.json", "animations/" + m + "bariothremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "body", "chest"), p("hips", N, 0, "lowerbody"),
                p("right_wing", A, 0.08F, "rightwing", "rightwing2"), p("left_wing", A, 0.08F, "leftwing", "leftwing2"),
                p("right_arm", N, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", N, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", W, 0, "tail", "tail_b"), p("tail_tip", W, 0, "tail2", "tail2_b"));
        put(BasariosEntity.class, "geo/" + m + "basariosremaster.geo.json", "animations/" + m + "basariosremaster.animation.json", 1F,
                p("head", N, 0, "head", "mouth"), p("neck", N, 0, "neck", "neck2"), p("back", A, 0.12F, "body", "chest", "pelvis"),
                p("right_wing", A, 0.08F, "rightwing", "rightarm", "rightarm2", "rightfinger1", "rightfinger2", "rightfinger3"),
                p("left_wing", A, 0.08F, "leftwing", "leftarm", "leftarm2", "leftfinger1", "leftfinger2", "leftfinger3"),
                p("right_leg", W, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", W, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail", "tail_b"), p("tail_tip", N, 0, "tail2", "tail2_b"));
        put(BulldromeEntity.class, "geo/" + m + "bulldrome.geo.json", "animations/" + m + "bulldrome.animation.json", 1F,
                p("head", A, 0.15F, "head"), p("body", N, 0, "body", "chest", "pelvis"),   // 0.269: the re-rig cut the trunk into chest / body / pelvis
                p("front_legs", N, 0, "rightarm", "lowerrightarm", "leftarm", "lowerleftarm"), p("hind_legs", W, 0, "rightleg", "lowerrightleg", "leftleg", "lowerleftleg"));
        put(NargacugaEntity.class, "geo/" + m + "nargacugaremaster.geo.json", "animations/" + m + "nargacugaremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "body", "chest", "hips"),
                p("right_blade", A, 0.08F, "rightwingblade1", "rightwingblade2"), p("left_blade", A, 0.08F, "leftwingblade1", "leftwingblade2"),
                p("right_arm", W, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", W, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail", "tail_b"), p("tail_mid", N, 0, "tail2", "tail2_b"), p("tail_tip", A, 0.08F, "tail3", "spikes1", "spikes2", "spikes3", "spikes4"));
        // 0.255: the second batch
        put(BlangongaEntity.class, "geo/" + m + "blangongaremaster.geo.json", "animations/" + m + "blangongaremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("mane", A, 0.08F, "mane"), p("body", N, 0, "body", "chest"), p("hips", N, 0, "pelvis"),
                p("right_arm", N, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", N, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", W, 0, "tail", "tail2"));
        put(KhezuEntity.class, "geo/" + m + "khezuremaster.geo.json", "animations/" + m + "khezuremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw", "innerjaw", "innermouth"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "body", "chest", "body2"),
                p("right_wing", A, 0.08F, "rightwing"), p("left_wing", A, 0.08F, "leftwing"),
                p("right_arm", N, 0, "rightarm", "lowerrightarm"), p("left_arm", N, 0, "leftarm", "lowerleftarm"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail", "tail_b"), p("tail_mid", N, 0, "tail2", "tail2_b"), p("tail_tip", W, 0, "tail3"));
        put(DeepSeaSomnacanthEntity.class, "geo/" + m + "somnacanthremaster.geo.json", "animations/" + m + "somnacanthremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw", "ear1", "ear2", "fins1", "fins2", "fins3", "antennas"), p("neck", N, 0, "neck"), p("body", N, 0, "body"),
                p("right_arm", A, 0.08F, "rightarm", "lowerrightarm"), p("left_arm", A, 0.08F, "leftarm", "lowerleftarm"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail", "tail2"), p("tail_tip", W, 0, "tail3", "tailfin1", "tailfin2"));
        put(PlesiothEntity.class, "geo/" + m + "plesiothremaster.geo.json", "animations/" + m + "plesiothremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck"), p("body", N, 0, "body"),
                p("right_fin", A, 0.08F, "rightfin", "lowerrightfin", "lowerrightfin2"), p("left_fin", A, 0.08F, "leftfin", "lowerleftfin", "lowerleftfin2"),
                p("right_leg", W, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", W, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail"), p("tail_tip", N, 0, "tail2"));
        put(RhenokaikaEntity.class, "geo/" + m + "rhenokaikaremaster.geo.json", "animations/" + m + "rhenokaikaremaster.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("shell", A, 0.12F, "body", "chest", "pelvis"),
                p("right_claw", A, 0.08F, "rightarm", "lowerrightarm", "righthand"), p("left_claw", A, 0.08F, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail", "tail2"));
        put(TetsucabraEntity.class, "geo/" + m + "tetsucabraremaster.geo.json", "animations/" + m + "tetsucabraremaster.animation.json", 1F,
                p("tusks", A, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "body", "chest"), p("hips", N, 0, "pelvis"),
                p("right_arm", N, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", N, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", W, 0, "tail", "tail2"));
        put(UragaanEntity.class, "geo/" + m + "uragaanremaster.geo.json", "animations/" + m + "uragaanremaster.animation.json", 1F,
                p("chin", A, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "neck2"), p("back", A, 0.12F, "body", "chest", "pelvis"),
                p("right_arm", N, 0, "rightarm"), p("left_arm", N, 0, "leftarm"),
                p("right_leg", W, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", W, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", N, 0, "tail"), p("tail_tip", N, 0, "tail_b"));
        put(ZamtriosEntity.class, "geo/" + m + "zamtriosremaster.geo.json", "animations/" + m + "zamtriosremaster.animation.json", 1F,
                p("head", W, 0, "head", "jaw"), p("head_ice", A, 0.08F, "icearmor"), p("body", N, 0, "body", "belly", "chest", "chest_puff", "pelvis"), p("body_ice", A, 0.10F, "bodyicearmor"),
                p("right_arm", N, 0, "rightarm", "lowerrightarm", "righthand"), p("left_arm", N, 0, "leftarm", "lowerleftarm", "lefthand"),
                p("right_leg", N, 0, "rightleg", "lowerrightleg", "rightfoot"), p("left_leg", N, 0, "leftleg", "lowerleftleg", "leftfoot"),
                p("tail", W, 0, "tail1", "tail2"));
        // Unnamed Monster
        put(AnjanathEntity.class, "geo/" + u + "anjanath.geo.json", "animations/" + u + "anjanath.animation.json", 1.3F,
                p("head", W, 0.10F, "head", "upper_jaw", "down_jaw", "nostril"), p("neck", N, 0, "neck", "neck_down"),
                p("body", N, 0, "body"), p("hips", N, 0, "body2"),
                p("right_leg", N, 0, "right_leg", "right_leg2", "right_foot"), p("left_leg", N, 0, "left_leg", "left_leg2", "left_foot"),
                p("tail", N, 0, "tail"), p("tail_tip", W, 0, "tail2"));
        Spec[] barroth = {p("head", A, 0.10F, "head", "upper_jaw", "down_jaw", "decoration"), p("neck", N, 0, "neck", "neck2"),
                p("body", N, 0, "body", "chest"), p("hips", N, 0, "body2"),
                p("right_arm", W, 0, "right_arm", "right_arm2", "right_hand"), p("left_arm", W, 0, "left_arm", "left_arm2", "left_hand"),
                p("right_leg", N, 0, "right_leg", "right_leg2", "right_foot"), p("left_leg", N, 0, "left_leg", "left_leg2", "left_foot"),
                p("tail", W, 0, "tail"), p("tail_tip", W, 0, "tail2", "tail3")};
        put(BarrothEntity.class, "geo/" + u + "barroth.geo.json", "animations/" + u + "barroth.animation.json", 1.2F, barroth);
        put(JadeBarrothEntity.class, "geo/" + u + "barroth.geo.json", "animations/" + u + "barroth.animation.json", 1.3F, barroth);
        put(GreatGirrosEntity.class, "geo/" + u + "great_girros.geo.json", "animations/" + u + "great_girros.animation.json", 1.1F,
                p("head", W, 0.10F, "head", "upperjaw", "downjaw", "decoration", "decoration2"), p("neck", N, 0, "neck", "neck2", "neck_down"),
                p("body", N, 0, "body", "bone", "body2"), p("front_legs", N, 0, "front_left_leg", "front_left_leg2", "front_right_leg", "front_right_leg2"),
                p("hind_legs", N, 0, "back_left_leg", "back_left_leg2", "back_right_leg", "back_right_leg2"), p("tail", N, 0, "tail", "tail2"));
        put(GreatJagrasEntity.class, "geo/" + u + "great_jagras.geo.json", "animations/" + u + "great_jagras.animation.json", 1.4F,
                p("head", W, 0.10F, "head", "upper_jaw", "down_jaw"), p("neck", N, 0, "neck"), p("belly", W, 0, "body", "chest", "inflation"), p("hips", N, 0, "body2"),
                p("front_legs", N, 0, "front_left_leg", "front_left_leg2", "front_right_leg", "front_right_leg2"),
                p("hind_legs", N, 0, "back_left_leg", "back_left_leg2", "back_right_leg", "back_right_leg2"),
                p("tail", N, 0, "tail"), p("tail_tip", N, 0, "tail2", "tail3"));
        put(JyuratodusEntity.class, "geo/" + u + "jyuratodus.geo.json", "animations/" + u + "jyuratodus.animation.json", 1.1F,
                p("head", W, 0.10F, "head", "upperjaw", "downjaw", "left_headfin", "right_headfin"), p("neck", N, 0, "neck", "neck2", "neckdown"),
                p("mud_body", A, 0.12F, "body", "chest", "pelvis"), p("legs", N, 0, "left_leg", "left_leg2", "right_leg", "right_leg2"),
                p("tail", N, 0, "tail"), p("tail_tip", W, 0, "tail2"));
        put(RathalosEntity.class, "geo/" + u + "rathalos.geo.json", "animations/" + u + "rathalos.animation.json", 1.5F,
                p("head", W, 0.10F, "head", "upper_jaw", "down_jaw"), p("neck", N, 0, "neck"), p("body", N, 0, "body"), p("hips", N, 0, "body2"),
                p("right_wing", N, 0.08F, "right_wing", "right_wing2", "right_membrane", "right_membrane2"),
                p("left_wing", N, 0.08F, "left_wing", "left_wing2", "left_membrane", "left_membrane2"),
                p("right_leg", N, 0, "right_leg", "right_leg2"), p("left_leg", N, 0, "left_leg", "left_leg2"),
                p("tail", N, 0, "tail"), p("tail_tip", W, 0.06F, "tail2", "tail3"));
        // MHEF (CC0) and Dinosauria (added/mhef)
        put(com.groid.cinematics.added.mhef.MhefAnjanath.class, "geo/mhef/anjanath.geo.json", "animations/mhef/anjanath.animation.json", 1.0F,
                p("head", W, 0.10F, "Head_Main", "head", "nose", "Nose_Main", "Jaw"), p("neck", N, 0, "neck", "neck2"), p("body", N, 0, "Body2"), p("hips", N, 0, "body"),
                p("right_arm", N, 0, "Arm_right", "rightarm2"), p("left_arm", N, 0, "Arm_left", "leftarm2"),
                // GROID 0.252 re-rig (tools/rerig.py): the legs down to the toes, so a player under its feet stands in a zone
                p("right_leg", N, 0, "LegRight", "rightleg", "kneeright", "rightleg2", "ankleright", "feetleft", "toe_mid_r", "toe_out_r", "toe_in_r"),
                p("left_leg", N, 0, "LegLeft", "leftleg", "kneeleft", "leftleg2", "ankleleft", "feetright", "toe_mid_l", "toe_out_l", "toe_in_l"),
                p("tail", N, 0, "Tail1", "tail", "Tail_2", "Tail2"), p("tail_tip", W, 0.06F, "Tail_3", "tail3"));
        put(com.groid.cinematics.added.mhef.MhefRathalos.class, "geo/mhef/rathalos.geo.json", "animations/mhef/rathalos.animation.json", 0.85F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "Neck", "neck2"), p("body", N, 0, "body", "chest", "pelvis"),   // GROID 0.258: the re-rig's bones
                p("right_wing", N, 0.08F, "rightarm", "righteibow", "rightwingfinger", "rightwingtalon", "rightwingmembrane1", "rightwingmembrane3", "rightwingmembrane5", "rightwingmembrane7"),
                p("left_wing", N, 0.08F, "leftarm", "lefteibow", "leftwingfinger", "leftwingtalon", "leftwingmembrane1", "leftwingmembrane3", "leftwingmembrane5", "leftwingmembrane7"),
                p("right_leg", N, 0, "legright", "kneeright", "ankleright", "feetright", "lfttoeright", "rhttoeright", "midtoeleft2"),
                p("left_leg", N, 0, "legleft", "kneeleft", "ankleleft", "feetleft", "lfttoeleft", "rhttoeleft", "midtoeleft"),
                p("tail", N, 0, "tail1horizontal", "tail1b", "tail2"), p("tail_tip", W, 0.06F, "tail2b", "tail3"));
        put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, "geo/dino/torvosaurus.geo.json", "animations/dino/torvosaurus.animation.json", 1.1F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck"), p("body", N, 0, "body"),
                p("right_arm", N, 0, "armright", "elbowright"), p("left_arm", N, 0, "armleft", "elbowleft"),
                p("right_leg", N, 0, "legright", "kneeright", "feetright"), p("left_leg", N, 0, "legleft", "kneeleft", "feetleft"),
                p("tail", N, 0, "tail1"), p("tail_tip", W, 0.06F, "tail2"));
        FLINCH_CLIP.put(com.groid.cinematics.added.mhef.MhefAnjanath.class, "knockout");   // their own stagger, hand-made, over the generated one
        FLINCH_CLIP.put(com.groid.cinematics.added.mhef.DinoTorvosaurus.class, "knockout");
        Spec[] zinogre = {p("head", W, 0.10F, "head", "upperjaw", "lowerjaw", "ear", "ear2"), p("neck", N, 0, "neck", "neck2"),   // 0.256: the re-rig's bones
                p("back", A, 0.10F, "bone", "chest"), p("hips", N, 0, "body2"),
                p("front_right_leg", W, 0, "front_right_leg", "front_right_leg2", "front_right_foot"),
                p("front_left_leg", W, 0, "front_left_leg", "front_left_leg2", "front_left_foot"),
                p("hind_right_leg", N, 0, "back_right_leg", "back_right_leg2", "back_right_foot"),
                p("hind_left_leg", N, 0, "back_left_leg", "back_left_leg2", "back_left_foot"),
                p("tail", N, 0, "tail", "tail_b"), p("tail_tip", N, 0.06F, "tail2", "tail2_b", "decorationtail", "decorationtail2")};
        put(ZinogreEntity.class, "geo/" + u + "zinogre.geo.json", "animations/" + u + "zinogre.animation.json", 1.4F, zinogre);
        put(StygianZinogreEntity.class, "geo/" + u + "zinogre.geo.json", "animations/" + u + "zinogre.animation.json", 1.45F, zinogre);
        // Antarchy's ten small beasts (GROID, docs/beasts/ANTARCHY.md "The Hunt for the small ten"): their own geo and clips, zones on their own bones
        String an = "antarchy/";
        put(com.groid.cinematics.added.antarchy.entity.stratoshark.StratosharkEntity.class, "geo/" + an + "stratoshark.geo.json", "animations/" + an + "stratoshark.animation.json", 1F,
                p("head", W, 0.12F, "head", "jaw", "halo"), p("body", N, 0, "torso"),
                p("right_wing", N, 0.10F, "right_wing", "right_wing2", "right_wing_back", "right_wing_back2", "right_fin"),
                p("left_wing", N, 0.10F, "left_wing", "left_wing2", "left_wing_back", "left_wing_back2", "left_fin"), p("tail", W, 0.10F, "tail", "tail2"));
        put(com.groid.cinematics.added.antarchy.entity.basilisk.BasiliskEntity.class, "geo/" + an + "basilisk.geo.json", "animations/" + an + "basilisk.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw", "eye_brow_r", "eye_brow_l", "tongue", "tongue_2", "tongue_3"), p("neck", N, 0, "neck", "neck_1", "neck_2", "neck_3"),
                p("body", N, 0, "upper_body", "Basilisk"), p("tail", N, 0, "tail", "tail_2"), p("tail_tip", W, 0.08F, "tail_3", "tail_4", "tail_5"));
        put(com.groid.cinematics.added.antarchy.entity.nightmare.NightmareEntity.class, "geo/" + an + "nightmare.geo.json", "animations/" + an + "nightmare.animation.json", 1.15F,
                p("head", W, 0.10F, "head", "jaw"), p("neck", N, 0, "neck", "spike2"), p("body", N, 0, "body", "torso", "spike"),
                p("right_wing", A, 0.08F, "R_Wing", "R_Wing2", "R_Wing3"), p("left_wing", A, 0.08F, "L_Wing", "L_Wing2", "L_Wing3"),
                p("right_leg", N, 0, "R_Tight", "R_leg", "R_foot"), p("left_leg", N, 0, "L_Tight", "L_leg", "L_foot"),
                p("tail", N, 0, "Tail", "Tail2"), p("tail_tip", W, 0.06F, "Tail3"));
        put(com.groid.cinematics.added.antarchy.entity.ManticoreEntity.class, "geo/" + an + "manticore.geo.json", "animations/" + an + "manticore.animation.json", 1F,
                p("head", W, 0.10F, "head", "jaw"), p("body", N, 0, "body", "torso"),
                p("right_wing", A, 0.08F, "right_wing", "right_wing2", "right_wing3"), p("left_wing", A, 0.08F, "left_wing", "left_wing2", "left_wing3"),
                p("front_right_leg", N, 0, "right_leg"), p("front_left_leg", N, 0, "left_leg"),
                p("hind_right_leg", N, 0, "back_leg_right"), p("hind_left_leg", N, 0, "back_leg_left"),
                p("tail", N, 0, "tail", "tail2"), p("tail_tip", W, 0.08F, "tail3", "sting"));
        put(com.groid.cinematics.added.antarchy.entity.MantisEntity.class, "geo/" + an + "mantis.geo.json", "animations/" + an + "mantis.animation.json", 1.25F,
                p("head", W, 0.10F, "head", "rightJaw", "leftJaw", "rightAntenna", "rightAntennaBend", "leftAntenna", "leftAntennaBend"), p("neck", N, 0, "neck"),
                p("body", N, 0, "body", "waist"), p("abdomen", N, 0, "abdomen"),
                p("right_wing", A, 0.08F, "rightUpperWing", "rightLowerWing"), p("left_wing", A, 0.08F, "leftUpperWing", "leftLowerWing"),
                p("right_arm", W, 0.08F, "rightArm", "rightElbow", "rightClaw"), p("left_arm", W, 0.08F, "leftArm", "leftElbow", "leftClaw"),
                p("front_right_leg", N, 0, "frontRightLeg", "frontRightKnee", "frontRightFoot"), p("front_left_leg", N, 0, "frontLeftLeg", "frontLeftKnee", "frontLeftFoot"),
                p("hind_right_leg", N, 0, "backRightLeg", "backRightKnee", "backRightFoot"), p("hind_left_leg", N, 0, "backLeftLeg", "backLeftKnee", "backLeftFoot"));
        put(com.groid.cinematics.added.antarchy.entity.HerculesBeetleEntity.class, "geo/" + an + "hercules_beetle.geo.json", "animations/" + an + "hercules_beetle.animation.json", 1F,
                p("horn", A, 0.10F, "head", "upper_mandibule", "lower_mandibule"), p("neck", N, 0, "neck", "basket_right", "basket_left"), p("body", N, 0, "body", "torso"),
                p("right_wing", A, 0.08F, "right_wingcase", "right_wing"), p("left_wing", A, 0.08F, "left_wingcase", "left_wing", "wingcase"),
                p("right_leg", N, 0, "right_leg", "right_leg2", "right_leg3"), p("left_leg", N, 0, "left_leg", "left_leg2", "left_leg3"));
        put(com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity.class, "geo/" + an + "emperor_scorpion.geo.json", "animations/" + an + "emperor_scorpion.animation.json", 1F,
                p("head", W, 0.10F, "head", "right_mandibule", "left_mandibule"), p("shell", A, 0.12F, "body", "torso"),
                p("right_claw", A, 0.08F, "right_arm", "right_arm2", "right_claw", "right_claw_open"), p("left_claw", A, 0.08F, "left_arm", "left_arm2", "left_claw", "left_claw_open"),
                p("right_legs", N, 0, "right_leg", "right_leg2", "right_leg3", "right_leg4", "right_leg_back", "right_leg_back2", "right_leg_back3", "right_leg_back4"),
                p("left_legs", N, 0, "left_leg", "left_leg2", "left_leg3", "left_leg4", "left_leg_back", "left_leg_back2", "left_leg_back3", "left_leg_back4"),
                p("tail", N, 0, "tail_base", "tail"), p("tail_tip", W, 0.08F, "tail2"));
        put(com.groid.cinematics.added.antarchy.entity.SpitBugEntity.class, "geo/" + an + "spit_bug.geo.json", "animations/" + an + "spit_bug.animation.json", 0.85F,
                p("head", W, 0.10F, "jaw", "rightEye", "leftEye", "rightGrip", "leftGrip"), p("body", N, 0, "body"),
                p("front_right_leg", N, 0, "frontRightThigh", "frontRightKnee", "frontRightLeg", "frontRightFoot"), p("front_left_leg", N, 0, "frontLeftThigh", "frontLeftKnee", "frontLeftLeg", "frontLeftFoot"),
                p("hind_right_leg", N, 0, "backRightThigh", "backRightKnee", "backRightLeg", "backRightFoot"), p("hind_left_leg", N, 0, "backLeftThigh", "backLeftKnee", "backLeftLeg", "backLeftFoot"));
        put(com.groid.cinematics.added.antarchy.entity.SpringbugEntity.class, "geo/" + an + "springbug.geo.json", "animations/" + an + "springbug.animation.json", 1F,
                p("head", W, 0.10F, "right_eye", "left_eye", "rightGrip", "leftGrip", "rightAntenna", "leftAntenna"), p("body", N, 0, "body", "torso"),
                p("right_arm", N, 0, "rightArm", "rightElbow", "rightClaw"), p("left_arm", N, 0, "leftArm", "leftElbow", "leftClaw"),
                p("front_right_leg", N, 0, "frontRightThigh", "frontRightKnee", "frontRightLeg", "frontRightFoot"), p("front_left_leg", N, 0, "frontLeftThigh", "frontLeftKnee", "frontLeftLeg", "frontLeftFoot"),
                p("hind_right_leg", W, 0, "backRightThigh", "backRightKnee", "backRightLeg", "backRightFoot"), p("hind_left_leg", W, 0, "backLeftThigh", "backLeftKnee", "backLeftLeg", "backLeftFoot"));
        put(PopoEntity.class, "geo/" + m + "poporemaster.geo.json", "animations/" + m + "poporemaster.animation.json", 1F,
                p("head", W, 0.12F, "head", "jaw"), p("neck", N, 0, "neck"), p("body", N, 0, "body", "lowerbody"),
                p("right_arm", N, 0, "rightarm"), p("left_arm", N, 0, "leftarm"), p("right_leg", N, 0, "rightleg"), p("left_leg", N, 0, "leftleg"));
        // 0.346: the calamities (KOTM): generic zones by body plan; the renderer scale is each beast's own
        put(com.groid.cinematics.added.kotm.vissiyah.VissiyahEntity.class, "geo/kotm/kc/vissiyah.geo.json", "animations/kotm/kc/vissiyah.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "jaw"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "upper_body", "lower_body"),
                p("right_arm", N, 0, "right_arm"),
                p("left_arm", N, 0, "left_arm"),
                p("right_leg", N, 0, "right_leg"),
                p("left_leg", N, 0, "left_leg"),
                p("right_wing", A, 0.08F, "r_wing", "right_wing", "bone"),
                p("left_wing", A, 0.08F, "l_wing", "left_wing", "bone2"),
                p("tail", N, 0, "tail", "tail_2", "tail_3"),
                p("tail_tip", W, 0.08F, "tail_4", "tail_5"));
        put(com.groid.cinematics.added.kotm.titanoserpant.TitanoserpantEntity.class, "geo/kotm/kom/titanoserpant.geo.json", "animations/kotm/kom/titanoserpant.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "lowerjaw"),
                p("neck", N, 0, "neck", "upperneck"),
                p("body", N, 0, "upperbody", "lowerbody"),
                p("left_arm", N, 0, "left_arm", "llowerarm", "lhand", "lfingure"),
                p("right_arm", N, 0, "right_arm", "rlowerarm", "rhand", "rfingures"),
                p("left_leg", N, 0, "left_leg", "llowerfoot", "lfoot", "llegfingure"),
                p("right_leg", N, 0, "right_leg", "rlowerleg", "rfoot", "rfootfonigure"),
                p("tail", N, 0, "tail", "tail2", "tail3", "tail4"),
                p("tail_tip", W, 0.08F, "tail5", "tail6", "tail7", "uplip", "fin", "botlip"));
        put(com.groid.cinematics.added.kotm.grugantuar.GrugantuarEntity.class, "geo/kotm/grug/grugantuar.geo.json", "animations/kotm/grug/grugantuar.animation.json", 1.2F,
                p("head", W, 0.12F, "head"),
                p("body", A, 0.12F, "upper_body", "right_rail", "right_top_lid", "right_bottom_lid", "left_rail", "left_top_lid", "left_bottom_lid"),
                p("right_arm", N, 0, "right_arm", "right_piston", "right_middle_arm", "right_hand"),
                p("left_arm", N, 0, "left_arm", "left_middle_arm", "left_hand"),
                p("right_leg", N, 0, "right_leg"),
                p("left_leg", N, 0, "left_leg"));
        put(com.groid.cinematics.added.kotm.anguirus.AnguirusEntity.class, "geo/kotm/kc/anguirus_fish.geo.json", "animations/kotm/kc/anguirus_fish.animation.json", 1.2F,
                p("head", W, 0.12F, "head", "mouth", "nose", "left_ear", "right_ear"),
                p("body", A, 0.12F, "body", "chest", "saddle"),
                p("tail", N, 0, "tail", "tail_2"),
                p("left_leg", N, 0, "left_leg", "left_leg2", "left_leg3"),
                p("right_leg", N, 0, "right_leg", "right_leg2", "right_leg3"));
        put(com.groid.cinematics.added.kotm.kinghog.KinghogEntity.class, "geo/kotm/kc/kinghog.geo.json", "animations/kotm/kc/kinghog.animation.json", 1.8F,
                p("head", W, 0.12F, "head", "right_ear", "left_ear"),
                p("body", N, 0, "body"),
                p("left_arm", N, 0, "left_arm"),
                p("right_arm", N, 0, "right_arm"),
                p("left_leg", N, 0, "left_leg"),
                p("right_leg", N, 0, "right_leg"));
        put(com.groid.cinematics.added.kotm.caligan.CaliganEntity.class, "geo/kotm/kom/caligan.geo.json", "animations/kotm/kom/caligan.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "r_mandible", "jaw", "l_mandible"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "upper_body", "lower_body"),
                p("right_arm", N, 0, "right_arm_1", "right_lower_arm_1", "right_arm", "lower_right_arm"),
                p("left_arm", N, 0, "left_arm_1", "left_lower_arm_1", "left_arm", "lower_left_arm"),
                p("fins", A, 0.08F, "fin", "fin2", "fin3"),
                p("tail", N, 0, "tail", "tail2", "tail3"),
                p("right_leg", N, 0, "right_leg", "right_calf", "right_lower_leg"),
                p("left_leg", N, 0, "left_leg", "left_calf", "left_lower_leg"));
        put(com.groid.cinematics.added.kotm.dragan.DraganEntity.class, "geo/kotm/sharp/thedragan.geo.json", "animations/kotm/sharp/thedragan.animation.json", 2.0F,
                p("head", W, 0.12F, "head", "lip", "jaw", "r_mandi", "l_mandi"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "upper_body", "lower_body"),
                p("left_wing", A, 0.08F, "left_wing"),
                p("right_wing", A, 0.08F, "right_wing"),
                p("left_arm", N, 0, "left_arm", "l_bow", "l_hand", "left_arm2", "l_bow2", "l_hand2", "l_saber2"),
                p("right_arm", N, 0, "right_arm", "r_bow", "r_hand", "right_arm2", "r_bow2", "r_hand2", "r_saber2"),
                p("tail", N, 0, "tail3", "tail2", "tail"),
                p("tail_tip", W, 0.08F, "tail_tip", "buzz_saw"));
        put(com.groid.cinematics.added.kotm.lucimus.LucimusEntity.class, "geo/kotm/kc/lucimus.geo.json", "animations/kotm/kc/lucimus.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "Jaw", "Laser", "fea1", "fea2", "fea3", "fea4", "fea5"),
                p("neck", N, 0, "neck4", "neck5"),
                p("body", N, 0, "upperhalf", "Belly", "lowerhalf"),
                p("left_arm", N, 0, "lshoulder", "l4arm", "lhand"),
                p("right_arm", N, 0, "rshoulder", "r4arm", "rhand"),
                p("right_leg", N, 0, "BottomRight", "brjoint1", "brjoint2", "brjoint3", "TopRight", "trjoint1", "trjoint2", "trjoint3"),
                p("left_leg", N, 0, "BottomLeft", "bljoint1", "bljoint2", "bljoint3", "TopLeft", "tljoint1", "tljoint2", "tljoint3"),
                p("tail", N, 0, "Tail1", "Tail2", "Tail3", "Tail4"));
        put(com.groid.cinematics.added.kotm.nostarion.NostarionEntity.class, "geo/kotm/kc/nostarioncompletecherry.geo.json", "animations/kotm/kc/nostarioncompletecherry.animation.json", 1.5F,
                p("head", W, 0.12F, "head", "Top", "Bottom", "left_ear", "right_ear", "left_antler", "right_antler"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "Torso", "Belly"),
                p("front_left_leg", N, 0, "left_leg", "left_knee"),
                p("front_right_leg", N, 0, "right_leg", "right_knee"),
                p("hind_left_leg", N, 0, "back_left_leg", "back_leg_knee"),
                p("hind_right_leg", N, 0, "back_right_leg", "back_right_knee"),
                p("tail", N, 0, "tail", "mana"));
        put(com.groid.cinematics.added.kotm.nectra.NectraEntity.class, "geo/kotm/sharp/nectra.geo.json", "animations/kotm/sharp/nectra.animation.json", 1.3F,
                p("head", W, 0.12F, "head", "left_antenna", "right_antenna"),
                p("body", N, 0, "body", "thorax"),
                p("left_wing", A, 0.08F, "left_wing", "left_low_wing"),
                p("right_wing", A, 0.08F, "right_wing", "right_low_wing"),
                p("front_right_leg", N, 0, "r_leg_1", "r_low_leg_1"),
                p("front_left_leg", N, 0, "l_leg_1", "l_low_leg_1"),
                p("hind_right_leg", N, 0, "r_leg_2", "r_low_leg_2", "r_leg_3", "r_low_leg_3"),
                p("hind_left_leg", N, 0, "l_leg_2", "l_low_leg_2", "l_leg_3", "l_low_leg_3"),
                p("tail", W, 0.1F, "stinger"));
        put(com.groid.cinematics.added.kotm.fishnectra.FishNectraEntity.class, "geo/kotm/kc/fish_nectra.geo.json", "animations/kotm/kc/fish_nectra.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "left_antenna", "right_antenna", "l_beam", "right_beam"),
                p("body", N, 0, "body", "thorax"),
                p("left_wing", A, 0.08F, "left_wing", "left_low_wing"),
                p("right_wing", A, 0.08F, "right_wing", "right_low_wing"),
                p("front_right_leg", N, 0, "r_leg_1", "r_low_leg_1"),
                p("front_left_leg", N, 0, "l_leg_1", "l_low_leg_1"),
                p("hind_right_leg", N, 0, "r_leg_2", "r_low_leg_2", "r_leg_3", "r_low_leg_3"),
                p("hind_left_leg", N, 0, "l_leg_2", "l_low_leg_2", "l_leg_3", "l_low_leg_3"),
                p("tail", W, 0.1F, "stinger"));
        put(com.groid.cinematics.added.kotm.titanosalmon.TitanosalmonEntity.class, "geo/kotm/earth/titanosalmon.geo.json", "animations/kotm/earth/titanosalmon.animation.json", 1.5F,
                p("head", W, 0.12F, "head", "jaw"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "body"),
                p("left_arm", N, 0, "left_arm"),
                p("right_arm", N, 0, "right_arm"),
                p("left_leg", N, 0, "left_leg"),
                p("right_leg", N, 0, "right_leg"),
                p("tail", N, 0, "tail", "tail2"),
                p("tail_tip", W, 0.08F, "tail3", "tail4"));
        put(com.groid.cinematics.added.kotm.skewdan.SkewdanEntity.class, "geo/kotm/kom/edit_skewdan.geo.json", "animations/kotm/kom/edit_skewdan.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "jaw", "Tounge", "left_ear", "right_ear"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "upperbody", "lowerbody"),
                p("left_arm", N, 0, "left_arm", "left_bow", "left_hand", "left_fingures"),
                p("right_arm", N, 0, "right_arm", "right_bow", "right_hand", "right_fingure"),
                p("left_wing", A, 0.08F, "left_wing"),
                p("right_wing", A, 0.08F, "right_wing"),
                p("left_leg", N, 0, "left_leg", "left_calf", "left_foot", "left_toe"),
                p("right_leg", N, 0, "right_leg", "right_calf", "right_foot", "right_toe"),
                p("tail", N, 0, "tail", "tail1", "tail2", "tail4"));
        put(com.groid.cinematics.added.kotm.grumpzilla.GrumpzillaEntity.class, "geo/kotm/kc/gumpzilla.geo.json", "animations/kotm/kc/gumpzilla.animation.json", 1.8F,
                p("head", W, 0.12F, "upper_jaw", "lower_jaw", "tounge", "bonetounge2"),
                p("neck", N, 0, "neck"),
                p("body", N, 0, "upper_body"),
                p("right_arm", N, 0, "right_arm"),
                p("left_arm", N, 0, "left_arm"),
                p("right_leg", N, 0, "right_leg", "right_knee"),
                p("left_leg", N, 0, "left_leg", "left_knee"),
                p("tail", N, 0, "tail", "tail2"),
                p("tail_tip", W, 0.08F, "tail3", "tail4"));
        put(com.groid.cinematics.added.kotm.anglopine.AnglopineEntity.class, "geo/kotm/earth/anglopine.geo.json", "animations/kotm/earth/anglopine.animation.json", 1.6F,
                p("head", W, 0.12F, "head", "horns", "horn", "jaw"),
                p("body", N, 0, "body"),
                p("tail", N, 0, "tail", "lower_tail"),
                p("left_arm", N, 0, "left_arm"),
                p("right_arm", N, 0, "right_arm"),
                p("left_leg", N, 0, "left_leg"),
                p("right_leg", N, 0, "right_leg"));
        put(com.groid.cinematics.added.kotm.jetoxuwar.JetOxuwarEntity.class, "geo/kotm/kc/oxuwar.geo.json", "animations/kotm/kc/oxuwar.animation.json", 1.0F,
                p("head", W, 0.12F, "head", "jaw"),
                p("body", N, 0, "upper_torso", "Body_2"),
                p("right_arm", N, 0, "right_arm", "right_elbow", "right_wrist"),
                p("left_arm", N, 0, "left_arm", "left_elbow", "left_wrist"),
                p("right_leg", N, 0, "right_leg", "right_knee"),
                p("left_leg", N, 0, "left_leg", "left_knee"));
    }

    private static AtomicInteger counter;

    /** Entity's id counter (a private static), found by type: the ids a beast's parts take must follow its own on both sides. */
    private static AtomicInteger counter() {
        if (counter == null)
            for (Field f : Entity.class.getDeclaredFields())
                if (f.getType() == AtomicInteger.class && java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                    try {
                        f.setAccessible(true);
                        counter = (AtomicInteger) f.get(null);
                    } catch (ReflectiveOperationException ignored) {}
        return counter;
    }

    /** GROID: a beast with boxes of its own (not zones) takes the run of ids after its own, as {@link #of} gives a beast's zones. */
    public static void claimIds(Mob mob, PartEntity<?>[] parts) {
        AtomicInteger c = counter();
        if (c == null) return;
        int id = c.getAndAdd(parts.length + 1) + 1;
        mob.setId(id);
        for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1);
    }

    private final Mob mob;
    private final Layout layout;
    private final BeastRig rig;
    private final BeastPart[] parts;
    /** GROID: the rupture meters (docs/proposals/ENDGAME_REWARDS.md section 9): a part's meter fills with what it is hit for and drains every tick. */
    private final Map<Spec, float[]> rupture = new HashMap<>();   // {meter, last tick it was hit}
    /** Ticks a meter holds before it drains; the window in which a second blow counts as a combo; the combo's bonus. */
    static final int RUPTURE_GRACE = 20, RUPTURE_COMBO = 40;
    static final float RUPTURE_BONUS = 1.25F;
    private String anim = "";
    private int animStart;

    private BeastParts(Mob mob, Layout layout, BeastRig rig) {
        this.mob = mob;
        this.layout = layout;
        this.rig = rig;
        List<BeastPart> list = new ArrayList<>();
        for (Spec s : layout.specs()) {
            float[] wh = rig.size(s.bones());
            float w = Mth.clamp(wh[0] * layout.scale() * 0.85F, 0.8F, 4.5F), h = Mth.clamp(wh[1] * layout.scale() * 0.9F, 0.7F, 4.5F);
            list.add(new BeastPart(mob, this, s, w, h));
        }
        this.parts = list.toArray(new BeastPart[0]);
    }

    /** Whether the beast class's model has this clip (its layout's animation file); false for a class with no layout. */
    public static boolean hasClip(Class<?> c, String clip) {
        Layout l = LAYOUTS.get(c);
        BeastRig r = l == null ? null : BeastRig.of(l.geo(), l.anim());
        return r != null && r.has(clip);
    }

    /** The zones for a beast, or null for one with none (or whose model will not read): call from its field initializer. */
    public static BeastParts of(Mob mob) {
        Layout l = LAYOUTS.get(mob.getClass());
        if (l == null) return null;
        BeastRig rig = BeastRig.of(l.geo(), l.anim());
        if (rig == null) return null;
        BeastParts bp = new BeastParts(mob, l, rig);
        AtomicInteger c = counter();
        if (c != null) {   // as the Ender Dragon does: it and its parts take a run of ids (its setId override is not live yet)
            int id = c.getAndAdd(bp.parts.length + 1) + 1;
            mob.setId(id);
            bp.setIds(id);
        }
        return bp;
    }

    public PartEntity<?>[] parts() {
        return this.parts;
    }

    public void setIds(int id) {
        for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
    }

    // GROID: the Hunt reads the layout by index
    int size() {
        return this.parts.length;
    }

    Spec spec(int i) {
        return this.parts[i].spec;
    }

    /** The middle of the part named {@code name} where it is posed now, or null. */
    public Vec3 at(String name) {
        for (BeastPart p : this.parts) if (p.spec.name().equals(name)) return p.getBoundingBox().getCenter();
        return null;
    }

    /** The box of the part named {@code name} where it is posed now, or null. */
    public net.minecraft.world.phys.AABB box(String name) {
        for (BeastPart p : this.parts) if (p.spec.name().equals(name)) return p.getBoundingBox();
        return null;
    }

    int index(Spec s) {
        for (int i = 0; i < this.parts.length; i++) if (this.parts[i].spec == s) return i;
        return -1;
    }

    Zone zone(Spec s) {
        return s.zone() == Zone.ARMORED && broken(s) ? Zone.NORMAL : s.zone();
    }

    boolean broken(Spec s) {
        return this.mob.getPersistentData().getCompound("BeastBroken").getBoolean(s.name());
    }

    public static BeastParts get(Entity e) {
        return e instanceof BeastPartsHolder h ? h.groid$parts() : null;
    }

    /** Implemented by every beast with zones (its field holds them). */
    public interface BeastPartsHolder extends software.bernie.geckolib.animatable.GeoEntity {
        BeastParts groid$parts();

        /**
         * GROID: bones no controller drives ease back to rest over this many ticks (GeckoLib's default 1). A move's clip ends a frame or two before
         * the movement controller takes the body again: at 1 tick the whole pose popped toward its rest shape in that gap, then blended into the idle,
         * a snap at the end of every attack. docs/MOB_ART.md, pitfall 25.
         */
        @Override
        default double getBoneResetTime() {
            return BeastGait.BONE_RESET;
        }
    }

    /** Both sides, each tick: pose the zones from the move it is playing. */
    public static void tick(LivingEvent.LivingTickEvent event) {
        BeastParts bp = get(event.getEntity());
        if (bp == null) return;
        bp.place();
        if (!bp.mob.level().isClientSide()) {
            var d = bp.mob.getPersistentData();
            if (d.getInt("BeastRage") > 0) d.putInt("BeastRage", d.getInt("BeastRage") - 1);
            if (d.getInt("BeastPivot") > 0) d.putInt("BeastPivot", d.getInt("BeastPivot") - 1);
        }
    }

    private String playing() {
        return playing(this.mob);
    }

    /** The move animation an M3H or Unnamed beast is playing ({@code animationprocedure}: "empty" or "" between moves). */
    public static String playing(Entity e) {
        if (e == null) return "";
        if (e instanceof com.groid.cinematics.added.kotm.KotmBeast kb) return kb.groid$actionClip();
        Field f = ANIM_FIELD.computeIfAbsent(e.getClass(), c -> {
            try {
                return c.getField("animationprocedure");
            } catch (NoSuchFieldException ex) {
                return null;
            }
        });
        try {
            Object v = f == null ? null : f.get(e);
            return v == null ? "" : v.toString();
        } catch (IllegalAccessException ex) {
            return "";
        }
    }

    /** GROID: sets its {@code animationprocedure} (the move it is playing, "empty" between), the field the original mods' code reads. */
    public static void setPlaying(Entity e, String clip) {
        Field f = ANIM_FIELD.computeIfAbsent(e.getClass(), c -> {
            try {
                return c.getField("animationprocedure");
            } catch (NoSuchFieldException ex) {
                return null;
            }
        });
        try {
            if (f != null) f.set(e, clip);
        } catch (IllegalAccessException ignored) {}
    }

    /** Length in seconds of one of this beast's clips (its geo's animation file), 0 if it has none or no zones. */
    public static float clipSeconds(Entity e, String clip) {
        BeastParts bp = get(e);
        return bp == null ? 0F : bp.rig.length(clip);
    }

    /** One of the ported beasts with zones. */
    public static boolean isBeast(Entity e) {
        return e != null && LAYOUTS.containsKey(e.getClass());
    }

    private String loop(String base) {
        String full = this.layout.geo().startsWith("geo/um/") ? "animation." + this.layout.geo().replaceAll(".*/|\\.geo\\.json", "") + "." + base : base;
        return this.rig.has(full) ? full : null;
    }

    private void place() {
        String a = this.playing();
        if (!a.equals(this.anim)) {
            this.anim = a;
            this.animStart = this.mob.tickCount;
        }
        int started = BeastAnim.startTick(this.mob);   // GROID: the state machine's start: a move played twice in a row restarts its zones
        if (started >= 0) this.animStart = started;
        boolean kotm = this.mob instanceof com.groid.cinematics.added.kotm.KotmBeast;
        if (kotm && !a.isEmpty()) this.animStart = ((com.groid.cinematics.added.kotm.KotmBeast) this.mob).groid$actionStart();
        String use;
        float time;
        float tempo = kotm ? 1F : (float) com.groid.cinematics.added.m3h.M3hCombat.TEMPO;   // the KOTM calamities play at 1   // both families' moves play at 1.3
        String hunt = Hunt.zoneClip(this.mob);   // GROID: the Hunt's reaction, or its lying, sleeping loop
        if (hunt != null && this.rig.has(hunt) && Hunt.zoneLoop(this.mob)) {
            use = hunt;
            time = (this.mob.tickCount / 20F) % Math.max(0.05F, this.rig.length(hunt));
        } else if (hunt != null && this.rig.has(hunt) && (this.mob.tickCount - Hunt.zoneClipStart(this.mob)) * tempo / 20F <= this.rig.length(hunt)) {
            use = hunt;
            time = (this.mob.tickCount - Hunt.zoneClipStart(this.mob)) * tempo / 20F;
        } else if (this.rig.has(a) && (this.mob.tickCount - this.animStart) * tempo / 20F <= this.rig.length(a)) {
            use = a;
            time = (this.mob.tickCount - this.animStart) * tempo / 20F;
        } else {
            // GROID: the clip its gait plays (trot, strafe, turn, limp, the idles), tracked on the server too, so the zones step with the legs
            String[] g = BeastGait.current(this.mob);
            use = g != null && this.rig.has(g[0]) ? g[0] : this.mob.walkAnimation.isMoving() ? loop("walk") : loop("idle");
            if (use == null) use = loop("idle");
            float len = use == null ? 1F : Math.max(0.05F, this.rig.length(use));
            time = g != null && use != null && use.equals(g[0]) ? (float) (Double.parseDouble(g[1]) % len) : (this.mob.tickCount / 20F) % len;
        }
        Map<String, Matrix4f> memo = new HashMap<>();
        float yaw = this.mob.yBodyRot;
        double cos = Math.cos(Math.toRadians(180 - yaw)), sin = Math.sin(Math.toRadians(180 - yaw));
        float s = this.layout.scale();
        for (BeastPart p : this.parts) {
            Vector3f c = this.rig.centre(p.spec.bones(), use, time, memo);
            if (c == null) c = new Vector3f(0F, this.mob.getBbHeight() / 2F / s, 0F);   // a zone with no cubes: its beast's middle
            // the renderer: turn 180 - yaw about Y, then its scale (GeoEntityRenderer)
            double lx = c.x * s, ly = c.y * s, lz = c.z * s;
            double wx = lx * cos + lz * sin, wz = -lx * sin + lz * cos;
            Vec3 at = this.mob.position().add(wx, ly - p.getBbHeight() / 2.0, wz);
            p.xo = p.getX();
            p.yo = p.getY();
            p.zo = p.getZ();
            p.xOld = p.getX();
            p.yOld = p.getY();
            p.zOld = p.getZ();
            p.setPos(at);
        }
    }

    /** A hit on a zone: scaled, shown, counted toward its break, passed to the beast. */
    boolean hit(BeastPart part, DamageSource source, float amount) {
        if (this.mob.level().isClientSide()) return false;
        // GROID 0.262: a beast's own blows, shots and thrown things never land on its own parts (its re-rigged body reaches round its mouth and tail)
        if (source.getEntity() == this.mob || source.getDirectEntity() == this.mob
                || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile pj && pj.getOwner() == this.mob) return false;
        Zone z = this.zone(part.spec);
        float dealt = amount * z.mult * Hunt.incoming(this.mob, part);   // the Hunt: an ambush, an opening, the beast's theme
        Hunt.PART.set(part);   // the Hunt counts the blow to this part (Hunt.damaged, after armor)
        boolean landed;
        try {
            landed = this.mob.hurt(source, dealt);
        } finally {
            Hunt.PART.remove();
        }
        if (!landed) return false;
        ServerLevel level = (ServerLevel) this.mob.level();
        Vec3 at = part.getBoundingBox().getCenter();
        if (z == Zone.WEAK) {
            level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 10, 0.4, 0.4, 0.4, 0.3);
            com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.SPARK, at, 0xFFD54A, 2.4F, 0);   // a weak point: gold
            level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.0F, 0.9F);
        } else if (z == Zone.ARMORED) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 8, 0.3, 0.3, 0.3, 0.15);
            com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.SPARK, at, 0xC8D8FF, 1.4F, 0);   // armour rings: small, pale
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 0.35F, 1.7F);
        }
        Entity by = source.getEntity();
        if (by != null) {   // struck from behind: it wheels round
            Vec3 f = BeastBody.forward(this.mob), to = by.position().subtract(this.mob.position()).multiply(1, 0, 1);
            if (to.lengthSqr() > 1.0E-3 && f.dot(to.normalize()) < -0.3) this.mob.getPersistentData().putInt("BeastPivot", 20);
        }
        if (!this.broken(part.spec) && (part.spec.breakAt() > 0 || Hunt.kind(part.spec.name()) != Hunt.Kind.BODY) && this.fillRupture(part.spec, dealt * BeastAddon.breakMult(source.getEntity(), this.mob)))
            this.breakPart(part, level, at, source.getEntity());
        return true;
    }

    /**
     * The rupture meter: the reference is a beast that would die in 60 s (max health / 60 per second). A part's meter holds 4 seconds of it, drains half a
     * second of it each second after a {@link #RUPTURE_GRACE} grace, and a blow within {@link #RUPTURE_COMBO} ticks of the last fills {@link #RUPTURE_BONUS} times
     * as much: a part breaks only under fast, hard, unbroken pressure, never from chip damage over a long fight. True when this blow filled it.
     */
    private boolean fillRupture(Spec s, float dealt) {
        float ref = this.mob.getMaxHealth() / 60F;
        float[] r = this.rupture.computeIfAbsent(s, k -> new float[] {0F, -1000F});
        int now = this.mob.tickCount;
        float since = now - r[1];
        if (since > RUPTURE_GRACE) r[0] = Math.max(0F, r[0] - (since - RUPTURE_GRACE) * ref * 0.5F / 20F);
        r[0] += dealt * (since <= RUPTURE_COMBO ? RUPTURE_BONUS : 1F);
        r[1] = now;
        if (r[0] < ref * 4F) return false;
        this.rupture.remove(s);
        return true;
    }

    /** Dev (/groid beastpart break): breaks the part named {@code name} as {@code by} would, or says why not. */
    String devBreak(String name, Entity by) {
        if (!(this.mob.level() instanceof ServerLevel level)) return "client";
        for (BeastPart p : this.parts)
            if (p.spec.name().equals(name)) {
                if (this.broken(p.spec)) return "already broken";
                this.breakPart(p, level, p.getBoundingBox().getCenter(), by);
                return null;
            }
        StringBuilder b = new StringBuilder("no part '" + name + "'; it has:");
        for (BeastPart p : this.parts) b.append(' ').append(p.spec.name()).append(this.broken(p.spec) ? "(broken)" : "");
        return b.toString();
    }

    /** GROID (the Hunt): breaks a part whose wounds have run out (a leg, a wing, the tail: parts with no break share of their own). */
    void forceBreak(Spec s) {
        if (!(this.mob.level() instanceof ServerLevel level) || this.broken(s)) return;
        for (BeastPart p : this.parts)
            if (p.spec == s) {
                this.breakPart(p, level, p.getBoundingBox().getCenter(), null);
                return;
            }
    }

    private void breakPart(BeastPart part, ServerLevel level, Vec3 at, Entity by) {
        var tag = this.mob.getPersistentData().getCompound("BeastBroken");
        tag.putBoolean(part.spec.name(), true);
        this.mob.getPersistentData().put("BeastBroken", tag);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DRIPSTONE_BLOCK.defaultBlockState()), at.x, at.y, at.z, 40, 0.6, 0.6, 0.6, 0.2);
        com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.CROSS, at, 0xFFFFFF, 6F, 0);   // a part broken: an X cut across it
        com.groid.cinematics.added.beast.fx.Cfx.spawn(level, com.groid.cinematics.added.beast.fx.Cfx.Kind.CLASH, at, 0xFFE8B0, 5F, 0);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, SoundSource.HOSTILE, 1.0F, 0.7F);
        BeastLoot.partBroken(this.mob, part.spec, by);   // the part drops to whoever broke it
        if (Hunt.enabled(this.mob)) {   // the Hunt reels it, limps it, takes the part's moves away
            this.mob.getPersistentData().putInt("BeastRage", RAGE);
            Hunt.broke(this.mob, part.spec);
            return;
        }
        // the flinch: held still, its next move put off (both families' clocks wait while it is held)
        this.mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FLINCH, 12, false, false));
        this.mob.getPersistentData().putInt("BeastRage", RAGE);
        String flinch = this.layout.geo().startsWith("geo/um/") ? "animation." + this.layout.geo().replaceAll(".*/|\\.geo\\.json", "") + ".g_flinch" : "g_flinch";
        flinch = FLINCH_CLIP.getOrDefault(this.mob.getClass(), flinch);
        if (this.rig.has(flinch) && !BeastKit.active(this.mob)) BeastKit.play(this.mob, flinch);   // GROID 0.199: and it shows it (tools/gen_beast_anims.py)
    }

    /** Enraged: a zone broken lately, or under 40% health. */
    public static boolean enraged(Entity e) {
        return e instanceof Mob m && (m.getPersistentData().getInt("BeastRage") > 0 || m.getHealth() < m.getMaxHealth() * 0.4F);
    }

    /** Hit from behind in the last second: turn fast. */
    public static boolean pivoting(Entity e) {
        return e.getPersistentData().getInt("BeastPivot") > 0;
    }

    /** A zone's name and how it takes hits, for the test log. */
    public String describe() {
        StringBuilder b = new StringBuilder();
        for (BeastPart p : this.parts)
            b.append(String.format("%s[%s %.1fx%.1f @%.1f,%.1f,%.1f] ", p.spec.name(), this.zone(p.spec), p.getBbWidth(), p.getBbHeight(),
                    p.getX() - this.mob.getX(), p.getY() - this.mob.getY(), p.getZ() - this.mob.getZ()));
        return b.toString();
    }
}
