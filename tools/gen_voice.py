#!/usr/bin/env python3.11
"""The bosses' spoken lines.

Every line in LINES is voiced, processed into the boss's voice, and written as
  assets/groidcinematics/sounds/voice/<boss>/<line>.ogg     the take
  assets/groidcinematics/sounds.json                         event voice.<boss>.<line>
  assets/groidcinematics/lang/en_us.json                     cine.groidcinematics.<boss>.<line> (the subtitle)
  assets/groidcinematics/voice/<boss>.json                   each line's length in ticks and loudness per tick
The scenes lay their beats out from voice/<boss>.json (server and client alike), so a retaken line moves
everything after it: build, then the scene is in step with the new take.

Engines
  say    a stock macOS voice, pitched and treated per boss (Ignis, until there is a recording of him to clone). Off macOS
         these lines are left as built (only their subtitles and sound events are refreshed).
  clone  the boss's own voice, cloned on this machine's GPU (tools/voice_clone.py: Qwen3-TTS Base, Whisper, the reference
         lifted out of his mod's own lines by demucs). Each line is directed (its mood: DIRECTION), TAKES takes are made,
         the best is picked (said right, in his voice, not cut off: pick_take), then treated and built. Takes are cached in
         tools/.cache/voice/<boss>/: a line is only taken again when its text or direction changes, or with --redo.

  python3.11 tools/gen_voice.py ignis [line]                             say (macOS)
  tools/.cache/venv/Scripts/python tools/gen_voice.py helvar [line]      clone (Windows + CUDA)
  tools/.cache/venv/Scripts/python tools/gen_voice.py helvar --redo a,b  new takes for these lines
  tools/.cache/venv/Scripts/python tools/gen_voice.py helvar --more a,b  more takes for these lines (new seeds)
  tools/.cache/venv/Scripts/python tools/gen_voice.py helvar --build     rebuild from the cached takes (no GPU)
Needs ffmpeg, numpy, soundfile, librosa, scipy (+ macOS `say` for say; the venv for clone).
"""
import json
import math
import os
import re
import subprocess
import sys
import tempfile

import librosa
import numpy as np
import soundfile
from scipy import signal

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'GroidWorld/src/main/resources/assets/groidcinematics')
SR = 44100

LINES = {
    'ignis': {
        # the Rekindling (the altar summon): the King of the Nether returns after ten thousand years, finds his jailer dead,
        # and comes to take his throne back from the one who sits in it now
        'intro_ashes': 'Who stirs the ashes... of a king?',
        'intro_helvar': "The traitor's candles are cold. Helvar is dead... and it was you who killed him.",
        'intro_dark': 'For ten thousand years, I waited in the dark. And now, the dark... remembers me.',
        'intro_king': 'I am Ignis! King of the Nether! First flame of this world!',
        'intro_domain': 'Every ember. Every ash. Every river of fire... is MINE.',
        'intro_reclaim': 'The traitor is gone, and his throne stands empty. I have come home, to take back my crown.',
        'intro_you': 'And you, little warrior... You stand between a king, and his throne.',
        'intro_rise': 'Draw your blade, challenger! Let the Nether witness my return!',
        'intro_burn': 'Kneel before your king... or burn.',
        # Soulfire (two thirds health)
        'soul_dimmed': 'Do you think the fire of a king... can be dimmed?',
        'soul_behold': 'Behold! The souls the traitor hoarded... burn now for their king!',
        # No Quarter (one third health)
        'berserk_enough': 'Enough!',
        'berserk_cast': 'Away with the shield! Away with honour!',
        'berserk_burn': 'Now you will know... the wrath of a king!',
        # the Extinguished Fire (death)
        'death_quiet': 'A kingdom. A crown. A name. Ten thousand years... and all of it, ash.',
        'death_thanks': 'Visit the potato... and show him a good time.',
    },
    # The Harbinger (lore bible, Harbinger Log: PROTOTYPE 01, PATTERN: WITHER, STABILITY 3%, INSTRUCTION: HOLD): the Builders' unstable
    # copy of the Wither. A machine's flat voice that comes apart when its two instructions fight.
    'harbinger': {
        'scan': 'Scanning.',
        'threat': 'Threat detected.',
        'annihilate': 'Annihilate.',
        'glitch': 'Annihilate. An, an, annihilate. Hold. Annihilate, hold, annihilate, hold hold.',
    },
    # Maledictus (lore: a Builder spirit Helvar sealed in the Frosted Prison, who remembers only him; his own name is scratched out of
    # every tablet). A gruff, hoarse Norse warrior: oath-brother betrayed, a debt of blood. The Rising (the Cursed Tombstone is lit), then his end.
    # The Ancient Remnant (a Titan: it never speaks). Its worshippers do: the Cursed Pharaoh's cult, chanting at the Pharaoh's altar. The first
    # three are the Pharaoh's own inscription (lore bible III.6.6); the cult wants the Titan's deathlessness, and is the first thing it eats.
    'remnant': {
        'wake': 'Wake, Dry One.',
        'house': 'We have built you a house of stone... and filled your bowls with sand, for you eat nothing else.',
        'bones': 'Wake... and remember who raised the bones that guard your sleep.',
        'forever': 'Dry One! Deathless One! Give us your forever!',
        'feed': 'Eat... and let us never die.',
    },
    'maledictus': {
        'mal_cold': 'So many winters... so cold.',
        'mal_helvar': 'Helvar!',
        'mal_notyou': 'You are not him.',
        'mal_dead': 'But I smell his death on your hands. The oath-breaker is dead... and you are the one who killed him.',
        'mal_debt': 'He bound me in ice, and left me with his lie. Now a debt of blood lies between us.',
        'mal_rise': 'Show me the hand that slew him. Draw your weapon, god-killer!',
        'mal_come': 'Come! Let the dead of the frost bear witness!',
        'mal_end1': 'Brother... I kept my oath to you.',
        'mal_end2': 'I only wish... I remembered my name.',
    },
    # Helvar, the Underworld Knight (lore: lore/GROID_LORE_BIBLE.md in the pack, PART III: "a clerk with a sword"). Grave,
    # formal, never raises his voice; the dead are "kept", the living "not yet entered", the Grown "the gardeners", Azazel
    # "my teacher". Every sentence a statement of fact.
    'helvar': {
        # The Ledger (the intro). On his throne, a captive soul in his hand, his ledger open: counting his dead
        'hold': 'Hold still.',
        'farmer': 'A farmer of the river village. Taken three nights ago.',
        'entered': 'Entered.',
        'orion': 'Orion, the Paladin. Mine.',
        # the player has killed both (the user, 2026-10-26): his prisoners, chained for the wars they fought against him; gone from his book
        'x_freed': 'The Enforcer and the Paladin... are gone from my ledger.',
        'champion': 'The Champion of the Lich Prison. Mine.',
        'scylla': 'Scylla of the sea. She sold me her soul to keep the Leviathan asleep. Mine.',
        # a challenger's corpse walks in: the thrown sword
        'another': 'Another one.',
        # he looks down the hall at you: he knew you were coming (the user, 2026-10-26: "he was expecting us... he's been watching us");
        # how he watches is canon: the Sanctums' candles are his, and every undead's soul goes to him (lore bible 6.2, II.6.3)
        'i_there': 'There you are. I have been expecting you.',
        'i_candles': 'Every candle you lit in my Sanctums... I felt it.',
        'i_name': 'Every one of my dead you cut down came home to me... and told me your name.',
        # down from the throne, walking at you
        'you': 'You carry my scrolls. My army was sent to find you.',
        'iam': 'I am Helvar, a knight of the Builders, the cities that ruled this world before you.',
        'azazel': 'Our teacher was Azazel. He showed the cities how to tear the power out of the world, and hold it in stone.',
        'gift': 'To me, he gave a greater gift. I can hold a soul inside its body... and never let it leave.',
        'ignis': 'With it, I took the Nether. Its king, Ignis, crawled home broken from his war on your world... and I put him in chains.',
        'warden': "The cities' own Netherite warden guards his cage. My candles keep him asleep.",
        'kingdom': 'This is my kingdom now. Every soul that dies in it... comes to me.',
        # the Charter (the Netherite Monstrosity wakes, on his old orders)
        'ward_rise': 'Rise, Ward of the Nether. Do your duty, and protect the gate.',
        # the sword in your face
        'throne': 'You want my throne? Then take it...',
        'rest': '...and be entered with the rest.',
        # Not Yet (his first life ends)
        'notyet': 'Not yet.',
        'souls': 'O souls... become my flames once more.',
        # the ledger opened: every soul in it let out, into him
        'x_release': 'Every soul I have ever taken... come back to me.',
        'nothing': 'I told you. Nothing that comes to me ever leaves.',
        # Entered (his death)
        'felt': 'So. This is what they felt.',
        'master': 'Master Azazel... you swore the door would hold.',
        # the Echo (after "Rise": the same body stands again, spectral) and his true death (docs/HELVAR_ENDGAME.md)
        'x_rise': 'Nothing that comes to me ever leaves. Not even me.',
        'x_kingdom': 'No... This was supposed to be MY kingdom!',
        'x_ledger': 'I wrote every name in that book... and not one of them was ever mine.',
        # The Villain (the pack's opening, played on its own: no fight, no hall). Far off in the dark, then his face, then the ledger
        # (one short sentence a line, each its own take with a silence laid between: the old two long lines ran on)
        'v_warn1': 'Mortal.',
        'v_warn2': 'Do not stand in the way of the gods.',
        'v_warn3': 'And what they are owed.',
        'v_claim1': 'Your name will be written in my ledger, mortal.',
        'v_claim2': 'Along with all the rest.',
        # The Watcher (the opening once the Hadean Enforcer is dead): the same cold voice, one short sentence a line
        'w_dead': 'The Enforcer is dead.',
        'w_gate': 'Nine nights he held the gate.',
        'w_cold': 'My candles went cold for a moment.',
        'w_wisps': 'Even my defective wisps went to your side.',
        'w_allow': 'I allowed it to happen.',
        'w_see': 'I see everything. Still.',
        # The Paladin's End (the opening once the Possessed Paladin is dead): from his throne, his memory of the paladin who held his castle
        # against him, killed and sealed in his own armour; then he knows, and you are next
        'w_castle': 'Your castle is mine, paladin. And so are you.',
        'w_armour': 'Now wear your armour. Forever.',
        'w_killed': 'You killed the paladin.',
        'w_page': 'His page in my ledger is empty now.',
        'w_name': 'I will write your name on it.',
        'w_next': 'You are next.',
        # the Possessed Paladin's memory: his verdict on the warden who stood against him
        'p_gate': 'Keep your gate, warden. Forever.',
        # Reign of Helvar's opening titles (docs/HELVAR_OPENING.md): on his dais in the dark, the song's quiet intro; the last line is the spiral
        'g_done': 'I see what you have done.',
        'g_near': 'The time is near.',
        'g_god': 'Are you ready... to fight a god?',
    },
    # The Leviathan (a Titan: it does not speak, the Deep whispers for it, as in Scylla's wake: many cold voices out of the dark water). Short:
    # the user wants little dialogue. The clerk's death breaks his half of Scylla's seal; the Titan comes to take the sea back.
    'leviathan': {
        'wake_clerk': 'The clerk is dead.',
        'wake_seal': 'And his seal dies with him.',
        'wake_tides': 'Ten thousand tides. I counted every one.',
        'wake_sea': 'The sea was mine. It will be mine again.',
        'wake_kneel': 'Every wave will kneel.',
        # the abyss answers its wounds (half health), and its end
        'phase_take': 'Then the sea will take you.',
        'end_return': 'The tide always returns.',
    },
    # Scylla (lore: the ocean's neutral guardian; she traded her soul to Helvar to seal the Leviathan, and has regretted it every day;
    # Captain Cornelia heard the Thing Below and came for the Acropolis). Quiet, gentle, never hurried. The voice under the ice is the
    # Leviathan's pull: whispers.
    'scylla': {
        # the Tide Wakes (the first waking)
        'whisper_fall': 'She will fall. Take it all.',
        'wake_tide': 'The tide told me you were coming.',
        'wake_helvar': 'The clerk is dead. And still, I am not free.',
        'wake_paid': 'It sleeps because I paid. Do not make me pay again.',
        'wake_captain': 'A captain came, with storms in her ears. I sank her ships. I took no joy in it.',
        'wake_rise': 'Then let the tide judge you.',
        # the Tide Rises (two thirds)
        'tide_one': 'The sea does not forget what is done to it.',
        'tide_two': 'Rise! Thunder and tide, answer me!',
        # the Deep Stirs (one third)
        'deep_no': 'No. No... it is stirring.',
        'deep_crack': 'Every wound you give me is a crack in its cage. Stop!',
        'deep_hold': 'I will hold it shut, with my last breath!',
        # Tide Stilled (death)
        'end_ledger': 'Helvar. The ledger is closed. My debt... is paid.',
        'end_sea': 'Keep it sleeping. Please... do not wake it.',
    },
    # The Obliterator (lore: the End's tyrant, jailed in a sea of nothing by the Dragon; the Builders' own gate sealed it; it sent its eyes into
    # the Overworld for a warrior to open that gate, and it waits for the Dragon to die). Not a man: a dark machine voice, slow and flat. Its own
    # words in its mod are "Your Doom Approaches"; the rest are short.
    # The Hadean Enforcer (Hadean Breathe; lore: Ignis's first sword, who held the King's gate against Helvar's insurrection and was kept, not killed,
    # under a blue candle). The Enforcer Altar returns the souls of his fallen legion to him. The mod's own line stays ("Hope you can be reborn in fire.").
    'hadean': {
        # the Last Oath (the altar): the blue candle goes out. Short, one thought a line, so each can be laid on its own beat
        'wake_candle': 'The candle has gone out.',
        'wake_king': 'My king. Is it time?',
        'wake_stranger': 'No. You are not my king.',
        'wake_clerk': "Nor the clerk's.",
        'wake_siege': "The clerk sent his dead against my king's gate.",
        'wake_nights': 'Nine nights, they came.',
        'wake_held': 'Not one of them passed.',
        'wake_broke': 'The clerk could not break me.',
        'wake_kept': 'So he kept me.',
        'wake_sanctum': 'Chained in his Sanctum. Under a treacherous candle.',
        'wake_hold': 'It binds my king. It bound me.',
        'wake_oath': "I swore to stand at my king's side.",
        'wake_fireout': 'Until the fire went out.',
        'wake_notout': 'It has not gone out.',
        'wake_challenge': 'Draw your weapon, stranger.',
        'wake_fire': 'Hope you can be reborn in fire.',
        # the Gate Holds (his end)
        'end_weight': 'There... the weight is gone.',
        'end_gate': 'Tell my king... the gate held.',
        'end_fire': 'Reborn... in fire.',
    },
    'obliterator': {
        # the Titan's end (the Dragon dies): the seal breaks, and it looks at you
        'free_dead': 'The jailer is dead. The gate has no keeper.',
        'free_thanks': 'Thank you for killing the Titan. Now I can roam free.',
        'free_rule': 'The End was never the Dragon\'s. Every island, every walker, every shulker... is mine.',
        'free_see': 'I see all.',
        'free_scan': 'Analysing.',
        'free_weak': 'Flesh. Fragile. And yet it brought down the jailer.',
        'free_mark': 'Marked. You will be found.',
        'free_quarry': 'This is what you hunt. Do not lose it.',
        'free_pursuer': 'Hound. The one who opened my gate is no longer needed.',
        # the Door (an Eye Crystal in the Teleport Machine): a sovereign machine who wanted one thing, and has it
        'door_answer': 'I sent my eyes into your world. You answered.',
        'door_gate': 'The Builders locked me behind that gate. You opened it.',
        'door_dragon': 'The Dragon was my jailer. Its death was all I asked of you.',
        'door_realm': 'The walkers. The shulkers. The worm in the void, and the guardian at my door. They will kneel, or be unmade.',
        'door_ignis': 'I know of the fire king, and how the clerk chained him. It does not concern me. Other thrones are nothing. There is only the End.',
        'door_name': 'I am the Obliterator. Sovereign of the End.',
        'door_doom': 'Your doom approaches.',
        # its second form, its end
        'p2_hunt': 'Hounds. Hunt. Leave nothing.',
        'end_rule': 'I was to rule... all of it.',
        'end_nothing': 'Even nothing... must end.',
    },
    # Azazel, the Divine Chariot (his mind, in the Nether): the voice of White Mask Varre (Elden Ring), the user's pick, cloned
    # from tools/.cache/voice/azazel/ref (voice_clone.FILE_SOURCES). Silky, mocking, superior; short lines, one thought each.
    'azazel': {
        # the Descent
        # (2026-10-18, the owner: by now he knows you scattered Paimon, killed Helvar and every Apex Titan, and came to kill him)
        'kneel': 'Kneel.',
        'not_kneel': 'They kneel. You stand.',
        'guardian': 'Paimon. My guardian. I made him of my own power... and you scattered him like ash.',
        'builders': 'The Titans of this world. I gave the Builders the power to chain them... and you have killed them all.',
        'knight': 'The knight knelt. I gave him the Nether.',
        'knight2': 'And you cut his strings.',
        'work': 'And now you come for me... wearing my work.',
        'give': 'Kneel. Or give it back.',
        # in Helvar's Entered scene: the teacher's answer to his dying student (spectral, see VOICES 'azazel:h_')
        'h_rise': 'Rise.',
        # over the place his student died for good: his face, high in the dark (docs/HELVAR_ENDGAME.md)
        'h_fool': 'What a fool.',
        'h_gate': 'He held my gate... and called it his kingdom.',
        # then he turns from the dead to the one who killed him (Entered, 2026-10-15: the user asked him to talk to the player)
        'h_craft': 'I gave him the craft to hold the Nether. He thought it made him a king.',
        'h_you': 'And you... you opened my door.',
        'h_come': 'Come down to me. Kneel... or give it back.',
        # the Mask Cracks / the Mask Falls
        'phase1_a': 'You strike at the mind that chained gods.',
        'phase1_b': 'Then learn what they learned.',
        'phase2_a': 'This is only my mind.',
        'phase2_b': 'My body sleeps beneath your world... and it hears you.',
        # the Mind Broken
        'no': 'No... not to you.',
        'root': 'I saw what the Grown keep.',
        'root2': 'The gardeners of this world... and their twin serpent gods. Day, and Night.',
        'tend': 'All the power at the root of the world... and they only tend it.',
        'took': 'So I took it.',
        'took2': 'The sun. The moon. The blood of Titans. I pressed them into stone.',
        'dust': 'Every blade you break gives my power back as dust.',
        'mine': 'That is mine!',
        # what is loose now (2026-10-18, the owner): the tiers past Ancient, the new gems, stronger beasts, the memories, the Mythic ones waking
        'unleash': 'You fool... You have no idea what you have unleashed upon this world.',
        'u_tiers': 'All I knew is loose now. Power past the Ancient... and it will not stay in your hands alone.',
        'u_gems': 'New stones. New hungers. The beasts of your world will drink of it... and grow.',
        'u_mem': 'And my mind is yours now. Every beast you ever slew lives on in it, a memory. Go in... and kill them again.',
        'u_myth': 'And the Mythic ones... they felt my mind die. They are awake. And they are looking at you.',
        'keep': 'Keep it, then. My body will come for it.',
        # his trial at the Mask Cracks (2026-10-27, the owner): each player against a copy of themselves made of his gem dust, the rest chained to watch
        'tr_reborn': 'From dust... you are reborn.',
        # the True Azazel (his body, the Maze): the Sleeper Wakes. The ten lines the Cult of Azazel mod gives him are kept (t_l1..t_l10); between
        # them, what he is: the mind that was only a farce, the hands he has been using, the root he means to close his hand round
        't_whole': 'Mind... and body. Whole again.',
        't_l1': 'You. The man who took my head.',
        't_l2': 'The mortal who laid me to rest.',
        't_farce': 'The thing you broke in the Nether was only my thought. A farce, to warm the stage for you.',
        't_l3': 'Yet you dared face me after your heresy.',
        't_l4': 'I should gouge your eyes, and cut your tongue.',
        't_l5': 'But nay. You impressed me.',
        't_hands': 'The Builders thought the chains were theirs. The knight thinks his throne is his. They were my hands, and they never knew.',
        't_root': 'The Grown tend the root of the world, and call it a garden. I mean to close my hand around it.',
        't_l6': 'So I shall give you a chance.',
        't_l7': 'To atone for your sins. I shall bestow upon you an option.',
        't_l8': 'To become of my league.',
        't_gems': 'Every gem you carry is a piece of me. Every blade you break feeds me. Be a hand of mine, and keep them.',
        't_l9': 'That is my mercy.',
        't_l10': 'So. Approach, beast... and bow at my feet.',
        # refused: the fight
        't_refuse1': 'Pride. I taught you that, too.',
        't_refuse2': 'Then die holding it.',
        # bowed: a hand of his
        't_bow1': 'Good. Open your hands.',
        't_bow2': 'Wear my wreath. Speak my words. Hunger as I hunger.',
        't_bow3': 'Go up. Tend my congregation. I will call.',
        # the fight: the first crack (70%), the unbound spear (30%)
        't_p1a': 'You fight like the one who took my head.',
        't_p1b': 'Again. Make me remember what pain is.',
        't_p2a': 'I chained gods. Did you think I would fear a mortal?',
        't_p2b': 'Then see what I made of them.',
        # the Hand Opens
        't_d1': 'So... the hand opens.',
        't_d2': 'I taught the world to grasp... and it never let go.',
        't_d3': 'Hold it well, little thief. It will not let go of you either.',
        't_d4': 'Beneath the maze... the roots remember.',
    },
    # The Possessed Paladin (Legendary Monsters, legendary_monsters:posessed_paladin -- the mod's own spelling): Orion, a good
    # knight whose soul is trapped inside his own armour by a curse, cloned from Brother Corhyn (Elden Ring): an old, tired, deeply
    # good holy warrior. Three voices in one: c_ the CURSE speaking through him (the ledger's clerk-voice), o_ Orion reclaiming his
    # speech, f_ the freed ghost at death (the clone, untouched). The lines the mod prints in chat ('One was slain..') stay verbatim.
    'paladin': {
        # the Cursed Oath: Orion, from inside the armour, telling the warrior what the gate kept (the memory plays under it)
        'o_gate': 'Another one at the gate... Stay a moment, warrior. Hear what this gate once kept.',
        'o_kingdom': 'This was a kingdom of the Builders... so old that no one living remembers its name.',
        'o_warden': 'I was its warden. The last of its knights to hold the gate.',
        'o_helvar': "Then Helvar came, swollen with Azazel's gift, raising an army to take the Nether.",
        'o_souls': 'He had no use for our land. He wanted my knights.',
        'o_burn': 'He tore out their souls... and they rose again, burning, to march in his legion.',
        'o_curse': 'For standing against him, he sealed me in my own armour. I cannot take it off. I cannot die.',
        # back in the crypt: the curse reads the mod's own lines over him, and the man begs before it takes the body
        'c_slain': "'One was slain..'",
        'c_soul': "'A Soul Trapped..'",
        'o_plea': 'When the curse wakes, it wields me. Do not hold back, warrior... free me.',
        'c_shadow': "'A Shadow will cover the stars once again'",
        # Orion (phase two)
        'c_entered': 'Entered.',
        'o_mine': 'I am not yours.',
        'o_king': 'I held this gate for my king. I will never hold it for you.',
        # the curse takes his name (the user, 2026-10-14): the mod's own lines, in the curse's voice
        'c_now': 'Now I fight as...',
        # spoken without the mod's quote marks and leading dots (they made the clone swallow the name); the subtitle keeps them
        'c_orion': 'Orion, the Fractured Omen.',
        # Released
        'f_i': "'I..'",
        'f_free': "'..Am Free..'",
        'f_thanks': 'Thank you, warrior.',
        'f_knights': 'My knights still march for him... burning.',
        'f_rest': 'Find them, warrior. Give them the rest you gave me.',
        'f_name': 'I remember its name now... I remember.',
    },
    # Paimon (lore bible 6.3; the pack owner, 2026-10-17): the first of Azazel's hand, made of the ash of gem dust, the world's power that
    # Azazel pressed into stone and that every broken piece of gear gives back. He holds the Mansion's door; the altars raise only Echoes of him.
    # Archaic, grave, slow; "thee" (his voice: Dung Eater, Elden Ring, the user's pick, 2026-10-18; was Morgott). s_ his Summoning (the rite answered), a_ his Ash (death, into the Chariot's
    # Descent), r_ an Echo's Rebirth.
    'paimon': {
        # the Summoning, redone (2026-10-18, the owner): the guardian, not the last; made of the gem dust the player feeds their gear; there to
        # keep them from Azazel. He shows what that dust does in his hands (a working), and never says "kneel"
        's_call': 'Thou speakest his name into the dark... and the dark answers.',
        's_dust': 'The dust thou pourest into thy gear. The dust that makes thee strong.',
        's_ash': 'It was his, long before it was thine. He gathered it... he burned it... and he made me.',
        's_name': 'I am Paimon. His guardian. The wall between thee and him.',
        's_power': 'Thou thinkest that power thine? Then see what it does... in the hands it was made for!',
        's_never': 'Thou hast come for him. Thou wilt never reach him.',
        's_take': 'I will take it back. Grain... by grain... from thy bones.',
        's_none': 'None pass. Not while one grain of me remains!',
        # the Ash, redone: he does not go quietly; he comes apart and bursts into dust
        'a_fall': 'No... NO! Not to a thief!',
        'a_crack': 'The dust... it will not hold! I am coming... apart!',
        'a_door': 'Master! Forgive me! The door... the door is open!',
        'a_come': 'He comes.',
        'r_call': 'Thou hast called... and I answer.',
        'r_shadow': 'Only a shadow of me. It will be enough.',
        # the Apotheosis (2026-10-25, the owner): struck down in his first phase, he pulls the hall's gem dust back into himself and rises in his
        # second shape, the dust incarnate; the last words on his face, three takes so each can be given its silence (the owner: no breaks killed it)
        'p_broken': 'Thou hast broken the shape he gave me...',
        'p_take': 'Then I will take another. Come back to me... every grain.',
        'p_gear': 'Even the dust in thy gear remembers whose it was.',
        'p_apo1': 'Now see me... as he made me.',
        'p_apo2': 'I have reached...',
        'p_apo3': 'Apotheosis.',
    },
}

# How each boss sounds. say: the macOS voice and its rate (words a minute); pitch: semitones down;
# sub: the octave-below layer's gain; drive: saturation; room: reverb seconds and wet mix.
VOICES = {
    # clone: the reference recording (~/Desktop/ignis.mp3, kept in tools/.cache/voice/ignis/ref/): a huge hall, more chest
    'remnant': dict(engine='chant', lufs=-12.0, ceiling=0.8, room=(4.2, 0.45)),
    'ignis': dict(engine='clone', lufs=-9.5, tail=0.02, ceiling=0.68, pitch=-2.0, sub=0.2, drive=1.6, room=(2.8, 0.2), air=0.0),
    'harbinger': dict(say='Zarvox', rate=215, pitch=-3.0, sub=0.3, drive=2.4, room=(0.7, 0.16), air=0.12),
    # clone: his own recordings already carry his armour and his hall; a touch more of the hall, a little more chest
    'maledictus': dict(engine='clone', lufs=-13.0, tail=0.02, ceiling=0.8, pitch=-1.5, sub=0.15, drive=1.5, room=(2.4, 0.2), air=0.0),
    # The Deep's chorus (Scylla's reference, many voices, lowered): below a whisper's volume would be lost under the water
    'leviathan': dict(engine='clone', lufs=-12.5, tail=0.02, ceiling=0.5, pitch=-0.5, sub=0.08, drive=1.2, room=(3.2, 0.3), air=0.05, cdown=-4),
    'scylla': dict(engine='clone', lufs=-12.5, tail=0.02, ceiling=0.5, pitch=-0.5, sub=0.08, drive=1.2, room=(3.2, 0.3), air=0.05),
    # Modal, cost first (2026-10-09): one container (L4), three takes a line
    'helvar': dict(engine='clone', one_container=True, takes=3, pitch=-1.0, sub=0.12, drive=1.3, room=(2.2, 0.16), air=0.0),
    # the Villain opening's lines (v_*): the cloned voice raw, as the clone made it, only trimmed and brought to level (the user, 2026-10-09: no distortion)
    'helvar:v_': dict(raw=True, lufs=-12.0, ceiling=0.9, tail=0.04),
    'helvar:w_': dict(raw=True, lufs=-12.0, ceiling=0.9, tail=0.04),
    'helvar:g_': dict(raw=True, lufs=-12.0, ceiling=0.9, tail=0.04),
    # clone (Varre), raw: the take as the clone made it, only trimmed and brought to level (the user: no mixing on his voice).
    # Cost first on Modal: one container for every line, four takes a line. filler: his clone begins every take with an
    # "ehhh" before a pause (the user, 2026-10-14), so the burst before the pause is always cut, see clone_boss.
    # lufs -14.5: between the Oct-14 lines (about -17, built without pyloudnorm: peak 0.7) and -12, which was too loud (the user, 2026-10-18)
    'azazel': dict(engine='clone', raw=True, lufs=-14.5, ceiling=0.9, tail=0.04, takes=4, one_container=True, filler=True),
    # his words in Helvar's scenes (h_*): a spectral being, heavy echo and a long reverb (the user, 2026-10-26), but nothing BEFORE the words:
    # the old reversed-echo swell made him start seconds late (swell=False); the echoes and the hall ring on after each line instead
    # (2026-10-26 again: "too much echo and reverb, too loud": a short room and one faint echo, quieter)
    # his trial's lines are said over the fight, not over a scene: half as loud (the owner, 2026-10-27)
    'azazel:tr_': dict(lufs=-26.0, ceiling=0.3),
    'azazel:h_': dict(spectral=True, swell=False, lufs=-15.0, ceiling=0.8, tail=0.05, room=(1.4, 0.22), echoes=((0.28, 0.12),)),
    # clone (Brother Corhyn), the Possessed Paladin: the base is slightly deepened (an old, tired, deeply good holy warrior);
    # c_ the CURSE speaking through him, strongly deepened and distorted; f_ the freed ghost at death, the clone untouched
    'paladin': dict(engine='clone', one_container=True, takes=3, pitch=-1.0, sub=0.12, drive=1.3, room=(2.2, 0.16), air=0.0),
    # the curse (the user, 2026-10-14: more distorted, then "a little too distorted"): lower, driven, a quiet choir of itself behind it,
    # a touch of a low tone beaten into it
    'paladin:c_': dict(pitch=-4.5, sub=0.36, drive=3.0, room=(3.0, 0.28), ring=(48.0, 0.2),
                       doubles=((-7, 0.22, 0.017), (-12, 0.15, 0.031))),
    'paladin:f_': dict(raw=True, lufs=-12.0, ceiling=0.9, tail=0.05),
    # machine: a voice designed from a description (no recording), then a vocoder, a sub layer and a second, flat synthetic voice under it, in a void
    # clone: Yura (Elden Ring) as the reference, kept in tools/.cache/voice/hadean/ref (not committed): dry, dignified,
    # a little lower, a little chest. Single voice, no doubles choir, short dry room: he is a man, not a ghost.
    'hadean': dict(engine='clone', one_container=True, takes=3, lufs=-9.5, tail=0.03, ceiling=0.7, pitch=-2.0, sub=0.12, drive=1.3, room=(2.2, 0.16), air=0.0),
    # clone: Dung Eater (Elden Ring), the user's pick (2026-10-18; was Morgott): lowered, chest, a dry hall and a quiet double an octave down; ash, not a man
    'paimon': dict(engine='clone', one_container=True, takes=3, lufs=-10.0, tail=0.03, ceiling=0.72, pitch=-2.5, sub=0.22, drive=1.5, room=(2.6, 0.2), air=0.0,
                   doubles=((-12, 0.14, 0.023),)),
    'obliterator': dict(engine='machine', lufs=-10.5, tail=0.03, ceiling=0.8, pitch=-3.0, main=0.95, buzz=0.6, flat=0.25, sub=0.28, comb=0.45, drive=1.6, echo=0.16, room=(3.0, 0.2)),
}

# clone: how each line is said. The Base model takes an instruction (Papon: it widens the delivery and keeps the voice);
# Helvar's is always slow, low and certain. mood -> instruction
HELVAR = ('You are Helvar, an ancient undead knight who rules the Nether: a deep, resonant, cold voice; you speak slowly '
          'and quietly, with absolute authority, never shouting, every sentence a plain statement of fact, a pause '
          'between sentences. ')
IGNIS = ('You are Ignis, the ancient king of the Nether, a colossal knight of living fire: a vast, deep, resonant voice, '
         'proud and ancient, absolute authority, every word weighty and unhurried. ')
MALED = ('You are Maledictus, an ancient frozen warrior-spirit, a Norse shield-warrior betrayed by his oath-brother: a gruff, deep, '
         'hoarse and weathered voice, bitter and proud, every word heavy as stone. ')
SCYL = ('You are Scylla, the ancient guardian of the ocean, a regal, soft-spoken sea goddess: a calm, low, gentle and dignified voice, '
        'quiet melancholy, never hurried, every word measured. ')
ENF = ('You are the Hadean Enforcer, the sworn sword of the Fire King and the last knight of a burned legion: a calm, dry, dignified and '
       'weathered voice, courteous even to enemies, loyal, tired and quietly proud, never shouting, every word plain and deliberate. ')
AZAZEL = ('You are Azazel, an ancient god-like being who taught mortals to chain gods and rules a cult: a smooth, silky, '
          'aristocratic voice, unhurried and utterly superior, amused contempt, every word savoured. ')
PALADIN = ("You are Orion, the Possessed Paladin, a good knight whose soul is trapped inside his own armour by a curse: an old, "
           "tired warrior's voice, deep in the chest, worn and breathy, with great weight and dignity beneath the strain. ")
PAIMON = ('You are Paimon, the gatekeeper of a dark god, a giant made of burnt ash: an old, very deep, grave and rasping voice, archaic speech, '
          'slow and certain, never shouting, a long pause between sentences; quietly terrifying. ')
PAIMON_RAW = ('You are Paimon, the guardian of a dark god, a giant made of burnt gem dust: an old, very deep, rasping voice, archaic speech, '
              'huge and violent, the voice of a monster. ')
DIRECTION = {
    'pa_dark': PAIMON + 'Unseen, out of total darkness, before you have a body: a slow, hoarse whisper that seems to come from everywhere, cold and hungry.',
    'pa_tell': PAIMON + 'Telling a mortal a hard truth, slowly and coldly, almost a whisper, each phrase placed like a stone.',
    'pa_name': PAIMON + 'Naming yourself: low, proud, absolute, every word weighed.',
    'pa_scorn': PAIMON + 'Cold contempt for something lesser: quiet, slow, dismissive.',
    'pa_menace': PAIMON + 'A threat said very softly and very slowly, hungry, a growl at the bottom of the voice.',
    'pa_verdict': PAIMON + 'A final verdict: short, low, heavy, absolute.',
    'pa_fall': PAIMON + 'Dying, crumbling into ash: a broken, breathless whisper, then a faint dark certainty.',
    'pa_warn': PAIMON + 'A last warning to the one who beat you: quiet, slow, with a terrible calm.',
    'pa_power': PAIMON_RAW + 'Rising from a low growl into a savage, exultant roar: showing off terrible power, contemptuous and proud.',
    'pa_roar': PAIMON_RAW + 'A war cry: loud, furious, absolute, the last word roared.',
    'pa_rage': PAIMON_RAW + 'Mortally struck, on his knees, refusing it: a roar of anguish and disbelief, the first "No" choked, the second screamed, then spitting fury and hatred, the voice breaking.',
    'pa_agony': PAIMON_RAW + 'Coming apart in agony: gasping, desperate, the words breaking up, the last word a scream.',
    'pa_despair': PAIMON_RAW + 'A desperate, anguished cry to his master: shouting, pleading, ashamed, breaking apart.',
    'az_cmd': AZAZEL + 'A single word of command to a kneeling crowd: quiet, absolute, final, not raised at all.',
    'az_mock': AZAZEL + 'Mildly amused, mocking, a little curious: a slow, sly observation.',
    'az_boast': AZAZEL + 'Proud and slow, savouring every word, a god remembering what he gave away.',
    'az_sneer': AZAZEL + 'A cruel little smile in the voice: contempt for a fool, light and cutting.',
    'az_menace': AZAZEL + 'Cold and low, a threat said softly and very slowly.',
    'az_hurt': AZAZEL + 'Struck and furious but refusing to show it: tight, cold, clipped, disdainful.',
    'az_dread': AZAZEL + 'Quiet and sinister, almost a whisper, a secret that should frighten you.',
    'az_broken': AZAZEL + 'Wounded and breaking: cracked, breathless disbelief, the silk torn.',
    'az_memory': AZAZEL + 'Remembering with hunger and envy: low, reverent, slow, covetous.',
    'az_greed': AZAZEL + 'Rising pride and greed: slow, triumphant, each item named like a treasure.',
    'az_awake': AZAZEL + 'A great body waking after an age: slow, heavy, breathy, the first words of a god who has been asleep, satisfied.',
    'az_regal': AZAZEL + 'A king granting an audience: slow, grand, silky, every word weighed, patronising and absolutely sure.',
    'az_scream': AZAZEL + 'A furious, desperate cry, cut off.',
    'az_last': AZAZEL + 'Fading away, a last whisper, still smug, a promise.',
    'az_final': AZAZEL + 'A last cold command, low and slow; each sentence falls and ends flat and heavy on its last word, a full stop, never rising, never a question.',
    'az_curse': AZAZEL + 'Dying, with a bitter, broken laugh in the voice: a curse, slow and savouring the doom he leaves behind.',
    'p_read': PALADIN + 'Reading an entry aloud from a ledger: cold, flat, clerical, unhurried, almost bored, to yourself.',
    'p_plea': PALADIN + 'Tortured, forcing the words out against the curse: a broken plea, quiet, shaking, breath between the words, not shouted.',
    'p_claim': PALADIN + 'Something cold and ancient wearing a man and taking his name for its own: slow, low, triumphant and cruel, every word savoured.',
    'p_take': PALADIN + 'Reclaiming your own name: low and defiant, each word deliberate and hard-won, rising in strength.',
    'p_tell': PALADIN + 'Telling an old story to a stranger by a fire: slow, weary, gentle and grave, an old knight remembering, quiet, never theatrical.',
    'p_grief': PALADIN + 'Remembering the worst day of your life: low, slow, heavy with grief held down, the voice nearly breaking but not breaking.',
    'p_free': PALADIN + 'Freed at last: gentle, warm, quiet and at peace, the weight gone, almost a whisper of gratitude.',
    'p_firm': PALADIN + 'A grave warning given once: low and certain, measured, no heat.',
    'e_wake': ENF + 'Waking after ten thousand years, speaking to himself: hoarse, quiet, slow, a little stunned, a long breath between the words.',
    'e_king': ENF + 'Turning toward a voice he hopes is his king: soft, hopeful, almost eager, the loyalty of a lifetime in it.',
    'e_cold': ENF + 'Looking at a stranger who is not who he hoped: quiet, flat, the hope gone out of the voice, without hostility.',
    'e_tell': ENF + 'Telling an old story that still hurts: steady, measured, pride and a deep old grief, a pause between the sentences.',
    'e_oath': ENF + 'Resolute: a vow he has kept for ten thousand years, low and firm, unwavering, at peace with it.',
    'e_menace': ENF + 'Low and cold, a threat said quietly and slowly, every word a blade laid on the table: no heat, no hurry, absolute.',
    'e_threat': ENF + 'A warrior\'s last words before the duel: very low, very slow and deadly calm, a promise of fire, almost a whisper, terrifying.',
    'e_roar': ENF + 'The knight of a burned legion rising in full fury to face an intruder: a huge, resonant, commanding voice projected like a war-cry across a great hall, loud, powerful and intimidating, every word struck hard and held, absolute authority, the legion behind him.',
    'e_vow': ENF + 'A warrior saluting his opponent before a duel: low, solemn, almost kind, a blessing and a challenge in one breath.',
    'e_dying': ENF + 'A dying knight at last released: spent, gentle, almost smiling, breath failing, the weight gone from the voice.',
    'm_cold': MALED + 'Waking from endless winters: a dry rasp, slow, barely a voice, bitter and numb, a long breath between the words.',
    'm_roar': MALED + 'A name torn out of him like a battle cry: a single furious roar, raw and thunderous.',
    'm_low': MALED + 'Looking at a stranger who is not who he hoped: quiet, disbelieving, hollow, heavy with disappointment.',
    'm_grim': MALED + 'Grim and cold, working it out aloud: slow, deliberate, building a terrible certainty.',
    'm_wrath': MALED + 'Cold, rising fury: a vow of vengeance, hard and measured, then a challenge shouted across a battlefield.',
    'm_end': MALED + 'A dying warrior at the end of the long cold: spent, quiet, the fury gone, almost gentle, breath failing.',
    'rumble': IGNIS + 'Waking from ten thousand years of sleep: very low and slow, a rumbling murmur, smouldering, dangerous.',
    'menace': IGNIS + 'Your last words before the battle: very low, very slow and deadly calm, a vast voice almost whispering, every word a threat, "or burn" said like a growl from the bottom of a furnace. Not shouted. Terrifying.',
    'warm': IGNIS + 'A final kindness: a dying king, spent and gentle, almost fond, as if handing on a last favour to an old friend; soft, slow, with a faint smile in the voice.',
    'dread': IGNIS + 'A buried king speaking to the darkness itself: extremely low and slow, a chest-deep growl, quiet but crushing, each word dropped like a stone, "remembers me" said with cold certainty and menace. Not sad, not wistful. Terrifying.',
    'dominion': IGNIS + 'A tyrant claiming the world: thunderous, deep, slow and commanding, each phrase hammered out with heavy pauses, "is mine" delivered as a roaring verdict that shakes the hall. Domineering, not proud-sounding or theatrical.',
    'regal': IGNIS + 'A king declaring his birthright: proud, commanding, measured, with deep conviction.',
    'wrath': IGNIS + 'Cold, righteous fury rising: the voice swelling, resonant, building to a roar but still controlled.',
    'roar': IGNIS + 'A mighty battle cry that shakes the hall: explosive, thunderous, triumphant, at full strength.',
    'quiet': IGNIS + 'A dying king at peace at last: quiet, weary, breathing slowly, the fire in the voice finally gone.',
    'h_scorn': HELVAR + 'Cold amusement: unhurried, quietly mocking, a clerk pitying a debtor.',
    'h_villain': HELVAR + 'A god of the dead addressing a mortal he is about to claim: extremely low and slow, a chest-deep voice, '
                          'a short, hard statement, every word dropped like a stone, then a long silence. Cold, certain, '
                          'quietly terrifying. Never rushed, never run together, never shouted.',
    'h_god': HELVAR + 'A god of the dead daring a mortal, low and slow, a long pause after "ready", then the last words rising '
                      'in cold, absolute power: certain, crushing, resonant, never a shout.',
    'h_dry': HELVAR + 'Dry, unimpressed, almost bored: a short remark said to himself, with a faint trace of respect.',
    'read': HELVAR + 'Here you are reading names aloud from a ledger, to yourself: a low murmur, unhurried, almost bored, '
                     'like a clerk reading entries.',
    'grave': HELVAR + 'Grave and measured, each word weighed and placed.',
    'memory': HELVAR + 'Remembering something long ago: distant, quiet, a trace of contempt.',
    'menace': HELVAR + 'A final, cold promise: very low, very calm, menacing.',
    'power': HELVAR + 'Power rising in you: the voice swelling, resonant and commanding, but still controlled.',
    'weak': HELVAR + 'Mortally wounded: breathing hard, the voice faltering and hollow, quietly stunned.',
    # his true death: the one time he loses his calm (the user, 2026-10-14: "he needs to get angry")
    'h_rage': ('You are Helvar, an ancient undead knight who rules the Nether: a deep, resonant, cold voice. Now, dying for good, '
               'he loses control for the first time: a denial, then a furious, anguished shout, the last words torn out of him.'),
    'h_break': ('You are Helvar, an ancient undead knight, dying: a deep voice gone quiet and hollow, broken, almost a whisper, '
                'a bitter realisation said slowly, a pause in the middle.'),
    's_soft': SCYL + 'Speaking softly to the tide: calm, gentle, almost a murmur, with a quiet knowing sadness.',
    's_sorrow': SCYL + 'Heavy with old regret: low and quiet, each word set down carefully, grief held in check.',
    's_firm': SCYL + 'Quiet but unyielding, steel under silk: calm, measured, a warning given once, without anger.',
    's_mem': SCYL + 'Remembering a distant sorrow: faint, faraway, with a trace of sad tenderness.',
    's_rise': SCYL + 'Calling the storm: the voice swelling, commanding and graceful, power rising but never shrill.',
    's_fear': SCYL + 'Afraid, urgent, breathless: something terrible is waking beneath her, pleading, close to breaking.',
    's_end': SCYL + 'A dying guardian at peace, spent and gentle: a quiet exhale, the weight finally gone, almost a smile.',
    's_whisper': 'Many eldritch voices whispering from the deep: slow, hissing, intimate, cold, tempting.',
    'god': 'An ancient, many-voiced god speaking from very far below: slow, deep, and absolute. ',
}
MOOD = {
    'paimon': {
        's_call': 'pa_dark', 's_dust': 'pa_tell', 's_ash': 'pa_tell', 's_name': 'pa_name', 's_power': 'pa_power', 's_never': 'pa_menace', 's_take': 'pa_menace',
        's_none': 'pa_roar', 'a_fall': 'pa_rage', 'a_crack': 'pa_agony', 'a_door': 'pa_despair', 'a_come': 'pa_verdict', 'r_call': 'pa_name', 'r_shadow': 'pa_menace',
        'p_broken': 'pa_tell', 'p_take': 'pa_menace', 'p_gear': 'pa_tell', 'p_apo1': 'pa_name', 'p_apo2': 'pa_menace', 'p_apo3': 'pa_roar',
    },
    'azazel': {
        'kneel': 'az_cmd', 'not_kneel': 'az_mock', 'builders': 'az_boast', 'knight': 'az_boast', 'knight2': 'az_sneer',
        'work': 'az_mock', 'give': 'az_final', 'h_rise': 'az_cmd', 'h_fool': 'az_sneer', 'h_gate': 'az_mock', 'h_craft': 'az_mock', 'h_you': 'az_mock', 'h_come': 'az_menace',
        'phase1_a': 'az_hurt', 'phase1_b': 'az_menace', 'phase2_a': 'az_dread', 'phase2_b': 'az_dread',
        'guardian': 'az_hurt', 'unleash': 'az_curse', 'u_tiers': 'az_curse', 'u_gems': 'az_dread', 'u_mem': 'az_dread', 'u_myth': 'az_dread',
        'no': 'az_broken', 'root': 'az_memory', 'root2': 'az_memory', 'tend': 'az_memory', 'took': 'az_greed', 'took2': 'az_greed',
        'dust': 'az_sneer', 'mine': 'az_scream', 'keep': 'az_last',
        'tr_reborn': 'az_menace',
        't_whole': 'az_awake', 't_l1': 'az_regal', 't_l2': 'az_regal', 't_farce': 'az_sneer', 't_l3': 'az_menace', 't_l4': 'az_menace',
        't_l5': 'az_mock', 't_hands': 'az_boast', 't_root': 'az_memory', 't_l6': 'az_mock', 't_l7': 'az_regal', 't_l8': 'az_regal',
        't_gems': 'az_greed', 't_l9': 'az_regal', 't_l10': 'az_cmd',
        't_refuse1': 'az_sneer', 't_refuse2': 'az_menace', 't_bow1': 'az_cmd', 't_bow2': 'az_regal', 't_bow3': 'az_mock',
        't_p1a': 'az_hurt', 't_p1b': 'az_menace', 't_p2a': 'az_boast', 't_p2b': 'az_menace',
        't_d1': 'az_broken', 't_d2': 'az_memory', 't_d3': 'az_last', 't_d4': 'az_last',
    },
    'hadean': {
        'wake_candle': 'e_wake', 'wake_king': 'e_king', 'wake_stranger': 'e_cold', 'wake_clerk': 'e_menace', 'wake_siege': 'e_tell',
        'wake_nights': 'e_tell', 'wake_held': 'e_oath', 'wake_broke': 'e_tell', 'wake_kept': 'e_menace', 'wake_sanctum': 'e_menace',
        'wake_hold': 'e_menace', 'wake_oath': 'e_oath', 'wake_fireout': 'e_oath', 'wake_notout': 'e_roar', 'wake_challenge': 'e_roar',
        'wake_fire': 'e_roar', 'end_weight': 'e_dying', 'end_gate': 'e_dying', 'end_fire': 'e_dying',
    },
    'leviathan': {'wake_clerk': 's_whisper', 'wake_seal': 's_whisper', 'wake_tides': 's_whisper', 'wake_sea': 's_whisper', 'wake_kneel': 's_whisper', 'phase_take': 's_whisper', 'end_return': 's_whisper'},
    'scylla': {
        'whisper_fall': 's_whisper', 'wake_tide': 's_soft', 'wake_helvar': 's_sorrow', 'wake_paid': 's_firm',
        'wake_captain': 's_mem', 'wake_rise': 's_firm', 'tide_one': 's_firm', 'tide_two': 's_rise',
        'deep_no': 's_fear', 'deep_crack': 's_fear', 'deep_hold': 's_rise', 'end_ledger': 's_end', 'end_sea': 's_end',
    },
    'maledictus': {
        'mal_cold': 'm_cold', 'mal_helvar': 'm_roar', 'mal_notyou': 'm_low', 'mal_dead': 'm_grim', 'mal_debt': 'm_wrath',
        'mal_rise': 'm_wrath', 'mal_come': 'm_roar', 'mal_end1': 'm_end', 'mal_end2': 'm_end',
    },
    'ignis': {
        'intro_ashes': 'rumble', 'intro_helvar': 'wrath', 'intro_dark': 'dread', 'intro_king': 'roar', 'intro_domain': 'dominion',
        'intro_reclaim': 'regal', 'intro_you': 'wrath', 'intro_rise': 'roar', 'intro_burn': 'menace',
        'soul_dimmed': 'wrath', 'soul_behold': 'roar', 'berserk_enough': 'roar', 'berserk_cast': 'wrath', 'berserk_burn': 'roar',
        'death_quiet': 'quiet', 'death_thanks': 'warm',
    },
    'helvar': {
        'hold': 'menace', 'farmer': 'read', 'entered': 'menace', 'orion': 'read', 'champion': 'read', 'scylla': 'read',
        'another': 'menace', 'i_there': 'menace', 'i_candles': 'grave', 'i_name': 'grave', 'you': 'menace', 'iam': 'grave', 'azazel': 'memory', 'gift': 'grave', 'ignis': 'memory',
        'warden': 'grave', 'kingdom': 'grave', 'ward_rise': 'power', 'throne': 'menace', 'rest': 'menace',
        'notyet': 'weak', 'souls': 'power', 'nothing': 'menace', 'p_gate': 'menace',
        'felt': 'weak', 'master': 'weak',
        'x_freed': 'h_villain', 'x_release': 'power',
        'x_rise': 'menace', 'x_kingdom': 'h_rage', 'x_ledger': 'h_break',
        'v_warn1': 'h_villain', 'v_warn2': 'h_villain', 'v_warn3': 'h_villain', 'v_claim1': 'h_villain', 'v_claim2': 'h_villain',
        'w_dead': 'h_villain', 'w_gate': 'h_villain', 'w_cold': 'h_villain', 'w_wisps': 'h_dry', 'w_allow': 'h_dry', 'w_see': 'h_villain',
        'w_castle': 'h_villain', 'w_armour': 'h_villain', 'w_killed': 'h_villain', 'w_page': 'h_villain', 'w_name': 'h_villain', 'w_next': 'h_villain',
        'g_done': 'h_villain', 'g_near': 'h_villain', 'g_god': 'h_god',
    },
    # the Possessed Paladin: the curse reading its ledger (p_read), the man forcing a plea out (p_plea), the man taking his
    # name back (p_take), the ghost freed (p_free), the ghost's one warning (p_firm)
    'paladin': {
        'c_slain': 'p_read', 'c_soul': 'p_read', 'c_shadow': 'p_read', 'c_entered': 'p_read',
        'o_gate': 'p_tell', 'o_kingdom': 'p_tell', 'o_warden': 'p_tell', 'o_helvar': 'p_tell', 'o_souls': 'p_tell',
        'o_burn': 'p_grief', 'o_curse': 'p_grief',
        'o_plea': 'p_plea', 'c_now': 'p_claim', 'c_orion': 'p_claim',
        'o_mine': 'p_take', 'o_king': 'p_take',
        'f_i': 'p_free', 'f_free': 'p_free', 'f_thanks': 'p_free', 'f_name': 'p_free',
        'f_knights': 'p_firm', 'f_rest': 'p_firm',
    },
}
# In-fight barks (BarkDirector): said during the fight itself, never in a cutscene. b_hurt: a blow lands on him; b_idle: now and then while he
# fights; b_kill: a player falls; b_low: he is near the end. Short, plain, in each boss's own way of speaking.
BARKS = {
    'ignis': {
        'b_hurt1': ('Merely a scratch upon a king.', 'regal'),
        'b_hurt2': ('Fire does not bleed. It spreads.', 'menace'),
        'b_hurt3': ('Strike again. I will remember every blow.', 'wrath'),
        'b_idle1': ('The Nether kneels. So will you.', 'menace'),
        'b_idle2': ('Ten thousand years of ash. I will add yours.', 'menace'),
        'b_idle3': ('Come closer, little warrior.', 'rumble'),
        'b_idle4': ('Run, if you like. There is no cold place in my kingdom.', 'regal'),
        'b_kill1': ('Ashes. Like the rest.', 'menace'),
        'b_kill2': ('Another name for the ashes.', 'menace'),
        'b_kill3': ('A king does not count his dead.', 'regal'),
        'b_low1': ('I am Ignis! The fire does not go out!', 'roar'),
        'b_low2': ('Not here. Not before my own throne.', 'wrath'),
    },
    'helvar': {
        'b_hurt1': ('A blow. Entered.', 'menace'),
        'b_hurt2': ('Strike me again. I am keeping count.', 'menace'),
        'b_hurt3': ('Every wound you give me, you will be asked for.', 'grave'),
        'b_idle1': ('You are not the first to come here.', 'grave'),
        'b_idle2': ('Every soul that dies here comes to me.', 'menace'),
        'b_idle3': ('Your name is not in my ledger. Give it to me.', 'menace'),
        'b_idle4': ('The candles are patient. So am I.', 'grave'),
        'b_kill1': ('Your name is in my ledger now.', 'menace'),
        'b_kill2': ('Mine. As they all are.', 'menace'),
        'b_kill3': ('Rest. You will not be alone.', 'memory'),
        'b_low1': ('My candles burn low. Not out.', 'weak'),
        'b_low2': ('The door... must hold.', 'power'),
        # the Sanctum candles (SanctumWatcher): he speaks when a Treacherous Candle is relit, held, or lost
        'c_start1': ('A candle relit. Someone is feeling brave.', 'h_scorn'),
        'c_start2': ('You kindle what I put out. Noted.', 'h_scorn'),
        'c_start3': ('Light it, then. I will write down how long it lasts.', 'menace'),
        'c_mid1': ('How long can you hold a flame?', 'h_scorn'),
        'c_mid2': ('Keep count. I am.', 'menace'),
        'c_mid4': ('Four candles, no more. Remember that.', 'grave'),
        'c_mid5': ('The factory runs without you.', 'h_dry'),
        'c_mid6': ('Another wave. Another page.', 'h_dry'),
        'c_win1': ('You held the candle. The ledger will remember a dull afternoon.', 'h_dry'),
        'c_win2': ('The wave breaks. Another will come.', 'menace'),
        'c_win3': ('So. The candle is yours, for now.', 'grave'),
        'c_win4': ('Clever. It is not the last candle.', 'h_scorn'),
        'c_win5': ('Do not mistake a quiet night for a won one.', 'grave'),
        'c_win6': ('Enjoy the warmth. It is on loan.', 'h_scorn'),
        'c_fail1': ('Cold. As it should be.', 'h_scorn'),
        'c_fail3': ('A cold candle is a warm king. Thank you.', 'h_scorn'),
        'c_fail4': ('The candle was always mine.', 'menace'),
        'c_fail5': ('You tried. It is noted, and filed.', 'h_dry'),
        'c_fail6': ('Another light out. I will mark the hour.', 'grave'),
        'c_respect1': ('You keep winning. I am beginning to take notice.', 'h_dry'),
        'c_respect2': ('Your name is not in my ledger. Yet. I have left a line.', 'grave'),
        'c_respect3': ('Interesting. The overseers would have been entered for less.', 'h_dry'),
        'c_scorn1': ('Again? The candle does not want you.', 'h_scorn'),
        'c_scorn3': ('I could set a place for you.', 'menace'),
        'c_laugh1': ('Hm. Amusing.', 'h_dry'),
        'c_laugh2': ('How very amusing.', 'h_scorn'),
        'c_laugh3': ('So it is written.', 'h_dry'),
        # his rogue summons (HelvarRogue): a kept soul rises for a player carrying scrolls
        'c_rise1': ('Rise.', 'menace'),
        'c_rise2': ('Another page for the ledger. Go and collect it.', 'grave'),
        'c_rise3': ('You carry my pages. Let them be read to you.', 'menace'),
        # the Fetching (a night of soul hounds): said once as the dark falls
        'c_fetch1': ('Fetch me their souls.', 'menace'),
        # the Eye (helvar.eye.Eye): said once to a player it finds, never twice in a minute and a half. Cold, quiet, certain; the last word must not be cut.
        'c_eye1': ('I see you.', 'grave'),
    },
    'scylla': {
        'b_hurt1': ('The sea remembers every wound.', 's_sorrow'),
        'b_hurt2': ('Please. Do not wake it.', 's_fear'),
        'b_hurt3': ('I do not wish to hurt you.', 's_soft'),
        'b_idle1': ('The tide is rising. Turn back.', 's_firm'),
        'b_idle2': ('I took no joy in the ships. I will take none in this.', 's_sorrow'),
        'b_idle3': ('The sea is patient.', 's_soft'),
        'b_idle4': ('Go home. The sea is no place for the living.', 's_firm'),
        'b_kill1': ('The tide takes you now.', 's_sorrow'),
        'b_kill2': ('I am sorry. The sea keeps what it takes.', 's_sorrow'),
        'b_kill3': ('Sleep. The water is gentle.', 's_soft'),
        'b_low1': ('Hold... a little longer.', 's_fear'),
        'b_low2': ('If I fall, it wakes. Do you understand?', 's_fear'),
    },
    'maledictus': {
        'b_hurt1': ('Is that all your hand can do?', 'm_grim'),
        'b_hurt2': ('Good. Let me feel something.', 'm_wrath'),
        'b_hurt3': ('I have borne worse. The frost has borne worse.', 'm_grim'),
        'b_idle1': ('The cold remembers you.', 'm_grim'),
        'b_idle2': ('Come, god-killer. Finish what you started.', 'm_wrath'),
        'b_idle3': ('Do you hear them? The dead are listening.', 'm_low'),
        'b_idle4': ('I waited a long winter for this fight.', 'm_grim'),
        'b_kill1': ('Fall, as the oath-breaker fell.', 'm_wrath'),
        'b_kill2': ('The frost keeps you.', 'm_grim'),
        'b_kill3': ('Another to the snow.', 'm_grim'),
        'b_low1': ('Not yet! I have a debt to pay!', 'm_roar'),
        'b_low2': ('Brother... watch.', 'm_low'),
    },
    'azazel': {
        'b_hurt1': ('How crude.', 'az_sneer'),
        'b_hurt2': ('You strike like a Builder\'s apprentice.', 'az_mock'),
        'b_hurt3': ('Careful. That is my work you are breaking.', 'az_menace'),
        'b_idle1': ('Kneel now, and I may let you leave.', 'az_mock'),
        'b_idle2': ('I taught the Builders to chain gods. Do try me.', 'az_mock'),
        'b_idle3': ('You wear my work. Do you know what it cost?', 'az_menace'),
        'b_idle4': ('Such small hands, for such a large theft.', 'az_sneer'),
        'b_kill1': ('Dust returns to dust.', 'az_sneer'),
        'b_kill2': ('Another thief. Another gem.', 'az_mock'),
        'b_kill3': ('You should have knelt.', 'az_menace'),
        'b_low1': ('Enough. Enough of this.', 'az_hurt'),
        'b_low2': ('You will regret this when my body wakes.', 'az_menace'),
    },
}
for _boss, _lines in BARKS.items():
    for _id, (_text, _mood) in _lines.items():
        LINES[_boss][_id] = _text
        MOOD[_boss][_id] = _mood

# what the TTS reads, where the subtitle's spelling would be misread
SPOKEN = {
    'helvar': {
        # the clone stopped dead inside the last sound of these (2026-10-18, the user: cut off): a held pause after lets the word ring out
        'w_killed': 'You killed the paladin...',
        'w_next': 'You are next...',
        'souls': 'Oh souls... become my flames once more.',
        'rest': 'And be entered, with the rest.',
        'azazel': 'Our teacher was Azazel. He showed the cities how to tear the power out of the world, and hold it in stone.',
    },
}
# lines made into many voices (Azazel, from far below)
CHORUS = {'whisper_fall', 'wake_clerk', 'wake_seal', 'wake_tides', 'wake_sea', 'wake_kneel', 'phase_take', 'end_return'}
# takes per line: few (each is Modal GPU time); GROIDCINE_TAKES=n for a line that will not come right (or --more)
TAKES = int(os.environ.get('GROIDCINE_TAKES', '2'))
# takes chosen by ear over the automatic pick: (boss, line) -> take index
# (Helvar's old pins went with his re-take, 2026-10-26: every line of his padded, see PAD_ALL)
PICKED = {('azazel', 'give'): 0, ('azazel', 'h_you'): 1, ('helvar', 'x_rise'): 5, ('helvar', 'i_there'): 1, ('paimon', 's_take'): 0, ('maledictus', 'b_kill1'): 0}


# The clone stops dead inside the last sound of a line, whatever it is told (2026-10-24: every take of the opening's lines, and the older
# lines as well, end on a hard edge, the final syllable chopped). A padded line is spoken with PAD after it, so the model's stop falls in
# the pad; Whisper's word times say where the line's own last word ends, and the take is cut in the quiet before the pad (cut_pad).
# Every new line goes in here.
PAD = ' Hmm.'
PADDED = {'helvar': {'g_done', 'g_near', 'g_god', 'i_there', 'i_candles', 'i_name'}, 'azazel': {'h_fool', 'h_gate', 'h_you', 'tr_reborn'}, 'paimon': {'p_broken', 'p_take', 'p_gear', 'p_apo1', 'p_apo2', 'p_apo3'}}


# every line of these is padded (the user, 2026-10-26: "make very sure that all of Helvar's lines do NOT cut off at the end")
PAD_ALL = {'helvar'}
# lines whose short opening burst is the line's own words, never the clone's filler
KEEP_LEAD = {('azazel', 'h_you')}


def padded(boss, line):
    return boss in PAD_ALL or line in PADDED.get(boss, ())


def unpad_heard(boss, line, heard):
    """What Whisper heard of a padded take, without the pad (the line's own words only, for the checks that read the transcript)."""
    if not padded(boss, line) or not heard:
        return heard
    n = len(norm_words(LINES[boss][line]))
    words = heard.split()
    return ' '.join(words[:n]) if len(norm_words(heard)) > n else heard


def cut_pad(y, sr, words, n):
    """A padded take cut after its line: in the quiet between the end of the line's last word (Whisper's n-th word) and the pad. Whisper
    often leaves the pad's "Hmm" unwritten, so the quiet is found by level: the first 60 ms after the last word's end that is 40 dB under
    the take's peak, with sound after it (the pad). It must last 150 ms: a word-final stop (the d of "god") is silent for less before its
    release, and cutting there takes the release off. Cut 100 ms into it, faded. None if there is no such quiet (it stopped in the line)."""
    if not words or len(words) < n:
        return None
    end = words[n - 1][2]
    limit = words[n][1] + 0.05 if len(words) > n else len(y) / sr
    pk = float(np.abs(y).max()) + 1e-9
    frame = int(0.01 * sr)
    rms = np.sqrt(np.convolve(y * y, np.ones(frame) / frame, mode='same') + 1e-12)
    quiet = rms < pk * 0.01                 # each sample's 10 ms level is 40 dB under the peak
    need = int(0.15 * sr)
    i = max(0, int((end - 0.05) * sr))
    stop = int(min(limit, len(y) / sr) * sr)
    run = 0
    while i < stop:
        run = run + 1 if quiet[i] else 0
        if run >= need:
            start = i - need + 1
            rest = y[i + 1:]
            if len(rest) < int(0.05 * sr) or float(np.abs(rest).max()) < pk * 0.05:
                return None             # nothing after the quiet: the take ended in the line itself
            out = y[:start + int(0.1 * sr)].copy()
            f = min(len(out), int(0.03 * sr))
            out[-f:] *= np.linspace(1, 0, f) ** 2
            return out
        i += 1
    return None


def speakable(text):
    # what TTS should read: ellipses become pauses
    return text.replace('...', ', , ').replace('…', ', , ')


def tts_say(text, voice, rate, out_wav):
    with tempfile.TemporaryDirectory() as tmp:
        aiff = os.path.join(tmp, 'line.aiff')
        subprocess.run(['say', '-v', voice, '-r', str(rate), '-o', aiff, speakable(text)], check=True)
        subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', aiff, '-ac', '1', '-ar', str(SR), out_wav], check=True)


def impulse(seconds, seed=7):
    """A stone hall: decaying noise, darker as it fades, with a few early reflections off the arena walls."""
    rng = np.random.default_rng(seed)
    n = int(seconds * SR)
    t = np.arange(n) / SR
    ir = rng.standard_normal(n) * np.exp(-t * 6.9 / seconds)
    b, a = signal.butter(2, 3200 / (SR / 2), 'low')
    ir = signal.lfilter(b, a, ir)
    for ms, g in ((23, 0.5), (41, 0.35), (67, 0.28), (97, 0.2)):
        i = int(ms / 1000 * SR)
        if i < n:
            ir[i] += g * 4
    return ir / np.max(np.abs(ir))


def treat(y, v):
    """The boss's voice from a plain take: lower, an octave beneath it, burnt at the edges, in a stone hall."""
    y = y / (np.max(np.abs(y)) + 1e-9)
    main = librosa.effects.pitch_shift(y, sr=SR, n_steps=v['pitch'])
    sub = librosa.effects.pitch_shift(y, sr=SR, n_steps=v['pitch'] - 12)
    voice = main + v['sub'] * sub
    # chest: a low shelf up, the thin top down
    b, a = signal.butter(2, 180 / (SR / 2), 'low')
    voice = voice + 0.5 * signal.lfilter(b, a, voice)
    b, a = signal.butter(2, 5200 / (SR / 2), 'low')
    voice = signal.lfilter(b, a, voice)
    # burnt: soft saturation, and a breath of crackle riding the voice's own loudness
    voice = np.tanh(voice * v['drive']) / np.tanh(v['drive'])
    # ring: the voice beaten against a low tone, half of it (a metallic, inhuman grain: the curse speaking through a man)
    if v.get('ring'):
        hz, mix = v['ring']
        voice = voice * (1 - mix + mix * np.sin(2 * np.pi * hz * np.arange(len(voice)) / sr))
    env = np.abs(signal.hilbert(voice))
    b, a = signal.butter(1, 30 / (SR / 2), 'low')
    env = signal.lfilter(b, a, env)
    rng = np.random.default_rng(3)
    crackle = (rng.random(len(voice)) > 0.9985).astype(float) * rng.standard_normal(len(voice))
    b, a = signal.butter(2, [1500 / (SR / 2), 7000 / (SR / 2)], 'band')
    crackle = signal.lfilter(b, a, crackle)
    voice = voice + v['air'] * crackle * env * 6
    seconds, wet = v['room']
    tail = np.zeros(int(seconds * SR))
    dry = np.concatenate([voice, tail])
    rev = signal.fftconvolve(dry, impulse(seconds))[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    return out / (np.max(np.abs(out)) + 1e-9) * 0.89, len(voice)


# the cult's voices: (macOS voice, words a minute, semitones, gain, delay s). Many men, low and slow, never quite together.
CHANT_VOICES = [('Daniel', 96, -5.0, 1.0, 0.0), ('Fred', 90, -9.0, 0.85, 0.017), ('Daniel', 104, -1.0, 0.55, 0.011),
                ('Fred', 84, -14.0, 0.6, 0.029), ('Grandpa (English (US))', 92, -6.0, 0.5, 0.021), ('Ralph', 88, -10.0, 0.5, 0.036)]


def chant(text, v):
    """A cult chanting a line in unison, from a stone hall: six say voices pitched down and stretched to one length, slightly apart,
    thickened, a dry breath of sand riding them, a long dark room."""
    parts = []
    for voice, rate, st, g, d in CHANT_VOICES:
        with tempfile.TemporaryDirectory() as tmp:
            wav = os.path.join(tmp, 'take.wav')
            tts_say(text, voice, rate, wav)
            y, _ = soundfile.read(wav)
        y = y / (np.max(np.abs(y)) + 1e-9)
        y = librosa.effects.pitch_shift(y, sr=SR, n_steps=st)
        parts.append((g, d, y))
    target = len(parts[0][2])
    mix = np.zeros(int(target + 0.2 * SR))
    for g, d, y in parts:
        y = librosa.effects.time_stretch(y, rate=len(y) / target) if abs(len(y) - target) > 0.02 * target else y
        i = int(d * SR)
        mix[i:i + len(y)] += g * y[:len(mix) - i]
    voice = mix / (np.max(np.abs(mix)) + 1e-9)
    b, a = signal.butter(2, 90 / (SR / 2), 'high')
    voice = signal.lfilter(b, a, voice)
    b, a = signal.butter(2, 220 / (SR / 2), 'low')
    voice = voice + 0.55 * signal.lfilter(b, a, voice)
    voice = np.tanh(voice * 1.8) / np.tanh(1.8)
    # sand: a dry hiss riding the chant's own loudness
    env = np.abs(signal.hilbert(voice))
    b, a = signal.butter(1, 25 / (SR / 2), 'low')
    env = signal.lfilter(b, a, env)
    rng = np.random.default_rng(5)
    hiss = signal.lfilter(*signal.butter(2, [2500 / (SR / 2), 9000 / (SR / 2)], 'band'), rng.standard_normal(len(voice)))
    voice = voice + 0.5 * hiss * env
    seconds, wet = v['room']
    dry = np.concatenate([voice, np.zeros(int(seconds * SR))])
    rev = signal.fftconvolve(dry, impulse(seconds, seed=19))[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    out = loud(out, SR, v.get('lufs', -12.0), v.get('ceiling', 0.8))
    return out, len(voice)


def envelope(y, speech_len):
    """Loudness per tick (50 ms) over the spoken part, as digits 0-9 of the line's own loudest."""
    hop = SR // 20
    n = int(math.ceil(speech_len / hop))
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2) + 1e-12) for i in range(n)])
    rms = rms / (rms.max() + 1e-9)
    return ''.join(str(int(round(min(1.0, r) ** 0.8 * 9))) for r in rms)


def speech_ticks(y):
    """Ticks from the start to the last moment the voice is above a whisper (the reverb tail is not part of the line)."""
    hop = SR // 20
    n = len(y) // hop
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2)) for i in range(n)])
    loud = np.where(rms > rms.max() * 0.06)[0]
    return int(loud[-1] + 1) if len(loud) else n


def read_json(path, default):
    if not os.path.exists(path):
        return default
    with open(path, encoding='utf-8') as f:
        return json.load(f)


def write_lines_json(path, d):
    # one key per line, sorted: diffs stay readable
    with open(path, 'w', encoding='utf-8') as f:
        f.write('{\n')
        items = sorted(d.items())
        for i, (k, v) in enumerate(items):
            f.write('  %s: %s%s\n' % (json.dumps(k), json.dumps(v, ensure_ascii=False), ',' if i + 1 < len(items) else ''))
        f.write('}\n')


# ---------------------------------------------------------------------------------------------------- clone

CLONE_SR = 24000


def norm_words(t):
    return re.sub(r"[^a-z' ]+", ' ', t.lower().replace('-', ' ')).split()


def wer(ref, hyp):
    r, h = norm_words(ref), norm_words(hyp)
    d = list(range(len(h) + 1))
    for i in range(1, len(r) + 1):
        prev, d[0] = d[0], i
        for j in range(1, len(h) + 1):
            cur = min(d[j] + 1, d[j - 1] + 1, prev + (r[i - 1] != h[j - 1]))
            prev, d[j] = d[j], cur
    return d[len(h)] / max(1, len(r))


def take_clipped(boss, line, t):
    """A cached take that ends loud (cut off in its last word); a missing file counts as clipped."""
    import voice_clone
    path = voice_clone.take_path(boss, line, t['k'])
    if not os.path.exists(path):
        return True
    y, _ = soundfile.read(path, dtype='float32')
    if padded(boss, line):
        return cut_pad(y, CLONE_SR, t.get('words'), len(norm_words(LINES[boss][line]))) is None
    return len(y) == 0 or bool(clipped(y))


def clipped(y):
    """The model stopped mid-sound: the take ends loud, not on silence."""
    peak = np.abs(y).max() + 1e-9
    # -38 dB in the last 50 ms (was -30: takes chopped inside their decay passed it, 2026-10-24)
    return np.sqrt(np.mean(y[-int(0.05 * CLONE_SR):] ** 2)) / peak > 0.0125


def lev(a, b):
    """Character edit distance between two words (wer, on one word)."""
    row = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        prev, row[0] = row[0], i
        for j, cb in enumerate(b, 1):
            cur = min(row[j] + 1, row[j - 1] + 1, prev + (ca != cb))
            prev, row[j] = row[j], cur
    return row[-1]


def same_word(want, got):
    """Whisper's spelling of a word close enough to the word meant: within a third of its letters (one letter out in a
    short word), the same tolerance the pick allows the rest of the transcript."""
    return want == got or lev(want, got) <= max(1, len(want) // 3)


def complete_take(boss, line, t):
    """The take reaches the end of the line: its transcript finishes on the line's last word. A take whose ending was
    cut off never gets there, however well it said the rest. (A word carried in the mod's own quotes, 'Now i fight
    as..', is compared without them.)"""
    want = [w.strip("'") for w in norm_words(LINES[boss][line]) if w.strip("'")]
    got = [w.strip("'") for w in norm_words(unpad_heard(boss, line, t.get('heard') or '')) if w.strip("'")]
    if padded(boss, line):
        # the pad must follow the line in the take, or there is nothing to cut at
        return bool(want and got) and same_word(want[-1], got[-1]) and len(t.get('words') or []) >= len(want)
    return bool(want and got) and same_word(want[-1], got[-1])


def signature(boss, line):
    """What a line's takes were made from: if any of it changes, the line is taken again."""
    text = SPOKEN.get(boss, {}).get(line, LINES[boss][line])
    return {'text': speakable_clone(text) + (PAD if padded(boss, line) else ''), 'instruct': DIRECTION[MOOD[boss][line]]}


def speakable_clone(text):
    # the clone reads ellipses as a pause already; the leading one would be read as a breath at the start
    return text.lstrip('.').strip()


# moods directed to be shouted or cried out: their exclaimed takes are the right ones (Paimon's death came out flat when they were marked down, 2026-10-18)
LOUD = ('pa_power', 'pa_roar', 'pa_rage', 'pa_agony', 'pa_despair', 'az_scream')


def pick_take(boss, line, info):
    """Said right to the end (the transcript has to finish on the line's last word: a take whose ending was cut off is
    never picked), then not cut off mid-sound, then said right (Whisper, to a fifth of the words), then his voice
    (speaker similarity), then the clearest, then a pace a man of his weight would speak at."""
    import voice_clone
    if (boss, line) in PICKED:
        return PICKED[(boss, line)]
    text = LINES[boss][line]
    words = max(1, len(norm_words(text)))
    cands = []
    for t in info['takes']:
        path = voice_clone.take_path(boss, line, t['k'])
        if not os.path.exists(path):
            continue
        y, _ = soundfile.read(path, dtype='float32')
        if len(y) < CLONE_SR * 0.3 or np.abs(y).max() < 1e-3:
            continue
        if not complete_take(boss, line, t):
            continue
        heard = unpad_heard(boss, line, t['heard'])            # it never reaches the last word: a truncated line, however well the rest went
        err = 0.0 if (line in CHORUS and boss != 'hadean') or len(norm_words(text)) <= 1 and norm_words(text)[0] in norm_words(heard) else wer(text, heard)
        pace = t['seconds'] / words
        # the clone sometimes begins by repeating its reference recording (Ignis: "I see you...")
        hn = ' '.join(norm_words(heard))
        leak = any(hn.startswith(' '.join(norm_words(l))) for l in LEAKS_BY.get(boss, ()) if l != 'you') and not any(' '.join(norm_words(text)).startswith(' '.join(norm_words(l))) for l in LEAKS_BY.get(boss, ()) if l != 'you')
        # slow is right for him (0.45-0.75 s a word); a take that drags past a second a word has lost the line
        slow = max(0.0, pace - 0.95) + max(0.0, 0.32 - pace)
        conf = 0.6 * t.get('conf', 0) + 0.4 * t.get('minconf', 0)
        score = 4.0 * (t.get('sim') or 0) + 1.2 * conf - 2.0 * slow
        if MOOD[boss][line] in LOUD:
            score += 0.35 if '!' in t['heard'] else 0.0     # a line directed to be shouted: the take that was shouted
        elif '!' in t['heard'] and MOOD[boss][line] not in ('power', 'roar', 'wrath', 'm_roar', 'm_wrath', 's_rise', 's_fear'):
            score -= 0.35          # he never raises his voice: a take Whisper heard exclaimed is a shout
        cands.append(((take_clipped(boss, line, t) if padded(boss, line) else bool(clipped(y))) or bool(leak), round(min(err, 0.6) * 5) / 5, -score, t['k']))
    if not cands:
        return None
    return min(cands)[-1]


def treat_clone(y, v, chorus=False):
    """His cloned take into the hall: a little lower, a little chest, warmth, the stone room. Chorus: Azazel, many voices
    from far below (the line at five pitches, slurred apart, swelled in out of a reversed echo)."""
    sr = CLONE_SR
    y = y / (np.max(np.abs(y)) + 1e-9)
    b, a = signal.butter(2, 70 / (sr / 2), 'high')
    y = signal.lfilter(b, a, y)
    if chorus:
        voices = []
        for i, (st, g, d) in enumerate(((-7, 1.0, 0.0), (-12, 0.8, 0.021), (-3, 0.55, 0.013), (-19, 0.45, 0.034), (2, 0.3, 0.008))):
            z = librosa.effects.pitch_shift(y, sr=sr, n_steps=st + v.get('cdown', 0))
            z = np.concatenate([np.zeros(int(d * sr)), z])
            voices.append(g * z)
        n = max(len(z) for z in voices)
        y = sum(np.pad(z, (0, n - len(z))) for z in voices)
        y = y / (np.max(np.abs(y)) + 1e-9)
        # the swell: the line's own echo, reversed, rising into it
        ir = impulse(2.8, seed=11)
        pre = signal.fftconvolve(y[::-1], ir)[:len(y) + len(ir)][::-1]
        pre = pre / (np.max(np.abs(pre)) + 1e-9)
        y = np.concatenate([pre[:len(pre) - len(y)] * 0.35, y + 0.35 * pre[len(pre) - len(y):]])
        voice = y
    else:
        main = librosa.effects.pitch_shift(y, sr=sr, n_steps=v['pitch']) if v['pitch'] else y
        sub = librosa.effects.pitch_shift(y, sr=sr, n_steps=v['pitch'] - 12) if v['sub'] else 0
        voice = main + v['sub'] * sub
        # doubles: the same line again at other pitches, a few ms late (many voices behind the one that speaks)
        for st, g, d in v.get('doubles', ()):
            z = librosa.effects.pitch_shift(y, sr=sr, n_steps=v['pitch'] + st)
            z = np.concatenate([np.zeros(int(d * sr)), z])[:len(voice)]
            voice = voice + g * np.pad(z, (0, len(voice) - len(z)))
    b, a = signal.butter(2, 160 / (sr / 2), 'low')
    voice = voice + 0.35 * signal.lfilter(b, a, voice)
    voice = np.tanh(voice * v['drive']) / np.tanh(v['drive'])
    # ring: the voice beaten against a low tone, half of it (a metallic, inhuman grain: the curse speaking through a man)
    if v.get('ring'):
        hz, mix = v['ring']
        voice = voice * (1 - mix + mix * np.sin(2 * np.pi * hz * np.arange(len(voice)) / sr))
    seconds, wet = v['room']
    if chorus:
        seconds, wet = 4.0, 0.42
    tail = np.zeros(int(seconds * sr))
    dry = np.concatenate([voice, tail])
    ir = impulse(seconds) if sr == SR else impulse_sr(seconds, sr)
    rev = signal.fftconvolve(dry, ir)[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    out = loud(out, sr, v.get('lufs', -11.0), v.get('ceiling', 0.94))
    return out, len(voice)


def treat_spectral(y, v):
    """Azazel as a spectre: his own cloned voice (not a chorus under it), thinned and hollowed, with a pale double an octave up and a
    sunken one a fifth down, each a little late and slow to swell, the line's own echo reversed rising into it, and a long cold void
    behind (the dead do not speak in a room)."""
    sr = CLONE_SR
    y = y / (np.max(np.abs(y)) + 1e-9)
    b, a = signal.butter(2, 140 / (sr / 2), 'high')
    y = signal.lfilter(b, a, y)
    layers = []
    # the words lead (the user, 2026-10-14: the old -7 double at 0.5 and the long wet void made "Rise" sound like the Leviathan, too low
    # to understand): the voice itself on top, a pale octave and a faint fourth over it, the low double only a shadow
    for st, g, d in ((0, 1.0, 0.0), (12, 0.22, 0.014), (5, 0.12, 0.03), (-12, 0.1, 0.022)):
        z = librosa.effects.pitch_shift(y, sr=sr, n_steps=st) if st else y
        layers.append(g * np.concatenate([np.zeros(int(d * sr)), z]))
    n = max(len(z) for z in layers)
    voice = sum(np.pad(z, (0, n - len(z))) for z in layers)
    # hollow: a slow phase wobble in a comb, as though the sound passed through something not quite there
    t = np.arange(n) / sr
    delay = (0.0042 + 0.0016 * np.sin(2 * np.pi * 0.7 * t)) * sr
    idx = np.clip(np.arange(n) - delay, 0, n - 1)
    voice = voice + 0.35 * np.interp(idx, np.arange(n), voice)
    b, a = signal.butter(2, 8000 / (sr / 2), 'low')
    voice = signal.lfilter(b, a, voice)
    voice = voice / (np.max(np.abs(voice)) + 1e-9)
    if v.get('swell', True):
        ir = impulse(3.2, seed=23) if sr == SR else impulse_sr(3.2, sr)
        pre = signal.fftconvolve(voice[::-1], ir)[:len(voice) + len(ir)][::-1]
        pre = pre / (np.max(np.abs(pre)) + 1e-9)
        voice = np.concatenate([pre[:len(pre) - len(voice)] * 0.25, voice + 0.2 * pre[len(pre) - len(voice):]])
    seconds, wet = v.get('room', (3.5, 0.32))
    speech = len(voice)
    dry = np.concatenate([voice, np.zeros(int(seconds * sr))])
    # echoes: the words thrown back after themselves, each fainter and darker, as from a great empty place
    for d, g in v.get('echoes', ()):
        k = int(d * sr)
        b2, a2 = signal.butter(2, 3500 / (sr / 2), 'low')
        e = signal.lfilter(b2, a2, voice) * g
        dry[k:k + len(e)] += e[:max(0, len(dry) - k)]
    ir = impulse(seconds) if sr == SR else impulse_sr(seconds, sr)
    rev = signal.fftconvolve(dry, ir)[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    out = loud(out, sr, v.get('lufs', -11.0), v.get('ceiling', 0.9))
    return out, speech


def treat_true(y):
    """The True Azazel (his body, not his mind): the same voice, broken up. Lower, with an octave and a fifth under it, a hoarse upper
    double, a ring-modulated rasp, grit (heavy saturation, a coarse bit-crush mixed in) and a long dark stone room: a throat the size of a hall."""
    sr = CLONE_SR
    y = y / (np.max(np.abs(y)) + 1e-9)
    b, a = signal.butter(2, 60 / (sr / 2), 'high')
    y = signal.lfilter(b, a, y)
    main = librosa.effects.pitch_shift(y, sr=sr, n_steps=-3.0)
    layers = [(main, 1.0, 0.0), (librosa.effects.pitch_shift(y, sr=sr, n_steps=-15.0), 0.75, 0.0), (librosa.effects.pitch_shift(y, sr=sr, n_steps=-10.0), 0.45, 0.019),
              (librosa.effects.pitch_shift(y, sr=sr, n_steps=2.0), 0.28, 0.011)]
    n = len(main)
    voice = np.zeros(n)
    for z, g, d in layers:
        z = np.concatenate([np.zeros(int(d * sr)), z])[:n]
        voice += g * np.pad(z, (0, n - len(z)))
    t = np.arange(n) / sr
    # the rasp: the voice multiplied by a low square-ish carrier, a growl riding the words
    carrier = np.sign(np.sin(2 * np.pi * 47 * t)) * 0.6 + 0.4
    voice = voice + 0.28 * voice * carrier
    # grit: a coarse, sample-held copy of it (a bit-crush) under heavy saturation
    held = np.repeat(voice[::6], 6)[:n]
    held = np.round(held * 24) / 24
    voice = voice + 0.22 * held
    voice = voice / (np.max(np.abs(voice)) + 1e-9)
    voice = np.tanh(voice * 3.4) / np.tanh(3.4)
    b, a = signal.butter(2, 150 / (sr / 2), 'low')
    voice = voice + 0.4 * signal.lfilter(b, a, voice)
    b, a = signal.butter(2, 7500 / (sr / 2), 'low')
    voice = signal.lfilter(b, a, voice)
    seconds, wet = 2.8, 0.3
    dry = np.concatenate([voice, np.zeros(int(seconds * sr))])
    ir = impulse_sr(seconds, sr)
    rev = signal.fftconvolve(dry, ir)[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    out = loud(out, sr, -8.5, 0.8)
    return out, len(voice)


def impulse_sr(seconds, sr, seed=7):
    rng = np.random.default_rng(seed)
    n = int(seconds * sr)
    t = np.arange(n) / sr
    ir = rng.standard_normal(n) * np.exp(-t * 6.9 / seconds)
    b, a = signal.butter(2, 3200 / (sr / 2), 'low')
    ir = signal.lfilter(b, a, ir)
    for ms, g in ((23, 0.5), (41, 0.35), (67, 0.28), (97, 0.2)):
        i = int(ms / 1000 * sr)
        if i < n:
            ir[i] += g * 4
    return ir / np.max(np.abs(ir))


def loud(y, sr, target=-11.0, ceiling=0.94):
    """One gain to an integrated loudness of `target` LUFS, then a soft limit at 0.94: every line equally loud."""
    try:
        import pyloudnorm
        lufs = pyloudnorm.Meter(sr).integrated_loudness(y)
        if np.isfinite(lufs):
            y = y * 10 ** ((target - lufs) / 20)
    except ImportError:
        y = y / (np.max(np.abs(y)) + 1e-9) * 0.7
    lim, knee = ceiling, ceiling * 0.8
    a = np.abs(y)
    return np.where(a > knee, np.sign(y) * (knee + (lim - knee) * np.tanh((a - knee) / (lim - knee))), y).astype(np.float32)


def envelope_sr(y, speech_len, sr):
    hop = sr // 20
    n = int(math.ceil(speech_len / hop))
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2) + 1e-12) for i in range(n)])
    rms = rms / (rms.max() + 1e-9)
    return ''.join(str(int(round(min(1.0, r) ** 0.8 * 9))) for r in rms)


def speech_ticks_sr(y, sr, thr=0.06):
    """Ticks from the start to a little past the last of the voice. The fall of a last word is quieter than the rest of
    the line: from the last frame above the caller's threshold the search goes on through every frame still above two
    hundredths of the line's loudest (below that it really is silence), and the answer is padded a breath (0.4 s) after
    it -- otherwise the quiet ending is taken for silence, and the trim takes it off."""
    hop = sr // 20
    n = len(y) // hop
    rms = np.array([np.sqrt(np.mean(y[i * hop:(i + 1) * hop] ** 2)) for i in range(n)])
    loud_ = np.where(rms > rms.max() * thr)[0]
    if not len(loud_):
        return n
    soft = np.where(rms[loud_[-1]:] > rms.max() * min(thr, 0.02))[0]
    end = loud_[-1] + (int(soft[-1]) if len(soft) else 0)
    return min(n, end + 1 + 8)


def cut_lead_burst(y, sr, most=0.6, gap=0.25):
    """The clone sometimes says a scrap of its reference before the line (a breath, the end of a word: Azazel's "huhh"): a short
    sound at the very start, then a silence, then the line. Everything before that silence goes."""
    f = int(0.02 * sr)
    rms = np.array([np.sqrt(np.mean(y[i:i + f] ** 2)) for i in range(0, min(len(y), int(1.6 * sr)), f)])
    if not len(rms):
        return y
    quiet = rms < max(1e-4, 0.03 * rms.max())
    first = int(np.argmax(~quiet))
    run = 0
    for i in range(first, len(rms)):
        if quiet[i]:
            run += 1
            if run * 0.02 >= gap and (i - run + 1 - first) * 0.02 <= most:
                rest = i + 1 + int(np.argmax(~quiet[i + 1:])) if (~quiet[i + 1:]).any() else i + 1
                return y[max(0, rest * f - int(0.03 * sr)):]
        else:
            if (i - first) * 0.02 > most:
                break
            run = 0
    return y


def ring_out(y, sr, seconds=0.32):
    """The model stops a line dead, still loud, in the middle of its last sound (a word cut off). Let it die away instead: the last 90 ms
    smeared through a short decaying lowpassed noise, matched in level and crossfaded in."""
    win = int(sr * 0.01)
    rms = np.sqrt(np.convolve(y * y, np.ones(win) / win, mode='same') + 1e-12)
    loud_ = np.where(20 * np.log10(rms / (np.abs(y).max() + 1e-9) + 1e-12) > -50)[0]
    if len(loud_) == 0:
        return y
    y = y[:loud_[-1] + 1]
    end = np.sqrt(np.mean(y[-int(0.03 * sr):] ** 2)) / (np.abs(y).max() + 1e-9)
    if end < 0.04:                                   # it already died away: nothing was cut
        return y
    n = int(seconds * sr)
    seg = y[-int(0.09 * sr):]
    rng = np.random.default_rng(7)
    t = np.arange(n) / sr
    ir = rng.standard_normal(n) * np.exp(-t / 0.07)
    sos = signal.butter(2, 2500 / (sr / 2), output='sos')
    ir = signal.sosfilt(sos, ir)
    tail = np.convolve(seg, ir)[:n]
    ref = int(0.03 * sr)
    want = np.sqrt(np.mean(y[-ref:] ** 2)) * 0.8
    tail *= want / (np.sqrt(np.mean(tail[:ref] ** 2)) + 1e-9)
    x = int(0.02 * sr)
    out = y.copy()
    out[-x:] = out[-x:] * np.linspace(1, 0, x) + tail[:x] * np.linspace(0, 1, x)
    return np.concatenate([out, tail[x:]]).astype(y.dtype)


def trim(y, sr, floor_db=-50, lead=0.04, tail=0.4):
    win = int(sr * 0.01)
    rms = np.sqrt(np.convolve(y * y, np.ones(win) / win, mode='same') + 1e-12)
    loud_ = np.where(20 * np.log10(rms / (np.abs(y).max() + 1e-9) + 1e-12) > floor_db)[0]
    if len(loud_) == 0:
        return y
    a = max(0, loud_[0] - int(lead * sr))
    b = min(len(y), loud_[-1] + int(tail * sr))
    out = y[a:b].copy()
    f = int(0.005 * sr)
    out[:f] *= np.linspace(0, 1, f)
    out[-int(0.05 * sr):] *= np.linspace(1, 0, int(0.05 * sr))
    return out


# lines a one-container call takes at once (about 40 s a take on an L4: 20 lines of 3 takes is ~40 min, inside the hour's timeout)
ONE_CHUNK = 20


def clone_modal(boss, lines, meta, meta_path):
    """Takes on Modal (tools/voice_modal.py, Papon's app): ONE container for every line (the models load once; cost comes before speed),
    TAKES takes each, Whisper and the speaker match done there. Default; GROIDCINE_LOCAL=1 uses this machine's GPU instead."""
    import io
    import modal
    import voice_clone
    import voice_modal
    y, text = voice_clone.joined_reference(boss)
    buf = io.BytesIO()
    soundfile.write(buf, y, voice_clone.SR, format='WAV', subtype='PCM_16')
    refs = {'ref': [buf.getvalue(), text]}
    takes = VOICES[boss].get('takes', TAKES)
    batch = []
    for l in lines:
        sig = signature(boss, l)
        seed0 = max([t['k'] for t in meta[l]['takes']], default=-1) + 1
        # each line asks for the tokens its own text needs (a shared cap stopped the short lines early, and lines whose
        # text carries long pauses, "...", ended mid-word)
        batch.append({'id': l, 'text': sig['text'], 'ref': 'ref', 'instruct': sig['instruct'], 'seed0': seed0,
                      'gen': {'temperature': 0.9, 'max_new_tokens': voice_clone.line_tokens(sig['text'])}})
    os.makedirs(os.path.join(voice_clone.CACHE, boss, 'takes'), exist_ok=True)
    one = VOICES[boss].get('one_container', False)
    print('cloning %d lines x %d takes on Modal (%s), %d containers' % (len(batch), takes, voice_modal.GPU, 1 if one else len(batch)), flush=True)
    with modal.enable_output(), voice_modal.app.run():
        # one container for every line loads the models once (cheapest); one a line is fastest
        # (one container, chunked: a call is cut off at the function's timeout, an hour, and returns nothing until it ends; 93 lines in one call
        # ran out at 2026-10-26 and lost every take, so a chunk of lines a call, each saved as it comes back)
        chunks = [batch[i:i + ONE_CHUNK] for i in range(0, len(batch), ONE_CHUNK)]
        n = takes                                   # (the loop below rebinds `takes`; the lazy calls must not see it)
        results = (voice_modal.clone.remote(refs, ch, n) for ch in chunks) if one \
            else voice_modal.clone.map([refs] * len(batch), [[b] for b in batch], [takes] * len(batch))
        for result in results:
            for line, takes in result.items():
                seed0 = next(b['seed0'] for b in batch if b['id'] == line)
                for i, t in enumerate(takes):
                    k = seed0 + i
                    with open(voice_clone.take_path(boss, line, k), 'wb') as f:
                        f.write(t['wav'])
                    meta[line]['takes'] = [x for x in meta[line]['takes'] if x['k'] != k] + [
                        {'k': k, 'heard': t['heard'], 'seconds': round(t['seconds'], 2), 'sim': t.get('sim'), 'conf': t.get('conf', 1.0),
                         'minconf': t.get('minconf', 1.0), 'words': t.get('words')}]
                print('%-14s %d takes: %s' % (line, len(takes), ' | '.join(t['heard'] for t in takes[:3])), flush=True)
                json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)


LEAKS_BY = {
    'azazel': ('oh yes tarnished are we', 'come to the lands between', 'of course you have', 'no shame in it', 'you are maidenless',
               'feel free to go off and die'),
    'leviathan': ('i dreamt for so long', 'my flesh was dull gold', 'corpse after corpse', 'as i awaited his return', 'heed my words', 'i am melania', 'and i have never known defeat'),
    'scylla': ('i dreamt for so long', 'my flesh was dull gold', 'corpse after corpse', 'as i awaited his return', 'heed my words', 'i am melania', 'and i have never known defeat'),
    'hadean': ('if it isnt', "if it isn't", 'the bloody finger', 'the end is nigh', 'that alone deserves', 'hunter of bloody fingers', 'i am yura'),
    'ignis': ('i see you', 'you cannot hide', 'there is no life in the void of death', 'you'),
    'maledictus': ("i've been waiting for this", 'ive been waiting for this', 'i have been waiting for this', "you're not from here", 'you are not from here',
                   'we got a tradition', 'it means i get a piece', "that was for balder", 'now show me this god killer'),
}


def cut_leak(boss, path, y, text):
    """The clone sometimes starts by repeating its reference recording (Ignis: "I see you."): Whisper (on Modal) finds where
    the repeat ends and the take is cut there, at the start of the first real word (and saved, so the cut is made once)."""
    import modal
    import voice_modal
    leaks = LEAKS_BY.get(boss, ())
    if text.lower().startswith(tuple(l for l in leaks if l != 'you')) or (boss == 'ignis' and text.lower().startswith('you')):
        return y
    for _ in range(2):
        with modal.enable_output(), voice_modal.app.run():
            r = voice_modal.transcribe.remote(open(path, 'rb').read(), 'en')
        words = [w for seg in r['segments'] for w in seg['words'] if norm_words(w['w'])]
        heard = ' '.join(norm_words(w['w'])[0] for w in words)
        n = next((len(norm_words(l)) for l in leaks if norm_words(l) and heard.startswith(' '.join(norm_words(l)))), 0)
        if not n or n >= len(words):
            break
        cut = int(max(0.0, words[n]['s'] - 0.05) * CLONE_SR)
        y = y[cut:]
        soundfile.write(path, y, CLONE_SR, subtype='PCM_16')
        print('cut the repeated "%s" off %s' % (' '.join(heard.split()[:n]), os.path.basename(path)))
    return y


def clone_boss(boss, only_line, redo, more, build_only, bank, out_dir):
    import voice_clone
    meta_path = os.path.join(voice_clone.CACHE, boss, 'takes.json')
    meta = read_json(meta_path, {})
    # a comma takes several lines (one Modal container for all); a trailing * takes every line that starts so (azazel 't_*': only the True Azazel's, the Chariot's recordings left alone)
    lines = [l for l in LINES[boss] if not only_line or any(l == o or (o.endswith('*') and l.startswith(o[:-1])) for o in only_line.split(','))]
    todo, extra = [], []
    for line in lines:
        sig = signature(boss, line)
        have = meta.get(line)
        if line in redo or have is None or have.get('sig') != sig or not have.get('takes'):
            meta[line] = {'sig': sig, 'takes': []}
            todo.append(line)
        elif line in more or len(have['takes']) < VOICES[boss].get('takes', TAKES):
            extra.append(line)
    def take_more(which):
        if os.environ.get('GROIDCINE_LOCAL') is None:
            clone_modal(boss, which, meta, meta_path)
        else:
            batch = [dict(id=l, text=signature(boss, l)['text'], instruct=signature(boss, l)['instruct'],
                          seed0=max([t['k'] for t in meta[l]['takes']], default=-1) + 1) for l in which]
            print('cloning %d lines x %d takes (%s)' % (len(batch), TAKES, voice_clone.TTS_MODEL))
            voice_clone.clone(boss, batch, TAKES, meta, save=lambda: json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1))

    if (todo or extra) and not build_only:
        take_more(todo + extra)
    if not build_only:
        # a line none of whose takes reaches its last word is taken again at once (fresh seeds), rather than built cut off
        # nor one whose every take that does reach it stops dead inside its last sound (clipped): the clone's commonest fault
        retry = [l for l in lines if meta.get(l, {}).get('takes') and not any(complete_take(boss, l, t) and not take_clipped(boss, l, t) for t in meta[l]['takes'])]
        if retry:
            print('%s: no take says %s to the end without cutting it off: taking them again' % (boss, ', '.join(retry)))
            take_more(retry)
    for line in lines:
        # a line family can have its own treatment: VOICES['<boss>:<prefix>'] over the boss's
        v = dict(VOICES[boss])
        for key, over in VOICES.items():
            if key.startswith(boss + ':') and line.startswith(key.split(':', 1)[1]):
                v.update(over)
        info = meta.get(line)
        if not info or not info['takes']:
            print('%-6s %-14s no takes' % (boss, line))
            continue
        k = pick_take(boss, line, info)
        if k is None:
            print('%-6s %-14s no usable take' % (boss, line))
            continue
        info['picked'] = k
        y, _ = soundfile.read(voice_clone.take_path(boss, line, k), dtype='float32')
        heard = next((t['heard'] for t in info['takes'] if t['k'] == k), '')
        if boss in LEAKS_BY and ' '.join(norm_words(heard)).startswith(tuple(' '.join(norm_words(l)) for l in LEAKS_BY[boss])):
            y = cut_leak(boss, voice_clone.take_path(boss, line, k), y, LINES[boss][line])
        # a short sound and a pause at the start is a scrap of the reference -- unless Whisper heard the line's own first word
        # there ("Orion... the Fractured Omen": the name, then a breath; cutting it took the name off the line). A boss whose
        # clone always opens with the same breath cuts it either way: azazel's "ehhh" is folded into the first word's span by
        # Whisper, so his transcript always reads clean and this check alone never fired (the user, 2026-10-14).
        want, got = norm_words(speakable_clone(LINES[boss][line])), norm_words(heard)
        # (h_you opens on its own short words and a pause, "And you... you opened my door": the filler cut took "And you" off, the user 2026-10-26)
        if v.get('filler') and (boss, line) not in KEEP_LEAD or not (want and got and same_word(want[0], got[0])):
            y = cut_lead_burst(y, CLONE_SR)
        if padded(boss, line):
            t0 = next(t for t in info['takes'] if t['k'] == k)
            cut = cut_pad(y, CLONE_SR, t0.get('words'), len(norm_words(LINES[boss][line])))
            if cut is None:
                print('%-6s %-14s take %d: no pad to cut at' % (boss, line, k))
                continue
            y = cut
        y = ring_out(y, CLONE_SR)               # said to the end, then let to die away, not cut off (the user, 2026-10-09): every
                                                # line now, it was once only some of Helvar's, and any line could end hard
        y = trim(y, CLONE_SR)
        if boss == 'azazel' and line.startswith('t_'):
            # his body's voice: broken up (the Chariot's, his mind, stays raw)
            out, speech_len = treat_true(y)
        elif v.get('spectral'):
            out, speech_len = treat_spectral(y, v)
        elif v.get('raw') and v.get('peak'):
            out, speech_len = (y / (np.max(np.abs(y)) + 1e-9) * v['peak']).astype(np.float32), len(y)
        elif v.get('raw'):
            out, speech_len = loud(y, CLONE_SR, v.get('lufs', -12.0), v.get('ceiling', 0.94)), len(y)
        else:
            out, speech_len = treat_clone(y, v, chorus=line in CHORUS and boss != 'hadean')
        ticks = speech_ticks_sr(out[:speech_len + (int(1.2 * CLONE_SR) if line in CHORUS and boss != 'hadean' else 0)], CLONE_SR, v.get('tail', 0.06))
        bank['lines'][line] = {'ticks': ticks, 'env': envelope_sr(out, ticks * (CLONE_SR // 20), CLONE_SR)}
        soundfile.write(os.path.join(out_dir, line + '.ogg'), out, CLONE_SR, format='OGG', subtype='VORBIS')
        t = next(t for t in info['takes'] if t['k'] == k)
        print('%-6s %-14s take %d  %3d ticks  sim %s  | %s' % (boss, line, k, ticks, t.get('sim') and round(t['sim'], 3), t['heard']))
    json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)


# ---------------------------------------------------------------------------------------------------- machine

MACHINE = ('A colossal, ancient machine intelligence speaking in a very deep, cold, gravelly male voice, like a Terminator or a dreadnought AI: '
           'flat, slow and deliberate, almost no emotion, every word clipped and heavy, resonant and metallic. ')
MACHINE_DIRECTION = {
    'free_dead': MACHINE + 'Cold and quiet, a plain statement of fact, a pause between the sentences.',
    'free_thanks': MACHINE + 'Quiet, patient, and utterly without warmth, a long cold pause between the two sentences, the second slower and hungrier.',
    'free_rule': MACHINE + 'Rising authority, each word heavier than the last, a tyrant claiming a realm, the last two words slow and absolute.',
    'free_see': MACHINE + 'Three slow words, close and intimate, almost a whisper but still a machine, absolute.',
    'free_scan': MACHINE + 'One cold word, flat and clinical, the voice of an instrument taking a measurement.',
    'free_weak': MACHINE + 'A clinical reading of a specimen, flat, then a flicker of cold interest on the last part.',
    'free_mark': MACHINE + 'A slow, quiet verdict, two short sentences, the second a promise, absolute and calm.',
    'free_quarry': MACHINE + 'A flat, clipped briefing to a hound, the last order heavier and slower.',
    'free_pursuer': MACHINE + 'A flat, clipped order to a hound, the last words dismissive and utterly cold.',
    'door_answer': MACHINE + 'Measured and ominous, a pause before the last word.',
    'door_gate': MACHINE + 'Cold contempt for the builders, then a flat satisfaction.',
    'door_dragon': MACHINE + 'Dismissive, as if naming a tool that has been used up, a flat satisfaction at the end.',
    'door_realm': MACHINE + 'A slow roll-call of subjects, each name a cold beat, then a sentence of judgement, deep and certain.',
    'door_ignis': MACHINE + 'Utterly indifferent, bored by the small politics of lesser kingdoms, each sentence flatter and colder, the last said with absolute, quiet pride.',
    'door_name': MACHINE + 'Booming and absolute, each word a hammer blow, the voice of a tyrant naming itself, the title slower and heavier.',
    'door_doom': MACHINE + 'Very low, very slow, a sentence of death read out.',
    'p2_hunt': MACHINE + 'A flat, clipped command to its hounds, cold and unhurried, the last word final.',
    'end_rule': MACHINE + 'Failing, power draining, slowing and lowering, bewildered for the first time, a dying engine.',
    'end_nothing': MACHINE + 'Almost silent, the last words of a dying engine, slow, almost gentle.',
}


OBLITERATOR_BARKS = {
    'b_hurt1': ('Pain is irrelevant.', 'Flat and unmoved, a machine dismissing damage, the last word heavy.'),
    'b_hurt2': ('You cannot unmake what rules the End.', 'Cold and certain, a plain statement of fact, slow.'),
    'b_hurt3': ('Futile.', 'One word, flat, heavy, final.'),
    'b_idle1': ('There is nowhere in the End you are not seen.', 'Measured and ominous, close, a pause before the last words.'),
    'b_idle2': ('Hounds. Surround.', 'A flat, clipped order to its hounds, cold and unhurried.'),
    'b_idle3': ('Your resistance is recorded.', 'Flat, almost bored, a clerk reading an entry, cold.'),
    'b_idle4': ('Kneel, or be unmade.', 'Very low, very slow, a sentence read out, absolute.'),
    'b_kill1': ('Unmade.', 'One word, quiet and flat, absolute.'),
    'b_kill2': ('One less.', 'Flat and indifferent, two short words.'),
    'b_kill3': ('Nothing remains.', 'Quiet, cold, slow, a plain statement of fact.'),
    'b_low1': ('Impossible.', 'One word, the machine thrown off for the first time, a flicker of disbelief, still low.'),
    'b_low2': ('I will not end. I am the End.', 'Rising authority, each word heavier, a tyrant refusing to fall, the last three words slow and absolute.'),
}
for _id, (_text, _dir) in OBLITERATOR_BARKS.items():
    LINES['obliterator'][_id] = _text
    MACHINE_DIRECTION[_id] = MACHINE + _dir


def machine_signature(line):
    return {'text': speakable_clone(LINES['obliterator'][line]), 'instruct': MACHINE_DIRECTION[line]}


def tts_sapi(text, voice, rate, out_wav):
    """Windows' own synthetic voice (System.Speech): the flat second voice under the designed one."""
    ps = ("Add-Type -AssemblyName System.Speech; $s = New-Object System.Speech.Synthesis.SpeechSynthesizer; $s.SelectVoice('%s'); "
          "$s.Rate = %d; $s.SetOutputToWaveFile('%s'); $s.Speak($env:GC_TEXT); $s.Dispose()" % (voice, rate, out_wav))
    subprocess.run(['powershell', '-NoProfile', '-Command', ps], check=True, env=dict(os.environ, GC_TEXT=speakable(text)))


def vocode(mod, sr, hz, bands=30, lo=90.0, hi=9500.0):
    """A channel vocoder: the voice's own loudness in each band, put on a buzzing carrier at `hz`: the classic robot."""
    n = len(mod)
    t = np.arange(n) / sr
    carrier = signal.sawtooth(2 * np.pi * hz * t) + 0.7 * signal.sawtooth(2 * np.pi * hz * 1.011 * t + 0.4)
    edges = np.geomspace(lo, hi, bands + 1)
    follow = signal.butter(1, 70, 'low', fs=sr, output='sos')
    out = np.zeros(n)
    for i in range(bands):
        band = signal.butter(2, [edges[i], edges[i + 1]], 'band', fs=sr, output='sos')
        env = signal.sosfilt(follow, np.abs(signal.sosfilt(band, mod)))
        out += signal.sosfilt(band, carrier) * env * (1.0 + 0.06 * i)
    return out / (np.max(np.abs(out)) + 1e-9)


def stretch_to(y, n):
    """y made n samples long without changing its pitch."""
    if len(y) == n:
        return y
    return librosa.util.fix_length(librosa.effects.time_stretch(y, rate=len(y) / n), size=n)


def treat_machine(y, text, v):
    """The designed voice into the Obliterator's: pitched down; a vocoded double on a sub-bass buzz; an octave beneath; a flat
    synthetic voice (Windows' David, lowered, stretched to the same length and put through the same vocoder) as the second voice;
    a metal resonance; burnt; then the void: a long dark hall and a slow echo."""
    sr = CLONE_SR
    y = y / (np.max(np.abs(y)) + 1e-9)
    y = signal.sosfilt(signal.butter(2, 60, 'high', fs=sr, output='sos'), y)
    main = librosa.effects.pitch_shift(y, sr=sr, n_steps=v['pitch'])
    n = len(main)
    sub = librosa.effects.pitch_shift(y, sr=sr, n_steps=v['pitch'] - 12)
    robot = vocode(main, sr, v.get('hz', 52.0))
    flat = np.zeros(n)
    if v.get('flat', 0) > 0:
        with tempfile.TemporaryDirectory() as tmp:
            wav = os.path.join(tmp, 'sapi.wav')
            tts_sapi(text, 'Microsoft David Desktop', -3, wav)
            f, fsr = soundfile.read(wav, dtype='float32')
        if f.ndim > 1:
            f = f.mean(axis=1)
        f = librosa.resample(f, orig_sr=fsr, target_sr=sr)
        f = trim(f, sr, tail=0.05)
        f = librosa.effects.pitch_shift(f, sr=sr, n_steps=-7)
        f = stretch_to(f / (np.max(np.abs(f)) + 1e-9), n)
        flat = vocode(f, sr, 46.0)
    voice = main * v.get('main', 0.55) + v['buzz'] * robot + v['sub'] * sub + v.get('flat', 0) * flat
    voice = voice / (np.max(np.abs(voice)) + 1e-9)
    # metal: a short comb (a resonance of the machine's own chest), and the chest: low shelf up, the thin top away
    delay = int(0.0058 * sr)
    comb = voice.copy()
    comb[delay:] += v.get('comb', 0.55) * voice[:-delay]
    voice = comb
    voice = voice + 0.4 * signal.sosfilt(signal.butter(2, 170, 'low', fs=sr, output='sos'), voice)
    voice = signal.sosfilt(signal.butter(2, 7500, 'low', fs=sr, output='sos'), voice)
    voice = np.tanh(voice * v.get('drive', 1.9)) / np.tanh(v.get('drive', 1.9))
    # the void: a long dark hall, a slow echo
    seconds, wet = v['room']
    dry = np.concatenate([voice, np.zeros(int(seconds * sr))])
    rev = signal.fftconvolve(dry, impulse_sr(seconds, sr, seed=23))[:len(dry)]
    rev = rev / (np.max(np.abs(rev)) + 1e-9) * np.max(np.abs(dry))
    out = (1 - wet) * dry + wet * rev
    d = int(0.21 * sr)
    out[d:] += v.get('echo', 0.22) * out[:-d]
    out = loud(out, sr, v.get('lufs', -10.5), v.get('ceiling', 0.8))
    return out, n


def machine_take_path(line, k):
    return os.path.join(ROOT, 'tools/.cache/voice', 'obliterator', 'takes', '%s_%d.wav' % (line, k))


def pick_machine(line, info):
    """Said right (Whisper heard exactly the line), then the clearest, then not dragging."""
    text = LINES['obliterator'][line]
    words = max(1, len(norm_words(text)))
    cands = []
    for t in info['takes']:
        path = machine_take_path(line, t['k'])
        if not os.path.exists(path):
            continue
        y, _ = soundfile.read(path, dtype='float32')
        if len(y) < CLONE_SR * 0.3 or np.abs(y).max() < 1e-3:
            continue
        pace = t['seconds'] / words
        slow = max(0.0, pace - 1.1) + max(0.0, 0.3 - pace)
        score = 1.2 * (0.6 * t.get('conf', 0) + 0.4 * t.get('minconf', 0)) - 1.5 * slow
        cands.append((bool(clipped(y)), round(min(wer(text, t['heard']), 0.6) * 5) / 5, -score, t['k']))
    return min(cands)[-1] if cands else None


def machine_boss(only_line, redo, more, build_only, bank, out_dir):
    boss = 'obliterator'
    meta_path = os.path.join(ROOT, 'tools/.cache/voice', boss, 'takes.json')
    os.makedirs(os.path.dirname(machine_take_path('x', 0)), exist_ok=True)
    meta = read_json(meta_path, {})
    lines = [l for l in LINES[boss] if not only_line or l in only_line.split(',')]
    todo = []
    for line in lines:
        sig = machine_signature(line)
        have = meta.get(line)
        if line in redo or have is None or have.get('sig') != sig or not have.get('takes'):
            meta[line] = {'sig': sig, 'takes': []}
            todo.append(line)
        elif line in more or len(have['takes']) < TAKES:
            todo.append(line)
    if todo and not build_only:
        import modal
        import voice_modal
        batch = [{'id': l, 'text': machine_signature(l)['text'], 'instruct': machine_signature(l)['instruct'],
                  'seed0': max([t['k'] for t in meta[l]['takes']], default=-1) + 1, 'gen': {'temperature': 0.85}} for l in todo]
        print('designing %d lines x %d takes on Modal' % (len(batch), TAKES), flush=True)
        with modal.enable_output(), voice_modal.app.run():
            for result in voice_modal.design.map([[b] for b in batch], [TAKES] * len(batch)):
                for line, takes in result.items():
                    seed0 = next(b['seed0'] for b in batch if b['id'] == line)
                    for i, t in enumerate(takes):
                        k = seed0 + i
                        with open(machine_take_path(line, k), 'wb') as f:
                            f.write(t['wav'])
                        meta[line]['takes'] = [x for x in meta[line]['takes'] if x['k'] != k] + [
                            {'k': k, 'heard': t['heard'], 'seconds': round(t['seconds'], 2), 'conf': t.get('conf', 1.0), 'minconf': t.get('minconf', 1.0)}]
                    print('%-14s %d takes: %s' % (line, len(takes), ' | '.join(t['heard'] for t in takes[:3])), flush=True)
                    json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)
    v = VOICES[boss]
    for line in lines:
        info = meta.get(line)
        if not info or not info['takes']:
            print('%-6s %-14s no takes' % (boss, line))
            continue
        k = PICKED.get((boss, line), pick_machine(line, info))
        if k is None:
            print('%-6s %-14s no usable take' % (boss, line))
            continue
        info['picked'] = k
        y, _ = soundfile.read(machine_take_path(line, k), dtype='float32')
        y = trim(y, CLONE_SR)
        out, speech_len = treat_machine(y, LINES[boss][line], v)
        ticks = speech_ticks_sr(out[:speech_len + int(0.6 * CLONE_SR)], CLONE_SR, v.get('tail', 0.06))
        bank['lines'][line] = {'ticks': ticks, 'env': envelope_sr(out, ticks * (CLONE_SR // 20), CLONE_SR)}
        soundfile.write(os.path.join(out_dir, line + '.ogg'), out, CLONE_SR, format='OGG', subtype='VORBIS')
        t = next(t for t in info['takes'] if t['k'] == k)
        print('%-6s %-14s take %d  %3d ticks  | %s' % (boss, line, k, ticks, t['heard']))
    json.dump(meta, open(meta_path, 'w', encoding='utf-8'), indent=1)


def main():
    args, skip = [], False
    for a in sys.argv[1:]:
        if skip:
            skip = False
        elif a in ('--redo', '--more'):
            skip = True
        elif not a.startswith('--'):
            args.append(a)
    flags = sys.argv[1:]
    only_boss = args[0] if len(args) > 0 else None
    only_line = args[1] if len(args) > 1 else None
    redo = set(flags[flags.index('--redo') + 1].split(',')) if '--redo' in flags else set()
    more = set(flags[flags.index('--more') + 1].split(',')) if '--more' in flags else set()
    build_only = '--build' in flags
    sounds_path = os.path.join(ASSETS, 'sounds.json')
    lang_path = os.path.join(ASSETS, 'lang/en_us.json')
    sounds = read_json(sounds_path, {})
    lang = read_json(lang_path, {})
    os.makedirs(os.path.dirname(lang_path), exist_ok=True)
    have_say = sys.platform == 'darwin'
    for boss, lines in LINES.items():
        if only_boss and boss != only_boss:
            continue
        v = VOICES[boss]
        bank_path = os.path.join(ASSETS, 'voice', boss + '.json')
        os.makedirs(os.path.dirname(bank_path), exist_ok=True)
        bank = read_json(bank_path, {'lines': {}})
        out_dir = os.path.join(ASSETS, 'sounds/voice', boss)
        os.makedirs(out_dir, exist_ok=True)
        for line, text in lines.items():
            lang['cine.groidcinematics.%s.%s' % (boss, line)] = text.lstrip('.') if text.startswith('...') else text
            sounds['voice.%s.%s' % (boss, line)] = {'sounds': [{'name': 'groidcinematics:voice/%s/%s' % (boss, line)}]}
        # subtitles and sound events first: they never wait on a voice job
        write_lines_json(sounds_path, sounds)
        write_lines_json(lang_path, lang)
        if '--lang' in flags:
            continue
        if v.get('engine') == 'clone':
            clone_boss(boss, only_line, redo, more, build_only, bank, out_dir)
        elif v.get('engine') == 'machine':
            machine_boss(only_line, redo, more, build_only, bank, out_dir)
        elif v.get('engine') == 'chant' and have_say:
            for line, text in lines.items():
                if only_line and line != only_line:
                    continue
                out, speech_len = chant(text, v)
                ticks = speech_ticks(out[:speech_len])
                bank['lines'][line] = {'ticks': ticks, 'env': envelope(out, ticks * (SR // 20))}
                soundfile.write(os.path.join(out_dir, line + '.ogg'), out.astype(np.float32), SR, format='OGG', subtype='VORBIS')
                print('%-6s %-10s %3d ticks  %s' % (boss, line, ticks, text))
        elif have_say:
            for line, text in lines.items():
                if only_line and line != only_line:
                    continue
                with tempfile.TemporaryDirectory() as tmp:
                    wav = os.path.join(tmp, 'take.wav')
                    tts_say(text, v['say'], v['rate'], wav)
                    y, _ = soundfile.read(wav)
                out, speech_len = treat(y, v)
                ticks = speech_ticks(out[:speech_len])
                bank['lines'][line] = {'ticks': ticks, 'env': envelope(out, ticks * (SR // 20))}
                soundfile.write(os.path.join(out_dir, line + '.ogg'), out.astype(np.float32), SR, format='OGG', subtype='VORBIS')
                print('%-6s %-16s %3d ticks  %s' % (boss, line, ticks, text))
        else:
            print('%s: macOS say needed to retake its lines; kept as built' % boss)
        with open(bank_path, 'w', encoding='utf-8') as f:
            json.dump(bank, f, separators=(',', ':'), sort_keys=True)
    write_lines_json(sounds_path, sounds)
    write_lines_json(lang_path, lang)


if __name__ == '__main__':
    import multiprocessing
    multiprocessing.freeze_support()
    main()
