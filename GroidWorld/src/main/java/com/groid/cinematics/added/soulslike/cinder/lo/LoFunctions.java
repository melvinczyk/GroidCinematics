package com.groid.cinematics.added.soulslike.cinder.lo;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;

public final class LoFunctions {
   private LoFunctions() {
   }

   public static boolean call(CinderScript b, String name) {
      switch (name) {
         case "lothran/advancement_tag":
            f_lothran__advancement_tag(b);
            break;
         case "lothran/idle_end_decider":
            f_lothran__idle_end_decider(b);
            break;
         case "lothran/left_followup_swing_attack_decider":
            f_lothran__left_followup_swing_attack_decider(b);
            break;
         case "lothran/outdated_attacks/swing/run":
            f_lothran__outdated_attacks__swing__run(b);
            break;
         case "lothran/outdated_slam_attack_decider/attack_decider":
            f_lothran__outdated_slam_attack_decider__attack_decider(b);
            break;
         case "lothran/outdated_slam_attack_decider/both":
            f_lothran__outdated_slam_attack_decider__both(b);
            break;
         case "lothran/outdated_slam_attack_decider/close":
            f_lothran__outdated_slam_attack_decider__close(b);
            break;
         case "lothran/outdated_slam_attack_decider/far":
            f_lothran__outdated_slam_attack_decider__far(b);
            break;
         case "lothran/outdated_slam_attack_decider/rng_close":
            f_lothran__outdated_slam_attack_decider__rng_close(b);
            break;
         case "lothran/outdated_slam_attack_decider/rng_far":
            f_lothran__outdated_slam_attack_decider__rng_far(b);
            break;
         case "lothran/outdated_swing_attack_decider/attack_decider":
            f_lothran__outdated_swing_attack_decider__attack_decider(b);
            break;
         case "lothran/outdated_swing_attack_decider/both":
            f_lothran__outdated_swing_attack_decider__both(b);
            break;
         case "lothran/outdated_swing_attack_decider/close":
            f_lothran__outdated_swing_attack_decider__close(b);
            break;
         case "lothran/outdated_swing_attack_decider/far":
            f_lothran__outdated_swing_attack_decider__far(b);
            break;
         case "lothran/outdated_swing_attack_decider/rng_close":
            f_lothran__outdated_swing_attack_decider__rng_close(b);
            break;
         case "lothran/outdated_swing_attack_decider/rng_far":
            f_lothran__outdated_swing_attack_decider__rng_far(b);
            break;
         case "lothran/rng_plus_1":
            f_lothran__rng_plus_1(b);
            break;
         case "lothran/rng_plus_2":
            f_lothran__rng_plus_2(b);
            break;
         case "lothran/slam_attack_decider":
            f_lothran__slam_attack_decider(b);
            break;
         case "lothran/swing_attack_decider":
            f_lothran__swing_attack_decider(b);
            break;
         case "lothran/teleport":
            f_lothran__teleport(b);
            break;
         case "lothran/third_phase_cutscene/init":
            f_lothran__third_phase_cutscene__init(b);
            break;
         default:
            return false;
      }

      return true;
   }

   static void f_lothran__advancement_tag(CinderScript b) {
      b.addTag("defeated_lothric");
   }

   static void f_lothran__idle_end_decider(CinderScript b) {
      if (b.in("range_type", 1, 3) && b.in("boss_phase", 1, 1)) {
         b.play("idle_end_tp_away");
      }

      b.set("range_type", 0);
   }

   static void f_lothran__left_followup_swing_attack_decider(CinderScript b) {
      if (b.in("combo_meter", Integer.MIN_VALUE, 3) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("rng_number", -1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 3);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 2, 3)) {
         b.set("rng_number", 7);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2)) {
         b.set("rng_number", 5);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 1) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_2");
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.rngArg("in", 2);
      }

      if (b.in("combo_meter", 4, 4) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 4);
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 7);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngRange();
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.set("rng_number", b.rngOut());
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3) && b.in("rng_number", 5, Integer.MAX_VALUE)) {
         b.add("rng_number", 5);
      }

      if (b.in("range_type", 0, 0) && b.in("boss_phase", 1, 2)) {
         b.play("over_head");
      }

      if (b.in("range_type", 0, 0) && b.in("boss_phase", 3, 3)) {
         b.play("fast_over_head");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 1, 1)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 2, 2)) {
         b.play("tp_in_swing_attack");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 3, 3)) {
         b.play("tp_in_over_head");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 4, 4)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 1, 1)) {
         b.play("fast_tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 2, 2)) {
         b.play("fast_tp_in_swing_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 3, 3)) {
         b.play("fast_tp_in_over_head");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 4, 4)) {
         b.play("fast_tp_in_slam_down");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 5, 5)) {
         b.play("heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 5, 5)) {
         b.play("fast_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 6, 6)) {
         b.play("swing_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 6, 6)) {
         b.play("fast_swing_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 7, 7)) {
         b.play("direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 7, 7)) {
         b.play("fast_direct_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 10, 10)) {
         b.play("tp_in_above_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.play("tp_in_direct_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 12, 12)) {
         b.play("light_wave");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 10, 10)) {
         b.play("fast_tp_in_above_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 11, 11)) {
         b.play("fast_tp_in_direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 12, 12)) {
         b.play("fast_light_wave");
      }

      b.set("rng_number", 0);
      b.set("range_type", 0);
      b.add("spinning_meter", 1);
      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 0);
      }

   }

   static void f_lothran__outdated_attacks__swing__run(CinderScript b) {
   }

   static void f_lothran__outdated_slam_attack_decider__attack_decider(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && !b.any(Sel.players().limit(1).dist(3.1D, 25.0D))) {
         b.set("range_type", 3);
      }

      if (b.in("boss_phase", 1, 1) && b.any(Sel.players().limit(1).dist(0.0D, 3.0D))) {
         b.set("range_type", 1);
      }

      if (b.in("boss_phase", 2, 3) && !b.any(Sel.players().limit(1).dist(3.1D, 25.0D))) {
         b.set("range_type", 3);
      }

      if (b.in("boss_phase", 2, 3) && b.any(Sel.players().limit(1).dist(0.0D, 3.0D))) {
         b.sub("range_type", 1);
      }

      if (b.in("boss_phase", 2, 3) && b.in("range_type", -1, -1)) {
         b.set("range_type", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 3);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 2, 3)) {
         b.set("rng_number", 7);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 3) && b.in("boss_phase", 2, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("range_type", 2, 2) && b.in("boss_phase", 2, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3)) {
         b.set("rng_number", 4);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 5, 5)) {
         b.set("rng_number", 9);
      }

      if (b.in("rng_number", 0, 0)) {
         b.play("tp_in_swing_attack");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("tp_in_over_head");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("over_head");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("swing_attack");
      }

      if (b.in("rng_number", 6, 6)) {
         b.play("heavy_swing");
      }

      if (b.in("rng_number", 7, 7)) {
         b.play("direct_attack");
      }

      if (b.in("rng_number", 8, 8)) {
         b.play("above_attack");
      }

      if (b.in("rng_number", 9, 9)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("rng_number", 10, 10)) {
         b.play("tp_in_over_head");
      }

      if (b.in("rng_number", 11, 11)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("rng_number", 12, 12)) {
         b.play("light_wave");
      }

      b.set("rng_number", 0);
      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 0);
      }

   }

   static void f_lothran__outdated_slam_attack_decider__both(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_slam_attack_decider__close(CinderScript b) {
      if (b.in("rng_number", 3, 8) && b.hasTag("swing_end")) {
         b.fn("lothran/attacks/swing_end");
      }

      if (b.in("rng_number", 3, 8) && b.hasTag("heavy_end")) {
         b.fn("lothran/attacks/heavy_end");
      }

      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 4, 4)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("lothran/attacks/light_wave/run");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_slam_attack_decider__far(CinderScript b) {
      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/light_wave/run");
      }

      if (b.in("rng_number", 4, 4)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("lothran/attacks/direct_attack/run");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("lothran/attacks/above_attack/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_slam_attack_decider__rng_close(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 2)) {
         b.fn("lothran/attack_decider/close");
      }

      if (b.in("rng_number", 3, 6) && b.hasTag("swing_end")) {
         b.resumeClip("swing_attack_end_v2_tp_away");
      }

      if (b.in("rng_number", 3, 6) && b.hasTag("heavy_end")) {
         b.resumeClip("heavy_swing_end_tp_away");
      }

   }

   static void f_lothran__outdated_slam_attack_decider__rng_far(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 4)) {
         b.fn("lothran/attack_decider/far");
      }

      if (b.in("rng_number", 5, 6) && b.hasTag("swing_end")) {
         b.play("swing_attack_end_v2_tp_away");
      }

      if (b.in("rng_number", 5, 6) && b.hasTag("heavy_end")) {
         b.play("heavy_swing_end_tp_away");
      }

   }

   static void f_lothran__outdated_swing_attack_decider__attack_decider(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && !b.any(Sel.players().limit(1).dist(3.1D, 25.0D))) {
         b.set("range_type", 3);
      }

      if (b.in("boss_phase", 1, 1) && b.any(Sel.players().limit(1).dist(0.0D, 3.0D))) {
         b.set("range_type", 1);
      }

      if (b.in("boss_phase", 2, 3) && !b.any(Sel.players().limit(1).dist(3.1D, 25.0D))) {
         b.set("range_type", 3);
      }

      if (b.in("boss_phase", 2, 3) && b.any(Sel.players().limit(1).dist(0.0D, 3.0D))) {
         b.sub("range_type", 1);
      }

      if (b.in("boss_phase", 2, 3) && b.in("range_type", -1, -1)) {
         b.set("range_type", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 3);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 2, 3)) {
         b.set("rng_number", 7);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 3) && b.in("boss_phase", 2, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("range_type", 2, 2) && b.in("boss_phase", 2, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3)) {
         b.set("rng_number", 4);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("boss_phase", 1, 3) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", 5, 5)) {
         b.set("rng_number", 9);
      }

      if (b.in("rng_number", 0, 0)) {
         b.play("tp_in_swing_attack");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("rng_number", 2, 2)) {
         b.play("tp_in_over_head");
      }

      if (b.in("rng_number", 3, 3)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("rng_number", 4, 4)) {
         b.play("over_head");
      }

      if (b.in("rng_number", 5, 5)) {
         b.play("swing_attack");
      }

      if (b.in("rng_number", 6, 6)) {
         b.play("heavy_swing");
      }

      if (b.in("rng_number", 7, 7)) {
         b.play("direct_attack");
      }

      if (b.in("rng_number", 8, 8)) {
         b.play("above_attack");
      }

      if (b.in("rng_number", 9, 9)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("rng_number", 10, 10)) {
         b.play("tp_in_over_head");
      }

      if (b.in("rng_number", 11, 11)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("rng_number", 12, 12)) {
         b.play("light_wave");
      }

      b.set("rng_number", 0);
      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 0);
      }

   }

   static void f_lothran__outdated_swing_attack_decider__both(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_swing_attack_decider__close(CinderScript b) {
      if (b.in("rng_number", 3, 8) && b.hasTag("swing_end")) {
         b.fn("lothran/attacks/swing_end");
      }

      if (b.in("rng_number", 3, 8) && b.hasTag("heavy_end")) {
         b.fn("lothran/attacks/heavy_end");
      }

      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 4, 4)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("lothran/attacks/light_wave/run");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_swing_attack_decider__far(CinderScript b) {
      if (b.in("rng_number", 1, 1)) {
         b.fn("lothran/attacks/swing_tp/run");
      }

      if (b.in("rng_number", 2, 2)) {
         b.fn("lothran/attacks/heavy_swing_tp/run");
      }

      if (b.in("rng_number", 3, 3)) {
         b.fn("lothran/attacks/light_wave/run");
      }

      if (b.in("rng_number", 4, 4)) {
         b.fn("lothran/attacks/slam_down_tp/run");
      }

      if (b.in("rng_number", 5, 5)) {
         b.fn("lothran/attacks/direct_attack/run");
      }

      if (b.in("rng_number", 6, 6)) {
         b.fn("lothran/attacks/above_attack/run");
      }

      b.set("boss_waiting_timer", 0);
      b.set("boss_waiting", 0);
      b.set("rng_number", 0);
   }

   static void f_lothran__outdated_swing_attack_decider__rng_close(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 2)) {
         b.fn("lothran/attack_decider/close");
      }

      if (b.in("rng_number", 3, 6) && b.hasTag("swing_end")) {
         b.resumeClip("swing_attack_end_v2_tp_away");
      }

      if (b.in("rng_number", 3, 6) && b.hasTag("heavy_end")) {
         b.resumeClip("heavy_swing_end_tp_away");
      }

   }

   static void f_lothran__outdated_swing_attack_decider__rng_far(CinderScript b) {
      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.chance(0.5D)) {
         b.add("rng_number", 1);
      }

      if (b.in("rng_number", 1, 4)) {
         b.fn("lothran/attack_decider/far");
      }

      if (b.in("rng_number", 5, 6) && b.hasTag("swing_end")) {
         b.play("swing_attack_end_v2_tp_away");
      }

      if (b.in("rng_number", 5, 6) && b.hasTag("heavy_end")) {
         b.play("heavy_swing_end_tp_away");
      }

   }

   static void f_lothran__rng_plus_1(CinderScript b) {
      b.rngArg("in", 0);
      b.rngArg("in1", 1);
      b.rngRange();
      b.add("rng_number", b.rngOut());
   }

   static void f_lothran__rng_plus_2(CinderScript b) {
      b.rngArg("in", 0);
      b.rngArg("in1", 2);
      b.rngRange();
      b.add("rng_number", b.rngOut());
   }

   static void f_lothran__slam_attack_decider(CinderScript b) {
      b.cue("hitbox/mount");
      if (b.in("combo_meter", Integer.MIN_VALUE, 3) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("rng_number", -1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 3);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 2, 3)) {
         b.set("rng_number", 7);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2)) {
         b.set("rng_number", 5);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 1) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_2");
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.removeTag("l_w_i");
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.rngArg("in", 2);
      }

      if (b.in("combo_meter", 4, 4) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 4);
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 9);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngRange();
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.set("rng_number", b.rngOut());
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3) && b.in("rng_number", 5, Integer.MAX_VALUE)) {
         b.add("rng_number", 5);
      }

      if (b.in("boss_phase", 1, 3) && b.in("boss_number", 1, 1) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.fn("lothran/boss_reset");
      }

      if (b.in("boss_phase", 1, 2) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.play("idle_tp_in");
      }

      if (b.in("boss_phase", 3, 3) && b.in("boss_number", 1, 1) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.play("idle_tp_in");
      }

      if (b.in("boss_phase", 3, 3) && b.in("boss_number", 3, 3) && b.in("range_type", 0, 0) && b.in("combo_meter", 5, 5)) {
         b.play("fast_idle_tp_in");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 1, 1)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 2, 2)) {
         b.play("tp_in_swing_attack");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 3, 3)) {
         b.play("tp_in_over_head");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 4, 4)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 1, 1)) {
         b.play("fast_tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 2, 2)) {
         b.play("fast_tp_in_swing_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 3, 3)) {
         b.play("fast_tp_in_over_head");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 4, 4)) {
         b.play("fast_tp_in_slam_down");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 5, 5)) {
         b.play("heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 5, 5)) {
         b.play("fast_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 6, 6)) {
         b.play("over_head");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 6, 6)) {
         b.play("fast_over_head");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 7, 7)) {
         b.play("above_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 7, 7)) {
         b.play("fast_above_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 10, 10)) {
         b.play("tp_in_above_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.play("tp_in_direct_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 12, 14)) {
         b.play("light_wave");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 10, 10)) {
         b.play("fast_tp_in_above_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 11, 11)) {
         b.play("fast_tp_in_direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 12, 14)) {
         b.play("fast_light_wave");
      }

      if (b.in("boss_phase", 2, 3) && b.in("rng_number", 12, 14)) {
         b.addTag("l_w_i");
      }

      b.set("rng_number", 0);
      b.set("range_type", 0);
      b.add("spinning_meter", 1);
      b.add("light_slam_meter", 1);
      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 0);
      }

      b.fn("lothran/epicfight_stamina");
   }

   static void f_lothran__swing_attack_decider(CinderScript b) {
      b.cue("hitbox/mount");
      if (b.in("combo_meter", Integer.MIN_VALUE, 3) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("rng_number", -1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 3);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 3, 3) && b.in("boss_phase", 2, 3)) {
         b.set("rng_number", 7);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2)) {
         b.set("rng_number", 5);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.add("rng_number", 1);
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 1, 1) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_1");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2) && b.in("range_type", 2, 2) && b.in("spinning_meter", 7, Integer.MAX_VALUE)) {
         b.fn("lothran/rng_plus_2");
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.removeTag("l_w_i");
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3) && b.in("spinning_meter", Integer.MIN_VALUE, 6)) {
         b.rngArg("in", 2);
      }

      if (b.in("combo_meter", 4, 4) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 4);
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3)) {
         b.rngArg("in1", 9);
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.rngRange();
      }

      if (b.in("combo_meter", 4, 5) && b.in("range_type", 1, 3)) {
         b.set("rng_number", b.rngOut());
      }

      if (b.in("combo_meter", 5, 5) && b.in("range_type", 1, 3) && b.in("rng_number", 5, Integer.MAX_VALUE)) {
         b.add("rng_number", 5);
      }

      if (b.in("boss_phase", 1, 3) && b.in("boss_number", 1, 1) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.fn("lothran/boss_reset");
      }

      if (b.in("boss_phase", 1, 2) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.play("idle_tp_in");
      }

      if (b.in("boss_phase", 3, 3) && b.in("boss_number", 1, 1) && b.in("range_type", 0, 0) && b.in("combo_meter", 4, 5)) {
         b.play("idle_tp_in");
      }

      if (b.in("boss_phase", 3, 3) && b.in("boss_number", 3, 3) && b.in("range_type", 0, 0) && b.in("combo_meter", 5, 5)) {
         b.play("fast_idle_tp_in");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 1, 1)) {
         b.play("tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 2, 2)) {
         b.play("tp_in_swing_attack");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 3, 3)) {
         b.play("tp_in_over_head");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 4, 4)) {
         b.play("tp_in_slam_down");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 1, 1)) {
         b.play("fast_tp_in_heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 2, 2)) {
         b.play("fast_tp_in_swing_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 3, 3)) {
         b.play("fast_tp_in_over_head");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 4, 4)) {
         b.play("fast_tp_in_slam_down");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 5, 5)) {
         b.play("heavy_swing");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 5, 5)) {
         b.play("fast_heavy_swing");
      }

      if (b.in("boss_phase", 1, 2) && b.in("rng_number", 6, 6)) {
         b.play("swing_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 6, 6)) {
         b.play("fast_swing_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 7, 7)) {
         b.play("direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 7, 7)) {
         b.play("fast_direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 8, 8)) {
         b.play("alternate_direct_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 10, 10)) {
         b.play("tp_in_above_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 11, 11)) {
         b.play("tp_in_direct_attack");
      }

      if (b.in("boss_phase", 2, 2) && b.in("rng_number", 12, 14)) {
         b.play("light_wave");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 10, 10)) {
         b.play("fast_tp_in_above_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 11, 11)) {
         b.play("fast_tp_in_direct_attack");
      }

      if (b.in("boss_phase", 3, 3) && b.in("rng_number", 12, 14)) {
         b.play("fast_light_wave");
      }

      if (b.in("boss_phase", 2, 3) && b.in("rng_number", 12, 14)) {
         b.addTag("l_w_i");
      }

      b.set("rng_number", 0);
      b.set("range_type", 0);
      b.add("spinning_meter", 1);
      b.add("light_slam_meter", 1);
      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 1);
      }

      if (b.in("combo_meter", 4, 5) && b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 0);
      }

      b.fn("lothran/epicfight_stamina");
   }

   static void f_lothran__teleport(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.set("teleport_boolean", 1);
   }

   static void f_lothran__third_phase_cutscene__init(CinderScript b) {
      b.set("cutscene_timer", 1000);
   }
}
