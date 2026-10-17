// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.combat;

import com.groid.cinematics.openhand.paimon.wop.combat.moves.BlackSunCollapseHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.BlazingEdictHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.CrimsonHorizonHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.CrimsonHorizonMaximumHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.FinalSentenceHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.HeavenbreakerRushHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.ImperialHaloBarrageHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.KneelHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.PhantomProcessionHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.RoyalCleaveChainHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.SeveringStepsHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.ThroneGraspHandler;
import com.groid.cinematics.openhand.paimon.wop.combat.moves.SeraphicCometHandler;
import com.groid.cinematics.openhand.paimon.wop.entity.PaimonEntity;

public final class PaimonMoveFactory {
   private PaimonMoveFactory() {
   }

   public static PaimonMove create(PaimonEntity boss, MoveId id) {
      if (id == MoveId.CRIMSON_HORIZON) {
         return CrimsonHorizonVariant.create(boss);
      } else {
         Object var10000;
         switch (id) {
            case ROYAL_CLEAVE_CHAIN:
               var10000 = new RoyalCleaveChainHandler(boss);
               break;
            case HEAVENBREAKER_RUSH:
               var10000 = new HeavenbreakerRushHandler(boss);
               break;
            case SERAPHIC_COMET:
               var10000 = new SeraphicCometHandler(boss);
               break;
            case BLACK_SUN_COLLAPSE:
               var10000 = new BlackSunCollapseHandler(boss);
               break;
            case CRIMSON_HORIZON:
               var10000 = new CrimsonHorizonHandler(boss);
               break;
            case IMPERIAL_HALO_BARRAGE:
               var10000 = new ImperialHaloBarrageHandler(boss);
               break;
            case HEAVENFALL_ARSENAL:
               var10000 = new BlazingEdictHandler(boss);
               break;
            case THRONEBREAKER:
               var10000 = new CrimsonHorizonMaximumHandler(boss);
               break;
            case KNEEL:
               var10000 = new KneelHandler(boss);
               break;
            case FINAL_SENTENCE:
               var10000 = new FinalSentenceHandler(boss);
               break;
            case PHANTOM_PROCESSION:
               var10000 = new PhantomProcessionHandler(boss);
               break;
            case FUNERAL_CONSTELLATION:
               var10000 = null;
               break;
            case SEVERING_STEPS:
               var10000 = new SeveringStepsHandler(boss);
               break;
            case THRONE_GRASP:
               var10000 = new ThroneGraspHandler(boss);
               break;
            case STARFALL_CHAIN:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.StarfallChainHandler(boss);
               break;
            case BLACK_SUN_ECLIPSE:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.BlackSunEclipseHandler(boss);
               break;
            case CATHEDRAL_OF_BLADES:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.CathedralOfBladesHandler(boss);
               break;
            case ROYAL_EXECUTION:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.RoyalExecutionHandler(boss);
               break;
            case THOUSAND_EDICTS:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.ThousandEdictsHandler(boss);
               break;
            case CROWN_BREAKER:
               var10000 = new com.groid.cinematics.openhand.paimon.wop.combat.moves.CrownBreakerHandler(boss);
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return (PaimonMove)var10000;
      }
   }
}
