package com.groid.cinematics.added.monsterexpansion.entity.custom;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorStatus;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.SkrytheAerialBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.SkrytheGroundBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobFlyController;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobFlyingPathNavigation;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobMoveControl;
import com.groid.cinematics.added.monsterexpansion.entity.ai.control.BigMobPathNavigate;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAerialAssaultGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirBiteGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirClawGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirDashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirKickGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirOrbGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirRoarGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirTailSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheAirTailSwipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheBodyFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheChargeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheEnrageGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheEscapeWaterGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheFlyGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheFrontBiteGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheFrontFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheGroundOrbGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheHaltGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheLandGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheLeftFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheLeftStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheLegStompGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheOrbFlyGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheRightFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheRightStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheRoarGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheRushGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheSeismicRoarGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheStompGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheTailCutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheTailSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheTailSwipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheToppleGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheTurnGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheWalkBiteGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.skrythe.SkrytheWingSlapGoal;
import com.groid.cinematics.added.monsterexpansion.entity.animations.SkrytheAnimationState;
import com.groid.cinematics.added.monsterexpansion.entity.animations.skrythe.SkrytheServerAnimations;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.DistortionOrbProjectile;
import com.groid.cinematics.added.monsterexpansion.entity.custom.projectile.SoundSphereProjectile;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import org.jetbrains.annotations.Nullable;

public class SkrytheEntity extends AbstractLargeMonster<SkrytheEntity.Ability, SkrytheEntity.StaggerState> implements IFlyingMonster {
   private final SkrytheAnimationState animationState;
   public static final double BASE_MAX_HEALTH = 750.0D;
   public static final double BASE_ATTACK_DAMAGE = 15.0D;
   private float serverLimbSwingAmount;
   private float serverLimbSwing;
   private static final Map<String, String> SKRYTHE_HIERARCHY = ImmutableMap.<String, String>builder().put("torso", "Skrythe").put("right_wing", "torso").put("right_wing1", "right_wing").put("right_wing2", "right_wing1").put("right_wing_part4", "right_wing2").put("right_wing_part1", "right_wing2").put("right_wing_part2", "right_wing2").put("right_wing_part3", "right_wing2").put("right_wing_anchor", "right_wing").put("left_wing", "torso").put("left_wing1", "left_wing").put("left_wing2", "left_wing1").put("left_wing_part4", "left_wing2").put("left_wing_part1", "left_wing2").put("left_wing_part2", "left_wing2").put("left_wing_part3", "left_wing2").put("left_wing_anchor", "left_wing").put("left_leg", "torso").put("left_knee", "left_leg").put("left_foot", "left_knee").put("left_toes", "left_foot").put("right_leg", "torso").put("right_knee", "right_leg").put("right_foot", "right_knee").put("right_toes", "right_foot").put("tail", "torso").put("tail1", "tail").put("tail2", "tail1").put("tail3", "tail2").put("tail4", "tail3").put("tail5", "tail4").put("tail6", "tail5").put("tail7", "tail6").put("neck", "torso").put("neck1", "neck").put("head", "neck1").put("jaw", "head").put("right_headthings", "head").put("right_headthing", "right_headthings").put("right_headthing2", "right_headthings").put("left_headthings", "head").put("left_headthing", "left_headthings").put("left_headthing2", "left_headthings").build();
   private static final Map<String, Vec3> SKRYTHE_DEFAULT_OFFSETS = ImmutableMap.<String, Vec3>builder().put("torso", new Vec3(0.0D, 3.625D, -0.3125D)).put("right_wing", new Vec3(0.68695625D, 0.194775D, -1.26838125D)).put("right_wing1", new Vec3(1.535675D, 1.11143125D, 1.77388125D)).put("right_wing2", new Vec3(4.0625D, 0.5625D, -3.8125D)).put("right_wing_part4", new Vec3(0.0D, 0.0D, 0.0D)).put("right_wing_part1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_wing_part2", new Vec3(0.0D, 0.0D, 0.0D)).put("right_wing_part3", new Vec3(0.0D, 0.0D, 0.0D)).put("right_wing_anchor", new Vec3(5.00996875D, 0.14570625D, 0.33083125D)).put("left_wing", new Vec3(-0.68695625D, 0.194775D, -1.26838125D)).put("left_wing1", new Vec3(-1.535675D, 1.11143125D, 1.77388125D)).put("left_wing2", new Vec3(-4.0625D, 0.5625D, -3.8125D)).put("left_wing_part4", new Vec3(0.0D, 0.0D, 0.0D)).put("left_wing_part1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_wing_part2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_wing_part3", new Vec3(0.0D, 0.0D, 0.0D)).put("left_wing_anchor", new Vec3(-5.00996875D, 0.14570625D, 0.33083125D)).put("left_leg", new Vec3(-0.6875D, -0.315025D, 0.81380625D)).put("left_knee", new Vec3(-0.1875D, -1.5625D, -0.9375D)).put("left_foot", new Vec3(0.0D, -1.5625D, 1.875D)).put("left_toes", new Vec3(0.0D, -0.25D, -1.25D)).put("right_leg", new Vec3(0.6875D, -0.315025D, 0.81380625D)).put("right_knee", new Vec3(0.1875D, -1.5625D, -0.9375D)).put("right_foot", new Vec3(0.0D, -1.5625D, 1.875D)).put("right_toes", new Vec3(0.0D, -0.25D, -1.25D)).put("tail", new Vec3(0.0D, 0.372475D, 1.50130625D)).put("tail1", new Vec3(0.0D, -0.125D, 0.9375D)).put("tail2", new Vec3(0.0D, 0.0D, 1.6875D)).put("tail3", new Vec3(0.0D, -0.0625D, 1.8125D)).put("tail4", new Vec3(0.0D, 0.0D, 1.0D)).put("tail5", new Vec3(0.0D, -0.0625D, 0.875D)).put("tail6", new Vec3(0.0D, -0.0625D, 1.5625D)).put("tail7", new Vec3(0.0D, -0.0625D, 1.6875D)).put("neck", new Vec3(0.0D, 0.247475D, -1.37369375D)).put("neck1", new Vec3(0.0D, -0.25D, -0.6875D)).put("head", new Vec3(0.0D, 0.9375D, -1.75D)).put("jaw", new Vec3(0.0D, 0.0D, 0.0D)).put("right_headthings", new Vec3(0.4375D, 0.5D, 0.1875D)).put("right_headthing", new Vec3(0.0D, 0.0D, 0.0D)).put("right_headthing2", new Vec3(0.0D, 0.0D, 0.0D)).put("left_headthings", new Vec3(-0.4375D, 0.5D, 0.1875D)).put("left_headthing", new Vec3(0.0D, 0.0D, 0.0D)).put("left_headthing2", new Vec3(0.0D, 0.0D, 0.0D)).build();
   private static final Map<String, Vec3> SKRYTHE_DEFAULT_ROTATIONS = ImmutableMap.<String, Vec3>builder().put("torso", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("right_wing", new Vec3(0.07150000333786011D, 0.05000000074505806D, -0.6090999841690063D)).put("right_wing1", new Vec3(0.4309000074863434D, -0.29089999198913574D, 0.0658000037074089D)).put("right_wing2", new Vec3(-0.40880000591278076D, -0.32350000739097595D, 0.06199999898672104D)).put("right_wing_part4", new Vec3(-0.48350000381469727D, 0.9334999918937683D, 0.03240000084042549D)).put("right_wing_part1", new Vec3(-0.4156000018119812D, -0.23970000445842743D, -0.6876000165939331D)).put("right_wing_part2", new Vec3(-0.18449999392032623D, -0.06080000102519989D, -0.2849000096321106D)).put("right_wing_part3", new Vec3(-0.2150000035762787D, 0.3668999969959259D, 0.06870000064373016D)).put("right_wing_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("left_wing", new Vec3(0.07150000333786011D, -0.05000000074505806D, 0.6090999841690063D)).put("left_wing1", new Vec3(0.4309000074863434D, 0.29089999198913574D, -0.0658000037074089D)).put("left_wing2", new Vec3(-0.40880000591278076D, 0.32350000739097595D, -0.06199999898672104D)).put("left_wing_part4", new Vec3(-0.48350000381469727D, -0.9334999918937683D, -0.03240000084042549D)).put("left_wing_part1", new Vec3(-0.34619998931884766D, 0.17000000178813934D, 0.5568000078201294D)).put("left_wing_part2", new Vec3(-0.18449999392032623D, 0.06080000102519989D, 0.2849000096321106D)).put("left_wing_part3", new Vec3(-0.2150000035762787D, -0.3668999969959259D, -0.06870000064373016D)).put("left_wing_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("left_leg", new Vec3(0.0D, 0.0D, 0.0D)).put("left_knee", new Vec3(-0.266400009393692D, -0.25949999690055847D, 0.03500000014901161D)).put("left_foot", new Vec3(0.26179999113082886D, 0.0D, 0.0D)).put("left_toes", new Vec3(-0.43630000948905945D, 0.0D, 0.0D)).put("right_leg", new Vec3(0.0D, 0.0D, 0.0D)).put("right_knee", new Vec3(-0.266400009393692D, 0.25949999690055847D, -0.03500000014901161D)).put("right_foot", new Vec3(0.26179999113082886D, 0.0D, 0.0D)).put("right_toes", new Vec3(-0.43630000948905945D, 0.0D, 0.0D)).put("tail", new Vec3(-0.3490999937057495D, 0.0D, 0.0D)).put("tail1", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail2", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail3", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail4", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail5", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail6", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail7", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("neck", new Vec3(0.47999998927116394D, 0.0D, 0.0D)).put("neck1", new Vec3(0.0D, 0.0D, 0.0D)).put("head", new Vec3(-0.26179999113082886D, 0.0D, 0.0D)).put("jaw", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("right_headthings", new Vec3(0.0D, 0.0D, 0.0D)).put("right_headthing", new Vec3(0.0D, 0.0D, 0.0D)).put("right_headthing2", new Vec3(-0.7585999965667725D, 0.36579999327659607D, -2.828000068664551D)).put("left_headthings", new Vec3(0.0D, 0.0D, 0.0D)).put("left_headthing", new Vec3(0.0D, 0.0D, 0.0D)).put("left_headthing2", new Vec3(-0.7585999965667725D, -0.36579999327659607D, 2.828000068664551D)).build();
   private final SkrytheGroundBehaviorTree groundBehaviorTree;
   private final SkrytheAerialBehaviorTree aerialBehaviorTree;
   private final SkrythePartEntity head;
   private final SkrythePartEntity right_wing1;
   private final SkrythePartEntity right_wing2;
   private final SkrythePartEntity left_wing1;
   private final SkrythePartEntity left_wing2;
   private final SkrythePartEntity tail;
   private final SkrythePartEntity tail1;
   private final SkrythePartEntity tail2;
   private final SkrythePartEntity tail3;
   private final SkrythePartEntity tail4;
   private final SkrythePartEntity tail5;
   private final SkrythePartEntity tail6;
   private final SkrythePartEntity tail7;
   private final SkrythePartEntity[] parts;
   public boolean rightWingBroken = false;
   public boolean leftWingBroken = false;
   private static final EntityDataAccessor<Boolean> TAIL_CUT = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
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
   private int lastOrbFly = -1000;
   private int lastTurn = -1000;
   private int lastGlance = -1000;
   private int lastSeismicRoar = -1000;
   private int lastAerialAssault = -1000;
   private int lastAirOrb = -1000;
   private int lastGroundOrb = -1000;
   private int lastAirKick = -1000;
   private int lastRush = -1000;
   private int lastAirBite = -1000;
   private int lastAirTailSwipe = -1000;
   private int lastLegStomp = -1000;
   private int lastStomp = -1000;
   private int lastCharge = -1000;
   private int lastFrontBite = -1000;
   private int lastTailSlam = -1000;
   private int lastWingSlap = -1000;
   private int lastTailSwipe = -1000;
   private int lastAirRoar = -1000;
   private int lastRoar = -1000;
   private int lastAirDash = -1000;
   private int lastAirClaw = -1000;
   private int lastHalt = -1000;
   private int lastAirTailSlam = -1000;
   private int lastWalkBite = -1000;
   public LivingEntity turnTarget;
   private final int WALK_BITE_COOLDOWN = 200;
   private final int GLANCE_COOLDOWN = 200;
   private final int AIR_CLAW_COOLDOWN = 200;
   private final int ORB_FLY_COOLDOWN = 1000;
   private final int TURN_COOLDOWN = 50;
   private final int ROAR_COOLDOWN = 300;
   private final int AIR_ROAR_COOLDOWN = 750;
   private final int TAILSWIPE_COOLDOWN = 250;
   private final int WING_SLAP_COOLDOWN = 100;
   private final int TAIL_SLAM_COOLDOWN = 200;
   private final int FRONT_BITE_COOLDOWN = 100;
   private final int CHARGE_COOLDOWN = 500;
   private final int STOMP_COOLDOWN = 500;
   private final int LEG_STOMP_COOLDOWN = 200;
   private final int AIR_TAILSWIPE_COOLDOWN = 200;
   private final int AIR_BITE_COOLDOWN = 100;
   private final int RUSH_COOLDOWN = 300;
   private final int AIR_KICK_COOLDOWN = 50;
   private final int AIR_ORB_COOLDOWN = 150;
   private final int GROUND_ORB_COOLDOWN = 70;
   private final int AERIAL_ASSAULT_COOLDOWN = 1500;
   private final int SEISMIC_ROAR_COOLDOWN = 2000;
   private final int AIR_DASH_COOLDOWN = 100;
   private final int HALT_COOLDOWN = 250;
   private final int AIR_TAIL_SLAM_COOLDOWN = 600;
   private boolean wasFlyingLastTick = false;
   private boolean wasHoveringLastTick = false;
   private boolean wasFrontBitingLastTick = false;
   private boolean wasWalkBitingLastTick = false;
   private static final EntityDataAccessor<Boolean> HEADSHAKE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HOVER_TRANSITION = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FLY_TRANSITION = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> AERIAL = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FLY = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> HOVER = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> FLAPPING = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Integer> TURN_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_DASH_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> CHARGE_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> STOMP_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> LAND_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLY_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ENRAGED_RUSH_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ENRAGED_FRONT_BITE_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AERIAL_ASSAULT_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_TOPPLE_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> AIR_TAIL_CUT_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ROAR_STATE = SynchedEntityData.defineId(SkrytheEntity.class, EntityDataSerializers.INT);
   public final AnimationState startFlyFailAnimation = new AnimationState();
   public final AnimationState airTailSlamAnimation = new AnimationState();
   public final AnimationState airClawAnimation = new AnimationState();
   public final AnimationState airHaltAnimation = new AnimationState();
   public final AnimationState groundHaltAnimation = new AnimationState();
   public final AnimationState orbFlyAnimation = new AnimationState();
   public final AnimationState airDashTurnRightAnimation = new AnimationState();
   public final AnimationState airDashTurnLeftAnimation = new AnimationState();
   public final AnimationState airDashStopLeftAnimation = new AnimationState();
   public final AnimationState airDashStopRightAnimation = new AnimationState();
   public final AnimationState airDashMoveAnimation = new AnimationState();
   public final AnimationState groundRightWingBreakAnimation = new AnimationState();
   public final AnimationState groundLeftWingBreakAnimation = new AnimationState();
   public final AnimationState airRightWingBreakAnimation = new AnimationState();
   public final AnimationState airLeftWingBreakAnimation = new AnimationState();
   public final AnimationState airTailCutCrashAnimation = new AnimationState();
   public final AnimationState airTailCutFallAnimation = new AnimationState();
   public final AnimationState airTailCutStartAnimation = new AnimationState();
   public final AnimationState groundTailCutAnimation = new AnimationState();
   public final AnimationState deathAnimation = new AnimationState();
   public final AnimationState turnRightAnimation = new AnimationState();
   public final AnimationState turnLeftAnimation = new AnimationState();
   public final AnimationState groundOrbAnimation = new AnimationState();
   public final AnimationState airStaggerAnimation = new AnimationState();
   public final AnimationState groundStaggerAnimation = new AnimationState();
   public final AnimationState groundToppleAnimation = new AnimationState();
   public final AnimationState airToppleStartAnimation = new AnimationState();
   public final AnimationState airToppleFallAnimation = new AnimationState();
   public final AnimationState airToppleCrashAnimation = new AnimationState();
   public final AnimationState seismicRoarAnimation = new AnimationState();
   public final AnimationState aerialAssaultRiseAnimation = new AnimationState();
   public final AnimationState aerialAssaultTransitionAnimation = new AnimationState();
   public final AnimationState aerialAssaultDiveAnimation = new AnimationState();
   public final AnimationState aerialAssaultCrashAnimation = new AnimationState();
   public final AnimationState enragedAirOrbAnimation = new AnimationState();
   public final AnimationState enragedRushBaseAnimation = new AnimationState();
   public final AnimationState enragedRushSlideAnimation = new AnimationState();
   public final AnimationState enragedRushTurnAnimation = new AnimationState();
   public final AnimationState enragedRushReRushAnimation = new AnimationState();
   public final AnimationState enragedRushEndAnimation = new AnimationState();
   public final AnimationState enragedFrontBiteSuccessAnimation = new AnimationState();
   public final AnimationState enragedFrontBiteFailAnimation = new AnimationState();
   public final AnimationState enragedFrontBiteBaseAnimation = new AnimationState();
   public final AnimationState airOrbAnimation = new AnimationState();
   public final AnimationState airKickAnimation = new AnimationState();
   public final AnimationState rushAnimation = new AnimationState();
   public final AnimationState airEnrageAnimation = new AnimationState();
   public final AnimationState groundEnrageAnimation = new AnimationState();
   public final AnimationState airBiteAnimation = new AnimationState();
   public final AnimationState airTailswipeAnimation = new AnimationState();
   public final AnimationState legStompAnimation = new AnimationState();
   public final AnimationState stompAnimation = new AnimationState();
   public final AnimationState stompEndAnimation = new AnimationState();
   public final AnimationState stompStartAnimation = new AnimationState();
   public final AnimationState chargeAnimation = new AnimationState();
   public final AnimationState chargeEndAnimation = new AnimationState();
   public final AnimationState chargeStartAnimation = new AnimationState();
   public final AnimationState wingSlapAnimation = new AnimationState();
   public final AnimationState frontBiteAnimation = new AnimationState();
   public final AnimationState tailSlamAnimation = new AnimationState();
   public final AnimationState airRoarAnimation = new AnimationState();
   public final AnimationState tailswipeAnimation = new AnimationState();
   public final AnimationState roarRightAnimation = new AnimationState();
   public final AnimationState roarLeftAnimation = new AnimationState();
   public final AnimationState roarFrontAnimation = new AnimationState();
   public final AnimationState hoverToFlyingAnimation = new AnimationState();
   public final AnimationState flyingToHoverAnimation = new AnimationState();
   public final AnimationState hoverAnimation = new AnimationState();
   public final AnimationState flyAnimation = new AnimationState();
   public final AnimationState startFlyingAnimation = new AnimationState();
   public final AnimationState stopFlyingAnimation = new AnimationState();
   public final AnimationState idleAnimation = new AnimationState();
   public final AnimationState flappingAnimation = new AnimationState();
   public final AnimationState walkBiteAnimation = new AnimationState();
   public final AnimationState walkBiteEndAnimation = new AnimationState();
   public final AnimationState frontBiteEndAnimation = new AnimationState();
   public final AnimationState leftFlinchAnimation = new AnimationState();
   public final AnimationState rightFlinchAnimation = new AnimationState();
   public final AnimationState frontFlinchAnimation = new AnimationState();
   public final AnimationState bodyFlinchAnimation = new AnimationState();
   private int pathRecalcTicks = 0;

   public SkrytheEntity(EntityType<? extends AbstractLargeMonster<SkrytheEntity.Ability, SkrytheEntity.StaggerState>> pEntityType, Level pLevel) {
      super(pEntityType, pLevel, SkrytheEntity.Ability.class, SkrytheEntity.StaggerState.class);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(750.0D);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0D);
      this.setHealth(this.getMaxHealth());
      this.animationState = new SkrytheAnimationState();
      this.head = new SkrythePartEntity(this, 1.5F, 1.5F);
      this.right_wing1 = new SkrythePartEntity(this, 5.0F, 2.5F, false);
      this.right_wing2 = new SkrythePartEntity(this, 3.0F, 2.5F, false);
      this.left_wing1 = new SkrythePartEntity(this, 5.0F, 2.5F, false);
      this.left_wing2 = new SkrythePartEntity(this, 3.0F, 2.5F, false);
      this.tail = new SkrythePartEntity(this, 1.0F, 1.0F);
      this.tail1 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail2 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail3 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail4 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail5 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail6 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.tail7 = new SkrythePartEntity(this, 2.0F, 2.0F);
      this.parts = new SkrythePartEntity[]{this.head, this.right_wing1, this.right_wing2, this.left_wing1, this.left_wing2, this.tail1, this.tail2, this.tail3, this.tail4, this.tail5, this.tail6, this.tail7};

      for(SkrythePartEntity part : this.parts) {
         this.additivePartOffsets.put(part, Vec3.ZERO);
      }

      this.groundBehaviorTree = new SkrytheGroundBehaviorTree();
      this.aerialBehaviorTree = new SkrytheAerialBehaviorTree();
      this.registerBreakablePart("head_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("head_break", this.getMaxHealth() * 0.4F);
      this.registerBreakablePart("tail", this.getMaxHealth() * 2.0F / 5.0F);
      this.registerBreakablePart("right_wing", this.getMaxHealth() * 3.0F / 10.0F);
      this.registerBreakablePart("left_wing", this.getMaxHealth() * 3.0F / 10.0F);
      this.registerBreakablePart("left_wing_flinch", this.getMaxHealth() * 1.0F / 15.0F);
      this.registerBreakablePart("right_wing_flinch", this.getMaxHealth() * 1.0F / 15.0F);
      this.registerBreakablePart("right_wing_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("left_wing_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("head_flinch", this.getMaxHealth() * 1.0F / 15.0F);
      this.registerBreakablePart("body", this.getFlinchPartBaseHealth());
      this.registerRawHitzone("body", DamageTypes.WeaponType.SLASHING, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.SLASHING, 0.55F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("right_wing", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerRawHitzone("right_wing", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_wing", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerElementalHitzone("right_wing", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("right_wing", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("left_wing", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerRawHitzone("left_wing", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_wing", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerElementalHitzone("left_wing", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("left_wing", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("right_wing_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerRawHitzone("right_wing_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_wing_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerElementalHitzone("right_wing_flinch", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("right_wing_flinch", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("left_wing_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerRawHitzone("left_wing_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_wing_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerElementalHitzone("left_wing_flinch", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("left_wing_flinch", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("right_wing_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_wing_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_wing_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_wing_stagger", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("right_wing_stagger", DamageTypes.ElementType.FIRE, 0.2F);
      this.registerRawHitzone("left_wing_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_wing_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_wing_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_wing_stagger", DamageTypes.ElementType.ICE, 0.3F);
      this.registerElementalHitzone("left_wing_stagger", DamageTypes.ElementType.FIRE, 0.2F);
   }

   public SkrytheAnimationState getAnimationState() {
      return this.animationState;
   }

   public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
      return null;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(FLAPPING, false);
      this.entityData.define(HEADSHAKE, false);
      this.entityData.define(HOVER_TRANSITION, false);
      this.entityData.define(FLY_TRANSITION, false);
      this.entityData.define(AERIAL, false);
      this.entityData.define(FLY, false);
      this.entityData.define(HOVER, false);
      this.entityData.define(TAIL_CUT, false);
      this.entityData.define(ROAR_STATE, SkrytheEntity.RoarState.NONE.ordinal());
      this.entityData.define(TURN_STATE, SkrytheEntity.TurnState.NONE.ordinal());
      this.entityData.define(AIR_DASH_STATE, SkrytheEntity.AirDashState.NONE.ordinal());
      this.entityData.define(ENRAGED_RUSH_STATE, SkrytheEntity.EnragedRushState.NONE.ordinal());
      this.entityData.define(ENRAGED_FRONT_BITE_STATE, SkrytheEntity.EnragedFrontBiteState.NONE.ordinal());
      this.entityData.define(LAND_STATE, SkrytheEntity.LandState.NONE.ordinal());
      this.entityData.define(FLY_STATE, SkrytheEntity.FlyState.NONE.ordinal());
      this.entityData.define(STOMP_STATE, SkrytheEntity.StompState.NONE.ordinal());
      this.entityData.define(CHARGE_STATE, SkrytheEntity.ChargeState.NONE.ordinal());
      this.entityData.define(AERIAL_ASSAULT_STATE, SkrytheEntity.AerialAssaultState.NONE.ordinal());
      this.entityData.define(AIR_TOPPLE_STATE, SkrytheEntity.AirToppleState.NONE.ordinal());
      this.entityData.define(AIR_TAIL_CUT_STATE, SkrytheEntity.AirTailCutState.NONE.ordinal());
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new SkrytheEscapeWaterGoal(this));
      this.goalSelector.addGoal(0, new SkrytheStaggerGoal(this));
      this.goalSelector.addGoal(0, new SkrytheToppleGoal(this));
      this.goalSelector.addGoal(0, new SkrytheTailCutGoal(this));
      this.goalSelector.addGoal(0, new SkrytheRightStaggerGoal(this));
      this.goalSelector.addGoal(0, new SkrytheLeftStaggerGoal(this));
      this.goalSelector.addGoal(0, new SkrytheFrontFlinchGoal(this));
      this.goalSelector.addGoal(0, new SkrytheLeftFlinchGoal(this));
      this.goalSelector.addGoal(0, new SkrytheRightFlinchGoal(this));
      this.goalSelector.addGoal(0, new SkrytheBodyFlinchGoal(this));
{
         this.goalSelector.addGoal(1, new SkrytheTurnGoal(this));
         this.goalSelector.addGoal(1, new SkrytheOrbFlyGoal(this));
         this.goalSelector.addGoal(1, new SkrytheEnrageGoal(this));
         this.goalSelector.addGoal(1, new SkrytheLandGoal(this));
         this.goalSelector.addGoal(1, new SkrytheFlyGoal(this));
         this.goalSelector.addGoal(1, new SkrytheSeismicRoarGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAerialAssaultGoal(this));
         this.goalSelector.addGoal(1, new SkrytheRushGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirOrbGoal(this));
         this.goalSelector.addGoal(1, new SkrytheGroundOrbGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirKickGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirBiteGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirTailSwipeGoal(this));
         this.goalSelector.addGoal(1, new SkrytheLegStompGoal(this));
         this.goalSelector.addGoal(1, new SkrytheStompGoal(this));
         this.goalSelector.addGoal(1, new SkrytheChargeGoal(this));
         this.goalSelector.addGoal(1, new SkrytheFrontBiteGoal(this));
         this.goalSelector.addGoal(1, new SkrytheWalkBiteGoal(this));
         this.goalSelector.addGoal(1, new SkrytheTailSlamGoal(this));
         this.goalSelector.addGoal(1, new SkrytheWingSlapGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirRoarGoal(this));
         this.goalSelector.addGoal(1, new SkrytheTailSwipeGoal(this));
         this.goalSelector.addGoal(1, new SkrytheRoarGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirDashGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirClawGoal(this));
         this.goalSelector.addGoal(1, new SkrytheHaltGoal(this));
         this.goalSelector.addGoal(1, new SkrytheAirTailSlamGoal(this));
      }


   }

   public void tick() {
      super.tick();
      this.decideIfEntityFlyingOrHovering();
      if (!this.level().isClientSide) {
         this.updateServerWalk();
         this.updateAITimers();
         if (this.getTarget() != null) {
            if (!this.isAerial()) {
               this.groundBehaviorTree.tick(this);
            } else {
               this.aerialBehaviorTree.tick(this);
            }
         }

         --this.pathUpdateCooldown;
      }

   }

   private void updateAITimers() {
      if (this.isAerial()) {
         ++this.ticksSpentFlying;
      } else {
         this.ticksSpentFlying = 0;
      }

      if (this.getTarget() != null) {
         if (this.distanceToSqr(this.getTarget()) < 36.0D) {
            ++this.ticksStuckClose;
         } else {
            this.ticksStuckClose = 0;
         }
      } else {
         this.ticksStuckClose = 0;
      }

      --this.flightCooldown;
      --this.landingCooldown;
   }

   private void decideIfEntityFlyingOrHovering() {
      if (this.isAerial() && !this.isAttacking()) {
         double motionSq = this.getDeltaMovement().lengthSqr();
         boolean isMoving = motionSq > 0.17000000178813934D;
         if (isMoving) {
            this.setHovering(false);
            this.setFlying(true);
         } else {
            this.setHovering(true);
            this.setFlying(false);
         }
      } else {
         this.setHovering(false);
         this.setFlying(false);
      }

   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.MOVEMENT_SPEED, 0.4D).add(Attributes.ARMOR, 5.0D).add(Attributes.FOLLOW_RANGE, 100.0D).add(Attributes.ATTACK_DAMAGE, 15.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D).add(Attributes.FLYING_SPEED, 1.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.95D);
   }

   public String getStaggerPartName() {
      return "head_stagger";
   }

   public float getStaggerPartBaseHealth() {
      return this.getMaxHealth() * 0.25F;
   }

   public float getFlinchPartBaseHealth() {
      return this.getMaxHealth() * 0.15F;
   }

   protected void onFlashed(DamageSource source) {
      if (this.isAerial()) {
         this.setToppleForFlashIfAerial();
      } else {
         this.setStaggerForFlash();
      }

      ++this.staggerCount;
      this.flashProgress = 0;
      this.flashThreshold = (int)Math.pow(2.0D, (double)this.staggerCount);
   }

   protected @Nullable List<String> getLogicalPartNamesFor(LargeMonsterPartEntity<?> physicalPart) {
      if (physicalPart == this.head) {
         return List.of("head_stagger", "head_break", "head_flinch");
      } else if (this.isTailPart((SkrythePartEntity)physicalPart)) {
         return List.of("tail");
      } else if (this.isRightWingPart((SkrythePartEntity)physicalPart)) {
         return List.of("right_wing", "right_wing_flinch", "right_wing_stagger");
      } else {
         return this.isLeftWingPart((SkrythePartEntity)physicalPart) ? List.of("left_wing", "left_wing_flinch", "left_wing_stagger") : null;
      }
   }

   protected void onPartBroken(String partName, DamageSource source) {
      switch (partName) {
         case "head_stagger":
            this.handleStagger(source);
            break;
         case "head_break":
            if (!this.hasDroppedToppleLoot) {
               if (this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               } else if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.FRONT_STAGGER) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               }

               this.hasDroppedToppleLoot = true;
            }
            break;
         case "tail":
            if (!this.isTailCut()) {
               this.setTailCut(true);
               this.setCurrentStaggerState(SkrytheEntity.StaggerState.TAIL_CUT);
               Vec3 directionToPart = this.tail.position().subtract(this.position()).normalize();
               float tailYaw = this.getYRot();
               SkrythePartEntity part = this.tail4;
               double flingSpeed = 0.1D;
               double upwardSpeed = 0.8D;
               SkrytheTailEntity tailEntity = new SkrytheTailEntity(this.level(), part.getX(), part.getY(), part.getZ(), tailYaw);
               tailEntity.setDeltaMovement(directionToPart.x * flingSpeed, upwardSpeed, directionToPart.z * flingSpeed);
               this.level().addFreshEntity(tailEntity);
            }
            break;
         case "right_wing":
            if (!this.rightWingBroken) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.RIGHT_STAGGER);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               }

               this.rightWingBroken = true;
            }
            break;
         case "left_wing":
            if (!this.leftWingBroken) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.LEFT_STAGGER);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               }

               this.leftWingBroken = true;
            }
            break;
         case "right_wing_stagger":
            if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.NONE) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.RIGHT_STAGGER);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               }
            }

            this.resetPartHealth("right_wing_stagger", this.getStaggerPartBaseHealth());
            break;
         case "left_wing_stagger":
            if (!this.isAerial()) {
               this.setCurrentStaggerState(SkrytheEntity.StaggerState.LEFT_STAGGER);
            } else {
               this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
            }

            this.resetPartHealth("left_wing_stagger", this.getStaggerPartBaseHealth());
            break;
         case "left_wing_flinch":
            if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.NONE) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.RIGHT_FLINCH);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               }
            }

            this.resetPartHealth("left_wing_flinch", this.getFlinchPartBaseHealth());
            break;
         case "right_wing_flinch":
            if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.NONE) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.LEFT_FLINCH);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               }
            }

            this.resetPartHealth("right_wing_flinch", this.getFlinchPartBaseHealth());
            break;
         case "head_flinch":
            if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.NONE) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_FLINCH);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               }
            }

            this.resetPartHealth("head_flinch", this.getFlinchPartBaseHealth());
            break;
         case "body":
            if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.NONE) {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.BODY_FLINCH);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               }
            }

            this.resetPartHealth("body", this.getFlinchPartBaseHealth());
      }

   }

   private void handleStagger(DamageSource source) {
      if (this.getCurrentStaggerState() != SkrytheEntity.StaggerState.TOPPLE) {
         if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.FRONT_STAGGER) {
            this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
            ++this.toppleCount;
            ++this.staggerCount;
         } else if (this.getCurrentAbility() != SkrytheEntity.Ability.AERIAL_ASSAULT && this.getCurrentAbility() != SkrytheEntity.Ability.SEISMIC_ROAR) {
            if (this.staggerCount % 2 == 0 && this.staggerCount != 0) {
               this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
               ++this.toppleCount;
               ++this.staggerCount;
            } else {
               if (!this.isAerial()) {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.FRONT_STAGGER);
               } else {
                  this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
                  ++this.toppleCount;
               }

               ++this.staggerCount;
            }
         } else {
            this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
            ++this.toppleCount;
            ++this.staggerCount;
         }

         float newHealth = this.getStaggerPartBaseHealth() * (1.0F + 0.5F * (float)this.staggerCount);
         this.resetPartHealth(this.getStaggerPartName(), newHealth);
      }
   }

   public void setStaggerForFlash() {
      this.handleStagger(this.damageSources().magic());
   }

   public void setToppleForFlashIfAerial() {
      this.setCurrentStaggerState(SkrytheEntity.StaggerState.TOPPLE);
      ++this.toppleCount;
      float newHealth = this.getStaggerPartBaseHealth() * (1.0F + 0.5F * (float)this.staggerCount);
      this.resetPartHealth(this.getStaggerPartName(), newHealth);
   }

   public void fireDistortionOrb(Vec3 spawnPos, Vec3 moveVec) {
      if (!this.level().isClientSide) {
         DistortionOrbProjectile orb = new DistortionOrbProjectile(this.level(), this);
         orb.setPos(spawnPos);
         orb.setDeltaMovement(moveVec);
         this.level().addFreshEntity(orb);
         this.level().broadcastEntityEvent(orb, (byte)4);
      }

   }

   public void fireSoundSphere(Vec3 spawnPos, Vec3 moveVec) {
      if (!this.level().isClientSide) {
         SoundSphereProjectile sphere = new SoundSphereProjectile(this.level(), this);
         sphere.setPos(spawnPos);
         sphere.setDeltaMovement(moveVec);
         this.level().addFreshEntity(sphere);
         this.level().broadcastEntityEvent(sphere, (byte)4);
      }

   }

   public SkrythePartEntity[] getBodyParts() {
      return this.parts;
   }

   public SkrythePartEntity getHeadPart() {
      return this.head;
   }

   public double tryRoar() {
      if (!this.isAttacking() && this.tickCount - this.lastRoar >= 300 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         AbstractLargeMonster.RelativePosition pos = this.getTargetRelativePosition(this.getTarget());
         double score;
         if (pos == AbstractLargeMonster.RelativePosition.FRONT) {
            score = 1.0D;
         } else {
            if (pos == AbstractLargeMonster.RelativePosition.BACK || pos == AbstractLargeMonster.RelativePosition.BACK_LEFT || pos == AbstractLargeMonster.RelativePosition.BACK_RIGHT) {
               return 5.0D;
            }

            score = 10.0D;
         }

         double distanceSqr = this.distanceToSqr(this.getTarget());
         if (distanceSqr < 225.0D) {
            score *= 10.0D;
         } else {
            score *= 0.0D;
         }

         if (this.isTargetHealing()) {
            score *= 5.0D;
         }

         return Math.max(0.0D, score);
      } else {
         return 0.0D;
      }
   }

   public double tryTailSwipe() {
      if (!this.isAttacking() && this.tickCount - this.lastTailSwipe >= 250 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.getTarget().onGround()) {
         if (this.distanceToSqr(this.getTarget()) > 225.0D) {
            return 0.0D;
         } else {
            double score = 15.0D;
            AbstractLargeMonster.RelativePosition pos = this.getTargetRelativePosition(this.getTarget());
            if (pos == AbstractLargeMonster.RelativePosition.LEFT) {
               score *= 3.0D;
            } else if (pos == AbstractLargeMonster.RelativePosition.BACK) {
               score *= 1.0D;
            } else if (pos == AbstractLargeMonster.RelativePosition.BACK_LEFT) {
               score *= 2.0D;
            } else if (pos == AbstractLargeMonster.RelativePosition.FRONT_LEFT) {
               score *= 1.5D;
            } else {
               score *= 0.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryAirRoar() {
      if (!this.isAttacking() && this.tickCount - this.lastAirRoar >= 750 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 25.0D;
         double distance = (double)this.distanceTo(this.getTarget());
         if (distance > 20.0D) {
            return 0.0D;
         } else {
            if (distance < 10.0D) {
               score += 15.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryWingSlap() {
      if (!this.isAttacking() && this.tickCount - this.lastWingSlap >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(5.0D, 0.0D, 2.0D), 4.0D, 6.0D, 5.0D);
         if (!targetInZone) {
            return 0.0D;
         } else {
            double score = 30.0D;
            if (this.isTargetHealing()) {
               score *= 3.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryTailSlam() {
      if (!this.isAttacking() && this.tickCount - this.lastTailSlam >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.distanceToSqr(this.getTarget()) < 100.0D && (this.getTargetRelativePosition(this.getTarget()) == AbstractLargeMonster.RelativePosition.LEFT || this.getTargetRelativePosition(this.getTarget()) == AbstractLargeMonster.RelativePosition.BACK_LEFT || this.getTargetRelativePosition(this.getTarget()) == AbstractLargeMonster.RelativePosition.FRONT_LEFT);
         if (!targetInZone) {
            return 0.0D;
         } else {
            double score = 30.0D;
            if (this.isTargetHealing()) {
               score *= 3.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryFrontBite() {
      if (!this.isAttacking() && this.tickCount - this.lastFrontBite >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 4.0D), 6.0D, 6.0D, 6.0D);
         return !targetInZone ? 0.0D : 45.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryWalkBite() {
      if (!this.isAttacking() && this.tickCount - this.lastWalkBite >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 7.0D), 6.0D, 6.0D, 14.0D);
         return !targetInZone ? 0.0D : 45.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryCharge() {
      if (!this.isAttacking() && this.tickCount - this.lastCharge >= 500 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.getTarget().onGround()) {
         double distance = (double)this.distanceTo(this.getTarget());
         if (distance <= 30.0D) {
            return 0.0D;
         } else {
            double score = 30.0D + (distance - 30.0D);
            if (this.isTargetHealing()) {
               score *= 3.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryRush() {
      if (!this.isAttacking() && this.tickCount - this.lastRush >= 300 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 15.0D), 6.0D, 12.0D, 15.0D);
         if (!targetInZone) {
            return 0.0D;
         } else {
            double score = 30.0D;
            if (this.isTargetBlocking()) {
               score *= 1.5D;
            }

            if (this.isTargetRunningAway()) {
               score *= 4.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryAirTailSwipe() {
      if (!this.isAttacking() && this.tickCount - this.lastAirTailSwipe >= 200 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), Vec3.ZERO, 4.0D, 20.0D, 20.0D);
         return !targetInZone ? 0.0D : 35.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAirBite() {
      if (!this.isAttacking() && this.tickCount - this.lastAirBite >= 100 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, -2.0D, 15.0D), 4.0D, 9.0D, 10.0D);
         return !targetInZone ? 0.0D : 40.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAirKick() {
      if (!this.isAttacking() && this.tickCount - this.lastAirKick >= 50 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, -4.0D, 0.0D), 8.0D, 8.0D, 8.0D);
         return !targetInZone ? 0.0D : 40.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAirOrb() {
      if (!this.isAttacking() && this.tickCount - this.lastAirOrb >= 150 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 30.0D), 2.0D, 30.0D, 30.0D);
         return !targetInZone ? 0.0D : 30.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryStomp() {
      if (this.isEnraged() && !this.isAttacking() && this.tickCount - this.lastStomp >= 500 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.getTarget().onGround()) {
         double distance = (double)this.distanceTo(this.getTarget());
         if (distance >= 7.0D) {
            return 0.0D;
         } else {
            double score = 60.0D - distance * 2.0D;
            return Math.max(0.0D, score);
         }
      } else {
         return 0.0D;
      }
   }

   public double tryLegStomp() {
      if (!this.isAttacking() && this.tickCount - this.lastLegStomp >= 200 && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.getTarget().onGround()) {
         double distance = (double)this.distanceTo(this.getTarget());
         if (distance >= 5.0D) {
            return 0.0D;
         } else {
            double score = 35.0D - distance * 2.0D;
            return Math.max(0.0D, score);
         }
      } else {
         return 0.0D;
      }
   }

   public double tryStuckAttack() {
      if (this.getTarget() != null && !this.isAttacking() && this.isStuck() && this.hasLineOfSight(this.getTarget())) {
         boolean onCooldown = this.isAerial() ? this.tickCount - this.lastAirOrb < 70 : this.tickCount - this.lastGroundOrb < 70;
         return onCooldown ? 0.0D : 100.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAerialAssault() {
      if (this.isEnraged() && !this.isAttacking() && this.tickCount - this.lastAerialAssault >= 1500 && this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && !(this.distanceToSqr(this.getTarget()) <= 1225.0D)) {
         int RISE_HEIGHT = 40;
         BlockPos.MutableBlockPos checkPos = this.blockPosition().mutable();

         for(int i = 1; i <= 40; ++i) {
            if (!this.level().getBlockState(checkPos.move(Direction.UP)).isAir()) {
               return 0.0D;
            }
         }

         return 80.0D + (double)(this.distanceTo(this.getTarget()) - 35.0F);
      } else {
         return 0.0D;
      }
   }

   public double trySeismicRoar() {
      if (this.isEnraged() && !this.isAttacking() && this.tickCount - this.lastSeismicRoar >= 2000 && this.getTarget() != null && this.getTarget().isAlive() && this.getTarget().onGround()) {
         double distanceSq = this.distanceToSqr(this.getTarget());
         return distanceSq >= 400.0D ? 0.0D : 75.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAirClaw() {
      if (!this.isAttacking() && this.tickCount - this.lastAirClaw >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 20.0D), 10.0D, 30.0D, 20.0D);
         if (targetInZone) {
            score = 50.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryTurn() {
      if (!this.isAttacking() && !this.isAerial() && this.getTarget() != null && this.getTarget().isAlive() && this.tickCount - this.lastTurn >= 50) {
         Vec3 vecToTarget = this.getTarget().position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         if (dotProduct > 0.25D) {
            return 0.0D;
         } else {
            double score = (1.0D - dotProduct) * 15.0D;
            return 1.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryGlance() {
      if (!this.isAttacking() && !this.isAerial() && this.findNthHighestThreat(2) != null && this.findNthHighestThreat(2).isAlive() && this.tickCount - this.lastGlance >= 200 && this.lastUsedAbility != SkrytheEntity.Ability.TURN) {
         LivingEntity target = this.findNthHighestThreat(2);
         Vec3 vecToTarget = target.position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         return dotProduct > 0.25D ? 0.0D : 1.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryAirDash() {
      if (this.getTarget() != null && this.isAerial() && !this.isAttacking() && this.tickCount - this.lastAirDash >= 100 && this.getTarget().isAlive() && this.lastUsedAbility != SkrytheEntity.Ability.AIR_DASH) {
         double score = 0.0D;
         Vec3 vecToTarget = this.getTarget().position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         if (dotProduct > 0.25D) {
            return 0.0D;
         } else {
            return this.distanceToSqr(this.getTarget().position()) > 1600.0D ? 0.0D : 5.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryAirTailSlam() {
      if (this.getTarget() != null && this.isAerial() && !this.isAttacking() && this.tickCount - this.lastAirTailSlam >= 600 && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 5.0D), 10.0D, 10.0D, 8.0D);
         if (targetInZone) {
            score = 30.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryHalt() {
      return this.getTarget() != null && !this.isAttacking() && this.tickCount - this.lastHalt >= 250 && this.getTarget().isAlive() && this.lastUsedAbility != SkrytheEntity.Ability.HALT && this.lastAbilityTick - this.tickCount <= 100 && !this.isEnraged() ? 30.0D : 0.0D;
   }

   public double tryFly() {
      if (this.getTarget() != null && this.onGround() && !this.isAerial() && this.flightCooldown <= 0 && !this.isAttacking()) {
         double score = 0.0D;
         double horizontalDistanceSq = this.getTarget().distanceToSqr(this.getX(), this.getY(), this.getZ());
         if (horizontalDistanceSq > 1024.0D) {
            score = 60.0D + (Math.sqrt(horizontalDistanceSq) - 32.0D);
         }

         if (horizontalDistanceSq < 36.0D && this.ticksStuckClose > 80) {
            this.ticksStuckClose = 0;
            score = Math.max(score, 80.0D);
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryOrbFly() {
      if (this.getTarget() != null && this.onGround() && !this.isAerial() && !this.isAttacking() && this.tickCount - this.lastOrbFly >= 1000) {
         if (this.getHealth() / this.getMaxHealth() >= 0.75F) {
            return 0.0D;
         } else {
            double score = 0.0D;
            boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 2.0D), 6.0D, 12.0D, 6.0D);
            if (targetInZone) {
               score = 30.0D;
            }

            if (this.isTargetAttacking()) {
               score *= 2.0D;
            }

            if (this.lastUsedAbility == SkrytheEntity.Ability.AIR_TAIL_SLAM) {
               score *= 3.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryLand() {
      if (this.getTarget() != null && this.isAerial() && this.landingCooldown <= 0 && !this.isAttacking()) {
         if (this.ticksSpentFlying < 100 && !this.isEnraged()) {
            return 0.0D;
         } else {
            double score = 0.0D;
            if (this.ticksSpentFlying > 600) {
               score = 100.0D;
            }

            double horizontalDistanceSq = this.getTarget().distanceToSqr(this.getX(), this.getY(), this.getZ());
            boolean isUnderneath = horizontalDistanceSq < 16.0D && this.getTarget().getY() < this.getY() - 4.0D;
            if (isUnderneath) {
               score = Math.max(score, 70.0D);
            }

            return score + (double)this.ticksSpentFlying / 20.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public BehaviorStatus startAerialAssault() {
      this.setCurrentAbility(SkrytheEntity.Ability.AERIAL_ASSAULT);
      this.lastAerialAssault = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTurn() {
      this.setCurrentAbility(SkrytheEntity.Ability.TURN);
      this.lastTurn = this.tickCount;
      this.turnTarget = this.getTarget();
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startGlance() {
      this.setCurrentAbility(SkrytheEntity.Ability.TURN);
      this.lastGlance = this.tickCount;
      this.turnTarget = this.findNthHighestThreat(2);
      this.applyTemporaryThreat(this.findNthHighestThreat(2).getUUID(), 1000.0F, 100);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startAirDash() {
      this.setCurrentAbility(SkrytheEntity.Ability.AIR_DASH);
      this.lastAirDash = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startAirTailSlam() {
      this.setCurrentAbility(SkrytheEntity.Ability.AIR_TAIL_SLAM);
      this.lastAirTailSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startHalt() {
      this.setCurrentAbility(SkrytheEntity.Ability.HALT);
      this.lastHalt = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startOrbFly() {
      this.setCurrentAbility(SkrytheEntity.Ability.ORB_FLY);
      this.lastOrbFly = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSeismicRoar() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.SEISMIC_ROAR) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.SEISMIC_ROAR);
         this.lastSeismicRoar = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startLand() {
      if (!this.isAerial()) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.LAND);
         return BehaviorStatus.SUCCESS;
      }
   }

   public BehaviorStatus startFly() {
      if (this.isAerial()) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.FLY);
         this.lastAirTailSlam = this.tickCount;
         return BehaviorStatus.SUCCESS;
      }
   }

   public BehaviorStatus startAirOrb() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_ORB) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_ORB);
         this.lastAirOrb = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startStuckAttack() {
      if (this.isStuckForLongerThan(10)) {
         if (!this.isEnraged()) {
            this.setWantsToEnrage(true);
         }
      } else if (this.isStuckForLongerThan(2)) {
         if (this.isAerial()) {
            this.setCurrentAbility(SkrytheEntity.Ability.AIR_ORB);
            this.lastAirOrb = this.tickCount;
            return BehaviorStatus.SUCCESS;
         }

         this.setCurrentAbility(SkrytheEntity.Ability.GROUND_ORB);
         this.lastGroundOrb = this.tickCount;
         return BehaviorStatus.SUCCESS;
      }

      return BehaviorStatus.FAILURE;
   }

   public BehaviorStatus startAirKick() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_KICK) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_KICK);
         this.lastAirKick = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startAirClaw() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_CLAW) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_CLAW);
         this.lastAirClaw = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startRush() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.RUSH);
         this.lastRush = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startAirBite() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_BITE) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_BITE);
         this.lastAirBite = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startAirTailSwipe() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAILSWIPE) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_TAILSWIPE);
         this.lastAirTailSwipe = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startLegStomp() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.LEG_STOMP) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.LEG_STOMP);
         this.lastLegStomp = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startStomp() {
      this.setCurrentAbility(SkrytheEntity.Ability.STOMP);
      this.lastStomp = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startCharge() {
      if (this.getChargeState() == SkrytheEntity.ChargeState.SLAM.ordinal()) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.CHARGE);
         this.lastCharge = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startFrontBite() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.FRONT_BITE) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.FRONT_BITE);
         this.lastFrontBite = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startWalkBite() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.WALK_BITE) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.WALK_BITE);
         this.lastWalkBite = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startTailSlam() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.TAIL_SLAM) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.TAIL_SLAM);
         this.lastTailSlam = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startWingSlap() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.WING_SLAP) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.WING_SLAP);
         this.lastWingSlap = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startRoar() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.ROAR) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.ROAR);
         this.lastRoar = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startAirRoar() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_ROAR) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.AIR_ROAR);
         this.lastAirRoar = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus startTailSwipe() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.TAILSWIPE) {
         return BehaviorStatus.SUCCESS;
      } else {
         this.setCurrentAbility(SkrytheEntity.Ability.TAILSWIPE);
         this.lastTailSwipe = this.tickCount;
         return BehaviorStatus.RUNNING;
      }
   }

   public BehaviorStatus updateGroundMovement(LivingEntity target) {
if (this.isAttacking()) {
         return BehaviorStatus.FAILURE;
      } else if (target != null && target.isAlive()) {
         if (this.distanceToSqr(target) <= 36.0D) {
            this.getNavigation().stop();
            return BehaviorStatus.SUCCESS;
         } else {
            if (this.pathUpdateCooldown <= 0) {
               this.pathUpdateCooldown = 25;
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
         double HOVER_ALTITUDE_ABOVE_TARGET = 2.0D;
         double VERTICAL_TOLERANCE = 1.0D;
         double MAX_ENGAGEMENT_DISTANCE_SQUARED = 64.0D;
         int CHASE_DELAY_TICKS = 0;
         int COAST_DURATION_TICKS = 15;
         double CHASE_SPEED = 1.2D;
         double APPROACH_SPEED = 0.4D;
         double HOVER_SPEED = 0.2D;
         if (this.isAttacking()) {
            this.timeTargetOutOfRange = 0;
            this.timeInRange = 0;
            this.getNavigation().stop();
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
            if (horizontalDistanceSq > 64.0D) {
               this.timeInRange = 0;
               ++this.timeTargetOutOfRange;
               if (this.timeTargetOutOfRange > 0) {
                  destinationX = targetPos.x();
                  destinationZ = targetPos.z();
                  dynamicSpeed = 1.2D;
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

            double idealAltitude = targetPos.y() + 2.0D;
            double destinationY;
            if (Math.abs(dragonPos.y() - idealAltitude) > 1.0D) {
               destinationY = idealAltitude;
            } else {
               destinationY = dragonPos.y();
            }

            if (this.pathRecalcTicks > 0) {
               --this.pathRecalcTicks;
            }

            if (!this.getNavigation().isDone() && this.pathRecalcTicks > 0) {
               this.getNavigation().setSpeedModifier(dynamicSpeed);
            } else {
               boolean pathFound = this.getNavigation().moveTo(destinationX, destinationY, destinationZ, dynamicSpeed);
               this.pathRecalcTicks = pathFound ? 10 : 20;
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

   protected void registerServerAnimations() {
      this.animationPlayer.registerAnimation("walk", SkrytheServerAnimations.walk);
      this.animationPlayer.registerAnimation("front_bite", SkrytheServerAnimations.front_bite);
      this.animationPlayer.registerAnimation("start_flying", SkrytheServerAnimations.start_flying);
      this.animationPlayer.registerAnimation("stop_flying", SkrytheServerAnimations.stop_flying);
      this.animationPlayer.registerAnimation("hover_to_flying", SkrytheServerAnimations.hover_to_flying);
      this.animationPlayer.registerAnimation("flying_to_hover", SkrytheServerAnimations.flying_to_hover);
      this.animationPlayer.registerAnimation("tailswipe", SkrytheServerAnimations.tailswipe);
      this.animationPlayer.registerAnimation("roar_right", SkrytheServerAnimations.roar_right);
      this.animationPlayer.registerAnimation("roar_left", SkrytheServerAnimations.roar_left);
      this.animationPlayer.registerAnimation("roar_front", SkrytheServerAnimations.roar_front);
      this.animationPlayer.registerAnimation("air_tailswipe", SkrytheServerAnimations.air_tailswipe);
      this.animationPlayer.registerAnimation("air_bite", SkrytheServerAnimations.air_bite);
      this.animationPlayer.registerAnimation("air_roar", SkrytheServerAnimations.air_roar);
      this.animationPlayer.registerAnimation("rush", SkrytheServerAnimations.rush);
      this.animationPlayer.registerAnimation("enraged_rush_base", SkrytheServerAnimations.enraged_rush_base);
      this.animationPlayer.registerAnimation("tail_slam", SkrytheServerAnimations.tail_slam);
      this.animationPlayer.registerAnimation("charge", SkrytheServerAnimations.charge);
      this.animationPlayer.registerAnimation("charge_start", SkrytheServerAnimations.charge_start);
      this.animationPlayer.registerAnimation("charge_end", SkrytheServerAnimations.charge_end);
      this.animationPlayer.registerAnimation("stomp", SkrytheServerAnimations.stomp);
      this.animationPlayer.registerAnimation("stomp_start", SkrytheServerAnimations.stomp_start);
      this.animationPlayer.registerAnimation("stomp_end", SkrytheServerAnimations.stomp_end);
      this.animationPlayer.registerAnimation("air_enrage", SkrytheServerAnimations.air_enrage);
      this.animationPlayer.registerAnimation("ground_enrage", SkrytheServerAnimations.ground_enrage);
      this.animationPlayer.registerAnimation("leg_stomp", SkrytheServerAnimations.leg_stomp);
      this.animationPlayer.registerAnimation("wing_slap", SkrytheServerAnimations.wing_slap);
      this.animationPlayer.registerAnimation("enraged_front_bite_base", SkrytheServerAnimations.enraged_front_bite_base);
      this.animationPlayer.registerAnimation("enraged_front_bite_success", SkrytheServerAnimations.enraged_front_bite_success);
      this.animationPlayer.registerAnimation("enraged_front_bite_fail", SkrytheServerAnimations.enraged_front_bite_fail);
      this.animationPlayer.registerAnimation("enraged_rush_slide", SkrytheServerAnimations.enraged_rush_slide);
      this.animationPlayer.registerAnimation("enraged_rush_turn", SkrytheServerAnimations.enraged_rush_turn);
      this.animationPlayer.registerAnimation("enraged_rush_rerush", SkrytheServerAnimations.enraged_rush_rerush);
      this.animationPlayer.registerAnimation("enraged_rush_end", SkrytheServerAnimations.enraged_rush_end);
      this.animationPlayer.registerAnimation("air_kick", SkrytheServerAnimations.air_kick);
      this.animationPlayer.registerAnimation("air_orb", SkrytheServerAnimations.air_orb);
      this.animationPlayer.registerAnimation("enraged_air_orb", SkrytheServerAnimations.enraged_air_orb);
      this.animationPlayer.registerAnimation("ground_orb", SkrytheServerAnimations.ground_orb);
      this.animationPlayer.registerAnimation("aerial_assault_rise", SkrytheServerAnimations.aerial_assault_rise);
      this.animationPlayer.registerAnimation("aerial_assault_transition", SkrytheServerAnimations.aerial_assault_transition);
      this.animationPlayer.registerAnimation("aerial_assault_dive", SkrytheServerAnimations.aerial_assault_dive);
      this.animationPlayer.registerAnimation("aerial_assault_crash", SkrytheServerAnimations.aerial_assault_crash);
      this.animationPlayer.registerAnimation("seismic_roar", SkrytheServerAnimations.seismic_roar);
      this.animationPlayer.registerAnimation("ground_stagger", SkrytheServerAnimations.ground_stagger);
      this.animationPlayer.registerAnimation("ground_stagger", SkrytheServerAnimations.ground_stagger);
      this.animationPlayer.registerAnimation("air_stagger", SkrytheServerAnimations.air_stagger);
      this.animationPlayer.registerAnimation("ground_topple", SkrytheServerAnimations.ground_topple);
      this.animationPlayer.registerAnimation("air_topple_fall", SkrytheServerAnimations.air_topple_fall);
      this.animationPlayer.registerAnimation("air_topple_crash", SkrytheServerAnimations.air_topple_crash);
      this.animationPlayer.registerAnimation("air_topple_start", SkrytheServerAnimations.air_topple_start);
      this.animationPlayer.registerAnimation("turn_left", SkrytheServerAnimations.turn_left);
      this.animationPlayer.registerAnimation("turn_right", SkrytheServerAnimations.turn_right);
      this.animationPlayer.registerAnimation("sit", SkrytheServerAnimations.sit);
      this.animationPlayer.registerAnimation("start_sit", SkrytheServerAnimations.start_sit);
      this.animationPlayer.registerAnimation("end_sit", SkrytheServerAnimations.end_sit);
      this.animationPlayer.registerAnimation("flapping", SkrytheServerAnimations.flapping);
      this.animationPlayer.registerAnimation("fly", SkrytheServerAnimations.fly);
      this.animationPlayer.registerAnimation("hover", SkrytheServerAnimations.hover);
      this.animationPlayer.registerAnimation("ground_tail_cut", SkrytheServerAnimations.ground_tail_cut);
      this.animationPlayer.registerAnimation("air_tail_cut_start", SkrytheServerAnimations.air_tail_cut_start);
      this.animationPlayer.registerAnimation("air_tail_cut_fall", SkrytheServerAnimations.air_tail_cut_fall);
      this.animationPlayer.registerAnimation("air_tail_cut_crash", SkrytheServerAnimations.air_tail_cut_crash);
      this.animationPlayer.registerAnimation("ground_right_wing_break", SkrytheServerAnimations.ground_right_wing_break);
      this.animationPlayer.registerAnimation("ground_left_wing_break", SkrytheServerAnimations.ground_left_wing_break);
      this.animationPlayer.registerAnimation("air_right_wing_break", SkrytheServerAnimations.air_right_wing_break);
      this.animationPlayer.registerAnimation("air_left_wing_break", SkrytheServerAnimations.air_left_wing_break);
      this.animationPlayer.registerAnimation("orb_fly", SkrytheServerAnimations.orb_fly);
      this.animationPlayer.registerAnimation("air_dash_turn_right", SkrytheServerAnimations.air_dash_turn_right);
      this.animationPlayer.registerAnimation("air_dash_turn_left", SkrytheServerAnimations.air_dash_turn_left);
      this.animationPlayer.registerAnimation("air_dash_move", SkrytheServerAnimations.air_dash_move);
      this.animationPlayer.registerAnimation("air_dash_stop_right", SkrytheServerAnimations.air_dash_stop_right);
      this.animationPlayer.registerAnimation("air_dash_stop_left", SkrytheServerAnimations.air_dash_stop_left);
      this.animationPlayer.registerAnimation("air_claw", SkrytheServerAnimations.air_claw);
      this.animationPlayer.registerAnimation("air_halt", SkrytheServerAnimations.air_halt);
      this.animationPlayer.registerAnimation("ground_halt", SkrytheServerAnimations.ground_halt);
      this.animationPlayer.registerAnimation("air_tail_slam", SkrytheServerAnimations.air_tail_slam);
      this.animationPlayer.registerAnimation("start_fly_fail", SkrytheServerAnimations.start_fly_fail);
      this.animationPlayer.registerAnimation("walk_bite", SkrytheServerAnimations.walk_bite);
      this.animationPlayer.registerAnimation("left_flinch", SkrytheServerAnimations.left_flinch);
      this.animationPlayer.registerAnimation("right_flinch", SkrytheServerAnimations.right_flinch);
      this.animationPlayer.registerAnimation("front_flinch", SkrytheServerAnimations.front_flinch);
      this.animationPlayer.registerAnimation("body_flinch", SkrytheServerAnimations.body_flinch);
   }

   private void updateServerWalk() {
   }

   protected String getBoneNameForPart(LargeMonsterPartEntity<?> part) {
      if (part == this.head) {
         return "head";
      } else if (part == this.right_wing1) {
         return "right_wing_anchor";
      } else if (part == this.right_wing2) {
         return "right_wing2";
      } else if (part == this.left_wing1) {
         return "left_wing_anchor";
      } else if (part == this.left_wing2) {
         return "left_wing2";
      } else if (part == this.tail) {
         return "tail";
      } else if (part == this.tail1) {
         return "tail1";
      } else if (part == this.tail2) {
         return "tail2";
      } else if (part == this.tail3) {
         return "tail3";
      } else if (part == this.tail4) {
         return "tail4";
      } else if (part == this.tail5) {
         return "tail5";
      } else if (part == this.tail6) {
         return "tail6";
      } else {
         return part == this.tail7 ? "tail7" : null;
      }
   }

   protected Map<String, String> getBoneHierarchy() {
      return SKRYTHE_HIERARCHY;
   }

   protected Map<String, Vec3> getDefaultOffsets() {
      return SKRYTHE_DEFAULT_OFFSETS;
   }

   protected Map<String, Vec3> getDefaultRotations() {
      return SKRYTHE_DEFAULT_ROTATIONS;
   }

   private boolean isTailPart(SkrythePartEntity part) {
      return part == this.tail || part == this.tail1 || part == this.tail2 || part == this.tail3 || part == this.tail4 || part == this.tail5 || part == this.tail6 || part == this.tail7;
   }

   private boolean isRightWingPart(SkrythePartEntity part) {
      return part == this.right_wing1 || part == this.right_wing2;
   }

   private boolean isLeftWingPart(SkrythePartEntity part) {
      return part == this.left_wing1 || part == this.left_wing2;
   }

   protected void setupAnimationStates() {
      this.idleAnimation();
      this.startFlyingAnimation();
      this.stopFlyingAnimation();
      this.flappingAnimation();
      this.flyingAnimation();
      this.hoveringAnimation();
      this.roarAnimation();
      this.tailswipeAnimation();
      this.airTailSwipeAnimation();
      this.airBiteAnimation();
      this.airRoarAnimation();
      this.airKickAnimation();
      this.biteAnimation();
      this.kickAnimation();
      this.chargeAnimation();
      this.stompAnimation();
      this.enrageAnimation();
      this.rushAnimation();
      this.orbAnimation();
      this.aerialAssaultAnimation();
      this.seismicRoarAnimation();
      this.staggerAnimation();
      this.toppleAnimation();
      this.turnAnimation();
      this.deathAnimation();
      this.tailCutAnimation();
      this.wingBreakAnimation();
      this.airDashAnimation();
      this.airClawAnimation();
      this.haltAnimation();
      this.airTailSlamAnimation();
      this.flinchAnimation();
   }

   private void idleAnimation() {
      if (!this.idleAnimation.isStarted() && !this.isFlying()) {
         this.idleAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("idle", 1.0F);
      } else {
         this.animationPlayer.stopAnimation("idle");
      }

   }

   private void airDashAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.TURN_LEFT.ordinal()) {
         if (!this.airDashTurnLeftAnimation.isStarted()) {
            this.airDashTurnLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_dash_turn_left", 1.0F);
         }
      } else {
         this.airDashTurnLeftAnimation.stop();
         this.animationPlayer.stopAnimation("air_dash_turn_left");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.TURN_RIGHT.ordinal()) {
         if (!this.airDashTurnRightAnimation.isStarted()) {
            this.airDashTurnRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_dash_turn_right", 1.0F);
         }
      } else {
         this.airDashTurnRightAnimation.stop();
         this.animationPlayer.stopAnimation("air_dash_turn_right");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.MOVE.ordinal()) {
         if (!this.airDashMoveAnimation.isStarted()) {
            this.airDashMoveAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_dash_move", 1.0F);
         }
      } else {
         this.airDashMoveAnimation.stop();
         this.animationPlayer.stopAnimation("air_dash_move");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.STOP_LEFT.ordinal()) {
         if (!this.airDashStopLeftAnimation.isStarted()) {
            this.airDashStopLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_dash_stop_left", 1.0F);
         }
      } else {
         this.airDashStopLeftAnimation.stop();
         this.animationPlayer.stopAnimation("air_dash_stop_left");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.STOP_RIGHT.ordinal()) {
         if (!this.airDashStopRightAnimation.isStarted()) {
            this.airDashStopRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_dash_stop_right", 1.0F);
         }
      } else {
         this.airDashStopRightAnimation.stop();
         this.animationPlayer.stopAnimation("air_dash_stop_right");
      }

   }

   private void airClawAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_CLAW) {
         if (!this.airClawAnimation.isStarted()) {
            this.airClawAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_claw", 1.0F);
         }
      } else {
         this.airClawAnimation.stop();
         this.animationPlayer.stopAnimation("air_claw");
      }

   }

   private void airTailSlamAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAIL_SLAM) {
         if (!this.airTailSlamAnimation.isStarted()) {
            this.airTailSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_slam", 0.8F);
         }
      } else {
         this.airTailSlamAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_slam");
      }

   }

   private void haltAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.HALT && !this.isAerial()) {
         if (!this.groundHaltAnimation.isStarted()) {
            this.groundHaltAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_halt", 1.2F);
         }
      } else {
         this.groundHaltAnimation.stop();
         this.animationPlayer.stopAnimation("ground_halt");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.HALT && this.isAerial()) {
         if (!this.airHaltAnimation.isStarted()) {
            this.airHaltAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_halt", 1.0F);
         }
      } else {
         this.airHaltAnimation.stop();
         this.animationPlayer.stopAnimation("air_halt");
      }

   }

   private void deathAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.DEATH) {
         if (!this.deathAnimation.isStarted()) {
            this.deathAnimation.start(this.tickCount);
         }
      } else {
         this.deathAnimation.stop();
      }

   }

   private void staggerAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.FRONT_STAGGER && !this.isAerial()) {
         if (!this.groundStaggerAnimation.isStarted()) {
            this.groundStaggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_stagger", 0.8F);
         }
      } else {
         this.groundStaggerAnimation.stop();
         this.animationPlayer.stopAnimation("ground_stagger");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.FRONT_STAGGER && this.isAerial()) {
         if (!this.airStaggerAnimation.isStarted()) {
            this.airStaggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_stagger", 0.8F);
         }
      } else {
         this.airStaggerAnimation.stop();
         this.animationPlayer.stopAnimation("air_stagger");
      }

   }

   private void toppleAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TOPPLE && !this.isAerial()) {
         if (!this.groundToppleAnimation.isStarted()) {
            this.groundToppleAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_topple", 0.8F);
         }
      } else {
         this.groundToppleAnimation.stop();
         this.animationPlayer.stopAnimation("ground_topple");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == SkrytheEntity.AirToppleState.START.ordinal()) {
         if (!this.airToppleStartAnimation.isStarted()) {
            this.airToppleStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_start", 1.0F);
         }
      } else {
         this.airToppleStartAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_start");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == SkrytheEntity.AirToppleState.FALL.ordinal()) {
         if (!this.airToppleFallAnimation.isStarted()) {
            this.airToppleFallAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_fall", 1.0F);
         }
      } else {
         this.airToppleFallAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_fall");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TOPPLE && this.isAerial() && this.getAirToppleState() == SkrytheEntity.AirToppleState.CRASH.ordinal()) {
         if (!this.airToppleCrashAnimation.isStarted()) {
            this.airToppleCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_topple_crash", 0.8F);
         }
      } else {
         this.airToppleCrashAnimation.stop();
         this.animationPlayer.stopAnimation("air_topple_crash");
      }

   }

   private void tailCutAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TAIL_CUT && !this.isAerial()) {
         if (!this.groundTailCutAnimation.isStarted()) {
            this.groundTailCutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_tail_cut", 1.0F);
         }
      } else {
         this.groundTailCutAnimation.stop();
         this.animationPlayer.stopAnimation("ground_tail_cut");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == SkrytheEntity.AirTailCutState.START.ordinal()) {
         if (!this.airTailCutStartAnimation.isStarted()) {
            this.airTailCutStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_start", 1.0F);
         }
      } else {
         this.airTailCutStartAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_start");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == SkrytheEntity.AirTailCutState.FALL.ordinal()) {
         if (!this.airTailCutFallAnimation.isStarted()) {
            this.airTailCutFallAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_fall", 1.0F);
         }
      } else {
         this.airTailCutFallAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_fall");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.TAIL_CUT && this.isAerial() && this.getAirTailCutState() == SkrytheEntity.AirTailCutState.CRASH.ordinal()) {
         if (!this.airTailCutCrashAnimation.isStarted()) {
            this.airTailCutCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tail_cut_crash", 1.0F);
         }
      } else {
         this.airTailCutCrashAnimation.stop();
         this.animationPlayer.stopAnimation("air_tail_cut_crash");
      }

   }

   private void wingBreakAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_STAGGER && !this.isAerial()) {
         if (!this.groundRightWingBreakAnimation.isStarted()) {
            this.groundRightWingBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_right_wing_break", 0.8F);
         }
      } else {
         this.groundRightWingBreakAnimation.stop();
         this.animationPlayer.stopAnimation("ground_right_wing_break");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_STAGGER && this.isAerial()) {
         if (!this.airRightWingBreakAnimation.isStarted()) {
            this.airRightWingBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_right_wing_break", 0.8F);
         }
      } else {
         this.airRightWingBreakAnimation.stop();
         this.animationPlayer.stopAnimation("air_right_wing_break");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.LEFT_STAGGER && !this.isAerial()) {
         if (!this.groundLeftWingBreakAnimation.isStarted()) {
            this.groundLeftWingBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_left_wing_break", 0.8F);
         }
      } else {
         this.groundLeftWingBreakAnimation.stop();
         this.animationPlayer.stopAnimation("ground_left_wing_break");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.STAGGER && this.getCurrentStaggerState() == SkrytheEntity.StaggerState.LEFT_STAGGER && this.isAerial()) {
         if (!this.airLeftWingBreakAnimation.isStarted()) {
            this.airLeftWingBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_left_wing_break", 0.8F);
         }
      } else {
         this.airLeftWingBreakAnimation.stop();
         this.animationPlayer.stopAnimation("air_left_wing_break");
      }

   }

   private void turnAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.TURN && this.getTurnState() == SkrytheEntity.TurnState.RIGHT.ordinal()) {
         if (!this.turnRightAnimation.isStarted()) {
            this.turnRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_right", 1.0F);
         }
      } else {
         this.turnRightAnimation.stop();
         this.animationPlayer.stopAnimation("turn_right");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.TURN && this.getTurnState() == SkrytheEntity.TurnState.LEFT.ordinal()) {
         if (!this.turnLeftAnimation.isStarted()) {
            this.turnLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_left", 1.0F);
         }
      } else {
         this.turnLeftAnimation.stop();
         this.animationPlayer.stopAnimation("turn_left");
      }

   }

   private void biteAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.WING_SLAP) {
         if (!this.wingSlapAnimation.isStarted()) {
            this.wingSlapAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("wing_slap", 1.0F);
         }
      } else {
         this.wingSlapAnimation.stop();
         this.animationPlayer.stopAnimation("wing_slap");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.FRONT_BITE) {
         if (!this.frontBiteAnimation.isStarted()) {
            this.frontBiteAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("front_bite", 1.0F);
         }
      } else {
         this.frontBiteAnimation.stop();
         this.animationPlayer.stopAnimation("front_bite");
      }

      if (this.wasFrontBitingLastTick && this.getCurrentAbility() != SkrytheEntity.Ability.FRONT_BITE) {
         this.frontBiteEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("front_bite_end", 1.0F);
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.WALK_BITE) {
         if (!this.walkBiteAnimation.isStarted()) {
            this.walkBiteAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("walk_bite", 1.0F);
         }
      } else {
         this.walkBiteAnimation.stop();
         this.animationPlayer.stopAnimation("walk_bite");
      }

      if (this.wasWalkBitingLastTick && this.getCurrentAbility() != SkrytheEntity.Ability.WALK_BITE) {
         this.walkBiteEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("walk_bite_end", 1.0F);
      }

      this.wasFrontBitingLastTick = this.getCurrentAbility() == SkrytheEntity.Ability.FRONT_BITE;
      this.wasWalkBitingLastTick = this.getCurrentAbility() == SkrytheEntity.Ability.WALK_BITE;
   }

   private void startFlyingAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.FLY && this.getFlyState() == SkrytheEntity.FlyState.SUCCESS.ordinal()) {
         if (!this.startFlyingAnimation.isStarted()) {
            this.startFlyingAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("start_flying", 1.0F);
         }
      } else {
         this.startFlyingAnimation.stop();
         this.animationPlayer.stopAnimation("start_flying");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.FLY && this.getFlyState() == SkrytheEntity.FlyState.FAIL.ordinal()) {
         if (!this.startFlyFailAnimation.isStarted()) {
            this.startFlyFailAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("start_fly_fail", 0.8F);
         }
      } else {
         this.startFlyFailAnimation.stop();
         this.animationPlayer.stopAnimation("start_fly_fail");
      }

   }

   private void stopFlyingAnimation() {
      if (this.getLandState() == SkrytheEntity.LandState.LAND.ordinal()) {
         if (!this.stopFlyingAnimation.isStarted()) {
            this.stopFlyingAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stop_flying", 1.0F);
         }
      } else {
         this.stopFlyingAnimation.stop();
         this.animationPlayer.stopAnimation("stop_flying");
      }

   }

   private void flyingAnimation() {
      boolean shouldFly = this.isFlying() && !this.isHovering() && !this.isAttacking() && this.isAerial();
      if (shouldFly) {
         if (!this.flyAnimation.isStarted()) {
            this.flyAnimation.start(this.tickCount);
            if (this.wasHoveringLastTick) {
               this.hoverToFlyingAnimation.start(this.tickCount);
               this.animationPlayer.playAnimation("hover_to_flying", 1.0F);
            }
         }
      } else {
         this.flyAnimation.stop();
         this.animationPlayer.stopAnimation("hover_to_flying");
      }

      this.wasHoveringLastTick = this.isHovering();
   }

   private void hoveringAnimation() {
      boolean shouldHover = !this.isFlying() && this.isHovering() && !this.isAttacking() && this.isAerial() || this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.NONE.ordinal();
      if (shouldHover) {
         if (!this.hoverAnimation.isStarted()) {
            this.hoverAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("hover", 1.0F);
            if (this.wasFlyingLastTick) {
               this.flyingToHoverAnimation.start(this.tickCount);
               this.animationPlayer.playAnimation("flying_to_hover", 1.0F);
            }
         }
      } else {
         this.hoverAnimation.stop();
         this.animationPlayer.stopAnimation("hover");
         this.animationPlayer.stopAnimation("flying_to_hover");
      }

      this.wasFlyingLastTick = this.isFlying();
   }

   private void flappingAnimation() {
      if (this.isAerial() && (!this.isAttacking() || this.getCurrentAbility() == SkrytheEntity.Ability.AIR_DASH && this.getAirDashState() == SkrytheEntity.AirDashState.NONE.ordinal())) {
         if (!this.flappingAnimation.isStarted()) {
            this.flappingAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("flapping", 1.5F);
         }
      } else {
         this.flappingAnimation.stop();
         this.animationPlayer.stopAnimation("flapping");
      }

   }

   private void roarAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.ROAR && this.getRoarState() == SkrytheEntity.RoarState.RIGHT.ordinal()) {
         if (!this.roarRightAnimation.isStarted()) {
            this.roarRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roar_right", 1.0F);
         }
      } else {
         this.roarRightAnimation.stop();
         this.animationPlayer.stopAnimation("roar_right");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.ROAR && this.getRoarState() == SkrytheEntity.RoarState.LEFT.ordinal()) {
         if (!this.roarLeftAnimation.isStarted()) {
            this.roarLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roar_left", 1.0F);
         }
      } else {
         this.roarLeftAnimation.stop();
         this.animationPlayer.stopAnimation("roar_left");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.ROAR && this.getRoarState() == SkrytheEntity.RoarState.FRONT.ordinal()) {
         if (!this.roarFrontAnimation.isStarted()) {
            this.roarFrontAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roar_front", 1.0F);
         }
      } else {
         this.roarFrontAnimation.stop();
         this.animationPlayer.stopAnimation("roar_front");
      }

   }

   private void tailswipeAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.TAILSWIPE) {
         if (!this.tailswipeAnimation.isStarted()) {
            this.tailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tailswipe", 1.0F);
         }
      } else {
         this.tailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("tailswipe");
      }

   }

   private void airTailSwipeAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_TAILSWIPE) {
         if (!this.airTailswipeAnimation.isStarted()) {
            this.airTailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_tailswipe", 1.0F);
         }
      } else {
         this.airTailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("air_tailswipe");
      }

   }

   private void airRoarAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_ROAR) {
         if (!this.airRoarAnimation.isStarted()) {
            this.airRoarAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_roar", 1.0F);
         }
      } else {
         this.airRoarAnimation.stop();
         this.animationPlayer.stopAnimation("air_roar");
      }

   }

   private void kickAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.TAIL_SLAM) {
         if (!this.tailSlamAnimation.isStarted()) {
            this.tailSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tail_slam", 1.0F);
         }
      } else {
         this.tailSlamAnimation.stop();
         this.animationPlayer.stopAnimation("tail_slam");
      }

   }

   private void chargeAnimation() {
      if (this.getChargeState() == SkrytheEntity.ChargeState.CHARGING.ordinal()) {
         if (!this.chargeAnimation.isStarted()) {
            this.chargeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("charge", 1.2F);
         }
      } else {
         this.chargeAnimation.stop();
         this.animationPlayer.stopAnimation("charge");
      }

      if (this.getChargeState() == SkrytheEntity.ChargeState.STARTUP.ordinal()) {
         if (!this.chargeStartAnimation.isStarted()) {
            this.chargeStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("charge_start", 1.0F);
         }
      } else {
         this.chargeStartAnimation.stop();
         this.animationPlayer.stopAnimation("charge_start");
      }

      if (this.getChargeState() == SkrytheEntity.ChargeState.SLAM.ordinal()) {
         if (!this.chargeEndAnimation.isStarted()) {
            this.chargeEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("charge_end", 1.0F);
         }
      } else {
         this.chargeEndAnimation.stop();
         this.animationPlayer.stopAnimation("charge_end");
      }

   }

   private void stompAnimation() {
      if (this.getStompState() == SkrytheEntity.StompState.AIRBORNE.ordinal()) {
         if (!this.stompAnimation.isStarted()) {
            this.stompAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stomp", 1.0F);
         }
      } else {
         this.stompAnimation.stop();
         this.animationPlayer.stopAnimation("stomp");
      }

      if (this.getStompState() == SkrytheEntity.StompState.STARTUP.ordinal()) {
         if (!this.stompStartAnimation.isStarted()) {
            this.stompStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stomp_start", 1.0F);
         }
      } else {
         this.stompStartAnimation.stop();
         this.animationPlayer.stopAnimation("stomp_start");
      }

      if (this.getStompState() == SkrytheEntity.StompState.SLAM.ordinal()) {
         if (!this.stompEndAnimation.isStarted()) {
            this.stompEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stomp_end", 1.0F);
         }
      } else {
         this.stompEndAnimation.stop();
         this.animationPlayer.stopAnimation("stomp_end");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.LEG_STOMP) {
         if (!this.legStompAnimation.isStarted()) {
            this.legStompAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("leg_stomp", 1.3F);
         }
      } else {
         this.legStompAnimation.stop();
         this.animationPlayer.stopAnimation("leg_stomp");
      }

   }

   private void airBiteAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_BITE) {
         if (!this.airBiteAnimation.isStarted()) {
            this.airBiteAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_bite", 1.0F);
         }
      } else {
         this.airBiteAnimation.stop();
         this.animationPlayer.stopAnimation("air_bite");
      }

   }

   private void enrageAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.ENRAGE && this.isAerial()) {
         if (!this.airEnrageAnimation.isStarted()) {
            this.airEnrageAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_enrage", 0.8F);
         }
      } else {
         this.airEnrageAnimation.stop();
         this.animationPlayer.stopAnimation("air_enrage");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.ENRAGE && !this.isAerial()) {
         if (!this.groundEnrageAnimation.isStarted()) {
            this.groundEnrageAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_enrage", 0.8F);
         }
      } else {
         this.groundEnrageAnimation.stop();
         this.animationPlayer.stopAnimation("ground_enrage");
      }

   }

   private void rushAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && !this.isAbilityEnraged()) {
         if (!this.rushAnimation.isStarted()) {
            this.rushAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("rush", 0.8F);
         }
      } else {
         this.rushAnimation.stop();
         this.animationPlayer.stopAnimation("rush");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && this.isAbilityEnraged() && this.getEnragedRushState() == SkrytheEntity.EnragedRushState.BASE.ordinal()) {
         if (!this.enragedRushBaseAnimation.isStarted()) {
            this.enragedRushBaseAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_rush_base", 0.8F);
         }
      } else {
         this.enragedRushBaseAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_rush_base");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && this.isAbilityEnraged() && this.getEnragedRushState() == SkrytheEntity.EnragedRushState.SLIDE.ordinal()) {
         if (!this.enragedRushSlideAnimation.isStarted()) {
            this.enragedRushSlideAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_rush_slide", 1.0F);
         }
      } else {
         this.enragedRushSlideAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_rush_slide");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && this.isAbilityEnraged() && this.getEnragedRushState() == SkrytheEntity.EnragedRushState.TURN.ordinal()) {
         if (!this.enragedRushTurnAnimation.isStarted()) {
            this.enragedRushTurnAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_rush_turn", 1.0F);
         }
      } else {
         this.enragedRushTurnAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_rush_turn");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && this.isAbilityEnraged() && this.getEnragedRushState() == SkrytheEntity.EnragedRushState.RE_RUSH.ordinal()) {
         if (!this.enragedRushReRushAnimation.isStarted()) {
            this.enragedRushReRushAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_rush_rerush", 1.0F);
         }
      } else {
         this.enragedRushReRushAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_rush_rerush");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.RUSH && this.isAbilityEnraged() && this.getEnragedRushState() == SkrytheEntity.EnragedRushState.END.ordinal()) {
         if (!this.enragedRushEndAnimation.isStarted()) {
            this.enragedRushEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_rush_end", 1.0F);
         }
      } else {
         this.enragedRushEndAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_rush_end");
      }

   }

   private void airKickAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_KICK) {
         if (!this.airKickAnimation.isStarted()) {
            this.airKickAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_kick", 0.8F);
         }
      } else {
         this.airKickAnimation.stop();
         this.animationPlayer.stopAnimation("air_kick");
      }

   }

   private void orbAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_ORB && !this.isAbilityEnraged()) {
         if (!this.airOrbAnimation.isStarted()) {
            this.airOrbAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("air_orb", 0.8F);
         }
      } else {
         this.airOrbAnimation.stop();
         this.animationPlayer.stopAnimation("air_orb");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AIR_ORB && this.isAbilityEnraged()) {
         if (!this.enragedAirOrbAnimation.isStarted()) {
            this.enragedAirOrbAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_air_orb", 0.8F);
         }
      } else {
         this.enragedAirOrbAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_air_orb");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.GROUND_ORB) {
         if (!this.groundOrbAnimation.isStarted()) {
            this.groundOrbAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("ground_orb", 0.8F);
         }
      } else {
         this.groundOrbAnimation.stop();
         this.animationPlayer.stopAnimation("ground_orb");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.ORB_FLY) {
         if (!this.orbFlyAnimation.isStarted()) {
            this.orbFlyAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("orb_fly");
         }
      } else {
         this.orbFlyAnimation.stop();
         this.animationPlayer.stopAnimation("orb_fly");
      }

   }

   private void aerialAssaultAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.AERIAL_ASSAULT && this.getAerialAssaultState() == SkrytheEntity.AerialAssaultState.RISE.ordinal()) {
         if (!this.aerialAssaultRiseAnimation.isStarted()) {
            this.aerialAssaultRiseAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("aerial_assault_rise", 1.0F);
         }
      } else {
         this.aerialAssaultRiseAnimation.stop();
         this.animationPlayer.stopAnimation("aerial_assault_rise");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AERIAL_ASSAULT && this.getAerialAssaultState() == SkrytheEntity.AerialAssaultState.TRANSITION.ordinal()) {
         if (!this.aerialAssaultTransitionAnimation.isStarted()) {
            this.aerialAssaultTransitionAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("aerial_assault_transition", 1.0F);
         }
      } else {
         this.aerialAssaultTransitionAnimation.stop();
         this.animationPlayer.stopAnimation("aerial_assault_transition");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AERIAL_ASSAULT && this.getAerialAssaultState() == SkrytheEntity.AerialAssaultState.DIVE.ordinal()) {
         if (!this.aerialAssaultDiveAnimation.isStarted()) {
            this.aerialAssaultDiveAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("aerial_assault_dive", 1.0F);
         }
      } else {
         this.aerialAssaultDiveAnimation.stop();
         this.animationPlayer.stopAnimation("aerial_assault_dive");
      }

      if (this.getCurrentAbility() == SkrytheEntity.Ability.AERIAL_ASSAULT && this.getAerialAssaultState() == SkrytheEntity.AerialAssaultState.CRASH.ordinal()) {
         if (!this.aerialAssaultCrashAnimation.isStarted()) {
            this.aerialAssaultCrashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("aerial_assault_crash", 1.0F);
         }
      } else {
         this.aerialAssaultCrashAnimation.stop();
         this.animationPlayer.stopAnimation("aerial_assault_crash");
      }

   }

   private void seismicRoarAnimation() {
      if (this.getCurrentAbility() == SkrytheEntity.Ability.SEISMIC_ROAR) {
         if (!this.seismicRoarAnimation.isStarted()) {
            this.seismicRoarAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("seismic_roar", 1.0F);
         }
      } else {
         this.seismicRoarAnimation.stop();
         this.animationPlayer.stopAnimation("seismic_roar");
      }

   }

   private void flinchAnimation() {
      if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.FRONT_FLINCH) {
         if (!this.frontFlinchAnimation.isStarted()) {
            this.frontFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("front_flinch", 1.0F);
         }
      } else {
         this.frontFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("front_flinch");
      }

      if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.RIGHT_FLINCH) {
         if (!this.rightFlinchAnimation.isStarted()) {
            this.rightFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_flinch", 1.0F);
         }
      } else {
         this.rightFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("right_flinch");
      }

      if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.LEFT_FLINCH) {
         if (!this.leftFlinchAnimation.isStarted()) {
            this.leftFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_flinch", 1.0F);
         }
      } else {
         this.leftFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("left_flinch");
      }

      if (this.getCurrentStaggerState() == SkrytheEntity.StaggerState.BODY_FLINCH) {
         if (!this.bodyFlinchAnimation.isStarted()) {
            this.bodyFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("body_flinch", 1.0F);
         }
      } else {
         this.bodyFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("body_flinch");
      }

   }

   public void enableFly() {
      this.entityData.set(AERIAL, true);
      this.changeNavigation(this.level(), true);
      this.setNoGravity(true);
      this.changeMoveControl(0);
      this.landingCooldown = 1000;
   }

   public void disableFly() {
      this.entityData.set(AERIAL, false);
      this.changeNavigation(this.level(), false);
      this.setNoGravity(false);
      this.changeMoveControl(1);
      this.flightCooldown = 1000;
   }

   protected void changeNavigation(Level pLevel, boolean flying) {
      if (flying) {
         this.navigation = new BigMobFlyingPathNavigation(this, this.level());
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

   public boolean causeFallDamage(float pFallDistance, float pMultiplier, DamageSource pSource) {
      return false;
   }

   protected void updateWalkAnimation(float pPartialTick) {
      float f;
      if (this.getPose() == Pose.STANDING && !this.isAerial() && !this.isAttacking()) {
         f = Math.min(pPartialTick * 6.0F, 1.0F);
      } else {
         f = 0.0F;
      }

      this.walkAnimation.update(f * this.walkAnimSpeedScale(), 0.2F);
   }

   public boolean isAttacking() {
      return this.getCurrentAbility() != this.getNoneAbility();
   }

   public SkrytheEntity.Ability getNoneAbility() {
      return SkrytheEntity.Ability.NONE;
   }

   public SkrytheEntity.StaggerState getNoneStagger() {
      return SkrytheEntity.StaggerState.NONE;
   }

   public boolean isTailCut() {
      return this.entityData.get(TAIL_CUT);
   }

   public void setTailCut(boolean tailCut) {
      this.entityData.set(TAIL_CUT, tailCut);
      if (tailCut) {
         this.tail4.discard();
         this.tail5.discard();
         this.tail6.discard();
         this.tail7.discard();
      }

   }

   public boolean isAttackAbility() {
      SkrytheEntity.Ability ability = this.getCurrentAbility();
      return ability != SkrytheEntity.Ability.TURN && ability != SkrytheEntity.Ability.AIR_DASH && ability != SkrytheEntity.Ability.HALT && ability != SkrytheEntity.Ability.STAGGER && ability != SkrytheEntity.Ability.NONE;
   }

   public boolean isAerial() {
      return this.entityData.get(AERIAL);
   }

   public boolean isFlying() {
      return this.entityData.get(FLY);
   }

   public void setFlying(boolean flying) {
      this.entityData.set(FLY, flying);
   }

   public boolean isHovering() {
      return this.entityData.get(HOVER);
   }

   public void setHovering(boolean hovering) {
      this.entityData.set(HOVER, hovering);
   }

   public int getLandState() {
      return this.entityData.get(LAND_STATE);
   }

   public int getFlyState() {
      return this.entityData.get(FLY_STATE);
   }

   public int getStompState() {
      return this.entityData.get(STOMP_STATE);
   }

   public int getChargeState() {
      return this.entityData.get(CHARGE_STATE);
   }

   public int getEnragedFrontBiteState() {
      return this.entityData.get(ENRAGED_FRONT_BITE_STATE);
   }

   public int getEnragedRushState() {
      return this.entityData.get(ENRAGED_RUSH_STATE);
   }

   public int getAerialAssaultState() {
      return this.entityData.get(AERIAL_ASSAULT_STATE);
   }

   public int getAirToppleState() {
      return this.entityData.get(AIR_TOPPLE_STATE);
   }

   public int getAirTailCutState() {
      return this.entityData.get(AIR_TAIL_CUT_STATE);
   }

   public int getTurnState() {
      return this.entityData.get(TURN_STATE);
   }

   public int getRoarState() {
      return this.entityData.get(ROAR_STATE);
   }

   public int getAirDashState() {
      return this.entityData.get(AIR_DASH_STATE);
   }

   public void setLandState(int state) {
      this.entityData.set(LAND_STATE, state);
   }

   public void setFlyState(int state) {
      this.entityData.set(FLY_STATE, state);
   }

   public void setChargeState(int state) {
      this.entityData.set(CHARGE_STATE, state);
   }

   public void setStompState(int state) {
      this.entityData.set(STOMP_STATE, state);
   }

   public void setEnragedFrontBiteState(int state) {
      this.entityData.set(ENRAGED_FRONT_BITE_STATE, state);
   }

   public void setEnragedRushState(int state) {
      this.entityData.set(ENRAGED_RUSH_STATE, state);
   }

   public void setAerialAssaultState(int state) {
      this.entityData.set(AERIAL_ASSAULT_STATE, state);
   }

   public void setAirToppleState(int state) {
      this.entityData.set(AIR_TOPPLE_STATE, state);
   }

   public void setAirTailCutState(int state) {
      this.entityData.set(AIR_TAIL_CUT_STATE, state);
   }

   public void setTurnState(int state) {
      this.entityData.set(TURN_STATE, state);
   }

   public void setAirDashState(int state) {
      this.entityData.set(AIR_DASH_STATE, state);
   }

   public void setRoarState(int state) {
      this.entityData.set(ROAR_STATE, state);
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putInt("FlightCooldown", this.flightCooldown);
      pCompound.putInt("LandingCooldown", this.landingCooldown);
      pCompound.putBoolean("IsAerial", this.isAerial());
      pCompound.putBoolean("TailCut", this.isTailCut());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.flightCooldown = pCompound.getInt("FlightCooldown");
      this.landingCooldown = pCompound.getInt("LandingCooldown");
      this.entityData.set(AERIAL, pCompound.getBoolean("IsAerial"));
      this.entityData.set(TAIL_CUT, pCompound.getBoolean("TailCut"));
      if (this.isTailCut()) {
         this.tail4.discard();
         this.tail5.discard();
         this.tail6.discard();
         this.tail7.discard();
      }

      if (this.isAerial()) {
         this.enableFly();
      }

   }

   protected void tickDeath() {
      ++this.deathTime;
      this.setCurrentAbility(SkrytheEntity.Ability.DEATH);
      if (this.deathTime >= 100 && !this.level().isClientSide() && !this.isRemoved()) {
         this.level().broadcastEntityEvent(this, (byte)60);
         this.remove(RemovalReason.KILLED);
      }

   }

   public boolean isFlashable() {
      return true;
   }

   public static enum Ability implements IMonsterAbilities<SkrytheEntity.Ability> {
      NONE,
      ROAR,
      TAILSWIPE,
      AIR_ROAR,
      WING_SLAP,
      TAIL_SLAM,
      FRONT_BITE,
      CHARGE,
      STOMP,
      LEG_STOMP,
      AIR_TAILSWIPE,
      AIR_BITE,
      ENRAGE,
      RUSH,
      FLY,
      LAND,
      AIR_KICK,
      AIR_ORB,
      ORB_FLY,
      AIR_DASH,
      AERIAL_ASSAULT,
      SEISMIC_ROAR,
      STAGGER,
      GROUND_ORB,
      TURN,
      DEATH,
      AIR_CLAW,
      HALT,
      AIR_TAIL_SLAM,
      WALK_BITE;

      private Ability() {
      }

      public int getOrdinal() {
         return this.ordinal();
      }

      public SkrytheEntity.Ability getNone() {
         return NONE;
      }
   }

   public static enum AerialAssaultState {
      NONE,
      RISE,
      TRANSITION,
      DIVE,
      CRASH;

      private AerialAssaultState() {
      }
   }

   public static enum AirDashState {
      NONE,
      TURN_LEFT,
      TURN_RIGHT,
      MOVE,
      STOP_LEFT,
      STOP_RIGHT;

      private AirDashState() {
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

   public static enum ChargeState {
      NONE,
      STARTUP,
      CHARGING,
      SLAM;

      private ChargeState() {
      }
   }

   public static enum EnragedFrontBiteState {
      NONE,
      BASE,
      SUCCESS,
      FAIL;

      private EnragedFrontBiteState() {
      }
   }

   public static enum EnragedRushState {
      NONE,
      BASE,
      SLIDE,
      TURN,
      RE_RUSH,
      END;

      private EnragedRushState() {
      }
   }

   public static enum FlyState {
      NONE,
      SUCCESS,
      FAIL;

      private FlyState() {
      }
   }

   public static enum LandState {
      NONE,
      DESCEND,
      LAND;

      private LandState() {
      }
   }

   public static enum RoarState {
      NONE,
      LEFT,
      RIGHT,
      FRONT;

      private RoarState() {
      }
   }

   public static enum StaggerState implements IMonsterStaggers<SkrytheEntity.StaggerState> {
      NONE,
      FRONT_STAGGER,
      TOPPLE,
      TAIL_CUT,
      RIGHT_STAGGER,
      LEFT_STAGGER,
      FRONT_FLINCH,
      LEFT_FLINCH,
      RIGHT_FLINCH,
      BODY_FLINCH;

      private StaggerState() {
      }
   }

   public static enum StompState {
      NONE,
      STARTUP,
      AIRBORNE,
      SLAM;

      private StompState() {
      }
   }

   public static enum TurnState {
      NONE,
      RIGHT,
      LEFT;

      private TurnState() {
      }
   }
}
