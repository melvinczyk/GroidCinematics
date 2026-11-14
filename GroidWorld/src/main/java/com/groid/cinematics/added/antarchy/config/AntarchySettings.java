package com.groid.cinematics.added.antarchy.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public final class AntarchySettings {
   private static boolean disableInfinityBookPortalCreation = true;
   private static boolean easterBunnyEnabled = true;
   private static int easterBunnyNaturalSpawnChancePercent = 1;
   private static boolean rainbowAntsLeadToInfinityDimensions = true;
   private static boolean brownAntDescent = true;
   private static boolean redAntFlip = true;
   private static boolean termiteBurrow = true;
   private static boolean rainbowAntPrism = true;
   private static double rainbowAntInfinityEasterEggChance = 0.01D;
   private static boolean brownAntRequiresReagent = false;
   private static boolean brownAntRightClickDimension = true;
   private static boolean redAntRequiresReagent = false;
   private static boolean redAntRightClickDimension = true;
   private static boolean rainbowAntRequiresReagent = true;
   private static boolean rainbowAntRightClickDimension = true;
   private static boolean termiteRequiresReagent = false;
   private static boolean termitesFearBlockLight = true;
   private static boolean termiteRightClickDimension = true;
   private static boolean antsStealFromChests = true;
   private static boolean duplicatorTreeEnabled = true;
   private static boolean fossilsEnabled = true;
   private static String fossilEntityBlacklist = "minecraft:ender_dragon,minecraft:wither,minecraft:elder_guardian,minecraft:warden,antarchy:alpha_mantis,antarchy:brutalfly,antarchy:emperor_scorpion,antarchy:hercules_beetle,antarchy:kraken,antarchy:toreterror,antarchy:king,antarchy:queen,antarchy:prince,antarchy:princess";
   private static List<String> fossilEntityBlacklistEntries = parseEntryList("minecraft:ender_dragon,minecraft:wither,minecraft:elder_guardian,minecraft:warden,antarchy:alpha_mantis,antarchy:brutalfly,antarchy:emperor_scorpion,antarchy:hercules_beetle,antarchy:kraken,antarchy:toreterror,antarchy:king,antarchy:queen,antarchy:prince,antarchy:princess");
   private static boolean glowVinesUnderLeaves = true;
   private static boolean swingThroughGrassEnabled = true;
   private static boolean boatsClimbWaterSteps = true;
   private static double boatWaterStepMaxHeight = 1.0D;
   private static boolean fabricKeybindingConflictFixEnabled = true;
   private static boolean experimentalSettingsPopupDisabled = true;
   private static boolean unlockAllArchives = true;
   private static boolean sizeChangingRaysEnabled = true;
   private static double sizeRayMinScale = 0.1D;
   private static double sizeRayMaxScale = 10.0D;
   private static double sizeRayDeltaPerHit = 0.25D;
   private static double temporalTunerMinRate = 0.1D;
   private static double temporalTunerMaxRate = 3.0D;
   private static double shrinkingPotionDelta = 0.3D;
   private static double growthPotionDelta = 0.5D;
   private static double antDanceRadius = 5.0D;
   private static double brownAntHealth = 5.0D;
   private static double redAntHealth = 5.0D;
   private static double rainbowAntHealth = 5.0D;
   private static double termiteHealth = 5.0D;
   private static double waspHealth = 16.0D;
   private static double waspAttackDamage = 4.0D;
   private static double waspMovementSpeed = 0.39D;
   private static double bomberHealth = 15.0D;
   private static double bomberAttackDamage = 4.0D;
   private static double bomberExplosionDamage = 8.0D;
   private static double bomberExplosionRadius = 4.0D;
   private static double redAntAttackDamage = 3.0D;
   private static double ultimateSwordAttackDamage = 34.0D;
   private static double ultimatePickaxeAttackDamage = 24.0D;
   private static double ultimateAxeAttackDamage = 42.0D;
   private static double ultimateShovelAttackDamage = 26.0D;
   private static double ultimateHoeAttackDamage = 8.0D;
   private static double ultimateBowAttackDamage = 18.0D;
   private static double ultimateBowPlayerHeal = 8.0D;
   private static double ultimateBowDrawSpeedMultiplier = 2.5D;
   private static boolean ultimateBowComesEnchantedWithFlame = true;
   private static double ultimateCrossbowAttackDamage = 8.0D;
   private static double ultimateCrossbowChargeSpeedMultiplier = 0.25D;
   private static double ultimateMaceDamageMultiplier = 1.5D;
   private static double battleAxeAttackDamage = 50.0D;
   private static double bigBerthaAttackDamage = 62.0D;
   private static double bigBerthaReachBonus = 3.0D;
   private static double bigBerthaAttackSpeed = -3.0D;
   private static double attitudeAdjusterBaseDamage = 61.0D;
   private static boolean attitudeAdjusterBreaksBlocks = true;
   private static double krakensGraspAttackDamage = 40.0D;
   private static double krakensGraspAttackSpeed = -2.9D;
   private static double krakensGraspThrownDamage = 45.0D;
   private static double krakensGraspLightningDamage = 6.0D;
   private static boolean krakensGraspInnateLoyalty = true;
   private static int krakensGraspInnateLoyaltyLevel = 3;
   private static int krakensGraspTentacleDurationTicks = 100;
   private static double krakensGraspTentacleRadius = 3.0D;
   private static int krakensGraspTentacleSlownessAmplifier = 8;
   private static int krakensGraspTentacleSlownessRefreshTicks = 5;
   private static double scorpionWhipBaseDamage = 10.0D;
   private static double scorpionWhipReachBonus = 5.0D;
   private static int scorpionWhipPoisonDurationTicks = 100;
   private static double scorpionWhipTetherMaxRange = 10.0D;
   private static double scorpionWhipSnapBonusDamage = 6.0D;
   private static double scorpionWhipPullStrength = 0.75D;
   private static double scorpionWhipHeavyPullMultiplier = 0.25D;
   private static double scorpionWhipSelfPullMultiplier = 0.45D;
   private static int bloodCrystalKatanaAttackDamage = 7;
   private static double bloodCrystalKatanaLaunchStrength = 1.1D;
   private static int bloodCrystalKatanaTrailDurationTicks = 12;
   private static double bloodCrystalKatanaReachBonus = 4.0D;
   private static int bloodCrystalKatanaInvulnTicks = 8;
   private static int bloodCrystalKatanaDashCooldownTicks = 4;
   private static double bigBerthaBasiliskCooldownSeconds = 7.0D;
   private static double bigBerthaLucidInvertedDurationSeconds = 3.0D;
   private static double bigBerthaLucidInvertedDamageBonusPercent = 25.0D;
   private static double bigBerthaNoneModeDamageBonusPercent = 15.0D;
   private static double bigBerthaNightmareDamageBonusPercent = 30.0D;
   private static double potentNyxiteInvertedDurationSeconds = 60.0D;
   private static boolean dimensionalTearsSpawnNaturally = true;
   private static int dimensionalTearLifetimeTicks = 24000;
   private static int dimensionalTearInvertedDurationTicks = 2400;
   private static int dimensionalTearEmergenceMinIntervalTicks = 400;
   private static int dimensionalTearEmergenceMaxIntervalTicks = 1200;
   private static float dimensionalTearLucidEventChance = 0.65F;
   private static int ultimateToolEnchantability = 25;
   private static int ultimateArmorEnchantability = 10;
   private static int ultimateBowEnchantability = 20;
   private static int ultimateCrossbowEnchantability = 20;
   private static int ultimateMaceEnchantability = 20;
   private static boolean ultimateToolsThreeByThreeEnabled = true;
   private static boolean ultimateToolsVeinMiningEnabled = true;
   private static int ultimateToolsVeinMiningMaxBlocks = 64;
   private static int ultimateToolsTreeFellingMaxLogs = 128;
   private static boolean ultimateArmorComesEnchanted = true;
   private static int ultimateHelmetArmorValue = 6;
   private static int ultimateChestplateArmorValue = 11;
   private static int ultimateLeggingsArmorValue = 9;
   private static int ultimateBootsArmorValue = 6;
   private static double ultimateHelmetArmorToughness = 4.5D;
   private static double ultimateChestplateArmorToughness = 4.5D;
   private static double ultimateLeggingsArmorToughness = 4.5D;
   private static double ultimateBootsArmorToughness = 4.5D;
   private static ResourceKey<Level> brownAntDestinationDimension = dimensionKey("groidcinematics:antarchy_elythia");
   private static ResourceKey<Level> redAntDestinationDimension = dimensionKey("groidcinematics:antarchy_thoraxis");
   private static ResourceKey<Level> termiteDestinationDimension = dimensionKey("groidcinematics:antarchy_cavaryn");
   private static ResourceKey<Level> rainbowAntNonInfinityFallbackDimension = dimensionKey("groidcinematics:antarchy_elythia");
   private static double krakenHealth = 1800.0D;
   private static double krakenAttackDamage = 45.0D;
   private static double octopusBombHealth = 100.0D;
   private static double octopusBombAttackDamage = 16.0D;
   private static double brutalflyHealth = 500.0D;
   private static double brutalflySwipeDamage = 15.0D;
   private static double brutalflySpitDamage = 5.0D;
   private static double mantisHealth = 50.0D;
   private static double mantisAttackDamage = 9.0D;
   private static double mantisMovementSpeed = 0.42D;
   private static double mantisFlyingSpeed = 0.77D;
   private static boolean mantisIgnoreLightLevel = false;
   private static double alphaMantisHealth = 420.0D;
   private static double alphaMantisAttackDamage = 18.0D;
   private static double alphaMantisMovementSpeed = 0.546D;
   private static double alphaMantisFlyingSpeed = 0.77D;
   private static int alphaMantisSummonIntervalTicks = 300;
   private static int alphaMantisMaxMinions = 4;
   private static double rollyPollyHealth = 25.0D;
   private static double rollyPollyMovementSpeed = 0.3D;
   private static double rollyPollyRollSpeedMultiplier = 2.2D;
   private static int rollyPollyTameChance = 3;
   private static double rollyPollyBowlingDamage = 3.0D;
   private static double rollyPollyBowlingKnockback = 0.8D;
   private static double rollyPollyArmor = 2.0D;
   private static double rollyPollyRolledArmorBonus = 16.0D;
   private static boolean krakenSquidSpawnEnabled = true;
   private static boolean krakenRitualEnabled = true;
   private static int krakenRitualInkCost = 8;
   private static boolean krakenMassSpawnEnabled = true;
   private static boolean krakenRequireBadOmenToSummon = true;
   private static double squidzookaCooldownSeconds = 1.0D;
   private static double squidzookaLaunchVelocity = 2.1D;
   private static double rpoLauncherCooldownSeconds = 1.0D;
   private static double rpoLauncherLaunchVelocity = 1.8D;
   private static double rpoLauncherExplosionDamage = 34.0D;
   private static double rpoLauncherExplosionRadius = 14.0D;
   private static double anvilCannonCooldownSeconds = 2.5D;
   private static double anvilCannonLaunchVelocity = 2.2D;
   private static double anvilCannonImpactDamage = 30.0D;
   private static double anvilCannonImpactKnockback = 1.5D;
   private static double anvilCannonRecoilStrength = 0.8D;
   private static boolean anvilCannonDegradeOnImpact = true;
   private static double sizeRayCooldownSeconds = 1.0D;
   private static boolean gravityGunEnabled = true;
   private static boolean gravityGunBlocksEnabled = true;
   private static boolean gravityGunEntitiesEnabled = true;
   private static double gravityGunRange = 16.0D;
   private static double gravityGunThrowStrength = 1.8D;
   private static double gravityGunBlastStrength = 1.4D;
   private static double gravityGunCooldownSeconds = 0.35D;
   private static double gravityGunMaxHoldDistance = 10.0D;
   private static double critterCageMaxCapturableWidth = 1.65D;
   private static double critterCageMaxCapturableHeight = 1.65D;
   private static double lucidAttackRange = 9.0D;
   private static double lucidPearlInvertedDurationSeconds = 6.0D;
   private static int corneaEarNightVisionSeconds = 15;
   private static boolean americanizingEnabled = true;
   private static int americanBonusNutrition = 2;
   private static double americanBonusSaturation = 1.0D;
   private static int americanRegenerationDurationTicks = 60;
   private static int americanRegenerationAmplifier = 0;
   private static boolean entitySpecificFireOverlayEnabled = true;
   private static double dreamSandFallingBlockGravityMultiplier = 0.4D;
   private static double giantLilyPadLaunchDistance = 4.0D;
   private static boolean ichorWitherEnabled = true;
   private static int nightmareHelmetArmorValue = 4;
   private static int nightmareChestplateArmorValue = 9;
   private static int nightmareLeggingsArmorValue = 7;
   private static int nightmareBootsArmorValue = 4;
   private static double nightmareHelmetArmorToughness = 4.0D;
   private static double nightmareChestplateArmorToughness = 4.0D;
   private static double nightmareLeggingsArmorToughness = 4.0D;
   private static double nightmareBootsArmorToughness = 4.0D;
   private static double nightmareHelmetDoubleDamageChance = 0.05D;
   private static double nightmareChestplateDoubleDamageChance = 0.07D;
   private static double nightmareLeggingsDoubleDamageChance = 0.07D;
   private static double nightmareBootsDoubleDamageChance = 0.05D;
   private static double nightmareSwordBaseDamage = 18.0D;
   private static double nightmareSwordScalingFactor = 1.5D;
   private static boolean royalArmorComesEnchanted = true;
   private static int royalArmorProtectionLevel = 10;
   private static int royalArmorEnchantability = 30;
   private static int royalArmorDurabilityMultiplier = 93;
   private static int royalGuardianHelmetArmorValue = 5;
   private static int royalGuardianChestplateArmorValue = 10;
   private static int royalGuardianLeggingsArmorValue = 8;
   private static int royalGuardianBootsArmorValue = 5;
   private static double royalGuardianArmorToughness = 4.0D;
   private static double royalGuardianArmorKnockbackResistance = 0.15D;
   private static double royalGuardianHelmetJudgmentBonus = 0.06D;
   private static double royalGuardianChestplateJudgmentBonus = 0.08D;
   private static double royalGuardianLeggingsJudgmentBonus = 0.07D;
   private static double royalGuardianBootsJudgmentBonus = 0.05D;
   private static int royalGuardianJudgmentDurationTicks = 160;
   private static int royalAssailantHelmetArmorValue = 5;
   private static int royalAssailantChestplateArmorValue = 10;
   private static int royalAssailantLeggingsArmorValue = 8;
   private static int royalAssailantBootsArmorValue = 5;
   private static double royalAssailantArmorToughness = 3.0D;
   private static double royalAssailantArmorKnockbackResistance = 0.15D;
   private static double royalAssailantHelmetDoubleDamageChance = 0.06D;
   private static double royalAssailantChestplateDoubleDamageChance = 0.08D;
   private static double royalAssailantLeggingsDoubleDamageChance = 0.07D;
   private static double royalAssailantBootsDoubleDamageChance = 0.05D;
   private static double royalGuardianSwordAttackDamage = 111.0D;
   private static double giantFryingPanAttackDamage = 50.0D;
   private static int giantFryingPanCookTimeTicks = 200;
   private static double royalGuardianSwordAttackSpeed = -2.5D;
   private static int royalGuardianSwordElementalCooldownTicks = 120;
   private static double royalGuardianSwordFirePrimaryDamage = 22.0D;
   private static double royalGuardianSwordFireSplashDamage = 14.0D;
   private static double royalGuardianSwordFrostSpikeDamage = 9.0D;
   private static double royalGuardianSwordStormPrimaryDamage = 16.0D;
   private static double royalGuardianSwordStormJumpDamage = 14.0D;
   private static int royalGuardianSwordStormMaxJumps = 4;
   private static double royalGuardianSwordStormJumpRange = 9.0D;
   private static double royalAssailantBattleAxeAttackDamage = 151.0D;
   private static double royalAssailantBattleAxeAttackSpeed = -2.9D;
   private static double royalWeaponAttackReachBonus = 3.2D;
   private static double royalWeaponAttackKnockbackBonus = 1.0D;
   private static int royalWeaponDurability = 4608;
   private static int royalWeaponEnchantability = 30;
   private static int royalGuardianShieldDurability = 1008;
   private static double royalGuardianMusterRange = 16.0D;
   private static int royalGuardianMusterDurationTicks = 1200;
   private static int royalGuardianMusterCooldownTicks = 500;
   private static int royalGuardianMusterMobCap = 3;
   private static double royalGuardianMusterDamageReduction = 0.4D;
   private static double royalGuardianMusterAttackBonus = 0.5D;
   private static double royalGuardianMusterSpeedBonus = 0.25D;
   private static double royalGuardianMusterPassiveDamageFloor = 3.0D;
   private static double royalGuardianBoundaryRadius = 9.0D;
   private static int royalGuardianBoundaryDurationTicks = 120;
   private static int royalGuardianBoundaryCooldownTicks = 700;
   private static int royalGuardianBoundaryStrengthAmplifier = 1;
   private static int royalGuardianBoundaryArrestTicks = 20;
   private static int royalGuardianBoundaryDropTicks = 8;
   private static int royalGuardianBoundaryProjectileCap = 64;
   private static double royalBoltDamage = 6.0D;
   private static int royalEggHatchChance = 3;
   private static double princeHealth = 360.0D;
   private static double princeAttackDamage = 14.0D;
   private static double princeMovementSpeed = 0.28D;
   private static double princeFlyingSpeed = 0.9D;
   private static double princeArmor = 10.0D;
   private static double princeKnockbackResistance = 0.6D;
   private static double princeFollowRange = 48.0D;
   private static double princessHealth = 330.0D;
   private static double princessAttackDamage = 10.0D;
   private static double princessMovementSpeed = 0.28D;
   private static double princessFlyingSpeed = 0.95D;
   private static double princessArmor = 8.0D;
   private static double princessKnockbackResistance = 0.5D;
   private static double princessFollowRange = 48.0D;
   private static double kingHealth = 3400.0D;
   private static double queenHealth = 4300.0D;
   private static double kingAttackDamage = 50.0D;
   private static double queenAttackDamage = 45.0D;
   private static double royalBossSoundVolume = 4.5D;
   private static double queenBlackHoleRadius = 14.0D;
   private static int queenBlackHoleActiveTicks = 120;
   private static double queenBlackHolePullStrength = 0.16D;
   private static int queenBlackHoleBlockSuctionCap = 160;
   private static double axeBlackHoleRadius = 28.0D;
   private static int axeBlackHoleActiveTicks = 120;
   private static double axeBlackHolePullStrength = 0.16D;
   private static int axeBlackHoleBlockSuctionCap = 160;
   private static double kingFireballDamage = 48.0D;
   private static double kingFireballRadius = 4.5D;
   private static int kingFireballCooldownTicks = 150;
   private static double kingIceballDamage = 18.0D;
   private static double kingIceballRadius = 5.0D;
   private static int kingIceballCooldownTicks = 190;
   private static double kingIceSpikeDamage = 24.0D;
   private static int kingIceSpikeCooldownTicks = 240;
   private static int kingElementalTerrainCap = 256;
   private static double royalBossArmor = 20.0D;
   private static double kingArmor = 30.0D;
   private static double royalBossFollowRange = 128.0D;
   private static double royalBossMovementSpeed = 0.22D;
   private static double royalBossKnockbackResistance = 1.0D;
   private static double royalBossStepHeight = 3.0D;
   private static double royalBossMaxSingleHitDamage = 250.0D;
   private static double royalBossHitOverflowRate = 0.25D;
   private static double royalBossBiteReach = 12.0D;
   private static double royalBossBiteDamageMultiplier = 1.6D;
   private static int royalBossBiteCooldownTicks = 45;
   private static boolean royalBossMultiplayerScalingEnabled = true;
   private static int royalBossScalingMaxPlayers = 4;
   private static double royalBossHealthPerAdditionalPlayer = 0.35D;
   private static double royalBossDamagePerAdditionalPlayer = 0.1D;
   private static double royalBoundaryRadius = 192.0D;
   private static double royalBoundaryWarningRadius = 160.0D;
   private static int royalBoundaryGraceTicks = 60;
   private static boolean basiliskPetrifyingGazeEnabled = true;
   private static int basiliskSpawnMaxLightLevel = 5;
   private static double basiliskHealth = 320.0D;
   private static double basiliskAttackDamage = 36.0D;
   private static double basiliskMovementSpeed = 0.18D;
   private static double basiliskArmor = 6.0D;
   private static double basiliskKnockbackResistance = 0.5D;
   private static double basiliskFollowRange = 28.0D;
   private static int basiliskXpReward = 50;
   private static int basiliskAttackAnimTicks = 18;
   private static int basiliskAttackDamageTick = 9;
   private static int basiliskHissCooldownTicks = 240;     // GROID: was 600; the gaze is now telegraphed (basilisk_glare) and part of the fight
   private static double basiliskAttackReach = 3.0D;
   private static double basiliskGazeRange = 12.0D;
   private static double basiliskGazeDotThreshold = 0.64D;
   private static double basiliskGazeFacingThreshold = 0.45D;
   private static int basiliskHissChargeTicks = 30;
   private static int basiliskPlayerParalyzeTicks = 50;
   private static int basiliskPreyPetrifyCooldownTicks = 500;
   private static double basiliskPreyPetrifyRange = 8.0D;
   private static int basiliskPreyPetrifyTicks = 200;
   private static boolean diamondMinecartEnabled = true;
   private static boolean diamondMinecartPlacesRails = true;
   private static double diamondMinecartCruiseSpeed = 0.0D;
   private static double diamondMinecartMaxSpeed = 0.55D;
   private static double diamondMinecartAcceleration = 0.02D;
   private static double diamondMinecartDeceleration = 0.05D;
   private static double diamondMinecartCoastDeceleration = 0.02D;
   private static boolean diamondMinecartMobDamageEnabled = false;
   private static double diamondMinecartMaxMobDamage = 4.0D;
   private static double hoverboardMaxSpeed = 6.0D;
   private static double hoverboardAcceleration = 0.05D;
   private static boolean dreadHallucinationSoundsEnabled = true;
   private static double dreadHallucinationSoundMinInterval = 3.0D;
   private static double dreadHallucinationSoundMaxInterval = 10.0D;
   private static boolean dreadHallucinationMobsEnabled = true;
   private static double dreadHallucinationMobMinInterval = 6.0D;
   private static double dreadHallucinationMobMaxInterval = 16.0D;
   private static double brownAntMovementSpeed = 0.28D;
   private static double redAntMovementSpeed = 0.3D;
   private static double rainbowAntMovementSpeed = 0.28D;
   private static double termiteMovementSpeed = 0.28D;
   private static double brownAntAttackDamage = 1.0D;
   private static double rainbowAntAttackDamage = 1.0D;
   private static double termiteAttackDamage = 1.0D;
   private static double flyingSquirrelHealth = 10.0D;
   private static double flyingSquirrelMovementSpeed = 0.35D;
   private static double caterpillarHealth = 6.0D;
   private static double caterpillarMovementSpeed = 0.24D;
   private static double caterpillarPupationTimeSeconds = 600.0D;
   private static double butterflyHealth = 6.0D;
   private static double butterflyMovementSpeed = 0.3D;
   private static double butterflyFlyingSpeed = 0.55D;
   private static double reverieHealth = 20.0D;
   private static double reverieInterestRadius = 16.0D;
   private static double reverieAbandonPlayerDistance = 24.0D;
   private static int reverieNoticeDurationTicks = 20;
   private static int reverieInterestDurationTicks = 360;
   private static int reverieRebindCooldownTicks = 100;
   private static int reverieDamageReactionDurationTicks = 60;
   private static double reverieDangerousFallDistance = 4.0D;
   private static double reverieDangerousFallSpeed = 0.18D;
   private static double reverieWarningThreatRadius = 10.0D;
   private static double reverieWarningThreatVerticalRange = 5.0D;
   private static int reverieDuplicationCooldownTicks = 6000;
   private static final double reveriePreferredFollowMinDistance = 2.5D;
   private static final double reveriePreferredFollowMaxDistance = 2.5D;
   private static final double reverieCatchUpDistance = 12.0D;
   private static final int reverieWarningApproachTicks = 8;
   private static final int reverieWarningHoverTicks = 6;
   private static final int reverieWarningReturnTicks = 8;
   private static final int reverieWarningPlayerHoverTicks = 10;
   private static final double reverieAmbientTargetMinRadius = 1.2D;
   private static final double reverieAmbientTargetMaxRadius = 4.4D;
   private static final double reverieAmbientTargetVerticalRange = 1.8D;
   private static final int reverieAmbientTargetMaxAgeTicks = 40;
   private static final int reverieAmbientPulseIntervalMinTicks = 12;
   private static final int reverieAmbientPulseIntervalMaxTicks = 19;
   private static double emperorScorpionHealth = 420.0D;
   private static double emperorScorpionAttackDamage = 28.0D;
   private static double emperorScorpionMovementSpeed = 0.384D;
   private static double emperorScorpionArmor = 22.0D;
   private static double emperorScorpionKnockbackResistance = 0.8D;
   private static double emperorScorpionFollowRange = 80.0D;
   private static int emperorScorpionXpReward = 25;
   private static int emperorScorpionClawAnimTicks = 23;
   private static int emperorScorpionClawHitTick = 6;
   private static int emperorScorpionClawCooldownTicks = 28;
   private static int emperorScorpionStingAnimTicks = 25;
   private static int emperorScorpionStingHitTick = 9;
   private static int emperorScorpionStingCooldownTicks = 60;
   private static int emperorScorpionPoisonTicks = 300;
   private static int emperorScorpionWeaknessTicks = 120;
   private static int emperorScorpionSummonIntervalTicks = 140;
   private static int emperorScorpionMaxSummonedScorpions = 4;
   private static int emperorScorpionMaxNearbyScorpions = 4;
   private static int emperorScorpionHardenCooldownTicks = 1200;
   private static double emperorScorpionDamageRange = 25.0D;
   private static int emperorScorpionMinDespawnTicks = 6000;
   private static double scorpionHealth = 30.0D;
   private static double scorpionAttackDamage = 5.0D;
   private static double scorpionMovementSpeed = 0.29D;
   private static double scorpionArmor = 2.0D;
   private static double scorpionKnockbackResistance = 0.2D;
   private static double bedBugHealth = 18.0D;
   private static double bedBugAttackDamage = 4.0D;
   private static double bedBugMovementSpeed = 0.24D;
   private static double bedBugArmor = 2.0D;
   private static double springbugHealth = 100.0D;
   private static double springbugPounceDamage = 12.0D;
   private static double springbugCamouflageAlpha = 0.18D;
   private static double brutalflyArmor = 10.0D;
   private static double brutalflyArmorToughness = 5.0D;
   private static double brutalflyKnockbackResistance = 0.7D;
   private static double brutalflyMovementSpeed = 0.34D;
   private static double brutalflyFlyingSpeed = 0.55D;
   private static double stratosharkHealth = 40.0D;
   private static double stratosharkAttackDamage = 5.0D;
   private static double stratosharkMovementSpeed = 0.34D;
   private static double stratosharkFlyingSpeed = 0.5D;
   private static double stratosharkKnockbackResistance = 0.2D;
   private static double krakenMovementSpeed = 0.24D;
   private static double krakenFlyingSpeed = 0.24D;
   private static double krakenKnockbackResistance = 0.8D;
   private static double krakenArmor = 8.0D;
   private static double krakenBossBarRange = 40.0D;
   private static double krakenFollowRange = 96.0D;
   private static double krakenDamageRange = 35.0D;
   private static double herculesBeetleDamageRange = 25.0D;
   private static double toreterrorDamageRange = 25.0D;
   private static double brutalflyDamageRange = 25.0D;
   private static double alphaMantisDamageRange = 48.0D;
   private static float krakenLightningDamagePhaseOne = 6.0F;
   private static double lucidHealth = 70.0D;
   private static double lucidAttackDamage = 4.0D;
   private static double lucidMovementSpeed = 0.22D;
   private static double lucidFlyingSpeed = 0.35D;
   private static double lucidKnockbackResistance = 0.5D;
   private static double vortexHealth = 70.0D;
   private static double vortexAttackDamage = 4.0D;
   private static double vortexMovementSpeed = 0.22D;
   private static double vortexFlyingSpeed = 0.35D;
   private static int vortexMaxActiveVortexes = 3;
   private static int windVortexDurationTicks = 240;
   private static double windVortexPullStrength = 0.32D;
   private static double windVortexLaunchStrength = 1.0D;
   private static boolean eyeOfTheStormEnabled = true;
   private static int eyeOfTheStormUpdraftCooldownTicks = 40;
   private static double eyeOfTheStormUpdraftLaunchStrength = 1.15D;
   private static double eyeOfTheStormUpdraftHeight = 4.0D;
   private static double eyeOfTheStormUpdraftRadius = 1.3D;
   private static int eyeOfTheStormUpdraftDurationTicks = 32;
   private static int eyeOfTheStormSurgeCooldownTicks = 70;
   private static double eyeOfTheStormSurgeRange = 16.0D;
   private static int eyeOfTheStormSurgeDurationTicks = 300;
   private static double eyeOfTheStormSurgeRadius = 4.0D;
   private static double eyeOfTheStormSurgeHeight = 6.0D;
   private static double eyeOfTheStormSurgePullStrength = 0.85D;
   private static double eyeOfTheStormSurgeReturnStrength = 1.4D;
   private static float eyeOfTheStormSurgeDamage = 5.0F;
   private static double vortexLensMinRadius = 1.5D;
   private static double vortexLensMaxRadius = 10.0D;
   private static double vortexLensMinHeight = 3.0D;
   private static double vortexLensMaxHeight = 20.0D;
   private static double vortexLensPullStrength = 0.65D;
   private static double vortexLensPushStrength = 0.65D;
   private static double vortexLensLaunchStrength = 1.4D;
   private static double missileSquidHealth = 60.0D;
   private static double missileSquidAttackDamage = 9.0D;
   private static double missileSquidMovementSpeed = 0.84D;
   private static double missileSquidFlyingSpeed = 0.84D;
   private static double missileSquidKnockbackResistance = 0.15D;
   private static double molewormHealth = 8.0D;
   private static double molewormAttackDamage = 1.0D;
   private static double molewormMovementSpeed = 0.25D;
   private static double flytrapHealth = 160.0D;
   private static double flytrapAttackDamage = 10.0D;
   private static double flytrapGrabDamage = 15.0D;
   private static int flytrapSweepHitCooldownTicks = 10;
   private static double molevoreHealth = 140.0D;
   private static double molevoreAttackDamage = 10.0D;
   private static int molevoreSpinTicks = 12;
   private static int molevoreCooldownTicks = 60;
   private static double molevoreChargeSpeed = 1.15D;
   private static double molevoreBreakRange = 1.8D;
   private static double molevoreBreakVerticalRange = 2.2D;
   private static double molevoreBreakHalfWidth = 1.1D;
   private static double nightmareHealth = 380.0D;
   private static double nightmareAttackDamage = 16.0D;
   private static double nightmareMovementSpeed = 0.28D;
   private static int nightmareDreadTicks = 160;
   private static int nightmareWeaknessTicks = 100;
   private static double battleAxeAttackSpeed = -3.1D;
   private static double basiliskDaggerAttackDamage = 6.0D;
   private static double basiliskDaggerAttackSpeed = -1.8D;
   private static int basiliskDaggerPoisonDurationTicks = 200;
   private static int basiliskDaggerPoisonAmplifier = 2;
   private static double ultimateSwordAttackSpeed = -2.4D;
   private static double ultimatePickaxeAttackSpeed = -2.8D;
   private static double ultimateAxeAttackSpeed = -3.0D;
   private static double ultimateShovelAttackSpeed = -3.0D;
   private static double ultimateHoeAttackSpeed = 0.0D;
   private static double ultimateMaceAttackSpeed = -3.4D;
   private static double nightmareSwordAttackSpeed = -2.4D;
   private static int bigBerthaBasiliskParalyzeDurationTicks = 80;
   private static int bigBerthaKrakenSlowTicks = 80;
   private static double ductTapeRepairPercentPerUse = 0.25D;
   private static double ultimateArmorKnockbackResistance = 0.15D;
   private static double nightmareArmorKnockbackResistance = 0.1D;
   private static double primordialArmorKnockbackPerPiece = 0.5D;
   private static double mogglesVisionRadius = 20.0D;
   private static int fallenKingCrownArmorValue = 2;
   private static double fallenKingCrownArmorToughness = 0.0D;
   private static boolean permanentPortalsEnabled = true;
   private static boolean permanentPortalsFlintAndSteelEnabled = false;
   private static boolean elythiaPortalEnabled = true;
   private static boolean thoraxisPortalEnabled = true;
   private static boolean cavarynPortalEnabled = true;
   private static boolean portalGunCanFireThroughGlass = false;
   private static boolean portalGunCanFireThroughLiquid = false;
   private static boolean portalGunCanPortalsResizeWhenCreated = true;
   private static boolean portalGunCanPortalProjectilesChunkload = true;
   private static boolean portalGunSeeThroughPortals = true;
   private static boolean portalGunFancyPortals = true;
   private static int portalGunMaxShootDistance = 10000;
   private static double portalGunMinFloorExitSpeed = 0.6D;
   private static int portalGunMaxLiveViews = 8;
   private static double portalGunMaxExitSpeed = 0.0D;
   private static boolean portalGunMoonPullsBlocks = true;
   private static int portalGunMoonPortalSeconds = 10;
   private static int portalGunMoonBlockCap = 500;
   private static boolean elythiaFireflyParticlesEnabled = true;
   private static int bloodCrystalArmorShieldRechargeTicks = 600;
   private static int bloodCrystalAppleShieldCount = 2;
   private static int bloodCrystalAppleDurationTicks = 2400;
   private static int bloodCrystalAppleShieldRechargeTicks = 600;
   private static int bloodCrystalHardMaxShields = 10;
   private static int bloodCrystalHelmetDefense = 3;
   private static int bloodCrystalChestplateDefense = 7;
   private static int bloodCrystalLeggingsDefense = 6;
   private static int bloodCrystalBootsDefense = 3;
   private static double bloodCrystalArmorToughness = 2.0D;
   private static int bloodCrystalHelmetDurability = 92;
   private static int bloodCrystalChestplateDurability = 134;
   private static int bloodCrystalLeggingsDurability = 126;
   private static int bloodCrystalBootsDurability = 109;
   private static double toreterrorHealth = 450.0D;
   private static double toreterrorJumpAttackDamage = 14.0D;
   private static double toreterrorJumpAttackKnockback = 2.5D;
   private static double toreterrorSpinDamage = 6.0D;
   private static double toreterrorSpinKnockback = 0.9D;
   private static double toreterrorProjectileDamageMultiplier = 0.5D;
   private static double glimmerToreterrorHealthMultiplier = 1.75D;
   private static double glimmerToreterrorDamageMultiplier = 1.35D;
   private static double glimmerToreterrorCooldownMultiplier = 0.65D;
   private static double glimmerBrutalflyHealthMultiplier = 1.75D;
   private static double glimmerBrutalflyDamageMultiplier = 1.35D;
   private static double glimmerBrutalflyCooldownMultiplier = 0.65D;
   private static double glimmerKrakenHealthMultiplier = 1.75D;
   private static double glimmerKrakenDamageMultiplier = 1.35D;
   private static double glimmerKrakenCooldownMultiplier = 0.65D;
   private static double glimmerKingHealthMultiplier = 1.75D;
   private static double glimmerKingDamageMultiplier = 1.35D;
   private static double glimmerKingCooldownMultiplier = 0.65D;
   private static double glimmerQueenHealthMultiplier = 1.75D;
   private static double glimmerQueenDamageMultiplier = 1.35D;
   private static double glimmerQueenCooldownMultiplier = 0.65D;
   private static double glimmerAlphaMantisHealthMultiplier = 1.75D;
   private static double glimmerAlphaMantisDamageMultiplier = 1.35D;
   private static double glimmerAlphaMantisCooldownMultiplier = 0.65D;
   private static double glimmerEmperorScorpionHealthMultiplier = 1.75D;
   private static double glimmerEmperorScorpionDamageMultiplier = 1.35D;
   private static double glimmerEmperorScorpionCooldownMultiplier = 0.65D;
   private static double glimmerHerculesBeetleHealthMultiplier = 1.75D;
   private static double glimmerHerculesBeetleDamageMultiplier = 1.35D;
   private static double glimmerHerculesBeetleCooldownMultiplier = 0.65D;
   private static double waterBombDamage = 6.0D;
   private static int waterBombLifetimeTicks = 120;
   private static double waterBombGravity = 0.12D;
   private static double waterBombKnockback = 1.2D;
   private static double crawlingBlightHealth = 15.0D;
   private static double crawlingBlightAttackDamage = 6.0D;
   private static double skulkingFrightHealth = 15.0D;
   private static double skulkingFrightAttackDamage = 6.0D;
   private static double manticoreHealth = 60.0D;
   private static double manticoreAttackDamage = 11.0D;
   private static int manticoreStingPoisonTicks = 100;
   private static int queenManticoreCap = 15;
   private static int queenManticoreSummonCooldownTicks = 800;
   private static int queenManticoreSummonCount = 2;
   private static double queenManticoreSummonRange = 24.0D;
   private static double queenBeamDamage = 45.0D;
   private static double queenBeamRange = 100.0D;
   private static double queenBeamMinimumRange = 22.0D;
   private static int queenBeamDurationTicks = 30;
   private static int queenBeamWindupTicks = 20;
   private static int queenBeamTravelTicks = 12;
   private static int queenBeamCooldownTicks = 90;
   private static double queenBeamTracking = 0.1D;
   private static double queenBeamTerrainRadius = 5.0D;
   private static int queenBeamTerrainCap = 192;
   private static int queenBeamPhaseOneCap = 1;
   private static int queenBeamPhaseTwoCap = 2;
   private static int queenBeamPhaseThreeCap = 3;
   private static double queenBeamPhaseThreeMaxVolleyChance = 0.2D;
   private static double kingBeamDamage = 50.0D;
   private static double kingBeamRange = 100.0D;
   private static double kingBeamMinimumRange = 32.0D;
   private static int kingBeamDurationTicks = 30;
   private static int kingBeamWindupTicks = 20;
   private static int kingBeamTravelTicks = 12;
   private static int kingBeamCooldownTicks = 90;
   private static double kingBeamTracking = 0.1D;
   private static double kingBeamTerrainRadius = 5.0D;
   private static int kingBeamTerrainCap = 192;
   private static int royalDecreeCooldownTicks = 700;
   private static int kingRoyalMusterCooldownTicks = 500;
   private static int kingRoyalMusterWindupTicks = 30;
   private static int kingRoyalMusterDurationTicks = 600;
   private static double kingRoyalMusterRadius = 32.0D;
   private static int kingRoyalMusterCap = 12;
   private static double jerryInfantHealth = 20.0D;
   private static double jerryInfantAttackDamage = 2.0D;
   private static double jerryMatureHealth = 40.0D;
   private static double jerryMatureAttackDamage = 3.5D;
   private static double jerryAlphaHealth = 60.0D;
   private static double jerryAlphaAttackDamage = 6.0D;
   private static double jerryGammaHealth = 60.0D;
   private static double jerryGammaAttackDamage = 7.0D;
   private static double cheepHealth = 8.0D;
   private static double cheepAttackDamage = 3.0D;
   private static double dorrieHealth = 60.0D;
   private static double herculesBeetleHealth = 650.0D;
   private static double herculesBeetleAttackDamage = 30.0D;
   private static double herculesBeetleChargeDamage = 40.0D;
   private static double ouranwoodDeerHealth = 20.0D;
   private static double glimmerHealth = 20.0D;
   private static double lucidArmorToughness = 2.0D;
   private static double flytrapArmorToughness = 3.0D;
   private static double basiliskArmorToughness = 5.0D;
   private static double nightmareMobArmorToughness = 5.0D;
   private static double alphaMantisArmorToughness = 4.0D;
   private static double herculesBeetleArmorToughness = 4.0D;
   private static double krakenArmorToughness = 6.0D;
   private static double nightmareMobArmor = 10.0D;
   private static double bossMagicPerHitCapFraction = 0.12D;
   private static int bossMagicWindowTicks = 20;
   private static double bossMagicWindowCapFraction = 0.2D;
   private static double bossMagicWardReductionFraction = 0.5D;
   private static int bossMagicWardDurationTicks = 60;
   private static int bossMagicWardTriggerBreaches = 2;
   private static List<String> magicBurstDamageNamespaces = new ArrayList(List.of("irons_spellbooks"));
   private static double hushweedSporeLifetimeSeconds = 5.0D;
   private static int throwbackWildZoneMinRadius = 48;
   private static int throwbackWildZoneMaxRadius = 72;
   private static double throwbackWildZoneChance = 0.25D;
   private static boolean throwbackZonesEnabled = true;
   private static int throwbackTorchRadius = 24;
   private static boolean elythiaGrassWindEnabled = true;
   private static boolean elythiaWindSoundsEnabled = true;
   private static boolean elythiaWindLinesEnabled = true;
   private static int primordialGrassDrawDistance = 96;
   private static boolean primordialGrassDynamic = true;
   private static int primordialGrassQuality = 1;
   private static Runnable primordialGrassSaver = () -> {
   };
   private static boolean throwbackNoAttackCooldown = true;
   private static boolean throwbackClassicHurtSound = true;
   private static boolean throwbackClassicFood = true;
   private static boolean throwbackClassicMusic = true;
   private static boolean throwbackDenseFog = true;
   private static boolean throwbackDreamHaze = true;
   private static double throwbackDreamStrength = 1.0D;
   private static boolean throwbackAfterimages = true;
   private static boolean elythiaEvents = true;
   private static boolean elythiaRainGrowth = true;
   private static boolean thoraxisEvents = true;
   private static boolean elythiaFogEnabled = true;
   private static boolean elythiaGroundMistEnabled = true;
   private static boolean elythiaSoftCloudsEnabled = true;
   private static boolean elythiaEchoes = true;
   private static boolean elythiaClearWater = true;
   private static boolean elythiaPurpleRain = true;
   private static boolean elythiaDreamShadowsEnabled = true;
   private static double elythiaDreamShadowsStrength = 1.0D;
   private static boolean elythiaAlreadyDreaming = true;

   private AntarchySettings() {
   }

   private static ResourceKey<Level> dimensionKey(String id) {
      return ResourceKey.create(Registries.DIMENSION, new ResourceLocation(id));
   }

   public static boolean disableInfinityBookPortalCreation() {
      return disableInfinityBookPortalCreation;
   }

   public static boolean easterBunnyEnabled() {
      return easterBunnyEnabled;
   }

   public static int easterBunnyNaturalSpawnChancePercent() {
      return easterBunnyNaturalSpawnChancePercent;
   }

   public static boolean brownAntDescent() {
      return brownAntDescent;
   }

   public static boolean redAntFlip() {
      return redAntFlip;
   }

   public static boolean termiteBurrow() {
      return termiteBurrow;
   }

   public static boolean rainbowAntPrism() {
      return rainbowAntPrism;
   }

   public static boolean rainbowAntsLeadToInfinityDimensions() {
      return rainbowAntsLeadToInfinityDimensions;
   }

   public static double rainbowAntInfinityEasterEggChance() {
      return rainbowAntInfinityEasterEggChance;
   }

   public static boolean brownAntRightClickDimension() {
      return brownAntRightClickDimension;
   }

   public static boolean redAntRightClickDimension() {
      return redAntRightClickDimension;
   }

   public static boolean rainbowAntRightClickDimension() {
      return rainbowAntRightClickDimension;
   }

   public static boolean termiteRightClickDimension() {
      return termiteRightClickDimension;
   }

   public static boolean brownAntRequiresReagent() {
      return brownAntRequiresReagent;
   }

   public static boolean redAntRequiresReagent() {
      return redAntRequiresReagent;
   }

   public static boolean rainbowAntRequiresReagent() {
      return rainbowAntRequiresReagent;
   }

   public static boolean termiteRequiresReagent() {
      return termiteRequiresReagent;
   }

   public static boolean termitesFearBlockLight() {
      return termitesFearBlockLight;
   }

   public static boolean antsStealFromChests() {
      return antsStealFromChests;
   }

   public static boolean duplicatorTreeEnabled() {
      return duplicatorTreeEnabled;
   }

   public static boolean fossilsEnabled() {
      return fossilsEnabled;
   }

   public static String fossilEntityBlacklist() {
      return fossilEntityBlacklist;
   }

   public static List<String> fossilEntityBlacklistEntries() {
      return fossilEntityBlacklistEntries;
   }

   public static boolean glowVinesUnderLeaves() {
      return glowVinesUnderLeaves;
   }

   public static boolean swingThroughGrassEnabled() {
      return swingThroughGrassEnabled;
   }

   public static boolean boatsClimbWaterSteps() {
      return boatsClimbWaterSteps;
   }

   public static double boatWaterStepMaxHeight() {
      return boatWaterStepMaxHeight;
   }

   public static boolean fabricKeybindingConflictFixEnabled() {
      return fabricKeybindingConflictFixEnabled;
   }

   public static boolean experimentalSettingsPopupDisabled() {
      return experimentalSettingsPopupDisabled;
   }

   public static boolean unlockAllArchives() {
      return unlockAllArchives;
   }

   public static boolean sizeChangingRaysEnabled() {
      return sizeChangingRaysEnabled;
   }

   public static double sizeRayMinScale() {
      return sizeRayMinScale;
   }

   public static double sizeRayMaxScale() {
      return sizeRayMaxScale;
   }

   public static double sizeRayDeltaPerHit() {
      return sizeRayDeltaPerHit;
   }

   public static double temporalTunerMinRate() {
      return temporalTunerMinRate;
   }

   public static double temporalTunerMaxRate() {
      return temporalTunerMaxRate;
   }

   public static double shrinkingPotionDelta() {
      return shrinkingPotionDelta;
   }

   public static double growthPotionDelta() {
      return growthPotionDelta;
   }

   public static double antDanceRadius() {
      return antDanceRadius;
   }

   public static double brownAntHealth() {
      return brownAntHealth;
   }

   public static double redAntHealth() {
      return redAntHealth;
   }

   public static double rainbowAntHealth() {
      return rainbowAntHealth;
   }

   public static double termiteHealth() {
      return termiteHealth;
   }

   public static double redAntAttackDamage() {
      return redAntAttackDamage;
   }

   public static double ultimateSwordAttackDamage() {
      return ultimateSwordAttackDamage;
   }

   public static double ultimatePickaxeAttackDamage() {
      return ultimatePickaxeAttackDamage;
   }

   public static double ultimateAxeAttackDamage() {
      return ultimateAxeAttackDamage;
   }

   public static double ultimateShovelAttackDamage() {
      return ultimateShovelAttackDamage;
   }

   public static double ultimateHoeAttackDamage() {
      return ultimateHoeAttackDamage;
   }

   public static double ultimateBowAttackDamage() {
      return ultimateBowAttackDamage;
   }

   public static double ultimateBowPlayerHeal() {
      return ultimateBowPlayerHeal;
   }

   public static double ultimateBowDrawSpeedMultiplier() {
      return ultimateBowDrawSpeedMultiplier;
   }

   public static boolean ultimateBowComesEnchantedWithFlame() {
      return ultimateBowComesEnchantedWithFlame;
   }

   public static double ultimateCrossbowAttackDamage() {
      return ultimateCrossbowAttackDamage;
   }

   public static double ultimateCrossbowChargeSpeedMultiplier() {
      return ultimateCrossbowChargeSpeedMultiplier;
   }

   public static double ultimateMaceDamageMultiplier() {
      return ultimateMaceDamageMultiplier;
   }

   public static double battleAxeAttackDamage() {
      return battleAxeAttackDamage;
   }

   public static double bigBerthaAttackDamage() {
      return bigBerthaAttackDamage;
   }

   public static double bigBerthaReachBonus() {
      return bigBerthaReachBonus;
   }

   public static double bigBerthaAttackSpeed() {
      return bigBerthaAttackSpeed;
   }

   public static double attitudeAdjusterBaseDamage() {
      return attitudeAdjusterBaseDamage;
   }

   public static boolean attitudeAdjusterBreaksBlocks() {
      return attitudeAdjusterBreaksBlocks;
   }

   public static double bigBerthaBasiliskCooldownSeconds() {
      return bigBerthaBasiliskCooldownSeconds;
   }

   public static double bigBerthaLucidInvertedDurationSeconds() {
      return bigBerthaLucidInvertedDurationSeconds;
   }

   public static double bigBerthaLucidInvertedDamageBonusPercent() {
      return bigBerthaLucidInvertedDamageBonusPercent;
   }

   public static double bigBerthaNoneModeDamageBonusPercent() {
      return bigBerthaNoneModeDamageBonusPercent;
   }

   public static double bigBerthaNightmareDamageBonusPercent() {
      return bigBerthaNightmareDamageBonusPercent;
   }

   public static double krakensGraspLightningDamage() {
      return krakensGraspLightningDamage;
   }

   public static double potentNyxiteInvertedDurationSeconds() {
      return potentNyxiteInvertedDurationSeconds;
   }

   public static boolean dimensionalTearsSpawnNaturally() {
      return dimensionalTearsSpawnNaturally;
   }

   public static int dimensionalTearLifetimeTicks() {
      return dimensionalTearLifetimeTicks;
   }

   public static int dimensionalTearInvertedDurationTicks() {
      return dimensionalTearInvertedDurationTicks;
   }

   public static int dimensionalTearEmergenceMinIntervalTicks() {
      return dimensionalTearEmergenceMinIntervalTicks;
   }

   public static int dimensionalTearEmergenceMaxIntervalTicks() {
      return dimensionalTearEmergenceMaxIntervalTicks;
   }

   public static float dimensionalTearLucidEventChance() {
      return dimensionalTearLucidEventChance;
   }

   public static int ultimateToolEnchantability() {
      return ultimateToolEnchantability;
   }

   public static int ultimateArmorEnchantability() {
      return ultimateArmorEnchantability;
   }

   public static int ultimateBowEnchantability() {
      return ultimateBowEnchantability;
   }

   public static int ultimateCrossbowEnchantability() {
      return ultimateCrossbowEnchantability;
   }

   public static int ultimateMaceEnchantability() {
      return ultimateMaceEnchantability;
   }

   public static boolean ultimateToolsThreeByThreeEnabled() {
      return ultimateToolsThreeByThreeEnabled;
   }

   public static boolean ultimateToolsVeinMiningEnabled() {
      return ultimateToolsVeinMiningEnabled;
   }

   public static int ultimateToolsVeinMiningMaxBlocks() {
      return ultimateToolsVeinMiningMaxBlocks;
   }

   public static int ultimateToolsTreeFellingMaxLogs() {
      return ultimateToolsTreeFellingMaxLogs;
   }

   public static boolean ultimateArmorComesEnchanted() {
      return ultimateArmorComesEnchanted;
   }

   public static int ultimateHelmetArmorValue() {
      return ultimateHelmetArmorValue;
   }

   public static int ultimateChestplateArmorValue() {
      return ultimateChestplateArmorValue;
   }

   public static int ultimateLeggingsArmorValue() {
      return ultimateLeggingsArmorValue;
   }

   public static int ultimateBootsArmorValue() {
      return ultimateBootsArmorValue;
   }

   public static double ultimateHelmetArmorToughness() {
      return ultimateHelmetArmorToughness;
   }

   public static double ultimateChestplateArmorToughness() {
      return ultimateChestplateArmorToughness;
   }

   public static double ultimateLeggingsArmorToughness() {
      return ultimateLeggingsArmorToughness;
   }

   public static double ultimateBootsArmorToughness() {
      return ultimateBootsArmorToughness;
   }

   public static ResourceKey<Level> brownAntDestinationDimension() {
      return brownAntDestinationDimension;
   }

   public static ResourceKey<Level> redAntDestinationDimension() {
      return redAntDestinationDimension;
   }

   public static ResourceKey<Level> termiteDestinationDimension() {
      return termiteDestinationDimension;
   }

   public static ResourceKey<Level> rainbowAntNonInfinityFallbackDimension() {
      return rainbowAntNonInfinityFallbackDimension;
   }

   public static double krakenHealth() {
      return krakenHealth;
   }

   public static double krakenAttackDamage() {
      return krakenAttackDamage;
   }

   public static double krakensGraspAttackDamage() {
      return krakensGraspAttackDamage;
   }

   public static double krakensGraspAttackSpeed() {
      return krakensGraspAttackSpeed;
   }

   public static double krakensGraspThrownDamage() {
      return krakensGraspThrownDamage;
   }

   public static boolean krakensGraspInnateLoyalty() {
      return krakensGraspInnateLoyalty;
   }

   public static int krakensGraspInnateLoyaltyLevel() {
      return krakensGraspInnateLoyaltyLevel;
   }

   public static int krakensGraspTentacleDurationTicks() {
      return krakensGraspTentacleDurationTicks;
   }

   public static double krakensGraspTentacleRadius() {
      return krakensGraspTentacleRadius;
   }

   public static int krakensGraspTentacleSlownessAmplifier() {
      return krakensGraspTentacleSlownessAmplifier;
   }

   public static int krakensGraspTentacleSlownessRefreshTicks() {
      return krakensGraspTentacleSlownessRefreshTicks;
   }

   public static double octopusBombHealth() {
      return octopusBombHealth;
   }

   public static double octopusBombAttackDamage() {
      return octopusBombAttackDamage;
   }

   public static double brutalflyHealth() {
      return brutalflyHealth;
   }

   public static double brutalflySwipeDamage() {
      return brutalflySwipeDamage;
   }

   public static double brutalflySpitDamage() {
      return brutalflySpitDamage;
   }

   public static double mantisHealth() {
      return mantisHealth;
   }

   public static double mantisAttackDamage() {
      return mantisAttackDamage;
   }

   public static double mantisMovementSpeed() {
      return mantisMovementSpeed;
   }

   public static double mantisFlyingSpeed() {
      return mantisFlyingSpeed;
   }

   public static boolean mantisIgnoreLightLevel() {
      return mantisIgnoreLightLevel;
   }

   public static double alphaMantisHealth() {
      return alphaMantisHealth;
   }

   public static double alphaMantisAttackDamage() {
      return alphaMantisAttackDamage;
   }

   public static double alphaMantisMovementSpeed() {
      return alphaMantisMovementSpeed;
   }

   public static double alphaMantisFlyingSpeed() {
      return alphaMantisFlyingSpeed;
   }

   public static int alphaMantisSummonIntervalTicks() {
      return alphaMantisSummonIntervalTicks;
   }

   public static int alphaMantisMaxMinions() {
      return alphaMantisMaxMinions;
   }

   public static double rollyPollyHealth() {
      return rollyPollyHealth;
   }

   public static double rollyPollyMovementSpeed() {
      return rollyPollyMovementSpeed;
   }

   public static double rollyPollyRollSpeedMultiplier() {
      return rollyPollyRollSpeedMultiplier;
   }

   public static int rollyPollyTameChance() {
      return rollyPollyTameChance;
   }

   public static double rollyPollyBowlingDamage() {
      return rollyPollyBowlingDamage;
   }

   public static double rollyPollyBowlingKnockback() {
      return rollyPollyBowlingKnockback;
   }

   public static double rollyPollyArmor() {
      return rollyPollyArmor;
   }

   public static double rollyPollyRolledArmorBonus() {
      return rollyPollyRolledArmorBonus;
   }

   public static double waspHealth() {
      return waspHealth;
   }

   public static double waspAttackDamage() {
      return waspAttackDamage;
   }

   public static double waspMovementSpeed() {
      return waspMovementSpeed;
   }

   public static double bomberHealth() {
      return bomberHealth;
   }

   public static double bomberAttackDamage() {
      return bomberAttackDamage;
   }

   public static double bomberExplosionDamage() {
      return bomberExplosionDamage;
   }

   public static double bomberExplosionRadius() {
      return bomberExplosionRadius;
   }

   public static boolean krakenRitualEnabled() {
      return krakenRitualEnabled;
   }

   public static int krakenRitualInkCost() {
      return krakenRitualInkCost;
   }

   public static boolean krakenSquidSpawnEnabled() {
      return krakenSquidSpawnEnabled;
   }

   public static boolean krakenMassSpawnEnabled() {
      return krakenMassSpawnEnabled;
   }

   public static boolean krakenRequireBadOmenToSummon() {
      return krakenRequireBadOmenToSummon;
   }

   public static double squidzookaCooldownSeconds() {
      return squidzookaCooldownSeconds;
   }

   public static double squidzookaLaunchVelocity() {
      return squidzookaLaunchVelocity;
   }

   public static double rpoLauncherCooldownSeconds() {
      return rpoLauncherCooldownSeconds;
   }

   public static double rpoLauncherLaunchVelocity() {
      return rpoLauncherLaunchVelocity;
   }

   public static double rpoLauncherExplosionDamage() {
      return rpoLauncherExplosionDamage;
   }

   public static double rpoLauncherExplosionRadius() {
      return rpoLauncherExplosionRadius;
   }

   public static double anvilCannonCooldownSeconds() {
      return anvilCannonCooldownSeconds;
   }

   public static double anvilCannonLaunchVelocity() {
      return anvilCannonLaunchVelocity;
   }

   public static double anvilCannonImpactDamage() {
      return anvilCannonImpactDamage;
   }

   public static double anvilCannonImpactKnockback() {
      return anvilCannonImpactKnockback;
   }

   public static double anvilCannonRecoilStrength() {
      return anvilCannonRecoilStrength;
   }

   public static boolean anvilCannonDegradeOnImpact() {
      return anvilCannonDegradeOnImpact;
   }

   public static double sizeRayCooldownSeconds() {
      return sizeRayCooldownSeconds;
   }

   public static boolean gravityGunEnabled() {
      return gravityGunEnabled;
   }

   public static boolean gravityGunBlocksEnabled() {
      return gravityGunBlocksEnabled;
   }

   public static boolean gravityGunEntitiesEnabled() {
      return gravityGunEntitiesEnabled;
   }

   public static double gravityGunRange() {
      return gravityGunRange;
   }

   public static double gravityGunThrowStrength() {
      return gravityGunThrowStrength;
   }

   public static double gravityGunBlastStrength() {
      return gravityGunBlastStrength;
   }

   public static double gravityGunCooldownSeconds() {
      return gravityGunCooldownSeconds;
   }

   public static double gravityGunMaxHoldDistance() {
      return gravityGunMaxHoldDistance;
   }

   public static double critterCageMaxCapturableWidth() {
      return critterCageMaxCapturableWidth;
   }

   public static double critterCageMaxCapturableHeight() {
      return critterCageMaxCapturableHeight;
   }

   public static boolean permanentPortalsEnabled() {
      return permanentPortalsEnabled;
   }

   public static boolean permanentPortalsFlintAndSteelEnabled() {
      return permanentPortalsFlintAndSteelEnabled;
   }

   public static boolean elythiaPortalEnabled() {
      return elythiaPortalEnabled;
   }

   public static boolean thoraxisPortalEnabled() {
      return thoraxisPortalEnabled;
   }

   public static boolean cavarynPortalEnabled() {
      return cavarynPortalEnabled;
   }

   public static boolean portalGunCanFireThroughGlass() {
      return portalGunCanFireThroughGlass;
   }

   public static boolean portalGunCanFireThroughLiquid() {
      return portalGunCanFireThroughLiquid;
   }

   public static boolean portalGunCanPortalsResizeWhenCreated() {
      return portalGunCanPortalsResizeWhenCreated;
   }

   public static boolean portalGunCanPortalProjectilesChunkload() {
      return portalGunCanPortalProjectilesChunkload;
   }

   public static boolean portalGunSeeThroughPortals() {
      return portalGunSeeThroughPortals;
   }

   public static boolean portalGunFancyPortals() {
      return portalGunFancyPortals;
   }

   public static int portalGunMaxShootDistance() {
      return portalGunMaxShootDistance;
   }

   public static double portalGunMinFloorExitSpeed() {
      return portalGunMinFloorExitSpeed;
   }

   public static int portalGunMaxLiveViews() {
      return portalGunMaxLiveViews;
   }

   public static double portalGunMaxExitSpeed() {
      return portalGunMaxExitSpeed;
   }

   public static boolean portalGunMoonPullsBlocks() {
      return portalGunMoonPullsBlocks;
   }

   public static int portalGunMoonPortalSeconds() {
      return portalGunMoonPortalSeconds;
   }

   public static int portalGunMoonBlockCap() {
      return portalGunMoonBlockCap;
   }

   private static List<String> parseEntryList(String value) {
      List<String> entries = new ArrayList();

      for(String part : value.split(",")) {
         String entry = part.trim().toLowerCase(Locale.ROOT);
         if (!entry.isEmpty()) {
            entries.add(entry);
         }
      }

      return List.copyOf(entries);
   }

   public static double lucidAttackRange() {
      return lucidAttackRange;
   }

   public static double lucidPearlInvertedDurationSeconds() {
      return lucidPearlInvertedDurationSeconds;
   }

   public static int corneaEarNightVisionSeconds() {
      return corneaEarNightVisionSeconds;
   }

   public static boolean americanizingEnabled() {
      return americanizingEnabled;
   }

   public static int americanBonusNutrition() {
      return americanBonusNutrition;
   }

   public static double americanBonusSaturation() {
      return americanBonusSaturation;
   }

   public static int americanRegenerationDurationTicks() {
      return americanRegenerationDurationTicks;
   }

   public static int americanRegenerationAmplifier() {
      return americanRegenerationAmplifier;
   }

   public static boolean entitySpecificFireOverlayEnabled() {
      return entitySpecificFireOverlayEnabled;
   }

   public static double giantLilyPadLaunchDistance() {
      return giantLilyPadLaunchDistance;
   }

   public static double dreamSandFallingBlockGravityMultiplier() {
      return dreamSandFallingBlockGravityMultiplier;
   }

   public static boolean ichorWitherEnabled() {
      return ichorWitherEnabled;
   }

   public static int nightmareHelmetArmorValue() {
      return nightmareHelmetArmorValue;
   }

   public static int nightmareChestplateArmorValue() {
      return nightmareChestplateArmorValue;
   }

   public static int nightmareLeggingsArmorValue() {
      return nightmareLeggingsArmorValue;
   }

   public static int nightmareBootsArmorValue() {
      return nightmareBootsArmorValue;
   }

   public static double nightmareHelmetArmorToughness() {
      return nightmareHelmetArmorToughness;
   }

   public static double nightmareChestplateArmorToughness() {
      return nightmareChestplateArmorToughness;
   }

   public static double nightmareLeggingsArmorToughness() {
      return nightmareLeggingsArmorToughness;
   }

   public static double nightmareBootsArmorToughness() {
      return nightmareBootsArmorToughness;
   }

   public static double mogglesVisionRadius() {
      return mogglesVisionRadius;
   }

   public static double nightmareHelmetDoubleDamageChance() {
      return nightmareHelmetDoubleDamageChance;
   }

   public static double nightmareChestplateDoubleDamageChance() {
      return nightmareChestplateDoubleDamageChance;
   }

   public static double nightmareLeggingsDoubleDamageChance() {
      return nightmareLeggingsDoubleDamageChance;
   }

   public static double nightmareBootsDoubleDamageChance() {
      return nightmareBootsDoubleDamageChance;
   }

   public static boolean royalArmorComesEnchanted() {
      return royalArmorComesEnchanted;
   }

   public static int royalArmorProtectionLevel() {
      return royalArmorProtectionLevel;
   }

   public static int royalArmorEnchantability() {
      return royalArmorEnchantability;
   }

   public static int royalArmorDurabilityMultiplier() {
      return royalArmorDurabilityMultiplier;
   }

   public static int royalGuardianHelmetArmorValue() {
      return royalGuardianHelmetArmorValue;
   }

   public static int royalGuardianChestplateArmorValue() {
      return royalGuardianChestplateArmorValue;
   }

   public static int royalGuardianLeggingsArmorValue() {
      return royalGuardianLeggingsArmorValue;
   }

   public static int royalGuardianBootsArmorValue() {
      return royalGuardianBootsArmorValue;
   }

   public static double royalGuardianArmorToughness() {
      return royalGuardianArmorToughness;
   }

   public static double royalGuardianArmorKnockbackResistance() {
      return royalGuardianArmorKnockbackResistance;
   }

   public static double royalGuardianHelmetJudgmentBonus() {
      return royalGuardianHelmetJudgmentBonus;
   }

   public static double royalGuardianChestplateJudgmentBonus() {
      return royalGuardianChestplateJudgmentBonus;
   }

   public static double royalGuardianLeggingsJudgmentBonus() {
      return royalGuardianLeggingsJudgmentBonus;
   }

   public static double royalGuardianBootsJudgmentBonus() {
      return royalGuardianBootsJudgmentBonus;
   }

   public static int royalGuardianJudgmentDurationTicks() {
      return royalGuardianJudgmentDurationTicks;
   }

   public static int royalAssailantHelmetArmorValue() {
      return royalAssailantHelmetArmorValue;
   }

   public static int royalAssailantChestplateArmorValue() {
      return royalAssailantChestplateArmorValue;
   }

   public static int royalAssailantLeggingsArmorValue() {
      return royalAssailantLeggingsArmorValue;
   }

   public static int royalAssailantBootsArmorValue() {
      return royalAssailantBootsArmorValue;
   }

   public static double royalAssailantArmorToughness() {
      return royalAssailantArmorToughness;
   }

   public static double royalAssailantArmorKnockbackResistance() {
      return royalAssailantArmorKnockbackResistance;
   }

   public static double royalAssailantHelmetDoubleDamageChance() {
      return royalAssailantHelmetDoubleDamageChance;
   }

   public static double royalAssailantChestplateDoubleDamageChance() {
      return royalAssailantChestplateDoubleDamageChance;
   }

   public static double royalAssailantLeggingsDoubleDamageChance() {
      return royalAssailantLeggingsDoubleDamageChance;
   }

   public static double royalAssailantBootsDoubleDamageChance() {
      return royalAssailantBootsDoubleDamageChance;
   }

   public static double royalGuardianSwordAttackDamage() {
      return royalGuardianSwordAttackDamage;
   }

   public static double giantFryingPanAttackDamage() {
      return giantFryingPanAttackDamage;
   }

   public static int giantFryingPanCookTimeTicks() {
      return giantFryingPanCookTimeTicks;
   }

   public static double royalGuardianSwordAttackSpeed() {
      return royalGuardianSwordAttackSpeed;
   }

   public static int royalGuardianSwordElementalCooldownTicks() {
      return royalGuardianSwordElementalCooldownTicks;
   }

   public static double royalGuardianSwordFirePrimaryDamage() {
      return royalGuardianSwordFirePrimaryDamage;
   }

   public static double royalGuardianSwordFireSplashDamage() {
      return royalGuardianSwordFireSplashDamage;
   }

   public static double royalGuardianSwordFrostSpikeDamage() {
      return royalGuardianSwordFrostSpikeDamage;
   }

   public static double royalGuardianSwordStormPrimaryDamage() {
      return royalGuardianSwordStormPrimaryDamage;
   }

   public static double royalGuardianSwordStormJumpDamage() {
      return royalGuardianSwordStormJumpDamage;
   }

   public static int royalGuardianSwordStormMaxJumps() {
      return royalGuardianSwordStormMaxJumps;
   }

   public static double royalGuardianSwordStormJumpRange() {
      return royalGuardianSwordStormJumpRange;
   }

   public static double royalAssailantBattleAxeAttackDamage() {
      return royalAssailantBattleAxeAttackDamage;
   }

   public static double royalAssailantBattleAxeAttackSpeed() {
      return royalAssailantBattleAxeAttackSpeed;
   }

   public static double royalWeaponAttackReachBonus() {
      return royalWeaponAttackReachBonus;
   }

   public static double royalWeaponAttackKnockbackBonus() {
      return royalWeaponAttackKnockbackBonus;
   }

   public static int royalWeaponDurability() {
      return royalWeaponDurability;
   }

   public static int royalWeaponEnchantability() {
      return royalWeaponEnchantability;
   }

   public static int royalGuardianShieldDurability() {
      return royalGuardianShieldDurability;
   }

   public static double royalGuardianMusterRange() {
      return royalGuardianMusterRange;
   }

   public static int royalGuardianMusterDurationTicks() {
      return royalGuardianMusterDurationTicks;
   }

   public static int royalGuardianMusterCooldownTicks() {
      return royalGuardianMusterCooldownTicks;
   }

   public static int royalGuardianMusterMobCap() {
      return royalGuardianMusterMobCap;
   }

   public static double royalGuardianMusterDamageReduction() {
      return royalGuardianMusterDamageReduction;
   }

   public static double royalGuardianMusterAttackBonus() {
      return royalGuardianMusterAttackBonus;
   }

   public static double royalGuardianMusterSpeedBonus() {
      return royalGuardianMusterSpeedBonus;
   }

   public static double royalGuardianMusterPassiveDamageFloor() {
      return royalGuardianMusterPassiveDamageFloor;
   }

   public static double royalGuardianBoundaryRadius() {
      return royalGuardianBoundaryRadius;
   }

   public static int royalGuardianBoundaryDurationTicks() {
      return royalGuardianBoundaryDurationTicks;
   }

   public static int royalGuardianBoundaryCooldownTicks() {
      return royalGuardianBoundaryCooldownTicks;
   }

   public static int royalGuardianBoundaryStrengthAmplifier() {
      return royalGuardianBoundaryStrengthAmplifier;
   }

   public static int royalGuardianBoundaryArrestTicks() {
      return royalGuardianBoundaryArrestTicks;
   }

   public static int royalGuardianBoundaryDropTicks() {
      return royalGuardianBoundaryDropTicks;
   }

   public static int royalGuardianBoundaryProjectileCap() {
      return royalGuardianBoundaryProjectileCap;
   }

   public static double royalBoltDamage() {
      return royalBoltDamage;
   }

   public static int royalEggHatchChance() {
      return royalEggHatchChance;
   }

   public static double princeHealth() {
      return princeHealth;
   }

   public static double princeAttackDamage() {
      return princeAttackDamage;
   }

   public static double princeMovementSpeed() {
      return princeMovementSpeed;
   }

   public static double princeFlyingSpeed() {
      return princeFlyingSpeed;
   }

   public static double princeArmor() {
      return princeArmor;
   }

   public static double princeKnockbackResistance() {
      return princeKnockbackResistance;
   }

   public static double princeFollowRange() {
      return princeFollowRange;
   }

   public static double princessHealth() {
      return princessHealth;
   }

   public static double princessAttackDamage() {
      return princessAttackDamage;
   }

   public static double princessMovementSpeed() {
      return princessMovementSpeed;
   }

   public static double princessFlyingSpeed() {
      return princessFlyingSpeed;
   }

   public static double princessArmor() {
      return princessArmor;
   }

   public static double princessKnockbackResistance() {
      return princessKnockbackResistance;
   }

   public static double princessFollowRange() {
      return princessFollowRange;
   }

   public static double kingHealth() {
      return kingHealth;
   }

   public static double queenHealth() {
      return queenHealth;
   }

   public static double kingAttackDamage() {
      return kingAttackDamage;
   }

   public static double queenAttackDamage() {
      return queenAttackDamage;
   }

   public static double royalBossSoundVolume() {
      return royalBossSoundVolume;
   }

   public static double queenBlackHoleRadius() {
      return queenBlackHoleRadius;
   }

   public static int queenBlackHoleActiveTicks() {
      return queenBlackHoleActiveTicks;
   }

   public static double queenBlackHolePullStrength() {
      return queenBlackHolePullStrength;
   }

   public static int queenBlackHoleBlockSuctionCap() {
      return queenBlackHoleBlockSuctionCap;
   }

   public static double axeBlackHoleRadius() {
      return axeBlackHoleRadius;
   }

   public static int axeBlackHoleActiveTicks() {
      return axeBlackHoleActiveTicks;
   }

   public static double axeBlackHolePullStrength() {
      return axeBlackHolePullStrength;
   }

   public static int axeBlackHoleBlockSuctionCap() {
      return axeBlackHoleBlockSuctionCap;
   }

   public static double kingFireballDamage() {
      return kingFireballDamage;
   }

   public static double kingFireballRadius() {
      return kingFireballRadius;
   }

   public static int kingFireballCooldownTicks() {
      return kingFireballCooldownTicks;
   }

   public static double kingIceballDamage() {
      return kingIceballDamage;
   }

   public static double kingIceballRadius() {
      return kingIceballRadius;
   }

   public static int kingIceballCooldownTicks() {
      return kingIceballCooldownTicks;
   }

   public static double kingIceSpikeDamage() {
      return kingIceSpikeDamage;
   }

   public static int kingIceSpikeCooldownTicks() {
      return kingIceSpikeCooldownTicks;
   }

   public static int kingElementalTerrainCap() {
      return kingElementalTerrainCap;
   }

   public static double royalBossArmor() {
      return royalBossArmor;
   }

   public static double kingArmor() {
      return kingArmor;
   }

   public static double royalBossFollowRange() {
      return royalBossFollowRange;
   }

   public static double royalBossMovementSpeed() {
      return royalBossMovementSpeed;
   }

   public static double royalBossKnockbackResistance() {
      return royalBossKnockbackResistance;
   }

   public static double royalBossStepHeight() {
      return royalBossStepHeight;
   }

   public static double royalBossMaxSingleHitDamage() {
      return royalBossMaxSingleHitDamage;
   }

   public static double royalBossHitOverflowRate() {
      return royalBossHitOverflowRate;
   }

   public static double royalBossBiteReach() {
      return royalBossBiteReach;
   }

   public static double royalBossBiteDamageMultiplier() {
      return royalBossBiteDamageMultiplier;
   }

   public static int royalBossBiteCooldownTicks() {
      return royalBossBiteCooldownTicks;
   }

   public static boolean royalBossMultiplayerScalingEnabled() {
      return royalBossMultiplayerScalingEnabled;
   }

   public static int royalBossScalingMaxPlayers() {
      return royalBossScalingMaxPlayers;
   }

   public static double royalBossHealthPerAdditionalPlayer() {
      return royalBossHealthPerAdditionalPlayer;
   }

   public static double royalBossDamagePerAdditionalPlayer() {
      return royalBossDamagePerAdditionalPlayer;
   }

   public static double royalBoundaryRadius() {
      return royalBoundaryRadius;
   }

   public static double royalBoundaryWarningRadius() {
      return royalBoundaryWarningRadius;
   }

   public static int royalBoundaryGraceTicks() {
      return royalBoundaryGraceTicks;
   }

   public static double nightmareSwordBaseDamage() {
      return nightmareSwordBaseDamage;
   }

   public static double nightmareSwordScalingFactor() {
      return nightmareSwordScalingFactor;
   }

   public static boolean basiliskPetrifyingGazeEnabled() {
      return basiliskPetrifyingGazeEnabled;
   }

   public static int basiliskSpawnMaxLightLevel() {
      return basiliskSpawnMaxLightLevel;
   }

   public static double basiliskHealth() {
      return basiliskHealth;
   }

   public static double basiliskAttackDamage() {
      return basiliskAttackDamage;
   }

   public static double basiliskMovementSpeed() {
      return basiliskMovementSpeed;
   }

   public static double basiliskArmor() {
      return basiliskArmor;
   }

   public static double basiliskKnockbackResistance() {
      return basiliskKnockbackResistance;
   }

   public static double basiliskFollowRange() {
      return basiliskFollowRange;
   }

   public static int basiliskXpReward() {
      return basiliskXpReward;
   }

   public static int basiliskAttackAnimTicks() {
      return basiliskAttackAnimTicks;
   }

   public static int basiliskAttackDamageTick() {
      return basiliskAttackDamageTick;
   }

   public static int basiliskHissCooldownTicks() {
      return basiliskHissCooldownTicks;
   }

   public static double basiliskAttackReach() {
      return basiliskAttackReach;
   }

   public static double basiliskGazeRange() {
      return basiliskGazeRange;
   }

   public static double basiliskGazeDotThreshold() {
      return basiliskGazeDotThreshold;
   }

   public static double basiliskGazeFacingThreshold() {
      return basiliskGazeFacingThreshold;
   }

   public static int basiliskHissChargeTicks() {
      return basiliskHissChargeTicks;
   }

   public static int basiliskPlayerParalyzeTicks() {
      return basiliskPlayerParalyzeTicks;
   }

   public static int basiliskPreyPetrifyCooldownTicks() {
      return basiliskPreyPetrifyCooldownTicks;
   }

   public static double basiliskPreyPetrifyRange() {
      return basiliskPreyPetrifyRange;
   }

   public static int basiliskPreyPetrifyTicks() {
      return basiliskPreyPetrifyTicks;
   }

   public static boolean diamondMinecartEnabled() {
      return diamondMinecartEnabled;
   }

   public static boolean diamondMinecartPlacesRails() {
      return diamondMinecartPlacesRails;
   }

   public static double diamondMinecartCruiseSpeed() {
      return diamondMinecartCruiseSpeed;
   }

   public static double diamondMinecartMaxSpeed() {
      return diamondMinecartMaxSpeed;
   }

   public static double diamondMinecartAcceleration() {
      return diamondMinecartAcceleration;
   }

   public static double diamondMinecartDeceleration() {
      return diamondMinecartDeceleration;
   }

   public static double diamondMinecartCoastDeceleration() {
      return diamondMinecartCoastDeceleration;
   }

   public static boolean diamondMinecartMobDamageEnabled() {
      return diamondMinecartMobDamageEnabled;
   }

   public static double diamondMinecartMaxMobDamage() {
      return diamondMinecartMaxMobDamage;
   }

   public static double hoverboardMaxSpeed() {
      return hoverboardMaxSpeed;
   }

   public static double hoverboardAcceleration() {
      return hoverboardAcceleration;
   }

   public static boolean dreadHallucinationSoundsEnabled() {
      return dreadHallucinationSoundsEnabled;
   }

   public static double dreadHallucinationSoundMinInterval() {
      return dreadHallucinationSoundMinInterval;
   }

   public static double dreadHallucinationSoundMaxInterval() {
      return dreadHallucinationSoundMaxInterval;
   }

   public static boolean dreadHallucinationMobsEnabled() {
      return dreadHallucinationMobsEnabled;
   }

   public static double dreadHallucinationMobMinInterval() {
      return dreadHallucinationMobMinInterval;
   }

   public static double dreadHallucinationMobMaxInterval() {
      return dreadHallucinationMobMaxInterval;
   }

   public static double brownAntMovementSpeed() {
      return brownAntMovementSpeed;
   }

   public static double redAntMovementSpeed() {
      return redAntMovementSpeed;
   }

   public static double rainbowAntMovementSpeed() {
      return rainbowAntMovementSpeed;
   }

   public static double termiteMovementSpeed() {
      return termiteMovementSpeed;
   }

   public static double brownAntAttackDamage() {
      return brownAntAttackDamage;
   }

   public static double rainbowAntAttackDamage() {
      return rainbowAntAttackDamage;
   }

   public static double termiteAttackDamage() {
      return termiteAttackDamage;
   }

   public static double flyingSquirrelHealth() {
      return flyingSquirrelHealth;
   }

   public static double flyingSquirrelMovementSpeed() {
      return flyingSquirrelMovementSpeed;
   }

   public static double caterpillarHealth() {
      return caterpillarHealth;
   }

   public static double caterpillarMovementSpeed() {
      return caterpillarMovementSpeed;
   }

   public static double caterpillarPupationTimeSeconds() {
      return caterpillarPupationTimeSeconds;
   }

   public static double hushweedSporeLifetimeSeconds() {
      return hushweedSporeLifetimeSeconds;
   }

   public static double butterflyHealth() {
      return butterflyHealth;
   }

   public static double butterflyMovementSpeed() {
      return butterflyMovementSpeed;
   }

   public static double butterflyFlyingSpeed() {
      return butterflyFlyingSpeed;
   }

   public static double reverieHealth() {
      return reverieHealth;
   }

   public static double reverieInterestRadius() {
      return reverieInterestRadius;
   }

   public static double reverieAbandonPlayerDistance() {
      return reverieAbandonPlayerDistance;
   }

   public static int reverieNoticeDurationTicks() {
      return reverieNoticeDurationTicks;
   }

   public static int reverieInterestDurationTicks() {
      return reverieInterestDurationTicks;
   }

   public static int reverieRebindCooldownTicks() {
      return reverieRebindCooldownTicks;
   }

   public static int reverieDamageReactionDurationTicks() {
      return reverieDamageReactionDurationTicks;
   }

   public static double reverieDangerousFallDistance() {
      return reverieDangerousFallDistance;
   }

   public static double reverieDangerousFallSpeed() {
      return reverieDangerousFallSpeed;
   }

   public static double reverieWarningThreatRadius() {
      return reverieWarningThreatRadius;
   }

   public static double reverieWarningThreatVerticalRange() {
      return reverieWarningThreatVerticalRange;
   }

   public static int reverieDuplicationCooldownTicks() {
      return reverieDuplicationCooldownTicks;
   }

   public static double reveriePreferredFollowMinDistance() {
      return 2.5D;
   }

   public static double reveriePreferredFollowMaxDistance() {
      return 2.5D;
   }

   public static double reverieCatchUpDistance() {
      return 12.0D;
   }

   public static int reverieWarningApproachTicks() {
      return 8;
   }

   public static int reverieWarningHoverTicks() {
      return 6;
   }

   public static int reverieWarningReturnTicks() {
      return 8;
   }

   public static int reverieWarningPlayerHoverTicks() {
      return 10;
   }

   public static double reverieAmbientTargetMinRadius() {
      return 1.2D;
   }

   public static double reverieAmbientTargetMaxRadius() {
      return 4.4D;
   }

   public static double reverieAmbientTargetVerticalRange() {
      return 1.8D;
   }

   public static int reverieAmbientTargetMaxAgeTicks() {
      return 40;
   }

   public static int reverieAmbientPulseIntervalMinTicks() {
      return 12;
   }

   public static int reverieAmbientPulseIntervalMaxTicks() {
      return 19;
   }

   public static double emperorScorpionHealth() {
      return emperorScorpionHealth;
   }

   public static double scorpionWhipBaseDamage() {
      return scorpionWhipBaseDamage;
   }

   public static double scorpionWhipReachBonus() {
      return scorpionWhipReachBonus;
   }

   public static int scorpionWhipPoisonDurationTicks() {
      return scorpionWhipPoisonDurationTicks;
   }

   public static double scorpionWhipTetherMaxRange() {
      return scorpionWhipTetherMaxRange;
   }

   public static double scorpionWhipSnapBonusDamage() {
      return scorpionWhipSnapBonusDamage;
   }

   public static double scorpionWhipPullStrength() {
      return scorpionWhipPullStrength;
   }

   public static double scorpionWhipHeavyPullMultiplier() {
      return scorpionWhipHeavyPullMultiplier;
   }

   public static double scorpionWhipSelfPullMultiplier() {
      return scorpionWhipSelfPullMultiplier;
   }

   public static int bloodCrystalKatanaAttackDamage() {
      return bloodCrystalKatanaAttackDamage;
   }

   public static double bloodCrystalKatanaLaunchStrength() {
      return bloodCrystalKatanaLaunchStrength;
   }

   public static int bloodCrystalKatanaTrailDurationTicks() {
      return bloodCrystalKatanaTrailDurationTicks;
   }

   public static double bloodCrystalKatanaReachBonus() {
      return bloodCrystalKatanaReachBonus;
   }

   public static int bloodCrystalKatanaInvulnTicks() {
      return bloodCrystalKatanaInvulnTicks;
   }

   public static int bloodCrystalKatanaDashCooldownTicks() {
      return bloodCrystalKatanaDashCooldownTicks;
   }

   public static double emperorScorpionAttackDamage() {
      return emperorScorpionAttackDamage;
   }

   public static double emperorScorpionMovementSpeed() {
      return emperorScorpionMovementSpeed;
   }

   public static double emperorScorpionArmor() {
      return emperorScorpionArmor;
   }

   public static double emperorScorpionKnockbackResistance() {
      return emperorScorpionKnockbackResistance;
   }

   public static double emperorScorpionFollowRange() {
      return emperorScorpionFollowRange;
   }

   public static int emperorScorpionXpReward() {
      return emperorScorpionXpReward;
   }

   public static int emperorScorpionClawAnimTicks() {
      return emperorScorpionClawAnimTicks;
   }

   public static int emperorScorpionClawHitTick() {
      return emperorScorpionClawHitTick;
   }

   public static int emperorScorpionClawCooldownTicks() {
      return emperorScorpionClawCooldownTicks;
   }

   public static int emperorScorpionStingAnimTicks() {
      return emperorScorpionStingAnimTicks;
   }

   public static int emperorScorpionStingHitTick() {
      return emperorScorpionStingHitTick;
   }

   public static int emperorScorpionStingCooldownTicks() {
      return emperorScorpionStingCooldownTicks;
   }

   public static int emperorScorpionPoisonTicks() {
      return emperorScorpionPoisonTicks;
   }

   public static int emperorScorpionWeaknessTicks() {
      return emperorScorpionWeaknessTicks;
   }

   public static int emperorScorpionSummonIntervalTicks() {
      return emperorScorpionSummonIntervalTicks;
   }

   public static int emperorScorpionMaxSummonedScorpions() {
      return emperorScorpionMaxSummonedScorpions;
   }

   public static int emperorScorpionMaxNearbyScorpions() {
      return emperorScorpionMaxNearbyScorpions;
   }

   public static int emperorScorpionHardenCooldownTicks() {
      return emperorScorpionHardenCooldownTicks;
   }

   public static double emperorScorpionDamageRange() {
      return emperorScorpionDamageRange;
   }

   public static int emperorScorpionMinDespawnTicks() {
      return emperorScorpionMinDespawnTicks;
   }

   public static double scorpionHealth() {
      return scorpionHealth;
   }

   public static double scorpionAttackDamage() {
      return scorpionAttackDamage;
   }

   public static double scorpionMovementSpeed() {
      return scorpionMovementSpeed;
   }

   public static double scorpionArmor() {
      return scorpionArmor;
   }

   public static double scorpionKnockbackResistance() {
      return scorpionKnockbackResistance;
   }

   public static double bedBugHealth() {
      return bedBugHealth;
   }

   public static double bedBugAttackDamage() {
      return bedBugAttackDamage;
   }

   public static double bedBugMovementSpeed() {
      return bedBugMovementSpeed;
   }

   public static double bedBugArmor() {
      return bedBugArmor;
   }

   public static double springbugHealth() {
      return springbugHealth;
   }

   public static double springbugPounceDamage() {
      return springbugPounceDamage;
   }

   public static double springbugCamouflageAlpha() {
      return springbugCamouflageAlpha;
   }

   public static double brutalflyArmor() {
      return brutalflyArmor;
   }

   public static double brutalflyArmorToughness() {
      return brutalflyArmorToughness;
   }

   public static double brutalflyKnockbackResistance() {
      return brutalflyKnockbackResistance;
   }

   public static double brutalflyMovementSpeed() {
      return brutalflyMovementSpeed;
   }

   public static double brutalflyFlyingSpeed() {
      return brutalflyFlyingSpeed;
   }

   public static double stratosharkHealth() {
      return stratosharkHealth;
   }

   public static double stratosharkAttackDamage() {
      return stratosharkAttackDamage;
   }

   public static double stratosharkMovementSpeed() {
      return stratosharkMovementSpeed;
   }

   public static double stratosharkFlyingSpeed() {
      return stratosharkFlyingSpeed;
   }

   public static double stratosharkKnockbackResistance() {
      return stratosharkKnockbackResistance;
   }

   public static double krakenMovementSpeed() {
      return krakenMovementSpeed;
   }

   public static double krakenFlyingSpeed() {
      return krakenFlyingSpeed;
   }

   public static double krakenKnockbackResistance() {
      return krakenKnockbackResistance;
   }

   public static double krakenArmor() {
      return krakenArmor;
   }

   public static double krakenBossBarRange() {
      return krakenBossBarRange;
   }

   public static double krakenFollowRange() {
      return krakenFollowRange;
   }

   public static double krakenDamageRange() {
      return krakenDamageRange;
   }

   public static double herculesBeetleDamageRange() {
      return herculesBeetleDamageRange;
   }

   public static double toreterrorDamageRange() {
      return toreterrorDamageRange;
   }

   public static double brutalflyDamageRange() {
      return brutalflyDamageRange;
   }

   public static double alphaMantisDamageRange() {
      return alphaMantisDamageRange;
   }

   public static float krakenLightningDamagePhaseOne() {
      return krakenLightningDamagePhaseOne;
   }

   public static double lucidHealth() {
      return lucidHealth;
   }

   public static double lucidAttackDamage() {
      return lucidAttackDamage;
   }

   public static double lucidMovementSpeed() {
      return lucidMovementSpeed;
   }

   public static double lucidFlyingSpeed() {
      return lucidFlyingSpeed;
   }

   public static double lucidKnockbackResistance() {
      return lucidKnockbackResistance;
   }

   public static double vortexHealth() {
      return vortexHealth;
   }

   public static double vortexAttackDamage() {
      return vortexAttackDamage;
   }

   public static double vortexMovementSpeed() {
      return vortexMovementSpeed;
   }

   public static double vortexFlyingSpeed() {
      return vortexFlyingSpeed;
   }

   public static int vortexMaxActiveVortexes() {
      return vortexMaxActiveVortexes;
   }

   public static int windVortexDurationTicks() {
      return windVortexDurationTicks;
   }

   public static double windVortexPullStrength() {
      return windVortexPullStrength;
   }

   public static double windVortexLaunchStrength() {
      return windVortexLaunchStrength;
   }

   public static boolean eyeOfTheStormEnabled() {
      return eyeOfTheStormEnabled;
   }

   public static int eyeOfTheStormUpdraftCooldownTicks() {
      return eyeOfTheStormUpdraftCooldownTicks;
   }

   public static double eyeOfTheStormUpdraftLaunchStrength() {
      return eyeOfTheStormUpdraftLaunchStrength;
   }

   public static double eyeOfTheStormUpdraftHeight() {
      return eyeOfTheStormUpdraftHeight;
   }

   public static double eyeOfTheStormUpdraftRadius() {
      return eyeOfTheStormUpdraftRadius;
   }

   public static int eyeOfTheStormUpdraftDurationTicks() {
      return eyeOfTheStormUpdraftDurationTicks;
   }

   public static int eyeOfTheStormSurgeCooldownTicks() {
      return eyeOfTheStormSurgeCooldownTicks;
   }

   public static double eyeOfTheStormSurgeRange() {
      return eyeOfTheStormSurgeRange;
   }

   public static int eyeOfTheStormSurgeDurationTicks() {
      return eyeOfTheStormSurgeDurationTicks;
   }

   public static double eyeOfTheStormSurgeRadius() {
      return eyeOfTheStormSurgeRadius;
   }

   public static double eyeOfTheStormSurgeHeight() {
      return eyeOfTheStormSurgeHeight;
   }

   public static double eyeOfTheStormSurgePullStrength() {
      return eyeOfTheStormSurgePullStrength;
   }

   public static double eyeOfTheStormSurgeReturnStrength() {
      return eyeOfTheStormSurgeReturnStrength;
   }

   public static float eyeOfTheStormSurgeDamage() {
      return eyeOfTheStormSurgeDamage;
   }

   public static double vortexLensMinRadius() {
      return vortexLensMinRadius;
   }

   public static double vortexLensMaxRadius() {
      return vortexLensMaxRadius;
   }

   public static double vortexLensMinHeight() {
      return vortexLensMinHeight;
   }

   public static double vortexLensMaxHeight() {
      return vortexLensMaxHeight;
   }

   public static double vortexLensPullStrength() {
      return vortexLensPullStrength;
   }

   public static double vortexLensPushStrength() {
      return vortexLensPushStrength;
   }

   public static double vortexLensLaunchStrength() {
      return vortexLensLaunchStrength;
   }

   public static double missileSquidHealth() {
      return missileSquidHealth;
   }

   public static double missileSquidAttackDamage() {
      return missileSquidAttackDamage;
   }

   public static double missileSquidMovementSpeed() {
      return missileSquidMovementSpeed;
   }

   public static double missileSquidFlyingSpeed() {
      return missileSquidFlyingSpeed;
   }

   public static double missileSquidKnockbackResistance() {
      return missileSquidKnockbackResistance;
   }

   public static double molewormHealth() {
      return molewormHealth;
   }

   public static double molewormAttackDamage() {
      return molewormAttackDamage;
   }

   public static double molewormMovementSpeed() {
      return molewormMovementSpeed;
   }

   public static double flytrapHealth() {
      return flytrapHealth;
   }

   public static double flytrapAttackDamage() {
      return flytrapAttackDamage;
   }

   public static double flytrapGrabDamage() {
      return flytrapGrabDamage;
   }

   public static int flytrapSweepHitCooldownTicks() {
      return flytrapSweepHitCooldownTicks;
   }

   public static double molevoreHealth() {
      return molevoreHealth;
   }

   public static double molevoreAttackDamage() {
      return molevoreAttackDamage;
   }

   public static int molevoreSpinTicks() {
      return molevoreSpinTicks;
   }

   public static int molevoreCooldownTicks() {
      return molevoreCooldownTicks;
   }

   public static double molevoreChargeSpeed() {
      return molevoreChargeSpeed;
   }

   public static double molevoreBreakRange() {
      return molevoreBreakRange;
   }

   public static double molevoreBreakVerticalRange() {
      return molevoreBreakVerticalRange;
   }

   public static double molevoreBreakHalfWidth() {
      return molevoreBreakHalfWidth;
   }

   public static double nightmareHealth() {
      return nightmareHealth;
   }

   public static double nightmareAttackDamage() {
      return nightmareAttackDamage;
   }

   public static double nightmareMovementSpeed() {
      return nightmareMovementSpeed;
   }

   public static int nightmareDreadTicks() {
      return nightmareDreadTicks;
   }

   public static int nightmareWeaknessTicks() {
      return nightmareWeaknessTicks;
   }

   public static double battleAxeAttackSpeed() {
      return battleAxeAttackSpeed;
   }

   public static double basiliskDaggerAttackDamage() {
      return basiliskDaggerAttackDamage;
   }

   public static double basiliskDaggerAttackSpeed() {
      return basiliskDaggerAttackSpeed;
   }

   public static int basiliskDaggerPoisonDurationTicks() {
      return basiliskDaggerPoisonDurationTicks;
   }

   public static int basiliskDaggerPoisonAmplifier() {
      return basiliskDaggerPoisonAmplifier;
   }

   public static double ultimateSwordAttackSpeed() {
      return ultimateSwordAttackSpeed;
   }

   public static double ultimatePickaxeAttackSpeed() {
      return ultimatePickaxeAttackSpeed;
   }

   public static double ultimateAxeAttackSpeed() {
      return ultimateAxeAttackSpeed;
   }

   public static double ultimateShovelAttackSpeed() {
      return ultimateShovelAttackSpeed;
   }

   public static double ultimateHoeAttackSpeed() {
      return ultimateHoeAttackSpeed;
   }

   public static double ultimateMaceAttackSpeed() {
      return ultimateMaceAttackSpeed;
   }

   public static double nightmareSwordAttackSpeed() {
      return nightmareSwordAttackSpeed;
   }

   public static int bigBerthaBasiliskParalyzeDurationTicks() {
      return bigBerthaBasiliskParalyzeDurationTicks;
   }

   public static int bigBerthaKrakenSlowTicks() {
      return bigBerthaKrakenSlowTicks;
   }

   public static double ductTapeRepairPercentPerUse() {
      return ductTapeRepairPercentPerUse;
   }

   public static double ultimateArmorKnockbackResistance() {
      return ultimateArmorKnockbackResistance;
   }

   public static double nightmareArmorKnockbackResistance() {
      return nightmareArmorKnockbackResistance;
   }

   public static double primordialArmorKnockbackPerPiece() {
      return primordialArmorKnockbackPerPiece;
   }

   public static int fallenKingCrownArmorValue() {
      return fallenKingCrownArmorValue;
   }

   public static double fallenKingCrownArmorToughness() {
      return fallenKingCrownArmorToughness;
   }

   public static boolean elythiaFireflyParticlesEnabled() {
      return elythiaFireflyParticlesEnabled;
   }

   public static int bloodCrystalArmorShieldRechargeTicks() {
      return bloodCrystalArmorShieldRechargeTicks;
   }

   public static int bloodCrystalAppleShieldCount() {
      return bloodCrystalAppleShieldCount;
   }

   public static int bloodCrystalHelmetDefense() {
      return bloodCrystalHelmetDefense;
   }

   public static int bloodCrystalChestplateDefense() {
      return bloodCrystalChestplateDefense;
   }

   public static int bloodCrystalLeggingsDefense() {
      return bloodCrystalLeggingsDefense;
   }

   public static int bloodCrystalBootsDefense() {
      return bloodCrystalBootsDefense;
   }

   public static double bloodCrystalArmorToughness() {
      return bloodCrystalArmorToughness;
   }

   public static int bloodCrystalHelmetDurability() {
      return bloodCrystalHelmetDurability;
   }

   public static int bloodCrystalChestplateDurability() {
      return bloodCrystalChestplateDurability;
   }

   public static int bloodCrystalLeggingsDurability() {
      return bloodCrystalLeggingsDurability;
   }

   public static int bloodCrystalBootsDurability() {
      return bloodCrystalBootsDurability;
   }

   public static int bloodCrystalAppleDurationTicks() {
      return bloodCrystalAppleDurationTicks;
   }

   public static int bloodCrystalAppleShieldRechargeTicks() {
      return bloodCrystalAppleShieldRechargeTicks;
   }

   public static int bloodCrystalHardMaxShields() {
      return bloodCrystalHardMaxShields;
   }

   public static double toreterrorHealth() {
      return toreterrorHealth;
   }

   public static double toreterrorJumpAttackDamage() {
      return toreterrorJumpAttackDamage;
   }

   public static double toreterrorJumpAttackKnockback() {
      return toreterrorJumpAttackKnockback;
   }

   public static double toreterrorSpinDamage() {
      return toreterrorSpinDamage;
   }

   public static double toreterrorSpinKnockback() {
      return toreterrorSpinKnockback;
   }

   public static double toreterrorProjectileDamageMultiplier() {
      return toreterrorProjectileDamageMultiplier;
   }

   public static double glimmerToreterrorHealthMultiplier() {
      return glimmerToreterrorHealthMultiplier;
   }

   public static double glimmerToreterrorDamageMultiplier() {
      return glimmerToreterrorDamageMultiplier;
   }

   public static double glimmerToreterrorCooldownMultiplier() {
      return glimmerToreterrorCooldownMultiplier;
   }

   public static double glimmerBrutalflyHealthMultiplier() {
      return glimmerBrutalflyHealthMultiplier;
   }

   public static double glimmerBrutalflyDamageMultiplier() {
      return glimmerBrutalflyDamageMultiplier;
   }

   public static double glimmerBrutalflyCooldownMultiplier() {
      return glimmerBrutalflyCooldownMultiplier;
   }

   public static double glimmerKrakenHealthMultiplier() {
      return glimmerKrakenHealthMultiplier;
   }

   public static double glimmerKrakenDamageMultiplier() {
      return glimmerKrakenDamageMultiplier;
   }

   public static double glimmerKrakenCooldownMultiplier() {
      return glimmerKrakenCooldownMultiplier;
   }

   public static double glimmerKingHealthMultiplier() {
      return glimmerKingHealthMultiplier;
   }

   public static double glimmerKingDamageMultiplier() {
      return glimmerKingDamageMultiplier;
   }

   public static double glimmerKingCooldownMultiplier() {
      return glimmerKingCooldownMultiplier;
   }

   public static double glimmerQueenHealthMultiplier() {
      return glimmerQueenHealthMultiplier;
   }

   public static double glimmerQueenDamageMultiplier() {
      return glimmerQueenDamageMultiplier;
   }

   public static double glimmerQueenCooldownMultiplier() {
      return glimmerQueenCooldownMultiplier;
   }

   public static double glimmerAlphaMantisHealthMultiplier() {
      return glimmerAlphaMantisHealthMultiplier;
   }

   public static double glimmerAlphaMantisDamageMultiplier() {
      return glimmerAlphaMantisDamageMultiplier;
   }

   public static double glimmerAlphaMantisCooldownMultiplier() {
      return glimmerAlphaMantisCooldownMultiplier;
   }

   public static double glimmerEmperorScorpionHealthMultiplier() {
      return glimmerEmperorScorpionHealthMultiplier;
   }

   public static double glimmerEmperorScorpionDamageMultiplier() {
      return glimmerEmperorScorpionDamageMultiplier;
   }

   public static double glimmerEmperorScorpionCooldownMultiplier() {
      return glimmerEmperorScorpionCooldownMultiplier;
   }

   public static double glimmerHerculesBeetleHealthMultiplier() {
      return glimmerHerculesBeetleHealthMultiplier;
   }

   public static double glimmerHerculesBeetleDamageMultiplier() {
      return glimmerHerculesBeetleDamageMultiplier;
   }

   public static double glimmerHerculesBeetleCooldownMultiplier() {
      return glimmerHerculesBeetleCooldownMultiplier;
   }

   public static double waterBombDamage() {
      return waterBombDamage;
   }

   public static int waterBombLifetimeTicks() {
      return waterBombLifetimeTicks;
   }

   public static double waterBombGravity() {
      return waterBombGravity;
   }

   public static double waterBombKnockback() {
      return waterBombKnockback;
   }

   public static double crawlingBlightHealth() {
      return crawlingBlightHealth;
   }

   public static double crawlingBlightAttackDamage() {
      return crawlingBlightAttackDamage;
   }

   public static double skulkingFrightHealth() {
      return skulkingFrightHealth;
   }

   public static double skulkingFrightAttackDamage() {
      return skulkingFrightAttackDamage;
   }

   public static double manticoreHealth() {
      return manticoreHealth;
   }

   public static double manticoreAttackDamage() {
      return manticoreAttackDamage;
   }

   public static int manticoreStingPoisonTicks() {
      return manticoreStingPoisonTicks;
   }

   public static int queenManticoreCap() {
      return queenManticoreCap;
   }

   public static int queenManticoreSummonCooldownTicks() {
      return queenManticoreSummonCooldownTicks;
   }

   public static int queenManticoreSummonCount() {
      return queenManticoreSummonCount;
   }

   public static double queenManticoreSummonRange() {
      return queenManticoreSummonRange;
   }

   public static double queenBeamDamage() {
      return queenBeamDamage;
   }

   public static double queenBeamRange() {
      return queenBeamRange;
   }

   public static double queenBeamMinimumRange() {
      return queenBeamMinimumRange;
   }

   public static int queenBeamDurationTicks() {
      return queenBeamDurationTicks;
   }

   public static int queenBeamWindupTicks() {
      return queenBeamWindupTicks;
   }

   public static int queenBeamTravelTicks() {
      return queenBeamTravelTicks;
   }

   public static int queenBeamCooldownTicks() {
      return queenBeamCooldownTicks;
   }

   public static double queenBeamTracking() {
      return queenBeamTracking;
   }

   public static double queenBeamTerrainRadius() {
      return queenBeamTerrainRadius;
   }

   public static int queenBeamTerrainCap() {
      return queenBeamTerrainCap;
   }

   public static int queenBeamPhaseOneCap() {
      return queenBeamPhaseOneCap;
   }

   public static int queenBeamPhaseTwoCap() {
      return queenBeamPhaseTwoCap;
   }

   public static int queenBeamPhaseThreeCap() {
      return queenBeamPhaseThreeCap;
   }

   public static double queenBeamPhaseThreeMaxVolleyChance() {
      return queenBeamPhaseThreeMaxVolleyChance;
   }

   public static double kingBeamDamage() {
      return kingBeamDamage;
   }

   public static double kingBeamRange() {
      return kingBeamRange;
   }

   public static double kingBeamMinimumRange() {
      return kingBeamMinimumRange;
   }

   public static int kingBeamDurationTicks() {
      return kingBeamDurationTicks;
   }

   public static int kingBeamWindupTicks() {
      return kingBeamWindupTicks;
   }

   public static int kingBeamTravelTicks() {
      return kingBeamTravelTicks;
   }

   public static int kingBeamCooldownTicks() {
      return kingBeamCooldownTicks;
   }

   public static double kingBeamTracking() {
      return kingBeamTracking;
   }

   public static double kingBeamTerrainRadius() {
      return kingBeamTerrainRadius;
   }

   public static int kingBeamTerrainCap() {
      return kingBeamTerrainCap;
   }

   public static int royalDecreeCooldownTicks() {
      return royalDecreeCooldownTicks;
   }

   public static int kingRoyalMusterCooldownTicks() {
      return kingRoyalMusterCooldownTicks;
   }

   public static int kingRoyalMusterWindupTicks() {
      return kingRoyalMusterWindupTicks;
   }

   public static int kingRoyalMusterDurationTicks() {
      return kingRoyalMusterDurationTicks;
   }

   public static double kingRoyalMusterRadius() {
      return kingRoyalMusterRadius;
   }

   public static int kingRoyalMusterCap() {
      return kingRoyalMusterCap;
   }

   public static double jerryInfantHealth() {
      return jerryInfantHealth;
   }

   public static double jerryInfantAttackDamage() {
      return jerryInfantAttackDamage;
   }

   public static double jerryMatureHealth() {
      return jerryMatureHealth;
   }

   public static double jerryMatureAttackDamage() {
      return jerryMatureAttackDamage;
   }

   public static double jerryAlphaHealth() {
      return jerryAlphaHealth;
   }

   public static double jerryAlphaAttackDamage() {
      return jerryAlphaAttackDamage;
   }

   public static double jerryGammaHealth() {
      return jerryGammaHealth;
   }

   public static double jerryGammaAttackDamage() {
      return jerryGammaAttackDamage;
   }

   public static double cheepHealth() {
      return cheepHealth;
   }

   public static double cheepAttackDamage() {
      return cheepAttackDamage;
   }

   public static double dorrieHealth() {
      return dorrieHealth;
   }

   public static double herculesBeetleHealth() {
      return herculesBeetleHealth;
   }

   public static double herculesBeetleAttackDamage() {
      return herculesBeetleAttackDamage;
   }

   public static double herculesBeetleChargeDamage() {
      return herculesBeetleChargeDamage;
   }

   public static double ouranwoodDeerHealth() {
      return ouranwoodDeerHealth;
   }

   public static double glimmerHealth() {
      return glimmerHealth;
   }

   public static double lucidArmorToughness() {
      return lucidArmorToughness;
   }

   public static double flytrapArmorToughness() {
      return flytrapArmorToughness;
   }

   public static double basiliskArmorToughness() {
      return basiliskArmorToughness;
   }

   public static double nightmareMobArmorToughness() {
      return nightmareMobArmorToughness;
   }

   public static double alphaMantisArmorToughness() {
      return alphaMantisArmorToughness;
   }

   public static double herculesBeetleArmorToughness() {
      return herculesBeetleArmorToughness;
   }

   public static double krakenArmorToughness() {
      return krakenArmorToughness;
   }

   public static double nightmareMobArmor() {
      return nightmareMobArmor;
   }

   public static double bossMagicPerHitCapFraction() {
      return bossMagicPerHitCapFraction;
   }

   public static int bossMagicWindowTicks() {
      return bossMagicWindowTicks;
   }

   public static double bossMagicWindowCapFraction() {
      return bossMagicWindowCapFraction;
   }

   public static double bossMagicWardReductionFraction() {
      return bossMagicWardReductionFraction;
   }

   public static int bossMagicWardDurationTicks() {
      return bossMagicWardDurationTicks;
   }

   public static int bossMagicWardTriggerBreaches() {
      return bossMagicWardTriggerBreaches;
   }

   public static List<String> magicBurstDamageNamespaces() {
      return magicBurstDamageNamespaces;
   }

   public static int throwbackWildZoneMinRadius() {
      return throwbackWildZoneMinRadius;
   }

   public static int throwbackWildZoneMaxRadius() {
      return throwbackWildZoneMaxRadius;
   }

   public static double throwbackWildZoneChance() {
      return throwbackWildZoneChance;
   }

   public static boolean throwbackZonesEnabled() {
      return throwbackZonesEnabled;
   }

   public static int throwbackTorchRadius() {
      return throwbackTorchRadius;
   }

   public static boolean elythiaGrassWindEnabled() {
      return elythiaGrassWindEnabled;
   }

   public static boolean elythiaWindSoundsEnabled() {
      return elythiaWindSoundsEnabled;
   }

   public static boolean elythiaWindLinesEnabled() {
      return elythiaWindLinesEnabled;
   }

   public static int primordialGrassDrawDistance() {
      return primordialGrassDrawDistance;
   }

   public static boolean primordialGrassDynamic() {
      return primordialGrassDynamic;
   }

   public static int primordialGrassQuality() {
      return primordialGrassQuality;
   }

   public static boolean throwbackNoAttackCooldown() {
      return throwbackNoAttackCooldown;
   }

   public static boolean throwbackClassicHurtSound() {
      return throwbackClassicHurtSound;
   }

   public static boolean throwbackClassicFood() {
      return throwbackClassicFood;
   }

   public static boolean throwbackClassicMusic() {
      return throwbackClassicMusic;
   }

   public static boolean throwbackDenseFog() {
      return throwbackDenseFog;
   }

   public static boolean throwbackDreamHaze() {
      return throwbackDreamHaze;
   }

   public static double throwbackDreamStrength() {
      return throwbackDreamStrength;
   }

   public static boolean throwbackAfterimages() {
      return throwbackAfterimages;
   }

   public static boolean elythiaEvents() {
      return elythiaEvents;
   }

   public static boolean elythiaRainGrowth() {
      return elythiaRainGrowth;
   }

   public static boolean thoraxisEvents() {
      return thoraxisEvents;
   }

   public static boolean elythiaFogEnabled() {
      return elythiaFogEnabled;
   }

   public static boolean elythiaGroundMistEnabled() {
      return elythiaGroundMistEnabled;
   }

   public static boolean elythiaSoftCloudsEnabled() {
      return elythiaSoftCloudsEnabled;
   }

   public static boolean elythiaEchoes() {
      return elythiaEchoes;
   }

   public static boolean elythiaClearWater() {
      return elythiaClearWater;
   }

   public static boolean elythiaPurpleRain() {
      return elythiaPurpleRain;
   }

   public static boolean elythiaDreamShadowsEnabled() {
      return elythiaDreamShadowsEnabled;
   }

   public static double elythiaDreamShadowsStrength() {
      return elythiaDreamShadowsStrength;
   }

   public static boolean elythiaAlreadyDreaming() {
      return elythiaAlreadyDreaming;
   }

}
