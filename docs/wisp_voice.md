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
