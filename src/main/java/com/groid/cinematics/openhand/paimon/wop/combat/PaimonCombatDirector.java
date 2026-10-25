// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.combat.moves.BlazingEdictHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.CrimsonHorizonHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.HeavenbreakerRushHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.ImperialHaloBarrageHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.RancorStormHandler;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public final class PaimonCombatDirector {
   private static final double IMPERIAL_HALO_MIN_RANGE = 14.0D;
   private static final double SERAPHIC_COMET_MAX_RANGE = 8.0D;
   private static final double TELEPORT_RANGE = 26.0D;
   private static final double TELEPORT_LANDING_DISTANCE = 6.4D;
   private static final int TELEPORT_COOLDOWN = 120;
   private final PaimonEntity boss;
   private final EnumMap<MoveId, Integer> cooldowns = new EnumMap(MoveId.class);
   private final EnumMap<MoveId, Integer> uses = new EnumMap(MoveId.class);
   private final EnumMap<PaimonCombatDirector.Role, Integer> roleFatigue = new EnumMap(PaimonCombatDirector.Role.class);
   private final ArrayDeque<MoveId> recent = new ArrayDeque();
   private final ArrayDeque<PaimonCombatDirector.Role> recentRoles = new ArrayDeque();
   private final EnumSet<MoveId> usedUltimates = EnumSet.noneOf(MoveId.class);
   private PaimonMove current;
   private MoveId currentId;
   private int waitTicks = 40;
   private int staggerTicks;
   private int teleportCooldown;
   private int teleportVanishTicks;
   private boolean noticedHealing;
   private double lastDistance = Double.NaN;
   private int retreatTicks;
   private int approachTicks;
   /** GROID: combat steps he only watches for (after his Apotheosis: the player gets their footing before he comes). */
   private int holdSteps;

   public PaimonCombatDirector(PaimonEntity boss) {
      this.boss = boss;

      for(PaimonCombatDirector.Role role : PaimonCombatDirector.Role.values()) {
         this.roleFatigue.put(role, 0);
      }

      for(MoveId id : MoveId.values()) {
         this.uses.put(id, 0);
      }

   }

   public boolean busy() {
      return this.current != null || this.staggerTicks > 0 || this.teleportVanishTicks > 0;
   }

   public void tick() {
      ImperialHaloBarrageHandler.tickPersistent(this.boss);
      CrimsonHorizonHandler.tickPersistent(this.boss);
      HeavenbreakerRushHandler.tickPassive(this.boss);
      RancorStormHandler.tickPersistent(this.boss);
      BlazingEdictHandler.tickPersistent(this.boss);
      this.cooldowns.replaceAll((id, value) -> Math.max(0, value - 1));
      this.roleFatigue.replaceAll((role, value) -> Math.max(0, value - 1));
      if (this.teleportCooldown > 0) {
         --this.teleportCooldown;
      }

      if (this.teleportVanishTicks > 0) {
         --this.teleportVanishTicks;
         if (this.teleportVanishTicks == 0) {
            this.boss.setInvisible(false);
         }
      }

      if (this.staggerTicks > 0) {
         this.boss.getNavigation().stop();
         if (--this.staggerTicks == 0) {
            this.boss.animate(0);
         }

      } else if (this.current != null) {
         PaimonMove running = this.current;
         boolean done = running.advance();
         if (this.current == running && done) {
            running.finish();
            this.current = null;
            this.boss.setMove(-1);
            MoveId finished = this.currentId;
            this.currentId = null;
            this.finishLink(finished);
         }

      } else if (this.holdSteps > 0) {
         --this.holdSteps;                     // GROID: he waits, facing you
         this.boss.getNavigation().stop();
      } else {
         LivingEntity target = this.boss.getTarget();
         if (target == null) {
            this.boss.getNavigation().stop();
            this.boss.setInvisible(false);
            this.teleportVanishTicks = 0;
            this.lastDistance = Double.NaN;
            this.retreatTicks = 0;
            this.approachTicks = 0;
         } else {
            double distance = (double)this.boss.distanceTo(target);
            this.updateTrend(distance);
            if (distance >= 14.0D && this.teleportCooldown <= 0 && this.teleportVanishTicks <= 0) {
               this.teleportNear(target);
            } else {
               if (distance >= 13.0D && this.waitTicks > 6) {
                  this.waitTicks = 6;
               }

               if (Math.abs(target.getY() - this.boss.getY()) > 4.5D && this.waitTicks > 6) {
                  this.waitTicks = 6;
               }

               if (this.waitTicks-- <= 0) {
                  if (this.noticedHealing) {
                     this.noticedHealing = false;
                     MoveId punish = this.chooseHealingPunish(distance);
                     if (punish != null) {
                        this.start(punish);
                        return;
                     }
                  }

                  if (this.boss.secondPhase()) {
                     float hp = this.boss.getHealth() / Math.max(1.0F, this.boss.getMaxHealth());
                     if (hp <= 0.28F && !this.usedUltimates.contains(MoveId.FINAL_SENTENCE) && this.cooldowns.getOrDefault(MoveId.FINAL_SENTENCE, 0) <= 0) {
                        this.start(MoveId.FINAL_SENTENCE);
                        return;
                     }

                     // GROID: his second shape's ultimate, between Kneel and the Final Sentence
                     if (this.boss.gemForm() && hp <= 0.45F && !this.usedUltimates.contains(MoveId.APOTHEOSIS_NOVA) && this.cooldowns.getOrDefault(MoveId.APOTHEOSIS_NOVA, 0) <= 0) {
                        this.start(MoveId.APOTHEOSIS_NOVA);
                        return;
                     }

                     if (hp <= 0.67F && !this.usedUltimates.contains(MoveId.KNEEL) && this.cooldowns.getOrDefault(MoveId.KNEEL, 0) <= 0) {
                        this.start(MoveId.KNEEL);
                        return;
                     }
                  }

                  // GROID: whoever climbs out of reach is struck down
                  if (target.getY() - this.boss.getY() > 3.5D && distance <= 22.0D && this.cooldowns.getOrDefault(MoveId.CROWN_BREAKER, 0) <= 0) {
                     this.start(MoveId.CROWN_BREAKER);
                     return;
                  }

                  if (this.boss.secondPhase() && distance >= 6.0D && this.cooldowns.getOrDefault(MoveId.STARFALL_CHAIN, 0) <= 0 && this.boss.getRandom().nextInt(3) == 0) {
                     this.start(MoveId.STARFALL_CHAIN);
                     return;
                  }

                  // GROID: whoever keeps away is not let go: his new workings come first at range (in his second shape, the Thousand-Facet Cut)
                  if (this.boss.gemForm() && distance >= 8.0D && this.cooldowns.getOrDefault(MoveId.FACET_CUT, 0) <= 0) {
                     this.start(MoveId.FACET_CUT);
                     return;
                  }

                  if (distance >= 9.0D && this.cooldowns.getOrDefault(MoveId.SEVERING_STEPS, 0) <= 0) {
                     this.start(MoveId.SEVERING_STEPS);
                     return;
                  }

                  if (this.boss.secondPhase() && distance >= 7.0D && distance <= 20.0D && this.cooldowns.getOrDefault(MoveId.THRONE_GRASP, 0) <= 0 && this.boss.getRandom().nextBoolean()) {
                     this.start(MoveId.THRONE_GRASP);
                     return;
                  }

                  if (distance >= 10.0D && this.cooldowns.getOrDefault(MoveId.HEAVENBREAKER_RUSH, 0) <= 0) {
                     this.start(MoveId.HEAVENBREAKER_RUSH);
                     return;
                  }

                  List<PaimonCombatDirector.Scored> candidates = this.score(target, distance, false);
                  if (candidates.isEmpty()) {
                     candidates = this.score(target, distance, true);
                  }

                  if (candidates.isEmpty()) {
                     this.waitTicks = distance > 14.0D ? 8 : 14;
                  } else {
                     candidates.sort(Comparator.comparingInt(PaimonCombatDirector.Scored::score).reversed());
                     this.start(this.selectVaried(candidates));
                  }
               }
            }
         }
      }
   }

   private void teleportNear(LivingEntity target) {
      Vec3 targetGround = PaimonHitboxes.ground(this.boss, target.position());
      Vec3 away = PaimonHitboxes.flat(this.boss.position().subtract(targetGround));
      if (away.lengthSqr() < 1.0E-8D) {
         double angle = this.boss.getRandom().nextDouble() * Math.PI * 2.0D;
         away = new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
      } else {
         away = away.normalize();
      }

      double turn = (this.boss.getRandom().nextDouble() - 0.5D) * 0.84D;
      Vec3 approach = PaimonHitboxes.rotate(away, turn);
      Vec3 wanted = targetGround.add(approach.scale(6.4D));
      Vec3 placed = this.boss.mobility().teleportReposition(wanted, this.boss.getRandom().nextInt());
      Vec3 facing = PaimonHitboxes.flat(target.position().subtract(placed));
      if (facing.lengthSqr() > 1.0E-8D) {
         this.boss.face(facing);
      }

      this.boss.setInvisible(true);
      this.teleportVanishTicks = 8;
      this.teleportCooldown = this.boss.gemForm() ? 24 : 40;   // GROID: was 120: nobody outruns him
      this.waitTicks = 11;
   }

   private MoveId chooseHealingPunish(double distance) {
      if (distance >= 14.0D && this.cooldowns.getOrDefault(MoveId.IMPERIAL_HALO_BARRAGE, 0) <= 0 && !ImperialHaloBarrageHandler.hasPersistentVolley(this.boss)) {
         return MoveId.IMPERIAL_HALO_BARRAGE;
      } else if (this.cooldowns.getOrDefault(MoveId.CRIMSON_HORIZON, 0) <= 0 && !CrimsonHorizonHandler.hasPersistentTrail(this.boss)) {
         return MoveId.CRIMSON_HORIZON;
      } else {
         return distance <= 8.0D && this.cooldowns.getOrDefault(MoveId.ROYAL_CLEAVE_CHAIN, 0) <= 0 ? MoveId.ROYAL_CLEAVE_CHAIN : null;
      }
   }

   private void updateTrend(double distance) {
      if (Double.isFinite(this.lastDistance)) {
         double delta = distance - this.lastDistance;
         if (delta > 0.18D) {
            this.retreatTicks = Math.min(30, this.retreatTicks + 1);
            this.approachTicks = Math.max(0, this.approachTicks - 2);
         } else if (delta < -0.18D) {
            this.approachTicks = Math.min(30, this.approachTicks + 1);
            this.retreatTicks = Math.max(0, this.retreatTicks - 2);
         } else {
            this.retreatTicks = Math.max(0, this.retreatTicks - 1);
            this.approachTicks = Math.max(0, this.approachTicks - 1);
         }
      }

      this.lastDistance = distance;
   }

   private List<PaimonCombatDirector.Scored> score(LivingEntity target, double distance, boolean relaxed) {
      List<PaimonCombatDirector.Scored> result = new ArrayList();
      double vertical = Math.abs(target.getY() - this.boss.getY());

      for(MoveId id : MoveId.values()) {
         if (id != MoveId.THRONEBREAKER && id != MoveId.FUNERAL_CONSTELLATION && this.selectable(id) && (id.phase <= 0 || this.boss.secondPhase()) && this.cooldowns.getOrDefault(id, 0) <= 0 && (id != MoveId.IMPERIAL_HALO_BARRAGE || !(distance < 14.0D) && !ImperialHaloBarrageHandler.hasPersistentVolley(this.boss)) && (id != MoveId.CRIMSON_HORIZON || !CrimsonHorizonHandler.hasPersistentTrail(this.boss)) && (id != MoveId.SERAPHIC_COMET || !(distance > 8.0D)) && (id != MoveId.BLACK_SUN_COLLAPSE || this.boss.secondPhase()) && (relaxed || !this.isHardRecent(id))) {
            PaimonCombatDirector.Role role = this.role(id);
            if (relaxed || !this.repeatedRoleWouldBeBad(role)) {
               int score = this.rangeScore(role, distance);
               if (vertical > 3.0D) {
                  if (role == PaimonCombatDirector.Role.AERIAL || role == PaimonCombatDirector.Role.ARTILLERY) {
                     score += 10;
                  }

                  if (role == PaimonCombatDirector.Role.MELEE) {
                     score -= 10;
                  }
               }

               if (this.retreatTicks >= 5) {
                  if (role == PaimonCombatDirector.Role.ARTILLERY || role == PaimonCombatDirector.Role.GIANT_BEAM) {
                     score += 9;
                  }

                  if (role == PaimonCombatDirector.Role.MELEE) {
                     score -= 8;
                  }
               }

               if (this.approachTicks >= 5 && distance < 7.0D) {
                  if (role == PaimonCombatDirector.Role.MELEE || role == PaimonCombatDirector.Role.AERIAL) {
                     score += 9;
                  }

                  if (role == PaimonCombatDirector.Role.ARTILLERY) {
                     score -= 6;
                  }
               }

               if (id == MoveId.SERAPHIC_COMET) {
                  if (distance < 3.25D) {
                     score += 68;
                  } else if (distance < 5.5D) {
                     score += 52;
                  } else {
                     score += 30;
                  }

                  if (this.approachTicks >= 3) {
                     score += 12;
                  }
               }

               if (id == MoveId.IMPERIAL_HALO_BARRAGE && !this.boss.secondPhase()) {
                  score -= 8;
               }

               if (id == MoveId.BLACK_SUN_COLLAPSE) {
                  score += 24;
                  if (distance > 12.0D) {
                     score += 10;
                  }

                  if (this.retreatTicks >= 4) {
                     score += 8;
                  }
               }

               score -= this.softRecencyPenalty(id);
               score -= this.roleFatigue.getOrDefault(role, 0) / 6;
               score -= this.uses.getOrDefault(id, 0) * (id == MoveId.IMPERIAL_HALO_BARRAGE ? 14 : 7);
               int salt = id.ordinal() * 31 + this.boss.tickCount * 7 + this.boss.getId() * 13;
               salt ^= salt >>> 16;
               score += Math.floorMod(salt, 5) - 2;
               if (score > 0) {
                  result.add(new PaimonCombatDirector.Scored(id, score));
               }
            }
         }
      }

      return result;
   }

   private boolean selectable(MoveId id) {
      return id == MoveId.ROYAL_CLEAVE_CHAIN || id == MoveId.SERAPHIC_COMET || id == MoveId.CRIMSON_HORIZON || id == MoveId.HEAVENFALL_ARSENAL || id == MoveId.IMPERIAL_HALO_BARRAGE || id == MoveId.BLACK_SUN_COLLAPSE
            || (id == MoveId.SHARDFALL || id == MoveId.FACET_CUT) && this.boss.gemForm();   // GROID: his second shape's, in the pool
   }

   private boolean isHardRecent(MoveId id) {
      int index = 0;

      for(MoveId recentId : this.recent) {
         if (index >= 3) {
            break;
         }

         if (recentId == id) {
            return true;
         }

         ++index;
      }

      return false;
   }

   private boolean repeatedRoleWouldBeBad(PaimonCombatDirector.Role candidate) {
      if (this.recentRoles.size() < 2) {
         return false;
      } else {
         PaimonCombatDirector.Role first = null;
         PaimonCombatDirector.Role second = null;
         int index = 0;

         for(PaimonCombatDirector.Role role : this.recentRoles) {
            if (index == 0) {
               first = role;
            }

            if (index == 1) {
               second = role;
            }

            ++index;
            if (index >= 2) {
               break;
            }
         }

         return first == candidate && second == candidate;
      }
   }

   private PaimonCombatDirector.Role role(MoveId id) {
      PaimonCombatDirector.Role var10000;
      switch (id) {
         case ROYAL_CLEAVE_CHAIN:
            var10000 = PaimonCombatDirector.Role.MELEE;
            break;
         case SERAPHIC_COMET:
            var10000 = PaimonCombatDirector.Role.AERIAL;
            break;
         case CRIMSON_HORIZON:
         case THRONEBREAKER:
            var10000 = PaimonCombatDirector.Role.GIANT_BEAM;
            break;
         case IMPERIAL_HALO_BARRAGE:
         case BLACK_SUN_COLLAPSE:
            var10000 = PaimonCombatDirector.Role.ARTILLERY;
            break;
         case HEAVENBREAKER_RUSH:
         case FUNERAL_CONSTELLATION:
         case PHANTOM_PROCESSION:
         case KNEEL:
         case FINAL_SENTENCE:
            var10000 = PaimonCombatDirector.Role.MELEE;
            break;
         case HEAVENFALL_ARSENAL:
            var10000 = PaimonCombatDirector.Role.GIANT_BEAM;
            break;
         case SEVERING_STEPS:                       // GROID: the new workings
         case THRONE_GRASP:
         case CROWN_BREAKER:
            var10000 = PaimonCombatDirector.Role.MELEE;
            break;
         case STARFALL_CHAIN:
            var10000 = PaimonCombatDirector.Role.AERIAL;
            break;
         case SHARDFALL:
            var10000 = PaimonCombatDirector.Role.ARTILLERY;
            break;
         case FACET_CUT:
         case APOTHEOSIS_NOVA:
            var10000 = PaimonCombatDirector.Role.MELEE;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private int rangeScore(PaimonCombatDirector.Role role, double distance) {
      if (distance < 3.25D) {
         byte var6;
         switch (role) {
            case MELEE:
               var6 = 44;
               break;
            case AERIAL:
               var6 = 34;
               break;
            case GIANT_BEAM:
               var6 = 12;
               break;
            case ARTILLERY:
               var6 = 8;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var6;
      } else if (distance < 7.0D) {
         byte var5;
         switch (role) {
            case MELEE:
               var5 = 38;
               break;
            case AERIAL:
               var5 = 32;
               break;
            case GIANT_BEAM:
               var5 = 24;
               break;
            case ARTILLERY:
               var5 = 18;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var5;
      } else if (distance < 14.0D) {
         byte var4;
         switch (role) {
            case MELEE:
               var4 = 8;
               break;
            case AERIAL:
               var4 = 22;
               break;
            case GIANT_BEAM:
               var4 = 37;
               break;
            case ARTILLERY:
               var4 = 34;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var4;
      } else {
         byte var10000;
         switch (role) {
            case MELEE:
               var10000 = -100;
               break;
            case AERIAL:
               var10000 = 6;
               break;
            case GIANT_BEAM:
               var10000 = 38;
               break;
            case ARTILLERY:
               var10000 = 42;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10000;
      }
   }

   private MoveId selectVaried(List<PaimonCombatDirector.Scored> candidates) {
      int pool = Math.min(4, candidates.size());
      if (pool == 1) {
         return ((PaimonCombatDirector.Scored)candidates.get(0)).id();
      } else {
         int floor = Math.max(1, ((PaimonCombatDirector.Scored)candidates.get(pool - 1)).score() - 5);
         int[] weights = new int[pool];
         int total = 0;

         for(int i = 0; i < pool; ++i) {
            PaimonCombatDirector.Scored candidate = (PaimonCombatDirector.Scored)candidates.get(i);
            int weight = Math.max(1, candidate.score() - floor + 5);
            if (i > 0) {
               weight += 2;
            }

            weights[i] = weight;
            total += weight;
         }

         int roll = this.boss.getRandom().nextInt(total);

         for(int i = 0; i < pool; ++i) {
            roll -= weights[i];
            if (roll < 0) {
               return ((PaimonCombatDirector.Scored)candidates.get(i)).id();
            }
         }

         return ((PaimonCombatDirector.Scored)candidates.get(0)).id();
      }
   }

   private int softRecencyPenalty(MoveId id) {
      int penalty = 0;
      int index = 0;

      for(MoveId recentId : this.recent) {
         if (recentId == id) {
            penalty = Math.max(penalty, 48 - index * 8);
         }

         ++index;
      }

      return penalty;
   }

   private int roleFatigueFor(PaimonCombatDirector.Role role) {
      short var10000;
      switch (role) {
         case MELEE:
            var10000 = 110;
            break;
         case AERIAL:
            var10000 = 105;
            break;
         case GIANT_BEAM:
            var10000 = 150;
            break;
         case ARTILLERY:
            var10000 = 145;
            break;
         default:
            throw new IncompatibleClassChangeError();
      }

      return var10000;
   }

   private void finishLink(MoveId finished) {
      if (finished == null) {
         this.waitTicks = this.fast(16);
      } else {
         this.cooldowns.put(finished, this.fast(finished.cooldown));
         if (finished == MoveId.THRONEBREAKER) {
            this.cooldowns.put(MoveId.CRIMSON_HORIZON, this.fast(MoveId.CRIMSON_HORIZON.cooldown));
         }

         this.uses.put(finished, this.uses.getOrDefault(finished, 0) + 1);
         this.recent.addFirst(finished);

         while(this.recent.size() > 6) {
            this.recent.removeLast();
         }

         if (finished.ultimate) {
            this.usedUltimates.add(finished);
            this.waitTicks = this.fast(64);
         } else {
            PaimonCombatDirector.Role finishedRole = this.role(finished);
            this.roleFatigue.put(finishedRole, this.roleFatigueFor(finishedRole));
            this.recentRoles.addFirst(finishedRole);

            while(this.recentRoles.size() > 4) {
               this.recentRoles.removeLast();
            }

            if (finished == MoveId.ROYAL_CLEAVE_CHAIN) {
               this.teleportCooldown = Math.max(this.teleportCooldown, this.boss.gemForm() ? 20 : 40);
               this.waitTicks = this.fast(this.boss.secondPhase() ? 16 : 20);
            } else {
               this.waitTicks = this.fast(this.boss.secondPhase() ? 24 + this.boss.getRandom().nextInt(15) : 31 + this.boss.getRandom().nextInt(18));
            }

            if (this.boss.gemForm() && this.boss.getRandom().nextFloat() < 0.25F) {
               this.waitTicks = 2;                  // GROID: his second shape chains one working straight into the next
            }
         }
      }
   }

   public void start(MoveId id) {
      if (id == MoveId.CRIMSON_HORIZON && this.boss.secondPhase() && this.cooldowns.getOrDefault(MoveId.THRONEBREAKER, 0) <= 0 && this.boss.getRandom().nextInt(5) == 0) {
         id = MoveId.THRONEBREAKER;
      }

      if (id.phase > 0 && !this.boss.secondPhase()) {
         this.waitTicks = this.fast(10);
      } else if (!id.ultimate && !this.selectable(id) && id != MoveId.HEAVENBREAKER_RUSH && id != MoveId.THRONEBREAKER && id != MoveId.SEVERING_STEPS && id != MoveId.THRONE_GRASP && id != MoveId.STARFALL_CHAIN && id != MoveId.CROWN_BREAKER && id != MoveId.SHARDFALL && id != MoveId.FACET_CUT) {
         this.waitTicks = this.fast(10);
      } else {
         if (this.current != null) {
            this.current.cancel();
         }

         PaimonMove next = PaimonMoveFactory.create(this.boss, id);
         if (next == null) {
            this.current = null;
            this.currentId = null;
            this.boss.setMove(-1);
            this.waitTicks = this.fast(10);
         } else {
            if (id == MoveId.THRONEBREAKER) {
               id = MoveId.CRIMSON_HORIZON;
            }

            this.currentId = id;
            this.current = next;
            this.boss.setMove(id.ordinal());
            if (id.ultimate) {
               this.usedUltimates.add(id);
            }

            this.current.start();
         }
      }
   }

   public void phaseTwoOpener() {
      this.cancel();
      this.cooldowns.clear();
      this.recent.clear();
      this.recentRoles.clear();
      this.roleFatigue.replaceAll((role, value) -> 0);
      this.uses.replaceAll((id, value) -> 0);
      this.retreatTicks = 0;
      this.approachTicks = 0;
      this.lastDistance = Double.NaN;
      this.noticedHealing = false;
      this.teleportCooldown = 25;
      this.boss.getNavigation().stop();
      this.boss.setDeltaMovement(Vec3.ZERO);
      this.waitTicks = this.fast(16);
   }

   /** GROID: Paimon is faster than in his own mod: the pauses between workings and their cooldowns are shortened (each working itself plays at its own pace, so its clip and effects stay together); his second shape most of all. */
   private int fast(int ticks) {
      return Math.max(2, Math.round(ticks * (this.boss.gemForm() ? 0.45F : this.boss.isTruePaimon() ? 0.5F : 0.65F)));
   }

   /** GROID: he does nothing for this many combat steps (not shortened by his tempo's pauses). */
   public void hold(int steps) {
      this.holdSteps = Math.max(this.holdSteps, steps);
      this.teleportCooldown = Math.max(this.teleportCooldown, steps);
   }

   public void grace(int ticks) {
      this.waitTicks = this.fast(Math.max(this.waitTicks, ticks));
   }

   public void stagger(int ticks) {
      this.cancel();
      this.staggerTicks = Math.max(this.staggerTicks, ticks);
      this.boss.animate(7);
   }

   public void noticedHealing() {
      this.noticedHealing = true;
   }

   public boolean recovering() {
      return this.current != null && this.current.recovering();
   }

   public boolean intercept(LivingEntity attacker, float amount) {
      return this.current != null && this.current.intercept(attacker, amount);
   }

   public void cancel() {
      RancorStormHandler.clearPersistent(this.boss);
      if (this.current != null) {
         this.current.cancel();
         this.current = null;
      }

      CrimsonHorizonHandler.clearPersistent(this.boss);
      this.currentId = null;
      this.boss.setMove(-1);
      this.boss.setInvisible(false);
      this.teleportVanishTicks = 0;
   }

   public void reset() {
      BlazingEdictHandler.clearPersistent(this.boss);
      RancorStormHandler.clearPersistent(this.boss);
      this.cancel();
      this.cooldowns.clear();
      this.recent.clear();
      this.recentRoles.clear();
      this.usedUltimates.clear();
      this.roleFatigue.replaceAll((role, value) -> 0);
      this.uses.replaceAll((id, value) -> 0);
      HeavenbreakerRushHandler.clearPassive(this.boss);
      this.waitTicks = this.fast(40);
      this.staggerTicks = 0;
      this.teleportCooldown = 0;
      this.teleportVanishTicks = 0;
      this.noticedHealing = false;
      this.lastDistance = Double.NaN;
      this.retreatTicks = 0;
      this.approachTicks = 0;
      this.holdSteps = 0;
   }

   private static enum Role {
      MELEE,
      AERIAL,
      ARTILLERY,
      GIANT_BEAM;

      // $FF: synthetic method
      private static PaimonCombatDirector.Role[] $values() {
         return new PaimonCombatDirector.Role[]{MELEE, AERIAL, ARTILLERY, GIANT_BEAM};
      }
   }

   private static record Scored(MoveId id, int score) {
   }
}
