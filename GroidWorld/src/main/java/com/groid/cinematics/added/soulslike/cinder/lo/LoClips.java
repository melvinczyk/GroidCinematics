package com.groid.cinematics.added.soulslike.cinder.lo;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.List;
import java.util.Map;

public final class LoClips {
   public static final Map<String, int[]> CLIPS = com.groid.cinematics.added.soulslike.cinder.script.CinderMaps.of("above_attack", new int[]{15, 2}, "alternate_above_attack", new int[]{20, 2}, "alternate_cutscene_part2", new int[]{340, 0}, "alternate_direct_attack", new int[]{15, 2}, "alternative_fast_tp_in_above_attack", new int[]{15, 2}, "alternative_tp_in_above_attack", new int[]{23, 2}, "arm_test", new int[]{22, 1}, "cutscene_part1", new int[]{28, 2}, "cutscene_part2", new int[]{279, 2}, "cutscene_part3", new int[]{33, 2}, "cutscene_swing_attack", new int[]{60, 2}, "death", new int[]{62, 2}, "direct_attack", new int[]{10, 2}, "end_heavy_swing", new int[]{52, 2}, "end_swing_attack", new int[]{43, 2}, "end_swing_attack2", new int[]{54, 2}, "fast_above_attack", new int[]{15, 2}, "fast_direct_attack", new int[]{10, 2}, "fast_end_heavy_swing", new int[]{40, 2}, "fast_end_swing_attack", new int[]{32, 2}, "fast_heavy_swing", new int[]{24, 2}, "fast_idle_loop", new int[]{24, 1}, "fast_idle_tp_in", new int[]{28, 0}, "fast_light_above_attack", new int[]{16, 2}, "fast_light_slam_down", new int[]{36, 2}, "fast_light_swing_attack", new int[]{16, 2}, "fast_light_wave", new int[]{34, 2}, "fast_over_head", new int[]{15, 2}, "fast_slam_down", new int[]{36, 2}, "fast_spinning", new int[]{8, 1}, "fast_swing_attack", new int[]{15, 2}, "fast_tp_in_above_attack", new int[]{15, 2}, "fast_tp_in_direct_attack", new int[]{16, 2}, "fast_tp_in_heavy_swing", new int[]{24, 2}, "fast_tp_in_over_head", new int[]{15, 2}, "fast_tp_in_slam_down", new int[]{49, 2}, "fast_tp_in_swing_attack", new int[]{20, 2}, "followup_fast_light_slam_down", new int[]{15, 2}, "followup_fast_light_wave", new int[]{16, 2}, "heavy_swing", new int[]{40, 2}, "heavy_swing_end_tp_away", new int[]{32, 2}, "idle_end_jump", new int[]{33, 2}, "idle_end_tp_away", new int[]{37, 2}, "idle_loop", new int[]{90, 1}, "idle_tp_in", new int[]{90, 2}, "light_slam_down", new int[]{44, 2}, "light_wave", new int[]{56, 2}, "light_wave2", new int[]{50, 2}, "old_fast_light_slam_down", new int[]{24, 2}, "old_fast_slam_down", new int[]{24, 2}, "old_idle", new int[]{15, 2}, "old_light_slam_down", new int[]{40, 2}, "old_slam_down", new int[]{40, 2}, "over_head", new int[]{25, 2}, "pause_all_as_root.mcfunction", new int[]{0, 0}, "slam_down", new int[]{44, 2}, "slam_down_tp_away_v1", new int[]{66, 2}, "slam_down_tp_away_v2", new int[]{80, 2}, "slam_down_tp_away_v3", new int[]{50, 2}, "slam_down_tp_in", new int[]{75, 2}, "slam_down_tp_in_and_away", new int[]{32, 2}, "spinning", new int[]{5, 1}, "swing_attack", new int[]{15, 2}, "swing_attack_end", new int[]{22, 2}, "swing_attack_end_v2_tp_away", new int[]{32, 2}, "tick.mcfunction", new int[]{0, 0}, "tp_away_swing_attack", new int[]{31, 2}, "tp_in_above_attack", new int[]{20, 2}, "tp_in_direct_attack", new int[]{20, 2}, "tp_in_heavy_swing", new int[]{40, 2}, "tp_in_over_head", new int[]{30, 2}, "tp_in_slam_down", new int[]{79, 2}, "tp_in_swing_attack", new int[]{21, 2});
   public static final List<String> TICK_ORDER = List.of("arm_test", "light_wave", "fast_light_wave", "followup_fast_light_wave", "fast_light_swing_attack", "fast_light_above_attack", "over_head", "fast_over_head", "tp_in_over_head", "fast_tp_in_over_head", "light_wave2", "alternate_direct_attack", "direct_attack", "fast_direct_attack", "alternate_above_attack", "above_attack", "fast_above_attack", "old_slam_down", "slam_down", "light_slam_down", "fast_slam_down", "fast_light_slam_down", "followup_fast_light_slam_down", "old_fast_slam_down", "old_fast_light_slam_down", "old_light_slam_down", "slam_down_tp_in", "tp_in_slam_down", "fast_tp_in_slam_down", "slam_down_tp_away_v1", "slam_down_tp_away_v3", "slam_down_tp_in_and_away", "slam_down_tp_away_v2", "swing_attack", "fast_swing_attack", "cutscene_swing_attack", "cutscene_part3", "cutscene_part2", "alternate_cutscene_part2", "cutscene_part1", "fast_idle_loop", "fast_idle_tp_in", "old_idle", "idle_end_tp_away", "idle_end_jump", "idle_loop", "idle_tp_in", "tp_away_swing_attack", "tp_in_swing_attack", "fast_tp_in_swing_attack", "tp_in_direct_attack", "fast_tp_in_direct_attack", "tp_in_above_attack", "fast_tp_in_above_attack", "alternative_tp_in_above_attack", "alternative_fast_tp_in_above_attack", "heavy_swing", "fast_heavy_swing", "tp_in_heavy_swing", "fast_tp_in_heavy_swing", "end_heavy_swing", "fast_end_heavy_swing", "heavy_swing_end_tp_away", "swing_attack_end", "end_swing_attack", "fast_end_swing_attack", "swing_attack_end_v2_tp_away", "spinning", "fast_spinning", "end_swing_attack2", "death");

   private LoClips() {
   }

   public static void frame(CinderScript b, String clip, int tick) {
      switch (clip) {
         case "above_attack":
            c_above_attack(b, tick);
            break;
         case "alternate_above_attack":
            c_alternate_above_attack(b, tick);
            break;
         case "alternate_cutscene_part2":
            c_alternate_cutscene_part2(b, tick);
            break;
         case "alternate_direct_attack":
            c_alternate_direct_attack(b, tick);
            break;
         case "alternative_fast_tp_in_above_attack":
            c_alternative_fast_tp_in_above_attack(b, tick);
            break;
         case "alternative_tp_in_above_attack":
            c_alternative_tp_in_above_attack(b, tick);
            break;
         case "cutscene_part1":
            c_cutscene_part1(b, tick);
            break;
         case "cutscene_part2":
            c_cutscene_part2(b, tick);
            break;
         case "cutscene_part3":
            c_cutscene_part3(b, tick);
            break;
         case "cutscene_swing_attack":
            c_cutscene_swing_attack(b, tick);
            break;
         case "death":
            c_death(b, tick);
            break;
         case "direct_attack":
            c_direct_attack(b, tick);
            break;
         case "end_heavy_swing":
            c_end_heavy_swing(b, tick);
            break;
         case "end_swing_attack":
            c_end_swing_attack(b, tick);
            break;
         case "end_swing_attack2":
            c_end_swing_attack2(b, tick);
            break;
         case "fast_above_attack":
            c_fast_above_attack(b, tick);
            break;
         case "fast_direct_attack":
            c_fast_direct_attack(b, tick);
            break;
         case "fast_end_heavy_swing":
            c_fast_end_heavy_swing(b, tick);
            break;
         case "fast_end_swing_attack":
            c_fast_end_swing_attack(b, tick);
            break;
         case "fast_heavy_swing":
            c_fast_heavy_swing(b, tick);
            break;
         case "fast_idle_loop":
            c_fast_idle_loop(b, tick);
            break;
         case "fast_idle_tp_in":
            c_fast_idle_tp_in(b, tick);
            break;
         case "fast_light_above_attack":
            c_fast_light_above_attack(b, tick);
            break;
         case "fast_light_slam_down":
            c_fast_light_slam_down(b, tick);
            break;
         case "fast_light_swing_attack":
            c_fast_light_swing_attack(b, tick);
            break;
         case "fast_light_wave":
            c_fast_light_wave(b, tick);
            break;
         case "fast_over_head":
            c_fast_over_head(b, tick);
            break;
         case "fast_slam_down":
            c_fast_slam_down(b, tick);
            break;
         case "fast_spinning":
            c_fast_spinning(b, tick);
            break;
         case "fast_swing_attack":
            c_fast_swing_attack(b, tick);
            break;
         case "fast_tp_in_above_attack":
            c_fast_tp_in_above_attack(b, tick);
            break;
         case "fast_tp_in_direct_attack":
            c_fast_tp_in_direct_attack(b, tick);
            break;
         case "fast_tp_in_heavy_swing":
            c_fast_tp_in_heavy_swing(b, tick);
            break;
         case "fast_tp_in_over_head":
            c_fast_tp_in_over_head(b, tick);
            break;
         case "fast_tp_in_slam_down":
            c_fast_tp_in_slam_down(b, tick);
            break;
         case "fast_tp_in_swing_attack":
            c_fast_tp_in_swing_attack(b, tick);
            break;
         case "followup_fast_light_slam_down":
            c_followup_fast_light_slam_down(b, tick);
            break;
         case "followup_fast_light_wave":
            c_followup_fast_light_wave(b, tick);
            break;
         case "heavy_swing":
            c_heavy_swing(b, tick);
            break;
         case "heavy_swing_end_tp_away":
            c_heavy_swing_end_tp_away(b, tick);
            break;
         case "idle_end_jump":
            c_idle_end_jump(b, tick);
            break;
         case "idle_end_tp_away":
            c_idle_end_tp_away(b, tick);
            break;
         case "idle_loop":
            c_idle_loop(b, tick);
            break;
         case "idle_tp_in":
            c_idle_tp_in(b, tick);
            break;
         case "light_slam_down":
            c_light_slam_down(b, tick);
            break;
         case "light_wave":
            c_light_wave(b, tick);
            break;
         case "light_wave2":
            c_light_wave2(b, tick);
            break;
         case "old_fast_light_slam_down":
            c_old_fast_light_slam_down(b, tick);
            break;
         case "old_fast_slam_down":
            c_old_fast_slam_down(b, tick);
            break;
         case "old_idle":
            c_old_idle(b, tick);
            break;
         case "old_light_slam_down":
            c_old_light_slam_down(b, tick);
            break;
         case "old_slam_down":
            c_old_slam_down(b, tick);
            break;
         case "over_head":
            c_over_head(b, tick);
            break;
         case "slam_down":
            c_slam_down(b, tick);
            break;
         case "slam_down_tp_away_v3":
            c_slam_down_tp_away_v3(b, tick);
            break;
         case "slam_down_tp_in":
            c_slam_down_tp_in(b, tick);
            break;
         case "slam_down_tp_in_and_away":
            c_slam_down_tp_in_and_away(b, tick);
            break;
         case "spinning":
            c_spinning(b, tick);
            break;
         case "swing_attack":
            c_swing_attack(b, tick);
            break;
         case "swing_attack_end":
            c_swing_attack_end(b, tick);
            break;
         case "swing_attack_end_v2_tp_away":
            c_swing_attack_end_v2_tp_away(b, tick);
            break;
         case "tp_away_swing_attack":
            c_tp_away_swing_attack(b, tick);
            break;
         case "tp_in_above_attack":
            c_tp_in_above_attack(b, tick);
            break;
         case "tp_in_direct_attack":
            c_tp_in_direct_attack(b, tick);
            break;
         case "tp_in_heavy_swing":
            c_tp_in_heavy_swing(b, tick);
            break;
         case "tp_in_over_head":
            c_tp_in_over_head(b, tick);
            break;
         case "tp_in_slam_down":
            c_tp_in_slam_down(b, tick);
            break;
         case "tp_in_swing_attack":
            c_tp_in_swing_attack(b, tick);
      }

   }

   private static void c_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_above_attack_leaf_0_effects_0(b);
            break;
         case 15:
            fx_above_attack_leaf_15_effects_0(b);
      }

   }

   private static void c_alternate_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_alternate_above_attack_leaf_0_effects_0(b);
            break;
         case 20:
            fx_alternate_above_attack_leaf_20_effects_0(b);
      }

   }

   private static void c_alternate_cutscene_part2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_alternate_cutscene_part2_leaf_0_effects_0(b);
            break;
         case 12:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 24:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 36:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 48:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 60:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 72:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 84:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 96:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 108:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 120:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 132:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 144:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 156:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 168:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 180:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 192:
            fx_alternate_cutscene_part2_leaf_192_effects_0(b);
            break;
         case 204:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 216:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 228:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 240:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 252:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 264:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 276:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 288:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 300:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 312:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 324:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 336:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 340:
            b.play("cutscene_part3");
      }

   }

   private static void c_alternate_direct_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_alternate_direct_attack_leaf_0_effects_0(b);
            break;
         case 15:
            fx_alternate_direct_attack_leaf_15_effects_0(b);
      }

   }

   private static void c_alternative_fast_tp_in_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_alternative_fast_tp_in_above_attack_leaf_0_effects_0(b);
            break;
         case 15:
            b.play("fast_above_attack");
      }

   }

   private static void c_alternative_tp_in_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("glowing");
            fx_alternative_tp_in_above_attack_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            break;
         case 23:
            b.play("above_attack");
      }

   }

   private static void c_cutscene_part1(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_cutscene_part1_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 16:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.1D, 0.0D, 0.1D, 0.0D, 1));
            break;
         case 28:
            fx_cutscene_part1_leaf_28_effects_0(b);
      }

   }

   private static void c_cutscene_part2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_cutscene_part2_leaf_0_effects_0(b);
            break;
         case 12:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 24:
            fx_cutscene_part2_leaf_24_effects_0(b);
            break;
         case 26:
            fx_cutscene_part2_leaf_26_effects_0(b);
            break;
         case 36:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 48:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 60:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 72:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 81:
            fx_cutscene_part2_leaf_81_effects_0(b);
            break;
         case 84:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 96:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 108:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 120:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 132:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 141:
            fx_cutscene_part2_leaf_141_effects_0(b);
            break;
         case 144:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 156:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 168:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 180:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 191:
            fx_cutscene_part2_leaf_191_effects_0(b);
            break;
         case 192:
            fx_cutscene_part2_leaf_192_effects_0(b);
            break;
         case 204:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 216:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 228:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 240:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 252:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 266:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
            break;
         case 279:
            fx_cutscene_part2_leaf_279_effects_0(b);
      }

   }

   private static void c_cutscene_part3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 33:
            fx_cutscene_part3_leaf_33_effects_0(b);
      }

   }

   private static void c_cutscene_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            if (!b.hasTag("aj.lothran_boss_test_1.disable_command_keyframes")) {
            }
         default:
      }
   }

   private static void c_death(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("orb_invisible");
            fx_death_leaf_0_effects_0(b);
            break;
         case 1:
            b.variant("orb_invisible");
            break;
         case 2:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
         case 3:
         case 5:
         case 7:
         case 9:
         case 11:
         case 13:
         case 15:
         case 17:
         case 19:
         case 21:
         case 23:
         case 25:
         case 27:
         case 29:
         case 31:
         case 33:
         case 35:
         case 37:
         case 39:
         case 41:
         case 43:
         case 45:
         case 47:
         case 49:
         case 51:
         case 53:
         case 55:
         case 57:
         case 59:
         case 61:
         default:
            break;
         case 4:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 6:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 8:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 10:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 12:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 14:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 16:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 18:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 20:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 22:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 24:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 26:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 28:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 30:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 32:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 34:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 36:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 38:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 40:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 42:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 44:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 46:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 48:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 50:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 52:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 54:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 56:
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 58:
            b.variant("glowing_ice");
            b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
            break;
         case 60:
            fx_death_leaf_60_effects_0(b);
            break;
         case 62:
            fx_death_leaf_62_effects_0(b);
      }

   }

   private static void c_direct_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_direct_attack_leaf_0_effects_0(b);
            break;
         case 10:
            fx_direct_attack_leaf_10_effects_0(b);
      }

   }

   private static void c_end_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_end_heavy_swing_leaf_0_effects_0(b);
            break;
         case 1:
            fx_end_heavy_swing_leaf_1_effects_0(b);
            break;
         case 2:
            fx_end_heavy_swing_leaf_2_effects_0(b);
            break;
         case 3:
            fx_end_heavy_swing_leaf_3_effects_0(b);
            break;
         case 4:
            fx_end_heavy_swing_leaf_4_effects_0(b);
            break;
         case 5:
            fx_end_heavy_swing_leaf_5_effects_0(b);
            break;
         case 6:
            fx_end_heavy_swing_leaf_6_effects_0(b);
            break;
         case 7:
            fx_end_heavy_swing_leaf_7_effects_0(b);
            break;
         case 8:
            fx_end_heavy_swing_leaf_8_effects_0(b);
            break;
         case 9:
            fx_end_heavy_swing_leaf_9_effects_0(b);
            break;
         case 10:
            fx_end_heavy_swing_leaf_10_effects_0(b);
            break;
         case 11:
            fx_end_heavy_swing_leaf_11_effects_0(b);
            break;
         case 12:
            b.variant("swing_end_0");
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         default:
            break;
         case 20:
            b.variant("orb_invisible");
            fx_end_heavy_swing_leaf_20_effects_0(b);
            break;
         case 21:
            fx_end_heavy_swing_leaf_21_effects_0(b);
            break;
         case 46:
            fx_end_heavy_swing_leaf_46_effects_0(b);
            break;
         case 52:
            b.variant("default");
            fx_end_heavy_swing_leaf_52_effects_0(b);
      }

   }

   private static void c_end_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_end_swing_attack_leaf_0_effects_0(b);
            break;
         case 1:
            fx_end_swing_attack_leaf_1_effects_0(b);
            break;
         case 2:
            fx_end_swing_attack_leaf_2_effects_0(b);
            break;
         case 3:
            fx_end_swing_attack_leaf_3_effects_0(b);
            break;
         case 4:
            fx_end_swing_attack_leaf_4_effects_0(b);
            break;
         case 5:
            fx_end_swing_attack_leaf_5_effects_0(b);
            break;
         case 6:
            fx_end_swing_attack_leaf_6_effects_0(b);
            break;
         case 7:
            fx_end_swing_attack_leaf_7_effects_0(b);
            break;
         case 8:
            fx_end_swing_attack_leaf_8_effects_0(b);
            break;
         case 9:
            fx_end_swing_attack_leaf_9_effects_0(b);
            break;
         case 10:
            fx_end_swing_attack_leaf_10_effects_0(b);
            break;
         case 11:
            fx_end_swing_attack_leaf_11_effects_0(b);
            break;
         case 12:
            b.variant("swing_end_0");
            fx_end_swing_attack_leaf_12_effects_0(b);
            break;
         case 13:
            fx_end_swing_attack_leaf_13_effects_0(b);
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         default:
            break;
         case 36:
            fx_end_swing_attack_leaf_36_effects_0(b);
            break;
         case 43:
            b.variant("default");
            fx_end_swing_attack_leaf_43_effects_0(b);
      }

   }

   private static void c_end_swing_attack2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_7");
            break;
         case 2:
            b.variant("swing_end_8");
            break;
         case 3:
            b.variant("swing_end_9");
            break;
         case 4:
            b.variant("swing_end_10");
            break;
         case 5:
            b.variant("swing_end_11");
            break;
         case 6:
            b.variant("swing_end_13");
            break;
         case 7:
            b.variant("swing_end_14");
            break;
         case 8:
            b.variant("swing_end_15");
            break;
         case 9:
            b.variant("swing_end_16");
            break;
         case 10:
            b.variant("swing_end_17");
            break;
         case 11:
            b.variant("swing_end_18");
            break;
         case 12:
            b.variant("swing_end_0");
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         default:
            break;
         case 36:
            b.variant("glowing");
            break;
         case 42:
            b.variant("default");
      }

   }

   private static void c_fast_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_fast_above_attack_leaf_0_effects_0(b);
            break;
         case 15:
            fx_fast_above_attack_leaf_15_effects_0(b);
      }

   }

   private static void c_fast_direct_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_direct_attack_leaf_0_effects_0(b);
            break;
         case 10:
            fx_fast_direct_attack_leaf_10_effects_0(b);
      }

   }

   private static void c_fast_end_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_end_heavy_swing_leaf_0_effects_0(b);
            break;
         case 1:
            fx_fast_end_heavy_swing_leaf_1_effects_0(b);
            break;
         case 2:
            fx_fast_end_heavy_swing_leaf_2_effects_0(b);
            break;
         case 3:
            fx_fast_end_heavy_swing_leaf_3_effects_0(b);
            break;
         case 4:
            fx_fast_end_heavy_swing_leaf_4_effects_0(b);
            break;
         case 5:
            fx_fast_end_heavy_swing_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("swing_end_0");
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 28:
         case 29:
         case 30:
         default:
            break;
         case 12:
            b.variant("orb_invisible");
            break;
         case 13:
            fx_fast_end_heavy_swing_leaf_13_effects_0(b);
            break;
         case 14:
            fx_fast_end_heavy_swing_leaf_14_effects_0(b);
            break;
         case 27:
            fx_fast_end_heavy_swing_leaf_27_effects_0(b);
            break;
         case 31:
            b.variant("default");
            fx_fast_end_heavy_swing_leaf_31_effects_0(b);
      }

   }

   private static void c_fast_end_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_end_swing_attack_leaf_0_effects_0(b);
            break;
         case 1:
            fx_fast_end_swing_attack_leaf_1_effects_0(b);
            break;
         case 2:
            fx_fast_end_swing_attack_leaf_2_effects_0(b);
            break;
         case 3:
            fx_fast_end_swing_attack_leaf_3_effects_0(b);
            break;
         case 4:
            fx_fast_end_swing_attack_leaf_4_effects_0(b);
            break;
         case 5:
            fx_fast_end_swing_attack_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("swing_end_0");
         case 7:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 29:
         case 30:
         case 31:
         default:
            break;
         case 8:
            fx_fast_end_swing_attack_leaf_8_effects_0(b);
            break;
         case 9:
            fx_fast_end_swing_attack_leaf_9_effects_0(b);
            break;
         case 28:
            fx_fast_end_swing_attack_leaf_28_effects_0(b);
            break;
         case 32:
            b.variant("default");
            fx_fast_end_swing_attack_leaf_32_effects_0(b);
      }

   }

   private static void c_fast_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_fast_heavy_swing_leaf_0_effects_0(b);
            break;
         case 24:
            fx_fast_heavy_swing_leaf_24_effects_0(b);
      }

   }

   private static void c_fast_idle_loop(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_fast_idle_loop_leaf_0_effects_0(b);
            break;
         case 12:
            b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.1D, 0.0D, 0.1D, 0.0D, 1));
            break;
         case 24:
            fx_fast_idle_loop_leaf_24_effects_0(b);
      }

   }

   private static void c_fast_idle_tp_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_idle_tp_in_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 28:
            b.play("fast_idle_loop");
      }

   }

   private static void c_fast_light_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("ice_wave");
            fx_fast_light_above_attack_leaf_0_effects_0(b);
            break;
         case 1:
            b.set("facing_target", 0);
            break;
         case 16:
            fx_fast_light_above_attack_leaf_16_effects_0(b);
      }

   }

   private static void c_fast_light_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_light_slam_down_leaf_0_effects_0(b);
            break;
         case 1:
            fx_fast_light_slam_down_leaf_1_effects_0(b);
            break;
         case 2:
            fx_fast_light_slam_down_leaf_2_effects_0(b);
            break;
         case 3:
            fx_fast_light_slam_down_leaf_3_effects_0(b);
            break;
         case 4:
            fx_fast_light_slam_down_leaf_4_effects_0(b);
            break;
         case 5:
            fx_fast_light_slam_down_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("swing_end_0");
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 32:
         case 33:
         case 34:
         case 35:
         default:
            break;
         case 15:
            fx_fast_light_slam_down_leaf_15_effects_0(b);
            break;
         case 16:
            fx_fast_light_slam_down_leaf_16_effects_0(b);
            break;
         case 31:
            fx_fast_light_slam_down_leaf_31_effects_0(b);
            break;
         case 36:
            fx_fast_light_slam_down_leaf_36_effects_0(b);
      }

   }

   private static void c_fast_light_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("ice_wave");
            fx_fast_light_swing_attack_leaf_0_effects_0(b);
            break;
         case 16:
            fx_fast_light_swing_attack_leaf_16_effects_0(b);
      }

   }

   private static void c_fast_light_wave(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_light_wave_leaf_0_effects_0(b);
            break;
         case 5:
            fx_fast_light_wave_leaf_5_effects_0(b);
            break;
         case 34:
            fx_fast_light_wave_leaf_34_effects_0(b);
      }

   }

   private static void c_fast_over_head(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            b.set("facing_target", 1);
            break;
         case 15:
            fx_fast_over_head_leaf_15_effects_0(b);
      }

   }

   private static void c_fast_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_slam_down_leaf_0_effects_0(b);
            break;
         case 1:
            fx_fast_slam_down_leaf_1_effects_0(b);
            break;
         case 2:
            fx_fast_slam_down_leaf_2_effects_0(b);
            break;
         case 3:
            fx_fast_slam_down_leaf_3_effects_0(b);
            break;
         case 4:
            fx_fast_slam_down_leaf_4_effects_0(b);
            break;
         case 5:
            fx_fast_slam_down_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("swing_end_0");
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 13:
         case 14:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 32:
         case 33:
         case 34:
         case 35:
         default:
            break;
         case 12:
            b.variant("orb_invisible");
            break;
         case 15:
            fx_fast_slam_down_leaf_15_effects_0(b);
            break;
         case 16:
            fx_fast_slam_down_leaf_16_effects_0(b);
            break;
         case 31:
            fx_fast_slam_down_leaf_31_effects_0(b);
            break;
         case 36:
            fx_fast_slam_down_leaf_36_effects_0(b);
      }

   }

   private static void c_fast_spinning(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_spinning_leaf_0_effects_0(b);
            break;
         case 4:
            fx_fast_spinning_leaf_4_effects_0(b);
      }

   }

   private static void c_fast_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            b.set("facing_target", 1);
            break;
         case 10:
            fx_fast_swing_attack_leaf_10_effects_0(b);
      }

   }

   private static void c_fast_tp_in_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_above_attack_leaf_0_effects_0(b);
            break;
         case 5:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 15:
            fx_fast_tp_in_above_attack_leaf_15_effects_0(b);
      }

   }

   private static void c_fast_tp_in_direct_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_direct_attack_leaf_0_effects_0(b);
            break;
         case 4:
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 5:
            b.variant("default");
            break;
         case 16:
            fx_fast_tp_in_direct_attack_leaf_16_effects_0(b);
      }

   }

   private static void c_fast_tp_in_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_heavy_swing_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 24:
            fx_fast_tp_in_heavy_swing_leaf_24_effects_0(b);
      }

   }

   private static void c_fast_tp_in_over_head(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_over_head_leaf_0_effects_0(b);
            break;
         case 5:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 15:
            fx_fast_tp_in_over_head_leaf_15_effects_0(b);
      }

   }

   private static void c_fast_tp_in_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_slam_down_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 19:
         case 20:
         case 28:
         case 31:
         case 32:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 45:
         case 46:
         case 47:
         case 48:
         default:
            break;
         case 18:
            fx_fast_tp_in_slam_down_leaf_18_effects_0(b);
            break;
         case 21:
            fx_fast_tp_in_slam_down_leaf_21_effects_0(b);
            break;
         case 22:
            fx_fast_tp_in_slam_down_leaf_22_effects_0(b);
            break;
         case 23:
            fx_fast_tp_in_slam_down_leaf_23_effects_0(b);
            break;
         case 24:
            fx_fast_tp_in_slam_down_leaf_24_effects_0(b);
            break;
         case 25:
            fx_fast_tp_in_slam_down_leaf_25_effects_0(b);
            break;
         case 26:
            fx_fast_tp_in_slam_down_leaf_26_effects_0(b);
            break;
         case 27:
            b.variant("swing_end_0");
            break;
         case 29:
            fx_fast_tp_in_slam_down_leaf_29_effects_0(b);
            break;
         case 30:
            fx_fast_tp_in_slam_down_leaf_30_effects_0(b);
            break;
         case 33:
            b.variant("orb_invisible");
            break;
         case 44:
            fx_fast_tp_in_slam_down_leaf_44_effects_0(b);
            break;
         case 49:
            fx_fast_tp_in_slam_down_leaf_49_effects_0(b);
      }

   }

   private static void c_fast_tp_in_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_fast_tp_in_swing_attack_leaf_0_effects_0(b);
            break;
         case 5:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 15:
            b.play("fast_end_swing_attack");
      }

   }

   private static void c_followup_fast_light_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_followup_fast_light_slam_down_leaf_0_effects_0(b);
            break;
         case 1:
            fx_followup_fast_light_slam_down_leaf_1_effects_0(b);
            break;
         case 2:
            fx_followup_fast_light_slam_down_leaf_2_effects_0(b);
            break;
         case 3:
            fx_followup_fast_light_slam_down_leaf_3_effects_0(b);
            break;
         case 4:
            fx_followup_fast_light_slam_down_leaf_4_effects_0(b);
            break;
         case 5:
            fx_followup_fast_light_slam_down_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("swing_end_0");
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         default:
            break;
         case 15:
            fx_followup_fast_light_slam_down_leaf_15_effects_0(b);
      }

   }

   private static void c_followup_fast_light_wave(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_followup_fast_light_wave_leaf_0_effects_0(b);
            break;
         case 16:
            fx_followup_fast_light_wave_leaf_16_effects_0(b);
      }

   }

   private static void c_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_heavy_swing_leaf_0_effects_0(b);
            break;
         case 40:
            fx_heavy_swing_leaf_40_effects_0(b);
      }

   }

   private static void c_heavy_swing_end_tp_away(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("orb_invisible");
            break;
         case 26:
            b.variant("glowing");
            break;
         case 32:
            b.variant("default");
      }

   }

   private static void c_idle_end_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            break;
         case 33:
            fx_idle_end_jump_leaf_33_effects_0(b);
      }

   }

   private static void c_idle_end_tp_away(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 6:
            fx_idle_end_tp_away_leaf_6_effects_0(b);
            break;
         case 30:
            b.variant("glowing");
            break;
         case 32:
            fx_idle_end_tp_away_leaf_32_effects_0(b);
            break;
         case 36:
            b.variant("default");
            break;
         case 37:
            fx_idle_end_tp_away_leaf_37_effects_0(b);
      }

   }

   private static void c_idle_loop(CinderScript b, int tick) {
      switch (tick) {
         case 90:
            fx_idle_loop_leaf_90_effects_0(b);
         default:
      }
   }

   private static void c_idle_tp_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_idle_tp_in_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 90:
            b.play("idle_loop");
      }

   }

   private static void c_light_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_light_slam_down_leaf_0_effects_0(b);
            break;
         case 1:
            fx_light_slam_down_leaf_1_effects_0(b);
            break;
         case 2:
            fx_light_slam_down_leaf_2_effects_0(b);
            break;
         case 3:
            fx_light_slam_down_leaf_3_effects_0(b);
            break;
         case 4:
            fx_light_slam_down_leaf_4_effects_0(b);
            break;
         case 5:
            fx_light_slam_down_leaf_5_effects_0(b);
            break;
         case 6:
            fx_light_slam_down_leaf_6_effects_0(b);
            break;
         case 7:
            fx_light_slam_down_leaf_7_effects_0(b);
            break;
         case 8:
            fx_light_slam_down_leaf_8_effects_0(b);
            break;
         case 9:
            fx_light_slam_down_leaf_9_effects_0(b);
            break;
         case 10:
            fx_light_slam_down_leaf_10_effects_0(b);
            break;
         case 11:
            fx_light_slam_down_leaf_11_effects_0(b);
            break;
         case 12:
            b.variant("swing_end_0");
            break;
         case 13:
            fx_light_slam_down_leaf_13_effects_0(b);
            break;
         case 14:
            fx_light_slam_down_leaf_14_effects_0(b);
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         default:
            break;
         case 20:
            b.variant("orb_invisible");
            break;
         case 38:
            fx_light_slam_down_leaf_38_effects_0(b);
            break;
         case 44:
            fx_light_slam_down_leaf_44_effects_0(b);
      }

   }

   private static void c_light_wave(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_light_wave_leaf_0_effects_0(b);
            break;
         case 6:
            fx_light_wave_leaf_6_effects_0(b);
            break;
         case 56:
            fx_light_wave_leaf_56_effects_0(b);
      }

   }

   private static void c_light_wave2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
         default:
      }
   }

   private static void c_old_fast_light_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_8");
            break;
         case 2:
            b.variant("swing_end_10");
            break;
         case 3:
            b.variant("swing_end_13");
            break;
         case 4:
            b.variant("swing_end_15");
            break;
         case 5:
            b.variant("swing_end_17");
            break;
         case 6:
            b.variant("swing_end_0");
      }

   }

   private static void c_old_fast_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_8");
            break;
         case 2:
            b.variant("swing_end_10");
            break;
         case 3:
            b.variant("swing_end_13");
            break;
         case 4:
            b.variant("swing_end_15");
            break;
         case 5:
            b.variant("swing_end_17");
            break;
         case 6:
            b.variant("swing_end_0");
      }

   }

   private static void c_old_idle(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
         default:
      }
   }

   private static void c_old_light_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_7");
            break;
         case 2:
            b.variant("swing_end_8");
            break;
         case 3:
            b.variant("swing_end_9");
            break;
         case 4:
            b.variant("swing_end_10");
            break;
         case 5:
            b.variant("swing_end_11");
            break;
         case 6:
            b.variant("swing_end_13");
            break;
         case 7:
            b.variant("swing_end_14");
            break;
         case 8:
            b.variant("swing_end_15");
            break;
         case 9:
            b.variant("swing_end_16");
            break;
         case 10:
            b.variant("swing_end_17");
            break;
         case 11:
            b.variant("swing_end_18");
            break;
         case 12:
            b.variant("swing_end_0");
      }

   }

   private static void c_old_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_7");
            break;
         case 2:
            b.variant("swing_end_8");
            break;
         case 3:
            b.variant("swing_end_9");
            break;
         case 4:
            b.variant("swing_end_10");
            break;
         case 5:
            b.variant("swing_end_11");
            break;
         case 6:
            b.variant("swing_end_13");
            break;
         case 7:
            b.variant("swing_end_14");
            break;
         case 8:
            b.variant("swing_end_15");
            break;
         case 9:
            b.variant("swing_end_16");
            break;
         case 10:
            b.variant("swing_end_17");
            break;
         case 11:
            b.variant("swing_end_18");
            break;
         case 12:
            b.variant("swing_end_0");
      }

   }

   private static void c_over_head(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            b.set("facing_target", 1);
            break;
         case 25:
            fx_over_head_leaf_25_effects_0(b);
      }

   }

   private static void c_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_slam_down_leaf_0_effects_0(b);
            break;
         case 1:
            fx_slam_down_leaf_1_effects_0(b);
            break;
         case 2:
            fx_slam_down_leaf_2_effects_0(b);
            break;
         case 3:
            fx_slam_down_leaf_3_effects_0(b);
            break;
         case 4:
            fx_slam_down_leaf_4_effects_0(b);
            break;
         case 5:
            fx_slam_down_leaf_5_effects_0(b);
            break;
         case 6:
            fx_slam_down_leaf_6_effects_0(b);
            break;
         case 7:
            fx_slam_down_leaf_7_effects_0(b);
            break;
         case 8:
            fx_slam_down_leaf_8_effects_0(b);
            break;
         case 9:
            fx_slam_down_leaf_9_effects_0(b);
            break;
         case 10:
            fx_slam_down_leaf_10_effects_0(b);
            break;
         case 11:
            fx_slam_down_leaf_11_effects_0(b);
            break;
         case 12:
            b.variant("swing_end_0");
            break;
         case 13:
            fx_slam_down_leaf_13_effects_0(b);
            break;
         case 14:
            fx_slam_down_leaf_14_effects_0(b);
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         default:
            break;
         case 20:
            b.variant("orb_invisible");
            break;
         case 38:
            fx_slam_down_leaf_38_effects_0(b);
            break;
         case 44:
            fx_slam_down_leaf_44_effects_0(b);
      }

   }

   private static void c_slam_down_tp_away_v3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_7");
            break;
         case 2:
            b.variant("swing_end_8");
            break;
         case 3:
            b.variant("swing_end_9");
            break;
         case 4:
            b.variant("swing_end_10");
            break;
         case 5:
            b.variant("swing_end_11");
            break;
         case 6:
            b.variant("swing_end_13");
            break;
         case 7:
            b.variant("swing_end_14");
            break;
         case 8:
            b.variant("swing_end_15");
            break;
         case 9:
            b.variant("swing_end_16");
            break;
         case 10:
            b.variant("swing_end_17");
            break;
         case 11:
            b.variant("swing_end_18");
            break;
         case 12:
            b.variant("swing_end_0");
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         default:
            break;
         case 44:
            b.variant("glowing");
            break;
         case 50:
            b.variant("default");
      }

   }

   private static void c_slam_down_tp_in(CinderScript b, int tick) {
      switch (tick) {
         case 32:
            b.variant("glowing");
         case 33:
         case 34:
         default:
            break;
         case 35:
            b.variant("swing_end_7");
            break;
         case 36:
            b.variant("swing_end_8");
            break;
         case 37:
            b.variant("swing_end_9");
            break;
         case 38:
            b.variant("swing_end_10");
            break;
         case 39:
            b.variant("swing_end_11");
            break;
         case 40:
            b.variant("swing_end_13");
            break;
         case 41:
            b.variant("swing_end_14");
            break;
         case 42:
            b.variant("swing_end_15");
            break;
         case 43:
            b.variant("swing_end_16");
            break;
         case 44:
            b.variant("swing_end_17");
            break;
         case 45:
            b.variant("swing_end_18");
            break;
         case 46:
            b.variant("swing_end_0");
      }

   }

   private static void c_slam_down_tp_in_and_away(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("orb_invisible");
            break;
         case 25:
            b.variant("glowing");
      }

   }

   private static void c_spinning(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_spinning_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("circle_invisible");
            b.set("facing_target", 1);
            break;
         case 15:
            fx_swing_attack_leaf_15_effects_0(b);
      }

   }

   private static void c_swing_attack_end(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("swing_end_6");
            break;
         case 1:
            b.variant("swing_end_7");
            break;
         case 2:
            b.variant("swing_end_8");
            break;
         case 3:
            b.variant("swing_end_9");
            break;
         case 4:
            b.variant("swing_end_10");
            break;
         case 5:
            b.variant("swing_end_11");
            break;
         case 6:
            b.variant("swing_end_13");
            break;
         case 7:
            b.variant("swing_end_14");
            break;
         case 8:
            b.variant("swing_end_15");
            break;
         case 9:
            b.variant("swing_end_16");
            break;
         case 10:
            b.variant("swing_end_17");
            break;
         case 11:
            b.variant("swing_end_18");
            break;
         case 12:
            b.variant("swing_end_0");
      }

   }

   private static void c_swing_attack_end_v2_tp_away(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("orb_invisible");
            if (!b.hasTag("aj.lothran_boss_test_1.disable_command_keyframes")) {
            }
            break;
         case 26:
            b.variant("glowing");
            break;
         case 32:
            b.variant("default");
      }

   }

   private static void c_tp_away_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("orb_invisible");
            break;
         case 25:
            b.variant("glowing");
            break;
         case 31:
            fx_tp_away_swing_attack_leaf_31_effects_0(b);
      }

   }

   private static void c_tp_in_above_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_above_attack_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 20:
            fx_tp_in_above_attack_leaf_20_effects_0(b);
      }

   }

   private static void c_tp_in_direct_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_direct_attack_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 20:
            fx_tp_in_direct_attack_leaf_20_effects_0(b);
      }

   }

   private static void c_tp_in_heavy_swing(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_heavy_swing_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            break;
         case 40:
            fx_tp_in_heavy_swing_leaf_40_effects_0(b);
      }

   }

   private static void c_tp_in_over_head(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_over_head_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 30:
            fx_tp_in_over_head_leaf_30_effects_0(b);
      }

   }

   private static void c_tp_in_slam_down(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_slam_down_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 33:
         case 34:
         case 47:
         case 50:
         case 51:
         case 52:
         case 53:
         case 55:
         case 56:
         case 57:
         case 58:
         case 59:
         case 60:
         case 61:
         case 62:
         case 63:
         case 64:
         case 65:
         case 66:
         case 67:
         case 68:
         case 69:
         case 70:
         case 71:
         case 73:
         case 74:
         case 75:
         case 76:
         case 77:
         case 78:
         default:
            break;
         case 32:
            fx_tp_in_slam_down_leaf_32_effects_0(b);
            break;
         case 35:
            fx_tp_in_slam_down_leaf_35_effects_0(b);
            break;
         case 36:
            fx_tp_in_slam_down_leaf_36_effects_0(b);
            break;
         case 37:
            fx_tp_in_slam_down_leaf_37_effects_0(b);
            break;
         case 38:
            fx_tp_in_slam_down_leaf_38_effects_0(b);
            break;
         case 39:
            fx_tp_in_slam_down_leaf_39_effects_0(b);
            break;
         case 40:
            fx_tp_in_slam_down_leaf_40_effects_0(b);
            break;
         case 41:
            fx_tp_in_slam_down_leaf_41_effects_0(b);
            break;
         case 42:
            fx_tp_in_slam_down_leaf_42_effects_0(b);
            break;
         case 43:
            fx_tp_in_slam_down_leaf_43_effects_0(b);
            break;
         case 44:
            fx_tp_in_slam_down_leaf_44_effects_0(b);
            break;
         case 45:
            fx_tp_in_slam_down_leaf_45_effects_0(b);
            break;
         case 46:
            b.variant("swing_end_0");
            break;
         case 48:
            fx_tp_in_slam_down_leaf_48_effects_0(b);
            break;
         case 49:
            fx_tp_in_slam_down_leaf_49_effects_0(b);
            break;
         case 54:
            b.variant("orb_invisible");
            break;
         case 72:
            fx_tp_in_slam_down_leaf_72_effects_0(b);
            break;
         case 79:
            fx_tp_in_slam_down_leaf_79_effects_0(b);
      }

   }

   private static void c_tp_in_swing_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_tp_in_swing_attack_leaf_0_effects_0(b);
            break;
         case 6:
            b.variant("default");
            b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
            break;
         case 20:
            b.play("end_swing_attack");
      }

   }

   private static void fx_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("above_attack/leaf_0_effects_0");
      b.cue("above_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 1);
      b.set("facing_target", 1);
      b.variant("default");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_above_attack_leaf_15_effects_0(CinderScript b) {
      b.cue("above_attack/leaf_15_effects_0");
      b.set("jump_to_marker", 3);
      b.set("facing_target", 0);
      b.play("slam_down");
      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
   }

   private static void fx_alternate_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("alternate_above_attack/leaf_0_effects_0");
      b.cue("alternate_above_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 1);
      b.cue("alternate_above_attack/leaf_0_effects_0");
      b.set("facing_target", 1);
      b.variant("default");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_alternate_above_attack_leaf_20_effects_0(CinderScript b) {
      b.cue("alternate_above_attack/leaf_20_effects_0");
      b.set("jump_to_marker", 3);
      b.set("facing_target", 0);
      b.play("slam_down");
      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
   }

   private static void fx_alternate_cutscene_part2_leaf_0_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.1D, 0.0D, 0.1D, 0.0D, 1));
   }

   private static void fx_alternate_cutscene_part2_leaf_192_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
      b.cue("alternate_cutscene_part2/leaf_192_effects_0");
      b.cue("alternate_cutscene_part2/leaf_192_effects_0");
      b.cue("alternate_cutscene_part2/leaf_192_effects_0");
      b.cue("alternate_cutscene_part2/leaf_192_effects_0");
   }

   private static void fx_alternate_direct_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("alternate_direct_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 2);
      b.cue("alternate_direct_attack/leaf_0_effects_0");
      b.cue("alternate_direct_attack/leaf_0_effects_0");
      b.variant("default");
      b.sound("slb.lothran.spinning_jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_alternate_direct_attack_leaf_15_effects_0(CinderScript b) {
      b.cue("alternate_direct_attack/leaf_15_effects_0");
      b.set("jump_to_marker", 4);
      b.set("facing_target", 0);
      b.set("spinning_meter", 1);
      b.set("spinning_active", 1);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("spinning");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("spinning_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("spinning_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("spinning_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("spinning_light");
      }

      b.play("fast_spinning");
   }

   private static void fx_alternative_fast_tp_in_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("alternative_fast_tp_in_above_attack/leaf_0_effects_0");
      b.cue("alternative_fast_tp_in_above_attack/leaf_0_effects_0");
   }

   private static void fx_alternative_tp_in_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("alternative_tp_in_above_attack/leaf_0_effects_0");
      b.cue("alternative_tp_in_above_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 1);
      b.set("facing_target", 1);
      b.cue("alternative_tp_in_above_attack/leaf_0_effects_0");
   }

   private static void fx_cutscene_part1_leaf_0_effects_0(CinderScript b) {
      b.cue("cutscene_part1/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.cue("cutscene_part1/leaf_0_effects_0");
      b.cue("cutscene_part1/leaf_0_effects_0");
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_cutscene_part1_leaf_28_effects_0(CinderScript b) {
      b.play("cutscene_part2");
   }

   private static void fx_cutscene_part2_leaf_0_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.1D, 0.0D, 0.1D, 0.0D, 1));
   }

   private static void fx_cutscene_part2_leaf_141_effects_0(CinderScript b) {
   }

   private static void fx_cutscene_part2_leaf_191_effects_0(CinderScript b) {
   }

   private static void fx_cutscene_part2_leaf_192_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
      b.particle("flame", true, -0.7D, 0.0D, 4.5D, 0.0D, 0.0D, 0.0D, 0.5D, 300);
      b.cue("cutscene_part2/leaf_192_effects_0");
      b.cue("cutscene_part2/leaf_192_effects_0");
      b.cue("cutscene_part2/leaf_192_effects_0");
      b.cue("cutscene_part2/leaf_192_effects_0");
   }

   private static void fx_cutscene_part2_leaf_24_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.05D, 0.0D, 0.05D, 0.0D, 1));
   }

   private static void fx_cutscene_part2_leaf_26_effects_0(CinderScript b) {
   }

   private static void fx_cutscene_part2_leaf_279_effects_0(CinderScript b) {
      b.play("cutscene_part3");
   }

   private static void fx_cutscene_part2_leaf_81_effects_0(CinderScript b) {
   }

   private static void fx_cutscene_part3_leaf_33_effects_0(CinderScript b) {
      b.set("cutscene_timer", 0);
      b.set("combo_meter", 0);
      b.set("lothran_weapon_element", 2);
      b.set("boss_phase", 3);
      b.cue("cutscene_part3/leaf_33_effects_0");
      b.cue("hitbox/mount");
      b.stopSound("record", "");
      b.cue("cutscene_part3/leaf_33_effects_0");
      if (b.in("boss_number", 2, 2)) {
         b.set("lothran_weapon_element", 4);
      }

      if (b.chance(0.5D)) {
         b.set("rng_number", 1);
      }

      if (b.in("rng_number", 0, 0)) {
         b.play("fast_above_attack");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("fast_direct_attack");
      }

      b.set("rng_number", 0);
      b.set("music_timer", 6040);
   }

   private static void fx_death_leaf_0_effects_0(CinderScript b) {
      b.pauseClip("fast_above_attack");
      b.pauseClip("fast_direct_attack");
      b.pauseClip("fast_end_heavy_swing");
      b.pauseClip("fast_end_swing_attack");
      b.pauseClip("fast_heavy_swing");
      b.pauseClip("fast_light_slam_down");
      b.pauseClip("fast_light_wave");
      b.pauseClip("fast_over_head");
      b.pauseClip("fast_slam_down");
      b.pauseClip("fast_spinning");
      b.pauseClip("fast_swing_attack");
      b.pauseClip("fast_tp_in_above_attack");
      b.pauseClip("fast_tp_in_direct_attack");
      b.pauseClip("fast_tp_in_heavy_swing");
      b.pauseClip("fast_tp_in_over_head");
      b.pauseClip("fast_tp_in_slam_down");
      b.pauseClip("fast_tp_in_swing_attack");
      b.pauseClip("fast_light_above_attack");
      b.pauseClip("fast_light_swing_attack");
      b.set("facing_target", 0);
      b.set("spinning_active", 0);
      b.particle("ash", false, 0.0D, 0.0D, 0.0D, 1.0D, 1.5D, 1.0D, 1.0D, 1000);
      b.cue("death/leaf_0_effects_0");
      b.cue("death/leaf_0_effects_0");
      b.cue("death/leaf_0_effects_0");
      b.sound("slb.lothran.death", "voice", 75.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.killing_blow", "voice", 75.0D, 0.0D, 1.0F, 1.0F);
      b.set("boss_health", 0);
   }

   private static void fx_death_leaf_60_effects_0(CinderScript b) {
      b.particle("campfire_cosy_smoke", false, 0.0D, 1.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 250);
      b.particle("flame", false, 0.0D, 1.0D, 0.0D, 0.0D, 0.0D, 0.0D, 1.0D, 200);
   }

   private static void fx_death_leaf_62_effects_0(CinderScript b) {
      b.cue("death/leaf_62_effects_0");
      b.fn("lothran/boss_died");
      b.removeRig();
   }

   private static void fx_direct_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("direct_attack/leaf_0_effects_0");
      b.cue("direct_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 2);
      b.cue("direct_attack/leaf_0_effects_0");
      b.variant("default");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_direct_attack_leaf_10_effects_0(CinderScript b) {
      b.cue("direct_attack/leaf_10_effects_0");
      b.set("jump_to_marker", 4);
      b.play("end_swing_attack");
   }

   private static void fx_end_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.pauseClip("spinning");
      b.pauseClip("fast_spinning");
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.set("spinning_active", 0);
      b.set("spinning_meter", 0);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_end_heavy_swing_leaf_10_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_end_heavy_swing_leaf_11_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_18");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant39");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant26");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant13");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant52");
      }

   }

   private static void fx_end_heavy_swing_leaf_1_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_7");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant28");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant15");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant2");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant41");
      }

   }

   private static void fx_end_heavy_swing_leaf_20_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("end_heavy_swing");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("end_heavy_swing");
      }

      b.cue("end_heavy_swing/leaf_20_effects_0");
   }

   private static void fx_end_heavy_swing_leaf_21_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_end_heavy_swing_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_end_heavy_swing_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_9");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant30");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant17");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant4");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant43");
      }

   }

   private static void fx_end_heavy_swing_leaf_46_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_end_heavy_swing_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_end_heavy_swing_leaf_52_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") > b.get("phase_2_health")) {
         b.set("boss_phase", 1);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") <= b.get("phase_2_health")) {
         b.set("cutscene_timer", 500);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/swing_attack_decider");
      }

   }

   private static void fx_end_heavy_swing_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_11");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant32");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant19");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant6");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant45");
      }

   }

   private static void fx_end_heavy_swing_leaf_6_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_end_heavy_swing_leaf_7_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_14");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant35");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant22");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant9");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant48");
      }

   }

   private static void fx_end_heavy_swing_leaf_8_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_end_heavy_swing_leaf_9_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_16");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant37");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant24");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant11");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant50");
      }

   }

   private static void fx_end_swing_attack_leaf_0_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_end_swing_attack_leaf_10_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_end_swing_attack_leaf_11_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_18");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant39");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant26");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant13");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant52");
      }

   }

   private static void fx_end_swing_attack_leaf_12_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("end_swing_attack");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("end_swing_attack");
      }

      b.cue("end_swing_attack/leaf_12_effects_0");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.fn("lothran/slam_attack_decider");
      }

   }

   private static void fx_end_swing_attack_leaf_13_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_end_swing_attack_leaf_1_effects_0(CinderScript b) {
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/swing_attack_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/swing_attack_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/swing_attack_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/swing_attack_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/swing_attack_dmg/hardcore");
      }

      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_7");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant28");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant15");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant2");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant41");
      }

   }

   private static void fx_end_swing_attack_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_end_swing_attack_leaf_36_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_end_swing_attack_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_9");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant30");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant17");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant4");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant43");
      }

   }

   private static void fx_end_swing_attack_leaf_43_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") > b.get("phase_2_health")) {
         b.set("boss_phase", 1);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") <= b.get("phase_2_health")) {
         b.set("cutscene_timer", 500);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/slam_attack_decider");
      }

   }

   private static void fx_end_swing_attack_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_end_swing_attack_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_11");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant32");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant19");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant6");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant45");
      }

   }

   private static void fx_end_swing_attack_leaf_6_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_end_swing_attack_leaf_7_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_14");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant35");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant22");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant9");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant48");
      }

   }

   private static void fx_end_swing_attack_leaf_8_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_end_swing_attack_leaf_9_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_16");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant37");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant24");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant11");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant50");
      }

   }

   private static void fx_fast_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_above_attack/leaf_0_effects_0");
      b.cue("fast_above_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 1);
      b.set("facing_target", 1);
      b.variant("default");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_above_attack_leaf_15_effects_0(CinderScript b) {
      b.cue("fast_above_attack/leaf_15_effects_0");
      b.set("jump_to_marker", 3);
      b.set("facing_target", 0);
      b.play("fast_slam_down");
      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
   }

   private static void fx_fast_direct_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_direct_attack/leaf_0_effects_0");
      b.cue("fast_direct_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 2);
      b.cue("fast_direct_attack/leaf_0_effects_0");
      b.variant("default");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_direct_attack_leaf_10_effects_0(CinderScript b) {
      b.cue("fast_direct_attack/leaf_10_effects_0");
      b.set("jump_to_marker", 4);
      b.play("fast_end_swing_attack");
   }

   private static void fx_fast_end_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.pauseClip("fast_spinning");
      b.pauseClip("spinning");
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.set("spinning_active", 0);
      b.set("spinning_meter", 0);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_13_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("fast_end_heavy_swing");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_end_heavy_swing");
      }

      b.cue("fast_end_heavy_swing/leaf_13_effects_0");
   }

   private static void fx_fast_end_heavy_swing_leaf_14_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_end_heavy_swing_leaf_1_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_27_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_31_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      b.fn("lothran/range_decider");
      b.fn("lothran/swing_attack_decider");
   }

   private static void fx_fast_end_heavy_swing_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_fast_end_heavy_swing_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_0_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_1_effects_0(CinderScript b) {
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.particle("flame", true, 0.0D, 1.875D, 4.0D, 3.0D, 0.25D, 3.0D, 0.5D, 50);
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/swing_attack_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/swing_attack_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/swing_attack_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/swing_attack_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/swing_attack_dmg/hardcore");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_28_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_32_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.in("boss_health", 601, 750)) {
         b.set("boss_phase", 2);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (b.in("boss_number", 2, 2) && b.in("boss_phase", 2, 2)) {
         b.set("lothran_weapon_element", 3);
      }

      if (b.in("boss_number", 2, 2) && b.in("boss_phase", 3, 3)) {
         b.set("lothran_weapon_element", 4);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/slam_attack_decider");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_fast_end_swing_attack_leaf_8_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("fast_end_swing_attack");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_end_swing_attack");
      }

      b.cue("fast_end_swing_attack/leaf_8_effects_0");
   }

   private static void fx_fast_end_swing_attack_leaf_9_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
   }

   private static void fx_fast_heavy_swing_leaf_24_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.set("spinning_meter", 0);
      b.set("spinning_active", 1);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("spinning");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("spinning_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("spinning_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("spinning_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("spinning_light");
      }

      b.play("fast_spinning");
   }

   private static void fx_fast_idle_loop_leaf_0_effects_0(CinderScript b) {
      b.at(0.0D, 2.6D, 2.5D, () -> b.particle("falling_dust:red_concrete", false, 0.0D, 0.0D, 0.0D, 0.1D, 0.0D, 0.1D, 0.0D, 1));
   }

   private static void fx_fast_idle_loop_leaf_24_effects_0(CinderScript b) {
      if (b.any(Sel.players().dist(0.0D, 25.0D).limit(1))) {
         b.fn("lothran/range_decider");
      }

      if (b.in("range_type", 1, Integer.MAX_VALUE)) {
         b.pauseClip("fast_idle_loop");
      }

      if (b.in("range_type", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/idle_end_decider");
      }

   }

   private static void fx_fast_idle_tp_in_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_light_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_light_above_attack/leaf_0_effects_0");
      b.cue("fast_light_above_attack/leaf_0_effects_0");
      b.set("jump_to_marker", 1);
      b.cue("fast_light_above_attack/leaf_0_effects_0");
      b.sound("slb.lothran.jump", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.followup_light_above_attack", "voice", 75.0D, 0.0D, 3.0F, 1.666F);
   }

   private static void fx_fast_light_above_attack_leaf_16_effects_0(CinderScript b) {
      b.cue("fast_light_above_attack/leaf_16_effects_0");
      b.set("jump_to_marker", 3);
      b.set("light_slam_meter", -1);
      b.play("fast_light_slam_down");
      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
   }

   private static void fx_fast_light_slam_down_leaf_0_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_fast_light_slam_down_leaf_15_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("fast_light_slam_down");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_light_slam_down");
      }

      b.cue("fast_light_slam_down/leaf_15_effects_0");
   }

   private static void fx_fast_light_slam_down_leaf_16_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_light_slam_down_leaf_1_effects_0(CinderScript b) {
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 1.0F, 1.0F));
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 1.0F, 1.0F);
      b.cue("fast_light_slam_down/leaf_1_effects_0");
      b.cue("fast_light_slam_down/leaf_1_effects_0");
      b.cue("fast_light_slam_down/leaf_1_effects_0");
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_fast_light_slam_down_leaf_2_effects_0(CinderScript b) {
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F));
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.cue("fast_light_slam_down/leaf_2_effects_0");
      b.cue("fast_light_slam_down/leaf_2_effects_0");
      b.cue("fast_light_slam_down/leaf_2_effects_0");
      if (b.in("light_slam_meter", -1, -1)) {
         b.set("light_slam_meter", 110);
      }

      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      b.particle("flame", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 1.0D, 300);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_fast_light_slam_down_leaf_31_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_light_slam_down_leaf_36_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      b.fn("lothran/range_decider");
      b.fn("lothran/swing_attack_decider");
   }

   private static void fx_fast_light_slam_down_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_fast_light_slam_down_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_fast_light_slam_down_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_fast_light_swing_attack_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.sound("slb.lothran.followup_light_wave", "voice", 75.0D, 0.0D, 3.0F, 1.666F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("default");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("ice_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("flame_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("blackflame_wave");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("default");
      }

   }

   private static void fx_fast_light_swing_attack_leaf_16_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("fast_light_above_attack");
   }

   private static void fx_fast_light_wave_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.cue("fast_light_wave/leaf_0_effects_0");
      b.sound("slb.lothran.light_wave", "voice", 75.0D, 0.0D, 3.0F, 1.666F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_light_wave_leaf_34_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("followup_fast_light_slam_down");
   }

   private static void fx_fast_light_wave_leaf_5_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("default");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("ice_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("flame_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("blackflame_wave");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("default");
      }

   }

   private static void fx_fast_over_head_leaf_15_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("fast_slam_down");
   }

   private static void fx_fast_slam_down_leaf_0_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_fast_slam_down_leaf_15_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("fast_slam_down");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_slam_down");
      }

      b.cue("fast_slam_down/leaf_15_effects_0");
   }

   private static void fx_fast_slam_down_leaf_16_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_slam_down_leaf_1_effects_0(CinderScript b) {
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F));
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_fast_slam_down_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_fast_slam_down_leaf_31_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_slam_down_leaf_36_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      b.fn("lothran/range_decider");
      b.fn("lothran/swing_attack_decider");
   }

   private static void fx_fast_slam_down_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      b.particle("flame", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 1.0D, 300);
   }

   private static void fx_fast_slam_down_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_fast_slam_down_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

   }

   private static void fx_fast_spinning_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_spinning/leaf_0_effects_0");
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_spinning_leaf_4_effects_0(CinderScript b) {
      b.cue("fast_spinning/leaf_4_effects_0");
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_swing_attack_leaf_10_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("fast_end_swing_attack");
   }

   private static void fx_fast_tp_in_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_tp_in_above_attack/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_above_attack_leaf_15_effects_0(CinderScript b) {
      b.play("fast_above_attack");
   }

   private static void fx_fast_tp_in_direct_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_tp_in_direct_attack/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_direct_attack_leaf_15_effects_0(CinderScript b) {
      b.set("rng_number", 0);
      if (b.chance(0.33D)) {
         b.set("rng_number", 1);
      }

      if (b.in("rng_number", 0, 0)) {
         b.play("fast_direct_attack");
      }

      if (b.in("rng_number", 1, 1)) {
         b.play("alternate_direct_attack");
      }

      b.set("rng_number", 0);
   }

   private static void fx_fast_tp_in_direct_attack_leaf_16_effects_0(CinderScript b) {
      b.play("fast_direct_attack");
   }

   private static void fx_fast_tp_in_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_tp_in_heavy_swing/leaf_0_effects_0");
      b.cue("fast_tp_in_heavy_swing/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.set("facing_target", 1);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_heavy_swing_leaf_24_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("spinning");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("spinning_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("spinning_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("spinning_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("spinning_light");
      }

      b.set("spinning_meter", 0);
      b.set("spinning_active", 1);
      b.set("facing_target", 0);
      b.play("fast_spinning");
   }

   private static void fx_fast_tp_in_over_head_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.cue("fast_tp_in_over_head/leaf_0_effects_0");
      b.cue("fast_tp_in_over_head/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_over_head_leaf_15_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("fast_slam_down");
   }

   private static void fx_fast_tp_in_slam_down_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_tp_in_slam_down/leaf_0_effects_0");
      b.set("facing_target", 1);
      b.cue("fast_tp_in_slam_down/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
   }

   private static void fx_fast_tp_in_slam_down_leaf_18_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_21_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_22_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.cue("fast_tp_in_slam_down/leaf_22_effects_0");
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      b.particle("block:cracked_deepslate_bricks", true, 0.0D, 0.0D, -1.0D, 1.5D, 0.0D, 1.5D, 1.0D, 750);
      b.particle("flame", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 1.0D, 300);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_23_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_24_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_25_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_26_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_29_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_tp_in_slam_down");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("fast_tp_in_slam_down");
      }

      b.cue("fast_tp_in_slam_down/leaf_29_effects_0");
   }

   private static void fx_fast_tp_in_slam_down_leaf_30_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_fast_tp_in_slam_down_leaf_44_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_slam_down_leaf_49_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      b.fn("lothran/range_decider");
      b.fn("lothran/swing_attack_decider");
   }

   private static void fx_fast_tp_in_swing_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("fast_tp_in_swing_attack/leaf_0_effects_0");
      b.cue("fast_tp_in_swing_attack/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.set("facing_target", 1);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_fast_tp_in_swing_attack_leaf_15_effects_0(CinderScript b) {
      b.play("fast_end_swing_attack");
      b.set("facing_target", 0);
   }

   private static void fx_followup_fast_light_slam_down_leaf_0_effects_0(CinderScript b) {
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F));
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.cue("followup_fast_light_slam_down/leaf_0_effects_0");
      b.cue("followup_fast_light_slam_down/leaf_0_effects_0");
      b.cue("followup_fast_light_slam_down/leaf_0_effects_0");
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_followup_fast_light_slam_down_leaf_15_effects_0(CinderScript b) {
      b.set("rng_number", 0);
      b.cue("followup_fast_light_slam_down/leaf_15_effects_0");
      if (b.in("rng_number", 1, 1)) {
         b.play("fast_light_swing_attack");
      }

      if (b.in("rng_number", 0, 0)) {
         b.play("followup_fast_light_wave");
      }

      b.set("rng_number", 0);
   }

   private static void fx_followup_fast_light_slam_down_leaf_1_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_followup_fast_light_slam_down_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      b.particle("flame", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 1.0D, 300);
   }

   private static void fx_followup_fast_light_slam_down_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_followup_fast_light_slam_down_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_followup_fast_light_slam_down_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_followup_fast_light_wave_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.sound("slb.lothran.followup_light_wave", "voice", 75.0D, 0.0D, 3.0F, 1.666F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("default");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("ice_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("flame_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("blackflame_wave");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("default");
      }

   }

   private static void fx_followup_fast_light_wave_leaf_16_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("fast_light_slam_down");
   }

   private static void fx_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
   }

   private static void fx_heavy_swing_leaf_40_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.set("spinning_meter", 0);
      b.set("spinning_active", 1);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("spinning");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("spinning_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("spinning_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("spinning_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("spinning_light");
      }

      b.play("spinning");
   }

   private static void fx_idle_end_jump_leaf_33_effects_0(CinderScript b) {
      b.set("combo_meter", 0);
      if (b.chance(0.5D)) {
         b.set("rng_number", 1);
      }

      if (b.in("rng_number", 0, 0) && b.in("boss_phase", 2, 2)) {
         b.play("above_attack");
      }

      if (b.in("rng_number", 1, 1) && b.in("boss_phase", 2, 2)) {
         b.play("direct_attack");
      }

      if (b.in("rng_number", 0, 0) && b.in("boss_phase", 3, 3)) {
         b.play("fast_above_attack");
      }

      if (b.in("rng_number", 1, 1) && b.in("boss_phase", 3, 3)) {
         b.play("fast_direct_attack");
      }

   }

   private static void fx_idle_end_tp_away_leaf_32_effects_0(CinderScript b) {
      b.cue("idle_end_tp_away/leaf_32_effects_0");
      b.cue("idle_end_tp_away/leaf_32_effects_0");
   }

   private static void fx_idle_end_tp_away_leaf_37_effects_0(CinderScript b) {
      b.cue("idle_end_tp_away/leaf_37_effects_0");
      b.cue("idle_end_tp_away/leaf_37_effects_0");
      b.cue("idle_end_tp_away/leaf_37_effects_0");
      if (b.global().in("bossbars_enabled", 1, 1)) {
         b.fn("lothran/boss_bar");
      }

      b.set("boss_start_initialized", 0);
      b.cue("idle_end_tp_away/leaf_37_effects_0");
      b.cue("hitbox/mount");
      if (b.in("boss_phase", 1, 1)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      b.fn("lothran/range_decider");
      b.fn("lothran/swing_attack_decider");
   }

   private static void fx_idle_end_tp_away_leaf_6_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_idle_loop_leaf_90_effects_0(CinderScript b) {
      b.cue("idle_loop/leaf_90_effects_0");
      if (b.in("range_type", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/boss_start");
      }

   }

   private static void fx_idle_tp_in_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.set("boss_active", 0);
      b.cue("idle_tp_in/leaf_0_effects_0");
      b.cue("idle_tp_in/leaf_0_effects_0");
      b.cue("idle_tp_in/leaf_0_effects_0");
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_light_slam_down_leaf_0_effects_0(CinderScript b) {
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F));
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.cue("light_slam_down/leaf_0_effects_0");
      b.at(0.0D, 0.0D, 8.0D, () -> b.effectRig("light_wave"));
      b.cue("light_slam_down/leaf_0_effects_0");
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_light_slam_down_leaf_10_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_light_slam_down_leaf_11_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_18");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant39");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant26");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant13");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant52");
      }

   }

   private static void fx_light_slam_down_leaf_13_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("light_slam_down");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("light_slam_down");
      }

      b.cue("light_slam_down/leaf_13_effects_0");
   }

   private static void fx_light_slam_down_leaf_14_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_light_slam_down_leaf_1_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_7");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant28");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant15");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant2");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant41");
      }

   }

   private static void fx_light_slam_down_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_light_slam_down_leaf_38_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_light_slam_down_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_9");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant30");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant17");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant4");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant43");
      }

   }

   private static void fx_light_slam_down_leaf_44_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") > b.get("phase_2_health")) {
         b.set("boss_phase", 1);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") <= b.get("phase_2_health")) {
         b.set("cutscene_timer", 500);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/swing_attack_decider");
      }

   }

   private static void fx_light_slam_down_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_light_slam_down_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_11");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant32");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant19");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant6");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant45");
      }

   }

   private static void fx_light_slam_down_leaf_6_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_light_slam_down_leaf_7_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_14");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant35");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant22");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant9");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant48");
      }

   }

   private static void fx_light_slam_down_leaf_8_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_light_slam_down_leaf_9_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_16");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant37");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant24");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant11");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant50");
      }

   }

   private static void fx_light_wave_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.cue("light_wave/leaf_0_effects_0");
      b.sound("slb.lothran.light_wave", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_light_wave_leaf_56_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("light_slam_down");
   }

   private static void fx_light_wave_leaf_6_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("default");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("ice_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("flame_wave");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("blackflame_wave");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("default");
      }

   }

   private static void fx_over_head_leaf_25_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("slam_down");
   }

   private static void fx_slam_down_leaf_0_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_slam_down_leaf_10_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_slam_down_leaf_11_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_18");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant39");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant26");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant13");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant52");
      }

   }

   private static void fx_slam_down_leaf_13_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("slam_down");
      }

      if (b.in("boss_phase", 2, 3) && !b.in("range_type", 0, 0) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("slam_down");
      }

      b.cue("slam_down/leaf_13_effects_0");
   }

   private static void fx_slam_down_leaf_14_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_slam_down_leaf_1_effects_0(CinderScript b) {
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.at(0.0D, 0.0D, 8.0D, () -> b.sound("slb.lothran.slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F));
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_7");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant28");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant15");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant2");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant41");
      }

   }

   private static void fx_slam_down_leaf_2_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

   }

   private static void fx_slam_down_leaf_38_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_slam_down_leaf_3_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_9");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant30");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant17");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant4");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant43");
      }

   }

   private static void fx_slam_down_leaf_44_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") <= b.get("phase_2_health")) {
         b.set("cutscene_timer", 500);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D))) {
         b.fn("lothran/boss_reset");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/swing_attack_decider");
      }

   }

   private static void fx_slam_down_leaf_4_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

   }

   private static void fx_slam_down_leaf_5_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_11");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant32");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant19");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant6");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant45");
      }

   }

   private static void fx_slam_down_leaf_6_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_slam_down_leaf_7_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_14");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant35");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant22");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant9");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant48");
      }

   }

   private static void fx_slam_down_leaf_8_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_slam_down_leaf_9_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_16");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant37");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant24");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant11");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant50");
      }

   }

   private static void fx_spinning_leaf_5_effects_0(CinderScript b) {
      b.cue("spinning/leaf_5_effects_0");
      b.sound("slb.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_swing_attack_leaf_15_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("end_swing_attack");
   }

   private static void fx_tp_away_swing_attack_leaf_31_effects_0(CinderScript b) {
      b.set("animation_number", 0);
      b.set("animation_timer", 60);
   }

   private static void fx_tp_in_above_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("tp_in_above_attack/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_above_attack_leaf_20_effects_0(CinderScript b) {
      b.play("above_attack");
   }

   private static void fx_tp_in_direct_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("tp_in_direct_attack/leaf_0_effects_0");
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_direct_attack_leaf_20_effects_0(CinderScript b) {
      b.play("direct_attack");
   }

   private static void fx_tp_in_heavy_swing_leaf_0_effects_0(CinderScript b) {
      b.cue("tp_in_heavy_swing/leaf_0_effects_0");
      b.cue("tp_in_heavy_swing/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.set("facing_target", 1);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_heavy_swing_leaf_40_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("spinning");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("spinning_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("spinning_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("spinning_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("spinning_light");
      }

      b.set("facing_target", 0);
      b.set("spinning_meter", 0);
      b.set("spinning_active", 1);
      b.play("spinning");
   }

   private static void fx_tp_in_over_head_leaf_0_effects_0(CinderScript b) {
      b.set("facing_target", 1);
      b.cue("tp_in_over_head/leaf_0_effects_0");
      b.cue("tp_in_over_head/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_over_head_leaf_30_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("slam_down");
   }

   private static void fx_tp_in_slam_down_leaf_0_effects_0(CinderScript b) {
      b.cue("tp_in_slam_down/leaf_0_effects_0");
      b.set("facing_target", 1);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
   }

   private static void fx_tp_in_slam_down_leaf_32_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_slam_down_leaf_35_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_6");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant27");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant14");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant1");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant40");
      }

   }

   private static void fx_tp_in_slam_down_leaf_36_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.cue("tp_in_slam_down/leaf_36_effects_0");
      if (b.global().in("boss_difficulty", 1, 1)) {
         b.fn("lothran/slam_down_dmg/easy");
      }

      if (b.global().in("boss_difficulty", 2, 2)) {
         b.fn("lothran/slam_down_dmg/normal");
      }

      if (b.global().in("boss_difficulty", 3, 3)) {
         b.fn("lothran/slam_down_dmg/difficult");
      }

      if (b.global().in("boss_difficulty", 4, 4)) {
         b.fn("lothran/slam_down_dmg/hard");
      }

      if (b.global().in("boss_difficulty", 5, 5)) {
         b.fn("lothran/slam_down_dmg/hardcore");
      }

      b.sound("slb.lothran.land", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.heavy_slam", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.lothran.voice", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (!b.in("jump_to_marker", 1, Integer.MAX_VALUE)) {
         b.particle("block:cracked_deepslate_bricks", true, 0.3D, 0.0D, 8.0D, 0.5D, 0.0D, 0.5D, 10.0D, 200);
      }

      b.particle("block:cracked_deepslate_bricks", true, 0.0D, 0.0D, -1.0D, 1.5D, 0.0D, 1.5D, 1.0D, 750);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_7");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant28");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant15");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant2");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant41");
      }

   }

   private static void fx_tp_in_slam_down_leaf_37_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_8");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant29");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant16");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant3");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant42");
      }

   }

   private static void fx_tp_in_slam_down_leaf_38_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_9");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant30");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant17");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant4");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant43");
      }

   }

   private static void fx_tp_in_slam_down_leaf_39_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_10");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant31");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant18");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant5");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant44");
      }

   }

   private static void fx_tp_in_slam_down_leaf_40_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_11");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant32");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant19");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant6");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant45");
      }

   }

   private static void fx_tp_in_slam_down_leaf_41_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_13");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant34");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant21");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant8");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant47");
      }

   }

   private static void fx_tp_in_slam_down_leaf_42_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_14");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant35");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant22");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant9");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant48");
      }

   }

   private static void fx_tp_in_slam_down_leaf_43_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_15");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant36");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant23");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant10");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant49");
      }

   }

   private static void fx_tp_in_slam_down_leaf_44_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_16");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant37");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant24");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant11");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant50");
      }

   }

   private static void fx_tp_in_slam_down_leaf_45_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("swing_end_17");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("new_variant38");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("new_variant25");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("new_variant12");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("new_variant51");
      }

   }

   private static void fx_tp_in_slam_down_leaf_48_effects_0(CinderScript b) {
      b.add("combo_meter", 1);
      b.fn("lothran/range_decider");
      if (b.in("boss_phase", 1, 1) && !b.in("range_type", 3, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("tp_in_slam_down");
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 2) && !b.in("range_type", 0, 0)) {
         b.pauseClip("tp_in_slam_down");
      }

      if (b.in("combo_meter", Integer.MIN_VALUE, 2)) {
         b.fn("lothran/swing_attack_decider");
      }

   }

   private static void fx_tp_in_slam_down_leaf_49_effects_0(CinderScript b) {
      b.particle("end_rod", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.5D, 50);
      b.sound("slb.lothran.teleport.out", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_tp_in_slam_down_leaf_72_effects_0(CinderScript b) {
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_slam_down_leaf_79_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 4);
      }

      if (b.in("boss_phase", 2, 3) && b.in("combo_meter", Integer.MIN_VALUE, 5)) {
         b.set("combo_meter", 5);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") > b.get("phase_2_health")) {
         b.set("boss_phase", 1);
      }

      if (b.in("boss_phase", 1, 1) && b.get("boss_health") <= b.get("phase_2_health")) {
         b.set("cutscene_timer", 500);
      }

      if (b.in("boss_phase", 1, 2) && b.get("boss_health") <= b.get("phase_3_health")) {
         b.set("cutscene_timer", 1000);
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/range_decider");
      }

      if (!b.in("cutscene_timer", 1, Integer.MAX_VALUE)) {
         b.fn("lothran/swing_attack_decider");
      }

   }

   private static void fx_tp_in_swing_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("tp_in_swing_attack/leaf_0_effects_0");
      b.cue("tp_in_swing_attack/leaf_0_effects_0");
      b.set("teleport_boolean", 0);
      b.set("facing_target", 1);
      b.sound("slb.lothran.teleport.in", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
      if (b.in("lothran_weapon_element", 1, 1)) {
         b.variant("glowing");
      }

      if (b.in("lothran_weapon_element", 2, 2)) {
         b.variant("glowing_ice");
      }

      if (b.in("lothran_weapon_element", 3, 3)) {
         b.variant("glowing_flame");
      }

      if (b.in("lothran_weapon_element", 4, 4)) {
         b.variant("glowing_blackflame");
      }

      if (b.in("lothran_weapon_element", 5, 5)) {
         b.variant("glowing");
      }

   }

   private static void fx_tp_in_swing_attack_leaf_20_effects_0(CinderScript b) {
      b.set("facing_target", 0);
      b.play("end_swing_attack");
   }
}
