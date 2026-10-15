# Wisp voice hearing

Players talk on Simple Voice Chat; the server turns it into text and the Wisp treats it like chat.

- `voice/VoiceEars` is a `@ForgeVoicechatPlugin` (voice chat is an optional dependency; `Wisps.voiceActive`/`voiceLeft` are the only hooks the rest of the mod touches, so nothing loads it unless voice chat is there).
- Mic packets (Opus, 48 kHz) -> `OpusDecoder` -> averaged 3:1 to 16 kHz -> Vosk recognizer per player on one worker thread (bounded queue; overload drops speech instead of lagging). An empty packet (key released) or Vosk's own pause detection ends an utterance; the text goes to `Wisps.hearVoice`.
- `WispTalk.voiceFix` puts back the slips of its name speech-to-text makes ("whisper", "wasp", "wish") at the start/end of a message only. After that it is routed exactly like chat (`Wisps.route`), including the conversation window, so "what's around me" works without saying "wisp" once it is talking to you.
- `voice/Vosk` is a minimal JNA binding (8 functions). No extra jar: JNA ships with Minecraft. The native library and the model are NOT in the mod jar; they live in `<config>/groidcinematics_vosk/{lib,model}` (set up by an operator running `/wisp voice setup` in game or console: it downloads them on the server itself, ~65 MB, Apache-2.0; needed because rented panels give no shell access). Reason for our own binding: the official Java wrapper registers every function at class init and its macOS build lacks one, and bundling 90 MB of natives would bloat the jar every client downloads.
- Privacy: audio is decoded in memory and discarded; nothing is stored or sent anywhere. Players are told at login; `/wisp voice off` opts out; `wispVoice=false` disables it server-wide.
- Not covered: whispering is transcribed like talking; other languages need another Vosk model.

## Accuracy (0.34.0)
- Audio: `voice/Audio` low-passes 48 kHz with a 63-tap Blackman-windowed sinc before taking every third sample (the old 3-sample average let >8 kHz fold into the voice) and applies a slow AGC for quiet microphones.
- Readings: Vosk returns up to 8 alternatives; `WispHearing.pick` takes the one that makes most sense to the Wisp (addressed to it, parses as an intent, matches a Q&A question).
- Corrections: `WispHearing.correct` fixes known mishearings (`assets/groidcinematics/wisp_hearing.txt`, `heard=>meant`, add to it from real play) and snaps runs of 1-3 words that *sound* like a pack name ("as as l" -> azazel) using a coarse phonetic skeleton and a tight edit-distance bound, over a curated name list plus long mob/item name fragments.
- Bigger model: `/wisp voice setup large` fetches vosk-model-en-us-0.22-lgraph (128 MB). On a laptop it was NOT better on the pack's words and ~5x slower, so the 41 MB small model stays the default; the fixes above did more.
- Measured on macOS text-to-speech clips only (clean audio), 10/10 commands came through after correction; real microphones will be worse. Watch the server log and extend `wisp_hearing.txt`.

## Whisper (0.39.0)
- `/wisp voice setup whisper [small]` (operator) downloads `whisper-jni.jar` (4.6 MB, Maven Central; carries the native libraries for Windows x64, macOS x64/arm64, Linux x64/arm64) and a quantized English model (`ggml-base.en-q5_1`, 60 MB, or `small.en-q5_1`, 190 MB) into `<config>/groidcinematics_whisper/{whisper-jni.jar,model.bin}`. When both are there, `VoiceEars` uses Whisper instead of Vosk (falls back to Vosk if it will not load). Delete the folder to go back.
- `voice/Whisper` loads the jar by reflection into its own class loader (nothing in our jar depends on it) and runs `full()` per utterance: greedy, English, no context, no temperature fallback, an initial prompt of the pack's names (`VoiceEars.PROMPT`). Utterance end = the key is released (empty packet), or 700 ms with no packet (a 200 ms sweep on the worker thread), or 15 s. Audio under ~0.35 s or very quiet is not transcribed (what Whisper invents words for); bracketed sounds and phantom lines ("you", "thanks for watching") are dropped (`Whisper#clean`). The text goes through `WispHearing.pick` / `correct` like Vosk's.
- Measured on a MacBook (Apple silicon, base q5_1, macOS `say` clips): 170-400 ms per command; "Wisp, bring me the iron ingots and tell me where the Pale Rider is" came out whole. A weak server CPU will be slower (the single worker queues; overload drops speech).
- **Speed (0.62.0):** the encoder is cut to the utterance (`audioCtx`, about 4x faster than the fixed 30 s window), beam 3 (medium 2), a warm-up pass at load (the first call was 10 s on the server: the model paging in), a 1.2 s floor instead of 1.5 s, a 50 ms sweep, and shorter waits for the end of an utterance (stop grace 150 ms, a word or two 600 ms, no stop signal 500 ms). The biggest single lever is the model: base is about 8x cheaper than turbo (`/wisp voice setup whisper`).
- **Latency (0.65.0):** the Whisper path lives in `voice/Listener` (plain Java; `VoiceEars` feeds it decoded packets). Three changes, measured with `voice/VoiceBench`:
  - *Own end of speech:* each 20 ms frame is voiced or not (3x the room's learnt noise, -50 dB at least, within 22 dB of the utterance's loudest frame; 60 ms in a row to start). The utterance is over 350 ms after the last voiced frame (700 ms while it is under 1.2 s: "wisp... bring me"), or 150 ms after voice chat's stop. Before, it waited for voice chat, which only says stop half a second into a pause, and then 150-600 ms more.
  - *Read while talking:* 180 ms into any pause, after 0.8 s of speech, with Whisper's thread idle, Whisper starts on what has been said. If nothing more is said, that is the answer (usually ready, or nearly, when the end is called); if they go on, it is thrown away. Guesses never queue ahead of a real utterance.
  - *Greedy first:* greedy decoding, and beam search (3) only for words said to the Wisp that it makes nothing of (`Whisper.sense` = `WispHearing.sense`, under 0.5), and never on a guess. Chatter among players is read once.
  - The prompt was kept: names-only saved ~40 ms but spelled "Wasp", "Engets"; no prompt saved ~65 ms and lost "Helvar", "Pale Rider".
  - `/wisp voice status` now shows, for the last 20 utterances, the time from the end of speech split into waiting for the end / queued / Whisper, and how many were read while talking. That is the number to watch on the server.
- **Bench:** `VoiceBench <clips dir> [whisper dir] [--ptt] [--threads N]` plays `NN_name.wav` (16 kHz mono) + `NN_name.wav.txt` clips into `Listener` as real-time 20 ms packets (voice activation: 500 ms of hangover then stop; `--ptt`: key let go 300 ms after the speech) and prints latency from the end of speech and whether the Wisp reads the same intent as the true words. `--threads` stands in for a weaker CPU.
  Measured on an i9-9900K, base.en q5_1, 40 clips (20 commands, Windows David + Zira voices: clean audio, so accuracy is optimistic), latency from end of speech:

  | | before (0.64.1) | after |
  |---|---|---|
  | voice activation, 6 threads | 1086 ms mean (p90 1166), Whisper 431 | 536 ms (p90 669), Whisper after the end 173 |
  | push to talk, 6 threads | 938 ms | 527 ms |
  | voice activation, 2 threads | 1539 ms (p90 1629), Whisper 884 | 925 ms (p90 1019), Whisper after the end 556 |

  Understood 40/40 in every run (exact words 38/40 both: "10" for "ten", one doubled sentence before). What is left on a fast CPU is mostly the 350 ms end-of-speech wait (`END_MS`); on a slow one, Whisper itself.
