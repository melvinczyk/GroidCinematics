# Calamity animation audit (tools/kotm_anim_audit.py)

## anglopine: 26 clips in the json, 14 played by its code, 8 findings
- LONG `attack2` (AnglopineEntity.java:216) clip 29t, move 12t: cut at 41%
- STILL `attack2` (AnglopineEntity.java:216) max swing 0.0
- STILL `roar` (AnglopineEntity.java:412) max swing 0.0
- STILL `attack2` (AnglopineEntity.java:420) max swing 0.0
- STILL `attack3` (AnglopineEntity.java:435) max swing 0.0
- STILL `transform_roll` (AnglopineEntity.java:456) max swing 0.0
- STILL `transform_monster` (AnglopineEntity.java:498) max swing 0.0
- STILL `attack3` (AnglopineEntity.java:532) max swing 0.0

## anguirus: 26 clips in the json, 15 played by its code, 1 findings
- SHORT `attack2` (AnguirusEntity.java:423) clip 15t, move 31t: freezes 15t

## caligan: 39 clips in the json, 7 played by its code, 0 findings

## dragan: 35 clips in the json, 10 played by its code, 3 findings
- LONG `blocking_stop` (DraganEntity.java:528) clip 80t, move 20t: cut at 25%
- STILL `blocking_stop` (DraganEntity.java:528) max swing 0.0
- STILL `roar` (DraganEntity.java:543) max swing 0.0

## fishnectra: 20 clips in the json, 10 played by its code, 0 findings

## grugantuar: 34 clips in the json, 15 played by its code, 1 findings
- STILL `k_siege_fire` (GrugantuarEntity.java:637) max swing 4.3

## grumpzilla: 23 clips in the json, 9 played by its code, 5 findings
- STILL `roar` (GrumpzillaEntity.java:266) max swing 0.0
- STILL `roar` (GrumpzillaEntity.java:485) max swing 0.0
- STILL `roar` (GrumpzillaEntity.java:562) max swing 0.0
- STILL `roar` (GrumpzillaEntity.java:573) max swing 0.0
- SHARED `roar` (GrumpzillaEntity.java:266, GrumpzillaEntity.java:485, GrumpzillaEntity.java:562,) 4 plays

## jetoxuwar: 27 clips in the json, 11 played by its code, 0 findings

## kinghog: 34 clips in the json, 18 played by its code, 6 findings
- STILL `attack_3` (KinghogEntity.java:146) max swing 0.0
- STILL `attack_3` (KinghogEntity.java:203) max swing 0.0
- STILL `attack_3` (KinghogEntity.java:737) max swing 0.0
- STILL `ferral` (KinghogEntity.java:750) max swing 0.0
- STILL `ferral` (KinghogEntity.java:768) max swing 0.0
- STILL `ferral` (KinghogEntity.java:776) max swing 0.0

## lucimus: 24 clips in the json, 8 played by its code, 1 findings
- LONG `i_roar` (LucimusEntity.java:180) clip 120t, move 50t: cut at 41%

## nectra: 24 clips in the json, 9 played by its code, 0 findings

## nostarion: 20 clips in the json, 13 played by its code, 0 findings

## skewdan: 36 clips in the json, 7 played by its code, 0 findings

## titanosalmon: 23 clips in the json, 11 played by its code, 0 findings

## titanoserpant: 38 clips in the json, 6 played by its code, 0 findings

## vissiyah: 37 clips in the json, 16 played by its code, 8 findings
- LONG `roar` (VissiyahEntity.java:291) clip 160t, move 20t: cut at 12%
- LONG `k_breath` (VissiyahEntity.java:359) clip 92t, move 24t: cut at 26%
- LONG `roar` (VissiyahEntity.java:455) clip 160t, move 40t: cut at 25%
- MISSING `k_lunge` (VissiyahPhase.java:132) 
- MISSING `k_lunge` (VissiyahPhase.java:191) 
- MISSING `k_cast` (VissiyahPhase.java:192) 
- MISSING `k_dive` (VissiyahPhase.java:254) 
- MISSING `k_dive` (VissiyahPhase.java:255) 

