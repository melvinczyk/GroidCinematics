package com.groid.cinematics.added.monsterexpansion.entity.custom;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.control.MoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.effect.ModEffects;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorStatus;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.LeivekilthAerialBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.LeivekilthGroundBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.LeivekilthWaterBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobFlyController;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobFlyingPathNavigation;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobMoveControl;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobPathNavigate;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthAirBombardGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthAirBreathGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthAirTailswipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthBellyFlopGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthBellySlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthBiteGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthBreathForwardGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthBreathSpinGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthEnrageGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthFindLandGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthHeadStabGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthLeftBreathGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthPressureBreathGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthRightBreathGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthRightSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthRoarGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthStaggerLeftGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthStaggerRightGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthSupercoolDetonationGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthSwipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthTailCutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthTailswipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthToppleGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthTurnGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthTurnSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.leivekilth.LeivekilthWanderSwimGoal;
import com.groid.cinematics.added.monsterexpansion.entity.animations.LeivekilthAnimationState;
import com.groid.cinematics.added.monsterexpansion.entity.animations.LeivekilthServerAnimations;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.SupercooledOrbEntity;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.VolatileGlobEntity;
import com.groid.cinematics.added.monsterexpansion.entity.util.BreathParticleSequence;
import com.groid.cinematics.added.monsterexpansion.entity.util.BreathPhase;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.entity.util.SmoothRotator;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import com.groid.cinematics.added.monsterexpansion.util.AttackDefinition;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class LeivekilthEntity extends AbstractLargeMonster<LeivekilthEntity.Ability, LeivekilthEntity.StaggerState> implements IFlyingMonster {
   public static final double BASE_MAX_HEALTH = 1000.0D;
   public static final double BASE_ATTACK_DAMAGE = 20.0D;
   private static final Map<String, String> LEIVEKILTH_HIERARCHY = ImmutableMap.<String, String>builder().put("body", "Leivekilth").put("torso", "body").put("upper", "torso").put("upper_neck", "upper").put("neck", "upper_neck").put("head", "neck").put("jaw", "head").put("head_ice", "head").put("head_anchor", "head").put("right_arm", "upper").put("right_arm_membrane1", "right_arm").put("right_arm_membrane2", "right_arm_membrane1").put("right_forearm", "right_arm").put("right_arm_tip", "right_forearm").put("right_lower_ice", "right_arm_tip").put("right_upper_ice2", "right_arm_tip").put("right_armtip_membrane1", "right_arm_tip").put("right_armtip_membrane2", "right_armtip_membrane1").put("right_upper_ice1", "right_forearm").put("right_forearm_membrane1", "right_forearm").put("right_forearm_membrane2", "right_forearm_membrane1").put("left_arm", "upper").put("left_arm_membrane1", "left_arm").put("left_arm_membrane2", "left_arm_membrane1").put("left_forearm", "left_arm").put("left_arm_tip", "left_forearm").put("left_lower_ice", "left_arm_tip").put("left_upper_ice2", "left_arm_tip").put("left_armtip_membrane1", "left_arm_tip").put("left_armtip_membrane2", "left_armtip_membrane1").put("left_upper_ice1", "left_forearm").put("left_forearm_membrane1", "left_forearm").put("left_forearm_membrane2", "left_forearm_membrane1").put("tip7", "upper").put("lower", "torso").put("tail", "lower").put("tail1", "tail").put("tail2", "tail1").put("tail3", "tail2").put("tail4", "tail3").put("tail5", "tail4").put("tail6", "tail5").put("tail6_anchor", "tail6").put("tail5_anchor", "tail5").put("tail4_anchor", "tail4").put("tail3_anchor", "tail3").put("tail2_anchor", "tail2").put("tail1_anchor", "tail1").put("tail_anchor", "tail").build();
   private static final Map<String, Vec3> LEIVEKILTH_DEFAULT_OFFSETS = ImmutableMap.<String, Vec3>builder().put("body", new Vec3(0.0D, 0.0D, 0.0D)).put("torso", new Vec3(0.0D, 1.625D, 0.0D)).put("upper", new Vec3(0.0D, 1.6875D, 1.6875D)).put("upper_neck", new Vec3(0.0D, -1.4215062856674194D, -3.2438812255859375D)).put("neck", new Vec3(0.0D, 1.2808812856674194D, -0.6154937744140625D)).put("head", new Vec3(0.0D, 0.09375D, -1.328125D)).put("jaw", new Vec3(0.0D, -1.0625D, 0.0D)).put("head_ice", new Vec3(-1.93359375D, 0.39701250195503235D, -2.1698062419891357D)).put("head_anchor", new Vec3(0.0D, -0.6875D, -1.1875D)).put("right_arm", new Vec3(1.6875D, -0.421875D, -2.875D)).put("right_arm_membrane1", new Vec3(3.3125D, -0.140625D, -0.125D)).put("right_arm_membrane2", new Vec3(-1.875D, 0.0D, 7.1875D)).put("right_forearm", new Vec3(3.3293938636779785D, -0.09248124808073044D, 0.1319187432527542D)).put("right_arm_tip", new Vec3(3.045156240463257D, 0.21790625154972076D, -0.09959375113248825D)).put("right_lower_ice", new Vec3(5.34375D, -1.46875D, -0.46562498807907104D)).put("right_upper_ice2", new Vec3(-1.28125D, -1.46875D, -0.44062501192092896D)).put("right_armtip_membrane1", new Vec3(7.234375D, -0.265625D, -0.375D)).put("right_armtip_membrane2", new Vec3(-5.75D, 0.0D, 3.875D)).put("right_upper_ice1", new Vec3(0.13890625536441803D, -1.2508437633514404D, -0.5839687585830688D)).put("right_forearm_membrane1", new Vec3(1.5920312404632568D, -0.047718748450279236D, 0.08790624886751175D)).put("right_forearm_membrane2", new Vec3(0.0625D, 0.0D, 7.1875D)).put("left_arm", new Vec3(-1.6875D, -0.421875D, -2.875D)).put("left_arm_membrane1", new Vec3(-3.3125D, -0.140625D, -0.125D)).put("left_arm_membrane2", new Vec3(1.875D, 0.0D, 7.1875D)).put("left_forearm", new Vec3(-3.3293938636779785D, -0.09248124808073044D, 0.1319187432527542D)).put("left_arm_tip", new Vec3(-3.045156240463257D, 0.21790625154972076D, -0.09959375113248825D)).put("left_lower_ice", new Vec3(-5.34375D, -1.46875D, -0.46562498807907104D)).put("left_upper_ice2", new Vec3(1.28125D, -1.46875D, -0.44062501192092896D)).put("left_armtip_membrane1", new Vec3(-7.234375D, -0.265625D, -0.375D)).put("left_armtip_membrane2", new Vec3(5.75D, 0.0D, 3.875D)).put("left_upper_ice1", new Vec3(-0.13890625536441803D, -1.2508437633514404D, -0.5839687585830688D)).put("left_forearm_membrane1", new Vec3(-1.5920312404632568D, -0.047718748450279236D, 0.08790624886751175D)).put("left_forearm_membrane2", new Vec3(-0.0625D, 0.0D, 7.1875D)).put("tip7", new Vec3(0.125D, 5.557875156402588D, -0.49008750915527344D)).put("lower", new Vec3(0.0D, 1.6875D, 1.6875D)).put("tail", new Vec3(0.0D, 0.078125D, 1.96875D)).put("tail1", new Vec3(0.0D, -0.125D, 1.96875D)).put("tail2", new Vec3(0.0D, 0.0D, 1.796875D)).put("tail3", new Vec3(0.0D, 0.0D, 1.921875D)).put("tail4", new Vec3(0.0D, 0.0D, 1.859375D)).put("tail5", new Vec3(0.0D, 0.0625D, 1.859375D)).put("tail6", new Vec3(0.0D, -0.25D, 2.515625D)).put("tail6_anchor", new Vec3(-0.001143750036135316D, 0.10015624761581421D, 2.0062687397003174D)).put("tail5_anchor", new Vec3(-0.0012125000357627869D, -0.20065000653266907D, 1.1348437070846558D)).put("tail4_anchor", new Vec3(-0.001431250013411045D, -0.38148126006126404D, 0.9327874779701233D)).put("tail3_anchor", new Vec3(-0.0018812499474734068D, -0.6590312719345093D, 0.9412687420845032D)).put("tail2_anchor", new Vec3(-0.002081250073388219D, -0.7393812537193298D, 0.9961749911308289D)).put("tail1_anchor", new Vec3(-0.002537500113248825D, -0.966575026512146D, 1.0911999940872192D)).put("tail_anchor", new Vec3(0.0D, -1.5749374628067017D, 0.9722937345504761D)).build();
   private static final Map<String, Vec3> LEIVEKILTH_DEFAULT_ROTATIONS = ImmutableMap.<String, Vec3>builder().put("body", new Vec3(0.0D, 0.0D, 0.0D)).put("torso", new Vec3(-0.43630000948905945D, 0.0D, 0.0D)).put("upper", new Vec3(0.0D, 0.0D, 0.0D)).put("upper_neck", new Vec3(0.0D, 0.0D, 0.0D)).put("neck", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("head", new Vec3(0.3926999866962433D, 0.0D, 0.0D)).put("jaw", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("head_ice", new Vec3(0.0D, 0.0D, 0.0D)).put("head_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("right_arm", new Vec3(0.0D, 0.3926999866962433D, -1.0471999645233154D)).put("right_arm_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_arm_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("right_forearm", new Vec3(1.2914999723434448D, -1.001099944114685D, -0.4171000123023987D)).put("right_arm_tip", new Vec3(2.809499979019165D, 0.8449000120162964D, -2.914099931716919D)).put("right_lower_ice", new Vec3(0.0D, 0.0D, 0.0D)).put("right_upper_ice2", new Vec3(0.0D, 0.0D, 0.0D)).put("right_armtip_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_armtip_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("right_upper_ice1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_forearm_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_forearm_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_arm", new Vec3(0.0D, -0.3926999866962433D, 1.0471999645233154D)).put("left_arm_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_arm_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_forearm", new Vec3(1.2914999723434448D, 1.001099944114685D, 0.4171000123023987D)).put("left_arm_tip", new Vec3(2.809499979019165D, -0.8449000120162964D, 2.914099931716919D)).put("left_lower_ice", new Vec3(0.0D, 0.0D, 0.0D)).put("left_upper_ice2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_armtip_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_armtip_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_upper_ice1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_forearm_membrane1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_forearm_membrane2", new Vec3(0.0D, 0.0D, 0.0D)).put("tip7", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("lower", new Vec3(0.0D, 0.0D, 0.0D)).put("tail", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("tail1", new Vec3(0.04360000044107437D, 0.0012000000569969416D, -0.0013000000035390258D)).put("tail2", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("tail3", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("tail4", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("tail5", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("tail6", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("tail6_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail5_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail4_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail3_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail2_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail1_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail_anchor", new Vec3(0.0D, 0.0D, 0.0D)).build();
   public final AnimationState landMembraneScale = new AnimationState();
   public final AnimationState rightSlamAnimation = new AnimationState();
   public final AnimationState headStabAnimation = new AnimationState();
   public final AnimationState turnRightAnimation = new AnimationState();
   public final AnimationState turnLeftAnimation = new AnimationState();
   public final AnimationState bellySlamAnimation = new AnimationState();
   public final AnimationState tailswipeAnimation = new AnimationState();
   public final AnimationState turnSlamLeftAnimation = new AnimationState();
   public final AnimationState turnSlamRightAnimation = new AnimationState();
   public final AnimationState breathSpinAnimation = new AnimationState();
   public final AnimationState breathForwardAnimation = new AnimationState();
   public final AnimationState enrageAnimation = new AnimationState();
   public final AnimationState aerialAnimation = new AnimationState();
   public final AnimationState airTailswipeAnimation = new AnimationState();
   public final AnimationState airBombardTurnLeftAnimation = new AnimationState();
   public final AnimationState airBombardTurnRightAnimation = new AnimationState();
   public final AnimationState airBombardTurnLeftEndAnimation = new AnimationState();
   public final AnimationState airBombardTurnRightEndAnimation = new AnimationState();
   public final AnimationState airBombardStartAnimation = new AnimationState();
   public final AnimationState airBombardGlideAnimation = new AnimationState();
   public final AnimationState airBombardStopAnimation = new AnimationState();
   public final AnimationState airBreathAnimation = new AnimationState();
   public final AnimationState supercoolDetonationAnimation = new AnimationState();
   public final AnimationState groundStaggerAnimation = new AnimationState();
   public final AnimationState groundToppleAnimation = new AnimationState();
   public final AnimationState groundWingBreakRightAnimation = new AnimationState();
   public final AnimationState groundWingBreakLeftAnimation = new AnimationState();
   public final AnimationState groundTailCutAnimation = new AnimationState();
   public final AnimationState airStaggerAnimation = new AnimationState();
   public final AnimationState airWingBreakLeftAnimation = new AnimationState();
   public final AnimationState airWingBreakRightAnimation = new AnimationState();
   public final AnimationState airTailCutStartAnimation = new AnimationState();
   public final AnimationState airTailCutFallAnimation = new AnimationState();
   public final AnimationState airTailCutCrashAnimation = new AnimationState();
   public final AnimationState airToppleStartAnimation = new AnimationState();
   public final AnimationState airToppleFallAnimation = new AnimationState();
   public final AnimationState airToppleCrashAnimation = new AnimationState();
   public final AnimationState swimIdle = new AnimationState();
   public final AnimationState deathAnimation = new AnimationState();
   public final AnimationState rightBreathAnimation = new AnimationState();
   public final AnimationState leftBreathAnimation = new AnimationState();
   public final AnimationState roarAnimation = new AnimationState();
   public final AnimationState biteAnimation = new AnimationState();
   public final AnimationState turnLeftEndAnimation = new AnimationState();
   public final AnimationState turnRightEndAnimation = new AnimationState();
   public final AnimationState swipeLeftAnimation = new AnimationState();
   public final AnimationState swipeRightAnimation = new AnimationState();
   public final AnimationState biteLeftAnimation = new AnimationState();
   public final AnimationState biteRightAnimation = new AnimationState();
   public final AnimationState pressureBreathRightAnimation = new AnimationState();
   public final AnimationState pressureBreathFrontAnimation = new AnimationState();
   public final AnimationState pressureBreathLeftAnimation = new AnimationState();
   public final AnimationState bellyFlopStartAnimation = new AnimationState();
   public final AnimationState bellyFlopTurnAnimation = new AnimationState();
   public final AnimationState bellyFlopSecondAnimation = new AnimationState();
   public final AnimationState bellyFlopEndAnimation = new AnimationState();
   public final AnimationState bellyFlopMegaTurnAnimation = new AnimationState();
   public final AnimationState bellyFlopMegaLeapAnimation = new AnimationState();
   public final AnimationState bellyFlopMegaCrashAnimation = new AnimationState();
   private @Nullable Vec3 waterWanderTarget = null;
   private int ticksStuckClose = 0;
   private int ticksSpentFlying = 0;
   private int pathUpdateCooldown = 0;
   private static final double PATH_RECOMPUTE_DISTANCE_SQ = 9.0D;
   private int flightCooldown = 0;
   private int landingCooldown = 0;
   private int takeoffStartTick = -1;
   private boolean hasLaunched = false;
   private int timeTargetOutOfRange = 0;
   private int timeInRange = 0;
   private float tailHealth;
   private static final EntityDataAccessor<Boolean> TAIL_CUT = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> RIGHT_UPPER_ICE_BROKEN = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> RIGHT_LOWER_ICE_BROKEN = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> LEFT_UPPER_ICE_BROKEN = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> LEFT_LOWER_ICE_BROKEN = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HEAD_ICE_BROKEN = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private final LeivekilthPartEntity head;
   private final LeivekilthPartEntity tail;
   private final LeivekilthPartEntity tail1;
   private final LeivekilthPartEntity tail2;
   private final LeivekilthPartEntity tail3;
   private final LeivekilthPartEntity tail4;
   private final LeivekilthPartEntity tail5;
   private final LeivekilthPartEntity tail6;
   private final LeivekilthPartEntity tail7;
   public final SmoothRotator[] tailRotators = new SmoothRotator[]{new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F)};
   public final SmoothRotator[] upperBodyRotators = new SmoothRotator[]{new SmoothRotator(0.0F), new SmoothRotator(0.0F), new SmoothRotator(0.0F)};
   public final LeivekilthPartEntity left_forearm;
   public final LeivekilthPartEntity right_forearm;
   private final LeivekilthPartEntity left_arm_tip;
   private final LeivekilthPartEntity right_arm_tip;
   private final LeivekilthAnimationState animationState;
   private final LeivekilthPartEntity[] parts;
   private LeivekilthGroundBehaviorTree groundBehaviorTree;
   private LeivekilthAerialBehaviorTree aerialBehaviorTree;
   private LeivekilthWaterBehaviorTree waterBehaviorTree;
   private final MoveControl groundMoveControl;
   private final LookControl groundLookControl;
   private final MoveControl swimMoveControl;
   private final LookControl swimLookControl;
   private final MoveControl flyMoveControl;
   private boolean iceBreath = false;
   private boolean pressureBreath = false;
   private int pressureBreathTick = 0;
   private boolean blowHoleActive = false;
   private boolean superBlowHole = false;
   private boolean wasTurningLeftLastTick = false;
   private boolean wasTurningRightLastTick = false;
   private boolean wasAirBombardLeftLastTick = false;
   private boolean wasAirBombardRightLastTick = false;
   private int lastRightSlam = -1000;
   private int lastHeadStab = -1000;
   private int lastTurn = -1000;
   private int lastBellySlam = -1000;
   private int lastTailswipe = -1000;
   private int lastTurnSlam = -1000;
   private int lastBreathSpin = -1000;
   private int lastBreathForward = -1000;
   private int lastAirTailswipe = -1000;
   private int lastAirBombard = -1000;
   private int lastAirBreath = -1000;
   private int lastSupercoolDetonation = -1000;
   private int lastGlance = -1000;
   private int lastRightBreath = -1000;
   private int lastLeftBreath = -1000;
   private int lastRoar = -1000;
   private int lastBite = -1000;
   private int lastPressureBreath = -1000;
   private int lastBellyFlop = -1000;
   private final int ROAR_COOLDOWN = 2000;
   private final int RIGHT_SLAM_COOLDOWN = 100;
   private final int HEAD_STAB_COOLDOWN = 100;
   private final int TURN_COOLDOWN = 200;
   private final int BELLY_SLAM_COOLDOWN = 200;
   private final int TAILSWIPE_COOLDOWN = 200;
   private final int TURN_SLAM_COOLDOWN = 300;
   private final int BREATH_SPIN_COOLDOWN = 600;
   private final int BREATH_FORWARD_COOLDOWN = 600;
   private final int AIR_TAILSWIPE_COOLDOWN = 200;
   private final int AIR_BOMBARD_COOLDOWN = 200;
   private final int AIR_BREATH_COOLDOWN = 200;
   private final int SUPERCOOL_DETONATION_COOLDOWN = 200;
   private final int GLANCE_COOLDOWN = 300;
   private final int RIGHT_BREATH_COOLDOWN = 300;
   private final int LEFT_BREATH_COOLDOWN = 300;
   private final int BITE_COOLDOWN = 100;
   private final int PRESSURE_BREATH_COOLDOWN = 400;
   private final int BELLY_FLOP_COOLDOWN = 500;
   private static final EntityDataAccessor<Boolean> AERIAL = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> TURN_SLAM_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> TURN_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_BOMBARD_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_TAIL_CUT_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_TOPPLE_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> SWIPE_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BITE_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> PRESSURE_BREATH_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> BELLY_FLOP_STATE = SynchedEntityData.defineId(LeivekilthEntity.class, EntityDataSerializers.INT);
   public LivingEntity turnTarget;
   private static final BreathParticleSequence PRESSURE_BREATH_SEQUENCE = new BreathParticleSequence((new BreathPhase((ParticleType)ModParticles.DRIVING_WIND.get(), 0, 8)).count(10).speed(4.0D, 1.0D).spread(12.0F).size(2.0F, 1.0F), (new BreathPhase((ParticleType)ModParticles.ICE_SHARD.get(), 0, 8)).count(5).speed(3.0D).spread(12.0F).size(0.3F), (new BreathPhase((ParticleType)ModParticles.FROST_MOTE.get(), 0, 15)).count(7).speed(3.0D).spread(12.0F).size(0.3F), (new BreathPhase((ParticleType)ModParticles.FROST_MOTE.get(), 7, 20)).count(1).speed(3.0D, 0.2D).spread(15.0F).size(0.3F), (new BreathPhase((ParticleType)ModParticles.DRIVING_WIND.get(), 7, 20)).count(1).speed(3.0D, 0.2D).spread(15.0F).size(1.0F, 0.5F), (new BreathPhase((ParticleType)ModParticles.FROST_MOTE.get(), 21, 40)).count(1).speed(0.2D, 0.02D).spread(50.0F).size(0.3F), (new BreathPhase((ParticleType)ModParticles.DRIVING_WIND.get(), 21, 40)).count(1).speed(0.2D, 0.02D).spread(50.0F).size(1.0F, 0.5F));

   public boolean isBlowHoleActive() {
      return this.blowHoleActive;
   }

   public void setBlowHoleActive(boolean blowHoleActive) {
      this.blowHoleActive = blowHoleActive;
   }

   public void toggleSuperBlowhole(boolean superBlowHole) {
      this.superBlowHole = superBlowHole;
   }

   public LeivekilthEntity(EntityType<? extends AbstractLargeMonster<LeivekilthEntity.Ability, LeivekilthEntity.StaggerState>> pEntityType, Level pLevel) {
      super(pEntityType, pLevel, LeivekilthEntity.Ability.class, LeivekilthEntity.StaggerState.class);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(20.0D);
      this.setHealth(this.getMaxHealth());
      this.animationState = new LeivekilthAnimationState();
      this.head = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail1 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail2 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail3 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail4 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail5 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail6 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.tail7 = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.right_forearm = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.left_forearm = new LeivekilthPartEntity(this, 3.0F, 3.0F);
      this.left_arm_tip = new LeivekilthPartEntity(this, 2.0F, 2.0F, false);
      this.right_arm_tip = new LeivekilthPartEntity(this, 2.0F, 2.0F, false);
      this.parts = new LeivekilthPartEntity[]{this.head, this.tail, this.tail1, this.tail2, this.tail3, this.tail4, this.tail5, this.tail6, this.right_forearm, this.left_forearm, this.right_arm_tip, this.left_arm_tip, this.tail7};
      this.groundBehaviorTree = new LeivekilthGroundBehaviorTree();
      this.aerialBehaviorTree = new LeivekilthAerialBehaviorTree();
      this.waterBehaviorTree = new LeivekilthWaterBehaviorTree();
      this.groundMoveControl = this.moveControl;
      this.groundLookControl = this.lookControl;
      this.flyMoveControl = new BigMobFlyController(this);
      this.swimMoveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.4F, 0.8F, true);
      this.swimLookControl = new SmoothSwimmingLookControl(this, 10);
      this.registerBreakablePart("head_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("head_break", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("right_upper_ice", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("right_lower_ice", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("left_upper_ice", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("left_lower_ice", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("tail", this.getMaxHealth() * 0.4F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.SLASHING, 0.55F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.SLASHING, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("right_lower_ice", DamageTypes.WeaponType.BLUNT, 0.75F);
      this.registerRawHitzone("right_lower_ice", DamageTypes.WeaponType.SLASHING, 0.45F);
      this.registerRawHitzone("right_lower_ice", DamageTypes.WeaponType.PIERCING, 0.45F);
      this.registerElementalHitzone("right_lower_ice", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("right_lower_ice", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("right_upper_ice", DamageTypes.WeaponType.BLUNT, 0.75F);
      this.registerRawHitzone("right_upper_ice", DamageTypes.WeaponType.SLASHING, 0.45F);
      this.registerRawHitzone("right_upper_ice", DamageTypes.WeaponType.PIERCING, 0.45F);
      this.registerElementalHitzone("right_upper_ice", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("right_upper_ice", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("left_lower_ice", DamageTypes.WeaponType.BLUNT, 0.75F);
      this.registerRawHitzone("left_lower_ice", DamageTypes.WeaponType.SLASHING, 0.45F);
      this.registerRawHitzone("left_lower_ice", DamageTypes.WeaponType.PIERCING, 0.45F);
      this.registerElementalHitzone("left_lower_ice", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("left_lower_ice", DamageTypes.ElementType.FIRE, 0.3F);
      this.registerRawHitzone("left_upper_ice", DamageTypes.WeaponType.BLUNT, 0.75F);
      this.registerRawHitzone("left_upper_ice", DamageTypes.WeaponType.SLASHING, 0.45F);
      this.registerRawHitzone("left_upper_ice", DamageTypes.WeaponType.PIERCING, 0.45F);
      this.registerElementalHitzone("left_upper_ice", DamageTypes.ElementType.ICE, 0.05F);
      this.registerElementalHitzone("left_upper_ice", DamageTypes.ElementType.FIRE, 0.3F);
      this.navigation.setCanFloat(true);
      this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
      this.damageUntilEnrage = this.getMaxHealth() * 0.4F;
   }

   public LeivekilthAnimationState getAnimationState() {
      return this.animationState;
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.MOVEMENT_SPEED, 0.4D).add(Attributes.ARMOR, 5.0D).add(Attributes.FOLLOW_RANGE, 100.0D).add(Attributes.ATTACK_DAMAGE, 20.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D).add(Attributes.FLYING_SPEED, 1.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.95D);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new LeivekilthStaggerGoal(this));
      this.goalSelector.addGoal(0, new LeivekilthToppleGoal(this));
      this.goalSelector.addGoal(0, new LeivekilthStaggerRightGoal(this));
      this.goalSelector.addGoal(0, new LeivekilthStaggerLeftGoal(this));
      this.goalSelector.addGoal(0, new LeivekilthTailCutGoal(this));
{
         this.goalSelector.addGoal(1, new LeivekilthRightSlamGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthHeadStabGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthTurnGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthBellySlamGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthTailswipeGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthTurnSlamGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthBreathSpinGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthBreathForwardGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthEnrageGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthAirTailswipeGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthAirBombardGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthAirBreathGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthSupercoolDetonationGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthRightBreathGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthLeftBreathGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthRoarGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthBiteGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthSwipeGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthPressureBreathGoal(this));
         this.goalSelector.addGoal(1, new LeivekilthBellyFlopGoal(this));
      }

      this.goalSelector.addGoal(0, new LeivekilthFindLandGoal(this, 1.2D));
      this.goalSelector.addGoal(1, new LeivekilthWanderSwimGoal(this, 1.0D));
   }

   public void tick() {
      super.tick();
      this.updateProceduralTailRotation();
      this.updateProceduralUpperBodyRotation();
      if (!this.level().isClientSide) {
         String[] tailBoneNames = new String[]{"tail", "tail1", "tail2", "tail3", "tail4", "tail5", "tail6"};

         for(int i = 0; i < this.tailRotators.length; ++i) {
            float yRot = this.tailRotators[i].getValue() * 0.017453292F;
            this.animationPlayer.setProceduralRawRotation(tailBoneNames[i], 0.0F, yRot, 0.0F);
         }

         String[] upperBodyBoneNames = new String[]{"upper_neck", "neck", "head"};

         for(int i = 0; i < this.upperBodyRotators.length; ++i) {
            float yRot = this.upperBodyRotators[i].getValue() * 0.017453292F;
            this.animationPlayer.setProceduralRawRotation(upperBodyBoneNames[i], 0.0F, yRot, 0.0F);
         }

         if (this.isTailCut()) {
            this.tail7.discard();
            this.tail6.discard();
            this.tail5.discard();
         }

         if (this.tickCount % 40 == 0 && this.isAerial()) {
            this.spawnBombardmentGlobs();
         }

         if (this.getTarget() != null) {
            if (!this.isAerial()) {
               this.groundBehaviorTree.tick(this);
            } else {
               this.aerialBehaviorTree.tick(this);
            }
         }

         this.handleBreathingParticlesServerSide();
         this.handleBlowHoleParticlesServerSide();
         this.handlePressureBreathParticlesServerSide();
         this.handleWaterFloating();
         --this.pathUpdateCooldown;
      }

   }

   private void updateProceduralTailRotation() {
      float BASE_STIFFNESS = 0.8F;
      float TIP_STIFFNESS = 0.9F;
      float BASE_DAMPING = 0.45F;
      float TIP_DAMPING = 0.55F;
      float BEND_FACTOR = -1.25F;
      float MAX_TURN_VELOCITY = 12.5F;
      float CHAIN_AMPLIFICATION = 1.0F;
      if (this.isAttacking()) {
         BEND_FACTOR *= 0.5F;
      }

      float turnVelocity = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
      float clampedTurnVelocity = Mth.clamp(turnVelocity, -12.5F, 12.5F);

      for(int i = 0; i < this.tailRotators.length; ++i) {
         float targetBendAngle;
         if (i == 0) {
            targetBendAngle = clampedTurnVelocity * BEND_FACTOR;
         } else {
            targetBendAngle = this.tailRotators[i - 1].getPrevValue() * 1.0F;
         }

         float progress = (float)i / (float)(this.tailRotators.length - 1);
         float stiffness = Mth.lerp(progress, 0.8F, 0.9F);
         float damping = Mth.lerp(progress, 0.45F, 0.55F);
         this.tailRotators[i].update(targetBendAngle, stiffness, damping);
      }

   }

   private void updateProceduralUpperBodyRotation() {
      float STIFFNESS = 0.5F;
      float DAMPING = 0.75F;
      float BEND_FACTOR = 1.25F;
      float MAX_TURN_VELOCITY = 20.0F;
      float[] bendDistribution = new float[]{0.15F, 0.4F, 0.75F};
      float turnVelocity = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
      float clampedTurnVelocity = Mth.clamp(turnVelocity, -20.0F, 20.0F);

      for(int i = 0; i < this.upperBodyRotators.length; ++i) {
         float target = clampedTurnVelocity * 1.25F * bendDistribution[i];
         this.upperBodyRotators[i].update(target, 0.5F, 0.75F);
      }

   }

   private void handleWaterFloating() {
      if (this.isInWater() && !this.isAerial()) {
         this.setNoGravity(true);
         if (this.getNavigation() instanceof FlyingPathNavigation) {
            this.disableFly();
         }

         this.moveControl = this.swimMoveControl;
         this.lookControl = this.swimLookControl;
      } else if (this.isAerial()) {
         this.setNoGravity(true);
         if (!(this.getNavigation() instanceof FlyingPathNavigation)) {
            this.enableFly();
         }

         this.moveControl = this.flyMoveControl;
         this.lookControl = this.swimLookControl;
      } else {
         this.setNoGravity(false);
         if (this.getNavigation() instanceof FlyingPathNavigation) {
            this.disableFly();
         }

         this.moveControl = this.groundMoveControl;
         this.lookControl = this.groundLookControl;
      }

   }

   public void fireSupercooledOrb(Vec3 moveVec) {
      if (!this.level().isClientSide) {
         SupercooledOrbEntity orb = new SupercooledOrbEntity(this.level(), this);
         orb.setPos(this.head.position());
         orb.setDeltaMovement(moveVec);
         this.level().addFreshEntity(orb);
         this.level().broadcastEntityEvent(orb, (byte)4);
      }

   }

   private void spawnPartBreakEffects(Vec3 pos) {
      if (!this.level().isClientSide) {
         int particleCount = 30;

         for(int i = 0; i < 30; ++i) {
            double motionX = (this.random.nextDouble() - 0.5D) * 0.3D;
            double motionY = this.random.nextDouble() * 0.5D;
            double motionZ = (this.random.nextDouble() - 0.5D) * 0.3D;
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, -1);
            Vec3 velocity = new Vec3(motionX, motionY, motionZ);
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, pos.add(new Vec3(0.0D, 0.5D, 0.0D)), velocity, true), this);
         }

         this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, this.getSoundSource(), 1.0F, 1.0F);
      }

   }

   public void spawnBombardmentGlobs() {
      if (!this.level().isClientSide) {
         for(Entity part : List.of(this, this.tail1, this.tail2, this.tail3, this.tail4)) {
            Vec3 origin = part.position().add(this.getLookAngle().normalize().scale(4.0D).add(new Vec3(0.0D, 1.0D, 0.0D)));
            VolatileGlobEntity glob = new VolatileGlobEntity(this.level(), this);
            glob.setPos(origin);
            double dirX = (this.random.nextDouble() - 0.5D) * 3.0D;
            double dirY = -1.0D;
            double dirZ = (this.random.nextDouble() - 0.5D) * 0.9D;
            float velocity = 0.4F;
            float inaccuracy = 12.0F;
            glob.shoot(dirX, dirY, dirZ, velocity, inaccuracy);
            glob.setDeltaMovement(glob.getDeltaMovement().multiply(1.0D, 0.7D, 1.0D));
            this.level().addFreshEntity(glob);
         }

      }
   }

   public void spawnVolatileGlobs() {
      String mouthBoneName = "head_anchor";
      Vec3 origin = this.head.position().add(new Vec3(0.0D, 1.2D, 0.0D));
      Quaternionf entityOrientation = new Quaternionf();
      entityOrientation.rotateY(-this.yHeadRot * 0.017453292F);
      entityOrientation.rotateX(-this.getXRot() * 0.017453292F);
      Quaternionf animatedBoneRotation = this.animationPlayer.getAbsolutePartRotation(mouthBoneName);
      animatedBoneRotation.conjugate();
      Quaternionf finalRotation = (new Quaternionf(entityOrientation)).mul(animatedBoneRotation);
      Vector3f forwardVector = new Vector3f(0.0F, 0.0F, 1.0F);
      forwardVector.rotate(finalRotation);
      Vec3 direction = new Vec3((double)forwardVector.x(), (double)forwardVector.y(), (double)forwardVector.z());

      for(int i = 0; i < 1; ++i) {
         VolatileGlobEntity glob = new VolatileGlobEntity(this.level(), this);
         glob.setPos(origin);
         float velocity = 0.2F;
         float inaccuracy = 6.0F;
         glob.shoot(direction.x, direction.y, direction.z, velocity, inaccuracy);
         this.level().addFreshEntity(glob);
      }

   }

   private void handleBlowHoleParticlesServerSide() {
      if (this.superBlowHole) {
         Vec3 origin = this.position().add(new Vec3(0.0D, 1.0D, 0.0D));
         Vec3 direction = new Vec3(0.0D, -1.0D, 0.0D);
         RandomSource random = this.getRandom();
         if (this.tickCount % 15 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP.get(), this.getSoundSource(), 0.5F, 1.0F);
         }

         if (this.tickCount % 10 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP2.get(), this.getSoundSource(), 0.5F, 1.0F);
         }

         for(int i = 0; i < 3; ++i) {
            Vec3 velocity = direction.scale(2.0D).add((random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.DRIVING_WIND.get(), 1.0F, 1.0F, 1.0F, 1.5F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }

         for(int i = 0; i < 10; ++i) {
            Vec3 velocity = direction.scale(4.0D).add((random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }

         Vec3 cross = this.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();

         for(int i = 0; i < 5; ++i) {
            Vec3 velocity = direction.scale(2.0D).add((random.nextDouble() - 0.5D) * 1.5D, (random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 1.5D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.FROST_MOTE.get(), 1.0F, 1.0F, 1.0F, 0.25F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }
      }

      if (this.blowHoleActive) {
         Vec3 origin = this.position().add(new Vec3(0.0D, 1.0D, 0.0D));
         Vec3 direction = new Vec3(0.0D, -1.0D, 0.0D);
         RandomSource random = this.getRandom();
         if (this.tickCount % 15 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP.get(), this.getSoundSource(), 0.5F, 1.0F);
         }

         if (this.tickCount % 10 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP2.get(), this.getSoundSource(), 0.5F, 1.0F);
         }

         for(int i = 0; i < 2; ++i) {
            Vec3 velocity = direction.scale(0.5D).add((random.nextDouble() - 0.5D) * 0.2D, (random.nextDouble() - 0.5D) * 0.2D, (random.nextDouble() - 0.5D) * 0.2D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.DRIVING_WIND.get(), 1.0F, 1.0F, 1.0F, 0.8F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }
      }

   }

   private void handleBreathingParticlesServerSide() {
      if (this.iceBreath) {
         if (this.tickCount % 15 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP.get(), this.getSoundSource(), 2.0F, 1.0F);
         }

         if (this.tickCount % 10 == 0) {
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.LEIVEKILTH_ICE_BREATH_LOOP2.get(), this.getSoundSource(), 2.0F, 1.0F);
         }

         String mouthBoneName = "head_anchor";
         Vec3 origin = this.head.position().add(new Vec3(0.0D, 1.2D, 0.0D));
         if (this.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION) {
            origin = origin.add(new Vec3(0.0D, 1.0D, 0.0D)).add(this.getLookAngle().normalize().scale(1.5D));
         }

         Quaternionf entityOrientation = new Quaternionf();
         entityOrientation.rotateY(-this.yHeadRot * 0.017453292F);
         entityOrientation.rotateX(-this.getXRot() * 0.017453292F);
         Quaternionf animatedBoneRotation = this.animationPlayer.getAbsolutePartRotation(mouthBoneName);
         Quaternionf finalRotation = (new Quaternionf(entityOrientation)).mul(animatedBoneRotation);
         Vector3f forwardVector = new Vector3f(0.0F, 0.0F, 1.0F);
         forwardVector.rotate(finalRotation);
         Vec3 direction = new Vec3((double)forwardVector.x(), (double)forwardVector.y(), (double)forwardVector.z());
         RandomSource random = this.getRandom();

         for(int i = 0; i < 3; ++i) {
            Vec3 velocity = direction.scale(1.5D).add((random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D, (random.nextDouble() - 0.5D) * 0.5D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.DRIVING_WIND.get(), 1.0F, 1.0F, 1.0F, 1.5F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }

         for(int i = 0; i < 4; ++i) {
            Vec3 velocity = direction.scale(2.0D).add((random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.ICE_SHARD.get(), 1.0F, 1.0F, 1.0F, 0.3F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }

         Vec3 cross = this.getLookAngle().cross(new Vec3(0.0D, -1.0D, 0.0D)).normalize();
         if (this.tickCount % 2 == 0) {
            Vec3 velocity = direction.scale(0.4D).add((random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D, (random.nextDouble() - 0.5D) * 0.7D);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.FROST_MOTE.get(), 1.0F, 1.0F, 1.0F, 0.25F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, origin, velocity, true), this);
         }
      }

   }

   public void handlePressureBreathParticlesServerSide() {
      if (!this.level().isClientSide() && this.pressureBreath) {
         Vec3 origin = this.head.position().add(new Vec3(0.0D, 0.5D, 0.0D));
         PRESSURE_BREATH_SEQUENCE.tick(this, this.pressureBreathTick++, origin, this.getLookAngle(), this.getRandom());
      }
   }

   public void handleParticleImpact(Vec3 impactPos) {
      if (!this.level().isClientSide()) {
         AttackDefinition attackDefinition = (new AttackDefinition.Builder()).damage(1.0F).knockback(AbstractLargeMonster.KnockbackType.NONE, 1.0D).addEffect(new MobEffectInstance((MobEffect)ModEffects.FROSTVEIN.get(), 400, 0, false, false, true), 0.5F).withElement(DamageTypes.ElementType.ICE).build();
         this.dealDamageInOrientedBox(impactPos, new Vec3(0.0D, 0.0D, 0.0D), 6.0D, 6.0D, 6.0D, attackDefinition);
      }
   }

   public void spawnIceEffects(Vec3 offset, float spawnRadius, int coreMistCount, int frostMoteCount) {
      if (!this.level().isClientSide) {
         Vec3 rotatedOffset = offset.yRot(-this.yBodyRot * 0.017453292F);
         Vec3 centerPos = this.position().add(rotatedOffset);

         for(int i = 0; i < coreMistCount; ++i) {
            double angle = this.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
            double distance = this.getRandom().nextDouble() * (double)spawnRadius;
            double offsetX = Math.cos(angle) * distance;
            double offsetZ = Math.sin(angle) * distance;
            Vec3 particleSpawnPos = centerPos.add(offsetX, 0.2D, offsetZ);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.CORE_MIST.get(), 1.0F, 1.0F, 1.0F, 0.8F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, Vec3.ZERO, true), this);
         }

         for(int i = 0; i < frostMoteCount; ++i) {
            double distance = this.getRandom().nextDouble() * (double)spawnRadius * 1.5D;
            double phi = this.getRandom().nextDouble() * 2.0D * 3.141592653589793D;
            double cosTheta = 2.0D * this.getRandom().nextDouble() - 1.0D;
            double sinTheta = Math.sqrt(1.0D - cosTheta * cosTheta);
            double offsetX = distance * sinTheta * Math.cos(phi);
            double offsetY = distance * cosTheta;
            double offsetZ = distance * sinTheta * Math.sin(phi);
            Vec3 particleSpawnPos = centerPos.add(offsetX, offsetY, offsetZ);
            ColorParticleOptions options = new ColorParticleOptions((ParticleType)ModParticles.FROST_MOTE.get(), 1.0F, 1.0F, 1.0F, 0.25F, this.getId());
            ModNetwork.sendToClientsTracking(new GenericParticlePacket(options, particleSpawnPos, Vec3.ZERO, true), this);
         }
      }

   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(TURN_STATE, LeivekilthEntity.TurnState.NONE.ordinal());
      this.entityData.define(TURN_SLAM_STATE, LeivekilthEntity.TurnSlamState.NONE.ordinal());
      this.entityData.define(AIR_BOMBARD_STATE, LeivekilthEntity.AirBombardState.NONE.ordinal());
      this.entityData.define(AIR_TAIL_CUT_STATE, LeivekilthEntity.AirTailCutState.NONE.ordinal());
      this.entityData.define(AIR_TOPPLE_STATE, LeivekilthEntity.AirToppleState.NONE.ordinal());
      this.entityData.define(AERIAL, false);
      this.entityData.define(TAIL_CUT, false);
      this.entityData.define(RIGHT_UPPER_ICE_BROKEN, false);
      this.entityData.define(RIGHT_LOWER_ICE_BROKEN, false);
      this.entityData.define(LEFT_LOWER_ICE_BROKEN, false);
      this.entityData.define(LEFT_UPPER_ICE_BROKEN, false);
      this.entityData.define(HEAD_ICE_BROKEN, false);
      this.entityData.define(SWIPE_STATE, LeivekilthEntity.SwipeState.NONE.ordinal());
      this.entityData.define(BITE_STATE, LeivekilthEntity.BiteState.NONE.ordinal());
      this.entityData.define(PRESSURE_BREATH_STATE, LeivekilthEntity.PressureBreathState.NONE.ordinal());
      this.entityData.define(BELLY_FLOP_STATE, LeivekilthEntity.BellyFlopState.NONE.ordinal());
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putBoolean("TailCut", this.isTailCut());
      pCompound.putBoolean("RightUpperIceBroken", this.isRightUpperIceBroken());
      pCompound.putBoolean("RightLowerIceBroken", this.isRightLowerIceBroken());
      pCompound.putBoolean("LeftUpperIceBroken", this.isLeftUpperIceBroken());
      pCompound.putBoolean("LeftLowerIceBroken", this.isLeftLowerIceBroken());
      pCompound.putBoolean("HeadIceBroken", this.isHeadIceBroken());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.entityData.set(TAIL_CUT, pCompound.getBoolean("TailCut"));
      this.entityData.set(RIGHT_UPPER_ICE_BROKEN, pCompound.getBoolean("RightUpperIceBroken"));
      this.entityData.set(RIGHT_LOWER_ICE_BROKEN, pCompound.getBoolean("RightLowerIceBroken"));
      this.entityData.set(LEFT_UPPER_ICE_BROKEN, pCompound.getBoolean("LeftUpperIceBroken"));
      this.entityData.set(LEFT_LOWER_ICE_BROKEN, pCompound.getBoolean("LeftLowerIceBroken"));
      this.entityData.set(HEAD_ICE_BROKEN, pCompound.getBoolean("HeadIceBroken"));
   }

   protected Map<String, String> getBoneHierarchy() {
      return LEIVEKILTH_HIERARCHY;
   }

   protected Map<String, Vec3> getDefaultOffsets() {
      return LEIVEKILTH_DEFAULT_OFFSETS;
   }

   protected Map<String, Vec3> getDefaultRotations() {
      return LEIVEKILTH_DEFAULT_ROTATIONS;
   }

   protected String getBoneNameForPart(LargeMonsterPartEntity<?> part) {
      if (part == this.head) {
         return "head_anchor";
      } else if (part == this.tail) {
         return "tail_anchor";
      } else if (part == this.tail1) {
         return "tail1_anchor";
      } else if (part == this.tail2) {
         return "tail2_anchor";
      } else if (part == this.tail3) {
         return "tail3_anchor";
      } else if (part == this.tail4) {
         return "tail4_anchor";
      } else if (part == this.tail5) {
         return "tail5_anchor";
      } else if (part == this.tail6) {
         return "tail6_anchor";
      } else if (part == this.tail7) {
         return "tail7_anchor";
      } else if (part == this.left_arm_tip) {
         return "left_armtip_membrane1";
      } else if (part == this.right_arm_tip) {
         return "right_armtip_membrane1";
      } else if (part == this.left_forearm) {
         return "left_arm_tip";
      } else {
         return part == this.right_forearm ? "right_arm_tip" : "";
      }
   }

   public boolean hurt(DamageSource pSource, float pAmount) {
      float amount = pAmount;
      if (!this.isRightUpperIceBroken()) {
         amount = pAmount * 0.9F;
      }

      if (!this.isRightLowerIceBroken()) {
         amount *= 0.9F;
      }

      if (!this.isLeftUpperIceBroken()) {
         amount *= 0.9F;
      }

      if (!this.isLeftLowerIceBroken()) {
         amount *= 0.9F;
      }

      if (!this.isHeadIceBroken()) {
         amount *= 0.9F;
      }

      return super.hurt(pSource, amount);
   }

   public LargeMonsterPartEntity<?>[] getBodyParts() {
      return this.parts;
   }

   protected boolean isPartBreakDeferred(String partName, DamageSource source) {
      return this.getCurrentAbility() == LeivekilthEntity.Ability.ENRAGE || this.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION;
   }

   protected void onPartBroken(String partName, DamageSource source) {
      switch (partName) {
         case "head_stagger":
            this.handleStagger(source);
            break;
         case "head_break":
            if (!this.isHeadIceBroken()) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TOPPLE);
               } else if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TOPPLE);
               } else {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
               }

               this.setHeadIceBroken(true);
               this.spawnPartBreakEffects(this.head.position());
            }
            break;
         case "right_upper_ice":
            if (!this.isRightUpperIceBroken()) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
               } else {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER_RIGHT);
               }

               this.setRightUpperIceBroken(true);
               this.spawnPartBreakEffects(this.right_forearm.position());
            }
            break;
         case "right_lower_ice":
            if (!this.isRightLowerIceBroken()) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
               } else {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER_RIGHT);
               }

               this.setRightLowerIceBroken(true);
               this.spawnPartBreakEffects(this.right_arm_tip.position());
            }
            break;
         case "left_upper_ice":
            if (!this.isLeftUpperIceBroken()) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
               } else {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER_LEFT);
               }

               this.setLeftUpperIceBroken(true);
               this.spawnPartBreakEffects(this.left_forearm.position());
            }
            break;
         case "left_lower_ice":
            if (!this.isLeftLowerIceBroken()) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
               } else {
                  this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER_LEFT);
               }

               this.setLeftLowerIceBroken(true);
               this.spawnPartBreakEffects(this.left_arm_tip.position());
            }
            break;
         case "tail":
            if (!this.isTailCut()) {
               this.setTailCut(true);
               this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TAIL_CUT);
               Vec3 directionToPart = this.tail4.position().subtract(this.position()).normalize();
               float tailYaw = this.getYRot();
               LeivekilthPartEntity part = this.tail5;
               double flingSpeed = 0.1D;
               double upwardSpeed = 0.8D;
               LeivekilthTailEntity tailEntity = new LeivekilthTailEntity(this.level(), part.getX(), part.getY(), part.getZ(), tailYaw);
               tailEntity.setDeltaMovement(directionToPart.x * flingSpeed, upwardSpeed, directionToPart.z * flingSpeed);
               this.level().addFreshEntity(tailEntity);
            }
      }

   }

   protected @Nullable List<String> getLogicalPartNamesFor(LargeMonsterPartEntity<?> physicalPart) {
      if (physicalPart == this.head) {
         return List.of("head_stagger", "head_break");
      } else if (this.isTailPart((LeivekilthPartEntity)physicalPart)) {
         return List.of("tail");
      } else if (physicalPart == this.right_forearm) {
         return List.of("right_upper_ice");
      } else if (physicalPart == this.right_arm_tip) {
         return List.of("right_lower_ice");
      } else if (physicalPart == this.left_forearm) {
         return List.of("left_upper_ice");
      } else {
         return physicalPart == this.left_arm_tip ? List.of("left_lower_ice") : null;
      }
   }

   private void handleStagger(DamageSource source) {
      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TOPPLE) {
         this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
      } else if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER) {
         this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else if (this.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION) {
         this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else if (this.staggerCount % 2 == 0 && this.staggerCount != 0) {
         this.setCurrentStaggerState(LeivekilthEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else {
         this.setCurrentStaggerState(LeivekilthEntity.StaggerState.STAGGER);
      }

      float newHealth = this.getStaggerPartBaseHealth() * (1.0F + 0.5F * (float)this.staggerCount);
      this.resetPartHealth(this.getStaggerPartName(), newHealth);
   }

   protected void onFlashed(DamageSource source) {
   }

   public String getStaggerPartName() {
      return "head_stagger";
   }

   public float getStaggerPartBaseHealth() {
      return this.getMaxHealth() * 0.1F;
   }

   public float getFlinchPartBaseHealth() {
      return this.getMaxHealth() * 0.15F;
   }

   public double tryRightSlam() {
      if (!this.isAttacking() && this.tickCount - this.lastRightSlam >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 6.0D), 6.0D, 6.0D, 6.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryHeadStab() {
      if (!this.isAttacking() && this.tickCount - this.lastHeadStab >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 8.0D), 6.0D, 6.0D, 12.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryBellySlam() {
      if (!this.isAttacking() && this.tickCount - this.lastBellySlam >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 5.0D), 20.0D, 20.0D, 5.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryBite() {
      if (!this.isAttacking() && this.tickCount - this.lastBite >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 0.0D), 20.0D, 20.0D, 20.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTailswipe() {
      if (!this.isAttacking() && this.tickCount - this.lastTailswipe >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -10.0D), 20.0D, 20.0D, 10.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTurnSlam() {
      if (!this.isAttacking() && this.tickCount - this.lastTurnSlam >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone1 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         boolean zone2 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(-7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         if (zone1 || zone2) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double trySwipe() {
      if (!this.isAttacking() && this.tickCount - this.lastTurnSlam >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone1 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         boolean zone2 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(-7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         if (zone1 || zone2) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryTurn() {
      if (!this.isAttacking() && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastTurn >= 200) {
         Vec3 vecToTarget = this.getTarget().position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         return dotProduct > 0.25D ? 0.0D : 1.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryGlance() {
      if (!this.isAttacking() && !this.isAerial() && this.findNthHighestThreat(2) != null && this.findNthHighestThreat(2).isAlive() && this.tickCount - this.lastGlance >= 300 && this.lastUsedAbility != LeivekilthEntity.Ability.TURN) {
         LivingEntity target = this.findNthHighestThreat(2);
         Vec3 vecToTarget = target.position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         return dotProduct > 0.25D ? 0.0D : 1.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryBreathSpin() {
      if (!this.isAttacking() && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastBreathSpin >= 600) {
         double score = 0.0D;
         if (this.distanceToSqr(this.getTarget()) < 25.0D) {
            score = 30.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryBreathForward() {
      if (!this.isAttacking() && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastBreathForward >= 600) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 15.0D), 5.0D, 6.0D, 30.0D);
         if (targetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryAirTailswipe() {
      if (!this.isAttacking() && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastAirTailswipe >= 200) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, -10.0D, 6.0D), 4.0D, 20.0D, 15.0D);
         if (targetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryAirBreath() {
      if (!this.isAttacking() && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastAirBreath >= 200) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, -10.0D, 17.0D), 4.0D, 20.0D, 20.0D);
         if (targetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryAirBombard() {
      return !this.isAttacking() && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastAirBombard >= 200 && this.lastUsedAbility != LeivekilthEntity.Ability.AIR_BOMBARD ? 1.0D : 0.0D;
   }

   public double trySupercoolDetonation() {
      if (!this.isAttacking() && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastSupercoolDetonation >= 200) {
         double score = 100.0D;
         return this.enrageTicks <= 1000 ? 0.0D : score;
      } else {
         return 0.0D;
      }
   }

   public double tryRightBreath() {
      if (!this.isAttacking() && this.tickCount - this.lastRightBreath >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone1 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         if (zone1) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryLeftBreath() {
      if (!this.isAttacking() && this.tickCount - this.lastLeftBreath >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone2 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(-7.0D, 0.0D, 0.0D), 10.0D, 10.0D, 10.0D);
         if (zone2) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRoar() {
      return !this.isAttacking() && this.tickCount - this.lastRoar >= 2000 && this.getTarget() != null && this.getTarget().isAlive() ? 100.0D : 0.0D;
   }

   public double tryPressureBreath() {
      if (!this.isAttacking() && this.tickCount - this.lastPressureBreath >= 400 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 0.0D), 40.0D, 40.0D, 40.0D);
         return !targetInZone ? 0.0D : 45.0D;
      } else {
         return 0.0D;
      }
   }

   public BehaviorStatus startTurn() {
      this.setCurrentAbility(LeivekilthEntity.Ability.TURN);
      this.lastTurn = this.tickCount;
      this.turnTarget = this.getTarget();
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startGlance() {
      this.setCurrentAbility(LeivekilthEntity.Ability.TURN);
      this.lastGlance = this.tickCount;
      this.turnTarget = this.findNthHighestThreat(2);
      this.applyTemporaryThreat(this.findNthHighestThreat(2).getUUID(), 1000.0F, 100);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startAirBombard() {
      this.setCurrentAbility(LeivekilthEntity.Ability.AIR_BOMBARD);
      this.lastAirBombard = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSwipe() {
      this.setCurrentAbility(LeivekilthEntity.Ability.SWIPE);
      this.lastTurnSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startBite() {
      this.setCurrentAbility(LeivekilthEntity.Ability.BITE);
      this.lastBite = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startPressureBreath() {
      this.setCurrentAbility(LeivekilthEntity.Ability.PRESSURE_BREATH);
      this.lastPressureBreath = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public double tryBellyFlop() {
      if (!this.isAttacking() && !this.isAerial() && this.tickCount - this.lastBellyFlop >= 500 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 30.0D), 20.0D, 10.0D, 40.0D);
         return !targetInZone ? 0.0D : 30.0D;
      } else {
         return 0.0D;
      }
   }

   public BehaviorStatus startBellyFlop() {
      this.setCurrentAbility(LeivekilthEntity.Ability.BELLY_FLOP);
      this.lastBellyFlop = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRoar() {
      this.setCurrentAbility(LeivekilthEntity.Ability.ROAR);
      this.lastRoar = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSupercoolDetonation() {
      this.setCurrentAbility(LeivekilthEntity.Ability.SUPERCOOL_DETONATION);
      this.lastSupercoolDetonation = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startAirBreath() {
      this.setCurrentAbility(LeivekilthEntity.Ability.AIR_BREATH);
      this.lastAirBreath = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startAirTailswipe() {
      this.setCurrentAbility(LeivekilthEntity.Ability.AIR_TAILSWIPE);
      this.lastAirTailswipe = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startBreathSpin() {
      this.setCurrentAbility(LeivekilthEntity.Ability.BREATH_SPIN);
      this.lastBreathSpin = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRightBreath() {
      this.setCurrentAbility(LeivekilthEntity.Ability.RIGHT_BREATH);
      this.lastRightBreath = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startLeftBreath() {
      this.setCurrentAbility(LeivekilthEntity.Ability.LEFT_BREATH);
      this.lastLeftBreath = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startBreathForward() {
      this.setCurrentAbility(LeivekilthEntity.Ability.BREATH_FORWARD);
      this.lastBreathForward = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTurnSlam() {
      this.setCurrentAbility(LeivekilthEntity.Ability.TURN_SLAM);
      this.lastTurnSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startHeadStab() {
      this.setCurrentAbility(LeivekilthEntity.Ability.HEAD_STAB);
      this.lastHeadStab = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startBellySlam() {
      this.setCurrentAbility(LeivekilthEntity.Ability.BELLY_SLAM);
      this.lastBellySlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRightSlam() {
      this.setCurrentAbility(LeivekilthEntity.Ability.RIGHT_SLAM);
      this.lastRightSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTailswipe() {
      this.setCurrentAbility(LeivekilthEntity.Ability.TAILSWIPE);
      this.lastTailswipe = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus updateGroundMovement(LivingEntity target) {
if (this.isAttacking()) {
         return BehaviorStatus.FAILURE;
      } else if (this.isInWater()) {
         return BehaviorStatus.FAILURE;
      } else if (target != null && target.isAlive()) {
         if (this.distanceToSqr(target) <= 36.0D) {
            this.getNavigation().stop();
            return BehaviorStatus.SUCCESS;
         } else {
            if (this.pathUpdateCooldown <= 0) {
               this.pathUpdateCooldown = 5;
               Vec3 predictedPos = target.position();
               BlockPos targetPos = BlockPos.containing(predictedPos);
               Path currentPath = this.getNavigation().getPath();
               boolean pathStillGood = currentPath != null && !currentPath.isDone() && currentPath.getTarget().distSqr(targetPos) <= 9.0D;
               if (!pathStillGood) {
                  Path path = this.getNavigation().createPath(targetPos, 0);
                  if (path != null && !path.isDone()) {
                     this.getNavigation().moveTo(path, 1.0D);
                  }
               }
            }

            return this.getNavigation().isInProgress() ? BehaviorStatus.RUNNING : BehaviorStatus.SUCCESS;
         }
      } else {
         this.getNavigation().stop();
         return BehaviorStatus.FAILURE;
      }
   }

   public BehaviorStatus updateGroundMovement() {
      return this.updateGroundMovement(this.getTarget());
   }

   public BehaviorStatus updateAerialMovement(LivingEntity target) {
{
         double HOVER_ALTITUDE_ABOVE_TARGET = 14.0D;
         double VERTICAL_TOLERANCE = 2.0D;
         double MAX_ENGAGEMENT_DISTANCE_SQUARED = 36.0D;
         int CHASE_DELAY_TICKS = 2;
         int COAST_DURATION_TICKS = 15;
         double CHASE_SPEED = 0.5D;
         double APPROACH_SPEED = 0.4D;
         double HOVER_SPEED = 0.2D;
         if (this.isAttacking() && this.getCurrentAbility() != LeivekilthEntity.Ability.AIR_TAILSWIPE) {
            this.timeTargetOutOfRange = 0;
            this.timeInRange = 0;
            return BehaviorStatus.FAILURE;
         } else if (target != null && target.isAlive()) {
            Vec3 dragonPos = this.position();
            Vec3 targetPos = target.position();
            double dX = dragonPos.x() - targetPos.x();
            double dZ = dragonPos.z() - targetPos.z();
            double horizontalDistanceSq = dX * dX + dZ * dZ;
            double destinationX;
            double destinationZ;
            double dynamicSpeed;
            if (horizontalDistanceSq > 36.0D) {
               this.timeInRange = 0;
               ++this.timeTargetOutOfRange;
               if (this.timeTargetOutOfRange > 2) {
                  destinationX = targetPos.x();
                  destinationZ = targetPos.z();
                  dynamicSpeed = 0.5D;
               } else {
                  destinationX = dragonPos.x();
                  destinationZ = dragonPos.z();
                  dynamicSpeed = 0.2D;
               }
            } else {
               this.timeTargetOutOfRange = 0;
               ++this.timeInRange;
               float progress = (float)this.timeInRange / 15.0F;
               progress = Mth.clamp(progress, 0.0F, 1.0F);
               dynamicSpeed = Mth.lerp((double)progress, 0.4D, 0.2D);
               if (this.timeInRange < 15) {
                  destinationX = targetPos.x();
                  destinationZ = targetPos.z();
               } else {
                  destinationX = dragonPos.x();
                  destinationZ = dragonPos.z();
               }
            }

            double idealAltitude = targetPos.y() + 14.0D;
            double destinationY;
            if (Math.abs(dragonPos.y() - idealAltitude) > 2.0D) {
               destinationY = idealAltitude;
            } else {
               destinationY = dragonPos.y();
            }

            if (!this.getNavigation().isDone() && this.pathUpdateCooldown > 0) {
               this.getNavigation().setSpeedModifier(dynamicSpeed);
            } else {
               boolean pathFound = this.getNavigation().moveTo(destinationX, destinationY, destinationZ, dynamicSpeed);
               this.pathUpdateCooldown = pathFound ? 10 : 20;
            }

            return BehaviorStatus.RUNNING;
         } else {
            return BehaviorStatus.FAILURE;
         }
      }
   }

   public BehaviorStatus updateAerialMovement() {
      return this.updateAerialMovement(this.getTarget());
   }

   public BlockPos findNearestLand() {
      return (BlockPos)BlockPos.findClosestMatch(this.blockPosition(), 16, 8, (pos) -> this.isSafeLandBlock(pos)).orElse(null);
   }

   private boolean isSafeLandBlock(BlockPos pos) {
      BlockState stateBelow = this.level().getBlockState(pos.below());
      BlockState stateAt = this.level().getBlockState(pos);
      BlockState stateAbove = this.level().getBlockState(pos.above());
      boolean isSolidGround = stateBelow.isCollisionShapeFullBlock(this.level(), pos.below());
      if (!isSolidGround) {
         return false;
      } else if (stateAt.getFluidState().is(FluidTags.WATER)) {
         return false;
      } else {
         return !stateAt.blocksMotion() && !stateAbove.blocksMotion();
      }
   }

   public void travel(Vec3 pTravelVector) {
      if (this.isEffectiveAi() && this.isInWater() && !this.isAerial()) {
         this.moveRelative(this.getSpeed(), pTravelVector);
         this.move(MoverType.SELF, this.getDeltaMovement());
         this.setDeltaMovement(this.getDeltaMovement().scale(0.95D));
         if (this.getTarget() == null) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.005D, 0.0D));
         }
      } else {
         super.travel(pTravelVector);
      }

   }

   public boolean isAttackAbility() {
      return this.getCurrentAbility() != LeivekilthEntity.Ability.NONE || this.getCurrentAbility() != LeivekilthEntity.Ability.TURN || this.getCurrentAbility() != LeivekilthEntity.Ability.ROAR;
   }

   protected void setupAnimationStates() {
      this.idleAnimation();
      this.membraneScaleAnimation();
      this.rightSlamAnimation();
      this.headStabAnimation();
      this.turnAnimation();
      this.bellySlamAnimation();
      this.tailswipeAnimation();
      this.turnSlamAnimation();
      this.breathSpinAnimation();
      this.breathForwardAnimation();
      this.breathAnimation();
      this.enrageAnimation();
      this.aerialAnimation();
      this.airTailswipeAnimation();
      this.airBombardAnimation();
      this.airBreathAnimation();
      this.supercoolDetonationAnimation();
      this.staggerAnimation();
      this.deathAnimation();
      this.roarAnimation();
      this.biteAnimation();
      this.swipeAnimation();
      this.pressureBreathAnimation();
      this.bellyFlopAnimation();
   }

   private void idleAnimation() {
      if (this.isInWater()) {
         if (!this.swimIdle.isStarted()) {
            this.swimIdle.start(this.tickCount);
            this.animationPlayer.playAnimation("swim_idle", 1.0F);
         }
      } else {
         this.swimIdle.stop();
         this.animationPlayer.stopAnimation("swim_idle");
      }

   }

   private void membraneScaleAnimation() {
      if (this.getCurrentAbility() != LeivekilthEntity.Ability.ENRAGE && !this.isAerial() && this.getCurrentAbility() != LeivekilthEntity.Ability.SUPERCOOL_DETONATION && (this.getCurrentAbility() != LeivekilthEntity.Ability.BELLY_FLOP || this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.NONE.ordinal())) {
         if (!this.landMembraneScale.isStarted()) {
            this.landMembraneScale.start(this.tickCount);
         }
      } else {
         this.landMembraneScale.stop();
      }

   }

   private void rightSlamAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.RIGHT_SLAM) {
         if (!this.rightSlamAnimation.isStarted()) {
            this.rightSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_slam", 1.0F);
         }
      } else {
         this.rightSlamAnimation.stop();
         this.animationPlayer.stopAnimation("right_slam");
      }

   }

   private void headStabAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.HEAD_STAB) {
         if (!this.headStabAnimation.isStarted()) {
            this.headStabAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("head_stab", 1.0F);
         }
      } else {
         this.headStabAnimation.stop();
         this.animationPlayer.stopAnimation("head_stab");
      }

   }

   private void breathAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.RIGHT_BREATH) {
         if (!this.rightBreathAnimation.isStarted()) {
            this.rightBreathAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_breath", 1.0F);
         }
      } else {
         this.rightBreathAnimation.stop();
         this.animationPlayer.stopAnimation("right_breath");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.LEFT_BREATH) {
         if (!this.leftBreathAnimation.isStarted()) {
            this.leftBreathAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_breath", 1.0F);
         }
      } else {
         this.leftBreathAnimation.stop();
         this.animationPlayer.stopAnimation("left_breath");
      }

   }

   private void turnAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.TURN && this.getTurnState() == LeivekilthEntity.TurnState.LEFT.ordinal()) {
         if (!this.turnLeftAnimation.isStarted()) {
            this.turnLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_left", 1.0F);
         }
      } else {
         this.turnLeftAnimation.stop();
         this.animationPlayer.stopAnimation("turn_left");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.TURN && this.getTurnState() == LeivekilthEntity.TurnState.RIGHT.ordinal()) {
         if (!this.turnRightAnimation.isStarted()) {
            this.turnRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_right", 1.0F);
         }
      } else {
         this.turnRightAnimation.stop();
         this.animationPlayer.stopAnimation("turn_right");
      }

      if (this.getCurrentAbility() != LeivekilthEntity.Ability.TURN && this.wasTurningLeftLastTick) {
         this.turnLeftEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("turn_left_end");
      }

      if (this.getCurrentAbility() != LeivekilthEntity.Ability.TURN && this.wasTurningRightLastTick) {
         this.turnRightEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("turn_right_end");
      }

      this.wasTurningLeftLastTick = this.getTurnState() == LeivekilthEntity.TurnState.LEFT.ordinal();
      this.wasTurningRightLastTick = this.getTurnState() == LeivekilthEntity.TurnState.RIGHT.ordinal();
   }

   private void bellySlamAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_SLAM) {
         if (!this.bellySlamAnimation.isStarted()) {
            this.bellySlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_slam", 1.0F);
         }
      } else {
         this.bellySlamAnimation.stop();
         this.animationPlayer.stopAnimation("belly_slam");
      }

   }

   private void tailswipeAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.TAILSWIPE) {
         if (!this.tailswipeAnimation.isStarted()) {
            this.tailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tailswipe", 1.0F);
         }
      } else {
         this.tailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("tailswipe");
      }

   }

   private void turnSlamAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.TURN_SLAM && this.getTurnSlamState() == LeivekilthEntity.TurnState.LEFT.ordinal()) {
         if (!this.turnSlamLeftAnimation.isStarted()) {
            this.turnSlamLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_slam_left", 1.0F);
         }
      } else {
         this.turnSlamLeftAnimation.stop();
         this.animationPlayer.stopAnimation("turn_slam_left");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.TURN_SLAM && this.getTurnSlamState() == LeivekilthEntity.TurnState.RIGHT.ordinal()) {
         if (!this.turnSlamRightAnimation.isStarted()) {
            this.turnSlamRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_slam_right", 1.0F);
         }
      } else {
         this.turnSlamRightAnimation.stop();
         this.animationPlayer.stopAnimation("turn_slam_right");
      }

   }

   private void breathSpinAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BREATH_SPIN) {
         if (!this.breathSpinAnimation.isStarted()) {
            this.breathSpinAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("breath_spin", 1.0F);
         }
      } else {
         this.breathSpinAnimation.stop();
         this.animationPlayer.stopAnimation("breath_spin");
      }

   }

   private void breathForwardAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BREATH_FORWARD) {
         if (!this.breathForwardAnimation.isStarted()) {
            this.breathForwardAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("breath_forward", 1.0F);
         }
      } else {
         this.breathForwardAnimation.stop();
         this.animationPlayer.stopAnimation("breath_forward");
      }

   }

   private void enrageAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.ENRAGE) {
         if (!this.enrageAnimation.isStarted()) {
            this.enrageAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enrage", 1.0F);
         }
      } else {
         this.enrageAnimation.stop();
         this.animationPlayer.stopAnimation("enrage");
      }

   }

   private void aerialAnimation() {
      if (this.isAerial() && this.getCurrentAbility() != LeivekilthEntity.Ability.ENRAGE && this.getCurrentAbility() != LeivekilthEntity.Ability.SUPERCOOL_DETONATION && this.getCurrentAbility() != LeivekilthEntity.Ability.STAGGER) {
         if (!this.aerialAnimation.isStarted()) {
            this.aerialAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("aerial", 1.0F);
         }
      } else {
         this.aerialAnimation.stop();
         this.animationPlayer.stopAnimation("aerial");
      }

   }

   private void airTailswipeAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_TAILSWIPE) {
         if (!this.airTailswipeAnimation.isStarted()) {
            this.airTailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tailswipe", 1.0F);
         }
      } else {
         this.airTailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("air_tailswipe");
      }

   }

   private void airBombardAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_BOMBARD && this.getAirBombardState() == LeivekilthEntity.AirBombardState.TURN_LEFT.ordinal()) {
         if (!this.airBombardTurnLeftAnimation.isStarted()) {
            this.airBombardTurnLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_bombard_turn_left", 0.5F);
         }
      } else {
         this.airBombardTurnLeftAnimation.stop();
         this.animationPlayer.stopAnimation("air_bombard_turn_left");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_BOMBARD && this.getAirBombardState() == LeivekilthEntity.AirBombardState.TURN_RIGHT.ordinal()) {
         if (!this.airBombardTurnRightAnimation.isStarted()) {
            this.airBombardTurnRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_bombard_turn_right", 0.5F);
         }
      } else {
         this.airBombardTurnRightAnimation.stop();
         this.animationPlayer.stopAnimation("air_bombard_turn_right");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_BOMBARD && this.getAirBombardState() == LeivekilthEntity.AirBombardState.START.ordinal()) {
         if (!this.airBombardStartAnimation.isStarted()) {
            this.airBombardStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_bombard_start_glide", 0.5F);
         }
      } else {
         this.airBombardStartAnimation.stop();
         this.animationPlayer.stopAnimation("air_bombard_start_glide");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_BOMBARD && this.getAirBombardState() == LeivekilthEntity.AirBombardState.GLIDE.ordinal()) {
         if (!this.airBombardGlideAnimation.isStarted()) {
            this.airBombardGlideAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_bombard_glide", 0.5F);
         }
      } else {
         this.airBombardGlideAnimation.stop();
         this.animationPlayer.stopAnimation("air_bombard_glide");
      }

      if (this.getAirBombardState() != LeivekilthEntity.AirBombardState.TURN_RIGHT.ordinal() && this.wasAirBombardRightLastTick) {
         this.airBombardTurnRightEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("air_bombard_turn_right_end");
      }

      if (this.getAirBombardState() != LeivekilthEntity.AirBombardState.TURN_LEFT.ordinal() && this.wasAirBombardLeftLastTick) {
         this.airBombardTurnLeftEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("air_bombard_turn_left_end");
      }

      this.wasAirBombardRightLastTick = this.getAirBombardState() == LeivekilthEntity.AirBombardState.TURN_RIGHT.ordinal();
      this.wasAirBombardLeftLastTick = this.getAirBombardState() == LeivekilthEntity.AirBombardState.TURN_LEFT.ordinal();
   }

   private void airBreathAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.AIR_BREATH) {
         if (!this.airBreathAnimation.isStarted()) {
            this.airBreathAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_breath", 1.0F);
         }
      } else {
         this.airBreathAnimation.stop();
         this.animationPlayer.stopAnimation("air_breath");
      }

   }

   private void supercoolDetonationAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.SUPERCOOL_DETONATION) {
         if (!this.supercoolDetonationAnimation.isStarted()) {
            this.supercoolDetonationAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("supercool_detonation", 1.0F);
         }
      } else {
         this.supercoolDetonationAnimation.stop();
         this.animationPlayer.stopAnimation("supercool_detonation");
      }

   }

   private void staggerAnimation() {
      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER && !this.isAerial()) {
         if (!this.groundStaggerAnimation.isStarted()) {
            this.groundStaggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_stagger", 1.0F);
         }
      } else {
         this.groundStaggerAnimation.stop();
         this.animationPlayer.stopAnimation("ground_stagger");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER && this.isAerial()) {
         if (!this.airStaggerAnimation.isStarted()) {
            this.airStaggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_stagger", 1.0F);
         }
      } else {
         this.airStaggerAnimation.stop();
         this.animationPlayer.stopAnimation("air_stagger");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TOPPLE && !this.isAerial()) {
         if (!this.groundToppleAnimation.isStarted()) {
            this.groundToppleAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_topple", 0.8F);
         }
      } else {
         this.groundToppleAnimation.stop();
         this.animationPlayer.stopAnimation("ground_topple");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == LeivekilthEntity.AirToppleState.START.ordinal()) {
         if (!this.airToppleStartAnimation.isStarted()) {
            this.airToppleStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_start", 1.0F);
         }
      } else {
         this.airToppleStartAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_start");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == LeivekilthEntity.AirToppleState.FALL.ordinal()) {
         if (!this.airToppleFallAnimation.isStarted()) {
            this.airToppleFallAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_fall", 1.0F);
         }
      } else {
         this.airToppleFallAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_fall");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == LeivekilthEntity.AirToppleState.CRASH.ordinal()) {
         if (!this.airToppleCrashAnimation.isStarted()) {
            this.airToppleCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_crash", 0.8F);
         }
      } else {
         this.airToppleCrashAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_crash");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER_RIGHT && !this.isAerial()) {
         if (!this.groundWingBreakRightAnimation.isStarted()) {
            this.groundWingBreakRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_wing_break_right", 1.0F);
         }
      } else {
         this.groundWingBreakRightAnimation.stop();
         this.animationPlayer.stopAnimation("ground_wing_break_right");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER_RIGHT && this.isAerial()) {
         if (!this.airWingBreakRightAnimation.isStarted()) {
            this.airWingBreakRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_wing_break_right", 1.0F);
         }
      } else {
         this.airWingBreakRightAnimation.stop();
         this.animationPlayer.stopAnimation("air_wing_break_right");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER_LEFT && !this.isAerial()) {
         if (!this.groundWingBreakLeftAnimation.isStarted()) {
            this.groundWingBreakLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_wing_break_left", 1.0F);
         }
      } else {
         this.groundWingBreakLeftAnimation.stop();
         this.animationPlayer.stopAnimation("ground_wing_break_left");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.STAGGER_LEFT && this.isAerial()) {
         if (!this.airWingBreakLeftAnimation.isStarted()) {
            this.airWingBreakLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_wing_break_left", 1.0F);
         }
      } else {
         this.airWingBreakLeftAnimation.stop();
         this.animationPlayer.stopAnimation("air_wing_break_left");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TAIL_CUT && !this.isAerial()) {
         if (!this.groundTailCutAnimation.isStarted()) {
            this.groundTailCutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_tail_cut", 1.0F);
         }
      } else {
         this.groundTailCutAnimation.stop();
         this.animationPlayer.stopAnimation("ground_tail_cut");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == LeivekilthEntity.AirTailCutState.START.ordinal()) {
         if (!this.airTailCutStartAnimation.isStarted()) {
            this.airTailCutStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_start", 1.0F);
         }
      } else {
         this.airTailCutStartAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_start");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == LeivekilthEntity.AirTailCutState.FALL.ordinal()) {
         if (!this.airTailCutFallAnimation.isStarted()) {
            this.airTailCutFallAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_fall", 1.0F);
         }
      } else {
         this.airTailCutFallAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_fall");
      }

      if (this.getCurrentStaggerState() == LeivekilthEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == LeivekilthEntity.AirTailCutState.CRASH.ordinal()) {
         if (!this.airTailCutCrashAnimation.isStarted()) {
            this.airTailCutCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_crash", 1.0F);
         }
      } else {
         this.airTailCutCrashAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_crash");
      }

   }

   private void deathAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.DEATH) {
         if (!this.deathAnimation.isStarted()) {
            this.deathAnimation.start(this.tickCount);
         }
      } else {
         this.deathAnimation.stop();
      }

   }

   private void roarAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.ROAR) {
         if (!this.roarAnimation.isStarted()) {
            this.roarAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roar", 1.0F);
         }
      } else {
         this.roarAnimation.stop();
         this.animationPlayer.stopAnimation("roar");
      }

   }

   private void biteAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BITE && this.getBiteState() == LeivekilthEntity.BiteState.FRONT.ordinal()) {
         if (!this.biteAnimation.isStarted()) {
            this.biteAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("bite", 1.0F);
         }
      } else {
         this.biteAnimation.stop();
         this.animationPlayer.stopAnimation("bite");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BITE && this.getBiteState() == LeivekilthEntity.BiteState.RIGHT.ordinal()) {
         if (!this.biteRightAnimation.isStarted()) {
            this.biteRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("bite_right", 1.0F);
         }
      } else {
         this.biteRightAnimation.stop();
         this.animationPlayer.stopAnimation("bite_right");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BITE && this.getBiteState() == LeivekilthEntity.BiteState.LEFT.ordinal()) {
         if (!this.biteLeftAnimation.isStarted()) {
            this.biteLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("bite_left", 1.0F);
         }
      } else {
         this.biteLeftAnimation.stop();
         this.animationPlayer.stopAnimation("bite_left");
      }

   }

   private void swipeAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.SWIPE && this.getSwipeState() == LeivekilthEntity.SwipeState.LEFT.ordinal()) {
         if (!this.swipeLeftAnimation.isStarted()) {
            this.swipeLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("swipe_left", 1.0F);
         }
      } else {
         this.swipeLeftAnimation.stop();
         this.animationPlayer.stopAnimation("swipe_left");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.SWIPE && this.getSwipeState() == LeivekilthEntity.SwipeState.RIGHT.ordinal()) {
         if (!this.swipeRightAnimation.isStarted()) {
            this.swipeRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("swipe_right", 1.0F);
         }
      } else {
         this.swipeRightAnimation.stop();
         this.animationPlayer.stopAnimation("swipe_right");
      }

   }

   private void pressureBreathAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.PRESSURE_BREATH && this.getPressureBreathState() == LeivekilthEntity.PressureBreathState.FRONT.ordinal()) {
         if (!this.pressureBreathFrontAnimation.isStarted()) {
            this.pressureBreathFrontAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("pressure_breath_front", 1.0F);
         }
      } else {
         this.pressureBreathFrontAnimation.stop();
         this.animationPlayer.stopAnimation("pressure_breath_front");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.PRESSURE_BREATH && this.getPressureBreathState() == LeivekilthEntity.PressureBreathState.RIGHT.ordinal()) {
         if (!this.pressureBreathRightAnimation.isStarted()) {
            this.pressureBreathRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("pressure_breath_right", 1.0F);
         }
      } else {
         this.pressureBreathRightAnimation.stop();
         this.animationPlayer.stopAnimation("pressure_breath_right");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.PRESSURE_BREATH && this.getPressureBreathState() == LeivekilthEntity.PressureBreathState.LEFT.ordinal()) {
         if (!this.pressureBreathLeftAnimation.isStarted()) {
            this.pressureBreathLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("pressure_breath_left", 1.0F);
         }
      } else {
         this.pressureBreathLeftAnimation.stop();
         this.animationPlayer.stopAnimation("pressure_breath_left");
      }

   }

   private void bellyFlopAnimation() {
      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.START.ordinal()) {
         if (!this.bellyFlopStartAnimation.isStarted()) {
            this.bellyFlopStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_start", 1.0F);
         }
      } else {
         this.bellyFlopStartAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_start");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.TURN.ordinal()) {
         if (!this.bellyFlopTurnAnimation.isStarted()) {
            this.bellyFlopTurnAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_turn", 1.0F);
         }
      } else {
         this.bellyFlopTurnAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_turn");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.SECOND.ordinal()) {
         if (!this.bellyFlopSecondAnimation.isStarted()) {
            this.bellyFlopSecondAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_second", 1.0F);
         }
      } else {
         this.bellyFlopSecondAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_second");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.END.ordinal()) {
         if (!this.bellyFlopEndAnimation.isStarted()) {
            this.bellyFlopEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_end", 1.0F);
         }
      } else {
         this.bellyFlopEndAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_end");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.MEGA_TURN.ordinal()) {
         if (!this.bellyFlopMegaTurnAnimation.isStarted()) {
            this.bellyFlopMegaTurnAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_mega_turn", 1.0F);
         }
      } else {
         this.bellyFlopMegaTurnAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_mega_turn");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.MEGA_LEAP.ordinal()) {
         if (!this.bellyFlopMegaLeapAnimation.isStarted()) {
            this.bellyFlopMegaLeapAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_mega_leap", 1.0F);
         }
      } else {
         this.bellyFlopMegaLeapAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_mega_leap");
      }

      if (this.getCurrentAbility() == LeivekilthEntity.Ability.BELLY_FLOP && this.getBellyFlopState() == LeivekilthEntity.BellyFlopState.MEGA_CRASH.ordinal()) {
         if (!this.bellyFlopMegaCrashAnimation.isStarted()) {
            this.bellyFlopMegaCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("belly_flop_mega_crash", 1.0F);
         }
      } else {
         this.bellyFlopMegaCrashAnimation.stop();
         this.animationPlayer.stopAnimation("belly_flop_mega_crash");
      }

   }

   public LeivekilthEntity.Ability getNoneAbility() {
      return LeivekilthEntity.Ability.NONE;
   }

   public LeivekilthEntity.StaggerState getNoneStagger() {
      return LeivekilthEntity.StaggerState.NONE;
   }

   public void setStaggerForFlash() {
   }

   public void setToppleForFlashIfAerial() {
   }

   public boolean isFlashable() {
      return false;
   }

   protected void registerServerAnimations() {
      this.animationPlayer.registerAnimation("right_slam", LeivekilthServerAnimations.right_slam);
      this.animationPlayer.registerAnimation("head_stab", LeivekilthServerAnimations.head_stab);
      this.animationPlayer.registerAnimation("turn_left", LeivekilthServerAnimations.turn_left);
      this.animationPlayer.registerAnimation("turn_right", LeivekilthServerAnimations.turn_right);
      this.animationPlayer.registerAnimation("belly_slam", LeivekilthServerAnimations.belly_slam);
      this.animationPlayer.registerAnimation("tailswipe", LeivekilthServerAnimations.tailswipe);
      this.animationPlayer.registerAnimation("turn_slam_left", LeivekilthServerAnimations.turn_slam_left);
      this.animationPlayer.registerAnimation("turn_slam_right", LeivekilthServerAnimations.turn_slam_right);
      this.animationPlayer.registerAnimation("breath_spin", LeivekilthServerAnimations.breath_spin);
      this.animationPlayer.registerAnimation("breath_forward", LeivekilthServerAnimations.breath_forward);
      this.animationPlayer.registerAnimation("enrage", LeivekilthServerAnimations.enrage);
      this.animationPlayer.registerAnimation("aerial", LeivekilthServerAnimations.aerial);
      this.animationPlayer.registerAnimation("air_tailswipe", LeivekilthServerAnimations.air_tailswipe);
      this.animationPlayer.registerAnimation("air_bombard_turn_right", LeivekilthServerAnimations.air_bombard_turn_right);
      this.animationPlayer.registerAnimation("air_bombard_turn_left", LeivekilthServerAnimations.air_bombard_turn_left);
      this.animationPlayer.registerAnimation("air_bombard_turn_right_end", LeivekilthServerAnimations.air_bombard_turn_right_end);
      this.animationPlayer.registerAnimation("air_bombard_turn_left_end", LeivekilthServerAnimations.air_bombard_turn_left_end);
      this.animationPlayer.registerAnimation("air_bombard_start_glide", LeivekilthServerAnimations.air_bombard_start_glide);
      this.animationPlayer.registerAnimation("air_bombard_glide", LeivekilthServerAnimations.air_bombard_glide);
      this.animationPlayer.registerAnimation("air_bombard_stop", LeivekilthServerAnimations.air_bombard_stop);
      this.animationPlayer.registerAnimation("air_breath", LeivekilthServerAnimations.air_breath);
      this.animationPlayer.registerAnimation("supercool_detonation", LeivekilthServerAnimations.supercool_detonation);
      this.animationPlayer.registerAnimation("ground_stagger", LeivekilthServerAnimations.ground_stagger);
      this.animationPlayer.registerAnimation("ground_topple", LeivekilthServerAnimations.ground_topple);
      this.animationPlayer.registerAnimation("ground_tail_cut", LeivekilthServerAnimations.ground_tail_cut);
      this.animationPlayer.registerAnimation("ground_wing_break_right", LeivekilthServerAnimations.ground_wing_break_right);
      this.animationPlayer.registerAnimation("ground_wing_break_left", LeivekilthServerAnimations.ground_wing_break_left);
      this.animationPlayer.registerAnimation("air_stagger", LeivekilthServerAnimations.air_stagger);
      this.animationPlayer.registerAnimation("air_wing_break_right", LeivekilthServerAnimations.air_wing_break_right);
      this.animationPlayer.registerAnimation("air_wing_break_left", LeivekilthServerAnimations.air_wing_break_left);
      this.animationPlayer.registerAnimation("air_tail_cut_start", LeivekilthServerAnimations.air_tail_cut_start);
      this.animationPlayer.registerAnimation("air_tail_cut_fall", LeivekilthServerAnimations.air_tail_cut_fall);
      this.animationPlayer.registerAnimation("air_tail_cut_crash", LeivekilthServerAnimations.air_tail_cut_crash);
      this.animationPlayer.registerAnimation("air_topple_start", LeivekilthServerAnimations.air_topple_start);
      this.animationPlayer.registerAnimation("air_topple_fall", LeivekilthServerAnimations.air_topple_fall);
      this.animationPlayer.registerAnimation("air_topple_crash", LeivekilthServerAnimations.air_topple_crash);
      this.animationPlayer.registerAnimation("swim_idle", LeivekilthServerAnimations.swim_idle);
      this.animationPlayer.registerAnimation("right_breath", LeivekilthServerAnimations.right_breath);
      this.animationPlayer.registerAnimation("left_breath", LeivekilthServerAnimations.left_breath);
      this.animationPlayer.registerAnimation("roar", LeivekilthServerAnimations.roar);
      this.animationPlayer.registerAnimation("bite", LeivekilthServerAnimations.bite);
      this.animationPlayer.registerAnimation("turn_left_end", LeivekilthServerAnimations.turn_left_end);
      this.animationPlayer.registerAnimation("turn_right_end", LeivekilthServerAnimations.turn_right_end);
      this.animationPlayer.registerAnimation("swipe_left", LeivekilthServerAnimations.left_swipe);
      this.animationPlayer.registerAnimation("swipe_right", LeivekilthServerAnimations.right_swipe);
      this.animationPlayer.registerAnimation("bite_right", LeivekilthServerAnimations.bite_left);
      this.animationPlayer.registerAnimation("bite_left", LeivekilthServerAnimations.bite_right);
      this.animationPlayer.registerAnimation("pressure_breath_front", LeivekilthServerAnimations.pressure_breath_front);
      this.animationPlayer.registerAnimation("pressure_breath_right", LeivekilthServerAnimations.pressure_breath_right);
      this.animationPlayer.registerAnimation("pressure_breath_left", LeivekilthServerAnimations.pressure_breath_left);
      this.animationPlayer.registerAnimation("belly_flop_start", LeivekilthServerAnimations.belly_flop_start);
      this.animationPlayer.registerAnimation("belly_flop_turn", LeivekilthServerAnimations.belly_flop_turn);
      this.animationPlayer.registerAnimation("belly_flop_second", LeivekilthServerAnimations.belly_flop_second);
      this.animationPlayer.registerAnimation("belly_flop_end", LeivekilthServerAnimations.belly_flop_end);
      this.animationPlayer.registerAnimation("belly_flop_mega_turn", LeivekilthServerAnimations.belly_flop_mega_turn);
      this.animationPlayer.registerAnimation("belly_flop_mega_leap", LeivekilthServerAnimations.belly_flop_mega_leap);
      this.animationPlayer.registerAnimation("belly_flop_mega_crash", LeivekilthServerAnimations.belly_flop_mega_crash);
   }

   public boolean isAerial() {
      return this.entityData.get(AERIAL);
   }

   public boolean isFlying() {
      return false;
   }

   public boolean isHovering() {
      return false;
   }

   public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
      return null;
   }

   protected void updateWalkAnimation(float pPartialTick) {
      float f;
      if (this.getPose() != Pose.STANDING || this.isAerial() || this.isAttacking() && this.getCurrentAbility() != LeivekilthEntity.Ability.HEAD_STAB) {
         f = 0.0F;
      } else {
         f = Math.min(pPartialTick * 6.0F, 1.0F);
      }

      this.walkAnimation.update(f * this.walkAnimSpeedScale(), 0.2F);
   }

   public int getTurnState() {
      return this.entityData.get(TURN_STATE);
   }

   public void setTurnState(int state) {
      this.entityData.set(TURN_STATE, state);
   }

   public int getTurnSlamState() {
      return this.entityData.get(TURN_SLAM_STATE);
   }

   public void setTurnSlamState(int state) {
      this.entityData.set(TURN_SLAM_STATE, state);
   }

   public int getAirBombardState() {
      return this.entityData.get(AIR_BOMBARD_STATE);
   }

   public void setAirBombardState(int state) {
      this.entityData.set(AIR_BOMBARD_STATE, state);
   }

   public int getAirTailCutState() {
      return this.entityData.get(AIR_TAIL_CUT_STATE);
   }

   public void setAirTailCutState(int state) {
      this.entityData.set(AIR_TAIL_CUT_STATE, state);
   }

   public int getAirToppleState() {
      return this.entityData.get(AIR_TOPPLE_STATE);
   }

   public void setAirToppleState(int state) {
      this.entityData.set(AIR_TOPPLE_STATE, state);
   }

   public int getSwipeState() {
      return this.entityData.get(SWIPE_STATE);
   }

   public void setSwipeState(int state) {
      this.entityData.set(SWIPE_STATE, state);
   }

   public int getBiteState() {
      return this.entityData.get(BITE_STATE);
   }

   public void setBiteState(int state) {
      this.entityData.set(BITE_STATE, state);
   }

   public int getPressureBreathState() {
      return this.entityData.get(PRESSURE_BREATH_STATE);
   }

   public void setPressureBreathState(int state) {
      this.entityData.set(PRESSURE_BREATH_STATE, state);
   }

   public int getBellyFlopState() {
      return this.entityData.get(BELLY_FLOP_STATE);
   }

   public void setBellyFlopState(int state) {
      this.entityData.set(BELLY_FLOP_STATE, state);
   }

   public boolean isTailPart(LeivekilthPartEntity part) {
      return part == this.tail1 || part == this.tail2 || part == this.tail3 || part == this.tail4 || part == this.tail5 || part == this.tail6 || part == this.tail7;
   }

   public void activateTailParts() {
      for(LeivekilthPartEntity part : this.parts) {
         if (this.isTailPart(part)) {
            this.addActiveDamagePart(part);
         }
      }

   }

   public boolean isIceBreath() {
      return this.iceBreath;
   }

   public void toggleIceBreath(boolean iceBreath) {
      this.iceBreath = iceBreath;
   }

   public boolean isPressureBreath() {
      return this.pressureBreath;
   }

   public void togglePressureBreath(boolean pressureBreath) {
      if (pressureBreath && !this.pressureBreath) {
         this.pressureBreathTick = 0;
      }

      this.pressureBreath = pressureBreath;
   }

   public void enableFly() {
      this.entityData.set(AERIAL, true);
      this.navigation = new BigMobFlyingPathNavigation(this, this.level());
      this.setNoGravity(true);
   }

   public void disableFly() {
      this.entityData.set(AERIAL, false);
      this.navigation = new BigMobPathNavigate(this, this.level());
      ((BigMobPathNavigate)this.navigation).setCanFloat(true);
      this.setNoGravity(false);
   }

   protected void changeNavigation(Level pLevel, boolean flying) {
      if (flying) {
         this.navigation = new FlyingPathNavigation(this, this.level());
      } else {
         this.navigation = new BigMobPathNavigate(this, this.level());
      }

   }

   protected void changeMoveControl(int moveControl) {
      if (moveControl == 0) {
         this.moveControl = new BigMobFlyController(this);
      }

      if (moveControl == 1) {
         this.moveControl = new BigMobMoveControl(this);
      }

   }

   public boolean isTailCut() {
      return this.entityData.get(TAIL_CUT);
   }

   public void setTailCut(boolean cut) {
      this.entityData.set(TAIL_CUT, cut);
      this.tail7.discard();
      this.tail6.discard();
      this.tail5.discard();
   }

   public boolean isRightUpperIceBroken() {
      return this.entityData.get(RIGHT_UPPER_ICE_BROKEN);
   }

   public void setRightUpperIceBroken(boolean broken) {
      if (!broken) {
         this.resetPartHealth("right_upper_ice");
      }

      this.entityData.set(RIGHT_UPPER_ICE_BROKEN, broken);
   }

   public boolean isRightLowerIceBroken() {
      return this.entityData.get(RIGHT_LOWER_ICE_BROKEN);
   }

   public void setRightLowerIceBroken(boolean broken) {
      if (!broken) {
         this.resetPartHealth("right_lower_ice");
      }

      this.entityData.set(RIGHT_LOWER_ICE_BROKEN, broken);
   }

   public boolean isLeftUpperIceBroken() {
      return this.entityData.get(LEFT_UPPER_ICE_BROKEN);
   }

   public void setLeftUpperIceBroken(boolean broken) {
      if (!broken) {
         this.resetPartHealth("left_upper_ice");
      }

      this.entityData.set(LEFT_UPPER_ICE_BROKEN, broken);
   }

   public boolean isLeftLowerIceBroken() {
      return this.entityData.get(LEFT_LOWER_ICE_BROKEN);
   }

   public void setLeftLowerIceBroken(boolean broken) {
      if (!broken) {
         this.resetPartHealth("left_lower_ice");
      }

      this.entityData.set(LEFT_LOWER_ICE_BROKEN, broken);
   }

   public boolean isHeadIceBroken() {
      return this.entityData.get(HEAD_ICE_BROKEN);
   }

   public void setHeadIceBroken(boolean broken) {
      if (!broken) {
         this.resetPartHealth("head_break");
      }

      this.entityData.set(HEAD_ICE_BROKEN, broken);
   }

   public boolean isRightWingPart(LeivekilthPartEntity part) {
      return part == this.right_arm_tip || part == this.right_forearm;
   }

   public boolean isLeftWingPart(LeivekilthPartEntity part) {
      return part == this.left_arm_tip || part == this.left_forearm;
   }

   protected void tickDeath() {
      ++this.deathTime;
      this.setCurrentAbility(LeivekilthEntity.Ability.DEATH);
      if (this.deathTime >= 100 && !this.level().isClientSide() && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public boolean canBreatheUnderwater() {
      return true;
   }

   public LeivekilthPartEntity getHeadPart() {
      return this.head;
   }

   public static enum Ability implements IMonsterAbilities<LeivekilthEntity.Ability> {
      NONE,
      RIGHT_SLAM,
      HEAD_STAB,
      TURN,
      BELLY_SLAM,
      TAILSWIPE,
      TURN_SLAM,
      BREATH_SPIN,
      BREATH_FORWARD,
      ENRAGE,
      AIR_TAILSWIPE,
      AIR_BOMBARD,
      AIR_BREATH,
      SUPERCOOL_DETONATION,
      STAGGER,
      DEATH,
      RIGHT_BREATH,
      LEFT_BREATH,
      ROAR,
      BITE,
      SWIPE,
      PRESSURE_BREATH,
      BELLY_FLOP;

      private Ability() {
      }

      public int getOrdinal() {
         return this.ordinal();
      }

      public LeivekilthEntity.Ability getNone() {
         return NONE;
      }
   }

   public static enum AirBombardState {
      NONE,
      TURN_LEFT,
      TURN_RIGHT,
      START,
      GLIDE,
      STOP;

      private AirBombardState() {
      }
   }

   public static enum AirTailCutState {
      NONE,
      START,
      FALL,
      CRASH;

      private AirTailCutState() {
      }
   }

   public static enum AirToppleState {
      NONE,
      START,
      FALL,
      CRASH;

      private AirToppleState() {
      }
   }

   public static enum BellyFlopState {
      NONE,
      START,
      TURN,
      SECOND,
      END,
      MEGA_TURN,
      MEGA_LEAP,
      MEGA_CRASH;

      private BellyFlopState() {
      }
   }

   public static enum BiteState {
      NONE,
      FRONT,
      LEFT,
      RIGHT;

      private BiteState() {
      }
   }

   public static enum PressureBreathState {
      NONE,
      FRONT,
      LEFT,
      RIGHT;

      private PressureBreathState() {
      }
   }

   public static enum StaggerState implements IMonsterStaggers<LeivekilthEntity.StaggerState> {
      NONE,
      STAGGER,
      TOPPLE,
      STAGGER_LEFT,
      STAGGER_RIGHT,
      TAIL_CUT;

      private StaggerState() {
      }
   }

   public static enum SwipeState {
      NONE,
      LEFT,
      RIGHT;

      private SwipeState() {
      }
   }

   public static enum TurnSlamState {
      NONE,
      LEFT,
      RIGHT;

      private TurnSlamState() {
      }
   }

   public static enum TurnState {
      NONE,
      LEFT,
      RIGHT;

      private TurnState() {
      }
   }
}
