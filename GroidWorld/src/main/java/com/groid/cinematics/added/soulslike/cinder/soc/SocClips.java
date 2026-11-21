package com.groid.cinematics.added.soulslike.cinder.soc;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.List;
import java.util.Map;

public final class SocClips {
   public static final Map<String, int[]> CLIPS = com.groid.cinematics.added.soulslike.cinder.script.CinderMaps.of("abyss", new int[]{50, 2}, "abyss2", new int[]{50, 2}, "abyss_old_movement", new int[]{50, 2}, "abyss_recovery", new int[]{20, 2}, "abyss_to_gael", new int[]{3, 2}, "abyss_to_heavy", new int[]{5, 2}, "abyss_to_jump_back", new int[]{6, 2}, "abyss_to_light", new int[]{5, 2}, "abyss_to_lightning_jump", new int[]{5, 2}, "abyss_to_lightning_smash", new int[]{5, 2}, "abyss_to_nameless", new int[]{5, 2}, "abyss_to_running", new int[]{7, 2}, "animation2", new int[]{10, 0}, "backwards", new int[]{36, 1}, "backwards_to_abyss", new int[]{5, 2}, "backwards_to_gael", new int[]{3, 2}, "backwards_to_heavy", new int[]{5, 2}, "backwards_to_idle", new int[]{5, 2}, "backwards_to_jump_back", new int[]{5, 2}, "backwards_to_light", new int[]{5, 2}, "backwards_to_lightning_jump", new int[]{5, 2}, "backwards_to_lightning_smash", new int[]{5, 2}, "backwards_to_lightning_throw", new int[]{36, 2}, "backwards_to_nameless", new int[]{5, 2}, "backwards_to_running", new int[]{5, 2}, "combo_test_rotation_fixed", new int[]{43, 2}, "death", new int[]{155, 2}, "death2", new int[]{155, 2}, "gael", new int[]{66, 2}, "gael2", new int[]{66, 2}, "gael_recovery", new int[]{20, 2}, "gael_to_abyss", new int[]{5, 2}, "gael_to_heavy", new int[]{5, 2}, "gael_to_jump_back", new int[]{5, 2}, "gael_to_light", new int[]{5, 2}, "gael_to_lightning_jump", new int[]{5, 2}, "gael_to_lightning_smash", new int[]{5, 2}, "gael_to_nameless", new int[]{5, 2}, "gael_to_running", new int[]{11, 2}, "gigant_lightning_bolt", new int[]{287, 2}, "gigant_lightning_bolt2", new int[]{287, 2}, "heavy", new int[]{30, 2}, "heavy_backflip", new int[]{32, 2}, "heavy_backflip2", new int[]{32, 2}, "heavy_recovery", new int[]{20, 2}, "heavy_swing2", new int[]{15, 2}, "heavy_to_abyss", new int[]{5, 2}, "heavy_to_gael", new int[]{3, 2}, "heavy_to_jump_back", new int[]{5, 2}, "heavy_to_light", new int[]{5, 2}, "heavy_to_lightning_jump", new int[]{5, 2}, "heavy_to_lightning_smash", new int[]{5, 2}, "heavy_to_nameless", new int[]{5, 2}, "heavy_to_running", new int[]{5, 2}, "idle", new int[]{50, 1}, "idle_to_running", new int[]{2, 2}, "jump_attack_to_running", new int[]{12, 0}, "jump_back", new int[]{12, 2}, "jump_back2", new int[]{12, 2}, "jump_back_kamehameha", new int[]{12, 2}, "jump_back_light_swing", new int[]{23, 2}, "jump_back_running", new int[]{14, 0}, "jump_back_to_abyss", new int[]{3, 2}, "jump_back_to_back", new int[]{3, 2}, "jump_back_to_back_kamehameha", new int[]{3, 2}, "jump_back_to_gael", new int[]{3, 2}, "jump_back_to_lightning_jump", new int[]{5, 2}, "jump_back_to_nameless", new int[]{5, 2}, "jump_back_to_thrust", new int[]{10, 2}, "kamehameha", new int[]{101, 2}, "kamehameha2", new int[]{100, 2}, "kamehameha_recovery", new int[]{20, 2}, "kamehameha_to_abyss", new int[]{5, 2}, "kamehameha_to_gael", new int[]{3, 2}, "kamehameha_to_heavy", new int[]{5, 2}, "kamehameha_to_jump_back", new int[]{5, 2}, "kamehameha_to_light", new int[]{5, 2}, "kamehameha_to_nameless", new int[]{5, 2}, "kamehameha_to_running", new int[]{5, 2}, "light", new int[]{15, 2}, "light_recovery", new int[]{20, 2}, "light_swing2", new int[]{15, 2}, "light_swing3", new int[]{15, 2}, "light_swing_to_running", new int[]{46, 2}, "light_to_abyss", new int[]{5, 2}, "light_to_gael", new int[]{3, 2}, "light_to_jump_back", new int[]{5, 2}, "light_to_lightning_jump", new int[]{5, 2}, "light_to_lightning_smash", new int[]{5, 2}, "light_to_nameless", new int[]{5, 2}, "light_to_running", new int[]{5, 2}, "light_to_running2", new int[]{15, 2}, "lightning_catch", new int[]{57, 2}, "lightning_catch2", new int[]{57, 2}, "lightning_catch3", new int[]{57, 2}, "lightning_catch5", new int[]{57, 2}, "lightning_jump", new int[]{83, 2}, "lightning_jump2", new int[]{83, 2}, "lightning_jump_og", new int[]{60, 2}, "lightning_jump_recovery", new int[]{20, 2}, "lightning_jump_to_abyss", new int[]{5, 2}, "lightning_jump_to_gael", new int[]{3, 2}, "lightning_jump_to_heavy", new int[]{5, 2}, "lightning_jump_to_jump_back", new int[]{5, 2}, "lightning_jump_to_light", new int[]{5, 2}, "lightning_jump_to_lightning_smash", new int[]{5, 2}, "lightning_jump_to_nameless", new int[]{5, 2}, "lightning_jump_to_running", new int[]{5, 2}, "lightning_smash", new int[]{81, 2}, "lightning_smash2", new int[]{81, 2}, "lightning_smash3", new int[]{101, 2}, "lightning_smash_recovery", new int[]{20, 2}, "lightning_smash_to_abyss", new int[]{5, 2}, "lightning_smash_to_gael", new int[]{3, 2}, "lightning_smash_to_heavy", new int[]{5, 2}, "lightning_smash_to_jump_back", new int[]{5, 2}, "lightning_smash_to_light", new int[]{5, 2}, "lightning_smash_to_lightning_jump", new int[]{5, 2}, "lightning_smash_to_nameless", new int[]{5, 2}, "lightning_smash_to_running", new int[]{5, 2}, "nameless", new int[]{36, 2}, "nameless2", new int[]{36, 2}, "nameless_old_tp_commands", new int[]{36, 2}, "nameless_recovery", new int[]{20, 2}, "nameless_to_abyss", new int[]{5, 2}, "nameless_to_gael", new int[]{3, 2}, "nameless_to_heavy", new int[]{5, 2}, "nameless_to_jump_back", new int[]{5, 2}, "nameless_to_light", new int[]{5, 2}, "nameless_to_lightning_jump", new int[]{5, 2}, "nameless_to_lightning_smash", new int[]{5, 2}, "nameless_to_running", new int[]{5, 2}, "og_abyss_watchers", new int[]{45, 2}, "og_gael_jump", new int[]{77, 2}, "og_heavy_swing", new int[]{20, 2}, "og_light_swing", new int[]{23, 2}, "old_combo_test_rotation_fixed", new int[]{43, 2}, "old_heavy_swing_rotation_fixed", new int[]{15, 2}, "old_light_swing_rotation_fixed", new int[]{10, 2}, "old_running_to_heavy_swing", new int[]{30, 0}, "pause_all_as_root.mcfunction", new int[]{0, 0}, "phase_change", new int[]{351, 2}, "phase_change2", new int[]{351, 2}, "phase_change_part_2", new int[]{40, 2}, "phase_change_part_3", new int[]{9, 2}, "recovery_to_backwards", new int[]{5, 2}, "running", new int[]{12, 1}, "running_staff", new int[]{18, 1}, "running_sword", new int[]{18, 1}, "running_to_abyss", new int[]{4, 2}, "running_to_backwards", new int[]{10, 2}, "running_to_gael", new int[]{3, 2}, "running_to_heavy", new int[]{5, 2}, "running_to_jump_back", new int[]{4, 2}, "running_to_light", new int[]{5, 2}, "running_to_lightning_jump", new int[]{5, 2}, "running_to_lightning_smash", new int[]{5, 2}, "running_to_lightning_throw", new int[]{31, 2}, "running_to_nameless", new int[]{5, 2}, "running_to_thrust", new int[]{10, 2}, "squatting", new int[]{1, 0}, "swing_combo_test", new int[]{40, 2}, "thrust", new int[]{13, 2}, "thrust2", new int[]{13, 2}, "tick.mcfunction", new int[]{0, 0}, "used_swing_pose", new int[]{5, 0});
   public static final List<String> TICK_ORDER = List.of("running_sword", "running_staff", "animation2", "squatting", "jump_attack_to_running", "og_light_swing", "old_light_swing_rotation_fixed", "og_heavy_swing", "old_heavy_swing_rotation_fixed", "combo_test_rotation_fixed", "old_combo_test_rotation_fixed", "light_to_running2", "swing_combo_test", "used_swing_pose", "light_swing2", "light_swing3", "jump_back_light_swing", "light_swing_to_running", "heavy_swing2", "og_gael_jump", "og_abyss_watchers", "jump_back_running", "old_running_to_heavy_swing", "lightning_jump_og", "phase_change_part_2", "phase_change_part_3", "abyss_old_movement", "idle", "idle_to_running", "backwards", "backwards_to_idle", "backwards_to_running", "backwards_to_heavy", "backwards_to_abyss", "backwards_to_jump_back", "backwards_to_light", "backwards_to_nameless", "backwards_to_gael", "backwards_to_lightning_smash", "backwards_to_lightning_jump", "recovery_to_backwards", "running", "running_to_heavy", "running_to_abyss", "running_to_jump_back", "running_to_gael", "running_to_light", "running_to_nameless", "running_to_thrust", "running_to_backwards", "running_to_lightning_smash", "running_to_lightning_jump", "heavy", "heavy_backflip", "heavy_backflip2", "heavy_to_running", "heavy_to_light", "heavy_to_abyss", "heavy_to_jump_back", "heavy_to_gael", "heavy_to_nameless", "heavy_to_lightning_smash", "heavy_to_lightning_jump", "heavy_recovery", "light", "light_to_running", "light_to_abyss", "light_to_jump_back", "light_to_nameless", "light_recovery", "light_to_gael", "light_to_lightning_smash", "light_to_lightning_jump", "abyss", "abyss2", "abyss_to_running", "abyss_to_light", "abyss_to_heavy", "abyss_to_gael", "abyss_to_nameless", "abyss_to_jump_back", "abyss_to_lightning_smash", "abyss_to_lightning_jump", "abyss_recovery", "gael", "gael2", "gael_to_running", "gael_to_light", "gael_to_heavy", "gael_to_abyss", "gael_to_jump_back", "gael_to_nameless", "gael_to_lightning_smash", "gael_to_lightning_jump", "gael_recovery", "jump_back_kamehameha", "jump_back_to_back_kamehameha", "jump_back", "jump_back2", "jump_back_to_back", "jump_back_to_abyss", "jump_back_to_nameless", "jump_back_to_gael", "jump_back_to_thrust", "jump_back_to_lightning_jump", "kamehameha", "kamehameha2", "kamehameha_recovery", "kamehameha_to_running", "kamehameha_to_heavy", "kamehameha_to_light", "kamehameha_to_nameless", "kamehameha_to_abyss", "kamehameha_to_gael", "kamehameha_to_jump_back", "thrust", "thrust2", "nameless", "nameless_old_tp_commands", "nameless2", "nameless_to_running", "nameless_to_light", "nameless_to_heavy", "nameless_to_abyss", "nameless_to_gael", "nameless_to_jump_back", "nameless_to_lightning_smash", "nameless_to_lightning_jump", "nameless_recovery", "phase_change", "phase_change2", "lightning_jump", "lightning_jump2", "lightning_jump_to_running", "lightning_jump_to_lightning_smash", "lightning_jump_to_light", "lightning_jump_to_heavy", "lightning_jump_to_abyss", "lightning_jump_to_jump_back", "lightning_jump_to_nameless", "lightning_jump_to_gael", "lightning_jump_recovery", "lightning_smash", "lightning_smash3", "lightning_smash2", "lightning_smash_to_running", "lightning_smash_to_light", "lightning_smash_to_heavy", "lightning_smash_to_abyss", "lightning_smash_to_jump_back", "lightning_smash_to_gael", "lightning_smash_to_nameless", "lightning_smash_to_lightning_jump", "lightning_smash_recovery", "backwards_to_lightning_throw", "running_to_lightning_throw", "lightning_catch3", "lightning_catch5", "lightning_catch", "lightning_catch2", "gigant_lightning_bolt", "gigant_lightning_bolt2", "death", "death2");

   private SocClips() {
   }

   public static void frame(CinderScript b, String clip, int tick) {
      switch (clip) {
         case "abyss":
            c_abyss(b, tick);
            break;
         case "abyss2":
            c_abyss2(b, tick);
            break;
         case "abyss_old_movement":
            c_abyss_old_movement(b, tick);
            break;
         case "abyss_recovery":
            c_abyss_recovery(b, tick);
            break;
         case "abyss_to_gael":
            c_abyss_to_gael(b, tick);
            break;
         case "abyss_to_heavy":
            c_abyss_to_heavy(b, tick);
            break;
         case "abyss_to_jump_back":
            c_abyss_to_jump_back(b, tick);
            break;
         case "abyss_to_light":
            c_abyss_to_light(b, tick);
            break;
         case "abyss_to_lightning_jump":
            c_abyss_to_lightning_jump(b, tick);
            break;
         case "abyss_to_lightning_smash":
            c_abyss_to_lightning_smash(b, tick);
            break;
         case "abyss_to_nameless":
            c_abyss_to_nameless(b, tick);
            break;
         case "abyss_to_running":
            c_abyss_to_running(b, tick);
            break;
         case "backwards":
            c_backwards(b, tick);
            break;
         case "backwards_to_abyss":
            c_backwards_to_abyss(b, tick);
            break;
         case "backwards_to_gael":
            c_backwards_to_gael(b, tick);
            break;
         case "backwards_to_heavy":
            c_backwards_to_heavy(b, tick);
            break;
         case "backwards_to_idle":
            c_backwards_to_idle(b, tick);
            break;
         case "backwards_to_jump_back":
            c_backwards_to_jump_back(b, tick);
            break;
         case "backwards_to_light":
            c_backwards_to_light(b, tick);
            break;
         case "backwards_to_lightning_jump":
            c_backwards_to_lightning_jump(b, tick);
            break;
         case "backwards_to_lightning_smash":
            c_backwards_to_lightning_smash(b, tick);
            break;
         case "backwards_to_lightning_throw":
            c_backwards_to_lightning_throw(b, tick);
            break;
         case "backwards_to_nameless":
            c_backwards_to_nameless(b, tick);
            break;
         case "backwards_to_running":
            c_backwards_to_running(b, tick);
            break;
         case "death":
            c_death(b, tick);
            break;
         case "death2":
            c_death2(b, tick);
            break;
         case "gael":
            c_gael(b, tick);
            break;
         case "gael2":
            c_gael2(b, tick);
            break;
         case "gael_recovery":
            c_gael_recovery(b, tick);
            break;
         case "gael_to_abyss":
            c_gael_to_abyss(b, tick);
            break;
         case "gael_to_heavy":
            c_gael_to_heavy(b, tick);
            break;
         case "gael_to_jump_back":
            c_gael_to_jump_back(b, tick);
            break;
         case "gael_to_light":
            c_gael_to_light(b, tick);
            break;
         case "gael_to_lightning_jump":
            c_gael_to_lightning_jump(b, tick);
            break;
         case "gael_to_lightning_smash":
            c_gael_to_lightning_smash(b, tick);
            break;
         case "gael_to_nameless":
            c_gael_to_nameless(b, tick);
            break;
         case "gael_to_running":
            c_gael_to_running(b, tick);
            break;
         case "gigant_lightning_bolt":
            c_gigant_lightning_bolt(b, tick);
            break;
         case "gigant_lightning_bolt2":
            c_gigant_lightning_bolt2(b, tick);
            break;
         case "heavy":
            c_heavy(b, tick);
            break;
         case "heavy_backflip":
            c_heavy_backflip(b, tick);
            break;
         case "heavy_backflip2":
            c_heavy_backflip2(b, tick);
            break;
         case "heavy_recovery":
            c_heavy_recovery(b, tick);
            break;
         case "heavy_to_abyss":
            c_heavy_to_abyss(b, tick);
            break;
         case "heavy_to_gael":
            c_heavy_to_gael(b, tick);
            break;
         case "heavy_to_jump_back":
            c_heavy_to_jump_back(b, tick);
            break;
         case "heavy_to_light":
            c_heavy_to_light(b, tick);
            break;
         case "heavy_to_lightning_jump":
            c_heavy_to_lightning_jump(b, tick);
            break;
         case "heavy_to_lightning_smash":
            c_heavy_to_lightning_smash(b, tick);
            break;
         case "heavy_to_nameless":
            c_heavy_to_nameless(b, tick);
            break;
         case "heavy_to_running":
            c_heavy_to_running(b, tick);
            break;
         case "idle":
            c_idle(b, tick);
            break;
         case "idle_to_running":
            c_idle_to_running(b, tick);
            break;
         case "jump_back":
            c_jump_back(b, tick);
            break;
         case "jump_back2":
            c_jump_back2(b, tick);
            break;
         case "jump_back_kamehameha":
            c_jump_back_kamehameha(b, tick);
            break;
         case "jump_back_to_abyss":
            c_jump_back_to_abyss(b, tick);
            break;
         case "jump_back_to_back":
            c_jump_back_to_back(b, tick);
            break;
         case "jump_back_to_back_kamehameha":
            c_jump_back_to_back_kamehameha(b, tick);
            break;
         case "jump_back_to_gael":
            c_jump_back_to_gael(b, tick);
            break;
         case "jump_back_to_lightning_jump":
            c_jump_back_to_lightning_jump(b, tick);
            break;
         case "jump_back_to_nameless":
            c_jump_back_to_nameless(b, tick);
            break;
         case "jump_back_to_thrust":
            c_jump_back_to_thrust(b, tick);
            break;
         case "kamehameha":
            c_kamehameha(b, tick);
            break;
         case "kamehameha2":
            c_kamehameha2(b, tick);
            break;
         case "kamehameha_recovery":
            c_kamehameha_recovery(b, tick);
            break;
         case "kamehameha_to_abyss":
            c_kamehameha_to_abyss(b, tick);
            break;
         case "kamehameha_to_gael":
            c_kamehameha_to_gael(b, tick);
            break;
         case "kamehameha_to_heavy":
            c_kamehameha_to_heavy(b, tick);
            break;
         case "kamehameha_to_jump_back":
            c_kamehameha_to_jump_back(b, tick);
            break;
         case "kamehameha_to_light":
            c_kamehameha_to_light(b, tick);
            break;
         case "kamehameha_to_nameless":
            c_kamehameha_to_nameless(b, tick);
            break;
         case "kamehameha_to_running":
            c_kamehameha_to_running(b, tick);
            break;
         case "light":
            c_light(b, tick);
            break;
         case "light_recovery":
            c_light_recovery(b, tick);
            break;
         case "light_to_abyss":
            c_light_to_abyss(b, tick);
            break;
         case "light_to_gael":
            c_light_to_gael(b, tick);
            break;
         case "light_to_jump_back":
            c_light_to_jump_back(b, tick);
            break;
         case "light_to_lightning_jump":
            c_light_to_lightning_jump(b, tick);
            break;
         case "light_to_lightning_smash":
            c_light_to_lightning_smash(b, tick);
            break;
         case "light_to_nameless":
            c_light_to_nameless(b, tick);
            break;
         case "light_to_running":
            c_light_to_running(b, tick);
            break;
         case "light_to_running2":
            c_light_to_running2(b, tick);
            break;
         case "lightning_catch":
            c_lightning_catch(b, tick);
            break;
         case "lightning_catch2":
            c_lightning_catch2(b, tick);
            break;
         case "lightning_catch3":
            c_lightning_catch3(b, tick);
            break;
         case "lightning_catch5":
            c_lightning_catch5(b, tick);
            break;
         case "lightning_jump":
            c_lightning_jump(b, tick);
            break;
         case "lightning_jump2":
            c_lightning_jump2(b, tick);
            break;
         case "lightning_jump_recovery":
            c_lightning_jump_recovery(b, tick);
            break;
         case "lightning_jump_to_abyss":
            c_lightning_jump_to_abyss(b, tick);
            break;
         case "lightning_jump_to_gael":
            c_lightning_jump_to_gael(b, tick);
            break;
         case "lightning_jump_to_heavy":
            c_lightning_jump_to_heavy(b, tick);
            break;
         case "lightning_jump_to_jump_back":
            c_lightning_jump_to_jump_back(b, tick);
            break;
         case "lightning_jump_to_light":
            c_lightning_jump_to_light(b, tick);
            break;
         case "lightning_jump_to_lightning_smash":
            c_lightning_jump_to_lightning_smash(b, tick);
            break;
         case "lightning_jump_to_nameless":
            c_lightning_jump_to_nameless(b, tick);
            break;
         case "lightning_jump_to_running":
            c_lightning_jump_to_running(b, tick);
            break;
         case "lightning_smash":
            c_lightning_smash(b, tick);
            break;
         case "lightning_smash2":
            c_lightning_smash2(b, tick);
            break;
         case "lightning_smash3":
            c_lightning_smash3(b, tick);
            break;
         case "lightning_smash_recovery":
            c_lightning_smash_recovery(b, tick);
            break;
         case "lightning_smash_to_abyss":
            c_lightning_smash_to_abyss(b, tick);
            break;
         case "lightning_smash_to_gael":
            c_lightning_smash_to_gael(b, tick);
            break;
         case "lightning_smash_to_heavy":
            c_lightning_smash_to_heavy(b, tick);
            break;
         case "lightning_smash_to_jump_back":
            c_lightning_smash_to_jump_back(b, tick);
            break;
         case "lightning_smash_to_light":
            c_lightning_smash_to_light(b, tick);
            break;
         case "lightning_smash_to_lightning_jump":
            c_lightning_smash_to_lightning_jump(b, tick);
            break;
         case "lightning_smash_to_nameless":
            c_lightning_smash_to_nameless(b, tick);
            break;
         case "lightning_smash_to_running":
            c_lightning_smash_to_running(b, tick);
            break;
         case "nameless":
            c_nameless(b, tick);
            break;
         case "nameless2":
            c_nameless2(b, tick);
            break;
         case "nameless_old_tp_commands":
            c_nameless_old_tp_commands(b, tick);
            break;
         case "nameless_recovery":
            c_nameless_recovery(b, tick);
            break;
         case "nameless_to_abyss":
            c_nameless_to_abyss(b, tick);
            break;
         case "nameless_to_gael":
            c_nameless_to_gael(b, tick);
            break;
         case "nameless_to_heavy":
            c_nameless_to_heavy(b, tick);
            break;
         case "nameless_to_jump_back":
            c_nameless_to_jump_back(b, tick);
            break;
         case "nameless_to_light":
            c_nameless_to_light(b, tick);
            break;
         case "nameless_to_lightning_jump":
            c_nameless_to_lightning_jump(b, tick);
            break;
         case "nameless_to_lightning_smash":
            c_nameless_to_lightning_smash(b, tick);
            break;
         case "nameless_to_running":
            c_nameless_to_running(b, tick);
            break;
         case "og_abyss_watchers":
            c_og_abyss_watchers(b, tick);
            break;
         case "og_gael_jump":
            c_og_gael_jump(b, tick);
            break;
         case "phase_change":
            c_phase_change(b, tick);
            break;
         case "phase_change2":
            c_phase_change2(b, tick);
            break;
         case "recovery_to_backwards":
            c_recovery_to_backwards(b, tick);
            break;
         case "running":
            c_running(b, tick);
            break;
         case "running_to_abyss":
            c_running_to_abyss(b, tick);
            break;
         case "running_to_backwards":
            c_running_to_backwards(b, tick);
            break;
         case "running_to_gael":
            c_running_to_gael(b, tick);
            break;
         case "running_to_heavy":
            c_running_to_heavy(b, tick);
            break;
         case "running_to_jump_back":
            c_running_to_jump_back(b, tick);
            break;
         case "running_to_light":
            c_running_to_light(b, tick);
            break;
         case "running_to_lightning_jump":
            c_running_to_lightning_jump(b, tick);
            break;
         case "running_to_lightning_smash":
            c_running_to_lightning_smash(b, tick);
            break;
         case "running_to_lightning_throw":
            c_running_to_lightning_throw(b, tick);
            break;
         case "running_to_nameless":
            c_running_to_nameless(b, tick);
            break;
         case "running_to_thrust":
            c_running_to_thrust(b, tick);
            break;
         case "thrust":
            c_thrust(b, tick);
            break;
         case "thrust2":
            c_thrust2(b, tick);
      }

   }

   private static void c_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_abyss_leaf_0_effects_0(b);
            break;
         case 1:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.176D, -0.524D);
            }
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.137D, -0.684D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.147D, -0.647D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.165D, -0.628D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.011D, -0.305D);
            }
            break;
         case 6:
            fx_abyss_leaf_6_effects_0(b);
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 13:
         case 14:
         case 15:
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
         case 46:
         case 47:
         case 48:
         case 49:
         default:
            break;
         case 12:
            b.sound("slb.soc.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 16:
            fx_abyss_leaf_16_effects_0(b);
            break;
         case 17:
            fx_abyss_leaf_17_effects_0(b);
            break;
         case 18:
            fx_abyss_leaf_18_effects_0(b);
            break;
         case 19:
            fx_abyss_leaf_19_effects_0(b);
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.501D);
            }
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 22:
            fx_abyss_leaf_22_effects_0(b);
            break;
         case 23:
            fx_abyss_leaf_23_effects_0(b);
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 25:
            fx_abyss_leaf_25_effects_0(b);
            break;
         case 26:
            fx_abyss_leaf_26_effects_0(b);
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.136D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.294D);
            }
            break;
         case 30:
            fx_abyss_leaf_30_effects_0(b);
            break;
         case 31:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 50:
            fx_abyss_leaf_50_effects_0(b);
      }

   }

   private static void c_abyss2(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 6:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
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
         case 46:
         case 47:
         case 48:
         case 49:
         default:
            break;
         case 17:
            b.set("movement_mode", 0);
            break;
         case 18:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 19:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.067D, 0.026D, 0.0D);
            }
            break;
         case 50:
            fx_abyss2_leaf_50_effects_0(b);
      }

   }

   private static void c_abyss_old_movement(CinderScript b, int tick) {
      switch (tick) {
         case 50:
            b.fn("soc/attack_decider/abyss");
         default:
      }
   }

   private static void c_abyss_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_abyss_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_abyss_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_abyss_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_abyss_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_abyss_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_abyss_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_abyss_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_abyss_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 7:
            b.play("running");
         default:
      }
   }

   private static void c_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_backwards_leaf_0_effects_0(b);
            break;
         case 1:
            fx_backwards_leaf_1_effects_0(b);
            break;
         case 2:
            if (!b.in("boss_phase_change", 1, 1) && b.in("movement_active", 0, 0)) {
               b.fn("soc/after_attack_close_range");
            }
            break;
         case 7:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 17:
            b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 25:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 35:
            fx_backwards_leaf_35_effects_0(b);
            break;
         case 36:
            fx_backwards_leaf_36_effects_0(b);
      }

   }

   private static void c_backwards_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_backwards_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_backwards_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_backwards_to_idle(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_backwards_to_idle_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_backwards_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_backwards_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_backwards_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_backwards_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_backwards_to_lightning_throw(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_spear");
            fx_backwards_to_lightning_throw_leaf_0_effects_0(b);
            break;
         case 20:
            b.variant("empty_hand");
            b.at(-1.0D, 2.0D, 1.0D, () -> b.effectRigAtTarget("soc_lightning_spear"));
            break;
         case 25:
            b.variant("lightning_sword");
            break;
         case 35:
            fx_backwards_to_lightning_throw_leaf_35_effects_0(b);
      }

   }

   private static void c_backwards_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_backwards_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_backwards_to_running_leaf_0_effects_0(b);
            break;
         case 5:
            b.play("running");
      }

   }

   private static void c_death(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_death_leaf_0_effects_0(b);
            break;
         case 9:
            b.sound("slb.soc.death.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 40:
            b.variant("default");
            break;
         case 52:
            b.sound("slb.soc.death.3", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 120:
            b.sound("slb.soc.death.4", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 130:
            b.variant("fade_away_1");
            break;
         case 138:
            b.variant("fade_away_2");
            break;
         case 146:
            b.variant("fade_away_3");
            break;
         case 155:
            fx_death_leaf_155_effects_0(b);
      }

   }

   private static void c_death2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_death2_leaf_0_effects_0(b);
            break;
         case 9:
            b.sound("slb.soc.death.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 40:
            b.variant("default");
            break;
         case 52:
            b.sound("slb.soc.death.3", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 120:
            b.sound("slb.soc.death.4", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 134:
            b.variant("fade_away_1");
            break;
         case 142:
            b.variant("fade_away_2");
            break;
         case 150:
            b.variant("fade_away_3");
            break;
         case 155:
            b.removeRig();
      }

   }

   private static void c_gael(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 1:
            fx_gael_leaf_1_effects_0(b);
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
         case 46:
         case 47:
         case 48:
         case 49:
         case 51:
         case 52:
         case 53:
         case 54:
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
         default:
            break;
         case 18:
            b.sound("slb.soc.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 21:
            fx_gael_leaf_21_effects_0(b);
            break;
         case 22:
            fx_gael_leaf_22_effects_0(b);
            break;
         case 23:
            fx_gael_leaf_23_effects_0(b);
            break;
         case 24:
            fx_gael_leaf_24_effects_0(b);
            break;
         case 25:
            fx_gael_leaf_25_effects_0(b);
            break;
         case 26:
            fx_gael_leaf_26_effects_0(b);
            break;
         case 27:
            fx_gael_leaf_27_effects_0(b);
            break;
         case 28:
            fx_gael_leaf_28_effects_0(b);
            break;
         case 29:
            fx_gael_leaf_29_effects_0(b);
            break;
         case 30:
            fx_gael_leaf_30_effects_0(b);
            break;
         case 31:
            fx_gael_leaf_31_effects_0(b);
            break;
         case 50:
            fx_gael_leaf_50_effects_0(b);
            break;
         case 66:
            fx_gael_leaf_66_effects_0(b);
      }

   }

   private static void c_gael2(CinderScript b, int tick) {
      switch (tick) {
         case 66:
            fx_gael2_leaf_66_effects_0(b);
         default:
      }
   }

   private static void c_gael_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_gael_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_gael_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_gael_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_gael_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_gael_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_gael_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_gael_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_gael_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 8:
            b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 11:
            fx_gael_to_running_leaf_11_effects_0(b);
      }

   }

   private static void c_gigant_lightning_bolt(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            fx_gigant_lightning_bolt_leaf_0_effects_0(b);
            break;
         case 10:
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 40:
            b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 43:
            fx_gigant_lightning_bolt_leaf_43_effects_0(b);
            break;
         case 80:
            b.sound("slb.soc.lightning_charge.1", "hostile", 200.0D, 50.0D, 10.0F, 1.0F);
            break;
         case 135:
            fx_gigant_lightning_bolt_leaf_135_effects_0(b);
            break;
         case 137:
            b.variant("gigant_lightning_bolt");
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 5.0F, 1.0F);
            break;
         case 140:
            fx_gigant_lightning_bolt_leaf_140_effects_0(b);
            break;
         case 180:
            b.sound("slb.soc.lightning_charge.1", "hostile", 200.0D, 50.0D, 10.0F, 1.0F);
            break;
         case 237:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 240:
            b.set("movement_mode", 2);
            break;
         case 243:
            b.variant("lightning_sword");
            fx_gigant_lightning_bolt_leaf_243_effects_0(b);
            break;
         case 287:
            fx_gigant_lightning_bolt_leaf_287_effects_0(b);
      }

   }

   private static void c_gigant_lightning_bolt2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 137:
            b.variant("gigant_lightning_bolt");
            break;
         case 140:
            fx_gigant_lightning_bolt2_leaf_140_effects_0(b);
            break;
         case 236:
            b.sound("slb.soc.lightning_jump.4", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 243:
            b.variant("lightning_sword");
            fx_gigant_lightning_bolt2_leaf_243_effects_0(b);
            break;
         case 287:
            fx_gigant_lightning_bolt2_leaf_287_effects_0(b);
      }

   }

   private static void c_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_heavy_leaf_0_effects_0(b);
            break;
         case 1:
            fx_heavy_leaf_1_effects_0(b);
            break;
         case 13:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 18:
            b.fn("soc/damage/heavy");
            break;
         case 30:
            if (!b.in("current_animation", 4, 4)) {
               b.fn("soc/combo_meter_check");
            }
      }

   }

   private static void c_heavy_backflip(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_heavy_backflip_leaf_1_effects_0(b);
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
         case 14:
         case 15:
         case 16:
         case 17:
         default:
            break;
         case 13:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 18:
            fx_heavy_backflip_leaf_18_effects_0(b);
            break;
         case 19:
            b.set("movement_mode", 0);
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.042D, 0.62D, -1.176D);
            }
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.046D, 0.698D, -1.32D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.041D, 0.611D, -1.158D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.036D, 0.529D, -1.018D);
            }
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.034D, 0.416D, -0.984D);
            }
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.068D, -0.326D, -1.951D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.049D, -0.768D, -1.397D);
            }
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.043D, -0.667D, -1.226D);
            }
            break;
         case 28:
            fx_heavy_backflip_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.013D, 0.0D, -0.954D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.013D, 0.0D, -0.304D);
            }
            break;
         case 31:
            fx_heavy_backflip_leaf_31_effects_0(b);
            break;
         case 32:
            fx_heavy_backflip_leaf_32_effects_0(b);
      }

   }

   private static void c_heavy_backflip2(CinderScript b, int tick) {
      switch (tick) {
         case 18:
            b.fn("soc/damage/heavy");
         case 19:
         default:
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.042D, 0.62D, 1.176D);
            }
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.046D, 0.698D, -1.32D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.041D, 0.611D, -1.158D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.036D, 0.529D, -1.018D);
            }
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.034D, 0.416D, 0.984D);
            }
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.068D, -0.326D, 1.951D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.049D, -0.768D, 1.397D);
            }
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.043D, -0.667D, 1.226D);
            }
            break;
         case 28:
            fx_heavy_backflip2_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.013D, 0.0D, 0.954D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.013D, 0.0D, 0.304D);
            }
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.001D, 0.0D, 0.249D);
            }
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.001D, 0.0D, 0.211D);
            }
      }

   }

   private static void c_heavy_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_heavy_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_heavy_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_heavy_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_heavy_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_heavy_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_heavy_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_heavy_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_heavy_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
      }
   }

   private static void c_idle(CinderScript b, int tick) {
      switch (tick) {
         case 31:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 50:
            if (b.any(Sel.players().dist(0.0D, 15.0D).gm("!creative").gm("!spectator"))) {
               b.fn("soc/boss_start");
            }
      }

   }

   private static void c_idle_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 2:
            fx_idle_to_running_leaf_2_effects_0(b);
         default:
      }
   }

   private static void c_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_jump_back_leaf_0_effects_0(b);
            break;
         case 1:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.18D, -0.739D);
            }
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.218D, -0.886D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.251D, -1.015D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.286D, -1.159D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.238D, -1.225D);
            }
            break;
         case 6:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.136D, -1.549D);
            }
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.318D, -1.036D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.278D, -0.909D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.239D, -0.806D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.201D, -0.723D);
            }
            break;
         case 11:
            fx_jump_back_leaf_11_effects_0(b);
            break;
         case 12:
            fx_jump_back_leaf_12_effects_0(b);
      }

   }

   private static void c_jump_back2(CinderScript b, int tick) {
      switch (tick) {
         case 12:
            fx_jump_back2_leaf_12_effects_0(b);
         default:
      }
   }

   private static void c_jump_back_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_jump_back_kamehameha_leaf_0_effects_0(b);
            break;
         case 1:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.18D, -0.739D);
            }
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.218D, -0.886D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.251D, -1.015D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.286D, -1.159D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.238D, -1.225D);
            }
            break;
         case 6:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.136D, -1.549D);
            }
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.318D, -1.036D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.278D, -0.909D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.239D, -0.806D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.201D, -0.723D);
            }
            break;
         case 11:
            fx_jump_back_kamehameha_leaf_11_effects_0(b);
            break;
         case 12:
            fx_jump_back_kamehameha_leaf_12_effects_0(b);
      }

   }

   private static void c_jump_back_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("abyss");
         default:
      }
   }

   private static void c_jump_back_to_back(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 3:
            b.play("jump_back");
      }

   }

   private static void c_jump_back_to_back_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 3:
            b.play("jump_back_kamehameha");
      }

   }

   private static void c_jump_back_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_jump_back_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_jump_back_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_jump_back_to_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 10:
            b.play("thrust");
         default:
      }
   }

   private static void c_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_kamehameha_leaf_0_effects_0(b);
            break;
         case 41:
            b.sound("slb.soc.kamehameha.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 43:
            b.set("movement_mode", 6);
            break;
         case 71:
            b.sound("slb.soc.orb.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 101:
            fx_kamehameha_leaf_101_effects_0(b);
      }

   }

   private static void c_kamehameha2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
            break;
         case 100:
            fx_kamehameha2_leaf_100_effects_0(b);
      }

   }

   private static void c_kamehameha_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_kamehameha_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_kamehameha_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("abyss");
         default:
      }
   }

   private static void c_kamehameha_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_kamehameha_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_kamehameha_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_kamehameha_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_kamehameha_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
      }
   }

   private static void c_light(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.light.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 8:
            b.fn("soc/damage/light");
            break;
         case 15:
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_light_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_light_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_light_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_light_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_light_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_light_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_light_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_light_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
      }
   }

   private static void c_light_to_running2(CinderScript b, int tick) {
      switch (tick) {
         case 6:
            if (!b.hasTag("aj.slb_soc.disable_command_keyframes")) {
            }
            break;
         case 15:
            b.play("running");
      }

   }

   private static void c_lightning_catch(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("empty_hand");
            fx_lightning_catch_leaf_0_effects_0(b);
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
         case 17:
         case 18:
         case 19:
         case 20:
         case 22:
         case 23:
         case 25:
         case 26:
         case 27:
         case 28:
         case 30:
         case 31:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         default:
            break;
         case 15:
            b.variant("lightning_spear");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 29:
            fx_lightning_catch_leaf_29_effects_0(b);
            break;
         case 32:
            fx_lightning_catch_leaf_32_effects_0(b);
            break;
         case 33:
            fx_lightning_catch_leaf_33_effects_0(b);
            break;
         case 34:
            b.variant("lightning_sword");
            fx_lightning_catch_leaf_34_effects_0(b);
            break;
         case 35:
            fx_lightning_catch_leaf_35_effects_0(b);
            break;
         case 36:
            fx_lightning_catch_leaf_36_effects_0(b);
            break;
         case 37:
            fx_lightning_catch_leaf_37_effects_0(b);
            break;
         case 38:
            fx_lightning_catch_leaf_38_effects_0(b);
            break;
         case 39:
            fx_lightning_catch_leaf_39_effects_0(b);
            break;
         case 40:
            fx_lightning_catch_leaf_40_effects_0(b);
            break;
         case 41:
            fx_lightning_catch_leaf_41_effects_0(b);
            break;
         case 57:
            b.variant("lightning_sword");
            fx_lightning_catch_leaf_57_effects_0(b);
      }

   }

   private static void c_lightning_catch2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("empty_hand");
            fx_lightning_catch2_leaf_0_effects_0(b);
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
         case 17:
         case 18:
         case 19:
         case 20:
         case 22:
         case 23:
         case 25:
         case 26:
         case 27:
         case 28:
         case 30:
         case 31:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         default:
            break;
         case 15:
            b.variant("lightning_spear");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 29:
            fx_lightning_catch2_leaf_29_effects_0(b);
            break;
         case 32:
            fx_lightning_catch2_leaf_32_effects_0(b);
            break;
         case 33:
            fx_lightning_catch2_leaf_33_effects_0(b);
            break;
         case 34:
            b.variant("lightning_sword");
            fx_lightning_catch2_leaf_34_effects_0(b);
            break;
         case 35:
            fx_lightning_catch2_leaf_35_effects_0(b);
            break;
         case 36:
            fx_lightning_catch2_leaf_36_effects_0(b);
            break;
         case 37:
            fx_lightning_catch2_leaf_37_effects_0(b);
            break;
         case 38:
            fx_lightning_catch2_leaf_38_effects_0(b);
            break;
         case 39:
            fx_lightning_catch2_leaf_39_effects_0(b);
            break;
         case 40:
            fx_lightning_catch2_leaf_40_effects_0(b);
            break;
         case 41:
            fx_lightning_catch2_leaf_41_effects_0(b);
            break;
         case 57:
            b.variant("lightning_sword");
            fx_lightning_catch2_leaf_57_effects_0(b);
      }

   }

   private static void c_lightning_catch3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("empty_hand");
            fx_lightning_catch3_leaf_0_effects_0(b);
         case 1:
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
         case 17:
         case 18:
         case 19:
         case 20:
         case 22:
         case 23:
         case 25:
         case 26:
         case 27:
         case 28:
         case 30:
         case 31:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         default:
            break;
         case 2:
            b.variant("gigant_lightning_bolt");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 29:
            fx_lightning_catch3_leaf_29_effects_0(b);
            break;
         case 32:
            fx_lightning_catch3_leaf_32_effects_0(b);
            break;
         case 33:
            fx_lightning_catch3_leaf_33_effects_0(b);
            break;
         case 34:
            fx_lightning_catch3_leaf_34_effects_0(b);
            break;
         case 35:
            b.variant("empty_hand");
            fx_lightning_catch3_leaf_35_effects_0(b);
            break;
         case 36:
            b.variant("lightning_sword");
            fx_lightning_catch3_leaf_36_effects_0(b);
            break;
         case 37:
            fx_lightning_catch3_leaf_37_effects_0(b);
            break;
         case 38:
            fx_lightning_catch3_leaf_38_effects_0(b);
            break;
         case 39:
            fx_lightning_catch3_leaf_39_effects_0(b);
            break;
         case 40:
            fx_lightning_catch3_leaf_40_effects_0(b);
            break;
         case 41:
            fx_lightning_catch3_leaf_41_effects_0(b);
            break;
         case 57:
            b.variant("lightning_sword");
            fx_lightning_catch3_leaf_57_effects_0(b);
      }

   }

   private static void c_lightning_catch5(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("empty_hand");
            fx_lightning_catch5_leaf_0_effects_0(b);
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
         case 17:
         case 18:
         case 19:
         case 20:
         case 22:
         case 23:
         case 25:
         case 26:
         case 27:
         case 28:
         case 30:
         case 31:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         case 55:
         case 56:
         default:
            break;
         case 15:
            b.variant("lightning_spear");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 29:
            fx_lightning_catch5_leaf_29_effects_0(b);
            break;
         case 32:
            fx_lightning_catch5_leaf_32_effects_0(b);
            break;
         case 33:
            fx_lightning_catch5_leaf_33_effects_0(b);
            break;
         case 34:
            b.variant("lightning_sword");
            fx_lightning_catch5_leaf_34_effects_0(b);
            break;
         case 35:
            fx_lightning_catch5_leaf_35_effects_0(b);
            break;
         case 36:
            fx_lightning_catch5_leaf_36_effects_0(b);
            break;
         case 37:
            fx_lightning_catch5_leaf_37_effects_0(b);
            break;
         case 38:
            fx_lightning_catch5_leaf_38_effects_0(b);
            break;
         case 39:
            fx_lightning_catch5_leaf_39_effects_0(b);
            break;
         case 40:
            fx_lightning_catch5_leaf_40_effects_0(b);
            break;
         case 41:
            fx_lightning_catch5_leaf_41_effects_0(b);
            break;
         case 57:
            b.variant("lightning_sword");
            fx_lightning_catch5_leaf_57_effects_0(b);
      }

   }

   private static void c_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 14:
            b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 18:
            fx_lightning_jump_leaf_18_effects_0(b);
            break;
         case 22:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 60:
            b.sound("slb.soc.lightning_jump.4", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 62:
            b.set("current_animation", 12);
            break;
         case 63:
            fx_lightning_jump_leaf_63_effects_0(b);
            break;
         case 64:
            fx_lightning_jump_leaf_64_effects_0(b);
            break;
         case 65:
            fx_lightning_jump_leaf_65_effects_0(b);
            break;
         case 66:
            fx_lightning_jump_leaf_66_effects_0(b);
            break;
         case 67:
            fx_lightning_jump_leaf_67_effects_0(b);
            break;
         case 68:
            fx_lightning_jump_leaf_68_effects_0(b);
            break;
         case 69:
            fx_lightning_jump_leaf_69_effects_0(b);
            break;
         case 70:
            fx_lightning_jump_leaf_70_effects_0(b);
            break;
         case 71:
            fx_lightning_jump_leaf_71_effects_0(b);
            break;
         case 72:
            fx_lightning_jump_leaf_72_effects_0(b);
            break;
         case 73:
            fx_lightning_jump_leaf_73_effects_0(b);
            break;
         case 83:
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_lightning_jump2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 83:
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_lightning_jump_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
            b.tpLocal(0.0D, 0.0D, -0.6875D);
         default:
      }
   }

   private static void c_lightning_jump_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("abyss");
      }

   }

   private static void c_lightning_jump_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 3:
            b.play("gael");
      }

   }

   private static void c_lightning_jump_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("heavy");
      }

   }

   private static void c_lightning_jump_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("jump_back");
      }

   }

   private static void c_lightning_jump_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("light");
      }

   }

   private static void c_lightning_jump_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("lightning_smash");
      }

   }

   private static void c_lightning_jump_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("nameless");
      }

   }

   private static void c_lightning_jump_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 5:
            b.play("running");
      }

   }

   private static void c_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_lightning_smash_leaf_0_effects_0(b);
            break;
         case 1:
            b.variant("lightning");
            fx_lightning_smash_leaf_1_effects_0(b);
            break;
         case 35:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 40:
            b.variant("default");
            fx_lightning_smash_leaf_40_effects_0(b);
            break;
         case 81:
            b.variant("lightning_sword");
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_lightning_smash2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 1:
            b.variant("lightning");
            break;
         case 40:
            b.variant("default");
            fx_lightning_smash2_leaf_40_effects_0(b);
            break;
         case 81:
            b.variant("lightning_sword");
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_lightning_smash3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 1:
            b.variant("lightning");
            break;
         case 27:
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 35:
            fx_lightning_smash3_leaf_35_effects_0(b);
            break;
         case 56:
            fx_lightning_smash3_leaf_56_effects_0(b);
            break;
         case 60:
            b.variant("default");
            fx_lightning_smash3_leaf_60_effects_0(b);
            break;
         case 61:
            fx_lightning_smash3_leaf_61_effects_0(b);
            break;
         case 62:
            fx_lightning_smash3_leaf_62_effects_0(b);
            break;
         case 63:
            fx_lightning_smash3_leaf_63_effects_0(b);
            break;
         case 64:
            fx_lightning_smash3_leaf_64_effects_0(b);
            break;
         case 65:
            fx_lightning_smash3_leaf_65_effects_0(b);
            break;
         case 66:
            fx_lightning_smash3_leaf_66_effects_0(b);
            break;
         case 67:
            fx_lightning_smash3_leaf_67_effects_0(b);
            break;
         case 68:
            fx_lightning_smash3_leaf_68_effects_0(b);
            break;
         case 69:
            fx_lightning_smash3_leaf_69_effects_0(b);
            break;
         case 101:
            b.variant("lightning_sword");
            b.fn("soc/combo_meter_check");
      }

   }

   private static void c_lightning_smash_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_lightning_smash_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_lightning_smash_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_lightning_smash_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_lightning_smash_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_lightning_smash_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_lightning_smash_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_lightning_smash_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_lightning_smash_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
      }
   }

   private static void c_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_nameless_leaf_0_effects_0(b);
            break;
         case 1:
            fx_nameless_leaf_1_effects_0(b);
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-2.398D, 0.03D, 0.0D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-2.102D, 0.026D, 0.0D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.834D, 0.023D, 0.0D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.628D, 0.02D, 0.0D);
            }
            break;
         case 6:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.47D, 0.018D, 0.0D);
            }
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.346D, 0.017D, 0.0D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.244D, 0.016D, 0.0D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.162D, 0.014D, 0.0D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.092D, 0.014D, 0.0D);
            }
            break;
         case 11:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.032D, 0.013D, 0.0D);
            }
            break;
         case 12:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.982D, 0.013D, 0.0D);
            }
            break;
         case 13:
            fx_nameless_leaf_13_effects_0(b);
            break;
         case 14:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.898D, 0.011D, 0.0D);
            }
            break;
         case 15:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.862D, 0.011D, 0.0D);
            }
            break;
         case 16:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.832D, 0.011D, 0.0D);
            }
            break;
         case 17:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.802D, 0.01D, 0.0D);
            }
            break;
         case 18:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.778D, 0.01D, 0.0D);
            }
            break;
         case 19:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.754D, 0.009D, 0.0D);
            }
            break;
         case 20:
            fx_nameless_leaf_20_effects_0(b);
         case 21:
         case 22:
         case 23:
         case 24:
         case 33:
         case 34:
         case 35:
         default:
            break;
         case 25:
            fx_nameless_leaf_25_effects_0(b);
            break;
         case 26:
            fx_nameless_leaf_26_effects_0(b);
            break;
         case 27:
            fx_nameless_leaf_27_effects_0(b);
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.068D, 2.797D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.005D, 0.4D);
            }
            break;
         case 30:
            fx_nameless_leaf_30_effects_0(b);
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.209D);
            }
            break;
         case 32:
            fx_nameless_leaf_32_effects_0(b);
            break;
         case 36:
            fx_nameless_leaf_36_effects_0(b);
      }

   }

   private static void c_nameless2(CinderScript b, int tick) {
      switch (tick) {
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.1562D, 6.25D);
            }
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.005D, 0.1875D);
            }
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0018D, 0.1375D);
            }
         case 33:
         case 34:
         case 35:
         default:
            break;
         case 36:
            fx_nameless2_leaf_36_effects_0(b);
      }

   }

   private static void c_nameless_old_tp_commands(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_nameless_old_tp_commands_leaf_1_effects_0(b);
            break;
         case 2:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.199D, 0.03D, 0.0D);
            }
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-1.051D, 0.026D, 0.0D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.917D, 0.023D, 0.0D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.814D, 0.02D, 0.0D);
            }
            break;
         case 6:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.735D, 0.018D, 0.0D);
            }
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.673D, 0.017D, 0.0D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.622D, 0.016D, 0.0D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.581D, 0.014D, 0.0D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.546D, 0.014D, 0.0D);
            }
            break;
         case 11:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.516D, 0.013D, 0.0D);
            }
            break;
         case 12:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.491D, 0.013D, 0.0D);
            }
            break;
         case 13:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.469D, 0.012D, 0.0D);
            }
            break;
         case 14:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.449D, 0.011D, 0.0D);
            }
            break;
         case 15:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.431D, 0.011D, 0.0D);
            }
            break;
         case 16:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.416D, 0.011D, 0.0D);
            }
            break;
         case 17:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.401D, 0.01D, 0.0D);
            }
            break;
         case 18:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.389D, 0.01D, 0.0D);
            }
            break;
         case 19:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.377D, 0.009D, 0.0D);
            }
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.357D, 0.009D, 0.0D);
            }
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 33:
         case 34:
         case 35:
         default:
            break;
         case 26:
            fx_nameless_old_tp_commands_leaf_26_effects_0(b);
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.088D, 3.453D);
            }
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.068D, 2.797D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.005D, 0.4D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.207D);
            }
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.209D);
            }
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.183D);
            }
            break;
         case 36:
            fx_nameless_old_tp_commands_leaf_36_effects_0(b);
      }

   }

   private static void c_nameless_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
            b.tpLocal(0.0D, 0.0D, -0.75D);
         default:
      }
   }

   private static void c_nameless_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_nameless_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("abyss");
         default:
      }
   }

   private static void c_nameless_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_nameless_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_nameless_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_nameless_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_nameless_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_nameless_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
      }
   }

   private static void c_og_abyss_watchers(CinderScript b, int tick) {
      switch (tick) {
         case 45:
            b.play("abyss_watcher_to_running");
         default:
      }
   }

   private static void c_og_gael_jump(CinderScript b, int tick) {
      switch (tick) {
         case 77:
            b.play("running_long_sword");
         default:
      }
   }

   private static void c_phase_change(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_phase_change_leaf_0_effects_0(b);
            break;
         case 30:
            b.sound("slb.soc.phase_change.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 50:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 56:
            b.variant("lightning");
            break;
         case 62:
            b.set("movement_mode", 4);
            break;
         case 77:
            b.sound("slb.soc.phase_change.4", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 104:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 131:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 202:
            b.variant("lightning_sword");
            fx_phase_change_leaf_202_effects_0(b);
            break;
         case 223:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 255:
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 284:
            fx_phase_change_leaf_284_effects_0(b);
            break;
         case 285:
            fx_phase_change_leaf_285_effects_0(b);
            break;
         case 292:
            b.sound("slb.soc.lightning_jump.3", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 330:
            b.sound("slb.soc.lightning_jump.4", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 331:
            fx_phase_change_leaf_331_effects_0(b);
            break;
         case 332:
            fx_phase_change_leaf_332_effects_0(b);
            break;
         case 333:
            fx_phase_change_leaf_333_effects_0(b);
            break;
         case 334:
            fx_phase_change_leaf_334_effects_0(b);
            break;
         case 335:
            fx_phase_change_leaf_335_effects_0(b);
            break;
         case 336:
            fx_phase_change_leaf_336_effects_0(b);
            break;
         case 337:
            fx_phase_change_leaf_337_effects_0(b);
            break;
         case 338:
            fx_phase_change_leaf_338_effects_0(b);
            break;
         case 339:
            fx_phase_change_leaf_339_effects_0(b);
            break;
         case 340:
            fx_phase_change_leaf_340_effects_0(b);
            break;
         case 341:
            fx_phase_change_leaf_341_effects_0(b);
            break;
         case 351:
            fx_phase_change_leaf_351_effects_0(b);
      }

   }

   private static void c_phase_change2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_phase_change2_leaf_0_effects_0(b);
            break;
         case 56:
            b.variant("lightning");
            break;
         case 202:
            b.variant("lightning_sword");
            break;
         case 285:
            fx_phase_change2_leaf_285_effects_0(b);
            break;
         case 331:
            fx_phase_change2_leaf_331_effects_0(b);
            break;
         case 332:
            fx_phase_change2_leaf_332_effects_0(b);
            break;
         case 333:
            fx_phase_change2_leaf_333_effects_0(b);
            break;
         case 334:
            fx_phase_change2_leaf_334_effects_0(b);
            break;
         case 335:
            fx_phase_change2_leaf_335_effects_0(b);
            break;
         case 336:
            fx_phase_change2_leaf_336_effects_0(b);
            break;
         case 337:
            fx_phase_change2_leaf_337_effects_0(b);
            break;
         case 338:
            fx_phase_change2_leaf_338_effects_0(b);
            break;
         case 339:
            fx_phase_change2_leaf_339_effects_0(b);
            break;
         case 340:
            fx_phase_change2_leaf_340_effects_0(b);
            break;
         case 341:
            fx_phase_change2_leaf_341_effects_0(b);
            break;
         case 351:
            b.fn("soc/attack_decider/lightning_jump");
      }

   }

   private static void c_recovery_to_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_recovery_to_backwards_leaf_0_effects_0(b);
            break;
         case 1:
            fx_recovery_to_backwards_leaf_1_effects_0(b);
            break;
         case 5:
            fx_recovery_to_backwards_leaf_5_effects_0(b);
      }

   }

   private static void c_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_running_leaf_0_effects_0(b);
            break;
         case 1:
            fx_running_leaf_1_effects_0(b);
         case 2:
         case 4:
         case 5:
         case 7:
         case 8:
         case 11:
         default:
            break;
         case 3:
            b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 6:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 9:
            b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
            break;
         case 10:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.play("running_to_backwards");
            }
            break;
         case 12:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      }

   }

   private static void c_running_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 4:
            b.play("abyss");
         default:
      }
   }

   private static void c_running_to_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_running_to_backwards_leaf_1_effects_0(b);
            break;
         case 10:
            b.play("backwards");
      }

   }

   private static void c_running_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_running_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_running_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 4:
            b.play("jump_back");
         default:
      }
   }

   private static void c_running_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_running_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_jump");
         default:
      }
   }

   private static void c_running_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_running_to_lightning_throw(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_spear");
            fx_running_to_lightning_throw_leaf_0_effects_0(b);
            break;
         case 20:
            b.variant("empty_hand");
            b.at(-1.0D, 2.0D, 1.0D, () -> b.effectRigAtTarget("soc_lightning_spear"));
            break;
         case 25:
            b.variant("lightning_sword");
            break;
         case 30:
            fx_running_to_lightning_throw_leaf_30_effects_0(b);
      }

   }

   private static void c_running_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_running_to_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 10:
            b.play("thrust");
         default:
      }
   }

   private static void c_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_thrust_leaf_0_effects_0(b);
         case 1:
         case 9:
         case 10:
         case 11:
         case 12:
         default:
            break;
         case 2:
            fx_thrust_leaf_2_effects_0(b);
            break;
         case 3:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 4:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 5:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 6:
            fx_thrust_leaf_6_effects_0(b);
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 8:
            fx_thrust_leaf_8_effects_0(b);
            break;
         case 13:
            fx_thrust_leaf_13_effects_0(b);
      }

   }

   private static void c_thrust2(CinderScript b, int tick) {
      switch (tick) {
         case 13:
            fx_thrust2_leaf_13_effects_0(b);
         default:
      }
   }

   private static void fx_abyss_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_abyss_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_abyss_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_abyss_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_abyss_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_abyss_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_abyss_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_abyss_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_abyss_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_abyss_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_abyss2_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(true, 0.0D, 0.0D, 18.75D, 180.0D, 0.0D, false);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_backwards_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
   }

   private static void fx_backwards_leaf_1_effects_0(CinderScript b) {
      if (b.in("boss_phase_change", 1, 1)) {
         b.play("phase_change");
      }

   }

   private static void fx_backwards_leaf_35_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (!b.hasTag("threw_lightning") && b.in("boss_phase", 2, 2) && b.any(Sel.players().dist(10.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 5, 5).nearest1()) && b.chance(0.25D)) {
         b.set("detection_number", 1);
      }

      if (!b.hasTag("catched_lightning") && b.in("detection_number", 1, 1) && b.chance(0.1D) && b.any(Sel.players().dist(0.0D, 30.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 5, 5).nearest1())) {
         b.set("detection_number", 2);
      }

      if (b.in("detection_number", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("running_to_lightning_throw");
      }

      if (b.in("detection_number", 2, 2)) {
         b.play("lightning_catch");
      }

      if (b.in("detection_number", 1, 2)) {
         b.pauseClip("backwards");
      }

      b.set("detection_number", 0);
   }

   private static void fx_backwards_leaf_36_effects_0(CinderScript b) {
      b.add("recovery_meter", 1);
      if (b.get("boss_health") < b.get("recovery_health")) {
         b.set("recovery_meter", 3);
      }

      if (b.in("recovery_meter", 2, Integer.MAX_VALUE)) {
         b.fn("soc/after_attack_close_range");
      }

      if (!b.in("recovery_meter", 2, Integer.MAX_VALUE) && b.in("damage_taken", 1, Integer.MAX_VALUE)) {
         b.fn("soc/after_attack_close_range");
      }

      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_backwards_to_idle_leaf_5_effects_0(CinderScript b) {
      b.fn("soc/boss_reset");
      b.play("idle");
   }

   private static void fx_backwards_to_lightning_throw_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.sound("slb.soc.lightning_throw.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.addTag("threw_lightning");
   }

   private static void fx_backwards_to_lightning_throw_leaf_35_effects_0(CinderScript b) {
      b.play("backwards");
      b.set("movement_mode", 3);
   }

   private static void fx_backwards_to_running_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_death_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.death.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_death_leaf_155_effects_0(CinderScript b) {
      b.fn("soc/boss_died");
      b.removeRig();
   }

   private static void fx_death2_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.death.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_gael_leaf_1_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
   }

   private static void fx_gael_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 2.0D);
   }

   private static void fx_gael_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.fn("lothran/epicfight_stamina");
   }

   private static void fx_gael_leaf_50_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.fn("soc/damage/gael");
      }

      if (!b.in("boss_phase", 2, 2) && b.in("boss_phase", 1, 1)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.75D, 300);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.atTarget(0.0D, 0.0D, -2.0D, () -> b.fn("soc/summon_instant_lightning"));
      }

      b.sound("slb.soc.fire", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_gael_leaf_66_effects_0(CinderScript b) {
      b.fn("soc/combo_meter_check");
   }

   private static void fx_gael2_leaf_66_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 1.7187D);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_gael_to_running_leaf_11_effects_0(CinderScript b) {
      b.play("running");
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_gigant_lightning_bolt_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.phase_change.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_gigant_lightning_bolt_leaf_135_effects_0(CinderScript b) {
      b.tpToRandomFighter();
   }

   private static void fx_gigant_lightning_bolt_leaf_140_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_gigant_lightning_bolt_leaf_243_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
      b.fn("soc/lightning_rain_start");
      b.cue("gigant_lightning_bolt/leaf_243_effects_0");
      b.cue("gigant_lightning_bolt/leaf_243_effects_0");
      b.set("boss_phase_change", 0);
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
   }

   private static void fx_gigant_lightning_bolt_leaf_287_effects_0(CinderScript b) {
      b.fn("soc/combo_meter_check");
   }

   private static void fx_gigant_lightning_bolt_leaf_43_effects_0(CinderScript b) {
      b.set("boss_phase_change", 2);
      b.cue("gigant_lightning_bolt/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt/leaf_43_effects_0");
   }

   private static void fx_gigant_lightning_bolt2_leaf_140_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_gigant_lightning_bolt2_leaf_243_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
      b.fn("soc/lightning_rain_start");
   }

   private static void fx_gigant_lightning_bolt2_leaf_287_effects_0(CinderScript b) {
      b.fn("soc/combo_meter_check");
   }

   private static void fx_heavy_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.in("boss_phase", 1, 1) && b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("heavy_backflip");
      }

   }

   private static void fx_heavy_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("heavy");
      }

      b.set("detection_number", 0);
   }

   private static void fx_heavy_backflip_leaf_18_effects_0(CinderScript b) {
      b.fn("soc/damage/heavy");
      b.set("obstacle_detection", 2);
   }

   private static void fx_heavy_backflip_leaf_1_effects_0(CinderScript b) {
      b.set("current_animation", 4);
      b.sub("combo_meter", 1);
   }

   private static void fx_heavy_backflip_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, -1.083D);
      }

      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_heavy_backflip_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.001D, 0.0D, -0.249D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_heavy_backflip_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.001D, 0.0D, -0.211D);
      }

      b.set("current_animation", 0);
      if (!b.in("current_animation", 11, 11)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("jump_back_to_back_kamehameha");
      }

   }

   private static void fx_heavy_backflip2_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, 1.083D);
      }

      if (!b.in("current_animation", 11, 11)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("jump_back_to_back_kamehameha");
      }

   }

   private static void fx_idle_to_running_leaf_2_effects_0(CinderScript b) {
      b.set("range_decider_mode", 1);
      b.play("running");
   }

   private static void fx_jump_back_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
   }

   private static void fx_jump_back_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.073D, -0.626D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_jump_back_leaf_12_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.073D, -0.001D);
      }

      if (!b.in("current_animation", 11, 11)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("jump_back_to_back_kamehameha");
      }

   }

   private static void fx_jump_back2_leaf_12_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, -10.6718D);
      if (!b.in("current_animation", 11, 11)) {
         b.fn("soc/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("jump_back_to_back_kamehameha");
      }

   }

   private static void fx_jump_back_kamehameha_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
   }

   private static void fx_jump_back_kamehameha_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.073D, -0.626D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_jump_back_kamehameha_leaf_12_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.073D, -0.001D);
      }

      b.add("kamehameha_meter", 1);
      if (!b.in("kamehameha_meter", 2, Integer.MAX_VALUE) && b.targetWithin(0.0D, 10.0D, false)) {
         b.play("jump_back_to_back_kamehameha");
      }

      if (!b.in("kamehameha_meter", 2, Integer.MAX_VALUE) && !b.targetWithin(0.0D, 10.0D, false)) {
         b.play("kamehameha");
      }

      if (b.in("kamehameha_meter", 2, Integer.MAX_VALUE)) {
         b.play("kamehameha");
      }

   }

   private static void fx_kamehameha_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 5);
      b.set("kamehameha_meter", 0);
      b.sound("slb.soc.kamehameha.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_kamehameha_leaf_101_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.fn("soc/orb/summon");
      b.fn("soc/combo_meter_check");
   }

   private static void fx_kamehameha2_leaf_100_effects_0(CinderScript b) {
      b.fn("soc/orb/summon");
      b.fn("soc/combo_meter_check");
   }

   private static void fx_lightning_catch_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.addTag("catched_lightning");
   }

   private static void fx_lightning_catch_leaf_29_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_lightning_catch_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_catch_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_leaf_57_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_lightning_catch2_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_lightning_catch2_leaf_29_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_lightning_catch2_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_catch2_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch2_leaf_57_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_lightning_catch3_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_lightning_catch3_leaf_29_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_lightning_catch3_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_catch3_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch3_leaf_57_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_lightning_catch5_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_lightning_catch5_leaf_29_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_lightning_catch5_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_catch5_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch5_leaf_57_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_lightning_jump_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 12.0D, 12.0D);
   }

   private static void fx_lightning_jump_leaf_63_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
      b.fn("soc/lightning_rain_start");
   }

   private static void fx_lightning_jump_leaf_64_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_65_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_66_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_67_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_68_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_69_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_70_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_71_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_72_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_jump_leaf_73_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.5D) && b.targetWithin(5.0D, 50.0D, true)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("lightning_smash3");
      }

   }

   private static void fx_lightning_smash_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("lightning_smash");
      }

      b.set("detection_number", 0);
   }

   private static void fx_lightning_smash_leaf_40_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash2_leaf_40_effects_0(CinderScript b) {
      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash3_leaf_35_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.fn("lothran/epicfight_stamina");
   }

   private static void fx_lightning_smash3_leaf_56_effects_0(CinderScript b) {
      b.set("current_animation", 13);
      b.set("jump_to_marker", 1);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 3.0D);
      b.set("movement_mode", 2);
      b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 1.0F);
      b.fn("lothran/epicfight_stamina");
   }

   private static void fx_lightning_smash3_leaf_60_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.set("jump_animation", 0);
   }

   private static void fx_lightning_smash3_leaf_61_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_62_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_lightning");
      b.effectPlayNearest("slb_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash3_leaf_63_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_64_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_65_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_66_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_67_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_68_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_smash3_leaf_69_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_nameless_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
   }

   private static void fx_nameless_leaf_13_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.938D, 0.012D, 0.0D);
      }

      b.sound("slb.soc.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_nameless_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-2.134D, 0.026D, 0.0D);
      }

   }

   private static void fx_nameless_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.714D, 0.009D, 0.0D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_nameless_leaf_25_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_nameless_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.088D, 3.453D);
      }

      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_nameless_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.001D, 0.207D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_nameless_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.002D, 0.183D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("soc/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_leaf_36_effects_0(CinderScript b) {
      b.fn("soc/combo_meter_check");
   }

   private static void fx_nameless2_leaf_36_effects_0(CinderScript b) {
      b.tpLocal(-12.5D, 0.0D, 13.5D);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_nameless_old_tp_commands_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-1.067D, 0.026D, 0.0D);
      }

   }

   private static void fx_nameless_old_tp_commands_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_nameless_old_tp_commands_leaf_36_effects_0(CinderScript b) {
      b.fn("soc/combo_meter_check");
   }

   private static void fx_phase_change_leaf_0_effects_0(CinderScript b) {
      b.set("boss_phase", 2);
      b.set("movement_mode", 2);
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.set("movement_mode", 2);
      b.pauseClip("backwards");
      b.sound("slb.soc.phase_change.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.stopSound("record", "slb.soc.music.1");
      b.sound("slb.soc.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      b.set("music_timer", 6040);
   }

   private static void fx_phase_change_leaf_202_effects_0(CinderScript b) {
      b.set("boss_health", 500000);
      b.cue("phase_change/leaf_202_effects_0");
      b.sound("slb.soc.phase_change.6", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_phase_change_leaf_284_effects_0(CinderScript b) {
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.cue("phase_change/leaf_284_effects_0");
      b.cue("phase_change/leaf_284_effects_0");
      b.cue("phase_change/leaf_284_effects_0");
   }

   private static void fx_phase_change_leaf_285_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 12.0D, 12.0D);
   }

   private static void fx_phase_change_leaf_331_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 12);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
      b.fn("soc/lightning_rain_start");
   }

   private static void fx_phase_change_leaf_332_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_333_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_334_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_335_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_336_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_337_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_338_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_339_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_340_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_341_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change_leaf_351_effects_0(CinderScript b) {
      b.set("boss_phase_change", 0);
      b.set("boss_phase", 2);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_phase_change2_leaf_0_effects_0(CinderScript b) {
      b.set("boss_phase", 2);
      b.removeTag("phase_change");
      b.pauseClip("backwards");
   }

   private static void fx_phase_change2_leaf_285_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 7.0D, 7.0D);
   }

   private static void fx_phase_change2_leaf_331_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 4.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_phase_change2_leaf_332_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_333_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_334_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_335_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_336_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_337_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_338_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_339_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_340_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_phase_change2_leaf_341_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_recovery_to_backwards_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
      if (b.in("gigant_lightning_meter", 12, Integer.MAX_VALUE) && b.in("boss_phase", 2, 2) && b.in("boss_health", 1, Integer.MAX_VALUE) && b.get("boss_health") <= b.get("final_boss_attack_health")) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.set("gigant_lightning_meter", 0);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("gigant_lightning_bolt");
      }

   }

   private static void fx_recovery_to_backwards_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("recovery_to_backwards");
      }

      b.set("detection_number", 0);
   }

   private static void fx_recovery_to_backwards_leaf_5_effects_0(CinderScript b) {
      b.play("backwards");
      b.set("current_animation", 2);
      b.set("movement_mode", 3);
   }

   private static void fx_running_leaf_0_effects_0(CinderScript b) {
      if (!b.in("current_animation", 3, 3)) {
         b.set("range_decider_mode", 1);
      }

      if (!b.in("current_animation", 3, 3)) {
         b.set("movement_mode", 1);
      }

      if (b.in("range_decider_mode", -2, -2)) {
         b.set("range_decider_mode", 2);
      }

      b.set("current_animation", 3);
      b.set("obstacle_detection", 4);
      b.set("movement_active", 1);
      if (!b.targetWithin(0.0D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

   }

   private static void fx_running_leaf_1_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (!b.hasTag("threw_lightning") && b.in("boss_phase", 2, 2) && b.chance(0.15D) && b.any(Sel.players().dist(10.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 5, 5).nearest1())) {
         b.set("detection_number", 1);
      }

      if (!b.hasTag("catched_lightning") && b.in("detection_number", 1, 1) && b.chance(0.5D) && b.any(Sel.players().dist(0.0D, 30.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 5, 5).nearest1())) {
         b.set("detection_number", 2);
      }

      if (b.in("detection_number", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("running_to_lightning_throw");
      }

      if (b.in("detection_number", 2, 2)) {
         b.play("lightning_catch");
      }

      if (b.in("detection_number", 1, 2)) {
         b.pauseClip("running");
      }

      b.set("detection_number", 0);
   }

   private static void fx_running_to_backwards_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("running");
      b.set("current_animation", 2);
      b.set("movement_mode", 3);
      b.set("range_decider_mode", 0);
      b.set("combo_meter", 0);
      b.set("damage_taken", 0);
      b.set("recovery_meter", 0);
      b.set("movement_active", 1);
   }

   private static void fx_running_to_lightning_throw_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.sound("slb.soc.lightning_throw.1", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.addTag("threw_lightning");
   }

   private static void fx_running_to_lightning_throw_leaf_30_effects_0(CinderScript b) {
      b.play("running");
      if (!b.targetWithin(0.0D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.set("range_decider_mode", 1);
      b.set("movement_mode", 1);
   }

   private static void fx_thrust_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 1.0F);
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_thrust_leaf_13_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("soc/combo_meter_check");
   }

   private static void fx_thrust_leaf_2_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_thrust_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_thrust_leaf_8_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("soc/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_thrust2_leaf_13_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 13.5D);
      b.set("current_animation", 9);
      b.fn("soc/combo_meter_check");
   }
}
