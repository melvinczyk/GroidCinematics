package com.groid.cinematics.added.monsterexpansion.entity.custom;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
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
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.RakothGroundBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothBodyFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothChargeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothEnrageGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothFrontFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothHeadSwipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothLeftFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothLeftStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothRightFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothRightStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothRoarGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothRollGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothSlideGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothSmashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothSpinGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTailCutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTailSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTailSweepGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTailswipeGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTemperGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothToppleGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rakoth.RakothTurnGoal;
import com.groid.cinematics.added.monsterexpansion.entity.animations.RakothAnimationState;
import com.groid.cinematics.added.monsterexpansion.entity.animations.RakothServerAnimations;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.network.GenericParticlePacket;
import com.groid.cinematics.added.monsterexpansion.network.ModNetwork;
import com.groid.cinematics.added.monsterexpansion.particles.ModParticles;
import com.groid.cinematics.added.monsterexpansion.particles.options.ColorParticleOptions;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RakothEntity extends AbstractLargeMonster<RakothEntity.Ability, RakothEntity.StaggerState> {
   public static final double BASE_MAX_HEALTH = 750.0D;
   public static final double BASE_ATTACK_DAMAGE = 15.0D;
   private final RakothAnimationState rakothAnimationState;
   private static final Map<String, String> RAKOTH_HIERARCHY = ImmutableMap.<String, String>builder().put("torso", "Rakoth").put("upper", "torso").put("neck1", "upper").put("neck2", "neck1").put("neck3", "neck2").put("head", "neck3").put("jaw", "head").put("left_arm", "upper").put("left_forearm", "left_arm").put("left_hand", "left_forearm").put("left_finger1", "left_hand").put("left_finger2", "left_hand").put("left_finger3", "left_hand").put("right_arm", "upper").put("right_forearm", "right_arm").put("right_hand", "right_forearm").put("right_finger1", "right_hand").put("right_finger2", "right_hand").put("right_finger3", "right_hand").put("lower", "torso").put("hip", "lower").put("tail1", "hip").put("tail1_anchor", "tail1").put("tail2", "tail1").put("tail2_anchor", "tail2").put("tail3", "tail2").put("tail3_anchor", "tail3").put("tail4", "tail3").put("tail4_anchor", "tail4").put("tail5", "tail4").put("tail5_anchor", "tail5").put("tail6", "tail5").put("tail6_anchor", "tail6").put("tail7", "tail6").put("tail7_anchor", "tail7").put("tail8", "tail7").put("tail8_anchor", "tail8").put("left_leg", "hip").put("left_knee", "left_leg").put("left_foot", "left_knee").put("left_toe1", "left_foot").put("left_toe2", "left_foot").put("left_toe3", "left_foot").put("right_leg", "hip").put("right_knee", "right_leg").put("right_foot", "right_knee").put("right_toe1", "right_foot").put("right_toe2", "right_foot").put("right_toe3", "right_foot").build();
   private static final Map<String, Vec3> RAKOTH_DEFAULT_OFFSETS = ImmutableMap.<String, Vec3>builder().put("torso", new Vec3(0.0D, 3.0D, -1.875D)).put("upper", new Vec3(0.0D, 0.45D, 0.975D)).put("neck1", new Vec3(0.0D, 0.0D, -1.65D)).put("neck2", new Vec3(0.0D, 0.0D, -1.65D)).put("neck3", new Vec3(0.0D, -0.075D, -1.425D)).put("head", new Vec3(0.0D, -0.15D, -0.975D)).put("jaw", new Vec3(0.0D, -0.74975D, -0.0318625D)).put("left_arm", new Vec3(-0.975D, -1.9038D, -1.8235D)).put("left_forearm", new Vec3(-0.075D, -0.751425D, 0.4923125D)).put("left_hand", new Vec3(0.1125D, -1.2262875D, -0.0629125D)).put("left_finger1", new Vec3(0.0D, -0.24375D, -0.45375D)).put("left_finger2", new Vec3(-0.196425D, -0.24375D, 0.2400375D)).put("left_finger3", new Vec3(0.196425D, -0.24375D, 0.2400375D)).put("right_arm", new Vec3(0.975D, -1.9038D, -1.8235D)).put("right_forearm", new Vec3(0.075D, -0.751425D, -0.1076875D)).put("right_hand", new Vec3(-0.1125D, -1.2262875D, -0.0629125D)).put("right_finger1", new Vec3(0.0D, -0.24375D, -0.45375D)).put("right_finger2", new Vec3(0.196425D, -0.24375D, 0.2400375D)).put("right_finger3", new Vec3(-0.196425D, -0.24375D, 0.2400375D)).put("lower", new Vec3(0.0D, 0.45D, 0.975D)).put("hip", new Vec3(0.0D, -0.075D, 1.65D)).put("tail1", new Vec3(0.0D, -0.075D, 1.65D)).put("tail1_anchor", new Vec3(0.0D, -1.05D, 0.825D)).put("tail2", new Vec3(0.0D, -0.15D, 1.65D)).put("tail2_anchor", new Vec3(0.0D, -0.75D, 0.825D)).put("tail3", new Vec3(0.0D, 0.0D, 1.65D)).put("tail3_anchor", new Vec3(0.0D, -0.525D, 0.825D)).put("tail4", new Vec3(0.0D, 0.0D, 1.65D)).put("tail4_anchor", new Vec3(0.0D, -0.45D, 0.825D)).put("tail5", new Vec3(0.0D, -0.15D, 1.65D)).put("tail5_anchor", new Vec3(0.0D, -0.3D, 0.825D)).put("tail6", new Vec3(0.0D, 0.0D, 1.65D)).put("tail6_anchor", new Vec3(0.0D, -0.225D, 0.75D)).put("tail7", new Vec3(0.0D, 0.0D, 1.65D)).put("tail7_anchor", new Vec3(0.0D, -0.15D, 0.825D)).put("tail8", new Vec3(0.0D, 0.286525D, 1.6249375D)).put("tail8_anchor", new Vec3(0.0D, -0.15D, 0.825D)).put("left_leg", new Vec3(-0.975D, -2.01619375D, 1.8431625D)).put("left_knee", new Vec3(-0.075D, -1.18158125D, -0.1140875D)).put("left_foot", new Vec3(0.1125D, -1.02395D, 0.042425D)).put("left_toe1", new Vec3(0.0D, -0.24375D, 0.60375D)).put("left_toe2", new Vec3(-0.196425D, -0.24375D, -0.0900375D)).put("left_toe3", new Vec3(0.196425D, -0.24375D, -0.0900375D)).put("right_leg", new Vec3(0.975D, -2.01619375D, 1.8431625D)).put("right_knee", new Vec3(0.075D, -1.18158125D, -0.1140875D)).put("right_foot", new Vec3(-0.1125D, -1.02395D, 0.042425D)).put("right_toe1", new Vec3(0.0D, -0.24375D, 0.60375D)).put("right_toe2", new Vec3(0.196425D, -0.24375D, -0.0900375D)).put("right_toe3", new Vec3(-0.196425D, -0.24375D, -0.0900375D)).build();
   private static final Map<String, Vec3> RAKOTH_DEFAULT_ROTATIONS = ImmutableMap.<String, Vec3>builder().put("upper", new Vec3(0.26179999113082886D, 0.0D, 0.0D)).put("neck1", new Vec3(0.1745000034570694D, 0.0D, 0.0D)).put("neck2", new Vec3(0.1745000034570694D, 0.0D, 0.0D)).put("neck3", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("head", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("jaw", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("left_arm", new Vec3(0.5235999822616577D, 0.0D, 0.0D)).put("left_forearm", new Vec3(-1.4835000038146973D, 0.0D, 0.0D)).put("left_hand", new Vec3(0.6980999708175659D, 0.0D, 0.0D)).put("left_finger1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_finger2", new Vec3(0.0D, -0.305400013923645D, 0.0D)).put("left_finger3", new Vec3(0.0D, 0.305400013923645D, 0.0D)).put("right_arm", new Vec3(0.5235999822616577D, 0.0D, 0.0D)).put("right_forearm", new Vec3(-1.4835000038146973D, 0.0D, 0.0D)).put("right_hand", new Vec3(0.6980999708175659D, 0.0D, 0.0D)).put("right_finger1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_finger2", new Vec3(0.0D, 0.305400013923645D, 0.0D)).put("right_finger3", new Vec3(0.0D, -0.305400013923645D, 0.0D)).put("hip", new Vec3(-0.04360000044107437D, 0.0D, 0.0D)).put("tail1", new Vec3(-0.13089999556541443D, 0.0D, 0.0D)).put("tail1_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail2", new Vec3(-0.13089999556541443D, 0.0D, 0.0D)).put("tail2_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail3", new Vec3(0.0D, 0.0D, 0.0D)).put("tail3_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail4", new Vec3(0.04360000044107437D, 0.0D, 0.0D)).put("tail4_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail5", new Vec3(0.08730000257492065D, 0.0D, 0.0D)).put("tail5_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail6", new Vec3(0.1745000034570694D, 0.0D, 0.0D)).put("tail6_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail7", new Vec3(0.1745000034570694D, 0.0D, 0.0D)).put("tail7_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("tail8", new Vec3(0.3926999866962433D, 0.0D, 0.0D)).put("tail8_anchor", new Vec3(0.0D, 0.0D, 0.0D)).put("left_leg", new Vec3(-0.8289999961853027D, 0.0D, 0.0D)).put("left_knee", new Vec3(1.6581000089645386D, 0.0D, 0.0D)).put("left_foot", new Vec3(-0.7853999733924866D, 0.0D, 0.0D)).put("left_toe1", new Vec3(0.0D, 0.0D, 0.0D)).put("left_toe2", new Vec3(0.0D, -0.305400013923645D, 0.0D)).put("left_toe3", new Vec3(0.0D, 0.305400013923645D, 0.0D)).put("right_leg", new Vec3(-0.8289999961853027D, 0.0D, 0.0D)).put("right_knee", new Vec3(1.6581000089645386D, 0.0D, 0.0D)).put("right_foot", new Vec3(-0.7853999733924866D, 0.0D, 0.0D)).put("right_toe1", new Vec3(0.0D, 0.0D, 0.0D)).put("right_toe2", new Vec3(0.0D, 0.305400013923645D, 0.0D)).put("right_toe3", new Vec3(0.0D, -0.305400013923645D, 0.0D)).build();
   private final RakothPartEntity[] parts;
   public final RakothPartEntity head;
   public final RakothPartEntity right_claw;
   public final RakothPartEntity left_claw;
   public final RakothPartEntity tail1;
   public final RakothPartEntity tail2;
   public final RakothPartEntity tail3;
   public final RakothPartEntity tail4;
   public final RakothPartEntity tail5;
   public final RakothPartEntity tail6;
   public final RakothPartEntity tail7;
   public final RakothPartEntity tail8;
   private int pathUpdateCooldown = 0;
   private static final double PATH_RECOMPUTE_DISTANCE_SQ = 9.0D;
   public LivingEntity turnTarget;
   private boolean wasTurningLeftLastTick = false;
   private boolean wasTurningRightLastTick = false;
   private boolean wasSmashingLastTick = false;
   public final AnimationState smashAnimation = new AnimationState();
   public final AnimationState slideAnimation = new AnimationState();
   public final AnimationState rightSlamAnimation = new AnimationState();
   public final AnimationState frontSlamAnimation = new AnimationState();
   public final AnimationState leftSlamAnimation = new AnimationState();
   public final AnimationState tailswipeAnimation = new AnimationState();
   public final AnimationState tailSlamAnimation = new AnimationState();
   public final AnimationState tailSweepAnimation = new AnimationState();
   public final AnimationState rollStartAnimation = new AnimationState();
   public final AnimationState rollAnimation = new AnimationState();
   public final AnimationState rollEndAnimation = new AnimationState();
   public final AnimationState enrageAnimation = new AnimationState();
   public final AnimationState turnRightAnimation = new AnimationState();
   public final AnimationState turnLeftAnimation = new AnimationState();
   public final AnimationState turnRightEndAnimation = new AnimationState();
   public final AnimationState turnLeftEndAnimation = new AnimationState();
   public final AnimationState chargeAnimation = new AnimationState();
   public final AnimationState temperAnimation = new AnimationState();
   public final AnimationState spinAnimation = new AnimationState();
   public final AnimationState staggerAnimation = new AnimationState();
   public final AnimationState toppleAnimation = new AnimationState();
   public final AnimationState tailCutAnimation = new AnimationState();
   public final AnimationState rightClawBreakAnimation = new AnimationState();
   public final AnimationState leftClawBreakAnimation = new AnimationState();
   public final AnimationState headSwipeAnimation = new AnimationState();
   public final AnimationState enragedHeadSwipeAnimation = new AnimationState();
   public final AnimationState smashEndAnimation = new AnimationState();
   public final AnimationState roarAnimation = new AnimationState();
   public final AnimationState idleAnimation = new AnimationState();
   public final AnimationState frontFlinchAnimation = new AnimationState();
   public final AnimationState leftFlinchAnimation = new AnimationState();
   public final AnimationState rightFlinchAnimation = new AnimationState();
   public final AnimationState bodyFlinchAnimation = new AnimationState();
   public final AnimationState chargeEndAnimation = new AnimationState();
   private int lastRoar = -1000;
   private int lastTemper = -1000;
   private int lastCharge = -1000;
   private int lastTurn = -1000;
   private int lastRoll = -1000;
   private int lastTailSweep = -1000;
   private int lastTailswipe = -1000;
   private int lastTailSlam = -1000;
   private int lastSmash = -1000;
   private int lastSlide = -1000;
   private int lastSlam = -1000;
   private int lastSpin = -1000;
   private int lastHeadSwipe = -1000;
   private final int SMASH_COOLDOWN = 100;
   private final int SLIDE_COOLDOWN = 100;
   private final int SLAM_COOLDOWN = 100;
   private final int TAILSWIPE_COOLDOWN = 500;
   private final int TAIL_SLAM_COOLDOWN = 500;
   private final int TAIL_SWEEP_COOLDOWN = 100;
   private final int ROLL_COOLDOWN = 1500;
   private final int TURN_COOLDOWN = 100;
   private final int CHARGE_COOLDOWN = 700;
   private final int TEMPER_COOLDOWN = 700;
   private final int SPIN_COOLDOWN = 700;
   private final int HEAD_SWIPE_COOLDOWN = 100;
   private final int ROAR_COOLDOWN = 2000;
   private RakothGroundBehaviorTree groundBehaviorTree;
   private static final EntityDataAccessor<Integer> SLAM_STATE = SynchedEntityData.defineId(RakothEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> ROLL_STATE = SynchedEntityData.defineId(RakothEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> TURN_STATE = SynchedEntityData.defineId(RakothEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> CHARGE_STATE = SynchedEntityData.defineId(RakothEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> TAIL_CUT = SynchedEntityData.defineId(RakothEntity.class, EntityDataSerializers.BOOLEAN);

   public RakothEntity(EntityType<? extends AbstractLargeMonster<RakothEntity.Ability, RakothEntity.StaggerState>> pEntityType, Level pLevel) {
      super(pEntityType, pLevel, RakothEntity.Ability.class, RakothEntity.StaggerState.class);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(750.0D);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(15.0D);
      this.setHealth(this.getMaxHealth());
      this.head = new RakothPartEntity(this, 2.0F, 2.0F);
      this.right_claw = new RakothPartEntity(this, 2.0F, 2.0F);
      this.left_claw = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail1 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail2 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail3 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail4 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail5 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail6 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail7 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.tail8 = new RakothPartEntity(this, 2.0F, 2.0F);
      this.parts = new RakothPartEntity[]{this.head, this.tail1, this.tail2, this.tail3, this.tail4, this.tail5, this.tail6, this.tail7, this.tail8, this.right_claw, this.left_claw};
      this.groundBehaviorTree = new RakothGroundBehaviorTree();
      this.registerBreakablePart("head_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("head_break", this.getMaxHealth() * 0.4F);
      this.registerBreakablePart("tail", this.getMaxHealth() * 2.0F / 5.0F);
      this.registerBreakablePart("right_claw", this.getMaxHealth() * 0.4F);
      this.registerBreakablePart("left_claw", this.getMaxHealth() * 0.4F);
      this.registerBreakablePart("right_claw_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("left_claw_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("body", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("head_flinch", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("right_claw_flinch", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("left_claw_flinch", this.getFlinchPartBaseHealth());
      this.registerRawHitzone("body", DamageTypes.WeaponType.SLASHING, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.ICE, 0.25F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.FIRE, 0.05F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("right_claw", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw_flinch", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("right_claw_flinch", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("left_claw", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw_flinch", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("left_claw_flinch", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw_stagger", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("right_claw_stagger", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw_stagger", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("left_claw_stagger", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.FIRE, 0.1F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.SLASHING, 0.55F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("tail", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.ICE, 0.2F);
      this.registerElementalHitzone("tail", DamageTypes.ElementType.FIRE, 0.1F);
      this.rakothAnimationState = new RakothAnimationState();
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.ARMOR, 5.0D).add(Attributes.FOLLOW_RANGE, 100.0D).add(Attributes.ATTACK_DAMAGE, 15.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.95D);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new RakothStaggerGoal(this));
      this.goalSelector.addGoal(0, new RakothToppleGoal(this));
      this.goalSelector.addGoal(0, new RakothTailCutGoal(this));
      this.goalSelector.addGoal(0, new RakothRightStaggerGoal(this));
      this.goalSelector.addGoal(0, new RakothLeftStaggerGoal(this));
      this.goalSelector.addGoal(0, new RakothRightFlinchGoal(this));
      this.goalSelector.addGoal(0, new RakothLeftFlinchGoal(this));
      this.goalSelector.addGoal(0, new RakothFrontFlinchGoal(this));
      this.goalSelector.addGoal(0, new RakothBodyFlinchGoal(this));
      this.goalSelector.addGoal(1, new RakothSmashGoal(this));
      this.goalSelector.addGoal(1, new RakothSlideGoal(this));
      this.goalSelector.addGoal(1, new RakothSlamGoal(this));
      this.goalSelector.addGoal(1, new RakothTailswipeGoal(this));
      this.goalSelector.addGoal(1, new RakothTailSlamGoal(this));
      this.goalSelector.addGoal(1, new RakothTailSweepGoal(this));
      this.goalSelector.addGoal(1, new RakothRollGoal(this));
      this.goalSelector.addGoal(1, new RakothEnrageGoal(this));
      this.goalSelector.addGoal(1, new RakothTurnGoal(this));
      this.goalSelector.addGoal(1, new RakothChargeGoal(this));
      this.goalSelector.addGoal(1, new RakothTemperGoal(this));
      this.goalSelector.addGoal(1, new RakothSpinGoal(this));
      this.goalSelector.addGoal(1, new RakothRoarGoal(this));
      this.goalSelector.addGoal(1, new RakothHeadSwipeGoal(this));
   }

   protected void defineSynchedData() {
      this.entityData.define(SLAM_STATE, RakothEntity.SlamState.NONE.ordinal());
      this.entityData.define(ROLL_STATE, RakothEntity.RollState.NONE.ordinal());
      this.entityData.define(TURN_STATE, RakothEntity.TurnState.NONE.ordinal());
      this.entityData.define(CHARGE_STATE, RakothEntity.ChargeState.NONE.ordinal());
      this.entityData.define(TAIL_CUT, false);
      super.defineSynchedData();
   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.tickCount % 40 == 0 && this.isEnraged() && this.getRollState() != RakothEntity.RollState.ROLL.ordinal()) {
            this.enrageBreath();
            this.level().playSound((Player)null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_BREATHE, this.getSoundSource(), 1.0F, 0.75F);
         }

         if (this.getTarget() != null) {
            this.groundBehaviorTree.tick(this);
         }

         --this.pathUpdateCooldown;
      }

   }

   private void enrageBreath() {
      Vec3 headCenter = this.head.position().add(new Vec3(0.0D, 0.5D, 0.0D));
      Quaternionf entityOrientation = new Quaternionf();
      entityOrientation.rotateY(-this.yHeadRot * 0.017453292F);
      entityOrientation.rotateX(-this.getXRot() * 0.017453292F);
      Quaternionf animatedBoneRotation = this.animationPlayer.getAbsolutePartRotation("head");
      Quaternionf finalRotation = (new Quaternionf(entityOrientation)).mul(animatedBoneRotation);
      float visualModelOffsetDegrees = 20.0F;
      float divergenceDegrees = 25.0F;
      float nostrilSpacing = 0.2F;
      float forwardOffset = 0.3F;

      for(int side : new int[]{-1, 1}) {
         Vector3f localDir = new Vector3f(0.0F, 0.0F, 1.0F);
         localDir.rotateX((float)Math.toRadians((double)visualModelOffsetDegrees));
         localDir.rotateY((float)Math.toRadians((double)(divergenceDegrees * (float)side)));
         localDir.rotate(finalRotation);
         Vec3 velocityDir = (new Vec3((double)localDir.x(), (double)localDir.y(), (double)localDir.z())).normalize();
         Vector3f localOffset = new Vector3f((float)side * nostrilSpacing, 0.0F, forwardOffset);
         localOffset.rotateX((float)Math.toRadians((double)visualModelOffsetDegrees));
         localOffset.rotate(finalRotation);
         Vec3 spawnOrigin = headCenter.add((double)localOffset.x(), (double)localOffset.y(), (double)localOffset.z());
         double spread = 0.15D;
         int particleCount = 20;

         for(int i = 0; i < particleCount; ++i) {
            Vec3 velocity = velocityDir.scale(0.5D).add((this.random.nextDouble() - 0.5D) * spread, (this.random.nextDouble() - 0.5D) * spread, (this.random.nextDouble() - 0.5D) * spread);
            this.sendParticlePacket(spawnOrigin, velocity);
         }
      }

   }

   private void sendParticlePacket(Vec3 pos, Vec3 velocity) {
      ParticleOptions particleOptions = new ColorParticleOptions((ParticleType)ModParticles.BREATH.get(), 1.0F, 1.0F, 1.0F, 0.05F, this.getId());
      ModNetwork.sendToClientsTracking(new GenericParticlePacket(particleOptions, pos, velocity, true), this);
   }

   protected Map<String, String> getBoneHierarchy() {
      return RAKOTH_HIERARCHY;
   }

   protected Map<String, Vec3> getDefaultOffsets() {
      return RAKOTH_DEFAULT_OFFSETS;
   }

   protected Map<String, Vec3> getDefaultRotations() {
      return RAKOTH_DEFAULT_ROTATIONS;
   }

   protected String getBoneNameForPart(LargeMonsterPartEntity<?> part) {
      if (part == this.head) {
         return "head";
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
      } else if (part == this.tail8) {
         return "tail8_anchor";
      } else if (part == this.left_claw) {
         return "left_hand";
      } else {
         return part == this.right_claw ? "right_hand" : "";
      }
   }

   public LargeMonsterPartEntity<?>[] getBodyParts() {
      return this.parts;
   }

   protected void onPartBroken(String partName, DamageSource source) {
      switch (partName) {
         case "head_break":
            if (!this.hasDroppedToppleLoot) {
               if (this.getCurrentStaggerState() == RakothEntity.StaggerState.STAGGER) {
                  this.setCurrentStaggerState(RakothEntity.StaggerState.TOPPLE);
               } else {
                  this.setCurrentStaggerState(RakothEntity.StaggerState.STAGGER);
               }

               this.hasDroppedToppleLoot = true;
            }
            break;
         case "right_claw":
            this.setCurrentStaggerState(RakothEntity.StaggerState.RIGHT_STAGGER);
            break;
         case "left_claw":
            this.setCurrentStaggerState(RakothEntity.StaggerState.LEFT_STAGGER);
            break;
         case "right_claw_stagger":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.RIGHT_STAGGER);
            }

            this.resetPartHealth("right_claw_stagger", this.getStaggerPartBaseHealth());
            break;
         case "left_claw_stagger":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.LEFT_STAGGER);
            }

            this.resetPartHealth("left_claw_stagger", this.getStaggerPartBaseHealth());
            break;
         case "head_stagger":
            this.handleStagger(source);
            break;
         case "tail":
            if (!this.isTailCut()) {
               this.setTailCut(true);
               this.setCurrentStaggerState(RakothEntity.StaggerState.TAIL_CUT);
               Vec3 directionToPart = this.tail1.position().subtract(this.position()).normalize();
               float tailYaw = this.getYRot();
               RakothPartEntity part = this.tail5;
               double flingSpeed = 0.1D;
               double upwardSpeed = 0.8D;
               RakothTailEntity tailEntity = new RakothTailEntity(this.level(), part.getX(), part.getY(), part.getZ(), tailYaw);
               tailEntity.setDeltaMovement(directionToPart.x * flingSpeed, upwardSpeed, directionToPart.z * flingSpeed);
               this.level().addFreshEntity(tailEntity);
            }
            break;
         case "body":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.BODY_FLINCH);
            }

            this.resetPartHealth("body", this.getFlinchPartBaseHealth());
            break;
         case "right_claw_flinch":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.RIGHT_FLINCH);
            }

            this.resetPartHealth("right_claw_flinch", this.getFlinchPartBaseHealth());
            break;
         case "left_claw_flinch":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.LEFT_FLINCH);
            }

            this.resetPartHealth("left_claw_flinch", this.getFlinchPartBaseHealth());
            break;
         case "head_flinch":
            if (this.getCurrentStaggerState() == RakothEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RakothEntity.StaggerState.FRONT_FLINCH);
            }

            this.resetPartHealth("head_flinch", this.getFlinchPartBaseHealth());
      }

   }

   private void handleStagger(DamageSource source) {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.TOPPLE) {
         this.setCurrentStaggerState(RakothEntity.StaggerState.STAGGER);
      } else if (this.getCurrentStaggerState() == RakothEntity.StaggerState.STAGGER) {
         this.setCurrentStaggerState(RakothEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else if (this.staggerCount % 2 == 0 && this.staggerCount != 0) {
         this.setCurrentStaggerState(RakothEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else {
         this.setCurrentStaggerState(RakothEntity.StaggerState.STAGGER);
      }

      float newHealth = this.getStaggerPartBaseHealth() * (1.0F + 0.5F * (float)this.staggerCount);
      this.resetPartHealth(this.getStaggerPartName(), newHealth);
   }

   protected List<String> getLogicalPartNamesFor(LargeMonsterPartEntity<?> physicalPart) {
      if (physicalPart == this.head) {
         return List.of("head_break", "head_stagger", "head_flinch");
      } else if (this.isTailPart((RakothPartEntity)physicalPart)) {
         return List.of("tail");
      } else if (physicalPart == this.right_claw) {
         return List.of("right_claw", "right_claw_flinch", "right_claw_stagger");
      } else {
         return physicalPart == this.left_claw ? List.of("left_claw", "left_claw_flinch", "left_claw_stagger") : null;
      }
   }

   protected void onFlashed(DamageSource source) {
      this.setStaggerForFlash();
      ++this.staggerCount;
      this.flashProgress = 0;
      this.flashThreshold = (int)Math.pow(2.0D, (double)this.staggerCount);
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

   public boolean isAttackAbility() {
      return this.getCurrentAbility() != RakothEntity.Ability.TURN && this.getCurrentAbility() != RakothEntity.Ability.ROAR;
   }

   public double trySmash() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastSmash >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 4.0D), 6.0D, 6.0D, 8.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTemper() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastTemper >= 700 && this.getTarget() != null && this.getTarget().isAlive()) {
         if (!this.isEnraged()) {
            return 0.0D;
         } else {
            boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 4.0D), 30.0D, 30.0D, 30.0D);
            return !targetInZone ? 0.0D : 15.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double trySlide() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastSlide >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 7.0D), 8.0D, 6.0D, 10.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryHeadSwipe() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastHeadSwipe >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 7.0D), 8.0D, 6.0D, 10.0D);
         if (!targetInZone) {
            return 0.0D;
         } else {
            score = 15.0D;
            if (this.lastUsedAbility == RakothEntity.Ability.SLAM) {
               score += 25.0D;
            }

            if (this.isEnraged() && this.lastUsedAbility == RakothEntity.Ability.HEAD_SWIPE) {
               score += 45.0D;
            }

            return score;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryCharge() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.getTarget() != null && this.getTarget().isAlive()) {
         if (this.tickCount - this.lastCharge < 700) {
            if (!this.isEnraged()) {
               if (this.lastUsedAbility != RakothEntity.Ability.TURN || this.countUsageInLast(RakothEntity.Ability.CHARGE, 4) != 1) {
                  return 0.0D;
               }
            } else if (this.lastUsedAbility != RakothEntity.Ability.TURN && this.countUsageInLast(RakothEntity.Ability.CHARGE, 4) > 2) {
               return 0.0D;
            }
         }

         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 60.0D), 8.0D, 30.0D, 100.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTailswipe() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastTailswipe >= 500 && this.getTarget() != null && this.getTarget().isAlive()) {
         if (this.getHealth() / this.getMaxHealth() >= 0.5F) {
            return 0.0D;
         } else {
            boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 7.0D), 15.0D, 10.0D, 15.0D);
            return !targetInZone ? 0.0D : 15.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryTailSweep() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastTailSweep >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -10.0D), 15.0D, 10.0D, 20.0D);
         return !targetInZone ? 0.0D : 15.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTurn() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastTurn >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         Vec3 vecToTarget = this.getTarget().position().subtract(this.position()).normalize();
         double dotProduct = vecToTarget.dot(this.getLookAngle());
         boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 0.0D), 100.0D, 10.0D, 100.0D);
         return !(dotProduct > 0.25D) && targetInZone ? 15.0D : 0.0D;
      } else {
         return 0.0D;
      }
   }

   public double tryTailSlam() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastTailSlam >= 500 && this.getTarget() != null && this.getTarget().isAlive()) {
         if (!this.isEnraged()) {
            return 0.0D;
         } else {
            boolean targetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 12.0D), 15.0D, 20.0D, 15.0D);
            return !targetInZone ? 0.0D : 15.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryRoll() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastRoll >= 1500 && this.getTarget() != null && this.getTarget().isAlive()) {
         if (this.getHealth() / this.getMaxHealth() >= 0.75F && !this.isInWater()) {
            return 0.0D;
         } else if (this.distanceToSqr(this.getTarget()) > this.scaledDistanceSqr(10000.0D)) {
            return 0.0D;
         } else {
            return this.isEnraged() ? 5.0D : 10.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double trySpin() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastSpin >= 700 && this.getTarget() != null && this.getTarget().isAlive()) {
         return this.distanceToSqr(this.getTarget()) > this.scaledDistanceSqr(400.0D) ? 0.0D : 7.0D;
      } else {
         return 0.0D;
      }
   }

   public double trySlam() {
      if (!this.isAttacking() && this.tickCount - this.lastAbilityFinishTick >= 2 && this.tickCount - this.lastSlam >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         double distanceSqr = this.distanceToSqr(this.getTarget());
         if (distanceSqr > this.scaledDistanceSqr(49.0D)) {
            return 0.0D;
         } else {
            return this.isTargetHealing() ? 45.0D : 15.0D;
         }
      } else {
         return 0.0D;
      }
   }

   public double tryMove() {
      if (this.isAttacking()) {
         return 0.0D;
      } else if (this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 1.0D;
         double distSqr = this.distanceToSqr(this.getTarget());
         if (distSqr > this.scaledDistanceSqr(400.0D)) {
            score += 7.0D;
         } else if (distSqr > this.scaledDistanceSqr(144.0D)) {
            score += 4.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRoar() {
      return !this.isAttacking() && this.tickCount - this.lastRoar >= 2000 && this.getTarget() != null && this.getTarget().isAlive() ? 100.0D : 0.0D;
   }

   public BehaviorStatus startMove() {
      this.setCurrentAbility(RakothEntity.Ability.MOVE);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRoar() {
      this.setCurrentAbility(RakothEntity.Ability.ROAR);
      this.lastRoar = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSmash() {
      this.setCurrentAbility(RakothEntity.Ability.SMASH);
      this.lastSmash = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSpin() {
      this.setCurrentAbility(RakothEntity.Ability.SPIN);
      this.lastSpin = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSlide() {
      this.setCurrentAbility(RakothEntity.Ability.SLIDE);
      this.lastSlide = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startHeadSwipe() {
      this.setCurrentAbility(RakothEntity.Ability.HEAD_SWIPE);
      this.lastHeadSwipe = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRoll() {
      this.setCurrentAbility(RakothEntity.Ability.ROLL);
      this.lastRoll = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTailswipe() {
      this.setCurrentAbility(RakothEntity.Ability.TAILSWIPE);
      this.lastTailswipe = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTailSweep() {
      this.setCurrentAbility(RakothEntity.Ability.TAIL_SWEEP);
      this.lastTailSweep = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTailSlam() {
      this.setCurrentAbility(RakothEntity.Ability.TAIL_SLAM);
      this.lastTailSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSlam() {
      this.setCurrentAbility(RakothEntity.Ability.SLAM);
      this.lastSlam = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startCharge() {
      this.setCurrentAbility(RakothEntity.Ability.CHARGE);
      this.lastCharge = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTemper() {
      this.setCurrentAbility(RakothEntity.Ability.TEMPER);
      this.lastTemper = this.tickCount;
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTurn() {
      this.setCurrentAbility(RakothEntity.Ability.TURN);
      this.lastTurn = this.tickCount;
      this.turnTarget = this.getTarget();
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus updateGroundMovement(LivingEntity target) {
if (this.isAttacking()) {
         return BehaviorStatus.FAILURE;
      } else if (target != null && target.isAlive()) {
         if (this.distanceToSqr(target) <= this.scaledDistanceSqr(16.0D)) {
            this.getNavigation().stop();
            return BehaviorStatus.SUCCESS;
         } else {
            if (this.pathUpdateCooldown <= 0) {
               this.pathUpdateCooldown = 20;
               Vec3 predictedPos = target.position();
               BlockPos targetPos = BlockPos.containing(predictedPos);
               Path currentPath = this.getNavigation().getPath();
               boolean pathStillGood = currentPath != null && !currentPath.isDone() && currentPath.getTarget().distSqr(targetPos) <= 9.0D;
               if (!pathStillGood) {
                  Path path = this.getNavigation().createPath(targetPos, 0);
                  if (path != null && !path.isDone()) {
                     Vec3 finalDestination = path.getTarget().getCenter();
                     double distanceSq = this.position().distanceToSqr(finalDestination);
                     double RUN_DISTANCE_THRESHOLD_SQ = 100.0D;
                     boolean shouldRun = distanceSq > 100.0D;
                     float speed = 1.0F;
                     this.getNavigation().moveTo(path, (double)speed);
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

   protected void setupAnimationStates() {
      this.idleAnimation();
      this.smashAnimation();
      this.slideAnimation();
      this.slamAnimation();
      this.tailswipeAnimation();
      this.tailSlamAnimation();
      this.tailSweepAnimation();
      this.rollAnimation();
      this.enrageAnimation();
      this.turnAnimation();
      this.chargeAnimation();
      this.temperAnimation();
      this.spinAnimation();
      this.staggerAnimation();
      this.toppleAnimation();
      this.tailCutAnimation();
      this.clawBreakAnimation();
      this.headSwipeAnimation();
      this.roarAnimation();
      this.flinchAnimation();
   }

   private void idleAnimation() {
      if (this.getRollState() != RakothEntity.RollState.ROLL.ordinal()) {
         if (!this.idleAnimation.isStarted()) {
            this.idleAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("idle", 1.0F);
         }
      } else {
         this.idleAnimation.stop();
         this.animationPlayer.stopAnimation("idle");
      }

   }

   private void smashAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.SMASH) {
         if (!this.smashAnimation.isStarted()) {
            this.smashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("smash", 1.0F);
         }
      } else {
         this.smashAnimation.stop();
         this.animationPlayer.stopAnimation("smash");
      }

      if (this.getCurrentAbility() != RakothEntity.Ability.SMASH && this.wasSmashingLastTick && this.isEnraged()) {
         this.smashEndAnimation.start(this.tickCount);
      }

      this.wasSmashingLastTick = this.getCurrentAbility() == RakothEntity.Ability.SMASH;
   }

   private void slideAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.SLIDE) {
         if (!this.slideAnimation.isStarted()) {
            this.slideAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("slide", 1.0F);
         }
      } else {
         this.slideAnimation.stop();
         this.animationPlayer.stopAnimation("slide");
      }

   }

   private void slamAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.SLAM && this.getSlamState() == RakothEntity.SlamState.FRONT.ordinal()) {
         if (!this.frontSlamAnimation.isStarted()) {
            this.frontSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("front_slam", 1.0F);
         }
      } else {
         this.frontSlamAnimation.stop();
         this.animationPlayer.stopAnimation("front_slam");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.SLAM && this.getSlamState() == RakothEntity.SlamState.RIGHT.ordinal()) {
         if (!this.rightSlamAnimation.isStarted()) {
            this.rightSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_slam", 1.0F);
         }
      } else {
         this.rightSlamAnimation.stop();
         this.animationPlayer.stopAnimation("right_slam");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.SLAM && this.getSlamState() == RakothEntity.SlamState.LEFT.ordinal()) {
         if (!this.leftSlamAnimation.isStarted()) {
            this.leftSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_slam", 1.0F);
         }
      } else {
         this.leftSlamAnimation.stop();
         this.animationPlayer.stopAnimation("left_slam");
      }

   }

   private void tailswipeAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.TAILSWIPE) {
         if (!this.tailswipeAnimation.isStarted()) {
            this.tailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tailswipe", 1.0F);
         }
      } else {
         this.tailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("tailswipe");
      }

   }

   private void tailSlamAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.TAIL_SLAM) {
         if (!this.tailSlamAnimation.isStarted()) {
            this.tailSlamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tail_slam", 1.0F);
         }
      } else {
         this.tailSlamAnimation.stop();
         this.animationPlayer.stopAnimation("tail_slam");
      }

   }

   private void tailSweepAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.TAIL_SWEEP) {
         if (!this.tailSweepAnimation.isStarted()) {
            this.tailSweepAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tail_sweep", 1.0F);
         }
      } else {
         this.tailSweepAnimation.stop();
         this.animationPlayer.stopAnimation("tail_sweep");
      }

   }

   private void rollAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.ROLL && this.getRollState() == RakothEntity.RollState.START.ordinal()) {
         if (!this.rollStartAnimation.isStarted()) {
            this.rollStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roll_start", 1.0F);
         }
      } else {
         this.rollStartAnimation.stop();
         this.animationPlayer.stopAnimation("roll_start");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.ROLL && this.getRollState() == RakothEntity.RollState.ROLL.ordinal()) {
         if (!this.rollAnimation.isStarted()) {
            this.rollAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roll", 1.0F);
         }
      } else {
         this.rollAnimation.stop();
         this.animationPlayer.stopAnimation("roll");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.ROLL && this.getRollState() == RakothEntity.RollState.END.ordinal()) {
         if (!this.rollEndAnimation.isStarted()) {
            this.rollEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roll_end", 1.0F);
         }
      } else {
         this.rollEndAnimation.stop();
         this.animationPlayer.stopAnimation("roll_end");
      }

   }

   private void enrageAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.ENRAGE) {
         if (!this.enrageAnimation.isStarted()) {
            this.enrageAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enrage", 1.0F);
         }
      } else {
         this.enrageAnimation.stop();
         this.animationPlayer.stopAnimation("enrage");
      }

   }

   private void turnAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.TURN && this.getTurnState() == RakothEntity.TurnState.RIGHT.ordinal()) {
         if (!this.turnRightAnimation.isStarted()) {
            this.turnRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_right", 1.0F);
         }
      } else {
         this.turnRightAnimation.stop();
         this.animationPlayer.stopAnimation("turn_right");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.TURN && this.getTurnState() == RakothEntity.TurnState.LEFT.ordinal()) {
         if (!this.turnLeftAnimation.isStarted()) {
            this.turnLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("turn_left", 1.0F);
         }
      } else {
         this.turnLeftAnimation.stop();
         this.animationPlayer.stopAnimation("turn_left");
      }

      if (this.getCurrentAbility() != RakothEntity.Ability.TURN && this.getTurnState() != RakothEntity.TurnState.LEFT.ordinal() && this.wasTurningLeftLastTick) {
         this.turnLeftEndAnimation.start(this.tickCount);
      }

      if (this.getCurrentAbility() != RakothEntity.Ability.TURN && this.getTurnState() != RakothEntity.TurnState.RIGHT.ordinal() && this.wasTurningRightLastTick) {
         this.turnRightEndAnimation.start(this.tickCount);
      }

      this.wasTurningLeftLastTick = this.getTurnState() == RakothEntity.TurnState.LEFT.ordinal();
      this.wasTurningRightLastTick = this.getTurnState() == RakothEntity.TurnState.RIGHT.ordinal();
   }

   private void chargeAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.CHARGE && this.getChargeState() == RakothEntity.ChargeState.CHARGE.ordinal()) {
         if (!this.chargeAnimation.isStarted()) {
            this.chargeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("charge", 1.0F);
         }
      } else {
         this.chargeAnimation.stop();
         this.animationPlayer.stopAnimation("charge");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.CHARGE && this.getChargeState() == RakothEntity.ChargeState.END.ordinal()) {
         if (!this.chargeEndAnimation.isStarted()) {
            this.chargeEndAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("charge_end", 1.0F);
         }
      } else {
         this.chargeEndAnimation.stop();
         this.animationPlayer.stopAnimation("charge_end");
      }

   }

   private void temperAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.TEMPER) {
         if (!this.temperAnimation.isStarted()) {
            this.temperAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("temper", 1.0F);
         }
      } else {
         this.temperAnimation.stop();
         this.animationPlayer.stopAnimation("temper");
      }

   }

   private void spinAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.SPIN) {
         if (!this.spinAnimation.isStarted()) {
            this.spinAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("spin", 1.5F);
         }
      } else {
         this.spinAnimation.stop();
         this.animationPlayer.stopAnimation("spin");
      }

   }

   private void staggerAnimation() {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.STAGGER) {
         if (!this.staggerAnimation.isStarted()) {
            this.staggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stagger", 1.0F);
         }
      } else {
         this.staggerAnimation.stop();
         this.animationPlayer.stopAnimation("stagger");
      }

   }

   private void toppleAnimation() {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.TOPPLE) {
         if (!this.toppleAnimation.isStarted()) {
            this.toppleAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("topple", 1.0F);
         }
      } else {
         this.toppleAnimation.stop();
         this.animationPlayer.stopAnimation("topple");
      }

   }

   private void tailCutAnimation() {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.TAIL_CUT) {
         if (!this.tailCutAnimation.isStarted()) {
            this.tailCutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tail_cut", 1.0F);
         }
      } else {
         this.tailCutAnimation.stop();
         this.animationPlayer.stopAnimation("tail_cut");
      }

   }

   private void clawBreakAnimation() {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.RIGHT_STAGGER) {
         if (!this.rightClawBreakAnimation.isStarted()) {
            this.rightClawBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_claw_break", 1.0F);
         }
      } else {
         this.rightClawBreakAnimation.stop();
         this.animationPlayer.stopAnimation("right_claw_break");
      }

      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.LEFT_STAGGER) {
         if (!this.leftClawBreakAnimation.isStarted()) {
            this.leftClawBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_claw_break", 1.0F);
         }
      } else {
         this.leftClawBreakAnimation.stop();
         this.animationPlayer.stopAnimation("left_claw_break");
      }

   }

   private void headSwipeAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.HEAD_SWIPE && !this.isAbilityEnraged()) {
         if (!this.headSwipeAnimation.isStarted()) {
            this.headSwipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("head_swipe", 1.0F);
         }
      } else {
         this.headSwipeAnimation.stop();
         this.animationPlayer.stopAnimation("head_swipe");
      }

      if (this.getCurrentAbility() == RakothEntity.Ability.HEAD_SWIPE && this.isAbilityEnraged()) {
         if (!this.enragedHeadSwipeAnimation.isStarted()) {
            this.enragedHeadSwipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enraged_head_swipe", 1.0F);
         }
      } else {
         this.enragedHeadSwipeAnimation.stop();
         this.animationPlayer.stopAnimation("enraged_head_swipe");
      }

   }

   private void roarAnimation() {
      if (this.getCurrentAbility() == RakothEntity.Ability.ROAR) {
         if (!this.roarAnimation.isStarted()) {
            this.roarAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("roar", 1.0F);
         }
      } else {
         this.roarAnimation.stop();
         this.animationPlayer.stopAnimation("roar");
      }

   }

   private void flinchAnimation() {
      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.FRONT_FLINCH) {
         if (!this.frontFlinchAnimation.isStarted()) {
            this.frontFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("front_flinch", 1.0F);
         }
      } else {
         this.frontFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("front_flinch");
      }

      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.RIGHT_FLINCH) {
         if (!this.rightFlinchAnimation.isStarted()) {
            this.rightFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_flinch", 1.0F);
         }
      } else {
         this.rightFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("right_flinch");
      }

      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.LEFT_FLINCH) {
         if (!this.leftFlinchAnimation.isStarted()) {
            this.leftFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_flinch", 1.0F);
         }
      } else {
         this.leftFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("left_flinch");
      }

      if (this.getCurrentStaggerState() == RakothEntity.StaggerState.BODY_FLINCH) {
         if (!this.bodyFlinchAnimation.isStarted()) {
            this.bodyFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("body_flinch", 1.0F);
         }
      } else {
         this.bodyFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("body_flinch");
      }

   }

   protected void updateWalkAnimation(float pPartialTick) {
      float f;
      if (this.getPose() == Pose.STANDING && (!this.isAttacking() || this.getCurrentAbility() == RakothEntity.Ability.MOVE) && this.onGround()) {
         f = Math.min(pPartialTick * 6.0F, 1.0F);
      } else {
         f = 0.0F;
      }

      this.walkAnimation.update(f * this.walkAnimSpeedScale(), 0.2F);
   }

   public RakothEntity.Ability getNoneAbility() {
      return RakothEntity.Ability.NONE;
   }

   public RakothEntity.StaggerState getNoneStagger() {
      return RakothEntity.StaggerState.NONE;
   }

   public void setStaggerForFlash() {
      this.handleStagger(this.damageSources().magic());
   }

   public void setToppleForFlashIfAerial() {
   }

   public boolean isFlashable() {
      return true;
   }

   protected void registerServerAnimations() {
      this.animationPlayer.registerAnimation("idle", RakothServerAnimations.idle);
      this.animationPlayer.registerAnimation("smash", RakothServerAnimations.smash);
      this.animationPlayer.registerAnimation("slide", RakothServerAnimations.slide);
      this.animationPlayer.registerAnimation("right_slam", RakothServerAnimations.right_slam);
      this.animationPlayer.registerAnimation("left_slam", RakothServerAnimations.left_slam);
      this.animationPlayer.registerAnimation("front_slam", RakothServerAnimations.front_slam);
      this.animationPlayer.registerAnimation("tailswipe", RakothServerAnimations.tailswipe);
      this.animationPlayer.registerAnimation("tail_slam", RakothServerAnimations.tail_slam);
      this.animationPlayer.registerAnimation("tail_sweep", RakothServerAnimations.tail_sweep);
      this.animationPlayer.registerAnimation("roll_start", RakothServerAnimations.roll_start);
      this.animationPlayer.registerAnimation("roll", RakothServerAnimations.roll);
      this.animationPlayer.registerAnimation("roll_end", RakothServerAnimations.roll_end);
      this.animationPlayer.registerAnimation("enrage", RakothServerAnimations.enrage);
      this.animationPlayer.registerAnimation("turn_left", RakothServerAnimations.turn_left);
      this.animationPlayer.registerAnimation("turn_right", RakothServerAnimations.turn_right);
      this.animationPlayer.registerAnimation("charge", RakothServerAnimations.charge);
      this.animationPlayer.registerAnimation("charge_end", RakothServerAnimations.charge_end);
      this.animationPlayer.registerAnimation("temper", RakothServerAnimations.temper);
      this.animationPlayer.registerAnimation("spin", RakothServerAnimations.spin);
      this.animationPlayer.registerAnimation("stagger", RakothServerAnimations.stagger);
      this.animationPlayer.registerAnimation("topple", RakothServerAnimations.topple);
      this.animationPlayer.registerAnimation("tail_cut", RakothServerAnimations.tail_cut);
      this.animationPlayer.registerAnimation("left_claw_break", RakothServerAnimations.left_claw_break);
      this.animationPlayer.registerAnimation("right_claw_break", RakothServerAnimations.right_claw_break);
      this.animationPlayer.registerAnimation("head_swipe", RakothServerAnimations.head_swipe);
      this.animationPlayer.registerAnimation("enraged_head_swipe", RakothServerAnimations.enraged_head_swipe);
      this.animationPlayer.registerAnimation("roar", RakothServerAnimations.roar);
      this.animationPlayer.registerAnimation("front_flinch", RakothServerAnimations.front_flinch);
      this.animationPlayer.registerAnimation("right_flinch", RakothServerAnimations.right_flinch);
      this.animationPlayer.registerAnimation("left_flinch", RakothServerAnimations.left_flinch);
      this.animationPlayer.registerAnimation("body_flinch", RakothServerAnimations.body_flinch);
   }

   public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
      return null;
   }

   public boolean isTailPart(RakothPartEntity part) {
      if (!this.isTailCut()) {
         return part == this.tail1 || part == this.tail2 || part == this.tail3 || part == this.tail4 || part == this.tail5 || part == this.tail6 || part == this.tail7 || part == this.tail8;
      } else {
         return part == this.tail1 || part == this.tail2 || part == this.tail3 || part == this.tail4 || part == this.tail5;
      }
   }

   public void activateTailParts() {
      for(RakothPartEntity part : this.parts) {
         if (this.isTailPart(part)) {
            this.addActiveDamagePart(part);
         }
      }

   }

   public Vec3 getHeadPos() {
      return this.head.position();
   }

   public int getSlamState() {
      return this.entityData.get(SLAM_STATE);
   }

   public void setSlamState(int state) {
      this.entityData.set(SLAM_STATE, state);
   }

   public int getRollState() {
      return this.entityData.get(ROLL_STATE);
   }

   public void setRollState(int state) {
      this.entityData.set(ROLL_STATE, state);
   }

   public int getTurnState() {
      return this.entityData.get(TURN_STATE);
   }

   public void setTurnState(int state) {
      this.entityData.set(TURN_STATE, state);
   }

   public int getChargeState() {
      return this.entityData.get(CHARGE_STATE);
   }

   public void setChargeState(int state) {
      this.entityData.set(CHARGE_STATE, state);
   }

   public boolean isTailCut() {
      return this.entityData.get(TAIL_CUT);
   }

   public void setTailCut(boolean tailCut) {
      this.entityData.set(TAIL_CUT, tailCut);
      if (tailCut) {
         this.tail6.discard();
         this.tail7.discard();
         this.tail8.discard();
      }

   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      super.addAdditionalSaveData(pCompound);
      pCompound.putBoolean("TailCut", this.isTailCut());
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      super.readAdditionalSaveData(pCompound);
      this.entityData.set(TAIL_CUT, pCompound.getBoolean("TailCut"));
      if (this.isTailCut()) {
         this.tail6.discard();
         this.tail7.discard();
         this.tail8.discard();
      }

   }

   public RakothAnimationState getAnimationState() {
      return this.rakothAnimationState;
   }

   public static enum Ability implements IMonsterAbilities<RakothEntity.Ability> {
      NONE,
      SMASH,
      SLIDE,
      SLAM,
      TAILSWIPE,
      TAIL_SLAM,
      TAIL_SWEEP,
      ROLL,
      ENRAGE,
      TURN,
      CHARGE,
      TEMPER,
      SPIN,
      STAGGER,
      MOVE,
      HEAD_SWIPE,
      ROAR;

      private Ability() {
      }

      public int getOrdinal() {
         return this.ordinal();
      }

      public RakothEntity.Ability getNone() {
         return NONE;
      }
   }

   public static enum ChargeState {
      NONE,
      CHARGE,
      END;

      private ChargeState() {
      }
   }

   public static enum RollState {
      NONE,
      START,
      ROLL,
      END;

      private RollState() {
      }
   }

   public static enum SlamState {
      NONE,
      FRONT,
      RIGHT,
      LEFT;

      private SlamState() {
      }
   }

   public static enum StaggerState implements IMonsterStaggers<RakothEntity.StaggerState> {
      NONE,
      STAGGER,
      TOPPLE,
      TAIL_CUT,
      RIGHT_STAGGER,
      LEFT_STAGGER,
      LEFT_FLINCH,
      RIGHT_FLINCH,
      FRONT_FLINCH,
      BODY_FLINCH;

      private StaggerState() {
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
