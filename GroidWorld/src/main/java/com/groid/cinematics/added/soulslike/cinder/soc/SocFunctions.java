package com.groid.cinematics.added.soulslike.cinder.soc;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;

public final class SocFunctions {
   private SocFunctions() {
   }

   public static boolean call(CinderScript b, String name) {
      switch (name) {
         case "soc/after_attack_close_range":
            f_soc__after_attack_close_range(b);
            break;
         case "soc/after_attack_far_range":
            f_soc__after_attack_far_range(b);
            break;
         case "soc/after_attack_mid_range":
            f_soc__after_attack_mid_range(b);
            break;
         case "soc/attack_type_decider":
            f_soc__attack_type_decider(b);
            break;
         case "soc/boss_death":
            f_soc__boss_death(b);
            break;
         case "soc/close_range_attack/abyss":
            f_soc__close_range_attack__abyss(b);
            break;
         case "soc/close_range_attack/backwards":
            f_soc__close_range_attack__backwards(b);
            break;
         case "soc/close_range_attack/decider":
            f_soc__close_range_attack__decider(b);
            break;
         case "soc/close_range_attack/gael":
            f_soc__close_range_attack__gael(b);
            break;
         case "soc/close_range_attack/heavy":
            f_soc__close_range_attack__heavy(b);
            break;
         case "soc/close_range_attack/jump_back":
            f_soc__close_range_attack__jump_back(b);
            break;
         case "soc/close_range_attack/kamehameha":
            f_soc__close_range_attack__kamehameha(b);
            break;
         case "soc/close_range_attack/light":
            f_soc__close_range_attack__light(b);
            break;
         case "soc/close_range_attack/lightning_jump":
            f_soc__close_range_attack__lightning_jump(b);
            break;
         case "soc/close_range_attack/lightning_smash":
            f_soc__close_range_attack__lightning_smash(b);
            break;
         case "soc/close_range_attack/nameless":
            f_soc__close_range_attack__nameless(b);
            break;
         case "soc/close_range_attack/running":
            f_soc__close_range_attack__running(b);
            break;
         case "soc/close_range_attack_decider":
            f_soc__close_range_attack_decider(b);
            break;
         case "soc/close_range_decider":
            f_soc__close_range_decider(b);
            break;
         case "soc/far_range_decider":
            f_soc__far_range_decider(b);
            break;
         case "soc/idle":
            f_soc__idle(b);
            break;
         case "soc/jump_back_attack_decider":
            f_soc__jump_back_attack_decider(b);
            break;
         case "soc/lightning/main":
            f_soc__lightning__main(b);
            break;
         case "soc/lightning_rain_start":
            f_soc__lightning_rain_start(b);
            break;
         case "soc/main":
            f_soc__main(b);
            break;
         case "soc/mid_range_attack_decider":
            f_soc__mid_range_attack_decider(b);
            break;
         case "soc/mid_range_decider":
            f_soc__mid_range_decider(b);
            break;
         case "soc/orb/main":
            f_soc__orb__main(b);
            break;
         case "soc/running_close_range_decider":
            f_soc__running_close_range_decider(b);
            break;
         case "soc/summon":
            f_soc__summon(b);
            break;
         case "soc/transition_to/to_abyss":
            f_soc__transition_to__to_abyss(b);
            break;
         case "soc/transition_to/to_gael":
            f_soc__transition_to__to_gael(b);
            break;
         case "soc/transition_to/to_heavy":
            f_soc__transition_to__to_heavy(b);
            break;
         case "soc/transition_to/to_jump_back":
            f_soc__transition_to__to_jump_back(b);
            break;
         case "soc/transition_to/to_jump_back_kamehameha":
            f_soc__transition_to__to_jump_back_kamehameha(b);
            break;
         case "soc/transition_to/to_light":
            f_soc__transition_to__to_light(b);
            break;
         case "soc/transition_to/to_lightning_jump":
            f_soc__transition_to__to_lightning_jump(b);
            break;
         case "soc/transition_to/to_lightning_smash":
            f_soc__transition_to__to_lightning_smash(b);
            break;
         case "soc/transition_to/to_nameless":
            f_soc__transition_to__to_nameless(b);
            break;
         case "soc/transition_to/to_running":
            f_soc__transition_to__to_running(b);
            break;
         default:
            return false;
      }

      return true;
   }

   static void f_soc__after_attack_close_range(CinderScript b) {
      if (!b.targetWithin(0.0D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.fn("soc/close_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("soc/after_attack_mid_range");
      }

      if (b.in("range_type", 1, 1)) {
         b.fn("soc/close_range_attack_decider");
      }

   }

   static void f_soc__after_attack_far_range(CinderScript b) {
      b.fn("soc/far_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("soc/transition_to/to_recovery");
      }

      if (b.in("range_type", 3, 3)) {
         b.fn("soc/transition_to/to_running");
      }

   }

   static void f_soc__after_attack_mid_range(CinderScript b) {
      b.fn("soc/mid_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("soc/after_attack_far_range");
      }

      if (b.in("range_type", 2, 2)) {
         b.fn("soc/attack_type_decider");
      }

   }

   static void f_soc__attack_type_decider(CinderScript b) {
      b.set("rng_number", 1);
      if (b.in("boss_phase", 1, 1) && b.chance(0.35D)) {
         b.set("rng_number", 2);
      }

      if (b.in("boss_phase", 2, 2) && b.chance(0.15D)) {
         b.set("rng_number", 2);
      }

      if (b.in("rng_number", 1, 1) && b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", 2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", -2);
      }

      if (b.in("rng_number", 1, 1) && !b.in("current_animation", 3, 3)) {
         b.fn("soc/transition_to/to_running");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("soc/mid_range_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_soc__boss_death(CinderScript b) {
      b.pauseAll();
      b.play("death");
      b.set("boss_phase", 0);
      b.set("movement_mode", 0);
   }

   static void f_soc__close_range_attack__abyss(CinderScript b) {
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

   static void f_soc__close_range_attack__backwards(CinderScript b) {
   }

   static void f_soc__close_range_attack__decider(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.fn("soc/close_range_attack/backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.fn("soc/close_range_attack/running");
      }

      if (b.in("current_animation", 4, 4)) {
         b.fn("soc/close_range_attack/light");
      }

      if (b.in("current_animation", 5, 5)) {
         b.fn("soc/close_range_attack/heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.fn("soc/close_range_attack/abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("soc/close_range_attack/gael");
      }

      if (b.in("current_animation", 8, 9)) {
         b.fn("soc/close_range_attack/nameless");
      }

      if (b.in("current_animation", 10, 10)) {
         b.fn("soc/close_range_attack/kamehameha");
      }

      if (b.in("current_animation", 11, 11)) {
         b.fn("soc/close_range_attack/jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.fn("soc/close_range_attack/lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("soc/close_range_attack/lightning_smash");
      }

   }

   static void f_soc__close_range_attack__gael(CinderScript b) {
   }

   static void f_soc__close_range_attack__heavy(CinderScript b) {
   }

   static void f_soc__close_range_attack__jump_back(CinderScript b) {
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

   static void f_soc__close_range_attack__kamehameha(CinderScript b) {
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

   static void f_soc__close_range_attack__light(CinderScript b) {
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

   static void f_soc__close_range_attack__lightning_jump(CinderScript b) {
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

   static void f_soc__close_range_attack__lightning_smash(CinderScript b) {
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

   static void f_soc__close_range_attack__nameless(CinderScript b) {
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

   static void f_soc__close_range_attack__running(CinderScript b) {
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

   static void f_soc__close_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 4);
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

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 4, 4)) {
         b.fn("soc/transition_to/to_jump_back");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 4, 4) && b.chance(0.35D)) {
         b.fn("soc/close_range_attack_decider");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 4, 4)) {
         b.fn("soc/transition_to/to_jump_back");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("soc/transition_to/to_light");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("soc/transition_to/to_heavy");
      }

      b.set("rng_number", 0);
   }

   static void f_soc__close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 5.0D, true)) {
         b.set("range_type", 1);
      }

   }

   static void f_soc__far_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(10.0D, 50.0D, true)) {
         b.set("range_type", 3);
      }

   }

   static void f_soc__idle(CinderScript b) {
   }

   static void f_soc__jump_back_attack_decider(CinderScript b) {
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
         b.fn("soc/transition_to/to_gael");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 9, 9)) {
         b.play("jump_back_to_thrust");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 9, 9)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 10, 10)) {
         b.fn("soc/transition_to/to_nameless");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 10, 10)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("soc/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("soc/transition_to/to_lightning_smash");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && !b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("soc/transition_to/to_jump_back_kamehameha");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.fn("soc/jump_back_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_soc__lightning__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_soc__lightning_rain_start(CinderScript b) {
      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.effectRig("slb_lightning");
      }

      if (!b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.set("lightning_meter", 150);
      }

   }

   static void f_soc__main(CinderScript b) {
      b.removeTag("aj.slb_soc.disable_command_keyframes");
      if (b.in("obstacle_detection", 1, 1) && !b.isVoid(true, 0.0D, 3.0D, 2.5D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 1, 1) && !b.isVoid(true, 0.0D, 3.0D, 1.0D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 2, 2) && !b.isVoid(true, 0.0D, 3.0D, -2.5D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 2, 2) && !b.isVoid(true, 0.0D, 3.0D, -1.0D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 3, 3) && !b.isVoid(true, -2.5D, 3.0D, 0.0D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 3, 3) && !b.isVoid(true, -1.0D, 3.0D, 0.0D, "voids_except_light")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 4, 4) && !b.isVoid(true, 0.0D, 3.0D, 2.5D, "voids")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 4, 4) && !b.isVoid(true, 0.0D, 3.0D, 1.0D, "voids")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 5, 5) && !b.isVoid(true, 0.0D, 3.0D, -2.5D, "voids")) {
         b.set("movement_active", 0);
      }

      if (b.in("obstacle_detection", 5, 5) && !b.isVoid(true, 0.0D, 3.0D, -1.0D, "voids")) {
         b.set("movement_active", 0);
      }

      if (b.in("movement_mode", 0, 0)) {
         b.fn("soc/idle");
      }

      if (b.in("movement_mode", 1, 1)) {
         b.fn("soc/running_to_target");
      }

      if (b.in("movement_mode", 2, 2)) {
         b.fn("soc/facing_target");
      }

      if (b.in("movement_mode", 3, 3)) {
         b.fn("soc/walking_backwards");
      }

      if (b.in("movement_mode", 4, 4)) {
         b.fn("soc/phase_change_shockwave");
      }

      if (b.in("movement_mode", 5, 6)) {
         b.fn("soc/shooting_kamehameha");
      }

      if (b.in("damage_mode", 1, 1)) {
         b.fn("soc/damage/abyss");
      }

      if (b.in("damage_mode", 2, 2)) {
         b.fn("soc/damage/thrust");
      }

      if (!b.in("jump_animation", 1, 1) && b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.in("jump_animation", 1, 1) && !b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (!b.in("jump_animation", 1, 1) && b.isVoid(false, 0.0D, -0.25D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.25D, 0.0D);
      }

      if (!b.in("jump_animation", 1, 1) && !b.isVoid(false, 0.0D, 0.25D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.25D, 0.0D);
      }

      if (!b.in("jump_animation", 1, 1) && b.isVoid(false, 0.0D, -0.25D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.25D, 0.0D);
      }

      if (!b.in("jump_animation", 1, 1) && !b.isVoid(false, 0.0D, 0.25D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.25D, 0.0D);
      }

      if (b.in("jump_to_marker", 1, 1)) {
         b.fn("soc/jump_to_marker");
      }

      b.sub("bossbar_timer", 1);
      if (!b.in("bossbar_timer", 1, Integer.MAX_VALUE)) {
         b.fn("soc/update_bossbar");
      }

      if (b.in("lightning_meter", 1, Integer.MAX_VALUE)) {
         b.fn("soc/lightning_rain");
      }

      if (b.in("music_timer", 1, Integer.MAX_VALUE)) {
         b.sub("music_timer", 1);
      }

      if (b.in("music_timer", 0, 0)) {
         b.stopSound("record", "");
      }

      if (b.in("music_timer", 0, 0) && b.in("boss_phase", 1, 1)) {
         b.sound("slb.soc.music.1", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      }

      if (b.in("music_timer", 0, 0) && b.in("boss_phase", 2, 2)) {
         b.sound("slb.soc.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      }

      if (b.in("music_timer", 0, 0)) {
         b.set("music_timer", 6040);
      }

   }

   static void f_soc__mid_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 7);
      if (b.in("boss_phase", 1, 1)) {
         b.rngArg("in1", 10);
      }

      if (b.in("boss_phase", 1, 1) && b.in("previous_attack_animation", Integer.MIN_VALUE, 6)) {
         b.rngArg("in1", 11);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.rngArg("in1", 12);
      }

      if (b.in("boss_phase", 2, 2) && b.in("previous_attack_animation", Integer.MIN_VALUE, 6)) {
         b.rngArg("in1", 13);
      }

      b.rngRange();
      b.set("rng_number", b.rngOut());
      if (!b.in("previous_attack_animation", Integer.MIN_VALUE, 6) && !b.in("previous_attack_animation", 13, Integer.MAX_VALUE) && b.get("rng_number") >= b.get("previous_attack_animation")) {
         b.add("rng_number", 1);
      }

      b.set("movement_mode", 2);
      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 7, 7)) {
         b.fn("soc/transition_to/to_abyss");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 7, 7)) {
         b.fn("soc/mid_range_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 10, 10)) {
         b.fn("soc/transition_to/to_nameless");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 10, 10)) {
         b.fn("soc/mid_range_attack_decider");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("soc/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("soc/transition_to/to_lightning_smash");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.fn("soc/mid_range_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && !b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("soc/mid_range_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("soc/transition_to/to_jump_back_kamehameha");
      }

      if (b.in("rng_number", 8, 8)) {
         b.fn("soc/mid_range_attack_decider");
      }

      if (b.in("rng_number", 9, 9)) {
         b.fn("soc/mid_range_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_soc__mid_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 10.0D, true)) {
         b.set("range_type", 2);
      }

   }

   static void f_soc__orb__main(CinderScript b) {
      if (b.in("movement_mode", 1, 1) && b.in("orb_number", Integer.MIN_VALUE, 7)) {
         b.fn("soc/orb/stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", Integer.MIN_VALUE, 7)) {
         b.fn("soc/orb/target_player");
      }

      if (b.in("movement_mode", 1, 1) && b.in("orb_number", 8, Integer.MAX_VALUE)) {
         b.fn("soc/orb/player_stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", 8, Integer.MAX_VALUE)) {
         b.fn("soc/orb/target_mob");
      }

   }

   static void f_soc__running_close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.targetWithin(0.0D, 2.5D, true)) {
         b.set("range_type", 1);
      }

   }

   static void f_soc__summon(CinderScript b) {
   }

   static void f_soc__transition_to__to_abyss(CinderScript b) {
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
   }

   static void f_soc__transition_to__to_gael(CinderScript b) {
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
   }

   static void f_soc__transition_to__to_heavy(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_heavy");
      }

      if (b.in("current_animation", 3, 3)) {
         b.play("running_to_heavy");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("heavy");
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
      b.sound("slb.soc.heavy.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_jump_back(CinderScript b) {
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_jump_back_kamehameha(CinderScript b) {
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 11);
      b.set("movement_mode", 0);
      b.set("obstacle_detection", 2);
      b.set("movement_active", 1);
      b.set("kamehameha_meter", 0);
      b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_light(CinderScript b) {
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

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 5);
      b.set("previous_attack_animation", 5);
      b.sound("slb.soc.light.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_lightning_jump(CinderScript b) {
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

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_lightning_jump");
      }

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_lightning_smash(CinderScript b) {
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

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_lightning_smash");
      }

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 13);
      b.set("previous_attack_animation", 13);
      b.sound("slb.soc.phase_change.4", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_nameless(CinderScript b) {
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

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_nameless");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_nameless");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_nameless");
      }

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.set("obstacle_detection", 3);
      b.set("movement_active", 1);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_soc__transition_to__to_running(CinderScript b) {
      if (b.in("current_animation", 1, 1)) {
         b.play("idle_to_running");
      }

      if (b.in("current_animation", 2, 2)) {
         b.play("backwards_to_running");
      }

      if (b.in("current_animation", 5, 5)) {
         b.play("light_to_running");
      }

      if (b.in("current_animation", 6, 6)) {
         b.play("heavy_to_running");
      }

      if (b.in("current_animation", 7, 7)) {
         b.play("abyss_to_running");
      }

      if (b.in("current_animation", 8, 8)) {
         b.play("gael_to_running");
      }

      if (b.in("current_animation", 9, 10)) {
         b.play("nameless_to_running");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("kamehameha_to_running");
      }

      if (b.in("current_animation", 12, 12)) {
         b.play("lightning_jump_to_running");
      }

      if (b.in("current_animation", 13, 13)) {
         b.play("lightning_smash_to_running");
      }

      if (b.in("current_animation", 2, 2)) {
         b.pauseClip("backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.pauseClip("running");
      }

      b.set("range_decider_mode", 0);
      b.set("movement_mode", 1);
      b.set("movement_active", 1);
      b.set("obstacle_detection", 4);
   }
}
