package com.groid.cinematics.added.soulslike.cinder.aw;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;

public final class AwFunctions {
   private AwFunctions() {
   }

   public static boolean call(CinderScript b, String name) {
      switch (name) {
         case "aw/advancement_tag":
            f_aw__advancement_tag(b);
            break;
         case "aw/after_attack_close_range":
            f_aw__after_attack_close_range(b);
            break;
         case "aw/after_attack_far_range":
            f_aw__after_attack_far_range(b);
            break;
         case "aw/after_attack_mid_range":
            f_aw__after_attack_mid_range(b);
            break;
         case "aw/attack_type_decider":
            f_aw__attack_type_decider(b);
            break;
         case "aw/close_range_attack/abyss":
            f_aw__close_range_attack__abyss(b);
            break;
         case "aw/close_range_attack/backwards":
            f_aw__close_range_attack__backwards(b);
            break;
         case "aw/close_range_attack/decider":
            f_aw__close_range_attack__decider(b);
            break;
         case "aw/close_range_attack/gael":
            f_aw__close_range_attack__gael(b);
            break;
         case "aw/close_range_attack/heavy":
            f_aw__close_range_attack__heavy(b);
            break;
         case "aw/close_range_attack/jump_back":
            f_aw__close_range_attack__jump_back(b);
            break;
         case "aw/close_range_attack/kamehameha":
            f_aw__close_range_attack__kamehameha(b);
            break;
         case "aw/close_range_attack/light":
            f_aw__close_range_attack__light(b);
            break;
         case "aw/close_range_attack/lightning_jump":
            f_aw__close_range_attack__lightning_jump(b);
            break;
         case "aw/close_range_attack/lightning_smash":
            f_aw__close_range_attack__lightning_smash(b);
            break;
         case "aw/close_range_attack/nameless":
            f_aw__close_range_attack__nameless(b);
            break;
         case "aw/close_range_attack/running":
            f_aw__close_range_attack__running(b);
            break;
         case "aw/close_range_attack_decider":
            f_aw__close_range_attack_decider(b);
            break;
         case "aw/close_range_decider":
            f_aw__close_range_decider(b);
            break;
         case "aw/far_range_decider":
            f_aw__far_range_decider(b);
            break;
         case "aw/fire_effect/main":
            f_aw__fire_effect__main(b);
            break;
         case "aw/idle":
            f_aw__idle(b);
            break;
         case "aw/jump_back_attack_decider":
            f_aw__jump_back_attack_decider(b);
            break;
         case "aw/lightning/main":
            f_aw__lightning__main(b);
            break;
         case "aw/lightning_rain_start":
            f_aw__lightning_rain_start(b);
            break;
         case "aw/mid_range_attack_decider":
            f_aw__mid_range_attack_decider(b);
            break;
         case "aw/mid_range_decider":
            f_aw__mid_range_decider(b);
            break;
         case "aw/orb/main":
            f_aw__orb__main(b);
            break;
         case "aw/running_close_range_decider":
            f_aw__running_close_range_decider(b);
            break;
         case "aw/summon":
            f_aw__summon(b);
            break;
         case "aw/transition_to/to_abyss":
            f_aw__transition_to__to_abyss(b);
            break;
         case "aw/transition_to/to_gael":
            f_aw__transition_to__to_gael(b);
            break;
         case "aw/transition_to/to_heavy":
            f_aw__transition_to__to_heavy(b);
            break;
         case "aw/transition_to/to_jump_back":
            f_aw__transition_to__to_jump_back(b);
            break;
         case "aw/transition_to/to_jump_back_kamehameha":
            f_aw__transition_to__to_jump_back_kamehameha(b);
            break;
         case "aw/transition_to/to_light":
            f_aw__transition_to__to_light(b);
            break;
         case "aw/transition_to/to_lightning_jump":
            f_aw__transition_to__to_lightning_jump(b);
            break;
         case "aw/transition_to/to_lightning_smash":
            f_aw__transition_to__to_lightning_smash(b);
            break;
         case "aw/transition_to/to_nameless":
            f_aw__transition_to__to_nameless(b);
            break;
         case "aw/transition_to/to_running":
            f_aw__transition_to__to_running(b);
            break;
         default:
            return false;
      }

      return true;
   }

   static void f_aw__advancement_tag(CinderScript b) {
      b.addTag("defeated_abyss_watchers");
   }

   static void f_aw__after_attack_close_range(CinderScript b) {
      if (b.in("abyss_watcher_number", 1, 1) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 2, 2) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 3, 3) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.fn("aw/close_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("aw/after_attack_mid_range");
      }

      if (b.in("range_type", 1, 1)) {
         b.fn("aw/close_range_attack_decider");
      }

   }

   static void f_aw__after_attack_far_range(CinderScript b) {
      b.fn("aw/far_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("aw/transition_to/to_recovery");
      }

      if (b.in("range_type", 3, 3)) {
         b.fn("aw/transition_to/to_running");
      }

   }

   static void f_aw__after_attack_mid_range(CinderScript b) {
      b.fn("aw/mid_range_decider");
      if (b.in("range_type", 0, 0)) {
         b.fn("aw/after_attack_far_range");
      }

      if (b.in("range_type", 2, 2)) {
         b.fn("aw/attack_type_decider");
      }

   }

   static void f_aw__attack_type_decider(CinderScript b) {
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
         b.fn("aw/transition_to/to_running");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("aw/mid_range_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_aw__close_range_attack__abyss(CinderScript b) {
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

   static void f_aw__close_range_attack__backwards(CinderScript b) {
   }

   static void f_aw__close_range_attack__decider(CinderScript b) {
      if (b.in("current_animation", 2, 2)) {
         b.fn("aw/close_range_attack/backwards");
      }

      if (b.in("current_animation", 3, 3)) {
         b.fn("aw/close_range_attack/running");
      }

      if (b.in("current_animation", 4, 4)) {
         b.fn("aw/close_range_attack/light");
      }

      if (b.in("current_animation", 5, 5)) {
         b.fn("aw/close_range_attack/heavy");
      }

      if (b.in("current_animation", 6, 6)) {
         b.fn("aw/close_range_attack/abyss");
      }

      if (b.in("current_animation", 7, 7)) {
         b.fn("aw/close_range_attack/gael");
      }

      if (b.in("current_animation", 8, 9)) {
         b.fn("aw/close_range_attack/nameless");
      }

      if (b.in("current_animation", 10, 10)) {
         b.fn("aw/close_range_attack/kamehameha");
      }

      if (b.in("current_animation", 11, 11)) {
         b.fn("aw/close_range_attack/jump_back");
      }

      if (b.in("current_animation", 12, 12)) {
         b.fn("aw/close_range_attack/lightning_jump");
      }

      if (b.in("current_animation", 13, 13)) {
         b.fn("aw/close_range_attack/lightning_smash");
      }

   }

   static void f_aw__close_range_attack__gael(CinderScript b) {
   }

   static void f_aw__close_range_attack__heavy(CinderScript b) {
   }

   static void f_aw__close_range_attack__jump_back(CinderScript b) {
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

   static void f_aw__close_range_attack__kamehameha(CinderScript b) {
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

   static void f_aw__close_range_attack__light(CinderScript b) {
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

   static void f_aw__close_range_attack__lightning_jump(CinderScript b) {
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

   static void f_aw__close_range_attack__lightning_smash(CinderScript b) {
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

   static void f_aw__close_range_attack__nameless(CinderScript b) {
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

   static void f_aw__close_range_attack__running(CinderScript b) {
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

   static void f_aw__close_range_attack_decider(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("range_decider_mode", 0);
      b.rngArg("in", 5);
      b.pauseClip("running");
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
         b.fn("aw/transition_to/to_light");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("aw/transition_to/to_heavy");
      }

      if (b.in("rng_number", 7, 7)) {
         b.fn("aw/transition_to/to_abyss");
      }

      b.add("jump_meter", 0);
      b.set("rng_number", 0);
   }

   static void f_aw__close_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(0.1D, 3.75D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(0.1D, 3.75D, false)) {
         b.set("range_type", 1);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(0.1D, 3.75D, false)) {
         b.set("range_type", 1);
      }

   }

   static void f_aw__far_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(7.5D, 50.0D, false)) {
         b.set("range_type", 3);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(7.5D, 50.0D, false)) {
         b.set("range_type", 3);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(7.5D, 50.0D, false)) {
         b.set("range_type", 3);
      }

   }

   static void f_aw__fire_effect__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_aw__idle(CinderScript b) {
   }

   static void f_aw__jump_back_attack_decider(CinderScript b) {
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
         b.fn("aw/transition_to/to_gael");
      }

      if (b.in("rng_number", 9, 9)) {
         b.play("jump_back_to_thrust");
      }

      if (b.in("rng_number", 10, 10)) {
         b.fn("aw/transition_to/to_nameless");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("aw/transition_to/to_lightning_smash");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && !b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("aw/jump_back_attack_decider");
      }

      if (b.in("boss_phase", 1, 1) && b.in("rng_number", 11, 11) && b.in("kamehameha_meter", 9, Integer.MAX_VALUE)) {
         b.fn("aw/transition_to/to_jump_back_kamehameha");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.fn("aw/jump_back_attack_decider");
      }

      b.set("rng_number", 0);
   }

   static void f_aw__lightning__main(CinderScript b) {
      b.sub("lightning_meter", 1);
      if (b.in("lightning_meter", 1, 1)) {
         b.removeRig();
      }

   }

   static void f_aw__lightning_rain_start(CinderScript b) {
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

   static void f_aw__mid_range_attack_decider(CinderScript b) {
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
         b.fn("aw/transition_to/to_gael");
      }

      if (b.in("rng_number", 10, 10)) {
         b.fn("aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 12, 12)) {
         b.fn("aw/transition_to/to_lightning_jump");
      }

      if (b.in("rng_number", 13, 13)) {
         b.fn("aw/transition_to/to_lightning_smash");
      }

      if (b.in("rng_number", 11, 11)) {
         b.fn("aw/mid_range_attack_decider");
      }

   }

   static void f_aw__mid_range_decider(CinderScript b) {
      b.set("range_type", 0);
      if (b.in("abyss_watcher_number", 1, 1) && b.targetWithin(0.1D, 7.5D, false)) {
         b.set("range_type", 2);
      }

      if (b.in("abyss_watcher_number", 2, 2) && b.targetWithin(0.1D, 7.5D, false)) {
         b.set("range_type", 2);
      }

      if (b.in("abyss_watcher_number", 3, 3) && b.targetWithin(0.1D, 7.5D, false)) {
         b.set("range_type", 2);
      }

   }

   static void f_aw__orb__main(CinderScript b) {
      if (b.in("movement_mode", 1, 1) && b.in("orb_number", Integer.MIN_VALUE, 5)) {
         b.fn("aw/orb/stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", Integer.MIN_VALUE, 5)) {
         b.fn("aw/orb/target_player");
      }

      if (b.in("movement_mode", 1, 1) && b.in("orb_number", 6, Integer.MAX_VALUE)) {
         b.fn("aw/orb/player_stay");
      }

      if (b.in("movement_mode", 2, 2) && b.in("orb_number", 6, Integer.MAX_VALUE)) {
         b.fn("aw/orb/target_mob");
      }

   }

   static void f_aw__running_close_range_decider(CinderScript b) {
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

   static void f_aw__summon(CinderScript b) {
   }

   static void f_aw__transition_to__to_abyss(CinderScript b) {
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

   static void f_aw__transition_to__to_gael(CinderScript b) {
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
      b.add("jump_meter", 1);
   }

   static void f_aw__transition_to__to_heavy(CinderScript b) {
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
      b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_aw__transition_to__to_jump_back(CinderScript b) {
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
   }

   static void f_aw__transition_to__to_jump_back_kamehameha(CinderScript b) {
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
   }

   static void f_aw__transition_to__to_light(CinderScript b) {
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
   }

   static void f_aw__transition_to__to_lightning_jump(CinderScript b) {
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

      b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   static void f_aw__transition_to__to_lightning_smash(CinderScript b) {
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
   }

   static void f_aw__transition_to__to_nameless(CinderScript b) {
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
   }

   static void f_aw__transition_to__to_running(CinderScript b) {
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
