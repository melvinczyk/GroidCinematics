# How the Wisp understands what it is told

No LLM, and nothing is sent anywhere. Four layers, in order, all in `lore/helvar/wisp/`:

1. **Phrasebook** (`WispTalk` + `wisp_lexicon.txt`): cue phrases per intent, typo-tolerant, longest phrase wins. This layer decides; the others only help it.
   - A word that is itself real (in the phrasebook or the Q&A files) is never taken as a typo of another (`realWords`: "doing" is not "dying").
   - `{color}` in a lexicon line expands to every word in `WispColor.WORDS` (one line instead of 28).
   - `WispTalk --why "<sentence>"` lists the cues it sets off.
2. **Context** (`WispContext`, pure text): each player has a `Frame`, the last request that took a value (COLOR, FETCH count, LOCATE place, LORE topic, and an item), kept for 90 s.
   - Self-repair: "X, no wait, Y" / "I mean Y" / "actually Y" becomes Y when Y is a clear request.
   - Carry-over: a message that names a new value for the frame and is otherwise a correction or almost nothing ("actually green", "what about white", "no, 3", "make that 10", "how about a fortress", "change back") is rewritten as the whole request ("turn green", "bring me 10 iron"). Everything after it sees an ordinary sentence.
   - **Items as a typed slot:** a follow-up naming a thing is carried too — "where is my sword" then "and my pickaxe?" is "where is my pickaxe", "bring me 5 iron" then "and gold" is "bring me 5 gold" (`Frame.item`, `Slots.item`, `WispContext#rewrite`). Known words beat guesses: `WispMind` passes everything the player **carries** (`WispItems.words` per stack) into `resolve`/`remember`; with no dictionary the longest run of words that is not a number or filler is taken (`guessItem`), so it works in the pure-text CLI too. A place or topic still wins its own slot, and a colour word may be a thing ("and gold" after a fetch).
   - A colour plus a word aimed at the Wisp ("look", "be", "glow", "you"...) in a sentence nothing else reads surely is a colour wish — even when the rest reads as a feeling ("I like you purple").
   - `WispMind.hear` reads feelings (shouting, rudeness, apologies) from the original words, and acts on the rewritten ones.
   - Before the brain, `WispMind.hear1` takes a few exact shapes itself: "wait nevermind" / "cancel that" (UNDO of the last thing, `WispUndo`), "put it back" / "put my X away" (PUTBACK), "where is the army" (THREATS/army, `WispScanAsk.army`), and a treat offered ("have a cookie", PRESENT).
3. **Brain** (`WispSense`, `WispEmbedder`, optional): bge-small-en-v1.5 (quantized ONNX, 34 MB) run by ONNX Runtime.
   - Installed by `/wisp brain setup` (operator) into `config/groidcinematics_brain/`. Only this machine's runtime library is kept (about 7 MB). The jar is loaded by reflection, as Whisper is.
   - Every phrasebook phrase is embedded once (about 100 s on Apple silicon, longer on a weak server CPU) and cached as `index-<hash>.bin`. The cache is rebuilt when the lexicon or the model changes.
   - Asked only when the phrasebook could not read a message, or read it weakly as something that acts. It runs on its own thread before the message reaches the server thread (`WispSense.prepare`).
   - It never overrides a firm reading, and never acts on its own for drastic intents (stash, go away, pause, fetch, waypoints...). For those it asks "Did you mean '...'?", and a "yes" acts on the original words.
   - `/wisp brain` shows its state. `wispBrain=false` turns it off.
   - Besides the phrasebook it learns whole sentences from `wisp_brain_examples.txt` (`INTENT|slot|sentence`): about 420 written by hand (including real requests and voice-slip noise, as UNKNOWN, from the server's unread log) and about 2,700 made by `tools/gen_brain_examples.py` (frames x items x player dressing and typos; edit the script, then run it). The gift, chat and tally tables join the index too. A slotted reading (GIFT, LOCATE, LORE, TALLY, CHAT) whose words name no slot takes the slot of the sentence it was found nearest (`WispSense.slot`).
   - A reading that rests on a loose cue (one covering at most half of a sentence of 3+ words: "run" in "make me run faster", `WispTalk.loose`) is overruled when the brain is sure (`SURE` 0.93) of something else; drastic intents are still asked about.
   - Phrases learned from "did you mean...?" answers (`WispLearn`, `config/groidcinematics_wisp_learned.txt`) join the phrasebook at server start and as they are learned.
4. **No brain installed**: naive Bayes trained from the phrasebook at server start (`WispBayes`). Its confidence is unreliable, so it only ever asks, never acts.

Tests (no game needed):
- `WispTalk --cases tools/wisp_cases.txt`: single sentences (regression).
- `WispContext --cases tools/wisp_context_cases.txt`: conversations.
- `WispSense <brain dir> tools/wisp_heldout.txt tools/wisp_cases.txt`: held-out wordings (sets 1 to 4). It shows the phrasebook alone, the model alone, and the two together; use it to tune `ACT` / `ASK` / `DOUBT_SIM`.
- In game: `./gradlew runClient -Pautoshot=wispcontext`.

Measured at 0.43.0 (held-out set of 103 wordings, not in the phrasebook):

| Version | Right | Wrong | Asked | Unknown |
|---|---|---|---|---|
| 0.42.3 phrasebook | 75 | — | — | — |
| 0.43.0 phrasebook | 90 | — | — | — |
| 0.43.0 with brain | 92 | 5 | 5 (4 right) | 1 |

The 169 regression sentences are unchanged: all right, no extra questions.

Measured at 0.47.0 (bge-small kept: bge-base was 89 vs 88 alone at 3x the size, gte-small 78). Held-out set 2 (`tools/wisp_heldout2.txt`, 122 wordings as players type them; it informed the 0.47.0 phrases, so it flatters):

| Version | Set | Right | Wrong | Asked | Unknown |
|---|---|---|---|---|---|
| 0.46.0 | heldout | 102 | 6 | 7 | 2 |
| 0.47.0 | heldout | 105 | 4 | 6 | 2 |
| 0.46.0 | heldout2 | 106 | 7 | 6 | 3 |
| 0.47.0 | heldout2 | 113 | 5 | 4 | 0 |

Measured at 0.48.0, model alone (no phrasebook), summed over heldout + heldout2 + `tools/wisp_heldout3.txt` (126 wordings written before any tuning and never copied into the phrasebook), with the 8-nearest vote weighted by likeness^20 now used (`WispSense.K`, `POW`):

| Model (quantized ONNX) | Size | Alone, all three (old vote k5) | Alone, all three (k8, ^20) | heldout3 alone |
|---|---|---|---|---|
| bge-small-en-v1.5 (kept) | 34 MB | 271 | 282 | 93 |
| e5-small-v2 ("query: ", mean) | 33 MB | 266 | 274 | 89 |
| all-MiniLM-L12-v2 (mean) | 33 MB | 264 | 268 | 92 |
| all-MiniLM-L6-v2 | 22 MB | 257 | | |
| mxbai-embed-xsmall-v1 | 24 MB | 255 | | |
| arctic-embed-xs | 22 MB | 251 | | |
| paraphrase-MiniLM-L6-v2 | 23 MB | 247 | | |
| arctic-embed-s | 33 MB | 241 | | |
| bge-base-en-v1.5 | 110 MB | 285 | | 95 |

bge-base is a little better but three times the size and slower to embed the phrasebook on a server; larger models (e5-base, arctic-m, nomic, gte-base) were not pursued. A softmax classifier trained over the phrase points did worse than the vote (82 vs 88 on heldout). A model can be swapped by replacing `model.onnx` / `vocab.txt` and adding `brain.properties` (`pooling=cls|mean`, `prefix=...`); the thresholds `ACT` / `ASK` are tuned for bge-small.

Measured at 0.49.0 with the brain examples and the loose-cue rule. `tools/wisp_heldout4.txt` (147 wordings) was written before the examples and is the cleanest measure; nothing in the held-out sets is in the examples (the generator drops any line they use).

| Set | Model alone 0.48.0 | Model alone 0.49.0 | Together 0.48.0 (right / wrong / asked) | Together 0.49.0 |
|---|---|---|---|---|
| heldout | 89 | 101 | 106 / 4 / 5 | 107 / 4 / 4 |
| heldout2 | 100 | 110 | 113 / 5 / 4 | 116 / 5 / 1 |
| heldout3 | 93 | 110 | 101 / 14 / 9 | 106 / 11 / 8 |
| heldout4 | 102 | 132 | 127 / 13 / 6 | 129 / 10 / 8 |

The model alone now reads more of the held-out wordings than the phrasebook alone. Most remaining wrongs are firm phrasebook readings (score 2.6+ on a cue covering most of the sentence), which the brain is not allowed to overrule. The index is about 17,800 phrases (about 50 s to embed on Apple silicon, 27 MB).

A feeling read only weakly as a request ("I had a rough day" as the time) now gives way to the feeling.

Not done: durations ("make it an hour" after a pause). Items as a typed slot ("and my pickaxe?" after "where is my sword") are done: see Context above.

## Setting the brain up on a dedicated server

1. Start the server with this jar once, and be an operator (`op <name>` in the console).
2. In game (or the server console): `/wisp brain setup`. It downloads ONNX Runtime 1.19.2 from Maven Central and bge-small-en-v1.5 (quantized) from Hugging Face, about 130 MB, keeping about 50 MB in `config/groidcinematics_brain/` (`onnxruntime.jar` with only this machine's native library, `model.onnx`, `vocab.txt`). The server needs outbound HTTPS to `repo1.maven.org` and `huggingface.co`.
3. It then embeds the phrasebook on a background thread at low priority (minutes on a desktop CPU, longer on a small VPS). Play is not blocked; until it is ready the naive-Bayes fallback is used. `/wisp brain` shows the state.
4. The result is cached as `config/groidcinematics_brain/index-<hash>.bin`. It is rebuilt only when the phrasebook or model changes (that is, after a mod update that touches `wisp_lexicon.txt`).
- No internet on the server: run `/wisp brain setup` in a single-player world on a machine of the same OS/CPU architecture, then copy `config/groidcinematics_brain/` to the server's `config/` folder (the `index-*.bin` can be copied too, to skip the first embedding). The native library is per platform: a jar set up on a Mac will not run on a Linux server.
- Turn it off with `wispBrain=false` in the server config; the files can then be deleted.
- Memory: the phrase index is about 27 MB (some 17,800 phrases x 384 floats), plus the ONNX session's native memory for a 34 MB model. Each unknown message is embedded on its own thread.
