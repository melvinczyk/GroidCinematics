package com.groid.cinematics.added.soulslike.cinder.te;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;

public final class TeFunctions {
   private TeFunctions() {
   }

   public static boolean call(CinderScript b, String name) {
      switch (name) {
         case "te/aw/after_attack_close_range":
            f_te__aw__after_attack_close_range(b);
            break;
         case "te/aw/after_attack_far_range":
            f_te__aw__after_attack_far_range(b);
            break;
         case "te/aw/after_attack_mid_range":
            f_te__aw__after_attack_mid_range(b);
            break;
         case "te/aw/attack_type_decider":
            f_te__aw__attack_type_decider(b);
            break;
         case "te/aw/close_range_attack/abyss":
            f_te__aw__close_range_attack__abyss(b);
            break;
         case "te/aw/close_range_attack/backwards":
            f_te__aw__close_range_attack__backwards(b);
            break;
         case "te/aw/close_range_attack/decider":
            f_te__aw__close_range_attack__decider(b);
            break;
         case "te/aw/close_range_attack/gael":
            f_te__aw__close_range_attack__gael(b);
            break;
         case "te/aw/close_range_attack/heavy":
            f_te__aw__close_range_attack__heavy(b);
            break;
         case "te/aw/close_range_attack/jump_back":
            f_te__aw__close_range_attack__jump_back(b);
            break;
         case "te/aw/close_range_attack/kamehameha":
            f_te__aw__close_range_attack__kamehameha(b);
            break;
         case "te/aw/close_range_attack/light":
            f_te__aw__close_range_attack__light(b);
            break;
         case "te/aw/close_range_attack/lightning_jump":
            f_te__aw__close_range_attack__lightning_jump(b);
            break;
         case "te/aw/close_range_attack/lightning_smash":
            f_te__aw__close_range_attack__lightning_smash(b);
            break;
         case "te/aw/close_range_attack/nameless":
            f_te__aw__close_range_attack__nameless(b);
            break;
         case "te/aw/close_range_attack/running":
            f_te__aw__close_range_attack__running(b);
            break;
         case "te/aw/close_range_attack_decider":
            f_te__aw__close_range_attack_decider(b);
            break;
         case "te/aw/close_range_decider":
            f_te__aw__close_range_decider(b);
            break;
         case "te/aw/far_range_decider":
            f_te__aw__far_range_decider(b);
            break;
         case "te/aw/fire_effect/main":
            f_te__aw__fire_effect__main(b);
            break;
         case "te/aw/idle":
            f_te__aw__idle(b);
            break;
         case "te/aw/jump_back_attack_decider":
            f_te__aw__jump_back_attack_decider(b);
            break;
         case "te/aw/lightning/main":
            f_te__aw__lightning__main(b);
            break;
         case "te/aw/lightning_rain_start":
            f_te__aw__lightning_rain_start(b);
            break;
         case "te/aw/mid_range_attack_decider":
            f_te__aw__mid_range_attack_decider(b);
            break;
         case "te/aw/mid_range_decider":
            f_te__aw__mid_range_decider(b);
            break;
         case "te/aw/orb/main":
            f_te__aw__orb__main(b);
            break;
         case "te/aw/running_close_range_decider":
            f_te__aw__running_close_range_decider(b);
            break;
         case "te/aw/summon":
            f_te__aw__summon(b);
            break;
         case "te/aw/transition_to/to_abyss":
            f_te__aw__transition_to__to_abyss(b);
            break;
         case "te/aw/transition_to/to_gael":
            f_te__aw__transition_to__to_gael(b);
            break;
         case "te/aw/transition_to/to_heavy":
            f_te__aw__transition_to__to_heavy(b);
            break;
         case "te/aw/transition_to/to_jump_back":
            f_te__aw__transition_to__to_jump_back(b);
            break;
         case "te/aw/transition_to/to_jump_back_kamehameha":
            f_te__aw__transition_to__to_jump_back_kamehameha(b);
            break;
         case "te/aw/transition_to/to_light":
            f_te__aw__transition_to__to_light(b);
            break;
         case "te/aw/transition_to/to_lightning_jump":
            f_te__aw__transition_to__to_lightning_jump(b);
            break;
         case "te/aw/transition_to/to_lightning_smash":
            f_te__aw__transition_to__to_lightning_smash(b);
            break;
         case "te/aw/transition_to/to_nameless":
            f_te__aw__transition_to__to_nameless(b);
            break;
         case "te/aw/transition_to/to_running":
            f_te__aw__transition_to__to_running(b);
            break;
         case "te/boss_death":
            f_te__boss_death(b);
            break;
         case "te/fire_pillar/main":
            f_te__fire_pillar__main(b);
            break;
         case "te/fire_wave/main":
            f_te__fire_wave__main(b);
            break;
         case "te/night_orbs/random_height":
            f_te__night_orbs__random_height(b);
            break;
         case "te/pause_all_recovery":
            f_te__pause_all_recovery(b);
            break;
         case "te/phase_change":
            f_te__phase_change(b);
            break;
         case "te/soc/after_attack_close_range":
            f_te__soc__after_attack_close_range(b);
            break;
         case "te/soc/after_attack_far_range":
            f_te__soc__after_attack_far_range(b);
            break;
         case "te/soc/after_attack_mid_range":
            f_te__soc__after_attack_mid_range(b);
            break;
         case "te/soc/attack_type_decider":
            f_te__soc__attack_type_decider(b);
            break;
         case "te/soc/boss_death":
            f_te__soc__boss_death(b);
            break;
         case "te/soc/close_range_attack/abyss":
            f_te__soc__close_range_attack__abyss(b);
            break;
         case "te/soc/close_range_attack/backwards":
            f_te__soc__close_range_attack__backwards(b);
            break;
         case "te/soc/close_range_attack/decider":
            f_te__soc__close_range_attack__decider(b);
            break;
         case "te/soc/close_range_attack/gael":
            f_te__soc__close_range_attack__gael(b);
            break;
         case "te/soc/close_range_attack/heavy":
            f_te__soc__close_range_attack__heavy(b);
            break;
         case "te/soc/close_range_attack/jump_back":
            f_te__soc__close_range_attack__jump_back(b);
            break;
         case "te/soc/close_range_attack/kamehameha":
            f_te__soc__close_range_attack__kamehameha(b);
            break;
         case "te/soc/close_range_attack/light":
            f_te__soc__close_range_attack__light(b);
            break;
         case "te/soc/close_range_attack/lightning_jump":
            f_te__soc__close_range_attack__lightning_jump(b);
            break;
         case "te/soc/close_range_attack/lightning_smash":
            f_te__soc__close_range_attack__lightning_smash(b);
            break;
         case "te/soc/close_range_attack/nameless":
            f_te__soc__close_range_attack__nameless(b);
            break;
         case "te/soc/close_range_attack/running":
            f_te__soc__close_range_attack__running(b);
            break;
         case "te/soc/close_range_attack_decider":
            f_te__soc__close_range_attack_decider(b);
            break;
         case "te/soc/close_range_decider":
            f_te__soc__close_range_decider(b);
            break;
         case "te/soc/far_range_decider":
            f_te__soc__far_range_decider(b);
            break;
         case "te/soc/idle":
            f_te__soc__idle(b);
            break;
         case "te/soc/jump_back_attack_decider":
            f_te__soc__jump_back_attack_decider(b);
            break;
         case "te/soc/lightning/main":
            f_te__soc__lightning__main(b);
            break;
         case "te/soc/lightning_rain_start":
            f_te__soc__lightning_rain_start(b);
            break;
         case "te/soc/lightning_spear/target_player":
            f_te__soc__lightning_spear__target_player(b);
            break;
         case "te/soc/mid_range_attack_decider":
            f_te__soc__mid_range_attack_decider(b);
            break;
         case "te/soc/mid_range_decider":
            f_te__soc__mid_range_decider(b);
            break;
         case "te/soc/orb/main":
            f_te__soc__orb__main(b);
            break;
         case "te/soc/running_close_range_decider":
            f_te__soc__running_close_range_decider(b);
            break;
         case "te/soc/summon":
            f_te__soc__summon(b);
            break;
         case "te/soc/transition_to/to_abyss":
            f_te__soc__transition_to__to_abyss(b);
            break;
         case "te/soc/transition_to/to_gael":
            f_te__soc__transition_to__to_gael(b);
            break;
         case "te/soc/transition_to/to_heavy":
            f_te__soc__transition_to__to_heavy(b);
            break;
         case "te/soc/transition_to/to_jump_back":
            f_te__soc__transition_to__to_jump_back(b);
            break;
         case "te/soc/transition_to/to_jump_back_kamehameha":
            f_te__soc__transition_to__to_jump_back_kamehameha(b);
            break;
         case "te/soc/transition_to/to_light":
            f_te__soc__transition_to__to_light(b);
            break;
         case "te/soc/transition_to/to_lightning_jump":
            f_te__soc__transition_to__to_lightning_jump(b);
            break;
         case "te/soc/transition_to/to_lightning_smash":
            f_te__soc__transition_to__to_lightning_smash(b);
            break;
         case "te/soc/transition_to/to_nameless":
            f_te__soc__transition_to__to_nameless(b);
            break;
         case "te/soc/transition_to/to_running":
            f_te__soc__transition_to__to_running(b);
            break;
         case "te/soc/transition_to/to_special_attack":
            f_te__soc__transition_to__to_special_attack(b);
            break;
         case "te/switch_boss_mode":
            f_te__switch_boss_mode(b);
            break;
         case "te/teleport":
            f_te__teleport(b);
            break;
         case "te/teleport/aw_abyss_teleport_in":
            f_te__teleport__aw_abyss_teleport_in(b);
            break;
         case "te/teleport/aw_gael_teleport_in":
            f_te__teleport__aw_gael_teleport_in(b);
            break;
         case "te/teleport/aw_heavy_teleport_in":
            f_te__teleport__aw_heavy_teleport_in(b);
            break;
         case "te/teleport/aw_lightning_jump_teleport_in":
            f_te__teleport__aw_lightning_jump_teleport_in(b);
            break;
         case "te/teleport/soc_abyss_teleport_in":
            f_te__teleport__soc_abyss_teleport_in(b);
            break;
         case "te/teleport/soc_gael_teleport_in":
            f_te__teleport__soc_gael_teleport_in(b);
            break;
         case "te/teleport/soc_heavy_teleport_in":
            f_te__teleport__soc_heavy_teleport_in(b);
            break;
         case "te/teleport/soc_nameless_teleport_in":
            f_te__teleport__soc_nameless_teleport_in(b);
            break;
         case "te/timeskip/end":
            f_te__timeskip__end(b);
            break;
         case "te/timeskip/main":
            f_te__timeskip__main(b);
            break;
         case "te/timeskip/run":
            f_te__timeskip__run(b);
            break;
         default:
            return false;
      }

      return true;
   }

   static void f_te__aw__after_attack_close_range(CinderScript b) {
      if (b.in("abyss_watcher_number", 1, 1) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 2, 2) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 3, 3) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.fn("te/aw/close_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/aw/after_attack_mid_range");
      }

      if (b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      b.removeTag("night_orb_attack");
   }

   static void f_te__aw__after_attack_far_range(CinderScript b) {
      b.fn("te/aw/far_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/aw/transition_to/to_recovery");
      }

      if (b.in("range_type", 3, 3)) {
         b.fn("te/aw/transition_to/to_running");
      }

   }

   static void f_te__aw__after_attack_mid_range(CinderScript b) {
      b.fn("te/aw/mid_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/aw/after_attack_far_range");
      }

      if (b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

   }

   static void f_te__aw__attack_type_decider(CinderScript b) {
      b.set("rng_number", 1);
      if (b.chance(0.35D)) {
         b.set("rng_number", 2);
      }

      if (b.in("jump_meter", 2, Integer.MAX_VALUE)) {
         b.set("rng_number", 1);
      }

      if (b.in("jump_meter", 2, Integer.MAX_VALUE)) {
         b.set("jump_meter", 0);
      }

      if (b.in("rng_number", 1, 1) && b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", 2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", -2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.fn("te/aw/transition_to/to_running");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("te/aw/mid_range_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_te__aw__close_range_attack__abyss(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 4);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (b.in("rng_number", 2, 2)) {
         b.play("aw_abyss_to_running");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_abyss_to_nameless");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_abyss_to_stab");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("aw_abyss_to_gael");
      }

      if (b.in("rng_number", 6, 6)) {
         b.play("aw_abyss_recovery");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("aw_abyss_to_jump_back");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_abyss_to_light");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_abyss_to_heavy");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_abyss_to_gael");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("aw_abyss_recovery");
      }

      if (b.in("rng_number", 6, 8)) {
         b.play("aw_abyss_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__backwards(CinderScript b) {
   }

   static void f_te__aw__close_range_attack__decider(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.fn("te/aw/close_range_attack/backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.fn("te/aw/close_range_attack/running");
      }

      if (b.in("current_animation", 4, 4)) {
         b.fn("te/aw/close_range_attack/light");
      }

      if (b.in("current_animation", 5, 5)) {
         b.fn("te/aw/close_range_attack/heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.fn("te/aw/close_range_attack/abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("te/aw/close_range_attack/gael");
      }

      if (b.in("current_animation", 8, 9)) {
         b.fn("te/aw/close_range_attack/nameless");
      }

      if (b.in("current_animation", 10, 10)) {
         b.fn("te/aw/close_range_attack/kamehameha");
      }

      if (b.in("current_animation", 11, 11)) {
         b.fn("te/aw/close_range_attack/jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.fn("te/aw/close_range_attack/lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("te/aw/close_range_attack/lightning_smash");
      }

   }

   static void f_te__aw__close_range_attack__gael(CinderScript b) {
   }

   static void f_te__aw__close_range_attack__heavy(CinderScript b) {
   }

   static void f_te__aw__close_range_attack__jump_back(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_nameless");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("aw_nameless_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_nameless_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_nameless_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_nameless_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("aw_nameless_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__kamehameha(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_kamehameha");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("kamehameha_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("kamehameha_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("kamehameha_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("kamehameha_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("kamehameha_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__light(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 2);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_light");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 2, 2)) {
         b.play("aw_light_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_light_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_light_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("aw_light_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__lightning_jump(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_lightning_jump");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("aw_lightning_jump_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_lightning_jump_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_lightning_jump_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_lightning_jump_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("aw_lightning_jump_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__lightning_smash(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_lightning_smash");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("aw_lightning_smash_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_lightning_smash_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_lightning_smash_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_lightning_smash_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("aw_lightning_smash_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__nameless(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_nameless");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("aw_nameless_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_nameless_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_nameless_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_nameless_to_gael");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("aw_nameless_to_kamehameha_jump_back");
      }

      if (b.in("rng_number", 6, 8)) {
         b.play("aw_nameless_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack__running(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("aw_running");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("aw_running_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("aw_running_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("aw_running_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("aw_running_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("aw_running_to_jump_back");
      }

   }

   static void f_te__aw__close_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 5);
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.pauseClip("walking");
      b.pauseClip("running");
      b.pauseAll();
      if (b.in("previous_attack_animation", 5, 7)) {
         b.rngArg("in1", 6);
      }

      if (b.in("previous_attack_animation", 8, Integer.MAX_VALUE)) {
         b.rngArg("in1", 7);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 4) && !b.in("previous_attack_animation", 7, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      if (b.in("rng_number", 4, 4)) {
         b.set("movement_mode", 0);
      }

      if (b.in("rng_number", 8, Integer.MAX_VALUE)) {
         b.set("rng_number", 6);
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("te/aw/transition_to/to_light");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("te/aw/transition_to/to_heavy");
      }

      if (b.in("rng_number", 7, 7)) {
         b.fn("te/aw/transition_to/to_abyss");
      }

      b.add("jump_meter", 0);
      b.set("rng_number", 0);
   }

   static void f_te__aw__close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(0.1D, 5.0D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(0.1D, 5.0D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(0.1D, 5.0D, false)) {
         b.set("range_type", 1);
      }

   }

   static void f_te__aw__far_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(10.0D, 50.0D, false)) {
         b.set("range_type", 3);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(10.0D, 50.0D, false)) {
         b.set("range_type", 3);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(10.0D, 50.0D, false)) {
         b.set("range_type", 3);
      }

   }

   static void f_te__aw__fire_effect__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_te__aw__idle(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 0.075D);
      b.tpTurn(true, 0.0D, 0.0D, 0.0D, -2.0D, 0.0D, true);
   }

   static void f_te__aw__jump_back_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 8);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 10);
      }

      if (b.in("boss_phase", 1, 1) && b.in("previous_attack_animation", Integer.MIN_VALUE, 7)) {
         b.rngArg("in1", 11);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 12);
      }

      if (b.in("boss_phase", 2, 2) && b.in("previous_attack_animation", Integer.MIN_VALUE, 7)) {
         b.rngArg("in1", 13);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 7) && !b.in("previous_attack_animation", 13, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      b.set("current_animation", 4);
      if (b.in("rng_number", 8, 8)) {
         b.fn("te/aw/transition_to/to_gael");
      }

      if (b.in("rng_number", 9, 9)) {
         b.play("aw_jump_back_to_thrust");
      }

      if (b.in("rng_number", 10, 10)) {
         b.fn("te/aw/transition_to/to_nameless");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("te/aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("te/aw/transition_to/to_lightning_smash");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && !b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("te/aw/transition_to/to_jump_back_kamehameha");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_te__aw__lightning__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_te__aw__lightning_rain_start(CinderScript b) {
      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.set("lightning_meter", 150);
      }

   }

   static void f_te__aw__mid_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 8);
      if (b.in("boss_phase", 1, 2)) {
         b.rngArg("in1", 9);
      }

      if (b.in("boss_phase", 1, 2) && b.in("previous_attack_animation", Integer.MIN_VALUE, 7)) {
         b.rngArg("in1", 10);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 7) && !b.in("previous_attack_animation", 10, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      if (b.in("rng_number", 9, 9) && !b.in("previous_attack_animation", 8, 8)) {
         b.set("rng_number", 8);
      }

      if (b.in("rng_number", 9, 9) && b.in("previous_attack_animation", 8, 8)) {
         b.set("rng_number", 10);
      }

      if (b.in("rng_number", 8, 8)) {
         b.fn("te/aw/transition_to/to_gael");
      }

      if (b.in("rng_number", 10, 10)) {
         b.fn("te/aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("te/aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("te/aw/transition_to/to_lightning_smash");
      }

      if (b.in("rng_number", 11, 11)) {
         b.fn("te/aw/mid_range_attack_decider");
      }

   }

   static void f_te__aw__mid_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(0.1D, 10.0D, false)) {
         b.set("range_type", 2);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(0.1D, 10.0D, false)) {
         b.set("range_type", 2);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(0.1D, 10.0D, false)) {
         b.set("range_type", 2);
      }

   }

   static void f_te__aw__orb__main(CinderScript b) {
      if (b.in("movement_mode", 1, 1) && b.in("orb_number", Integer.MIN_VALUE, 5)) {
         b.fn("te/aw/orb/stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", Integer.MIN_VALUE, 5)) {
         b.fn("te/aw/orb/target_player");
      }

      if (b.in("movement_mode", 1, 1) && b.in("orb_number", 6, Integer.MAX_VALUE)) {
         b.fn("te/aw/orb/player_stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", 6, Integer.MAX_VALUE)) {
         b.fn("te/aw/orb/target_mob");
      }

   }

   static void f_te__aw__running_close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(0.1D, 2.5D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(0.1D, 2.5D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(0.1D, 2.5D, false)) {
         b.set("range_type", 1);
      }

   }

   static void f_te__aw__summon(CinderScript b) {
   }

   static void f_te__aw__transition_to__to_abyss(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_abyss");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_abyss");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("aw_jump_back_to_abyss");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_abyss");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("te/aw/transition/to_recovery");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_abyss");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_abyss");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_abyss");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_abyss");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_abyss");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
   }

   static void f_te__aw__transition_to__to_gael(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_gael");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_gael");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("aw_jump_back_to_gael");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_gael");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_gael");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_gael");
      }

      if (b.in("current_animation", 8, 8)) {
         b.fn("te/aw/transition/to_recovery");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_gael");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_gael");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_gael");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_gael");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.add("jump_meter", 1);
   }

   static void f_te__aw__transition_to__to_heavy(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_heavy");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_heavy");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_recovery");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_heavy");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_heavy");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_heavy");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_heavy");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_heavy");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_heavy");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
      b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__aw__transition_to__to_jump_back(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_jump_back");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_jump_back");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_jump_back");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_jump_back");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_jump_back");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_jump_back");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_jump_back");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_jump_back");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_jump_back");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__aw__transition_to__to_jump_back_kamehameha(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_jump_back");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_jump_back");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_jump_back");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_jump_back");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_jump_back");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_jump_back");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_jump_back");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_jump_back");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_jump_back");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 11);
      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.set("kamehameha_meter", 0);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__aw__transition_to__to_light(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_light");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_light");
      }

      if (b.in("current_animation", 5, 5)) {
         b.fn("te/aw/transition/to_recovery");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_light");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_light");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_light");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_light");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_light");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_light");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_light");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 5);
      b.set("previous_attack_animation", 5);
   }

   static void f_te__aw__transition_to__to_lightning_jump(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_lightning_jump");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_lightning_jump");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("aw_jump_back_to_lightning_jump");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_lightning_jump");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_lightning_jump");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_lightning_jump");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_lightning_jump");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_lightning_jump");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_lightning_jump");
      }

      if (b.in("current_animation", 12, 12)) {
         b.fn("te/aw/transition/to_recovery");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_lightning_jump");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__aw__transition_to__to_lightning_smash(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_lightning_smash");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_lightning_smash");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("aw_lightning_smash");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_lightning_smash");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_lightning_smash");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_lightning_smash");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_lightning_smash");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_lightning_smash");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_lightning_smash");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_lightning_smash");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("te/aw/transition/to_recovery");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 13);
      b.set("previous_attack_animation", 13);
   }

   static void f_te__aw__transition_to__to_nameless(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_nameless");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("aw_running_to_nameless");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("aw_jump_back_to_nameless");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_nameless");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_nameless");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_nameless");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_nameless");
      }

      if (b.in("current_animation", 9, 10)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_nameless");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_nameless");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_nameless");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.set("obstacle_detection", 3);
      b.set("movement_active", 1);
   }

   static void f_te__aw__transition_to__to_running(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 1, 1)) {
         b.play("aw_idle_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 2, 2)) {
         b.play("aw_backwards_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 5, 5)) {
         b.play("aw_light_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 8, 8)) {
         b.play("aw_gael_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_to_running");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 5, 5)) {
         b.play("aw_light_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 6, 6)) {
         b.play("aw_heavy_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 7, 7)) {
         b.play("aw_abyss_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 8, 8)) {
         b.play("aw_gael_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 9, 10)) {
         b.play("aw_nameless_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 11, 11)) {
         b.play("kamehameha_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 12, 12)) {
         b.play("aw_lightning_jump_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 13, 13)) {
         b.play("aw_lightning_smash_recovery_to_walking");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      if (b.in("boss_phase", 1, 1)) {
         b.op("recovery_health", "=", "boss_health");
      }

      b.set("range_decider_mode", 0);
      if (b.in("boss_phase", 2, 2)) {
         b.set("movement_mode", 1);
      }

      b.set("movement_active", 1);
      b.set("obstacle_detection", 4);
   }

   static void f_te__boss_death(CinderScript b) {
      b.pauseAll();
      b.play("aw_death");
      b.set("boss_phase", 0);
      b.set("movement_mode", 0);
      b.set("damage_mode", 0);
   }

   static void f_te__fire_pillar__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_te__fire_wave__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_te__night_orbs__random_height(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 3);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (b.in("rng_number", 1, 1)) {
         b.tpRel(0.0D, 3.0D, 0.0D);
      }

      if (b.in("rng_number", 2, 2)) {
         b.tpRel(0.0D, 6.0D, 0.0D);
      }

      if (b.in("rng_number", 3, 3)) {
         b.tpRel(0.0D, 9.0D, 0.0D);
      }

   }

   static void f_te__pause_all_recovery(CinderScript b) {
      b.pauseClip("gael_recovery");
      b.pauseClip("heavy_recovery");
      b.pauseClip("light_recovery");
      b.pauseClip("abyss_recovery");
      b.pauseClip("kamehameha_recovery");
      b.pauseClip("nameless_recovery");
      b.pauseClip("lightning_jump_recovery");
   }

   static void f_te__phase_change(CinderScript b) {
      b.set("combo_meter", 10000);
   }

   static void f_te__soc__after_attack_close_range(CinderScript b) {
      if (!b.targetWithin(0.0D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.fn("te/soc/close_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/soc/after_attack_mid_range");
      }

      if (b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

   }

   static void f_te__soc__after_attack_far_range(CinderScript b) {
      b.fn("te/soc/far_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("range_type", 3, 3)) {
         b.fn("te/soc/transition_to/to_running");
      }

   }

   static void f_te__soc__after_attack_mid_range(CinderScript b) {
      b.fn("te/soc/mid_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("te/soc/after_attack_far_range");
      }

      if (b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

   }

   static void f_te__soc__attack_type_decider(CinderScript b) {
      b.set("rng_number", 1);
      if (b.chance(0.5D)) {
         b.set("rng_number", 2);
      }

      if (b.in("rng_number", 1, 1) && b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", 2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", -2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.fn("te/soc/transition_to/to_running");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("te/soc/mid_range_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_te__soc__boss_death(CinderScript b) {
      b.play("death");
      b.set("boss_phase", 0);
      b.set("movement_mode", 0);
   }

   static void f_te__soc__close_range_attack__abyss(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 4);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (b.in("rng_number", 2, 2)) {
         b.play("abyss_to_running");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("abyss_to_nameless");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("abyss_to_stab");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("abyss_to_gael");
      }

      if (b.in("rng_number", 6, 6)) {
         b.play("abyss_recovery");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("abyss_to_jump_back");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("abyss_to_light");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("abyss_to_heavy");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("abyss_to_gael");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("abyss_recovery");
      }

      if (b.in("rng_number", 6, 8)) {
         b.play("abyss_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__backwards(CinderScript b) {
   }

   static void f_te__soc__close_range_attack__decider(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.fn("te/soc/close_range_attack/backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.fn("te/soc/close_range_attack/running");
      }

      if (b.in("current_animation", 4, 4)) {
         b.fn("te/soc/close_range_attack/light");
      }

      if (b.in("current_animation", 5, 5)) {
         b.fn("te/soc/close_range_attack/heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.fn("te/soc/close_range_attack/abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("te/soc/close_range_attack/gael");
      }

      if (b.in("current_animation", 8, 9)) {
         b.fn("te/soc/close_range_attack/nameless");
      }

      if (b.in("current_animation", 10, 10)) {
         b.fn("te/soc/close_range_attack/kamehameha");
      }

      if (b.in("current_animation", 11, 11)) {
         b.fn("te/soc/close_range_attack/jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.fn("te/soc/close_range_attack/lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("te/soc/close_range_attack/lightning_smash");
      }

   }

   static void f_te__soc__close_range_attack__gael(CinderScript b) {
   }

   static void f_te__soc__close_range_attack__heavy(CinderScript b) {
   }

   static void f_te__soc__close_range_attack__jump_back(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("nameless");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("nameless_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("nameless_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("nameless_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("nameless_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("nameless_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__kamehameha(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("kamehameha");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("kamehameha_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("kamehameha_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("kamehameha_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("kamehameha_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("kamehameha_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__light(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 2);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("light");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 2, 2)) {
         b.play("light_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("light_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("light_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("light_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__lightning_jump(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("lightning_jump");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("lightning_jump_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("lightning_jump_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("lightning_jump_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("lightning_jump_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("lightning_jump_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__lightning_smash(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("lightning_smash");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("lightning_smash_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("lightning_smash_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("lightning_smash_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("lightning_smash_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("lightning_smash_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__nameless(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("nameless");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("nameless_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("nameless_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("nameless_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("nameless_to_gael");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("nameless_to_kamehameha_jump_back");
      }

      if (b.in("rng_number", 6, 8)) {
         b.play("nameless_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack__running(CinderScript b) {
      b.rngArg("in", 1);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 1);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 8);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.pauseClip("running");
      b.set("movement_mode", 2);
      if (b.in("rng_number", 1, 1)) {
         b.play("running_to_light");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("running_to_heavy");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("running_to_abyss");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("running_to_gael");
      }

      if (b.in("rng_number", 5, 8)) {
         b.play("running_to_jump_back");
      }

   }

   static void f_te__soc__close_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 3);
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.pauseClip("walking");
      b.pauseClip("running");
      if (b.in("previous_attack_animation", 5, 6)) {
         b.rngArg("in1", 5);
      }

      if (b.in("previous_attack_animation", 7, Integer.MAX_VALUE)) {
         b.rngArg("in1", 6);
      }

      if (b.in("previous_attack_animation", Integer.MIN_VALUE, 4)) {
         b.rngArg("in1", 6);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 4) && !b.in("previous_attack_animation", 6, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      if (b.in("rng_number", 4, 4)) {
         b.set("movement_mode", 0);
      }

      if (b.in("rng_number", 7, Integer.MAX_VALUE)) {
         b.set("rng_number", 6);
      }

      if (b.in("rng_number", 3, 4)) {
         b.fn("te/soc/transition_to/to_jump_back");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("te/soc/transition_to/to_light");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("te/soc/transition_to/to_heavy");
      }

      if (b.in("rng_number", 7, Integer.MAX_VALUE)) {
         b.fn("te/soc/close_range_attack_decider");
      }

   }

   static void f_te__soc__close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 5.0D, true)) {
         b.set("range_type", 1);
      }

   }

   static void f_te__soc__far_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(10.0D, 50.0D, true)) {
         b.set("range_type", 3);
      }

   }

   static void f_te__soc__idle(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 0.15D);
      }

      if (b.in("boss_phase", 0, 0)) {
         b.tpTurn(true, 0.0D, 0.0D, 0.0D, -0.2D, 0.0D, true);
      }

   }

   static void f_te__soc__jump_back_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 8);
      b.rngArg("in1", 14);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.set("movement_mode", 2);
      b.set("current_animation", 4);
      if (b.in("rng_number", 8, 9)) {
         b.fn("te/soc/transition_to/to_gael");
      }

      if (b.in("rng_number", 10, 11)) {
         b.play("jump_back_to_thrust");
      }

      if (b.in("rng_number", 12, 12)) {
         b.play("jump_back_to_running_sideways_part1");
      }

      if (b.hasTag("boss_phase_2") && b.in("rng_number", 13, 14)) {
         b.play("jump_back_to_malkor_fire_cracks_combo");
      }

      if (!b.hasTag("boss_phase_2") && b.in("rng_number", 13, 14)) {
         b.fn("te/soc/jump_back_attack_decider");
      }

      if (b.in("rng_number", 15, 15)) {
         b.fn("te/soc/jump_back_attack_decider");
      }

   }

   static void f_te__soc__lightning__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_te__soc__lightning_rain_start(CinderScript b) {
      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_nl_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.set("lightning_meter", 150);
      }

   }

   static void f_te__soc__lightning_spear__target_player(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 5.0D);
      if (b.any(Sel.players().dist(0.0D, 1.5D).nearest1())) {
         b.set("detection_timer", -1);
      }

      if (!b.isVoid(false, 0.0D, 0.0D, 0.0D, "voids")) {
         b.set("detection_timer", -2);
      }

      if (b.in("detection_timer", -2, -1)) {
         b.fn("te/soc/summon_instant_lightning");
      }

      if (b.in("detection_timer", -2, -1)) {
         b.removeRig();
      }

      if (b.in("detection_timer", 25, Integer.MAX_VALUE)) {
         b.removeRig();
      }

      b.add("detection_timer", 1);
   }

   static void f_te__soc__mid_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 7);
      b.rngArg("in1", 10);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 6) && !b.in("previous_attack_animation", 13, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      if (b.in("rng_number", 7, 7)) {
         b.fn("te/timeskip");
      }

      if (b.in("rng_number", 8, 8)) {
         b.fn("te/soc/transition_to/to_gael");
      }

      if (b.in("rng_number", 9, 11)) {
         b.fn("te/soc/mid_range_attack_decider");
      }

   }

   static void f_te__soc__mid_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 15.0D, true)) {
         b.set("range_type", 2);
      }

   }

   static void f_te__soc__orb__main(CinderScript b) {
      if (b.in("movement_mode", 1, 1) && b.in("orb_number", Integer.MIN_VALUE, 7)) {
         b.fn("te/soc/orb/stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", Integer.MIN_VALUE, 7)) {
         b.fn("te/soc/orb/target_player");
      }

      if (b.in("movement_mode", 1, 1) && b.in("orb_number", 8, Integer.MAX_VALUE)) {
         b.fn("te/soc/orb/player_stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", 8, Integer.MAX_VALUE)) {
         b.fn("te/soc/orb/target_mob");
      }

   }

   static void f_te__soc__running_close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 2.5D, true)) {
         b.set("range_type", 1);
      }

   }

   static void f_te__soc__summon(CinderScript b) {
   }

   static void f_te__soc__transition_to__to_abyss(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_abyss");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_abyss");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("jump_back_to_abyss");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_abyss");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_abyss");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_abyss");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_abyss");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_abyss");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_abyss");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
   }

   static void f_te__soc__transition_to__to_gael(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_gael");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_gael");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("jump_back_to_gael");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_gael");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_gael");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_gael");
      }

      if (b.in("current_animation", 8, 8)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_gael");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_gael");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_gael");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_gael");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
   }

   static void f_te__soc__transition_to__to_heavy(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_heavy");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_heavy");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_heavy");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_heavy");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_heavy");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_heavy");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_heavy");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_heavy");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
   }

   static void f_te__soc__transition_to__to_jump_back(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_jump_back");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_jump_back");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_jump_back");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_jump_back");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_jump_back");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_jump_back");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_jump_back");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_jump_back");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_jump_back");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__soc__transition_to__to_jump_back_kamehameha(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_jump_back");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_jump_back");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_jump_back");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_jump_back");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_jump_back");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_jump_back");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_jump_back");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_jump_back");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_jump_back");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 11);
      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.set("kamehameha_meter", 0);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__soc__transition_to__to_light(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_light");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_light");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_light");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_light");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_light");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_light");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_light");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_light");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_light");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 5);
      b.set("previous_attack_animation", 5);
   }

   static void f_te__soc__transition_to__to_lightning_jump(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_lightning_jump");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_lightning_jump");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("jump_back_to_lightning_jump");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_lightning_jump");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_lightning_jump");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_lightning_jump");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_lightning_jump");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_lightning_jump");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_recovery");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_lightning_jump");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__soc__transition_to__to_lightning_smash(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_lightning_smash");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_lightning_smash");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("lightning_smash");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_lightning_smash");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_lightning_smash");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_lightning_smash");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_lightning_smash");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_lightning_smash");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_recovery");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_lightning_smash");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 13);
      b.set("previous_attack_animation", 13);
      b.sound("slb.soc.phase_change.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__soc__transition_to__to_nameless(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_nameless");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_nameless");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("jump_back_to_nameless");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_nameless");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_nameless");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_nameless");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_nameless");
      }

      if (b.in("current_animation", 9, 10)) {
         b.fn("te/soc/transition_to/to_recovery");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_nameless");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_nameless");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_nameless");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.set("obstacle_detection", 3);
      b.set("movement_active", 1);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__soc__transition_to__to_running(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 1, 1)) {
         b.play("idle_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 2, 2)) {
         b.play("backwards_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 5, 5)) {
         b.play("light_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 6, 6)) {
         b.play("heavy_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 7, 7)) {
         b.play("abyss_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 8, 8)) {
         b.play("gael_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 9, 10)) {
         b.play("nameless_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_running");
      }

      if (b.in("boss_phase", 2, 2) && b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_running");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 5, 5)) {
         b.play("light_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 6, 6)) {
         b.play("heavy_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 7, 7)) {
         b.play("abyss_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 8, 8)) {
         b.play("gael_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 9, 10)) {
         b.play("nameless_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 11, 11)) {
         b.play("kamehameha_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_recovery_to_walking");
      }

      if (b.in("boss_phase", 1, 1) && b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_recovery_to_walking");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      if (b.in("boss_phase", 1, 1)) {
         b.op("recovery_health", "=", "boss_health");
      }

      b.set("range_decider_mode", 0);
      if (b.in("boss_phase", 2, 2)) {
         b.set("movement_mode", 1);
      }

      b.set("movement_active", 1);
      b.set("obstacle_detection", 4);
   }

   static void f_te__soc__transition_to__to_special_attack(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_lightning_jump");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_lightning_jump");
      }

      if (b.in("current_animation", 4, 4)) {
         b.play("jump_back_to_lightning_jump");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_lightning_jump");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_lightning_jump");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_lightning_jump");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_lightning_jump");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_lightning_jump");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("special_attack");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_lightning_jump");
      }

      b.pauseClip("backwards");
      b.pauseClip("running");
      b.pauseClip("walking");
      b.pauseClip("aw_backwards");
      b.pauseClip("aw_running");
      b.pauseClip("aw_walking");
      b.variant("default");
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   static void f_te__switch_boss_mode(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 3, 4)) {
         b.sound("slb.soc.switch_mode", "voice", 75.0D, 0.0D, 3.0F, 0.9F);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 3, 3)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 3, 3)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 250);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 4, 4)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 4, 4)) {
         b.particle("electric_spark", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 250);
      }

      if (b.in("boss_mode", 3, 3)) {
         b.set("boss_mode", 2);
      }

      if (b.in("boss_mode", 4, 4)) {
         b.set("boss_mode", 1);
      }

   }

   static void f_te__teleport(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 4);
      b.rngRange();
      b.set("rng_number", b.rngOut());
      b.set("movement_mode", 0);
      if (b.in("rng_number", 1, 1) && b.in("boss_mode", 1, 1)) {
         b.fn("te/teleport/soc_heavy_teleport_in");
      }

      if (b.in("rng_number", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.fn("te/teleport/soc_abyss_teleport_in");
      }

      if (b.in("rng_number", 3, 3) && b.in("boss_mode", 1, 1)) {
         b.fn("te/teleport/soc_gael_teleport_in");
      }

      if (b.in("rng_number", 4, 4) && b.in("boss_mode", 1, 1)) {
         b.fn("te/teleport/soc_nameless_teleport_in");
      }

      if (b.in("rng_number", 1, 1) && b.in("boss_mode", 2, 2)) {
         b.fn("te/teleport/aw_heavy_teleport_in");
      }

      if (b.in("rng_number", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.fn("te/teleport/aw_abyss_teleport_in");
      }

      if (b.in("rng_number", 3, 3) && b.in("boss_mode", 2, 2)) {
         b.fn("te/teleport/aw_gael_teleport_in");
      }

      if (b.in("rng_number", 4, 4) && b.in("boss_mode", 2, 2)) {
         b.fn("te/teleport/aw_lightning_jump_teleport_in");
      }

      b.set("rng_number", 0);
      b.set("teleport_meter", 1);
      b.add("combo_meter", 1);
   }

   static void f_te__teleport__aw_abyss_teleport_in(CinderScript b) {
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.play("aw_abyss_teleport_in");
   }

   static void f_te__teleport__aw_gael_teleport_in(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.play("aw_gael_teleport_in");
   }

   static void f_te__teleport__aw_heavy_teleport_in(CinderScript b) {
      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
      b.play("aw_heavy_teleport_in");
   }

   static void f_te__teleport__aw_lightning_jump_teleport_in(CinderScript b) {
      b.play("aw_lightning_jump_teleport_in");
   }

   static void f_te__teleport__soc_abyss_teleport_in(CinderScript b) {
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.play("abyss_teleport_in");
   }

   static void f_te__teleport__soc_gael_teleport_in(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.set("movement_mode", 2);
      b.play("gael_teleport_in");
   }

   static void f_te__teleport__soc_heavy_teleport_in(CinderScript b) {
      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
      b.play("heavy_teleport_in");
   }

   static void f_te__teleport__soc_nameless_teleport_in(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.set("obstacle_detection", 3);
      b.set("movement_active", 1);
      b.play("nameless_teleport_in");
   }

   static void f_te__timeskip__end(CinderScript b) {
   }

   static void f_te__timeskip__main(CinderScript b) {
   }

   static void f_te__timeskip__run(CinderScript b) {
   }
}
