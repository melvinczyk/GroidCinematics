package com.groid.cinematics.added.soulslike.cinder.te;

import com.groid.cinematics.added.soulslike.cinder.script.CinderScript;
import com.groid.cinematics.added.soulslike.cinder.script.Sel;
import java.util.List;
import java.util.Map;

public final class TeClips {
   public static final Map<String, int[]> CLIPS = com.groid.cinematics.added.soulslike.cinder.script.CinderMaps.of("abyss", new int[]{29, 2}, "abyss2", new int[]{50, 2}, "abyss_off", new int[]{50, 2}, "abyss_recovery", new int[]{20, 2}, "abyss_recovery_to_walking", new int[]{20, 2}, "abyss_teleport_in", new int[]{50, 2}, "abyss_teleport_out", new int[]{50, 2}, "abyss_to_gael", new int[]{3, 2}, "abyss_to_heavy", new int[]{5, 2}, "abyss_to_jump_back", new int[]{6, 2}, "abyss_to_light", new int[]{5, 2}, "abyss_to_lightning_jump", new int[]{5, 2}, "abyss_to_lightning_smash", new int[]{5, 2}, "abyss_to_nameless", new int[]{5, 2}, "abyss_to_running", new int[]{7, 2}, "aw_abyss", new int[]{50, 2}, "aw_abyss2", new int[]{26, 2}, "aw_abyss3", new int[]{50, 2}, "aw_abyss4", new int[]{55, 2}, "aw_abyss5", new int[]{55, 2}, "aw_abyss6", new int[]{35, 2}, "aw_abyss6_teleport_out", new int[]{35, 2}, "aw_abyss_old_movement", new int[]{50, 2}, "aw_abyss_recovery", new int[]{20, 2}, "aw_abyss_recovery_to_walking", new int[]{20, 2}, "aw_abyss_teleport_in", new int[]{50, 2}, "aw_abyss_teleport_out", new int[]{50, 2}, "aw_abyss_to_gael", new int[]{3, 2}, "aw_abyss_to_heavy", new int[]{5, 2}, "aw_abyss_to_jump_back", new int[]{6, 2}, "aw_abyss_to_light", new int[]{5, 2}, "aw_abyss_to_lightning_jump", new int[]{5, 2}, "aw_abyss_to_lightning_smash", new int[]{5, 2}, "aw_abyss_to_nameless", new int[]{5, 2}, "aw_abyss_to_running", new int[]{7, 2}, "aw_backwards", new int[]{36, 1}, "aw_backwards_to_abyss", new int[]{5, 2}, "aw_backwards_to_gael", new int[]{3, 2}, "aw_backwards_to_heavy", new int[]{5, 2}, "aw_backwards_to_idle", new int[]{5, 2}, "aw_backwards_to_jump_back", new int[]{5, 2}, "aw_backwards_to_light", new int[]{5, 2}, "aw_backwards_to_lightning_jump", new int[]{5, 2}, "aw_backwards_to_lightning_smash", new int[]{5, 2}, "aw_backwards_to_nameless", new int[]{5, 2}, "aw_backwards_to_running", new int[]{5, 2}, "aw_death", new int[]{160, 2}, "aw_gael2_teleport_out", new int[]{40, 2}, "aw_gael3", new int[]{66, 2}, "aw_gael4", new int[]{27, 2}, "aw_gael4_teleport_out", new int[]{27, 2}, "aw_gael_off", new int[]{66, 2}, "aw_gael_recovery", new int[]{20, 2}, "aw_gael_recovery_to_walking", new int[]{20, 2}, "aw_gael_teleport_in", new int[]{29, 2}, "aw_gael_teleport_out", new int[]{29, 2}, "aw_gael_to_abyss", new int[]{5, 2}, "aw_gael_to_heavy", new int[]{5, 2}, "aw_gael_to_jump_back", new int[]{5, 2}, "aw_gael_to_light", new int[]{5, 2}, "aw_gael_to_lightning_jump", new int[]{5, 2}, "aw_gael_to_lightning_smash", new int[]{5, 2}, "aw_gael_to_nameless", new int[]{5, 2}, "aw_gael_to_running", new int[]{11, 2}, "aw_heavy", new int[]{31, 2}, "aw_heavy2", new int[]{44, 2}, "aw_heavy2_teleport_out", new int[]{46, 2}, "aw_heavy_backflip", new int[]{32, 2}, "aw_heavy_backflip2", new int[]{32, 2}, "aw_heavy_recovery", new int[]{20, 2}, "aw_heavy_recovery_to_walking", new int[]{20, 2}, "aw_heavy_teleport_in", new int[]{36, 2}, "aw_heavy_teleport_out", new int[]{31, 2}, "aw_heavy_to_abyss", new int[]{5, 2}, "aw_heavy_to_gael", new int[]{3, 2}, "aw_heavy_to_jump_back", new int[]{5, 2}, "aw_heavy_to_light", new int[]{5, 2}, "aw_heavy_to_lightning_jump", new int[]{5, 2}, "aw_heavy_to_lightning_smash", new int[]{5, 2}, "aw_heavy_to_nameless", new int[]{5, 2}, "aw_heavy_to_running", new int[]{5, 2}, "aw_idle", new int[]{50, 1}, "aw_idle_to_running", new int[]{2, 2}, "aw_jump_back2", new int[]{12, 2}, "aw_jump_back_kamehameha", new int[]{12, 2}, "aw_jump_back_off", new int[]{12, 2}, "aw_jump_back_running", new int[]{14, 0}, "aw_jump_back_to_abyss", new int[]{3, 2}, "aw_jump_back_to_back", new int[]{3, 2}, "aw_jump_back_to_back_kamehameha", new int[]{3, 2}, "aw_jump_back_to_gael", new int[]{3, 2}, "aw_jump_back_to_lightning_jump", new int[]{5, 2}, "aw_jump_back_to_nameless", new int[]{5, 2}, "aw_jump_back_to_thrust", new int[]{10, 2}, "aw_light", new int[]{17, 2}, "aw_light2", new int[]{53, 2}, "aw_light2_teleport_out", new int[]{53, 2}, "aw_light_recovery", new int[]{20, 2}, "aw_light_recovery_to_walking", new int[]{20, 2}, "aw_light_to_abyss", new int[]{5, 2}, "aw_light_to_gael", new int[]{3, 2}, "aw_light_to_jump_back", new int[]{5, 2}, "aw_light_to_lightning_jump", new int[]{5, 2}, "aw_light_to_lightning_smash", new int[]{5, 2}, "aw_light_to_nameless", new int[]{5, 2}, "aw_light_to_running", new int[]{5, 2}, "aw_lightning_jump", new int[]{31, 2}, "aw_lightning_jump2", new int[]{83, 2}, "aw_lightning_jump_off", new int[]{83, 2}, "aw_lightning_jump_og", new int[]{60, 2}, "aw_lightning_jump_recovery", new int[]{20, 2}, "aw_lightning_jump_recovery_to_walking", new int[]{20, 2}, "aw_lightning_jump_teleport_in", new int[]{31, 2}, "aw_lightning_jump_teleport_out", new int[]{31, 2}, "aw_lightning_jump_to_abyss", new int[]{5, 2}, "aw_lightning_jump_to_gael", new int[]{3, 2}, "aw_lightning_jump_to_heavy", new int[]{5, 2}, "aw_lightning_jump_to_jump_back", new int[]{5, 2}, "aw_lightning_jump_to_light", new int[]{5, 2}, "aw_lightning_jump_to_lightning_smash", new int[]{5, 2}, "aw_lightning_jump_to_nameless", new int[]{5, 2}, "aw_lightning_jump_to_running", new int[]{5, 2}, "aw_nameless2", new int[]{36, 2}, "aw_nameless_off", new int[]{36, 2}, "aw_nameless_old_tp_commands", new int[]{36, 2}, "aw_nameless_recovery", new int[]{20, 2}, "aw_nameless_recovery_to_walking", new int[]{20, 2}, "aw_nameless_to_abyss", new int[]{5, 2}, "aw_nameless_to_gael", new int[]{3, 2}, "aw_nameless_to_heavy", new int[]{5, 2}, "aw_nameless_to_jump_back", new int[]{5, 2}, "aw_nameless_to_light", new int[]{5, 2}, "aw_nameless_to_lightning_jump", new int[]{5, 2}, "aw_nameless_to_lightning_smash", new int[]{5, 2}, "aw_nameless_to_running", new int[]{5, 2}, "aw_og_abyss_watchers", new int[]{45, 2}, "aw_og_gael_jump", new int[]{77, 2}, "aw_old_running_to_heavy_swing", new int[]{30, 0}, "aw_phase_change", new int[]{351, 2}, "aw_phase_change2", new int[]{351, 2}, "aw_phase_change_part_2", new int[]{40, 2}, "aw_phase_change_part_3", new int[]{9, 2}, "aw_recovery_to_backwards", new int[]{5, 2}, "aw_recovery_to_idle", new int[]{5, 2}, "aw_recovery_to_running", new int[]{5, 2}, "aw_recovery_to_walking", new int[]{5, 2}, "aw_running", new int[]{12, 1}, "aw_running_to_abyss", new int[]{4, 2}, "aw_running_to_backwards", new int[]{10, 2}, "aw_running_to_gael", new int[]{3, 2}, "aw_running_to_heavy", new int[]{5, 2}, "aw_running_to_jump_back", new int[]{4, 2}, "aw_running_to_light", new int[]{5, 2}, "aw_running_to_lightning_jump", new int[]{5, 2}, "aw_running_to_lightning_smash", new int[]{5, 2}, "aw_running_to_nameless", new int[]{5, 2}, "aw_running_to_thrust", new int[]{10, 2}, "aw_spawning", new int[]{80, 2}, "aw_spawning2", new int[]{80, 2}, "aw_thrust", new int[]{13, 2}, "aw_thrust2", new int[]{13, 2}, "aw_thrust3", new int[]{13, 2}, "aw_walking", new int[]{36, 1}, "backwards", new int[]{36, 1}, "backwards_teleport_out", new int[]{19, 2}, "backwards_to_abyss", new int[]{5, 2}, "backwards_to_gael", new int[]{3, 2}, "backwards_to_heavy", new int[]{5, 2}, "backwards_to_idle", new int[]{36, 2}, "backwards_to_jump_back", new int[]{5, 2}, "backwards_to_light", new int[]{5, 2}, "backwards_to_lightning_jump", new int[]{5, 2}, "backwards_to_lightning_smash", new int[]{5, 2}, "backwards_to_lightning_throw", new int[]{36, 2}, "backwards_to_malkor_fire_cracks", new int[]{55, 2}, "backwards_to_nameless", new int[]{5, 2}, "backwards_to_running", new int[]{5, 2}, "death", new int[]{145, 2}, "death2", new int[]{155, 2}, "default", new int[]{1, 0}, "default.new2", new int[]{1, 0}, "gael", new int[]{29, 2}, "gael_off", new int[]{66, 2}, "gael_recovery", new int[]{20, 2}, "gael_recovery_to_walking", new int[]{20, 2}, "gael_teleport_in", new int[]{75, 2}, "gael_teleport_out", new int[]{66, 2}, "gael_to_abyss", new int[]{5, 2}, "gael_to_heavy", new int[]{5, 2}, "gael_to_jump_back", new int[]{5, 2}, "gael_to_light", new int[]{5, 2}, "gael_to_lightning_jump", new int[]{5, 2}, "gael_to_lightning_smash", new int[]{5, 2}, "gael_to_nameless", new int[]{5, 2}, "gael_to_running", new int[]{11, 2}, "gigant_lightning_bolt", new int[]{120, 2}, "gigant_lightning_bolt2", new int[]{287, 2}, "gigant_lightning_bolt_off", new int[]{287, 2}, "heavy", new int[]{41, 2}, "heavy_alternative", new int[]{32, 2}, "heavy_backflip2", new int[]{32, 2}, "heavy_backflip_teleport_out", new int[]{32, 2}, "heavy_off", new int[]{30, 2}, "heavy_recovery", new int[]{20, 2}, "heavy_recovery_to_walking", new int[]{20, 2}, "heavy_teleport_in", new int[]{30, 2}, "heavy_teleport_out", new int[]{30, 2}, "heavy_to_abyss", new int[]{5, 2}, "heavy_to_gael", new int[]{3, 2}, "heavy_to_jump_back", new int[]{5, 2}, "heavy_to_light", new int[]{5, 2}, "heavy_to_lightning_jump", new int[]{5, 2}, "heavy_to_lightning_smash", new int[]{5, 2}, "heavy_to_nameless", new int[]{5, 2}, "heavy_to_running", new int[]{5, 2}, "idle", new int[]{20, 1}, "idle_to_running", new int[]{2, 2}, "intro_cutscene", new int[]{440, 2}, "intro_cutscene_old", new int[]{432, 2}, "intro_cutscene_old2", new int[]{108, 2}, "jump_back", new int[]{12, 2}, "jump_back2", new int[]{12, 2}, "jump_back_kamehameha", new int[]{12, 2}, "jump_back_to_abyss", new int[]{3, 2}, "jump_back_to_back", new int[]{3, 2}, "jump_back_to_back_kamehameha", new int[]{3, 2}, "jump_back_to_gael", new int[]{3, 2}, "jump_back_to_lightning_jump", new int[]{5, 2}, "jump_back_to_malkor_fire_cracks_combo", new int[]{46, 2}, "jump_back_to_nameless", new int[]{5, 2}, "jump_back_to_running_sideways_part1", new int[]{30, 2}, "jump_back_to_thrust", new int[]{15, 2}, "kamehameha", new int[]{101, 2}, "kamehameha2", new int[]{100, 2}, "kamehameha_recovery", new int[]{20, 2}, "kamehameha_recovery_to_walking", new int[]{20, 2}, "kamehameha_to_abyss", new int[]{5, 2}, "kamehameha_to_gael", new int[]{3, 2}, "kamehameha_to_heavy", new int[]{5, 2}, "kamehameha_to_jump_back", new int[]{5, 2}, "kamehameha_to_light", new int[]{5, 2}, "kamehameha_to_nameless", new int[]{5, 2}, "kamehameha_to_running", new int[]{5, 2}, "light", new int[]{39, 2}, "light_alternative", new int[]{42, 2}, "light_alternative_old", new int[]{53, 2}, "light_off", new int[]{15, 2}, "light_recovery", new int[]{20, 2}, "light_recovery_to_walking", new int[]{20, 2}, "light_teleport_out", new int[]{15, 2}, "light_to_abyss", new int[]{5, 2}, "light_to_gael", new int[]{3, 2}, "light_to_jump_back", new int[]{5, 2}, "light_to_lightning_jump", new int[]{5, 2}, "light_to_lightning_smash", new int[]{5, 2}, "light_to_nameless", new int[]{5, 2}, "light_to_running", new int[]{5, 2}, "lightning_catch", new int[]{57, 2}, "lightning_catch2", new int[]{57, 2}, "lightning_catch3", new int[]{57, 2}, "lightning_catch5", new int[]{57, 2}, "lightning_catch_teleport_out", new int[]{57, 2}, "lightning_jump", new int[]{83, 2}, "lightning_jump2", new int[]{83, 2}, "lightning_jump_recovery", new int[]{20, 2}, "lightning_jump_recovery_to_walking", new int[]{20, 2}, "lightning_jump_to_abyss", new int[]{5, 2}, "lightning_jump_to_gael", new int[]{3, 2}, "lightning_jump_to_heavy", new int[]{5, 2}, "lightning_jump_to_jump_back", new int[]{5, 2}, "lightning_jump_to_light", new int[]{5, 2}, "lightning_jump_to_lightning_jump", new int[]{5, 2}, "lightning_jump_to_lightning_smash", new int[]{5, 2}, "lightning_jump_to_nameless", new int[]{5, 2}, "lightning_jump_to_running", new int[]{5, 2}, "lightning_smash", new int[]{82, 2}, "lightning_smash2", new int[]{81, 2}, "lightning_smash3", new int[]{101, 2}, "lightning_smash_recovery", new int[]{20, 2}, "lightning_smash_recovery_to_walking", new int[]{20, 2}, "lightning_smash_teleport_out", new int[]{82, 2}, "lightning_smash_to_abyss", new int[]{5, 2}, "lightning_smash_to_gael", new int[]{3, 2}, "lightning_smash_to_heavy", new int[]{5, 2}, "lightning_smash_to_jump_back", new int[]{5, 2}, "lightning_smash_to_light", new int[]{5, 2}, "lightning_smash_to_lightning_jump", new int[]{5, 2}, "lightning_smash_to_nameless", new int[]{5, 2}, "lightning_smash_to_running", new int[]{5, 2}, "malkor_fire_cracks_combo", new int[]{40, 2}, "malkor_heavy_combo2_part1", new int[]{52, 2}, "malkor_heavy_combo2_part2", new int[]{23, 2}, "malkor_heavy_combo2_part3", new int[]{28, 2}, "malkor_heavy_combo2_part4", new int[]{52, 2}, "malkor_jump", new int[]{13, 2}, "malkor_jump2", new int[]{13, 2}, "malkor_jump_attack_2", new int[]{40, 2}, "malkor_light_combo_part1", new int[]{62, 2}, "malkor_light_combo_part2", new int[]{32, 2}, "malkor_running_sideways_loop", new int[]{12, 2}, "malkor_running_sideways_part2", new int[]{24, 2}, "malkor_time_erase_part1", new int[]{13, 2}, "malkor_time_erase_part2", new int[]{40, 2}, "nameless", new int[]{36, 2}, "nameless2", new int[]{36, 2}, "nameless_old_tp_commands", new int[]{36, 2}, "nameless_recovery", new int[]{20, 2}, "nameless_recovery_to_walking", new int[]{20, 2}, "nameless_teleport_in", new int[]{36, 2}, "nameless_teleport_out", new int[]{36, 2}, "nameless_to_abyss", new int[]{5, 2}, "nameless_to_gael", new int[]{3, 2}, "nameless_to_heavy", new int[]{5, 2}, "nameless_to_jump_back", new int[]{5, 2}, "nameless_to_light", new int[]{5, 2}, "nameless_to_lightning_jump", new int[]{5, 2}, "nameless_to_lightning_smash", new int[]{5, 2}, "nameless_to_running", new int[]{5, 2}, "old_backwards_to_idle", new int[]{5, 2}, "pause_all_as_root.mcfunction", new int[]{0, 0}, "phase_change", new int[]{351, 2}, "phase_change2", new int[]{351, 2}, "recovery_to_backwards", new int[]{5, 2}, "recovery_to_walking", new int[]{5, 2}, "reset_to_idle", new int[]{20, 2}, "running", new int[]{12, 1}, "running_teleport_out", new int[]{19, 2}, "running_to_abyss", new int[]{4, 2}, "running_to_backwards", new int[]{10, 2}, "running_to_gael", new int[]{3, 2}, "running_to_heavy", new int[]{5, 2}, "running_to_jump_back", new int[]{4, 2}, "running_to_light", new int[]{5, 2}, "running_to_lightning_jump", new int[]{5, 2}, "running_to_lightning_smash", new int[]{5, 2}, "running_to_lightning_throw", new int[]{31, 2}, "running_to_nameless", new int[]{5, 2}, "running_to_thrust", new int[]{10, 2}, "scream", new int[]{134, 2}, "special_attack", new int[]{90, 2}, "special_attack_follow_up", new int[]{48, 2}, "special_attack_follow_up2", new int[]{48, 2}, "spinning", new int[]{5, 1}, "thrust", new int[]{13, 2}, "thrust2", new int[]{13, 2}, "tick.mcfunction", new int[]{0, 0}, "timeskip_gael", new int[]{47, 2}, "timeskip_heavy", new int[]{41, 2}, "timeskip_jump", new int[]{92, 2}, "timeskip_jump2", new int[]{92, 2}, "timeskip_jump3", new int[]{160, 2}, "timeskip_jump_off", new int[]{54, 2}, "timeskip_light", new int[]{50, 2}, "tpose", new int[]{1, 0}, "walking", new int[]{36, 1}, "walking2", new int[]{36, 1}, "walking_teleport_out", new int[]{20, 2}, "walking_to_running", new int[]{5, 2});
   public static final List<String> TICK_ORDER = List.of("reset_to_idle", "idle", "intro_cutscene", "idle_to_running", "backwards_teleport_out", "backwards", "walking", "walking2", "running", "light", "light_alternative", "light_alternative_old", "malkor_light_combo_part2", "heavy", "heavy_alternative", "malkor_heavy_combo2_part2", "malkor_heavy_combo2_part3", "gael", "malkor_jump_attack_2", "malkor_fire_cracks_combo", "backwards_to_malkor_fire_cracks", "jump_back_to_malkor_fire_cracks_combo", "abyss", "jump_back_to_running_sideways_part1", "malkor_running_sideways_part2", "timeskip_light", "timeskip_heavy", "timeskip_gael", "timeskip_jump_off", "timeskip_jump2", "timeskip_jump", "timeskip_jump3", "gigant_lightning_bolt", "aw_death", "aw_thrust3", "spinning", "intro_cutscene_old", "intro_cutscene_old2", "walking_teleport_out", "old_backwards_to_idle", "backwards_to_idle", "backwards_to_running", "walking_to_running", "backwards_to_heavy", "backwards_to_abyss", "backwards_to_jump_back", "backwards_to_light", "backwards_to_nameless", "backwards_to_gael", "backwards_to_lightning_smash", "backwards_to_lightning_jump", "recovery_to_backwards", "recovery_to_walking", "running_teleport_out", "running_to_heavy", "running_to_abyss", "running_to_jump_back", "running_to_gael", "running_to_light", "running_to_nameless", "running_to_thrust", "running_to_backwards", "running_to_lightning_smash", "running_to_lightning_jump", "heavy_off", "malkor_heavy_combo2_part1", "malkor_heavy_combo2_part4", "heavy_teleport_in", "heavy_teleport_out", "heavy_backflip_teleport_out", "heavy_backflip2", "heavy_to_running", "heavy_to_light", "heavy_to_abyss", "heavy_to_jump_back", "heavy_to_gael", "heavy_to_nameless", "heavy_to_lightning_smash", "heavy_to_lightning_jump", "heavy_recovery", "heavy_recovery_to_walking", "light_off", "malkor_light_combo_part1", "light_teleport_out", "light_to_running", "light_to_abyss", "light_to_jump_back", "light_to_nameless", "light_to_gael", "light_to_lightning_smash", "light_to_lightning_jump", "light_recovery", "light_recovery_to_walking", "abyss_off", "abyss2", "abyss_teleport_in", "abyss_teleport_out", "abyss_to_running", "abyss_to_light", "abyss_to_heavy", "abyss_to_gael", "abyss_to_nameless", "abyss_to_jump_back", "abyss_to_lightning_smash", "abyss_to_lightning_jump", "abyss_recovery", "abyss_recovery_to_walking", "gael_off", "gael_teleport_in", "gael_teleport_out", "gael_to_running", "gael_to_light", "gael_to_heavy", "gael_to_abyss", "gael_to_jump_back", "gael_to_nameless", "gael_to_lightning_smash", "gael_to_lightning_jump", "gael_recovery", "gael_recovery_to_walking", "jump_back_kamehameha", "jump_back_to_back_kamehameha", "jump_back", "jump_back2", "jump_back_to_back", "jump_back_to_abyss", "jump_back_to_nameless", "malkor_running_sideways_loop", "malkor_jump", "malkor_jump2", "jump_back_to_gael", "jump_back_to_thrust", "jump_back_to_lightning_jump", "kamehameha", "kamehameha2", "kamehameha_to_running", "kamehameha_to_heavy", "kamehameha_to_light", "kamehameha_to_nameless", "kamehameha_to_abyss", "kamehameha_to_gael", "kamehameha_to_jump_back", "kamehameha_recovery", "kamehameha_recovery_to_walking", "thrust", "thrust2", "nameless", "malkor_time_erase_part1", "malkor_time_erase_part2", "nameless_teleport_in", "nameless_teleport_out", "nameless_old_tp_commands", "nameless2", "nameless_to_running", "nameless_to_light", "nameless_to_heavy", "nameless_to_abyss", "nameless_to_gael", "nameless_to_jump_back", "nameless_to_lightning_smash", "nameless_to_lightning_jump", "nameless_recovery", "nameless_recovery_to_walking", "phase_change", "phase_change2", "lightning_jump", "special_attack", "special_attack_follow_up", "special_attack_follow_up2", "lightning_jump2", "lightning_jump_to_running", "lightning_jump_to_lightning_smash", "lightning_jump_to_lightning_jump", "lightning_jump_to_light", "lightning_jump_to_heavy", "lightning_jump_to_abyss", "lightning_jump_to_jump_back", "lightning_jump_to_nameless", "lightning_jump_to_gael", "lightning_jump_recovery", "lightning_jump_recovery_to_walking", "lightning_smash", "lightning_smash_teleport_out", "lightning_smash3", "lightning_smash2", "lightning_smash_to_running", "lightning_smash_to_light", "lightning_smash_to_heavy", "lightning_smash_to_abyss", "lightning_smash_to_jump_back", "lightning_smash_to_gael", "lightning_smash_to_nameless", "lightning_smash_to_lightning_jump", "lightning_smash_recovery", "lightning_smash_recovery_to_walking", "backwards_to_lightning_throw", "running_to_lightning_throw", "lightning_catch3", "lightning_catch5", "lightning_catch", "lightning_catch_teleport_out", "lightning_catch2", "gigant_lightning_bolt_off", "gigant_lightning_bolt2", "scream", "death", "death2", "default", "tpose", "aw_og_gael_jump", "aw_og_abyss_watchers", "aw_jump_back_running", "aw_old_running_to_heavy_swing", "aw_lightning_jump_og", "aw_phase_change_part_2", "aw_phase_change_part_3", "aw_abyss_old_movement", "aw_spawning", "aw_spawning2", "aw_idle", "aw_idle_to_running", "aw_backwards", "aw_backwards_to_idle", "aw_backwards_to_running", "aw_backwards_to_heavy", "aw_backwards_to_abyss", "aw_backwards_to_jump_back", "aw_backwards_to_light", "aw_backwards_to_nameless", "aw_backwards_to_gael", "aw_backwards_to_lightning_smash", "aw_backwards_to_lightning_jump", "aw_recovery_to_backwards", "aw_recovery_to_walking", "aw_recovery_to_idle", "aw_recovery_to_running", "aw_walking", "aw_running", "aw_running_to_heavy", "aw_running_to_abyss", "aw_running_to_jump_back", "aw_running_to_gael", "aw_running_to_light", "aw_running_to_nameless", "aw_running_to_thrust", "aw_running_to_backwards", "aw_running_to_lightning_smash", "aw_running_to_lightning_jump", "aw_heavy", "aw_heavy_teleport_in", "aw_heavy_teleport_out", "aw_heavy2", "aw_heavy2_teleport_out", "aw_heavy_backflip", "aw_heavy_backflip2", "aw_heavy_to_running", "aw_heavy_to_light", "aw_heavy_to_abyss", "aw_heavy_to_jump_back", "aw_heavy_to_gael", "aw_heavy_to_nameless", "aw_heavy_to_lightning_smash", "aw_heavy_to_lightning_jump", "aw_heavy_recovery", "aw_heavy_recovery_to_walking", "aw_light", "aw_light2", "aw_light2_teleport_out", "aw_light_to_running", "aw_light_to_abyss", "aw_light_to_jump_back", "aw_light_to_nameless", "aw_light_to_gael", "aw_light_to_lightning_smash", "aw_light_to_lightning_jump", "aw_light_recovery", "aw_light_recovery_to_walking", "aw_abyss", "aw_abyss_teleport_in", "aw_abyss_teleport_out", "aw_abyss5", "aw_abyss6", "aw_abyss6_teleport_out", "aw_abyss4", "aw_abyss2", "aw_abyss3", "aw_abyss_to_running", "aw_abyss_to_light", "aw_abyss_to_heavy", "aw_abyss_to_gael", "aw_abyss_to_nameless", "aw_abyss_to_jump_back", "aw_abyss_to_lightning_smash", "aw_abyss_to_lightning_jump", "aw_abyss_recovery", "aw_abyss_recovery_to_walking", "aw_gael_off", "aw_gael_teleport_in", "aw_gael_teleport_out", "aw_gael4", "aw_gael4_teleport_out", "aw_gael2_teleport_out", "aw_gael3", "aw_gael_to_running", "aw_gael_to_light", "aw_gael_to_heavy", "aw_gael_to_abyss", "aw_gael_to_jump_back", "aw_gael_to_nameless", "aw_gael_to_lightning_smash", "aw_gael_to_lightning_jump", "aw_gael_recovery", "aw_gael_recovery_to_walking", "aw_jump_back_kamehameha", "aw_jump_back_to_back_kamehameha", "aw_jump_back_off", "aw_jump_back2", "aw_jump_back_to_back", "aw_jump_back_to_abyss", "aw_jump_back_to_nameless", "aw_jump_back_to_gael", "aw_jump_back_to_thrust", "aw_jump_back_to_lightning_jump", "aw_thrust", "aw_thrust2", "aw_lightning_jump", "aw_lightning_jump_teleport_in", "aw_lightning_jump_teleport_out", "aw_nameless_off", "aw_nameless_old_tp_commands", "aw_nameless2", "aw_nameless_to_running", "aw_nameless_to_light", "aw_nameless_to_heavy", "aw_nameless_to_abyss", "aw_nameless_to_gael", "aw_nameless_to_jump_back", "aw_nameless_to_lightning_smash", "aw_nameless_to_lightning_jump", "aw_nameless_recovery", "aw_nameless_recovery_to_walking", "aw_phase_change", "aw_phase_change2", "aw_lightning_jump_off", "aw_lightning_jump2", "aw_lightning_jump_to_running", "aw_lightning_jump_to_lightning_smash", "aw_lightning_jump_to_light", "aw_lightning_jump_to_heavy", "aw_lightning_jump_to_abyss", "aw_lightning_jump_to_jump_back", "aw_lightning_jump_to_nameless", "aw_lightning_jump_to_gael", "aw_lightning_jump_recovery", "aw_lightning_jump_recovery_to_walking");

   private TeClips() {
   }

   public static void frame(CinderScript b, String clip, int tick) {
      switch (clip) {
         case "abyss":
            c_abyss(b, tick);
            break;
         case "abyss2":
            c_abyss2(b, tick);
            break;
         case "abyss_off":
            c_abyss_off(b, tick);
            break;
         case "abyss_recovery":
            c_abyss_recovery(b, tick);
            break;
         case "abyss_recovery_to_walking":
            c_abyss_recovery_to_walking(b, tick);
            break;
         case "abyss_teleport_in":
            c_abyss_teleport_in(b, tick);
            break;
         case "abyss_teleport_out":
            c_abyss_teleport_out(b, tick);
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
         case "aw_abyss":
            c_aw_abyss(b, tick);
            break;
         case "aw_abyss2":
            c_aw_abyss2(b, tick);
            break;
         case "aw_abyss3":
            c_aw_abyss3(b, tick);
            break;
         case "aw_abyss4":
            c_aw_abyss4(b, tick);
            break;
         case "aw_abyss5":
            c_aw_abyss5(b, tick);
            break;
         case "aw_abyss6":
            c_aw_abyss6(b, tick);
            break;
         case "aw_abyss6_teleport_out":
            c_aw_abyss6_teleport_out(b, tick);
            break;
         case "aw_abyss_old_movement":
            c_aw_abyss_old_movement(b, tick);
            break;
         case "aw_abyss_recovery":
            c_aw_abyss_recovery(b, tick);
            break;
         case "aw_abyss_recovery_to_walking":
            c_aw_abyss_recovery_to_walking(b, tick);
            break;
         case "aw_abyss_teleport_in":
            c_aw_abyss_teleport_in(b, tick);
            break;
         case "aw_abyss_teleport_out":
            c_aw_abyss_teleport_out(b, tick);
            break;
         case "aw_abyss_to_gael":
            c_aw_abyss_to_gael(b, tick);
            break;
         case "aw_abyss_to_heavy":
            c_aw_abyss_to_heavy(b, tick);
            break;
         case "aw_abyss_to_jump_back":
            c_aw_abyss_to_jump_back(b, tick);
            break;
         case "aw_abyss_to_light":
            c_aw_abyss_to_light(b, tick);
            break;
         case "aw_abyss_to_lightning_jump":
            c_aw_abyss_to_lightning_jump(b, tick);
            break;
         case "aw_abyss_to_lightning_smash":
            c_aw_abyss_to_lightning_smash(b, tick);
            break;
         case "aw_abyss_to_nameless":
            c_aw_abyss_to_nameless(b, tick);
            break;
         case "aw_abyss_to_running":
            c_aw_abyss_to_running(b, tick);
            break;
         case "aw_backwards":
            c_aw_backwards(b, tick);
            break;
         case "aw_backwards_to_abyss":
            c_aw_backwards_to_abyss(b, tick);
            break;
         case "aw_backwards_to_gael":
            c_aw_backwards_to_gael(b, tick);
            break;
         case "aw_backwards_to_heavy":
            c_aw_backwards_to_heavy(b, tick);
            break;
         case "aw_backwards_to_idle":
            c_aw_backwards_to_idle(b, tick);
            break;
         case "aw_backwards_to_jump_back":
            c_aw_backwards_to_jump_back(b, tick);
            break;
         case "aw_backwards_to_light":
            c_aw_backwards_to_light(b, tick);
            break;
         case "aw_backwards_to_lightning_jump":
            c_aw_backwards_to_lightning_jump(b, tick);
            break;
         case "aw_backwards_to_lightning_smash":
            c_aw_backwards_to_lightning_smash(b, tick);
            break;
         case "aw_backwards_to_nameless":
            c_aw_backwards_to_nameless(b, tick);
            break;
         case "aw_backwards_to_running":
            c_aw_backwards_to_running(b, tick);
            break;
         case "aw_death":
            c_aw_death(b, tick);
            break;
         case "aw_gael2_teleport_out":
            c_aw_gael2_teleport_out(b, tick);
            break;
         case "aw_gael3":
            c_aw_gael3(b, tick);
            break;
         case "aw_gael4":
            c_aw_gael4(b, tick);
            break;
         case "aw_gael4_teleport_out":
            c_aw_gael4_teleport_out(b, tick);
            break;
         case "aw_gael_off":
            c_aw_gael_off(b, tick);
            break;
         case "aw_gael_recovery":
            c_aw_gael_recovery(b, tick);
            break;
         case "aw_gael_recovery_to_walking":
            c_aw_gael_recovery_to_walking(b, tick);
            break;
         case "aw_gael_teleport_in":
            c_aw_gael_teleport_in(b, tick);
            break;
         case "aw_gael_teleport_out":
            c_aw_gael_teleport_out(b, tick);
            break;
         case "aw_gael_to_abyss":
            c_aw_gael_to_abyss(b, tick);
            break;
         case "aw_gael_to_heavy":
            c_aw_gael_to_heavy(b, tick);
            break;
         case "aw_gael_to_jump_back":
            c_aw_gael_to_jump_back(b, tick);
            break;
         case "aw_gael_to_light":
            c_aw_gael_to_light(b, tick);
            break;
         case "aw_gael_to_lightning_jump":
            c_aw_gael_to_lightning_jump(b, tick);
            break;
         case "aw_gael_to_lightning_smash":
            c_aw_gael_to_lightning_smash(b, tick);
            break;
         case "aw_gael_to_nameless":
            c_aw_gael_to_nameless(b, tick);
            break;
         case "aw_gael_to_running":
            c_aw_gael_to_running(b, tick);
            break;
         case "aw_heavy":
            c_aw_heavy(b, tick);
            break;
         case "aw_heavy2":
            c_aw_heavy2(b, tick);
            break;
         case "aw_heavy2_teleport_out":
            c_aw_heavy2_teleport_out(b, tick);
            break;
         case "aw_heavy_backflip":
            c_aw_heavy_backflip(b, tick);
            break;
         case "aw_heavy_backflip2":
            c_aw_heavy_backflip2(b, tick);
            break;
         case "aw_heavy_recovery":
            c_aw_heavy_recovery(b, tick);
            break;
         case "aw_heavy_recovery_to_walking":
            c_aw_heavy_recovery_to_walking(b, tick);
            break;
         case "aw_heavy_teleport_in":
            c_aw_heavy_teleport_in(b, tick);
            break;
         case "aw_heavy_teleport_out":
            c_aw_heavy_teleport_out(b, tick);
            break;
         case "aw_heavy_to_abyss":
            c_aw_heavy_to_abyss(b, tick);
            break;
         case "aw_heavy_to_gael":
            c_aw_heavy_to_gael(b, tick);
            break;
         case "aw_heavy_to_jump_back":
            c_aw_heavy_to_jump_back(b, tick);
            break;
         case "aw_heavy_to_light":
            c_aw_heavy_to_light(b, tick);
            break;
         case "aw_heavy_to_lightning_jump":
            c_aw_heavy_to_lightning_jump(b, tick);
            break;
         case "aw_heavy_to_lightning_smash":
            c_aw_heavy_to_lightning_smash(b, tick);
            break;
         case "aw_heavy_to_nameless":
            c_aw_heavy_to_nameless(b, tick);
            break;
         case "aw_heavy_to_running":
            c_aw_heavy_to_running(b, tick);
            break;
         case "aw_idle":
            c_aw_idle(b, tick);
            break;
         case "aw_idle_to_running":
            c_aw_idle_to_running(b, tick);
            break;
         case "aw_jump_back2":
            c_aw_jump_back2(b, tick);
            break;
         case "aw_jump_back_kamehameha":
            c_aw_jump_back_kamehameha(b, tick);
            break;
         case "aw_jump_back_off":
            c_aw_jump_back_off(b, tick);
            break;
         case "aw_jump_back_to_abyss":
            c_aw_jump_back_to_abyss(b, tick);
            break;
         case "aw_jump_back_to_back":
            c_aw_jump_back_to_back(b, tick);
            break;
         case "aw_jump_back_to_back_kamehameha":
            c_aw_jump_back_to_back_kamehameha(b, tick);
            break;
         case "aw_jump_back_to_gael":
            c_aw_jump_back_to_gael(b, tick);
            break;
         case "aw_jump_back_to_lightning_jump":
            c_aw_jump_back_to_lightning_jump(b, tick);
            break;
         case "aw_jump_back_to_nameless":
            c_aw_jump_back_to_nameless(b, tick);
            break;
         case "aw_jump_back_to_thrust":
            c_aw_jump_back_to_thrust(b, tick);
            break;
         case "aw_light":
            c_aw_light(b, tick);
            break;
         case "aw_light2":
            c_aw_light2(b, tick);
            break;
         case "aw_light2_teleport_out":
            c_aw_light2_teleport_out(b, tick);
            break;
         case "aw_light_recovery":
            c_aw_light_recovery(b, tick);
            break;
         case "aw_light_recovery_to_walking":
            c_aw_light_recovery_to_walking(b, tick);
            break;
         case "aw_light_to_abyss":
            c_aw_light_to_abyss(b, tick);
            break;
         case "aw_light_to_gael":
            c_aw_light_to_gael(b, tick);
            break;
         case "aw_light_to_jump_back":
            c_aw_light_to_jump_back(b, tick);
            break;
         case "aw_light_to_lightning_jump":
            c_aw_light_to_lightning_jump(b, tick);
            break;
         case "aw_light_to_lightning_smash":
            c_aw_light_to_lightning_smash(b, tick);
            break;
         case "aw_light_to_nameless":
            c_aw_light_to_nameless(b, tick);
            break;
         case "aw_light_to_running":
            c_aw_light_to_running(b, tick);
            break;
         case "aw_lightning_jump":
            c_aw_lightning_jump(b, tick);
            break;
         case "aw_lightning_jump2":
            c_aw_lightning_jump2(b, tick);
            break;
         case "aw_lightning_jump_off":
            c_aw_lightning_jump_off(b, tick);
            break;
         case "aw_lightning_jump_recovery":
            c_aw_lightning_jump_recovery(b, tick);
            break;
         case "aw_lightning_jump_recovery_to_walking":
            c_aw_lightning_jump_recovery_to_walking(b, tick);
            break;
         case "aw_lightning_jump_teleport_in":
            c_aw_lightning_jump_teleport_in(b, tick);
            break;
         case "aw_lightning_jump_teleport_out":
            c_aw_lightning_jump_teleport_out(b, tick);
            break;
         case "aw_lightning_jump_to_abyss":
            c_aw_lightning_jump_to_abyss(b, tick);
            break;
         case "aw_lightning_jump_to_gael":
            c_aw_lightning_jump_to_gael(b, tick);
            break;
         case "aw_lightning_jump_to_heavy":
            c_aw_lightning_jump_to_heavy(b, tick);
            break;
         case "aw_lightning_jump_to_jump_back":
            c_aw_lightning_jump_to_jump_back(b, tick);
            break;
         case "aw_lightning_jump_to_light":
            c_aw_lightning_jump_to_light(b, tick);
            break;
         case "aw_lightning_jump_to_lightning_smash":
            c_aw_lightning_jump_to_lightning_smash(b, tick);
            break;
         case "aw_lightning_jump_to_nameless":
            c_aw_lightning_jump_to_nameless(b, tick);
            break;
         case "aw_lightning_jump_to_running":
            c_aw_lightning_jump_to_running(b, tick);
            break;
         case "aw_nameless2":
            c_aw_nameless2(b, tick);
            break;
         case "aw_nameless_off":
            c_aw_nameless_off(b, tick);
            break;
         case "aw_nameless_old_tp_commands":
            c_aw_nameless_old_tp_commands(b, tick);
            break;
         case "aw_nameless_recovery":
            c_aw_nameless_recovery(b, tick);
            break;
         case "aw_nameless_recovery_to_walking":
            c_aw_nameless_recovery_to_walking(b, tick);
            break;
         case "aw_nameless_to_abyss":
            c_aw_nameless_to_abyss(b, tick);
            break;
         case "aw_nameless_to_gael":
            c_aw_nameless_to_gael(b, tick);
            break;
         case "aw_nameless_to_heavy":
            c_aw_nameless_to_heavy(b, tick);
            break;
         case "aw_nameless_to_jump_back":
            c_aw_nameless_to_jump_back(b, tick);
            break;
         case "aw_nameless_to_light":
            c_aw_nameless_to_light(b, tick);
            break;
         case "aw_nameless_to_lightning_jump":
            c_aw_nameless_to_lightning_jump(b, tick);
            break;
         case "aw_nameless_to_lightning_smash":
            c_aw_nameless_to_lightning_smash(b, tick);
            break;
         case "aw_nameless_to_running":
            c_aw_nameless_to_running(b, tick);
            break;
         case "aw_og_abyss_watchers":
            c_aw_og_abyss_watchers(b, tick);
            break;
         case "aw_og_gael_jump":
            c_aw_og_gael_jump(b, tick);
            break;
         case "aw_phase_change":
            c_aw_phase_change(b, tick);
            break;
         case "aw_phase_change2":
            c_aw_phase_change2(b, tick);
            break;
         case "aw_recovery_to_backwards":
            c_aw_recovery_to_backwards(b, tick);
            break;
         case "aw_recovery_to_idle":
            c_aw_recovery_to_idle(b, tick);
            break;
         case "aw_recovery_to_running":
            c_aw_recovery_to_running(b, tick);
            break;
         case "aw_recovery_to_walking":
            c_aw_recovery_to_walking(b, tick);
            break;
         case "aw_running":
            c_aw_running(b, tick);
            break;
         case "aw_running_to_abyss":
            c_aw_running_to_abyss(b, tick);
            break;
         case "aw_running_to_backwards":
            c_aw_running_to_backwards(b, tick);
            break;
         case "aw_running_to_gael":
            c_aw_running_to_gael(b, tick);
            break;
         case "aw_running_to_heavy":
            c_aw_running_to_heavy(b, tick);
            break;
         case "aw_running_to_jump_back":
            c_aw_running_to_jump_back(b, tick);
            break;
         case "aw_running_to_light":
            c_aw_running_to_light(b, tick);
            break;
         case "aw_running_to_lightning_jump":
            c_aw_running_to_lightning_jump(b, tick);
            break;
         case "aw_running_to_lightning_smash":
            c_aw_running_to_lightning_smash(b, tick);
            break;
         case "aw_running_to_nameless":
            c_aw_running_to_nameless(b, tick);
            break;
         case "aw_running_to_thrust":
            c_aw_running_to_thrust(b, tick);
            break;
         case "aw_spawning":
            c_aw_spawning(b, tick);
            break;
         case "aw_spawning2":
            c_aw_spawning2(b, tick);
            break;
         case "aw_thrust":
            c_aw_thrust(b, tick);
            break;
         case "aw_thrust2":
            c_aw_thrust2(b, tick);
            break;
         case "aw_thrust3":
            c_aw_thrust3(b, tick);
            break;
         case "aw_walking":
            c_aw_walking(b, tick);
            break;
         case "backwards":
            c_backwards(b, tick);
            break;
         case "backwards_teleport_out":
            c_backwards_teleport_out(b, tick);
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
         case "backwards_to_malkor_fire_cracks":
            c_backwards_to_malkor_fire_cracks(b, tick);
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
         case "gael_off":
            c_gael_off(b, tick);
            break;
         case "gael_recovery":
            c_gael_recovery(b, tick);
            break;
         case "gael_recovery_to_walking":
            c_gael_recovery_to_walking(b, tick);
            break;
         case "gael_teleport_in":
            c_gael_teleport_in(b, tick);
            break;
         case "gael_teleport_out":
            c_gael_teleport_out(b, tick);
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
         case "gigant_lightning_bolt_off":
            c_gigant_lightning_bolt_off(b, tick);
            break;
         case "heavy":
            c_heavy(b, tick);
            break;
         case "heavy_alternative":
            c_heavy_alternative(b, tick);
            break;
         case "heavy_backflip2":
            c_heavy_backflip2(b, tick);
            break;
         case "heavy_backflip_teleport_out":
            c_heavy_backflip_teleport_out(b, tick);
            break;
         case "heavy_off":
            c_heavy_off(b, tick);
            break;
         case "heavy_recovery":
            c_heavy_recovery(b, tick);
            break;
         case "heavy_recovery_to_walking":
            c_heavy_recovery_to_walking(b, tick);
            break;
         case "heavy_teleport_in":
            c_heavy_teleport_in(b, tick);
            break;
         case "heavy_teleport_out":
            c_heavy_teleport_out(b, tick);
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
         case "intro_cutscene":
            c_intro_cutscene(b, tick);
            break;
         case "intro_cutscene_old":
            c_intro_cutscene_old(b, tick);
            break;
         case "intro_cutscene_old2":
            c_intro_cutscene_old2(b, tick);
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
         case "jump_back_to_malkor_fire_cracks_combo":
            c_jump_back_to_malkor_fire_cracks_combo(b, tick);
            break;
         case "jump_back_to_nameless":
            c_jump_back_to_nameless(b, tick);
            break;
         case "jump_back_to_running_sideways_part1":
            c_jump_back_to_running_sideways_part1(b, tick);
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
         case "kamehameha_recovery_to_walking":
            c_kamehameha_recovery_to_walking(b, tick);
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
         case "light_alternative":
            c_light_alternative(b, tick);
            break;
         case "light_alternative_old":
            c_light_alternative_old(b, tick);
            break;
         case "light_off":
            c_light_off(b, tick);
            break;
         case "light_recovery":
            c_light_recovery(b, tick);
            break;
         case "light_recovery_to_walking":
            c_light_recovery_to_walking(b, tick);
            break;
         case "light_teleport_out":
            c_light_teleport_out(b, tick);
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
         case "lightning_catch_teleport_out":
            c_lightning_catch_teleport_out(b, tick);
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
         case "lightning_jump_recovery_to_walking":
            c_lightning_jump_recovery_to_walking(b, tick);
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
         case "lightning_jump_to_lightning_jump":
            c_lightning_jump_to_lightning_jump(b, tick);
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
         case "lightning_smash_recovery_to_walking":
            c_lightning_smash_recovery_to_walking(b, tick);
            break;
         case "lightning_smash_teleport_out":
            c_lightning_smash_teleport_out(b, tick);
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
         case "malkor_fire_cracks_combo":
            c_malkor_fire_cracks_combo(b, tick);
            break;
         case "malkor_heavy_combo2_part1":
            c_malkor_heavy_combo2_part1(b, tick);
            break;
         case "malkor_heavy_combo2_part2":
            c_malkor_heavy_combo2_part2(b, tick);
            break;
         case "malkor_heavy_combo2_part3":
            c_malkor_heavy_combo2_part3(b, tick);
            break;
         case "malkor_heavy_combo2_part4":
            c_malkor_heavy_combo2_part4(b, tick);
            break;
         case "malkor_jump":
            c_malkor_jump(b, tick);
            break;
         case "malkor_jump2":
            c_malkor_jump2(b, tick);
            break;
         case "malkor_jump_attack_2":
            c_malkor_jump_attack_2(b, tick);
            break;
         case "malkor_light_combo_part1":
            c_malkor_light_combo_part1(b, tick);
            break;
         case "malkor_light_combo_part2":
            c_malkor_light_combo_part2(b, tick);
            break;
         case "malkor_running_sideways_loop":
            c_malkor_running_sideways_loop(b, tick);
            break;
         case "malkor_running_sideways_part2":
            c_malkor_running_sideways_part2(b, tick);
            break;
         case "malkor_time_erase_part1":
            c_malkor_time_erase_part1(b, tick);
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
         case "nameless_recovery_to_walking":
            c_nameless_recovery_to_walking(b, tick);
            break;
         case "nameless_teleport_in":
            c_nameless_teleport_in(b, tick);
            break;
         case "nameless_teleport_out":
            c_nameless_teleport_out(b, tick);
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
         case "old_backwards_to_idle":
            c_old_backwards_to_idle(b, tick);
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
         case "recovery_to_walking":
            c_recovery_to_walking(b, tick);
            break;
         case "reset_to_idle":
            c_reset_to_idle(b, tick);
            break;
         case "running":
            c_running(b, tick);
            break;
         case "running_teleport_out":
            c_running_teleport_out(b, tick);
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
         case "scream":
            c_scream(b, tick);
            break;
         case "special_attack":
            c_special_attack(b, tick);
            break;
         case "special_attack_follow_up":
            c_special_attack_follow_up(b, tick);
            break;
         case "special_attack_follow_up2":
            c_special_attack_follow_up2(b, tick);
            break;
         case "spinning":
            c_spinning(b, tick);
            break;
         case "thrust":
            c_thrust(b, tick);
            break;
         case "thrust2":
            c_thrust2(b, tick);
            break;
         case "timeskip_gael":
            c_timeskip_gael(b, tick);
            break;
         case "timeskip_heavy":
            c_timeskip_heavy(b, tick);
            break;
         case "timeskip_jump":
            c_timeskip_jump(b, tick);
            break;
         case "timeskip_jump2":
            c_timeskip_jump2(b, tick);
            break;
         case "timeskip_jump3":
            c_timeskip_jump3(b, tick);
            break;
         case "timeskip_jump_off":
            c_timeskip_jump_off(b, tick);
            break;
         case "timeskip_light":
            c_timeskip_light(b, tick);
            break;
         case "walking":
            c_walking(b, tick);
            break;
         case "walking2":
            c_walking2(b, tick);
            break;
         case "walking_teleport_out":
            c_walking_teleport_out(b, tick);
            break;
         case "walking_to_running":
            c_walking_to_running(b, tick);
      }

   }

   private static void c_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            b.set("movement_mode", 8);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 9:
         case 10:
         case 12:
         case 13:
         case 15:
         case 16:
         case 18:
         case 19:
         case 21:
         case 22:
         case 24:
         case 25:
         case 27:
         default:
            break;
         case 8:
            fx_abyss_leaf_8_effects_0(b);
            break;
         case 11:
            fx_abyss_leaf_11_effects_0(b);
            break;
         case 14:
            fx_abyss_leaf_14_effects_0(b);
            break;
         case 17:
            fx_abyss_leaf_17_effects_0(b);
            break;
         case 20:
            fx_abyss_leaf_20_effects_0(b);
            break;
         case 23:
            fx_abyss_leaf_23_effects_0(b);
            break;
         case 26:
            fx_abyss_leaf_26_effects_0(b);
            break;
         case 28:
            b.variant("invisible");
            b.cue("abyss@28");
            break;
         case 29:
            fx_abyss_leaf_29_effects_0(b);
      }

   }

   private static void c_abyss2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_abyss2_leaf_0_effects_0(b);
            break;
         case 1:
            fx_abyss2_leaf_1_effects_0(b);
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
            fx_abyss2_leaf_6_effects_0(b);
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
            b.sound("slb.soc.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_abyss2_leaf_16_effects_0(b);
            break;
         case 17:
            fx_abyss2_leaf_17_effects_0(b);
            break;
         case 18:
            fx_abyss2_leaf_18_effects_0(b);
            break;
         case 19:
            fx_abyss2_leaf_19_effects_0(b);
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
            fx_abyss2_leaf_22_effects_0(b);
            break;
         case 23:
            fx_abyss2_leaf_23_effects_0(b);
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 25:
            fx_abyss2_leaf_25_effects_0(b);
            break;
         case 26:
            fx_abyss2_leaf_26_effects_0(b);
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
            fx_abyss2_leaf_30_effects_0(b);
            break;
         case 31:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            fx_abyss2_leaf_50_effects_0(b);
      }

   }

   private static void c_abyss_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_abyss_off_leaf_0_effects_0(b);
            break;
         case 1:
            fx_abyss_off_leaf_1_effects_0(b);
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
            fx_abyss_off_leaf_6_effects_0(b);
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
            b.sound("slb.soc.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_abyss_off_leaf_16_effects_0(b);
            break;
         case 17:
            fx_abyss_off_leaf_17_effects_0(b);
            break;
         case 18:
            fx_abyss_off_leaf_18_effects_0(b);
            break;
         case 19:
            fx_abyss_off_leaf_19_effects_0(b);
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
            fx_abyss_off_leaf_22_effects_0(b);
            break;
         case 23:
            fx_abyss_off_leaf_23_effects_0(b);
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 25:
            fx_abyss_off_leaf_25_effects_0(b);
            break;
         case 26:
            fx_abyss_off_leaf_26_effects_0(b);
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
            fx_abyss_off_leaf_30_effects_0(b);
            break;
         case 31:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            b.variant("default");
            fx_abyss_off_leaf_50_effects_0(b);
      }

   }

   private static void c_abyss_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_abyss_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_abyss_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_abyss_teleport_in_leaf_0_effects_0(b);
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
            fx_abyss_teleport_in_leaf_5_effects_0(b);
            break;
         case 6:
            fx_abyss_teleport_in_leaf_6_effects_0(b);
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
            b.sound("slb.soc.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_abyss_teleport_in_leaf_16_effects_0(b);
            break;
         case 17:
            fx_abyss_teleport_in_leaf_17_effects_0(b);
            break;
         case 18:
            fx_abyss_teleport_in_leaf_18_effects_0(b);
            break;
         case 19:
            fx_abyss_teleport_in_leaf_19_effects_0(b);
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
            fx_abyss_teleport_in_leaf_22_effects_0(b);
            break;
         case 23:
            fx_abyss_teleport_in_leaf_23_effects_0(b);
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 25:
            fx_abyss_teleport_in_leaf_25_effects_0(b);
            break;
         case 26:
            fx_abyss_teleport_in_leaf_26_effects_0(b);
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
            fx_abyss_teleport_in_leaf_30_effects_0(b);
            break;
         case 31:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            fx_abyss_teleport_in_leaf_50_effects_0(b);
      }

   }

   private static void c_abyss_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_abyss_teleport_out_leaf_0_effects_0(b);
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
            fx_abyss_teleport_out_leaf_6_effects_0(b);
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
         case 47:
         case 48:
         case 49:
         default:
            break;
         case 12:
            b.sound("slb.soc.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_abyss_teleport_out_leaf_16_effects_0(b);
            break;
         case 17:
            fx_abyss_teleport_out_leaf_17_effects_0(b);
            break;
         case 18:
            fx_abyss_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_abyss_teleport_out_leaf_19_effects_0(b);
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
            fx_abyss_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_abyss_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 25:
            fx_abyss_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_abyss_teleport_out_leaf_26_effects_0(b);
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
            fx_abyss_teleport_out_leaf_30_effects_0(b);
            break;
         case 31:
            fx_abyss_teleport_out_leaf_31_effects_0(b);
            break;
         case 46:
            b.variant("teleport_no_sword_effect");
            fx_abyss_teleport_out_leaf_46_effects_0(b);
            break;
         case 50:
            fx_abyss_teleport_out_leaf_50_effects_0(b);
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
            fx_abyss_to_lightning_jump_leaf_5_effects_0(b);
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

   private static void c_aw_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_abyss_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_abyss_leaf_1_effects_0(b);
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
            fx_aw_abyss_leaf_6_effects_0(b);
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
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
         case 16:
            fx_aw_abyss_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_abyss_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_abyss_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_abyss_leaf_19_effects_0(b);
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
            fx_aw_abyss_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_abyss_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_abyss_leaf_26_effects_0(b);
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 28:
            fx_aw_abyss_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_abyss_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_abyss_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_abyss_leaf_31_effects_0(b);
            break;
         case 50:
            fx_aw_abyss_leaf_50_effects_0(b);
      }

   }

   private static void c_aw_abyss2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_abyss2_leaf_0_effects_0(b);
         case 1:
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 14:
         case 22:
         case 23:
         case 24:
         default:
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
            fx_aw_abyss2_leaf_6_effects_0(b);
            break;
         case 13:
            fx_aw_abyss2_leaf_13_effects_0(b);
            break;
         case 15:
            fx_aw_abyss2_leaf_15_effects_0(b);
            break;
         case 16:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 17:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 18:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 19:
            fx_aw_abyss2_leaf_19_effects_0(b);
            break;
         case 20:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 21:
            fx_aw_abyss2_leaf_21_effects_0(b);
            break;
         case 25:
            fx_aw_abyss2_leaf_25_effects_0(b);
      }

   }

   private static void c_aw_abyss3(CinderScript b, int tick) {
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
            fx_aw_abyss3_leaf_50_effects_0(b);
      }

   }

   private static void c_aw_abyss4(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
         case 1:
         case 2:
         case 3:
         case 4:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 18:
         case 19:
         case 20:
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
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         default:
            break;
         case 5:
            fx_aw_abyss4_leaf_5_effects_0(b);
            break;
         case 6:
            fx_aw_abyss4_leaf_6_effects_0(b);
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.137D, -0.684D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.147D, -0.647D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.165D, -0.628D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.011D, -0.305D);
            }
            break;
         case 11:
            fx_aw_abyss4_leaf_11_effects_0(b);
            break;
         case 17:
            b.sound("slb.aw.abyss.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            fx_aw_abyss4_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_abyss4_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss4_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss4_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.501D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 27:
            fx_aw_abyss4_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_abyss4_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 30:
            fx_aw_abyss4_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_abyss4_leaf_31_effects_0(b);
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 33:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.136D);
            }
            break;
         case 34:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.294D);
            }
            break;
         case 35:
            fx_aw_abyss4_leaf_35_effects_0(b);
            break;
         case 36:
            b.sound("slb.aw.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 55:
            fx_aw_abyss4_leaf_55_effects_0(b);
      }

   }

   private static void c_aw_abyss5(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
         case 1:
         case 2:
         case 3:
         case 4:
         case 12:
         case 13:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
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
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
         default:
            break;
         case 5:
            fx_aw_abyss5_leaf_5_effects_0(b);
            break;
         case 6:
            fx_aw_abyss5_leaf_6_effects_0(b);
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.137D, -0.684D);
            }
            break;
         case 8:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.147D, -0.647D);
            }
            break;
         case 9:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.165D, -0.628D);
            }
            break;
         case 10:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.011D, -0.305D);
            }
            break;
         case 11:
            fx_aw_abyss5_leaf_11_effects_0(b);
            break;
         case 21:
            fx_aw_abyss5_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_abyss5_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss5_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss5_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.501D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 27:
            fx_aw_abyss5_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_abyss5_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 2.397D);
            }
            break;
         case 30:
            fx_aw_abyss5_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_abyss5_leaf_31_effects_0(b);
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 33:
            fx_aw_abyss5_leaf_33_effects_0(b);
            break;
         case 34:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.294D);
            }
            break;
         case 35:
            fx_aw_abyss5_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_abyss5_leaf_36_effects_0(b);
            break;
         case 55:
            fx_aw_abyss5_leaf_55_effects_0(b);
      }

   }

   private static void c_aw_abyss6(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 1:
            fx_aw_abyss6_leaf_1_effects_0(b);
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
         case 16:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         default:
            break;
         case 15:
            fx_aw_abyss6_leaf_15_effects_0(b);
            break;
         case 17:
            fx_aw_abyss6_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_abyss6_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_abyss6_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_abyss6_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_abyss6_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_abyss6_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss6_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss6_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_abyss6_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_abyss6_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_abyss6_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_abyss6_leaf_28_effects_0(b);
            break;
         case 35:
            fx_aw_abyss6_leaf_35_effects_0(b);
      }

   }

   private static void c_aw_abyss6_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 1:
            fx_aw_abyss6_teleport_out_leaf_1_effects_0(b);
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
         case 29:
         case 30:
         case 32:
         case 33:
         case 34:
         default:
            break;
         case 15:
            fx_aw_abyss6_teleport_out_leaf_15_effects_0(b);
            break;
         case 16:
            fx_aw_abyss6_teleport_out_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_abyss6_teleport_out_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_abyss6_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_abyss6_teleport_out_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_abyss6_teleport_out_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_abyss6_teleport_out_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_abyss6_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss6_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss6_teleport_out_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_abyss6_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_abyss6_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_abyss6_teleport_out_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_abyss6_teleport_out_leaf_28_effects_0(b);
            break;
         case 31:
            fx_aw_abyss6_teleport_out_leaf_31_effects_0(b);
            break;
         case 35:
            fx_aw_abyss6_teleport_out_leaf_35_effects_0(b);
      }

   }

   private static void c_aw_abyss_old_movement(CinderScript b, int tick) {
      switch (tick) {
         case 50:
            b.fn("te/aw/attack_decider/abyss");
         default:
      }
   }

   private static void c_aw_abyss_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_backwards");
         default:
      }
   }

   private static void c_aw_abyss_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_walking");
         default:
      }
   }

   private static void c_aw_abyss_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_abyss_teleport_in_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_abyss_teleport_in_leaf_1_effects_0(b);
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
            fx_aw_abyss_teleport_in_leaf_5_effects_0(b);
            break;
         case 6:
            fx_aw_abyss_teleport_in_leaf_6_effects_0(b);
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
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
         case 16:
            b.variant("default");
            fx_aw_abyss_teleport_in_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_abyss_teleport_in_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_abyss_teleport_in_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_abyss_teleport_in_leaf_19_effects_0(b);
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
            fx_aw_abyss_teleport_in_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss_teleport_in_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss_teleport_in_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_abyss_teleport_in_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_abyss_teleport_in_leaf_26_effects_0(b);
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 28:
            fx_aw_abyss_teleport_in_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_abyss_teleport_in_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_abyss_teleport_in_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_abyss_teleport_in_leaf_31_effects_0(b);
            break;
         case 50:
            fx_aw_abyss_teleport_in_leaf_50_effects_0(b);
      }

   }

   private static void c_aw_abyss_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_abyss_teleport_out_leaf_1_effects_0(b);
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
            fx_aw_abyss_teleport_out_leaf_6_effects_0(b);
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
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
         case 47:
         case 48:
         case 49:
         default:
            break;
         case 16:
            fx_aw_abyss_teleport_out_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_abyss_teleport_out_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_abyss_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_abyss_teleport_out_leaf_19_effects_0(b);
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
            fx_aw_abyss_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_abyss_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_abyss_teleport_out_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_abyss_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_abyss_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 28:
            fx_aw_abyss_teleport_out_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_abyss_teleport_out_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_abyss_teleport_out_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_abyss_teleport_out_leaf_31_effects_0(b);
            break;
         case 46:
            fx_aw_abyss_teleport_out_leaf_46_effects_0(b);
            break;
         case 50:
            fx_aw_abyss_teleport_out_leaf_50_effects_0(b);
      }

   }

   private static void c_aw_abyss_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_abyss_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_abyss_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_abyss_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_abyss_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_abyss_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_abyss_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_abyss_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 7:
            b.play("aw_running");
         default:
      }
   }

   private static void c_aw_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_backwards_leaf_0_effects_0(b);
            break;
         case 2:
            if (!b.in("boss_phase_change", 1, 1) && b.in("movement_active", 0, 0)) {
               b.fn("te/aw/after_attack_close_range");
            }
            break;
         case 7:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 17:
            b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 25:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 35:
            fx_aw_backwards_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_backwards_leaf_36_effects_0(b);
      }

   }

   private static void c_aw_backwards_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_backwards_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_backwards_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_backwards_to_idle(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_aw_backwards_to_idle_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_aw_backwards_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_backwards_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_backwards_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_backwards_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_backwards_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_backwards_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_backwards_to_running_leaf_0_effects_0(b);
            break;
         case 5:
            b.play("aw_running");
      }

   }

   private static void c_aw_death(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_aw_death_leaf_0_effects_0(b);
            break;
         case 10:
            fx_aw_death_leaf_10_effects_0(b);
            break;
         case 50:
            b.variant("fade_away_1");
            break;
         case 76:
            fx_aw_death_leaf_76_effects_0(b);
            break;
         case 110:
            b.variant("invisible");
            b.cue("aw_death@110");
            break;
         case 160:
            fx_aw_death_leaf_160_effects_0(b);
      }

   }

   private static void c_aw_gael2_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.gael.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 1:
            fx_aw_gael2_teleport_out_leaf_1_effects_0(b);
            break;
         case 2:
            fx_aw_gael2_teleport_out_leaf_2_effects_0(b);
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
         default:
            break;
         case 14:
            fx_aw_gael2_teleport_out_leaf_14_effects_0(b);
            break;
         case 15:
            fx_aw_gael2_teleport_out_leaf_15_effects_0(b);
            break;
         case 16:
            fx_aw_gael2_teleport_out_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_gael2_teleport_out_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_gael2_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_gael2_teleport_out_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_gael2_teleport_out_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_gael2_teleport_out_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael2_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael2_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael2_teleport_out_leaf_24_effects_0(b);
            break;
         case 36:
            fx_aw_gael2_teleport_out_leaf_36_effects_0(b);
            break;
         case 40:
            fx_aw_gael2_teleport_out_leaf_40_effects_0(b);
      }

   }

   private static void c_aw_gael3(CinderScript b, int tick) {
      switch (tick) {
         case 66:
            fx_aw_gael3_leaf_66_effects_0(b);
         default:
      }
   }

   private static void c_aw_gael4(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_gael4_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_gael4_leaf_1_effects_0(b);
            break;
         case 2:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 3:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 4:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 5:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 6:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 7:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 8:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 9:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 10:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 11:
            b.sound("slb.aw.roll.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
         case 12:
         case 13:
         case 25:
         case 26:
         default:
            break;
         case 14:
            fx_aw_gael4_leaf_14_effects_0(b);
            break;
         case 15:
            fx_aw_gael4_leaf_15_effects_0(b);
            break;
         case 16:
            fx_aw_gael4_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_gael4_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_gael4_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_gael4_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_gael4_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_gael4_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael4_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael4_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael4_leaf_24_effects_0(b);
            break;
         case 27:
            fx_aw_gael4_leaf_27_effects_0(b);
      }

   }

   private static void c_aw_gael4_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_gael4_teleport_out_leaf_0_effects_0(b);
            break;
         case 1:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 2:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 3:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 4:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 5:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 6:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 7:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 8:
            fx_aw_gael4_teleport_out_leaf_8_effects_0(b);
            break;
         case 9:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 10:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 11:
            b.sound("slb.aw.roll.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
         case 12:
         case 13:
         case 25:
         case 26:
         default:
            break;
         case 14:
            fx_aw_gael4_teleport_out_leaf_14_effects_0(b);
            break;
         case 15:
            fx_aw_gael4_teleport_out_leaf_15_effects_0(b);
            break;
         case 16:
            fx_aw_gael4_teleport_out_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_gael4_teleport_out_leaf_17_effects_0(b);
            break;
         case 18:
            fx_aw_gael4_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_gael4_teleport_out_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_gael4_teleport_out_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_gael4_teleport_out_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael4_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael4_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael4_teleport_out_leaf_24_effects_0(b);
            break;
         case 27:
            fx_aw_gael4_teleport_out_leaf_27_effects_0(b);
      }

   }

   private static void c_aw_gael_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 1:
            fx_aw_gael_off_leaf_1_effects_0(b);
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
            b.sound("slb.aw.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            fx_aw_gael_off_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael_off_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael_off_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael_off_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_gael_off_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_gael_off_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_gael_off_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_gael_off_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_gael_off_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_gael_off_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_gael_off_leaf_31_effects_0(b);
            break;
         case 50:
            fx_aw_gael_off_leaf_50_effects_0(b);
            break;
         case 66:
            fx_aw_gael_off_leaf_66_effects_0(b);
      }

   }

   private static void c_aw_gael_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_backwards");
         default:
      }
   }

   private static void c_aw_gael_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_walking");
         default:
      }
   }

   private static void c_aw_gael_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_gael_teleport_in_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_gael_teleport_in_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 6:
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
         case 5:
            fx_aw_gael_teleport_in_leaf_5_effects_0(b);
            break;
         case 15:
            fx_aw_gael_teleport_in_leaf_15_effects_0(b);
            break;
         case 16:
            fx_aw_gael_teleport_in_leaf_16_effects_0(b);
            break;
         case 17:
            b.set("current_animation", 12);
            break;
         case 18:
            fx_aw_gael_teleport_in_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_gael_teleport_in_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_gael_teleport_in_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_gael_teleport_in_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael_teleport_in_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael_teleport_in_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael_teleport_in_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_gael_teleport_in_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_gael_teleport_in_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_gael_teleport_in_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_gael_teleport_in_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_gael_teleport_in_leaf_29_effects_0(b);
      }

   }

   private static void c_aw_gael_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_gael_teleport_out_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_gael_teleport_out_leaf_1_effects_0(b);
            break;
         case 2:
            fx_aw_gael_teleport_out_leaf_2_effects_0(b);
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         case 12:
         case 13:
         case 14:
         case 16:
         default:
            break;
         case 10:
            fx_aw_gael_teleport_out_leaf_10_effects_0(b);
            break;
         case 15:
            fx_aw_gael_teleport_out_leaf_15_effects_0(b);
            break;
         case 17:
            b.set("current_animation", 12);
            break;
         case 18:
            fx_aw_gael_teleport_out_leaf_18_effects_0(b);
            break;
         case 19:
            fx_aw_gael_teleport_out_leaf_19_effects_0(b);
            break;
         case 20:
            fx_aw_gael_teleport_out_leaf_20_effects_0(b);
            break;
         case 21:
            fx_aw_gael_teleport_out_leaf_21_effects_0(b);
            break;
         case 22:
            fx_aw_gael_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_aw_gael_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_aw_gael_teleport_out_leaf_24_effects_0(b);
            break;
         case 25:
            fx_aw_gael_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_gael_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_gael_teleport_out_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_gael_teleport_out_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_gael_teleport_out_leaf_29_effects_0(b);
      }

   }

   private static void c_aw_gael_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_gael_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_gael_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_gael_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_gael_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_gael_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_gael_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_gael_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 8:
            b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_aw_gael_to_running_leaf_11_effects_0(b);
      }

   }

   private static void c_aw_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_heavy_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_heavy_leaf_1_effects_0(b);
            break;
         case 7:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_aw_heavy_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_heavy_leaf_12_effects_0(b);
            break;
         case 24:
            if (!b.in("current_animation", 4, 4)) {
               b.fn("te/aw/combo_meter_check");
            }
      }

   }

   private static void c_aw_heavy2(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_heavy2_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 13:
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
         case 31:
         default:
            break;
         case 7:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_aw_heavy2_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_heavy2_leaf_12_effects_0(b);
            break;
         case 14:
            fx_aw_heavy2_leaf_14_effects_0(b);
            break;
         case 30:
            fx_aw_heavy2_leaf_30_effects_0(b);
            break;
         case 32:
            b.set("current_animation", 12);
            break;
         case 33:
            fx_aw_heavy2_leaf_33_effects_0(b);
            break;
         case 34:
            fx_aw_heavy2_leaf_34_effects_0(b);
            break;
         case 35:
            fx_aw_heavy2_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_heavy2_leaf_36_effects_0(b);
            break;
         case 37:
            fx_aw_heavy2_leaf_37_effects_0(b);
            break;
         case 38:
            fx_aw_heavy2_leaf_38_effects_0(b);
            break;
         case 39:
            fx_aw_heavy2_leaf_39_effects_0(b);
            break;
         case 40:
            fx_aw_heavy2_leaf_40_effects_0(b);
            break;
         case 41:
            fx_aw_heavy2_leaf_41_effects_0(b);
            break;
         case 42:
            fx_aw_heavy2_leaf_42_effects_0(b);
            break;
         case 43:
            fx_aw_heavy2_leaf_43_effects_0(b);
            break;
         case 44:
            fx_aw_heavy2_leaf_44_effects_0(b);
      }

   }

   private static void c_aw_heavy2_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_heavy2_teleport_out_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 13:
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
         case 31:
         default:
            break;
         case 7:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_aw_heavy2_teleport_out_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_heavy2_teleport_out_leaf_12_effects_0(b);
            break;
         case 14:
            fx_aw_heavy2_teleport_out_leaf_14_effects_0(b);
            break;
         case 27:
            fx_aw_heavy2_teleport_out_leaf_27_effects_0(b);
            break;
         case 30:
            fx_aw_heavy2_teleport_out_leaf_30_effects_0(b);
            break;
         case 32:
            b.set("current_animation", 12);
            break;
         case 33:
            fx_aw_heavy2_teleport_out_leaf_33_effects_0(b);
            break;
         case 34:
            fx_aw_heavy2_teleport_out_leaf_34_effects_0(b);
            break;
         case 35:
            fx_aw_heavy2_teleport_out_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_heavy2_teleport_out_leaf_36_effects_0(b);
            break;
         case 37:
            fx_aw_heavy2_teleport_out_leaf_37_effects_0(b);
            break;
         case 38:
            fx_aw_heavy2_teleport_out_leaf_38_effects_0(b);
            break;
         case 39:
            fx_aw_heavy2_teleport_out_leaf_39_effects_0(b);
            break;
         case 40:
            fx_aw_heavy2_teleport_out_leaf_40_effects_0(b);
            break;
         case 41:
            fx_aw_heavy2_teleport_out_leaf_41_effects_0(b);
            break;
         case 42:
            fx_aw_heavy2_teleport_out_leaf_42_effects_0(b);
            break;
         case 43:
            fx_aw_heavy2_teleport_out_leaf_43_effects_0(b);
            break;
         case 44:
            fx_aw_heavy2_teleport_out_leaf_44_effects_0(b);
      }

   }

   private static void c_aw_heavy_backflip(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_heavy_backflip_leaf_1_effects_0(b);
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
            b.sound("slb.aw.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_aw_heavy_backflip_leaf_18_effects_0(b);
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
            fx_aw_heavy_backflip_leaf_28_effects_0(b);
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
            fx_aw_heavy_backflip_leaf_31_effects_0(b);
            break;
         case 32:
            fx_aw_heavy_backflip_leaf_32_effects_0(b);
      }

   }

   private static void c_aw_heavy_backflip2(CinderScript b, int tick) {
      switch (tick) {
         case 18:
            b.fn("te/aw/damage/heavy");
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
            fx_aw_heavy_backflip2_leaf_28_effects_0(b);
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

   private static void c_aw_heavy_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_backwards");
         default:
      }
   }

   private static void c_aw_heavy_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_walking");
         default:
      }
   }

   private static void c_aw_heavy_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_heavy_teleport_in_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 3:
         case 4:
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         case 13:
         case 14:
         case 15:
         case 18:
         case 19:
         case 20:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         default:
            break;
         case 5:
            fx_aw_heavy_teleport_in_leaf_5_effects_0(b);
            break;
         case 10:
            if (!b.hasTag("aj.slb_te.disable_command_keyframes")) {
            }
            break;
         case 12:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_aw_heavy_teleport_in_leaf_16_effects_0(b);
            break;
         case 17:
            fx_aw_heavy_teleport_in_leaf_17_effects_0(b);
            break;
         case 21:
            fx_aw_heavy_teleport_in_leaf_21_effects_0(b);
            break;
         case 29:
            if (!b.in("current_animation", 4, 4)) {
               b.fn("te/aw/combo_meter_check");
            }
      }

   }

   private static void c_aw_heavy_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_heavy_teleport_out_leaf_1_effects_0(b);
            break;
         case 7:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_aw_heavy_teleport_out_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_heavy_teleport_out_leaf_12_effects_0(b);
            break;
         case 27:
            fx_aw_heavy_teleport_out_leaf_27_effects_0(b);
            break;
         case 31:
            b.fn("te/teleport");
      }

   }

   private static void c_aw_heavy_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_heavy_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_heavy_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_heavy_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_heavy_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_heavy_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_heavy_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_heavy_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_running");
         default:
      }
   }

   private static void c_aw_idle(CinderScript b, int tick) {
      switch (tick) {
         case 31:
            b.sound("slb.aw.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            fx_aw_idle_leaf_50_effects_0(b);
      }

   }

   private static void c_aw_idle_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 2:
            fx_aw_idle_to_running_leaf_2_effects_0(b);
         default:
      }
   }

   private static void c_aw_jump_back2(CinderScript b, int tick) {
      switch (tick) {
         case 12:
            fx_aw_jump_back2_leaf_12_effects_0(b);
         default:
      }
   }

   private static void c_aw_jump_back_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_jump_back_kamehameha_leaf_0_effects_0(b);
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
            fx_aw_jump_back_kamehameha_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_jump_back_kamehameha_leaf_12_effects_0(b);
      }

   }

   private static void c_aw_jump_back_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_jump_back_off_leaf_0_effects_0(b);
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
            fx_aw_jump_back_off_leaf_11_effects_0(b);
            break;
         case 12:
            fx_aw_jump_back_off_leaf_12_effects_0(b);
      }

   }

   private static void c_aw_jump_back_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_jump_back_to_back(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 3:
            b.play("aw_jump_back");
      }

   }

   private static void c_aw_jump_back_to_back_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 3:
            b.play("aw_jump_back_kamehameha");
      }

   }

   private static void c_aw_jump_back_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_jump_back_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_jump_back_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_jump_back_to_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 10:
            b.play("aw_thrust");
         default:
      }
   }

   private static void c_aw_light(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_light_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_light_leaf_1_effects_0(b);
            break;
         case 7:
            fx_aw_light_leaf_7_effects_0(b);
            break;
         case 8:
            fx_aw_light_leaf_8_effects_0(b);
            break;
         case 15:
            b.fn("te/aw/combo_meter_check");
      }

   }

   private static void c_aw_light2(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_aw_light2_leaf_5_effects_0(b);
         case 6:
         case 7:
         case 9:
         case 10:
         case 11:
         case 13:
         case 14:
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
         case 50:
         case 51:
         case 52:
         default:
            break;
         case 8:
            fx_aw_light2_leaf_8_effects_0(b);
            break;
         case 12:
            b.sound("slb.aw.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            fx_aw_light2_leaf_15_effects_0(b);
            break;
         case 27:
            fx_aw_light2_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_light2_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_light2_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_light2_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_light2_leaf_31_effects_0(b);
            break;
         case 32:
            fx_aw_light2_leaf_32_effects_0(b);
            break;
         case 33:
            fx_aw_light2_leaf_33_effects_0(b);
            break;
         case 34:
            fx_aw_light2_leaf_34_effects_0(b);
            break;
         case 35:
            fx_aw_light2_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_light2_leaf_36_effects_0(b);
            break;
         case 37:
            fx_aw_light2_leaf_37_effects_0(b);
            break;
         case 53:
            fx_aw_light2_leaf_53_effects_0(b);
      }

   }

   private static void c_aw_light2_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_aw_light2_teleport_out_leaf_5_effects_0(b);
         case 6:
         case 7:
         case 9:
         case 10:
         case 11:
         case 13:
         case 14:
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
         case 50:
         case 51:
         case 52:
         default:
            break;
         case 8:
            fx_aw_light2_teleport_out_leaf_8_effects_0(b);
            break;
         case 12:
            b.sound("slb.aw.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            fx_aw_light2_teleport_out_leaf_15_effects_0(b);
            break;
         case 27:
            fx_aw_light2_teleport_out_leaf_27_effects_0(b);
            break;
         case 28:
            fx_aw_light2_teleport_out_leaf_28_effects_0(b);
            break;
         case 29:
            fx_aw_light2_teleport_out_leaf_29_effects_0(b);
            break;
         case 30:
            fx_aw_light2_teleport_out_leaf_30_effects_0(b);
            break;
         case 31:
            fx_aw_light2_teleport_out_leaf_31_effects_0(b);
            break;
         case 32:
            fx_aw_light2_teleport_out_leaf_32_effects_0(b);
            break;
         case 33:
            fx_aw_light2_teleport_out_leaf_33_effects_0(b);
            break;
         case 34:
            fx_aw_light2_teleport_out_leaf_34_effects_0(b);
            break;
         case 35:
            fx_aw_light2_teleport_out_leaf_35_effects_0(b);
            break;
         case 36:
            fx_aw_light2_teleport_out_leaf_36_effects_0(b);
            break;
         case 37:
            fx_aw_light2_teleport_out_leaf_37_effects_0(b);
            break;
         case 49:
            fx_aw_light2_teleport_out_leaf_49_effects_0(b);
            break;
         case 53:
            fx_aw_light2_teleport_out_leaf_53_effects_0(b);
      }

   }

   private static void c_aw_light_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_backwards");
         default:
      }
   }

   private static void c_aw_light_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_walking");
         default:
      }
   }

   private static void c_aw_light_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_light_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_light_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_light_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_light_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_light_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_light_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_running");
         default:
      }
   }

   private static void c_aw_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_lightning_jump_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_lightning_jump_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 16:
         case 17:
         case 19:
         case 27:
         case 28:
         case 29:
         case 30:
         default:
            break;
         case 7:
            b.sound("slb.aw.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_aw_lightning_jump_leaf_18_effects_0(b);
            break;
         case 20:
            fx_aw_lightning_jump_leaf_20_effects_0(b);
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 24:
            fx_aw_lightning_jump_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 26:
            fx_aw_lightning_jump_leaf_26_effects_0(b);
            break;
         case 31:
            fx_aw_lightning_jump_leaf_31_effects_0(b);
      }

   }

   private static void c_aw_lightning_jump2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 83:
            b.fn("te/aw/combo_meter_check");
      }

   }

   private static void c_aw_lightning_jump_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 14:
            b.sound("slb.aw.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_aw_lightning_jump_off_leaf_18_effects_0(b);
            break;
         case 22:
            b.sound("slb.aw.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 60:
            b.sound("slb.aw.lightning_jump.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 62:
            b.set("current_animation", 12);
            break;
         case 63:
            fx_aw_lightning_jump_off_leaf_63_effects_0(b);
            break;
         case 64:
            fx_aw_lightning_jump_off_leaf_64_effects_0(b);
            break;
         case 65:
            fx_aw_lightning_jump_off_leaf_65_effects_0(b);
            break;
         case 66:
            fx_aw_lightning_jump_off_leaf_66_effects_0(b);
            break;
         case 67:
            fx_aw_lightning_jump_off_leaf_67_effects_0(b);
            break;
         case 68:
            fx_aw_lightning_jump_off_leaf_68_effects_0(b);
            break;
         case 69:
            fx_aw_lightning_jump_off_leaf_69_effects_0(b);
            break;
         case 70:
            fx_aw_lightning_jump_off_leaf_70_effects_0(b);
            break;
         case 71:
            fx_aw_lightning_jump_off_leaf_71_effects_0(b);
            break;
         case 72:
            fx_aw_lightning_jump_off_leaf_72_effects_0(b);
            break;
         case 73:
            fx_aw_lightning_jump_off_leaf_73_effects_0(b);
            break;
         case 83:
            b.fn("te/aw/combo_meter_check");
      }

   }

   private static void c_aw_lightning_jump_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_backwards");
         default:
      }
   }

   private static void c_aw_lightning_jump_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("aw_recovery_to_walking");
         default:
      }
   }

   private static void c_aw_lightning_jump_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_lightning_jump_teleport_in_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 3:
         case 4:
         case 6:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 17:
         case 19:
         case 27:
         case 28:
         case 29:
         case 30:
         default:
            break;
         case 5:
            fx_aw_lightning_jump_teleport_in_leaf_5_effects_0(b);
            break;
         case 7:
            b.sound("slb.aw.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_aw_lightning_jump_teleport_in_leaf_16_effects_0(b);
            break;
         case 18:
            fx_aw_lightning_jump_teleport_in_leaf_18_effects_0(b);
            break;
         case 20:
            fx_aw_lightning_jump_teleport_in_leaf_20_effects_0(b);
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 24:
            fx_aw_lightning_jump_teleport_in_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 26:
            fx_aw_lightning_jump_teleport_in_leaf_26_effects_0(b);
            break;
         case 31:
            fx_aw_lightning_jump_teleport_in_leaf_31_effects_0(b);
      }

   }

   private static void c_aw_lightning_jump_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 7:
            b.sound("slb.aw.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
         case 8:
         case 9:
         case 10:
         case 11:
         case 13:
         case 14:
         case 16:
         case 17:
         case 19:
         case 28:
         case 29:
         case 30:
         default:
            break;
         case 12:
            fx_aw_lightning_jump_teleport_out_leaf_12_effects_0(b);
            break;
         case 15:
            b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_aw_lightning_jump_teleport_out_leaf_18_effects_0(b);
            break;
         case 20:
            fx_aw_lightning_jump_teleport_out_leaf_20_effects_0(b);
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 22:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 24:
            fx_aw_lightning_jump_teleport_out_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 26:
            fx_aw_lightning_jump_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_lightning_jump_teleport_out_leaf_27_effects_0(b);
            break;
         case 31:
            fx_aw_lightning_jump_teleport_out_leaf_31_effects_0(b);
      }

   }

   private static void c_aw_lightning_jump_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_lightning_jump_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_running");
         default:
      }
   }

   private static void c_aw_nameless2(CinderScript b, int tick) {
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
            fx_aw_nameless2_leaf_36_effects_0(b);
      }

   }

   private static void c_aw_nameless_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_nameless_off_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_nameless_off_leaf_1_effects_0(b);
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
            fx_aw_nameless_off_leaf_13_effects_0(b);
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
            fx_aw_nameless_off_leaf_20_effects_0(b);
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
            fx_aw_nameless_off_leaf_25_effects_0(b);
            break;
         case 26:
            fx_aw_nameless_off_leaf_26_effects_0(b);
            break;
         case 27:
            fx_aw_nameless_off_leaf_27_effects_0(b);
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
            fx_aw_nameless_off_leaf_30_effects_0(b);
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.209D);
            }
            break;
         case 32:
            fx_aw_nameless_off_leaf_32_effects_0(b);
            break;
         case 36:
            fx_aw_nameless_off_leaf_36_effects_0(b);
      }

   }

   private static void c_aw_nameless_old_tp_commands(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_nameless_old_tp_commands_leaf_1_effects_0(b);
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
            fx_aw_nameless_old_tp_commands_leaf_26_effects_0(b);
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
            fx_aw_nameless_old_tp_commands_leaf_36_effects_0(b);
      }

   }

   private static void c_aw_nameless_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            fx_aw_nameless_recovery_leaf_20_effects_0(b);
         default:
      }
   }

   private static void c_aw_nameless_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            fx_aw_nameless_recovery_to_walking_leaf_20_effects_0(b);
         default:
      }
   }

   private static void c_aw_nameless_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_nameless_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_nameless_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_nameless_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_nameless_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_nameless_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_nameless_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_nameless_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_running");
         default:
      }
   }

   private static void c_aw_og_abyss_watchers(CinderScript b, int tick) {
      switch (tick) {
         case 45:
            b.play("abyss_watcher_to_running");
         default:
      }
   }

   private static void c_aw_og_gael_jump(CinderScript b, int tick) {
      switch (tick) {
         case 77:
            b.play("running_long_sword");
         default:
      }
   }

   private static void c_aw_phase_change(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_aw_phase_change_leaf_0_effects_0(b);
            break;
         case 30:
            b.sound("slb.aw.phase_change.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            b.sound("slb.aw.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 56:
            b.variant("lightning");
            break;
         case 62:
            b.set("movement_mode", 4);
            break;
         case 77:
            b.sound("slb.aw.phase_change.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 104:
            b.sound("slb.aw.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 131:
            b.sound("slb.aw.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 202:
            b.variant("lightning_sword");
            fx_aw_phase_change_leaf_202_effects_0(b);
            break;
         case 223:
            b.sound("slb.aw.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 255:
            b.sound("slb.aw.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 284:
            fx_aw_phase_change_leaf_284_effects_0(b);
            break;
         case 285:
            fx_aw_phase_change_leaf_285_effects_0(b);
            break;
         case 292:
            b.sound("slb.aw.lightning_jump.3", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 330:
            b.sound("slb.aw.lightning_jump.4", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 331:
            fx_aw_phase_change_leaf_331_effects_0(b);
            break;
         case 332:
            fx_aw_phase_change_leaf_332_effects_0(b);
            break;
         case 333:
            fx_aw_phase_change_leaf_333_effects_0(b);
            break;
         case 334:
            fx_aw_phase_change_leaf_334_effects_0(b);
            break;
         case 335:
            fx_aw_phase_change_leaf_335_effects_0(b);
            break;
         case 336:
            fx_aw_phase_change_leaf_336_effects_0(b);
            break;
         case 337:
            fx_aw_phase_change_leaf_337_effects_0(b);
            break;
         case 338:
            fx_aw_phase_change_leaf_338_effects_0(b);
            break;
         case 339:
            fx_aw_phase_change_leaf_339_effects_0(b);
            break;
         case 340:
            fx_aw_phase_change_leaf_340_effects_0(b);
            break;
         case 341:
            fx_aw_phase_change_leaf_341_effects_0(b);
            break;
         case 351:
            fx_aw_phase_change_leaf_351_effects_0(b);
      }

   }

   private static void c_aw_phase_change2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_aw_phase_change2_leaf_0_effects_0(b);
            break;
         case 56:
            b.variant("lightning");
            break;
         case 202:
            b.variant("lightning_sword");
            break;
         case 285:
            fx_aw_phase_change2_leaf_285_effects_0(b);
            break;
         case 331:
            fx_aw_phase_change2_leaf_331_effects_0(b);
            break;
         case 332:
            fx_aw_phase_change2_leaf_332_effects_0(b);
            break;
         case 333:
            fx_aw_phase_change2_leaf_333_effects_0(b);
            break;
         case 334:
            fx_aw_phase_change2_leaf_334_effects_0(b);
            break;
         case 335:
            fx_aw_phase_change2_leaf_335_effects_0(b);
            break;
         case 336:
            fx_aw_phase_change2_leaf_336_effects_0(b);
            break;
         case 337:
            fx_aw_phase_change2_leaf_337_effects_0(b);
            break;
         case 338:
            fx_aw_phase_change2_leaf_338_effects_0(b);
            break;
         case 339:
            fx_aw_phase_change2_leaf_339_effects_0(b);
            break;
         case 340:
            fx_aw_phase_change2_leaf_340_effects_0(b);
            break;
         case 341:
            fx_aw_phase_change2_leaf_341_effects_0(b);
            break;
         case 351:
            b.fn("te/aw/attack_decider/lightning_jump");
      }

   }

   private static void c_aw_recovery_to_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_recovery_to_backwards_leaf_0_effects_0(b);
            break;
         case 5:
            fx_aw_recovery_to_backwards_leaf_5_effects_0(b);
      }

   }

   private static void c_aw_recovery_to_idle(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_recovery_to_idle_leaf_0_effects_0(b);
            break;
         case 5:
            fx_aw_recovery_to_idle_leaf_5_effects_0(b);
      }

   }

   private static void c_aw_recovery_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_recovery_to_running_leaf_0_effects_0(b);
            break;
         case 5:
            b.play("aw_running");
      }

   }

   private static void c_aw_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_recovery_to_walking_leaf_0_effects_0(b);
            break;
         case 5:
            fx_aw_recovery_to_walking_leaf_5_effects_0(b);
      }

   }

   private static void c_aw_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_running_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 4:
         case 5:
         case 7:
         case 8:
         case 11:
         default:
            break;
         case 3:
            fx_aw_running_leaf_3_effects_0(b);
            break;
         case 6:
            fx_aw_running_leaf_6_effects_0(b);
            break;
         case 9:
            fx_aw_running_leaf_9_effects_0(b);
            break;
         case 10:
            b.cue("aw_running@10");
            break;
         case 12:
            fx_aw_running_leaf_12_effects_0(b);
      }

   }

   private static void c_aw_running_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 4:
            b.play("aw_abyss");
         default:
      }
   }

   private static void c_aw_running_to_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_aw_running_to_backwards_leaf_1_effects_0(b);
            break;
         case 10:
            b.play("aw_backwards");
      }

   }

   private static void c_aw_running_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("aw_gael");
         default:
      }
   }

   private static void c_aw_running_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_heavy");
         default:
      }
   }

   private static void c_aw_running_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 4:
            b.play("aw_jump_back");
         default:
      }
   }

   private static void c_aw_running_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_light");
         default:
      }
   }

   private static void c_aw_running_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_jump");
         default:
      }
   }

   private static void c_aw_running_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_lightning_smash");
         default:
      }
   }

   private static void c_aw_running_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("aw_nameless");
         default:
      }
   }

   private static void c_aw_running_to_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 10:
            b.play("aw_thrust");
         default:
      }
   }

   private static void c_aw_spawning(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("fade_away_3");
            break;
         case 6:
            b.variant("fade_away_2");
            break;
         case 12:
            b.variant("fade_away_1");
            break;
         case 18:
            b.variant("default");
            break;
         case 80:
            fx_aw_spawning_leaf_80_effects_0(b);
      }

   }

   private static void c_aw_spawning2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("fire_sword");
            break;
         case 80:
            fx_aw_spawning2_leaf_80_effects_0(b);
      }

   }

   private static void c_aw_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_thrust_leaf_0_effects_0(b);
         case 1:
         case 9:
         case 10:
         case 11:
         case 12:
         default:
            break;
         case 2:
            fx_aw_thrust_leaf_2_effects_0(b);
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
            fx_aw_thrust_leaf_6_effects_0(b);
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 8:
            fx_aw_thrust_leaf_8_effects_0(b);
            break;
         case 13:
            fx_aw_thrust_leaf_13_effects_0(b);
      }

   }

   private static void c_aw_thrust2(CinderScript b, int tick) {
      switch (tick) {
         case 13:
            fx_aw_thrust2_leaf_13_effects_0(b);
         default:
      }
   }

   private static void c_aw_thrust3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_thrust3_leaf_0_effects_0(b);
         case 1:
         case 9:
         case 10:
         case 11:
         case 12:
         default:
            break;
         case 2:
            fx_aw_thrust3_leaf_2_effects_0(b);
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
            fx_aw_thrust3_leaf_6_effects_0(b);
            break;
         case 7:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 8:
            fx_aw_thrust3_leaf_8_effects_0(b);
            break;
         case 13:
            fx_aw_thrust3_leaf_13_effects_0(b);
      }

   }

   private static void c_aw_walking(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_aw_walking_leaf_0_effects_0(b);
            break;
         case 1:
            fx_aw_walking_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         case 16:
         case 17:
         case 18:
         case 20:
         case 21:
         case 22:
         case 23:
         case 25:
         case 26:
         case 27:
         case 28:
         case 30:
         case 31:
         case 32:
         case 34:
         default:
            break;
         case 7:
            fx_aw_walking_leaf_7_effects_0(b);
            break;
         case 11:
            fx_aw_walking_leaf_11_effects_0(b);
            break;
         case 15:
            fx_aw_walking_leaf_15_effects_0(b);
            break;
         case 19:
            fx_aw_walking_leaf_19_effects_0(b);
            break;
         case 24:
            fx_aw_walking_leaf_24_effects_0(b);
            break;
         case 29:
            fx_aw_walking_leaf_29_effects_0(b);
            break;
         case 33:
            fx_aw_walking_leaf_33_effects_0(b);
            break;
         case 35:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.fn("te/boss_reset");
            }
      }

   }

   private static void c_backwards(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_backwards_leaf_0_effects_0(b);
            break;
         case 1:
            fx_backwards_leaf_1_effects_0(b);
         case 2:
         case 4:
         case 5:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 15:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         default:
            break;
         case 3:
            if (!b.in("boss_phase_change", 1, 1) && b.in("movement_active", 0, 0)) {
               b.fn("te/soc/after_attack_close_range");
            }
            break;
         case 6:
            fx_backwards_leaf_6_effects_0(b);
            break;
         case 7:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_backwards_leaf_16_effects_0(b);
            break;
         case 17:
            b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 24:
            fx_backwards_leaf_24_effects_0(b);
            break;
         case 25:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 34:
            fx_backwards_leaf_34_effects_0(b);
            break;
         case 35:
            fx_backwards_leaf_35_effects_0(b);
            break;
         case 36:
            fx_backwards_leaf_36_effects_0(b);
      }

   }

   private static void c_backwards_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("teleport_circle_no_sword_effect");
            fx_backwards_teleport_out_leaf_0_effects_0(b);
            break;
         case 1:
            fx_backwards_teleport_out_leaf_1_effects_0(b);
            break;
         case 2:
            if (!b.in("boss_phase_change", 1, 1) && b.in("movement_active", 0, 0)) {
               b.fn("te/soc/after_attack_close_range");
            }
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 13:
         case 14:
         case 16:
         default:
            break;
         case 7:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            b.variant("teleport_no_sword_effect");
            break;
         case 17:
            b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
         case 1:
            fx_backwards_to_idle_leaf_1_effects_0(b);
            break;
         case 36:
            fx_backwards_to_idle_leaf_36_effects_0(b);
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
            fx_backwards_to_lightning_jump_leaf_5_effects_0(b);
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
            b.at(-1.0D, 2.0D, 1.0D, () -> b.effectRigAtTarget("slb_te_lightning_spear"));
            break;
         case 25:
            b.variant("lightning_sword");
            break;
         case 35:
            fx_backwards_to_lightning_throw_leaf_35_effects_0(b);
      }

   }

   private static void c_backwards_to_malkor_fire_cracks(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_backwards_to_malkor_fire_cracks_leaf_0_effects_0(b);
            break;
         case 13:
            fx_backwards_to_malkor_fire_cracks_leaf_13_effects_0(b);
            break;
         case 28:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 33:
            fx_backwards_to_malkor_fire_cracks_leaf_33_effects_0(b);
            break;
         case 55:
            fx_backwards_to_malkor_fire_cracks_leaf_55_effects_0(b);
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
            b.variant("default");
            fx_death_leaf_0_effects_0(b);
            break;
         case 2:
            b.set("movement_mode", 0);
            break;
         case 9:
            b.sound("slb.soc.death.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.variant("default");
            break;
         case 52:
            fx_death_leaf_52_effects_0(b);
            break;
         case 80:
            fx_death_leaf_80_effects_0(b);
            break;
         case 85:
            fx_death_leaf_85_effects_0(b);
            break;
         case 145:
            fx_death_leaf_145_effects_0(b);
      }

   }

   private static void c_death2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_death2_leaf_0_effects_0(b);
            break;
         case 9:
            b.sound("slb.soc.death.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.variant("default");
            break;
         case 52:
            b.sound("slb.soc.death.3", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 120:
            b.sound("slb.soc.death.4", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
            fx_gael_leaf_0_effects_0(b);
            break;
         case 1:
            fx_gael_leaf_1_effects_0(b);
            break;
         case 2:
            fx_gael_leaf_2_effects_0(b);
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
         case 16:
         default:
            break;
         case 15:
            fx_gael_leaf_15_effects_0(b);
            break;
         case 17:
            b.set("current_animation", 12);
            break;
         case 18:
            fx_gael_leaf_18_effects_0(b);
            break;
         case 19:
            fx_gael_leaf_19_effects_0(b);
            break;
         case 20:
            fx_gael_leaf_20_effects_0(b);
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
      }

   }

   private static void c_gael_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_gael_off_leaf_0_effects_0(b);
            break;
         case 1:
            fx_gael_off_leaf_1_effects_0(b);
            break;
         case 2:
            fx_gael_off_leaf_2_effects_0(b);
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
         case 26:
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
            b.sound("slb.soc.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            fx_gael_off_leaf_21_effects_0(b);
            break;
         case 22:
            fx_gael_off_leaf_22_effects_0(b);
            break;
         case 23:
            fx_gael_off_leaf_23_effects_0(b);
            break;
         case 24:
            fx_gael_off_leaf_24_effects_0(b);
            break;
         case 25:
            fx_gael_off_leaf_25_effects_0(b);
            break;
         case 27:
            fx_gael_off_leaf_27_effects_0(b);
            break;
         case 28:
            fx_gael_off_leaf_28_effects_0(b);
            break;
         case 29:
            fx_gael_off_leaf_29_effects_0(b);
            break;
         case 30:
            fx_gael_off_leaf_30_effects_0(b);
            break;
         case 31:
            fx_gael_off_leaf_31_effects_0(b);
            break;
         case 50:
            fx_gael_off_leaf_50_effects_0(b);
            break;
         case 66:
            fx_gael_off_leaf_66_effects_0(b);
      }

   }

   private static void c_gael_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_gael_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_gael_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_gael_teleport_in_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 4:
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
         case 50:
         case 51:
         case 52:
         case 53:
         case 54:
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
         default:
            break;
         case 3:
            b.variant("default");
            break;
         case 5:
            fx_gael_teleport_in_leaf_5_effects_0(b);
            break;
         case 16:
            fx_gael_teleport_in_leaf_16_effects_0(b);
            break;
         case 18:
            b.sound("slb.soc.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            fx_gael_teleport_in_leaf_21_effects_0(b);
            break;
         case 22:
            fx_gael_teleport_in_leaf_22_effects_0(b);
            break;
         case 23:
            fx_gael_teleport_in_leaf_23_effects_0(b);
            break;
         case 24:
            fx_gael_teleport_in_leaf_24_effects_0(b);
            break;
         case 25:
            fx_gael_teleport_in_leaf_25_effects_0(b);
            break;
         case 26:
            fx_gael_teleport_in_leaf_26_effects_0(b);
            break;
         case 27:
            fx_gael_teleport_in_leaf_27_effects_0(b);
            break;
         case 28:
            fx_gael_teleport_in_leaf_28_effects_0(b);
            break;
         case 29:
            fx_gael_teleport_in_leaf_29_effects_0(b);
            break;
         case 30:
            fx_gael_teleport_in_leaf_30_effects_0(b);
            break;
         case 31:
            fx_gael_teleport_in_leaf_31_effects_0(b);
            break;
         case 55:
            fx_gael_teleport_in_leaf_55_effects_0(b);
            break;
         case 71:
            fx_gael_teleport_in_leaf_71_effects_0(b);
      }

   }

   private static void c_gael_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 1:
            fx_gael_teleport_out_leaf_1_effects_0(b);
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
         case 63:
         case 64:
         case 65:
         default:
            break;
         case 18:
            b.sound("slb.soc.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            fx_gael_teleport_out_leaf_21_effects_0(b);
            break;
         case 22:
            fx_gael_teleport_out_leaf_22_effects_0(b);
            break;
         case 23:
            fx_gael_teleport_out_leaf_23_effects_0(b);
            break;
         case 24:
            fx_gael_teleport_out_leaf_24_effects_0(b);
            break;
         case 25:
            fx_gael_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_gael_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            fx_gael_teleport_out_leaf_27_effects_0(b);
            break;
         case 28:
            fx_gael_teleport_out_leaf_28_effects_0(b);
            break;
         case 29:
            fx_gael_teleport_out_leaf_29_effects_0(b);
            break;
         case 30:
            fx_gael_teleport_out_leaf_30_effects_0(b);
            break;
         case 31:
            fx_gael_teleport_out_leaf_31_effects_0(b);
            break;
         case 47:
            fx_gael_teleport_out_leaf_47_effects_0(b);
            break;
         case 50:
            fx_gael_teleport_out_leaf_50_effects_0(b);
            break;
         case 62:
            fx_gael_teleport_out_leaf_62_effects_0(b);
            break;
         case 66:
            fx_gael_teleport_out_leaf_66_effects_0(b);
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
            fx_gael_to_lightning_jump_leaf_5_effects_0(b);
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
            b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 11:
            fx_gael_to_running_leaf_11_effects_0(b);
      }

   }

   private static void c_gigant_lightning_bolt(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            b.set("timeskip_timer", 200);
            break;
         case 55:
            fx_gigant_lightning_bolt_leaf_55_effects_0(b);
            break;
         case 80:
            b.variant("invisible");
            fx_gigant_lightning_bolt_leaf_80_effects_0(b);
            break;
         case 81:
            fx_gigant_lightning_bolt_leaf_81_effects_0(b);
            break;
         case 82:
            fx_gigant_lightning_bolt_leaf_82_effects_0(b);
            break;
         case 84:
            fx_gigant_lightning_bolt_leaf_84_effects_0(b);
            break;
         case 120:
            b.fn("te/timeskip");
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
            b.sound("slb.soc.lightning_jump.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 243:
            fx_gigant_lightning_bolt2_leaf_243_effects_0(b);
            break;
         case 247:
            b.variant("lightning_sword");
            break;
         case 287:
            fx_gigant_lightning_bolt2_leaf_287_effects_0(b);
      }

   }

   private static void c_gigant_lightning_bolt_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_gigant_lightning_bolt_off_leaf_0_effects_0(b);
            break;
         case 10:
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 43:
            fx_gigant_lightning_bolt_off_leaf_43_effects_0(b);
            break;
         case 80:
            b.sound("slb.soc.lightning_charge.1", "hostile", 200.0D, 50.0D, 10.0F, 1.0F);
            break;
         case 135:
            fx_gigant_lightning_bolt_off_leaf_135_effects_0(b);
            break;
         case 137:
            b.variant("gigant_lightning_bolt");
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 5.0F, 1.0F);
            break;
         case 140:
            fx_gigant_lightning_bolt_off_leaf_140_effects_0(b);
            break;
         case 180:
            fx_gigant_lightning_bolt_off_leaf_180_effects_0(b);
            break;
         case 218:
            b.sound("slb.lothran.followup_light_wave", "hostile", 200.0D, 0.0D, 7.0F, 0.75F);
            break;
         case 237:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 240:
            b.set("movement_mode", 2);
            break;
         case 243:
            fx_gigant_lightning_bolt_off_leaf_243_effects_0(b);
            break;
         case 245:
            b.fn("te/special_attack_light_wave");
            break;
         case 247:
            b.variant("lightning_sword");
            break;
         case 287:
            fx_gigant_lightning_bolt_off_leaf_287_effects_0(b);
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
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 19:
            b.fn("te/soc/damage/heavy");
            break;
         case 25:
            fx_heavy_leaf_25_effects_0(b);
            break;
         case 33:
            fx_heavy_leaf_33_effects_0(b);
            break;
         case 34:
            fx_heavy_leaf_34_effects_0(b);
            break;
         case 39:
            fx_heavy_leaf_39_effects_0(b);
            break;
         case 40:
            fx_heavy_leaf_40_effects_0(b);
            break;
         case 41:
            fx_heavy_leaf_41_effects_0(b);
      }

   }

   private static void c_heavy_alternative(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_heavy_alternative_leaf_1_effects_0(b);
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
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_heavy_alternative_leaf_18_effects_0(b);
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
            fx_heavy_alternative_leaf_28_effects_0(b);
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
            fx_heavy_alternative_leaf_31_effects_0(b);
            break;
         case 32:
            fx_heavy_alternative_leaf_32_effects_0(b);
      }

   }

   private static void c_heavy_backflip2(CinderScript b, int tick) {
      switch (tick) {
         case 18:
            b.fn("te/soc/damage/heavy");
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

   private static void c_heavy_backflip_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_heavy_backflip_teleport_out_leaf_1_effects_0(b);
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
            fx_heavy_backflip_teleport_out_leaf_13_effects_0(b);
            break;
         case 18:
            fx_heavy_backflip_teleport_out_leaf_18_effects_0(b);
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
            fx_heavy_backflip_teleport_out_leaf_28_effects_0(b);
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
            fx_heavy_backflip_teleport_out_leaf_31_effects_0(b);
            break;
         case 32:
            fx_heavy_backflip_teleport_out_leaf_32_effects_0(b);
      }

   }

   private static void c_heavy_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_heavy_off_leaf_0_effects_0(b);
            break;
         case 1:
            fx_heavy_off_leaf_1_effects_0(b);
            break;
         case 13:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            b.fn("te/soc/damage/heavy");
            break;
         case 30:
            if (!b.in("current_animation", 4, 4)) {
               b.fn("te/soc/combo_meter_check");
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

   private static void c_heavy_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_heavy_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_heavy_teleport_in_leaf_0_effects_0(b);
            break;
         case 5:
            fx_heavy_teleport_in_leaf_5_effects_0(b);
            break;
         case 13:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            fx_heavy_teleport_in_leaf_16_effects_0(b);
            break;
         case 18:
            b.fn("te/soc/damage/heavy");
            break;
         case 30:
            if (!b.in("current_animation", 4, 4)) {
               b.fn("te/soc/combo_meter_check");
            }
      }

   }

   private static void c_heavy_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            fx_heavy_teleport_out_leaf_1_effects_0(b);
            break;
         case 11:
            fx_heavy_teleport_out_leaf_11_effects_0(b);
            break;
         case 13:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            b.fn("te/soc/damage/heavy");
            break;
         case 26:
            fx_heavy_teleport_out_leaf_26_effects_0(b);
            break;
         case 30:
            b.fn("te/teleport");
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
            fx_heavy_to_lightning_jump_leaf_5_effects_0(b);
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
         case 0:
            b.variant("default");
            break;
         case 20:
            if (b.any(Sel.players().dist(0.0D, 15.0D).gm("!creative").gm("!spectator"))) {
               b.at(0.0D, 0.0D, 15.0D, () -> b.fn("te/boss_start"));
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

   private static void c_intro_cutscene(CinderScript b, int tick) {
      switch (tick) {
         case 1:
            b.pauseClip("idle");
            break;
         case 40:
            fx_intro_cutscene_leaf_40_effects_0(b);
            break;
         case 80:
            b.variant("default");
            fx_intro_cutscene_leaf_80_effects_0(b);
            break;
         case 91:
            fx_intro_cutscene_leaf_91_effects_0(b);
            break;
         case 99:
            fx_intro_cutscene_leaf_99_effects_0(b);
            break;
         case 109:
            fx_intro_cutscene_leaf_109_effects_0(b);
            break;
         case 116:
            fx_intro_cutscene_leaf_116_effects_0(b);
            break;
         case 127:
            fx_intro_cutscene_leaf_127_effects_0(b);
            break;
         case 135:
            fx_intro_cutscene_leaf_135_effects_0(b);
            break;
         case 145:
            fx_intro_cutscene_leaf_145_effects_0(b);
            break;
         case 152:
            fx_intro_cutscene_leaf_152_effects_0(b);
            break;
         case 163:
            fx_intro_cutscene_leaf_163_effects_0(b);
            break;
         case 171:
            fx_intro_cutscene_leaf_171_effects_0(b);
            break;
         case 181:
            fx_intro_cutscene_leaf_181_effects_0(b);
            break;
         case 188:
            fx_intro_cutscene_leaf_188_effects_0(b);
            break;
         case 199:
            fx_intro_cutscene_leaf_199_effects_0(b);
            break;
         case 207:
            fx_intro_cutscene_leaf_207_effects_0(b);
            break;
         case 217:
            fx_intro_cutscene_leaf_217_effects_0(b);
            break;
         case 224:
            fx_intro_cutscene_leaf_224_effects_0(b);
            break;
         case 235:
            fx_intro_cutscene_leaf_235_effects_0(b);
            break;
         case 243:
            fx_intro_cutscene_leaf_243_effects_0(b);
            break;
         case 253:
            fx_intro_cutscene_leaf_253_effects_0(b);
            break;
         case 260:
            fx_intro_cutscene_leaf_260_effects_0(b);
            break;
         case 271:
            fx_intro_cutscene_leaf_271_effects_0(b);
            break;
         case 279:
            fx_intro_cutscene_leaf_279_effects_0(b);
            break;
         case 289:
            fx_intro_cutscene_leaf_289_effects_0(b);
            break;
         case 297:
            fx_intro_cutscene_leaf_297_effects_0(b);
            break;
         case 307:
            fx_intro_cutscene_leaf_307_effects_0(b);
            break;
         case 315:
            fx_intro_cutscene_leaf_315_effects_0(b);
            break;
         case 325:
            fx_intro_cutscene_leaf_325_effects_0(b);
            break;
         case 332:
            fx_intro_cutscene_leaf_332_effects_0(b);
            break;
         case 343:
            fx_intro_cutscene_leaf_343_effects_0(b);
            break;
         case 351:
            fx_intro_cutscene_leaf_351_effects_0(b);
            break;
         case 361:
            fx_intro_cutscene_leaf_361_effects_0(b);
            break;
         case 368:
            fx_intro_cutscene_leaf_368_effects_0(b);
            break;
         case 379:
            fx_intro_cutscene_leaf_379_effects_0(b);
            break;
         case 387:
            fx_intro_cutscene_leaf_387_effects_0(b);
            break;
         case 397:
            fx_intro_cutscene_leaf_397_effects_0(b);
            break;
         case 404:
            fx_intro_cutscene_leaf_404_effects_0(b);
            break;
         case 415:
            fx_intro_cutscene_leaf_415_effects_0(b);
            break;
         case 423:
            fx_intro_cutscene_leaf_423_effects_0(b);
            break;
         case 433:
            fx_intro_cutscene_leaf_433_effects_0(b);
            break;
         case 440:
            fx_intro_cutscene_leaf_440_effects_0(b);
      }

   }

   private static void c_intro_cutscene_old(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 11:
            fx_intro_cutscene_old_leaf_11_effects_0(b);
            break;
         case 19:
            fx_intro_cutscene_old_leaf_19_effects_0(b);
            break;
         case 29:
            fx_intro_cutscene_old_leaf_29_effects_0(b);
            break;
         case 36:
            fx_intro_cutscene_old_leaf_36_effects_0(b);
            break;
         case 47:
            fx_intro_cutscene_old_leaf_47_effects_0(b);
            break;
         case 55:
            fx_intro_cutscene_old_leaf_55_effects_0(b);
            break;
         case 65:
            fx_intro_cutscene_old_leaf_65_effects_0(b);
            break;
         case 72:
            fx_intro_cutscene_old_leaf_72_effects_0(b);
            break;
         case 83:
            fx_intro_cutscene_old_leaf_83_effects_0(b);
            break;
         case 91:
            fx_intro_cutscene_old_leaf_91_effects_0(b);
            break;
         case 101:
            fx_intro_cutscene_old_leaf_101_effects_0(b);
            break;
         case 119:
            fx_intro_cutscene_old_leaf_119_effects_0(b);
            break;
         case 127:
            fx_intro_cutscene_old_leaf_127_effects_0(b);
            break;
         case 137:
            fx_intro_cutscene_old_leaf_137_effects_0(b);
            break;
         case 144:
            fx_intro_cutscene_old_leaf_144_effects_0(b);
            break;
         case 155:
            fx_intro_cutscene_old_leaf_155_effects_0(b);
            break;
         case 163:
            fx_intro_cutscene_old_leaf_163_effects_0(b);
            break;
         case 173:
            fx_intro_cutscene_old_leaf_173_effects_0(b);
            break;
         case 180:
            fx_intro_cutscene_old_leaf_180_effects_0(b);
            break;
         case 191:
            fx_intro_cutscene_old_leaf_191_effects_0(b);
            break;
         case 199:
            fx_intro_cutscene_old_leaf_199_effects_0(b);
            break;
         case 209:
            fx_intro_cutscene_old_leaf_209_effects_0(b);
            break;
         case 220:
            fx_intro_cutscene_old_leaf_220_effects_0(b);
            break;
         case 227:
            fx_intro_cutscene_old_leaf_227_effects_0(b);
            break;
         case 235:
            fx_intro_cutscene_old_leaf_235_effects_0(b);
            break;
         case 245:
            fx_intro_cutscene_old_leaf_245_effects_0(b);
            break;
         case 252:
            fx_intro_cutscene_old_leaf_252_effects_0(b);
            break;
         case 263:
            fx_intro_cutscene_old_leaf_263_effects_0(b);
            break;
         case 271:
            fx_intro_cutscene_old_leaf_271_effects_0(b);
            break;
         case 281:
            fx_intro_cutscene_old_leaf_281_effects_0(b);
            break;
         case 288:
            fx_intro_cutscene_old_leaf_288_effects_0(b);
            break;
         case 299:
            fx_intro_cutscene_old_leaf_299_effects_0(b);
            break;
         case 307:
            fx_intro_cutscene_old_leaf_307_effects_0(b);
            break;
         case 317:
            fx_intro_cutscene_old_leaf_317_effects_0(b);
            break;
         case 335:
            fx_intro_cutscene_old_leaf_335_effects_0(b);
            break;
         case 343:
            fx_intro_cutscene_old_leaf_343_effects_0(b);
            break;
         case 353:
            fx_intro_cutscene_old_leaf_353_effects_0(b);
            break;
         case 360:
            fx_intro_cutscene_old_leaf_360_effects_0(b);
            break;
         case 371:
            fx_intro_cutscene_old_leaf_371_effects_0(b);
            break;
         case 379:
            fx_intro_cutscene_old_leaf_379_effects_0(b);
            break;
         case 389:
            fx_intro_cutscene_old_leaf_389_effects_0(b);
            break;
         case 396:
            fx_intro_cutscene_old_leaf_396_effects_0(b);
            break;
         case 407:
            fx_intro_cutscene_old_leaf_407_effects_0(b);
            break;
         case 415:
            fx_intro_cutscene_old_leaf_415_effects_0(b);
            break;
         case 425:
            fx_intro_cutscene_old_leaf_425_effects_0(b);
            break;
         case 432:
            fx_intro_cutscene_old_leaf_432_effects_0(b);
      }

   }

   private static void c_intro_cutscene_old2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_intro_cutscene_old2_leaf_0_effects_0(b);
            break;
         case 11:
            fx_intro_cutscene_old2_leaf_11_effects_0(b);
            break;
         case 19:
            fx_intro_cutscene_old2_leaf_19_effects_0(b);
            break;
         case 29:
            fx_intro_cutscene_old2_leaf_29_effects_0(b);
            break;
         case 36:
            fx_intro_cutscene_old2_leaf_36_effects_0(b);
            break;
         case 47:
            fx_intro_cutscene_old2_leaf_47_effects_0(b);
            break;
         case 55:
            fx_intro_cutscene_old2_leaf_55_effects_0(b);
            break;
         case 65:
            fx_intro_cutscene_old2_leaf_65_effects_0(b);
            break;
         case 72:
            fx_intro_cutscene_old2_leaf_72_effects_0(b);
            break;
         case 83:
            fx_intro_cutscene_old2_leaf_83_effects_0(b);
            break;
         case 91:
            fx_intro_cutscene_old2_leaf_91_effects_0(b);
            break;
         case 101:
            fx_intro_cutscene_old2_leaf_101_effects_0(b);
            break;
         case 108:
            fx_intro_cutscene_old2_leaf_108_effects_0(b);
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
            b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 3:
            b.play("jump_back");
      }

   }

   private static void c_jump_back_to_back_kamehameha(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.soc.jump_back", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
            fx_jump_back_to_lightning_jump_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_jump_back_to_malkor_fire_cracks_combo(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            b.set("movement_mode", 2);
            break;
         case 14:
            fx_jump_back_to_malkor_fire_cracks_combo_leaf_14_effects_0(b);
            break;
         case 29:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 34:
            fx_jump_back_to_malkor_fire_cracks_combo_leaf_34_effects_0(b);
            break;
         case 46:
            fx_jump_back_to_malkor_fire_cracks_combo_leaf_46_effects_0(b);
      }

   }

   private static void c_jump_back_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_jump_back_to_running_sideways_part1(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 1:
            fx_jump_back_to_running_sideways_part1_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 10:
         case 11:
         case 13:
         case 14:
         case 16:
         case 17:
         case 19:
         case 20:
         case 22:
         case 23:
         case 25:
         case 26:
         case 28:
         default:
            break;
         case 9:
            fx_jump_back_to_running_sideways_part1_leaf_9_effects_0(b);
            break;
         case 12:
            fx_jump_back_to_running_sideways_part1_leaf_12_effects_0(b);
            break;
         case 15:
            fx_jump_back_to_running_sideways_part1_leaf_15_effects_0(b);
            break;
         case 18:
            fx_jump_back_to_running_sideways_part1_leaf_18_effects_0(b);
            break;
         case 21:
            fx_jump_back_to_running_sideways_part1_leaf_21_effects_0(b);
            break;
         case 24:
            fx_jump_back_to_running_sideways_part1_leaf_24_effects_0(b);
            break;
         case 27:
            fx_jump_back_to_running_sideways_part1_leaf_27_effects_0(b);
            break;
         case 29:
            b.variant("invisible");
            b.cue("jump_back_to_running_sideways_part1@29");
            break;
         case 30:
            fx_jump_back_to_running_sideways_part1_leaf_30_effects_0(b);
      }

   }

   private static void c_jump_back_to_thrust(CinderScript b, int tick) {
      switch (tick) {
         case 15:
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
            b.sound("slb.soc.kamehameha.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 43:
            b.set("movement_mode", 6);
            break;
         case 71:
            b.sound("slb.soc.orb.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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

   private static void c_kamehameha_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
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
            fx_light_leaf_0_effects_0(b);
            break;
         case 1:
            fx_light_leaf_1_effects_0(b);
            break;
         case 7:
            fx_light_leaf_7_effects_0(b);
            break;
         case 8:
            fx_light_leaf_8_effects_0(b);
            break;
         case 22:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 27:
            b.fn("te/soc/damage/heavy");
            break;
         case 37:
            fx_light_leaf_37_effects_0(b);
            break;
         case 38:
            fx_light_leaf_38_effects_0(b);
            break;
         case 39:
            fx_light_leaf_39_effects_0(b);
      }

   }

   private static void c_light_alternative(CinderScript b, int tick) {
      switch (tick) {
         case 7:
            fx_light_alternative_leaf_7_effects_0(b);
            break;
         case 8:
            fx_light_alternative_leaf_8_effects_0(b);
         case 9:
         case 10:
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
         case 24:
         case 25:
         case 26:
         case 27:
         default:
            break;
         case 11:
            fx_light_alternative_leaf_11_effects_0(b);
            break;
         case 23:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 28:
            fx_light_alternative_leaf_28_effects_0(b);
            break;
         case 29:
            b.set("movement_mode", 0);
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.042D, 0.62D, -1.176D);
            }
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.046D, 0.698D, -1.32D);
            }
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.041D, 0.611D, -1.158D);
            }
            break;
         case 33:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.036D, 0.529D, -1.018D);
            }
            break;
         case 34:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.034D, 0.416D, -0.984D);
            }
            break;
         case 35:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.068D, -0.326D, -1.951D);
            }
            break;
         case 36:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.049D, -0.768D, -1.397D);
            }
            break;
         case 37:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.043D, -0.667D, -1.226D);
            }
            break;
         case 38:
            fx_light_alternative_leaf_38_effects_0(b);
            break;
         case 39:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.013D, 0.0D, -0.954D);
            }
            break;
         case 40:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(-0.013D, 0.0D, -0.304D);
            }
            break;
         case 41:
            fx_light_alternative_leaf_41_effects_0(b);
            break;
         case 42:
            fx_light_alternative_leaf_42_effects_0(b);
      }

   }

   private static void c_light_alternative_old(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_light_alternative_old_leaf_0_effects_0(b);
            break;
         case 1:
            fx_light_alternative_old_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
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
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 41:
         case 49:
         case 50:
         case 51:
         case 52:
         default:
            break;
         case 7:
            fx_light_alternative_old_leaf_7_effects_0(b);
            break;
         case 8:
            fx_light_alternative_old_leaf_8_effects_0(b);
            break;
         case 22:
            fx_light_alternative_old_leaf_22_effects_0(b);
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.18D, 0.739D);
            }
            break;
         case 24:
            fx_light_alternative_old_leaf_24_effects_0(b);
            break;
         case 25:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.251D, 1.015D);
            }
            break;
         case 26:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.286D, 1.159D);
            }
            break;
         case 27:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.238D, 1.225D);
            }
            break;
         case 28:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.136D, 1.549D);
            }
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.318D, 1.036D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.278D, 0.909D);
            }
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.239D, 0.806D);
            }
            break;
         case 32:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.201D, 0.723D);
            }
            break;
         case 33:
            fx_light_alternative_old_leaf_33_effects_0(b);
            break;
         case 40:
            fx_light_alternative_old_leaf_40_effects_0(b);
            break;
         case 42:
            fx_light_alternative_old_leaf_42_effects_0(b);
            break;
         case 43:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, -3.4531D);
            }
            break;
         case 44:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, -2.7968D);
            }
            break;
         case 45:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, -0.515D);
            }
            break;
         case 46:
            fx_light_alternative_old_leaf_46_effects_0(b);
            break;
         case 47:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, -0.0993D);
            }
            break;
         case 48:
            fx_light_alternative_old_leaf_48_effects_0(b);
            break;
         case 53:
            fx_light_alternative_old_leaf_53_effects_0(b);
      }

   }

   private static void c_light_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_light_off_leaf_0_effects_0(b);
            break;
         case 1:
            if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
               b.pauseClip("light");
            }
            break;
         case 8:
            b.fn("te/soc/damage/light");
            break;
         case 15:
            b.fn("te/soc/combo_meter_check");
      }

   }

   private static void c_light_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_light_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_light_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 2:
            fx_light_teleport_out_leaf_2_effects_0(b);
            break;
         case 8:
            b.fn("te/soc/damage/light");
            break;
         case 11:
            fx_light_teleport_out_leaf_11_effects_0(b);
            break;
         case 15:
            b.fn("te/teleport");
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
            fx_light_to_lightning_jump_leaf_5_effects_0(b);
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
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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
            b.variant("default");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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

   private static void c_lightning_catch_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("empty_hand");
            fx_lightning_catch_teleport_out_leaf_0_effects_0(b);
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
         case 54:
         case 55:
         case 56:
         default:
            break;
         case 15:
            b.variant("lightning_spear");
            break;
         case 16:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 21:
            b.variant("lightning_spear");
            break;
         case 24:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 29:
            fx_lightning_catch_teleport_out_leaf_29_effects_0(b);
            break;
         case 32:
            fx_lightning_catch_teleport_out_leaf_32_effects_0(b);
            break;
         case 33:
            fx_lightning_catch_teleport_out_leaf_33_effects_0(b);
            break;
         case 34:
            b.variant("lightning_sword");
            fx_lightning_catch_teleport_out_leaf_34_effects_0(b);
            break;
         case 35:
            fx_lightning_catch_teleport_out_leaf_35_effects_0(b);
            break;
         case 36:
            fx_lightning_catch_teleport_out_leaf_36_effects_0(b);
            break;
         case 37:
            fx_lightning_catch_teleport_out_leaf_37_effects_0(b);
            break;
         case 38:
            fx_lightning_catch_teleport_out_leaf_38_effects_0(b);
            break;
         case 39:
            fx_lightning_catch_teleport_out_leaf_39_effects_0(b);
            break;
         case 40:
            fx_lightning_catch_teleport_out_leaf_40_effects_0(b);
            break;
         case 41:
            fx_lightning_catch_teleport_out_leaf_41_effects_0(b);
            break;
         case 53:
            fx_lightning_catch_teleport_out_leaf_53_effects_0(b);
            break;
         case 57:
            fx_lightning_catch_teleport_out_leaf_57_effects_0(b);
      }

   }

   private static void c_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            b.set("movement_mode", 2);
            break;
         case 14:
            b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_lightning_jump_leaf_18_effects_0(b);
            break;
         case 22:
            b.sound("slb.soc.lightning_jump.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 60:
            b.sound("slb.soc.lightning_jump.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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
            b.fn("te/soc/combo_meter_check");
      }

   }

   private static void c_lightning_jump2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("lightning_sword");
            break;
         case 83:
            b.fn("te/soc/combo_meter_check");
      }

   }

   private static void c_lightning_jump_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            fx_lightning_jump_recovery_leaf_20_effects_0(b);
         default:
      }
   }

   private static void c_lightning_jump_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_lightning_jump_to_abyss(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("abyss");
         default:
      }
   }

   private static void c_lightning_jump_to_gael(CinderScript b, int tick) {
      switch (tick) {
         case 3:
            b.play("gael");
         default:
      }
   }

   private static void c_lightning_jump_to_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("heavy");
         default:
      }
   }

   private static void c_lightning_jump_to_jump_back(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("jump_back");
         default:
      }
   }

   private static void c_lightning_jump_to_light(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("light");
         default:
      }
   }

   private static void c_lightning_jump_to_lightning_jump(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_lightning_jump_to_lightning_jump_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_lightning_jump_to_lightning_smash(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("lightning_smash");
         default:
      }
   }

   private static void c_lightning_jump_to_nameless(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("nameless");
         default:
      }
   }

   private static void c_lightning_jump_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.play("running");
         default:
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
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.variant("default");
            fx_lightning_smash_leaf_40_effects_0(b);
            break;
         case 81:
            b.variant("lightning_sword");
            b.fn("te/soc/combo_meter_check");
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
            b.fn("te/soc/combo_meter_check");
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
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
            b.fn("te/soc/combo_meter_check");
      }

   }

   private static void c_lightning_smash_recovery(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_backwards");
         default:
      }
   }

   private static void c_lightning_smash_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_lightning_smash_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            break;
         case 1:
            b.variant("lightning");
            break;
         case 35:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.variant("default");
            fx_lightning_smash_teleport_out_leaf_40_effects_0(b);
            break;
         case 63:
            fx_lightning_smash_teleport_out_leaf_63_effects_0(b);
            break;
         case 78:
            fx_lightning_smash_teleport_out_leaf_78_effects_0(b);
            break;
         case 82:
            b.fn("te/teleport");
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
            fx_lightning_smash_to_lightning_jump_leaf_5_effects_0(b);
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

   private static void c_malkor_fire_cracks_combo(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
            break;
         case 8:
            b.fn("te/soc/damage/light");
            break;
         case 23:
            b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 28:
            b.fn("te/soc/damage/heavy");
            break;
         case 40:
            b.fn("te/soc/combo_meter_check");
      }

   }

   private static void c_malkor_heavy_combo2_part1(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.fn("te/aw/combo_meter_check");
            break;
         case 10:
            fx_malkor_heavy_combo2_part1_leaf_10_effects_0(b);
            break;
         case 11:
            fx_malkor_heavy_combo2_part1_leaf_11_effects_0(b);
            break;
         case 22:
            fx_malkor_heavy_combo2_part1_leaf_22_effects_0(b);
            break;
         case 23:
            fx_malkor_heavy_combo2_part1_leaf_23_effects_0(b);
      }

   }

   private static void c_malkor_heavy_combo2_part2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         case 19:
         case 20:
         case 21:
         default:
            break;
         case 10:
            fx_malkor_heavy_combo2_part2_leaf_10_effects_0(b);
            break;
         case 12:
            fx_malkor_heavy_combo2_part2_leaf_12_effects_0(b);
            break;
         case 13:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 14:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 15:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 16:
            fx_malkor_heavy_combo2_part2_leaf_16_effects_0(b);
            break;
         case 17:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 18:
            fx_malkor_heavy_combo2_part2_leaf_18_effects_0(b);
            break;
         case 22:
            fx_malkor_heavy_combo2_part2_leaf_22_effects_0(b);
            break;
         case 23:
            fx_malkor_heavy_combo2_part2_leaf_23_effects_0(b);
      }

   }

   private static void c_malkor_heavy_combo2_part3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.set("movement_mode", 2);
         case 1:
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 11:
         case 19:
         case 20:
         case 21:
         case 22:
         default:
            break;
         case 10:
            fx_malkor_heavy_combo2_part3_leaf_10_effects_0(b);
            break;
         case 12:
            fx_malkor_heavy_combo2_part3_leaf_12_effects_0(b);
            break;
         case 13:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0681D, 3.4531D);
            }
            break;
         case 14:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0881D, 2.7968D);
            }
            break;
         case 15:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, -0.0081D, 0.515D);
            }
            break;
         case 16:
            fx_malkor_heavy_combo2_part3_leaf_16_effects_0(b);
            break;
         case 17:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.001D, 0.0993D);
            }
            break;
         case 18:
            fx_malkor_heavy_combo2_part3_leaf_18_effects_0(b);
            break;
         case 23:
            fx_malkor_heavy_combo2_part3_leaf_23_effects_0(b);
      }

   }

   private static void c_malkor_heavy_combo2_part4(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            b.fn("te/aw/combo_meter_check");
            break;
         case 10:
            fx_malkor_heavy_combo2_part4_leaf_10_effects_0(b);
            break;
         case 11:
            fx_malkor_heavy_combo2_part4_leaf_11_effects_0(b);
            break;
         case 22:
            fx_malkor_heavy_combo2_part4_leaf_22_effects_0(b);
            break;
         case 23:
            fx_malkor_heavy_combo2_part4_leaf_23_effects_0(b);
      }

   }

   private static void c_malkor_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
         default:
      }
   }

   private static void c_malkor_jump2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
         default:
      }
   }

   private static void c_malkor_jump_attack_2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.sound("slb.aw.gael.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         default:
            break;
         case 2:
            fx_malkor_jump_attack_2_leaf_2_effects_0(b);
            break;
         case 14:
            fx_malkor_jump_attack_2_leaf_14_effects_0(b);
            break;
         case 15:
            fx_malkor_jump_attack_2_leaf_15_effects_0(b);
            break;
         case 16:
            fx_malkor_jump_attack_2_leaf_16_effects_0(b);
            break;
         case 17:
            fx_malkor_jump_attack_2_leaf_17_effects_0(b);
            break;
         case 18:
            fx_malkor_jump_attack_2_leaf_18_effects_0(b);
            break;
         case 19:
            fx_malkor_jump_attack_2_leaf_19_effects_0(b);
            break;
         case 20:
            fx_malkor_jump_attack_2_leaf_20_effects_0(b);
            break;
         case 21:
            fx_malkor_jump_attack_2_leaf_21_effects_0(b);
            break;
         case 22:
            fx_malkor_jump_attack_2_leaf_22_effects_0(b);
            break;
         case 23:
            fx_malkor_jump_attack_2_leaf_23_effects_0(b);
            break;
         case 24:
            fx_malkor_jump_attack_2_leaf_24_effects_0(b);
            break;
         case 30:
            b.cue("malkor_jump_attack_2@30");
            break;
         case 40:
            fx_malkor_jump_attack_2_leaf_40_effects_0(b);
      }

   }

   private static void c_malkor_light_combo_part1(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_malkor_light_combo_part1_leaf_0_effects_0(b);
            break;
         case 1:
            fx_malkor_light_combo_part1_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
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
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 32:
         case 33:
         case 34:
         case 47:
         case 48:
         case 60:
         case 61:
         default:
            break;
         case 7:
            fx_malkor_light_combo_part1_leaf_7_effects_0(b);
            break;
         case 8:
            fx_malkor_light_combo_part1_leaf_8_effects_0(b);
            break;
         case 20:
            b.fn("te/aw/combo_meter_check");
            break;
         case 30:
            fx_malkor_light_combo_part1_leaf_30_effects_0(b);
            break;
         case 31:
            fx_malkor_light_combo_part1_leaf_31_effects_0(b);
            break;
         case 35:
            fx_malkor_light_combo_part1_leaf_35_effects_0(b);
            break;
         case 36:
            fx_malkor_light_combo_part1_leaf_36_effects_0(b);
            break;
         case 37:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 38:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 39:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 40:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 41:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 42:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 43:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 44:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 45:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 46:
            b.sound("slb.aw.roll.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 49:
            fx_malkor_light_combo_part1_leaf_49_effects_0(b);
            break;
         case 50:
            fx_malkor_light_combo_part1_leaf_50_effects_0(b);
            break;
         case 51:
            fx_malkor_light_combo_part1_leaf_51_effects_0(b);
            break;
         case 52:
            fx_malkor_light_combo_part1_leaf_52_effects_0(b);
            break;
         case 53:
            fx_malkor_light_combo_part1_leaf_53_effects_0(b);
            break;
         case 54:
            fx_malkor_light_combo_part1_leaf_54_effects_0(b);
            break;
         case 55:
            fx_malkor_light_combo_part1_leaf_55_effects_0(b);
            break;
         case 56:
            fx_malkor_light_combo_part1_leaf_56_effects_0(b);
            break;
         case 57:
            fx_malkor_light_combo_part1_leaf_57_effects_0(b);
            break;
         case 58:
            fx_malkor_light_combo_part1_leaf_58_effects_0(b);
            break;
         case 59:
            fx_malkor_light_combo_part1_leaf_59_effects_0(b);
            break;
         case 62:
            fx_malkor_light_combo_part1_leaf_62_effects_0(b);
      }

   }

   private static void c_malkor_light_combo_part2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_malkor_light_combo_part2_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 3:
         case 4:
         case 18:
         case 29:
         case 30:
         case 31:
         default:
            break;
         case 5:
            fx_malkor_light_combo_part2_leaf_5_effects_0(b);
            break;
         case 6:
            fx_malkor_light_combo_part2_leaf_6_effects_0(b);
            break;
         case 7:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 8:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 9:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 10:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 11:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 12:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 13:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 14:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 15:
            b.tpLocal(0.0D, 0.0D, 0.05D);
            break;
         case 16:
            b.sound("slb.aw.roll.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 17:
            b.set("movement_mode", 0);
            break;
         case 19:
            fx_malkor_light_combo_part2_leaf_19_effects_0(b);
            break;
         case 20:
            fx_malkor_light_combo_part2_leaf_20_effects_0(b);
            break;
         case 21:
            fx_malkor_light_combo_part2_leaf_21_effects_0(b);
            break;
         case 22:
            fx_malkor_light_combo_part2_leaf_22_effects_0(b);
            break;
         case 23:
            fx_malkor_light_combo_part2_leaf_23_effects_0(b);
            break;
         case 24:
            fx_malkor_light_combo_part2_leaf_24_effects_0(b);
            break;
         case 25:
            fx_malkor_light_combo_part2_leaf_25_effects_0(b);
            break;
         case 26:
            fx_malkor_light_combo_part2_leaf_26_effects_0(b);
            break;
         case 27:
            fx_malkor_light_combo_part2_leaf_27_effects_0(b);
            break;
         case 28:
            fx_malkor_light_combo_part2_leaf_28_effects_0(b);
            break;
         case 32:
            fx_malkor_light_combo_part2_leaf_32_effects_0(b);
      }

   }

   private static void c_malkor_running_sideways_loop(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_malkor_running_sideways_loop_leaf_0_effects_0(b);
            break;
         case 1:
            fx_malkor_running_sideways_loop_leaf_1_effects_0(b);
         case 2:
         case 4:
         case 5:
         case 7:
         case 8:
         default:
            break;
         case 3:
            fx_malkor_running_sideways_loop_leaf_3_effects_0(b);
            break;
         case 6:
            fx_malkor_running_sideways_loop_leaf_6_effects_0(b);
            break;
         case 9:
            fx_malkor_running_sideways_loop_leaf_9_effects_0(b);
            break;
         case 10:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.play("running_to_backwards");
            }
      }

   }

   private static void c_malkor_running_sideways_part2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_malkor_running_sideways_part2_leaf_0_effects_0(b);
            break;
         case 1:
            fx_malkor_running_sideways_part2_leaf_1_effects_0(b);
         case 2:
         case 5:
         case 7:
         case 8:
         case 10:
         case 11:
         case 13:
         case 14:
         case 16:
         case 17:
         case 19:
         case 20:
         case 22:
         default:
            break;
         case 3:
            fx_malkor_running_sideways_part2_leaf_3_effects_0(b);
            break;
         case 4:
            b.variant("default");
            b.cue("malkor_running_sideways_part2@4");
            break;
         case 6:
            fx_malkor_running_sideways_part2_leaf_6_effects_0(b);
            break;
         case 9:
            fx_malkor_running_sideways_part2_leaf_9_effects_0(b);
            break;
         case 12:
            fx_malkor_running_sideways_part2_leaf_12_effects_0(b);
            break;
         case 15:
            fx_malkor_running_sideways_part2_leaf_15_effects_0(b);
            break;
         case 18:
            fx_malkor_running_sideways_part2_leaf_18_effects_0(b);
            break;
         case 21:
            fx_malkor_running_sideways_part2_leaf_21_effects_0(b);
            break;
         case 23:
            b.variant("invisible");
            b.cue("malkor_running_sideways_part2@23");
            break;
         case 24:
            fx_malkor_running_sideways_part2_leaf_24_effects_0(b);
      }

   }

   private static void c_malkor_time_erase_part1(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_malkor_time_erase_part1_leaf_0_effects_0(b);
            break;
         case 1:
            fx_malkor_time_erase_part1_leaf_1_effects_0(b);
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
            fx_nameless_recovery_leaf_20_effects_0(b);
         default:
      }
   }

   private static void c_nameless_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 20:
            b.play("recovery_to_walking");
         default:
      }
   }

   private static void c_nameless_teleport_in(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_nameless_teleport_in_leaf_0_effects_0(b);
            break;
         case 1:
            fx_nameless_teleport_in_leaf_1_effects_0(b);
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
            fx_nameless_teleport_in_leaf_5_effects_0(b);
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
            fx_nameless_teleport_in_leaf_13_effects_0(b);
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
            fx_nameless_teleport_in_leaf_16_effects_0(b);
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
            fx_nameless_teleport_in_leaf_20_effects_0(b);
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
            fx_nameless_teleport_in_leaf_25_effects_0(b);
            break;
         case 26:
            fx_nameless_teleport_in_leaf_26_effects_0(b);
            break;
         case 27:
            fx_nameless_teleport_in_leaf_27_effects_0(b);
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
            fx_nameless_teleport_in_leaf_30_effects_0(b);
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.209D);
            }
            break;
         case 32:
            fx_nameless_teleport_in_leaf_32_effects_0(b);
            break;
         case 36:
            fx_nameless_teleport_in_leaf_36_effects_0(b);
      }

   }

   private static void c_nameless_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_nameless_teleport_out_leaf_0_effects_0(b);
            break;
         case 1:
            fx_nameless_teleport_out_leaf_1_effects_0(b);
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
            fx_nameless_teleport_out_leaf_13_effects_0(b);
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
            fx_nameless_teleport_out_leaf_17_effects_0(b);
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
            fx_nameless_teleport_out_leaf_20_effects_0(b);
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
            fx_nameless_teleport_out_leaf_25_effects_0(b);
            break;
         case 26:
            fx_nameless_teleport_out_leaf_26_effects_0(b);
            break;
         case 27:
            fx_nameless_teleport_out_leaf_27_effects_0(b);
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
            fx_nameless_teleport_out_leaf_30_effects_0(b);
            break;
         case 31:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.002D, 0.209D);
            }
            break;
         case 32:
            fx_nameless_teleport_out_leaf_32_effects_0(b);
            break;
         case 36:
            fx_nameless_teleport_out_leaf_36_effects_0(b);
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
            fx_nameless_to_lightning_jump_leaf_5_effects_0(b);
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

   private static void c_old_backwards_to_idle(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_old_backwards_to_idle_leaf_5_effects_0(b);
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
            b.sound("slb.soc.phase_change.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 50:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 56:
            b.variant("lightning");
            break;
         case 62:
            b.set("movement_mode", 4);
            break;
         case 77:
            b.sound("slb.soc.phase_change.4", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 104:
            b.sound("slb.soc.phase_change.5", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 131:
            b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 202:
            b.variant("lightning_sword");
            fx_phase_change_leaf_202_effects_0(b);
            break;
         case 223:
            b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 255:
            b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 284:
            fx_phase_change_leaf_284_effects_0(b);
            break;
         case 285:
            fx_phase_change_leaf_285_effects_0(b);
            break;
         case 292:
            b.sound("slb.soc.lightning_jump.3", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 330:
            b.sound("slb.soc.lightning_jump.4", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
            b.fn("te/soc/attack_decider/lightning_jump");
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

   private static void c_recovery_to_walking(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_recovery_to_walking_leaf_5_effects_0(b);
         default:
      }
   }

   private static void c_reset_to_idle(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_reset_to_idle_leaf_0_effects_0(b);
            break;
         case 1:
            fx_reset_to_idle_leaf_1_effects_0(b);
            break;
         case 2:
            fx_reset_to_idle_leaf_2_effects_0(b);
            break;
         case 3:
            b.variant("default");
            fx_reset_to_idle_leaf_3_effects_0(b);
            break;
         case 20:
            b.play("idle");
      }

   }

   private static void c_running(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_running_leaf_0_effects_0(b);
         case 1:
         case 2:
         case 4:
         case 5:
         case 7:
         case 8:
         default:
            break;
         case 3:
            fx_running_leaf_3_effects_0(b);
            break;
         case 6:
            fx_running_leaf_6_effects_0(b);
            break;
         case 9:
            fx_running_leaf_9_effects_0(b);
            break;
         case 10:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.play("running_to_backwards");
            }
      }

   }

   private static void c_running_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_running_teleport_out_leaf_0_effects_0(b);
            break;
         case 15:
            fx_running_teleport_out_leaf_15_effects_0(b);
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
            fx_running_to_lightning_jump_leaf_5_effects_0(b);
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
            b.at(-1.0D, 2.0D, 1.0D, () -> b.effectRigAtTarget("slb_te_lightning_spear"));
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

   private static void c_scream(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_scream_leaf_0_effects_0(b);
            break;
         case 7:
            fx_scream_leaf_7_effects_0(b);
            break;
         case 12:
            fx_scream_leaf_12_effects_0(b);
            break;
         case 126:
            fx_scream_leaf_126_effects_0(b);
            break;
         case 134:
            fx_scream_leaf_134_effects_0(b);
      }

   }

   private static void c_special_attack(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("fire");
            fx_special_attack_leaf_0_effects_0(b);
            break;
         case 1:
            fx_special_attack_leaf_1_effects_0(b);
            break;
         case 14:
            fx_special_attack_leaf_14_effects_0(b);
            break;
         case 18:
            fx_special_attack_leaf_18_effects_0(b);
            break;
         case 40:
            b.sound("slb.lothran.followup_light_wave", "hostile", 200.0D, 0.0D, 7.0F, 0.75F);
            break;
         case 60:
            b.cue("special_attack@60");
            break;
         case 62:
            b.set("current_animation", 20);
            break;
         case 63:
            fx_special_attack_leaf_63_effects_0(b);
            break;
         case 64:
            fx_special_attack_leaf_64_effects_0(b);
            break;
         case 65:
            fx_special_attack_leaf_65_effects_0(b);
            break;
         case 66:
            fx_special_attack_leaf_66_effects_0(b);
            break;
         case 67:
            fx_special_attack_leaf_67_effects_0(b);
            break;
         case 68:
            fx_special_attack_leaf_68_effects_0(b);
            break;
         case 69:
            fx_special_attack_leaf_69_effects_0(b);
            break;
         case 70:
            fx_special_attack_leaf_70_effects_0(b);
            break;
         case 71:
            fx_special_attack_leaf_71_effects_0(b);
            break;
         case 72:
            fx_special_attack_leaf_72_effects_0(b);
            break;
         case 73:
            fx_special_attack_leaf_73_effects_0(b);
            break;
         case 90:
            b.play("special_attack_follow_up");
      }

   }

   private static void c_special_attack_follow_up(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_special_attack_follow_up_leaf_0_effects_0(b);
            break;
         case 1:
            fx_special_attack_follow_up_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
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
         case 26:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         default:
            break;
         case 5:
            b.sound("slb.lothran.followup_light_wave", "hostile", 200.0D, 0.0D, 10.0F, 0.75F);
            break;
         case 25:
            b.cue("special_attack_follow_up@25");
            break;
         case 27:
            b.set("current_animation", 20);
            break;
         case 28:
            fx_special_attack_follow_up_leaf_28_effects_0(b);
            break;
         case 29:
            fx_special_attack_follow_up_leaf_29_effects_0(b);
            break;
         case 30:
            fx_special_attack_follow_up_leaf_30_effects_0(b);
            break;
         case 31:
            fx_special_attack_follow_up_leaf_31_effects_0(b);
            break;
         case 32:
            fx_special_attack_follow_up_leaf_32_effects_0(b);
            break;
         case 33:
            fx_special_attack_follow_up_leaf_33_effects_0(b);
            break;
         case 34:
            fx_special_attack_follow_up_leaf_34_effects_0(b);
            break;
         case 35:
            fx_special_attack_follow_up_leaf_35_effects_0(b);
            break;
         case 36:
            fx_special_attack_follow_up_leaf_36_effects_0(b);
            break;
         case 37:
            fx_special_attack_follow_up_leaf_37_effects_0(b);
            break;
         case 38:
            fx_special_attack_follow_up_leaf_38_effects_0(b);
            break;
         case 48:
            b.play("special_attack_follow_up2");
      }

   }

   private static void c_special_attack_follow_up2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_special_attack_follow_up2_leaf_0_effects_0(b);
            break;
         case 1:
            fx_special_attack_follow_up2_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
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
         case 26:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         case 47:
         default:
            break;
         case 5:
            b.sound("slb.lothran.followup_light_wave", "hostile", 200.0D, 0.0D, 10.0F, 0.75F);
            break;
         case 25:
            b.cue("special_attack_follow_up2@25");
            break;
         case 27:
            b.set("current_animation", 20);
            break;
         case 28:
            fx_special_attack_follow_up2_leaf_28_effects_0(b);
            break;
         case 29:
            fx_special_attack_follow_up2_leaf_29_effects_0(b);
            break;
         case 30:
            fx_special_attack_follow_up2_leaf_30_effects_0(b);
            break;
         case 31:
            fx_special_attack_follow_up2_leaf_31_effects_0(b);
            break;
         case 32:
            fx_special_attack_follow_up2_leaf_32_effects_0(b);
            break;
         case 33:
            fx_special_attack_follow_up2_leaf_33_effects_0(b);
            break;
         case 34:
            fx_special_attack_follow_up2_leaf_34_effects_0(b);
            break;
         case 35:
            fx_special_attack_follow_up2_leaf_35_effects_0(b);
            break;
         case 36:
            fx_special_attack_follow_up2_leaf_36_effects_0(b);
            break;
         case 37:
            fx_special_attack_follow_up2_leaf_37_effects_0(b);
            break;
         case 38:
            fx_special_attack_follow_up2_leaf_38_effects_0(b);
            break;
         case 48:
            fx_special_attack_follow_up2_leaf_48_effects_0(b);
      }

   }

   private static void c_spinning(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("spinning");
            break;
         case 5:
            fx_spinning_leaf_5_effects_0(b);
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

   private static void c_timeskip_gael(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_gael_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_gael_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_gael_leaf_2_effects_0(b);
            break;
         case 3:
            b.variant("default");
            fx_timeskip_gael_leaf_3_effects_0(b);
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
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 38:
         case 39:
         case 40:
         case 41:
         case 42:
         case 43:
         case 44:
         case 45:
         case 46:
         default:
            break;
         case 21:
            fx_timeskip_gael_leaf_21_effects_0(b);
            break;
         case 22:
            fx_timeskip_gael_leaf_22_effects_0(b);
            break;
         case 23:
            fx_timeskip_gael_leaf_23_effects_0(b);
            break;
         case 24:
            fx_timeskip_gael_leaf_24_effects_0(b);
            break;
         case 25:
            fx_timeskip_gael_leaf_25_effects_0(b);
            break;
         case 26:
            fx_timeskip_gael_leaf_26_effects_0(b);
            break;
         case 27:
            fx_timeskip_gael_leaf_27_effects_0(b);
            break;
         case 28:
            fx_timeskip_gael_leaf_28_effects_0(b);
            break;
         case 29:
            fx_timeskip_gael_leaf_29_effects_0(b);
            break;
         case 30:
            fx_timeskip_gael_leaf_30_effects_0(b);
            break;
         case 31:
            fx_timeskip_gael_leaf_31_effects_0(b);
            break;
         case 37:
            b.cue("timeskip_gael@37");
            break;
         case 47:
            fx_timeskip_gael_leaf_47_effects_0(b);
      }

   }

   private static void c_timeskip_heavy(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_heavy_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_heavy_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_heavy_leaf_2_effects_0(b);
            break;
         case 3:
            b.variant("default");
            fx_timeskip_heavy_leaf_3_effects_0(b);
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
         case 18:
         case 20:
         case 22:
         case 23:
         case 24:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         default:
            break;
         case 13:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 19:
            b.fn("te/soc/damage/heavy");
            break;
         case 21:
            fx_timeskip_heavy_leaf_21_effects_0(b);
            break;
         case 25:
            fx_timeskip_heavy_leaf_25_effects_0(b);
            break;
         case 33:
            fx_timeskip_heavy_leaf_33_effects_0(b);
            break;
         case 34:
            fx_timeskip_heavy_leaf_34_effects_0(b);
            break;
         case 40:
            fx_timeskip_heavy_leaf_40_effects_0(b);
            break;
         case 41:
            fx_timeskip_heavy_leaf_41_effects_0(b);
      }

   }

   private static void c_timeskip_jump(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_jump_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_jump_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_jump_leaf_2_effects_0(b);
            break;
         case 3:
            fx_timeskip_jump_leaf_3_effects_0(b);
            break;
         case 4:
            fx_timeskip_jump_leaf_4_effects_0(b);
            break;
         case 5:
            b.variant("default");
            fx_timeskip_jump_leaf_5_effects_0(b);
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
         case 33:
         case 35:
         case 36:
         case 38:
         case 39:
         case 41:
         case 42:
         case 44:
         case 45:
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
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 91:
         default:
            break;
         case 16:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            b.variant("spinning");
            fx_timeskip_jump_leaf_18_effects_0(b);
            break;
         case 19:
            fx_timeskip_jump_leaf_19_effects_0(b);
            break;
         case 20:
            fx_timeskip_jump_leaf_20_effects_0(b);
            break;
         case 21:
            fx_timeskip_jump_leaf_21_effects_0(b);
            break;
         case 22:
            fx_timeskip_jump_leaf_22_effects_0(b);
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 24:
            fx_timeskip_jump_leaf_24_effects_0(b);
            break;
         case 25:
            fx_timeskip_jump_leaf_25_effects_0(b);
            break;
         case 26:
            fx_timeskip_jump_leaf_26_effects_0(b);
            break;
         case 27:
            fx_timeskip_jump_leaf_27_effects_0(b);
            break;
         case 28:
            fx_timeskip_jump_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.136D);
            }
            break;
         case 31:
            fx_timeskip_jump_leaf_31_effects_0(b);
            break;
         case 32:
            fx_timeskip_jump_leaf_32_effects_0(b);
            break;
         case 34:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 37:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 43:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 46:
            fx_timeskip_jump_leaf_46_effects_0(b);
            break;
         case 47:
            fx_timeskip_jump_leaf_47_effects_0(b);
            break;
         case 48:
            fx_timeskip_jump_leaf_48_effects_0(b);
            break;
         case 49:
            fx_timeskip_jump_leaf_49_effects_0(b);
            break;
         case 50:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -2.251D);
            }
            break;
         case 51:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -2.481D);
            }
            break;
         case 52:
            fx_timeskip_jump_leaf_52_effects_0(b);
            break;
         case 53:
            fx_timeskip_jump_leaf_53_effects_0(b);
            break;
         case 54:
            fx_timeskip_jump_leaf_54_effects_0(b);
            break;
         case 55:
            fx_timeskip_jump_leaf_55_effects_0(b);
            break;
         case 56:
            fx_timeskip_jump_leaf_56_effects_0(b);
            break;
         case 57:
            fx_timeskip_jump_leaf_57_effects_0(b);
            break;
         case 58:
            fx_timeskip_jump_leaf_58_effects_0(b);
            break;
         case 59:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -1.941D);
            }
            break;
         case 60:
            fx_timeskip_jump_leaf_60_effects_0(b);
            break;
         case 61:
            b.variant("default");
            fx_timeskip_jump_leaf_61_effects_0(b);
            break;
         case 72:
            b.cue("timeskip_jump@72");
            break;
         case 92:
            fx_timeskip_jump_leaf_92_effects_0(b);
      }

   }

   private static void c_timeskip_jump2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_jump2_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_jump2_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_jump2_leaf_2_effects_0(b);
            break;
         case 3:
            fx_timeskip_jump2_leaf_3_effects_0(b);
            break;
         case 4:
            fx_timeskip_jump2_leaf_4_effects_0(b);
            break;
         case 5:
            b.variant("default");
            fx_timeskip_jump2_leaf_5_effects_0(b);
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
         case 33:
         case 35:
         case 36:
         case 38:
         case 39:
         case 41:
         case 42:
         case 44:
         case 45:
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
         case 79:
         case 80:
         case 81:
         case 82:
         case 83:
         case 84:
         case 85:
         case 86:
         case 87:
         case 88:
         case 89:
         case 90:
         case 91:
         default:
            break;
         case 16:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            b.variant("spinning");
            fx_timeskip_jump2_leaf_18_effects_0(b);
            break;
         case 19:
            fx_timeskip_jump2_leaf_19_effects_0(b);
            break;
         case 20:
            fx_timeskip_jump2_leaf_20_effects_0(b);
            break;
         case 21:
            fx_timeskip_jump2_leaf_21_effects_0(b);
            break;
         case 22:
            fx_timeskip_jump2_leaf_22_effects_0(b);
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 24:
            fx_timeskip_jump2_leaf_24_effects_0(b);
            break;
         case 25:
            fx_timeskip_jump2_leaf_25_effects_0(b);
            break;
         case 26:
            fx_timeskip_jump2_leaf_26_effects_0(b);
            break;
         case 27:
            fx_timeskip_jump2_leaf_27_effects_0(b);
            break;
         case 28:
            fx_timeskip_jump2_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.136D);
            }
            break;
         case 31:
            fx_timeskip_jump2_leaf_31_effects_0(b);
            break;
         case 32:
            fx_timeskip_jump2_leaf_32_effects_0(b);
            break;
         case 34:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 37:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 40:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 43:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 46:
            fx_timeskip_jump2_leaf_46_effects_0(b);
            break;
         case 47:
            fx_timeskip_jump2_leaf_47_effects_0(b);
            break;
         case 48:
            fx_timeskip_jump2_leaf_48_effects_0(b);
            break;
         case 49:
            fx_timeskip_jump2_leaf_49_effects_0(b);
            break;
         case 50:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -2.251D);
            }
            break;
         case 51:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -2.481D);
            }
            break;
         case 52:
            fx_timeskip_jump2_leaf_52_effects_0(b);
            break;
         case 53:
            fx_timeskip_jump2_leaf_53_effects_0(b);
            break;
         case 54:
            fx_timeskip_jump2_leaf_54_effects_0(b);
            break;
         case 55:
            fx_timeskip_jump2_leaf_55_effects_0(b);
            break;
         case 56:
            fx_timeskip_jump2_leaf_56_effects_0(b);
            break;
         case 57:
            fx_timeskip_jump2_leaf_57_effects_0(b);
            break;
         case 58:
            fx_timeskip_jump2_leaf_58_effects_0(b);
            break;
         case 59:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -1.941D);
            }
            break;
         case 60:
            fx_timeskip_jump2_leaf_60_effects_0(b);
            break;
         case 61:
            b.variant("default");
            fx_timeskip_jump2_leaf_61_effects_0(b);
            break;
         case 72:
            b.cue("timeskip_jump2@72");
            break;
         case 92:
            fx_timeskip_jump2_leaf_92_effects_0(b);
      }

   }

   private static void c_timeskip_jump3(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_jump3_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_jump3_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_jump3_leaf_2_effects_0(b);
            break;
         case 3:
            b.variant("default");
            fx_timeskip_jump3_leaf_3_effects_0(b);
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
         case 15:
         case 31:
         case 33:
         case 34:
         case 36:
         case 37:
         case 39:
         case 40:
         case 42:
         case 43:
         case 130:
         case 131:
         case 132:
         case 133:
         case 134:
         case 135:
         case 136:
         case 137:
         case 138:
         case 139:
         case 140:
         case 141:
         case 143:
         case 144:
         case 145:
         case 146:
         case 147:
         case 148:
         case 149:
         case 150:
         case 151:
         case 152:
         case 153:
         case 154:
         case 155:
         case 156:
         case 157:
         case 158:
         case 159:
         default:
            break;
         case 14:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 16:
            b.variant("spinning");
            fx_timeskip_jump3_leaf_16_effects_0(b);
            break;
         case 17:
            fx_timeskip_jump3_leaf_17_effects_0(b);
            break;
         case 18:
            fx_timeskip_jump3_leaf_18_effects_0(b);
            break;
         case 19:
            fx_timeskip_jump3_leaf_19_effects_0(b);
            break;
         case 20:
            fx_timeskip_jump3_leaf_20_effects_0(b);
            break;
         case 21:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 22:
            fx_timeskip_jump3_leaf_22_effects_0(b);
            break;
         case 23:
            fx_timeskip_jump3_leaf_23_effects_0(b);
            break;
         case 24:
            fx_timeskip_jump3_leaf_24_effects_0(b);
            break;
         case 25:
            fx_timeskip_jump3_leaf_25_effects_0(b);
            break;
         case 26:
            fx_timeskip_jump3_leaf_26_effects_0(b);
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
            fx_timeskip_jump3_leaf_29_effects_0(b);
            break;
         case 30:
            fx_timeskip_jump3_leaf_30_effects_0(b);
            break;
         case 32:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 35:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 38:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 41:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 44:
            fx_timeskip_jump3_leaf_44_effects_0(b);
            break;
         case 45:
            fx_timeskip_jump3_leaf_45_effects_0(b);
            break;
         case 46:
            fx_timeskip_jump3_leaf_46_effects_0(b);
            break;
         case 47:
            fx_timeskip_jump3_leaf_47_effects_0(b);
            break;
         case 48:
            fx_timeskip_jump3_leaf_48_effects_0(b);
            break;
         case 49:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -1.5D);
            }
            break;
         case 50:
            fx_timeskip_jump3_leaf_50_effects_0(b);
            break;
         case 51:
            fx_timeskip_jump3_leaf_51_effects_0(b);
            break;
         case 52:
            fx_timeskip_jump3_leaf_52_effects_0(b);
            break;
         case 53:
            fx_timeskip_jump3_leaf_53_effects_0(b);
            break;
         case 54:
            fx_timeskip_jump3_leaf_54_effects_0(b);
            break;
         case 55:
            fx_timeskip_jump3_leaf_55_effects_0(b);
            break;
         case 56:
            fx_timeskip_jump3_leaf_56_effects_0(b);
            break;
         case 57:
            fx_timeskip_jump3_leaf_57_effects_0(b);
            break;
         case 58:
            fx_timeskip_jump3_leaf_58_effects_0(b);
            break;
         case 59:
            fx_timeskip_jump3_leaf_59_effects_0(b);
            break;
         case 60:
            fx_timeskip_jump3_leaf_60_effects_0(b);
            break;
         case 61:
            fx_timeskip_jump3_leaf_61_effects_0(b);
            break;
         case 62:
            fx_timeskip_jump3_leaf_62_effects_0(b);
            break;
         case 63:
            fx_timeskip_jump3_leaf_63_effects_0(b);
            break;
         case 64:
            fx_timeskip_jump3_leaf_64_effects_0(b);
            break;
         case 65:
            fx_timeskip_jump3_leaf_65_effects_0(b);
            break;
         case 66:
            fx_timeskip_jump3_leaf_66_effects_0(b);
            break;
         case 67:
            fx_timeskip_jump3_leaf_67_effects_0(b);
            break;
         case 68:
            fx_timeskip_jump3_leaf_68_effects_0(b);
            break;
         case 69:
            fx_timeskip_jump3_leaf_69_effects_0(b);
            break;
         case 70:
            fx_timeskip_jump3_leaf_70_effects_0(b);
            break;
         case 71:
            fx_timeskip_jump3_leaf_71_effects_0(b);
            break;
         case 72:
            fx_timeskip_jump3_leaf_72_effects_0(b);
            break;
         case 73:
            fx_timeskip_jump3_leaf_73_effects_0(b);
            break;
         case 74:
            fx_timeskip_jump3_leaf_74_effects_0(b);
            break;
         case 75:
            fx_timeskip_jump3_leaf_75_effects_0(b);
            break;
         case 76:
            fx_timeskip_jump3_leaf_76_effects_0(b);
            break;
         case 77:
            fx_timeskip_jump3_leaf_77_effects_0(b);
            break;
         case 78:
            fx_timeskip_jump3_leaf_78_effects_0(b);
            break;
         case 79:
            fx_timeskip_jump3_leaf_79_effects_0(b);
            break;
         case 80:
            fx_timeskip_jump3_leaf_80_effects_0(b);
            break;
         case 81:
            fx_timeskip_jump3_leaf_81_effects_0(b);
            break;
         case 82:
            fx_timeskip_jump3_leaf_82_effects_0(b);
            break;
         case 83:
            fx_timeskip_jump3_leaf_83_effects_0(b);
            break;
         case 84:
            fx_timeskip_jump3_leaf_84_effects_0(b);
            break;
         case 85:
            fx_timeskip_jump3_leaf_85_effects_0(b);
            break;
         case 86:
            fx_timeskip_jump3_leaf_86_effects_0(b);
            break;
         case 87:
            fx_timeskip_jump3_leaf_87_effects_0(b);
            break;
         case 88:
            fx_timeskip_jump3_leaf_88_effects_0(b);
            break;
         case 89:
            fx_timeskip_jump3_leaf_89_effects_0(b);
            break;
         case 90:
            fx_timeskip_jump3_leaf_90_effects_0(b);
            break;
         case 91:
            fx_timeskip_jump3_leaf_91_effects_0(b);
            break;
         case 92:
            fx_timeskip_jump3_leaf_92_effects_0(b);
            break;
         case 93:
            fx_timeskip_jump3_leaf_93_effects_0(b);
            break;
         case 94:
            fx_timeskip_jump3_leaf_94_effects_0(b);
            break;
         case 95:
            fx_timeskip_jump3_leaf_95_effects_0(b);
            break;
         case 96:
            fx_timeskip_jump3_leaf_96_effects_0(b);
            break;
         case 97:
            fx_timeskip_jump3_leaf_97_effects_0(b);
            break;
         case 98:
            fx_timeskip_jump3_leaf_98_effects_0(b);
            break;
         case 99:
            fx_timeskip_jump3_leaf_99_effects_0(b);
            break;
         case 100:
            fx_timeskip_jump3_leaf_100_effects_0(b);
            break;
         case 101:
            fx_timeskip_jump3_leaf_101_effects_0(b);
            break;
         case 102:
            fx_timeskip_jump3_leaf_102_effects_0(b);
            break;
         case 103:
            fx_timeskip_jump3_leaf_103_effects_0(b);
            break;
         case 104:
            fx_timeskip_jump3_leaf_104_effects_0(b);
            break;
         case 105:
            fx_timeskip_jump3_leaf_105_effects_0(b);
            break;
         case 106:
            fx_timeskip_jump3_leaf_106_effects_0(b);
            break;
         case 107:
            fx_timeskip_jump3_leaf_107_effects_0(b);
            break;
         case 108:
            fx_timeskip_jump3_leaf_108_effects_0(b);
            break;
         case 109:
            fx_timeskip_jump3_leaf_109_effects_0(b);
            break;
         case 110:
            fx_timeskip_jump3_leaf_110_effects_0(b);
            break;
         case 111:
            fx_timeskip_jump3_leaf_111_effects_0(b);
            break;
         case 112:
            fx_timeskip_jump3_leaf_112_effects_0(b);
            break;
         case 113:
            fx_timeskip_jump3_leaf_113_effects_0(b);
            break;
         case 114:
            fx_timeskip_jump3_leaf_114_effects_0(b);
            break;
         case 115:
            fx_timeskip_jump3_leaf_115_effects_0(b);
            break;
         case 116:
            fx_timeskip_jump3_leaf_116_effects_0(b);
            break;
         case 117:
            fx_timeskip_jump3_leaf_117_effects_0(b);
            break;
         case 118:
            fx_timeskip_jump3_leaf_118_effects_0(b);
            break;
         case 119:
            fx_timeskip_jump3_leaf_119_effects_0(b);
            break;
         case 120:
            fx_timeskip_jump3_leaf_120_effects_0(b);
            break;
         case 121:
            fx_timeskip_jump3_leaf_121_effects_0(b);
            break;
         case 122:
            fx_timeskip_jump3_leaf_122_effects_0(b);
            break;
         case 123:
            fx_timeskip_jump3_leaf_123_effects_0(b);
            break;
         case 124:
            fx_timeskip_jump3_leaf_124_effects_0(b);
            break;
         case 125:
            fx_timeskip_jump3_leaf_125_effects_0(b);
            break;
         case 126:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, -1.136D);
            }
            break;
         case 127:
            fx_timeskip_jump3_leaf_127_effects_0(b);
            break;
         case 128:
            fx_timeskip_jump3_leaf_128_effects_0(b);
            break;
         case 129:
            b.variant("default");
            fx_timeskip_jump3_leaf_129_effects_0(b);
            break;
         case 142:
            b.cue("timeskip_jump3@142");
            break;
         case 160:
            fx_timeskip_jump3_leaf_160_effects_0(b);
      }

   }

   private static void c_timeskip_jump_off(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_jump_off_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_jump_off_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_jump_off_leaf_2_effects_0(b);
            break;
         case 3:
            fx_timeskip_jump_off_leaf_3_effects_0(b);
            break;
         case 4:
            fx_timeskip_jump_off_leaf_4_effects_0(b);
            break;
         case 5:
            fx_timeskip_jump_off_leaf_5_effects_0(b);
            break;
         case 6:
            b.variant("default");
            fx_timeskip_jump_off_leaf_6_effects_0(b);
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
         case 50:
         case 51:
         case 52:
         case 53:
         default:
            break;
         case 16:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            b.variant("spinning");
            fx_timeskip_jump_off_leaf_18_effects_0(b);
            break;
         case 19:
            fx_timeskip_jump_off_leaf_19_effects_0(b);
            break;
         case 20:
            fx_timeskip_jump_off_leaf_20_effects_0(b);
            break;
         case 21:
            fx_timeskip_jump_off_leaf_21_effects_0(b);
            break;
         case 22:
            fx_timeskip_jump_off_leaf_22_effects_0(b);
            break;
         case 23:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.654D);
            }
            break;
         case 24:
            fx_timeskip_jump_off_leaf_24_effects_0(b);
            break;
         case 25:
            fx_timeskip_jump_off_leaf_25_effects_0(b);
            break;
         case 26:
            fx_timeskip_jump_off_leaf_26_effects_0(b);
            break;
         case 27:
            fx_timeskip_jump_off_leaf_27_effects_0(b);
            break;
         case 28:
            fx_timeskip_jump_off_leaf_28_effects_0(b);
            break;
         case 29:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.005D);
            }
            break;
         case 30:
            if (b.in("movement_active", 1, 1)) {
               b.tpLocal(0.0D, 0.0D, 1.136D);
            }
            break;
         case 31:
            fx_timeskip_jump_off_leaf_31_effects_0(b);
            break;
         case 32:
            fx_timeskip_jump_off_leaf_32_effects_0(b);
            break;
         case 33:
            b.variant("default");
            fx_timeskip_jump_off_leaf_33_effects_0(b);
            break;
         case 34:
            b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 54:
            fx_timeskip_jump_off_leaf_54_effects_0(b);
      }

   }

   private static void c_timeskip_light(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("invisible");
            fx_timeskip_light_leaf_0_effects_0(b);
            break;
         case 1:
            fx_timeskip_light_leaf_1_effects_0(b);
            break;
         case 2:
            fx_timeskip_light_leaf_2_effects_0(b);
            break;
         case 3:
            b.variant("default");
            fx_timeskip_light_leaf_3_effects_0(b);
            break;
         case 10:
            b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 18:
            fx_timeskip_light_leaf_18_effects_0(b);
            break;
         case 19:
            fx_timeskip_light_leaf_19_effects_0(b);
            break;
         case 33:
            b.sound("slb.aw.heavy", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 38:
            b.fn("te/soc/damage/heavy");
            break;
         case 49:
            fx_timeskip_light_leaf_49_effects_0(b);
            break;
         case 50:
            fx_timeskip_light_leaf_50_effects_0(b);
      }

   }

   private static void c_walking(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("default");
            fx_walking_leaf_0_effects_0(b);
            break;
         case 1:
            fx_walking_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         case 16:
         case 17:
         case 18:
         case 20:
         case 21:
         case 23:
         case 24:
         case 25:
         case 27:
         case 28:
         case 30:
         case 31:
         case 33:
         case 34:
         default:
            break;
         case 7:
            fx_walking_leaf_7_effects_0(b);
            break;
         case 11:
            fx_walking_leaf_11_effects_0(b);
            break;
         case 15:
            fx_walking_leaf_15_effects_0(b);
            break;
         case 19:
            fx_walking_leaf_19_effects_0(b);
            break;
         case 22:
            fx_walking_leaf_22_effects_0(b);
            break;
         case 26:
            fx_walking_leaf_26_effects_0(b);
            break;
         case 29:
            fx_walking_leaf_29_effects_0(b);
            break;
         case 32:
            fx_walking_leaf_32_effects_0(b);
            break;
         case 35:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.fn("te/boss_reset");
            }
      }

   }

   private static void c_walking2(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            b.variant("bored_face");
            fx_walking2_leaf_0_effects_0(b);
            break;
         case 1:
            fx_walking2_leaf_1_effects_0(b);
         case 2:
         case 3:
         case 4:
         case 5:
         case 6:
         case 8:
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         case 16:
         case 17:
         case 18:
         case 20:
         case 21:
         case 23:
         case 24:
         case 25:
         case 27:
         case 28:
         case 30:
         case 31:
         case 33:
         case 34:
         default:
            break;
         case 7:
            fx_walking2_leaf_7_effects_0(b);
            break;
         case 11:
            fx_walking2_leaf_11_effects_0(b);
            break;
         case 15:
            fx_walking2_leaf_15_effects_0(b);
            break;
         case 19:
            fx_walking2_leaf_19_effects_0(b);
            break;
         case 22:
            fx_walking2_leaf_22_effects_0(b);
            break;
         case 26:
            fx_walking2_leaf_26_effects_0(b);
            break;
         case 29:
            fx_walking2_leaf_29_effects_0(b);
            break;
         case 32:
            fx_walking2_leaf_32_effects_0(b);
            break;
         case 35:
            if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
               b.fn("te/boss_reset");
            }
      }

   }

   private static void c_walking_teleport_out(CinderScript b, int tick) {
      switch (tick) {
         case 0:
            fx_walking_teleport_out_leaf_0_effects_0(b);
            break;
         case 1:
            fx_walking_teleport_out_leaf_1_effects_0(b);
            break;
         case 2:
            fx_walking_teleport_out_leaf_2_effects_0(b);
         case 3:
         case 4:
         case 5:
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 12:
         case 13:
         case 14:
         case 16:
         case 17:
         case 18:
         default:
            break;
         case 11:
            b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
            break;
         case 15:
            b.variant("teleport_no_sword_effect");
            fx_walking_teleport_out_leaf_15_effects_0(b);
            break;
         case 19:
            fx_walking_teleport_out_leaf_19_effects_0(b);
      }

   }

   private static void c_walking_to_running(CinderScript b, int tick) {
      switch (tick) {
         case 5:
            fx_walking_to_running_leaf_5_effects_0(b);
         default:
      }
   }

   private static void fx_abyss_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_14_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_17_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_20_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_23_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_26_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("abyss/leaf_29_effects_0");
      b.play("malkor_running_sideways_part2");
   }

   private static void fx_abyss_leaf_8_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss2_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("abyss_teleport_out");
      }

   }

   private static void fx_abyss2_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_abyss2_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_abyss2_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss2_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_abyss2_leaf_1_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("abyss");
      }

      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_abyss2_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_abyss2_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_abyss2_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss2_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_abyss2_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_abyss2_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_abyss2_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_abyss_off_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("abyss_teleport_out");
      }

   }

   private static void fx_abyss_off_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_abyss_off_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_abyss_off_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_off_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_abyss_off_leaf_1_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("abyss");
      }

      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_abyss_off_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_abyss_off_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_abyss_off_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_off_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_abyss_off_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_abyss_off_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_abyss_off_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_abyss_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      b.set("teleport_boolean", 0);
      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 0.0D, -3.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 0.0D, -3.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 0.0D, 3.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_abyss_teleport_in_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_abyss_teleport_in_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_abyss_teleport_in_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_teleport_in_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_abyss_teleport_in_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_abyss_teleport_in_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_abyss_teleport_in_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_teleport_in_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_abyss_teleport_in_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_abyss_teleport_in_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_abyss_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.011D, -0.305D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_abyss_teleport_in_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_abyss_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_abyss_teleport_out_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_abyss_teleport_out_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_abyss_teleport_out_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_abyss_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_abyss_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_abyss_teleport_out_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.fn("te/soc/summon_delayed_lightning");
      }

   }

   private static void fx_abyss_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_abyss_teleport_out_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_abyss_teleport_out_leaf_31_effects_0(CinderScript b) {
      b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_abyss_teleport_out_leaf_46_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_abyss_teleport_out_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.fn("te/teleport");
   }

   private static void fx_abyss_teleport_out_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_abyss_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_aw_abyss_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.aw.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_abyss_teleport_out");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_abyss2");
      }

      if (b.in("detection_number", 0, 0)) {
         b.sound("slb.aw.abyss", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      }

   }

   private static void fx_aw_abyss_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_abyss_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_aw_abyss_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_aw_abyss_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_aw_abyss_leaf_1_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("aw_abyss");
      }

      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("aw_abyss");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_abyss_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_aw_abyss_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_aw_abyss_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

   }

   private static void fx_aw_abyss_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_aw_abyss_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_aw_abyss_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.136D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword_mirrored");
      }

   }

   private static void fx_aw_abyss_leaf_29_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

   }

   private static void fx_aw_abyss_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
      b.set("detection_number", 0);
      if (b.in("boss_phase", 2, 2) && b.chance(0.75D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("aw_abyss5");
      }

   }

   private static void fx_aw_abyss_leaf_31_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_abyss");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_abyss_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_abyss2_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.aw.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.aw.voice", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss2_leaf_13_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss2_leaf_15_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_abyss2_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_aw_abyss2_leaf_21_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_abyss2_leaf_25_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss2_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_abyss3_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(true, 0.0D, 0.0D, 18.75D, 180.0D, 0.0D, false);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss4_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_abyss4_leaf_21_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("movement_mode", 0);
   }

   private static void fx_aw_abyss4_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_aw_abyss4_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_aw_abyss4_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_aw_abyss4_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_aw_abyss4_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_aw_abyss4_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_aw_abyss4_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_aw_abyss4_leaf_35_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_aw_abyss4_leaf_55_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss4_leaf_5_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.sound("slb.aw.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss4_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_aw_abyss5_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_abyss5_leaf_21_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("movement_mode", 0);
   }

   private static void fx_aw_abyss5_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_aw_abyss5_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_aw_abyss5_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_aw_abyss5_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_aw_abyss5_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_aw_abyss5_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_aw_abyss5_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_aw_abyss5_leaf_33_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.136D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword_mirrored");
      }

   }

   private static void fx_aw_abyss5_leaf_35_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      if (b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_abyss6");
      }

      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_abyss6_teleport_out");
      }

   }

   private static void fx_aw_abyss5_leaf_36_effects_0(CinderScript b) {
      b.pauseClip("aw_abyss5");
   }

   private static void fx_aw_abyss5_leaf_55_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss5_leaf_5_effects_0(CinderScript b) {
      b.sound("slb.aw.abyss", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("obstacle_detection", 2);
      b.sound("slb.aw.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss5_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_aw_abyss6_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss6_leaf_17_effects_0(CinderScript b) {
      b.set("current_animation", 12);
   }

   private static void fx_aw_abyss6_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_abyss6_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_1_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_abyss6_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_leaf_35_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss6_teleport_out_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_abyss6_teleport_out_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_17_effects_0(CinderScript b) {
      b.set("current_animation", 12);
   }

   private static void fx_aw_abyss6_teleport_out_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_abyss6_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_31_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_abyss6_teleport_out_leaf_35_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/teleport");
   }

   private static void fx_aw_abyss_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.set("teleport_boolean", 0);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 0.0D, -3.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 0.0D, -3.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 0.0D, 3.0D);
      }

      b.sound("slb.aw.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("detection_number", 0, 0)) {
         b.sound("slb.aw.abyss", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_aw_abyss_teleport_in_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_aw_abyss_teleport_in_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_1_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.136D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword_mirrored");
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_29_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
      b.set("detection_number", 0);
      if (b.in("boss_phase", 2, 2) && b.chance(0.75D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("aw_abyss5");
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_31_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_abyss_teleport_in");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_abyss_teleport_in_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_abyss_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.011D, -0.305D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_abyss_teleport_in_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_abyss_teleport_out_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_abyss_teleport_out_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_aw_abyss_teleport_out_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_1_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.176D, -0.524D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.136D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword_mirrored");
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_29_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_aw_abyss_teleport_out_leaf_31_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_46_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_abyss_teleport_out_leaf_50_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.fn("te/teleport");
   }

   private static void fx_aw_abyss_teleport_out_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.011D, -0.226D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_backwards_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
   }

   private static void fx_aw_backwards_leaf_35_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.in("boss_phase", 2, 2) && b.any(Sel.players().dist(10.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 13, 13).nearest1()) && b.chance(0.25D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.set("range_decider_mode", 0);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("scream");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_backwards");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_backwards_leaf_36_effects_0(CinderScript b) {
      b.add("recovery_meter", 1);
      if (b.get("boss_health") < b.get("recovery_health")) {
         b.set("recovery_meter", 3);
      }

      if (b.in("recovery_meter", 2, Integer.MAX_VALUE)) {
         b.fn("te/aw/after_attack_close_range");
      }

      if (!b.in("recovery_meter", 2, Integer.MAX_VALUE) && b.in("damage_taken", 1, Integer.MAX_VALUE)) {
         b.fn("te/aw/after_attack_close_range");
      }

      b.sound("slb.aw.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_backwards_to_idle_leaf_5_effects_0(CinderScript b) {
      b.fn("te/boss_reset");
      b.play("aw_idle");
   }

   private static void fx_aw_backwards_to_running_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_aw_death_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.death", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.stopSound("record", "");
      b.sound("slb.te.music.4", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      b.set("timeskip_timer", 1000);
   }

   private static void fx_aw_death_leaf_10_effects_0(CinderScript b) {
      b.stopSound("record", "slb.te.music.3");
   }

   private static void fx_aw_death_leaf_160_effects_0(CinderScript b) {
      b.fn("te/boss_died");
      b.removeRig();
   }

   private static void fx_aw_death_leaf_76_effects_0(CinderScript b) {
      b.cue("aw_death/leaf_76_effects_0");
   }

   private static void fx_aw_gael2_teleport_out_leaf_14_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_gael2_teleport_out_leaf_15_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.aw.gael.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael2_teleport_out_leaf_16_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_17_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_18_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_gael");
      b.pauseClip("aw_gael2");
      b.pauseClip("aw_gael_teleport_out");
   }

   private static void fx_aw_gael2_teleport_out_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_2_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_36_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_gael2_teleport_out_leaf_40_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/teleport");
   }

   private static void fx_aw_gael3_leaf_66_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 1.7187D);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_gael4_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 7);
      b.sound("slb.aw.roll.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael4_leaf_14_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 0);
   }

   private static void fx_aw_gael4_leaf_15_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_16_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_17_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_18_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.fn("te/aw/damage/lightning_jump");
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_gael4_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_1_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 0.05D);
      b.pauseClip("aw_gael");
      b.pauseClip("aw_gael2");
      b.pauseClip("aw_gael_teleport_out");
   }

   private static void fx_aw_gael4_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_leaf_27_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_gael4_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 7);
      b.sound("slb.aw.roll.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael4_teleport_out_leaf_14_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 0);
   }

   private static void fx_aw_gael4_teleport_out_leaf_15_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_16_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_17_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_18_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.fn("te/aw/damage/lightning_jump");
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael4_teleport_out_leaf_27_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/teleport");
   }

   private static void fx_aw_gael4_teleport_out_leaf_8_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 0.05D);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_gael_off_leaf_1_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
   }

   private static void fx_aw_gael_off_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 2.0D);
   }

   private static void fx_aw_gael_off_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_off_leaf_50_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.fn("te/aw/damage/gael");
      }

      if (!b.in("boss_phase", 2, 2) && b.in("boss_phase", 1, 1)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.75D, 300);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.atTarget(0.0D, 0.0D, -2.0D, () -> b.fn("te/aw/summon_instant_lightning"));
      }

      b.sound("slb.aw.fire", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael_off_leaf_66_effects_0(CinderScript b) {
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_gael_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.voice", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.aw.jump.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_animation", 3);
      b.set("teleport_boolean", 0);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 3.0D, -5.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 3.0D, -5.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 3.0D, 5.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_aw_gael_teleport_in_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_gael_teleport_in_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
   }

   private static void fx_aw_gael_teleport_in_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.set("jump_animation", 0);
   }

   private static void fx_aw_gael_teleport_in_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_in_leaf_29_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_gael_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.voice", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.aw.jump.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael_teleport_out_leaf_10_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_gael_teleport_out_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_gael_teleport_out_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_gael");
      b.pauseClip("aw_gael2");
      b.pauseClip("aw_gael4");
   }

   private static void fx_aw_gael_teleport_out_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_gael_teleport_out_leaf_29_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/teleport");
   }

   private static void fx_aw_gael_teleport_out_leaf_2_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_gael_to_running_leaf_11_effects_0(CinderScript b) {
      b.play("aw_running");
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_heavy_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_heavy_teleport_out");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_heavy2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_heavy2_teleport_out");
      }

   }

   private static void fx_aw_heavy_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

      b.particle("flame", true, -2.0D, 1.0D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 20);
      b.particle("dust_color_transition:0.25,0.25,0.25,1,0.75,0.75,0.75", true, -2.0D, 0.0D, 0.0D, 1.0D, 0.0D, 1.0D, 0.25D, 50);
   }

   private static void fx_aw_heavy_leaf_12_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
   }

   private static void fx_aw_heavy_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("aw_heavy");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("aw_heavy");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("aw_heavy");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_heavy2_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash_mirrored");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

      b.particle("flame", true, -2.0D, 1.0D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 20);
      b.particle("dust_color_transition:0.25,0.25,0.25,1,0.75,0.75,0.75", true, -2.0D, 0.0D, 0.0D, 1.0D, 0.0D, 1.0D, 0.25D, 50);
   }

   private static void fx_aw_heavy2_leaf_12_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
   }

   private static void fx_aw_heavy2_leaf_14_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_heavy");
      b.pauseClip("aw_heavy2_teleport_out");
      b.pauseClip("aw_heavy_teleport_out");
   }

   private static void fx_aw_heavy2_leaf_30_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_heavy2_leaf_33_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_heavy2_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_heavy2_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_42_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_43_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_leaf_44_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.add("jump_meter", 1);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_heavy2_teleport_out_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash_mirrored");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

      b.particle("flame", true, -2.0D, 1.0D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 20);
      b.particle("dust_color_transition:0.25,0.25,0.25,1,0.75,0.75,0.75", true, -2.0D, 0.0D, 0.0D, 1.0D, 0.0D, 1.0D, 0.25D, 50);
   }

   private static void fx_aw_heavy2_teleport_out_leaf_12_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
   }

   private static void fx_aw_heavy2_teleport_out_leaf_14_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("heavy");
      b.pauseClip("aw_heavy");
      b.pauseClip("aw_heavy2");
      b.pauseClip("aw_heavy_teleport_out");
   }

   private static void fx_aw_heavy2_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_30_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_heavy2_teleport_out_leaf_33_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -3.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_heavy2_teleport_out_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_42_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_43_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_heavy2_teleport_out_leaf_44_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.add("jump_meter", 1);
      b.set("previous_attack_animation", 10);
      b.fn("te/teleport");
   }

   private static void fx_aw_heavy_backflip_leaf_18_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
      b.set("obstacle_detection", 2);
   }

   private static void fx_aw_heavy_backflip_leaf_1_effects_0(CinderScript b) {
      b.set("current_animation", 4);
      b.sub("combo_meter", 1);
   }

   private static void fx_aw_heavy_backflip_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, -1.083D);
      }

      b.sound("slb.aw.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_heavy_backflip_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.001D, 0.0D, -0.249D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_heavy_backflip_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.001D, 0.0D, -0.211D);
      }

      b.set("current_animation", 0);
      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("aw_jump_back_to_back_kamehameha");
      }

   }

   private static void fx_aw_heavy_backflip2_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, 1.083D);
      }

      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("aw_jump_back_to_back_kamehameha");
      }

   }

   private static void fx_aw_heavy_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.tpFromTarget(0.0D, 0.0D, 3.0D);
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.faceTargetYaw();
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_heavy_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

      b.particle("flame", true, -2.0D, 1.0D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 20);
      b.particle("dust_color_transition:0.25,0.25,0.25,1,0.75,0.75,0.75", true, -2.0D, 0.0D, 0.0D, 1.0D, 0.0D, 1.0D, 0.25D, 50);
   }

   private static void fx_aw_heavy_teleport_in_leaf_17_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
   }

   private static void fx_aw_heavy_teleport_in_leaf_21_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_aw_heavy_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_heavy_teleport_out_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

      b.particle("flame", true, -2.0D, 1.0D, 0.0D, 0.5D, 0.0D, 0.5D, 0.5D, 20);
      b.particle("dust_color_transition:0.25,0.25,0.25,1,0.75,0.75,0.75", true, -2.0D, 0.0D, 0.0D, 1.0D, 0.0D, 1.0D, 0.25D, 50);
   }

   private static void fx_aw_heavy_teleport_out_leaf_12_effects_0(CinderScript b) {
      b.fn("te/aw/damage/heavy");
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_heavy_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_heavy");
      b.pauseClip("heavy");
      b.pauseClip("aw_heavy2");
      b.pauseClip("aw_heavy2_teleport_out");
   }

   private static void fx_aw_heavy_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_idle_leaf_50_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.any(Sel.players().dist(0.0D, 40.0D).gm("!creative").gm("!spectator"))) {
         b.set("detection_number", 1);
      }

      b.cue("aw_idle/leaf_50_effects_0");
      b.cue("aw_idle/leaf_50_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.fn("te/boss_start");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_idle");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_idle_to_running_leaf_2_effects_0(CinderScript b) {
      b.set("range_decider_mode", 1);
      b.play("aw_running");
   }

   private static void fx_aw_jump_back2_leaf_12_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, -10.6718D);
      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("aw_jump_back_to_back_kamehameha");
      }

   }

   private static void fx_aw_jump_back_kamehameha_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
   }

   private static void fx_aw_jump_back_kamehameha_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.073D, -0.626D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_jump_back_kamehameha_leaf_12_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.073D, -0.001D);
      }

      b.add("kamehameha_meter", 1);
      if (!b.in("kamehameha_meter", 2, Integer.MAX_VALUE) && b.targetWithin(0.0D, 10.0D, false)) {
         b.play("aw_jump_back_to_back_kamehameha");
      }

      if (!b.in("kamehameha_meter", 2, Integer.MAX_VALUE) && !b.targetWithin(0.0D, 10.0D, false)) {
         b.play("aw_kamehameha");
      }

      if (b.in("kamehameha_meter", 2, Integer.MAX_VALUE)) {
         b.play("aw_kamehameha");
      }

   }

   private static void fx_aw_jump_back_off_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
   }

   private static void fx_aw_jump_back_off_leaf_11_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.073D, -0.626D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_jump_back_off_leaf_12_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.073D, -0.001D);
      }

      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/aw/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("aw_jump_back_to_back_kamehameha");
      }

   }

   private static void fx_aw_light_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_aw_light_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_light_leaf_7_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_aw_light_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_aw_light2_leaf_15_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_light2_leaf_27_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_light2_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.aw.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_light2_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_light2_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_leaf_53_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_light2_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_aw_light2_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_aw_light2_teleport_out_leaf_15_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 3.0D, 5.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_27_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -3.0D, 3.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_aw_light2_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.aw.gael.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_light2_teleport_out_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 6.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_49_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_53_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/teleport");
   }

   private static void fx_aw_light2_teleport_out_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_aw_light2_teleport_out_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_aw_lightning_jump_leaf_0_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_lightning_jump_teleport_out");
      }

   }

   private static void fx_aw_lightning_jump_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_leaf_1_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("aw_lightning_jump");
      }

   }

   private static void fx_aw_lightning_jump_leaf_20_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_lightning_jump_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_aw_lightning_jump_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_leaf_31_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 9);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_lightning_jump_off_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 12.0D, 12.0D);
   }

   private static void fx_aw_lightning_jump_off_leaf_63_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
      b.fn("te/aw/lightning_rain_start");
   }

   private static void fx_aw_lightning_jump_off_leaf_64_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_65_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_66_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_67_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_68_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_69_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_70_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_71_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_72_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_off_leaf_73_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.set("teleport_boolean", 0);
      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 0.0D, -5.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 0.0D, -5.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 0.0D, 5.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_20_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_31_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 9);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_lightning_jump_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_12_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_20_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_aw_lightning_jump_teleport_out_leaf_31_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 9);
      b.fn("te/teleport");
   }

   private static void fx_aw_nameless2_leaf_36_effects_0(CinderScript b) {
      b.tpLocal(-12.5D, 0.0D, 13.5D);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_nameless_off_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
   }

   private static void fx_aw_nameless_off_leaf_13_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.938D, 0.012D, 0.0D);
      }

      b.sound("slb.aw.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_nameless_off_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-2.134D, 0.026D, 0.0D);
      }

   }

   private static void fx_aw_nameless_off_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.714D, 0.009D, 0.0D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_aw_nameless_off_leaf_25_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_nameless_off_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_aw_nameless_off_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.088D, 3.453D);
      }

      b.sound("slb.aw.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_nameless_off_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.001D, 0.207D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_aw_nameless_off_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.002D, 0.183D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/aw/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_nameless_off_leaf_36_effects_0(CinderScript b) {
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_nameless_old_tp_commands_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-1.067D, 0.026D, 0.0D);
      }

   }

   private static void fx_aw_nameless_old_tp_commands_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_aw_nameless_old_tp_commands_leaf_36_effects_0(CinderScript b) {
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_nameless_recovery_leaf_20_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, -0.75D);
      b.play("aw_recovery_to_backwards");
   }

   private static void fx_aw_nameless_recovery_to_walking_leaf_20_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, -0.75D);
      b.play("aw_recovery_to_walking");
   }

   private static void fx_aw_phase_change_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.set("movement_mode", 2);
      b.pauseClip("aw_backwards");
      b.sound("slb.aw.phase_change.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.stopSound("record", "slb.aw.music.1");
      b.sound("slb.aw.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
   }

   private static void fx_aw_phase_change_leaf_202_effects_0(CinderScript b) {
      b.set("boss_health", 900);
      b.sound("slb.aw.phase_change.6", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_phase_change_leaf_284_effects_0(CinderScript b) {
      b.sound("slb.aw.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("aw_phase_change/leaf_284_effects_0");
      b.cue("aw_phase_change/leaf_284_effects_0");
      b.cue("aw_phase_change/leaf_284_effects_0");
   }

   private static void fx_aw_phase_change_leaf_285_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 12.0D, 12.0D);
   }

   private static void fx_aw_phase_change_leaf_331_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 12);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
      b.fn("te/aw/lightning_rain_start");
   }

   private static void fx_aw_phase_change_leaf_332_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_333_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_334_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_335_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_336_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_337_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_338_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_339_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_340_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_341_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change_leaf_351_effects_0(CinderScript b) {
      b.set("boss_phase_change", 0);
      b.set("boss_phase", 2);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_phase_change2_leaf_0_effects_0(CinderScript b) {
      b.set("boss_phase", 2);
      b.removeTag("phase_change");
      b.pauseClip("backwards");
   }

   private static void fx_aw_phase_change2_leaf_285_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 7.0D, 7.0D);
   }

   private static void fx_aw_phase_change2_leaf_331_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 4.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_aw_phase_change2_leaf_332_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_333_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_334_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_335_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_336_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_337_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_338_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_339_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_340_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_phase_change2_leaf_341_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_aw_recovery_to_backwards_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_aw_recovery_to_backwards_leaf_5_effects_0(CinderScript b) {
      b.play("aw_backwards");
      b.set("current_animation", 2);
      b.set("movement_mode", 3);
   }

   private static void fx_aw_recovery_to_idle_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_aw_recovery_to_idle_leaf_5_effects_0(CinderScript b) {
      b.fn("te/boss_reset");
      b.play("aw_idle");
   }

   private static void fx_aw_recovery_to_running_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_aw_recovery_to_walking_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_aw_recovery_to_walking_leaf_5_effects_0(CinderScript b) {
      b.play("aw_walking");
      b.set("current_animation", 2);
      b.set("movement_mode", 1);
   }

   private static void fx_aw_running_leaf_0_effects_0(CinderScript b) {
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
      if (b.in("abyss_watcher_number", 1, 1) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 2, 2) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(true);
      }

      if (b.in("abyss_watcher_number", 3, 3) && !b.targetWithin(0.1D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

   }

   private static void fx_aw_running_leaf_12_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_running_leaf_3_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_running_leaf_6_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_running_leaf_9_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_running_to_backwards_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_running");
      b.set("current_animation", 2);
      b.set("movement_mode", 3);
      b.set("range_decider_mode", 0);
      b.set("combo_meter", 0);
      b.set("damage_taken", 0);
      b.set("recovery_meter", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_spawning_leaf_80_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.any(Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator"))) {
         b.set("detection_number", 1);
      }

      b.cue("aw_spawning/leaf_80_effects_0");
      b.cue("aw_spawning/leaf_80_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.fn("te/boss_start");
      }

      if (b.in("detection_number", 0, 0)) {
         b.play("recovery_to_idle");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_spawning2_leaf_80_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.any(Sel.players().dist(0.0D, 50.0D).gm("!creative").gm("!spectator"))) {
         b.set("detection_number", 1);
      }

      b.cue("aw_spawning2/leaf_80_effects_0");
      b.cue("aw_spawning2/leaf_80_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.fn("te/boss_start");
      }

      if (b.in("detection_number", 0, 0)) {
         b.play("recovery_to_idle");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_thrust_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_thrust_leaf_13_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_thrust_leaf_2_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_thrust_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_aw_thrust_leaf_8_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/aw/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_thrust2_leaf_13_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 13.5D);
      b.set("current_animation", 9);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_thrust3_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_aw_thrust3_leaf_13_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_aw_thrust3_leaf_2_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_aw_thrust3_leaf_6_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_aw_thrust3_leaf_8_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/aw/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_aw_walking_leaf_0_effects_0(CinderScript b) {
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

      b.set("detection_number", 0);
      if (b.get("boss_health") < b.get("recovery_health")) {
         b.set("detection_number", 1);
      }

      if (b.chance(0.5D)) {
         b.set("detection_number", 2);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("walking_teleport_out");
      }

      if (b.in("detection_number", 2, 2)) {
         b.play("walking_teleport_out");
      }

      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_aw_walking_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_15_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 2)) {
         b.pauseClip("aw_walking");
      }

      b.set("detection_number", 0);
   }

   private static void fx_aw_walking_leaf_24_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_33_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_aw_walking_leaf_7_effects_0(CinderScript b) {
      b.set("current_animation", 3);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/aw/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/aw/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/aw/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/aw/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_backwards_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
   }

   private static void fx_backwards_leaf_16_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_leaf_1_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_leaf_24_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_leaf_34_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_leaf_35_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      b.cue("backwards/leaf_35_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.set("range_decider_mode", 0);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("backwards_to_malkor_fire_cracks");
      }

      if (b.in("detection_number", 1, 1)) {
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
         b.fn("te/soc/after_attack_close_range");
      }

      if (!b.in("recovery_meter", 2, Integer.MAX_VALUE) && b.in("damage_taken", 1, Integer.MAX_VALUE)) {
         b.fn("te/soc/after_attack_close_range");
      }

      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_backwards_leaf_6_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
   }

   private static void fx_backwards_teleport_out_leaf_1_effects_0(CinderScript b) {
   }

   private static void fx_backwards_to_idle_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", -1);
      b.set("movement_active", 1);
   }

   private static void fx_backwards_to_idle_leaf_36_effects_0(CinderScript b) {
      if (!b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("survival")) && !b.any(Sel.players().limit(1).dist(0.0D, 50.0D).gm("adventure"))) {
         b.fn("te/boss_reset");
      }

   }

   private static void fx_backwards_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_backwards_to_lightning_throw_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.sound("slb.soc.lightning_throw.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_backwards_to_lightning_throw_leaf_35_effects_0(CinderScript b) {
      b.play("backwards");
      b.set("movement_mode", 3);
   }

   private static void fx_backwards_to_malkor_fire_cracks_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
   }

   private static void fx_backwards_to_malkor_fire_cracks_leaf_13_effects_0(CinderScript b) {
      b.fn("te/soc/damage/light");
      b.cue("backwards_to_malkor_fire_cracks/leaf_13_effects_0");
   }

   private static void fx_backwards_to_malkor_fire_cracks_leaf_33_effects_0(CinderScript b) {
      b.fn("te/soc/damage/heavy");
      b.cue("backwards_to_malkor_fire_cracks/leaf_33_effects_0");
   }

   private static void fx_backwards_to_malkor_fire_cracks_leaf_55_effects_0(CinderScript b) {
      b.play("backwards");
      b.set("movement_mode", 3);
      b.addTag("used_fire_cracks");
   }

   private static void fx_backwards_to_running_leaf_0_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
   }

   private static void fx_death_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.death.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_death_leaf_145_effects_0(CinderScript b) {
      b.cue("death/leaf_145_effects_0");
      b.cue("death/leaf_145_effects_0");
      b.play("phase_change_walking");
      b.cue("death/leaf_145_effects_0");
      b.cue("death/leaf_145_effects_0");
      b.cue("death/leaf_145_effects_0");
      b.cue("death/leaf_145_effects_0");
      b.cue("death/leaf_145_effects_0");
   }

   private static void fx_death_leaf_52_effects_0(CinderScript b) {
      b.sound("slb.soc.death.3", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("death/leaf_52_effects_0");
   }

   private static void fx_death_leaf_80_effects_0(CinderScript b) {
      b.cue("death/leaf_80_effects_0");
      b.cue("death/leaf_80_effects_0");
   }

   private static void fx_death_leaf_85_effects_0(CinderScript b) {
      b.set("cutscene_timer", 2000);
      b.stopSound("record", "");
      b.sound("slb.te.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
   }

   private static void fx_death2_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.death.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.voice", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("detection_number", 1, 1)) {
         b.sound("slb.aw.jump.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
      }

      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_jump_attack_2");
      }

   }

   private static void fx_gael_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.aw.jump.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerLocal(0.0D, -4.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerLocal(0.0D, -4.0D, 2.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerLocal(0.0D, -4.0D, 2.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_gael_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("gael");
      }

      b.set("detection_number", 0);
   }

   private static void fx_gael_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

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
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_gael_leaf_2_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 6.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 6.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 6.0D);
      }

   }

   private static void fx_gael_off_leaf_0_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("gael_teleport_out");
      }

      b.sound("slb.soc.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_off_leaf_1_effects_0(CinderScript b) {
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("gael");
      }

   }

   private static void fx_gael_off_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("current_animation", 8);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 2.0D);
   }

   private static void fx_gael_off_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.set("jump_animation", 0);
   }

   private static void fx_gael_off_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_2_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
   }

   private static void fx_gael_off_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_off_leaf_50_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.fn("te/soc/damage/gael");
      }

      if (!b.in("boss_phase", 2, 2) && b.in("boss_phase", 1, 1)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.75D, 300);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.atTarget(0.0D, 0.0D, -2.0D, () -> b.fn("te/soc/summon_instant_lightning"));
      }

      b.sound("slb.soc.fire", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_off_leaf_66_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_gael_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.gael.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("jump_animation", 1);
      b.set("teleport_boolean", 0);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 3.0D, -5.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 3.0D, -5.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 3.0D, 5.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_gael_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_gael_teleport_in_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("current_animation", 8);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 2.0D);
   }

   private static void fx_gael_teleport_in_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.set("jump_animation", 0);
   }

   private static void fx_gael_teleport_in_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_in_leaf_55_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.fn("te/soc/damage/gael");
      }

      if (!b.in("boss_phase", 2, 2) && b.in("boss_phase", 1, 1)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.75D, 300);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.atTarget(0.0D, 0.0D, -2.0D, () -> b.fn("te/soc/summon_instant_lightning"));
      }

      b.sound("slb.soc.fire", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_gael_teleport_in_leaf_71_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_gael_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
   }

   private static void fx_gael_teleport_out_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 2.0D);
   }

   private static void fx_gael_teleport_out_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_gael_teleport_out_leaf_47_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_gael_teleport_out_leaf_50_effects_0(CinderScript b) {
      if (b.in("boss_phase", 1, 1)) {
         b.fn("te/soc/damage/gael");
      }

      if (!b.in("boss_phase", 2, 2) && b.in("boss_phase", 1, 1)) {
         b.particle("flame", false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.75D, 300);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.atTarget(0.0D, 0.0D, -2.0D, () -> b.fn("te/soc/summon_instant_lightning"));
      }

      b.sound("slb.soc.fire", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gael_teleport_out_leaf_62_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_gael_teleport_out_leaf_66_effects_0(CinderScript b) {
      b.fn("te/teleport");
   }

   private static void fx_gael_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_gael_to_running_leaf_11_effects_0(CinderScript b) {
      b.play("running");
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gigant_lightning_bolt_leaf_55_effects_0(CinderScript b) {
      b.addTag("boss_phase_2");
      b.fn("te/summon_big_fire_pillar");
   }

   private static void fx_gigant_lightning_bolt_leaf_80_effects_0(CinderScript b) {
      b.set("phase_two_music", 1);
      b.stopSound("record", "");
      b.sound("slb.te.music.3", "record", 75.0D, 0.0D, 10.0F, 1.0F);
      b.set("music_timer", 3160);
   }

   private static void fx_gigant_lightning_bolt_leaf_81_effects_0(CinderScript b) {
      b.cue("gigant_lightning_bolt/leaf_81_effects_0");
      b.cue("gigant_lightning_bolt/leaf_81_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 0);
      b.set("clock_mode", 3);
      b.rngArg("in", 100);
      b.rngArg("in1", 200);
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_gigant_lightning_bolt_leaf_82_effects_0(CinderScript b) {
      b.cue("gigant_lightning_bolt/leaf_82_effects_0");
      b.cue("gigant_lightning_bolt/leaf_82_effects_0");
   }

   private static void fx_gigant_lightning_bolt_leaf_84_effects_0(CinderScript b) {
      b.cue("gigant_lightning_bolt/leaf_84_effects_0");
   }

   private static void fx_gigant_lightning_bolt2_leaf_140_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
   }

   private static void fx_gigant_lightning_bolt2_leaf_243_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
      b.fn("te/soc/lightning_rain_start");
   }

   private static void fx_gigant_lightning_bolt2_leaf_287_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_gigant_lightning_bolt_off_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.phase_change.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_gigant_lightning_bolt_off_leaf_135_effects_0(CinderScript b) {
      b.tpToRandomFighter();
   }

   private static void fx_gigant_lightning_bolt_off_leaf_140_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
      b.fn("te/soc/lightning_rain_start");
      b.set("movement_mode", 4);
   }

   private static void fx_gigant_lightning_bolt_off_leaf_180_effects_0(CinderScript b) {
      b.sound("slb.soc.lightning_charge.1", "hostile", 200.0D, 50.0D, 10.0F, 1.0F);
      b.sound("slb.lothran.player_light_wave", "hostile", 200.0D, 50.0D, 7.0F, 1.0F);
      b.rngArg("in", 1);
      b.rngArg("in1", 5);
      b.rngRange();
      b.set("nl_special_attack_element", b.rngOut());
      if (b.in("nl_special_attack_element", 1, 1)) {
         b.variant("holy");
      }

      if (b.in("nl_special_attack_element", 2, 2)) {
         b.variant("fire");
      }

      if (b.in("nl_special_attack_element", 3, 3)) {
         b.variant("poison");
      }

      if (b.in("nl_special_attack_element", 4, 4)) {
         b.variant("slowness");
      }

      if (b.in("nl_special_attack_element", 5, 5)) {
         b.variant("weakness");
      }

   }

   private static void fx_gigant_lightning_bolt_off_leaf_243_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
      b.fn("te/soc/lightning_rain_start");
      b.cue("gigant_lightning_bolt_off/leaf_243_effects_0");
      b.cue("gigant_lightning_bolt_off/leaf_243_effects_0");
      b.set("boss_phase_change", 0);
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
   }

   private static void fx_gigant_lightning_bolt_off_leaf_287_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_gigant_lightning_bolt_off_leaf_43_effects_0(CinderScript b) {
      b.set("boss_phase_change", 2);
      b.cue("gigant_lightning_bolt_off/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt_off/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt_off/leaf_43_effects_0");
      b.cue("gigant_lightning_bolt_off/leaf_43_effects_0");
   }

   private static void fx_heavy_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      b.set("movement_mode", 2);
      if (b.chance(0.33D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("heavy_alternative");
      }

   }

   private static void fx_heavy_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("heavy");
      }

      b.set("detection_number", 0);
   }

   private static void fx_heavy_leaf_25_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_heavy_leaf_33_effects_0(CinderScript b) {
   }

   private static void fx_heavy_leaf_34_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_heavy_leaf_39_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.75D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_heavy_combo2_part2");
      }

   }

   private static void fx_heavy_leaf_40_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("heavy");
      }

      b.set("detection_number", 0);
   }

   private static void fx_heavy_leaf_41_effects_0(CinderScript b) {
      b.set("current_animation", 5);
      b.set("previous_attack_animation", 5);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_heavy_alternative_leaf_18_effects_0(CinderScript b) {
      b.fn("te/soc/damage/heavy");
      b.set("obstacle_detection", 2);
   }

   private static void fx_heavy_alternative_leaf_1_effects_0(CinderScript b) {
      b.set("current_animation", 4);
      b.sub("combo_meter", 1);
   }

   private static void fx_heavy_alternative_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, -1.083D);
      }

      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_heavy_alternative_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.001D, 0.0D, -0.249D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_heavy_alternative_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.001D, 0.0D, -0.211D);
      }

      b.set("current_animation", 0);
      b.fn("te/soc/jump_back_attack_decider");
   }

   private static void fx_heavy_backflip2_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, 1.083D);
      }

      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/soc/jump_back_attack_decider");
      }

      if (b.in("current_animation", 11, 11)) {
         b.play("jump_back_to_back_kamehameha");
      }

   }

   private static void fx_heavy_backflip_teleport_out_leaf_13_effects_0(CinderScript b) {
      b.sound("slb.soc.heavy.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_heavy_backflip_teleport_out_leaf_18_effects_0(CinderScript b) {
      b.fn("te/soc/damage/heavy");
      b.set("obstacle_detection", 2);
   }

   private static void fx_heavy_backflip_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.set("current_animation", 4);
      b.sub("combo_meter", 1);
   }

   private static void fx_heavy_backflip_teleport_out_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, -1.083D);
      }

      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_heavy_backflip_teleport_out_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.001D, 0.0D, -0.249D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_heavy_backflip_teleport_out_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.001D, 0.0D, -0.211D);
      }

      b.set("current_animation", 0);
      b.fn("te/teleport");
   }

   private static void fx_heavy_off_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("heavy_teleport_out");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("heavy_backflip");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("heavy_backflip_teleport_out");
      }

   }

   private static void fx_heavy_off_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 0, 0) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("heavy");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.pauseClip("heavy");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("heavy");
      }

      b.set("detection_number", 0);
   }

   private static void fx_heavy_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.set("teleport_boolean", 0);
      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 0.0D, -3.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 0.0D, -3.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 0.0D, 3.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_heavy_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_heavy_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_heavy_teleport_out_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_heavy_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.pauseClip("aw_heavy");
      b.pauseClip("heavy");
      b.pauseClip("aw_heavy2");
      b.pauseClip("aw_heavy2_teleport_out");
   }

   private static void fx_heavy_teleport_out_leaf_26_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_heavy_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_idle_to_running_leaf_2_effects_0(CinderScript b) {
      b.set("range_decider_mode", 1);
      b.play("running");
   }

   private static void fx_intro_cutscene_leaf_109_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_116_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_127_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_135_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_145_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_152_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_163_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_171_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_181_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_188_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_199_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_207_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_217_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_224_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_235_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_243_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_253_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_260_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_271_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_279_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_289_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_297_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_307_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_315_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_325_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_332_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_343_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_351_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_361_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_368_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_379_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_387_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_397_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_404_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_40_effects_0(CinderScript b) {
      b.cue("intro_cutscene/leaf_40_effects_0");
      b.cue("intro_cutscene/leaf_40_effects_0");
      b.cue("intro_cutscene/leaf_40_effects_0");
      b.cue("intro_cutscene/leaf_40_effects_0");
   }

   private static void fx_intro_cutscene_leaf_415_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_423_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_433_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_440_effects_0(CinderScript b) {
      b.play("walking_to_running");
      b.set("movement_mode", 1);
      b.set("range_decider_mode", 1);
   }

   private static void fx_intro_cutscene_leaf_80_effects_0(CinderScript b) {
      b.set("movement_active", 1);
      b.set("movement_mode", 10);
      b.addTag("aura");
   }

   private static void fx_intro_cutscene_leaf_91_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_leaf_99_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_101_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_119_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_127_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_137_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_144_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_155_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_163_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_173_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_180_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_191_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_199_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_209_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_220_effects_0(CinderScript b) {
      b.cue("intro_cutscene_old/leaf_220_effects_0");
      b.cue("intro_cutscene_old/leaf_220_effects_0");
      b.cue("intro_cutscene_old/leaf_220_effects_0");
      b.cue("intro_cutscene_old/leaf_220_effects_0");
   }

   private static void fx_intro_cutscene_old_leaf_227_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_235_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_245_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_252_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_263_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_271_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_281_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_288_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_299_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_307_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_317_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_335_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_343_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_353_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_360_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_36_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_371_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_379_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_389_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_396_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_407_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_415_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_425_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_432_effects_0(CinderScript b) {
      b.play("walking_to_running");
      b.set("movement_mode", 1);
      b.set("range_decider_mode", 1);
   }

   private static void fx_intro_cutscene_old_leaf_47_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_55_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_65_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_72_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_83_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old_leaf_91_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_0_effects_0(CinderScript b) {
      b.cue("intro_cutscene_old2/leaf_0_effects_0");
      b.cue("intro_cutscene_old2/leaf_0_effects_0");
      b.cue("intro_cutscene_old2/leaf_0_effects_0");
      b.cue("intro_cutscene_old2/leaf_0_effects_0");
   }

   private static void fx_intro_cutscene_old2_leaf_101_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_108_effects_0(CinderScript b) {
      b.play("walking_to_running");
      b.set("movement_mode", 1);
      b.set("range_decider_mode", 1);
   }

   private static void fx_intro_cutscene_old2_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_36_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_47_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_55_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_65_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_72_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_83_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_intro_cutscene_old2_leaf_91_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.set("jump_animation", 0);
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

      b.fn("te/soc/jump_back_attack_decider");
   }

   private static void fx_jump_back2_leaf_12_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, -10.6718D);
      if (!b.in("current_animation", 11, 11)) {
         b.fn("te/soc/jump_back_attack_decider");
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

   private static void fx_jump_back_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_jump_back_to_malkor_fire_cracks_combo_leaf_14_effects_0(CinderScript b) {
      b.fn("te/soc/damage/light");
      b.cue("jump_back_to_malkor_fire_cracks_combo/leaf_14_effects_0");
   }

   private static void fx_jump_back_to_malkor_fire_cracks_combo_leaf_34_effects_0(CinderScript b) {
      b.fn("te/soc/damage/heavy");
      b.cue("jump_back_to_malkor_fire_cracks_combo/leaf_34_effects_0");
   }

   private static void fx_jump_back_to_malkor_fire_cracks_combo_leaf_46_effects_0(CinderScript b) {
      b.set("current_animation", 6);
      b.set("previous_attack_animation", 6);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_12_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_18_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 8);
      b.set("timeskip_timer", 300);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_21_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_24_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_27_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_30_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.fn("te/recursive_timeskip");
      b.play("malkor_running_sideways_part2");
   }

   private static void fx_jump_back_to_running_sideways_part1_leaf_9_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_kamehameha_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 5);
      b.set("kamehameha_meter", 0);
      b.sound("slb.soc.kamehameha.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_kamehameha_leaf_101_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.addTag("kamehameha_orbs");
      b.fn("te/soc/orb/summon");
      b.removeTag("kamehameha_orbs");
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_kamehameha2_leaf_100_effects_0(CinderScript b) {
      b.fn("te/soc/orb/summon");
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_light_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.33D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("light_alternative");
      }

      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_light_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_light_leaf_37_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.targetWithin(3.0D, 15.0D, false)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_light_combo_part2");
      }

   }

   private static void fx_light_leaf_38_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_light_leaf_39_effects_0(CinderScript b) {
      if (b.in("detection_number", 0, 0)) {
         b.set("current_animation", 6);
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("previous_attack_animation", 6);
      }

      if (b.in("detection_number", 0, 0)) {
         b.fn("te/soc/combo_meter_check");
      }

   }

   private static void fx_light_leaf_7_effects_0(CinderScript b) {
   }

   private static void fx_light_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_light_alternative_leaf_11_effects_0(CinderScript b) {
      b.set("current_animation", 4);
      b.sub("combo_meter", 1);
   }

   private static void fx_light_alternative_leaf_28_effects_0(CinderScript b) {
      b.fn("te/soc/damage/heavy");
      b.set("obstacle_detection", 2);
   }

   private static void fx_light_alternative_leaf_38_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.036D, -0.534D, -1.083D);
      }

      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_light_alternative_leaf_41_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.001D, 0.0D, -0.249D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_light_alternative_leaf_42_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.001D, 0.0D, -0.211D);
      }

      b.set("current_animation", 0);
      b.fn("te/soc/jump_back_attack_decider");
   }

   private static void fx_light_alternative_leaf_7_effects_0(CinderScript b) {
   }

   private static void fx_light_alternative_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_light_alternative_old_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_light_alternative_old_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_light_alternative_old_leaf_22_effects_0(CinderScript b) {
      b.set("obstacle_detection", 2);
      b.set("jump_animation", 0);
   }

   private static void fx_light_alternative_old_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.218D, 0.886D);
      }

      b.fn("te/soc/damage/heavy");
   }

   private static void fx_light_alternative_old_leaf_33_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.073D, 0.626D);
      }

      b.set("movement_mode", 11);
   }

   private static void fx_light_alternative_old_leaf_40_effects_0(CinderScript b) {
      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("movement_mode", 0);
   }

   private static void fx_light_alternative_old_leaf_42_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, -6.25D);
      }

   }

   private static void fx_light_alternative_old_leaf_46_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, -0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_light_alternative_old_leaf_48_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, -0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_light_alternative_old_leaf_53_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_light_alternative_old_leaf_7_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_light_alternative_old_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_light_off_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.light.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("light_teleport_out");
      }

   }

   private static void fx_light_teleport_out_leaf_11_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_light_teleport_out_leaf_2_effects_0(CinderScript b) {
      b.sound("slb.soc.light.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_light_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_lightning_catch_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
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
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_lightning_catch2_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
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
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_lightning_catch3_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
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
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_lightning_catch5_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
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
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_lightning_catch_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.set("movement_mode", 2);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 8.0D);
      b.sound("slb.soc.lightning_jump.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_lightning_catch_teleport_out_leaf_29_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_lightning_catch_teleport_out_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
   }

   private static void fx_lightning_catch_teleport_out_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_39_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_40_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_41_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_53_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_lightning_catch_teleport_out_leaf_57_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/teleport");
   }

   private static void fx_lightning_jump_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 2);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 12.0D, 12.0D);
   }

   private static void fx_lightning_jump_leaf_63_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 6.0D);
      b.set("movement_mode", 0);
      b.fn("te/soc/lightning_rain_start");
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

   private static void fx_lightning_jump_recovery_leaf_20_effects_0(CinderScript b) {
      b.play("recovery_to_backwards");
      b.tpLocal(0.0D, 0.0D, -0.6875D);
      b.cue("lightning_jump_recovery/leaf_20_effects_0");
   }

   private static void fx_lightning_jump_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_lightning_smash_leaf_0_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.5D) && b.targetWithin(5.0D, 50.0D, true)) {
         b.set("detection_number", 1);
      }

      if (b.in("teleport_meter", 3, Integer.MAX_VALUE) && b.in("detection_number", 0, 0)) {
         b.play("lightning_smash_teleport_out");
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("lightning_smash3");
      }

   }

   private static void fx_lightning_smash_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("lightning_smash");
      }

      if (b.in("teleport_meter", 3, Integer.MAX_VALUE) && b.in("detection_number", 0, 0)) {
         b.pauseClip("lightning_smash");
      }

      b.set("detection_number", 0);
   }

   private static void fx_lightning_smash_leaf_40_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash2_leaf_40_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash3_leaf_35_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 1);
      b.set("current_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 5.0D, 5.0D);
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_lightning_smash3_leaf_56_effects_0(CinderScript b) {
      b.set("current_animation", 13);
      b.set("jump_to_marker", 1);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 3.0D);
      b.set("movement_mode", 2);
      b.sound("slb.soc.phase_change.3", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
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

      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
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

   private static void fx_lightning_smash_teleport_out_leaf_40_effects_0(CinderScript b) {
      b.effectRig("slb_te_lightning");
      b.effectPlayNearest("slb_te_lightning", "gigant_lightning");
   }

   private static void fx_lightning_smash_teleport_out_leaf_63_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_lightning_smash_teleport_out_leaf_78_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_lightning_smash_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_malkor_heavy_combo2_part1_leaf_10_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_malkor_heavy_combo2_part1_leaf_11_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_malkor_heavy_combo2_part1_leaf_22_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_malkor_heavy_combo2_part1_leaf_23_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_malkor_heavy_combo2_part2_leaf_10_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_heavy_combo2_part2_leaf_12_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_malkor_heavy_combo2_part2_leaf_16_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_malkor_heavy_combo2_part2_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_malkor_heavy_combo2_part2_leaf_22_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_heavy_combo2_part3");
      }

   }

   private static void fx_malkor_heavy_combo2_part2_leaf_23_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("malkor_heavy_combo2_part2");
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("current_animation", 10);
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("previous_attack_animation", 10);
      }

      if (b.in("detection_number", 0, 0)) {
         b.fn("te/soc/combo_meter_check");
      }

      b.set("detection_number", 0);
   }

   private static void fx_malkor_heavy_combo2_part3_leaf_10_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.sound("slb.aw.thrust.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_heavy_combo2_part3_leaf_12_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.1562D, 6.25D);
      }

   }

   private static void fx_malkor_heavy_combo2_part3_leaf_16_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.005D, 0.1875D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sweep");
      }

   }

   private static void fx_malkor_heavy_combo2_part3_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0018D, 0.1375D);
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_malkor_heavy_combo2_part3_leaf_23_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_malkor_heavy_combo2_part4_leaf_10_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_malkor_heavy_combo2_part4_leaf_11_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_malkor_heavy_combo2_part4_leaf_22_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_malkor_heavy_combo2_part4_leaf_23_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_malkor_jump_attack_2_leaf_14_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("current_animation", 8);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 5.0D);
      }

      b.set("movement_mode", 0);
   }

   private static void fx_malkor_jump_attack_2_leaf_15_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.aw.gael.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_jump_attack_2_leaf_16_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_17_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_18_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_19_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_2_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 3);
      b.set("current_animation", 0);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 5.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFromTarget(0.0D, 0.0D, 4.0D, 5.0D);
      }

   }

   private static void fx_malkor_jump_attack_2_leaf_40_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/soc/combo_meter_check");
      b.particle("block:deepslate_bricks", true, -0.5D, 0.0D, 2.0D, 1.0D, 0.0D, 1.0D, 1.0D, 15);
   }

   private static void fx_malkor_light_combo_part1_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_malkor_light_combo_part1_leaf_30_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", Integer.MIN_VALUE, 2)) {
         b.play("aw_light2");
      }

      if (b.in("detection_number", 1, 1) && b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("aw_light2_teleport_out");
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_31_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("aw_light");
      }

      b.set("detection_number", 0);
   }

   private static void fx_malkor_light_combo_part1_leaf_35_effects_0(CinderScript b) {
      b.set("movement_mode", 7);
      b.sound("slb.aw.roll.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_light_combo_part1_leaf_36_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 0.05D);
      b.pauseClip("aw_gael");
      b.pauseClip("aw_gael2");
      b.pauseClip("aw_gael_teleport_out");
   }

   private static void fx_malkor_light_combo_part1_leaf_49_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 0);
   }

   private static void fx_malkor_light_combo_part1_leaf_50_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_51_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_52_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_53_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.fn("te/aw/damage/lightning_jump");
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_slash");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectRig("slb_te_fire_effect"));
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 7.0D, () -> b.effectPlayNearest("slb_te_fire_effect", "fire_strike"));
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_54_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_55_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_56_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_57_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_58_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_59_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_62_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/aw/combo_meter_check");
   }

   private static void fx_malkor_light_combo_part1_leaf_7_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2)) {
         b.effectRig("slb_te_fire_effect");
      }

      if (b.in("boss_phase", 2, 2)) {
         b.effectPlayNearest("slb_te_fire_effect", "fire_sword");
      }

   }

   private static void fx_malkor_light_combo_part1_leaf_8_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_malkor_light_combo_part2_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
   }

   private static void fx_malkor_light_combo_part2_leaf_19_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
   }

   private static void fx_malkor_light_combo_part2_leaf_20_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_21_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.fn("te/aw/damage/lightning_jump");
   }

   private static void fx_malkor_light_combo_part2_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.at(0.0D, 0.0D, 6.0D, () -> b.fn("te/summon_small_fire_pillar"));
   }

   private static void fx_malkor_light_combo_part2_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_malkor_light_combo_part2_leaf_32_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 10);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_malkor_light_combo_part2_leaf_5_effects_0(CinderScript b) {
      b.set("movement_mode", 7);
      b.sound("slb.aw.roll.1", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_light_combo_part2_leaf_6_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 0.05D);
   }

   private static void fx_malkor_running_sideways_loop_leaf_0_effects_0(CinderScript b) {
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

   private static void fx_malkor_running_sideways_loop_leaf_1_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.in("boss_phase", 2, 2) && b.chance(0.5D) && b.any(Sel.players().dist(10.0D, 50.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 13, 13).nearest1())) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1) && b.chance(0.75D) && b.any(Sel.players().dist(0.0D, 30.0D).gm("!creative").gm("!spectator").score("in_boss_fight", 13, 13).nearest1())) {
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

   private static void fx_malkor_running_sideways_loop_leaf_3_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_malkor_running_sideways_loop_leaf_6_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_malkor_running_sideways_loop_leaf_9_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_malkor_running_sideways_part2_leaf_0_effects_0(CinderScript b) {
      b.cue("malkor_running_sideways_part2/leaf_0_effects_0");
   }

   private static void fx_malkor_running_sideways_part2_leaf_12_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_running_sideways_part2_leaf_15_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_running_sideways_part2_leaf_18_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_running_sideways_part2_leaf_1_effects_0(CinderScript b) {
      b.cue("malkor_running_sideways_part2/leaf_1_effects_0");
      b.cue("malkor_running_sideways_part2/leaf_1_effects_0");
   }

   private static void fx_malkor_running_sideways_part2_leaf_21_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_running_sideways_part2_leaf_24_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.play("timeskip_jump");
   }

   private static void fx_malkor_running_sideways_part2_leaf_3_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("malkor_running_sideways_part2/leaf_3_effects_0");
   }

   private static void fx_malkor_running_sideways_part2_leaf_6_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_running_sideways_part2_leaf_9_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_malkor_time_erase_part1_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("nameless_teleport_out");
      }

   }

   private static void fx_malkor_time_erase_part1_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("nameless");
      }

      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-2.134D, 0.026D, 0.0D);
      }

   }

   private static void fx_nameless_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.play("nameless_teleport_out");
      }

   }

   private static void fx_nameless_leaf_13_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.938D, 0.012D, 0.0D);
      }

      b.sound("slb.soc.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_nameless_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("teleport_meter", 3, Integer.MAX_VALUE)) {
         b.pauseClip("nameless");
      }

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

      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/soc/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_leaf_36_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_nameless2_leaf_36_effects_0(CinderScript b) {
      b.tpLocal(-12.5D, 0.0D, 13.5D);
      b.fn("te/soc/combo_meter_check");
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
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_nameless_recovery_leaf_20_effects_0(CinderScript b) {
      b.play("recovery_to_backwards");
      b.tpLocal(0.0D, 0.0D, -0.75D);
      b.cue("nameless_recovery/leaf_20_effects_0");
   }

   private static void fx_nameless_teleport_in_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
      b.sound("slb.soc.abyss.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

      b.set("teleport_boolean", 0);
      if (b.chance(0.5D)) {
         b.targetScoreIfVoid(0.0D, 0.0D, -10.0D, "voids", "teleport_boolean", 1);
      }

      if (b.in("teleport_boolean", 1, 1)) {
         b.tpFromTarget(0.0D, 0.0D, -10.0D);
      }

      if (b.in("teleport_boolean", 0, 0)) {
         b.tpFromTarget(0.0D, 0.0D, 10.0D);
      }

      b.faceTargetYaw();
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("teleport_boolean", 0);
   }

   private static void fx_nameless_teleport_in_leaf_13_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.938D, 0.012D, 0.0D);
      }

      b.sound("slb.soc.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_nameless_teleport_in_leaf_16_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.832D, 0.011D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_nameless_teleport_in_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-2.134D, 0.026D, 0.0D);
      }

   }

   private static void fx_nameless_teleport_in_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.714D, 0.009D, 0.0D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_nameless_teleport_in_leaf_25_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_teleport_in_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_nameless_teleport_in_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.088D, 3.453D);
      }

      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_nameless_teleport_in_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.001D, 0.207D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_nameless_teleport_in_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.002D, 0.183D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/soc/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_teleport_in_leaf_36_effects_0(CinderScript b) {
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_nameless_teleport_in_leaf_5_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-1.628D, 0.02D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_nameless_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.set("obstacle_detection", 3);
   }

   private static void fx_nameless_teleport_out_leaf_13_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.938D, 0.012D, 0.0D);
      }

      b.sound("slb.soc.thrust.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_nameless_teleport_out_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.802D, 0.01D, 0.0D);
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_nameless_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-2.134D, 0.026D, 0.0D);
      }

   }

   private static void fx_nameless_teleport_out_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(-0.714D, 0.009D, 0.0D);
      }

      b.set("obstacle_detection", 0);
   }

   private static void fx_nameless_teleport_out_leaf_25_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_nameless_teleport_out_leaf_26_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.set("damage_mode", 2);
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.156D, 6.25D);
      }

   }

   private static void fx_nameless_teleport_out_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, -0.088D, 3.453D);
      }

      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_nameless_teleport_out_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.001D, 0.207D);
      }

      b.set("damage_mode", 0);
      b.resetHits(50.0D);
   }

   private static void fx_nameless_teleport_out_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.002D, 0.183D);
      }

      if (b.in("boss_phase", 2, 2)) {
         b.at(0.0D, 0.0D, 5.0D, () -> b.fn("te/soc/summon_delayed_lightning"));
      }

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_nameless_teleport_out_leaf_36_effects_0(CinderScript b) {
      b.fn("te/teleport");
   }

   private static void fx_nameless_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_old_backwards_to_idle_leaf_5_effects_0(CinderScript b) {
      b.fn("te/boss_reset");
      b.play("idle");
   }

   private static void fx_phase_change_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.set("current_animation", 12);
      b.set("previous_attack_animation", 12);
      b.set("movement_mode", 2);
      b.pauseClip("backwards");
      b.sound("slb.soc.phase_change.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.stopSound("record", "slb.soc.music.1");
      b.sound("slb.soc.music.2", "record", 75.0D, 0.0D, 10.0F, 1.0F);
   }

   private static void fx_phase_change_leaf_202_effects_0(CinderScript b) {
      b.set("boss_health", 900);
      b.sound("slb.soc.phase_change.6", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_phase_change_leaf_284_effects_0(CinderScript b) {
      b.sound("slb.soc.lightning_jump.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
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
      b.fn("te/soc/lightning_rain_start");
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
      b.fn("te/soc/combo_meter_check");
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
      b.set("detection_number", 0);
      if (b.in("boss_phase", 2, 2) && !b.hasTag("boss_phase_2") && b.in("boss_health", 1, Integer.MAX_VALUE) && b.get("boss_health") <= b.get("final_boss_attack_health")) {
         b.set("detection_number", 1);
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

   private static void fx_recovery_to_walking_leaf_5_effects_0(CinderScript b) {
      b.play("walking");
      b.set("current_animation", 2);
      b.set("movement_mode", 1);
   }

   private static void fx_reset_to_idle_leaf_0_effects_0(CinderScript b) {
      b.cue("reset_to_idle/leaf_0_effects_0");
      b.cue("reset_to_idle/leaf_0_effects_0");
   }

   private static void fx_reset_to_idle_leaf_1_effects_0(CinderScript b) {
      b.addTag("reset");
      b.cue("reset_to_idle/leaf_1_effects_0");
      b.removeTag("reset");
      b.cue("reset_to_idle/leaf_1_effects_0");
      b.cue("reset_to_idle/leaf_1_effects_0");
      b.cue("reset_to_idle/leaf_1_effects_0");
      b.cue("reset_to_idle/leaf_1_effects_0");
   }

   private static void fx_reset_to_idle_leaf_2_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_reset_to_idle_leaf_3_effects_0(CinderScript b) {
      b.cue("reset_to_idle/leaf_3_effects_0");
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

   private static void fx_running_leaf_3_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_running_leaf_6_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_running_leaf_9_effects_0(CinderScript b) {
      b.sound("slb.soc.running", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_running_teleport_out_leaf_0_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

   }

   private static void fx_running_teleport_out_leaf_15_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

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

   private static void fx_running_to_lightning_jump_leaf_5_effects_0(CinderScript b) {
      if (!b.in("cutscene_timer", -1, -1)) {
         b.play("lightning_jump");
      }

      if (b.in("cutscene_timer", -1, -1)) {
         b.play("special_attack");
      }

   }

   private static void fx_running_to_lightning_throw_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 2);
      b.sound("slb.soc.lightning_throw.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_running_to_lightning_throw_leaf_30_effects_0(CinderScript b) {
      b.play("running");
      if (!b.targetWithin(0.0D, 50.0D, false)) {
         b.pickRandomTarget(false);
      }

      b.set("range_decider_mode", 1);
      b.set("movement_mode", 1);
   }

   private static void fx_scream_leaf_0_effects_0(CinderScript b) {
      b.set("movement_mode", 0);
      b.sound("slb.soc.lightning_throw.1", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_scream_leaf_126_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("scream/leaf_126_effects_0");
   }

   private static void fx_scream_leaf_12_effects_0(CinderScript b) {
      b.cue("scream/leaf_12_effects_0");
      b.cue("scream/leaf_12_effects_0");
      b.cue("scream/leaf_12_effects_0");
   }

   private static void fx_scream_leaf_134_effects_0(CinderScript b) {
      b.play("aw_backwards");
      b.set("movement_mode", 3);
   }

   private static void fx_scream_leaf_7_effects_0(CinderScript b) {
      b.sound("slb.soc.death.2", "hostile", 100.0D, 0.0D, 5.0F, 0.75F);
      b.fn("te/night_orbs/start");
   }

   private static void fx_special_attack_leaf_0_effects_0(CinderScript b) {
      b.cue("special_attack/leaf_0_effects_0");
      b.sound("slb.lothran.player_light_wave", "hostile", 200.0D, 0.0D, 7.0F, 0.75F);
      b.removeTag("nl_play_phase_3_ost");
      b.set("current_animation", 20);
      b.set("movement_mode", 2);
   }

   private static void fx_special_attack_leaf_14_effects_0(CinderScript b) {
      b.sound("slb.soc.lightning_jump.2", "hostile", 200.0D, 0.0D, 10.0F, 0.75F);
      b.set("boss_phase", 2);
   }

   private static void fx_special_attack_leaf_18_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 2);
      b.set("current_animation", 0);
      b.cue("special_attack/leaf_18_effects_0");
      b.cue("special_attack/leaf_18_effects_0");
   }

   private static void fx_special_attack_leaf_1_effects_0(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 5);
      b.rngRange();
      b.set("nl_special_attack_element", b.rngOut());
      if (b.in("nl_special_attack_element", 1, 1)) {
         b.variant("holy");
      }

      if (b.in("nl_special_attack_element", 2, 2)) {
         b.variant("fire");
      }

      if (b.in("nl_special_attack_element", 3, 3)) {
         b.variant("poison");
      }

      if (b.in("nl_special_attack_element", 4, 4)) {
         b.variant("slowness");
      }

      if (b.in("nl_special_attack_element", 5, 5)) {
         b.variant("weakness");
      }

   }

   private static void fx_special_attack_leaf_63_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 30.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_special_attack_leaf_64_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_65_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_66_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_67_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_68_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_69_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_70_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.lothran.player_light_wave", "hostile", 200.0D, 0.0D, 7.0F, 0.75F);
   }

   private static void fx_special_attack_leaf_71_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_72_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_leaf_73_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_0_effects_0(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 5);
      b.rngRange();
      b.set("nl_special_attack_element", b.rngOut());
      if (b.in("nl_special_attack_element", 1, 1)) {
         b.variant("holy");
      }

      if (b.in("nl_special_attack_element", 2, 2)) {
         b.variant("fire");
      }

      if (b.in("nl_special_attack_element", 3, 3)) {
         b.variant("poison");
      }

      if (b.in("nl_special_attack_element", 4, 4)) {
         b.variant("slowness");
      }

      if (b.in("nl_special_attack_element", 5, 5)) {
         b.variant("weakness");
      }

      b.sound("slb.soc.lightning_jump.2", "hostile", 75.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_special_attack_follow_up_leaf_1_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 2);
      b.set("current_animation", 0);
      b.cue("special_attack_follow_up/leaf_1_effects_0");
      b.cue("special_attack_follow_up/leaf_1_effects_0");
   }

   private static void fx_special_attack_follow_up_leaf_28_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 30.0D);
      b.set("movement_mode", 0);
      b.sound("slb.lothran.player_light_wave", "hostile", 200.0D, 0.0D, 7.0F, 0.75F);
   }

   private static void fx_special_attack_follow_up_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_0_effects_0(CinderScript b) {
      b.rngArg("in", 1);
      b.rngArg("in1", 5);
      b.rngRange();
      b.set("nl_special_attack_element", b.rngOut());
      if (b.in("nl_special_attack_element", 1, 1)) {
         b.variant("holy");
      }

      if (b.in("nl_special_attack_element", 2, 2)) {
         b.variant("fire");
      }

      if (b.in("nl_special_attack_element", 3, 3)) {
         b.variant("poison");
      }

      if (b.in("nl_special_attack_element", 4, 4)) {
         b.variant("slowness");
      }

      if (b.in("nl_special_attack_element", 5, 5)) {
         b.variant("weakness");
      }

      b.sound("slb.soc.lightning_jump.2", "hostile", 75.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_special_attack_follow_up2_leaf_1_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 2);
      b.set("current_animation", 0);
      b.cue("special_attack_follow_up2/leaf_1_effects_0");
      b.cue("special_attack_follow_up2/leaf_1_effects_0");
   }

   private static void fx_special_attack_follow_up2_leaf_28_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("jump_animation", 0);
      b.jumpMarkerFromTarget(0.0D, 0.0D, 0.0D, 30.0D);
      b.set("movement_mode", 0);
   }

   private static void fx_special_attack_follow_up2_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_32_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_33_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_34_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_35_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_36_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_37_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_38_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_special_attack_follow_up2_leaf_48_effects_0(CinderScript b) {
      b.set("current_animation", 12);
      b.set("cutscene_timer", 750);
      b.fn("te/soc/combo_meter_check");
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("default");
      }

   }

   private static void fx_spinning_leaf_5_effects_0(CinderScript b) {
      b.cue("spinning/leaf_5_effects_0");
      b.sound("fa.lothran.swing", "voice", 50.0D, 0.0D, 3.0F, 1.0F);
   }

   private static void fx_thrust_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.soc.thrust.2", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
   }

   private static void fx_thrust_leaf_13_effects_0(CinderScript b) {
      b.set("current_animation", 10);
      b.set("previous_attack_animation", 10);
      b.fn("te/soc/combo_meter_check");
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

      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
   }

   private static void fx_thrust2_leaf_13_effects_0(CinderScript b) {
      b.tpLocal(0.0D, 0.0D, 13.5D);
      b.set("current_animation", 9);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_timeskip_gael_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_gael/leaf_0_effects_0");
      b.cue("timeskip_gael/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 2);
      b.rngArg("in", 200);
      b.rngArg("in1", 300);
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_timeskip_gael_leaf_1_effects_0(CinderScript b) {
      b.cue("timeskip_gael/leaf_1_effects_0");
      b.cue("timeskip_gael/leaf_1_effects_0");
      b.cue("timeskip_gael/leaf_1_effects_0");
   }

   private static void fx_timeskip_gael_leaf_21_effects_0(CinderScript b) {
      b.set("jump_to_marker", 1);
      b.set("movement_mode", 0);
      b.set("current_animation", 8);
      if (b.in("abyss_watcher_number", 1, 1)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 4.0D);
      }

      if (b.in("abyss_watcher_number", 2, 2)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 4.0D);
      }

      if (b.in("abyss_watcher_number", 3, 3)) {
         b.jumpMarkerFacingTarget(0.0D, 0.0D, -4.0D, 4.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_22_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.sound("slb.aw.gael.2", "hostile", 200.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_gael_leaf_23_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_24_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_25_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_26_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_27_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_28_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_29_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_2_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_gael_leaf_30_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

   }

   private static void fx_timeskip_gael_leaf_31_effects_0(CinderScript b) {
      if (b.isVoid(false, 0.0D, -0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, -0.1D, 0.0D);
      }

      if (!b.isVoid(false, 0.0D, 0.1D, 0.0D, "voids")) {
         b.tpRel(0.0D, 0.1D, 0.0D);
      }

      b.set("jump_animation", 0);
   }

   private static void fx_timeskip_gael_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_gael/leaf_3_effects_0");
      b.cue("timeskip_gael/leaf_3_effects_0");
   }

   private static void fx_timeskip_gael_leaf_47_effects_0(CinderScript b) {
      b.set("current_animation", 8);
      b.set("previous_attack_animation", 8);
      b.fn("te/soc/combo_meter_check");
      b.particle("block:deepslate_bricks", true, -0.5D, 0.0D, 2.0D, 1.0D, 0.0D, 1.0D, 1.0D, 15);
   }

   private static void fx_timeskip_heavy_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_heavy/leaf_0_effects_0");
      b.cue("timeskip_heavy/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.rngArg("in", 300);
      b.rngArg("in1", 400);
      b.set("jump_animation", 0);
      b.pauseClip("gael_recovery");
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_timeskip_heavy_leaf_1_effects_0(CinderScript b) {
      b.cue("timeskip_heavy/leaf_1_effects_0");
      b.pauseClip("gael_recovery");
      b.cue("timeskip_heavy/leaf_1_effects_0");
      b.cue("timeskip_heavy/leaf_1_effects_0");
   }

   private static void fx_timeskip_heavy_leaf_21_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_heavy_leaf_25_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_heavy_leaf_2_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_heavy_leaf_33_effects_0(CinderScript b) {
   }

   private static void fx_timeskip_heavy_leaf_34_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_timeskip_heavy_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_heavy/leaf_3_effects_0");
      b.set("movement_mode", 2);
      b.cue("timeskip_heavy/leaf_3_effects_0");
   }

   private static void fx_timeskip_heavy_leaf_40_effects_0(CinderScript b) {
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_heavy_combo2_part2");
      }

   }

   private static void fx_timeskip_heavy_leaf_41_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("heavy");
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("current_animation", 5);
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("previous_attack_animation", 5);
      }

      if (b.in("detection_number", 0, 0)) {
         b.fn("te/soc/combo_meter_check");
      }

      b.set("detection_number", 0);
   }

   private static void fx_timeskip_jump_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_jump/leaf_0_effects_0");
      b.cue("timeskip_jump/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 0);
      b.set("clock_mode", 3);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("timeskip_jump3");
      }

   }

   private static void fx_timeskip_jump_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.cue("timeskip_jump/leaf_18_effects_0");
   }

   private static void fx_timeskip_jump_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

   }

   private static void fx_timeskip_jump_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_timeskip_jump_leaf_21_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_timeskip_jump_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.501D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_timeskip_jump_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

      b.set("clock_mode", 4);
   }

   private static void fx_timeskip_jump_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_timeskip_jump_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_2_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

      b.set("detection_number", 0);
   }

   private static void fx_timeskip_jump_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.set("movement_mode", 11);
      b.resetHits(50.0D);
   }

   private static void fx_timeskip_jump_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_jump/leaf_3_effects_0");
      b.set("timeskip_timer", 400);
      b.cue("timeskip_jump/leaf_3_effects_0");
      b.cue("timeskip_jump/leaf_3_effects_0");
   }

   private static void fx_timeskip_jump_leaf_46_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 0);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_47_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.714D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_timeskip_jump_leaf_48_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.914D);
      }

   }

   private static void fx_timeskip_jump_leaf_49_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -2.067D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_4_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_jump_leaf_52_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -2.776D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_53_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -3.154D);
      }

   }

   private static void fx_timeskip_jump_leaf_54_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -3.595D);
      }

      b.set("clock_mode", 1);
   }

   private static void fx_timeskip_jump_leaf_55_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -4.257D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_56_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.555D);
      }

   }

   private static void fx_timeskip_jump_leaf_57_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.507D);
      }

      b.set("clock_mode", 1);
   }

   private static void fx_timeskip_jump_leaf_58_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.704D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_leaf_5_effects_0(CinderScript b) {
      b.cue("timeskip_jump/leaf_5_effects_0");
      b.cue("timeskip_jump/leaf_5_effects_0");
   }

   private static void fx_timeskip_jump_leaf_60_effects_0(CinderScript b) {
      b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.cue("timeskip_jump/leaf_60_effects_0");
   }

   private static void fx_timeskip_jump_leaf_61_effects_0(CinderScript b) {
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("timeskip_jump/leaf_61_effects_0");
   }

   private static void fx_timeskip_jump_leaf_92_effects_0(CinderScript b) {
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("clock_mode", 1);
      b.set("timeskip_timer", 100);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_timeskip_jump2_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_jump2/leaf_0_effects_0");
      b.cue("timeskip_jump2/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 0);
      b.set("clock_mode", 3);
      b.set("detection_number", 0);
      if (b.chance(0.5D)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("timeskip_jump3");
      }

   }

   private static void fx_timeskip_jump2_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.cue("timeskip_jump2/leaf_18_effects_0");
   }

   private static void fx_timeskip_jump2_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

   }

   private static void fx_timeskip_jump2_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_timeskip_jump2_leaf_21_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_timeskip_jump2_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.501D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_timeskip_jump2_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

      b.set("clock_mode", 4);
   }

   private static void fx_timeskip_jump2_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_timeskip_jump2_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_2_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

      b.set("detection_number", 0);
   }

   private static void fx_timeskip_jump2_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.set("movement_mode", 11);
      b.resetHits(50.0D);
   }

   private static void fx_timeskip_jump2_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_jump2/leaf_3_effects_0");
      b.set("timeskip_timer", 400);
      b.cue("timeskip_jump2/leaf_3_effects_0");
      b.cue("timeskip_jump2/leaf_3_effects_0");
   }

   private static void fx_timeskip_jump2_leaf_46_effects_0(CinderScript b) {
      b.set("obstacle_detection", 5);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 0);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_47_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.714D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
   }

   private static void fx_timeskip_jump2_leaf_48_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.914D);
      }

   }

   private static void fx_timeskip_jump2_leaf_49_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -2.067D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_4_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_jump2_leaf_52_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -2.776D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_53_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -3.154D);
      }

   }

   private static void fx_timeskip_jump2_leaf_54_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -3.595D);
      }

      b.set("clock_mode", 1);
   }

   private static void fx_timeskip_jump2_leaf_55_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -4.257D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_56_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.555D);
      }

   }

   private static void fx_timeskip_jump2_leaf_57_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.507D);
      }

      b.set("clock_mode", 1);
   }

   private static void fx_timeskip_jump2_leaf_58_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.704D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump2_leaf_5_effects_0(CinderScript b) {
      b.cue("timeskip_jump2/leaf_5_effects_0");
      b.cue("timeskip_jump2/leaf_5_effects_0");
   }

   private static void fx_timeskip_jump2_leaf_60_effects_0(CinderScript b) {
      b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.cue("timeskip_jump2/leaf_60_effects_0");
   }

   private static void fx_timeskip_jump2_leaf_61_effects_0(CinderScript b) {
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("timeskip_jump2/leaf_61_effects_0");
   }

   private static void fx_timeskip_jump2_leaf_92_effects_0(CinderScript b) {
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("clock_mode", 1);
      b.set("timeskip_timer", 100);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_timeskip_jump3_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_jump3/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 0);
      b.set("clock_mode", 3);
      b.rngArg("in", 100);
      b.rngArg("in1", 200);
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_timeskip_jump3_leaf_100_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_101_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_102_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_103_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_104_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_105_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_106_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_107_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_108_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_109_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_110_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("obstacle_detection", 5);
      b.set("movement_mode", 0);
      b.set("clock_mode", 1);
   }

   private static void fx_timeskip_jump3_leaf_111_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_112_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_113_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_114_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_115_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_116_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_117_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_118_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_119_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_120_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_121_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_122_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_123_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_124_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_125_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_127_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.294D);
      }

   }

   private static void fx_timeskip_jump3_leaf_128_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_129_effects_0(CinderScript b) {
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("timeskip_jump3/leaf_129_effects_0");
   }

   private static void fx_timeskip_jump3_leaf_160_effects_0(CinderScript b) {
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("clock_mode", 1);
      b.set("timeskip_timer", 100);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_timeskip_jump3_leaf_16_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.cue("timeskip_jump3/leaf_16_effects_0");
   }

   private static void fx_timeskip_jump3_leaf_17_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_18_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_timeskip_jump3_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_timeskip_jump3_leaf_1_effects_0(CinderScript b) {
      b.cue("timeskip_jump3/leaf_1_effects_0");
      b.set("timeskip_timer", 600);
      b.cue("timeskip_jump3/leaf_1_effects_0");
      b.cue("timeskip_jump3/leaf_1_effects_0");
   }

   private static void fx_timeskip_jump3_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.501D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_timeskip_jump3_leaf_23_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

      b.set("clock_mode", 4);
   }

   private static void fx_timeskip_jump3_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_timeskip_jump3_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_29_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_2_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
      b.pauseClip("timeskip_jump");
   }

   private static void fx_timeskip_jump3_leaf_30_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.set("movement_mode", 11);
      b.resetHits(50.0D);
   }

   private static void fx_timeskip_jump3_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_jump3/leaf_3_effects_0");
      b.cue("timeskip_jump3/leaf_3_effects_0");
   }

   private static void fx_timeskip_jump3_leaf_44_effects_0(CinderScript b) {
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.set("movement_mode", 12);
      b.set("damage_mode", 3);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_45_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.143D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_46_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.276D);
      }

   }

   private static void fx_timeskip_jump3_leaf_47_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.378D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_48_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_50_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_51_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_52_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.set("clock_mode", 4);
   }

   private static void fx_timeskip_jump3_leaf_53_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_54_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_55_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_56_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_57_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_58_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_59_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_60_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_61_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_62_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_63_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_64_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_65_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_66_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_67_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_68_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_69_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_70_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_71_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_72_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_73_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_74_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_75_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_76_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_77_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_78_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_79_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_80_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_81_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_82_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_83_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_84_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_85_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_86_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_87_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_88_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_89_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_90_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_91_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_92_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_93_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_94_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_95_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_96_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_97_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump3_leaf_98_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump3_leaf_99_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, -1.5D);
      }

   }

   private static void fx_timeskip_jump_off_leaf_0_effects_0(CinderScript b) {
      b.play("timeskip_jump2");
   }

   private static void fx_timeskip_jump_off_leaf_18_effects_0(CinderScript b) {
      b.set("obstacle_detection", 1);
      b.set("movement_active", 1);
      b.set("jump_animation", 0);
      b.cue("timeskip_jump_off/leaf_18_effects_0");
   }

   private static void fx_timeskip_jump_off_leaf_19_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.143D);
      }

      b.set("movement_mode", 0);
      b.set("damage_mode", 1);
      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_off_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

   }

   private static void fx_timeskip_jump_off_leaf_20_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.276D);
      }

   }

   private static void fx_timeskip_jump_off_leaf_21_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.378D);
      }

   }

   private static void fx_timeskip_jump_off_leaf_22_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.501D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_off_leaf_24_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.851D);
      }

   }

   private static void fx_timeskip_jump_off_leaf_25_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.103D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_off_leaf_26_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.397D);
      }

      b.set("clock_mode", 4);
   }

   private static void fx_timeskip_jump_off_leaf_27_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 2.838D);
      }

   }

   private static void fx_timeskip_jump_off_leaf_28_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.037D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_off_leaf_2_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump2");
      }

      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("timeskip_jump");
      }

   }

   private static void fx_timeskip_jump_off_leaf_31_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.294D);
      }

      b.sound("slb.te.small_fire_burst", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_timeskip_jump_off_leaf_32_effects_0(CinderScript b) {
      if (b.in("movement_active", 1, 1)) {
         b.tpLocal(0.0D, 0.0D, 1.152D);
      }

      b.set("damage_mode", 0);
      b.set("obstacle_detection", 0);
      b.set("movement_active", 1);
      b.resetHits(50.0D);
   }

   private static void fx_timeskip_jump_off_leaf_33_effects_0(CinderScript b) {
      b.sound("slb.soc.breathing", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.cue("timeskip_jump_off/leaf_33_effects_0");
   }

   private static void fx_timeskip_jump_off_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_jump_off/leaf_3_effects_0");
      b.cue("timeskip_jump_off/leaf_3_effects_0");
      b.set("damage_mode", 0);
      b.set("jump_animation", 1);
      b.set("movement_mode", 0);
      b.set("clock_mode", 3);
      b.rngArg("in", 100);
      b.rngArg("in1", 200);
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_timeskip_jump_off_leaf_4_effects_0(CinderScript b) {
      b.cue("timeskip_jump_off/leaf_4_effects_0");
      b.set("timeskip_timer", 200);
      b.cue("timeskip_jump_off/leaf_4_effects_0");
      b.cue("timeskip_jump_off/leaf_4_effects_0");
   }

   private static void fx_timeskip_jump_off_leaf_54_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 180.0D, 0.0D, false);
      b.set("current_animation", 7);
      b.set("previous_attack_animation", 7);
      b.set("clock_mode", 1);
      b.fn("te/soc/combo_meter_check");
   }

   private static void fx_timeskip_jump_off_leaf_5_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_jump_off_leaf_6_effects_0(CinderScript b) {
      b.cue("timeskip_jump_off/leaf_6_effects_0");
      b.cue("timeskip_jump_off/leaf_6_effects_0");
   }

   private static void fx_timeskip_light_leaf_0_effects_0(CinderScript b) {
      b.cue("timeskip_light/leaf_0_effects_0");
      b.cue("timeskip_light/leaf_0_effects_0");
      b.set("damage_mode", 0);
      b.rngArg("in", 300);
      b.rngArg("in1", 400);
      b.set("jump_animation", 0);
      b.pauseClip("gael_recovery");
      b.rngRange();
      b.set("timeskip_timer", b.rngOut());
   }

   private static void fx_timeskip_light_leaf_18_effects_0(CinderScript b) {
   }

   private static void fx_timeskip_light_leaf_19_effects_0(CinderScript b) {
      b.fn("te/aw/damage/light");
   }

   private static void fx_timeskip_light_leaf_1_effects_0(CinderScript b) {
      b.cue("timeskip_light/leaf_1_effects_0");
      b.pauseClip("gael_recovery");
      b.cue("timeskip_light/leaf_1_effects_0");
      b.cue("timeskip_light/leaf_1_effects_0");
   }

   private static void fx_timeskip_light_leaf_2_effects_0(CinderScript b) {
      b.tpTurn(false, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, true);
      b.fn("te/pause_all_recovery");
   }

   private static void fx_timeskip_light_leaf_3_effects_0(CinderScript b) {
      b.cue("timeskip_light/leaf_3_effects_0");
      b.set("movement_mode", 2);
      b.cue("timeskip_light/leaf_3_effects_0");
   }

   private static void fx_timeskip_light_leaf_49_effects_0(CinderScript b) {
      b.sound("slb.aw.light", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.set("detection_number", 0);
      if (b.targetWithin(3.0D, 15.0D, false)) {
         b.set("detection_number", 1);
      }

      if (b.in("detection_number", 1, 1)) {
         b.play("malkor_light_combo_part2");
      }

   }

   private static void fx_timeskip_light_leaf_50_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 1)) {
         b.pauseClip("light");
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("current_animation", 6);
      }

      if (b.in("detection_number", 0, 0)) {
         b.set("previous_attack_animation", 6);
      }

      if (b.in("detection_number", 0, 0)) {
         b.fn("te/soc/combo_meter_check");
      }

      b.set("detection_number", 0);
   }

   private static void fx_walking_leaf_0_effects_0(CinderScript b) {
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

      b.set("detection_number", 0);
      if (b.get("boss_health") < b.get("recovery_health")) {
         b.set("detection_number", 1);
      }

      b.cue("walking/leaf_0_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.play("walking_teleport_out");
      }

      if (b.in("detection_number", 2, 2)) {
         b.play("walking_teleport_out");
      }

      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_walking_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_15_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 2)) {
         b.pauseClip("walking");
      }

      b.set("detection_number", 0);
   }

   private static void fx_walking_leaf_22_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_26_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_32_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_leaf_7_effects_0(CinderScript b) {
      b.set("current_animation", 3);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_0_effects_0(CinderScript b) {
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

      b.set("detection_number", 0);
      if (b.get("boss_health") < b.get("recovery_health")) {
         b.set("detection_number", 1);
      }

      b.cue("walking2/leaf_0_effects_0");
      if (b.in("detection_number", 1, 1)) {
         b.play("walking_teleport_out");
      }

      if (b.in("detection_number", 2, 2)) {
         b.play("walking_teleport_out");
      }

      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
   }

   private static void fx_walking2_leaf_11_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_15_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_1_effects_0(CinderScript b) {
      if (b.in("detection_number", 1, 2)) {
         b.pauseClip("walking");
      }

      b.set("detection_number", 0);
   }

   private static void fx_walking2_leaf_22_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_26_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_29_effects_0(CinderScript b) {
      b.sound("slb.soc.armor", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_32_effects_0(CinderScript b) {
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking2_leaf_7_effects_0(CinderScript b) {
      b.set("current_animation", 3);
      if (b.in("range_decider_mode", 1, 1)) {
         b.fn("te/soc/mid_range_decider");
      }

      if (b.in("range_decider_mode", 1, 1) && b.in("range_type", 2, 2)) {
         b.fn("te/soc/attack_type_decider");
      }

      if (b.in("range_decider_mode", 2, 2)) {
         b.fn("te/soc/running_close_range_decider");
      }

      if (b.in("range_decider_mode", 2, 2) && b.in("range_type", 1, 1)) {
         b.fn("te/soc/close_range_attack_decider");
      }

      if (b.in("range_decider_mode", 1, 2) && b.in("range_type", 1, 2)) {
         b.set("range_decider_mode", 0);
      }

   }

   private static void fx_walking_teleport_out_leaf_0_effects_0(CinderScript b) {
      b.sound("slb.lothran.teleport.in", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.pauseClip("walking");
      b.pauseClip("aw_walking");
   }

   private static void fx_walking_teleport_out_leaf_15_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_no_sword_effect");
      }

   }

   private static void fx_walking_teleport_out_leaf_19_effects_0(CinderScript b) {
      b.sound("slb.soc.walking", "hostile", 50.0D, 0.0D, 3.0F, 0.9F);
      b.fn("te/teleport");
   }

   private static void fx_walking_teleport_out_leaf_1_effects_0(CinderScript b) {
      b.set("range_decider_mode", 0);
      b.pauseClip("walking");
      b.pauseClip("aw_walking");
      b.set("detection_number", 0);
   }

   private static void fx_walking_teleport_out_leaf_2_effects_0(CinderScript b) {
      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 1, 1)) {
         b.variant("teleport_circle_lightning_sword");
      }

      if (b.in("boss_phase", 2, 2) && b.in("boss_mode", 2, 2)) {
         b.variant("teleport_circle_fire_sword");
      }

      if (b.in("boss_phase", 1, 1)) {
         b.variant("teleport_circle_no_sword_effect");
      }

      b.removeTag("aura");
   }

   private static void fx_walking_to_running_leaf_5_effects_0(CinderScript b) {
      b.set("boss_phase", 2);
      b.play("running");
   }
}
