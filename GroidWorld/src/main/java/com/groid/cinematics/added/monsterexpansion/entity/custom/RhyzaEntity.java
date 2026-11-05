package com.groid.cinematics.added.monsterexpansion.entity.custom;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.BehaviorStatus;
import com.groid.cinematics.added.monsterexpansion.entity.ai.behavior.custom.RhyzaGroundBehaviorTree;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaBackslashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaBodyFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaDashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaEnrageGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaFlashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaFrenzyGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaFrontFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaHugGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaInvisibilityGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaKickGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaLeapGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaLeftFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaLeftPunctureGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaLeftStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaLeftUppercutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaRightFlinchGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaRightPunctureGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaRightStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaRightUppercutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaRushGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaSlamGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaSlashGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaStaggerGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaTailCutGoal;
import com.groid.cinematics.added.monsterexpansion.entity.ai.rhyza.RhyzaToppleGoal;
import com.groid.cinematics.added.monsterexpansion.entity.animations.RhyzaAnimationState;
import com.groid.cinematics.added.monsterexpansion.entity.animations.RhyzaServerAnimations;
import com.groid.cinematics.added.monsterexpansion.entity.util.DamageTypes;
import com.groid.cinematics.added.monsterexpansion.sounds.ModSounds;
import org.jetbrains.annotations.Nullable;

public class RhyzaEntity extends AbstractLargeMonster<RhyzaEntity.Ability, RhyzaEntity.StaggerState> {
   private final RhyzaAnimationState animationState;
   public static final double BASE_MAX_HEALTH = 500.0D;
   public static final double BASE_ATTACK_DAMAGE = 10.0D;
   private static final Map<String, String> RHYZA_HIERARCHY = ImmutableMap.<String, String>builder().put("torso", "Rhyza").put("lower", "torso").put("upper", "torso").put("hip", "lower").put("left_leg", "hip").put("right_leg", "hip").put("tails", "hip").put("left_knee", "left_leg").put("right_knee", "right_leg").put("left_upper_foot", "left_knee").put("right_upper_foot", "right_knee").put("left_lower_foot", "left_upper_foot").put("right_lower_foot", "right_upper_foot").put("toe_1", "left_lower_foot").put("toe_2", "left_lower_foot").put("toe_3", "left_lower_foot").put("toe_4", "right_lower_foot").put("toe_5", "right_lower_foot").put("toe_6", "right_lower_foot").put("right_tail", "tails").put("left_tail", "tails").put("right_tail_1", "right_tail").put("left_tail_1", "left_tail").put("right_tail_2", "right_tail_1").put("left_tail_2", "left_tail_1").put("right_tail_3", "right_tail_2").put("left_tail_3", "left_tail_2").put("right_tail_4", "right_tail_3").put("left_tail_4", "left_tail_3").put("left_arm", "upper").put("right_arm", "upper").put("lower_neck", "upper").put("left_forearm", "left_arm").put("right_forearm", "right_arm").put("left_claw", "left_forearm").put("right_claw", "right_forearm").put("finger_1", "right_claw").put("finger_2", "right_claw").put("finger_3", "right_claw").put("right_thumb", "right_claw").put("finger_4", "left_claw").put("finger_5", "left_claw").put("finger_6", "left_claw").put("left_thumb", "left_claw").put("upper_neck", "lower_neck").put("head", "upper_neck").put("jaw", "head").put("antennas", "head").put("left_antenna", "antennas").put("right_antenna", "antennas").put("la_1", "left_antenna").put("ra_1", "right_antenna").put("la_2", "la_1").put("ra_2", "ra_1").put("la_3", "la_2").put("ra_3", "ra_2").put("la_4", "la_3").put("ra_4", "ra_3").put("la_5", "la_4").put("ra_5", "ra_4").put("ra_6", "la_2").put("ra_7", "ra_6").put("ra_8", "ra_7").build();
   private static final Map<String, Vec3> RHYZA_DEFAULT_OFFSETS = ImmutableMap.<String, Vec3>builder().put("Rhyza", new Vec3(0.0D, 1.5625D, -0.8125D)).put("torso", new Vec3(0.0D, -0.125D, 0.6875D)).put("lower", new Vec3(0.0D, 0.5625D, -0.6875D)).put("hip", new Vec3(0.0D, -0.3125D, 1.25D)).put("left_leg", new Vec3(-0.4375D, -0.25D, 0.1875D)).put("left_knee", new Vec3(-0.0625D, -1.0816062688827515D, 0.34441250562667847D)).put("left_upper_foot", new Vec3(0.0D, 0.0D, 0.75D)).put("left_lower_foot", new Vec3(0.0D, -0.8125D, -0.4375D)).put("toe_1", new Vec3(-0.1875D, 0.0D, -0.1875D)).put("toe_2", new Vec3(0.0D, 0.0D, -0.1875D)).put("toe_3", new Vec3(0.1875D, 0.0D, -0.1875D)).put("tails", new Vec3(0.0D, 0.28363749384880066D, 0.38206249475479126D)).put("right_tail", new Vec3(0.1875D, 0.0903875008225441D, -0.04216250032186508D)).put("right_tail_1", new Vec3(0.1875D, 0.1596125066280365D, 0.3546625077724457D)).put("right_tail_2", new Vec3(0.0D, 0.25D, 0.5625D)).put("right_tail_3", new Vec3(0.0D, 0.375D, 0.875D)).put("right_tail_4", new Vec3(0.0D, 0.3125D, 0.8125D)).put("left_tail", new Vec3(-0.1875D, 0.0903875008225441D, -0.04216250032186508D)).put("left_tail_1", new Vec3(-0.1875D, 0.1596125066280365D, 0.3546625077724457D)).put("left_tail_2", new Vec3(0.0D, 0.25D, 0.5625D)).put("left_tail_3", new Vec3(0.0D, 0.375D, 0.875D)).put("left_tail_4", new Vec3(0.0D, 0.3125D, 0.8125D)).put("right_leg", new Vec3(0.5D, -0.25D, 0.1875D)).put("right_knee", new Vec3(0.0D, -1.0816062688827515D, 0.34441250562667847D)).put("right_upper_foot", new Vec3(0.0D, 0.0D, 0.75D)).put("right_lower_foot", new Vec3(0.0D, -0.8125D, -0.4375D)).put("toe_4", new Vec3(-0.1875D, 0.0D, -0.1875D)).put("toe_5", new Vec3(0.0D, 0.0D, -0.1875D)).put("toe_6", new Vec3(0.1875D, 0.0D, -0.1875D)).put("upper", new Vec3(0.0D, 0.4375D, -1.0D)).put("left_arm", new Vec3(-0.4375D, -0.25D, -0.125D)).put("left_forearm", new Vec3(-0.0625D, -1.25D, 0.8125D)).put("left_claw", new Vec3(0.0D, -0.8125D, 0.3125D)).put("finger_4", new Vec3(-0.1875D, -0.375D, 0.1875D)).put("finger_5", new Vec3(0.0D, -0.375D, 0.1875D)).put("finger_6", new Vec3(0.1875D, -0.375D, 0.1875D)).put("left_thumb", new Vec3(0.23012499511241913D, -0.041087500751018524D, 0.002987500047311187D)).put("right_arm", new Vec3(0.4375D, -0.25D, -0.125D)).put("right_forearm", new Vec3(0.0625D, -1.25D, 0.8125D)).put("right_claw", new Vec3(0.0D, -0.8125D, 0.3125D)).put("finger_1", new Vec3(-0.1875D, -0.375D, 0.1875D)).put("finger_2", new Vec3(0.0D, -0.375D, 0.1875D)).put("finger_3", new Vec3(0.1875D, -0.375D, 0.1875D)).put("right_thumb", new Vec3(-0.23012499511241913D, -0.041087500751018524D, 0.002987500047311187D)).put("lower_neck", new Vec3(0.0D, -0.1875D, -0.3125D)).put("upper_neck", new Vec3(0.0D, 0.375D, -0.5D)).put("head", new Vec3(0.0D, 0.375D, -0.1875D)).put("jaw", new Vec3(0.0D, -0.375D, -0.3125D)).put("antennas", new Vec3(0.0D, 0.125D, -0.0625D)).put("left_antenna", new Vec3(-0.4375D, 0.0D, 0.0D)).put("ra_1", new Vec3(0.3659749925136566D, 0.5043249726295471D, 0.0D)).put("ra_2", new Vec3(0.0D, 0.0D, 0.0D)).put("ra_3", new Vec3(0.24786250293254852D, 0.032631248235702515D, 0.0D)).put("ra_4", new Vec3(0.18111249804496765D, -0.04853124916553497D, 0.0D)).put("ra_5", new Vec3(0.09601250290870667D, -0.17274999618530273D, 0.0D)).put("right_antenna", new Vec3(0.4375D, 0.0D, 0.0D)).put("la_1", new Vec3(-0.3659749925136566D, 0.5043249726295471D, 0.0D)).put("la_2", new Vec3(0.0D, 0.0D, 0.0D)).put("la_3", new Vec3(-0.428974986076355D, -0.01590000092983246D, 0.0D)).put("la_4", new Vec3(0.0D, 0.0D, 0.0D)).put("la_5", new Vec3(-0.09601250290870667D, -0.17274999618530273D, 0.0D)).put("ra_6", new Vec3(-0.24786250293254852D, 0.032631248235702515D, 0.0D)).put("ra_7", new Vec3(-0.18111249804496765D, -0.04853124916553497D, 0.0D)).put("ra_8", new Vec3(-0.09601250290870667D, -0.17274999618530273D, 0.0D)).build();
   private static final Map<String, Vec3> RHYZA_DEFAULT_ROTATIONS = ImmutableMap.<String, Vec3>builder().put("Rhyza", new Vec3(-0.3490999937057495D, 0.0D, 0.0D)).put("hip", new Vec3(-0.13089999556541443D, 0.0D, 0.0D)).put("left_leg", new Vec3(0.7109000086784363D, -0.07410000264644623D, -0.34139999747276306D)).put("left_knee", new Vec3(0.45590001344680786D, 0.20360000431537628D, 0.16439999639987946D)).put("left_lower_foot", new Vec3(0.43630000948905945D, 0.0D, 0.0D)).put("toe_1", new Vec3(-1.0853999853134155D, -0.005799999926239252D, 0.1265999972820282D)).put("toe_2", new Vec3(-1.087499976158142D, 0.034699998795986176D, 0.049300000071525574D)).put("toe_3", new Vec3(-1.0927000045776367D, 0.07500000298023224D, -0.028300000354647636D)).put("tails", new Vec3(-0.1745000034570694D, 0.0D, 0.0D)).put("right_leg", new Vec3(0.7109000086784363D, 0.07410000264644623D, 0.34139999747276306D)).put("right_knee", new Vec3(0.45590001344680786D, -0.20360000431537628D, -0.16439999639987946D)).put("right_lower_foot", new Vec3(0.43630000948905945D, 0.0D, 0.0D)).put("toe_4", new Vec3(-1.0927000045776367D, -0.07500000298023224D, 0.028300000354647636D)).put("toe_5", new Vec3(-1.087499976158142D, -0.034699998795986176D, -0.049300000071525574D)).put("toe_6", new Vec3(-1.0853999853134155D, 0.005799999926239252D, -0.1265999972820282D)).put("upper", new Vec3(0.8289999961853027D, 0.0D, 0.0D)).put("left_arm", new Vec3(-0.5864999890327454D, -0.3093000054359436D, -0.429500013589859D)).put("left_forearm", new Vec3(-0.746999979019165D, 0.3424000144004822D, 0.49239999055862427D)).put("left_claw", new Vec3(0.09390000253915787D, -0.3366999924182892D, -0.2777999937534332D)).put("finger_4", new Vec3(-1.1770000457763672D, -0.09459999948740005D, -0.08349999785423279D)).put("finger_5", new Vec3(-1.177299976348877D, -0.010099999606609344D, 0.016599999740719795D)).put("finger_6", new Vec3(-1.1691999435424805D, 0.0738999992609024D, 0.1168999969959259D)).put("left_thumb", new Vec3(-1.368399977684021D, 0.864300012588501D, -0.5805000066757202D)).put("right_arm", new Vec3(-0.5864999890327454D, 0.3093000054359436D, 0.429500013589859D)).put("right_forearm", new Vec3(-0.746999979019165D, -0.3424000144004822D, -0.49239999055862427D)).put("right_claw", new Vec3(0.09390000253915787D, 0.3366999924182892D, 0.2777999937534332D)).put("finger_1", new Vec3(-1.1691999435424805D, -0.0738999992609024D, -0.1168999969959259D)).put("finger_2", new Vec3(-1.177299976348877D, 0.010099999606609344D, -0.016599999740719795D)).put("finger_3", new Vec3(-1.1770000457763672D, 0.09459999948740005D, 0.08349999785423279D)).put("right_thumb", new Vec3(-1.368399977684021D, -0.864300012588501D, 0.5805000066757202D)).put("lower_neck", new Vec3(-0.21819999814033508D, 0.0D, 0.0D)).put("upper_neck", new Vec3(0.13089999556541443D, 0.0D, 0.0D)).put("head", new Vec3(-0.21819999814033508D, 0.0D, 0.0D)).put("left_antenna", new Vec3(0.1965000033378601D, -0.5720999836921692D, -0.29760000109672546D)).put("right_antenna", new Vec3(0.1965000033378601D, 0.5720999836921692D, 0.29760000109672546D)).build();
   private final int SLASH_COOLDOWN = 70;
   private final int BACKSLASH_COOLDOWN = 100;
   private final int TAILSWIPE_COOLDOWN = 200;
   private final int RUSH_COOLDOWN = 300;
   private final int SLAM_COOLDOWN = 150;
   private final int RIGHT_SLASH_COOLDOWN = 70;
   private final int DASH_COOLDOWN = 200;
   private final int INVISIBILITY_COOLDOWN = 500;
   private final int LEAP_COOLDOWN = 300;
   private final int FLASH_COOLDOWN = 300;
   private final int FRENZY_COOLDOWN = 300;
   private final int LEFT_PUNCTURE_COOLDOWN = 300;
   private final int RIGHT_PUNCTURE_COOLDOWN = 300;
   private final int KICK_COOLDOWN = 300;
   private final int HUG_COOLDOWN = 100;
   private final int RIGHT_UPPERCUT_COOLDOWN = 300;
   private final int LEFT_UPPERCUT_COOLDOWN = 300;
   private int lastSlash = -1000;
   private int lastLeftPuncture = -1000;
   private int lastRightPuncture = -1000;
   private int lastBackslash = -1000;
   private int lastTailswipe = -1000;
   private int lastRush = -1000;
   private int lastSlam = -1000;
   private int lastRightSlash = -1000;
   private int lastDash = -1000;
   private int lastInvisibility = -1000;
   private int lastLeap = -1000;
   private int lastFlash = -1000;
   private int lastFrenzy = -1000;
   private int lastKick = -1000;
   private int lastHug = -1000;
   private int lastRightUppercut = -1000;
   private int lastLeftUppercut = -1000;
   private boolean wasRightPuncturingLastTick = false;
   private boolean wasLeftPuncturingLastTick = false;
   private boolean wasDashingLastTick = false;
   private boolean wasRunningLastTick = false;
   private boolean wasKickingLastTick = false;
   private boolean wasRightUppercuttingLastTick = false;
   private boolean wasLeftUppercuttingLastTick = false;
   private static final EntityDataAccessor<Integer> FRENZY_STATE = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FLASH_STATE = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> INVISIBILITY_STATE = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Integer> FADE_TICKS = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.INT);
   private static final EntityDataAccessor<Boolean> INVISIBLE = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.BOOLEAN);
   private int invisibilityDurationTicks = -1;
   public boolean antiFallMove = false;
   private final RhyzaGroundBehaviorTree groundBehaviorTree;
   private static final EntityDataAccessor<Boolean> RUNNING = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.BOOLEAN);
   private int pathUpdateCooldown = 0;
   private static final double PATH_RECOMPUTE_DISTANCE_SQ = 9.0D;
   private RhyzaPartEntity[] parts;
   private RhyzaPartEntity head;
   public RhyzaPartEntity right_claw;
   public RhyzaPartEntity left_claw;
   private RhyzaPartEntity right_tail;
   private RhyzaPartEntity right_tail_1;
   private RhyzaPartEntity right_tail_2;
   private RhyzaPartEntity right_tail_3;
   private RhyzaPartEntity right_tail_4;
   private RhyzaPartEntity left_tail;
   private RhyzaPartEntity left_tail_1;
   private RhyzaPartEntity left_tail_2;
   private RhyzaPartEntity left_tail_3;
   private RhyzaPartEntity left_tail_4;
   private static final EntityDataAccessor<Boolean> RIGHT_TAIL_CUT = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> LEFT_TAIL_CUT = SynchedEntityData.defineId(RhyzaEntity.class, EntityDataSerializers.BOOLEAN);
   public final AnimationState test = new AnimationState();
   public final AnimationState invisibility_attack = new AnimationState();
   public final AnimationState invisibility_start = new AnimationState();
   public final AnimationState idleAnimation = new AnimationState();
   public final AnimationState runAnimation = new AnimationState();
   public final AnimationState runStartAnimation = new AnimationState();
   public final AnimationState runEndAnimation = new AnimationState();
   public final AnimationState slashAnimation = new AnimationState();
   public final AnimationState backslashAnimation = new AnimationState();
   public final AnimationState tailswipeAnimation = new AnimationState();
   public final AnimationState rushAnimation = new AnimationState();
   public final AnimationState slamAnimation = new AnimationState();
   public final AnimationState rightSlashAnimation = new AnimationState();
   public final AnimationState dashAnimation = new AnimationState();
   public final AnimationState enrageAnimation = new AnimationState();
   public final AnimationState staggerAnimation = new AnimationState();
   public final AnimationState toppleAnimation = new AnimationState();
   public final AnimationState leapAnimation = new AnimationState();
   public final AnimationState flashRightAnimation = new AnimationState();
   public final AnimationState flashLeftAnimation = new AnimationState();
   public final AnimationState frenzyStartAnimation = new AnimationState();
   public final AnimationState frenzyLeftAnimation = new AnimationState();
   public final AnimationState frenzyLeftToRightAnimation = new AnimationState();
   public final AnimationState frenzyRightAnimation = new AnimationState();
   public final AnimationState frenzyRightToLeftAnimation = new AnimationState();
   public final AnimationState frenzyLeftFinishAnimation = new AnimationState();
   public final AnimationState frenzyRightFinishAnimation = new AnimationState();
   public final AnimationState tailCutAnimation = new AnimationState();
   public final AnimationState dashEndAnimation = new AnimationState();
   public final AnimationState leftPunctureAnimation = new AnimationState();
   public final AnimationState leftPunctureEndAnimation = new AnimationState();
   public final AnimationState rightPunctureAnimation = new AnimationState();
   public final AnimationState rightPunctureEndAnimation = new AnimationState();
   public final AnimationState kickAnimation = new AnimationState();
   public final AnimationState kickEndAnimation = new AnimationState();
   public final AnimationState hugAnimation = new AnimationState();
   public final AnimationState rightUppercutAnimation = new AnimationState();
   public final AnimationState rightUppercutEndAnimation = new AnimationState();
   public final AnimationState leftUppercutAnimation = new AnimationState();
   public final AnimationState leftUppercutEndAnimation = new AnimationState();
   public final AnimationState leftClawBreakAnimation = new AnimationState();
   public final AnimationState rightClawBreakAnimation = new AnimationState();
   public final AnimationState rightFlinchAnimation = new AnimationState();
   public final AnimationState leftFlinchAnimation = new AnimationState();
   public final AnimationState frontFlinchAnimation = new AnimationState();
   public final AnimationState bodyFlinchAnimation = new AnimationState();

   public RhyzaEntity(EntityType<? extends AbstractLargeMonster<RhyzaEntity.Ability, RhyzaEntity.StaggerState>> pEntityType, Level pLevel) {
      super(pEntityType, pLevel, RhyzaEntity.Ability.class, RhyzaEntity.StaggerState.class);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500.0D);
      this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(10.0D);
      this.setHealth(this.getMaxHealth());
      this.animationState = new RhyzaAnimationState();
      this.head = new RhyzaPartEntity(this, 1.5F, 1.5F);
      this.right_claw = new RhyzaPartEntity(this, 1.5F, 1.5F);
      this.left_claw = new RhyzaPartEntity(this, 1.5F, 1.5F);
      this.right_tail = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.right_tail_1 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.right_tail_2 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.right_tail_3 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.right_tail_4 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.left_tail = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.left_tail_1 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.left_tail_2 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.left_tail_3 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.left_tail_4 = new RhyzaPartEntity(this, 1.0F, 1.0F);
      this.parts = new RhyzaPartEntity[]{this.head, this.right_tail, this.right_tail_1, this.right_tail_2, this.right_tail_3, this.right_tail_4, this.left_tail, this.left_tail_1, this.left_tail_2, this.left_tail_3, this.left_tail_4, this.right_claw, this.left_claw};
      this.groundBehaviorTree = new RhyzaGroundBehaviorTree();
      this.registerBreakablePart("head_break", this.getStaggerPartBaseHealth() * 2.15F);
      this.registerBreakablePart("head_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("right_tail", this.getMaxHealth() * 2.0F / 5.0F);
      this.registerBreakablePart("left_tail", this.getMaxHealth() * 2.0F / 5.0F);
      this.registerBreakablePart("right_claw", this.getStaggerPartBaseHealth() * 2.15F);
      this.registerBreakablePart("left_claw", this.getStaggerPartBaseHealth() * 2.15F);
      this.registerBreakablePart("right_claw_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("left_claw_stagger", this.getStaggerPartBaseHealth());
      this.registerBreakablePart("head_flinch", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("right_claw_flinch", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("left_claw_flinch", this.getFlinchPartBaseHealth());
      this.registerBreakablePart("body", this.getFlinchPartBaseHealth());
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_stagger", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("head_stagger", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_break", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("head_break", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("right_claw", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("left_claw", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw_flinch", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("right_claw_flinch", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw_flinch", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw_flinch", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("left_claw_flinch", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("right_claw_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("right_claw_stagger", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("right_claw_stagger", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.BLUNT, 0.35F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("left_claw_stagger", DamageTypes.WeaponType.PIERCING, 0.55F);
      this.registerElementalHitzone("left_claw_stagger", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("left_claw_stagger", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.BLUNT, 0.55F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.SLASHING, 0.35F);
      this.registerRawHitzone("head_flinch", DamageTypes.WeaponType.PIERCING, 0.35F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("head_flinch", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("right_tail", DamageTypes.WeaponType.SLASHING, 0.55F);
      this.registerRawHitzone("right_tail", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("right_tail", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("right_tail", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("right_tail", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("left_tail", DamageTypes.WeaponType.SLASHING, 0.55F);
      this.registerRawHitzone("left_tail", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("left_tail", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("left_tail", DamageTypes.ElementType.ICE, 0.15F);
      this.registerElementalHitzone("left_tail", DamageTypes.ElementType.FIRE, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.SLASHING, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.BLUNT, 0.25F);
      this.registerRawHitzone("body", DamageTypes.WeaponType.PIERCING, 0.25F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.ICE, 0.1F);
      this.registerElementalHitzone("body", DamageTypes.ElementType.FIRE, 0.1F);
   }

   public RhyzaAnimationState getAnimationState() {
      return this.animationState;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(RUNNING, false);
      this.entityData.define(INVISIBLE, false);
      this.entityData.define(RIGHT_TAIL_CUT, false);
      this.entityData.define(LEFT_TAIL_CUT, false);
      this.entityData.define(FADE_TICKS, 0);
      this.entityData.define(FRENZY_STATE, RhyzaEntity.FrenzyState.NONE.ordinal());
      this.entityData.define(FLASH_STATE, RhyzaEntity.FlashState.NONE.ordinal());
      this.entityData.define(INVISIBILITY_STATE, RhyzaEntity.InvisibilityState.NONE.ordinal());
   }

   public static AttributeSupplier.Builder createAttributes() {
      return Animal.createLivingAttributes().add(Attributes.MAX_HEALTH, 500.0D).add(Attributes.MOVEMENT_SPEED, 0.4D).add(Attributes.ARMOR, 5.0D).add(Attributes.FOLLOW_RANGE, 100.0D).add(Attributes.ATTACK_DAMAGE, 10.0D).add(Attributes.ATTACK_KNOCKBACK, 5.0D).add(Attributes.FLYING_SPEED, 1.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.95D).add(Attributes.JUMP_STRENGTH, 0.85D);
   }

   protected void registerGoals() {
      super.registerGoals();
      this.goalSelector.addGoal(0, new RhyzaStaggerGoal(this));
      this.goalSelector.addGoal(0, new RhyzaToppleGoal(this));
      this.goalSelector.addGoal(0, new RhyzaTailCutGoal(this));
      this.goalSelector.addGoal(0, new RhyzaRightStaggerGoal(this));
      this.goalSelector.addGoal(0, new RhyzaLeftStaggerGoal(this));
      this.goalSelector.addGoal(0, new RhyzaRightFlinchGoal(this));
      this.goalSelector.addGoal(0, new RhyzaLeftFlinchGoal(this));
      this.goalSelector.addGoal(0, new RhyzaFrontFlinchGoal(this));
      this.goalSelector.addGoal(0, new RhyzaBodyFlinchGoal(this));
{
         this.goalSelector.addGoal(1, new RhyzaEnrageGoal(this));
         this.goalSelector.addGoal(1, new RhyzaSlashGoal(this));
         this.goalSelector.addGoal(1, new RhyzaBackslashGoal(this));
         this.goalSelector.addGoal(1, new RhyzaRushGoal(this));
         this.goalSelector.addGoal(1, new RhyzaSlamGoal(this));
         this.goalSelector.addGoal(1, new RhyzaDashGoal(this));
         this.goalSelector.addGoal(1, new RhyzaInvisibilityGoal(this));
         this.goalSelector.addGoal(1, new RhyzaLeapGoal(this));
         this.goalSelector.addGoal(1, new RhyzaFlashGoal(this));
         this.goalSelector.addGoal(1, new RhyzaFrenzyGoal(this));
         this.goalSelector.addGoal(1, new RhyzaLeftPunctureGoal(this));
         this.goalSelector.addGoal(1, new RhyzaRightPunctureGoal(this));
         this.goalSelector.addGoal(1, new RhyzaKickGoal(this));
         this.goalSelector.addGoal(1, new RhyzaHugGoal(this));
         this.goalSelector.addGoal(1, new RhyzaRightUppercutGoal(this));
         this.goalSelector.addGoal(1, new RhyzaLeftUppercutGoal(this));
      }


   }

   public void tick() {
      super.tick();
      if (!this.level().isClientSide) {
         if (this.getY() < (double)(this.level().getMinBuildHeight() - 64)) {
            this.antiFallMove = true;
            this.setCurrentAbility(RhyzaEntity.Ability.INVISIBILITY);
         }

         if (this.isRightTailCut()) {
            this.right_tail_4.discard();
            this.right_tail_3.discard();
         }

         if (this.isLeftTailCut()) {
            this.left_tail_4.discard();
            this.left_tail_3.discard();
         }

         --this.pathUpdateCooldown;
         this.handleInvisibility();
         if (this.getTarget() != null) {
            this.groundBehaviorTree.tick(this);
         }
      }

   }

   private void handleInvisibility() {
      if (this.isInvisible()) {
         --this.invisibilityDurationTicks;
         if (this.invisibilityDurationTicks % 20 == 0 && this.onGround() && this.isAttacking()) {
         }

         if (this.invisibilityDurationTicks <= 0) {
            this.setInvisible(false);
            this.setFadeTicks(0);
         }
      } else if (this.getFadeTicks() > 0) {
         this.setFadeTicks(0);
      }

   }

   public BehaviorStatus updateGroundMovement(LivingEntity target) {
if (this.isAttacking()) {
         this.setRunning(false);
         return BehaviorStatus.FAILURE;
      } else if (target != null && target.isAlive()) {
         if (this.distanceToSqr(target) <= 16.0D) {
            this.setRunning(false);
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
                     Vec3 finalDestination = path.getTarget().getCenter();
                     double distanceSq = this.position().distanceToSqr(finalDestination);
                     double RUN_DISTANCE_THRESHOLD_SQ = 100.0D;
                     boolean shouldRun = distanceSq > 100.0D;
                     this.setRunning(shouldRun);
                     float speed = shouldRun ? 1.5F : 1.0F;
                     this.getNavigation().moveTo(path, (double)speed);
                  }
               }
            }

            return this.getNavigation().isInProgress() ? BehaviorStatus.RUNNING : BehaviorStatus.SUCCESS;
         }
      } else {
         this.setRunning(false);
         this.getNavigation().stop();
         return BehaviorStatus.FAILURE;
      }
   }

   public BehaviorStatus updateGroundMovement() {
      return this.updateGroundMovement(this.getTarget());
   }

   public LargeMonsterPartEntity<?>[] getBodyParts() {
      return this.parts;
   }

   protected void onFlashed(DamageSource source) {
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

   protected void onPartBroken(String partName, DamageSource source) {
      switch (partName) {
         case "head_stagger":
            this.handleStagger(source);
            break;
         case "head_break":
            if (!this.hasDroppedToppleLoot) {
               if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.STAGGER) {
                  this.setCurrentStaggerState(RhyzaEntity.StaggerState.TOPPLE);
               } else {
                  this.setCurrentStaggerState(RhyzaEntity.StaggerState.STAGGER);
               }

               this.hasDroppedToppleLoot = true;
            }
            break;
         case "right_claw":
            this.setCurrentStaggerState(RhyzaEntity.StaggerState.RIGHT_STAGGER);
            break;
         case "left_claw":
            this.setCurrentStaggerState(RhyzaEntity.StaggerState.LEFT_STAGGER);
            break;
         case "right_claw_stagger":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.RIGHT_STAGGER);
            }

            this.resetPartHealth("right_claw_stagger", this.getStaggerPartBaseHealth());
            break;
         case "left_claw_stagger":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.LEFT_STAGGER);
            }

            this.resetPartHealth("left_claw_stagger", this.getStaggerPartBaseHealth());
            break;
         case "right_tail":
            if (!this.isRightTailCut()) {
               this.setRightTailCut(true);
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.TAIL_CUT);
               Vec3 directionToPart = this.right_tail.position().subtract(this.position()).normalize();
               float tailYaw = this.getYRot();
               RhyzaPartEntity part = this.right_tail_3;
               double flingSpeed = 0.1D;
               double upwardSpeed = 0.8D;
               RhyzaTailEntity tailEntity = new RhyzaTailEntity(this.level(), part.getX(), part.getY(), part.getZ(), tailYaw);
               tailEntity.setDeltaMovement(directionToPart.x * flingSpeed, upwardSpeed, directionToPart.z * flingSpeed);
               this.level().addFreshEntity(tailEntity);
            }
            break;
         case "left_tail":
            if (!this.isLeftTailCut()) {
               this.setLeftTailCut(true);
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.TAIL_CUT);
               Vec3 directionToPart = this.left_tail.position().subtract(this.position()).normalize();
               float tailYaw = this.getYRot();
               RhyzaPartEntity part = this.left_tail_3;
               double flingSpeed = 0.1D;
               double upwardSpeed = 0.8D;
               RhyzaTailEntity tailEntity = new RhyzaTailEntity(this.level(), part.getX(), part.getY(), part.getZ(), tailYaw);
               tailEntity.setDeltaMovement(directionToPart.x * flingSpeed, upwardSpeed, directionToPart.z * flingSpeed);
               this.level().addFreshEntity(tailEntity);
            }
            break;
         case "right_claw_flinch":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.RIGHT_FLINCH);
            }

            this.resetPartHealth("right_claw_flinch", this.getFlinchPartBaseHealth());
            break;
         case "left_claw_flinch":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.LEFT_FLINCH);
            }

            this.resetPartHealth("left_claw_flinch", this.getFlinchPartBaseHealth());
            break;
         case "head_flinch":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.FRONT_FLINCH);
            }

            this.resetPartHealth("head_flinch", this.getFlinchPartBaseHealth());
            break;
         case "body":
            if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.NONE) {
               this.setCurrentStaggerState(RhyzaEntity.StaggerState.BODY_FLINCH);
            }

            this.resetPartHealth("body", this.getFlinchPartBaseHealth());
      }

   }

   protected List<String> getLogicalPartNamesFor(LargeMonsterPartEntity<?> physicalPart) {
      if (physicalPart == this.head) {
         return List.of("head_stagger", "head_break", "head_flinch");
      } else if (physicalPart == this.right_claw) {
         return List.of("right_claw", "right_claw_flinch", "right_claw_stagger");
      } else if (physicalPart == this.left_claw) {
         return List.of("left_claw", "left_claw_flinch", "left_claw_stagger");
      } else if (this.isRightTailPart((RhyzaPartEntity)physicalPart)) {
         return List.of("right_tail");
      } else {
         return this.isLeftTailPart((RhyzaPartEntity)physicalPart) ? List.of("left_tail") : List.of();
      }
   }

   private void handleStagger(DamageSource source) {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.TOPPLE) {
         this.setCurrentStaggerState(RhyzaEntity.StaggerState.STAGGER);
      } else if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.STAGGER) {
         this.setCurrentStaggerState(RhyzaEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else if (this.staggerCount % 2 == 0 && this.staggerCount != 0) {
         this.setCurrentStaggerState(RhyzaEntity.StaggerState.TOPPLE);
         ++this.toppleCount;
      } else {
         this.setCurrentStaggerState(RhyzaEntity.StaggerState.STAGGER);
      }

      float newHealth = this.getStaggerPartBaseHealth() * (1.0F + 0.5F * (float)this.staggerCount);
      this.resetPartHealth(this.getStaggerPartName(), newHealth);
   }

   public RhyzaPartEntity getHeadPart() {
      return this.head;
   }

   protected void registerServerAnimations() {
      this.animationPlayer.registerAnimation("walk", RhyzaServerAnimations.walk);
      this.animationPlayer.registerAnimation("run", RhyzaServerAnimations.run);
      this.animationPlayer.registerAnimation("run_start", RhyzaServerAnimations.run_start);
      this.animationPlayer.registerAnimation("run_end", RhyzaServerAnimations.run_end);
      this.animationPlayer.registerAnimation("invisibility_start", RhyzaServerAnimations.invisibility_start);
      this.animationPlayer.registerAnimation("invisibility_attack", RhyzaServerAnimations.invisibility_attack);
      this.animationPlayer.registerAnimation("slash", RhyzaServerAnimations.slash);
      this.animationPlayer.registerAnimation("backslash", RhyzaServerAnimations.backslash);
      this.animationPlayer.registerAnimation("tailswipe", RhyzaServerAnimations.tailswipe);
      this.animationPlayer.registerAnimation("rush", RhyzaServerAnimations.rush);
      this.animationPlayer.registerAnimation("right_slash", RhyzaServerAnimations.right_slash);
      this.animationPlayer.registerAnimation("slam", RhyzaServerAnimations.slam);
      this.animationPlayer.registerAnimation("dash", RhyzaServerAnimations.dash);
      this.animationPlayer.registerAnimation("enrage", RhyzaServerAnimations.enrage);
      this.animationPlayer.registerAnimation("stagger", RhyzaServerAnimations.stagger);
      this.animationPlayer.registerAnimation("topple", RhyzaServerAnimations.topple);
      this.animationPlayer.registerAnimation("leap", RhyzaServerAnimations.leap);
      this.animationPlayer.registerAnimation("flash_right", RhyzaServerAnimations.flash_right);
      this.animationPlayer.registerAnimation("flash_left", RhyzaServerAnimations.flash_left);
      this.animationPlayer.registerAnimation("frenzy_start", RhyzaServerAnimations.frenzy_start);
      this.animationPlayer.registerAnimation("frenzy_left", RhyzaServerAnimations.frenzy_left);
      this.animationPlayer.registerAnimation("frenzy_left_to_right", RhyzaServerAnimations.frenzy_left_to_right);
      this.animationPlayer.registerAnimation("frenzy_right", RhyzaServerAnimations.frenzy_right);
      this.animationPlayer.registerAnimation("frenzy_right_to_left", RhyzaServerAnimations.frenzy_right_to_left);
      this.animationPlayer.registerAnimation("frenzy_left_finish", RhyzaServerAnimations.frenzy_left_finish);
      this.animationPlayer.registerAnimation("frenzy_right_finish", RhyzaServerAnimations.frenzy_right_finish);
      this.animationPlayer.registerAnimation("tail_cut", RhyzaServerAnimations.tail_cut);
      this.animationPlayer.registerAnimation("dash_end", RhyzaServerAnimations.dash_rework_end);
      this.animationPlayer.registerAnimation("left_puncture", RhyzaServerAnimations.left_puncture);
      this.animationPlayer.registerAnimation("left_puncture_end", RhyzaServerAnimations.left_puncture_end);
      this.animationPlayer.registerAnimation("right_puncture", RhyzaServerAnimations.right_puncture);
      this.animationPlayer.registerAnimation("right_puncture_end", RhyzaServerAnimations.right_puncture_end);
      this.animationPlayer.registerAnimation("kick", RhyzaServerAnimations.kick);
      this.animationPlayer.registerAnimation("kick_end", RhyzaServerAnimations.kick_end);
      this.animationPlayer.registerAnimation("hug", RhyzaServerAnimations.hug);
      this.animationPlayer.registerAnimation("right_uppercut", RhyzaServerAnimations.right_uppercut);
      this.animationPlayer.registerAnimation("right_uppercut_end", RhyzaServerAnimations.right_uppercut_end);
      this.animationPlayer.registerAnimation("left_uppercut", RhyzaServerAnimations.left_uppercut);
      this.animationPlayer.registerAnimation("left_uppercut_end", RhyzaServerAnimations.left_uppercut_end);
      this.animationPlayer.registerAnimation("left_claw_break", RhyzaServerAnimations.left_claw_break);
      this.animationPlayer.registerAnimation("right_claw_break", RhyzaServerAnimations.right_claw_break);
      this.animationPlayer.registerAnimation("right_flinch", RhyzaServerAnimations.right_flinch);
      this.animationPlayer.registerAnimation("left_flinch", RhyzaServerAnimations.left_flinch);
      this.animationPlayer.registerAnimation("front_flinch", RhyzaServerAnimations.front_flinch);
      this.animationPlayer.registerAnimation("body_flinch", RhyzaServerAnimations.body_flinch);
   }

   protected String getBoneNameForPart(LargeMonsterPartEntity<?> part) {
      if (part == this.head) {
         return "head";
      } else if (part == this.right_tail) {
         return "right_tail";
      } else if (part == this.right_tail_1) {
         return "right_tail_1";
      } else if (part == this.right_tail_2) {
         return "right_tail_2";
      } else if (part == this.right_tail_3) {
         return "right_tail_3";
      } else if (part == this.right_tail_4) {
         return "right_tail_4";
      } else if (part == this.left_tail) {
         return "left_tail";
      } else if (part == this.left_tail_1) {
         return "left_tail_1";
      } else if (part == this.left_tail_2) {
         return "left_tail_2";
      } else if (part == this.left_tail_3) {
         return "left_tail_3";
      } else if (part == this.left_tail_4) {
         return "left_tail_4";
      } else if (part == this.right_claw) {
         return "right_claw";
      } else {
         return part == this.left_claw ? "left_claw" : null;
      }
   }

   protected Map<String, String> getBoneHierarchy() {
      return RHYZA_HIERARCHY;
   }

   protected Map<String, Vec3> getDefaultOffsets() {
      return RHYZA_DEFAULT_OFFSETS;
   }

   protected Map<String, Vec3> getDefaultRotations() {
      return RHYZA_DEFAULT_ROTATIONS;
   }

   protected void setupAnimationStates() {
      this.idleAnimation();
      this.runAnimation();
      this.slashAnimation();
      this.backslashAnimation();
      this.tailswipeAnimation();
      this.rushAnimation();
      this.slamAnimation();
      this.rightSlashAnimation();
      this.dashAnimation();
      this.enrageAnimation();
      this.invisibilityAnimation();
      this.staggerAnimation();
      this.toppleAnimation();
      this.leapAnimation();
      this.flashAnimation();
      this.frenzyAnimation();
      this.tailCutAnimation();
      this.punctureAnimation();
      this.kickAnimation();
      this.hugAnimation();
      this.uppercutAnimation();
      this.clawBreakAnimation();
      this.flinchAnimation();
   }

   protected void updateWalkAnimation(float pPartialTick) {
      float f;
      if (this.getPose() == Pose.STANDING && !this.isAttacking() && !this.isRunning() && this.onGround()) {
         f = Math.min(pPartialTick * 6.0F, 1.0F);
      } else {
         f = 0.0F;
      }

      this.walkAnimation.update(f * this.walkAnimSpeedScale(), 0.2F);
   }

   private void idleAnimation() {
   }

   private void runAnimation() {
      if (this.isRunning() && !this.wasRunningLastTick) {
         this.runStartAnimation.start(this.tickCount);
      }

      if (!this.isRunning() && this.wasRunningLastTick) {
         this.runEndAnimation.start(this.tickCount);
      }

      if (this.isRunning()) {
         if (!this.runAnimation.isStarted()) {
            this.runAnimation.start(this.tickCount);
         }
      } else {
         this.runAnimation.stop();
      }

      this.wasRunningLastTick = this.isRunning();
   }

   private void slashAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.SLASH) {
         if (!this.slashAnimation.isStarted()) {
            this.slashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("slash", 1.0F);
         }
      } else {
         this.slashAnimation.stop();
         this.animationPlayer.stopAnimation("slash");
      }

   }

   private void backslashAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.BACKSLASH) {
         if (!this.backslashAnimation.isStarted()) {
            this.backslashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("backslash", 1.0F);
         }
      } else {
         this.backslashAnimation.stop();
         this.animationPlayer.stopAnimation("backslash");
      }

   }

   private void tailswipeAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.TAILSWIPE) {
         if (!this.tailswipeAnimation.isStarted()) {
            this.tailswipeAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tailswipe", 1.0F);
         }
      } else {
         this.tailswipeAnimation.stop();
         this.animationPlayer.stopAnimation("tailswipe");
      }

   }

   private void kickAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.KICK) {
         if (!this.kickAnimation.isStarted()) {
            this.kickAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("kick", 1.0F);
         }
      } else {
         this.kickAnimation.stop();
         this.animationPlayer.stopAnimation("kick");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.KICK && this.wasKickingLastTick) {
         this.kickEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("kick", 1.0F);
      }

      this.wasKickingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.KICK;
   }

   private void rushAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.RUSH) {
         if (!this.rushAnimation.isStarted()) {
            this.rushAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("rush", 1.0F);
         }
      } else {
         this.rushAnimation.stop();
         this.animationPlayer.stopAnimation("rush");
      }

   }

   private void slamAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.SLAM) {
         if (!this.slamAnimation.isStarted()) {
            this.slamAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("slam", 1.0F);
         }
      } else {
         this.slamAnimation.stop();
         this.animationPlayer.stopAnimation("slam");
      }

   }

   private void rightSlashAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_SLASH) {
         if (!this.rightSlashAnimation.isStarted()) {
            this.rightSlashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_slash", 1.0F);
         }
      } else {
         this.rightSlashAnimation.stop();
         this.animationPlayer.stopAnimation("right_slash");
      }

   }

   private void uppercutAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_UPPERCUT) {
         if (!this.rightUppercutAnimation.isStarted()) {
            this.rightUppercutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_uppercut", 1.0F);
         }
      } else {
         this.rightUppercutAnimation.stop();
         this.animationPlayer.stopAnimation("right_uppercut");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.RIGHT_UPPERCUT && this.wasRightUppercuttingLastTick) {
         this.rightUppercutEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("right_uppercut_end", 1.0F);
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.LEFT_UPPERCUT) {
         if (!this.leftUppercutAnimation.isStarted()) {
            this.leftUppercutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_uppercut", 1.0F);
         }
      } else {
         this.leftUppercutAnimation.stop();
         this.animationPlayer.stopAnimation("lef_uppercut");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.LEFT_UPPERCUT && this.wasLeftUppercuttingLastTick) {
         this.leftUppercutEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("left_uppercut_end", 1.0F);
      }

      this.wasLeftUppercuttingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.LEFT_UPPERCUT;
      this.wasRightUppercuttingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_UPPERCUT;
   }

   private void dashAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.DASH) {
         if (!this.dashAnimation.isStarted()) {
            this.dashAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("dash", 0.8F);
         }
      } else {
         this.dashAnimation.stop();
         this.animationPlayer.stopAnimation("dash");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.DASH && this.wasDashingLastTick) {
         this.dashEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("dash_end", 1.0F);
      }

      this.wasDashingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.DASH;
   }

   private void enrageAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.ENRAGE) {
         if (!this.enrageAnimation.isStarted()) {
            this.enrageAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("enrage", 1.0F);
         }
      } else {
         this.enrageAnimation.stop();
         this.animationPlayer.stopAnimation("enrage");
      }

   }

   private void hugAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.HUG) {
         if (!this.hugAnimation.isStarted()) {
            this.hugAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("hug", 1.0F);
         }
      } else {
         this.hugAnimation.stop();
         this.animationPlayer.stopAnimation("hug");
      }

   }

   private void clawBreakAnimation() {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.LEFT_STAGGER) {
         if (!this.leftClawBreakAnimation.isStarted()) {
            this.leftClawBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_claw_break", 1.0F);
         }
      } else {
         this.leftClawBreakAnimation.stop();
         this.animationPlayer.stopAnimation("left_claw_break");
      }

      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.RIGHT_STAGGER) {
         if (!this.rightClawBreakAnimation.isStarted()) {
            this.rightClawBreakAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_claw_break", 1.0F);
         }
      } else {
         this.rightClawBreakAnimation.stop();
         this.animationPlayer.stopAnimation("right_claw_break");
      }

   }

   private void flinchAnimation() {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.FRONT_FLINCH) {
         if (!this.frontFlinchAnimation.isStarted()) {
            this.frontFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("front_flinch", 1.0F);
         }
      } else {
         this.frontFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("front_flinch");
      }

      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.RIGHT_FLINCH) {
         if (!this.rightFlinchAnimation.isStarted()) {
            this.rightFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_flinch", 1.0F);
         }
      } else {
         this.rightFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("right_flinch");
      }

      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.LEFT_FLINCH) {
         if (!this.leftFlinchAnimation.isStarted()) {
            this.leftFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_flinch", 1.0F);
         }
      } else {
         this.leftFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("left_flinch");
      }

      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.BODY_FLINCH) {
         if (!this.bodyFlinchAnimation.isStarted()) {
            this.bodyFlinchAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("body_flinch", 1.0F);
         }
      } else {
         this.bodyFlinchAnimation.stop();
         this.animationPlayer.stopAnimation("body_flinch");
      }

   }

   private void invisibilityAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.INVISIBILITY && this.getInvisibilityState() == RhyzaEntity.InvisibilityState.START.ordinal()) {
         if (!this.invisibility_start.isStarted()) {
            this.invisibility_start.start(this.tickCount);
            this.animationPlayer.playAnimation("invisibility_start", 1.0F);
         }
      } else {
         this.invisibility_start.stop();
         this.animationPlayer.stopAnimation("invisibility_start");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.INVISIBILITY && this.getInvisibilityState() == RhyzaEntity.InvisibilityState.ATTACK.ordinal()) {
         if (!this.invisibility_attack.isStarted()) {
            this.invisibility_attack.start(this.tickCount);
            this.animationPlayer.playAnimation("invisibility_attack", 1.0F);
         }
      } else {
         this.invisibility_attack.stop();
         this.animationPlayer.stopAnimation("invisibility_attack");
      }

   }

   private void staggerAnimation() {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.STAGGER) {
         if (!this.staggerAnimation.isStarted()) {
            this.staggerAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("stagger", 0.8F);
         }
      } else {
         this.staggerAnimation.stop();
         this.animationPlayer.stopAnimation("stagger");
      }

   }

   private void toppleAnimation() {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.TOPPLE) {
         if (!this.toppleAnimation.isStarted()) {
            this.toppleAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("topple", 0.8F);
         }
      } else {
         this.toppleAnimation.stop();
         this.animationPlayer.stopAnimation("topple");
      }

   }

   private void leapAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.LEAP) {
         if (!this.leapAnimation.isStarted()) {
            this.leapAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("leap", 1.0F);
         }
      } else {
         this.leapAnimation.stop();
         this.animationPlayer.stopAnimation("leap");
      }

   }

   private void punctureAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.LEFT_PUNCTURE) {
         if (!this.leftPunctureAnimation.isStarted()) {
            this.leftPunctureAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("left_puncture", 1.0F);
         }
      } else {
         this.leftPunctureAnimation.stop();
         this.animationPlayer.stopAnimation("left_puncture");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.LEFT_PUNCTURE && this.wasLeftPuncturingLastTick) {
         this.leftPunctureEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("left_puncture_end", 1.0F);
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_PUNCTURE) {
         if (!this.rightPunctureAnimation.isStarted()) {
            this.rightPunctureAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("right_puncture", 1.0F);
         }
      } else {
         this.rightPunctureAnimation.stop();
         this.animationPlayer.stopAnimation("right_puncture");
      }

      if (this.getCurrentAbility() != RhyzaEntity.Ability.RIGHT_PUNCTURE && this.wasRightPuncturingLastTick) {
         this.rightPunctureEndAnimation.start(this.tickCount);
         this.animationPlayer.playAnimation("right_puncture_end", 1.0F);
      }

      this.wasLeftPuncturingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.LEFT_PUNCTURE;
      this.wasRightPuncturingLastTick = this.getCurrentAbility() == RhyzaEntity.Ability.RIGHT_PUNCTURE;
   }

   private void flashAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.FLASH && this.getFlashState() == RhyzaEntity.FlashState.RIGHT.ordinal()) {
         if (!this.flashRightAnimation.isStarted()) {
            this.flashRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("flash_right", 1.0F);
         }
      } else {
         this.flashRightAnimation.stop();
         this.animationPlayer.stopAnimation("flash_right");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FLASH && this.getFlashState() == RhyzaEntity.FlashState.LEFT.ordinal()) {
         if (!this.flashLeftAnimation.isStarted()) {
            this.flashLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("flash_left", 1.0F);
         }
      } else {
         this.flashLeftAnimation.stop();
         this.animationPlayer.stopAnimation("flash_left");
      }

   }

   private void frenzyAnimation() {
      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.START.ordinal()) {
         if (!this.frenzyStartAnimation.isStarted()) {
            this.frenzyStartAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_start", 1.0F);
         }
      } else {
         this.frenzyStartAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_start");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.LEFT.ordinal()) {
         if (!this.frenzyLeftAnimation.isStarted()) {
            this.frenzyLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_left", 1.0F);
         }
      } else {
         this.frenzyLeftAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_left");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.LEFT_TO_RIGHT.ordinal()) {
         if (!this.frenzyLeftToRightAnimation.isStarted()) {
            this.frenzyLeftToRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_left_to_right", 1.0F);
         }
      } else {
         this.frenzyLeftToRightAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_left_to_right");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.RIGHT.ordinal()) {
         if (!this.frenzyRightAnimation.isStarted()) {
            this.frenzyRightAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_right", 1.0F);
         }
      } else {
         this.frenzyRightAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_right");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.RIGHT_TO_LEFT.ordinal()) {
         if (!this.frenzyRightToLeftAnimation.isStarted()) {
            this.frenzyRightToLeftAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_right_to_left", 1.0F);
         }
      } else {
         this.frenzyRightToLeftAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_right_to_left");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.LEFT_FINISH.ordinal()) {
         if (!this.frenzyLeftFinishAnimation.isStarted()) {
            this.frenzyLeftFinishAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_left_finish", 1.0F);
         }
      } else {
         this.frenzyLeftFinishAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_left_finish");
      }

      if (this.getCurrentAbility() == RhyzaEntity.Ability.FRENZY && this.getFrenzyState() == RhyzaEntity.FrenzyState.RIGHT_FINISH.ordinal()) {
         if (!this.frenzyRightFinishAnimation.isStarted()) {
            this.frenzyRightFinishAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("frenzy_right_finish", 1.0F);
         }
      } else {
         this.frenzyRightFinishAnimation.stop();
         this.animationPlayer.stopAnimation("frenzy_right_finish");
      }

   }

   private void tailCutAnimation() {
      if (this.getCurrentStaggerState() == RhyzaEntity.StaggerState.TAIL_CUT) {
         if (!this.tailCutAnimation.isStarted()) {
            this.tailCutAnimation.start(this.tickCount);
            this.animationPlayer.playAnimation("tail_cut", 0.8F);
         }
      } else {
         this.tailCutAnimation.stop();
         this.animationPlayer.stopAnimation("tail_cut");
      }

   }

   public RhyzaEntity.Ability getNoneAbility() {
      return RhyzaEntity.Ability.NONE;
   }

   public RhyzaEntity.StaggerState getNoneStagger() {
      return RhyzaEntity.StaggerState.NONE;
   }

   public void setStaggerForFlash() {
      this.setCurrentStaggerState(RhyzaEntity.StaggerState.STAGGER);
   }

   public void setToppleForFlashIfAerial() {
   }

   protected void jumpFromGround() {
      double jumpStrength = this.getAttributeValue(Attributes.JUMP_STRENGTH);
      Vec3 motion = this.getDeltaMovement();
      this.setDeltaMovement(motion.x, jumpStrength * (double)this.getBlockJumpFactor(), motion.z);
      this.hasImpulse = true;
   }

   public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
      return null;
   }

   public boolean isRunning() {
      return this.entityData.get(RUNNING);
   }

   public void setRunning(boolean pRunning) {
      this.entityData.set(RUNNING, pRunning);
   }

   public double trySlash() {
      if (!this.isAttacking() && this.tickCount - this.lastSlash >= 70 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 3.0D), 4.0D, 9.0D, 5.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryLeftPuncture() {
      if (!this.isAttacking() && this.tickCount - this.lastLeftPuncture >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 0.0D), 8.0D, 8.0D, 8.0D);
         boolean isTargetOnRight = this.getTargetRelativePosition(this.getTarget()) == AbstractLargeMonster.RelativePosition.RIGHT;
         if (isTargetInZone && isTargetOnRight) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRightPuncture() {
      if (!this.isAttacking() && this.tickCount - this.lastRightPuncture >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 0.0D), 8.0D, 8.0D, 8.0D);
         boolean isTargetOnRight = this.getTargetRelativePosition(this.getTarget()) == AbstractLargeMonster.RelativePosition.LEFT;
         if (isTargetInZone && isTargetOnRight) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryBackslash() {
      if (!this.isAttacking() && this.tickCount - this.lastBackslash >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone1 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -6.0D), 8.0D, 10.0D, 4.0D);
         if (zone1) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryKick() {
      if (!this.isAttacking() && this.tickCount - this.lastKick >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean zone1 = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -6.0D), 8.0D, 10.0D, 4.0D);
         if (zone1) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryTailswipe() {
      if (!this.isAttacking() && this.tickCount - this.lastTailswipe >= 200 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 3.0D), 4.0D, 6.0D, 4.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRush() {
      if (!this.isAttacking() && this.tickCount - this.lastRush >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 10.0D), 4.0D, 6.0D, 4.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRightUppercut() {
      if (!this.isAttacking() && this.tickCount - this.lastRightUppercut >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 5.0D), 4.0D, 6.0D, 10.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryLeftUppercut() {
      if (!this.isAttacking() && this.tickCount - this.lastLeftUppercut >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 5.0D), 4.0D, 6.0D, 10.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double trySlam() {
      if (!this.isAttacking() && this.tickCount - this.lastSlam >= 150 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 8.0D), 4.0D, 6.0D, 4.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryRightSlash() {
      if (!this.isAttacking() && this.tickCount - this.lastRightSlash >= 70 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -3.0D), 8.0D, 6.0D, 4.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryHug() {
      if (!this.isAttacking() && this.tickCount - this.lastHug >= 100 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, -3.0D), 8.0D, 6.0D, 4.0D);
         if (isTargetInZone) {
            score = 10.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryDash() {
      if (!this.isAttacking() && this.tickCount - this.lastDash >= 200 && this.getTarget() != null && this.getTarget().isAlive() && !this.isStuckForLongerThan(6)) {
         double score = 0.0D;
         if (this.distanceToSqr(this.getTarget()) < 225.0D) {
            score = 1.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryInvisibility() {
      if (!this.isAttacking() && this.tickCount - this.lastInvisibility >= 500 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         if (this.isEnraged() && this.distanceToSqr(this.getTarget()) < 400.0D) {
            score = 1.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryLeap() {
      if (!this.isAttacking() && this.tickCount - this.lastLeap >= 300 && this.getTarget() != null && this.getTarget().isAlive() && this.isEnraged()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 15.0D), 8.0D, 8.0D, 8.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryFlash() {
      if (!this.isAttacking() && this.tickCount - this.lastFlash >= 300 && this.getTarget() != null && this.getTarget().isAlive() && this.isEnraged()) {
         double score = 0.0D;
         if (this.distanceToSqr(this.getTarget()) < 625.0D) {
            score = 1.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public double tryFrenzy() {
      if (!this.isAttacking() && this.tickCount - this.lastFrenzy >= 300 && this.getTarget() != null && this.getTarget().isAlive()) {
         double score = 0.0D;
         boolean isTargetInZone = this.isTargetInOrientedBox(this.getTarget(), new Vec3(0.0D, 0.0D, 3.0D), 4.0D, 9.0D, 5.0D);
         if (isTargetInZone) {
            score = 15.0D;
         }

         return score;
      } else {
         return 0.0D;
      }
   }

   public BehaviorStatus startSlash() {
      this.lastSlash = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.SLASH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startHug() {
      this.lastHug = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.HUG);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startKick() {
      this.lastKick = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.KICK);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRightUppercut() {
      this.lastRightUppercut = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.RIGHT_UPPERCUT);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startLeftUppercut() {
      this.lastLeftUppercut = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.LEFT_UPPERCUT);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startBackslash() {
      this.lastBackslash = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.BACKSLASH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startTailswipe() {
      this.lastTailswipe = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.TAILSWIPE);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRush() {
      this.lastRush = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.RUSH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startSlam() {
      this.lastSlam = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.SLAM);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRightSlash() {
      this.lastRightSlash = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.RIGHT_SLASH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startDash() {
      this.lastDash = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.DASH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startInvisibility() {
      this.lastInvisibility = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.INVISIBILITY);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startLeap() {
      this.lastLeap = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.LEAP);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startFlash() {
      this.lastFlash = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.FLASH);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startFrenzy() {
      this.lastFrenzy = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.FRENZY);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startLeftPuncture() {
      this.lastLeftPuncture = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.LEFT_PUNCTURE);
      return BehaviorStatus.SUCCESS;
   }

   public BehaviorStatus startRightPuncture() {
      this.lastRightPuncture = this.tickCount;
      this.setCurrentAbility(RhyzaEntity.Ability.RIGHT_PUNCTURE);
      return BehaviorStatus.SUCCESS;
   }

   public int getFadeTicks() {
      return this.entityData.get(FADE_TICKS);
   }

   public void setFadeTicks(int ticks) {
      this.entityData.set(FADE_TICKS, ticks);
   }

   public boolean isInvisible() {
      return this.entityData.get(INVISIBLE);
   }

   public void setInvisible(boolean invisible) {
      this.entityData.set(INVISIBLE, invisible);
      if (invisible) {
         this.invisibilityDurationTicks = 150;
      }

   }

   public int getFrenzyState() {
      return this.entityData.get(FRENZY_STATE);
   }

   public void setFrenzyState(int state) {
      this.entityData.set(FRENZY_STATE, state);
   }

   public int getFlashState() {
      return this.entityData.get(FLASH_STATE);
   }

   public void setFlashState(int state) {
      this.entityData.set(FLASH_STATE, state);
   }

   public int getInvisibilityState() {
      return this.entityData.get(INVISIBILITY_STATE);
   }

   public void setInvisibilityState(int state) {
      this.entityData.set(INVISIBILITY_STATE, state);
   }

   public boolean isFlashable() {
      return false;
   }

   public boolean checkSpawnRules(LevelAccessor pLevel, MobSpawnType pSpawnReason) {
      return this.getRandom().nextDouble() >= 0.5D;
   }

   public boolean isRightTailPart(RhyzaPartEntity part) {
      return part == this.right_tail || part == this.right_tail_1 || part == this.right_tail_2 || part == this.right_tail_3 || part == this.right_tail_4;
   }

   public boolean isLeftTailPart(RhyzaPartEntity part) {
      return part == this.left_tail || part == this.left_tail_1 || part == this.left_tail_2 || part == this.left_tail_3 || part == this.left_tail_4;
   }

   public boolean isRightTailCut() {
      return this.entityData.get(RIGHT_TAIL_CUT);
   }

   public void setRightTailCut(boolean rightTailCut) {
      this.entityData.set(RIGHT_TAIL_CUT, rightTailCut);
   }

   public boolean isLeftTailCut() {
      return this.entityData.get(LEFT_TAIL_CUT);
   }

   public void setLeftTailCut(boolean leftTailCut) {
      this.entityData.set(LEFT_TAIL_CUT, leftTailCut);
   }

   public boolean isAttackAbility() {
      RhyzaEntity.Ability ability = this.getCurrentAbility();
      return ability != RhyzaEntity.Ability.DASH && ability != RhyzaEntity.Ability.STAGGER && ability != RhyzaEntity.Ability.INVISIBILITY && ability != RhyzaEntity.Ability.ENRAGE && ability != RhyzaEntity.Ability.NONE;
   }

   public RhyzaPartEntity getTailTipPart() {
      return this.right_tail_4;
   }

   public void addAdditionalSaveData(CompoundTag pCompound) {
      pCompound.putBoolean("IsLeftTailCut", this.isLeftTailCut());
      pCompound.putBoolean("IsRightTailCut", this.isRightTailCut());
      super.addAdditionalSaveData(pCompound);
   }

   public void readAdditionalSaveData(CompoundTag pCompound) {
      this.setLeftTailCut(pCompound.getBoolean("IsLeftTailCut"));
      this.setRightTailCut(pCompound.getBoolean("IsRightTailCut"));
      super.readAdditionalSaveData(pCompound);
   }

   public static enum Ability implements IMonsterAbilities<RhyzaEntity.Ability> {
      NONE,
      SLASH,
      BACKSLASH,
      TAILSWIPE,
      RUSH,
      SLAM,
      RIGHT_SLASH,
      DASH,
      ENRAGE,
      INVISIBILITY,
      STAGGER,
      LEAP,
      FLASH,
      FRENZY,
      LEFT_PUNCTURE,
      RIGHT_PUNCTURE,
      KICK,
      HUG,
      RIGHT_UPPERCUT,
      LEFT_UPPERCUT;

      private Ability() {
      }

      public int getOrdinal() {
         return this.ordinal();
      }

      public RhyzaEntity.Ability getNone() {
         return NONE;
      }
   }

   public static enum FlashState {
      NONE,
      LEFT,
      RIGHT;

      private FlashState() {
      }
   }

   public static enum FrenzyState {
      NONE,
      START,
      LEFT,
      RIGHT,
      LEFT_TO_RIGHT,
      RIGHT_TO_LEFT,
      RIGHT_FINISH,
      LEFT_FINISH;

      private FrenzyState() {
      }
   }

   public static enum InvisibilityState {
      NONE,
      START,
      ATTACK;

      private InvisibilityState() {
      }
   }

   public static enum StaggerState implements IMonsterStaggers<RhyzaEntity.StaggerState> {
      NONE,
      STAGGER,
      TOPPLE,
      TAIL_CUT,
      RIGHT_STAGGER,
      LEFT_STAGGER,
      RIGHT_FLINCH,
      LEFT_FLINCH,
      FRONT_FLINCH,
      BODY_FLINCH;

      private StaggerState() {
      }
   }
}
